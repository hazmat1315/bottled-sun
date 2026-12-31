"""space life and the Long Dark: read from the draft files so the facts and the quests cannot drift apart"""
import re,os,ast
from dsl import *
import dsl,ch_d
from ch_d import E,add,BY
H=os.path.dirname(os.path.abspath(__file__))+"/"
def draft(name,pre,tier):
    """read `key | title | sub | needs a, b` blocks from a facts file into the chapter on top"""
    t=open(H+name).read(); n=0
    for m in re.finditer(r"^((?:"+pre+r")_\w+) \| (.*?) \| (.*?) ?\| needs ([^|\n]*)(\|.*)?\n((?:.+\n)+?)  TASKS (\[.*?\])   REWARDS (\[.*?\])$",t,re.M):
        k,ti,su,need,ex,desc,ta,re_=m.groups(); n+=1; big=bool(ex and "gear" in ex); need=[{"the first ending":"bottle"}.get(x.strip(),x.strip()) for x in need.split(",") if x.strip() not in("","none")]
        Q(k,ti,su,[x.strip() for x in desc.strip().split("\n")],ast.literal_eval(ta),ast.literal_eval(re_),need,opt=True,tier=tier,shape="gear" if big or not need else "hexagon" if ex and "hex" in ex else None,size=1.6 if big or not need else None)
    assert n,name; return n
SP=[c for c in dsl.CH if c["key"]=="space"][0]
dsl.CH.append(dict(key="_t4",title="",sub="",icon="",group="side",tier=9,q=[]))
t=open(H+"ch_h_space.txt").read().split("B. DRAFT QUESTS")[1]
for m in re.finditer(r"^(h_\w+) \| (.*?) \| (.*?) ?\| needs ([^|\n]*)(\|.*)?\n((?:.+\n)+?)  TASKS (\[.*?\])   REWARDS (\[.*?\])$",t,re.M):
    k,ti,su,need,ex,desc,ta,re_=m.groups()
    big=bool(ex and "gear" in ex)
    Q(k,ti,su,[x.strip() for x in desc.strip().split("\n")],ast.literal_eval(ta),ast.literal_eval(re_),[x.strip() for x in need.split(",")],opt=True,tier=9,shape="gear" if big else "hexagon" if ", Finished" in ti else None,size=1.8 if big else None)
SP["q"]+=dsl.CH.pop()["q"]
C("coll","The Collider","A very expensive way to bump into things","haldencollider:collider_controller","side",12)
draft("ch_l_collider.txt","co",12)
C("long","The Long Lines","Where everything becomes three other things","bottledsun:abyssal_nodule","side",12)
draft("ch_j_lines.txt","l",12)
C("small","The Small","Chip design, from the inside","bottledsun:reducer","side",12)
draft("ch_n_small.txt","[a-z]+",12)
C("bio","Living Computers","They think. You feed them. Fair","bottledsun:culture_tank","side",12)
draft("ch_o_bio.txt",r"[a-z]+",12)
C("dark","13. The Long Dark","Somebody left the lights off","bottledsun:star_gate","main",13)
t=open(H+"ch_i_dark.txt").read().split("B. DRAFT QUESTS")[1]
def task(s):
    s=s.strip()
    if s.startswith("dimension"): return [("adv","bottledsun:places/long_dark","Step through the Star Gate")]
    if s=="checkmark": return [("check","The kettle is on")]
    if "all eight" in s: return [f"bottledsun:keep_{i}" for i in range(1,9)]
    return [s]
for m in re.finditer(r"^(ld_\w+) \| (.*?) \| (.*?) \| (.*?) \| (.*?) \| (.*)\n((?:  .+\n?)+)",t,re.M):
    k,ti,su,ta,rw,need,desc=m.groups()
    need=need.split("(")[0].strip(); need=["sw_100"] if "swarm" in need else [f"ld_{i}" for i in range(1,9)] if need=="ld_1 to ld_8" else [x.strip() for x in need.split(",")]
    n=re.fullmatch(r"ld_(\d)",k)
    Q(k,ti,su,[x.strip() for x in desc.strip().split("\n")],task(ta),[] if rw.strip()=="none" else [x.strip() for x in rw.split(",")],need,opt="optional" in m[6],shape="gear" if k in("ld_gate","ld_nine") else "hexagon" if n else None,size={"ld_gate":1.6,"ld_nine":2.6,"ld_words":1.6}.get(k,1.3 if n else None),icon="bottledsun:sun_"+n[1] if n else None)
