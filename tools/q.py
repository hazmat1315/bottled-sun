import json,re,sys
D="server/kubejs/"
R=json.load(open(D+"dump_recipes.json"))
def ing(x):
    if isinstance(x,list): return "["+", ".join(ing(i) for i in x)+"]"
    if isinstance(x,dict):
        for k in("item","id","fluid","fluid_tag","chemical"): 
            if isinstance(x.get(k),str): s=x[k];break
        else:
            if isinstance(x.get("tag"),str): s="#"+x["tag"]
            elif len(x)==1 : return ing(list(x.values())[0])
            else: s="{"+",".join(f"{k}:{ing(v)}" for k,v in x.items() if k not in("type",))+"}"
        n=x.get("count") or x.get("amount"); c=x.get("chance")
        return s+(f"*{n}" if n and n!=1 else "")+(f"@{c}" if c else "")
    return str(x)
def show(i):
    d=R[i]; t=d["type"]
    skip={"type","category","group","show_notification","neoforge:conditions"}
    if "pattern" in d: return f"{i} <{t}> {'/'.join(d['pattern'])} "+" ".join(f"{k}={ing(v)}" for k,v in d["key"].items())+" => "+ing(d.get("result"))
    return f"{i} <{t}> "+" ".join(f"{k}={ing(v)}" for k,v in d.items() if k not in skip)
if __name__=="__main__":
    m,p=sys.argv[1],sys.argv[2]
    for i,d in R.items():
        if m=="id" and re.search(p,i): print(show(i)[:420])
        if m=="type" and re.search(p,d["type"]): print(show(i)[:420])
        if m=="out":
            o=json.dumps([d.get(k) for k in("result","results","output","main_output","item_output","outputs","primary","rolledoutput")])
            if re.search(p,o): print(show(i)[:420])
