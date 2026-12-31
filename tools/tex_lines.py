"""textures for the long lines (items5.js). Everything is drawn here, nothing is copied. Fluids are tinted by KubeJS, so they need no files.
  python3 tex_lines.py          writes the textures and models, and lines_preview.png in /tmp"""
import json,math,random,os
from PIL import Image
O="overrides/kubejs/assets/bottledsun/"; ID=O+"textures/item/"; BD=O+"textures/block/"; M=O+"models/block/"
for d in(ID,BD,M): os.makedirs(d,exist_ok=True)
random.seed(3105)
items=[];blocks=[]
def cl(v): return max(0,min(255,int(v)))
def sh(c,k): return tuple(cl(x*k) for x in c[:3])
def nz(c,a): k=random.randint(-a,a); return tuple(cl(x+k) for x in c[:3])
def mixc(a,b,t): return tuple(x*(1-t)+y*t for x,y in zip(a,b))
def paint(fn,path,line=None):
    im=Image.new("RGBA",(16,16)); p=im.load()
    for y in range(16):
        for x in range(16):
            c=fn(x,y)
            if c: p[x,y]=tuple(cl(v) for v in c[:3])+((c[3] if len(c)>3 else 255),)
    if line:
        s=im.copy().load()
        for y in range(16):
            for x in range(16):
                if s[x,y][3]==0 and any(0<=x+a<16 and 0<=y+b<16 and s[x+a,y+b][3]>0 for a,b in((1,0),(-1,0),(0,1),(0,-1))): p[x,y]=tuple(line)+(255,)
    im.save(path); return im
def item(n,fn,line=(24,24,30)): paint(fn,ID+n+".png",line); items.append(n)
def block(n,fn,save=None): paint(fn,BD+(save or n)+".png"); blocks.append(save or n)
def spark(x,y,m,r=0): return (x*7+y*11+r)%m==0
# ---- shapes
def pile(c,glint=None,seed=0):
    """a heap of dust, lit from the top left"""
    h=[0,0,2,4,5,7,8,9,9,8,7,6,4,3,1,0]
    def f(x,y):
        top=14-h[x]
        if h[x]==0 or y<top or y>13: return None
        k=1.25-.05*(x-3)-.045*(y-top); q=random.Random(x*31+y*17+seed).random()
        if glint and q>.84: return glint
        return sh(c,k*(.86+.28*q))
    return f
def rubble(c,c2,seed=0,pts=((5,10,3.6),(10,10,3.4),(8,6,3.0))):
    def f(x,y):
        o=None
        for i,(cx,cy,r) in enumerate(pts):
            d=math.hypot(x-cx,y-cy)+((x*5+y*3+seed+i)%3)*.35
            if d<r: o=sh(c2 if (x*3+y*5+i+seed)%7==0 else c,1.3-.11*(x-cx+y-cy)-.1*d)
        return o
    return f
def ingot(c,hot=None):
    R=["................","................","................","................",".......hhhhhh...","....hhhhhhhaad..","..hhhhhhhaaadbb.",".hhhhhhaaaadbbb.",".aaaaaaaaadbbb..",".aaaaaaaaabbbb..",".daaaaaaadbbb...",".ddddddddbb.....","................","................","................","................"]
    k={"h":1.35,"a":1.0,"d":.78,"b":.58}
    def f(x,y):
        ch=R[y][x]
        if ch==".": return None
        if hot and ch in"ad" and (x+y*2)%7==0: return hot
        return sh(c,k[ch])
    return f
def nugget(c,hot=None):
    def f(x,y):
        d=math.hypot((x-7.5)*.9,(y-8.5)*1.15)
        if d>4.2 or (x<5 and y<7): return None
        if hot and (x,y) in((8,9),(9,8),(7,10)): return hot
        return sh(c,1.35-.09*(x+y-11)-.04*d)
    return f
def disc(face,rim,pattern,r=6.4):
    def f(x,y):
        d=math.hypot(x-7.5,y-7.5)
        if d>r or y>12.6: return None
        if d>r-1.1 or y>11.6: return sh(rim,1.2 if x+y<14 else .8)
        return pattern(x,y,sh(face,1.18-.025*(x+y)))
    return f
def chip(body,core,mark):
    def f(x,y):
        if 4<=x<=11 and 4<=y<=11:
            if (x,y)==(5,5): return (230,230,230)
            if 6<=x<=9 and 6<=y<=9: return mark(x-6,y-6) or core
            return sh(body,1.25 if x==4 or y==4 else .7 if x==11 or y==11 else 1)
        if (x in(2,3,12,13) and y in(5,7,8,10)) or (y in(2,3,12,13) and x in(5,7,8,10)): return (214,184,96) if (x+y)%2 else (170,138,62)
    return f
# ---- the Nodule Line
item("nodule_fines",pile((66,60,70),(126,196,204)))
item("nodule_matte",rubble((118,104,96),(214,176,112),2))
item("leach_residue",pile((92,72,58),(196,150,120),4))
item("noble_sand",pile((176,164,150),(250,248,240),7))
item("benthic_residue",rubble((34,30,48),(70,120,150),1))
item("platinum_nugget",nugget((196,206,214),(255,255,255))); item("platinum_ingot",ingot((192,202,212),(246,252,255)))
item("benthium_nugget",nugget((46,60,110),(110,240,240))); item("benthium_ingot",ingot((44,56,104),(104,236,238)))
item("manganese_dust",pile((112,84,100),(196,150,176),9))
# ---- the Cinder and Slag Line
def scrap(x,y):
    a=(x-6)**2+(y-10)**2
    if 6<a<18 and (x+y)%5: return sh((150,108,74),1.2-.05*(x+y-10))
    if abs(x-y-3)<=1 and 3<x<14 and 1<y: return sh((132,136,142),1.25-.05*x)
    if 9<=x<=13 and 9<=y<=13: return (70,72,80) if x in(9,13) or y in(9,13) else (178,82,46)
item("machine_scrap",scrap)
def shard(c,e):
    def f(x,y):
        t=(x+(15-y))/2; w=abs((x-(15-y)))/2
        if 2<t<13 and w<min(2.4,(t-1.5)*.55,(13.6-t)*.8): return e if w<.6 else sh(c,1.2 if x<15-y else .75)
    return f
item("hotwork_shard",shard((124,112,118),(255,166,84)))
def wool(x,y):
    d=math.hypot(x-7.5,y-8)
    if d<6.3+.5*math.sin(x*2.1+y): return sh((168,160,144),1.12-.035*(x+y-14)+.16*math.sin(x*1.6+math.sin(y*1.3)*2.2))
item("slag_wool",wool)
item("flue_dust",pile((86,86,96),(170,226,190),12))
def tile(x,y):
    if 2<=x<=13 and 3<=y<=12:
        if x in(2,13) or y in(3,12): return sh((206,170,124),1.2 if x==2 or y==3 else .66)
        if x in(7,8) and y in(7,8): return (120,190,240)
        return sh((206,170,124),.98 if (x+y)%5 else .84)
item("refractory_tile",tile); item("hotwork_ingot",ingot((96,84,96),(255,150,70)))
# ---- the Trinity Line
item("trinity_frit",rubble((116,206,160),(220,255,226),3)); item("shocked_grit",pile((84,66,104),(190,130,230),5)); item("hot_fines",pile((92,104,62),(214,255,90),8))
def quasi(core,edge,r):
    def f(x,y):
        dx,dy=x-7.5,y-7.8; d=math.hypot(dx,dy); a=math.atan2(dy,dx)+math.pi/2; R=r*(.86+.14*math.cos(a*5))
        if d>R: return None
        s=int((a%(2*math.pi))/(2*math.pi/10)); k=(1.28,.9,1.12,.78,1.2,.7,.95,.66,1.05,.84)[s]
        return edge if d<1.3 else sh(mixc(core,edge,.25 if (s+int(d))%2 else 0),k)
    return f
item("quasi_seed",quasi((104,84,130),(170,255,200),4.2)); item("quasicrystal",quasi((96,190,170),(246,255,236),6.9))
def film(x,y):
    q=y-3-round(1.2*math.sin(x*.6))
    if 1<=x<=14 and 0<=q<=8:
        if q in(0,8) or x in(1,14): return (150,166,190)
        return sh((206,222,240),1.18 if (x+q)%6<2 else .92) if (x+q)%9 else (255,226,150)
item("mirror_film",film)
def exotic(x,y):
    e=min(x-2,13-x,y-2,13-y)
    if e<0: return None
    if e==0: return (120,126,140) if (x+y)%3 else (70,74,86)
    d=math.hypot(x-7.5,y-7.5); a=math.atan2(y-7.5,x-7.5)
    if d<1.6: return (10,4,20)
    return sh((210,90,255) if math.sin(a*3+d*1.5)>0 else (60,220,255),1.15-.11*d)
item("exotic_matter",exotic)
# ---- the Chip Fab
item("red_mud",pile((164,64,40),(206,104,66),6)); item("rare_mud",pile((132,96,72),(206,120,230),10)); item("didymium_dust",pile((150,110,190),(224,190,255),11))
def drop(x,y):
    d=math.hypot((x-7.5)*.8,(y-9)*1.25)
    if d<4.8: return (250,252,255) if (x,y) in((5,7),(6,7),(5,8)) else sh((170,184,206),1.2-.05*(x+y-12))
item("gallium_dust",drop)
def magnet(x,y):
    d=math.hypot(x-7.5,y-6.5)
    if y<=7 and 2.6<d<6: return sh((90,60,150),1.25-.05*(x+y-6))
    if 7<y<=13 and (2<=x<=4 or 11<=x<=13): return (226,230,238) if y>10 else sh((90,60,150),1.0 if x<8 else .8)
item("supermagnet",magnet)
def boule(x,y):
    if 5<=x<=10 and 3<=y<=13: return sh((96,104,132),(.75,1.0,1.45,1.15,.9,.62)[x-5]*(1 if y%4 else .92))
    if y in(1,2) and abs(x-7.5)<y-.2: return (150,160,190)
item("silicon_boule",boule)
item("silicon_wafer",disc((120,130,166),(70,78,104),lambda x,y,c:(210,220,245) if x-y in(1,2) else c))
item("etched_wafer",disc((110,120,150),(70,78,104),lambda x,y,c:(74,82,112) if x%3==1 or y%3==1 else c))
item("doped_wafer",disc((110,120,150),(70,78,104),lambda x,y,c:(74,82,112) if x%3==1 or y%3==1 else ((232,176,84),(120,220,170),(150,130,230))[(x//3+y//3)%3]))
item("chip_a",chip((36,40,52),(255,206,92),lambda x,y:(255,246,200) if x==y or x+y==3 else None))
item("chip_b",chip((36,40,52),(150,170,190),lambda x,y:(210,226,240) if y==1 else None))
item("chip_c",chip((52,46,44),(130,96,70),lambda x,y:(40,30,28) if (x,y) in((0,0),(1,1),(1,2),(2,3)) else None))
def board(x,y):
    if 1<=x<=14 and 3<=y<=12:
        if x in(1,14) or y in(3,12): return sh((44,112,72),.65)
        if 6<=x<=9 and 6<=y<=9: return (60,64,78) if x in(6,9) or y in(6,9) else (24,28,34)
        return (206,170,80) if (y in(5,10) and x%3==0) or (x in(3,12) and y%2) else (44,112,72)
item("incomplete_board",board)
# ================= blocks
def edge(x,y,c,hi=1.18,lo=.7): return sh(c,lo) if x==15 or y==15 else sh(c,hi) if x==0 or y==0 else c
def soft(seed,n=5):
    r=random.Random(seed); g=[[r.random() for _ in range(n)] for _ in range(n)]
    def f(x,y):
        u,v=x*n/16,y*n/16; i,j=int(u),int(v); a,b=u-i,v-j; a=a*a*(3-2*a); b=b*b*(3-2*b); q=lambda s,t:g[t%n][s%n]
        return (q(i,j)*(1-a)+q(i+1,j)*a)*(1-b)+(q(i,j+1)*(1-a)+q(i+1,j+1)*a)*b
    return f
def rock(c,seed,var=5): s=soft(seed); t=soft(seed+9,8); return lambda x,y:nz(sh(c,.74+.34*s(x,y)+.18*t(x,y)),var)
bas=rock((52,46,50),1)
def smoker(x,y):
    d=math.hypot(x-7.5,y-7.5)+.5*math.sin(x*1.7+y); 
    return nz((255,190,80),8) if d<2 else nz((226,92,32),10) if d<3.4 else nz((112,46,30),8) if d<4.8 else bas(x,y) if (x*3-y*2)%13 else (150,58,30)
block("smoker_vent",smoker)
cr=rock((96,74,80),4); cs=soft(41,6)
block("manganese_crust",lambda x,y:nz((60,48,60),4) if cs(x,y)>.62 else nz((186,124,130),6) if .54<cs(x,y)<=.62 else cr(x,y))
os_=soft(17,4); ob=rock((40,92,84),8)
block("ooze_bed",lambda x,y:nz((150,255,214),6) if os_(x,y)>.7 else nz((82,224,180),8) if os_(x,y)>.52 else ob(x,y))
def heap(x,y):
    s=soft(23,5)(x,y); c=(118,84,62) if s>.6 else (94,96,102) if s>.42 else (64,54,50)
    if (x-4)**2+(y-4)**2 in(4,5,8): return (164,160,150)
    if 9<=x<=13 and y in(10,11): return (178,82,46)
    if (x-11)**2+(y-5)**2<3: return (200,152,80)
    return nz(sh(c,.75 if (x*2+y*3)%7==0 else 1),8)
block("scrap_heap",heap)
sk=rock((60,52,52),12)
block("slag_crust",lambda x,y:nz((255,150,60),10) if abs(y-(5+2.4*math.sin(x*.55)))<.6 or abs(x-(10+2*math.sin(y*.6)))<.6 else nz((120,120,112),7) if soft(50,4)(x,y)>.6 else sk(x,y))
fk=rock((176,170,164),15)
def bolt(x,y):
    a=abs(x-(7+3.2*math.sin(y*.9)+(y%4>1)*1.6)); b=abs(x-(12-.5*y)) if y>7 else 9; m=min(a,b)
    return nz((246,252,255),3) if m<.8 else nz((130,206,255),6) if m<1.8 else fk(x,y)
block("fulgurite",bolt)
ak=rock((150,150,142),20)
block("fallout_ash",lambda x,y:nz((206,240,110),8) if spark(x,y,37,5) else ak(x,y))
bk=rock((70,58,84),6); BS_=[(2,3),(9,1),(13,5),(5,8),(11,10),(1,12),(7,14),(14,13)]
block("bloom_bed",lambda x,y:nz((190,255,214),5) if (x,y) in BS_ else nz((110,214,160),6) if any(abs(x-a)+abs(y-b)==1 for a,b in BS_) else bk(x,y))
# plants made of glass and goo: two crossed planes
def cross(n,fn):
    block(n,fn); json.dump({"parent":"minecraft:block/cross","render_type":"minecraft:cutout","textures":{"cross":f"bottledsun:block/{n}","particle":f"bottledsun:block/{n}"}},open(M+n+"_base.json","w"))
def lamp(x,y):
    d=math.hypot((x-7.5)*.95,y-5)
    if d<4.3: return (255,255,220) if d<1.5 else (190,255,180) if d<2.9 else (82,214,160)
    if y>=9 and abs(x-(7.5+.8*math.sin(y*.9)))<1: return sh((48,130,110),1.2-.05*(y-9))
    if y>12 and x in(4,11) and (x+y)%2: return (60,170,140)
cross("spore_lamp",lamp)
def bloom(x,y):
    for bx,h,l in((7.5,14,0),(3.5,8,1.5),(11.8,10,-1.2),(5.8,11,.6),(9.8,7,-.4)):
        t=15-y
        if 0<=t<=h and abs(x-(bx-l*t/8))<max(.6,1.6*(1-t/(h+1))): return (236,255,240) if abs(x-(bx-l*t/8))<.55 else sh((130,226,176),.75+.05*t)
cross("glass_bloom",bloom)
# the bench: a hood, a window and a strip of very clean light
W=(206,212,220)
def bench_side(x,y):
    c=nz(edge(x,y,W),3)
    if 2<=x<=13 and 3<=y<=9: c=(70,86,104) if x in(2,13) or y in(3,9) else (232,250,255) if y==4 else nz((150,206,226),5) if (x-y)%6 else (214,240,250)
    if y==12 and 2<=x<=13: c=(96,104,116)
    if y==12 and x in(3,5): c=(110,230,150) if x==3 else (255,206,92)
    return c
def bench_top(x,y):
    c=nz(edge(x,y,W),3)
    if 2<=x<=13 and 2<=y<=13: c=(92,100,112) if x in(2,13) or y in(2,13) else nz((44,50,58),3) if y%2 else nz((176,184,194),4)
    return c
block("clean_bench",bench_side,"clean_bench_side"); block("clean_bench",bench_top,"clean_bench_top")
json.dump({"parent":"minecraft:block/cube_bottom_top","textures":{"top":"bottledsun:block/clean_bench_top","side":"bottledsun:block/clean_bench_side","bottom":"bottledsun:block/works_plating"}},open(M+"clean_bench_base.json","w"))
# ---- preview
n=len(items)+len(blocks); w=9; pv=Image.new("RGBA",(w*76,((n+w-1)//w)*76),(60,60,66,255))
for i,(d,k) in enumerate([(ID,k) for k in items]+[(BD,k) for k in blocks]):
    im=Image.open(d+k+".png").resize((64,64),0); pv.paste(im,((i%w)*76+6,(i//w)*76+6),im)
pv.save("/tmp/lines_preview.png"); print(len(items),"items",len(blocks),"block textures")
