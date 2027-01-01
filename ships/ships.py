"""Starter aircraft as Create schematics. python3 ships.py cmds <ship> x y z | python3 ships.py nbt
Forward is +z (south). Blocks are {(x,y,z): "id[state]"}."""
import sys,os,re
def box(B,a,b,i,hollow=False):
    for x in range(a[0],b[0]+1):
        for y in range(a[1],b[1]+1):
            for z in range(a[2],b[2]+1):
                edge=x in(a[0],b[0]) or y==b[1] or z in(a[2],b[2])
                if not hollow or edge: B[x,y,z]=i
def envelope(B,w,l,y0,y1,stripe):
    for x in range(-w,w+1):
        for y in range(y0,y1+1):
            for z in range(-l,l+1):
                # cut the corners off so it looks like a balloon and not a shoebox
                cx,cy,cz=abs(x)==w,y==y1,abs(z)==l
                if cx+cy+cz>=2 and (cy or (cx and cz)): continue
                side=cx or cy or cz or (abs(x)==w-1 and y==y1-1) or (abs(z)==l-1 and y==y1-1) or (abs(x)==w-1 and abs(z)==l-1)
                if side: B[x,y,z]=f"aeronautics:{'white' if (z//2)%2 else stripe}_envelope"
def rail(B,w,l,y,skip=()):
    for x in range(-w,w+1):
        for z in range(-l,l+1):
            if (abs(x)==w or abs(z)==l) and (x,z) not in skip: B[x,y,z]="minecraft:spruce_fence"
def finish(B):
    """join the fences up"""
    for (x,y,z),i in list(B.items()):
        if i.startswith("minecraft:spruce_fence"):
            s={d:str((x+dx,y,z+dz) in B and B[x+dx,y,z+dz].split("[")[0] in("minecraft:spruce_fence","minecraft:spruce_planks")).lower() for d,dx,dz in(("east",1,0),("north",0,-1),("south",0,1),("west",-1,0))}
            B[x,y,z]="minecraft:spruce_fence["+",".join(f"{k}={v}" for k,v in s.items())+"]"
    return B
def balloon():
    B={}; box(B,(-2,0,-2),(2,0,2),"minecraft:spruce_planks"); rail(B,2,2,1,skip={(0,2)})
    for x in(-2,2):
        for z in(-2,2): box(B,(x,1,z),(x,4,z),"minecraft:spruce_fence")
    envelope(B,3,3,5,9,"red")
    B[0,1,0]="aeronautics:adjustable_burner{ScrollValue:110}"; B[1,1,0]="create:analog_lever[face=floor,facing=north]"
    B[-1,1,0]="simulated:physics_assembler[face=floor,facing=north]"
    return finish(B)
def airship():
    B={}
    # a hull under the deck. The stone is ballast: the propellers push below the balloon, and without weight down here the nose tips up
    box(B,(-1,-1,-4),(1,-1,5),"minecraft:stone"); box(B,(0,-2,-3),(0,-2,4),"minecraft:stone")
    box(B,(-2,0,-5),(2,0,5),"minecraft:spruce_planks")
    rail(B,2,5,1,skip={(2,-3),(2,-4),(2,-5),(-2,-3),(-2,-4),(-2,-5),(0,5)})
    for x in(-2,2):
        for z in(-2,5): box(B,(x,1,z),(x,5,z),"minecraft:spruce_fence")
    envelope(B,3,7,6,10,"red")
    for x in(-2,2):
        B[x,1,-3]="simulated:red_portable_engine[facing=north]"
        B[x,1,-4]="create:clutch[axis=z,powered=true]"; B[x,2,-4]="minecraft:lever[face=floor,facing=south,powered=true]"
        B[x,1,-5]="aeronautics:propeller_bearing[facing=north]"
        for dx,dy in[(a,b) for a in(-1,0,1) for b in(-1,0,1)]: B[x+dx,1+dy,-6]="create:white_sail[facing=north]"
    B[0,1,1]="aeronautics:adjustable_burner{ScrollValue:360}"; B[0,1,0]="create:analog_lever[face=floor,facing=north]"
    B[1,1,3]="simulated:physics_assembler[face=floor,facing=north]"
    return finish(B)
def car():
    """rear wheel drive. A lever on each front wheel is its brake, so you steer like a tank"""
    B={}; box(B,(-1,0,-3),(1,0,3),"minecraft:spruce_planks")
    for z in(-2,2):
        B[-2,0,z]="offroad:wheel_mount[facing=west]"; B[2,0,z]="offroad:wheel_mount[facing=east]"
    B[-1,0,-2]=B[1,0,-2]="create:shaft[axis=x]"; B[0,0,-2]="create:cogwheel[axis=x]"
    B[2,1,-1]="simulated:red_portable_engine[facing=west]"; B[1,1,-1]="create:clutch[axis=x,powered=true]"; B[0,1,-1]="create:large_cogwheel[axis=x]"   # big cog onto small cog: twice the speed
    B[1,2,-1]="minecraft:lever[face=floor,facing=south,powered=true]"
    B[-2,1,-2]="create:andesite_casing"   # as heavy as the engine, or it pulls to one side
    for x in(-2,2): B[x,1,2]="minecraft:lever[face=floor,facing=south]"
    B[0,1,1]="create:red_seat"; B[-1,1,-3]="simulated:physics_assembler[face=floor,facing=north]"
    return finish(B)
def sub():
    """Copper and Hull Glass weigh the same as the water they push aside, so it hangs where you leave it and the ballast tanks in the keel do the rest.
    The middle engine turns one cog, and that works everything: the ballast pump under it, the sea water pump on the right, the oxygen pump on the left
    and the Electrolyzer behind it. One propeller each side, with its own engine and lever, so stopping one steers it. sub_sums() checks the trim"""
    B={}; H="minecraft:waxed_cut_copper"; G="bottledsun:hull_glass"; D="create_submarine:"
    for x in range(-2,3):
        for y in range(0,5):
            for z in range(-4,5):
                n=(abs(x)==2)+(y in(0,4))+(abs(z)==4)
                if not n or n==3: continue                       # inside, and the eight corners
                if n==2 and abs(x)==2 and y in(0,4): continue    # rounded along its length
                B[x,y,z]=G if z==4 and y>1 or (abs(x)==2 and y in(2,3) and z in(0,1,2,3)) else H
    # the long edges are gone, so close the gap just inside them
    for z in range(-4,5):
        for x in(-2,2):
            for y in(0,4): B[x,y,z]=H if abs(z)<4 else B.get((x,y,z),H)
    pipe=lambda *on:"create:fluid_pipe["+",".join(f"{d}={str(d in on).lower()}" for d in("north","east","south","west","up","down"))+"]"
    # the keel, back to front: two tanks, the pump that fills and empties them, and the vent it does it through
    B[0,0,-3]=B[0,0,-2]=D+"ballast_tank"; B[0,0,-1]=D+"pump_controller[facing=north]"; B[0,0,0]=D+"ballast_vent"
    B[0,1,0]="simulated:red_portable_engine[facing=north]"; B[0,1,-1]="create:cogwheel[axis=z]"; B[0,1,-2]=D+"electrolyzer[facing=north]"
    B[2,1,0]=D+"ballast_vent"; B[1,1,0]=pipe("east","north"); B[1,1,-1]="create:mechanical_pump[facing=north]"; B[1,1,-2]=pipe("south","west")       # sea water in
    B[-1,1,-2]=pipe("east","south"); B[-1,1,-1]="create:mechanical_pump[facing=south]"; B[-1,1,0]=D+"oxygene_diffuser"                                # oxygen out
    B[-1,1,1]="minecraft:lever[face=floor,facing=south,powered=true]"    # the diffuser wants redstone
    for x in(-1,1):
        B[x,2,-1]="simulated:red_portable_engine[facing=north]"; B[x,2,-2]="create:clutch[axis=z,powered=true]"; B[x,3,-2]="minecraft:lever[face=floor,facing=south,powered=true]"
        B[x,2,-3]=B[x,2,-4]="create:shaft[axis=z]"; B[x,2,-5]=D+"submarine_propeller[facing=north]"
    B[0,1,3]=D+"command_sub[facing=north]"; B[-1,1,3]="simulated:physics_assembler[face=floor,facing=east]"; B[0,1,-3]="minecraft:barrel[facing=up]"
    B[1,4,2]="minecraft:waxed_copper_trapdoor[facing=east,half=bottom,open=false]"
    for y in(1,2,3): B[1,y,2]="minecraft:ladder[facing=west]"
    return finish(B)
def sub_sums():
    """Weight, lift and trim of the submarine, with the numbers Sable uses: a block weighs 1 and takes up 1 unless a sable: tag says otherwise"""
    import json; root=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    f=[p for p in(root+"/server/kubejs/dump_tags.json",) if os.path.exists(p)]
    if not f: return print("needs server/kubejs/dump_tags.json")
    T=json.load(open(f[0]))["block"]; has=lambda i,t:i in T.get("sable:"+t,())
    M=V=0; cm=[0,0,0]; cv=[0,0,0]
    for p,i in sub().items():
        i=re.split(r"[\[{]",i)[0]
        m=4 if has(i,"super_heavy") else 2 if has(i,"heavy") else .25 if has(i,"super_light") else .5 if has(i,"light") else 1
        v=.25 if has(i,"quarter_volume") else .5 if has(i,"half_volume") else 1
        M+=m; V+=v; cm=[a+b*m for a,b in zip(cm,p)]; cv=[a+b*v for a,b in zip(cv,p)]
    cm=[a/M for a in cm]; cv=[a/V for a in cv]
    print(f"weight {M:.2f}, water pushed aside {V:.2f}, so {V-M:+.2f} of lift. Centre of weight {[round(a,2) for a in cm]}, of lift {[round(a,2) for a in cv]}")

def wing(B,y,z0,z1,w,i,skip=()):
    for x in range(-w,w+1):
        for z in range(z0,z1+1):
            if (x,y,z) not in B and (x,z) not in skip: B[x,y,z]=i
def cargo(free=False,only=None):
    """A biplane with two propellers and a vault in the belly. The faster it goes the higher it flies. The gyroscope keeps it level"""
    B={}; P="minecraft:spruce_planks"; T="minecraft:spruce_trapdoor[facing=north,half=bottom,open=false]"; W="create:white_sail[facing=up]"; on=str(not free).lower()
    box(B,(-1,0,-6),(1,0,6),P)                                                                          # floor
    for z in(-6,7): 
        for x in(-1,0,1): B[x,1,z]="minecraft:glass" if z==7 else P
    for x in(-1,0,1): B[x,0,7]=P
    for z in range(-5,7):
        for x in(-2,2): B[x,1,z]="minecraft:spruce_fence"; B[x,2,z]="minecraft:spruce_fence" if z%3==0 else None
        for x in(-2,2): B[x,0,z]=P
    B={k:v for k,v in B.items() if v}
    k=1; wing(B,3,-3+k,2+k,10,W); wing(B,6,-3+k,2+k,10,W)                                                             # two wings, and the lower one is the roof
    for x in(-9,-3,3,9):
        for z in(-3+k,2+k):
            for y in(4,5): B[x,y,z]="minecraft:spruce_fence"
    for x in(-1,0,1):
        for z in range(-6,7): B.setdefault((x,3,z),W)
    for x in range(-4,5):
        for z in(-10,-9): B[x,3,z]="simulated:white_symmetric_sail[axis=y]"                              # tailplane. No lift, or it would tip the nose down
    for z in(-7,-8): B[0,3,z]=P
    for y in(4,5,6):
        for z in(-10,-9): B[0,y,z]="simulated:white_symmetric_sail[axis=x]"                              # fin
    for s,n in((-1,"white"),(1,"red")):
        if only not in (None,9): on=str(s!=only).lower()
        x=7*s; i=6*s                                                                                     # an engine set into each lower wing, geared up 2:1. Below the weight, so it lifts the nose
        B[x,3,-1+k]="simulated:red_portable_engine[facing=south]"; B[x,3,k]="create:large_cogwheel[axis=z]"; B[i,2,k]="create:cogwheel[axis=z]"
        B[i,2,1+k]=f"create:clutch[axis=z,powered={on}]"; B[i,2,2+k]="create:shaft[axis=z]"; B[i,2,3+k]="aeronautics:propeller_bearing[facing=south]"   # a gap, or the propeller takes the wing with it
        for dx in range(-2,3):
            for dy in range(-2,3):
                if abs(dx)+abs(dy)<3: B[i+dx,2+dy,4+k]="create:white_sail[facing=south]"
        F="{FrequencyFirst:{id:\"minecraft:%s_wool\",count:1},FrequencyLast:{id:\"minecraft:%s_wool\",count:1}"%(n,n)
        B[i,1,1+k]=f"create:redstone_link[facing=down,receiver=true,powered={on}]"+F+"}"
        B[s,1,5]=f"minecraft:lever[face=floor,facing=south,powered={on}]"; B[s,1,6]=f"create:redstone_link[facing=up,receiver=false,powered={on}]"+F+"}"
    for x in(-1,1):
        for z in(-1,0,1): B[x,1,z]="create:item_vault[axis=z]"
    B[0,1,4]="create:red_seat"; B[0,2,-2]="simulated:physics_assembler[face=ceiling,facing=north]"
    for x,d in((-2,"west"),(2,"east")):
        for z in(-5,5): B[x,0,z]=f"offroad:wheel_mount[facing={d}]"
    B[0,1,-4]="simulated:red_portable_engine[facing=south]"; B[0,1,-3]="create:large_cogwheel[axis=z]"; B[1,2,-3]="create:cogwheel[axis=z]"; B[1,2,-4]="create:gearbox[axis=x]"
    B[1,1,-4]="aeroworks:gyroscope[facing=up]"
    return finish(B)

def jet(free=False,only=None,w=3,lift=True,main=True,lz=-1):
    """A jump jet. Two rockets at the back push it along, two underneath lift it off the ground, and a nozzle on each side of the nose turns it"""
    B={}; H="minecraft:birch_planks"; G="minecraft:light_gray_stained_glass"; W="create:white_sail[facing=up]"; on=str(free).lower()
    box(B,(-1,0,-6),(1,0,5),H); B[0,0,6]=B[0,0,7]=H; B[0,1,6]=H
    for z in range(-5,6):
        for x in(-1,1): B[x,1,z]=H
    for z in(-5,-4,-3,-2): B[0,2,z]=H
    for x in(-1,0,1): B[x,2,5]=G if x==0 else H
    for x in(-1,1): B[x,2,4]=G
    for z,r in zip(range(-6+w,3+w),(6,6,5,4,4,3,2,2,2)):
        for x in range(2,r+1): B[x,1,z]=B[-x,1,z]=W
    for s in(-1,1):
        for y in(2,3,4):
            for z in(-6+w,-5+w)if y<4 else(-6+w,): B[4*s,y,z]="simulated:white_symmetric_sail[axis=x]"
        B[s,1,-7]="createpropulsion:solid_fuel_thruster[facing=south]{HatchOpen:1b}"; B[s,1,-6]="minecraft:barrel[facing=up]"
    def link(x,y,z,rec,f,pw,face="up"): B[x,y,z]=f"create:redstone_link[facing={face},receiver={str(rec).lower()},powered={pw}]"+"{FrequencyFirst:{id:\"minecraft:%s_wool\",count:1},FrequencyLast:{id:\"minecraft:%s_wool\",count:1}}"%(f,f)
    up=str(free and lift).lower(); on=str(free and main).lower()
    for s in(-1,1):
        z=lz if s<0 else 0                                       # one a block ahead of the other, so together they push right under the weight
        B[s,0,z]="createpropulsion:solid_fuel_thruster[facing=up]{HatchOpen:1b}"; B[s,1,z]="minecraft:barrel[facing=up]"; link(s,2,z,True,"yellow",up)
    B[-1,2,1]=f"minecraft:lever[face=floor,facing=south,powered={up}]"; link(-1,2,2,False,"yellow",up)
    B[0,1,3]="create:red_seat"; B[0,1,4]=f"minecraft:lever[face=floor,facing=south,powered={on}]"; link(0,1,5,False,"black",on)
    for s,n,d in((-1,"white","west"),(1,"red","east")):
        t=str(only==s).lower()
        link(s,2,-7,True,"black",on)
        B[s,2,4]=f"minecraft:lever[face=floor,facing=south,powered={t}]"; link(s,2,3,False,n,t)
        B[s,0,6]=f"createpropulsion:single_rcs_thruster[facing={d}]"; link(s,1,6,True,n,t)
    B[0,1,-3]="simulated:red_portable_engine[facing=south]"; B[0,1,-2]="create:gearbox[axis=x]"; B[0,2,-2]="aeroworks:gyroscope[facing=down]"
    B[0,1,0]="simulated:physics_assembler[face=floor,facing=north]"
    for x,d in((-2,"west"),(2,"east")):
        for z in(-5,3): B[x,0,z]=f"offroad:wheel_mount[facing={d}]"
    return finish(B)
SHIPS={"balloon":balloon,"airship":airship,"car":car,"sub":sub,"cargo_plane":cargo,"jet":jet}
def nbt(B,path):
    """Create schematic (a vanilla structure file) with one sheet of Honey Glue round the whole ship, so the Physics Assembler takes all of it"""
    import nbtlib; from nbtlib import tag as T
    lo=[min(p[i] for p in B) for i in range(3)]; size=[max(p[i] for p in B)-lo[i]+1 for i in range(3)]
    pal=[]; blocks=[]
    for p,i in sorted(B.items(),key=lambda t:(t[0][1],t[0][2],t[0][0])):
        m=re.fullmatch(r"([a-z_:]+)(?:\[(.*?)\])?(\{.*\})?",i); k=(m[1],m[2] or "")
        if k not in pal: pal.append(k)
        b={"pos":T.List[T.Int]([T.Int(p[j]-lo[j]) for j in range(3)]),"state":T.Int(pal.index(k))}
        if m[3]: b["nbt"]=nbtlib.parse_nbt(m[3]); b["nbt"]["id"]=T.String(m[1])
        blocks.append(T.Compound(b))
    def st(k):
        c={"Name":T.String(k[0])}
        if k[1]: c["Properties"]=T.Compound({a:T.String(v) for a,v in (x.split("=") for x in k[1].split(","))})
        return T.Compound(c)
    D=lambda v:T.List[T.Double]([T.Double(x) for x in v]); mid=[size[0]/2,0,size[2]/2]
    glue=T.Compound({"pos":D(mid),"blockPos":T.List[T.Int]([T.Int(int(x)) for x in mid]),"nbt":T.Compound({"id":T.String("simulated:honey_glue"),"Pos":D(mid),"From":D([-mid[0],0,-mid[2]]),"To":D([size[0]-mid[0],size[1],size[2]-mid[2]])})})
    f=nbtlib.File({"DataVersion":T.Int(3955),"size":T.List[T.Int]([T.Int(x) for x in size]),"palette":T.List[T.Compound]([st(k) for k in pal]),"blocks":T.List[T.Compound](blocks),"entities":T.List[T.Compound]([glue])},gzipped=True)
    os.makedirs(os.path.dirname(path),exist_ok=True); f.save(path); return size,len(blocks)
def bill(B):
    from collections import Counter
    return Counter(re.split(r"[\[{]",i)[0] for i in B.values())
if __name__=="__main__":
    if sys.argv[1]=="nbt":
        root=os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))),"overrides","schematics")
        for n,f in SHIPS.items(): print(n,nbt(f(),f"{root}/starter_{n}.nbt"),dict(bill(f())))
    if sys.argv[1]=="sums": sub_sums()
    if sys.argv[1]=="cmds":
        B=SHIPS[sys.argv[2]](); X,Y,Z=map(int,sys.argv[3:6])
        for (x,y,z),i in sorted(B.items(),key=lambda t:(t[0][1],t[0][0],t[0][2])): print(f"setblock {x+X} {y+Y} {z+Z} {i}")
