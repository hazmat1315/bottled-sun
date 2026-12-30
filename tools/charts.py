"""process charts shown inside the quest book"""
from PIL import Image,ImageDraw,ImageFont
import os
O="overrides/kubejs/assets/bottledsun/textures/gui/lines/"; os.makedirs(O,exist_ok=True)
fb=ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",19); fs=ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",15); ft=ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",26)
K={"i":((52,60,74),(150,170,200)),"m":((78,58,34),(232,176,90)),"f":((28,62,80),(100,190,230)),"o":((40,74,48),(130,220,150)),"w":((80,40,40),(240,130,110))}
def chart(name,title,nodes,edges,note=""):
    """nodes: id -> (col,row,kind,label,sub)"""
    cw,rh=212,92; W=(max(n[0] for n in nodes.values())+1)*cw+20; H=int((max(n[1] for n in nodes.values())+1)*rh)+96
    im=Image.new("RGB",(W,H),(26,28,34)); d=ImageDraw.Draw(im); d.text((18,12),title,font=ft,fill=(255,206,110))
    bx={}
    for k,(c,r,kd,l,s) in nodes.items(): x=14+c*cw; y=54+r*rh; bx[k]=(x,y,x+176,y+66)
    for e in edges:
        a,b=e[0],e[1]; A,B=bx[a],bx[b]; col=(170,176,190)
        if A[0]==B[0]: p=[((A[0]+A[2])/2,A[3] if B[1]>A[1] else A[1]),((B[0]+B[2])/2,B[1] if B[1]>A[1] else B[3])]
        elif B[0]>A[0]: m=(A[2]+B[0])/2; p=[(A[2],(A[1]+A[3])/2),(m,(A[1]+A[3])/2),(m,(B[1]+B[3])/2),(B[0],(B[1]+B[3])/2)]
        elif A[1]==B[1]: p=[(A[0],(A[1]+A[3])/2),(B[2],(B[1]+B[3])/2)]
        else: y=max(A[3],B[3])+10; p=[((A[0]+A[2])/2,A[3]),((A[0]+A[2])/2,y),((B[0]+B[2])/2,y),((B[0]+B[2])/2,B[3])]; col=(120,200,150)
        d.line(p,fill=col,width=3); (x1,y1),(x2,y2)=p[-2],p[-1]; s=8
        if abs(x2-x1)>abs(y2-y1): g=1 if x2>x1 else -1; d.polygon([(x2,y2),(x2-g*s*1.4,y2-s),(x2-g*s*1.4,y2+s)],fill=col)
        else: g=1 if y2>y1 else -1; d.polygon([(x2,y2),(x2-s,y2-g*s*1.4),(x2+s,y2-g*s*1.4)],fill=col)
    for k,(c,r,kd,l,s) in nodes.items():
        f,o=K[kd]; b=bx[k]; d.rounded_rectangle(b,10,fill=f,outline=o,width=3); cx=(b[0]+b[2])/2
        F=fb
        while d.textlength(l,font=F)>166: F=ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",F.size-1)
        G=fs
        while s and d.textlength(s,font=G)>168: G=ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",G.size-1)
        d.text((cx,b[1]+(22 if s else 33)),l,font=F,fill="white",anchor="mm")
        if s: d.text((cx,b[1]+47),s,font=G,fill=o,anchor="mm")
    x=18
    for kd,t in(("i","item"),("m","machine"),("f","fluid"),("o","result"),("w","waste")):
        if any(n[2]==kd for n in nodes.values()): d.rectangle((x,H-28,x+14,H-14),fill=K[kd][0],outline=K[kd][1],width=2); d.text((x+20,H-30),t,font=fs,fill=(190,196,208)); x+=32+d.textlength(t,font=fs)+12
    if note: d.text((x+10,H-30),note,font=fs,fill=(150,156,168))
    im.save(O+name+".png"); return im.size
S={}
def C(n,*a,**k): S[n]=chart(n,*a,**k)
C("core","How Cores 2 to 8 are made",{"b":(0,0,"i","Base part","on a belt"),"d1":(1,0,"m","Deployer 1","adds part 1"),"d2":(2,0,"m","Deployer 2","adds part 2"),"d3":(3,0,"m","Deployer 3","adds part 3"),"d4":(4,0,"m","Deployer 4","adds a Works Seal"),"s":(3,1,"i","Works Seal","from the Intake"),"p":(5,0,"m","Press","bonk"),"f":(5,1,"m","Brass funnel","filter: finished Core"),"o":(4,1,"o","Core","to your network")},[("b","d1"),("d1","d2"),("d2","d3"),("d3","d4"),("s","d4"),("d4","p"),("p","f"),("f","o")],note="JEI shows the parts for each Core")
C("ore","Ore line with by-products",{"r":(0,0,"i","Raw ore","drill or pick"),"c":(1,0,"m","Crushing wheels","1.75 crushed"),"s":(2,0,"m","Smelt","1 ingot each"),"l":(2,1,"m","Acid mixer","heated, 50 mB"),"a":(1,1,"f","Sulfuric acid","see Acid chart"),"o1":(3,0,"o","1.75 ingots","simple"),"o2":(3,1,"o","About 3 ingots","plus trace metal")},[("r","c"),("c","s"),("s","o1"),("c","l"),("a","l"),("l","o2")])
C("steel","Steel, two ways",{"co":(0,0,"i","Coal",""),"ov":(1,0,"m","Coke ovens","4 side by side"),"ck":(2,0,"i","Coal coke",""),"cu":(3,0,"m","Crucible","superheated basin"),"o":(5,0,"o","Steel ingot",""),"fe":(1,1,"i","Raw or crushed iron",""),"ls":(1,2,"i","Limesand","crushed limestone"),"bf":(3,1,"m","Blast furnace","coke, iron, limesand"),"ms":(4,1,"f","Molten steel",""),"cb":(5,1,"m","Casting basin",""),"st":(3,2,"m","Blast stove","hot air"),"sl":(4,2,"w","Slag","crush it")},[("co","ov"),("ov","ck"),("ck","cu"),("cu","o"),("ck","bf"),("fe","bf"),("ls","bf"),("st","bf"),("bf","ms"),("ms","cb"),("cb","o"),("bf","sl")],note="crucible: cast iron, coke, limesand. ovens also make creosote")
C("oil","Oil to plastic and fuel",{"p":(0,1,"m","Pumpjack","either mod"),"c":(1,1,"f","Crude oil",""),"t":(2,1,"m","Distillation tower","6 outputs, 12 tall"),"h":(3,2,"f","Heavy oil","rubber, or redo"),"d":(3,1,"f","Diesel, gasoline","engines"),"n":(3,0,"f","Naphtha","the plastic one"),"v":(4,0,"m","Chemical vat","mixer and heat 2"),"e":(5,0,"f","Molten plastic","via ethylene"),"o":(5,1,"o","Plastic sheet","casting basin")},[("p","c"),("c","t"),("t","h"),("t","d"),("t","n"),("n","v"),("v","e"),("e","o")])
C("acid","Sulfuric acid",{"s":(0,0,"i","Sulfur chunk","vein or cave"),"c":(1,0,"m","Crush","1 to 2 dust"),"n":(0,1,"i","Nitrate dust","crush dirt"),"w":(1,1,"f","Water","1 bucket"),"v":(2,0,"m","Chemical vat","with mixer"),"a":(3,0,"f","Sulfuric acid",""),"e":(4,0,"o","Circuit etching",""),"l":(4,1,"o","Ore leaching",""),"r":(3,1,"o","Reprocessing","")},[("s","c"),("c","v"),("n","w"),("w","v"),("v","a"),("a","e"),("a","l"),("a","r")],note="one batch: 3 sulfur dust, 1 nitrate, 1 bucket of water. makes half a bucket")
C("circuit","Circuit boards",{"p":(0,0,"i","Plastic sheet",""),"g":(1,0,"i","Blank board","green dye"),"au":(1,1,"i","Gold sheet",""),"co":(2,0,"m","Deployer","coat it"),"et":(3,0,"m","Vat, no mixer","acid bath"),"b":(4,0,"i","Etched board",""),"as":(5,0,"m","Assembly line",""),"o":(5,1,"o","Circuit board",""),"si":(3,3,"i","Silicon","quartz, blast furnace"),"tr":(4,3,"i","Transistors",""),"cp":(4,1,"i","Capacitors",""),"rs":(4,2,"i","Resistors","winding machine")},[("p","g"),("g","co"),("au","co"),("co","et"),("et","b"),("b","as"),("si","tr"),("tr","as"),("cp","as"),("rs","as"),("as","o")])
C("uranium","Uranium to fuel rod",{"o":(0,0,"i","Raw uranium",""),"c":(1,0,"m","Crush",""),"m":(2,0,"m","Mix with water",""),"h":(3,0,"m","Heated mixer",""),"y":(4,0,"i","Yellowcake",""),"f":(1,1,"i","Raw fluorite",""),"fc":(2,1,"m","Crush, then wash","fan over water"),"fl":(3,1,"i","Fluoride",""),"ce":(4,1,"m","Centrifuge","32 to 256 RPM"),"w":(5,1,"w","Nuclear waste","keep it!"),"ca":(4,2,"m","3 more passes","3.54% U-235"),"p":(3,2,"m","Crush, press","fuel pellet"),"r":(2,2,"o","Fuel rod","with zirconium")},[("o","c"),("c","m"),("m","h"),("h","y"),("f","fc"),("fc","fl"),("fl","ce"),("y","ce"),("ce","w"),("ce","ca"),("ca","p"),("p","r")],note="each pass uses two and returns one")
C("reactor","Three loops, never joined",{"v":(0,0,"m","Reactor vessel","fuel, control rods"),"hp":(1,0,"f","1. Primary","heat pipes, pressure"),"sg":(2,0,"m","Steam generator","reinforced tank"),"st":(3,0,"f","Steam","needs no pump"),"tb":(4,0,"m","Turbine","high then low"),"gn":(5,0,"o","Generator","SU or FE"),"cn":(4,1,"m","Condenser","steam to water"),"fw":(3,1,"f","2. Feedwater","pumped back"),"cw":(4,2,"f","3. Cooling","round trip to the tower"),"ct":(3,2,"m","Cooling tower","or a lake")},[("v","hp"),("hp","sg"),("sg","st"),("st","tb"),("tb","gn"),("tb","cn"),("cn","fw"),("fw","sg"),("ct","cw"),("cw","cn")],note="condenser water goes back as feedwater. leave by red, return by blue on another side")
C("polonium","Waste to polonium",{"w":(0,0,"w","Nuclear waste","from centrifuges"),"x":(1,0,"m","Chemical oxidizer",""),"n":(2,0,"f","Nuclear waste gas","2,000 mB each"),"s":(3,0,"m","Solar neutron act.","open sky"),"p":(4,0,"f","Polonium gas",""),"r":(5,0,"m","Reaction chamber","fluorite, water"),"o":(6,0,"o","Polonium pellet","45 for the finale"),"b":(6,1,"w","Spent waste","pipe to a barrel"),"q":(0,1,"m","Reprocessing","acid mixer"),"y":(1,1,"o","Yellowcake","35% chance")},[("w","x"),("x","n"),("n","s"),("s","p"),("p","r"),("r","o"),("r","b"),("w","q"),("q","y")])
C("fusion","Fusion fuel, three routes to tritium",{"p":(0,0,"m","Electric pump","filter upgrade"),"h":(1,0,"f","Heavy water",""),"e":(2,0,"m","Separator",""),"d":(3,0,"f","Deuterium",""),"r":(5,0,"o","Fusion reactor","pipe D and T apart"),"li":(0,1,"i","Lithium ingot","drilled"),"ox":(1,1,"m","Oxidizer",""),"lg":(2,1,"f","Lithium gas",""),"sn":(3,1,"m","Solar neutron act.",""),"t":(4,1,"f","Tritium",""),"br":(1,2,"f","Brine","evaporation tower"),"he":(3,2,"i","Helium-3","oxidise it first")},[("p","h"),("h","e"),("e","d"),("d","r"),("li","ox"),("ox","lg"),("br","lg"),("lg","sn"),("sn","t"),("he","t"),("t","r")],note="helium-3 goes through the oxidizer")
C("loop","How the whole factory fits together",{"p":(0,0,"m","Production lines","belts, pipes, AE2"),"b":(1,0,"i","3x3 of barrels","one part each"),"i":(2,0,"m","Works Intake","on the middle barrel"),"s":(3,0,"o","Works Seals","2 (4 on Easy), then 1 per 5"),"c":(4,0,"o","Next Core","needs one seal"),"m":(5,0,"m","New machines","next chapter"),"o":(1,1,"i","Overflow","full line"),"sb":(2,1,"m","Surplus Bin",""),"t":(3,1,"o","Works Tokens","patents, shop"),"w":(0,2,"w","Smog","from burning things"),"r":(1,2,"w","Night shift","attacks"),"sc":(2,2,"m","Scrubbers and guns","")},[("p","b"),("b","i"),("i","s"),("s","c"),("c","m"),("p","o"),("o","sb"),("sb","t"),("w","r"),("r","sc")],note="if a line stops, look at the part named on your screen")
import json; json.dump(S,open("charts.json","w")); print(S)
