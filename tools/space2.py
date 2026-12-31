"""Bottled Sun: thirteen places in space, built from shapes (all original data).
python3 space2.py            writes structures, pools, sets, tags and loot under overrides/kubejs/data/bottledsun/
Every shape is an implicit solid: a test function says what is inside, the skin is whatever touches the outside."""
import json,os,random,math,nbtlib
from nbtlib import tag as t
D="overrides/kubejs/data/bottledsun/"
def w(p,o): os.makedirs(os.path.dirname(D+p),exist_ok=True); json.dump(o,open(D+p,"w"),indent=1)
AIR="minecraft:air"; N6=((1,0,0),(-1,0,0),(0,1,0),(0,-1,0),(0,0,1),(0,0,-1))
# ---- palette
P,PN,HZ,HC,GR,BR,LA,NINE=("bottledsun:"+x for x in("works_plating","works_panel","hazard_plating","hazard_corner","works_grille","works_brick","works_lamp","works_sign_nine"))
HP,HG,HL,RP,RG=("bottledsun:"+x for x in("hull_plating","hull_glass","hull_light","rust_plating","rust_grille"))
def ns(x): return "northstar:"+x
def rw(x): return "railways:"+x+"_locometal"
TI,TS,TG,TB,TPL=ns("titanium_plating"),ns("titanium_sheetmetal"),ns("titanium_grate"),ns("titanium_block"),ns("titanium_pillar")
MP,MS,MG,ML,MBL,MLP=ns("martian_steel_plating"),ns("martian_steel_sheetmetal"),ns("martian_steel_grate"),ns("martian_steel_lamp"),ns("martian_steel_blue_lamp"),ns("martian_steel_large_plating")
WP,WS,WG,WB,WPL=ns("tungsten_plating"),ns("tungsten_sheetmetal"),ns("tungsten_grate"),ns("tungsten_block"),ns("tungsten_pillar")
WH,WR,WPLT=rw("white_slashed"),rw("white_riveted"),rw("light_gray_plated")
ORG,BLK,RED,GRY=rw("orange_riveted"),rw("black_plated"),rw("red_slashed"),rw("light_gray_riveted")
FG,TGL="create:framed_glass","create:tiled_glass"
def pr(**k): return {a.rstrip("_"):str(b).lower() if isinstance(b,bool) else str(b) for a,b in k.items()}
class S:
    def __init__(s,name,seed): s.n=name; s.g={}; s.be={}; s.r=random.Random(seed)
    def put(s,x,y,z,n,**p): s.g[(int(x),int(y),int(z))]=(n,tuple(sorted(pr(**p).items()))); s.be.pop((int(x),int(y),int(z)),None)
    def soft(s,x,y,z,n,**p):
        if (x,y,z) not in s.g: s.put(x,y,z,n,**p)
    def at(s,x,y,z): return s.g.get((x,y,z),(None,))[0]
    def box(s,x0,y0,z0,x1,y1,z1,n,**p):
        for x in range(min(x0,x1),max(x0,x1)+1):
            for y in range(min(y0,y1),max(y0,y1)+1):
                for z in range(min(z0,z1),max(z0,z1)+1):
                    m=n(x,y,z) if callable(n) else n
                    if m: s.put(x,y,z,m,**p)
    def room(s,x0,y0,z0,x1,y1,z1,wall,floor=None,roof=None):
        for x in range(x0,x1+1):
            for y in range(y0,y1+1):
                for z in range(z0,z1+1):
                    m=floor if y==y0 and floor else roof if y==y1 and roof else wall if x in(x0,x1) or z in(z0,z1) or y in(y0,y1) else AIR
                    if callable(m): m=m(x,y,z)
                    if m: s.put(x,y,z,m)
    def solid(s,test,bb,skin,fill=AIR,tf=None,keep=False):
        """skin(x,y,z,nx,ny,nz) and fill may be functions. tf maps world cell centres to shape space, so whole ships can lie at an angle"""
        c={}
        for x in range(bb[0],bb[3]+1):
            for y in range(bb[1],bb[4]+1):
                for z in range(bb[2],bb[5]+1):
                    q=tf(x,y,z) if tf else (x,y,z)
                    if test(*q): c[(x,y,z)]=q
        for k,q in c.items():
            out=[d for d in N6 if (k[0]+d[0],k[1]+d[1],k[2]+d[2]) not in c]
            m=(skin(*q,*[sum(d[i] for d in out) for i in range(3)]) if callable(skin) else skin) if out else (fill(*q) if callable(fill) else fill)
            if m and not (keep and k in s.g): s.put(*k,m) if isinstance(m,str) else s.put(*k,m[0],**m[1])
        return c
    def heap(s,cx,cz,rx,rz,h,n,rough=.18,y0=1):
        for x in range(int(cx-rx)-1,int(cx+rx)+2):
            for z in range(int(cz-rz)-1,int(cz+rz)+2):
                d=((x-cx)/rx)**2+((z-cz)/rz)**2; k=h*(1-d)+(math.sin(x*.9)+math.cos(z*1.1))*h*rough*.5
                if d<1:
                    for y in range(y0,y0+int(round(k))): s.soft(x,y,z,n)
    def ground(s,x0,z0,x1,z1,n,edge=0,y=0):
        for x in range(x0,x1+1):
            for z in range(z0,z1+1):
                if edge and min(x-x0,x1-x,z-z0,z1-z)<edge and s.r.random()<.55: continue
                s.soft(x,y,z,n(x,z) if callable(n) else n)
    def line(s,a,b,n,**p):
        k=max(1,int(max(abs(b[i]-a[i]) for i in range(3))))
        for i in range(k+1): s.put(*(round(a[j]+(b[j]-a[j])*i/k) for j in range(3)),n,**p)
    def wear(s,ch,swap,only=None):
        for k in list(s.g):
            n=s.g[k][0]
            if n in swap and s.r.random()<ch and (not only or only(*k)): s.put(*k,swap[n])
    def bite(s,x,y,z,r,rag=.6):
        """tear a ragged hole"""
        for k in list(s.g):
            d=math.dist(k,(x,y,z))
            if d<r+s.r.uniform(-rag,rag): s.g[k]=(AIR,()); s.be.pop(k,None)
    def loot(s,x,y,z,table,facing="up"):
        s.put(x,y,z,"minecraft:barrel",facing=facing,open=False); s.be[(x,y,z)]={"id":t.String("minecraft:barrel"),"LootTable":t.String("bottledsun:chests/"+table)}
    def sign(s,x,y,z,facing,lines,colour="orange",wood="dark_oak"):
        s.put(x,y,z,f"minecraft:{wood}_wall_sign",facing=facing); s.be[(x,y,z)]=text(lines,colour)
    def post(s,x,y,z,rot,lines,colour="orange",wood="dark_oak"):
        s.put(x,y,z,f"minecraft:{wood}_sign",rotation=rot); s.be[(x,y,z)]=text(lines,colour)
    def book(s,x,y,z,facing,title,author,pages):
        s.put(x,y,z,"minecraft:lectern",facing=facing,has_book=True,powered=False)
        s.be[(x,y,z)]={"id":t.String("minecraft:lectern"),"Page":t.Int(0),"Book":t.Compound({"id":t.String("minecraft:written_book"),"count":t.Int(1),"components":t.Compound({"minecraft:written_book_content":t.Compound({"title":t.Compound({"raw":t.String(title)}),"author":t.String(author),"pages":t.List[t.Compound]([t.Compound({"raw":t.String(json.dumps({"text":p},ensure_ascii=False))}) for p in pages])})})})}
        BOOKS.append((s.n,title,author,pages))
    def done(s):
        """shift to the origin and join up panes and bars, because templates do not do it for us"""
        m=[min(k[i] for k in s.g) for i in range(3)]; s.o=m
        s.g={(k[0]-m[0],k[1]-m[1],k[2]-m[2]):v for k,v in s.g.items()}; s.be={(k[0]-m[0],k[1]-m[1],k[2]-m[2]):v for k,v in s.be.items()}
        for k,(n,p) in list(s.g.items()):
            if n.endswith(("_pane","_bars","_fence")):
                q=dict(p)
                for d,(a,b) in {"north":(0,-1),"south":(0,1),"west":(-1,0),"east":(1,0)}.items():
                    o=s.g.get((k[0]+a,k[1],k[2]+b),(AIR,))[0]; q[d]="true" if o!=AIR and not o.endswith(LOOSE) else "false"
                s.g[k]=(n,tuple(sorted(q.items())))
        s.size=[max(k[i] for k in s.g)+1 for i in range(3)]; return s
    def save(s):
        pal=[];pi={};bl=[]
        for k,v in sorted(s.g.items(),key=lambda a:(a[0][1],a[0][0],a[0][2])):
            if v not in pi: pi[v]=len(pal); pal.append(v)
            b={"pos":t.List[t.Int]([t.Int(c) for c in k]),"state":t.Int(pi[v])}
            if k in s.be: b["nbt"]=t.Compound(s.be[k])
            bl.append(t.Compound(b))
        f=nbtlib.File({"DataVersion":t.Int(3955),"size":t.List[t.Int]([t.Int(c) for c in s.size]),"palette":t.List[t.Compound]([t.Compound({"Name":t.String(n),**({"Properties":t.Compound({a:t.String(b) for a,b in p})} if p else {})}) for n,p in pal]),"blocks":t.List[t.Compound](bl),"entities":t.List[t.Compound]([])},gzipped=True)
        os.makedirs(D+"structure/space",exist_ok=True); f.save(D+f"structure/space/{s.n}.nbt"); return len(bl),len(pal)
LOOSE=("lamp","_sign","rod","carpet","lectern","ladder","flowers","_seat","button","lever","chain","bush","tulip","_slab","trapdoor","light")
BOOKS=[]
def text(lines,colour):
    ls=[json.dumps({"text":x},ensure_ascii=False) for x in (list(lines)+[""]*4)[:4]]
    f=lambda a:t.Compound({"messages":t.List[t.String]([t.String(x) for x in a]),"color":t.String(colour),"has_glowing_text":t.Byte(1)})
    return {"id":t.String("minecraft:sign"),"is_waxed":t.Byte(1),"front_text":f(ls),"back_text":f(['{"text":""}']*4)}
def tilt(o,yaw=0,pitch=0,roll=0):
    """world cell -> shape space: undo a rotation round o. pitch dips the +x end, yaw turns, roll leans"""
    a,b,c=(math.radians(v) for v in(yaw,pitch,roll))
    def f(x,y,z):
        x,y,z=x-o[0],y-o[1],z-o[2]
        x,z=x*math.cos(a)+z*math.sin(a),-x*math.sin(a)+z*math.cos(a)
        x,y=x*math.cos(b)-y*math.sin(b),x*math.sin(b)+y*math.cos(b)
        y,z=y*math.cos(c)-z*math.sin(c),y*math.sin(c)+z*math.cos(c)
        return x,y,z
    return f
def untilt(o,yaw=0,pitch=0,roll=0):
    a,b,c=(math.radians(v) for v in(yaw,pitch,roll))
    def f(x,y,z):
        y,z=y*math.cos(c)+z*math.sin(c),-y*math.sin(c)+z*math.cos(c)
        x,y=x*math.cos(b)+y*math.sin(b),-x*math.sin(b)+y*math.cos(b)
        x,z=x*math.cos(a)-z*math.sin(a),x*math.sin(a)+z*math.cos(a)
        return tuple(round(v) for v in(x+o[0],y+o[1],z+o[2]))
    return f
def lerp(v,tab):
    for (a,p),(b,q) in zip(tab,tab[1:]):
        if a<=v<=b: k=(v-a)/(b-a or 1); return [i+(j-i)*k for i,j in zip(p,q)]
    return None
def cyl(r,axis="y",r0=-1):
    i={"x":(1,2),"y":(0,2),"z":(0,1)}[axis]
    return lambda *q: r0<math.hypot(q[i[0]],q[i[1]])<=r
ALL={}
def place(f): ALL[f.__name__]=f; return f
def sup(y,z,h,w,e=4): return (abs(y)/h)**e+(abs(z)/w)**e<=1
CREW=("Halden Works","Shift Supervisor","T. Pugh, Terry","The Night Shift","Purser Oduya")
def dish(s,c,R,yaw,pitch,skin=WR,rim=ORG,feed=HL,k=.09):
    """a real dish: thin bowl, coloured rim, tripod and feed. yaw 0 looks along +x, negative pitch looks up"""
    T,U=tilt(c,yaw,pitch),untilt(c,yaw,pitch); b=int(R+3)
    s.solid(lambda x,y,z:math.hypot(y,z)<=R+.2 and abs(x-k*(y*y+z*z))<=.62,(c[0]-b,c[1]-b,c[2]-b,c[0]+b,c[1]+b,c[2]+b),lambda x,y,z,*n:rim if math.hypot(y,z)>R-.75 else skin,skin,T)
    f=U(R*.95,0,0)
    for a in(90,210,330): s.line(U(k*R*R,R*.8*math.sin(math.radians(a)),R*.8*math.cos(math.radians(a))),f,"minecraft:iron_bars") if R>=4 else None
    s.line(U(1,0,0),f,"create:metal_girder"); s.put(*f,feed)
# ==================================================================== EARTH ORBIT
@place
def orbit_freighter():
    """HFV Second Shift: engine block, a spine with clamped cargo, a bridge at the front and a hole in the middle"""
    s=S("orbit_freighter",71)
    # engines: four bells on a heavy block
    for sy in(-1,1):
        for sz in(-1,1):
            cy,cz=sy*3.5,sz*4
            def bell(x,y,z,cy=cy,cz=cz):
                d=math.hypot(y-cy,z-cz); R=2.1+(-x)*.38; return -6<=x<0 and d<=R and (d>R-1.25 or x>=-1)
            s.solid(bell,(-7,-9,-9,0,9,9),lambda x,y,z,*n:"minecraft:copper_block" if x==-6 else WP if x%2 else WS)
            for a in(0,1):
                for b in(0,1): s.put(-2,math.floor(cy)+a,math.floor(cz)+b,"minecraft:magma_block" if (sy,sz)==(1,1) else BLK)
    def eng(x,y,z): return 0<=x<=13 and sup(y,z,6.6-(.8 if x in(0,13) else 0),7.6-(1 if x in(0,13) else 0),5)
    def eskin(x,y,z,nx,ny,nz):
        if x in(4,9): return HZ
        if abs(y)<=0 and nz: return ORG
        if ny>0: return WR if (x+z)%5 else GRY
        if ny<0: return WPLT
        return RG if nz and 5<=x<=8 and y in(-3,-2,2,3) else WH if y>0 else GRY
    s.solid(eng,(0,-8,-9,13,8,9),eskin)
    for z in(-7,7):                                                   # radiators
        for i in range(1,7): s.box(3+i//3,0,z+(i if z>0 else -i),10-i//3,0,z+(i if z>0 else -i),TG if i%2 else "minecraft:oxidized_cut_copper")
    s.box(1,-3,-5,12,-3,5,GR); s.box(1,-2,-5,12,3,5,AIR)
    for z in(-4,4): s.box(2,-2,z-1,8,1,z+1,"tfmg:heavy_machinery_casing"); s.box(3,0,z-1,7,0,z+1,"tfmg:large_coil"); s.box(2,2,z,8,2,z,"tfmg:industrial_pipe")
    for x in(3,7,11): s.put(x,4,0,HL)
    s.box(6,-2,0,6,-2,0,"create:industrial_iron_block"); s.loot(6,-1,0,"space_orbit_freighter"); s.loot(11,-2,-4,"space_orbit_freighter")
    s.sign(12,0,-2,"west",["ENGINE 3 IS","NOT A HEATER","stop drying","socks on it"])
    # spine
    for x in range(13,43):
        for y in range(-2,3):
            for z in range(-2,3):
                e=max(abs(y),abs(z))==2; c=abs(y)==2 and abs(z)==2
                s.put(x,y,z,(HP if c else FG if y==0 and x%6 in(2,3) else GR if y==-2 else HL if y==2 and z==0 and x%6==0 else TS) if e else AIR)
        if x%7==0:
            for y in range(-5,6):
                for z in range(-5,6):
                    if max(abs(y),abs(z))==5 or (min(abs(y),abs(z))==0 and max(abs(y),abs(z))>2): s.put(x,y,z,"tfmg:steel_truss" if max(abs(y),abs(z))==5 and (y+z)%2 else "create:industrial_iron_block")
    cols=["orange","light_blue","white","lime","red","yellow","cyan","gray"]; k=0
    def crate(x,y,z,c,op=False):
        """7 x 5 x 5 container: corner posts, ribbed sides, doors"""
        for a in range(6):
            for b in range(5):
                for d in range(5):
                    e=(a in(0,5))+(b in(0,4))+(d in(0,4))
                    if not e: s.put(x+a,y+b,z+d,AIR); continue
                    if op and a==5 and b in(1,2,3) and d in(1,2,3): s.put(x+a,y+b,z+d,AIR); continue
                    s.put(x+a,y+b,z+d,"create:industrial_iron_block" if e>1 else rw(c+"_plated") if (a%2 or a in(0,5)) else rw(c+"_riveted"))
    for i,x in enumerate((15,22,29,36)):
        for j,(y,z) in enumerate(((3,-2),(-7,-2),(-2,3),(-2,-7))):
            if (i,j) in((1,0),(2,2),(1,2),(2,0),(3,1)): continue
            crate(x,y,z,cols[(i*3+j)%8],(i,j)==(3,2)); k+=1
    s.loot(37,-1,5,"space_orbit_freighter"); s.put(38,-1,5,"industrialdeco:pallet") ; s.box(37,0,4,37,0,4,"minecraft:orange_concrete")
    # bridge: a blunt wedge with a window band
    prof=[(43,(5.4,6.4)),(50,(5.4,6.4)),(54,(4.2,5)),(58,(2.4,3.2))]
    def head(x,y,z):
        q=lerp(x,prof); 
        if not q: return False
        h,b=q; return sup(y+(x-50)*.22*(x>50),z,h,b,3.4)
    def hskin(x,y,z,nx,ny,nz):
        if 1<=y<=2 and x>=49 and not (z in(-5,5) and x%4==0): return HG if x>50 else TGL
        if y==0 and (nz or x>54): return ORG
        if x in(43,44): return HZ if y<3 else WR
        if ny<0: return WPLT
        return NINE if nz and y==-2 and 46<=x<=47 else WH if y>0 else GRY
    s.solid(head,(43,-7,-8,58,7,8),hskin)
    s.box(43,-1,-1,43,1,1,AIR); s.box(44,-3,-4,54,-3,4,P)
    for x in range(44,55):
        for z in range(-4,5):
            if s.at(x,-2,z)==AIR and x>=51 and abs(z)<=3 and x==52: s.put(x,-2,z,"sta:annunciator_panel",facing="west")
    for z in(-2,0,2): s.put(50,-2,z,"create:orange_seat")
    s.put(51,-2,0,"northstar:computer_rack"); s.put(47,3,0,HL); s.put(47,3,-3,HL); s.put(47,3,3,HL)
    s.loot(45,-2,4,"space_orbit_freighter"); s.loot(45,-2,-4,"space_orbit_freighter")
    s.book(48,-2,3,"west","Log of the Second Shift","Purser Oduya",["Day 1. Cargo for Revision 7: 40 tonnes of cooling fins, 12 crates of tea, one very small sun, unlit.","Day 9. Somebody asked how you cool a sun in space when there is no air. Nobody has spoken since.","Day 12. Terry has worked it out. You don't. A vacuum is a thermos. We are delivering a kettle to a thermos.","Day 13. Turned round. The front of the ship turned round. The back is still thinking about it."])
    for x,y,z in((50,6,0),): s.box(x,y,z,x,y+3,z,"minecraft:lightning_rod",facing="up"); s.put(x-1,y,z,"tfmg:aluminum_frame")
    for z in(-6,6): s.put(46,4,z,HL)
    # the hole
    s.bite(27,1,1,5.2,1.1)
    for a in range(16):
        x,y,z=s.r.randint(18,36),s.r.randint(-9,11),s.r.randint(4,12)
        s.put(x,y,z,s.r.choice([RP,TS,"tfmg:steel_truss",GRY,WH,"create:industrial_iron_block"]))
        if a%3==0: s.put(x+1,y,z,RP)
    crate(25,9,4,"pink",True); s.loot(26,10,6,"space_orbit_freighter")
    s.wear(.05,{WH:GRY,WR:GRY,GRY:RP,TS:RP,HL:RP,ORG:RED})
    return s
@place
def orbit_yard():
    """a dry dock made of square frames, a half eaten ship inside it, neat cubes of scrap and a small rude office"""
    s=S("orbit_yard",72)
    def beam(x0,y0,z0,x1,y1,z1,n="tfmg:steel_frame",c="create:industrial_iron_block"):
        s.box(x0,y0,z0,x1,y1,z1,lambda x,y,z:c if (x-x0+y-y0+z-z0)%4==0 else n)
    for x in(0,12,24,36):
        for z in(-11,11): beam(x,-9,z,x,11,z); beam(x,-9,z+(1 if z<0 else -1),x,-9,z+(1 if z<0 else -1))
        beam(x,11,-11,x,11,11); beam(x,-9,-11,x,-9,11)
        for z in(-11,11):
            for i in(1,2,3): s.put(x,10-i+1,z-(1 if z>0 else -1)*(4-i),"tfmg:steel_truss")
        s.put(x,12,-11,HL); s.put(x,12,11,HL); s.put(x,10,0,HL)
    for z in(-11,11): beam(0,11,z,36,11,z); beam(0,-9,z,36,-9,z)
    s.box(0,-8,10,36,-8,10,"tfmg:factory_floor"); s.box(0,-8,-10,36,-8,-10,"tfmg:factory_floor"); s.box(0,-9,-10,36,-9,-10,GR); s.box(0,-9,10,36,-9,10,GR)
    # the victim: hull plates on the front half, only ribs on the back half
    prof=[(3,(4.6,5.4)),(10,(5.6,6.6)),(24,(5.6,6.6)),(32,(3.6,4.4)),(35,(1.6,2.2))]
    def hull(x,y,z): q=lerp(x,prof); return bool(q) and sup(y,z,q[0],q[1],2.6)
    def sk(x,y,z,nx,ny,nz):
        cut=20+math.sin(y*.8)*2+math.cos(z)*1.5
        if x>cut: return HG if y in(1,2) and x>28 else RED if y in(-1,0) else GRY if y>0 else BLK
        if int(x)%4==0: return "create:industrial_iron_block"
        if y<-3.6: return RP if (x*7+z)%3 else None
        return "tfmg:steel_truss" if abs(y)<1 and nz else None
    s.solid(hull,(2,-8,-9,35,8,9),sk,lambda x,y,z:None)
    s.box(5,-2,-1,26,-2,1,GR); s.box(8,-1,0,8,-1,0,"northstar:combustion_engine"); s.box(5,-1,-1,6,0,1,"tfmg:turbine_engine",facing="east"); s.loot(24,-1,0,"space_orbit_yard"); s.loot(29,-1,0,"space_orbit_yard"); s.put(29,-2,0,GR); s.put(28,-2,0,GR); s.put(27,-2,0,GR)
    # travelling crane with a claw holding an engine bell
    s.box(15,12,-11,17,12,11,lambda x,y,z:HZ if x!=16 else "create:metal_girder"); s.room(14,12,1,18,15,5,ORG,P,P); s.box(14,13,2,14,14,4,HG); s.box(18,13,2,18,14,4,HG); s.box(15,13,2,17,14,4,AIR); s.put(16,14,3,HL)
    s.box(16,7,-7,16,11,-7,"minecraft:chain",axis="y"); s.solid(cyl(2.6),(13,4,-10,19,6,-4),WP,AIR,lambda x,y,z:(x-16,y,z+7)); s.put(16,6,-7,"minecraft:iron_block")
    # sorted scrap: cubes, very tidy, on trays
    pal=[(RP,RG,"create:weathered_iron_block"),("minecraft:oxidized_cut_copper","minecraft:weathered_cut_copper","minecraft:copper_block"),(TS,TG,TB),(ORG,WH,GRY)]
    for i in range(4):
        x=3+i*9; s.box(x-1,-9,12,x+5,-9,18,"tfmg:factory_floor"); s.box(x-1,-8,18,x+5,-8,18,HZ)
        s.box(x,-8,13,x+3,-5-(i==2),16,lambda *q:s.r.choice(pal[i])); s.put(x+4,-8,14,pal[i][0]); s.put(x+4,-8,16,pal[i][1])
        s.sign(x+1,-6,12,"north",[["RUST"],["COPPERISH"],["THE GOOD","STUFF"],["PAINTED","(sentimental)"]][i])
    s.loot(8,-8,16,"space_orbit_yard"); s.loot(26,-8,16,"space_orbit_yard")
    # office: a cargo container with a window and a till
    s.room(10,-9,-21,22,-4,-13,rw("yellow_plated"),P,rw("yellow_riveted")); s.box(12,-7,-13,16,-6,-13,HG); s.box(19,-8,-13,19,-7,-13,AIR); s.box(18,-9,-12,20,-9,-11,GR); s.box(10,-6,-20,10,-6,-14,ORG); s.box(22,-6,-20,22,-6,-14,ORG)
    s.box(11,-4,-13,21,-4,-13,HZ); s.box(12,-8,-16,16,-8,-16,"create:railway_casing"); s.put(14,-8,-18,"create:red_seat"); s.put(13,-7,-16,"minecraft:bell",attachment="floor",facing="north"); s.put(12,-5,-17,HL); s.put(19,-5,-17,HL)
    s.loot(21,-8,-20,"space_orbit_yard"); s.loot(20,-8,-20,"space_orbit_yard"); s.box(11,-8,-20,13,-7,-20,"minecraft:iron_bars")
    s.sign(17,-6,-12,"south",["CASH","FOR HULLS","no questions","no refunds"],"yellow")
    s.book(16,-8,-19,"south","Yard Ledger","Big Maureen",["Bought: one orbital station, slightly used. Seller: a Mr. Halden. Condition: 'warm'.","Bought: his other station. Same Mr. Halden. Condition: 'very warm'.","He says Revision 7 worked for nine seconds. I say a toaster works for nine seconds.","Sold: 1 cooling fin, to a man who wanted it as a table.","If found, this ledger is a work of fiction."])
    # a tug, parked badly
    f=(-9,2,3)
    s.solid(lambda x,y,z:sup(y,z,2.6,2.6,3) and -3<=x<=3,(-13,-2,-1,-5,6,7),lambda x,y,z,nx,ny,nz:HG if x>=2 and y>=0 else HZ if x==0 else ORG if y>0 else GRY,AIR,lambda x,y,z:(x-f[0],y-f[1],z-f[2]))
    for z in(0,6): s.box(-14,1,z,-11,2,z,WPL,axis="x"); s.put(-15,1,z,"minecraft:magma_block"); s.put(-15,2,z,"minecraft:copper_block")
    s.box(-5,1,3,-3,1,3,"create:metal_girder"); s.box(-3,0,3,-3,2,3,"minecraft:iron_block"); s.loot(-9,0,3,"space_orbit_yard")
    s.wear(.06,{HZ:HC,GRY:RP,BLK:RP,"tfmg:steel_frame":RG}); return s
@place
def orbit_ring():
    """a ring you can walk right round, four spokes and a hub. One piece is missing and so is everybody"""
    s=S("orbit_ring",73); R=17
    def tor(x,y,z): d=math.hypot(x,z)-R; return sup(y,d,3.2,3.6,2.8)
    def sk(x,y,z,nx,ny,nz):
        a=(math.degrees(math.atan2(z,x))+360)%360; o=math.hypot(x,z)-R; rib=a%22.5<3.4
        if rib: return HP if y<2 else "create:industrial_iron_block"
        if y>=3: return HG if abs(o)<=1.6 else WR
        if y in(0,1) and o>2.4: return TGL if a%22.5>7 else WH
        if y in(0,1) and o<-2.4: return HG if a%22.5>9 else WH
        if y<=-3: return P
        return ORG if y==-1 else WH if y>1 else GRY
    s.solid(tor,(-22,-4,-22,22,4,22),sk)
    for x in range(-21,22):
        for z in range(-21,22):
            o=math.hypot(x,z)-R; a=(math.degrees(math.atan2(z,x))+360)%360
            if abs(o)<=2.7 and s.at(x,-2,z)==AIR:
                park=100<a<165; s.put(x,-2,z,("minecraft:coarse_dirt" if s.r.random()<.6 else "minecraft:podzol") if park and abs(o)>.9 else "minecraft:smooth_quartz" if abs(o)<1 else "minecraft:cyan_terracotta" if (x+z)%2 else "minecraft:light_gray_concrete")
                if park and abs(o)>1.2 and s.r.random()<.4: s.put(x,-1,z,"minecraft:dead_bush")
            if abs(o)<.6 and int(a)%12==0: s.put(x,-2,z,"minecraft:sea_lantern")
    for d in((1,0),(-1,0),(0,1),(0,-1)):                                # spokes
        for i in range(4,16):
            for y in range(-2,3):
                for o in range(-2,3):
                    x,z=d[0]*i+(o if d[1] else 0),d[1]*i+(o if d[0] else 0); e=max(abs(y),abs(o))==2
                    if i>=14 and not e: s.put(x,y,z,AIR) if y>-2 else None
                    elif i<14: s.put(x,y,z,(HP if abs(y)==2 and abs(o)==2 else GR if y==-2 else HG if abs(o)==2 and y==0 and i%4 in(1,2) else HL if y==2 and i%5==0 and o==0 else TS) if e else AIR)
        for i in(13,14,15):
            for y in(-1,0,1):
                for o in(-1,0,1): s.put(d[0]*i+(o if d[1] else 0),y,d[1]*i+(o if d[0] else 0),AIR)
    s.solid(lambda x,y,z:math.hypot(x,z)<=5.4 and -5<=y<=6-(math.hypot(x,z)>4)*1,(-6,-5,-6,6,6,6),lambda x,y,z,nx,ny,nz:HG if y==6 else HZ if y in(-4,) else ORG if y==4 else GRY if y<-2 else WH)
    for d in((1,0),(-1,0),(0,1),(0,-1)):
        for i in(4,5):
            for y in(-1,0,1):
                for o in(-1,0,1): s.put(d[0]*i+(o if d[1] else 0),y,d[1]*i+(o if d[0] else 0),AIR)
    s.box(-4,-2,-4,4,-2,4,lambda x,y,z:(GR if math.hypot(x,z)>1.6 else HL) if math.hypot(x,z)<=4.6 else None)
    s.box(0,7,0,0,14,0,TPL,axis="y"); s.box(-1,9,0,1,9,0,"tfmg:aluminum_frame"); s.box(0,9,-1,0,9,1,"tfmg:aluminum_frame"); s.put(0,15,0,HL)
    for sx in(-1,1):                                                      # solar wings on the mast
        for i in range(2,13): s.box(sx*i,12,-2,sx*i,12,2,"tfmg:steel_frame" if i%4==2 else "minecraft:daylight_detector")
        s.box(sx,12,0,sx*12,12,0,TPL,axis="x")
    # docking port under the hub
    s.solid(cyl(2.6),(-3,-9,-3,3,-6,3),lambda x,y,z,*n:HZ if y==-9 else GRY,AIR); s.box(-1,-9,-1,1,-3,1,AIR); s.box(0,-9,-1,0,-3,-1,"minecraft:ladder",facing="south"); s.box(-1,-9,-2,1,-3,-2,TS); s.put(0,-2,-1,"minecraft:ladder",facing="south"); s.box(0,-3,-1,0,-3,-1,"minecraft:ladder",facing="south")
    # rooms
    def at(a,o,y): return round(math.cos(math.radians(a))*(R+o)),y,round(math.sin(math.radians(a))*(R+o))
    for a in(20,32,44,56,68): s.put(*at(a,1.9,-1),"create:blue_seat"); s.put(*at(a+5,2.2,-1),"minecraft:bookshelf"); s.put(*at(a+5,2.2,0),"minecraft:potted_dead_bush")
    for a in(195,207,219,231): s.put(*at(a,1.6,-1),"minecraft:smooth_quartz_slab",type="top"); s.put(*at(a+4,1.6,-1),"create:orange_seat"); s.put(*at(a,-1.8,-1),"create:cardboard_block")
    for a in(300,322,340): s.put(*at(a,1.8,-1),"northstar:computer_rack"); s.put(*at(a,-1.9,-1),"northstar:oxygen_filler" if a==322 else "sta:readout_screen",**({} if a==322 else {"facing":"north"}))
    for a in(38,62,213,310,140): s.loot(*at(a,-1.6,-1),"space_orbit_ring")
    s.loot(3,-1,3,"space_orbit_ring")
    s.book(-3,-1,3,"north","Residents' Newsletter 14","Ring Committee",["RING ROAD NEWS. Will whoever keeps lapping everyone at 3am please buy quieter shoes.","GARDEN CLUB: the grass has died. The committee thanks both of the plants that tried.","SAFETY: from Tuesday the sun next door, Revision 7, will be switched on. Please draw your curtains.","WEDNESDAY: please draw your curtains MORE.","THURSDAY: the committee is moving to the Moon. Lock up, would you?"])
    s.bite(round(R*math.cos(math.radians(262))),1,round(R*math.sin(math.radians(262))),5,1.2)
    for i in range(10): s.put(s.r.randint(-8,5),s.r.randint(-3,5),-s.r.randint(21,26),s.r.choice([WH,GRY,TGL,RP,ORG]))
    s.wear(.05,{WH:GRY,WR:GRY,GRY:RP,HL:RP,HG:FG}); return s
# ==================================================================== THE MOON
MSD,MST,MDS="northstar:moon_sand","northstar:moon_stone","northstar:moon_deep_stone"
def capsule(s,x0,x1,cy,cz,r,skin,axis="x"):
    """a lying tank with round ends"""
    f=lambda x,y,z:(max(0,x0+r*.6-x,x-(x1-r*.6)))**2*2.2+(y-cy)**2+(z-cz)**2<=(r+.3)**2
    g=f if axis=="x" else lambda x,y,z:f(z,y,x)
    cy0,cy1=int(cy-r-1),int(cy+r+1); s.solid(g,(x0-1,cy0,cz-r-1,x1+1,cy1,cz+r+1) if axis=="x" else (cz-r-1,cy0,x0-1,cz+r+1,cy1,x1+1),skin)
@place
def moon_outpost():
    """helium outpost: landing pad, glass dome, three tanks and a regolith crawler with a bucket wheel as tall as a house"""
    s=S("moon_outpost",11); g=lambda x,z:MSD if s.r.random()<.8 else MST
    # pad
    for x in range(-7,8):
        for z in range(-7,8):
            d=math.hypot(x,z)
            if d<=7.4: s.put(x,0,z,HZ if 5.6<d<=6.6 else GR if d>6.6 else NINE if x==0 and z==0 else "minecraft:light_gray_concrete" if (abs(x)<=1)!=(abs(z)<=1) and d<4.6 else "minecraft:gray_concrete")
    for a in range(0,360,45): s.put(round(8*math.cos(math.radians(a))),1,round(8*math.sin(math.radians(a))),HL)
    s.box(7,0,-1,14,0,1,"tfmg:factory_floor")
    # dome
    cx,cz=20,0
    def dsk(x,y,z,nx,ny,nz):
        a=(math.degrees(math.atan2(z-cz,x-cx))+360)%60
        return "create:industrial_iron_block" if a<8 else WR if y==1 else HG
    s.solid(lambda x,y,z:math.hypot(x-cx,z-cz,y*1.05-.6)<=7.4 and y>=0,(12,0,-8,28,8,8),lambda x,y,z,nx,ny,nz:P if y==0 else dsk(x,y,z,nx,ny,nz))
    s.box(cx,8,cz,cx,10,cz,"minecraft:lightning_rod",facing="up")
    for x in range(14,27):
        for z in range(-6,7):
            if math.hypot(x-cx,z-cz)<6.4: s.put(x,0,z,"tfmg:factory_floor" if math.hypot(x-cx,z-cz)<2 else P if (x+z)%2 else PN)
    s.room(11,0,-2,15,4,2,lambda x,y,z:HZ if x==11 else WH,GR,WR); s.box(11,1,0,11,2,0,AIR); s.box(15,1,-1,15,3,1,AIR); s.box(14,1,-1,14,3,1,AIR); s.put(13,3,0,HL); s.put(12,3,0,AIR)
    s.sign(10,3,-1,"west",["OUTPOST 3","helium & teas","WIPE FEET","(it is fatal)"])
    for z in(-4,-2,2,4): s.put(23,1,z,"create:white_seat"); s.put(24,1,z,"industrialdeco:pallet")
    s.put(20,1,0,"create:industrial_iron_block"); s.put(20,2,0,"bottledsun:works_lamp"); s.put(18,1,-4,"northstar:oxygen_filler"); s.put(17,1,-4,"northstar:computer_rack"); s.put(17,1,4,"minecraft:furnace",facing="north"); s.put(18,1,4,"minecraft:smooth_quartz_slab",type="top")
    s.loot(24,1,0,"space_moon_outpost"); s.loot(19,1,5,"space_moon_outpost")
    s.book(21,1,-5,"south","Outpost 3 Rota","Mine Foreman Ek",["We dig up the Moon, crush it, and keep the bit that floats away. It is a strange job.","Helium for Revision 7: 900 cans. Helium for balloons at my birthday: 1 can. Head Office noticed the 1.","The observatory over the hill has gone quiet. They buried it. The people were not in it. I checked twice.","If you are reading this, the crawler still works. The brakes are a different subject."])
    # tanks on cradles
    for i,z in enumerate((13,19,25)):
        capsule(s,12,24,4,z,2,lambda x,y,q,nx,ny,nz,z=z:ORG if x in(16,20) else HL if y==6 and x==18 else WR if (x+y)%3 else WH)
        for x in(14,22): s.box(x,0,z-2,x,1,z+2,"create:industrial_iron_block"); s.put(x,2,z-2,"tfmg:steel_truss"); s.put(x,2,z+2,"tfmg:steel_truss")
        s.box(10,1,z,10,4,z,"tfmg:industrial_pipe"); s.put(11,4,z,"minecraft:copper_block")
    s.box(10,1,12,10,1,26,"tfmg:heavy_machinery_casing"); s.loot(18,1,16,"space_moon_outpost"); s.box(17,0,16,19,0,16,P)
    s.box(20,0,8,20,0,12,GR); s.box(9,0,8,9,0,27,P)
    # crawler: body on tracks, cab, boom, bucket wheel
    bx,bz=-18,18
    for z in(-4,4):
        s.solid(lambda x,y,q:abs(q-z)<=1 and abs(x)<=8 and 0<=y<=3 and not (y in(0,3) and abs(x)>6.5),(bx-9,1,bz-6,bx+9,5,bz+6),lambda x,y,q,nx,ny,nz:BLK if y in(0,3) or abs(x)>7 else "minecraft:polished_blackstone" if int(x)%3 else TPL,"minecraft:black_concrete",lambda x,y,q:(x-bx,y-1,q-bz))
    s.box(bx-6,3,bz-5,bx+6,4,bz+5,lambda x,y,z:HZ if x in(bx-6,bx+6) or z in(bz-5,bz+5) else "create:industrial_iron_block")
    s.room(bx-6,5,bz-4,bx+1,9,bz+4,lambda x,y,z:RG if y in(6,7) and z in(bz-4,bz+4) and x%4<2 else ORG if y==8 else rw("yellow_plated"),P,rw("yellow_riveted"))
    s.box(bx+1,6,bz-1,bx+1,7,bz-1,AIR); s.put(bx-3,8,bz,HL); s.box(bx-5,6,bz-2,bx-3,7,bz+2,"tfmg:large_coil"); s.put(bx-4,6,bz+3,"northstar:combustion_engine"); s.loot(bx,6,bz+3,"space_moon_outpost"); s.box(bx-5,10,bz-2,bx-5,13,bz-2,"tfmg:metal_smokestack"); s.box(bx-5,10,bz+2,bx-5,12,bz+2,"tfmg:metal_smokestack")
    s.room(bx+2,5,bz+1,bx+6,9,bz+5,lambda x,y,z:HG if y in(7,8) and not (x in(bx+2,bx+6) and z in(bz+1,bz+5)) else ORG,P,WR); s.box(bx+2,6,bz+3,bx+2,7,bz+3,AIR); s.put(bx+4,6,bz+3,"create:orange_seat"); s.put(bx+5,6,bz+3,"sta:annunciator_panel",facing="west"); s.put(bx+4,8,bz+2,HL)
    s.line((bx+5,6,bz-2),(bx+17,9,bz-2),"create:metal_girder"); s.line((bx+5,8,bz-2),(bx+17,10,bz-2),"tfmg:steel_truss"); s.line((bx+5,5,bz-2),(bx+17,8,bz-2),HZ)
    s.line((bx-1,10,bz-2),(bx+16,14,bz-2),"minecraft:iron_bars"); s.box(bx+16,10,bz-2,bx+16,14,bz-2,"create:industrial_iron_block")
    wx,wy,wz=bx+20,6,bz-2
    for x in range(-7,8):
        for y in range(-6,7):
            d=math.hypot(x,y); a=math.degrees(math.atan2(y,x))%45
            if wy+y<0: continue
            if 4.4<d<=5.5: s.box(wx+x,wy+y,wz-1,wx+x,wy+y,wz+1,"create:industrial_iron_block")
            elif d<1.6: s.box(wx+x,wy+y,wz-1,wx+x,wy+y,wz+1,HZ)
            elif d<4.6 and (a<13 or a>32) : s.put(wx+x,wy+y,wz,TPL)
            elif 5.5<d<=6.7 and a<20: s.box(wx+x,wy+y,wz-1,wx+x,wy+y,wz+1,ORG)
    s.heap(wx+5,wz+1,5,6,4,MSD); s.box(wx-6,0,wz-3,wx+4,0,wz+3,MDS)
    for z in(bz-4,bz+4): s.box(bx-24,0,z-1,bx-9,0,z+1,lambda x,y,q:"minecraft:gravel" if x%2 else MSD)
    s.line((bx-7,3,bz),(bx-7,3,bz),HZ)
    # mast
    s.box(4,0,-14,6,0,-12,P); s.box(5,1,-13,5,15,-13,"tfmg:steel_truss"); s.box(4,1,-13,6,4,-13,"tfmg:steel_frame"); s.put(5,16,-13,HL)
    dish(s,(5,13,-11),4,-90,-25)
    s.heap(27,14,4,6,2,MSD); s.heap(-9,-4,4,4,1.6,MSD); s.wear(.05,{WH:GRY,HZ:HC,P:RP}); return s
@place
def moon_observatory():
    """buried observatory: only the slit and the barrel of the telescope stick out. y=13 is the ground line. The cellar holds a model with one ball missing"""
    s=S("moon_observatory",12); G=13; R=10
    slit=lambda x,z:abs(z)<=1 and x>=-1
    def dome(x,y,z,nx,ny,nz):
        d=y-4
        if y>=6 and slit(x,z): return AIR
        if nx==0 and nz==0 and ny<0: return MDS
        if y>=G-1: return "minecraft:oxidized_cut_copper" if (round(math.degrees(math.atan2(z,x)))%30)>6 else "minecraft:copper_block"
        return "northstar:moon_stone_bricks" if (x*3+y*5+z)%7 else "northstar:chiseled_moon_stone"
    s.solid(lambda x,y,z:math.hypot(x,y-5.5,z)<=R+.3 and y>=2,(-11,2,-11,11,17,11),dome)
    # star floor
    st=[(-4,-3),(-2,-5),(1,-4),(3,-2),(5,1),(2,4),(-1,5)]
    for x in range(-10,11):
        for z in range(-10,11):
            if s.at(x,3,z)==AIR or s.at(x,2,z): s.put(x,2,z,("bottledsun:hull_light" if (x,z) in st else "minecraft:polished_blackstone" if (x,z)==(-5,2) else "create:cut_asurine_bricks" if math.hypot(x,z)<7 else "northstar:polished_moon_stone")) if math.hypot(x,z)<=9.2 else None
    # gallery
    for x in range(-10,11):
        for z in range(-10,11):
            d=math.hypot(x,z)
            if 6.6<=d<=8.9 and s.at(x,7,z)==AIR and not slit(x,z): s.put(x,7,z,GR)
            if 6.0<=d<6.9 and s.at(x,8,z)==AIR and s.at(x,7,z)==GR: s.put(x,8,z,"minecraft:iron_bars")
    s.box(-8,3,0,-8,7,0,"minecraft:ladder",facing="east"); s.box(-9,3,0,-9,7,0,"northstar:moon_stone_bricks"); s.put(-7,8,0,AIR)
    # the telescope: a fat barrel at 45 degrees on a fork
    for z in(-3,3): s.box(-2,3,z,2,3,z,"create:industrial_iron_block"); s.box(-1,4,z,1,6,z,TS); s.box(0,4,z,0,8,z,HZ)
    s.solid(lambda x,y,z:-7<=x<=16 and math.hypot(y,z)<=(1.6 if x<-3 else 2.5 if x<14 else 2.9),(-9,2,-4,16,24,4),lambda x,y,z,nx,ny,nz:("minecraft:tinted_glass" if x>14.6 and math.hypot(y,z)<2.2 else "create:brass_block" if x<-6 else ORG if abs(x-3)<1 or x>14 or abs(x-10)<.6 else WR if x>-3 else WH),AIR,tilt((0,7.5,0),pitch=-50))
    s.put(-5,3,0,"create:orange_seat"); s.put(-5,3,2,"northstar:astronomy_table"); s.put(4,3,-6,"northstar:computer_rack"); s.put(5,3,-6,"northstar:computer_rack"); s.put(6,3,-5,"sta:readout_screen",facing="west"); s.put(3,3,6,"northstar:telescope"); s.loot(-3,3,-7,"space_moon_observatory"); s.loot(-2,3,7,"space_moon_observatory"); s.loot(7,8,4,"space_moon_observatory")
    for a in range(0,360,60): s.put(round(7.6*math.cos(math.radians(a+20))),3,round(7.6*math.sin(math.radians(a+20))),"northstar:glowstone_lamp")
    s.book(-5,3,-3,"east","Night Notes, Obs. 1","Dr. Imre Vass",["Night 1. Counted the stars that Halden made. There are seven. None of them are lit.","They hang in the dark in a row, like bulbs in a cupboard. One for each revision so far.","Night 4. There is a gap at the end of the row. It is exactly the size of number eight.","Night 5. Head Office says stop looking up. They are sending bulldozers to help me stop.","Night 6. They have buried the building. The telescope still pokes out. Nobody told them how telescopes work."])
    # cellar with the model
    s.room(-5,-4,-5,5,1,5,MDS,"northstar:polished_moon_stone",MDS)
    s.box(-7,-4,-1,-6,2,1,MDS); s.box(-6,-3,0,-6,2,0,"minecraft:ladder",facing="west"); s.box(-7,-3,0,-7,2,0,AIR); s.put(-6,2,0,"minecraft:iron_trapdoor",half="top",facing="west"); s.box(-5,-3,0,-5,-2,0,AIR)
    s.box(-6,-3,0,-6,2,0,AIR); s.box(-7,-3,0,-7,1,0,"minecraft:ladder",facing="east"); s.box(-8,-4,-1,-8,2,1,MDS); s.put(-7,2,0,"minecraft:iron_trapdoor",half="top",facing="west"); s.put(-6,2,0,"northstar:polished_moon_stone")
    for i in range(8):
        a=math.radians(200+i*40); x,z=round(3.3*math.cos(a)),round(3.3*math.sin(a)); s.put(x,-3,z,"minecraft:end_rod",facing="up"); s.put(x,-2,z,"minecraft:polished_blackstone" if i<7 else "minecraft:light_gray_stained_glass")
    s.put(0,-3,0,"minecraft:chiseled_polished_blackstone"); s.put(0,0,0,HL); s.loot(4,-3,4,"space_moon_observatory"); s.sign(1,-3,0,"east",["SEVEN","and room for","one more"],"light_blue")
    # entrance hut and buried stair: hut on the surface, ladder down to the gallery
    s.box(-13,3,-2,-10,12,2,lambda x,y,z:MDS if x in(-13,-10) or z in(-2,2) else AIR)
    s.box(-13,7,-1,-11,7,1,GR); s.box(-10,8,-1,-9,9,1,AIR); s.box(-9,7,-1,-9,7,1,GR); s.box(-12,8,0,-12,13,0,"minecraft:ladder",facing="east"); s.box(-13,3,-2,-10,6,2,MDS)
    s.room(-14,G,-3,-9,G+4,3,lambda x,y,z:HG if y==G+2 and z in(-3,3) else P,GR,PN); s.box(-9,G+1,0,-9,G+2,0,AIR); s.put(-12,G,0,"minecraft:ladder",facing="east"); s.put(-11,G+3,0,HL); s.loot(-10,G+1,2,"space_moon_observatory")
    s.sign(-8,G+3,0,"east",["OBSERVATORY","closed","nothing up","there. go home"])
    for x in range(-17,18):
        for z in range(-15,16):
            d=math.hypot(x,z)
            if d<=15.5:
                top=G+int(round(max(0,3.2*(1-(d/15)**2)-s.r.random()*.6)))
                for y in range(G-4,top+1):
                    if (x,y,z) in s.g or (slit(x,z) and x<12 and y>G-1 and d<11): continue
                    if -9<=x<=-6 and abs(z)<=1 and y>G: continue
                    if d>=R or y>=G-1: s.put(x,y,z,MSD if y>=top-1 else MST)
    s.wear(.05,{P:RP,HG:FG},lambda x,y,z:y>=G); return s
@place
def moon_freighter():
    """HFV This Way Up: came down nose first, broke in two, spilled its cargo"""
    s=S("moon_freighter",13)
    bow=[(-9,(5,6)),(4,(5,6)),(10,(4,4.8)),(15,(2,2.6))]; stern=[(-13,(4.4,5.6)),(-10,(5.2,6.4)),(11,(5.2,6.4))]
    def skin(prof,front):
        def f(x,y,z,nx,ny,nz):
            if front and 1<=y<=2.6 and x>8: return HG
            if int(round(x))%9==0: return HZ
            if abs(y)<.6 and abs(nz): return ORG
            if ny<0 or y<-3: return BLK if (int(x)+int(z))%4 else GRY
            return WR if y>3 else WH
        return f
    # stern, sitting level but leaning
    tb=dict(o=(-15,5,0),yaw=8,pitch=-6,roll=9); T=tilt(**tb); U=untilt(**tb)
    s.solid(lambda x,y,z:(lambda q:bool(q) and sup(y,z,q[0],q[1],4))(lerp(x,stern)),(-32,1,-12,1,16,12),skin(stern,False),lambda x,y,z:GR if -3.2<y<=-2.2 else AIR,T)
    for z in(-3,3):
        s.solid(lambda x,y,q,z=z:-17<=x<-12 and math.hypot(y,q-z)<=1.7+(-12-x)*.35 and (math.hypot(y,q-z)>.6+(-12-x)*.35 or x>-13.5),(-36,0,-12,-22,14,12),lambda x,y,q,*n:"minecraft:copper_block" if x<-16 else WP,AIR,T)
    s.solid(lambda x,y,z:-12<=x<=-6 and abs(z)<=.6 and 4<=y<=9+(-x-6)*.5-3,(-32,6,-8,-15,20,8),ORG,ORG,T)            # tail fin
    s.solid(lambda x,y,z:-12<=x<=-5 and abs(y)<=.6 and 5<=abs(z)<=12+(x+5)*.6,(-32,1,-16,-15,12,16),GRY,GRY,T)
    # bow, dug in and rolled the other way
    ta=dict(o=(15,4,3),yaw=-14,pitch=17,roll=-12); T2=tilt(**ta); U2=untilt(**ta)
    s.solid(lambda x,y,z:(lambda q:bool(q) and sup(y,z,q[0],q[1],3.4))(lerp(x,bow)),(2,-1,-10,33,18,16),skin(bow,True),lambda x,y,z:GR if -3<y<=-2 else AIR,T2)
    # torn ends: open them up and leave ribs
    for k in list(s.g):
        x,y,z=k; q=T(x,y,z); q2=T2(x,y,z)
        if x<2 and q[0]>7.5+math.sin(y*1.7)*1.8+math.cos(z*1.3)*1.6 and s.g[k][0]!=AIR: s.g[k]=(("create:industrial_iron_block",()) if int(round(q[0]))%3==0 and s.r.random()<.7 else (AIR,()))
        elif x>=2 and q2[0]<-5.5+math.sin(y*1.3)*1.8+math.cos(z*1.9)*1.6 and s.g[k][0]!=AIR: s.g[k]=(("create:industrial_iron_block",()) if int(round(q2[0]))%3==0 and s.r.random()<.7 else (AIR,()))
    # inside
    for q,m,p in(((-9,-2,0),"tfmg:heavy_machinery_casing",{}),((-9,-1,0),"tfmg:large_coil",{}),((-9,-2,2),"tfmg:turbine_engine",{"facing":"east"}),((-9,-2,-2),"tfmg:turbine_engine",{"facing":"east"}),((-4,3,0),HL,{}),((3,3,0),HL,{})): s.put(*U(*q),m,**p)
    for q in((-6,-2,3),(-1,-2,-4),(3,-2,4)): s.loot(*U(*q),"space_moon_freighter")
    for q,m,p in(((9,-1,1),"create:orange_seat",{}),((9,-1,-1),"create:orange_seat",{}),((11,-1,0),"northstar:computer_rack",{}),((5,3,0),HL,{})): s.put(*U2(*q),m,**p)
    for q in((2,-1,3),(6,-1,-3)): s.loot(*U2(*q),"space_moon_freighter")
    a=U2(4,-1,3); s.book(*a,"west","Cargo Manifest","Second Mate Lund",["40 cooling fins. 12 pallets of glass. 1 crate marked THIS WAY UP.","The Moon has a great deal of 'up'. We followed the arrow. It pointed at the ground eventually.","Everyone is fine. We walked to Outpost 3. The kettle did not make it.","Please return the fins to Revision 7. It is getting hot. They were going to fan it."])
    # cargo everywhere
    def crate(x,y,z,c,L=5):
        s.box(x,y,z,x+L,y+3,z+3,lambda a,b,d:"create:industrial_iron_block" if (a in(x,x+L))+(b in(y,y+3))+(d in(z,z+3))>1 else rw(c+"_plated") if (a in(x,x+L))+(b in(y,y+3))+(d in(z,z+3)) else AIR)
    crate(-3,1,-16,"orange"); crate(4,1,-13,"light_blue"); crate(-6,1,12,"white"); crate(-1,5,-15,"lime",4); s.box(4,2,-12,4,3,-11,AIR); s.loot(6,2,-11,"space_moon_freighter"); s.box(-6,2,13,-6,3,14,AIR); s.loot(-4,2,14,"space_moon_freighter")
    for i in range(6): x=8+i*2; s.box(x,1,-15+i%2,x,3+i%3,-13+i%2,"minecraft:oxidized_cut_copper"); 
    for i in range(26):
        x,z=s.r.randint(-8,12),s.r.randint(-9,11)
        s.soft(x,1,z,s.r.choice([RP,WH,GRY,BLK,"tfmg:steel_truss",ORG,"create:industrial_iron_block"]))
    s.heap(32,2,6,10,6,MSD,.3); s.heap(24,13,7,4,4,MSD,.3); s.heap(22,-9,8,4,3.5,MSD,.3); s.heap(-24,9,9,4,3,MSD); s.heap(-22,-10,10,4,2.6,MSD); s.heap(2,0,7,8,1.3,MDS)
    s.post(-1,1,9,4,["THIS WAY UP","-->"]); s.wear(.12,{WH:GRY,WR:GRY,GRY:RP,ORG:RED,HL:RP}); return s
# ==================================================================== MARS
RSD,RSO,RST="northstar:mars_sand","northstar:mars_soil","northstar:mars_stone"
@place
def mars_greenhouse():
    """three glass tunnels round a hub. One is alive, one is dead, one is under a dune"""
    s=S("mars_greenhouse",21); cx=cz=0
    s.solid(lambda x,y,z:math.hypot(x,z,y*1.1)<=7.6 and y>=0,(-8,0,-8,8,8,8),lambda x,y,z,nx,ny,nz:P if y==0 else "northstar:mars_stone_bricks" if y<=2 else MP if (math.degrees(math.atan2(z,x))+360)%45<9 or y==6 else HG)
    s.box(-5,0,-5,5,0,5,lambda x,y,z:("northstar:chiseled_mars_stone" if max(abs(x),abs(z))<=1 else "northstar:polished_mars_stone") if math.hypot(x,z)<=6 else None)
    s.box(0,1,0,0,3,0,MLP); s.put(0,4,0,"northstar:mars_stone_lamp"); s.put(0,3,1,ML); s.put(0,3,-1,ML)
    for x,z in((2,0),(-2,0),(0,2),(0,-2)): s.put(x,1,z,"industrialdeco:bench",facing={(2,0):"west",(-2,0):"east",(0,2):"north",(0,-2):"south"}[(x,z)])
    def tunnel(ax,sg,mode):
        L=17
        def m(a,o): return (sg*a,o) if ax=="x" else (o,sg*a)
        for a in range(6,6+L+1):
            for o in range(-5,6):
                for y in range(0,6):
                    d=math.hypot(o,y*1.02); x,z=m(a,o)
                    if d>5.45: continue
                    end=a==6+L; skin=d>4.4 or end; rib=(a-6)%4==0
                    if y==0: s.put(x,y,z,P if abs(o)==5 else GR if o==0 else RSO); continue
                    if skin and a>7: 
                        if mode=="dune" and s.r.random()<.35+.02*(a-12): s.put(x,y,z,AIR); continue
                        s.put(x,y,z,MP if rib or (y==1 and abs(o)>=4) else MLP if end and y<2 else (FG if mode!="live" and s.r.random()<.2 else HG))
                    elif not skin: s.put(x,y,z,AIR)
                    elif abs(o)<=1 and y<=2: s.put(x,y,z,AIR)
        for a in range(9,6+L-1):
            for o in(-3,-2,2,3):
                x,z=m(a,o)
                if mode=="dune" and a>13: continue
                s.put(x,0,z,"northstar:mars_farmland" if mode=="live" else RSO)
                if mode=="live": n=("northstar:martian_strawberry_bush",{"age":s.r.randint(1,3)}) if abs(o)==3 else (s.r.choice(["northstar:mars_tulip","northstar:mars_palm","northstar:martian_grass"]),{}); s.put(x,1,z,n[0],**n[1])
                elif s.r.random()<.5: s.put(x,1,z,"minecraft:dead_bush")
            if a%4==0:
                x,z=m(a,0); s.put(x,4,z,ML if mode!="dune" else MS); s.put(x,3,z,"minecraft:chain",axis="y") if mode=="live" and a%8==0 else None
        # doorway
        for a in(5,6,7):
            for o in(-1,0,1):
                for y in(1,2,3):
                    x,z=m(a,o); s.put(x,y,z,AIR)
            for o in(-2,2):
                for y in(1,2,3): x,z=m(a,o); s.put(x,y,z,HZ if a==7 else MP)
            for o in range(-2,3): x,z=m(a,o); s.put(x,4,z,MP); s.put(x,0,z,GR)
    tunnel("x",1,"live"); tunnel("z",1,"dead"); tunnel("x",-1,"dune")
    s.loot(20,1,0,"space_mars_greenhouse"); s.loot(12,1,-4,"space_mars_greenhouse"); s.loot(-3,1,20,"space_mars_greenhouse"); s.loot(-10,1,-3,"space_mars_greenhouse"); s.loot(3,1,-4,"space_mars_greenhouse")
    # giant prize tree-thing in the dead tunnel's far end, still going
    s.box(0,1,17,0,3,17,"northstar:argyre_log",axis="y"); 
    for x in range(-2,3):
        for z in range(15,20):
            if abs(x)+abs(z-17)<=3 and s.at(x,4,z)==AIR and not (x==0 and z==17): s.put(x,4,z,"northstar:argyre_leaves",persistent=True)
    s.sign(1,2,17,"east",["BERYL","employee of","the month","(tree)"],"lime")
    # airlock on -z
    s.room(-2,0,-12,2,4,-7,lambda x,y,z:HZ if z==-12 else MLP if y==1 else WR,GR,WR); s.box(0,1,-12,0,2,-12,AIR); s.box(-1,1,-7,1,3,-5,AIR); s.box(-2,1,-7,-2,3,-7,MP); s.put(0,3,-9,HL); s.box(-1,4,-9,1,4,-9,"northstar:vent"); s.sign(1,2,-13,"north",["NEW HOPE","GARDENS","pop. 41","(strawberries)"]); 
    # water tower and shed
    for x,z in((11,-13),(15,-13),(11,-9),(15,-9)): s.box(x,1,z,x,6,z,"tfmg:steel_truss")
    s.box(11,6,-13,15,6,-9,GR); s.solid(lambda x,y,z:math.hypot(x-13,z+11)<=2.8 and 7<=y<=11,(9,7,-15,17,11,-7),lambda x,y,z,*n:"minecraft:light_blue_concrete" if y==9 else WR); s.put(13,12,-11,HL); s.box(13,1,-11,13,5,-11,"tfmg:industrial_pipe"); s.box(11,0,-13,15,0,-9,"northstar:mars_stone_bricks")
    s.room(-15,0,-14,-9,4,-9,lambda x,y,z:RP if (x+y)%5==0 else rw("green_plated"),P,RP); s.box(-12,1,-9,-12,2,-9,AIR); s.put(-12,3,-12,HL); s.loot(-14,1,-13,"space_mars_greenhouse"); s.loot(-10,1,-13,"space_mars_greenhouse"); s.put(-14,1,-11,"minecraft:composter",level=5); s.put(-14,1,-10,"minecraft:hay_block"); s.sign(-12,3,-8,"south",["SHED","rakes: 9","reasons: 0"])
    s.book(-3,1,3,"west","Garden Diary","Beryl's Human",["Sol 12. We planted wheat, barley, peas, and strawberries. Only the strawberries said yes.","Sol 40. Strawberry stew. Strawberry bread. Strawberry soup. The crew has formed a committee.","Sol 41. Revision 7 wants food for 200 people. We sent 4000 strawberries. They sent back a photo of a peach.","Sol 77. A tree has grown. We named her Beryl. She is in charge now and it is going much better.","Sol 90. Big storm coming. Beryl says leave. Somebody please water Beryl."])
    s.heap(-19,2,10,10,6,RSD,.25); s.heap(-13,-4,5,4,3,RSD,.2); s.heap(-14,8,6,4,3,RSD,.2); s.heap(5,22,6,4,2.4,RSD,.2); s.heap(-6,18,4,6,2.6,RSD,.2); s.heap(18,-14,3,4,1.6,RSD)
    for k in[k for k,v in s.g.items() if v[0]==AIR and k[0]<-14]:                         # the dune is inside too
        if k[1]<=(-k[0]-13)*.55: s.put(*k,RSD)
    s.wear(.05,{WR:GRY,P:RP,HZ:HC}); return s
@place
def mars_relay():
    """a lattice tower with a cabin half way up, four dishes, and a man called Terry's kettle"""
    s=S("mars_relay",22); H=38; N="tfmg:steel_frame"; J="create:industrial_iron_block"
    hw=lambda y:max(1.6,6-y*.155)
    s.box(-7,0,-7,7,0,7,lambda x,y,z:"minecraft:light_gray_concrete" if max(abs(x),abs(z))>4 or max(abs(x),abs(z))<2 else "northstar:mars_stone_bricks")
    for y in range(1,H+1):
        a=round(hw(y))
        for x,z in((-a,-a),(-a,a),(a,-a),(a,a)): s.put(x,y,z,J if y%6==0 else ORG if (y//6)%2 else WH)
        if y%6==0:
            for i in range(-a,a+1):
                for x,z in((i,-a),(i,a),(-a,i),(a,i)): s.soft(x,y,z,N)
        else:
            k=(y%6)/6; b=round(-a+2*a*k); 
            for v in(b,-b):
                for x,z in((v,-a),(v,a),(-a,v),(a,v)): s.soft(x,y,z,"tfmg:steel_truss")
    s.box(0,1,0,0,H-1,0,J); s.box(1,1,0,1,H-2,0,"minecraft:ladder",facing="east")
    # cabin
    s.room(-6,18,-6,6,23,6,lambda x,y,z:(HG if y in(20,21) and not(abs(x)==6 and abs(z)==6) and not (abs(x)==6 and z==0) and not(abs(z)==6 and x==0) else HZ if y==18 else WR if y<22 else ORG),lambda x,y,z:GR if max(abs(x),abs(z))>2 else P,WPLT)
    s.box(0,18,0,0,23,0,J); s.box(1,18,0,1,23,0,"minecraft:ladder",facing="east"); s.box(-7,18,-7,7,18,7,lambda x,y,z:GR if max(abs(x),abs(z))==7 else None)
    for x,z in((-7,-7),(-7,7),(7,-7),(7,7)): s.put(x,19,z,"minecraft:lightning_rod",facing="up")
    s.box(6,19,3,6,20,3,AIR)
    for q in((-5,19,-5),(5,19,-5),(-5,19,5)): s.loot(*q,"space_mars_relay")
    for x in(-3,-2,-1): s.put(x,19,-5,"northstar:computer_rack")
    s.put(1,19,-5,"sta:readout_screen",facing="south"); s.put(2,19,-5,"sta:annunciator_panel",facing="south"); s.put(-2,19,-3,"create:orange_seat"); s.put(-5,19,1,"create:white_seat"); s.put(-5,19,2,"create:white_seat"); s.put(4,19,5,"minecraft:furnace",facing="north"); s.put(5,19,5,"minecraft:cauldron"); s.put(0,22,3,HL); s.put(0,22,-3,HL); s.put(-3,22,0,HL)
    s.book(-4,19,-5,"south","Signal Log, Tower 1","Terry",["04:00 Sent message to Earth: ALL WELL.","04:22 Reply from Earth: WHO IS THIS.","09:10 Message from Revision 7: 'It is on. It is beautiful. It is getting beautifuller. Please advise.'","09:11 Forwarded to Head Office. Head Office is at lunch.","09:19 Signal from Revision 7 stopped. Nine seconds of it was the best thing I ever saw. I put the kettle on.","10:05 Head Office replied: 'Good, good.'"])
    # dishes
    dish(s,(9,12,0),5,0,-15); dish(s,(-9,14,2),4,180,-30); dish(s,(0,28,8),5,90,-20); dish(s,(-1,33,-6),3,-90,-40)
    for a,b in(((3,12,0),(9,12,0)),((-3,14,2),(-9,14,2)),((0,28,2),(0,28,8)),((-1,33,-2),(-1,33,-6))): s.line(a,b,"create:metal_girder")
    s.box(0,H,0,0,H+5,0,"minecraft:lightning_rod",facing="up"); s.put(0,H+6,0,HL); s.box(-2,H,-2,2,H,2,GR); s.put(0,H,0,J); s.box(1,H,0,1,H,0,"minecraft:ladder",facing="east")
    # hut and generator at the bottom, a fallen dish, a dune
    s.room(-15,0,3,-9,4,9,lambda x,y,z:HG if y==2 and z in(5,6,7) and x==-15 else "northstar:mars_stone_bricks",P,WPLT); s.box(-9,1,6,-9,2,6,AIR); s.put(-12,3,6,HL); s.loot(-14,1,4,"space_mars_relay"); s.loot(-14,1,8,"space_mars_relay"); s.put(-10,1,8,"northstar:combustion_engine"); s.sign(-8,3,6,"east",["RELAY 1","shout louder","T. (Terry)"])
    s.box(-8,0,6,-6,0,6,GR); dish(s,(10,2,-10),5,-30,-62); s.heap(12,-11,6,5,2.4,RSD,.3); s.heap(-14,-3,6,5,2.4,RSD,.3); s.heap(3,11,5,3,1.8,RSD)
    s.wear(.07,{WR:RP,WH:GRY,ORG:RED,HZ:HC,J:RP,WPLT:RP}); return s
@place
def mars_convoy():
    """three rovers that followed their own tracks for six days"""
    s=S("mars_convoy",23)
    def wheel(x,y,z,R=2.4,wd=1,ax="z"):
        for a in range(-3,4):
            for b in range(-3,4):
                d=math.hypot(a,b)
                if d<=R:
                    for c in range(wd+1): q=(x+a,y+b,z+c) if ax=="z" else (x+a,y+c,z+b); s.put(*q,"minecraft:black_concrete" if d>1.5 else TPL if d<.5 else "create:industrial_iron_block",**({"axis":ax} if d<.5 else {}))
    def rover(x0,z0,kind):
        """nose at +x, 17 long, 7 wide with wheels outside"""
        for wx in(3,9,15): wheel(x0+wx,3,z0-2); wheel(x0+wx,3,z0+7)
        s.box(x0,3,z0,x0+18,3,z0+6,lambda x,y,z:HZ if x in(x0,x0+18) else "create:industrial_iron_block"); s.box(x0+1,2,z0+2,x0+17,2,z0+4,"tfmg:heavy_machinery_casing")
        C={"lab":WH,"tank":ORG,"cargo":rw("yellow_plated")}[kind]
        # cab: sloped windscreen
        for x in range(12,20):
            for y in range(4,10):
                for z in range(0,7):
                    top=9 if x<=16 else 9-(x-16); 
                    if y>top+.01: continue
                    e=x in(12,19) or z in(0,6) or y in(4,top) or (x>16 and y>=top-0)
                    if not e: s.put(x0+x,y,z0+z,AIR); continue
                    s.put(x0+x,y,z0+z,P if y==4 else HG if (x>=16 and 5<=y and 1<=z<=5) or (z in(0,6) and y in(6,7) and x in(14,15,16)) else ORG if y==5 else C if C!=ORG else WR)
        s.box(x0+12,5,z0+3,x0+12,6,z0+3,AIR); s.put(x0+15,5,z0+2,"create:orange_seat"); s.put(x0+15,5,z0+4,"create:orange_seat"); s.put(x0+14,8,z0+3,HL); s.put(x0+20,4,z0+1,HL); s.put(x0+20,4,z0+5,HL); s.box(x0+13,10,z0+1,x0+13,10,z0+5,HL if kind=="lab" else HZ)
        if kind=="lab":
            s.room(x0,4,z0,x0+10,9,z0+6,lambda x,y,z:ORG if y==5 else TGL if y==7 and x%4 in(1,2) and z in(z0,z0+6) else WH,P,WR); s.box(x0+10,5,z0+3,x0+10,6,z0+3,AIR); s.box(x0,5,z0+3,x0,6,z0+3,AIR); s.put(x0+11,4,z0+3,GR); s.put(x0-1,3,z0+3,GR); s.put(x0-1,2,z0+3,"tfmg:steel_scaffolding"); s.put(x0-2,1,z0+3,"tfmg:steel_scaffolding"); s.put(x0+5,8,z0+3,HL)
            s.loot(x0+2,5,z0+1,"space_mars_convoy"); s.loot(x0+8,5,z0+5,"space_mars_convoy"); s.put(x0+4,5,z0+1,"northstar:computer_rack"); s.put(x0+5,5,z0+1,"sta:readout_screen",facing="south"); s.put(x0+3,5,z0+5,"create:white_seat"); s.put(x0+6,5,z0+5,"northstar:astronomy_table")
            s.book(x0+7,5,z0+1,"south","Convoy Log","Driver Moss",["Sol 1. Three rovers. Mission: find out why Relay 1 only says 'kettle on'.","Sol 2. Found tyre tracks! Somebody is ahead of us. We are following them.","Sol 3. The tracks now belong to six rovers. This is a busy road.","Sol 5. Nine rovers. Joan thinks the tracks might be ours. Joan has been moved to rover three.","Sol 6. Joan was right. Rover three has tipped over in protest."])
            dish(s,(x0+4,12,z0+3),3,150,-50); s.put(x0+4,10,z0+3,J:="create:industrial_iron_block"); s.put(x0+4,11,z0+3,J)
        if kind=="tank":
            capsule(s,x0,x0+10,6.5,z0+3,3,lambda x,y,z,*n:HZ if x in(x0+2,x0+8) else ORG if y>6 else WR); s.box(x0+5,10,z0+3,x0+5,10,z0+3,"northstar:titanium_trapdoor") ; s.loot(x0+11,4,z0+1,"space_mars_convoy")
        if kind=="cargo":
            for x in(0,5,10): 
                for z in(0,6): s.box(x0+x,4,z0+z,x0+x,7,z0+z,"tfmg:steel_truss")
            s.box(x0+1,4,z0+1,x0+3,6,z0+5,lambda x,y,z:s.r.choice([TS,"create:cardboard_block",rw("lime_plated")])); s.loot(x0+7,4,z0+3,"space_mars_convoy"); s.loot(x0+7,4,z0+4,"space_mars_convoy")
    rover(-6,-14,"lab"); rover(-14,2,"tank")
    # rover three, on its side: built upright elsewhere, then rolled over
    keep,kb=dict(s.g),dict(s.be); s.g,s.be={},{}; rover(0,0,"cargo"); g3,b3=s.g,s.be; s.g,s.be=keep,kb
    AX={"y":"z","z":"y","x":"x"}
    for (x,y,z),(n,p) in g3.items():
        q=(x+12,9-z,y+6)
        if q[1]<=0 or (n==AIR and q in s.g): continue
        p=dict(p); 
        if "axis" in p: p["axis"]=AX[p["axis"]]
        if n.endswith("_seat") or "panel" in n: n,p=AIR,{}
        s.g[q]=(n,tuple(sorted(p.items())))
        if (x,y,z) in b3: s.be[q]=b3[(x,y,z)]
    # tracks, camp, dunes
    for z in(-16,-15,-7,-6): s.box(-26,0,z,-6,0,z,lambda x,y,q:"northstar:mars_gravel" if x%3 else RSD)
    for z in(0,1,9,10): s.box(-28,0,z,-14,0,z,lambda x,y,q:"northstar:mars_gravel" if x%3 else RSD)
    s.box(6,0,-3,9,0,0,"northstar:mars_gravel"); s.put(7,1,-2,"minecraft:magma_block"); s.put(8,1,-1,"northstar:glowstone_lamp")
    for x,z,f in((5,-2,"east"),(10,-2,"west"),(7,-5,"south")): s.put(x,1,z,"industrialdeco:bench",facing=f)
    s.post(3,1,-4,12,["LOST?","NO.","(yes)"]); s.loot(9,1,-4,"space_mars_convoy")
    s.heap(28,19,8,5,2.8,RSD,.3); s.heap(18,3,6,3,2,RSD,.3); s.heap(-8,14,7,3,2,RSD,.3); s.heap(16,-15,5,4,2.4,RSD,.3); s.heap(-15,-3,6,3,1.6,RSD,.3)
    s.wear(.06,{WH:GRY,WR:GRY,HL:RP,HZ:HC,ORG:RED}); return s
# ==================================================================== VENUS
VST,VDS,VASH="northstar:venus_stone","northstar:venus_deep_stone","northstar:volcanic_ash"
OCC,WCC="minecraft:oxidized_cut_copper","minecraft:weathered_cut_copper"
@place
def venus_refinery():
    """acid-proof refinery: three columns, a ball tank on legs, pipe racks, a flare that never went out and a door that was not acid-proof"""
    s=S("venus_refinery",31); IB="create:industrial_iron_block"
    s.box(-16,0,-13,18,0,13,lambda x,y,z:HC if x in(-16,18) or z in(-13,13) else "tfmg:rebar_concrete" if (x//4+z//4)%2 else "minecraft:light_gray_concrete")
    def column(cx,cz,r,h,body,band,every=5):
        s.solid(lambda x,y,z:math.hypot(x-cx,z-cz)<=r+.35-(max(0,y-(h-r))**2*.35 if y>h-r else 0) and 1<=y<=h,(cx-r-1,1,cz-r-1,cx+r+1,h,cz+r+1),lambda x,y,z,*n:band if y%every==0 else IB if y==1 else HL if y%every==2 and abs(x-cx)<.5 else body)
        for y in range(every+1,h-r,every*2):                               # walkway rings
            for x in range(cx-r-2,cx+r+3):
                for z in range(cz-r-2,cz+r+3):
                    if r+.4<math.hypot(x-cx,z-cz)<=r+1.6: s.put(x,y,z,GR)
    column(-9,-6,3,24,WR,ORG); column(-1,-7,2,17,MP,WCC,4); column(6,-6,3,13,MS,HZ,6)
    for (x,z,h,f) in((-9,-2,22,"south"),(6,-2,11,"south"),(-1,-4,14,"south")): s.box(x,1,z,x,h,z,"minecraft:ladder",facing=f); s.box(x,1,z-1,x,h,z-1,IB)
    # ball tank
    bx,by,bz=10,8,6
    s.solid(lambda x,y,z:math.dist((x,y,z),(bx,by,bz))<=5.2,(4,2,0,16,14,12),lambda x,y,z,nx,ny,nz:"minecraft:yellow_concrete" if y==by else HZ if abs(y-by)==1 else WR if y>by else GRY,AIR)
    for a in range(0,360,60): x,z=round(bx+4.6*math.cos(math.radians(a))),round(bz+4.6*math.sin(math.radians(a))); s.box(x,1,z,x,by-1,z,WPL,axis="y"); s.put(x,by,z,IB)
    s.box(bx,by+6,bz,bx,by+6,bz,HL); s.box(bx-5,by+1,bz,bx-5,by+1,bz,AIR); s.box(bx-6,1,bz,bx-6,by+1,bz,"minecraft:ladder",facing="west"); s.box(bx-3,by-4,bz-2,bx+3,by-4,bz+2,lambda x,y,z:GR if s.at(x,y,z)==AIR else None); s.loot(bx,by-3,bz,"space_venus_refinery"); s.loot(bx+1,by-3,bz+1,"space_venus_refinery"); s.put(bx,by+4,bz,HL)
    # pipe racks at two heights
    for x in range(-14,17,6):
        for z in(-1,2): s.box(x,1,z,x,9,z,"tfmg:steel_frame"); 
        s.box(x,5,-1,x,5,2,IB); s.box(x,9,-1,x,9,2,IB)
    for z,m in((-1,OCC),(0,ORG),(1,"minecraft:copper_block"),(2,MS)): s.box(-15,6 if z%2 else 10,z,16,6 if z%2 else 10,z,m)
    for x,z,h,m in((-9,0,10,ORG),(6,0,10,ORG),(-1,-1,6,OCC),(10,2,10,MS)): s.line((x,h,z),(x,h,z-3 if z<=0 else z+1),m)
    # flare stack
    s.box(-14,1,9,-12,1,11,IB); s.box(-13,2,10,-13,17,10,"tfmg:metal_smokestack"); s.box(-14,2,10,-14,16,10,"tfmg:steel_truss"); s.box(-13,18,10,-13,18,10,"minecraft:magma_block"); s.put(-13,19,10,"minecraft:shroomlight"); s.put(-13,20,10,"minecraft:magma_block"); s.put(-13,21,10,"minecraft:orange_stained_glass"); s.put(-12,19,10,"minecraft:orange_stained_glass"); s.put(-13,19,11,"minecraft:orange_stained_glass"); s.put(-13,22,10,"minecraft:orange_stained_glass")
    # bunker with the famous door
    s.room(-8,0,5,2,5,12,lambda x,y,z:"mekanism:block_lead" if y in(1,5) or (x in(-8,2) and z in(5,12)) else HG if y==3 and z==12 and x%3==0 else "northstar:venus_stone_bricks",P,"mekanism:block_lead"); s.box(-4,1,5,-2,3,5,RG); s.box(-3,1,5,-3,2,5,AIR); s.put(-2,1,4,RP)
    s.sign(-1,3,4,"north",["ACID-PROOF","since 1987","(not the door)"],"yellow")
    for x in(-6,-4,-1): s.put(x,1,11,"sta:readout_screen" if x!=-4 else "sta:annunciator_panel",facing="north")
    s.put(-5,1,9,"create:orange_seat"); s.put(-1,1,9,"create:orange_seat"); s.put(-3,4,8,HL); s.put(-7,1,6,"sta:nuclear_waste_drum"); s.put(-7,1,7,"sta:nuclear_waste_drum"); s.put(1,1,10,"northstar:oxygen_filler")
    s.loot(1,1,11,"space_venus_refinery"); s.loot(-7,1,11,"space_venus_refinery"); s.loot(1,1,6,"space_venus_refinery")
    s.book(-3,1,11,"north","Paint Trials","Chemist Bao",["Paint 1: dissolved. Paint 2: dissolved. Paint 3: dissolved the brush first.","Paint 9: ACID-PROOF. We painted everything. Columns, tanks, floor, Colin.","We ran out before the door. Nobody mentions the door.","Revision 7 ordered 900 litres to 'keep the outside on the inside'. That is not what paint is for.","Day 60. The door is mostly a suggestion now. Colin is fine. Colin will always be fine."])
    # puddles of glowing green, barrels, collapse
    for cx,cz,r in((13,-9,2.6),(-13,2,1.8),(4,10,1.9),(2,-1,1.5)):
        for x in range(cx-3,cx+4):
            for z in range(cz-3,cz+4):
                d=math.hypot(x-cx,z-cz)
                if d<r+s.r.uniform(-.5,.5) and s.at(x,1,z) is None: s.put(x,0,z,"minecraft:ochre_froglight" if d<r*.5 else "minecraft:lime_terracotta" if s.r.random()<.7 else "minecraft:verdant_froglight")
    for x,z in((14,-12),(15,-12),(15,-11),(14,-6)): s.put(x,1,z,"sta:nuclear_waste_drum")
    s.loot(14,1,-11,"space_venus_refinery"); s.bite(9,12,-6,2.6); s.line((8,1,-11),(13,4,-12),MS); s.heap(17,-3,3,5,2,VASH,.3); s.heap(-16,-10,4,4,2.4,VASH,.3); s.heap(12,13,6,3,1.8,VASH,.3)
    s.wear(.14,{WR:GRY,GRY:RP,MS:RP,MP:OCC,WCC:OCC,ORG:RED,HL:RP,IB:RP},lambda x,y,z:s.r.random()<.75); return s
@place
def venus_airship():
    """HMS Buoyant: a rigid airship that sank. In air. You can walk about inside the ribs"""
    s=S("venus_airship",32); IB="create:industrial_iron_block"
    k=dict(o=(0,5,0),yaw=12,pitch=7,roll=14); T,U=tilt(**k),untilt(**k); L=26; W=8.6
    rad=lambda x:W*max(0,1-(abs(x+2)/(L-2 if x<-2 else L+2))**2.6)**.5
    WT,OT,GT="minecraft:white_concrete","minecraft:orange_concrete","minecraft:light_gray_concrete"
    def skin(x,y,z,nx,ny,nz):
        a=math.degrees(math.atan2(y,z))%360; hole=(math.hypot((x-9)*.8,(a-70)*.09)<5.2+math.sin(a*.3+x)) or (math.hypot((x+13)*.9,(a-20)*.1)<3.6+math.cos(x*1.7))
        rib=int(round(x))%6==0; st=a%45<5
        if hole: return "tfmg:aluminum_frame" if rib or (st and s.r.random()<.75) else AIR
        if x>L-3 or x<-L+3: return ORG
        if rib: return GT
        return OT if 150<a<172 or 8<a<30 else WT
    s.solid(lambda x,y,z:-L<=x<=L and math.hypot(y,z)<=rad(x),(-28,1,-14,28,18,14),skin,lambda x,y,z:AIR,T)
    # tail fins
    for a in(90,0,180):
        ca,sa=math.cos(math.radians(a)),math.sin(math.radians(a))
        s.solid(lambda x,y,z:-26<=x<=-15 and (lambda r,o:abs(o)<=.6 and rad(x)-1<=r<=13.4+(x+15)*.12)(y*sa+z*ca,-y*ca+z*sa),(-32,1,-16,-10,24,16),lambda x,y,z,*n:HZ if x<-24.6 else ORG if int(round(x))%4 else IB,ORG,T,True)
    # keel walk, ballast tanks and lights inside
    for x in range(-22,23):
        for z in(-1,0,1):
            q=U(x,-5,z); q=(q[0],max(1,q[1]),q[2])
            if s.at(*q)==AIR: s.put(*q,GR)
        if x%7==0: q=U(x,-1,0); s.put(*q,HL); s.line(U(x,0,0),U(x,rad(x)-1,0),"minecraft:chain",axis="y")
    for x in(-12,2,14):
        c=U(x,-2.5,3); s.solid(lambda a,b,d,c=c:math.dist((a,b,d),c)<=2.1,(c[0]-3,1,c[2]-3,c[0]+3,c[1]+3,c[2]+3),"minecraft:light_blue_concrete","minecraft:light_blue_concrete")
    for q in((-18,-3,0),(-6,-4,-3),(8,-4,2),(19,-2,0)): v=U(*q); s.loot(v[0],max(1,v[1]),v[2],"space_venus_airship")
    # gondola, thrown clear and lying level
    gx,gz=4,15
    s.solid(lambda x,y,z:sup(y-3,z-gz,2.7,3.2,5) and -5<=x-gx<=7-(abs(z-gz)*.5) and y>=1,(gx-6,1,gz-4,gx+8,6,gz+4),lambda x,y,z,nx,ny,nz:HG if y in(3,4) and x-gx>=-3 and x%3 else "create:railway_casing" if y<=1 else "minecraft:stripped_dark_oak_log" if y==2 else rw("red_slashed") if y>4 else ORG)
    s.box(gx-4,1,gz-2,gx+4,1,gz+2,"minecraft:dark_oak_planks"); s.box(gx-5,2,gz,gx-5,3,gz,AIR); s.put(gx-6,1,gz,"minecraft:dark_oak_slab",type="bottom"); s.put(gx+4,2,gz,"create:red_seat"); s.put(gx+5,2,gz,"minecraft:grindstone",face="floor",facing="east"); s.put(gx,4,gz,HL); s.put(gx-2,2,gz-2,"minecraft:bookshelf"); s.put(gx-1,2,gz-2,"minecraft:bookshelf"); s.put(gx-3,2,gz-2,"minecraft:decorated_pot"); s.loot(gx+1,2,gz+2,"space_venus_airship"); s.loot(gx-3,2,gz+2,"space_venus_airship"); s.put(gx+2,2,gz-2,"minecraft:jukebox")
    s.book(gx,2,gz-2,"south","Captain's Log, HMS Buoyant","Capt. Fairweather",["The air on Venus is so thick that a ship full of ordinary air floats. We bottled Halden's finest and flew.","Passengers for Revision 7: 60. They will be the first people to sunbathe indoors, in space.","A passenger opened a window 'to let some air in'. Reader, we were MADE of air.","We are sinking politely. The band is playing. The band is one man. He knows two songs.","All ashore. If you find the ship, she was lovely. Mind the hole."])
    s.sign(gx-6,4,gz,"west",["HMS BUOYANT","please keep","windows","SHUT"],"white")
    # engines on outriggers with stopped propellers
    for x0,z0,y0 in((-8,-12,3),(12,-11,4)):
        s.box(x0-3,y0-1,z0-1,x0+2,y0+1,z0+1,lambda x,y,z:IB if x==x0-3 else HZ if x==x0+2 else GRY); s.box(x0-4,y0,z0,x0-4,y0,z0,"minecraft:copper_block"); s.box(x0,1,z0,x0,y0-2,z0,"tfmg:steel_truss"); s.line((x0,y0+1,z0+1),(x0,y0+3,z0+5),"create:metal_girder")
        for d in range(1,5): s.soft(x0-4,y0+d,z0+d//2,"minecraft:stripped_dark_oak_wood"); s.soft(x0-4,max(1,y0-d),z0-d//2,"minecraft:stripped_dark_oak_wood")
    s.heap(-22,8,9,5,3,VASH,.3); s.heap(20,-8,9,6,4,VASH,.3); s.heap(-4,-10,10,4,2,VASH,.3); s.heap(24,7,6,6,3.4,VASH,.3); s.heap(-14,-9,6,4,2,VASH,.3)
    for i in range(14): s.soft(s.r.randint(-18,20),1,s.r.randint(9,18),s.r.choice([WT,OT,"tfmg:aluminum_frame",RP]))
    s.wear(.05,{WT:GT,OT:WT,HL:RP}); return s
# ==================================================================== MERCURY
QST,QDS="northstar:mercury_stone","northstar:mercury_deep_stone"
@place
def mercury_foundry():
    """solar foundry: a mirror as big as a street, a tower at its focus, a casting hall and two smaller mirrors that gave up"""
    s=S("mercury_foundry",41); IB="create:industrial_iron_block"
    bowl=lambda y,z:-17+.028*((y-11)**2+z*z)
    for z in range(-15,16):
        for y in range(1,24):
            d=math.hypot((y-11)*1.12,z)
            if d>15.4: continue
            x=round(bowl(y,z)); edge=d>14.2; seam=z%5==0 or (y-1)%5==0
            s.put(x,y,z,HZ if edge else IB if seam else "minecraft:smooth_quartz"); s.put(x-1,y,z,WS if not seam else IB)
            if not edge and not seam: s.put(x+1,y,z,"minecraft:light_blue_stained_glass")
            for q in range(min(x,round(bowl(y+1,z)))+1,max(x,round(bowl(y+1,z)))): s.soft(q,y,z,IB)
    s.bite(-13,17,8,3.4,1)
    for z in(-10,0,10):                                                    # props behind
        for y in range(1,17): s.soft(-19-(16-y)//3,y,z,"tfmg:steel_frame" if y%4 else IB)
        s.box(-25,0,z-1,-18,0,z+1,"tfmg:rebar_concrete")
        for y in(5,10,15): s.line((-19-(16-y)//3,y,z),(-18,y,z),"tfmg:steel_truss")
    # tower at the focus
    s.box(-3,0,-3,3,0,3,WP); 
    for y in range(1,10):
        for x in(-2,2):
            for z in(-2,2): s.put(x,y,z,WB if y%3==0 else WPL)
        if y%3==0: s.box(-2,y,-2,2,y,2,lambda x,_,z:WG if max(abs(x),abs(z))==2 and s.at(x,y,z) is None else None)
    s.box(0,1,0,0,8,0,"minecraft:ladder",facing="east"); s.box(-1,1,0,-1,8,0,WPL)
    s.solid(lambda x,y,z:math.dist((x,y*1.0,z),(0,12,0))<=3.4 and y>=9,(-4,9,-4,4,16,4),lambda x,y,z,nx,ny,nz:AIR if x<-1.5 and 10<=y<=13 else HZ if y==9 else WP if y<12 else WS,lambda x,y,z:"minecraft:shroomlight" if math.dist((x,y,z),(0,12,0))<1.6 else "minecraft:magma_block" if y<11 else AIR)
    s.box(-4,9,-4,4,9,4,lambda x,y,z:WG if 2<max(abs(x),abs(z))<=4 else None); s.box(0,9,3,0,9,3,WG); s.box(0,16,0,0,18,0,"minecraft:lightning_rod",facing="up"); s.box(1,1,3,1,9,3,"minecraft:ladder",facing="south"); s.box(1,1,2,1,8,2,WPL); s.loot(3,10,4,"space_mercury_foundry")
    # launder: a trough that carries the metal down to the hall
    for i in range(4,10): y=10-(i-3); s.put(i,y,0,"minecraft:magma_block"); s.put(i,y,1,WP); s.put(i,y,-1,WP); s.put(i,y-1,0,WS); s.put(i,y-1,1,WS) ; s.put(i,y-1,-1,WS)
    # casting hall with a saw-tooth roof
    for x in range(10,26):
        for z in range(-9,10):
            top=6+(3-(x-10)%4)
            for y in range(0,top+1):
                w_=x in(10,25) or z in(-9,9)
                m="tfmg:factory_floor" if y==0 else (HG if (x-10)%4==0 and y>6 and y<top else IB if (x-10)%4==0 and y==top else BLK) if y==top or ((x-10)%4==0 and y>6) else (RG if y in(2,3) and (x+z)%4<2 and y<5 else "tfmg:fireproof_bricks" if y<5 else WS) if w_ else AIR
                s.put(x,y,z,m)
    s.box(10,1,-1,10,4,1,AIR); s.box(25,1,-2,25,4,2,AIR); s.box(24,0,-2,27,0,2,HZ)
    for x in range(10,22): s.put(x,2,0,"minecraft:magma_block" if x<20 else WP); s.put(x,2,1,WP); s.put(x,2,-1,WP); s.put(x,1,0,"tfmg:slag_bricks")
    s.box(10,3,-1,10,4,1,AIR)
    for i,x in enumerate((12,16,20)):
        for z in(-5,5): s.box(x-1,1,z-1,x+1,1,z+1,"tfmg:fireproof_bricks"); s.put(x,1,z,"minecraft:magma_block" if (i+z)%2 else WB); s.put(x,2,z,"tfmg:casting_basin")
    for x,z,h in((23,-7,3),(22,-7,2),(23,-6,2),(23,7,3),(23,6,1)): s.box(x,1,z,x,h,z,WB)
    for q in((12,1,-8),(13,1,-8),(24,1,-8),(12,1,8),(24,1,8)): s.loot(*q,"space_mercury_foundry")
    for x in(13,18,22):
        for z in(-4,4): s.put(x,6,z,"minecraft:chain",axis="y"); s.put(x,5,z,HL)
    s.room(15,0,10,21,4,14,lambda x,y,z:"northstar:mercury_stone_bricks" if y!=2 or x%2 else HG,P,WS); s.box(18,1,9,18,2,10,AIR); s.put(18,3,12,HL); s.put(16,1,13,"northstar:computer_rack"); s.put(17,1,13,"create:orange_seat"); s.loot(20,1,13,"space_mercury_foundry"); s.loot(20,1,11,"space_mercury_foundry")
    s.book(19,1,13,"north","Shift Notes, Solar Foundry","Forewoman Idris",["Free heat, forever, from the big one. I asked Mr. Halden why we need to build a small one.","He said, 'You cannot put a lid on that one.' Then he looked at it for a long time. Without glasses.","He has drawn something on the back of a menu. A shell of mirrors, all the way round. He says it is 'later'.","Casting plates for Revision 7. They come back softer than they went.","NOTE: do NOT stand between the mirror and the tower at noon. We miss Kev's eyebrows."])
    s.sign(9,5,2,"west",["NO STANDING","at noon","(Kev)"],"yellow")
    # heliostats
    for x,z,a,p in((0,-17,60,-35),(8,-18,100,-50),(-8,17,-50,-35),(2,18,-90,25)):
        s.box(x,1,z,x,3,z,"create:metal_girder"); T=tilt((x,5,z),a,p)
        s.solid(lambda i,y,j:abs(i)<=.6 and abs(y)<=2.6 and abs(j)<=3.4,(x-5,1,z-5,x+5,10,z+5),lambda i,y,j,*n:IB if abs(y)>1.7 or abs(j)>2.6 else "minecraft:light_blue_stained_glass" if i>.1 else "minecraft:smooth_quartz","minecraft:smooth_quartz",T)
    s.heap(-10,-14,5,4,2,QST,.3); s.heap(14,-13,5,3,2,QST,.3); s.heap(-6,8,3,3,1.4,QST,.3); s.wear(.05,{WS:BLK,WP:RP,HZ:HC,"minecraft:light_blue_stained_glass":AIR,IB:RP}); return s
@place
def mercury_vault():
    """shadow vault: a black wedge that keeps its own shade. y=11 is the ground line. Under it is everything Halden wrote down"""
    s=S("mercury_vault",42); G=11; B1,B2,B3="minecraft:polished_blackstone_bricks","minecraft:polished_blackstone","minecraft:chiseled_polished_blackstone"
    # wedge: a leaning blade, 27 long, 17 tall
    def wedge(x,y,z): h=y-G; return 0<=h<=18-abs(x+3)*.55-(max(0,x-6))*1.1 and abs(z)<=5.4-h*.27 and -13<=x<=13
    def sk(x,y,z,nx,ny,nz):
        if abs(z)>0 and x==-3: return HL if (y-G)%3 else B3
        if abs(x+3)==1: return WPL
        if y==G: return WB
        return WP if (x+y)%6==0 else B2 if (x*2+y)%5 else B1
    s.solid(wedge,(-14,G,-7,14,G+19,7),sk)
    s.box(-9,G+1,-2,8,G+4,2,AIR); s.box(-10,G,-2,8,G,2,B2); s.box(9,G+1,-1,14,G+3,1,AIR); s.box(9,G,-1,16,G,1,B2)
    for z in(-2,2): s.box(9,G,z,13,G+4,z,B1); s.put(14,G+1,z,HL); s.put(14,G,z,B3)
    s.box(9,G+4,-2,12,G+4,2,B1); s.sign(13,G+4,0,"east",["RECORDS","keep dark","keep quiet","keep out"],"light_blue")
    for x in(-6,0,6): s.put(x,G+4,0,HL)
    s.put(6,G+1,2,"create:orange_seat"); s.put(5,G+1,2,"minecraft:bell",attachment="floor",facing="north"); s.loot(6,G+1,-2,"space_mercury_vault")
    # stair down
    s.box(-10,0,-8,12,G-1,8,lambda x,y,z:QDS)
    for i in range(8): 
        s.box(-1-i,G-i,-1,-1-i,G-i+4,1,AIR); s.box(-1-i,G-1-i,-1,-1-i,G-1-i,1,"minecraft:polished_blackstone_brick_stairs",facing="east",half="bottom")
    s.box(-10,2,-1,-8,6,1,AIR); s.box(-10,2,-1,-8,2,1,B2); s.box(-10,3,-1,-9,6,1,AIR); s.put(-10,6,0,HL)
    s.box(-11,1,-3,-11,7,3,B1); s.box(-10,1,-3,-10,7,-2,B1); s.box(-10,1,2,-10,7,3,B1)
    # corridor doubling back under the stair to a round vault door
    s.box(-10,3,2,-8,5,5,AIR); s.box(-10,2,2,-8,2,5,B2); s.box(-7,3,4,-3,5,5,AIR); s.box(-7,2,4,-3,2,5,B2); s.put(-9,6,4,HL)
    s.box(-2,1,-7,12,8,7,lambda x,y,z:WP if (y+z)%4 else WB); s.box(-1,2,-6,11,7,6,AIR); s.box(-1,2,-6,11,2,6,lambda x,y,z:"minecraft:polished_deepslate" if (x+z)%2 else B2)
    for y in range(2,8):
        for z in range(1,8):
            d=math.hypot(y-4.2,z-4.5)
            if d<=2.9: s.put(-2,y,z,HZ if d>2.1 else AIR if y>2 else HZ)
    s.solid(lambda x,y,z:math.hypot(y,z)<=2.4 and abs(x)<=.6,(-2,2,-2,3,7,3),TB,TB,tilt((0,4.5,0),yaw=70)); s.put(1,4,0,"minecraft:iron_trapdoor",facing="east",open=True)
    # shelves, desk, and the drawing: a ring of little mirrors round a light
    for x in range(1,11):
        for z in(-6,6):
            for y in(3,4,5): s.put(x,y,z,"minecraft:bookshelf" if (x+y)%3 else "minecraft:barrel") if not (z==6 and x<2) else None
    for x in range(1,11):
        for z in(-6,6):
            for y in(3,4,5):
                if s.at(x,y,z)=="minecraft:barrel": s.put(x,y,z,"create:cardboard_block")
    for q in((11,3,-5),(11,3,5),(4,3,-5),(8,3,5)): s.loot(*q,"space_mercury_vault")
    cx,cy,cz=7,5,0; s.put(cx,cy,cz,"minecraft:shroomlight"); s.put(cx,3,cz,B3); s.put(cx,2,cz,WB)
    for a in range(0,360,45):
        x,z=round(cx+2.4*math.cos(math.radians(a))),round(cz+2.4*math.sin(math.radians(a))); s.put(x,cy,z,"minecraft:light_blue_stained_glass"); 
    for y in(-2,2): s.put(cx,cy+y,cz,"minecraft:light_blue_stained_glass") if y>0 else None
    for x,z in((3,-4),(3,4),(11,0)): s.put(x,7,z,HL)
    s.book(3,3,0,"west","Drawer 7","E. Halden",["REVISION 7. Verdict: it worked for nine seconds. Then it wanted to be bigger than its jar.","Lesson. Space is not cold. Space is EMPTY. Those are different, and I have a scorched moustache to prove it.","Lesson. Do not bring the sun to the people. People complain. Mostly about curtains.","If a jar will not hold it, perhaps do not use a jar. See drawing on the plinth. One lid, all the way round.","File under LATER. Turn off the light when you go. (Ha.)"])
    # foundations and rubble
    for x in range(-15,18):
        for z in range(-9,10):
            if s.at(x,G,z) is None and s.r.random()<.55 and math.hypot(x*.7,z)<11: s.put(x,G,z,s.r.choice([QDS,QST,B2]))
    s.heap(-14,5,5,4,2.2,QST,.3,G+1); s.heap(10,-8,5,3,2,QST,.3,G+1); s.wear(.05,{WP:B1,HL:"minecraft:tinted_glass"}); return s
# ==================================================================== output
GROUND={"moon_observatory":17,"mercury_vault":11}                # how many layers sit under the surface block
BIO={"moon":["northstar:lunar_plains","northstar:lunar_hills","northstar:lunar_crater_fields"],"mars":["northstar:martian_dunes","northstar:martian_highlands","northstar:martian_peaks"],"venus":["northstar:venusian_plains","northstar:venusian_wastes"],"mercury":["northstar:mercury_hills","northstar:mercury_basins"],"orbit":["northstar:void"]}
SETS={"orbit":(13,6,71871987,("bottledsun:orbital_station",4)),"moon":(15,7,11871987,("northstar:lunar_base",5)),"mars":(15,7,21871987,("northstar:martian_base",5)),"venus":(14,6,31871987,None),"mercury":(14,6,41871987,None)}
def it(n,a=1,b=None,wt=5): return {"type":"minecraft:item","name":n,"weight":wt,"functions":[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":a,"max":b}}]} if b else {"type":"minecraft:item","name":n,"weight":wt}
def table(name,sig,goods,rare,rolls=(2,4)):
    """sig: every barrel has one of these. goods: filler. rare: (chance, item)"""
    P=[{"rolls":1,"entries":[it(*e) for e in sig]},{"rolls":{"type":"minecraft:uniform","min":rolls[0],"max":rolls[1]},"entries":[it(*e) for e in goods]}]
    P+=[{"rolls":1,"conditions":[{"condition":"minecraft:random_chance","chance":c}],"entries":[it(*e)]} for c,e in rare]
    w(f"loot_table/chests/{name}.json",{"type":"minecraft:generic","pools":P})     # generic, so 40_loot.js leaves it alone
ADV=("survey","charted_orbit","charted_moon","charted_mars","charted_venus","charted_mercury","charted_all","rescue","crew","job","jobs","flare","meteor","crate","fitting","jumpers")
PAT,TOK,SAL,SUN,BOX="bottledsun:sealed_patent","bottledsun:works_token","bottledsun:salvage","bottledsun:sunshard","bottledsun:black_box"
def loot():
    H3="bottledsun:helium3"
    table("space_moon_outpost",[(H3,3,7,6),("bottledsun:meteor_ore",3,6,2)],[("minecraft:bread",4,10,4),("northstar:titanium_ingot",4,10,6),("northstar:raw_glowstone_ore",4,12,4),("tfmg:circuit_board",1,2,2),("create:precision_mechanism",1,2,3),("northstar:liquid_oxygen_bucket",1,1,2),(TOK,2,5,4),(SAL,3,8,4)],[(.12,(PAT,)),(.2,("bottledsun:relay_mast",1,2)),(.15,(BOX,))])
    table("space_moon_observatory",[("bottledsun:survey_beacon",2,4,5),(BOX,1,1,3)],[("northstar:lunar_sapphire_shard",4,12,6),("minecraft:amethyst_shard",6,16,4),("minecraft:spyglass",1,1,1),("northstar:circuit",1,3,4),("minecraft:glow_ink_sac",2,6,2),(TOK,2,6,4),("minecraft:diamond",1,3,2)],[(.2,(PAT,)),(.05,(SUN,))])
    table("space_moon_freighter",[("tfmg:plastic_sheet",8,20,4),("northstar:titanium_sheet",8,20,4),("tfmg:steel_pipe",12,32,3)],[("tfmg:circuit_board",1,3,4),("minecraft:tinted_glass",6,16,3),("create:copper_sheet",12,32,4),("create:electron_tube",6,14,4),("tfmg:steel_mechanism",1,3,3),("minecraft:oxidized_cut_copper",8,24,2),(SAL,4,12,5),(TOK,2,5,3)],[(.2,(BOX,)),(.1,(PAT,))])
    table("space_mars_greenhouse",[("northstar:martian_strawberry",6,16,5),("northstar:dormant_martian_seed",2,5,4),("northstar:dormant_martian_sapling",1,1,2)],[("minecraft:golden_apple",1,2,2),("minecraft:golden_carrot",4,10,3),("minecraft:bone_meal",8,24,4),("northstar:argyre_sapling",1,2,2),("northstar:mars_soil",8,24,2),("minecraft:honey_bottle",1,4,2),(TOK,2,5,4),("farmersdelight:vegetable_soup",1,3,2)],[(.08,(PAT,)),(.1,(BOX,)),(.02,("minecraft:enchanted_golden_apple",))])
    table("space_mars_relay",[("northstar:advanced_circuit",1,3,5),("bottledsun:relay_mast",1,3,4)],[("northstar:circuit",2,5,5),("tfmg:circuit_board",1,3,4),("tfmg:copper_wire",12,32,3),("ae2:engineering_processor",2,5,3),("minecraft:redstone",12,32,3),("minecraft:cookie",4,12,2),(TOK,2,6,4)],[(.15,(PAT,)),(.25,(BOX,))])
    table("space_mars_convoy",[("northstar:martian_steel_ingot",3,8,6),("northstar:raw_martian_iron_ore",12,28,3)],[("tfmg:gasoline_bucket",1,1,3),("tfmg:steel_mechanism",1,3,4),("tfmg:rubber_sheet",4,10,3),("minecraft:dried_kelp",8,20,2),("minecraft:compass",1,1,1),("bottledsun:survey_beacon",1,3,3),(SAL,4,10,4),(TOK,2,5,4)],[(.12,(PAT,)),(.2,(BOX,))])
    table("space_venus_refinery",[("bottledsun:flare_flask",1,3,4),("tfmg:plastic_sheet",12,28,4),("northstar:sulfuric_acid_bucket",1,1,2)],[("mekanism:dust_sulfur",8,20,4),("minecraft:quartz",12,28,4),("sta:yellowcake",3,8,3),("mekanism:ingot_lead",6,16,3),("sta:potassium_iodide",2,5,2),("tfmg:synthetic_leather",2,6,2),(TOK,3,6,4)],[(.18,(PAT,)),(.12,(BOX,))])
    table("space_venus_airship",[("minecraft:gold_ingot",8,20,4),("minecraft:emerald",4,12,3),(PAT,1,1,2)],[("minecraft:music_disc_strad",1,1,1),("minecraft:music_disc_mellohi",1,1,1),("minecraft:phantom_membrane",2,6,2),("minecraft:cake",1,1,3),("minecraft:name_tag",1,1,2),("minecraft:goat_horn",1,1,1),("minecraft:diamond",1,4,3),(TOK,4,9,5)],[(.2,(BOX,)),(.05,(SUN,))])
    table("space_mercury_foundry",[("northstar:tungsten_ingot",4,10,5),("bottledsun:flare_flask_full",1,2,3)],[("northstar:raw_tungsten_ore",8,20,4),("mekanism:ingot_steel",12,28,4),("tfmg:cast_iron_ingot",12,28,3),("create:blaze_cake",2,5,3),("northstar:martian_steel_ingot",2,6,3),("tfmg:fireproof_bricks",8,20,2),(TOK,3,6,4)],[(.15,(PAT,)),(.12,(BOX,))])
    table("space_mercury_vault",[(PAT,1,1,5),(BOX,1,1,3),("bottledsun:survey_beacon",3,6,3)],[("minecraft:book",3,9,3),("minecraft:paper",8,24,2),("minecraft:experience_bottle",6,16,4),("northstar:advanced_circuit",1,3,3),("minecraft:echo_shard",1,3,1),("minecraft:diamond",2,5,3),(TOK,5,10,5)],[(.12,(SUN,))])
    table("space_orbit_freighter",[("mekanism:ingot_steel",16,40,4),("mekanism:ingot_osmium",12,32,3),("tfmg:aluminum_ingot",16,40,3),("minecraft:copper_block",3,8,2)],[("create:cardboard",8,24,2),("create:builders_tea",2,6,3),("northstar:titanium_ingot",4,12,4),("tfmg:circuit_board",1,3,3),(H3,1,4,3),("minecraft:firework_rocket",8,24,3),(SAL,4,10,4),(TOK,3,6,4)],[(.12,(PAT,)),(.25,(BOX,))])
    table("space_orbit_yard",[(SAL,12,28,6),(BOX,1,1,3)],[("create:sturdy_sheet",3,8,4),("tfmg:steel_mechanism",2,4,4),("create:precision_mechanism",1,4,4),("northstar:titanium_plating",8,24,3),("northstar:rocket_thruster",1,1,1),("cgs:round_revolver",16,32,2),("minecraft:emerald",2,8,2),(TOK,4,8,4)],[(.12,(PAT,)),(.04,(SUN,))])
    table("space_orbit_ring",[("minecraft:cake",1,1,2),("create:chocolate_glazed_berries",3,8,2),("minecraft:music_disc_wait",1,1,1),("minecraft:music_disc_chirp",1,1,1),("bottledsun:survey_beacon",2,4,3),(H3,2,5,3)],[("minecraft:painting",1,3,2),("minecraft:candle",2,6,2),("minecraft:clock",1,1,1),("northstar:liquid_oxygen_bucket",1,1,2),("northstar:circuit",1,3,3),("minecraft:diamond",1,3,2),("minecraft:experience_bottle",4,10,3),(TOK,3,8,5)],[(.18,(PAT,)),(.15,(BOX,)),(.04,(SUN,))])
    # built by 61_space_life.js
    table("space_pod",[("northstar:titanium_ingot",6,14,4),(H3,2,5,3),("tfmg:circuit_board",2,4,3),("mekanism:ingot_osmium",12,28,3)],[("create:precision_mechanism",1,3,4),("tfmg:steel_mechanism",1,3,4),("northstar:circuit",1,4,4),("minecraft:diamond",1,3,3),("bottledsun:flare_flask",1,2,2),(SAL,4,10,4),(TOK,2,5,4)],[(.1,(PAT,))],(3,5))
    table("space_crate",[("northstar:martian_steel_ingot",2,5,4),("northstar:raw_martian_iron_ore",10,24,3),("minecraft:raw_gold_block",1,2,2)],[("minecraft:redstone_block",1,4,3),("northstar:raw_titanium_ore",6,16,4),("minecraft:cookie",4,12,2),("minecraft:brush",1,1,1),("northstar:circuit",1,3,3),(SAL,3,8,4),(TOK,2,4,4)],[(.08,(PAT,)),(.12,(BOX,)),(.05,("bottledsun:relay_mast",))],(2,3))
def main():
    n=0; sets={}
    for k,f in ALL.items():
        s=f().done(); b,p=s.save(); n+=b; pl=k.split("_")[0]; gi=GROUND.get(k,0); print(f"{k:18s} {s.size} blocks {b} palette {p}")
        w(f"worldgen/template_pool/space/{k}.json",{"fallback":"minecraft:empty","elements":[{"weight":1,"element":{"element_type":"minecraft:single_pool_element","location":f"bottledsun:space/{k}","projection":"rigid","processors":"minecraft:empty"}}]})
        if pl=="orbit": o={"type":"minecraft:jigsaw","biomes":f"#bottledsun:space/{pl}","step":"surface_structures","spawn_overrides":{},"start_pool":f"bottledsun:space/{k}","size":1,"start_height":{"type":"minecraft:uniform","min_inclusive":{"absolute":60},"max_inclusive":{"absolute":130}},"max_distance_from_center":80,"use_expansion_hack":False,"terrain_adaptation":"none"}
        else: o={"type":"haldensub:sited","biomes":f"#bottledsun:space/{pl}","step":"surface_structures","spawn_overrides":{},"start_pool":f"bottledsun:space/{k}","heightmap":"WORLD_SURFACE_WG","sunk":gi,"search":32,"max_drop":5 if gi else 6,"feet":0 if gi else 2,"terrain_adaptation":"none" if gi else "beard_thin"}
        w(f"worldgen/structure/space_{k}.json",o); w(f"tags/worldgen/structure/site/{k}.json",{"values":[f"bottledsun:space_{k}"]}); sets.setdefault(pl,[]).append(f"bottledsun:space_{k}")
    for k,v in {"orbital_station":"bottledsun:orbital_station","lunar_base":"northstar:lunar_base","martian_base":"northstar:martian_base"}.items(): w(f"tags/worldgen/structure/site/{k}.json",{"values":[v]})
    for pl,v in sets.items():
        a,b,salt,ex=SETS[pl]; q={"type":"minecraft:random_spread","spacing":a,"separation":b,"salt":salt}
        if ex: q["exclusion_zone"]={"other_set":ex[0],"chunk_count":ex[1]}
        w(f"worldgen/structure_set/space_{pl}.json",{"structures":[{"structure":x,"weight":1} for x in v],"placement":q}); w(f"tags/worldgen/biome/space/{pl}.json",{"values":BIO[pl]})
    # silent advancements: 61_space_life.js grants them, quests can ask for them
    for k in ADV: w(f"advancement/space/{k}.json",{"criteria":{"done":{"trigger":"minecraft:impossible"}},"requirements":[["done"]]})
    loot(); print("structures",len(ALL),"blocks",n)
if __name__=="__main__": main()
