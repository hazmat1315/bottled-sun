"""The three lost worlds: the Deep, the Underworks, the Crater (all original data).
Re-runnable. Writes only overrides/kubejs/data/bottledsun/ and one biome tag in data/minecraft/, never a file that space.py makes.
  python3 worlds.py            write everything, then check ids
  python3 worlds.py --shots    also draw isometric previews into shots/
To add a resource block to a biome: one line in RES below. A block nobody registers is skipped with a message."""
import json,os,re,sys,math,random,glob
R=""; D=R+"overrides/kubejs/data/bottledsun/"
BS="bottledsun:"; MC="minecraft:"
# ============================================================ RESOURCES PER BIOME
# biome -> (block id, vein size 1..64, veins per chunk (below 1 = one chunk in 1/n), (lowest y, highest y), what it replaces)
# "replaces" is a key of ROCKS below (a vein inside that rock), or one of
#   "seabed" / "ground"        a round patch in the sea floor / in a cave or island floor, size = width of the patch (1 = one block)
#   "on_seabed" / "on_ground"  loose blocks standing on it, size = how many tries
# No bottledsun: prefix needed for our own blocks.
# The farm beds (ooze_bed, bloom_bed) are made, not found: 31_long_lines.js sells them for a lamp or a bloom, and wild ones would tick for ever.
# Smokers come single (a basin) and in crosses of up to five (a boiler).
RES={
 "deep_shelf":   [("manganese_crust",9,5,(150,262),"sea"),("manganese_crust",5,1,(200,275),"seabed")],
 "deep_slope":   [("nodule_ore",4,4,(60,150),"sea"),("manganese_crust",7,1,(60,250),"seabed"),("manganese_crust",12,6,(60,230),"sea")],
 "deep_garden":  [("nodule_ore",4,3,(20,150),"sea"),("vent_crystal",3,2,(10,150),"sea"),("spore_lamp",14,3,(8,200),"on_seabed")],
 "deep_trench":  [("nodule_ore",7,10,(8,110),"sea"),("vent_crystal",4,4,(8,70),"sea"),("smoker_vent",1,.5,(8,100),"seabed"),("smoker_vent",3,.17,(8,100),"seabed")],
 "under_gallery":[("cinder_ore",9,8,(8,110),"under"),("lost_machine",3,.5,(20,140),"under"),("scrap_heap",5,5,(30,140),"ground"),("scrap_heap",9,7,(30,140),"on_ground")],
 "under_slag":   [("cinder_ore",14,18,(8,120),"under"),("slag_crust",7,5,(26,130),"ground"),("slag_crust",20,6,(10,100),"under")],
 "under_storm":  [("cinder_ore",8,5,(8,80),"under"),("fulgurite",8,8,(20,150),"under"),("fulgurite",6,6,(28,140),"on_ground")],
 "crater_bowl":  [("crater_glass",10,6,(10,140),"crater"),("fallout_ash",7,5,(40,150),"ground")],
 "crater_shards":[("crater_glass",20,14,(20,180),"crater")],
 "crater_drift": [("crater_glass",8,5,(20,180),"crater"),("fallout_ash",7,8,(60,180),"ground")],
 "crater_bloom": [("crater_glass",8,5,(20,180),"crater"),("glass_bloom",14,16,(60,180),"on_ground")],
}
ROCKS={"sea":["#minecraft:stone_ore_replaceables","#minecraft:deepslate_ore_replaceables","minecraft:basalt","minecraft:blackstone","minecraft:smooth_basalt"],
 "under":["#minecraft:deepslate_ore_replaceables","minecraft:blackstone","minecraft:smooth_basalt","minecraft:basalt","minecraft:calcite"],
 "crater":["bottledsun:crater_rock","minecraft:smooth_basalt","minecraft:basalt","minecraft:blackstone","minecraft:calcite"]}
# ordinary ores: (normal block, deepslate block or None, size, veins, (y, y))
SEA_ORES=[("coal_ore","deepslate_coal_ore",14,8,(110,250)),("iron_ore","deepslate_iron_ore",9,16,(30,245)),("copper_ore","deepslate_copper_ore",12,14,(90,245)),
 ("gold_ore","deepslate_gold_ore",9,5,(10,130)),("redstone_ore","deepslate_redstone_ore",8,8,(8,90)),("lapis_ore","deepslate_lapis_ore",7,4,(8,130)),("diamond_ore","deepslate_diamond_ore",5,7,(8,70)),
 ("create:zinc_ore","create:deepslate_zinc_ore",12,8,(40,240)),("mekanism:lead_ore","mekanism:deepslate_lead_ore",8,7,(20,200)),("mekanism:osmium_ore","mekanism:deepslate_osmium_ore",8,8,(20,220)),
 ("mekanism:tin_ore","mekanism:deepslate_tin_ore",8,7,(60,240)),("tfmg:nickel_ore","tfmg:deepslate_nickel_ore",9,6,(8,130))]
UNDER_ORES=[("deepslate_coal_ore",None,24,14,(40,185)),("deepslate_iron_ore",None,16,24,(8,185)),("deepslate_copper_ore",None,20,18,(20,185)),("deepslate_gold_ore",None,14,9,(8,100)),
 ("deepslate_redstone_ore",None,13,14,(8,90)),("deepslate_lapis_ore",None,11,8,(8,120)),("deepslate_diamond_ore",None,8,10,(8,70)),("create:deepslate_zinc_ore",None,18,12,(20,185)),
 ("mekanism:deepslate_lead_ore",None,14,10,(8,150)),("mekanism:deepslate_osmium_ore",None,14,12,(8,185)),("mekanism:deepslate_tin_ore",None,14,10,(20,185)),("tfmg:deepslate_nickel_ore",None,14,9,(8,120)),
 ("tfmg:deepslate_lithium_ore",None,9,6,(8,90)),("sta:deepslate_uranium_ore",None,7,4,(8,80)),("sta:fluorite_ore",None,9,6,(20,150)),("sta:zirconium_ore",None,8,5,(20,120))]
# one enormous vein every few chunks: biome -> (block, one chunk in n)
MOTHER={"under_gallery":("deepslate_iron_ore",5),"under_slag":("deepslate_gold_ore",8),"under_storm":("deepslate_copper_ore",4)}
DEEP=["deep_shelf","deep_slope","deep_garden","deep_trench"]; UNDER=["under_gallery","under_slag","under_storm"]; CRATER=["crater_bowl","crater_shards","crater_drift","crater_bloom"]
# ============================================================ what exists
DUMP=json.load(open(R+"server/kubejs/dump_ids.json"))
def scripts(kind):
    s=set()
    for f in sorted(glob.glob(R+"overrides/kubejs/startup_scripts/*.js")):
        t=open(f).read()
        for part in re.split(r"StartupEvents\.registry\(",t)[1:]:
            if re.match(r"['\"]"+kind,part):
                s|={BS+x for x in re.findall(r"[a-zA-Z_]+\(\s*['\"](?:bottledsun:)?([a-z0-9_]+)['\"]",part)}
                s|={BS+x for x in re.findall(r"[\[{,]\s*\[?\s*['\"]?([a-z][a-z0-9_]{3,})['\"]?\s*[,:]",part)}
    return s
BLOCKS=set(DUMP["block"])|scripts("block"); ITEMS=set(DUMP["item"])|scripts("item")|scripts("block")
VANILLA={x for x in DUMP["block"] if x.startswith(MC)}
def full(b): return (spare(b) if b.startswith(BS) else b) if ":" in b else (MC+b if MC+b in VANILLA else spare(BS+b))      # vanilla names win: sound types in the scripts look like ids
def spare(b,told=set()):
    """an own block nobody has registered (yet) becomes plain rock, so that a boot never breaks on it"""
    if b in BLOCKS or b in(BS+"floor",): return b
    if b not in told: told.add(b); print("  not registered, using smooth_basalt instead:",b)
    return MC+"smooth_basalt"
def known(b): return (b if ":" in b else MC+b if MC+b in VANILLA else BS+b) in BLOCKS
made=[]
def w(p,o):
    os.makedirs(os.path.dirname(D+p),exist_ok=True); json.dump(o,open(D+p,"w"),indent=1); made.append(p)
def wx(p,o):
    """a file outside our own namespace (tags of the game itself). Path from data/"""
    f=R+"overrides/kubejs/data/"+p; os.makedirs(os.path.dirname(f),exist_ok=True); json.dump(o,open(f,"w"),indent=1)
def st(n,**p):
    n=full(n); return {"Name":n,"Properties":{k:str(v).lower() for k,v in p.items()}} if p else {"Name":n}
def sp(n,**p): return {"type":"minecraft:simple_state_provider","state":st(n,**p)}
def wt(*e): return {"type":"minecraft:weighted_state_provider","entries":[{"data":x if isinstance(x,dict) else st(x),"weight":k} for x,k in e]}
def uni(a,b): return {"type":"minecraft:uniform","min_inclusive":a,"max_inclusive":b}
def bias(a,b): return {"type":"minecraft:biased_to_bottom","min_inclusive":a,"max_inclusive":b}
def hexc(s): return int(s,16)
# ============================================================ density helpers
def add(*a):
    r=a[-1]
    for q in reversed(a[:-1]): r={"type":"minecraft:add","argument1":q,"argument2":r}
    return r
def mul(a,b): return {"type":"minecraft:mul","argument1":a,"argument2":b}
def fn(t,a): return {"type":MC+t,"argument":a}
def ygrad(y0,v0,y1,v1): return {"type":"minecraft:y_clamped_gradient","from_y":y0,"to_y":y1,"from_value":v0,"to_value":v1}
def noise(n,xz=1.0,y=0.0): return {"type":"minecraft:noise","noise":n if ":" in n else BS+n,"xz_scale":xz,"y_scale":y}
def flat(a): return fn("flat_cache",fn("cache_2d",a))
def spline(c,pts):
    m=[(pts[i+1][1]-pts[i][1])/(pts[i+1][0]-pts[i][0]) for i in range(len(pts)-1)]; out=[]
    for i,(x,v) in enumerate(pts):
        d=0.0 if i in(0,len(pts)-1) or m[i-1]*m[i]<=0 else 2*m[i-1]*m[i]/(m[i-1]+m[i])
        out.append({"location":round(x,5),"value":round(v,5),"derivative":round(d,5)})
    return {"type":"minecraft:spline","spline":{"coordinate":c,"points":out}}
def finish(d): return fn("squeeze",fn("interpolated",fn("blend_density",d)))
def nz(n,first,*amp): w(f"worldgen/noise/{n}.json",{"firstOctave":first,"amplitudes":[float(a) for a in amp]})
def df(n,o): w(f"worldgen/density_function/{n}.json",o); return BS+n
def router(final,**k):
    r={x:0.0 for x in("barrier","fluid_level_floodedness","fluid_level_spread","lava","temperature","vegetation","continents","erosion","depth","ridges","initial_density_without_jaggedness","vein_toggle","vein_ridged","vein_gap")}
    r.update(k); r["final_density"]=final; return r
# surface rules
def seq(*a): return {"type":"minecraft:sequence","sequence":list(a)}
def blk(n,**p): return {"type":"minecraft:block","result_state":st(n,**p)}
def iff(c,t): return {"type":"minecraft:condition","if_true":c,"then_run":t}
def inb(*b): return {"type":"minecraft:biome","biome_is":[BS+x for x in b]}
def nt(n,a,b=1e9): return {"type":"minecraft:noise_threshold","noise":n if ":" in n else BS+n,"min_threshold":a,"max_threshold":b}
def depth(off=0,surf="floor",extra=False): return {"type":"minecraft:stone_depth","offset":off,"add_surface_depth":extra,"secondary_depth_range":0,"surface_type":surf}
def vgrad(n,a,b): return {"type":"minecraft:vertical_gradient","random_name":BS+n,"true_at_and_below":a,"false_at_and_above":b}
def neg(c): return {"type":"minecraft:not","invert":c}
FLOORROCK=iff(vgrad("floor",{"above_bottom":0},{"above_bottom":4}),blk("bedrock"))
ROOFROCK=iff(neg(vgrad("roof",{"below_top":4},{"below_top":0})),blk("bedrock"))
def above(y): return {"type":"minecraft:y_above","anchor":{"absolute":y},"surface_depth_multiplier":0,"add_stone_depth":False}
def settings(n,block,fluid,h,sh,sv,sea,rt,rule):
    w(f"worldgen/noise_settings/{n}.json",{"aquifers_enabled":False,"ore_veins_enabled":False,"legacy_random_source":False,"disable_mob_generation":False,"sea_level":sea,"spawn_target":[],
     "default_block":st(block),"default_fluid":st(fluid,level=0) if fluid!="air" else st("air"),"noise":{"min_y":0,"height":h,"size_horizontal":sh,"size_vertical":sv},"noise_router":rt,"surface_rule":rule})
def dimtype(n,h,**k):
    o={"ambient_light":0.0,"bed_works":True,"coordinate_scale":1.0,"effects":"minecraft:the_nether","fixed_time":18000,"has_ceiling":False,"has_raids":False,"has_skylight":False,"height":h,"infiniburn":"#minecraft:infiniburn_overworld",
     "logical_height":h,"min_y":0,"monster_spawn_block_light_limit":0,"monster_spawn_light_level":0,"natural":False,"piglin_safe":True,"respawn_anchor_works":True,"ultrawarm":False}
    o.update(k); w(f"dimension_type/{n}.json",o)
def dim(n,rows):
    # Biomes here never depend on height: every column is one biome from top to bottom. /locate biome therefore works from any height
    # INSIDE the world (Deep 1 to 320, Underworks 1 to 192, Crater 1 to 256). From outside it the game tries no heights at all and says "not found".
    ps=[]
    for b,p in rows:
        q={x:[-2.0,2.0] if x in("temperature","humidity","continentalness","erosion","weirdness") else 0.0 for x in("temperature","humidity","continentalness","erosion","depth","weirdness","offset")}
        q.update(p); ps.append({"biome":BS+b,"parameters":q})
    w(f"dimension/{n}.json",{"type":BS+n,"generator":{"type":"minecraft:noise","settings":BS+n,"biome_source":{"type":"minecraft:multi_noise","biomes":ps}}})
# ============================================================ features
def cf(n,t,c): w(f"worldgen/configured_feature/{n}.json",{"type":MC+t,"config":c}); return BS+n
def pf(n,f,*pl): w(f"worldgen/placed_feature/{n}.json",{"feature":f,"placement":list(pl)}); return BS+n
SQ={"type":"minecraft:in_square"}; BIO={"type":"minecraft:biome"}
def cnt(n): return {"type":"minecraft:count","count":n} if n>=1 else {"type":"minecraft:rarity_filter","chance":max(1,round(1/n))}
def hm(h="OCEAN_FLOOR_WG"): return {"type":"minecraft:heightmap","heightmap":h}
def hr(a,b): return {"type":"minecraft:height_range","height":{"type":"minecraft:uniform","min_inclusive":{"absolute":a},"max_inclusive":{"absolute":b}}}
def below_sea(n): return {"type":"minecraft:surface_relative_threshold_filter","heightmap":"WORLD_SURFACE_WG","max_inclusive":-n}
def layers(n): return {"type":"minecraft:count_on_every_layer","count":n}
def scan(way,fl="air"): return [{"type":"minecraft:environment_scan","direction_of_search":way,"max_steps":32,"target_condition":{"type":"minecraft:solid"},"allowed_search_condition":{"type":"minecraft:matching_blocks","blocks":MC+fl}},{"type":"minecraft:random_offset","xz_spread":0,"y_spread":1 if way=="down" else -1}]
def pfilt(*p): return {"type":"minecraft:block_predicate_filter","predicate":{"type":"minecraft:all_of","predicates":list(p)} if len(p)>1 else p[0]}
def isb(*b): return {"type":"minecraft:matching_blocks","blocks":[full(x) for x in b] if len(b)>1 else full(b[0])}
def solid(dy): return {"type":"minecraft:solid","offset":[0,dy,0]}
def inline(t,c,*pl): return {"feature":{"type":MC+t,"config":c},"placement":list(pl)}
def patch(n,tries,xz,y,f): return cf(n,"random_patch",{"tries":tries,"xz_spread":xz,"y_spread":y,"feature":f})
def column(way,fluid,*ls,tip=True): return {"direction":way,"allowed_placement":isb(fluid),"prioritize_tip":tip,"layers":[{"height":h,"provider":p} for h,p in ls]}
def tag_or_block(b): return {"predicate_type":"minecraft:tag_match","tag":b[1:]} if b[0]=="#" else {"predicate_type":"minecraft:block_match","block":full(b)}
def vein(name,targets,size,n,ys,air=0.0):
    c=cf(name,"ore",{"size":size,"discard_chance_on_air_exposure":air,"targets":targets})
    return pf(name,c,cnt(n),SQ,hr(*ys),BIO)
def short(b): return b.split(":")[-1]
# patches only ever eat natural ground, so they cannot eat a chest or a floor
NATURAL=["stone","deepslate","cobbled_deepslate","tuff","blackstone","basalt","smooth_basalt","calcite","gravel","sand","sandstone","clay","mud","packed_mud","magma_block","warped_nylium","end_stone","purpur_block","crater_rock"]
def resources(biome):
    out=[]; used=set()
    for b,size,n,ys,rock in RES.get(biome,[]):
        if not known(b): print("  skipped, not registered:",b,"in",biome); continue
        k=f"res/{biome}/{short(b)}"+("" if rock in ROCKS else "_"+rock)
        if k in used: k+=f"_{size}"
        used.add(k)
        if rock in("seabed","ground"):
            sea=rock=="seabed"; c=cf(k,"disk",{"state_provider":{"fallback":sp(b),"rules":[]},"target":isb(*NATURAL),"radius":uni(max(0,size//2-1),size//2) if size>1 else 0,"half_height":1})
            out.append(pf(k,c,cnt(n),SQ,*([hm(),{"type":"minecraft:surface_relative_threshold_filter","heightmap":"WORLD_SURFACE_WG","min_inclusive":ys[0]-301,"max_inclusive":ys[1]-301},pfilt(isb("water"))] if sea else [hr(*ys),*scan("down")]),BIO)); continue
        if rock in("on_seabed","on_ground"):
            sea=rock=="on_seabed"; state=sp(b,waterlogged=True) if b=="spore_lamp" else sp(b)
            c=patch(k,size,4,2,inline("simple_block",{"to_place":state},pfilt(isb("water" if sea else "air"),solid(-1))))
            out.append(pf(k,c,cnt(n),SQ,*([hm(),{"type":"minecraft:surface_relative_threshold_filter","heightmap":"WORLD_SURFACE_WG","min_inclusive":ys[0]-301,"max_inclusive":ys[1]-301}] if sea else [hr(*ys),*scan("down")]),BIO)); continue
        out.append(vein(k,[{"target":tag_or_block(x),"state":st(b)} for x in ROCKS[rock]],size,n,ys))
    if biome in MOTHER:
        b,n=MOTHER[biome]; out.append(vein(f"res/{biome}/motherlode",[{"target":tag_or_block(x),"state":st(b)} for x in ROCKS["under"]],64,1/n,(30,150)))
    return out
def ores(world,rows,rock):
    out=[]
    for a,b,size,n,ys in rows:
        if not known(a) or b and not known(b): print("  skipped ore:",a); continue
        t=[{"target":tag_or_block(x),"state":st(a)} for x in ROCKS[rock]] if b is None else [{"target":tag_or_block("#minecraft:stone_ore_replaceables"),"state":st(a)},{"target":tag_or_block("#minecraft:deepslate_ore_replaceables"),"state":st(b)}]
        out.append(vein(f"{world}/{short(a)}",t,size,n,ys))
    return out
def biome(n,fog,sky,water,wfog,feats,spawn=None,cost=None,part=None,temp=.5,**fx):
    e={"fog_color":hexc(fog),"sky_color":hexc(sky),"water_color":hexc(water),"water_fog_color":hexc(wfog)}
    if part: e["particle"]={"options":part[0],"probability":part[1]}
    e["mood_sound"]={"sound":"minecraft:ambient.cave","tick_delay":6000,"block_search_extent":8,"offset":2.0}; e.update(fx)
    s={x:[] for x in("ambient","axolotls","creature","misc","monster","underground_water_creature","water_ambient","water_creature")}
    for cat,t,k,a,b in spawn or []: s[cat].append({"type":t,"weight":k,"minCount":a,"maxCount":b})
    steps=[[] for _ in range(11)]
    for i,f in feats: steps[i].append(f)
    w(f"worldgen/biome/{n}.json",{"has_precipitation":False,"temperature":temp,"downfall":0.0,"effects":e,"carvers":{},"features":steps,"spawners":s,"spawn_costs":{k:{"charge":a,"energy_budget":b} for k,(a,b) in (cost or {}).items()}})
def loop(s): return {"ambient_sound":MC+s}
def extra(s,c): return {"additions_sound":{"sound":MC+s,"tick_chance":c}}
# ============================================================ THE DEEP
def deep():
    dimtype("deep",320,effects="minecraft:the_nether")
    nz("deep_rift",-9,1,.6,.35,.12); nz("deep_garden",-9,1,.5); nz("deep_rough",-5,1,.6,.4); nz("deep_swell",-7,1,.6,.3); nz("deep_silt",-5,1,.7,.5)
    rift=df("deep/rift",flat(fn("abs",noise("deep_rift")))); gar=df("deep/garden",flat(noise("deep_garden")))
    floor=spline(rift,[(0,22),(.05,26),(.10,38),(.15,66),(.19,96),(.23,108),(.28,122),(.33,168),(.36,186),(.40,194),(.46,236),(.52,247),(.8,256),(1.4,262)])
    fl=df("deep/floor",flat(add(floor,mul(noise("deep_swell",1.0),7.0))))
    d=add(ygrad(0,0.0,320,-10.0),mul(fl,1/32),mul(noise("deep_rough",1.0,1.4),.34))
    rule=seq(FLOORROCK,
     iff(inb("deep_shelf"),seq(iff(depth(0),seq(iff(nt("deep_silt",.45),blk("gravel")),iff(nt("deep_silt",-9,-.55),blk("clay")),iff(depth(0,"ceiling"),blk("sandstone")),blk("sand"))),iff(depth(0,"floor",True),blk("sandstone")))),
     iff(inb("deep_garden"),seq(iff(depth(0),blk("warped_nylium")),iff(depth(0,"floor",True),seq(iff(nt("deep_silt",.2),blk("calcite")),blk("tuff"))))),
     iff(inb("deep_slope"),iff(depth(0,"floor",True),seq(iff(nt("deep_silt",.5),blk("smooth_basalt")),iff(nt("deep_silt",-9,-.35),blk("tuff")),iff(nt("deep_silt",-.08,.08),blk("cobbled_deepslate"))))),
     iff(inb("deep_trench"),iff(depth(0,"floor",True),seq(iff(nt("deep_silt",.55),blk("smooth_basalt")),iff(nt("deep_silt",.15,.55),blk("blackstone")),iff(nt("deep_silt",-9,-.45),blk("mud")),iff(depth(0),blk("gravel")),blk("tuff")))),
     iff(vgrad("deepslate",{"absolute":80},{"absolute":96}),blk("deepslate",axis="y")),blk("stone"))
    settings("deep","stone","water",320,1,2,300,router(finish(d),continents=rift,temperature=gar),rule)
    dim("deep",[("deep_shelf",{"continentalness":[.42,2.0]}),("deep_slope",{"continentalness":[.13,.42],"temperature":[-2.0,.18]}),("deep_trench",{"continentalness":[-2.0,.13],"temperature":[-2.0,.38]}),
     ("deep_garden",{"continentalness":[.13,.42],"temperature":[.18,2.0]}),("deep_garden",{"continentalness":[-2.0,.13],"temperature":[.38,2.0]})])
    wet=lambda *p: pfilt(isb("water"),solid(-1),*p)
    vc="vent_crystal"
    # smokers, crystals, vents
    smoker=pf("deep/smoker",patch("deep/smoker",12,3,2,inline("block_column",column("up","water",(bias(2,11),wt((st("basalt",axis="y"),5),("blackstone",2),("smooth_basalt",1))),(1,wt((vc,3),(st("basalt",axis="y"),2)))),wet())),cnt(1),SQ,hm(),below_sea(170),BIO)
    cryst=pf("deep/crystals",patch("deep/crystals",18,3,2,inline("simple_block",{"to_place":sp(vc)},wet())),cnt(1/2),SQ,hm(),below_sea(150),BIO)
    bub=pf("deep/bubble_vent",cf("deep/bubble_vent","disk",{"state_provider":{"fallback":sp("magma_block"),"rules":[]},"target":isb(*NATURAL),"radius":0,"half_height":1}),cnt(1/7),SQ,hm(),below_sea(150),BIO)
    noddisk=cf("deep/nodule_field","disk",{"state_provider":{"fallback":wt(("nodule_ore",2),("gravel",4),("mud",1)),"rules":[]},"target":isb("gravel","mud","tuff","blackstone","smooth_basalt","cobbled_deepslate","deepslate","stone"),"radius":uni(2,4),"half_height":1})
    nodf=pf("deep/nodule_field",noddisk,cnt(1),SQ,hm(),below_sea(195),pfilt(isb("water")),BIO)
    nodl=pf("deep/nodule_lumps",patch("deep/nodule_lumps",7,5,2,inline("simple_block",{"to_place":sp("nodule_ore")},wet())),cnt(1/3),SQ,hm(),below_sea(150),BIO)
    # organ pipes, boulders
    organ=pf("deep/organ_pipes",patch("deep/organ_pipes",44,4,2,inline("block_column",column("up","water",(uni(3,15),wt((st("basalt",axis="y"),4),(st("polished_basalt",axis="y"),1)))),wet())),cnt(1/5),SQ,hm(),BIO)
    rock=pf("deep/boulder",cf("deep/boulder","forest_rock",{"state":st("tuff")}),cnt(1/3),SQ,hm(),BIO)
    # glowing trees: giant fungi that never asked whether this was a forest
    def fung(n,stem,hat,dec): return {"feature":cf("deep/glow_"+n,"huge_fungus",{"valid_base_block":st("warped_nylium"),"stem_state":stem,"hat_state":st(hat),"decor_state":dec,"replaceable_blocks":isb("water","kelp","kelp_plant","seagrass","tall_seagrass"),"planted":False}),"placement":[]}
    A=fung("teal",st("stripped_warped_hyphae",axis="y"),"warped_wart_block",st("verdant_froglight",axis="y")); B=fung("violet",st("purpur_pillar",axis="y"),"purpur_block",st("pearlescent_froglight",axis="y")); C=fung("bone",st("bone_block",axis="y"),"dark_prismarine",st("sea_lantern"))
    glow=pf("deep/glow_forest",cf("deep/glow_forest","random_selector",{"features":[{"chance":.3,"feature":B},{"chance":.3,"feature":C}],"default":A}),cnt(2),SQ,hm(),BIO)
    lantern=pf("deep/lantern_stalks",patch("deep/lantern_stalks",20,6,3,inline("block_column",column("up","water",(bias(1,6),sp("prismarine_wall",waterlogged=True)),(1,wt(("ochre_froglight",1),("sea_lantern",2),("verdant_froglight",1)))),wet())),cnt(1/2),SQ,hm(),BIO)
    pick=pf("deep/pickles",patch("deep/pickles",16,5,2,inline("simple_block",{"to_place":wt((st("sea_pickle",pickles=3,waterlogged=True),2),(st("sea_pickle",pickles=1,waterlogged=True),3))},wet())),cnt(1),SQ,hm(),BIO)
    reef=pf("deep/reef",MC+"warm_ocean_vegetation",cnt(1),SQ,hm(),BIO); reefr=pf("deep/reef_rare",MC+"warm_ocean_vegetation",cnt(1/4),SQ,hm(),BIO)
    kelp=pf("deep/kelp",MC+"kelp",cnt(60),SQ,hm("OCEAN_FLOOR"),{"type":"minecraft:noise_threshold_count","noise_level":-.2,"below_noise":0,"above_noise":1},BIO)
    grass=pf("deep/seagrass",MC+"seagrass_tall",cnt(24),SQ,hm("OCEAN_FLOOR"),BIO)
    O=[(6,x) for x in ores("deep",SEA_ORES,"sea")]
    F={"deep_shelf":[(9,grass),(9,pick),(9,reefr),(9,kelp)],"deep_slope":[(2,rock),(2,organ),(9,nodl),(9,lantern),(9,pick)],"deep_garden":[(2,rock),(9,cryst),(9,glow),(9,lantern),(9,pick),(9,reef),(9,grass)],"deep_trench":[(4,smoker),(6,nodf),(6,bub),(9,nodl),(9,cryst)]}
    order=[rock,organ,smoker,nodf,bub,nodl,cryst,glow,lantern,grass,pick,reef,reefr,kelp]
    snow={"type":"minecraft:white_ash"}
    col={"deep_shelf":("0a2f52","1c7fb0","0b3a5e",.004),"deep_slope":("061a33","1a5a96","061d38",.010),"deep_garden":("0b3a4a","2ec4b6","0a3f4a",.012),"deep_trench":("020a16","143a66","030d1c",.016)}
    REEF=("deep_shelf","deep_garden"); reeffish=[("water_ambient",MC+"tropical_fish",12,3,6)]
    wx("minecraft/tags/worldgen/biome/allows_tropical_fish_spawns_at_any_height.json",{"values":[BS+b for b in REEF]})      # otherwise they only spawn in the top 13 blocks
    mon=[("monster",MC+"drowned",8,1,1)]; sq=[("underground_water_creature",MC+"glow_squid",10,1,3)]
    for b in DEEP:
        fog,wc,wf,p=col[b]; fs=sorted(F[b],key=lambda a:order.index(a[1]))
        biome(b,fog,"000005",wc,wf,O+fs+[(9 if re.search(r"(seabed|ground)(_\d+)?$",x) else 6,x) for x in resources(b)],mon+sq+(reeffish if b in REEF else []),{MC+"drowned":(1.0,.10),MC+"glow_squid":(.8,.25)},(snow,p),**extra("ambient.underwater.loop.additions.ultra_rare" if b!="deep_garden" else "block.amethyst_block.resonate",.0009))
    # neighbours from Hybrid Aquatic, only when that mod is there
    H="hybrid_aquatic:"; cond=[{"type":"neoforge:mod_loaded","modid":"hybrid_aquatic"}]; low=[BS+"deep_slope",BS+"deep_garden",BS+"deep_trench"]
    fish=[("hatchetfish",10,1,3),("snailfish",8,1,2),("ratfish",6,1,2),("anglerfish",5,1,1),("viperfish",5,1,1),("fangtooth",4,1,1),("tripod_fish",5,1,2),("vampire_squid",6,1,1),("umbrella_octopus",4,1,1),("comb_jelly",6,1,2),("cosmic_jellyfish",5,1,1),("giant_isopod",4,1,2),("yeti_crab",4,1,2)]
    w("neoforge/biome_modifier/deep_life.json",{"neoforge:conditions":cond,"type":"neoforge:add_spawns","biomes":low,"spawners":[{"type":H+n,"weight":k,"minCount":a,"maxCount":b} for n,k,a,b in fish]})
    w("neoforge/biome_modifier/deep_life_garden.json",{"neoforge:conditions":cond,"type":"neoforge:add_spawns","biomes":[BS+"deep_garden"],"spawners":[{"type":H+n,"weight":k,"minCount":1,"maxCount":2} for n,k in(("firework_jellyfish",10),("big_red_jellyfish",4),("sea_angel",8))]})
    w("neoforge/biome_modifier/deep_life_limits.json",{"neoforge:conditions":cond,"type":"neoforge:add_spawn_costs","biomes":low,"entity_types":[H+n for n,_,_,_ in fish],"spawn_cost":{"charge":.5,"energy_budget":.35}})
# ============================================================ THE UNDERWORKS
def under():
    dimtype("underworks",192,has_ceiling=True,ambient_light=.07,infiniburn="#minecraft:infiniburn_nether")
    nz("under_hollow",-7,1,.7,.4,.2); nz("under_walls",-6,1,.5); nz("under_zone",-9,1,.4); nz("under_seam",-4,1,.6,.4)
    zone=df("under/zone",flat(noise("under_zone")))
    hollow=noise("under_hollow",1.0,1.7)
    band=ygrad(0,0.0,192,1.0)
    shape=spline(band,[(0,2.2),(.09,.9),(.16,.18),(.24,-.02),(.42,-.22),(.58,-.15),(.72,.2),(.84,.75),(1,2.2)])
    storm=spline(zone,[(-.45,-.18),(-.12,0.0),(.2,0.0),(.45,.05)])          # the storm halls are taller
    sink=mul(spline(zone,[(.08,0.0),(.3,-.5)]),ygrad(20,1.0,52,0.0))       # and slag country sinks into the lava
    walls=mul(noise("under_walls",1.0,.15),.30)
    d=add(shape,mul(hollow,.95),walls,storm,sink)
    rule=seq(FLOORROCK,ROOFROCK,
     iff(inb("under_slag"),seq(iff(depth(0),seq(iff(neg(above(27)),iff(nt("under_seam",0),blk("magma_block"))),iff(nt("under_seam",.35),blk("smooth_basalt")),iff(nt("under_seam",-.05,.05),blk("magma_block")),blk("blackstone"))),iff(nt("under_seam",-9,-.15),blk("basalt",axis="y")),blk("blackstone"))),
     iff(inb("under_storm"),seq(iff(depth(0,"floor",True),seq(iff(nt("under_seam",-.3,.4),blk("calcite")),blk("smooth_basalt"))),iff(depth(0,"ceiling"),blk("smooth_basalt")),iff(nt("under_seam",.45),blk("tuff")))),
     iff(depth(0,"floor",True),seq(iff(nt("under_seam",.5),blk("packed_mud")),iff(nt("under_seam",.2,.5),blk("tuff")),iff(nt("under_seam",-9,-.5),blk("gravel")),iff(nt("under_seam",-.04,.04),blk("rust_plating")))),
     iff(nt("under_seam",-9,-.6),blk("tuff")),iff(neg(above(34)),blk("blackstone")),blk("deepslate",axis="y"))
    settings("underworks","deepslate","lava",192,1,2,24,router(finish(d),temperature=zone),rule)
    dim("underworks",[("under_gallery",{"temperature":[-.15,.17]}),("under_slag",{"temperature":[.17,2.0]}),("under_storm",{"temperature":[-2.0,-.15]})])
    dn=scan("down"); up=scan("up"); air=isb("air")
    lamp=pf("under/hanging_lamps",cf("under/hanging_lamp","block_column",column("down","air",(uni(2,11),sp("chain",axis="y")),(1,wt((st("lantern",hanging=True),1))))),cnt(3),SQ,hr(50,150),*up,BIO)
    gird=pf("under/girders",patch("under/girders",3,4,1,inline("block_column",column("down","air",(uni(4,22),wt(("rust_plating",3),("rust_grille",2)))),pfilt(air,solid(1)))),cnt(1/2),SQ,hr(60,150),*up,BIO)
    scrap=pf("under/scrap",patch("under/scrap",3,3,1,inline("simple_block",{"to_place":wt(("lost_machine",1),("rust_plating",2),("rust_grille",2))},pfilt(air,solid(-1)))),cnt(1/3),SQ,hr(30,130),*dn,BIO)
    drip=pf("under/stalactites",cf("under/stalactites","large_dripstone",{"floor_to_ceiling_search_range":40,"column_radius":uni(2,7),"height_scale":{"type":"minecraft:uniform","min_inclusive":.4,"max_exclusive":1.8},"max_column_radius_to_cave_height_ratio":.33,"stalactite_bluntness":{"type":"minecraft:uniform","min_inclusive":.3,"max_exclusive":.9},"stalagmite_bluntness":{"type":"minecraft:uniform","min_inclusive":.4,"max_exclusive":1.0},"wind_speed":{"type":"minecraft:uniform","min_inclusive":0.0,"max_exclusive":.2},"min_radius_for_wind":4,"min_bluntness_for_wind":.6}),cnt(3),SQ,hr(30,140),BIO)
    lich=pf("under/lichen",MC+"glow_lichen",cnt(12),SQ,hr(20,170),BIO)
    pool=pf("under/slag_pool",cf("under/slag_pool","delta_feature",{"contents":st("lava",level=0),"rim":st("magma_block"),"size":uni(3,7),"rim_size":uni(0,2)}),layers(12),BIO)
    cols=pf("under/slag_columns",cf("under/slag_columns","basalt_columns",{"reach":uni(2,3),"height":uni(4,9)}),layers(1),BIO)
    fall=pf("under/slag_fall",cf("under/slag_fall","spring_feature",{"state":{"Name":MC+"lava","Properties":{"falling":"true"}},"requires_block_below":False,"rock_count":4,"hole_count":1,"valid_blocks":[MC+x for x in("blackstone","basalt","smooth_basalt","deepslate","tuff")]}),cnt(40),SQ,hr(40,140),BIO)
    # frozen lightning: a tree with no leaves, no roots and no intention of moving
    def bolt(n,core,skin,h): return cf("under/"+n,"tree",{"trunk_provider":core,"foliage_provider":skin,"dirt_provider":sp("calcite"),"trunk_placer":{"type":"minecraft:upwards_branching_trunk_placer","base_height":h,"height_rand_a":6,"height_rand_b":8,"extra_branch_steps":uni(2,6),"place_branch_per_log_probability":.55,"extra_branch_length":uni(1,3),"can_grow_through":"#minecraft:mangrove_logs_can_grow_through"},
      "foliage_placer":{"type":"minecraft:random_spread_foliage_placer","radius":2,"offset":0,"foliage_height":2,"leaf_placement_attempts":9},"minimum_size":{"type":"minecraft:two_layers_feature_size","limit":2,"lower_size":0,"upper_size":1},"decorators":[],"ignore_vines":True,"force_dirt":False})
    b1=bolt("bolt",wt(("fulgurite",3),("light_blue_stained_glass",2)) if known("fulgurite") else wt(("sea_lantern",3),("light_blue_stained_glass",2)),wt(("light_blue_stained_glass",3),("white_stained_glass",1)),12); b2=bolt("bolt_small",sp("light_blue_stained_glass"),sp("white_stained_glass"),5)
    bolts=pf("under/bolts",b1,cnt(1),SQ,hr(28,110),*dn,BIO); small=pf("under/bolts_small",b2,cnt(2),SQ,hr(28,130),*dn,BIO)
    ful=pf("under/fulgurite",patch("under/fulgurite",14,4,2,inline("block_column",column("up","air",(bias(1,6),sp("calcite")),(1,wt((st("amethyst_cluster",facing="up"),3),(st("lightning_rod",facing="up"),1)))),pfilt(air,solid(-1)))),cnt(1),SQ,hr(28,130),*dn,BIO)
    O=[(6,x) for x in ores("under",UNDER_ORES,"under")]
    F={"under_gallery":[(7,drip),(9,lamp),(9,gird),(9,scrap),(9,lich)],"under_slag":[(2,pool),(2,cols),(8,fall)],"under_storm":[(7,drip),(9,bolts),(9,small),(9,ful)]}
    order=[pool,cols,drip,fall,lamp,gird,scrap,lich,bolts,small,ful]
    def dust(r,g,b): return {"type":"minecraft:dust","color":[r,g,b],"scale":1.0}
    look={"under_gallery":("4a2c14",(dust(.55,.34,.17),.006),"ambient.basalt_deltas.loop"),"under_slag":("6b2a0c",({"type":"minecraft:ash"},.05),"ambient.basalt_deltas.loop"),"under_storm":("1d3342",({"type":"minecraft:electric_spark"},.0025),"ambient.warped_forest.loop")}
    mobs={"under_gallery":[("zombie",10,1,2),("skeleton",8,1,1)],"under_slag":[("magma_cube",10,1,1),("skeleton",3,1,1)],"under_storm":[("skeleton",6,1,1),("zombie",3,1,1)]}
    for b in UNDER:
        fog,p,snd=look[b]
        biome(b,fog,fog,"4a5a3a","2a2a18",O+sorted(F[b],key=lambda a:order.index(a[1]))+[(9 if re.search(r"(seabed|ground)(_\d+)?$",x) else 6,x) for x in resources(b)],[("monster",MC+m,k,a,c) for m,k,a,c in mobs[b]],{MC+m:(.8,.14) for m,_,_,_ in mobs[b]},p,temp=2.0,**loop(snd),**extra("ambient.basalt_deltas.additions" if b!="under_storm" else "block.beacon.ambient",.002))
# ============================================================ THE CRATER
def crater():
    # 12600: the sun has been setting here for years. Sunset band = gold, sky_color = purple.
    dimtype("crater",256,effects="minecraft:overworld",fixed_time=12600,has_skylight=True,ambient_light=.12)
    nz("crater_break",-6,1,.8,.5,.25); nz("crater_drift",-7,1,.6,.3); nz("crater_zone",-9,1,.4); nz("crater_seam",-6,1,.5); nz("crater_swell",-8,1,.5)
    # end_islands is the only cheap function in the game that knows where 0,0 is: e = (92 - distance)/128 from 20 to 200 blocks out
    e=df("crater/radius",flat({"type":"minecraft:end_islands"})); at=lambda r:(92-r)/128
    zone=df("crater/zone",flat(noise("crater_zone")))
    def rad(*p): return spline(e,sorted((at(r),v) for r,v in p))
    mid=rad((20,58),(50,62),(80,75),(100,90),(122,106),(142,120),(165,134),(182,142),(199,112))
    thick=rad((20,1.15),(50,1.1),(76,.85),(90,.3),(99,-.5),(110,.45),(126,.6),(138,-.35),(146,-.5),(157,.45),(172,.5),(185,-.5),(199,-.2))
    rough=rad((20,.12),(45,.35),(75,.9),(199,1.15))
    mv=df("crater/mid",flat(add(mid,mul(mul(noise("crater_swell",1.0),rad((90,0.0),(199,1.0))),38.0))))
    hgt=df("crater/height",add(ygrad(0,0.0,256,256.0),mul(mv,-1.0)))   # flat tops, long roots
    d=add(flat(thick),mul(-1.0,{"type":"minecraft:max","argument1":mul(hgt,1/11),"argument2":mul(hgt,-1/27)}),mul(flat(rough),noise("crater_break",1.0,1.3)))
    sm=lambda a,b: nt("crater_seam",a,b)
    rule=seq(iff(sm(-.018,.018),blk("crater_glass")),
     iff(inb("crater_shards"),iff(depth(0,"floor",True),seq(iff(sm(.3,9),blk("calcite")),blk("smooth_basalt")))),
     iff(inb("crater_bloom"),seq(iff(depth(0),seq(iff(sm(-.35,.35),blk("end_stone")),blk("purpur_block"))),iff(depth(0,"floor",True),blk("calcite")))),
     iff(depth(0),seq(iff(sm(-.05,.05),blk("magma_block")),iff(sm(.42,9),blk("basalt",axis="y")),iff(sm(-9,-.5),blk("blackstone")))),
     iff(sm(.6,9),blk("smooth_basalt")),blk("crater_rock"))
    settings("crater","crater_rock","air",256,2,2,0,router(finish(d),temperature=zone,continents=e),rule)
    dim("crater",[("crater_bowl",{"continentalness":[-.42,2.0]}),("crater_drift",{"continentalness":[-2.0,-.42],"temperature":[-.13,.17]}),("crater_shards",{"continentalness":[-2.0,-.42],"temperature":[.17,2.0]}),("crater_bloom",{"continentalness":[-2.0,-.42],"temperature":[-2.0,-.13]})])
    air=isb("air")
    spire=pf("crater/spires",patch("crater/spires",16,4,3,inline("block_column",column("up","air",(bias(1,13),wt(("crater_glass",5),("white_stained_glass",1)))),pfilt(air,solid(-1)))),layers(1),BIO)
    spirer=pf("crater/spires_rare",patch("crater/spires_rare",8,3,2,inline("block_column",column("up","air",(bias(1,6),sp("crater_glass"))),pfilt(air,solid(-1)))),cnt(1/5),layers(1),BIO)
    drip=pf("crater/drips",patch("crater/drips",10,4,3,inline("block_column",column("down","air",(bias(1,12),sp("crater_glass"))),pfilt(air,solid(1)))),cnt(2),SQ,hr(40,170),*scan("up"),BIO)
    def blob(n,s,a,b): return cf("crater/"+n,"netherrack_replace_blobs",{"target":st("air"),"state":st(s),"radius":uni(a,b)})
    deb=pf("crater/debris",blob("debris","crater_rock",0,3),cnt(3),SQ,hr(60,170),BIO); debr=pf("crater/debris_few",blob("debris_few","smooth_basalt",0,2),cnt(1),SQ,hr(60,170),BIO)
    hail=pf("crater/glass_hail",blob("glass_hail","crater_glass",0,2),cnt(5),SQ,hr(70,185),BIO)          # a storm that stopped half way down
    def tree(n,trunk,leaf,placer): return cf("crater/"+n,"tree",{"trunk_provider":trunk,"foliage_provider":leaf,"dirt_provider":sp("calcite"),"trunk_placer":placer,"foliage_placer":{"type":"minecraft:random_spread_foliage_placer","radius":3,"offset":0,"foliage_height":2,"leaf_placement_attempts":34},"minimum_size":{"type":"minecraft:two_layers_feature_size","limit":1,"lower_size":0,"upper_size":1},"decorators":[],"ignore_vines":True,"force_dirt":False})
    t1=tree("prism_tree",wt((st("purpur_pillar",axis="y"),3),("amethyst_block",1)),wt(("magenta_stained_glass",4),("purple_stained_glass",3),(st("pearlescent_froglight",axis="y"),1)),{"type":"minecraft:bending_trunk_placer","base_height":6,"height_rand_a":3,"height_rand_b":2,"min_height_for_leaves":4,"bend_length":uni(2,4)})
    t2=tree("sun_tree",sp("quartz_pillar",axis="y"),wt(("yellow_stained_glass",4),("orange_stained_glass",2),(st("ochre_froglight",axis="y"),1)),{"type":"minecraft:forking_trunk_placer","base_height":6,"height_rand_a":3,"height_rand_b":2})
    grove=pf("crater/grove",cf("crater/grove","random_selector",{"features":[{"chance":.35,"feature":{"feature":t2,"placement":[]}}],"default":{"feature":t1,"placement":[]}}),layers(2),BIO)
    amy=pf("crater/amethyst",patch("crater/amethyst",20,5,2,inline("simple_block",{"to_place":wt((st("amethyst_cluster",facing="up"),2),(st("large_amethyst_bud",facing="up"),1),(st("end_rod",facing="up"),1))},pfilt(air,solid(-1)))),layers(1),BIO)
    F={"crater_bowl":[(2,debr),(9,spirer)],"crater_drift":[(2,deb),(9,spirer),(9,drip)],"crater_shards":[(2,hail),(9,spire),(9,drip)],"crater_bloom":[(2,debr),(9,grove),(9,amy)]}
    order=[deb,debr,hail,spire,spirer,drip,grove,amy]
    look={"crater_bowl":("8a5a3c","6a3aa8",({"type":"minecraft:ash"},.02)),"crater_drift":("7a5470","5a35a0",({"type":"minecraft:white_ash"},.006)),"crater_shards":("a08aa8","7d5ad0",({"type":"minecraft:white_ash"},.05)),"crater_bloom":("b0783c","8a3fb0",({"type":"minecraft:end_rod"},.0012))}
    for b in CRATER:
        fog,sky,p=look[b]
        biome(b,fog,sky,"b07aff","3a1f5c",sorted(F[b],key=lambda a:order.index(a[1]))+[(9 if re.search(r"(seabed|ground)(_\d+)?$",x) else 6,x) for x in resources(b)],[("monster",MC+"enderman",1,1,1)],{MC+"enderman":(1.0,.05)},p,**extra("block.amethyst_block.chime" if b!="crater_bowl" else "block.beacon.ambient",.003))
# ============================================================ STRUCTURE KIT
AIR="minecraft:air"; WATER="minecraft:water"
class S:
    """a sparse block model. Coordinates may be negative: save() shifts them."""
    def __init__(s,seed): s.g={}; s.nbt={}; s.r=random.Random(seed)
    def put(s,x,y,z,n,**p):
        if n is None: return
        if isinstance(n,(list,tuple)): n=s.r.choice(n)
        k=(round(x),round(y),round(z)); s.nbt.pop(k,None)
        s.g[k]=(full(n),tuple(sorted((a,str(b).lower()) for a,b in p.items())))
    def get(s,x,y,z): return s.g.get((round(x),round(y),round(z)),(None,))[0]
    def rm(s,x,y,z): s.g.pop((round(x),round(y),round(z)),None); s.nbt.pop((round(x),round(y),round(z)),None)
    def box(s,a,b,n,**p):
        for x in range(min(a[0],b[0]),max(a[0],b[0])+1):
            for y in range(min(a[1],b[1]),max(a[1],b[1])+1):
                for z in range(min(a[2],b[2]),max(a[2],b[2])+1): s.put(x,y,z,n,**p)
    def ball(s,c,r,f,ry=None,rz=None,low=-99):
        ry=ry or r; rz=rz or r; R=math.ceil
        for x in range(-R(r),R(r)+1):
            for y in range(max(low,-R(ry)),R(ry)+1):
                for z in range(-R(rz),R(rz)+1):
                    d=math.sqrt((x/r)**2+(y/ry)**2+(z/rz)**2)*r
                    if d<=r+.3:
                        q=f(x,y,z,d)
                        if q=="": s.rm(c[0]+x,c[1]+y,c[2]+z)
                        elif q: s.put(c[0]+x,c[1]+y,c[2]+z,q)
    def disc(s,c,r,n,r0=-1):
        for x in range(-math.ceil(r),math.ceil(r)+1):
            for z in range(-math.ceil(r),math.ceil(r)+1):
                d=math.hypot(x,z)
                if r0<d<=r+.3:
                    q=n(x,z,d) if callable(n) else n
                    if q: s.put(c[0]+x,c[1],c[2]+z,q)
    def cyl(s,c,r,h,n,r0=-1):
        for y in range(h): s.disc((c[0],c[1]+y,c[2]),r,(lambda x,z,d,y=y:n(x,y,z,d)) if callable(n) else n,r0)
    def line(s,a,b,n,rad=0,**p):
        L=max(1,int(max(abs(b[i]-a[i]) for i in range(3))*1.4))
        for i in range(L+1):
            q=[a[j]+(b[j]-a[j])*i/L for j in range(3)]
            if rad<=0: s.put(*q,n,**p)
            else:
                R=math.ceil(rad)
                for x in range(-R,R+1):
                    for y in range(-R,R+1):
                        for z in range(-R,R+1):
                            if x*x+y*y+z*z<=rad*rad+.3: s.put(q[0]+x,q[1]+y,q[2]+z,n,**p)
    def bolt(s,a,b,n,jag=2.5,seg=7):
        P=[a]+[tuple(a[j]+(b[j]-a[j])*i/seg+s.r.uniform(-jag,jag) for j in range(3)) for i in range(1,seg)]+[b]
        for u,v in zip(P,P[1:]): s.line(u,v,n)
        return P
    def bite(s,c,r,n="",rough=.25):
        """tear a ragged hole. n '' = leave whatever the world has there"""
        for k in list(s.g):
            d=math.dist(k,c)
            if d<r*(1-s.r.random()*rough):
                if n=="": s.rm(*k)
                else: s.put(*k,n)
    def rot(s,chance,keep=(),n=""):
        for k in list(s.g):
            if s.g[k][0] not in (AIR,WATER) and k not in s.nbt and s.g[k][0] not in keep and s.r.random()<chance:
                if n=="": s.rm(*k)
                else: s.put(*k,n)
    def swap(s,chance,a,b):
        for k in list(s.g):
            if s.g[k][0]==full(a) and s.r.random()<chance: s.put(*k,b)
    def pipe(s,*pts,n="create:fluid_pipe"):
        path=[]
        for u,v in zip(pts,pts[1:]):
            L=max(abs(v[i]-u[i]) for i in range(3))
            for i in range(L+(1 if v is pts[-1] else 0)): path.append(tuple(u[j]+(v[j]-u[j])//max(L,1)*i for j in range(3)))
        F={(1,0,0):"east",(-1,0,0):"west",(0,1,0):"up",(0,-1,0):"down",(0,0,1):"south",(0,0,-1):"north"}
        for i,q in enumerate(path):
            c=dict.fromkeys(F.values(),"false")
            for o in(path[i-1] if i else None,path[i+1] if i+1<len(path) else None):
                if o: c[F[tuple(o[j]-q[j] for j in range(3))]]="true"
            on=[k for k in c if c[k]=="true"]
            if len(on)==1: c[{"east":"west","west":"east","up":"down","down":"up","north":"south","south":"north"}[on[0]]]="true"
            s.put(*q,n,waterlogged=False,**c)
    def loot(s,x,y,z,table,facing="up",kind="barrel"):
        k=(x,y,z)
        if kind=="barrel": s.put(x,y,z,"minecraft:barrel",facing=facing,open=False)
        else: s.put(x,y,z,"minecraft:chest",facing=facing if facing!="up" else "north",type="single",waterlogged=False)
        s.nbt[k]={"id":"minecraft:"+kind,"LootTable":BS+"chests/"+table}
    def anchor(s,x,y,z,final):
        s.put(x,y,z,"minecraft:jigsaw",orientation="up_north"); s.nbt[(x,y,z)]={"id":"minecraft:jigsaw","name":BS+"anchor","pool":"minecraft:empty","target":"minecraft:empty","final_state":full(final),"joint":"rollable","placement_priority":0,"selection_priority":0}; s.a=(x,y,z)
    def door(s,x,y,z,facing="north",n="minecraft:iron_door",hinge="left"):
        for h,yy in(("lower",y),("upper",y+1)): s.put(x,yy,z,n,facing=facing,half=h,hinge=hinge,open=False,powered=False)
    def chain(s,x,y,z,n,end=None,**p):
        for i in range(n): s.put(x,y-i,z,"minecraft:chain",axis="y",waterlogged=False)
        if end: s.put(x,y-n,z,end,**p)
    def lamp(s,x,y,z,n=2): s.chain(x,y,z,n,"minecraft:lantern",hanging=True,waterlogged=False)
    def rock(s,c,r,dep,mats,top=None,ry=0):
        """a floating island: flat top at c, ragged root below"""
        w1=[s.r.uniform(0,6.28) for _ in range(4)]
        for x in range(-r-2,r+3):
            for z in range(-r-2,r+3):
                a=math.atan2(z,x); rr=r*(1+.10*math.sin(3*a+w1[0])+.08*math.sin(5*a+w1[1])); d=math.hypot(x,z)/rr
                if d<1:
                    t=dep*(1-d**1.6)*(.75+.25*math.sin(x*.5+w1[2])*math.cos(z*.45+w1[3]))+s.r.random()*2+1
                    for y in range(int(t)): s.put(c[0]+x,c[1]-y,c[2]+z,(top or mats) if y==0 else mats)
    def save(s,name):
        import nbtlib; from nbtlib import tag as t
        m=[min(k[i] for k in s.g) for i in range(3)]; M=[max(k[i] for k in s.g) for i in range(3)]
        pal=[];pi={};bl=[]
        for k in sorted(s.g,key=lambda k:(k[1],k[0],k[2])):
            v=s.g[k]
            if v not in pi: pi[v]=len(pal); pal.append(v)
            b={"pos":t.List[t.Int]([t.Int(k[i]-m[i]) for i in range(3)]),"state":t.Int(pi[v])}
            if k in s.nbt: b["nbt"]=t.Compound({a:(t.Int(c) if isinstance(c,int) else t.String(c)) for a,c in s.nbt[k].items()})
            bl.append(t.Compound(b))
        f=nbtlib.File({"DataVersion":t.Int(3955),"size":t.List[t.Int]([t.Int(M[i]-m[i]+1) for i in range(3)]),"palette":t.List[t.Compound]([t.Compound({"Name":t.String(n),**({"Properties":t.Compound({a:t.String(b) for a,b in p})} if p else {})}) for n,p in pal]),"blocks":t.List[t.Compound](bl),"entities":t.List[t.Compound]([])},gzipped=True)
        os.makedirs(D+"structure",exist_ok=True); f.save(D+f"structure/{name}.nbt"); made.append(f"structure/{name}.nbt")
        BUILT[name]=s; INFO[name]={"size":[M[i]-m[i]+1 for i in range(3)],"anchor_up":s.a[1]-m[1],"floor":-m[1],"anchor":[s.a[i]-m[i] for i in range(3)],"blocks":len(bl),"palette":sorted({v[0] for v in pal})}
BUILT={};INFO={}
HP,HG,HL="hull_plating","hull_glass","hull_light"; RP,RG,LM="rust_plating","rust_grille","lost_machine"; VC="vent_crystal"
# ------------------------------------------------------------ the Deep
def pod(s,c,rx,rz,h,door=None,wet=False):
    """a rounded pressure cabin. Dry unless wet. door: 'east' or 'west' side"""
    x0,y0,z0=c
    for x in range(-rx,rx+1):
        for z in range(-rz,rz+1):
            for y in range(0,h+1):
                ex=max(0,abs(x)-(rx-2)); ez=max(0,abs(z)-(rz-2)); ey=max(0,y-(h-2))
                if math.hypot(ex,ez,ey)>2.4: continue
                edge=abs(x)==rx or abs(z)==rz or y in(0,h) or math.hypot(ex,ez,ey)>1.7
                if edge: s.put(x0+x,y0+y,z0+z,HG if 2<=y<=3 and (x+z)%4 in(0,1) and y<h-1 and (abs(x)==rx)!=(abs(z)==rz) else HP)
                else: s.put(x0+x,y0+y,z0+z,WATER if wet else AIR)
    s.put(x0,y0+h,z0,HL)
    for q in((-rx+1,-rz+1),(rx-1,rz-1),(-rx+1,rz-1),(rx-1,-rz+1)):
        for y in range(-4,0): s.put(x0+q[0],y0+y,z0+q[1],"create:industrial_iron_block")
    if door:
        dx=rx if door=="east" else -rx
        s.door(x0+dx,y0+1,z0,facing=door,n="minecraft:copper_door")
def tube(s,x0,x1,z,y,wet=True):
    for x in range(min(x0,x1),max(x0,x1)+1):
        for a in range(-2,3):
            for b in range(0,5):
                e=abs(a)==2 or b in(0,4)
                if e and abs(a)==2 and b in(0,4): continue
                s.put(x,y+b,z+a,(HP if x%5==0 or b==0 else HG) if e else (WATER if wet else AIR))
def debris(s,c,r0,r1,n,mats,y=0):
    for _ in range(n):
        a=s.r.uniform(0,6.28); r=s.r.uniform(r0,r1); s.put(c[0]+math.cos(a)*r,c[1]+y+s.r.choice((0,0,1)),c[2]+math.sin(a)*r,mats)
def mast(s,x,y,z,h):
    for i in range(h): s.put(x,y+i,z,"minecraft:iron_bars",north=False,south=False,east=False,west=False,waterlogged=True) if i%4 else s.put(x,y+i,z,HP)
    s.put(x,y+h,z,HL); s.put(x,y+h+1,z,"minecraft:lightning_rod",facing="up",powered=False,waterlogged=True)
def deep_outpost(seed):
    s=S(seed); c=(0,1,0); r=9
    s.disc((0,0,0),r+1,HP); s.disc((0,1,0),r,lambda x,z,d:HL if (abs(x),abs(z)) in((4,4),(0,7),(7,0)) else "create:industrial_iron_block" if int(d)%4==0 else HP)
    for a in range(8):
        x,z=round(math.cos(a*.785)*(r-1)),round(math.sin(a*.785)*(r-1)); s.box((x,-5,z),(x,-1,z),"create:industrial_iron_block")
    def shell(x,y,z,d):
        if y<=0: return None
        if d>r-.75:
            a=(math.degrees(math.atan2(z,x))+360)%45; rib=min(a,45-a)*math.pi/180*math.hypot(x,z)<.62
            return HP if rib or y in(1,5) or y>r-1 else HG
        return WATER
    s.ball(c,r,shell)
    s.put(0,r+2,0,HL); s.disc((0,r+1,0),2,HP)
    # inside: a round desk, a dead tree in a pot, a bank of lost machines
    for x,z in((-6,-3),(-6,-2),(-6,-1),(-3,-6),(-2,-6)): s.put(x,2,z,"minecraft:smooth_stone"); s.put(x,3,z,"minecraft:tinted_glass")
    s.box((5,2,4),(6,3,5),LM); s.put(5,4,5,"minecraft:lightning_rod",facing="up",powered=False,waterlogged=True)
    s.cyl((0,2,0),2,1,"minecraft:mud_bricks",1); s.put(0,2,0,"minecraft:moss_block"); s.line((0,3,0),(1,6,0),"minecraft:bone_block"); s.line((0,5,0),(-2,7,1),"minecraft:bone_block")
    for q in((1,7,0),(-3,7,1),(0,6,0)): s.put(*q,"minecraft:verdant_froglight")
    s.loot(-4,2,5,"deep_outpost"); s.put(-5,2,4,"create:cardboard_block"); s.put(-3,2,6,HP)
    # the hole that ended the shift
    hx=s.r.choice((6,5)); hz=s.r.choice((-6,-5)); s.bite((hx,5,hz),4.6,WATER)
    # the dry cabin at the end of the tunnel
    tube(s,-r,-r-6,0,1); s.box((-r,2,-1),(-r+1,4,1),WATER)
    pod(s,(-r-12,1,0),5,5,6,"east"); X=-r-12
    s.box((X-3,2,-3),(X-3,2,-2),"minecraft:cyan_wool"); s.put(X-3,2,3,"minecraft:crafting_table"); s.put(X-2,2,3,"minecraft:furnace",facing="north",lit=False); s.loot(X-3,2,1,"deep_wreck"); s.put(X-3,2,0,"minecraft:lectern",facing="east",has_book=False,powered=False)
    s.put(X+1,2,3,"minecraft:potted_fern"); s.put(X+2,2,-3,LM); s.put(X+1,2,-3,"minecraft:cauldron"); s.put(X,2,-3,"minecraft:bookshelf"); s.put(X,3,-3,"minecraft:bookshelf"); s.lamp(X-1,5,0,1)
    s.pipe((X+4,7,2),(X+9,7,2),(X+9,2,2),(X+9,2,5),(X+9,0,5)); mast(s,-3,2,11,10); s.box((-4,0,10),(-2,1,12),HP)
    debris(s,(3,1,-3),10,15,26,(HP,HG,RP,"create:industrial_iron_block")); s.rot(.02,keep=(full(HP),))
    s.anchor(0,0,0,HP); return s
def deep_lab(seed):
    s=S(seed); R0=12
    # floor plate and the well: Revision 5 pushed the sea through the middle of a sun
    s.disc((0,0,0),R0+1,HP); s.disc((0,1,0),R0,lambda x,z,d:"minecraft:dark_prismarine" if d<5 else HL if abs(d-10)<.6 and (x*3+z)%7==0 else "create:industrial_iron_block" if int(d)==8 else HP)
    for y in range(-6,1): s.disc((0,y,0),5,lambda x,z,d:HP if d>4 else WATER)
    def shell(x,y,z,d):
        if y<=0: return None
        if d>R0-.8:
            a=(math.degrees(math.atan2(z,x))+360)%30; return HP if min(a,30-a)*math.pi/180*math.hypot(x,z)<.6 or y in(1,6,7) or y>R0-2 else HG
        return WATER
    s.ball((0,1,0),R0,shell)
    # the ring
    for i in range(0,360,3):
        a=math.radians(i); cx,cz=math.cos(a)*7.5,math.sin(a)*7.5
        if 200<i<245: continue
        for u in range(-2,3):
            for v in range(-2,3):
                q=math.hypot(u,v)
                if q<=2.3: s.put(cx+math.cos(a)*u,5+v,cz+math.sin(a)*u,("minecraft:copper_block" if (i//15)%2 else "minecraft:cut_copper") if q>1.4 else (VC if i%30==0 else "minecraft:sea_lantern"))
    for i in range(0,360,45):
        a=math.radians(i); s.line((math.cos(a)*7.5,2,math.sin(a)*7.5),(math.cos(a)*7.5,3,math.sin(a)*7.5),HP)
    s.line((0,-4,0),(0,9,0),"minecraft:prismarine_wall",waterlogged=True,up=True,north="none",south="none",east="none",west="none"); s.ball((0,5,0),1.6,lambda x,y,z,d:VC)
    for a in range(4): s.line((0,9,0),(round(math.cos(a*1.57)*6),10,round(math.sin(a*1.57)*6)),"minecraft:copper_block")
    # west: dry laboratory. east: dry bunks. south: flooded pump hall
    tube(s,-R0,-R0-6,0,1); tube(s,R0,R0+6,0,1)
    for sx in(-1,1): s.box((sx*R0,2,-1),(sx*(R0-1),4,1),WATER)
    X=-R0-14; pod(s,(X,1,0),7,7,7,"east")
    s.box((X-5,2,-5),(X-1,2,-5),"minecraft:smooth_stone"); s.put(X-4,3,-5,"minecraft:brewing_stand",has_bottle_0=True,has_bottle_1=False,has_bottle_2=True); s.put(X-2,3,-5,VC); s.put(X-1,3,-5,"minecraft:tinted_glass")
    s.box((X-5,2,4),(X-5,4,5),"minecraft:bookshelf"); s.box((X-4,2,5),(X-2,3,5),LM); s.put(X-5,2,0,"minecraft:lectern",facing="east",has_book=False,powered=False)
    s.loot(X-5,2,2,"deep_lab",facing="east",kind="chest"); s.loot(X+2,2,5,"deep_outpost"); s.box((X-1,1,-1),(X+1,1,1),"minecraft:tinted_glass"); s.put(X,1,0,HL)
    for q in((X-3,-2),(X+3,3)): s.lamp(q[0],7,q[1],2)
    s.box((X+4,2,-5),(X+4,4,-5),"minecraft:copper_grate",waterlogged=False)
    X=R0+13; pod(s,(X,1,0),6,6,6,"west")
    for z in(-4,-2,2,4): s.put(X+4,2,z,"minecraft:light_blue_wool"); s.put(X+3,2,z,"minecraft:white_wool"); s.put(X+4,4,z,HP) if abs(z)==4 else None
    s.loot(X,2,4,"deep_outpost"); s.put(X-1,2,4,"minecraft:crafting_table"); s.put(X-2,2,-4,"minecraft:smoker",facing="south",lit=False); s.put(X-1,2,-4,"minecraft:cauldron"); s.put(X+1,2,-4,"minecraft:jukebox",has_record=False); s.put(X,2,-4,"minecraft:note_block"); s.lamp(X,6,0,1); s.put(X+4,2,0,"minecraft:flower_pot")
    for z in range(R0-1,R0+7):                                       # south gallery
        for a in range(-2,3):
            for b in range(0,5):
                e=abs(a)==2 or b in(0,4)
                if not(abs(a)==2 and b in(0,4)): s.put(a,1+b,z,(HP if z%4==0 or b==0 else HG) if e else WATER)
    Z=R0+13; s.box((-9,0,Z-6),(9,0,Z+6),HP);
    for x in range(-9,10):
        for z in range(Z-6,Z+7):
            for y in range(1,8):
                e=abs(x)==9 or z in(Z-6,Z+6) or y==7
                s.put(x,y,z,(HP if y in(1,7) or x%6==0 or z in(Z,) else HG if y in(3,4,5) else "create:industrial_iron_block") if e else WATER)
    s.box((-1,2,Z-6),(1,4,Z-6),WATER)
    for x in(-6,-2,2,6):
        s.cyl((x,1,Z+2),1,5,lambda a,y,b,d:"minecraft:copper_block" if y%2 else "minecraft:cut_copper"); s.put(x,6,Z+2,HL); s.pipe((x,3,Z),(x,3,Z-3),(x+1,3,Z-3)); s.put(x,3,Z-4,LM)
    s.loot(8,2,Z-4,"deep_outpost"); s.put(-8,2,Z-4,LM)
    # what the sea did
    s.bite((8,8,-9),6,WATER); s.bite((-7,5,Z+6),4.5,WATER); s.bite((3,11,3),3.2,WATER)
    mast(s,-9,2,-13,13); s.box((-10,0,-14),(-8,1,-12),HP); debris(s,(4,1,-6),12,19,44,(HP,HG,HP,"minecraft:copper_block","create:industrial_iron_block"))
    for x in(-9,9):
        for z in(Z-6,Z+6): s.box((x,-6,z),(x,-1,z),"create:industrial_iron_block")
    s.anchor(0,-6,0,"minecraft:dark_prismarine"); return s
def deep_relay(seed):
    s=S(seed); s.box((-4,0,-4),(4,0,4),HP); s.box((-3,1,-3),(3,1,3),HP)
    H=s.r.choice((22,27)); lean=s.r.uniform(-.10,.10)
    for y in range(2,H):
        w=max(1,round(3-y/9)); o=round((y-6)*lean) if y>12 else 0
        for x in(-w,w):
            for z in(-w,w): s.put(x+o,y,z,"create:industrial_iron_block")
        if y%5==0:
            for i in range(-w,w+1):
                for q in((i,-w),(i,w),(-w,i),(w,i)): s.put(q[0]+o,y,q[1],"create:weathered_iron_block")
        elif y%5 in(2,3): s.put((w if y%2 else -w)+o,y,0,"minecraft:chain",axis="y",waterlogged=True)
        if y%10==6: s.put(o,y,0,HL)
    o=round((H-6)*lean); s.disc((o,H,0),4,lambda x,z,d:HP if d>3 or x==0 or z==0 else HG); s.put(o,H+1,0,HL); s.put(o,H+2,0,"minecraft:lightning_rod",facing="up",powered=False,waterlogged=True)
    for a in(1,-1):                                                 # the cables it was holding
        P=[(o+a*4,H-1,0),(o+a*9,H-9,a*2),(a*14,H-16,a*3),(a*18,1,a*5),(a*19,-3,a*5)]
        for u,v in zip(P,P[1:]): s.line(u,v,"minecraft:dried_kelp_block")
    s.loot(2,2,-2,"deep_wreck"); s.box((-2,2,1),(-1,3,2),LM); debris(s,(0,1,0),5,11,14,(HP,RP,"create:weathered_iron_block")); s.bite((-3,H//2,3),2.2)
    s.anchor(0,0,0,HP); return s
def bones(s,L,rib,curve,skull,gap,mat="minecraft:bone_block"):
    """a skeleton along x, nose at +x"""
    P=[]
    for i in range(L+1):
        t=i/L; P.append((i-L/2,rib*.95*math.sin(math.pi*min(1,t*1.12+.02))**.7+1.5+(1.5*math.sin(t*5) if L>50 else 0),curve*math.sin(t*4.2)))
    for i in range(L):
        s.line(P[i],P[i+1],mat,1 if L>50 and .2<i/L<.9 else 0,axis="x")
        if i%3==0: s.put(P[i][0],P[i][1]+(2 if L>50 else 1),P[i][2],mat,axis="y")
    for i in range(int(L*.30),int(L*.86),gap):
        t=(i/L-.30)/.56; r=rib*(.45+.55*math.sin(math.pi*(t*.8+.12))); x,y,z=P[i]; br=s.r.random()<.22
        m=max(26,int(r*4))                                          # points along a rib: enough that a big one has no gaps
        for sd in(-1,1):
            stop=s.r.uniform(.4,.7) if br and sd==s.r.choice((-1,1)) else 1
            for k in range(int(m*stop)):
                a=k/(m-1)*2.75; s.put(x-1.6*math.sin(a)*(1 if L>50 else .4),y-r*(1-math.cos(a))*.58,z+sd*r*math.sin(a)*.95,mat,axis="y" if .7<a<2.2 else "z")
    n=P[-1]; sk=skull
    for x in range(0,int(sk*1.7)):
        f=x/(sk*1.7); h=sk*.52*(1-f)**.55+.6; wz=sk*.46*(1-f**1.8)+.8
        for z in range(-math.ceil(wz),math.ceil(wz)+1):
            for y in range(-math.ceil(h),math.ceil(h)+1):
                q=(z/wz)**2+(y/h)**2
                if .5<q<=1.05: s.put(n[0]+x,n[1]-1+y,n[2]+z,mat,axis="x")
        for sd in(-1,1): s.put(n[0]+x,n[1]-1-h-1.5,n[2]+sd*wz*.85,mat,axis="x")              # lower jaw
    for sd in(-1,1):
        e=(n[0]+sk*.35,n[1]-1+sk*.12,n[2]+sd*sk*.40)
        s.ball([round(v) for v in e],max(1,sk*.14),lambda x,y,z,d:WATER)
    return P
def whale_fall(seed):
    s=S(seed); P=bones(s,30,6,1.5,6,3)
    s.disc((2,0,0),9,lambda x,z,d:("minecraft:sand","minecraft:gravel","minecraft:mud")[s.r.randrange(3)] if s.r.random()<.75 else None)
    glow=("minecraft:shroomlight","minecraft:ochre_froglight","minecraft:pearlescent_froglight")
    for _ in range(18):
        x,z=s.r.randint(-13,14),s.r.randint(-6,6); s.put(x,1,z,s.r.choice(("minecraft:sea_pickle","minecraft:tube_coral","minecraft:horn_coral")),waterlogged=True) if s.get(x,1,z) is None else None
    for i in range(6): p=s.r.choice(P[6:26]); s.put(p[0],p[1]+1,p[2],glow)
    s.put(3,0,0,"nodule_ore"); s.put(4,0,1,"nodule_ore"); s.put(1,0,-2,VC); s.put(1,1,-2,VC)
    s.box((-4,1,-8),(-3,1,-8),HP); s.loot(-3,2,-8,"deep_wreck"); s.put(-4,2,-8,HL)
    s.anchor(0,0,0,"minecraft:sand"); return s
def smoker_garden(seed):
    s=S(seed); s.disc((0,0,0),13,lambda x,z,d:s.r.choice(("minecraft:blackstone","minecraft:basalt","minecraft:gilded_blackstone","minecraft:blackstone","nodule_ore")) if d<11+s.r.random()*2 else None)
    for i,(x,z,h,r) in enumerate(((0,0,19,3.6),(-7,3,13,2.6),(6,-5,15,2.8),(4,7,9,2.2),(-5,-7,10,2.3),(9,3,6,1.8),(-9,-3,5,1.6))):
        ox=s.r.uniform(-.12,.12); oz=s.r.uniform(-.12,.12)
        for y in range(h):
            rr=r*(1-y/h)**.6+.8+(.5 if y%5==0 else 0); s.disc((round(x+ox*y),1+y,round(z+oz*y)),rr,lambda a,b,d:("minecraft:magma_block" if d<rr-2.2 else "minecraft:shroomlight" if s.r.random()<.03 else s.r.choice(("minecraft:basalt","minecraft:blackstone","minecraft:smooth_basalt","minecraft:basalt"))))
        t=(round(x+ox*h),1+h,round(z+oz*h)); s.put(*t,"minecraft:basalt")
        for k in range(5): a=s.r.uniform(0,6.28); s.put(t[0]+math.cos(a)*1.3,t[1]-s.r.randint(0,2),t[2]+math.sin(a)*1.3,VC)
        for k in range(h//2): a=s.r.uniform(0,6.28); y=s.r.randint(1,max(1,h-3)); s.put(x+ox*y+math.cos(a)*(r*(1-y/h)**.6+1.7),y,z+oz*y+math.sin(a)*(r*(1-y/h)**.6+1.7),s.r.choice(("minecraft:red_nether_bricks","minecraft:shroomlight",VC,"minecraft:dead_fire_coral_block","minecraft:fire_coral_block")))
    for _ in range(30): a=s.r.uniform(0,6.28); r=s.r.uniform(4,12); s.put(math.cos(a)*r,1,math.sin(a)*r,s.r.choice(("minecraft:fire_coral","minecraft:sea_pickle","minecraft:bubble_coral")),waterlogged=True) if s.get(math.cos(a)*r,1,math.sin(a)*r) is None and s.get(math.cos(a)*r,0,math.sin(a)*r) else None
    if known("smoker_vent"):
        for q in((-3,8),(-10,6),(3,-10)): s.disc((q[0],0,q[1]),1,"minecraft:blackstone"); s.put(q[0],1,q[1],"smoker_vent")
    s.box((10,1,-9),(12,1,-7),HP); s.put(11,2,-8,HP); s.put(11,3,-8,HL); s.loot(12,2,-9,"deep_outpost"); s.anchor(0,0,0,"minecraft:magma_block"); return s
def leviathan(seed):
    s=S(seed); L=74; P=bones(s,L,14,6,13,4)
    s.disc((4,0,0),24,lambda x,z,d:s.r.choice(("minecraft:mud","minecraft:gravel","minecraft:soul_soil","minecraft:gravel")) if s.r.random()<.9-d/40 else None)
    for i in(14,20,26): p=P[i]; [s.line((p[0],p[1],p[2]),(p[0]-7,p[1]-7,p[2]+sd*12),"minecraft:bone_block",axis="z") for sd in(-1,1)] if i==20 else None
    # its heart never quite stopped
    h=(8,9,2); s.ball(h,4,lambda x,y,z,d:s.r.choice((VC,VC,"minecraft:crying_obsidian","minecraft:sea_lantern")) if d>1.5 else "minecraft:pearlescent_froglight")
    for _ in range(9): a=s.r.uniform(0,6.28);e=s.r.uniform(-1,1); s.bolt((h[0]+math.cos(a)*4,h[1]+e*3,h[2]+math.sin(a)*4),(h[0]+math.cos(a)*10,h[1]+e*7,h[2]+math.sin(a)*9),(VC,"minecraft:crying_obsidian","minecraft:purple_stained_glass"),1.2,4)
    n=P[-1]
    for sd in(-1,1): s.ball((round(n[0]+4.5),round(n[1]+.6),round(n[2]+sd*5.2)),1.4,lambda x,y,z,d:"minecraft:verdant_froglight")
    # somebody moved in: a camp hung from the ribs
    pod(s,(-6,1,-1),5,4,5,"east"); s.loot(-9,2,1,"deep_leviathan",facing="east",kind="chest"); s.loot(-9,2,-2,"deep_outpost"); s.put(-9,2,0,"minecraft:lectern",facing="east",has_book=False,powered=False); s.put(-5,2,2,"minecraft:crafting_table"); s.put(-6,2,2,LM); s.lamp(-6,5,0,1)
    for x in range(0,24): s.box((x,1,-1),(x,1,1),HP if x%3 else "create:industrial_iron_block") if s.r.random()<.85 else None; s.put(x,1,0,HL) if x%8==3 else None
    s.loot(20,2,1,"deep_outpost"); s.box((21,2,0),(21,3,0),LM); s.pipe((-1,3,-3),(4,3,-3),(4,7,-3),(4,7,0))
    for _ in range(40): x,z=s.r.randint(-30,34),s.r.randint(-15,15); s.put(x,1,z,s.r.choice(("minecraft:sea_pickle","minecraft:tube_coral","minecraft:brain_coral")),waterlogged=True) if s.get(x,0,z) and s.get(x,1,z) is None else None
    s.anchor(0,0,0,"minecraft:soul_soil"); return s
# ------------------------------------------------------------ the Underworks
BR=("works_brick","works_brick","minecraft:deepslate_bricks","minecraft:cracked_deepslate_bricks"); IR="create:industrial_iron_block"; CU=("minecraft:copper_block","minecraft:cut_copper")
def machine(s,x,y,z,k=0):
    """one dead machine, five flavours"""
    k=k%5
    if k==0: s.box((x-1,y,z-1),(x+1,y+1,z+1),LM); s.box((x,y+2,z),(x,y+4,z),"minecraft:cut_copper"); s.put(x,y+5,z,"minecraft:copper_grate",waterlogged=False); s.put(x+1,y+2,z,"minecraft:lever",face="floor",facing="north",powered=False)
    elif k==1: s.cyl((x,y,z),1.3,4,lambda a,h,b,d:RP if h in(0,3) else "minecraft:cut_copper"); s.put(x,y+4,z,RG); s.put(x+2,y,z,LM)
    elif k==2: s.box((x-1,y,z),(x+1,y,z+1),IR); s.put(x,y+1,z,"create:flywheel",axis="z") ; s.put(x-1,y+1,z+1,LM); s.put(x+1,y+1,z+1,LM)
    elif k==3: s.box((x-1,y,z-1),(x+1,y,z+1),RG); s.box((x-1,y+1,z-1),(x-1,y+3,z+1),LM); s.put(x+1,y+1,z,"minecraft:anvil",facing="north"); s.put(x,y+3,z,LM); s.chain(x+1,y+4,z,2)
    else: s.box((x-1,y,z-1),(x+1,y+2,z+1),RP); s.put(x-1,y+1,z,"minecraft:blast_furnace",facing="west",lit=False); s.box((x,y+3,z),(x,y+5,z),"minecraft:brick_wall",up=True,north="none",south="none",east="none",west="none",waterlogged=False); s.put(x,y+1,z,"minecraft:magma_block")
def under_hall(seed):
    s=S(seed); W,L,H=9,18,13
    for x in range(-L,L+1):
        for z in range(-W,W+1):
            s.put(x,0,z,"minecraft:polished_deepslate" if abs(z)<2 else RG if (x%9==0 and abs(z)<7) else s.r.choice(("minecraft:deepslate_tiles","minecraft:deepslate_tiles","minecraft:cracked_deepslate_tiles",RP)))
            s.put(x,-1,z,"minecraft:cobbled_deepslate"); s.box((x,1,z),(x,H-1+(3-abs(z)//3),z),AIR)
    for x in range(-L,L+1):
        for sd in(-W,W):
            pil=x%6==0
            for y in range(1,H): s.put(x,y,sd,RP if pil else "create:weathered_iron_window" if 5<=y<=9 and x%6 in(2,3,4) else BR)
            if pil: s.box((x,0,sd+(1 if sd>0 else -1)),(x,4,sd+(1 if sd>0 else -1)),RP)
        for z in range(-W,W+1):                                      # shallow pitched roof on trusses
            y=H+3-abs(z)//3; s.put(x,y,z,RG if abs(z)<=1 and x%6 in(2,3,4) else RP)
            if x%6==0: s.put(x,H-1,z,IR); s.put(x,y-1,z,IR); 
            if x%6==0 and z%3==0: s.line((x,H-1,z),(x,y-1,z),IR)
    for z in range(-W,W+1):
        for sd in(-L,L):
            for y in range(1,H+4-abs(z)//3): s.put(sd,y,z,RP if abs(z) in(3,W) else BR)
    for sd in(-L,L): s.box((sd,1,-2),(sd,5,2),AIR); s.box((sd,6,-3),(sd,6,3),"hazard_plating")
    # two rows of machines, a crane, a gantry
    for i,x in enumerate(range(-14,15,7)): machine(s,x,1,-5,i+seed); machine(s,x+1,1,5,i+2+seed)
    s.line((-L+1,1,0),(L-1,1,0),"minecraft:rail",shape="east_west",waterlogged=False)
    for x in range(-L+1,L): s.put(x,7,-W+1,RG); s.put(x,7,-W+2,RG); s.put(x,8,-W+2,"minecraft:iron_bars",east=True,west=True,north=False,south=False,waterlogged=False) if x%7 else None
    for y in range(1,8): s.put(-L+2,y,-W+3,"minecraft:ladder",facing="south",waterlogged=False); s.put(-L+2,y,-W+2,RP)
    cx=s.r.choice((-6,6)); s.box((cx,H-2,-W+1),(cx+1,H-2,W-1),"hazard_plating"); s.chain(cx,H-3,0,5); s.box((cx-1,H-9,-1),(cx+1,H-8,1),LM)
    s.box((L-6,1,3),(L-1,5,W-1),AIR); s.box((L-6,1,3),(L-1,4,3),BR); s.box((L-6,1,3),(L-6,4,W-1),BR); s.box((L-6,5,3),(L-1,5,W-1),RP); s.box((L-5,3,3),(L-3,3,3),"minecraft:glass_pane",east=True,west=True,north=False,south=False,waterlogged=False)
    s.door(L-6,1,5,facing="west"); s.box((L-6,1,5),(L-6,2,5),AIR); s.loot(L-2,1,7,"under_wreck"); s.put(L-3,1,7,"minecraft:crafting_table"); s.put(L-2,1,5,"minecraft:lectern",facing="west",has_book=False,powered=False); s.put(L-4,1,7,"minecraft:bookshelf"); s.lamp(L-3,4,6,1)
    s.loot(-L+3,1,W-2,"under_hall"); s.loot(-L+6,8,-W+1,"under_hall")
    s.pipe((-L+1,10,W-1),(4,10,W-1),(4,3,W-1),(4,3,W-2)); s.pipe((-L+1,11,W-1),(9,11,W-1),(9,6,W-1),(9,6,W-2))
    for x in range(-15,16,6): s.lamp(x,H-2,0 if x%4 else 3,s.r.randint(2,4)) if s.r.random()<.7 else None
    for x in(-9,3,15): s.put(x,4,-W+1,"works_lamp")
    # half the roof came down
    bx=s.r.choice((-9,8)); s.bite((bx,H+2,s.r.choice((-4,4))),6.5,AIR); s.bite((s.r.choice((-L,L)),7,-W),4.5)
    for _ in range(70):
        a=s.r.uniform(0,6.28); r=s.r.uniform(0,6); x,z=round(bx+math.cos(a)*r),round(math.sin(a)*r)
        for y in range(1,2+int(max(0,3-r*.6)*s.r.random()*1.3)): s.put(x,y,z,s.r.choice((RP,RP,RG,IR,"minecraft:cobbled_deepslate"))) if s.get(x,y,z) in(AIR,"minecraft:rail") else None
    s.swap(.05,"works_brick","minecraft:cobbled_deepslate"); s.anchor(0,-1,0,"minecraft:cobbled_deepslate"); return s
def under_boiler(seed):
    s=S(seed); R0=15; H=15
    def octo(x,z): return max(abs(x),abs(z),(abs(x)+abs(z))*.72)
    for x in range(-R0,R0+1):
        for z in range(-R0,R0+1):
            o=octo(x,z)
            if o>R0+.4: continue
            wall=o>R0-1
            s.put(x,0,z,BR if wall else RG if 5.5<o<7 else "minecraft:polished_blackstone_bricks" if int(o)%3 else "minecraft:cracked_polished_blackstone_bricks")
            for y in range(1,H): s.put(x,y,z,(RP if (x%5==0 and z%5==0) or y in(1,8) else "minecraft:orange_stained_glass" if 4<=y<=6 and (x+z)%5 in(1,2) else BR) if wall else AIR)
            top=H+int((R0-o)*.45); s.put(x,top,z,RP if int(o)%4 else IR)
            for y in range(H,top): s.put(x,y,z,AIR if not wall else BR)
            # the shaft: straight down, then regret
            for y in range(-9,0): s.put(x,y,z,(BR if o>4.2 else "minecraft:lava" if y<-6 else AIR) if o<=5.4 else None)
            if o<=5: s.put(x,0,z,AIR if o<4.3 else "hazard_plating")
            if o<=5.4: s.put(x,-10,z,"minecraft:magma_block")
    for i in range(0,360,45):                                        # Revision 3: a sun fed from below, hung over the hole
        a=math.radians(i); s.line((math.cos(a)*5,1,math.sin(a)*5),(math.cos(a)*4,9,math.sin(a)*4),CU); 
    for i in range(0,360,6):
        a=math.radians(i)
        if 100<i<150: continue
        s.line((math.cos(a)*4.6,8,math.sin(a)*4.6),(math.cos(a)*4.6,10,math.sin(a)*4.6),(CU if i%36 else "minecraft:shroomlight"))
    s.ball((0,9,0),2,lambda x,y,z,d:s.r.choice(("minecraft:magma_block","minecraft:crying_obsidian","minecraft:shroomlight")) if d>.9 else "minecraft:glowstone"); s.chain(0,20,0,9)
    for i,(x,z) in enumerate(((9,9),(-9,9),(-9,-9),(9,-9))):         # four boilers
        s.cyl((x,1,z),2.6,8,lambda a,y,b,d:(RP if y in(0,4,7) else CU) if d>1.6 or y in(0,7) else AIR); s.ball((x,9,z),2.6,lambda a,y,b,d:"minecraft:cut_copper" if y>=0 else None)
        s.put(x-int(math.copysign(3,x)),2,z,"minecraft:blast_furnace",facing="west" if x>0 else "east",lit=i%2==0); sx=int(math.copysign(1,x)); s.pipe((x,6,z-3*int(math.copysign(1,z))),(x,6,int(math.copysign(3,z))),(5*sx,6,int(math.copysign(3,z))),(5*sx,2,int(math.copysign(3,z))))
        s.put(x,12,z,RG); s.line((x,13,z),(x,16,z),"minecraft:cut_copper")
    s.bite((9,6,9),3,AIR)
    # gallery ring and stairs
    for x in range(-R0+1,R0):
        for z in range(-R0+1,R0):
            o=octo(x,z)
            if R0-3.2<o<=R0-1 and s.r.random()<.93: s.put(x,8,z,RG)
    for y in range(1,9): s.put(0,y,R0-2,"minecraft:ladder",facing="north",waterlogged=False); s.put(0,y,R0-1,RP)
    for sd in(-1,1): s.box((sd*R0,1,-1),(sd*(R0-1),4,1),AIR); s.box((sd*R0,5,-2),(sd*R0,5,2),"hazard_plating")
    # control room behind glass
    s.box((-4,1,-R0+1),(4,5,-R0+5),AIR); s.box((-4,5,-R0+1),(4,5,-R0+5),RP); s.box((-4,1,-R0+5),(4,4,-R0+5),BR); s.box((-3,3,-R0+5),(1,3,-R0+5),"minecraft:orange_stained_glass"); s.box((3,1,-R0+5),(3,2,-R0+5),AIR); s.box((-4,1,-R0+2),(-4,4,-R0+4),BR); s.box((4,1,-R0+2),(4,4,-R0+4),BR)
    s.box((-3,1,-R0+4),(1,1,-R0+4),IR); [s.put(x,2,-R0+4,"minecraft:lever",face="floor",facing="north",powered=x%2==0) for x in range(-3,2)]
    s.loot(-2,1,-R0+2,"under_boiler",facing="south",kind="chest"); s.loot(3,1,-R0+2,"under_hall"); s.put(0,1,-R0+2,"minecraft:lectern",facing="south",has_book=False,powered=False); s.lamp(0,4,-R0+3,1); s.put(-3,1,-R0+2,LM)
    for q in((11,0),(-11,0),(0,11)): s.lamp(q[0],14,q[1],5)
    s.rot(.012,keep=(LM,)); s.anchor(0,-10,0,"minecraft:magma_block"); return s
def under_lift(seed):
    s=S(seed); H=46
    for y in range(-2,H):
        gone=y>H-14 and s.r.random()<(y-H+14)/16
        for x in range(-4,5):
            for z in range(-4,5):
                e=max(abs(x),abs(z))
                if e==4: s.put(x,y,z,None if gone and s.r.random()<.8 else IR if abs(x)==4 and abs(z)==4 else RP if y%8==0 else "create:weathered_iron_window" if y%8 in(3,4,5) and abs(x)!=abs(z) and (x*z)%4==0 else BR)
                else: s.put(x,y,z,"minecraft:deepslate_tiles" if y==-2 else AIR)
        if y>=0: [s.put(x,y,z,"minecraft:iron_bars",north=False,south=False,east=False,west=False,waterlogged=False) for x,z in((-3,0),(3,0))]; s.put(0,y,-3,"minecraft:ladder",facing="south",waterlogged=False) if y%17 not in(5,6) else None
    # the cage stopped between floors
    c=s.r.choice((9,14)); s.box((-2,c,-2),(2,c,2),RG); s.box((-2,c+5,-2),(2,c+5,2),RP)
    for x in(-2,2):
        for z in(-2,2): s.box((x,c+1,z),(x,c+4,z),IR)
    s.chain(0,H-2,0,H-c-7); s.lamp(1,c+4,1,1); s.loot(-1,c+1,-1,"under_wreck"); s.put(1,c+1,-1,LM)
    s.box((-1,-1,4),(1,2,4),AIR); s.box((-2,3,4),(2,3,4),"hazard_plating"); s.box((4,-1,-1),(4,1,1),AIR); s.loot(-3,-1,3,"under_hall"); s.put(3,-1,3,LM); s.put(3,-1,2,LM)
    s.disc((0,-3,0),7,lambda x,z,d:"minecraft:cobbled_deepslate" if s.r.random()<1.4-d/7 else None); s.anchor(0,-3,0,"minecraft:cobbled_deepslate"); return s
def under_cathedral(seed):
    s=S(seed); W,L,H=12,27,25
    for x in range(-L,L+1):
        for z in range(-W,W+1):
            s.put(x,-1,z,"minecraft:cobbled_deepslate"); s.put(x,0,z,"minecraft:magma_block" if abs(z)==4 and x%4 else "minecraft:polished_blackstone" if abs(z)<4 and (x+z)%2 else "minecraft:deepslate_tiles")
            arch=H-int((abs(z)/W)**2.2*9); s.box((x,1,z),(x,arch-1,z),AIR); s.put(x,arch,z,RP if x%6 else IR)
            if x%6==0: s.put(x,arch-1,z,IR)
        for sd in(-W,W):
            for y in range(1,H-8):
                k=(x+300)%6; s.put(x,y,sd,IR if k==0 else ("minecraft:orange_stained_glass" if (y+k)%3 else "minecraft:yellow_stained_glass") if 4<=y<=12-abs(k-3) and k in(2,3,4) else BR)
    for x in range(-24,20,6):                                        # columns that were turbines first
        for z in(-7,7):
            for y in range(1,17): s.disc((x,y,z),1.3 if y in(1,2,15,16) else 0.9,CU if y%5 else RP); 
            s.put(x,17,z,"minecraft:shroomlight")
            for q in((1,0),(-1,0),(0,1),(0,-1)): s.put(x+q[0]*2,14,z+q[1]*2,RG)
    for z in range(-W,W+1):
        for y in range(1,H-int((abs(z)/W)**2.2*9)):
            s.put(L,y,z,BR); d=math.hypot(z,y-13); s.put(-L,y,z,("minecraft:red_stained_glass" if d<2 else "minecraft:orange_stained_glass" if int(d*2+math.atan2(y-13,z)*2)%3 else "minecraft:yellow_stained_glass") if d<6 else IR if d<7 else BR)
    s.box((-L,1,-2),(-L,6,2),AIR)
    for z in range(-9,10):                                           # the organ. It ran on steam, and still would
        h=20-int(abs(z)*1.1)+(z%2); x=L-2-(abs(z)%3==0)
        s.line((x,3,z),(x,h,z),"minecraft:cut_copper" if z%2 else "minecraft:copper_block"); s.put(x,h+1,z,"minecraft:copper_grate",waterlogged=False)
    s.box((L-5,1,-9),(L-1,2,9),"minecraft:polished_blackstone_bricks"); s.box((L-7,1,-5),(L-6,1,5),"minecraft:polished_blackstone_bricks"); s.box((L-5,3,-1),(L-4,4,1),LM); s.put(L-5,5,0,"minecraft:shroomlight"); s.box((L-5,3,-3),(L-5,3,3),"minecraft:note_block"); s.box((L-5,3,-1),(L-5,4,1),LM)
    for x in range(-20,16,4):
        for sd in(-1,1): s.box((x,1,sd*2),(x,1,sd*3),"create:railway_casing") if s.r.random()<.75 else None
    s.loot(L-4,3,5,"under_cathedral",facing="west",kind="chest"); s.loot(L-4,3,-5,"under_hall"); s.loot(-24,1,-10,"under_hall")
    for x in range(-18,19,9): s.chain(x,H-2,0,7); s.disc((x,H-9,0),2,lambda a,b,d:"minecraft:shroomlight" if (a+b)%2 and d>1 else RG)
    s.bite((-9,H-1,6),6.5,AIR); s.bite((7,9,-W),4.5); s.rot(.015,keep=(LM,)); debris(s,(-9,1,5),0,6,40,(RP,RP,IR,"works_brick"))
    s.anchor(0,-1,0,"minecraft:cobbled_deepslate"); return s
def sleeping_turbine(seed):
    """67 long, 45 across. It is not off. It is asleep."""
    s=S(seed); L=33; R0=22
    prof=lambda x:R0-(6*(max(0,abs(x)-20)/13)**1.6)-(3 if x>14 else 0)
    for x in range(-L,L+1):                                          # casing: lower half whole, upper half torn open
        r=prof(x)
        for y in range(-math.ceil(r)-1,math.ceil(r)+2):
            for z in range(-math.ceil(r)-1,math.ceil(r)+2):
                d=math.hypot(y,z)
                if d>r+.4: continue
                if d>r-1.6:
                    a=math.degrees(math.atan2(y,z)); op=y>3 and abs(a-90-14*math.sin(x*.21))<44+9*math.sin(x*.5) and not x%11==0
                    if op: continue
                    s.put(x,y,z,IR if x%11==0 else RG if x%11 in(4,5,6) and abs(y)<4 else s.r.choice((RP,RP,RP,"create:weathered_iron_block",IR)))
                elif y<r: s.put(x,y,z,AIR) if y<4 else None
    s.line((-L-2,0,0),(L+2,0,0),RP,3); s.line((-L-2,0,0),(L+2,0,0),"minecraft:shroomlight",1)
    for x in range(-L,L,6): s.ball((x,0,0),4,lambda a,b,c,d:"minecraft:magma_block" if (b+c)%3==0 and d>3 else RP if abs(a)<2 else None)
    for i,x in enumerate(range(-24,26,8)):                           # rotor discs
        R1=prof(x)-3.5; n=14
        for b in range(n):
            a=b*6.2832/n+i*.19
            if s.r.random()<.10: continue
            stop=R1*(s.r.uniform(.5,.8) if s.r.random()<.12 else 1)
            for q in range(4*2,int(stop*2)):
                q/=2; tw=(q/R1)*1.7
                for u in range(-1,2): s.put(x+u,math.sin(a+u*tw*.10)*q,math.cos(a+u*tw*.10)*q,(IR if q>stop-1.2 else CU if q<7 else RP))
        s.disc_yz(x,R1,1.0,lambda:s.r.random()<.9)
    for x in range(-L,L+1):                                          # a walkway along the belly, lit by whoever comes to listen
        for z in range(-2,3): s.put(x,-15,z,RG if s.r.random()<.94 else AIR); s.box((x,-14,z),(x,-12,z),AIR)
        if x%8==0: s.put(x,-15,0,"works_lamp"); s.put(x,-15,-3,IR); s.put(x,-15,3,IR)
    s.box((-L-6,-18,-7),(-L-1,-9,7),RP); s.box((-L-5,-14,-6),(-L-2,-10,6),AIR); s.box((-L-5,-15,-6),(-L-2,-15,6),"minecraft:deepslate_tiles"); s.box((-L-1,-14,-1),(-L-1,-12,1),AIR); s.box((-L-6,-12,-5),(-L-6,-11,5),"minecraft:orange_stained_glass"); s.box((-L-6,-14,-1),(-L-6,-12,1),AIR)
    s.loot(-L-4,-14,5,"under_turbine",facing="north",kind="chest"); s.loot(-L-2,-14,-5,"under_hall"); s.box((-L-5,-14,3),(-L-5,-13,4),LM); s.put(-L-3,-14,-5,"minecraft:lectern",facing="south",has_book=False,powered=False); s.lamp(-L-3,-10,0,1); s.loot(L-2,-14,1,"under_hall")
    s.box((-L-4,-14,-6),(-L-4,-14,-6),"minecraft:light_gray_wool"); s.put(-L-5,-14,-6,"minecraft:light_gray_wool")
    s.anchor(0,-R0,0,RP); return s
def disc_yz(s,x,r,w,ok):
    for k in range(int(6.3*r)):
        a=k/r
        if ok():
            for u in(-1,0,1): s.put(x+u,math.sin(a)*r,math.cos(a)*r,IR if u else RP)
S.disc_yz=disc_yz
# ------------------------------------------------------------ the Crater
CG,CR="crater_glass","crater_rock"; WP=("works_plating","works_plating","works_panel"); GOLD=("minecraft:yellow_stained_glass","minecraft:orange_stained_glass"); SHK=("crater_rock","crater_rock","crater_rock","minecraft:basalt","minecraft:smooth_basalt","minecraft:blackstone")
def rev8(seed):
    """the core sits exactly on the anchor column, 8 above the anchor"""
    s=S(seed); s.cyl((0,1,0),21,15,AIR)
    s.rock((0,0,0),24,9,SHK,(CR,CR,"minecraft:basalt",CG)); s.cyl((0,0,0),19,1,lambda x,y,z,d:CG if abs(math.sin(math.atan2(z,x)*4+d*.35))<.10 else "hazard_plating" if d>18 else HP if int(d)%6==0 else WP)
    s.disc((0,1,0),6,lambda x,z,d:"hazard_corner" if d>5 else "works_grille"); s.disc((0,2,0),4,lambda x,z,d:WP); s.disc((0,3,0),2,lambda x,z,d:"minecraft:copper_block")
    # the containment ring: tilted, and only three quarters of it stayed
    for i in range(0,720):
        a=math.radians(i/2); g=i/2
        if 38<g<74 or 205<g<222: continue
        cx,cz=math.cos(a)*14.5,math.sin(a)*14.5; cy=8+math.sin(a+.6)*2.2; 
        for u in range(-4,5):
            for v in range(-4,5):
                q=math.hypot(u,v)
                if q>3.7 or (q<2.4 and q>1): continue
                if q<=1: s.put(cx+math.cos(a)*u,cy+v,cz+math.sin(a)*u,CG)
                else: s.put(cx+math.cos(a)*u,cy+v,cz+math.sin(a)*u,"minecraft:copper_block" if int(g)%30<4 else CG if s.r.random()<.05+(.5 if 28<g<38 or 74<g<86 else 0) else "works_panel" if int(g)%15<2 else "works_plating")
    for i in range(6):                                               # coil arches leaning in to look
        a=math.radians(i*60+30); 
        if i==0: n=9
        else: n=26
        for k in range(n):
            t=k/25; r=18-13*math.sin(t*1.45)**1.0; y=1+17*math.sin(t*1.57); s.put(math.cos(a)*r,y,math.sin(a)*r,"works_plating" if k%5 else "works_lamp"); s.put(math.cos(a)*(r+1),y,math.sin(a)*(r+1),"minecraft:cut_copper")
        if n>20: e=(math.cos(a)*5.2,17.5,math.sin(a)*5.2); s.bolt(e,(s.r.uniform(-.6,.6),10,s.r.uniform(-.6,.6)),(CG,"minecraft:yellow_stained_glass","minecraft:sea_lantern"),1.0,4)
    for _ in range(26):                                              # shell fragments that have not landed yet
        a,e=s.r.uniform(0,6.28),s.r.uniform(-.2,1.3); r=s.r.uniform(4,6.5); q=(math.cos(a)*math.cos(e)*r,8+math.sin(e)*r,math.sin(a)*math.cos(e)*r)
        for _ in range(3): s.put(q[0]+s.r.randint(0,1),q[1]+s.r.randint(0,1),q[2]+s.r.randint(0,1),s.r.choice(("minecraft:tinted_glass",CG,"minecraft:yellow_stained_glass")))
    s.box((-1,6,-1),(1,10,1),AIR); s.put(0,4,0,"minecraft:copper_block"); s.put(0,5,0,"minecraft:end_rod",facing="up"); s.put(0,8,0,"revision_core"); s.put(0,7,0,CG); s.put(0,9,0,CG)
    # control booth, on the wrong side of the glass
    s.box((-3,1,15),(4,5,20),WP); s.box((-2,2,16),(3,4,19),AIR); s.box((-3,3,15),(3,4,15),"minecraft:tinted_glass"); s.box((4,2,17),(4,3,17),AIR); s.box((-2,2,16),(1,2,16),IR); s.loot(-2,2,19,"rev8",facing="north",kind="chest"); s.put(0,2,19,"minecraft:lectern",facing="north",has_book=False,powered=False); s.put(2,2,19,LM); s.put(1,5,18,"works_lamp"); s.put(4,1,18,"works_plating")
    s.box((-3,0,14),(5,0,21),HP); s.loot(-15,1,-8,"crater_cache"); s.loot(12,1,-13,"crater_cache")
    for g in(50,60,68): a=math.radians(g); r=20; s.ball((round(math.cos(a)*r),round(4+g/14),round(math.sin(a)*r)),2.2,lambda x,y,z,d:s.r.choice(("works_plating","works_panel",CG)) if s.r.random()<.7 else None)
    s.anchor(0,0,0,"minecraft:copper_block"); return s
def crater_shelter(seed):
    s=S(seed); s.rock((0,0,0),12,15,SHK,(CR,"minecraft:smooth_basalt"))
    for x in range(-6,7):
        for z in range(-5,6):
            for y in range(1,7):
                e=abs(x)==6 or abs(z)==5 or y in(1,6)
                s.put(x,y,z,("hazard_plating" if y==1 and e and not(abs(x)<6 and abs(z)<5) else "works_panel" if y in(2,6) else "minecraft:tinted_glass" if y==4 and (x+z)%3 else "works_plating") if e else AIR)
    s.box((6,2,0),(6,3,0),AIR); s.box((7,1,-1),(9,1,1),"works_grille")
    s.loot(-4,2,-3,"crater_cache",facing="south",kind="chest"); s.put(-5,2,-3,LM); s.put(-5,3,-3,LM); s.box((-5,2,3),(-4,2,3),"minecraft:orange_wool"); s.put(-2,2,-4,"minecraft:crafting_table"); s.put(-1,2,-4,"minecraft:furnace",facing="south",lit=False); s.put(1,2,-4,"minecraft:cauldron"); s.put(-5,2,0,"minecraft:lectern",facing="east",has_book=False,powered=False); s.lamp(0,5,0,1); s.put(3,2,-4,"minecraft:potted_dead_bush")
    # one corner is still leaving
    far=[k for k in s.g if k[1]>0 and k[0]+k[2]>5.5]; mv={k:s.g[k] for k in far}
    for k in far: s.rm(*k)
    for k,v in mv.items():
        if s.r.random()<.62 and v[0]!=AIR: f=1+(k[0]+k[2]-5)*.28; s.g[(round(k[0]+f*2),round(k[1]+f*1.1),round(k[2]+f*2))]=v
    s.loot(2,2,-3,"crater_cache") if s.r.random()<.5 else None; mast(s,-8,1,-6,7); s.anchor(0,0,0,CR); 
    for k,v in list(s.g.items()):
        if ("waterlogged","true") in v[1]: s.g[k]=(v[0],tuple((a,"false" if a=="waterlogged" else b) for a,b in v[1]))
    return s
def crater_pylon(seed):
    s=S(seed); s.rock((0,0,0),8,12,SHK,(CR,"minecraft:basalt")); H=28
    for y in range(1,H):
        w=max(1,round(4-y/8))
        for x in(-w,w):
            for z in(-w,w): s.put(x,y,z,IR)
        if y%4==0:
            for i in range(-w,w+1): [s.put(*q,"works_plating") for q in((i,y,-w),(i,y,w),(-w,y,i),(w,y,i))]
        elif w>1 and y%4==2: [s.put(q[0]*(w-1),y,q[1]*w,"minecraft:chain",axis="x",waterlogged=False) for q in((1,1),(-1,-1),(1,-1),(-1,1))]
    s.line((0,1,0),(0,H,0),"minecraft:cut_copper")
    for i in range(0,360,6): a=math.radians(i); [s.put(math.cos(a)*r,H+v,math.sin(a)*r,"minecraft:copper_block") for r,v in((5,0),(5,1),(4,-1),(4,2))]
    s.disc((0,H,0),4,"works_grille"); s.ball((0,H+4,0),2,lambda x,y,z,d:CG if d>1 else "minecraft:sea_lantern")
    for i in range(5):                                               # the last discharge, still here
        a=i*1.257+s.r.random(); r=s.r.uniform(12,19); P=s.bolt((math.cos(a)*5,H+1,math.sin(a)*5),(math.cos(a)*r,H+s.r.uniform(-20,6),math.sin(a)*r),("minecraft:light_blue_stained_glass","minecraft:sea_lantern","minecraft:white_stained_glass"),2.4,7); q=P[3]; s.bolt(q,(q[0]+s.r.uniform(-6,6),q[1]-7,q[2]+s.r.uniform(-6,6)),"minecraft:light_blue_stained_glass",1.2,4)
    s.box((2,1,-2),(3,2,-1),LM); s.loot(-2,1,2,"crater_cache"); s.bite((4,17,4),3.2); s.anchor(0,0,0,CR); return s
def glass_storm(seed):
    """a storm of glass, stopped. Walk through it. Do not hurry."""
    s=S(seed); s.rock((0,0,0),7,10,("minecraft:smooth_basalt",CR),("minecraft:calcite",CR))
    for arm in range(3):
        for k in range(64):
            t=k/63; a=arm*2.094+t*7.6; r=3+t*19; y=3+t*t*27+math.sin(k)*1.2; c=(math.cos(a)*r,y,math.sin(a)*r); L=s.r.uniform(1,2+3.2*t); dr=(-math.sin(a)*L,L*.35,math.cos(a)*L)
            s.line(c,[c[i]+dr[i] for i in range(3)],s.r.choice((CG,CG,"minecraft:white_stained_glass","minecraft:magenta_stained_glass","minecraft:light_blue_stained_glass")))
            if k%16==9: s.put(*c,"minecraft:end_rod",facing="up")
    s.ball((0,6,0),2,lambda x,y,z,d:CG if d>1.2 else "minecraft:sea_lantern"); s.put(0,1,0,LM); s.loot(2,1,1,"crater_cache"); s.anchor(0,0,0,CR); return s
def crater_lens(seed):
    """the lens: 53 across. Everything behind it is slightly to the left"""
    s=S(seed); R0=22
    for i in range(0,1440):
        g=i/4; a=math.radians(g); cy,cz=math.sin(a)*R0,math.cos(a)*R0
        if 112<g<128: continue
        for u in range(-3,4):
            for v in range(-3,4):
                q=max(abs(u),abs(v),(abs(u)+abs(v))*.75)
                if q<=3 and q>1.6: s.put(u,cy+math.sin(a)*v,cz+math.cos(a)*v,"minecraft:copper_block" if int(g)%24<3 else "works_lamp" if u==0 and v==3 and int(g)%12==6 else "works_panel" if int(g)%24 in(3,23) else "works_plating")
                elif q<=1.6: s.put(u,cy+math.sin(a)*v,cz+math.cos(a)*v,CG)
    for y in range(-19,20):                                          # the glass itself: two skins, a bulge, a crack
        for z in range(-19,20):
            d=math.hypot(y,z)
            if d>19: continue
            b=round(4.2*(1-(d/19)**2)); crack=abs(z*.8+y*.3+3*math.sin(y*.4))<1.1 or (y>6 and z<-5 and s.r.random()<.55)
            if crack: continue
            for sd in(-1,1): s.put(sd*b,y,z,("minecraft:magenta_stained_glass" if d>16 else "minecraft:purple_stained_glass" if d>12 else "minecraft:yellow_stained_glass" if d>7 else "minecraft:white_stained_glass" if d>3 else CG) if (int(d*1.3)+(y+z)%2)%5 else "minecraft:glass")
    for k in range(9):                                               # light, bent, then left where it fell
        a=k*.698; p=(math.sin(a)*13,math.cos(a)*13)
        for i in range(-24,25): f=1-max(0,i)/26 if i>0 else 1; y=p[0]*f+(i*i*.012*(1 if i>0 else 0)); z=p[1]*f; s.put(i*1.0,y,z,(GOLD[i%2] if i>0 else "minecraft:white_stained_glass")) if abs(i)>5 and s.r.random()<.93 else None
    s.ball((26,7,0),3,lambda x,y,z,d:"minecraft:ochre_froglight" if d<1.6 else GOLD)
    s.rock((0,-R0-3,0),15,17,SHK,(CR,CR,"minecraft:calcite"))
    for sd in(-1,1): s.line((sd*9,-R0-2,0),(sd*3,-R0+4,0),IR,1); s.line((0,-R0-2,sd*11),(0,-R0+3,sd*8),"works_plating",1)
    s.box((8,-R0-2,-7),(12,-R0-2,-3),"works_grille"); s.box((9,-R0-1,-6),(9,-R0-1,-4),LM); s.loot(11,-R0-1,-6,"crater_lens",facing="west",kind="chest"); s.loot(11,-R0-1,-4,"crater_cache"); s.put(10,-R0-1,-4,"works_lamp")
    s.anchor(0,-R0-3,0,CR); return s
# ============================================================ PLACEMENT
# name -> (builder, seeds, biomes, y: "floor" or (low, high), terrain adaptation)
PLACE={
 "deep_outpost":(deep_outpost,(1,2,3),DEEP,"floor","beard_thin"), "deep_lab":(deep_lab,(5,),["deep_slope","deep_trench","deep_garden"],"floor","beard_thin"),
 "deep_relay":(deep_relay,(1,2),["deep_shelf","deep_slope","deep_trench"],"floor","beard_thin"), "whale_fall":(whale_fall,(1,2,3),["deep_slope","deep_trench","deep_garden"],"floor","beard_thin"),
 "smoker_garden":(smoker_garden,(1,2),["deep_trench"],"floor","beard_thin"), "leviathan":(leviathan,(9,),["deep_trench","deep_garden"],"floor","beard_thin"),
 "under_hall":(under_hall,(1,2,3),UNDER,(42,78),"beard_box"), "under_boiler":(under_boiler,(3,),UNDER,(38,62),"beard_box"),
 "under_lift":(under_lift,(1,2),UNDER,(40,70),"beard_box"), "under_cathedral":(under_cathedral,(4,),["under_gallery","under_storm"],(44,72),"beard_box"),
 "sleeping_turbine":(sleeping_turbine,(7,),["under_gallery","under_slag"],(38,52),"beard_box"),
 "rev8":(rev8,(8,),["crater_bowl"],(73,73),"none"),
 "crater_shelter":(crater_shelter,(1,2),["crater_drift","crater_bloom","crater_shards"],(96,140),"none"), "crater_pylon":(crater_pylon,(1,2),["crater_drift","crater_shards","crater_bloom"],(90,135),"none"),
 "glass_storm":(glass_storm,(1,2),["crater_shards"],(95,140),"none"), "crater_lens":(crater_lens,(6,),["crater_drift","crater_bloom","crater_shards"],(112,136),"none"),
}
# One grid per size class, so two buildings can never land in each other. A slot rolls one entry by weight; if that one does not fit the biome, the next is tried.
# set -> (spacing, separation in chunks, {structure: weight}, (set to keep clear of, chunks) or None)
# Sums: a swimmer (3.5 blocks a second, sees 45) meets a small thing about every 1.6 minutes, a steel submarine (6.4) about every 55 seconds, a big one every 4 to 7 minutes.
SETS={
 "deep_big":(26,11,{"deep_lab":3,"leviathan":2},None),        "deep_small":(10,5,{"deep_outpost":5,"whale_fall":4,"deep_relay":3,"smoker_garden":3},("deep_big",5)),
 "under_big":(22,9,{"under_boiler":4,"under_cathedral":3,"sleeping_turbine":2},None), "under_small":(9,5,{"under_hall":5,"under_lift":3},("under_big",4)),
 "crater_big":(30,13,{"crater_lens":1},None),                 "crater_small":(14,6,{"crater_shelter":5,"crater_pylon":4,"glass_storm":4},("crater_big",5)),
 "rev8":(0,0,{"rev8":1},None),
}
def structures():
    for n,(build,seeds,bio,y,adapt) in PLACE.items():
        names=[]
        for j,sd in enumerate(seeds): nn=n if len(seeds)==1 else f"{n}_{j+1}"; build(sd).save(nn); names.append(nn)
        w(f"worldgen/template_pool/{n}.json",{"fallback":"minecraft:empty","elements":[{"weight":1,"element":{"element_type":"minecraft:single_pool_element","location":BS+m,"projection":"rigid","processors":"minecraft:empty"}} for m in names]})
        if y=="floor":                                              # our own placer (mod/SitedStructure.java): level ground, and feet that reach it
            o={"type":"haldensub:sited","biomes":[BS+b for b in bio],"step":"surface_structures","spawn_overrides":{},"terrain_adaptation":adapt,"start_pool":BS+n,"heightmap":"OCEAN_FLOOR_WG","sunk":max(INFO[m]["floor"] for m in names)-LIFT.get(n,0),"search":40 if n in("deep_lab","leviathan") else 32,"max_drop":DROP.get(n,6)}
            if n=="deep_relay": o["feet"]=o["sunk"]
            if n in("deep_lab","deep_outpost"): o["feet"]=max(INFO[m]["floor"] for m in names)+1; o["footing"]={"Name":BS+"hull_plating"}
        else:
            o={"type":"minecraft:jigsaw","biomes":[BS+b for b in bio],"step":"surface_structures","spawn_overrides":{},"terrain_adaptation":adapt,"start_pool":BS+n,"start_jigsaw_name":BS+"anchor","size":1,"max_distance_from_center":80,"use_expansion_hack":False,"liquid_settings":"ignore_waterlogging"}
            o["start_height"]={"absolute":y[0]} if y[0]==y[1] else {"type":"minecraft:uniform","min_inclusive":{"absolute":y[0]},"max_inclusive":{"absolute":y[1]}}
        w(f"worldgen/structure/{n}.json",o)
        old=D+f"worldgen/structure_set/{n}.json"                    # the first version had one set per structure
        if n not in SETS and os.path.exists(old): os.remove(old)
    assert sorted(x for q in SETS.values() for x in q[2])==sorted(PLACE)
    for i,(n,(sp_,sep,who,keep)) in enumerate(SETS.items()):
        # rings with distance 0 = chunk 0,0 exactly. The empty preferred list stops the game from nudging it to somewhere nicer
        pl={"type":"minecraft:concentric_rings","distance":0,"spread":1,"count":1,"preferred_biomes":[],"salt":0} if n=="rev8" else {"type":"minecraft:random_spread","spacing":sp_,"separation":sep,"salt":20260000+i*7919}
        if keep: pl["exclusion_zone"]={"other_set":BS+keep[0],"chunk_count":keep[1]}
        w(f"worldgen/structure_set/{n}.json",{"structures":[{"structure":BS+x,"weight":k} for x,k in who.items()],"placement":pl})
# how far the floor plate (y = 0 in the builder) stands above the sea bed. Nothing: a gap under a building looks like a mistake
LIFT={}
# how far the ground may fall away under one before it looks for another place
DROP={"deep_lab":12,"leviathan":12,"deep_outpost":8,"deep_relay":8,"whale_fall":8,"smoker_garden":6}
# ============================================================ LOOT
def it(n,a=1,b=None,wt_=1):
    n=n if ":" in n else BS+n; r={"type":"minecraft:item","name":n,"weight":wt_}
    if b and b>1: r["functions"]=[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":a,"max":b}}]
    elif a>1: r["functions"]=[{"function":"minecraft:set_count","count":a}]
    return r
def pool(a,b,*e,chance=None):
    p={"rolls":a if a==b else {"type":"minecraft:uniform","min":a,"max":b},"entries":list(e)}
    if chance: p["conditions"]=[{"condition":"minecraft:random_chance","chance":chance}]
    return p
CHAPTER={}
def chest(n,ch,*p): CHAPTER[n]=ch; w(f"loot_table/chests/{n}.json",{"type":"minecraft:generic","pools":list(p)})       # generic on purpose: 40_loot.js rewrites every "chest" table
def treats(patent,shard,tok=(2,6),sal=(3,8)): return [pool(1,1,it("sealed_patent"),chance=patent),pool(1,1,it("sunshard"),chance=shard),pool(1,1,it("works_token",*tok)),pool(1,1,it("salvage",*sal))]
def loot():
    # deep = chapter 5, underworks = 4, crater = 11. "wreck" = the barrel somebody meant to come back for: half of them hold a Lost Patent
    sea=[it("abyssal_nodule",2,6,8),it(VC,1,4,5),it("minecraft:prismarine_crystals",3,8,4),it("minecraft:iron_ingot",4,12,8),it("mekanism:ingot_steel",3,8,6),it("create:brass_ingot",3,8,6),it("minecraft:copper_ingot",6,16,6),it("minecraft:diamond",1,3,3),it("carbon_filter",2,6,3),it("minecraft:golden_apple",1,1,2),it("tfmg:plastic_sheet",2,6,3),it("minecraft:lapis_lazuli",4,12,3)]
    rare=[it("platinum_nugget",2,6,4),it("benthium_nugget",1,2,2),it("tfmg:circuit_board",1,3,4),it("create:precision_mechanism",1,2,2)]
    chest("deep_outpost",5,pool(3,5,*sea),*treats(.20,.02)); chest("deep_wreck",5,pool(3,5,*sea),*treats(.50,.03,(3,7),(4,10))); chest("deep_lab",5,pool(1,1,it("notes_5")),pool(4,7,*sea,*rare),*treats(.8,.10,(5,12),(6,14)))
    chest("deep_leviathan",5,pool(5,8,*sea,*rare,it("minecraft:heart_of_the_sea",1,1,3),it("minecraft:diamond",3,6,4)),*treats(1.0,.18,(8,16),(6,14)))
    pit=[it("cinder",2,6,8),it("coolant_cell",1,3,5),it("minecraft:coal",6,16,4),it("minecraft:raw_iron",6,18,7),it("minecraft:raw_gold",3,10,4),it("minecraft:iron_ingot",4,12,7),it("create:andesite_alloy",6,16,6),it("create:brass_ingot",2,6,5),it("create:iron_sheet",4,10,4),it("minecraft:redstone",4,14,5),it("minecraft:diamond",1,2,2),it("mekanism:ingot_osmium",2,8,3),it("minecraft:golden_carrot",2,5,3)]
    warm=[it("refractory_tile",1,4,3),it("hotwork_ingot",1,2,3),it("create:precision_mechanism",1,2,2)]
    chest("under_hall",4,pool(3,5,*pit),*treats(.18,.02)); chest("under_wreck",4,pool(3,5,*pit),*treats(.50,.03,(3,7),(4,10))); chest("under_boiler",4,pool(1,1,it("notes_3")),pool(4,7,*pit,*warm),*treats(.8,.10,(5,12),(6,14)))
    chest("under_cathedral",4,pool(4,7,*pit,*warm),*treats(.8,.12,(5,12),(6,14))); chest("under_turbine",4,pool(5,8,*pit,*warm,it("minecraft:diamond",2,5,4)),*treats(1.0,.18,(8,16),(10,20)))
    sky=[it(CG,4,12,7),it("minecraft:diamond",2,6,5),it("mekanism:alloy_atomic",1,3,3),it("mekanism:ingot_refined_obsidian",2,5,4),it("mekanism:elite_control_circuit",1,3,4),it("northstar:titanium_ingot",3,9,6),it("trinity_frit",3,9,4),it("helium3",2,6,5),it("minecraft:netherite_scrap",1,3,3),it("mekanism:ingot_osmium",6,16,4),it("mekanism:hdpe_sheet",3,8,3),it("minecraft:enchanted_golden_apple",1,1,1),it("minecraft:amethyst_shard",6,14,3)]
    late=[it("quasicrystal",1,2,3),it("mekanism:ultimate_control_circuit",1,2,4),it("mekanism:pellet_antimatter",1,1,1),it("minecraft:netherite_ingot",1,2,3)]
    chest("crater_cache",11,pool(3,5,*sky),*treats(.35,.05,(6,14),(6,14))); chest("rev8",11,pool(1,1,it("notes_8")),pool(5,8,*sky,*late),*treats(1.0,.35,(16,32),(12,24))); chest("crater_lens",11,pool(5,8,*sky,*late),*treats(1.0,.25,(12,24),(10,20)))
    chest("notes_7",9,pool(1,1,it("notes_7")),pool(1,1,{"type":"minecraft:loot_table","value":BS+"chests/orbital_station"}))
    # blocks
    silk={"condition":"minecraft:match_tool","predicate":{"predicates":{"minecraft:enchantments":[{"enchantments":"minecraft:silk_touch","levels":{"min":1}}]}}}
    boom={"condition":"minecraft:survives_explosion"}; fort={"function":"minecraft:apply_bonus","enchantment":"minecraft:fortune","formula":"minecraft:ore_drops"}
    def block(n,*p): w(f"loot_table/blocks/{n}.json",{"type":"minecraft:block","pools":list(p)})
    def ore(b,item,a,c): i=it(item,a,c); i.pop("weight"); i.setdefault("functions",[]); i["functions"]+=[fort,{"function":"minecraft:explosion_decay"}]; block(b,{"rolls":1,"entries":[{"type":"minecraft:alternatives","children":[{"type":"minecraft:item","name":BS+b,"conditions":[silk]},i]}]})
    ore("nodule_ore","abyssal_nodule",1,3); ore("cinder_ore","cinder",1,3)
    for b in(VC,CG): block(b,{"rolls":1,"conditions":[boom],"entries":[{"type":"minecraft:item","name":BS+b}]})
    part=pool(1,1,it("create:cogwheel",1,3,6),it("create:andesite_alloy",2,5,6),it("create:iron_sheet",1,4,5),it("create:brass_ingot",1,2,3),it("create:electron_tube",1,2,2),it("create:fluid_pipe",1,3,3),it("minecraft:redstone",2,6,3),chance=.35)
    block(LM,{"rolls":1,"entries":[{"type":"minecraft:alternatives","children":[{"type":"minecraft:item","name":BS+LM,"conditions":[silk]},it("salvage",3,6)]}]},part)
# ============================================================ PREVIEWS
COL={}
def colour(b):
    if b in COL: return COL[b]
    import zipfile,io; from PIL import Image
    ns,n=b.split(":"); im=None; tries=[n,n+"_side",n+"_top",n+"_block",n.replace("_wall",""),n.replace("_pane",""),n+"_front",n.replace("waxed_","")]
    if ns=="bottledsun":
        for k in tries:
            f=R+f"overrides/kubejs/assets/bottledsun/textures/block/{k}.png"
            if os.path.exists(f): im=Image.open(f); break
    else:
        for z in JARS(ns):
            nm=set(z.namelist())
            for k in tries:
                f=f"assets/{ns}/textures/block/{k}.png"
                if f in nm: im=Image.open(io.BytesIO(z.read(f))); break
            if im: break
    c=(150,150,150,255)
    if im:
        px=list(im.convert("RGBA").resize((16,16)).getdata()); a=[p for p in px if p[3]>20] or px; c=tuple(int(sum(p[i] for p in a)/len(a)) for i in range(3))+(255,)
    if b==WATER: c=(40,90,190,60)
    if b=="minecraft:lava": c=(255,120,20,255)
    if "glass" in b and "tinted" not in b: c=c[:3]+(120,)
    if b in(MC+"iron_bars",MC+"chain"): c=(80,85,95,255)
    COL[b]=c; return c
_J={}
def JARS(ns):
    import zipfile
    if ns not in _J: _J[ns]=[zipfile.ZipFile(f) for f in (glob.glob(R+"client/libraries/net/minecraft/client/*/client-*extra.jar") if ns=="minecraft" else glob.glob(R+f"mods/{ns}*.jar") if ns!="create" else glob.glob(R+"mods/create-1.21.1-6*.jar"))]
    return _J[ns]
GLOW={"minecraft:sea_lantern","minecraft:shroomlight","minecraft:lantern","minecraft:glowstone","minecraft:lava","minecraft:magma_block","minecraft:end_rod",BS+HL,BS+"works_lamp",BS+VC,BS+CG,BS+"revision_core","minecraft:ochre_froglight","minecraft:verdant_froglight","minecraft:pearlescent_froglight"}
def iso(s,cut=None,k=5):
    """isometric picture; cut = f(x,y,z) True for blocks to leave out"""
    from PIL import Image,ImageDraw
    K=[q for q in s.g if s.g[q][0]!=AIR and s.g[q][0]!="minecraft:jigsaw" and not(cut and cut(*q))]; Ks=set(q for q in K if colour(s.g[q][0])[3]>200)
    pts=[((x-z)*k,(x+z)*k/2-y*k*1.05) for x,y,z in K]; mx=min(p[0] for p in pts)-k*2; my=min(p[1] for p in pts)-k*2
    im=Image.new("RGB",(int(max(p[0] for p in pts)-mx+k*3),int(max(p[1] for p in pts)-my+k*4)),(18,20,28)); dr=ImageDraw.Draw(im,"RGBA")
    for x,y,z in sorted(K,key=lambda q:(q[0]+q[2]+q[1],q[1])):
        if {(x+1,y,z),(x,y+1,z),(x,y,z+1)}<=Ks: continue
        c=colour(s.g[(x,y,z)][0]); X=(x-z)*k-mx; Y=(x+z)*k/2-y*k*1.05-my; h=k*1.05; g=s.g[(x,y,z)][0] in GLOW
        f=lambda m:tuple(min(255,int(v*(1.15 if g else m))) for v in c[:3])+(c[3],)
        if (x,y+1,z) not in Ks: dr.polygon([(X,Y),(X+k,Y+k/2),(X,Y+k),(X-k,Y+k/2)],fill=f(1.1))
        if (x,y,z+1) not in Ks: dr.polygon([(X-k,Y+k/2),(X,Y+k),(X,Y+k+h),(X-k,Y+k/2+h)],fill=f(.62))
        if (x+1,y,z) not in Ks: dr.polygon([(X+k,Y+k/2),(X,Y+k),(X,Y+k+h),(X+k,Y+k/2+h)],fill=f(.82))
    return im
def shots():
    from PIL import Image
    for n,s in BUILT.items():
        if re.search(r"_[23]$",n): continue
        big=max(INFO[n]["size"])>50; k=4 if big else 6; a=iso(s,None,k)
        ym=(min(q[1] for q in s.g)+max(q[1] for q in s.g))/2
        b=iso(s,(lambda x,y,z:x+z>1) if not n.startswith(("under_hall","under_cath","sleeping")) else (lambda x,y,z:z>1),k)
        im=Image.new("RGB",(a.width+b.width+10,max(a.height,b.height)),(18,20,28)); im.paste(a,(0,0)); im.paste(b,(a.width+10,0)); os.makedirs(R+"shots",exist_ok=True); im.save(R+f"shots/w_{re.sub('_1$','',n)}.png")
# ============================================================ CHECKS
def check():
    bad=0; T={int(k):set(v) for k,v in json.load(open(R+"data/tiers.json")).items()}; new=set(x for x in ITEMS if x.startswith(BS)); later={BS+x for x in("rev10_plan","seal_9","seal_10","pressure_alloy")}
    limit={"deep":5,"whal":5,"smok":5,"levi":5,"unde":4,"slee":4}
    for n,i in INFO.items():
        for b in i["palette"]:
            if b not in BLOCKS and b!="minecraft:jigsaw": print("  BAD BLOCK",n,b); bad+=1
            ch=limit.get(n[:4])
            if ch and b in ITEMS and b not in T[ch] and b not in new and not b.startswith("minecraft:"): print("  LATE BLOCK",n,b); bad+=1
    for n,ch in CHAPTER.items():
        for x in re.findall(r'"name": "([^"]+)"',open(D+f"loot_table/chests/{n}.json").read()):
            if x not in ITEMS: print("  BAD ITEM",n,x); bad+=1
            elif (x not in T[ch] and (not x.startswith(BS) or x in T[max(T)])) or x in later: print("  LATE ITEM",n,x); bad+=1
    for n,s in BUILT.items():                                       # every chest table a building names exists, and so does every structure in a set
        for q in s.nbt.values():
            if "LootTable" in q and q["LootTable"].split("/")[1] not in CHAPTER: print("  NO SUCH TABLE",n,q["LootTable"]); bad+=1
    for p in made:
        if p.endswith(".json"):
            for x in re.findall(r'"Name": "([^"]+)"',open(D+p).read()):
                if x not in BLOCKS: print("  BAD STATE",p,x); bad+=1
    print("checks:",len(made),"files,",bad,"problems")
#@@RUN
if __name__=="__main__":
    deep(); under(); crater(); structures(); loot()
    for f in glob.glob(D+"worldgen/*_feature/res/*/*.json"):         # a line taken out of RES takes its files with it
        if os.path.relpath(f,D) not in made: os.remove(f); print("  removed old",os.path.relpath(f,D))
    for n,i in INFO.items(): print(f"{n:20s} {i['size']} anchor +{i['anchor_up']} blocks {i['blocks']}")
    check()
    if "--shots" in sys.argv: shots()
