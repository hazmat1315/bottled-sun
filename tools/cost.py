"""amount-aware raw cost: how many raw units (ore, log, 100 mB crude...) one of an item costs by its cheapest route, using only what each chapter unlocks"""
import json,sys,re
D=json.load(open(sys.argv[1] if len(sys.argv)>1 and sys.argv[1].endswith('.json') else 'server/kubejs/dump_recipes.json')); TG=json.load(open('server/kubejs/dump_tags.json')); TI=TG["item"]; TF=TG.get("fluid",{})
T={int(k):set(v) for k,v in json.load(open('data/tiers.json')).items()}
for i,k in enumerate(['andesite_core','brass_core','deep_core','pressure_core','logic_core','fissile_core','critical_core','plasma_core']):
    for t in range(i+1,10): T[t].add('bottledsun:'+k)
OUT=("result","results","output","outputs","item_output","fluid_output","chemical_output","main_output","secondary_output")
INN=("ingredient","ingredients","input","inputs","item_input","fluid_input","chemical_input","left_input","right_input","main_input","extra_input","base","addition")
def opt(x):
    """-> list of (key,amount)"""
    if isinstance(x,str):
        if x.startswith("#"): return [(i,1) for i in TI.get(x[1:],[])]
        return [(x,1)]
    if isinstance(x,list): return [o for y in x for o in opt(y)]
    if not isinstance(x,dict): return []
    n=x.get("count",x.get("amount",1)); n=n if isinstance(n,(int,float)) else 1
    if "children" in x: return [(k,n) for y in x["children"] for k,_ in opt(y)]
    if "fluid" in x: f=x["fluid"]; return [("fluid:"+f,n)] if isinstance(f,str) else []
    if "fluid_tag" in x: return [("fluid:"+f,n) for f in TF.get(x["fluid_tag"],[])]
    if "fluidstack" in x: return opt(x["fluidstack"])
    if "chemical" in x: return [("chem:"+x["chemical"],n)]
    if x.get("type")=="neoforge:tag" or x.get("type","").startswith("neoforge") and "tag" in x: return [("fluid:"+f,n) for f in TF.get(x["tag"],[])]
    if "ingredient" in x: return [(k,n*m) for k,m in opt(x["ingredient"])]
    if "item" in x: return [(k,n*m) for k,m in opt(x["item"])]
    if "tag" in x: return [(i,n) for i in TI.get(x["tag"],[])]
    if "id" in x and "amount" in x: return [("fluid:"+x["id"],n),("chem:"+x["id"],n)]
    if "id" in x: return [(x["id"],n)]
    return []
R=[]
for rid,j in (D.items() if isinstance(D,dict) else ((x.get("id"),x) for x in D)):
    t=j.get("type",""); need=[]; outs={}
    try:
        if "pattern" in j and "key" in j:
            cnt={}
            for ch in "".join(j["pattern"]): cnt[ch]=cnt.get(ch,0)+1
            for ch,c in cnt.items():
                if ch in j["key"]: need.append([(k,c*m) for k,m in opt(j["key"][ch])])
        else:
            for k in INN:
                if k in j:
                    v=j[k]
                    for x in (v if isinstance(v,list) else [v]): need.append(opt(x))
        L=j.get("loops",1)
        tr=j.get("transitional_item",{}).get("id")
        for s in j.get("sequence",[]):
            for x in s.get("ingredients",[]):
                o=opt(x)
                if any(k==tr for k,_ in o): continue
                need.append([(k,(0.02 if s.get("keep_held_item") else L)*m) for k,m in o])
        if j.get("keep_held_item") and need: need[-1]=[(k,0.02*m) for k,m in need[-1]]
        for k in OUT:
            if k in j:
                v=j[k]
                for x in (v if isinstance(v,list) else [v]):
                    p=x.get("chance",1) if isinstance(x,dict) else 1
                    for kk,m in opt(x): outs[kk]=outs.get(kk,0)+m*p
        if t.startswith("minecraft:") and "smelt" in t and need: need.append([("minecraft:coal",0.12)])
        if j.get("heat_requirement")=="superheated": need.append([("create:blaze_cake",1)])
    except Exception as e: continue
    for k in outs:
        if any(a==k for q in need for a,_ in q): outs[k]=0   # never count getting your own ingredient back
    need=[[(k,n*0.02) if '_spool' in k and 'winding' in t or k in('tfmg:screwdriver',) or k.startswith(('bottledsun:patent','bottledsun:sunshard')) else (k,n) for k,n in q] for q in need]
    if need and outs and all(need): R.append((rid,need,{k:v for k,v in outs.items() if v>0},t))
for f in {k for r in R for q in r[1] for k,_ in q if k.startswith("fluid:")}:
    b=f[6:]+"_bucket"; R.append(("empty/"+b,[[(b,1)]],{f:1000},"x"))
R.append(("centrifuge",[[("sta:yellowcake",1)],[("sta:fluoride",1)]],{"sta:uranium_hexafluoride":1,"sta:nuclear_waste":1},"x"))
FREE={"fluid:minecraft:water":0,"fluid:minecraft:lava":0.002,"minecraft:cobblestone":0.1,"minecraft:dirt":0.1,"minecraft:sand":0.1,"minecraft:gravel":0.1,"fluid:tfmg:air":0,"fluid:tfmg:hot_air":0,"minecraft:water_bucket":0.1,"bottledsun:cherenkov_crystal":1,**{f"bottledsun:seal_{i}":0 for i in range(1,9)},"fluid:mekanism:heavy_water":0.001}
RAW=re.compile(r"^(minecraft:(raw_(iron|copper|gold)|coal|redstone|lapis_lazuli|diamond|quartz|.*_log|andesite|cobblestone|clay_ball|kelp|string|leather|obsidian|glowstone_dust|amethyst_shard|blaze_rod|ender_pearl|netherrack|soul_sand|.*wool|gunpowder|bone|wheat|potato|sugar_cane|slime_ball|flint|honeycomb|bamboo|.*_dye|basalt|magma_block)|create:raw_zinc|sta:raw_.*|mekanism:raw_.*|tfmg:(raw_.*|bauxite|sulfur|fireclay_ball|limestone|lignite)|create:limestone|northstar:raw_titanium_ore|bottledsun:core_sample)$")
allk={k for r in R for k in r[2]}|{k for r in R for q in r[1] for k,_ in q}
def solve(tier):
    have=T[tier]; c={k:FREE.get(k,1.0) for k in allk if (k in FREE or RAW.match(k))}
    made={k for r in R for k in r[2]}
    for k in T[1]:
        if k not in made and k not in c: c[k]=1.0
    for k in ("sta:raw_uranium","sta:raw_fluorite","sta:raw_zirconium"): c[k]=1.0
    for o in("fluid:tfmg:crude_oil","fluid:createdieselgenerators:crude_oil"): c[o]=0.01
    base=set(c); why={}
    for it in range(60):
        ch=False
        for r in R:
            s=0
            for q in r[1]:
                m=min((c[k]*n for k,n in q if k in c and (k in have or ":" in k and k.split(":")[0] in("fluid","chem") or k in base)),default=None)
                if m is None: s=None; break
                s+=m
            if s is None: continue
            tot=sum(r[2].values())
            for k,v in r[2].items():
                if k in base or (k not in have and not k.startswith(("fluid:","chem:"))): continue
                x=s/v+0.01
                if x<c.get(k,1e18)*0.999: c[k]=x; why[k]=r[0]; ch=True
        if not ch: break
    return c,why
if __name__=="__main__":
    C=["andesite_core","brass_core","deep_core","pressure_core","logic_core","fissile_core","critical_core","plasma_core"]
    for i in range(8):
        c,w=solve(i+1); print(i+1,C[i],round(c.get("bottledsun:"+C[i],-1),1))
    for a in sys.argv[1:]:
        if a.endswith(".json"): continue
        t,k=a.split("@"); c,w=solve(int(t)); print(k,"tier",t,round(c.get(k,-1),2),w.get(k))
