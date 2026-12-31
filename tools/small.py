"""the Small (bottledsun:small): a flat silicon plain that costs next to nothing, and one city of chip parts round the player's die.
  python3 small.py          writes the dimension, biome, features, advancements and 25 structure pieces (48 wide)
  python3 small.py draw     also draws shots/small.png from the real blocks and textures
62_small.js lays the pieces once with /place template, the die first. If the scenery changes, raise SM.ver there."""
import json,os,sys,math,random,nbtlib
from nbtlib import tag as t
D="overrides/kubejs/data/bottledsun/"; B="bottledsun:"
def w(p,o): os.makedirs(os.path.dirname(D+p),exist_ok=True); json.dump(o,open(D+p,"w"),indent=1)
# ---- the world. Nether effects mean no sky, only a purple haze, which is cheap to draw and hides the edge of the city
w("dimension_type/small.json",{"ambient_light":0.55,"bed_works":True,"coordinate_scale":1.0,"effects":"minecraft:the_nether","fixed_time":18000,"has_ceiling":False,"has_raids":False,"has_skylight":False,"height":256,"infiniburn":"#minecraft:infiniburn_overworld","logical_height":256,"min_y":0,"monster_spawn_block_light_limit":0,"monster_spawn_light_level":0,"natural":False,"piglin_safe":False,"respawn_anchor_works":False,"ultrawarm":False})
w("dimension/small.json",{"type":B+"small","generator":{"type":"minecraft:flat","settings":{"biome":B+"small","features":True,"lakes":False,"layers":[{"block":"minecraft:air","height":48},{"block":B+"sm_silicon","height":16}],"structure_overrides":[]}}})
ST=lambda n:{"type":"minecraft:simple_state_provider","state":{"Name":B+n}}
# far away: solder dots in the ground and lonely pins, so the plain is not empty if you fly off
w("worldgen/configured_feature/small_dot.json",{"type":"minecraft:disk","config":{"state_provider":{"fallback":ST("sm_tin"),"rules":[]},"target":{"type":"minecraft:matching_blocks","blocks":B+"sm_silicon"},"radius":{"type":"minecraft:uniform","min_inclusive":2,"max_inclusive":5},"half_height":1}})
w("worldgen/configured_feature/small_pin.json",{"type":"minecraft:block_column","config":{"direction":"up","allowed_placement":{"type":"minecraft:matching_blocks","blocks":"minecraft:air"},"prioritize_tip":False,"layers":[{"height":{"type":"minecraft:uniform","min_inclusive":3,"max_inclusive":14},"provider":ST("sm_gold")},{"height":1,"provider":ST("sm_glow")}]}})
for n,c in(("dot",5),("pin",3)): w(f"worldgen/placed_feature/small_{n}.json",{"feature":B+"small_"+n,"placement":[{"type":"minecraft:rarity_filter","chance":c},{"type":"minecraft:in_square"},{"type":"minecraft:height_range","height":{"type":"minecraft:constant","value":{"absolute":63 if n=="dot" else 64}}}]})
w("worldgen/biome/small.json",{"carvers":{},"downfall":0.0,"effects":{"fog_color":0x3B1F6B,"sky_color":0x3B1F6B,"water_color":0x6A4BD0,"water_fog_color":0x1B0F3A,"particle":{"options":{"type":"minecraft:dust","color":[0.75,0.5,1.0],"scale":0.7},"probability":0.0012},
 "ambient_sound":"minecraft:ambient.warped_forest.loop","additions_sound":{"sound":"minecraft:block.amethyst_block.chime","tick_chance":0.002},"music":{"sound":"minecraft:music.end","min_delay":1200,"max_delay":6000,"replace_current_music":False}},
 "features":[[B+"small_dot",B+"small_pin"]],"has_precipitation":False,"spawn_costs":{},"spawners":{k:[] for k in("ambient","axolotls","creature","misc","monster","underground_water_creature","water_ambient","water_creature")},"temperature":0.8})
w("advancement/places/small.json",{"criteria":{"there":{"trigger":"minecraft:changed_dimension","conditions":{"to":B+"small"}}}})
for a in("there","doorbell","counter","sorter","memory","mind","six","nine","halden","notes"): w(f"advancement/small/{a}.json",{"criteria":{"done":{"trigger":"minecraft:impossible"}},"requirements":[["done"]]})
# ---- the city. One dictionary in world coordinates, cut into tiles at the end
E=120; T=48; Y0=56; G=63      # G is the ground block, so things stand on 64
g={}; R=random.Random(88)
AIR="minecraft:air"
def put(x,y,z,n,**p):
    if -E<=x<E and -E<=z<E and Y0<=y<Y0+T: g[(int(x),int(y),int(z))]=(n if ":" in n else B+n,tuple(sorted(p.items())))
def box(x0,y0,z0,x1,y1,z1,n):
    for x in range(min(x0,x1),max(x0,x1)+1):
        for y in range(y0,y1+1):
            for z in range(min(z0,z1),max(z0,z1)+1): put(x,y,z,n)
def clear(x0,z0,x1,z1): return all((x,y,z) not in g for x in range(x0,x1+1) for z in range(z0,z1+1) for y in range(64,70))
BUSY=[(-22,-26,22,22)]      # keep the middle open
def free(x0,z0,x1,z1,pad=2):
    if x0<-E+2 or z0<-E+2 or x1>E-3 or z1>E-3: return False
    return all(x1+pad<a or x0-pad>c or z1+pad<b or z0-pad>d for a,b,c,d in BUSY)
def claim(x0,z0,x1,z1): BUSY.append((x0,z0,x1,z1))
# -- the plaza, the die, the desk and the board
for x in range(-20,20):
    for z in range(-22,21): put(x,G,z,"sm_silicon")
for x in range(-19,19):
    for z in range(-21,20):
        if max(abs(x+.5),abs(z+.5)+(-1 if z<0 else 0))==17.5: put(x,G,z,"sm_glow" if (x+z)%3 else "sm_rim")
box(-14,G,-14,13,G,13,"sm_rim"); box(-12,G,-12,11,G,11,"sm_die")
for x,z in((-14,-14),(13,-14),(-14,13),(13,13)): box(x,64,z,x,67,z,"sm_gold"); put(x,68,z,"sm_glow")
for x,n in((-11,"sm_exit"),(-7,"sm_brief"),(-4,"sm_tray"),(0,"sm_test"),(4,"sm_save"),(7,"sm_print"),(10,"sm_wipe")): put(x,64,14,n); put(x,G,14,"sm_glow"); put(x,G,15,"sm_glow")
box(-15,64,-18,14,79,-18,"sm_board"); box(-16,64,-18,-16,80,-18,"sm_gold"); box(15,64,-18,15,80,-18,"sm_gold"); box(-16,80,-18,15,80,-18,"sm_gold"); box(-16,64,-19,15,64,-19,"sm_gold")
# -- copper streets: bundles of three lanes that run out from the die and turn at 45 degrees, with a clock line down the middle one
def street(x,z,dx,dz,plan,lanes=(-3,0,3)):
    """plan: a list of (length, turn), turn is -1, 0 or 1 steps of 45 degrees"""
    ang=[(0,-1),(1,-1),(1,0),(1,1),(0,1),(-1,1),(-1,0),(-1,-1)]; k=ang.index((dx,dz)); pts=[]
    for n,turn in plan:
        for _ in range(n): pts.append((x,z,k)); x+=ang[k][0]; z+=ang[k][1]
        k=(k+turn)%8
    for i,(x,z,k) in enumerate(pts):
        a=ang[(k+2)%8]; dg=k%2
        for L in lanes:
            q=L if not dg else round(L*.75)
            cx,cz=x+a[0]*q,z+a[1]*q
            for sx in(-1,0,1):
                for sz in(-1,0,1):
                    if abs(sx)+abs(sz)<2 or not dg:
                        c=(cx+sx,G+1,cz+sz)
                        if g.get(c,(None,))[0]!=B+"sm_glow": put(*c,"sm_copper")
            if L==0: put(cx,G+1,cz,"sm_glow")
    xs=[p[0] for p in pts]; zs=[p[1] for p in pts]
    for i in range(0,len(pts),6): x,z,_=pts[i]; claim(x-6,z-6,x+6,z+6)
street(-22,-6,-1,0,[(18,1),(22,-1),(60,0)]); street(22,4,1,0,[(14,1),(26,-1),(62,0)]); street(6,24,0,1,[(16,-1),(16,1),(64,0)]); street(-8,-28,0,-1,[(10,1),(24,-1),(58,0)])
street(24,-14,1,0,[(8,-1),(30,1),(60,0)],(-3,3)); street(-22,14,-1,0,[(6,-1),(34,1),(60,0)],(-3,3))
# -- engravings (62_small.js has the same places in SM.notes)
NOTES=[(-34,27),(38,-30),(-44,-38),(50,36),(4,58)]
for x,z in NOTES: claim(x-2,z-2,x+2,z+2)
# -- the teapot, scratched in gold on the ground north west. Somebody drew it by hand
POT=["................................","............####................","...........#....#...............","............####................",".........###....###.............",".......##..........##...........","......################.........#","..###.#..............#........##",".#...##..............##......#.#","#....#................#.....#..#","#....#................##...#..#.","#....#.................#..#..#..",".#...#.................###..#...",".#...#.....................#....","..#..#....................#.....","...#.#..................##......","....##.................#........",".....#................#.........",".....##..............##.........","......##............##..........","........############............","......################.........."]
px,pz=-84,-64; claim(px-2,pz-2,px+len(POT[0])+1,pz+len(POT)+1)
for j,row in enumerate(POT):
    for i,c in enumerate(row):
        if c=="#": put(px+i,G,pz+j,"sm_gold")
# -- a crumb. It is enormous
cx,cz=62,44; claim(cx-13,cz-11,cx+13,cz+11)
for x in range(cx-13,cx+14):
    for y in range(64,82):
        for z in range(cz-11,cz+12):
            a,b,c=(x-cx)/12,(y-68)/11,(z-cz)/9.5; q=a*a+b*b*(1.3 if y>68 else .6)+c*c+.16*math.sin(x*.9+z*.4)+.14*math.sin(y*1.1+x*.5)+.13*math.cos(z*.8-y*.6)
            if q<1:
                h=math.sin(x*.55+3)*math.sin(y*.7)*math.sin(z*.6+1)
                if h<.52: put(x,y,z,"sm_crumb")
# hollow it, nobody will ever see the inside
for k in [k for k,v in g.items() if v[0]==B+"sm_crumb" and all(g.get((k[0]+a,k[1]+b,k[2]+c),(0,))[0]==B+"sm_crumb" for a,b,c in((1,0,0),(-1,0,0),(0,1,0),(0,-1,0),(0,0,1),(0,0,-1)))]: g[k]=("minecraft:air",())
for k in [k for k,v in g.items() if v[0]=="minecraft:air"]: del g[k]
# -- capacitor towers: round cans on a tin foot, a seam up the side, some of them lit from inside
def tower(x,z,r,h):
    claim(x-r-2,z-r-2,x+r+2,z+r+2)
    for a in range(-r-2,r+3):
        for c in range(-r-2,r+3):
            d=math.hypot(a,c)
            if d<=r+1.6: put(x+a,64,z+c,"sm_tin")
            if d<=r+.4:
                rim=d>r-.8
                for y in range(65,64+h):
                    if rim: put(x+a,y,z+c,"sm_glow" if (y-64)%11==5 and h>16 else "sm_tin" if (y-64)%11==6 else "sm_cap")
                put(x+a,64+h,z+c,"sm_cap" if d<=r-.9 or not rim else "sm_tin")
# -- fin transistors: rows of thin glass blades with a gold gate laid across them, and a canyon you can walk through between the rows
def fins(x,z,n,L,h,alongx):
    W=n*4; a,b=(L,W) if alongx else (W,L); claim(x,z,x+a,z+b)
    for i in range(n):
        for u in range(L):
            for y in range(64,64+h):
                for s in(0,1):
                    p=(x+u,z+i*4+s) if alongx else (x+i*4+s,z+u)
                    m="sm_fin" if y<64+h*.45 else "sm_glass"
                    if s==0 or m=="sm_fin": put(p[0],y,p[1],m)
    for q in(L//4,L//2,3*L//4):
        for v in range(-1,W):
            for o in(0,1,2):
                p=(x+q+o,z+v) if alongx else (x+v,z+q+o); put(p[0],64+h,p[1],"sm_gold" if o!=1 else "sm_glow")
                if v in(-1,W-1):
                    for y in range(64,64+h): put(p[0],y,p[1],"sm_gold")
# -- solder balls
def ball(x,z,r):
    claim(x-r,z-r,x+r,z+r)
    for a in range(-r,r+1):
        for b in range(-r,r+1):
            for c in range(-r,r+1):
                d=math.sqrt(a*a+b*b+c*c)
                if r-1.2<d<=r+.3 and 64+b+int(r*.7)>=64: put(x+a,64+b+int(r*.7),z+c,"sm_tin")
# -- bond wires: gold ropes that leap from the ring round the die out over the city. You can walk along them
def wire(x0,z0,x1,z1,top,r=1.35):
    n=int(math.hypot(x1-x0,z1-z0)*2.4)
    for i in range(n+1):
        f=i/n; u=f**.8; x=x0+(x1-x0)*f; z=z0+(z1-z0)*f; y=65+top*math.sin(math.pi*u)**.8 if 0<u<1 else 65
        for a in range(-2,3):
            for b in range(-2,3):
                for c in range(-2,3):
                    if a*a+b*b+c*c<=r*r*1.25 and y+b>=64: put(round(x)+a,round(y)+b,round(z)+c,"sm_gold")
    for x,z in((x0,z0),(x1,z1)):
        for a in range(-3,4):
            for c in range(-3,4):
                if math.hypot(a,c)<3.4: put(x+a,64,z+c,"sm_gold")
W=[((-18,-20),(-74,-88),30),((18,-20),(82,-70),34),((19,10),(104,22),28),((-20,8),(-106,34),33),((-15,19),(-52,92),30),((16,19),(48,98),35),((0,-24),(20,-108),32)]
for a,b,h in W: claim(b[0]-4,b[1]-4,b[0]+4,b[1]+4); claim(a[0]-2,a[1]-2,a[0]+2,a[1]+2)
fins(30,-58,6,34,17,True); fins(-66,28,7,28,20,False); fins(-60,-34,5,24,14,True); fins(28,50,5,26,15,True)
for x,z,r,h in((36,16,5,24),(-38,-24,4,17),(-32,42,5,30),(26,-28,4,15),(76,-20,7,38),(-84,8,7,34),(24,84,6,28),(-20,72,5,22),(-20,-58,5,26),(60,-88,7,36),(88,60,6,30),(-94,66,8,40),(100,-44,6,26)):
    if free(x-r-2,z-r-2,x+r+2,z+r+2,0): tower(x,z,r,h)
for _ in range(1500):
    x,z=R.randint(-112,112),R.randint(-112,112); d=math.hypot(x,z)
    if d<30: continue
    k=R.random()
    if k<.3:
        r=R.choice((2,3,3,4)); h=R.randint(8,14+int(d/6))
        if h<44 and free(x-r-2,z-r-2,x+r+2,z+r+2): tower(x,z,r,h)
    elif k<.5:
        r=R.choice((3,4,6))
        if free(x-r,z-r,x+r,z+r): ball(x,z,r)
    elif k<.75:
        L,n=R.choice(((14,3),(18,4),(22,3))); ax=R.random()<.5; a,b=(L,n*4) if ax else (n*4,L)
        if free(x,z,x+a,z+b): fins(x,z,n,L,R.randint(8,15),ax)
    else:   # small parts: low tin blocks with gold feet
        a,b,h=R.randint(4,9),R.randint(3,5),R.randint(3,6)
        if free(x,z,x+a,z+b): claim(x,z,x+a,z+b); box(x,64,z,x+a,64+h,z+b,"sm_cap"); box(x,64,z,x,64+h,z+b,"sm_tin"); box(x+a,64,z,x+a,64+h,z+b,"sm_tin"); box(x+2,64+h,z+1,x+a-2,64+h,z+b-1,"sm_glow")
for a,b,h in W: wire(*a,*b,h)
# streets go under everything: nothing may stand on the die, the desk or the way to them
for k in [k for k in g if -13<=k[0]<=12 and -13<=k[2]<=13 and k[1]>=64 and g[k][0]!=B+"sm_glow" and g[k][0]!=B+"sm_gold"]: del g[k]
for k in [k for k in g if -12<=k[0]<=11 and -12<=k[2]<=11 and k[1]>=64]: del g[k]
for x,z in NOTES:
    for a in(-1,0,1):
        for c in(-1,0,1):
            put(x+a,64,z+c,"sm_tin")
            for y in range(65,69): g.pop((x+a,y,z+c),None)
    put(x,65,z,"sm_note")
def save():
    os.makedirs(D+"structure/small",exist_ok=True); tot=0; mx=0
    for i in range(5):
        for j in range(5):
            x0,z0=-E+i*T,-E+j*T; c=[(k,v) for k,v in g.items() if x0<=k[0]<x0+T and z0<=k[2]<z0+T]; c.sort(key=lambda a:(a[0][1],a[0][0],a[0][2])); pal=[];pi={};bl=[]
            for k,v in c:
                if v not in pi: pi[v]=len(pal); pal.append(v)
                bl.append(t.Compound({"pos":t.List[t.Int]([t.Int(k[0]-x0),t.Int(k[1]-Y0),t.Int(k[2]-z0)]),"state":t.Int(pi[v])}))
            nbtlib.File({"DataVersion":t.Int(3955),"size":t.List[t.Int]([t.Int(T)]*3),"palette":t.List[t.Compound]([t.Compound({"Name":t.String(n),**({"Properties":t.Compound({a:t.String(b) for a,b in p})} if p else {})}) for n,p in pal]),"blocks":t.List[t.Compound](bl),"entities":t.List[t.Compound]([])},gzipped=True).save(D+f"structure/small/t_{i}_{j}.nbt")
            tot+=len(bl); mx=max(mx,len(bl))
    print("pieces 25, blocks",tot,"biggest piece",mx,"highest",max(k[1] for k in g))
if __name__=="__main__":
    save()
    if "draw" in sys.argv: import runpy; sys.modules["small_city"]=type(sys)("small_city"); sys.modules["small_city"].g=g; runpy.run_path("shots/small_render.py",run_name="__main__")
