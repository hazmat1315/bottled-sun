"""16x16 textures and block models for items4.js (space life). Same hand as assets.py. Re-runnable"""
import json,os,random
from PIL import Image
O="overrides/kubejs/assets/bottledsun/"; I=O+"textures/item/"; B=O+"textures/block/"; M=O+"models/block/"
for d in(I,B,M): os.makedirs(d,exist_ok=True)
random.seed(7)
def cl(c): return tuple(max(0,min(255,int(v))) for v in c)
def noise(c,a=5): k=random.randint(-a,a); return cl([v+k for v in c])+(255,)
def plate(base,a=5,edge=True):
    im=Image.new("RGBA",(16,16)); p=im.load()
    for y in range(16):
        for x in range(16):
            c=base
            if edge and (x==0 or y==0): c=[v*1.22 for v in base]
            if edge and (x==15 or y==15): c=[v*.68 for v in base]
            p[x,y]=noise(c,a)
    return im
def draw(name,rows,pal,d=I):
    im=Image.new("RGBA",(16,16)); p=im.load()
    for y,r in enumerate(rows):
        for x,ch in enumerate(r):
            if ch in pal: p[x,y]=pal[ch] if len(pal[ch])==4 else pal[ch]+(255,)
    im.save(d+name+".png")
def js(n,o): json.dump(o,open(M+n+".json","w"),indent=1)
ST,DK,OR,YE,CY=(92,98,106),(46,49,56),(226,112,44),(255,190,70),(120,225,240)
# ---- meteorite: dark crust, glowing cracks, bits of metal
im=Image.new("RGBA",(16,16)); p=im.load()
for y in range(16):
    for x in range(16): p[x,y]=noise((58,48,50) if (x*7+y*3)%11 else (74,62,62),7)
for path in([(1,3),(2,4),(3,4),(4,5),(5,5),(6,6),(7,6),(8,7),(9,7),(10,6),(11,5),(12,5),(13,4),(14,4)],[(8,7),(8,8),(7,9),(7,10),(6,11),(6,12),(5,13),(5,14)],[(9,8),(10,9),(11,10),(12,10),(13,11),(14,12)],[(3,8),(2,9),(2,10),(1,11)]):
    for i,(x,y) in enumerate(path):
        p[x,y]=noise((255,196,92) if i%3 else (255,232,160),6); 
        if y+1<16 and random.random()<.6: p[x,y+1]=noise((190,74,30),8)
for x,y,c in((11,2,(196,204,214)),(12,2,(150,158,170)),(3,13,(236,196,90)),(4,14,(180,140,50)),(13,8,(196,204,214)),(1,6,(130,190,205)),(9,12,(196,204,214)),(10,13,(140,148,160))): p[x,y]=c+(255,)
im.save(B+"meteor_ore.png")
# ---- survival pod: porthole with a face in it, hazard feet, handle on top
im=plate((214,218,224),4); p=im.load()
for y in range(16):
    for x in range(16):
        d=((x-7.5)**2+(y-6.5)**2)**.5
        if d<5.6: p[x,y]=noise((96,102,112),4)
        if d<4.6: p[x,y]=noise((60,130,150) if y>6 else (110,200,215),5)
for x,y in((6,5),(9,5)): p[x,y]=(24,40,48,255)                       # somebody is looking out
for x in range(6,10): p[x,8]=(24,40,48,255)
p[5,3]=p[6,3]=p[5,4]=(225,250,252,255)
for x in range(1,15):
    for y in(13,14): p[x,y]=noise((226,178,44) if (x+y)//2%2 else (44,44,48),6)
for x,y in((1,1),(14,1)): p[x,y]=(120,235,140,255)
im.save(B+"survival_pod_side.png")
im=plate((214,218,224),4); p=im.load()
for y in range(4,12):
    for x in range(4,12): p[x,y]=noise((150,156,166),4)
for x in range(5,11): p[x,7]=p[x,8]=noise(OR,6)
for x,y in((5,6),(5,9),(10,6),(10,9)): p[x,y]=(70,74,82,255)
im.save(B+"survival_pod_top.png")
js("survival_pod_base",{"parent":"minecraft:block/cube_bottom_top","textures":{"side":"bottledsun:block/survival_pod_side","top":"bottledsun:block/survival_pod_top","bottom":"bottledsun:block/works_plating","particle":"bottledsun:block/survival_pod_side"}})
# ---- shared atlas for the beacon and the mast: 4 swatches of 8x8. top left steel, top right orange, bottom left glow, bottom right dark
def atlas(name,glow):
    im=Image.new("RGBA",(16,16)); p=im.load()
    for y in range(16):
        for x in range(16):
            q=(x//8,y//8); c={(0,0):(150,156,166),(1,0):OR,(0,1):glow,(1,1):DK}[q]; u,v=x%8,y%8
            k=1.2 if u==0 or v==0 else .75 if u==7 or v==7 else 1
            if q==(0,1): k=1.25 if 2<=u<=5 and 2<=v<=5 else .9
            if q==(1,1) and (u+v)%4==0: k=1.5
            p[x,y]=noise([a*k for a in c],4)
    im.save(B+name+".png")
atlas("survey_beacon",(110,240,200)); atlas("relay_mast",(255,196,84))
STL,ORA,GLO,DRK=[0,0,8,8],[8,0,16,8],[0,8,8,16],[8,8,16,16]
def el(a,b,uv,rot=None,shade=True):
    e={"from":a,"to":b,"faces":{f:{"uv":uv,"texture":"#t"} for f in("north","south","east","west","up","down")}}
    if rot: e["rotation"]={"origin":rot[0],"axis":rot[1],"angle":rot[2]}
    if not shade: e["shade"]=False
    return e
DSP={"gui":{"rotation":[30,225,0],"scale":[.72]*3},"ground":{"translation":[0,3,0],"scale":[.3]*3},"fixed":{"scale":[.55]*3},"thirdperson_righthand":{"rotation":[75,45,0],"translation":[0,2.5,0],"scale":[.4]*3},"firstperson_righthand":{"rotation":[0,45,0],"scale":[.45]*3},"firstperson_lefthand":{"rotation":[0,225,0],"scale":[.45]*3}}
js("survey_beacon_base",{"ambientocclusion":False,"textures":{"t":"bottledsun:block/survey_beacon","particle":"bottledsun:block/survey_beacon"},"display":DSP,"elements":[
 el([3.5,0,3.5],[5,7,5],STL,([4.25,7,4.25],"x",22.5)),el([11,0,3.5],[12.5,7,5],STL,([11.75,7,4.25],"x",22.5)),el([7.25,0,11],[8.75,7,12.5],STL,([8,7,11.75],"x",-22.5)),
 el([5,6,5],[11,8,11],ORA),el([7,8,7],[9,10,9],DRK),el([6,10,6],[10,14,10],GLO,None,False),el([5.5,14,5.5],[10.5,15,10.5],STL)]})
js("relay_mast_base",{"ambientocclusion":False,"textures":{"t":"bottledsun:block/relay_mast","particle":"bottledsun:block/relay_mast"},"display":DSP,"elements":[
 el([2,0,2],[14,2,14],DRK),el([4,2,4],[12,3,12],ORA),el([7,3,7],[9,12,9],STL),el([5,4,5],[6,9,6],STL),el([10,4,10],[11,9,11],STL),el([5,5,9.5],[8,8,11.5],DRK),
 el([3,9,6.5],[13,10,7.5],STL,([8,9.5,7],"z",22.5)),el([4.5,8,3],[11.5,15,4],STL,([8,11,5],"x",-22.5)),el([5.5,9,2.4],[10.5,14,3.2],ORA,([8,11,5],"x",-22.5)),el([7.4,10.8,.6],[8.6,12,2.6],GLO,([8,11,5],"x",-22.5),False),el([7.25,12,7.25],[8.75,15,8.75],STL),el([6.75,15,6.75],[9.25,16,9.25],GLO,None,False)]})
# ---- items
draw("black_box",["................","................","...kkkkkkkkkk...","..kooooooooook..","..kohhhhhhhook..","..kohwwwwwwook..","..kohwkwkwwook..","..kohwwkwwwook..","..kooooooooook..","..kddddddddddk..","..kdrdyyyyyddk..","..kddddddddddk..","..kooooooooook..","...kkkkkkkkkk...","....kk....kk....","................"],
 {"k":(52,26,14),"o":(226,104,34),"h":(255,150,70),"w":(240,236,220),"d":(150,62,22),"r":(255,70,60),"y":(250,214,110)})
FL=["................","......kkkk......","......kcck......","......kcck......",".....kkkkkk.....",".....kgwggk.....","....kgwffggk....","....kgwffggk....","...kgwffffggk...","...kgwffffggk...","...kgwffffggk...","...kggffffggk...","....kggffggk....",".....kggggk.....","......kkkk......","................"]
G={"k":(40,44,56),"c":(150,104,60),"g":(98,112,138),"w":(196,212,230)}
draw("flare_flask",FL,{**G,"f":(66,76,98)}); 
im=Image.new("RGBA",(16,16)); draw("flare_flask_full",FL,{**G,"g":(196,120,60),"w":(255,240,200),"f":(255,200,80)})
im=Image.open(I+"flare_flask_full.png"); p=im.load()
for x,y in((7,8),(8,8),(7,9),(8,9),(7,7),(8,10)): p[x,y]=(255,250,215,255)
for x,y in((6,10),(9,8),(9,11)): p[x,y]=(255,150,50,255)
im.save(I+"flare_flask_full.png")
draw("long_ear",["................","..kkk...........",".kshhk..........",".ksshhkk........",".ksssshhkk......","..ksssssshk..o..","..kksssssshko...","...kssssssk.....","...kksssshokk...","....kkssskook...","......kkkk.dk...",".........kddk...","........kddk....",".......kddddk...","......kddddddk..","......kkkkkkkk.."],
 {"k":(34,38,48),"s":(176,186,200),"h":(226,234,242),"o":(255,150,50),"d":(92,98,110)})
draw("meteor_net",["k..............k",".kw..w..w..w..k.",".wkwwkwwkwwkwk..","..wk.wk.wk.wkw..",".wwwkwwkwwkwww..","..w.wk.wk.wk.w..",".wwkwwkwwkwwkw..","..kw.wrrrw.kw...","..wwkrrhrrkww...","...wrrhhorrw....","...wrrhorrrw....","....rrrrrrr.....",".....rrorr......","......rrr.......","................","................"],
 {"k":(86,64,40),"w":(196,180,140),"r":(74,58,58),"h":(255,196,92),"o":(220,92,36)})
draw("flare_sail",["......kk........","......ksk.......","....oykssk......","...oyyksssk.....","..oyyyksssskk...",".oyyyykssssssk..",".oyyyyksssssssk.","oyyyyyksssssssk.","oyyyyyksssssssk.",".oyyyykssssssk..",".oyyyyksssssk...","..oyyyksssk.....","...oookssk......","......kk........","..dddddddddddd..","...dddddddddd..."],
 {"k":(70,52,34),"o":(214,110,30),"y":(255,206,90),"s":(236,238,240),"d":(96,102,112)})
