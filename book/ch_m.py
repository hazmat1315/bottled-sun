"""space life and the Long Dark: read from the draft files so the facts and the quests cannot drift apart"""
import re,os,ast
from dsl import *
import dsl,ch_d
from ch_d import E,add,BY
H=os.path.dirname(os.path.abspath(__file__))+"/"
SP=[c for c in dsl.CH if c["key"]=="space"][0]
dsl.CH.append(dict(key="_t4",title="",sub="",icon="",group="side",tier=9,q=[]))
t=open(H+"ch_h_space.txt").read().split("B. DRAFT QUESTS")[1]
for m in re.finditer(r"^(h_\w+) \| (.*?) \| (.*?) \| needs ([^|\n]*)(\|.*)?\n((?:.+\n)+?)  TASKS (\[.*?\])   REWARDS (\[.*?\])$",t,re.M):
    k,ti,su,need,ex,desc,ta,re_=m.groups()
    big=bool(ex and "gear" in ex)
    Q(k,ti,su,[x.strip() for x in desc.strip().split("\n")],ast.literal_eval(ta),ast.literal_eval(re_),[x.strip() for x in need.split(",")],opt=True,tier=9,shape="gear" if big else "hexagon" if ", Finished" in ti else None,size=1.8 if big else None)
SP["q"]+=dsl.CH.pop()["q"]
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
