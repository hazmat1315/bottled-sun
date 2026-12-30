import solver as S,sys
RC=S.build(S.R)+S.extra(); b,n,e=S.sources()
have,why,order=S.solve(RC,b,n,e)
def missing(x,d=0,seen=set()):
    if x in seen or d>9: return
    seen.add(x); prod=[r for r in RC if x in r[2]]
    if not prod: print("  "*d+x,"NO PRODUCER"); return
    for rid,need,o in prod[:3]:
        for q in need:
            if not (q&have): 
                print("  "*d+x,"via",rid,"lacks",sorted(q)[:3]); 
                for y in sorted(q)[:2]: missing(y,d+1,seen)
                if not q: print("  "*d+"EMPTY OPTION")
for x in sys.argv[1:]:
    if x.startswith("made:"):
        t=S.ITAG[x[5:]]; print("==",x,sorted(t)); 
        for rid,need,o in RC:
            if o&t: print("  ",rid,o&t)
    else: missing(x)
