"""textures, models, blockstates and silent advancements for living computers (items7.js, 63_bio.js). Everything is drawn here, nothing is copied. Re-runnable
  python3 tex_bio.py        writes the files and shots/bio.png"""
import json,math,random,os
from PIL import Image,ImageDraw
O="overrides/kubejs/assets/bottledsun/"; ID=O+"textures/item/"; BD=O+"textures/block/"; M=O+"models/block/"; MI=O+"models/item/"; BS=O+"blockstates/"; AD="overrides/kubejs/data/bottledsun/advancement/bio/"
for d in(ID,BD,M,MI,BS,AD,"shots"): os.makedirs(d,exist_ok=True)
random.seed(63)
def cl(v): return max(0,min(255,int(v)))
def sh(c,k): return tuple(cl(x*k) for x in c[:3])
def mix(a,b,t): return tuple(cl(x*(1-t)+y*t) for x,y in zip(a,b))
def nz(c,a): k=random.randint(-a,a); return tuple(cl(x+k) for x in c[:3])
def new(w=16,h=16): return Image.new("RGBA",(w,h))
def px(p,x,y,c,w=16,h=16):
    if 0<=x<w and 0<=y<h: p[x,y]=tuple(cl(v) for v in c[:3])+(255,)
def anim(name,frames,t):
    im=new(16,16*len(frames))
    for i,f in enumerate(frames): im.paste(f,(0,16*i))
    im.save(BD+name+".png"); json.dump({"animation":{"frametime":t}},open(BD+name+".png.mcmeta","w"))
# ---- the nine. body colour, water colour
K=[None,((224,214,150),(74,72,40)),((112,240,208),(12,64,66)),((246,146,82),(78,36,22)),((170,248,150),(28,76,38)),((206,234,255),(40,66,112)),((150,164,255),(26,30,82)),((255,132,160),(92,20,44)),((220,170,255),(62,28,94)),((255,220,104),(122,58,12))]
def body(k,x,y,f):
    """is this pixel part of the creature? 0 no, 1 body, 2 trimming. x and y count from its middle"""
    d=math.hypot(x,y*1.05); a=math.atan2(y,x); w=math.sin(f*math.pi/6)
    if k==1: return 1 if d<3.7 else 2 if d<5 and (int((a+math.pi)*2.55)+f//6)%2 else 0                      # fuzz
    if k==2: return 2 if abs(x-.5*w)<1.1 and -5.2<y<-3.6 else 1 if math.hypot(x*.95,(y-.6)*(1.2 if y>.6 else .95))<3.9 else 2 if abs(x-.3*w)<.6 and y<-2 and y>-5 else 0   # a lamp on a stalk
    if k==3: return 1 if abs(x)<(4.1 if y>1 else 3.2+.3*w) and -2.8+.4*w<y<3.8 and not (abs(x)>3 and y<-1.8) else 0    # slouches
    if k==4: return 1 if d<3.3 else 2 if d<5.2 and abs(math.sin(a*4+f*math.pi/12))>.86 else 0            # spikes, turning slowly
    if k==5: return 1 if abs(x)*.95+abs(y)*.85<4 else 2 if (abs(x)<.6 or abs(y)<.6) and d<5.3 else 0        # a crystal
    if k==6: return 1 if math.hypot(x*.9,y)<3.9 else 2 if abs(y+4)<.6 and abs(x)<2.2 else 0                 # a clerk, with a flat hat
    if k==7: return 1 if math.hypot(x,(y-.8)*1.1)<3.6 or (y<0 and abs(x-.6*w*(y/-4))<2.6+y*.5 and y>-5.2) else 0  # a flame
    if k==8: return 1 if d<3.6+.35*math.sin(a*6+f*math.pi/6) else 2 if (abs(d-5)<.45 and f%6<3 and abs(math.sin(a*1.5))>.6) else 0   # hums
    if k==9: return 1 if d<3.4 else 2 if d<5.3 and (int((a+math.pi)*8/math.pi+.5+f/6)%2==0) and d>3.9 else 0       # rays
    return 0
def creature(p,k,cx,cy,f,sleep=False,shade=1.0):
    c=K[k][0]
    if sleep: c=mix(sh(c,.62),(96,100,110),.45)
    for y in range(3,13):
        for x in range(2,14):
            b=body(k,x-cx,y-cy,f)
            if not b: continue
            k2=1.1-.055*((x-cx)+(y-cy)) if b==1 else .9
            q=sh(c,min(1.25,k2)*shade)
            if k==3 and (x*5+y*3)%11==0 and b==1: q=sh((176,84,44),.75 if sleep else 1)
            if k==9 and b==1 and not sleep: q=mix(q,(255,252,220),max(0,.75-.22*math.hypot(x-cx,y-cy)))
            if k==2 and b==2 and y<cy-3.4 and not sleep: q=(236,255,214)
            if k==6 and b==2: q=(40,44,88)
            px(p,x,y,q)
    ex,ey=round(cx),round(cy); L,R=ex-2,ex+1
    dark=(24,22,34); look=(0,0,0,0,1,1,1,0,0,0,0,0)[f%12]; blink=sleep or f==9
    for e in(L,R):
        if blink: px(p,e,ey,dark); px(p,e+1,ey,dark)
        else:
            px(p,e,ey-1,(255,255,255)); px(p,e+1,ey-1,(255,255,255)); px(p,e,ey,(255,255,255)); px(p,e+1,ey,(255,255,255)); px(p,e+look,ey,dark)
            px(p,e+look,ey-1,dark if k!=9 else (90,52,10))
    if k==6 and not blink: px(p,ex,ey-1,dark)                                      # glasses
    if not sleep:
        if k==8 and f%6<3: px(p,ex,ey+2,dark); px(p,ex-1,ey+2,dark)                # singing
        elif k!=8:
            for a,b in((-2,1),(-1,2),(0,2),(1,1)): px(p,ex+a,ey+b,sh(c,.5))    # pleased to see you
def water(k,f,sleep):
    w=K[k][1] if k else (46,60,70)
    if sleep: w=mix(w,(40,44,52),.6)
    im=new(); p=im.load()
    for y in range(16):
        for x in range(16):
            t=(y-3)/10; g=1.35-.6*t+.07*math.sin(x*.9+f*math.pi/6+y*.5)
            p[x,y]=sh(w,g)+(255,)
    if not sleep:
        for i,(bx,off,s) in enumerate(((3,0,1),(12,5,1),(11,9,2),(4,7,2))):
            by=13-((f*s+off)%12); 
            if 3<=by<=12: px(p,bx,by,mix(sh(w,1.8),(255,255,255),.35))
    for x in range(2,14): px(p,x,3,mix(sh(w,1.7),(255,255,255),.12 if sleep else .3))
    return im
def tankframe(k,f,sleep):
    im=water(k,f,sleep); bob=0 if sleep else round(.9*math.sin(f*math.pi/6)); cy=9 if sleep else 8+bob*.99
    if k==3: cy=9
    creature(im.load(),k,8 if False else 7.5,cy-.0,f,sleep); return im
AW={};SL={}
for k in range(1,10):
    AW[k]=[tankframe(k,f,False) for f in range(12)]; anim(f"bio_awake_{k}",AW[k],5)
    s=tankframe(k,0,True); p=s.load()
    fr=[]
    for f in range(4):                                                         # a small z that drifts up
        q=s.copy(); r=q.load(); zx,zy=10+(f%2),6-f
        for a,b in((0,0),(1,0),(2,0),(1,1),(0,2),(1,2),(2,2)): 
            if f<3 and zy+b>=3: px(r,zx+a,zy+b,(196,202,214))
        fr.append(q)
    SL[k]=fr; anim(f"bio_asleep_{k}",fr,14)
# ---- the nursery: a straw nest under a heat lamp
def nest(im):
    p=im.load()
    for x in range(2,14):
        for y in range(10,13):
            if y>=11 or (x*7+y*3)%3: px(p,x,y,nz((206,172,96) if (x+y)%3 else (168,130,62),8))
    return im
def warm(f):
    im=new(); p=im.load()
    for y in range(16):
        for x in range(16):
            d=math.hypot(x-7.5,(y-3)*.8); p[x,y]=mix((255,196,110),(94,48,44),min(1,d/8+.03*math.sin(f+x)))+(255,)
    return im
cold=new(); p=cold.load()
for y in range(16):
    for x in range(16): p[x,y]=sh((74,78,88),1.2-.05*(y-3))+(255,)
random.seed(1); nest(cold).save(BD+"bio_nest_empty.png")
busy=[]
for f in range(8):
    random.seed(1); im=nest(warm(f)); p=im.load(); s=2.0+.35*math.sin(f*math.pi/4)
    for y in range(4,12):
        for x in range(3,13):
            d=math.hypot(x-7.5-.4*math.sin(f*math.pi/4),(y-9)*.85)
            if d<s: px(p,x,y,sh((255,238,214),1.1-.08*(x-7+y-8)))
    px(p,6 if f%4<2 else 7,8,(255,255,255)); busy.append(im)
anim("bio_nest_busy",busy,5)
KID={}
for k in range(1,10):
    fr=[]
    for f in range(12):
        random.seed(1); im=nest(warm(0)); p=im.load(); c=K[k][0]; hop=1 if f in(3,4) else 0
        for y in range(4,12):
            for x in range(3,13):
                if math.hypot(x-7.5,(y-8.6+hop)*1.1)<2.9: px(p,x,y,sh(c,1.15-.07*(x-7+y-8)))
        for e in(6,9): 
            px(p,e,8-hop,(24,22,34)); 
            if f!=9: px(p,e,7-hop,(255,255,255))
        fr.append(im)
    KID[k]=fr; anim(f"bio_young_{k}",fr,5)
# ---- metal and glass. One sheet for the frame: the edges are metal, the middle is see-through with a glint
ST=(98,106,114)
def metal(c,x,y,a=5): return nz(sh(c,1.25 if x==0 or y==0 else .66 if x==15 or y==15 else 1),a)
def side(c,trim,name):
    im=new(); p=im.load()
    for y in range(16):
        for x in range(16):
            if y<3 or y>12: q=metal(c,x,y); 
            elif x<2 or x>13: q=nz(sh(c,1.15 if x in(0,13) else .8),4)
            else: continue
            if y in(2,): q=sh(c,.6)
            if y==13: q=sh(c,1.25)
            p[x,y]=q+(255,)
    for x in(1,14): p[x,1]=(170,178,186,255); p[x,14]=(170,178,186,255)
    for x in range(5,11): p[x,14]=trim+(255,)
    im.save(BD+name+".png"); return im
def glint(name):
    im=new(); p=im.load()
    p[2,5]=p[3,4]=p[4,3]=(255,255,255,255); p[13,11]=p[12,12]=(230,246,255,255)
    im.save(BD+name+".png"); return im
def top(c,trim,name,kind):
    im=new(); p=im.load()
    for y in range(16):
        for x in range(16):
            q=metal(c,x,y); d=math.hypot(x-7.5,y-7.5)
            if kind=="tank":
                if d<4.6: q=sh(c,.55)
                if d<3.6: q=nz((58,64,72),3)
                if d<1.5: q=trim
                if (x in(3,12) and y in(3,12)): q=(176,184,192)
                if abs(x-7.5)<1 and 0<y<4: q=(196,140,80)
            else:
                if 3<=x<=12 and 3<=y<=12: q=nz((226,196,180) if (x//2+y//2)%2 else (240,224,206),4)
                if d<2: q=trim
            p[x,y]=q+(255,)
    im.save(BD+name+".png"); return im
TS=side(ST,(110,230,200),"bio_tank_side"); TT=top(ST,(110,230,200),"bio_tank_top","tank"); GL=glint("bio_glint")
NS=side((190,160,140),(255,170,120),"bio_nursery_side"); NT=top((190,160,140),(255,170,120),"bio_nursery_top","nursery")
# the frame is a full cube with holes in it, then the contents one pixel inside, lit from within, then a glint on the glass
def model(name,frame,lid,inside):
    f=lambda t,uv=None,cull=None,glow=False: {k:v for k,v in {"texture":t,"uv":uv,"cullface":cull,"neoforge_data":{"block_light":13,"sky_light":13} if glow else None}.items() if v}
    S=("north","south","east","west"); glow=inside!="bio_nest_empty" and inside is not None and "asleep" not in inside
    el=[{"from":[0,0,0],"to":[16,16,16],"faces":{**{s:f("#side",[0,0,16,16],s) for s in S},"up":f("#top",[0,0,16,16],"up"),"down":f("#bottom",[0,0,16,16],"down")}}]
    # the inside of the far walls, so an empty tank is not a hole in the world
    el+=[{"from":[1,2,1],"to":[15,3,15],"faces":{"up":f("#bottom",[1,1,15,15])}},{"from":[1,13,1],"to":[15,14,15],"faces":{"down":f("#bottom",[1,1,15,15])}}]
    if inside: el.append({"from":[1.5,2.9,1.5],"to":[14.5,13.1,14.5],"shade":False,"faces":{s:f("#in",[2,3,14,13],None,glow) for s in S}})
    el.append({"from":[.4,0,.4],"to":[15.6,16,15.6],"faces":{s:f("#glint",[0,0,16,16]) for s in S}})
    t={"side":"bottledsun:block/"+frame,"top":"bottledsun:block/"+lid,"bottom":"bottledsun:block/works_plating","glint":"bottledsun:block/bio_glint","particle":"bottledsun:block/"+lid}
    if inside: t["in"]="bottledsun:block/"+inside
    json.dump({"parent":"minecraft:block/block","render_type":"minecraft:cutout","textures":t,"elements":el},open(M+name+".json","w"))
model("culture_tank_0","bio_tank_side","bio_tank_top",None)
for k in range(1,10): model(f"culture_tank_{k}","bio_tank_side","bio_tank_top",f"bio_awake_{k}"); model(f"culture_tank_{k+9}","bio_tank_side","bio_tank_top",f"bio_asleep_{k}")
model("culture_nursery_0","bio_nursery_side","bio_nursery_top","bio_nest_empty"); model("culture_nursery_1","bio_nursery_side","bio_nursery_top","bio_nest_busy")
for k in range(1,10): model(f"culture_nursery_{k+1}","bio_nursery_side","bio_nursery_top",f"bio_young_{k}")
for b,n in(("culture_tank",19),("culture_nursery",11)): json.dump({"variants":{f"look={i}":{"model":f"bottledsun:block/{b}_{i}"} for i in range(n)}},open(BS+b+".json","w"))
# ---- seed bank: a card catalogue of little jars. Number Cruncher: tape, dials, regret
def bank(x,y):
    c=metal((112,88,66),x,y)
    gx,gy=(x-1)%5,(y-1)%5
    if 1<=x<=14 and 1<=y<=14:
        i=(x-1)//5+(y-1)//5*3
        if gx==4 or gy==4: return sh((112,88,66),.7)
        if 1<=gx<=2 and 1<=gy<=3: return (214,220,226) if gy==1 else sh(K[i%9+1][0],1.05 if gx==1 else .8)
        return (44,38,40)
    return c
def bankt(x,y):
    c=metal((112,88,66),x,y)
    if 4<=x<=11 and 4<=y<=11: return (232,226,206) if 5<=x<=10 and 5<=y<=10 and not(y in(6,8) and 6<=x<=9) else (70,56,46)
    return c
def crun(x,y):
    c=metal((150,142,120),x,y)
    if 2<=x<=13 and 2<=y<=6:
        for q in(4.5,10.5):
            d=math.hypot(x-q,y-4)
            if d<2.6: return (40,42,48) if d>1.9 or d<.9 else (206,210,214)
        return (58,60,68)
    if 5<=x<=10 and 9<=y<=14: return ((60,56,52) if (x*3+y*5)%4==0 and 6<=x<=9 else (238,230,204))
    if y==8 and 2<=x<=13: return (44,46,52)
    if (x,y) in((2,10),(2,12)): return (255,110,80)
    if (x,y) in((13,10),(13,12)): return (110,235,140)
    return c
def crunt(x,y):
    c=metal((150,142,120),x,y)
    if 3<=x<=12 and 3<=y<=12: return nz((52,54,62),3) if y%2 else nz((120,116,104),4)
    return c
def flat(fn,n):
    im=new(); p=im.load()
    for y in range(16):
        for x in range(16): p[x,y]=tuple(fn(x,y))+(255,)
    im.save(BD+n+".png"); return im
SB=flat(bank,"seed_bank_side"); SBT=flat(bankt,"seed_bank_top"); NC=flat(crun,"number_cruncher_side"); NCT=flat(crunt,"number_cruncher_top")
for n in("seed_bank","number_cruncher"): json.dump({"parent":"minecraft:block/cube_bottom_top","textures":{"top":f"bottledsun:block/{n}_top","side":f"bottledsun:block/{n}_side","bottom":"bottledsun:block/works_plating"}},open(M+n+"_base.json","w"))
# ---- items
def jar(k):
    im=new(); p=im.load()
    for x in range(5,11):
        for y in(1,2): px(p,x,y,sh((186,136,84),1.2 if y==1 else .85))
    for y in range(3,15):
        for x in range(3,13):
            e=x in(3,12) or y in(3,14)
            if y<5 and x in(3,12) or (x,y) in((3,14),(12,14)): continue
            if e: px(p,x,y,(168,194,206) if x<8 else (112,136,150))
            elif k: 
                if y>5: px(p,x,y,sh(K[k][1],1.6-.05*y))
            elif k is None: px(p,x,y,(92,112,122) if y>5 else (134,156,166))
            elif y>5: px(p,x,y,(112,116,126) if (x+y)%5 else (140,144,154))
    if k:
        c=K[k][0]
        for y in range(6,14):
            for x in range(4,12):
                d=math.hypot(x-7.5,y-9.8); 
                if d<3.1: px(p,x,y,sh(c,1.15-.05*(x-7+y-9)))
        if k==9:
            for x,y in((4,7),(11,7),(4,12),(11,12),(7,6),(8,6)): px(p,x,y,c)
        if k==4:
            for x,y in((4,7),(11,7),(4,12),(11,12)): px(p,x,y,c)
        if k==2: px(p,7,6,(236,255,214)); px(p,8,6,(236,255,214))
        if k==6:
            for x in range(5,11): px(p,x,7,(40,44,88))
        for e in(6,9): px(p,e,9,(24,22,34)); px(p,e,8 if k!=6 else 9,(255,255,255) if k!=6 else (24,22,34))
        if k==6: px(p,6,9,(255,255,255)); px(p,9,9,(255,255,255)); px(p,7,9,(24,22,34)); px(p,8,9,(24,22,34))
        for x,y in((6,10),(7,11),(8,11),(9,10)): px(p,x,y,sh(c,.5))
    if k==0:
        for x,y in((6,7),(7,6),(8,6),(9,7),(9,8),(8,9),(8,10),(8,12)): px(p,x,y,(240,240,244))   # no label
    px(p,5,6,(255,255,255)); px(p,5,7,(236,248,255))
    return im
J={k:jar(k) for k in range(0,10)}; J[0].save(ID+"culture.png"); EJ=jar(None); EJ.save(ID+"culture_jar.png")
for k in range(1,10): J[k].save(ID+f"culture_{k}.png"); json.dump({"parent":"minecraft:item/generated","textures":{"layer0":f"bottledsun:item/culture_{k}"}},open(MI+f"culture_{k}.json","w"))
json.dump({"parent":"minecraft:item/generated","textures":{"layer0":"bottledsun:item/culture"},"overrides":[{"predicate":{"custom_model_data":k},"model":f"bottledsun:item/culture_{k}"} for k in range(1,10)]},open(MI+"culture.json","w"))
def outline(fn,line=(26,24,32)):
    im=new(); p=im.load()
    for y in range(16):
        for x in range(16):
            c=fn(x,y)
            if c: px(p,x,y,c)
    s=im.copy().load()
    for y in range(16):
        for x in range(16):
            if s[x,y][3]==0 and any(0<=x+a<16 and 0<=y+b<16 and s[x+a,y+b][3] for a,b in((1,0),(-1,0),(0,1),(0,-1))): px(p,x,y,line)
    return im
def tape(x,y):
    d=math.hypot(x-5.5,y-6)
    if d<4.6: return (200,160,70) if d>3.7 else (90,70,50) if d<1.3 else sh((242,232,202),1 if int(d*1.6)%2 else .88)
    if 5<=x<=13 and 9<=y<=13 and x-5>=(y-13)*.5:
        if y in(10,12) and x%2==0 or y==11 and x%3==0: return (70,56,50)
        return sh((242,232,202),1.02-.02*(x-5))
def supper(x,y):
    w=[0,3.2,4.0,4.4,4.8,5.2,5.4,5.6][max(0,min(7,y-4))] if 4<=y<=11 else 0
    if y in(12,13) and abs(x-7.5)<6.6-(y-12)*2: return sh((214,220,226),1.1 if y==12 else .8)
    if w and abs(x-7.5)<w: 
        if (x,y) in((6,7),(9,7)): return (30,60,54)
        return sh((116,236,196),1.25-.05*(x-4)-.05*(y-4)) if (x+y*2)%7 else (240,236,214)
    if (x,y) in((7,3),(8,3),(8,2)): return (230,80,90)
def jelly(x,y):
    d=math.hypot((x-7.5)*.8,(y-10)*1.35)+.45*math.sin(x*1.3+y)
    if d<4.8: return (226,214,178) if (x,y) in((5,8),(6,8),(5,9)) else sh((150,132,98),1.2-.045*(x-4+y-7)) if (x*3+y*5)%8 else (120,150,110)
def book(x,y):
    if 3<=x<=12 and 2<=y<=13:
        if x==3: return (44,58,96)
        if y>=12 or x==12: return (236,228,204) if (x+y)%2 else (206,196,170)
        if 5<=x<=10 and 4<=y<=9:
            return (110,235,200) if (x,y) in((6,7),(7,8),(8,7),(9,6),(9,5)) else (236,228,204)
        return sh((74,96,156),1.2-.04*(x+y-5))
BK=outline(book); BK.save(ID+"answer_book.png")
SO=outline(tape); SO.save(ID+"solution.png"); SU=outline(supper); SU.save(ID+"culture_supper.png"); SJ=outline(jelly); SJ.save(ID+"spent_jelly.png")
# ---- silent advancements, granted by the script
for a in("culture","young","newkind","kinds5","kinds9","bank","solution","brain6","clever","job"): json.dump({"criteria":{"done":{"trigger":"minecraft:impossible"}},"requirements":[["done"]]},open(AD+a+".json","w"))
# ---- a picture of the lot
def face(inside,sd):
    im=new()
    if inside: im.paste(inside.crop((2,3,14,13)).resize((13,10),0),(2,3))
    else: ImageDraw.Draw(im).rectangle((2,3,13,12),fill=(52,58,66,255))
    im.paste(GL,(0,0),GL); im.paste(sd,(0,0),sd); return im
S=76; rows=[[face(AW[k][0],TS) for k in range(1,10)],[face(AW[k][4],TS) for k in range(1,10)],[face(SL[k][1],TS) for k in range(1,10)],[face(KID[k][0],NS) for k in range(1,10)],[J[k] for k in range(1,10)],[face(None,TS),TT,face(cold,NS),face(busy[2],NS),NT,SB,SBT,NC,NCT],[J[0],EJ,SO,BK,SU,SJ]]
pv=Image.new("RGBA",(9*S+8,len(rows)*S+8),(58,60,66,255))
for j,r in enumerate(rows):
    for i,im in enumerate(r): q=im.resize((68,68),0); pv.paste(q,(i*S+8,j*S+8),q)
pv.save("shots/bio.png"); print("ok",pv.size)
