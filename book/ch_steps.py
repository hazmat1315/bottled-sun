"""The small steps between the big quests. Structure and words are both in book/steps/*.txt.
=== chapter
--- key | Title | Subtitle
° (optional quest)      < what it needs (default: the step before it)      > which quests it comes before
t tasks, split by +     r rewards, split by +     then the text
Tasks: "16 mod:item", "a|b", "#tag", "adv:id:label", "look:block:label", "check:label" """
import glob,os
from dsl import CH
STEPS=set()
def tk(s):
    s=s.strip()
    if s.startswith("adv:"): i,l=s[4:].rsplit(":",1); return ("adv",i,l)
    if s.startswith("look:"): i,l=s[5:].rsplit(":",1); return ("look",i,l)
    if s.startswith("check:"): return ("check",s[6:])
    return s
def load(E):
    seen=[]; c=q=prev=None; mains=set(); names=set()
    for f in sorted(glob.glob(os.path.join(os.path.dirname(os.path.abspath(__file__)),"steps","*.txt"))):
        for l in open(f,encoding="utf-8").read().split("\n"):
            if l.startswith("=== "): c=[x for x in CH if x["key"]==l[4:].strip()][0]; prev=None; mains.add(c["key"])
            elif l.startswith("--- "):
                k,t,s=[x.strip() for x in l[4:].split("|",2)]; assert "+"+k not in E,k; names.add(k); k="+"+k
                q=dict(key=k,title=t,sub=s,desc=[],tasks=[],rewards=[],deps=[prev] if prev else [],opt=False,shape=None,size=None,icon=None,anydep=False,repeat=False,tier=None,pos=None,hide=False,step=True,to=[])
                E[k]=q; seen.append((c,q)); prev=k; STEPS.add(k)
            elif l.strip()=="°": q["opt"]=True
            elif l.startswith("< "): q["deps"]=l[2:].split()
            elif l.startswith("> "): q["to"]=l[2:].split()
            elif l.startswith("T "): q["tier"]=int(l[2:])
            elif l.startswith("t "): q["tasks"]=[tk(x) for x in l[2:].split(" + ")]
            elif l.startswith("r "): q["rewards"]=[x.strip() for x in l[2:].split(" + ")]
            elif l.strip(): q["desc"].append(l)
    # a name here means the step first and an older quest second. Steps get a + in front of their key, so they never clash
    R=lambda x: "+"+x if x in names else x
    for c,q in seen: q["deps"]=[R(x) if not x.startswith("+") else x for x in q["deps"]]; q["to"]=[R(x) for x in q["to"]]
    # a step goes in the list just before the first quest it leads to, so the gold line takes them in a sensible order
    for c,q in seen:
        assert q["tasks"] and q["desc"],q["key"]
        to=[x for x in q["to"] if E[x] in c["q"]] or []
        pos=min([c["q"].index(E[x]) for x in to] or [-1])
        if pos<0: # leads to another step that is not placed yet: go after what it needs
            pos=max([c["q"].index(E[d])+1 for d in q["deps"] if E[d] in c["q"]] or [len(c["q"])])
        c["q"].insert(pos,q)
        for x in q["to"]:
            if q["key"]!=x and q["key"] not in E[x]["deps"]: E[x]["deps"]=list(E[x]["deps"])+[q["key"]]
    if "s_cast" in names: E["steelq"]["deps"]=["+s_cast","crucible"]   # steel counts once it pours, or once a mixer makes it
    # sort each chapter so nothing comes before what it needs, keeping the written order otherwise
    for c in CH:
        if c["key"] not in mains: continue
        own={q["key"] for q in c["q"]}; out=[]; done=set()
        def put(q,path=()):
            if q["key"] in done: return
            assert q["key"] not in path,("loop",path,q["key"])
            for d in ([d for d in q["deps"] if not E[d]["opt"]] if q["anydep"] else q["deps"]):
                if d in own: put(E[d],path+(q["key"],))
            done.add(q["key"]); out.append(q)
        for q in list(c["q"]): put(q)
        c["q"][:]=out
    # drop links that another link already covers, so the page stays readable
    memo={}
    def anc(k):
        if k not in memo:
            memo[k]=set(); r=set()
            if not E[k]["anydep"]:
                for d in E[k]["deps"]: r|={d}|anc(d)
            memo[k]=r
        return memo[k]
    for c in CH:
        if c["key"] in mains:
            for q in c["q"]:
                if not q["anydep"]: q["deps"]=[d for d in q["deps"] if not any(d in anc(o) for o in q["deps"] if o!=d)]
