"""textures, models and blockstates for the Small (items6.js). Everything is drawn here, nothing is copied.
  python3 tex_small.py          writes the files, and a contact sheet in /tmp/small/tex.png
The blockstates folder is needed: our files win over the plain ones KubeJS makes, and that is how wires join up and light."""
import json,math,random,os
from PIL import Image,ImageDraw
O="overrides/kubejs/assets/bottledsun/"; BD=O+"textures/block/"; ID=O+"textures/item/"; M=O+"models/block/"; BS=O+"blockstates/"
for d in(BD,ID,M,BS): os.makedirs(d,exist_ok=True)
random.seed(626)
sheet=[]
cl=lambda v:max(0,min(255,int(v)))
sh=lambda c,k:tuple(cl(x*k) for x in c[:3])
mx=lambda a,b,t:tuple(x*(1-t)+y*t for x,y in zip(a,b))
def nz(c,a): k=random.randint(-a,a); return tuple(cl(x+k) for x in c[:3])
def pic(fn,path,frames=1,meta=None):
    im=Image.new("RGBA",(16,16*frames)); p=im.load()
    for f in range(frames):
        for y in range(16):
            for x in range(16):
                c=fn(x,y,f) if frames>1 else fn(x,y)
                if c: p[x,y+16*f]=tuple(cl(v) for v in c[:3])+((cl(c[3]) if len(c)>3 else 255),)
    im.save(path+".png")
    if meta: json.dump({"animation":meta},open(path+".png.mcmeta","w"))
    elif os.path.exists(path+".png.mcmeta"): os.remove(path+".png.mcmeta")
    sheet.append((os.path.basename(path),im.crop((0,0,16,16)))); return im
def block(n,fn,frames=1,meta=None): return pic(fn,BD+n,frames,meta)
def item(n,fn): return pic(fn,ID+n)
def model(n,o): json.dump(o,open(M+n+".json","w"))
B="bottledsun:block/"
# a 3 by 5 alphabet, so every gate can say what it is
G={"A":("010","101","111","101","101"),"B":("110","101","110","101","110"),"C":("011","100","100","100","011"),"D":("110","101","101","101","110"),"E":("111","100","110","100","111"),"H":("101","101","111","101","101"),"I":("111","010","010","010","111"),
"K":("101","101","110","101","101"),"L":("100","100","100","100","111"),"M":("101","111","111","101","101"),"N":("110","101","101","101","101"),"O":("111","101","101","101","111"),"P":("110","101","110","100","100"),"Q":("111","101","101","111","001"),
"R":("110","101","110","101","101"),"T":("111","010","010","010","010"),"V":("101","101","101","101","010"),"W":("101","101","111","111","101"),"Y":("101","101","010","010","010"),"1":("010","110","010","010","111"),"2":("110","001","010","100","111")}
def word(s,x0,y0,big=1):
    o=set()
    for i,ch in enumerate(s):
        for r,row in enumerate(G[ch]):
            for c,b in enumerate(row):
                if b=="1":
                    for a in range(big):
                        for q in range(big): o.add((x0+(i*4+c)*big+a,y0+r*big+q))
    return o
COP=(196,112,62); SIG=[None,(70,230,255),(255,96,214),(255,214,70),(110,255,120),(255,60,48)]   # 1 to 4 are signals, 5 is trouble
# ---- wire. Straight pieces run north to south. The core lights up, the rest stays copper
def wire(core):
    def f(x,y):
        if x in(5,10): return nz(sh(COP,.62),5)
        if x in(7,8): return core if core else nz(sh(COP,1.28),6)
        return nz(mx(COP,core,.35) if core else COP,6)
    return f
def dot(core):
    def f(x,y):
        d=max(abs(x-7.5),abs(y-7.5))
        if d>2: return nz(sh(COP,.62),5)
        if d<1: return core if core else nz(sh(COP,1.35),4)
        return nz(mx(COP,core,.5) if core else sh(COP,1.05),6)
    return f
for i,c in enumerate(SIG): block(f"sm_trace_{i}",wire(c)); block(f"sm_trace_dot_{i}",dot(c))
GLOW={"block_light":15,"sky_light":15,"ambient_occlusion":False}
def el(a,b,tex,glow=False,**faces):
    o={"from":a,"to":b,"faces":{}}
    for f in("north","south","east","west","up","down"):
        t=faces.get(f,tex)
        if t is None: continue
        o["faces"][f]={"texture":t}
    if glow: o["neoforge_data"]=GLOW; o["shade"]=False
    return o
for i in range(6):
    model(f"sm_trace_dot_{i}",{"render_type":"minecraft:cutout","ambientocclusion":False,"textures":{"t":B+f"sm_trace_dot_{i}","particle":B+"sm_trace_0"},"elements":[el([5,0,5],[11,2,11],"#t",i>0)]})
    model(f"sm_trace_arm_{i}",{"render_type":"minecraft:cutout","ambientocclusion":False,"textures":{"t":B+f"sm_trace_{i}","particle":B+"sm_trace_0"},"elements":[el([5,0,0],[11,2,5],"#t",i>0,south=None)]})
model("sm_trace_base",{"parent":"minecraft:block/block","render_type":"minecraft:cutout","textures":{"t":B+"sm_trace_0","d":B+"sm_trace_dot_0","particle":B+"sm_trace_0"},"elements":[el([5,0,0],[11,2,5],"#t"),el([5,0,5],[11,2,11],"#d"),el([5,0,11],[11,2,16],"#t")]})
R={"north":0,"east":90,"south":180,"west":270}
mp=[]
for i in range(6):
    mp.append({"when":{"age":str(i)},"apply":{"model":B+f"sm_trace_dot_{i}"}})
    for d,r in R.items(): mp.append({"when":{"AND":[{"age":str(i)},{d:"true"}]},"apply":{"model":B+f"sm_trace_arm_{i}",**({"y":r} if r else {})}})
json.dump({"multipart":mp},open(BS+"sm_trace.json","w"))
# ---- via: a collar with a hole, an open end behind it and an arrow for the way it dives (north, before turning)
def via(core):
    arrow={(7,1),(8,1),(6,2),(7,2),(8,2),(9,2),(5,3),(6,3),(9,3),(10,3)}
    def f(x,y):
        d=math.hypot(x-7.5,y-8.5)
        if (x,y) in arrow: return core or (255,226,130)
        if d<2.4: return core and sh(core,.8) or (14,10,24)
        if d<3.4: return core or (120,84,30)
        if d<4.6 or (5<=x<=10 and y>11): return nz((222,178,76),8)
        return nz((150,108,44),6)
    return f
for i,c in enumerate(SIG):
    block(f"sm_via_{i}",via(c))
    model(f"sm_via_{i}",{"render_type":"minecraft:cutout","ambientocclusion":False,"textures":{"t":B+f"sm_via_{i}","s":B+"sm_trace_0","particle":B+"sm_via_0"},"elements":[el([3,0,1],[13,3,13],"#t",i>0,north="#s",south="#s",east="#s",west="#s"),el([5,0,13],[11,2,16],"#s",i>0)]})
model("sm_via_base",{"parent":B+"sm_via_0","display":{"gui":{"rotation":[30,225,0],"scale":[.625,.625,.625]}}})
json.dump({"variants":{f"facing={d},age={i}":{"model":B+f"sm_via_{i}",**({"y":r} if r else {})} for d,r in R.items() for i in range(6)}},open(BS+"sm_via.json","w"))
# ---- heat sink
block("sm_sink",lambda x,y:nz(sh((176,190,204),1.15 if x%4==1 else .72 if x%4==3 else 1),6))
model("sm_sink_base",{"parent":"minecraft:block/block","render_type":"minecraft:cutout","textures":{"t":B+"sm_sink","particle":B+"sm_sink"},"elements":[el([1,0,1],[15,2,15],"#t")]+[el([x,2,2],[x+1.5,9,14],"#t") for x in(1.75,5.25,9.25,12.75)]})
json.dump({"variants":{"":{"model":B+"sm_sink_base"}}},open(BS+"sm_sink.json","w"))
# ---- pads and gates
def pad(ch,col,on):
    w=word(ch,5,3,2)
    def f(x,y):
        e=min(x,y,15-x,15-y)
        if (x,y) in w: return (255,255,255) if on else (40,24,10)
        if e==0: return nz((150,108,36),6)
        if e==1: return col if on else sh(col,.75)
        return nz(mx((236,190,84),col,.5) if on else (228,184,80),7)
    return f
def gate(code,col,on):
    w=word(code,7-(len(code)*4-1)//2,6)
    def f(x,y):
        e=min(x,y,15-x,15-y)
        if e==0: return None
        if (x,y) in w: return (255,255,255) if on else mx(col,(255,255,255),.45)
        if e==1: return sh(col,1.1 if on else .55)
        if y in(3,4,12) and 3<=x<=12: return col if on else sh(col,.8)
        if (x,y)==(3,13): return (230,230,230)
        return nz(sh(col,.45) if on else (34,32,48),4)
    return f
block("sm_gate_side",lambda x,y:nz((150,120,60),6) if y>13 and x%4 in(1,2) else nz(sh((44,42,60),1.2 if y==9 else 1),4)); block("sm_pad_side",lambda x,y:nz(sh((228,184,80),1.1-.03*y),6))
def pair(n,off,on):
    model(n+"_base",off); model(n+"_lit",on); json.dump({"variants":{"lit=false":{"model":B+n+"_base"},"lit=true":{"model":B+n+"_lit"}}},open(BS+n+".json","w"))
def pads(n,ch,col):
    block(n,pad(ch,col,False)); block(n+"_on",pad(ch,col,True))
    mk=lambda t,g:{"parent":"minecraft:block/block","render_type":"minecraft:cutout","ambientocclusion":False,"textures":{"t":B+t,"s":B+"sm_pad_side","particle":B+"sm_pad_side"},"elements":[el([0,0,0],[16,3,16],"#s",g,up="#t")]}
    pair(n,mk(n,False),mk(n+"_on",True))
IN,OUT=(70,214,160),(255,142,60)
pads("sm_pad_a","A",IN); pads("sm_pad_b","B",IN); pads("sm_pad_q","Q",OUT); pads("sm_pad_r","R",OUT)
GATES={"amp":("AMP",(255,120,90)),"adder":("ADD",(90,170,255)),"latch":("LAT",(150,235,130)),"compare":("CMP",(255,214,90)),"high":("HI",(255,150,60)),"low":("LO",(80,210,220)),"clock":("CLK",(200,110,255)),"driver":("DRV",(255,100,170)),"cell1":("C1",(130,220,190)),"cell2":("C2",(110,190,240)),"notice":("NTC",(240,240,150)),"worry":("WRY",(255,64,64)),"decide":("DEC",(120,140,255)),"habit":("HAB",(190,170,140))}
for k,(code,col) in GATES.items():
    n="sm_gate_"+k; block(n,gate(code,col,False)); block(n+"_on",gate(code,col,True))
    pins=[el([6,0,0],[10,2,1],"#c"),el([6,0,15],[10,2,16],"#c"),el([0,0,6],[1,2,10],"#c"),el([15,0,6],[16,2,10],"#c")]
    mk=lambda t,g:{"parent":"minecraft:block/block","render_type":"minecraft:cutout","textures":{"t":B+t,"s":B+"sm_gate_side","c":B+"sm_trace_0","particle":B+"sm_gate_side"},"elements":[el([1,0,1],[15,7,15],"#s",up=None),{**el([1,0,1],[15,7,15],None,g,up="#t")}]+pins}
    pair(n,mk(n,False),mk(n+"_on",True))
# ---- the die, the desk
block("sm_die",lambda x,y:nz((86,70,150),3) if x in(0,) or y in(0,) else nz((62,50,112),3) if (x,y) in((8,8),(8,7),(7,8),(7,7)) else nz((34,28,66),2))
block("sm_rim",lambda x,y:nz(sh((206,160,66),1.15 if y<2 or x<2 else .7 if y>13 or x>13 else 1),7))
block("sm_board",lambda x,y:nz((16,12,30),2) if x and y else (28,20,52))
def note(x,y):
    e=min(x,y,15-x,15-y)
    if e==0: return nz((96,84,120),6)
    if y in(4,7,10) and 3<=x<=(12 if y!=10 else 8): return (190,150,255)
    return nz((58,48,84),4)
block("sm_note",note)
def face(icon,col):
    def f(x,y):
        e=min(x,y,15-x,15-y)
        if e==0: return nz((206,160,66),8)
        if e==1: return nz((30,26,46),4)
        if (x,y) in icon: return col
        return nz((44,38,70),4)
    return f
ln=lambda *r:{(x,y) for y,(a,b) in r for x in range(a,b+1)}
ICON={"test":(ln(*[(4+i,(5,5+(i if i<4 else 7-i)*2)) for i in range(8)]),(110,255,120)),"brief":(ln((4,(4,11)),(6,(4,9)),(8,(4,11)),(10,(4,7)),(11,(4,7))),(255,226,130)),"tray":(ln((4,(4,6)),(5,(4,6)),(6,(4,6)),(4,(9,11)),(5,(9,11)),(6,(9,11)),(9,(4,6)),(10,(4,6)),(11,(4,6)),(9,(9,11)),(10,(9,11)),(11,(9,11))),(70,214,255)),
"save":(ln((3,(4,11)),(4,(4,5)),(4,(10,11)),(5,(4,5)),(5,(10,11)),(6,(4,11)),(7,(4,11)),(9,(5,10)),(10,(5,10)),(11,(5,10)),(12,(5,10))),(150,190,255)),"print":(ln((4,(5,10)),(5,(5,10)),(7,(3,12)),(8,(3,12)),(9,(3,4)),(9,(11,12)),(10,(5,10)),(12,(5,10))),(255,150,230)),"wipe":({(i,i) for i in range(4,12)}|{(i+1,i) for i in range(4,11)}|{(15-i,i) for i in range(4,12)}|{(14-i,i) for i in range(4,11)},(255,90,80))}
block("sm_desk_side",lambda x,y:nz(sh((60,52,88),1.2 if y<2 else .8 if y>13 else 1),4) if x not in(0,15) else nz((150,116,50),6))
for k,(ic,col) in ICON.items():
    block("sm_"+k,face(ic,col)); model("sm_"+k+"_base",{"parent":"minecraft:block/cube","textures":{"particle":B+"sm_desk_side","up":B+"sm_"+k,"down":B+"sm_desk_side","north":B+"sm_"+k,"south":B+"sm_"+k,"east":B+"sm_desk_side","west":B+"sm_desk_side"}})
# ---- the Reducer: a machine that gets smaller as it goes up. The one down there is the same machine
block("reducer_top",lambda x,y:(255,255,255) if max(abs(x-7.5),abs(y-7.5))<1 else [(200,110,255),(44,38,70)][int(max(abs(x-7.5),abs(y-7.5))-.5)%2] if max(abs(x-7.5),abs(y-7.5))<7 else nz((206,160,66),7))
block("reducer_side",lambda x,y:nz((206,160,66),7) if y in(0,15) or x in(0,15) else (200,110,255) if y%4==1 and 3<=x<=12 else nz((52,46,78),4))
model("reducer_base",{"parent":"minecraft:block/block","render_type":"minecraft:cutout","ambientocclusion":False,"textures":{"t":B+"reducer_top","s":B+"reducer_side","g":B+"sm_glow","particle":B+"reducer_side"},"elements":[el([0,0,0],[16,4,16],"#s",up="#t"),el([2.5,4,2.5],[13.5,7,13.5],"#s",up="#t"),el([4.5,7,4.5],[11.5,10,11.5],"#s",up="#t"),el([6,10,6],[10,13,10],"#s",up="#t"),el([7,13,7],[9,16,9],"#g",True)]})
model("sm_exit_base",{"parent":B+"reducer_base"})
# ---- scenery
block("sm_silicon",lambda x,y:nz((40,33,62),2) if (x*3+y)%16 and (x-y*2)%31 else nz((50,42,76),2))
def pulse(f,n,ph=0): return .5-.5*math.cos(2*math.pi*(f/n+ph))
rx=[[random.random() for _ in range(16)] for _ in range(16)]
block("sm_copper",lambda x,y,f:mx(sh((178,98,56),.9+.2*rx[y][x]),(255,190,120),.75*max(0,1-abs(((f*2)-(x+y)/2)%16-4)/2.5) if (x in(3,4,11,12) or y in(3,4,11,12)) else 0),8,{"frametime":6,"interpolate":True})
block("sm_glow",lambda x,y,f:mx((70,26,120),(214,140,255),pulse(f,8)*(.75+.25*rx[y][x]) if 2<=min(x,15-x,y,15-y) or True else 0),8,{"frametime":10,"interpolate":True})
block("sm_gold",lambda x,y:sh((244,196,84),.94+.1*rx[y//2][x//2]+(.14 if x in(4,5) else -.1 if x>13 or y>14 else 0)))
block("sm_tin",lambda x,y:sh((170,178,196),.84+.2*rx[y//2][x]+(.16 if (x-5)**2+(y-5)**2<5 else 0)))
block("sm_cap",lambda x,y:sh((108,124,190),.8+.2*rx[0][x]+(.12 if x%5==0 else 0)) if y not in(0,8) else (70,78,130)); block("sm_cap_top",lambda x,y:(84,92,140) if x in(7,8) or y in(7,8) else sh((178,188,220),.86+.2*rx[y][x]))
model("sm_cap_base",{"parent":"minecraft:block/cube_column","textures":{"side":B+"sm_cap","end":B+"sm_cap_top"}})
block("sm_fin",lambda x,y:sh((46,132,158),.7+.4*rx[2][x]+(.25 if x in(3,11) else 0)))
block("sm_glass",lambda x,y:(196,170,255,190) if x==0 or y==0 else (150,120,255,120) if (x+y)%13==0 else (96,80,210,86))
block("sm_crumb",lambda x,y:(120,72,30) if rx[y][x]>.86 else sh((222,170,96),.75+.4*rx[x][y]))
# ---- items
def chip(x,y):
    if 4<=x<=11 and 4<=y<=11:
        if 6<=x<=9 and 6<=y<=9: return (255,255,255) if (x,y) in((7,7),(8,8)) else (214,120,255)
        return (255,214,90) if x in(4,11) or y in(4,11) else (54,30,90)
    if (x in(2,3,12,13) and y in(5,7,8,10)) or (y in(2,3,12,13) and x in(5,7,8,10)): return (255,226,130) if (x+y)%2 else (200,150,50)
item("chip_s",chip)
def mask(x,y):
    if not(1<=x<=14 and 1<=y<=14): return None
    if x in(1,14) or y in(1,14): return sh((150,130,210),1.2 if x==1 or y==1 else .7)
    L={(4,4),(5,4),(6,4),(7,4),(7,5),(7,6),(8,6),(9,6),(10,6),(10,7),(10,8),(11,8),(4,8),(4,9),(4,10),(5,10),(6,10),(7,10),(7,11),(11,11),(10,11),(9,11),(4,7)}
    if (x,y) in L: return (255,214,90)
    if (x,y) in((3,4),(11,4),(12,8),(8,11),(4,6)): return (255,120,214)
    return (170,150,255,170) if (x+y)%9 else (235,225,255,215)
item("mask",mask)
def snips(x,y):
    a,b=x-7.5,y-7.5
    if 1<=y<=7 and abs(abs(a)-(7-y)*.45-.3)<.9: return (206,214,226)
    if (x,y) in((7,8),(8,8),(7,7),(8,7)): return (90,96,110)
    if y>8 and abs(abs(a)-(1.2+(y-8)*.55))<1.05 and y<15: return (230,70,120)
item("sm_snips",snips)
def probe(x,y):
    d=x-(15-y)
    if abs(d)<=1 and 5<=x<=13: return sh((120,220,255) if 6<=x<=8 else (62,56,92),1.2 if d<0 else .85)
    if d==0 and x<5: return (236,236,246)
    if (x,y)==(0,15): return (255,255,255)
item("sm_probe",probe)
if __name__=="__main__":
    os.makedirs("/tmp/small",exist_ok=True); n=len(sheet); W=14; S=Image.new("RGB",(W*74,(n//W+1)*88),(60,56,70)); d=ImageDraw.Draw(S)
    for i,(k,im) in enumerate(sheet):
        q=im.resize((64,64),0); S.paste(q,(i%W*74+5,i//W*88+4),q); d.text((i%W*74+4,i//W*88+70),k.replace("sm_","")[:12],fill=(230,230,230))
    S.save("/tmp/small/tex.png"); print(n,"textures")
