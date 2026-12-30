"""asteroid fields in orbit and the derelict Halden Orbital station (all original data)"""
import json,os,random,nbtlib
from nbtlib import tag as t
D="overrides/kubejs/data/"
def w(p,o): os.makedirs(os.path.dirname(D+p),exist_ok=True); json.dump(o,open(D+p,"w"),indent=1)
def st(n): return {"type":"minecraft:simple_state_provider","state":{"Name":n}}
def wt(*e): return {"type":"minecraft:weighted_state_provider","entries":[{"data":{"Name":n},"weight":k} for n,k in e]}
ROCK={"plain":(("northstar:moon_stone",18),("northstar:moon_deep_stone",8),("minecraft:raw_iron_block",1)),
"metal":(("northstar:moon_deep_stone",14),("northstar:moon_titanium_ore",3),("northstar:moon_iron_ore",3),("mekanism:osmium_ore",3)),
"hot":(("northstar:moon_deep_stone",14),("sta:uranium_ore",3),("sta:zirconium_ore",2),("sta:fluorite_ore",2)),
"ice":(("minecraft:packed_ice",12),("minecraft:blue_ice",5),("northstar:methane_ice",3))}
cnt={"plain":(5,"minecraft:uniform"),"metal":(9,0),"hot":(16,0),"ice":(12,0)}
feats=[]
for k,mix in ROCK.items():
    w(f"bottledsun/worldgen/configured_feature/asteroid_{k}.json",{"type":"minecraft:geode","config":{"blocks":{"filling_provider":wt(*mix),"inner_layer_provider":wt(*mix),"alternate_inner_layer_provider":wt(*mix),"middle_layer_provider":wt(*mix),"outer_layer_provider":wt(*mix[:2]),"inner_placements":[{"Name":mix[0][0]}],"cannot_replace":"#minecraft:features_cannot_replace","invalid_blocks":"#bottledsun:none"},"layers":{"filling":1.7,"inner_layer":2.2,"middle_layer":3.2,"outer_layer":4.2},"crack":{"generate_crack_chance":0.0,"base_crack_size":0.0,"crack_point_offset":0},"use_potential_placements_chance":0.0,"use_alternate_layer0_chance":0.1,"placements_require_layer0_alternate":True,"outer_wall_distance":{"type":"minecraft:uniform","min_inclusive":4,"max_inclusive":6},"distribution_points":{"type":"minecraft:uniform","min_inclusive":3,"max_inclusive":4},"point_offset":{"type":"minecraft:uniform","min_inclusive":1,"max_inclusive":2},"min_gen_offset":-16,"max_gen_offset":16,"noise_multiplier":0.05,"invalid_blocks_threshold":100000}})
    w(f"bottledsun/worldgen/placed_feature/asteroid_{k}.json",{"feature":f"bottledsun:asteroid_{k}","placement":[{"type":"minecraft:rarity_filter","chance":cnt[k][0]*3},{"type":"minecraft:in_square"},{"type":"minecraft:height_range","height":{"type":"minecraft:uniform","min_inclusive":{"absolute":30},"max_inclusive":{"absolute":200}}}]})
    feats.append(f"bottledsun:asteroid_{k}")
w("bottledsun/tags/block/none.json",{"values":[]})
w("bottledsun/neoforge/biome_modifier/asteroids.json",{"type":"neoforge:add_features","biomes":"northstar:void","features":feats,"step":"raw_generation"})
# ---- station: a plus of tubes round a hub, broken in places
random.seed(1987); W,H,L=33,9,33; g={}
def put(x,y,z,n,p=None):
    if 0<=x<W and 0<=y<H and 0<=z<L: g[(x,y,z)]=(n,tuple(sorted((p or {}).items())))
P="bottledsun:works_plating"; PN="bottledsun:works_panel"; GL="minecraft:light_blue_stained_glass"; HZ="bottledsun:hazard_plating"; LA="bottledsun:works_lamp"; GR="bottledsun:works_grille"
c=16
def tube(x0,x1,z0,z1,axis):
    for x in range(x0,x1+1):
        for z in range(z0,z1+1):
            for y in range(2,7):
                a=(z-z0,z1-z) if axis=="x" else (x-x0,x1-x); edge=y in(2,6) or 0 in a
                if edge:
                    n=GR if y==2 else GL if y==4 and 0 in a and (x if axis=="x" else z)%4<2 else LA if y==6 and (x+z)%6==0 and 0 not in a else PN if y in(3,5) else P
                    put(x,y,z,n)
                else: put(x,y,z,"minecraft:air")
tube(1,W-2,c-2,c+2,"x"); tube(c-2,c+2,1,L-2,"z")
for x in range(c-5,c+6):
    for z in range(c-5,c+6):
        for y in range(1,8):
            r=max(abs(x-c),abs(z-c)); e=r==5 or y in(1,7)
            if e and not (r==5 and 3<=y<=5 and (abs(x-c)<=1 or abs(z-c)<=1)): put(x,y,z,HZ if y==1 and r>=4 else GL if y==7 and r<=2 else P)
            elif not e or r==5: put(x,y,z,"minecraft:air")
for (dx,dz) in((1,0),(-1,0),(0,1),(0,-1)):            # end caps
    ex,ez=c+dx*15,c+dz*15
    for a in range(-2,3):
        for y in range(2,7): put(ex if dx else c+a,y,ez if dz else c+a,HZ if y!=4 or a else GL)
for (dx,dz) in((1,1),(-1,-1)):                       # solar wings
    for i in range(3,11):
        for j in range(-1,2): put(c+dx*(5+i-2)+ (0),4,c+dz*7+j,"minecraft:daylight_detector" if (i+j)%5 else "minecraft:lightning_rod")
# damage
for k in list(g):
    if g[k][0]!="minecraft:air" and random.random()<.035: g[k]=("minecraft:air",())
for bx,bz in((c-11,c+2),(c+2,c+10)):
    for (x,y,z) in list(g):
        if (x-bx)**2+(y-4)**2+(z-bz)**2<7: g[(x,y,z)]=("minecraft:air",())
B="minecraft:barrel"; chests=[(c-4,2,c-4),(c+4,2,c+4),(c+4,2,c-4),(c,3,3),(3,3,c),(W-4,3,c)]
for q in chests: put(*q,B,{"facing":"up","open":"false"})
put(c-3,2,c+4,"minecraft:lectern",{"facing":"north","has_book":"false","powered":"false"}); put(c,2,c,"minecraft:sea_lantern")
for q in((c-4,2,c+4),(c-4,2,c)): put(*q,"minecraft:iron_block")
pal=[];pi={};blocks=[]
for (x,y,z),v in sorted(g.items(),key=lambda a:(a[0][1],a[0][0],a[0][2])):
    if v not in pi: pi[v]=len(pal); pal.append(v)
    b={"pos":t.List[t.Int]([t.Int(x),t.Int(y),t.Int(z)]),"state":t.Int(pi[v])}
    if v[0]==B: b["nbt"]=t.Compound({"id":t.String("minecraft:barrel"),"LootTable":t.String("bottledsun:chests/orbital_station")})
    blocks.append(t.Compound(b))
f=nbtlib.File({"DataVersion":t.Int(3955),"size":t.List[t.Int]([t.Int(W),t.Int(H),t.Int(L)]),"palette":t.List[t.Compound]([t.Compound({"Name":t.String(n),**({"Properties":t.Compound({a:t.String(b) for a,b in p})} if p else {})}) for n,p in pal]),"blocks":t.List[t.Compound](blocks),"entities":t.List[t.Compound]([])},gzipped=True)
os.makedirs(D+"bottledsun/structure",exist_ok=True); f.save(D+"bottledsun/structure/orbital_station.nbt")
w("bottledsun/worldgen/template_pool/orbital_station.json",{"fallback":"minecraft:empty","elements":[{"weight":1,"element":{"element_type":"minecraft:single_pool_element","location":"bottledsun:orbital_station","projection":"rigid","processors":"minecraft:empty"}}]})
w("bottledsun/worldgen/structure/orbital_station.json",{"type":"minecraft:jigsaw","biomes":"#bottledsun:orbit","step":"surface_structures","spawn_overrides":{},"start_pool":"bottledsun:orbital_station","size":1,"start_height":{"type":"minecraft:uniform","min_inclusive":{"absolute":70},"max_inclusive":{"absolute":120}},"max_distance_from_center":80,"use_expansion_hack":False,"terrain_adaptation":"none"})
w("bottledsun/worldgen/structure_set/orbital_station.json",{"structures":[{"structure":"bottledsun:orbital_station","weight":1}],"placement":{"type":"minecraft:random_spread","spacing":14,"separation":6,"salt":19870426}})
w("bottledsun/tags/worldgen/biome/orbit.json",{"values":["northstar:void"]})
def it(n,a,b,wt=1): return {"type":"minecraft:item","name":n,"weight":wt,"functions":[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":a,"max":b}}]}
w("bottledsun/loot_table/chests/orbital_station.json",{"type":"minecraft:generic","pools":[{"rolls":{"type":"minecraft:uniform","min":4,"max":7},"entries":[it("bottledsun:helium3",2,5,6),it("northstar:titanium_ingot",3,9,8),it("tfmg:circuit_board",1,3,6),it("bottledsun:works_token",3,8,6),it("bottledsun:salvage",4,12,8),it("minecraft:diamond",1,4,3),it("mekanism:ingot_osmium",4,12,5),it("northstar:martian_steel_ingot",1,4,2)]}]})
print("station blocks",len(blocks),"palette",len(pal))
