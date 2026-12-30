"""textures for the 2.0 items and blocks (items2.js). Everything is drawn here, nothing is copied"""
import json,math,random,os
from PIL import Image
O="overrides/kubejs/assets/bottledsun/"; ID=O+"textures/item/"; B=O+"textures/block/"; M=O+"models/block/"
random.seed(1986)
def cl(v): return max(0,min(255,int(v)))
def nz(c,a): k=random.randint(-a,a); return tuple(cl(x+k) for x in c[:3])+(c[3] if len(c)>3 else 255,)
def sh(c,k): return tuple(cl(x*k) for x in c)
def draw(name,rows,pal,where=ID):
    im=Image.new("RGBA",(16,16)); p=im.load(); assert len(rows)==16,(name,len(rows))
    for y,r in enumerate(rows):
        assert len(r)==16,(name,y,len(r))
        for x,ch in enumerate(r):
            if ch!=".": p[x,y]=tuple(pal[ch])+(255,)
    im.save(where+name+".png")
def shape(name,fn,where=ID):
    im=Image.new("RGBA",(16,16)); p=im.load()
    for y in range(16):
        for x in range(16):
            c=fn(x,y)
            if c: p[x,y]=tuple(cl(v) for v in c[:3])+(c[3] if len(c)>3 else 255,)
    im.save(where+name+".png")
def outline(name,where=ID,c=(24,24,30)):
    im=Image.open(where+name+".png"); s=im.load(); o=im.copy(); p=o.load()
    for y in range(16):
        for x in range(16):
            if s[x,y][3]==0 and any(0<=x+a<16 and 0<=y+b<16 and s[x+a,y+b][3]>0 for a,b in((1,0),(-1,0),(0,1),(0,-1))): p[x,y]=c+(255,)
    o.save(where+name+".png")
# ---- items
def nodule(x,y):
    best=None
    for cx,cy,r in((6,9,4.4),(10,8,3.7),(8.5,5.5,3.2)):
        d=math.hypot(x-cx,y-cy)
        if d<r: 
            k=1.25-.16*(x-cx+y-cy+2)*.5-d/r*.35; best=sh((92,78,84),k)
    if best and (x*7+y*5)%11==0: best=(120,190,200)
    return best
shape("abyssal_nodule",nodule); outline("abyssal_nodule")
ING=["................","................","................","................",".......kkkkkk...","....kkkhhhhhak..","..kkhhhhhhhaabk.",".khhhhhhhaaabbk.",".kaaaaaaaaabbbk.",".kaaawaaaaabbk..",".kaaaaaaaabbk...",".kbbbbbbbbkk....","..kkkkkkkk......","................","................","................"]
draw("pressure_alloy",ING,{"k":(18,34,44),"h":(160,214,216),"a":(86,142,152),"b":(48,92,106),"w":(220,250,248)})
draw("pressure_liner",["................","....kk....kk....","...kttk..kttk...","..ktTttkkttTtk..","..ktTttttttTtk..","..kkttooootttk..","....ktoWWotk....","....ktoWwotk....","....kttootTk....","....ktTttTtk....","....ktTttTtk....","....ktTttTtk....","....kttttttk....","....kddddddk....",".....kkkkkk.....","................"],{"k":(16,28,36),"t":(58,112,122),"T":(84,150,158),"o":(206,160,76),"W":(230,250,250),"w":(140,200,210),"d":(36,70,80)})
def cinder(x,y):
    d=math.hypot((x-7.5)*1.0,(y-8.5)*1.1)+((x*3+y*7)%5)*.28
    if d>6: return None
    crack=abs(((x*2-y)%9)-4)<1 or abs(((x+y*2)%11)-5)<1
    return (120,220,255) if crack and d<3.4 else (60,130,230) if crack else sh((44,40,50),1.35-.07*(x+y-6))
shape("cinder",cinder); outline("cinder",c=(12,12,18))
draw("coolant_cell",["................",".....kkkkkk.....",".....kssssk.....","....kkkkkkkk....","....kwbbbbck....","....kwbWbbck....","....kwbbbbck....","....kwWbWbck....","....kwbbbbck....","....kwbbWbck....","....kwbbbbck....","....kkkkkkkk....","....kssssmmk....",".....kkkkkk.....","................","................"],{"k":(24,34,46),"s":(176,186,196),"m":(120,130,142),"w":(220,250,255),"b":(96,196,236),"W":(240,255,255),"c":(48,128,190)})
draw("sea_scooter",["................","................","...kk...........","..kyyk....kkkk..","..kyyykkkkooook.","...kyyyyyyyoooWk","..kkyyyyyyyyooWk",".kdkyyhhhyyyyook",".kdkyyhhhyyyyok.","..kkkyyyyyyykk..",".kddkkkkkkkk....",".kddk..kkdk.....","..kk....kddk....","........kddk....",".........kk.....","................"],{"k":(30,24,18),"y":(236,178,52),"o":(200,120,40),"W":(210,245,255),"d":(76,84,92),"h":(255,222,130)})
draw("camp_intel",["................","..kkkkkkkkkkk...","..kpppppppppkk..","..kpbbbbpppppk..","..kpppppppxpxk..","..kpgggppppxpk..","..kpggggppxpxk..","..kppgggppppPk..","..kprrppggppPk..","..kpprrpgggpPk..","..kppprrrppPPk..","..kpbbbpppPPPk..","..kPPPPPPPPPPk..","..kkkkkkkkkkkk..","................","................"],{"k":(70,50,30),"p":(226,204,156),"P":(196,170,122),"b":(110,90,64),"g":(140,160,96),"x":(200,48,40),"r":(120,96,190)})
def notes(n,c,mark):
    rows=["................","..kkkkkkkkk.....","..kwwwwwwwkk....","..kwllllwwwPk...","..kwwwwwwwwwk...","..kwllllllwwk...","..kwwwwwwwwwk...","..kwwwwwwwwwk...","..kwwwwwwwwwk...","..kwwwwwwwwwk...","..kwwwwwwwwwk...","..kwwwwwwwwwk...","..kwllllwwwwk...","..kwwwwwwwwwk...","..kkkkkkkkkkk...","................"]
    g=[list(r) for r in rows]
    for x,y in mark: g[y][x]="m"
    draw(f"notes_{n}",["".join(r) for r in g],{"k":sh(c,.35),"w":(238,230,208),"P":(200,188,160),"l":(150,142,126),"m":c})
notes(3,(226,96,36),[(7,7),(6,8),(7,8),(8,8),(6,9),(7,9),(8,9),(5,10),(6,10),(8,10),(9,10),(6,11),(7,11),(8,11)])
notes(5,(40,120,190),[(4,8),(5,7),(6,8),(7,9),(8,8),(9,7),(10,8),(4,10),(5,9),(6,10),(7,11),(8,10),(9,9),(10,10)])
notes(7,(120,96,200),[(7,7),(7,8),(5,9),(6,9),(7,9),(8,9),(9,9),(7,10),(6,11),(8,11),(10,7),(4,11)])
notes(8,(200,60,150),[(5,8),(6,7),(7,7),(8,7),(9,8),(5,9),(9,9),(5,10),(6,11),(7,11),(8,11),(9,10),(7,9)])
def plan(x,y):
    if 2<=x<=13 and 2<=y<=13:
        e=min(x-2,13-x,y-2,13-y)
        if e==0: return (120,80,24)
        d=math.hypot(x-7.5,y-7.5)
        if d<1.8: return (255,250,210)
        if d<2.8: return (255,190,70)
        a=math.atan2(y-7.5,x-7.5)
        if 4.0<d<5.0: return (255,214,120) if int((a+3.2)*4)%2 else (60,96,190)
        return (30,58,140) if (x+y)%4 else (46,78,168)
shape("rev10_plan",plan)
def seal(i,pal):
    def f(x,y):
        r=math.hypot(x-7.5,y-7.5); a=math.atan2(y-7.5,x-7.5); R=6.6+.9*math.cos(a*8)
        if r<R:
            k=.5 if r>R-1.2 else 1.15 if r>4.4 and x+y<15 else .8 if r>4.4 else .95
            if i==9 and r<3.4 and (abs(r-2.6)<.7 or abs(x-7.5)<.6 or r<.9): return sh(pal,.3)
            if i==10 and r<3.8 and ((x+y)%3==0): return (255,240,170)
            return sh(pal,k)
    shape(f"seal_{i}",f)
seal(9,(200,170,255)); seal(10,(255,196,90))
# ---- block helpers
def tile(name,fn,anim=None):
    im=Image.new("RGBA",(16,16)); p=im.load()
    for y in range(16):
        for x in range(16):
            c=fn(x,y); p[x,y]=tuple(cl(v) for v in c[:3])+((c[3] if len(c)>3 else 255),)
    im.save(B+name+".png"); return im
def edge(x,y,c,hi=1.22,lo=.68): return sh(c,lo) if x==15 or y==15 else sh(c,hi) if x==0 or y==0 else c
def plate(c,a=5):
    def f(x,y): return nz(edge(x,y,c),a)
    return f
def smooth(seed,n=5):
    r=random.Random(seed); g=[[r.random() for _ in range(n)] for _ in range(n)]
    def f(x,y):
        u,v=x*n/16,y*n/16; i,j=int(u),int(v); a,b=u-i,v-j; a=a*a*(3-2*a); b=b*b*(3-2*b)
        q=lambda s,t:g[t%n][s%n]
        return (q(i,j)*(1-a)+q(i+1,j)*a)*(1-b)+(q(i,j+1)*(1-a)+q(i+1,j+1)*a)*b
    return f
def rock(name,base,var,spots=None,seed=1):
    s=smooth(seed); s2=smooth(seed+50,8)
    def f(x,y):
        k=.78+.32*s(x,y)+.16*s2(x,y); c=nz(sh(base,k),var)
        if spots:
            q=spots(x,y)
            if q: c=nz(q,6)
        return c
    return tile(name,f)
def blobs(pts,cols):
    def f(x,y):
        for cx,cy,r in pts:
            dx=min(abs(x-cx),16-abs(x-cx)); d=math.hypot(dx,y-cy)
            if d<r: return cols[0] if d<r*.45 else cols[1] if d<r*.8 else cols[2]
    return f
rock("nodule_ore",(86,92,112),4,blobs([(4,4,2.6),(11,6,2.9),(6,11,2.8),(13,13,2.0)],[(150,220,226),(112,96,104),(58,48,58)]),3)
rock("cinder_ore",(54,50,58),4,lambda x,y:(150,232,255) if abs(y-(4+3*math.sin(x*.7)))<.7 else (52,120,226) if abs(y-(4+3*math.sin(x*.7)))<1.7 else (150,232,255) if abs(y-(11+2.2*math.sin(x*.5+2)))<.7 else (52,120,226) if abs(y-(11+2.2*math.sin(x*.5+2)))<1.6 else None,4)
def vent(x,y):
    k=(x*2+y)%8; t=y/16
    c=[(40,190,190),(70,230,214),(150,255,236),(90,240,220),(44,176,196),(28,130,170),(24,108,150),(32,150,176)][k]
    return nz(sh(c,1.12-.35*t),5)
tile("vent_crystal",vent)
rock("crater_rock",(70,58,84),5,lambda x,y:(150,96,190) if (abs((x*3-y*2)%17-8)<1 and (x+y)%3) else None,6)
def tg(x,y):
    e=x in(0,15) or y in(0,15); s=smooth(8)(x,y)
    if e: return (170,240,190,190)
    if (x-y)%9==0: return (220,255,226,170)
    return (90+60*s,200+40*s,150+40*s,105)
tile("crater_glass",tg)
def core(x,y):
    d=math.hypot(x-7.5,y-7.5); a=math.atan2(y-7.5,x-7.5); k=.5+.5*math.sin(a*5+d*1.3)
    c=(255,250,235) if d<2.5 else tuple(p*k+q*(1-k) for p,q in zip((255,170,90),(190,70,220))) if d<6.6 else tuple(p*k+q*(1-k) for p,q in zip((120,30,150),(50,16,90)))
    return nz(c,4)
tile("revision_core",core)
def bg(x,y):
    d=math.hypot(x-7.5,y-7.5); k=random.random(); return nz((255,232,150) if d<4 or k<.4 else (255,206,92) if k<.8 else (255,250,220),6)
tile("bottle_light_gold",bg)
# machines found
def lost(x,y):
    c=edge(x,y,(96,78,66))
    if 2<=x<=13 and 2<=y<=7: c=(34,32,36) if (y-2)%2 else (128,104,84)
    if (x-5)**2+(y-11)**2<7: c=(206,150,70) if (x-5)**2+(y-11)**2>2 else (54,40,30)
    if 10<=x<=12 and 10<=y<=12: c=(224,70,46) if (x,y)==(11,11) else (60,30,26)
    return nz(c,7)
tile("lost_machine",lost)
def rust(c1,c2,seed):
    s=smooth(seed,4); return lambda x,y:nz(edge(x,y,tuple(a*(1-s(x,y))+b*s(x,y) for a,b in zip(c1,c2)),1.15,.65),7)
tile("rust_plating",lambda x,y:(60,40,32) if (x,y) in((2,2),(13,2),(2,13),(13,13)) else rust((150,84,48),(92,70,62),12)(x,y))
tile("rust_grille",lambda x,y:nz((26,20,20),3) if 2<=x<=13 and 2<=y<=13 and x%3!=1 else rust((146,82,48),(88,66,58),13)(x,y))
HU=(74,120,132)
def hull(x,y):
    c=edge(x,y,HU)
    if x in(3,12) and y in(3,12): return (190,224,226)
    if y==8 and 0<x<15: c=sh(HU,.72)
    if y==9 and 0<x<15: c=sh(HU,1.18)
    return nz(c,4)
tile("hull_plating",hull)
def hglass(x,y):
    if x in(0,15) or y in(0,15): return HU+(235,)
    if 8<x+y<11: return (226,250,255,120)
    return (120,200,220,48)
tile("hull_glass",hglass)
def hl(x,y):
    if x<2 or y<2 or x>13 or y>13: return nz(edge(x,y,HU),4)
    d=abs(x-7.5)+abs(y-7.5); return nz((214,255,250) if d<6 else (120,226,226),3)
tile("hull_light",hl)
def heart(x,y):
    d=math.hypot(x-7.5,y-7.5)
    if x<2 or y<2 or x>13 or y>13: return nz(edge(x,y,(110,60,44)),6)
    if d<2: return (255,214,150)
    if d<4: return nz((236,72,40),8)
    if d<5.2: return (70,24,20)
    return nz((64,46,44),6) if (x+y)%4 else (120,72,54)
tile("camp_heart",heart)
def shield(x,y):
    if (x in(3,12)) or (y in(3,12)): return nz((40,60,110),4)
    d=math.hypot(x-7.5,y-7.5); return (210,236,255) if d<1.8 else nz((92,150,255),8) if d<4 else nz(edge(x,y,(66,76,104)),5)
tile("camp_shield",shield)
def ban(x,y):
    c=(150,34,34) if (x//2)%2 else (132,28,30)
    if y in(0,15): c=(86,60,40)
    if abs(math.hypot(x-7.5,y-7)-3.8)<.7: c=(236,220,190)
    if x==7 and 4<=y<=7 or y==7 and 7<=x<=9: c=(236,220,190)
    return nz(c,4)
tile("camp_banner",ban)
# machines with their own top and side
def bx(p,x0,y0,x1,y1,c,a=3):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): p[x,y]=nz(c,a)
def circ(p,r0,r1,c,cx=7.5,cy=7.5):
    for y in range(16):
        for x in range(16):
            if r0<=math.hypot(x-cx,y-cy)<r1: p[x,y]=nz(c,4)
def machine(n,base,top,side):
    for part,fn in(("top",top),("side",side)):
        im=Image.new("RGBA",(16,16)); p=im.load()
        for y in range(16):
            for x in range(16): p[x,y]=nz(edge(x,y,base),4)
        fn(p); im.save(B+f"{n}_{part}.png")
    json.dump({"parent":"minecraft:block/cube_bottom_top","textures":{"top":f"bottledsun:block/{n}_top","side":f"bottledsun:block/{n}_side","bottom":"bottledsun:block/works_plating","particle":f"bottledsun:block/{n}_side"}},open(M+n+"_base.json","w"))
def db_t(p): circ(p,0,6.6,(206,160,76)); circ(p,0,5,(40,60,70)); circ(p,0,3.6,(90,190,210)); bx(p,7,1,8,14,(150,110,50)); circ(p,0,1.6,(226,250,255))
def db_s(p): circ(p,0,5.6,(206,160,76),7.5,7); circ(p,0,4.2,(30,50,60),7.5,7); circ(p,0,3.4,(96,196,216),7.5,7); bx(p,5,4,6,5,(230,252,255)); bx(p,1,13,14,14,(120,86,40))
def pc_t(p): bx(p,2,2,13,13,(30,28,30)); [bx(p,x,2,x,13,(160,110,60)) for x in(3,6,9,12)]; [bx(p,2,y,13,y,(130,88,48)) for y in(4,11)]; circ(p,0,2.2,(236,178,52))
def pc_s(p): bx(p,2,2,13,13,(26,24,26)); [bx(p,x,2,x,13,(170,120,64)) for x in(2,5,10,13)]; [p.__setitem__((x,x) ,nz((206,150,80),4)) for x in range(3,13)]; [p.__setitem__((15-x,x),nz((206,150,80),4)) for x in range(3,13)]; bx(p,6,6,9,9,(236,178,52)); bx(p,7,7,8,8,(255,240,170))
def cg_t(p): circ(p,0,7,(60,44,80)); circ(p,4.4,6,(200,120,255)); circ(p,0,3.4,(255,176,96)); circ(p,0,1.8,(255,250,230))
def cg_s(p): bx(p,2,2,13,13,(38,28,54)); [p.__setitem__((x,y),nz((200,120,255),6)) for y in range(3,13) for x in range(3,13) if abs(abs(x-7.5)+abs(y-7.5)-4.5)<.8]; circ(p,0,2.2,(255,190,110)); bx(p,2,14,13,14,(226,178,44))
def hc_t(p): circ(p,0,6.4,(150,200,206)); circ(p,0,5,(40,70,80)); [bx(p,x,3,x,12,(120,220,226)) for x in(5,10)]; bx(p,3,7,12,8,(120,220,226)); circ(p,0,1.8,(235,255,250))
def hc_s(p): bx(p,2,2,13,9,(30,54,64)); [p.__setitem__((x,y),nz((110,226,226),5)) for x in range(3,13) for y in range(3,9) if abs(math.hypot(x-7.5,y-9)-4.6)<.7]; bx(p,7,6,8,8,(240,255,250)); bx(p,2,12,13,12,(206,160,76))
def cp_t(p): bx(p,2,2,13,13,(50,70,90)); [p.__setitem__((x,y),nz((214,246,255),4)) for x in range(3,13) for y in range(3,13) if x in(7,8) or y in(7,8) or abs(x-7.5)==abs(y-7.5)]; circ(p,0,1.6,(110,206,240))
def cp_s(p): [bx(p,2,y,13,y,(200,230,240)) for y in(3,5,7,9)]; [bx(p,2,y,13,y,(40,60,76)) for y in(4,6,8)]; bx(p,6,11,9,13,(110,206,240)); bx(p,7,12,8,12,(235,255,255))
machine("dive_bell",(150,108,52),db_t,db_s); machine("pit_cage",(92,74,60),pc_t,pc_s); machine("crater_gate",(74,56,96),cg_t,cg_s); machine("habitat_core",HU,hc_t,hc_s); machine("coolant_post",(104,124,140),cp_t,cp_s)
if __name__=="__main__":
    its=["abyssal_nodule","pressure_alloy","pressure_liner","cinder","coolant_cell","sea_scooter","camp_intel","notes_3","notes_5","notes_7","notes_8","rev10_plan","seal_9","seal_10"]
    bl=["nodule_ore","cinder_ore","vent_crystal","crater_rock","crater_glass","revision_core","lost_machine","rust_plating","rust_grille","hull_plating","hull_glass","hull_light","camp_heart","camp_shield","camp_banner"]+[a+b for a in("dive_bell","pit_cage","crater_gate","habitat_core","coolant_post") for b in("_top","_side")]
    s=Image.new("RGBA",(10*74,4*74),(54,54,60,255))
    for i,(d,n) in enumerate([(ID,n) for n in its]+[(None,0)]*6+[(B,n) for n in bl][:20]):
        if d: im=Image.open(d+n+".png").convert("RGBA").resize((68,68),0); s.paste(im,(i%10*74+3,i//10*74+3),im)
    s.save("shots/tex_v2.png")
