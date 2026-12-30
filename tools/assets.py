import json,os
from PIL import Image
O="overrides/kubejs/"
# ---- music: put C418's creative-mode set and the calm classics into every overworld playlist (vanilla files, nothing copied)
cr=["taswell","dreiton","aria_math","haunt_muskie","biome_fest","blind_spots"]
cl=["sweden","minecraft","mice_on_venus","wet_hands","dry_hands","subwoofer_lullaby","living_mice","haggstrom","clark","danny","key","oxygene"]
v=json.load(open("data/music_events.json"))
def snd(p,w): return {"name":"music/game/"+p,"stream":True,"weight":w}
ev={}
for k in v:
    if k=="music.game" or k.startswith("music.overworld.") and k!="music.overworld.deep_dark":
        ev[k]={"sounds":[snd("creative/"+c,4) for c in cr]+[snd(c,2) for c in cl]}
ev["music.menu"]={"sounds":[snd("creative/taswell",2),snd("creative/aria_math",2),snd("creative/dreiton",2)]}
os.makedirs(O+"assets/minecraft",exist_ok=True); json.dump(ev,open(O+"assets/minecraft/sounds.json","w"),indent=1)
# ---- textures 16x16
def core(rim,rim2,mid,hot,glyph):
    im=Image.new("RGBA",(16,16)); p=im.load()
    def sh(c,k): return tuple(max(0,min(255,int(x*k))) for x in c)+(255,)
    for y in range(16):
        for x in range(16):
            if x in(0,15) and y in(0,15): continue
            e=min(x,y,15-x,15-y)
            if e==0: c=sh(rim,.55)
            elif e==1: c=sh(rim,1.25 if x+y<15 else .85)
            elif e==2: c=sh(rim2,1.1 if x+y<15 else .8)
            else:
                d=((x-7.5)**2+(y-7.5)**2)**.5
                c=sh(hot,1.0) if d<1.9 else sh(tuple((a*(5.6-d)+b*(d-1))/4.6 for a,b in zip(hot,mid)),1) if d<4.6 else sh(mid,.6)
            p[x,y]=c
    for x,y in((2,2),(13,2),(2,13),(13,13)): p[x,y]=sh(rim,1.5)
    for x,y in glyph: p[x,y]=sh(hot,.55)
    return im
T={"andesite_core":((120,125,120),(90,95,92),(60,70,68),(190,200,190),[]),
"brass_core":((205,160,75),(150,105,45),(95,60,25),(255,225,140),[(7,4),(8,4),(7,11),(8,11),(4,7),(4,8),(11,7),(11,8)]),
"deep_core":((75,78,92),(50,52,64),(30,45,60),(120,225,235),[(5,5),(10,10),(5,10),(10,5)]),
"pressure_core":((130,140,155),(85,92,105),(70,30,20),(255,150,70),[(7,5),(8,10)]),
"logic_core":((50,125,85),(30,85,58),(15,45,35),(150,255,190),[(5,7),(6,7),(9,8),(10,8),(7,5),(8,10)]),
"fissile_core":((110,120,60),(75,85,35),(35,50,15),(210,255,80),[(7,4),(4,10),(11,10)]),
"critical_core":((90,110,150),(55,70,110),(15,30,90),(120,200,255),[(7,4),(8,4),(4,9),(11,9)]),
"plasma_core":((190,120,200),(120,60,140),(80,20,90),(255,180,250),[(5,5),(10,5),(5,10),(10,10)]),
"incomplete_core":((105,105,105),(80,80,80),(45,45,45),(95,95,95),[(6,6),(9,9),(6,9),(9,6)])}
d=O+"assets/bottledsun/textures/item/"; os.makedirs(d,exist_ok=True)
for k,a in T.items(): core(*a).save(d+k+".png")
def draw(name,rows,pal):
    im=Image.new("RGBA",(16,16)); p=im.load()
    for y,r in enumerate(rows):
        for x,ch in enumerate(r):
            if ch in pal: p[x,y]=pal[ch]+(255,)
    im.save(O+"assets/bottledsun/textures/item/"+name+".png")
draw("core_sample",["................","......kkkk......",".....kabbak.....",".....kbaabk.....",".....kcccck.....",".....kdcddk.....",".....kddcdk.....",".....kefeek.....",".....keeffk.....",".....kddddk.....",".....kcdcck.....",".....kggggk.....",".....kghggk.....",".....kgghgk.....","......kkkk......","................"],
 {"k":(28,28,34),"a":(150,150,150),"b":(120,120,122),"c":(100,85,70),"d":(76,76,84),"e":(60,110,120),"f":(120,225,235),"g":(52,52,62),"h":(90,190,205)})
draw("cherenkov_crystal",["................",".......kk.......","......kwbk......","......kwbk......",".....kwbbck.....",".....kwbbck.....","....kwbbbcck....","....kwbbbcck....","....kwbbbcck....","....kbbbbcck....",".....kbbcck.....",".....kbbcck.....","......kbck......","......kbck......",".......kk.......","................"],
 {"k":(12,30,90),"w":(225,250,255),"b":(80,180,255),"c":(35,95,220)})
draw("works_token",["................","................",".....kkkkkk.....","...kkhhhhggkk...","...khggggggsk...","..khggkkkkggsk..","..khgkggggkgsk..","..khgkgkkgkgsk..","..khgkgkkgkgsk..","..khgkggggkgsk..","..khggkkkkggsk..","...kggggggssk...","...kkggssssKk...",".....kkkkkk.....","................","................"],
 {"k":(92,58,18),"K":(92,58,18),"h":(255,232,150),"g":(222,170,62),"s":(172,118,36)})
draw("bottled_sun",["......cccc......","......cddc......","......wwww......",".....w....w.....","....w......w....","...w..yyyy..w...","..w..yoooohy.w..","..w.yoohhoooyw..","..w.yohHHhooyw..","..w.yohHHhooyw..","..w.yoohhoooyw..","..w..yoooooy.w..","...w..yyyy..w...","....ww....ww....","......wwww......","................"],
 {"c":(140,90,50),"d":(105,66,36),"w":(185,225,235),"y":(255,150,40),"o":(255,190,60),"h":(255,230,130),"H":(255,255,235)})
sheet=Image.new("RGBA",(16*13*5,16*5),(60,60,60,255))
for i,k in enumerate(list(T)+["core_sample","cherenkov_crystal","works_token","bottled_sun"]):
    im=Image.open(d+k+".png").resize((80,80),0); sheet.paste(im,(i*80,0),im)
sheet.save("icons.png")

# ================= blocks
import random
B=O+"assets/bottledsun/textures/block/"; M=O+"assets/bottledsun/models/block/"; os.makedirs(B,exist_ok=True); os.makedirs(M,exist_ok=True)
random.seed(9)
def noise(c,a): k=random.randint(-a,a); return tuple(max(0,min(255,x+k)) for x in c)+(255,)
def plate(base,a=5,edge=True):
    im=Image.new("RGBA",(16,16)); p=im.load()
    for y in range(16):
        for x in range(16):
            c=base
            if edge and (x==0 or y==0): c=tuple(min(255,int(v*1.22)) for v in base)
            if edge and (x==15 or y==15): c=tuple(int(v*.68) for v in base)
            p[x,y]=noise(c,a)
    return im
ST=(92,98,106)
def rivets(im,pts,c=(150,156,164)):
    p=im.load()
    for x,y in pts: p[x,y]=c+(255,); p[x+1,y+1]=(52,56,62,255)
w=plate(ST); w.save(B+"works_plating.png")
w=plate(ST); p=w.load()
for i in range(3,13): p[i,3]=p[3,i]=(60,64,70,255); p[i,12]=p[12,i]=(122,128,136,255)
rivets(w,[(1,1),(13,1),(1,13),(13,13)]); w.save(B+"works_panel.png")
def hazard(worn):
    im=plate((60,60,62),4); p=im.load()
    for y in range(1,15):
        for x in range(1,15):
            if ((x+y)//4)%2==0: p[x,y]=noise((226,178,44),8)
            if worn and random.random()<.22: p[x,y]=noise((96,88,80),10)
    return im
hazard(0).save(B+"hazard_plating.png"); hazard(1).save(B+"hazard_corner.png")
g=plate((70,75,82)); p=g.load()
for y in range(2,14):
    for x in range(2,14):
        if y%3!=1: p[x,y]=noise((24,26,30),3)
g.save(B+"works_grille.png")
b=Image.new("RGBA",(16,16)); p=b.load()
for y in range(16):
    for x in range(16):
        r=y//4; m=y%4==3 or (x+(4 if r%2 else 0))%8==7
        p[x,y]=noise((58,54,52),4) if m else noise((92,62,52),9)
b.save(B+"works_brick.png")
s=plate((44,46,52)); p=s.load()
nine=["..XXXX..",".X....X.",".X....X.","..XXXXX.","......X.","......X.","..XXXX.."]
for y,r in enumerate(nine):
    for x,ch in enumerate(r):
        if ch=="X": p[4+x,4+y]=(255,150,50,255)
s.save(B+"works_sign_nine.png")
l=plate(ST); p=l.load()
for y in range(3,13):
    for x in range(3,13):
        d=abs(x-7.5)+abs(y-7.5); p[x,y]=noise((255,244,200) if d<6 else (250,206,120),3)
l.save(B+"works_lamp.png")
# scrubber: side with vents + gauge, top with fan
sc=plate((88,104,100)); p=sc.load()
for y in(4,6,8,10):
    for x in range(3,13): p[x,y]=(30,36,36,255); p[x,y+1]=(128,146,140,255)
for x,y in((12,2),(13,2),(12,3),(13,3)): p[x-1,y-1]=(110,230,150,255)
sc.save(B+"smog_scrubber_side.png")
tp=plate((88,104,100)); p=tp.load()
for y in range(2,14):
    for x in range(2,14):
        d=((x-7.5)**2+(y-7.5)**2)**.5
        if d<6: p[x,y]=noise((34,40,40),2)
        if d<5.6 and (abs(x-7.5)<1 or abs(y-7.5)<1 or abs(abs(x-7.5)-abs(y-7.5))<.6): p[x,y]=noise((160,176,170),5)
        if d<1.6: p[x,y]=(205,160,75,255)
tp.save(B+"smog_scrubber_top.png")
json.dump({"parent":"minecraft:block/cube_bottom_top","textures":{"side":"bottledsun:block/smog_scrubber_side","top":"bottledsun:block/smog_scrubber_top","bottom":"bottledsun:block/works_plating","particle":"bottledsun:block/smog_scrubber_side"}},open(M+"smog_scrubber_base.json","w"))
# bottled sun: 3d jar with a glowing core
gl=Image.new("RGBA",(16,16)); p=gl.load()
for y in range(16):
    for x in range(16):
        e=x in(0,15) or y in(0,15); p[x,y]=(210,240,248,150) if e else (190,228,240,46) if not (x-y in(3,4)) else (240,252,255,110)
gl.save(B+"jar_glass.png")
sn=Image.new("RGBA",(16,16)); p=sn.load()
for y in range(16):
    for x in range(16):
        d=((x-7.5)**2+(y-7.5)**2)**.5; k=min(1,d/10+random.random()*.18); p[x,y]=(255,int(250-105*k),int(210-190*k),255)
sn.save(B+"jar_sun.png")
ck=Image.new("RGBA",(16,16)); p=ck.load()
for y in range(16):
    for x in range(16): p[x,y]=noise((146,98,58),12)
ck.save(B+"jar_cork.png")
def el(a,b,t,shade=True,light=None):
    d={"from":a,"to":b,"faces":{f:{"texture":t} for f in("north","south","east","west","up","down")},"shade":shade}
    if light is not None: d["neoforge_data"]={"block_light":light,"sky_light":light}
    return d
json.dump({"parent":"minecraft:block/block","render_type":"minecraft:translucent","textures":{"glass":"bottledsun:block/jar_glass","sun":"bottledsun:block/jar_sun","cork":"bottledsun:block/jar_cork","particle":"bottledsun:block/jar_sun"},"elements":[el([5.5,2.5,5.5],[10.5,7.5,10.5],"#sun",False,15),dict(el([6,3,6],[10,7,10],"#sun",False,15),rotation={"origin":[8,5,8],"axis":"y","angle":45}),el([4,0,4],[12,10,12],"#glass"),el([6,10,6],[10,12.5,10],"#glass"),el([6.3,12,6.3],[9.7,15,9.7],"#cork")]},open(M+"bottled_sun_base.json","w"))
# more items
draw("salvage",["................","................","....kk..........","...kssk....kk...","...kssskk.kook..","....ksssskkook..",".....kksskkkk...","..kkk.kssk.kk...",".kbbbkkssskssk..",".kbkbkkkssssk...",".kbbbk.kksssk...","..kkk.kookkssk..","......kook.kssk.",".......kk...kk..","................","................"],{"k":(40,38,40),"s":(150,152,158),"o":(196,110,52),"b":(205,160,75)})
draw("carbon_filter",["................","................","..kkkkkkkkkkkk..","..kwwwwwwwwwwk..","..kwggggggggwk..","..kwgcgcgcgcwk..","..kwggggggggwk..","..kwcgcgcgcgwk..","..kwggggggggwk..","..kwgcgcgcgcwk..","..kwggggggggwk..","..kwcgcgcgcgwk..","..kwwwwwwwwwwk..","..kkkkkkkkkkkk..","................","................"],{"k":(60,56,52),"w":(196,184,158),"g":(74,76,80),"c":(38,40,44)})
draw("helium3",["................","......kkkk......","......kssk......",".....kkkkkk.....","....kwwwwwwk....","....kwbbbbdk....","....kwbHHbdk....","....kwbbHbdk....","....kwbHHbdk....","....kwbbHbdk....","....kwbHHbdk....","....kwbbbbdk....","....kwbbbbdk....","....kddddddk....",".....kkkkkk.....","................"],{"k":(38,44,60),"s":(180,186,196),"w":(226,236,248),"b":(130,190,240),"d":(84,126,184),"H":(250,254,255)})
# remove old flat bottled sun item texture use: block item uses the 3d model

# ================= factory orders, patents, space (v1.1)
ID=O+"assets/bottledsun/textures/item/"
def dimg(name,fn,bg=None):
    im=Image.new("RGBA",(16,16),bg or (0,0,0,0)); fn(im.load()); im.save(ID+name+".png")
def seal(i):
    pal=[(150,155,150),(214,170,84),(110,190,200),(150,165,185),(90,190,130),(190,220,80),(110,180,250),(240,160,240)][i-1]
    def f(p):
        for y in range(16):
            for x in range(16):
                r=((x-7.5)**2+(y-7.5)**2)**.5; import math
                a=math.atan2(y-7.5,x-7.5); R=6.6+.9*math.cos(a*8)
                if r<R:
                    k=.5 if r>R-1.2 else 1.15 if r>4.4 and x+y<15 else .8 if r>4.4 else .95
                    p[x,y]=tuple(min(255,int(c*k)) for c in pal)+(255,)
        for n in range(i):   # tally marks, two rows of four
            x=4+(n%4)*2+ (1 if i<4 and n<4 else 0); y=5 if n<4 else 9
            if i<=4: y=6
            for h in range(3): p[x,y+h]=tuple(int(c*.32) for c in pal)+(255,)
    dimg(f"seal_{i}",f)
for i in range(1,9): seal(i)
draw("stamping_die",["................","....kkkkkkkk....","....klllllmk....","....klmmmmdk....","....kkkkkkkk....",".......km.......",".......km.......",".......km.......","...kkkkkkkkkk...","..klllllllllmk..","..klmkkmmkkmdk..","..klmkkmmkkmdk..","..kmddddddddmk..","..kkkkkkkkkkkk..","................","................"],{"k":(40,42,48),"l":(196,200,206),"m":(140,146,154),"d":(96,101,110)})
draw("pipe_jig",["................","..kkk......kkk..","..klk......klk..","..klkkkkkkkklk..","..kllllllllllk..","..klookllkoolk..","..klookllkoolk..","..kllllllllllk..","..kddkkddkkddk..","..kddk.kk.kddk..","..kddk....kddk..","..kddkkkkkkddk..","..kmmmmmmmmmmk..","..kkkkkkkkkkkk..","................","................"],{"k":(70,44,18),"l":(236,196,110),"o":(50,54,60),"d":(190,140,62),"m":(150,104,42)})
draw("casting_mould",["................","................",".kkkkkkkkkkkkkk.",".klllllllllllmk.",".klkkkkkkkkkkmk.",".klkoohhhhookmk.",".klkohhyyhhokmk.",".klkohhyyhhokmk.",".klkoohhhhookmk.",".klkkkkkkkkkkmk.",".kmmmmmmmmmmddk.",".kkkkkkkkkkkkkk.","..kdk......kdk..","..kkk......kkk..","................","................"],{"k":(44,36,34),"l":(150,120,110),"m":(116,88,80),"d":(84,62,58),"o":(200,70,24),"h":(250,140,40),"y":(255,226,130)})
draw("sealed_patent",["................","...kkkkkkkkk....","..kwwwwwwwwwk...","..kwbbbbbbwwkk..","..kwwwwwwwwwwk..","..kwbbbwbbbwwk..","..kwwwwwwwwwwk..","..kwbbbbbwwwwk..","..kwwwwwrrwwwk..","..kwbbwrRRrwwk..","..kwwwwrRRrwwk..","..kwwwwwrrwwwk..","..kwwwwwrwrwwk..","..kkkkkkrkrkkk..","................","................"],{"k":(110,84,48),"w":(236,218,176),"b":(120,140,180),"r":(150,28,24),"R":(214,58,46)})
draw("patent",["................","..kkkkkkkkkkkk..","..kBBBBBBBBBBk..","..kBwwwBBwBBBk..","..kBwBwBwBwBBk..","..kBwwwBBwBBBk..","..kBBwBBBwwwBk..","..kBBwwwwwBwBk..","..kBBBBBBwBwBk..","..kBwwwwBwwwBk..","..kBwBBwBBBBBk..","..kBwwwwBwwwBk..","..kBBBBBBBBBBk..","..kkkkkkkkkkkk..","................","................"],{"k":(18,38,84),"B":(40,92,170),"w":(214,232,250)})
draw("sunshard",[".........kk.....","........kyyk....",".......kyhhk....","......kyhHyk....",".....kyhHHok....","....koyhHyok....","....koyHHyok....","...kooyhyook....","...kooyhyok.....","..kddooyook.....","..kddooook......","...kddook.......","...kkddk........",".....kk.........","................","................"],{"k":(120,50,8),"y":(255,190,50),"h":(255,232,140),"H":(255,255,235),"o":(246,130,30),"d":(190,76,16)})
draw("prospector_drone",["................",".kkk........kkk.",".klkk......kklk.","..kmkkkkkkkkmk..","...kkllllllkk...","....klllllmk....","....klyyyymk....","....kyccccyk....","....kycwwcyk....","....klyyyymk....","...kkmmmmmmkk...","..kmkkkkkkkkmk..",".klkk..kk..kklk.",".kkk...dd...kkk.",".......dd.......","................"],{"k":(38,42,50),"l":(196,204,214),"m":(140,148,160),"y":(236,180,52),"c":(30,60,90),"w":(130,230,255),"d":(240,120,40)})
def upg(name,a,b):
    draw(name,["................","....kkkkkkkk....","...kllllllllk...","..klaaaaaaaamk..","..klabbbbbbamk..","..klabwwbbbamk..","..klabwbbbbamk..","..klabbbbbbamk..","..klabbbbbbamk..","..klabbbbbbamk..","..klaaaaaaaamk..","...kmmmmmmmmk...","....kkkkkkkk....",".....kgkkgk.....",".....kgkkgk.....","................"],{"k":(34,36,42),"l":(190,196,204),"m":(120,126,136),"a":a,"b":b,"w":(255,255,255),"g":(222,170,62)})
upg("upgrade_moon",(120,124,140),(206,210,222)); upg("upgrade_mars",(130,54,30),(224,110,60)); upg("upgrade_venus",(150,116,30),(240,206,96)); upg("upgrade_mercury",(70,66,74),(150,140,160))
# blocks: shared cube with its own top and side
def face(base,fn):
    im=plate(base,4); fn(im.load()); return im
def box(p,x0,y0,x1,y1,c):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): p[x,y]=noise(c,3)
def it_top(p): box(p,2,2,13,13,(38,40,46)); [box(p,x,3,x,12,(120,126,134)) for x in(4,7,10)]; box(p,6,6,9,9,(236,178,52)); box(p,7,7,8,8,(255,236,150))
def it_side(p): box(p,3,3,12,8,(30,32,38)); box(p,4,4,11,7,(236,150,40)); box(p,5,5,10,6,(255,220,120)); box(p,2,11,13,12,(214,170,84))
def sb_top(p): box(p,2,2,13,13,(34,44,38)); [box(p,3,y,12,y,(96,150,108)) for y in(4,7,10)]
def sb_side(p): box(p,2,3,13,9,(52,96,66)); box(p,5,5,10,7,(150,226,160)); box(p,7,4,8,8,(150,226,160)); box(p,2,12,13,12,(36,60,44))
def dh_top(p): box(p,2,2,13,13,(120,88,52)); box(p,7,2,8,13,(206,180,130)); box(p,2,7,13,8,(206,180,130))
def dh_side(p): box(p,2,3,13,11,(134,98,58)); box(p,7,3,8,11,(206,180,130)); box(p,3,5,5,6,(230,220,196)); box(p,2,13,13,13,(70,120,190))
def dp_top(p):
    box(p,1,1,14,14,(56,60,68))
    for y in range(16):
        for x in range(16):
            r=((x-7.5)**2+(y-7.5)**2)**.5
            if 5.2<r<6.6: p[x,y]=noise((236,180,52),5)
    box(p,5,4,6,11,(240,240,240)); box(p,9,4,10,11,(240,240,240)); box(p,6,7,9,8,(240,240,240))
def dp_side(p):
    for x in range(1,15):
        for y in(12,13): p[x,y]=noise((226,178,44) if (x+y)//2%2 else (40,40,44),4)
    box(p,3,4,12,8,(38,42,50)); box(p,4,5,5,5,(120,230,255)); box(p,7,5,8,5,(120,230,255)); box(p,10,5,11,5,(255,110,80))
def bp_top(p):
    for y in range(16):
        for x in range(16):
            r=((x-7.5)**2+(y-7.5)**2)**.5
            if r<6.6: p[x,y]=noise((214,170,84) if r>5 else (60,40,20) if r>4 else (255,190,60) if r>2 else (255,240,170),4)
def bp_side(p): box(p,2,2,13,5,(214,170,84)); box(p,5,7,10,13,(46,34,22)); box(p,6,8,9,12,(255,190,60)); box(p,7,9,8,11,(255,240,170))
for n,t,s,b in(("intake",it_top,it_side,ST),("surplus_bin",sb_top,sb_side,(84,100,88)),("dispatch_hatch",dh_top,dh_side,(110,82,50)),("drone_pad",dp_top,dp_side,ST),("bottle_plinth",bp_top,bp_side,(150,110,54))):
    face(b,t).save(B+n+"_top.png"); face(b,s).save(B+n+"_side.png")
    json.dump({"parent":"minecraft:block/cube_bottom_top","textures":{"top":f"bottledsun:block/{n}_top","side":f"bottledsun:block/{n}_side","bottom":"bottledsun:block/works_plating"}},open(M+n+"_base.json","w"))
fr=plate((206,160,76),6); p=fr.load(); [p.__setitem__((x,y),(120,82,34,255)) for x in range(3,13) for y in(3,12)]; [p.__setitem__((x,y),(120,82,34,255)) for y in range(3,13) for x in(3,12)]; rivets(fr,[(1,1),(13,1),(1,13),(13,13)],(255,226,150)); fr.save(B+"bottle_frame.png")
gl=Image.new("RGBA",(16,16),(190,228,236,46)); p=gl.load()
for i in range(16): p[i,0]=p[0,i]=(226,246,250,120); p[i,15]=p[15,i]=(120,170,184,110)
for i in range(3,8): p[i,10-i]=(255,255,255,170); p[i+1,10-i]=(255,255,255,90)
gl.save(B+"bottle_glass.png")
li=Image.new("RGBA",(16,16)); p=li.load()
for y in range(16):
    for x in range(16):
        k=random.random(); p[x,y]=noise((255,210,90) if k<.5 else (255,176,48) if k<.8 else (255,244,190),6)
li.save(B+"bottle_light.png")
nm=[f"seal_{i}" for i in range(1,9)]+["stamping_die","pipe_jig","casting_mould","sealed_patent","patent","sunshard","prospector_drone","upgrade_moon","upgrade_mars","upgrade_venus","upgrade_mercury"]
sh=Image.new("RGBA",(100*10,100*3),(60,60,66,255))
for i,k in enumerate(nm): im=Image.open(ID+k+".png").resize((90,90),0); sh.paste(im,((i%10)*100+5,(i//10)*100+5),im)
for i,k in enumerate(["intake_top","intake_side","surplus_bin_side","dispatch_hatch_side","drone_pad_top","drone_pad_side","bottle_plinth_side","bottle_frame","bottle_glass","bottle_light"]):
    im=Image.open(B+k+".png").convert("RGBA").resize((90,90),0); sh.paste(im,(i*100+5,205),im)
sh.save("icons2.png")
