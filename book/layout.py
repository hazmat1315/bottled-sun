"""Packs a chapter into one screen: a grid that reads left to right, then back, like a snake. Moves quests about until the
lines are short, don't cross much and don't run behind other quests. Results are kept in layout_cache.json."""
import hashlib,json,math,os,random
HERE=os.path.dirname(os.path.abspath(__file__)); FILE=os.path.join(HERE,"layout_cache.json")
try: CACHE=json.load(open(FILE))
except Exception: CACHE={}
DX,DY=1.3,1.25          # the view is about 14 wide and 8.5 tall before you scroll or zoom
def grid(n):
    best=None
    for h in range(1,8):
        w=math.ceil(n/h)
        if w>10: continue
        free=w*h-n; ratio=abs((w*DX)/(h*DY)-1.55)
        s=ratio*3+free*.12
        if best is None or s<best[0]: best=(s,w,h)
    w,h=best[1:]
    if n>8 and w*h-n<max(2,n//8):               # a few gaps give the lines somewhere to go
        if w<10 and (w+1)*DX<=13.1: w+=1
        elif h<7: h+=1
    return w,h
def place(key,ks,edges,big):
    """Tries a few starts, keeps the tidiest, then spreads it out to fill the page."""
    sig=hashlib.sha256(json.dumps([ks,sorted(edges),sorted(big),DX,DY,8]).encode()).hexdigest()[:20]
    if CACHE.get(key,[0])[0]!=sig:
        best=min((arrange(ks,edges,big,s,110000) for s in(1,2,3)),key=lambda r:r[0])
        xs=[v[0] for v in best[1].values()]; ys=[v[1] for v in best[1].values()]
        f=max(1,min(1.3,11.2/max(.1,max(xs)-min(xs)),6.5/max(.1,max(ys)-min(ys))))
        CACHE[key]=[sig,{k:(round(x*f,2),round(y*f,2)) for k,(x,y) in best[1].items()}]; json.dump(CACHE,open(FILE,"w"),separators=(",",":"))
    return {k:tuple(v) for k,v in CACHE[key][1].items()}
def arrange(ks,edges,big,seed,rounds):
    """ks in playing order, edges as (from,to). Gives {k:(x,y)}"""
    n=len(ks); W,H=grid(n); cells=W*H; R=random.Random(seed)
    snake=[(r*W+(c if r%2==0 else W-1-c)) for r in range(H) for c in range(W)]; rank={c:i for i,c in enumerate(snake)}
    P=[((c%W)*DX,(c//W)*DY) for c in range(cells)]
    at=[None]*cells; pos=[0]*n
    for i in range(n): c=snake[round(i*(cells-1)/max(1,n-1))]; at[c]=i; pos[i]=c
    idx={k:i for i,k in enumerate(ks)}; E=[(idx[a],idx[b]) for a,b in edges]; inc=[[] for _ in range(n)]
    for e,(a,b) in enumerate(E): inc[a].append(e); inc[b].append(e)
    thru={}
    def through(a,b):
        if a>b: a,b=b,a
        if (a,b) not in thru:
            (x1,y1),(x2,y2)=P[a],P[b]; L=(x2-x1)**2+(y2-y1)**2; r=[]
            for c in range(cells):
                if c in(a,b) or not L: continue
                t=((P[c][0]-x1)*(x2-x1)+(P[c][1]-y1)*(y2-y1))/L
                if 0<t<1 and math.hypot(x1+t*(x2-x1)-P[c][0],y1+t*(y2-y1)-P[c][1])<.56: r.append(c)
            thru[a,b]=r
        return thru[a,b]
    def ccw(a,b,c): return (b[0]-a[0])*(c[1]-a[1])-(b[1]-a[1])*(c[0]-a[0])
    xc={}
    def cross(a,b,c,d):
        if a in(c,d) or b in(c,d): return 0
        k=(a,b,c,d)
        if k not in xc: p,q,r,s=P[a],P[b],P[c],P[d]; xc[k]=1 if ccw(p,q,r)*ccw(p,q,s)<-1e-9 and ccw(r,s,p)*ccw(r,s,q)<-1e-9 else 0
        return xc[k]
    def edge(e):
        a,b=pos[E[e][0]],pos[E[e][1]]; d=math.hypot(P[a][0]-P[b][0],P[a][1]-P[b][1])
        v=(d/DY)**1.5+sum(4.5 for c in through(a,b) if at[c] is not None)
        if rank[b]<rank[a]: v+=1.2+.06*(rank[a]-rank[b])      # lines should lead onwards
        return v
    want=[i*(cells-1)/max(1,n-1) for i in range(n)]
    def node(i):
        v=.045*abs(rank[pos[i]]-want[i])
        if ks[i] in big: v+=sum(.25 for j in range(n) if j!=i and ks[j] in big and abs(P[pos[i]][0]-P[pos[j]][0])<1.5 and abs(P[pos[i]][1]-P[pos[j]][1])<1.5)
        return v
    def total():
        v=sum(edge(e) for e in range(len(E)))+sum(node(i) for i in range(n))
        for i in range(len(E)):
            for j in range(i): v+=1.1*cross(pos[E[i][0]],pos[E[i][1]],pos[E[j][0]],pos[E[j][1]])
        return v
    def part(nodes):
        es={e for i in nodes for e in inc[i]}; v=sum(node(i) for i in nodes)
        for e in es:
            a,b=pos[E[e][0]],pos[E[e][1]]
            for f in range(len(E)):
                if f!=e and (f not in es or f<e): v+=1.1*cross(a,b,pos[E[f][0]],pos[E[f][1]])
        return v+sum(edge(e) for e in range(len(E)))
    first,last=0,n-1
    cur=total(); best=(cur,list(pos)); N=rounds if n>12 else 15000
    for s in range(N):
        T=3.0*(1-s/N)**2+.02
        i=R.randrange(n); c=pos[i]
        if R.random()<.6: r,q=c//W+R.randint(-1,1),c%W+R.randint(-1,1); d=r*W+q if 0<=r<H and 0<=q<W else c
        else: d=R.randrange(cells)
        if d==c: continue
        j=at[d]
        if first in(i,j): continue
        nodes=[i] if j is None else [i,j]; old=part(nodes)
        at[c],at[d]=j,i; pos[i]=d
        if j is not None: pos[j]=c
        df=part(nodes)-old
        if df<=0 or R.random()<math.exp(-df/T):
            cur+=df
            if cur<best[0]-1e-9: best=(cur,list(pos))
        else:
            at[c],at[d]=i,j; pos[i]=c
            if j is not None: pos[j]=d
    pos=best[1]; xs=[P[c][0] for c in pos]; ys=[P[c][1] for c in pos]; mx,my=(min(xs)+max(xs))/2,(min(ys)+max(ys))/2
    out={k:(round(P[pos[i]][0]-mx,2),round(P[pos[i]][1]-my,2)) for i,k in enumerate(ks)}
    return best[0],out
