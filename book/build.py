import sys,os,json,hashlib,re,random
HERE=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,HERE); os.chdir(os.path.dirname(HERE))
import dsl,ch_a,ch_b,ch_c,ch_d,ch_e,ch_f,ch_k,ch_m,ch_z
CH=dsl.CH
from icons import ICON
main=[c for c in CH if c["group"]=="main"]; side=[c for c in CH if c["group"]!="main"]
CH[:]=main+side; OUT="overrides/config/ftbquests/quests/"
def hid(s):
    h=hashlib.sha256(("bottledsun/"+s).encode()).hexdigest()[:16].upper(); return "%016X"%((int(h,16)&0x3FFFFFFFFFFFFFFF)|0x1000000000000000)
ids=set(json.load(open("data/item_ids.json"))["item"]); tags=json.load(open("data/item_tags.json"))["item"]
tiers={int(k):set(v) for k,v in json.load(open("data/tiers.json")).items()}
CORE=['andesite_core','brass_core','deep_core','pressure_core','logic_core','fissile_core','critical_core','plasma_core']
for i,k in enumerate(CORE): tiers[i+1]|={'bottledsun:'+k}
for t in tiers.values(): t.add('bottledsun:works_token')
for _t in range(9,14): tiers[_t].add('bottledsun:bottled_sun')
err=[]
def parse(s):
    c=s.startswith("!"); s=s.lstrip("!"); m=re.match(r"(\d+) (.*)",s); n,i=(int(m[1]),m[2]) if m else (1,s)
    extra=None
    if "!" in i: i,extra=i.split("!")
    return n,i.split("|"),c,extra
def snb(v,ind=0):
    t="\t"*ind
    if isinstance(v,dict): return "{\n"+"".join(f"{t}\t{k if re.fullmatch(r'[A-Za-z0-9_.]+',k) else json.dumps(k)}: {snb(x,ind+1)}\n" for k,x in v.items())+t+"}"
    if isinstance(v,list): return "[ ]" if not v else "[\n"+"".join(f"{t}\t{snb(x,ind+1)}\n" for x in v)+t+"]"
    if isinstance(v,bool): return "true" if v else "false"
    if isinstance(v,float): return f"{v}d"
    if isinstance(v,L): return f"{int(v)}L"
    if isinstance(v,int): return str(v)
    return json.dumps(v,ensure_ascii=False)
class L(int): pass
def item(i,n=1,comp=None):
    d={"count":n,"id":i}
    if comp: d["components"]=comp
    return d
def filt(alts):
    p=["item_tag(%s)"%a[1:] if a.startswith("#") else "item(%s)"%a for a in alts]
    return item("ftbfiltersystem:smart_filter",1,{"ftbfiltersystem:filter": p[0] if len(p)==1 else "or("+"".join(p)+")"})
lang={"file.0000000000000001.title":"Bottled Sun"}
def ok(i,tier,where):
    if i.startswith("#"):
        if i[1:] not in tags: err.append(f"{where}: no tag {i}"); return False
        return bool(set(tags[i[1:]])&tiers[tier])
    if i not in ids and not i.startswith("ftbfilter"): err.append(f"{where}: no item {i}"); return False
    return i in tiers[tier] or i.startswith("ftbquests:")
soft=[]
groups={"main":hid("group/main"),"side":hid("group/side")}
allq={q["key"]:(c,q) for c in CH for q in c["q"]}
TASKID={}
_n=[q['key'] for c in CH for q in c['q']]
for _k in {k for k in _n if _n.count(k)>1}: err.append('duplicate key '+_k)
for c in CH:
    qs=c["q"]; by={q["key"]:q for q in qs}
    # ---- layered layout
    depth={}
    def dep(k):
        if k not in depth: depth[k]=1+max([dep(d) for d in by[k]["deps"] if d in by] or [-1])
        return depth[k]
    for k in by: dep(k)
    lay={}
    for k in by: lay.setdefault(depth[k],[]).append(k)
    pos={}; stepped=any(q.get("step") for q in qs); X=0; last=None
    size=lambda k: float(by[k]["size"] or 1)
    for d in sorted(lay):
        ks=lay[d]
        def bary(k):
            ps=[pos[x][1] for x in by[k]["deps"] if x in pos]; return sum(ps)/len(ps) if ps else 0
        want={k:bary(k) for k in ks}
        ks.sort(key=lambda k:(want[k],by[k]["opt"]))
        gap=1.3 if c["key"]=="start" else 1.5 if stepped else 1.9; n=len(ks)
        ys=[]
        for i,k in enumerate(ks): ys.append(max(want[k],ys[-1]+max(gap,(size(k)+size(ks[i-1]))/2+0.4)) if ys else want[k])
        sh=sum(ys)/n-sum(want.values())/n
        wide=max(size(k) for k in ks)
        if last is not None: X+=max(1.7,(wide+last)/2+0.6) if stepped else 2.4
        last=wide
        for k,y in zip(ks,ys): pos[k]=(round(X,2),round(y-sh,2))
    # wrap wide side books: fan out roots with many children is fine
    qout=[]
    lang[f"chapter.{hid('ch/'+c['key'])}.title"]=c["title"]; lang[f"chapter.{hid('ch/'+c['key'])}.chapter_subtitle"]=[c["sub"]]
    for q in qs:
        Qid=hid("q/"+q["key"]); tier=q["tier"] or c["tier"]; w=c["key"]+"/"+q["key"]
        o={"id":Qid,"x":float(pos[q["key"]][0]),"y":float(pos[q["key"]][1])}
        deps=list(q["deps"])
        for d in deps:
            if d not in allq: err.append(f"{w}: bad dep {d}")
        if deps: o["dependencies"]=[hid("q/"+d) for d in deps]
        if q["anydep"]: o["dependency_requirement"]="one_completed"
        if q["opt"] or c["group"]=="side": o["optional"]=True
        # one shape, one meaning: gear = Core or milestone, diamond = factory order, hexagon = main path, circle = optional
        if q["shape"] in("gear","diamond"): o["shape"]=q["shape"]
        elif q["opt"]: o["shape"]="circle"
        elif c["group"]=="main": o["shape"]="hexagon"
        elif q["shape"]: o["shape"]=q["shape"]
        if q["size"]: o["size"]=float(q["size"])
        if q["repeat"]: o["can_repeat"]=True
        # side books, and the chapters after the first ending, turn up when you get to them
        own={x["key"] for x in qs}
        if any(d not in own for d in deps) and (c["group"]=="side" or c["key"] in("ch10","ch11","ch12","dark")): o["hide_until_deps_complete"]=True
        q["icon"]=q["icon"] or ICON.get(q["key"])
        if not q["icon"] and isinstance(q["tasks"][0],tuple) and q["tasks"][0][0]!="look": err.append(w+": no icon, it would show wheat or a grey tick")
        if q["icon"] and q["icon"] not in ids: err.append(w+": no icon item "+q["icon"])
        if q["icon"]: o["icon"]=item(q["icon"]); 
        ts=[]
        for n,t in enumerate(q["tasks"]):
            tid=hid(f"t/{q['key']}/{n}")
            if isinstance(t,tuple):
                if t[0]=="check": ts.append({"id":tid,"type":"checkmark"}); lang[f"task.{tid}.title"]=t[1]
                elif t[0]=="adv": ts.append({"id":tid,"type":"advancement","advancement":t[1],"criterion":"","icon":item(q["icon"] or parse(next(x for x in q["tasks"] if isinstance(x,str)))[1][0])}); lang[f"task.{tid}.title"]=t[2]
                elif t[0]=="look":
                    if t[1] not in ids: err.append(f"{w}: no block {t[1]}")
                    ts.append({"id":tid,"type":"observation","timer":L(0),"observation_type":"block","to_observe":t[1],"icon":item(t[1])}); lang[f"task.{tid}.title"]=t[2]
                elif t[0]=="kill": ts.append({"id":tid,"type":"kill","icon":item(q["icon"]),"entity":t[1],"value":L(t[2])})
                elif t[0]=="fe": ts.append({"id":tid,"type":"forge_energy","value":L(t[1]),"max_input":L(2000000000)}); TASKID[t[2]]=int(tid,16)
                continue
            cnt,al,cons,_=parse(t)
            good=[a for a in al if ok(a,tier,w)]
            bad=[a for a in al if a not in good]
            if not good: soft.append(f"{w}: TASK {al} not reachable in tier {tier}")
            it=filt(al) if len(al)>1 or al[0].startswith("#") else item(al[0])
            d={"id":tid,"type":"item","item":it}
            if cnt>1: d["count"]=L(cnt)
            if cons: d["consume_items"]=True
            if len(al)>1 or al[0].startswith("#"):
                lang[f"task.{tid}.title"]={"#c:ingots/steel":"Any Steel Ingot","#minecraft:logs":"Any Log","#c:raw_materials/iron":"Raw Iron","#c:concretes":"Any Concrete","#c:ingots/cast_iron":"Any Cast Iron Ingot"}.get(al[0],"Any one of these")
            ts.append(d)
        q["_ts"]=ts; o["tasks"]=ts
        rs=[]
        for n,r in enumerate(q["rewards"]):
            rid=hid(f"r/{q['key']}/{n}")
            if r.startswith("xp "): rs.append({"id":rid,"type":"xp","xp":int(r[3:])}); continue
            cnt,al,_,ex=parse(r)
            if not ok(al[0],tier,w): soft.append(f"{w}: REWARD {al[0]} not yet reachable in tier {tier}")
            comp=None
            if ex: comp=("SCREEN",ex)
            d={"id":rid,"type":"item","item":item(al[0],1,comp)}
            if cnt>1: d["count"]=cnt
            rs.append(d)
        if rs: o["rewards"]=rs
        qout.append(o)
        lang[f"quest.{Qid}.title"]=q["title"]; lang[f"quest.{Qid}.quest_subtitle"]=q["sub"]
        desc=[]
        for i,p in enumerate(q["desc"]):
            if i: desc.append("")
            desc.append(p)
        lang[f"quest.{Qid}.quest_desc"]=desc
        if "\u2014" in json.dumps(q["desc"]+[q["title"],q["sub"]],ensure_ascii=False): err.append(w+": em dash")
    c["_out"]=qout; c["_pos"]=pos
for c in CH:
    for q in c["_out"]:
        for r in q.get("rewards",[]):
            comp=r.get("item",{}).get("components")
            if isinstance(comp,tuple): r["item"]["components"]={"ftbquests:task_screen_saved":{"taskId":L(TASKID[comp[1]])}}
if __name__=="__main__":
    import shutil; shutil.rmtree(OUT,ignore_errors=True); os.makedirs(OUT+"chapters"); os.makedirs(OUT+"lang"); os.makedirs(OUT+"reward_tables")
    open(OUT+"data.snbt","w").write(snb({"default_autoclaim_rewards":"disabled","default_consume_items":False,"default_quest_disable_jei":False,"default_quest_shape":"rsquare","default_reward_team":False,"detection_delay":20,"disable_gui":False,"drop_loot_crates":False,"emergency_items_cooldown":300,"grid_scale":0.5,"icon":item("bottledsun:bottled_sun"),"lock_message":"","pause_game":False,"progression_mode":"flexible","version":13})+"\n")
    open(OUT+"chapter_groups.snbt","w").write(snb({"chapter_groups":[{"id":groups["main"]},{"id":groups["side"]}]})+"\n")
    lang[f"chapter_group.{groups['main']}.title"]="&6The Works"; lang[f"chapter_group.{groups['side']}.title"]="&bSide Books"
    for n,c in enumerate(CH):
        open(OUT+f"chapters/{n:02d}_{c['key']}.snbt","w").write(snb({"default_hide_dependency_lines":False,"default_quest_shape":"","filename":f"{n:02d}_{c['key']}","group":groups[c["group"]],"icon":item(c["icon"]),"id":hid("ch/"+c["key"]),"order_index":n,"quest_links":[],"quests":c["_out"],"autofocus_id":hid("q/"+(min(c["_pos"],key=lambda k:abs(c["_pos"][k][0]-5)+abs(c["_pos"][k][1])*.5) if any(q.get("step") for q in c["q"]) else c["q"][0]["key"]))})+"\n")
    open(OUT+"lang/en_us.snbt","w").write(snb(dict(sorted(lang.items())))+"\n")
    os.makedirs("overrides/kubejs/config",exist_ok=True); json.dump({"quests":[hid("q/"+q["key"]) for c in CH for q in c["q"] if any(isinstance(t,tuple) and t[0]=="kill" for t in q["tasks"])]},open("overrides/kubejs/config/bottledsun_kills.json","w"),indent=1)
    goal=[q for c in CH if c["group"]=="main" and c["key"] not in("ch10","ch11","ch12","dark") for q in c["q"] if not q["opt"] and q["key"] not in("howto","jei","bottle0")]
    # n = what comes straight after a step. If any of that is done, the step is behind you
    after={}
    for i,q in enumerate(goal):
        if not q["anydep"] and not (q.get("step") and all(isinstance(t,tuple) and t[0]=="check" for t in q["tasks"])):
            for d in q["deps"]: after.setdefault(d,[]).append(str(i))
    json.dump({"list":[dict({"id":hid("q/"+q["key"]),"k":q["key"],"t":{"welcome":"open the quest book"}.get(q["key"],q["title"])},**({"n":" ".join(after.get(q["key"],[]))} if q.get("step") else {})) for q in goal]},open("overrides/kubejs/config/bottledsun_goal.json","w"),indent=1)
    print("quests",sum(len(c["q"]) for c in CH)); print("ERRORS",len(err)); [print("  ",e) for e in err]; print("TIER WARNINGS",len(soft)); [print("  ",e) for e in soft]
if __name__=="__main__":
  os.makedirs("reviews",exist_ok=True)
  with open("reviews/book.txt","w") as f:
    for c in CH:
        f.write(f"\n=================== [{c['key']}] {c['title']} ({c['group']}, tier {c['tier']})\n")
        for q in c["q"]: f.write(f"\n--- {q['key']} | {q['title']} | {q['sub']} | needs {q['deps']}{' (optional)' if q.get('opt') else ''}\n"+"\n".join(q["desc"])+f"\n  TASKS {q['tasks']}\n  REWARDS {q['rewards']}\n")
