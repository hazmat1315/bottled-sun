"""cheapest-by-new-steps tree for each core, so odd recipe picks don't inflate a chapter"""
import sys; sys.path.insert(0,'.'); A=sys.argv[1:]; sys.argv=['x']
import solver as S
RC=S.build(S.R)+S.extra(); b,n,e=S.sources()
C=["andesite_core","brass_core","deep_core","pressure_core","logic_core","fissile_core","critical_core","plasma_core"]
CC=["bottledsun:"+c for c in C]
owned=set()
def tree(target,owned,block):
    h,w,o=S.solve(RC,b,n,e,block=block); base=(b|n|e)
    prod={}
    for r in RC:
        if all(q&h for q in r[1]):
            for t in r[2]:
                if t in h: prod.setdefault(t,[]).append(r)
    cost={t:0 for t in h if t in base or t in owned}
    pick={}
    ch=True; it=0
    while ch and it<40:
        ch=False; it+=1
        for t,rs in prod.items():
            for r in rs:
                s=1
                for q in r[1]:
                    s+=min((cost.get(x,1e9) for x in q),default=1e9)
                if s<cost.get(t,1e9): cost[t]=s; pick[t]=r; ch=True
    seen={}
    def walk(t):
        if t in seen or cost.get(t,0)==0: return
        r=pick[t]; seen[t]=r[0]
        for q in r[1]: walk(min((x for x in q if x in cost),key=lambda x:cost[x]))
    walk(target); return seen
if __name__=="__main__":
    for i,c in enumerate(CC):
        s=tree(c,owned,[CC[i+1]] if i<7 else [])
        fl=[t for t in s if t.startswith(("fluid:","chem:"))]
        print(f"ch{i+1} {C[i]:14s} new steps {len(s):3d} fluids {len(fl)}")
        if str(i+1) in A: print("   ",", ".join(s))
        owned|=set(s)
