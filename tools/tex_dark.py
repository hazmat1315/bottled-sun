"""textures for the Long Dark (items3.js). 16x16, same hand as assets.py. Suns and the gate veil are animated strips"""
import json,math,os,random
from PIL import Image
O="overrides/kubejs/assets/bottledsun/"; B=O+"textures/block/"; I=O+"textures/item/"; M=O+"models/block/"
for d in(B,I,M): os.makedirs(d,exist_ok=True)
random.seed(13)
cl=lambda v:max(0,min(255,int(v)))
def noise(c,a): k=random.randint(-a,a); return tuple(cl(x+k) for x in c[:3])+(255,)
def mul(c,k): return tuple(cl(x*k) for x in c[:3])
def mix(a,b,t): return tuple(a[i]+(b[i]-a[i])*t for i in range(3))
def new(fn,a=None):
    im=Image.new("RGBA",(16,16),(0,0,0,0)); p=im.load()
    for y in range(16):
        for x in range(16):
            c=fn(x,y)
            if c: p[x,y]=c if len(c)==4 else tuple(cl(v) for v in c)+(255,)
    return im
def plate(base,a=5):
    def f(x,y):
        c=base
        if x==0 or y==0: c=mul(base,1.24)
        if x==15 or y==15: c=mul(base,.66)
        return noise(c,a)
    return new(f)
def box(im,x0,y0,x1,y1,c,a=3):
    p=im.load()
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): p[x,y]=noise(c,a)
def disc(im,r0,r1,c,a=4,cx=7.5,cy=7.5):
    p=im.load()
    for y in range(16):
        for x in range(16):
            r=math.hypot(x-cx,y-cy)
            if r0<=r<r1: p[x,y]=noise(c,a)
def rivets(im,pts,c=(150,150,172)):
    p=im.load()
    for x,y in pts: p[x,y]=c+(255,)
# tileable cell noise: distance to the nearest of a few points, wrapped
def cells(seed,n):
    r=random.Random(seed); P=[(r.random()*16,r.random()*16) for _ in range(n)]
    def f(x,y):
        d=sorted(math.hypot(min(abs(x-a),16-abs(x-a)),min(abs(y-b),16-abs(y-b))) for a,b in P); return d[0],d[1]-d[0]
    return f
def smooth(seed,k=5):   # tileable, about -1 to 1
    r=random.Random(seed); W=[(r.randint(-2,2),r.randint(-2,2),r.random()*6.28) for _ in range(k)]
    return lambda x,y,t=0:sum(math.sin(2*math.pi*(a*x+b*y)/16+c+t*(1 if i%2 else -1)) for i,(a,b,c) in enumerate(W))/k**.5/1.1
def anim(name,n,fn,time=4,interp=True):
    im=Image.new("RGBA",(16,16*n))
    for f in range(n): im.paste(new(lambda x,y:fn(x,y,f/n*2*math.pi)),(0,16*f))
    im.save(B+name+".png"); json.dump({"animation":{"frametime":time,"interpolate":interp}},open(B+name+".png.mcmeta","w"))
# ---------------- suns: five flat tones each, so they read as pixels and not as a gradient
SUN=[((150,26,8),(214,62,20),(250,112,40),(255,170,84),(255,226,170)),((168,78,4),(226,126,14),(252,174,38),(255,214,92),(255,244,190)),((70,150,196),(120,202,232),(170,232,248),(214,248,255),(255,255,255)),
((10,120,56),(26,178,82),(74,226,120),(150,250,168),(228,255,226)),((8,54,150),(18,98,212),(46,150,248),(116,200,255),(212,242,255)),((104,140,8),(158,198,18),(206,238,48),(236,255,120),(252,255,212)),
((74,26,150),(116,54,212),(162,98,250),(204,158,255),(242,224,255)),((190,84,150),(232,138,196),(250,186,226),(255,220,242),(255,250,254)),((214,130,20),(250,182,48),(255,218,104),(255,240,172),(255,255,236))]
for n,pal in enumerate(SUN,1):
    s,c=smooth(100+n,6),cells(200+n,7+n%3)
    def f(x,y,t):
        d,e=c(x,y); v=s(x,y,t)*.55+(1.5-d*.42)*.45+ (.0 if e>1.1 else -.42)
        return pal[max(0,min(4,int(2.35+v*2.1)))]
    anim(f"sun_{n}",8,f,5)
    s2=smooth(300+n,4)
    im=new(lambda x,y:(lambda v:tuple(pal[2 if v<.55 else 3 if v<1 else 4])+((70 if v<.1 else 116 if v<.55 else 170),) if v>-.45 else tuple(pal[1])+(34,))(s2(x,y)))
    im.save(B+f"corona_{n}.png")
# ---------------- dead crusts
def crust(name,seed,n,dark,mid,lite,crack,extra=None):
    c,s=cells(seed,n),smooth(seed+1)
    def f(x,y):
        d,e=c(x,y)
        if e<.8: return noise(crack,3)
        return noise(lite if e<1.7 and s(x,y)>-.2 else dark if s(x,y)<-.5 else mid,5)
    im=new(f)
    if extra: extra(im,im.load())
    im.save(B+name+".png"); return im
def iron(im,p): [p.__setitem__((x,y),noise((150,74,44),8)) for x in range(16) for y in range(16) if random.random()<.12]
crust("crust_1",11,6,(50,44,46),(74,66,66),(104,94,92),(28,22,24),iron)
def tar(im,p):
    for x in(3,8,12):
        for y in range(2,2+random.randint(5,10)): p[x,y]=noise((10,9,14),2); 
        p[x+1,3]=(86,78,110,255); p[x+1,4]=(60,54,84,255)
crust("crust_2",12,5,(20,18,26),(30,27,38),(52,46,66),(12,11,16),tar)
crust("crust_3",13,8,(112,146,176),(142,178,204),(196,222,238),(76,108,142))
def circ(im,p):
    for a,b in((2,5),(9,12)):
        for i in range(16): p[i,b]=noise((40,96,62),4)
        for i in range(b,min(16,b+4)): p[a+3,i]=noise((40,96,62),4)
        p[a+3,b]=(122,170,96,255)
crust("crust_4",14,4,(26,34,34),(38,48,48),(54,66,64),(18,24,24),circ)
def barn(im,p):
    for x,y in((4,4),(11,3),(7,10),(13,12),(2,12)): p[x,y]=(22,30,40,255); [p.__setitem__((x+a,y+b),noise((150,160,150),8)) for a,b in((1,0),(-1,0),(0,1),(0,-1))]
crust("crust_5",15,6,(34,54,66),(48,74,86),(76,106,112),(20,34,46),barn)
def lead(im,p): [p.__setitem__((x,y),noise((108,122,44),8)) for x in range(16) for y in range(16) if random.random()<.07]
crust("crust_6",16,7,(60,64,60),(84,88,82),(112,116,106),(36,40,34),lead)
def pits(im,p):
    for x,y in((4,5),(10,9),(12,3)): 
        for a in range(-1,2):
            for b in range(-1,2): p[x+a,y+b]=noise((46,40,62) if a+b<1 else (120,108,146),3)
crust("crust_7",17,3,(64,56,84),(84,74,106),(106,94,130),(52,46,70),pits)
def pink(im,p): [p.__setitem__((x,y),noise((216,140,190),8)) for x in range(16) for y in range(16) if random.random()<.08]
crust("crust_8",18,9,(74,66,76),(108,98,108),(156,144,154),(46,38,50),pink)
c,s=cells(40,6),smooth(41)
new(lambda x,y:(lambda d,e:noise((232,96,30) if e<.55 else (170,50,18) if e<1.1 else (88,28,20) if e<1.7 else (40,26,30),6))(*c(x,y))).save(B+"dead_ember.png")
# ---------------- islands
s,c=smooth(50),cells(51,6)
new(lambda x,y:noise((30,26,42) if c(x,y)[1]<.7 else (52,46,70) if s(x,y)>.35 else (42,37,57),3)).save(B+"dark_stone.png")
im=plate((58,51,78),3); p=im.load()
for i in range(16): p[7,i]=noise((38,33,52),2); p[i,7]=noise((38,33,52),2); 
for i in range(16):
    if i not in(7,): p[8,i]=noise((76,68,100),2); p[i,8]=noise((76,68,100),2)
im.save(B+"dark_tile.png")
MT=(66,64,84)
im=plate(MT); box(im,5,1,10,14,(46,44,60)); box(im,7,1,8,14,(88,86,110)); box(im,1,7,14,8,(50,48,66)); rivets(im,[(2,2),(13,2),(2,13),(13,13)]); im.save(B+"dark_pylon.png")
im=plate(MT); disc(im,0,6,(84,54,32)); disc(im,0,4.6,(196,122,52)); disc(im,0,2.4,(250,196,112)); im.save(B+"pylon_light.png")
im=plate((74,64,72),7); box(im,3,3,12,12,(34,30,38)); p=im.load()
for i in range(4,12): p[i,i]=noise((110,82,62),5); p[15-i,i]=noise((92,70,58),5)
for x,y in((2,9),(3,10),(12,2),(13,3),(9,13)): p[x,y]=(18,16,22,255)
im.save(B+"dead_dock.png")
im=plate((60,56,88)); disc(im,5.2,6.8,(150,96,246)); disc(im,0,5.2,(32,28,50)); p=im.load()
for k in range(3):
    for d in range(-3,4):
        y=4+k*3+abs(d); 
        if y<14: p[7+d+(1 if d>=0 else 0),y]=(210,176,255,255); 
im.save(B+"sling_pad.png")
im=plate((58,58,70)); box(im,2,2,13,10,(10,26,18),1); p=im.load()
for y,l in((3,8),(5,10),(7,5),(9,7)):
    for x in range(3,3+l):
        if random.random()<.8: p[x,y]=(92,226,138,255)
box(im,3,12,9,13,(36,36,46)); p[12,12]=(250,170,70,255); im.save(B+"old_log.png")
# ---------------- working parts
def valve(name,ring,lamp,body=(86,70,52)):
    im=plate(body); disc(im,4.4,6.4,ring); p=im.load()
    for i in range(3,13): p[i,7]=p[i,8]=noise(mul(ring,.86),4); p[7,i]=p[8,i]=noise(mul(ring,.86),4)
    disc(im,0,2.2,lamp); im.save(B+name+".png")
valve("vent_valve",(170,130,60),(70,60,50)); valve("vent_valve_hot",(236,96,40),(255,232,150),(110,54,36)); valve("tide_valve",(60,150,200),(190,240,255),(40,62,84))
def lamp(name,a,b,edge=(54,60,62)):
    im=plate(edge); box(im,2,2,13,13,a); box(im,4,4,11,11,b); im.save(B+name+".png"); return im
lamp("logic_lamp",(22,40,30),(30,54,40)); im=lamp("logic_lamp_on",(60,220,120),(196,255,206)); lamp("pulse_lamp",(40,44,20),(54,60,26),(70,72,64)); lamp("pulse_lamp_on",(214,240,60),(252,255,206),(110,112,80))
for i,cc in enumerate([(250,112,40),(46,150,248),(74,226,120),(162,98,250)],1):
    im=plate(mul(cc,.32)); disc(im,4.6,6.6,mul(cc,.75)); disc(im,0,3,mul(cc,.55)); im.save(B+f"echo_pad_{i}.png")
# ---------------- gate and machines
im=plate((70,60,104)); box(im,2,2,13,13,(46,38,74)); disc(im,3,4.8,(176,130,255)); disc(im,0,2,(236,220,255)); rivets(im,[(1,1),(14,1),(1,14),(14,14)],(200,190,230)); im.save(B+"gate_ring.png")
s1,s2=smooth(60,5),smooth(61,5)
def veil(x,y,t):
    v=s1(x,y,t)+.6*s2(x,y,-t); star=random.Random(x*31+y*17).random()>.982
    if star: return (255,250,230,235)
    return ((12,8,30,205) if v<-.6 else (30,18,66,196) if v<.2 else (66,38,128,186) if v<.9 else (140,96,222,178))
anim("gate_veil",8,veil,6)
def mach(n,top,side):
    top.save(B+n+"_top.png"); side.save(B+n+"_side.png")
    json.dump({"parent":"minecraft:block/cube_bottom_top","textures":{"top":f"bottledsun:block/{n}_top","side":f"bottledsun:block/{n}_side","bottom":"bottledsun:block/works_plating"}},open(M+n+"_base.json","w"))
G=(70,60,104)
t=plate(G); disc(t,0,6.4,(30,24,50)); disc(t,4.2,5.6,(176,130,255)); disc(t,0,3,(236,220,255)); disc(t,0,1.6,(255,214,104))
sd=plate(G); box(sd,3,2,12,9,(26,20,46)); disc(sd,2,3.4,(176,130,255),cy=5.5); disc(sd,0,1.6,(255,214,104),cy=5.5); box(sd,2,11,13,12,(214,170,84)); rivets(sd,[(3,14),(7,14),(12,14)],(200,190,230))
mach("star_gate",t,sd)
ST=(92,98,106)
t=plate(ST); disc(t,0,6.6,(36,32,40)); disc(t,4.6,6,(214,170,84)); disc(t,0,3.6,(120,46,22)); disc(t,0,2.4,(252,150,50)); disc(t,0,1.2,(255,240,190)); 
sd=plate(ST); box(sd,2,2,13,8,(36,32,40)); [box(sd,x,3,x+1,7,(252,150,50)) for x in(3,7,11)]; [box(sd,x,4,x+1,5,(255,232,160)) for x in(3,7,11)]; box(sd,1,10,14,11,(214,170,84)); p=sd.load(); [p.__setitem__((x,13),noise((226,178,44) if x//2%2 else (40,40,44),4)) for x in range(1,15)]
mach("ignition_dock",t,sd)
t=plate(ST); disc(t,5.2,6.8,(200,206,216)); disc(t,3.4,5.2,(52,58,70)); disc(t,1.8,3.4,(160,168,182)); disc(t,0,1.8,(120,220,255))
sd=plate(ST); box(sd,2,2,13,9,(24,30,46)); p=sd.load()
for x,y in((3,7),(5,4),(8,6),(10,3),(12,7)): p[x,y]=(255,240,190,255)
for (a,b),(c1,d1) in(((3,7),(5,4)),((5,4),(8,6)),((8,6),(10,3)),((10,3),(12,7))):
    for k in range(1,4): q=(round(a+(c1-a)*k/4),round(b+(d1-b)*k/4)); p[q]=(70,120,170,255) if p[q][0]<200 else p[q]
box(sd,2,11,13,12,(120,220,255)); mach("star_uplink",t,sd)
# ---------------- items
def draw(name,rows,pal):
    assert len(rows)==16 and all(len(r)==16 for r in rows),(name,[len(r) for r in rows])
    im=Image.new("RGBA",(16,16)); p=im.load()
    for y,r in enumerate(rows):
        for x,ch in enumerate(r):
            if ch in pal: p[x,y]=pal[ch]+((255,) if len(pal[ch])==3 else ())
    im.save(I+name+".png")
draw("swarm_heart",["................",".....kkkkkk.....","...kkbbbbbbkk...","..kbbkbbbbkbbk..","..kbkyybbyykbk..",".kbbbyooooybbbk.",".kbkyoohhooykbk.",".kbbyohHHhoybbk.",".kbbyohHHhoybbk.",".kbkyoohhooykbk.",".kbbbyooooybbbk.","..kbkyybbyykbk..","..kbbkbbbbkbbk..","...kkbbbbbbkk...",".....kkkkkk.....","................"],{"k":(20,34,70),"b":(56,110,190),"y":(236,140,40),"o":(252,182,58),"h":(255,228,130),"H":(255,255,238)})
JAR=["......kkkk......","......kggk......",".....kkkkkk.....","....w......w....","...w........w...","..w.l........w..","..w.l........w..","..w.l........w..","..w..........w..","..w..........w..","..w..........w..","..w..........w..","...w........w...","....wwwwwwww....","....kggggggk....","....kkkkkkkk...."]
JP={"k":(52,46,82),"g":(176,130,255),"w":(196,214,240),"l":(255,255,255,190)}
draw("star_jar",JAR,JP)
star=[list(r) for r in JAR]
for y,r in enumerate(["....h....","....h....","...oHo...",".hoHHHoh.","...oHo...","....h....","....h...."]):
    for x,ch in enumerate(r):
        if ch!=".": star[4+y][3+x+(1 if x>8 else 0)]=ch
draw("bottled_star",["".join(r) for r in star],{**JP,"h":(255,226,130),"o":(255,186,70),"H":(255,255,240)})
draw("keep_1",["................","................",".....kkkkkk.....","....khhhhmmk....","...khhmmmmmdk...","...khmmmmmmdk...","...kmmmmmmddk...","....kkdddddk....",".....kkkkkk.....","......khmk......","......khmk......","......krmk......","......khrk......","......krmk......","......kkkk......","................"],{"k":(44,34,34),"h":(206,200,196),"m":(150,142,138),"d":(98,90,90),"r":(176,88,48)})
draw("keep_2",["................","................",".....kkkkkk.....","...kkccccccckk..","..kccyyyyyycdk..","..kcyccccccydk..",".kcyccrrrrccydk.",".kcycrwwwwrcydk.",".kcycrwrrrrcydk.",".kcycrwwwwrcydk.",".kcyccrrrrccydk.","..kcyccccccydk..","..kddyyyyyydk...","...kkdddddkk....",".....kkkkk......","................"],{"k":(40,32,24),"c":(196,190,176),"y":(226,162,40),"d":(130,122,108),"r":(186,44,30),"w":(250,240,220)})
draw("keep_3",["................","......kkkkk.....",".....krrrrrk....","....krrwrwrrk...","....krwrwrwrk...","....krrrrrrrk...",".kk.krwrwrwrk...","krrkkrrwrwrrk...","krwrrrrrrrrrk...",".krwrrrwrwrrk...","..krrrwrwrwrk...","...kkrrrrrrrk...",".....kwwwwwk....","....kwbwbwbwk...","....kwwwwwwwk...",".....kkkkkkk...."],{"k":(66,24,30),"r":(184,56,62),"w":(240,228,214),"b":(196,180,170)})
draw("keep_4",["................","..kkkkkkkkkkk...",".kwwwwwwwwwwwk..",".kwkwwkwwkwwwwk.",".kwkwwkwwkwwwwk.",".kwwwwwwwwwwwwk.",".kwwkwwwwkwkwwk.",".kwwkwwwwkwkwwk.",".kwwwwwwwwwwwwk.",".kwkwwkkwwwwkwk.",".kwkwwkkwwwwkwk.",".kwwwwwwwwwwwwk.",".kwgggggggwwwwk.",".kwwwwwwwwwwwwk.",".kkkkkkkkkkkkkk.","................"],{"k":(70,58,40),"w":(234,218,172),"g":(70,170,100)})
draw("keep_5",["................","...bbbbbbbbbb...","...kbkkkkkkbk...","....wssssssw....","....wssssssw....",".....wssssw.....","......wssw......",".......ws.......",".......ws.......","......w.sw......",".....w..s.w.....","....w...s..w....","....w......w....","...kbkkkkkkbk...","...bbbbbbbbbb...","................"],{"b":(196,146,66),"k":(110,74,30),"w":(170,220,240),"s":(54,140,214)})
draw("keep_6",["................",".....kkkkkk.....",".....kbbbbk.....","......kkkk......",".......g........",".......g........","........g.......","........g.......",".........g......",".........g......","........kkkk....",".......kyyydk...",".......kyHydk...",".......kyyydk...","........kkkk....","................"],{"k":(56,48,26),"b":(150,110,60),"g":(180,180,170),"y":(210,226,70),"d":(140,160,30),"H":(252,255,214)})
draw("keep_7",["................","................",".kkkkkkkkkkkkkk.",".kwwwwwwwwppppk.",".kwggggwwwpvypk.",".kwwwwwwwwpvvpk.",".kwgggggwwppppk.",".kwwwwwwwwwwwwk.",".kwggggwwkbbbbk.",".kwwwwwwwkwwwwk.",".kwgggwwwkbbbwk.",".kwwwwwwwkwwwwk.",".kkkkkkkkkkkkkk.","................","................","................"],{"k":(84,70,98),"w":(246,238,226),"g":(150,140,160),"p":(214,190,250),"v":(120,70,200),"y":(255,220,120),"b":(110,120,190)})
draw("keep_8",["................","...kkkkkkkkkk...","...kwwwwwwwwk...","...kwppppppwk...","...kwwwwwwwwk...","...kwbbbwwwwk...","...kwwwwwwwwk...","...krrrrrrrrk...","...kwbbwwbbwk...","...kwwwwwwwwk...","...krrrrrrrrk...","...kwwwwwwwwk...","...kwwwwwwwwk...","...kwwwwwwwwk...","...kkkkkkkkkk...","................"],{"k":(90,70,90),"w":(250,240,232),"p":(226,130,190),"b":(90,90,130),"r":(214,170,190)})
draw("keep_9",["................",".............kk.","............kyyk","...........kyhyk","..........kbyyk.",".........kbbbk..","........kbhbk...",".......kbhbk....","......kbhbk.....",".....kbhbk......","....kybbk.......","....kyyk........","...kwyk.........","...kwk..........","..kkk...........","................"],{"k":(28,26,44),"b":(48,52,104),"h":(112,122,196),"y":(236,184,72),"w":(232,236,246)})
# ---------------- contact sheet
names=[("i",x) for x in["swarm_heart","star_jar","bottled_star"]+[f"keep_{i}" for i in range(1,10)]]+[("b",x) for x in["star_gate_top","star_gate_side","ignition_dock_top","ignition_dock_side","star_uplink_top","star_uplink_side","gate_ring","gate_veil","dark_stone","dark_tile","dark_pylon","pylon_light","dead_dock","sling_pad","old_log","dead_ember"]+[f"crust_{i}" for i in range(1,9)]+[f"sun_{i}" for i in range(1,10)]+[f"corona_{i}" for i in range(1,10)]+["vent_valve","vent_valve_hot","tide_valve","logic_lamp","logic_lamp_on","pulse_lamp","pulse_lamp_on"]+[f"echo_pad_{i}" for i in range(1,5)]]
sh=Image.new("RGBA",(11*84,-(-len(names)//11)*84),(58,54,70,255))
for k,(t,n) in enumerate(names): im=Image.open((I if t=="i" else B)+n+".png").convert("RGBA").crop((0,0,16,16)).resize((78,78),0); sh.paste(im,(k%11*84+3,k//11*84+3),im)
os.makedirs("shots",exist_ok=True); sh.save("shots/dark_textures.png"); print(len(names),"textures")
