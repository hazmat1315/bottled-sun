"""Progression checker: what can a player reach, given which items are withheld?"""
import json,glob,zipfile,re,sys,functools
D="server/kubejs/"
R=json.load(open(D+"dump_recipes.json")); IDS=json.load(open(D+"dump_ids.json")); TAGS=json.load(open(D+"dump_tags.json"))
ITEMS=set(IDS["item"]); FLUIDS=set(IDS["fluid"])
ITAG={k:set(v) for k,v in TAGS["item"].items()}; FTAG={k:{"fluid:"+x for x in v} for k,v in TAGS["fluid"].items()}
CHEMTAG={}
# ---------- loot
LOOT={}
def load_loot():
    js=[j for j in glob.glob("server/libraries/net/minecraft/server/*/server-*-srg.jar")+glob.glob("server/libraries/net/minecraft/server/*/server-*-extra.jar")+glob.glob("server/libraries/net/minecraft/server/*/*.jar")]+glob.glob("mods/*.jar")
    for j in js:
        z=zipfile.ZipFile(j)
        for n in z.namelist():
            m=re.match(r"data/([^/]+)/loot_table/(.+)\.json$",n)
            if m and m[1]+":"+m[2] not in LOOT:
                try: LOOT[m[1]+":"+m[2]]=json.loads(z.read(n))
                except Exception: pass
            m=re.match(r"data/([^/]+)/tags/(?:mekanism/)?chemical/(.+)\.json$",n)
            if m:
                try: CHEMTAG.setdefault(m[1]+":"+m[2],set()).update(v if isinstance(v,str) else v["id"] for v in json.loads(z.read(n))["values"])
                except Exception: pass
load_loot()
for _f in glob.glob('overrides/kubejs/data/bottledsun/loot_table/**/*.json',recursive=True): LOOT['bottledsun:'+_f.split('loot_table/')[1][:-5]]=json.load(open(_f))
def chem(tag,seen=()):
    o=set()
    for v in CHEMTAG.get(tag,()):
        if v.startswith("#"):
            if v not in seen: o|=chem(v[1:],seen+(v,))
        else: o.add("chem:"+v)
    return o
def loot_items(d):
    o=set()
    def w(x):
        if isinstance(x,dict):
            t=x.get("type","")
            if t in("minecraft:item",) and "name" in x: o.add(x["name"])
            if t=="minecraft:tag": o.update(ITAG.get(x.get("name"),()))
            if t=="minecraft:loot_table" and isinstance(x.get("value"),str) and x["value"] in LOOT: o.update(loot_items(LOOT[x["value"]]))
            for v in x.values(): w(v)
        elif isinstance(x,list):
            for v in x: w(v)
    w(d); return o&ITEMS
# ---------- machines needed per recipe type (AND of ORs)
B=("create:basin",); MIX=("create:mechanical_mixer",); PRESS=("create:mechanical_press",)
MEK=lambda *a:[tuple(a)]
def fac(k): return tuple(["mekanism:%s_%s_factory"%(t,k) for t in("basic","advanced","elite","ultimate")])
MACH={
 "create:mixing":[B,MIX],"create:compacting":[B,PRESS],"create:pressing":[PRESS],"create:milling":[("create:millstone","create:crushing_wheel")],"create:crushing":[("create:crushing_wheel",)],
 "create:cutting":[("create:mechanical_saw",)],"create:deploying":[("create:deployer",)],"create:filling":[("create:spout",)],"create:emptying":[("create:item_drain",)],
 "create:splashing":[("create:encased_fan",)],"create:haunting":[("create:encased_fan",)],"create:mechanical_crafting":[("create:mechanical_crafter",)],
 "create:item_application":[],"create_optical:focusing":[("create_optical:beam_focuser",),("create_optical:optical_source","create_optical:thermal_optical_source")],"create_factory_logistics:network_link_qualification":None,"create:sandpaper_polishing":[("create:sand_paper","create:red_sand_paper")],
 "createaddition:charging":[("createaddition:tesla_coil",)],"createaddition:rolling":[("createaddition:rolling_mill",)],
 "createoreexcavation:drilling":[("createoreexcavation:drilling_machine",)],"createoreexcavation:extracting":[("createoreexcavation:extractor",)],
 "createdieselgenerators:distillation":[("createdieselgenerators:distillation_controller","createdieselgenerators:distillation_tank")],
 "createdieselgenerators:basin_fermenting":[B,("createdieselgenerators:basin_lid",)],"createdieselgenerators:bulk_fermenting":[("createdieselgenerators:bulk_fermenter",)],
 "createdieselgenerators:compression_molding":[PRESS,B],"createdieselgenerators:hammering":[("createdieselgenerators:hammer",)],"createdieselgenerators:wire_cutting":[("createdieselgenerators:wire_cutters",)],"createdieselgenerators:casting":[],
 "tfmg:distillation":[("tfmg:steel_distillation_controller",),("tfmg:steel_distillation_output",)],"tfmg:casting":[("tfmg:casting_basin",)],"tfmg:coking":[("tfmg:coke_oven",)],
 "tfmg:industrial_blasting":[("tfmg:blast_furnace_output",),("tfmg:fireproof_bricks",),("tfmg:fireproof_brick_reinforcement","tfmg:blast_furnace_reinforcement","tfmg:rusted_blast_furnace_reinforcement"),("fluid:tfmg:hot_air",),("tfmg:coal_coke",)],
 "tfmg:hot_blast":[("tfmg:blast_stove",)],"tfmg:winding":[("tfmg:winding_machine",)],"tfmg:polarizing":[("tfmg:polarizer",)],
 "tfmg:vat_machine_recipe":[("tfmg:cast_iron_chemical_vat","tfmg:steel_chemical_vat","tfmg:fireproof_chemical_vat")],
 "sta:enrichment_shaped":[],"create:sequenced_assembly":[],"ae2:storage_cell_disassembly":[],"minecraft:smithing_trim":None,"createbigcannons:melting":[("createbigcannons:basin_foundry_lid",)],
 "ae2:inscriber":[("ae2:inscriber",)],"ae2:charger":[("ae2:charger",)],"ae2:transform":[],"ae2:entropy":[("ae2:entropy_manipulator",)],"ae2:matter_cannon":None,"ae2:quartz_cutting":[],
 "mekanism:metallurgic_infusing":MEK("mekanism:metallurgic_infuser"),"mekanism:crushing":MEK("mekanism:crusher"),"mekanism:enriching":MEK("mekanism:enrichment_chamber"),"mekanism:compressing":MEK("mekanism:osmium_compressor"),
 "mekanism:combining":MEK("mekanism:combiner"),"mekanism:purifying":MEK("mekanism:purification_chamber"),"mekanism:injecting":MEK("mekanism:chemical_injection_chamber"),"mekanism:sawing":MEK("mekanism:precision_sawmill"),
 "mekanism:reaction":MEK("mekanism:pressurized_reaction_chamber"),"mekanism:oxidizing":MEK("mekanism:chemical_oxidizer"),"mekanism:chemical_infusing":MEK("mekanism:chemical_infuser"),"mekanism:dissolution":MEK("mekanism:chemical_dissolution_chamber"),
 "mekanism:washing":MEK("mekanism:chemical_washer"),"mekanism:crystallizing":MEK("mekanism:chemical_crystallizer"),"mekanism:rotary":MEK("mekanism:rotary_condensentrator"),"mekanism:separating":MEK("mekanism:electrolytic_separator"),
 "mekanism:evaporating":[("mekanism:thermal_evaporation_controller",),("mekanism:thermal_evaporation_valve",)],"mekanism:activating":MEK("mekanism:solar_neutron_activator"),"mekanism:centrifuging":MEK("mekanism:isotopic_centrifuge"),
 "mekanism:nucleosynthesizing":MEK("mekanism:antiprotonic_nucleosynthesizer"),"mekanism:painting":MEK("mekanism:painting_machine"),"mekanism:pigment_extracting":MEK("mekanism:pigment_extractor"),"mekanism:pigment_mixing":MEK("mekanism:pigment_mixer"),
 "mekanism:chemical_conversion":MEK("mekanism:metallurgic_infuser"),"mekanism:energy_conversion":None,
 "farmersdelight:cutting":[("farmersdelight:cutting_board",)],"farmersdelight:cooking":[("farmersdelight:cooking_pot",)],"sliceanddice:cutting":[("sliceanddice:slicer",)],
 "create_dragons_plus:ending":None,"create_dragons_plus:freezing":None,"create_enchantment_industry:grinding":[("create_enchantment_industry:mechanical_grindstone",)],
 "createoreexcavation:vein":None,"northstar:electrolysis":[("northstar:electrolysis_machine",)],"northstar:freezing":[("northstar:ice_box",)],"northstar:engraving":[("northstar:circuit_engraver",)],"tacz:gun_smith_table_crafting":[("tacz:gun_smith_table",)],"almostunified:client_recipe_tracker":None,"createaddition:liquid_burning":None,
 "computercraft:transform_shaped":[],"computercraft:transform_shapeless":[],
 "haldencollider:colliding":[("haldencollider:%s"%x,) for x in("collider_controller","beam_pipe","bending_magnet","accelerator_cavity","injector","cryo_pump","detector","detector_tracker","detector_yoke")],
 "minecraft:smithing_transform":[("minecraft:smithing_table",)],"minecraft:stonecutting":[("minecraft:stonecutter",)],
}
SKIPOUT={"type","category","group"}
def opts(x):
    """ingredient -> set of acceptable things"""
    if isinstance(x,str):
        if x.startswith("#"): return set(ITAG.get(x[1:],()))|FTAG.get(x[1:],set())|chem(x[1:])
        return {x} if x in ITEMS else ({"fluid:"+x} if x in FLUIDS else {"chem:"+x})
    if isinstance(x,list):
        o=set()
        for i in x: o|=opts(i)
        return o
    if isinstance(x,dict):
        t=x.get("type","")
        if "base" in x and "subtracted" in x: return opts(x["base"])-opts(x["subtracted"]) or opts(x["base"])
        if "children" in x or t.endswith("compound"): return opts(x.get("children",x.get("ingredients",[])))
        for k in("fluid","fluid_tag"):
            if isinstance(x.get(k),str):
                s=x[k]; 
                if k=="fluid_tag" or s.startswith("#"): return FTAG.get(s.lstrip("#"),set())
                return {"fluid:"+s}
        if isinstance(x.get("fluids"),(str,list)):
            f=x["fluids"]; f=[f] if isinstance(f,str) else f
            o=set()
            for s in f: o|=FTAG.get(s[1:],set()) if s.startswith("#") else {"fluid:"+s}
            return o
        if "chemical" in x and isinstance(x["chemical"],str): 
            s=x["chemical"]; return chem(s[1:]) if s.startswith("#") else {"chem:"+s}
        if "item" in x and isinstance(x["item"],str): return {x["item"]}
        if "items" in x: return opts(x["items"])
        if "tag" in x:
            g=x["tag"]; r=set(ITAG.get(g,()))
            f=FTAG.get(g,set()); c=chem(g)
            if "amount" in x and (f or c): return f|c
            return r or f or c
        if "id" in x:
            i=x["id"]
            if "amount" in x and "count" not in x and i in FLUIDS: return {"fluid:"+i}
            if i in ITEMS: return {i}
            if i in FLUIDS: return {"fluid:"+i}
            return {"chem:"+i}
        if "ingredient" in x: return opts(x["ingredient"])
    return set()
INK=("ingredient","item_input","chemical_input","fluid_input","left_input","right_input","input","main_input","extra_input","base","addition","template","fluid","tool","input_item","material")
OUTK=("result","results","output","item_output","chemical_output","fluid_output","secondary_output","main_output","left_chemical_output","right_chemical_output","outputs","mainOutput","secondaryOutput","left_output","right_output")
UNK={}
def build(R):
    out=[]
    for rid,d in R.items():
        t=d["type"]
        m=MACH.get(t)
        if t in MACH and m is None: continue
        if t not in MACH and not t.startswith(("kubejs:shap","minecraft:crafting_s","minecraft:smelt","minecraft:blast","minecraft:smok","minecraft:camp","mekanism:mek_data","sophisticated","ae2wtlib","create_jetpack","ae2:storage_cell_upgrade","ae2:crafting_unit","farmersdelight:dough","farmersdelight:food")):
            UNK[t]=UNK.get(t,0)+1; continue
        need=[set(x) for x in (m or [])]
        if t in("minecraft:crafting_shaped","mekanism:mek_data","sta:enrichment_shaped") or ("pattern" in d and "key" in d):
            used=set("".join(d["pattern"])); 
            for k,v in d["key"].items():
                if k in used: need.append(opts(v))
        CH=t.startswith("mekanism:") and t.split(":")[1] in ("chemical_infusing","activating","centrifuging","washing","crystallizing")
        def oc(k,v,outk=False):
            o=opts(v)
            if t.startswith("mekanism:") and ("chemical" in k or CH and (not outk or t!="mekanism:crystallizing") or (outk and t in("mekanism:oxidizing","mekanism:dissolution","mekanism:chemical_conversion"))):
                return {("chem:"+x[6:] if x.startswith("fluid:") else x) for x in o}
            return o
        for k in INK:
            if k in d: need.append(oc(k,d[k]))
        g=d.get("ingredients")
        if isinstance(g,list):
            for x in g: need.append(opts(x))
        elif isinstance(g,dict):
            if set(g)&{"top","middle","bottom"}: 
                for v in g.values(): need.append(opts(v))
            else: need.append(opts(g))
        for s in d.get("sequence",[]):
            st=s.get("type"); need+= [set(x) for x in MACH.get(st,[]) or []]
            for x in s.get("ingredients",[])[0:]:
                o=opts(x); 
                tr=opts(d.get("transitional_item",{}))|{i for r in s.get("results",[]) for i in opts(r)}
                if o and (o&tr): continue
                need.append(o)
        if t=="createoreexcavation:drilling": need.append(opts("#"+d["drill"]["tag"]) if isinstance(d["drill"],dict) and "tag" in d["drill"] else opts(d["drill"]))
        for vk,pl in(("nodule_field","deep"),("cinder_seam","under"),("mixed_lode","under"),("trinity_bed","crater"),("smoker_field","deep"),("bad_air","under"),("buried_works","under")):
            if d.get("veinId")=="bottledsun:vein/"+vk: need.append({"special:"+pl})
        h=d.get("heat_requirement")
        if h in("heated","superheated"): need.append({"create:blaze_burner","createaddition:liquid_blaze_burner","createdieselgenerators:burner","createpropulsion:solid_burner","createpropulsion:liquid_burner"})
        if h=="superheated": need.append({"create:blaze_cake","special:superheat","sta:yellowcake","bottledsun:cinder"})
        if t.startswith("minecraft:smelt"): need.append({"minecraft:furnace"})
        outs=set()
        for k in OUTK:
            if k in d:
                v=d[k]
                for x in (v if isinstance(v,list) else [v]): 
                    if isinstance(x,dict) and "item" in x and isinstance(x["item"],dict): x=x["item"]
                    outs|=oc(k,x,True)
        for x in ("chemical_outputs",): pass
        if t=="createaddition:rolling" or True: pass
        need=[n for n in need]
        out.append((rid,[frozenset(n) for n in need],outs))
        if t=="mekanism:rotary" and "chemical_input" in d and "chemical_output" in d:
            out.pop()
            mm=[set(x) for x in m]
            out.append((rid+"/a",[frozenset(x) for x in mm+[opts(d["fluid_input"])]],opts(d["chemical_output"])))
            out.append((rid+"/b",[frozenset(x) for x in mm+[opts(d["chemical_input"])]],opts(d["fluid_output"])))
    return out
def F(*a): return frozenset(a)
def extra():
    """in-world processes the recipe book doesn't list"""
    E=[]
    def e(n,outs,*need): E.append(("special:"+n,[F(*x) if isinstance(x,tuple) else F(x) for x in need],set(outs)))
    e("burner_lit",["create:blaze_burner"],"create:empty_blaze_burner","minecraft:blaze_rod")
    e("superheat_biofuel",["special:superheat"],"createaddition:liquid_blaze_burner",("fluid:createdieselgenerators:biodiesel","fluid:createaddition:bioethanol"))
    e("centrifuge",["sta:uranium_hexafluoride","sta:nuclear_waste"],"sta:basic_centrifuge","sta:yellowcake","sta:fluoride")
    e("sta_reactor",["special:sta_reactor"],"sta:steel_vat","sta:fuel_rod","sta:control_rod",("create:mechanical_pump","sta:industrial_pump"),"sta:reactor_heat_pipe","sta:reinforced_tank")
    e("mek_fission",["chem:mekanism:nuclear_waste"],"mekanismgenerators:fission_reactor_casing","mekanismgenerators:fission_reactor_port","mekanismgenerators:fission_fuel_assembly","mekanismgenerators:control_rod_assembly","chem:mekanism:fissile_fuel")
    e("fusion",["special:fusion"],"mekanismgenerators:fusion_reactor_controller","mekanismgenerators:fusion_reactor_frame","mekanismgenerators:fusion_reactor_port","mekanismgenerators:hohlraum","mekanism:laser","mekanism:laser_amplifier",("chem:mekanismgenerators:fusion_fuel",))
    e("lava_bucket",["minecraft:lava_bucket"],"minecraft:bucket"); e("water_bucket",["minecraft:water_bucket"],"minecraft:bucket"); e("milk",["minecraft:milk_bucket"],"minecraft:bucket")
    e("powder",["minecraft:powder_snow_bucket"],"minecraft:bucket")
    e("nether",["special:nether"],"minecraft:flint_and_steel","minecraft:obsidian"); e("end",["special:end"],"special:nether","minecraft:ender_eye")
    e("obsidian",["minecraft:obsidian"],"minecraft:bucket")
    e("mek_antimatter",["chem:mekanism:antimatter"],"mekanism:sps_casing","mekanism:sps_port","mekanism:supercharged_coil","chem:mekanism:polonium")
    e("heavy_water",["fluid:mekanism:heavy_water"],"mekanism:electric_pump","mekanism:upgrade_filter")
    e("crystal",["bottledsun:cherenkov_crystal"],"special:sta_reactor")
    K=["andesite_core","brass_core","deep_core","pressure_core","logic_core","fissile_core","critical_core","plasma_core","bottled_sun","rev10_plan"]
    js=open("overrides/kubejs/server_scripts/55_factory.js").read()
    ords=re.findall(r"\{ units: \d+, parts: \[(.*?)\] \}",js)
    assert len(ords)==10
    for i,o in enumerate(ords):
        need=[tuple(x.split("|")) for x in re.findall(r"\['([^']+)', \d+,",o)]
        e(f"order{i+1}",[f"bottledsun:seal_{i+1}"],"bottledsun:"+K[i],"bottledsun:intake","minecraft:barrel",*need)
    for g,it in((1,"stamping_die"),(2,"pipe_jig"),(4,"casting_mould")): e("perk_"+it,["bottledsun:"+it],f"bottledsun:seal_{g}")
    for pid,st in re.findall(r"\['(\w+)', '[^']+', (\d), '",js.split("patents: [[")[0]+js[js.index("patents: [["):js.index("drones: {")].replace("patents: [[","[")):
        e("patent_"+pid,["bottledsun:patent_"+pid],*(["bottledsun:"+K[int(st)-1]] if int(st) else ["minecraft:stick"]))
    e("ruins",["bottledsun:sealed_patent","bottledsun:sunshard"],"minecraft:stick")
    for dim,goods in re.findall(r"'northstar:(\w+)': \['[^']+', \[(.*?)\]\]",js[js.index("drones: {"):]): e("drone_"+dim,re.findall(r"\['([^']+)', \d+\]",goods+"]"),"bottledsun:drone_pad","bottledsun:prospector_drone","bottledsun:seal_7","special:orbit",*([] if dim in("moon","earth_orbit") else ["northstar:interplanetary_navigator"]))
    # ---- 2.0: new places. Loot from our own chests counts once you can get there
    CH=lambda *n:[i for k in n for i in loot_items(LOOT.get("bottledsun:chests/"+k,{}))]
    BL=lambda *n:[i for k in n for i in [f"bottledsun:{k}"]+list(loot_items(LOOT.get("bottledsun:blocks/"+k,{})))]
    e("under",["special:under"]+CH("under_hall","under_boiler","under_cathedral","under_turbine","under_wreck")+BL("cinder_ore","lost_machine","scrap_heap","slag_crust","fulgurite"),"bottledsun:pit_cage")
    e("deep",["special:deep"]+CH("deep_outpost","deep_lab","deep_leviathan","deep_wreck")+BL("nodule_ore","vent_crystal","manganese_crust","spore_lamp"),"bottledsun:dive_bell",("create:copper_diving_helmet","create:netherite_diving_helmet","mekanism:scuba_mask"))
    e("crater",["special:crater"]+CH("crater_cache","crater_lens","rev8")+BL("crater_glass","crater_rock","fallout_ash","glass_bloom"),"bottledsun:crater_gate")
    e("station",CH("orbital_station","notes_7","space_orbit_freighter","space_orbit_ring","space_orbit_yard","space_pod","space_crate"),"special:orbit")
    e("moonloot",CH("space_moon_freighter","space_moon_observatory","space_moon_outpost"),"special:orbit"); e("planetloot",CH(*[k.split("chests/")[1] for k in LOOT if re.match(r"bottledsun:chests/space_(mars|venus|mercury)",k)]),"special:orbit","northstar:interplanetary_navigator")
    for n in(3,5,7,8): pass
    e("plan",["bottledsun:rev10_plan"],"special:crater",*["bottledsun:notes_%d"%n for n in(3,5,7,8)])
    e("swarm",["special:swarm","bottledsun:swarm_heart"],"dysoncubeproject:em_railejector_controller","dysoncubeproject:beam","dysoncubeproject:solar_sail")
    e("dark",["special:dark"]+["bottledsun:keep_%d"%n for n in range(1,10)]+["bottledsun:sun_%d"%n for n in range(1,10)]+CH(*[k.split("chests/")[1] for k in LOOT if re.match(r"bottledsun:chests/(dark|ld|works)_",k)]),"special:swarm","bottledsun:star_gate")
    e("small",["bottledsun:mask"],"bottledsun:reducer"); e("small_chip",["bottledsun:chip_s"],"bottledsun:mask","bottledsun:clean_bench","bottledsun:doped_wafer")
    e("cruncher",["bottledsun:solution"],"bottledsun:number_cruncher",("bottledsun:chip_c","bottledsun:chip_b","bottledsun:chip_a"))
    e("culture",["bottledsun:culture","bottledsun:spent_jelly"],"bottledsun:culture_jar","bottledsun:culture_tank")
    e("bench",["bottledsun:chip_a","bottledsun:chip_b","bottledsun:chip_c"],"bottledsun:clean_bench","bottledsun:doped_wafer")
    e("camps",["bottledsun:camp_banner","bottledsun:camp_intel"],"bottledsun:brass_core")
    e("quest_sun",["bottledsun:bottled_sun"],"special:fusion")
    e("orbit",["special:orbit"],"northstar:rocket_controls","northstar:rocket_station","northstar:rocket_thruster","northstar:iron_space_suit_chestpiece",("northstar:liquid_oxygen_bucket","fluid:northstar:liquid_oxygen","fluid:northstar:oxygen","fluid:createdieselgenerators:gasoline","fluid:tfmg:gasoline","fluid:northstar:hydrocarbon"))
    NS=lambda pl:[b for b in IDS["block"] if re.match(r"northstar:("+pl+r")_.*(ore|stone|sand|soil|gravel)$",b) and b in ITEMS]
    e("moon",NS("moon")+["northstar:lunar_sapphire_shard","northstar:raw_titanium_ore","northstar:raw_glowstone_ore","bottledsun:helium3"],"special:orbit")
    e("planets",NS("mars|venus|mercury")+["northstar:raw_martian_iron_ore","northstar:raw_tungsten_ore","northstar:volcanic_ash_item"],"special:orbit","northstar:interplanetary_navigator")
    for f in FLUIDS:
        n=f.replace("flowing_","")
        if n+"_bucket" in ITEMS: e("fill_"+n,[n+"_bucket"],"fluid:"+n,"minecraft:bucket")
    e("tfmg_oil",["fluid:tfmg:crude_oil"],"tfmg:pumpjack_base","tfmg:pumpjack_crank","tfmg:pumpjack_hammer")
    e("cdg_oil",["fluid:createdieselgenerators:crude_oil"],"createdieselgenerators:pumpjack_bearing","createdieselgenerators:pumpjack_crank","createdieselgenerators:pumpjack_head","createdieselgenerators:pumpjack_hole")
    e("tfmg_air",["fluid:tfmg:air"],"tfmg:air_intake")
    e("loader",["create_power_loader:andesite_chunk_loader"],"create_power_loader:empty_andesite_chunk_loader","special:nether")
    e("budding",["ae2:certus_quartz_crystal","ae2:certus_quartz_dust"],"ae2:damaged_budding_quartz")
    e("concrete",[i for i in ITEMS if re.match(r"minecraft:\w+_concrete$",i)],"minecraft:white_concrete_powder")
    for b in list(ITEMS):
        # fluids from buckets
        pass
    for f in FLUIDS:
        n=f.replace("flowing_","")
        b=n+"_bucket"
        if b in ITEMS: e("empty_"+n,["fluid:"+n],b)
    e("water",["fluid:minecraft:water"],()) if 0 else None
    return [x for x in E if x]
NAT_RE=r"minecraft:(.*_ore|.*_log|.*_leaves|.*_sapling|.*stem|stone|cobblestone|deepslate|andesite|diorite|granite|tuff|calcite|dripstone_block|pointed_dripstone|dirt|grass_block|podzol|mycelium|coarse_dirt|rooted_dirt|mud|clay|gravel|sand|red_sand|sandstone|red_sandstone|terracotta|.*_terracotta|ice|packed_ice|blue_ice|snow|snow_block|powder_snow|moss_block|kelp|kelp_plant|seagrass|sea_pickle|.*coral.*|wheat|carrots|potatoes|beetroots|melon|pumpkin|sugar_cane|cactus|bamboo|cocoa|sweet_berry_bush|cave_vines|cave_vines_plant|glow_lichen|vine|lily_pad|short_grass|tall_grass|fern|large_fern|dead_bush|.*tulip|dandelion|poppy|blue_orchid|allium|azure_bluet|oxeye_daisy|cornflower|lily_of_the_valley|sunflower|lilac|rose_bush|peony|brown_mushroom.*|red_mushroom.*|mushroom_stem|amethyst_block|amethyst_cluster|obsidian|smooth_basalt|cobweb|sponge|wet_sponge|prismarine|dark_prismarine|prismarine_bricks|sea_lantern|bee_nest|spore_blossom|azalea|flowering_azalea|hanging_roots|big_dripleaf|small_dripleaf|magma_block|crying_obsidian|raw_iron_block|raw_copper_block|sculk.*|spawner)$"
NETHER=r"minecraft:(netherrack|nether_.*ore|soul_sand|soul_soil|basalt|blackstone|gilded_blackstone|glowstone|crimson_.*|warped_.*|shroomlight|nether_wart|nether_wart_block|ancient_debris|magma_block|weeping_vines|twisting_vines|bone_block|nether_bricks)$"
END=r"minecraft:(end_stone|chorus_plant|chorus_flower|purpur_block|end_rod|dragon_egg|shulker_box)$"
MODNAT=r"(biomesoplenty:.*|create:(zinc_ore|deepslate_zinc_ore|asurine|crimsite|limestone|ochrum|scorchia|scoria|veridium)|sta:(.*uranium_ore|fluorite_ore|zirconium_ore|pegmatite|uranium_bearing_pegmatite)|createpropulsion:(deepslate_)?platinum_ore|mekanism:(deepslate_)?(osmium|tin|lead|uranium|fluorite)_ore|mekanism:salt_block|tfmg:.*_ore|tfmg:bauxite|tfmg:galena|tfmg:lignite|tfmg:fireclay|tfmg:sulfur|createdieselgenerators:.*ore|farmersdelight:wild_.*|ae2:(sky_stone_block|quartz_cluster|small_quartz_bud|medium_quartz_bud|large_quartz_bud|flawless_budding_quartz|flawed_budding_quartz|mysterious_cube)|supplementaries:wild_flax)$"
LATE=re.compile(r'create:(brass|precision|electron|blaze_|deployer|mechanical_arm|crushing|railway|sturdy|steam_engine|rotation_speed)|(tfmg|sta|mekanism|mekanismgenerators|ballistix|northstar|createbigcannons|cgs|tacz):|ae2:.*(processor|press|drive|terminal|cell|sky_stone)|minecraft:(netherite_(?!upgrade)|ancient_debris)')
def sources(no_meteor=False):
    base=set(); neth=set(); end=set()
    def add(rx,into):
        for b in IDS["block"]:
            if re.match(rx,b):
                into |= {b}&ITEMS
                n,p=b.split(":"); t=LOOT.get(f"{n}:blocks/{p}")
                if t: into |= loot_items(t)
    add(NAT_RE,base); add(MODNAT,base); add(NETHER,neth); add(END,end)
    for k,v in LOOT.items():
        n,p=k.split(":",1)
        if n=="bottledsun": continue   # ours are handled per place in extra()
        if p.startswith("entities/"):
            tgt=neth if re.search("blaze|ghast|magma_cube|wither|piglin|hoglin|strider|zoglin",p) else end if re.search("shulker|dragon",p) else base
            tgt |= loot_items(v)
        if p.startswith(("gameplay/","archaeology/")): base |= loot_items(v)
        if p.startswith("chests/"):
            tgt=neth if re.search("nether|bastion|ruined",p) else end if "end_city" in p else base
            tgt |= {i for i in loot_items(v) if not LATE.match(i)}
    base |= {"fluid:minecraft:water","fluid:minecraft:lava","minecraft:honeycomb","fluid:tfmg:crude_oil","bottledsun:salvage","bottledsun:works_token","minecraft:turtle_egg","minecraft:egg","minecraft:turtle_scute","minecraft:armadillo_scute","minecraft:ink_sac","minecraft:honey_bottle","minecraft:dragon_breath"}-{"minecraft:dragon_breath"}
    end |= {"minecraft:dragon_breath","minecraft:elytra","minecraft:dragon_egg"}
    return base&(ITEMS|{x for x in base if x.startswith("fluid:")}),neth,end
def solve(RC,base,neth,end,block=(),track=False):
    """earliest reachable set with `block` items made unobtainable"""
    block=set(block); have=set(); why={}
    by={}; cnt=[]; 
    for i,(rid,need,outs) in enumerate(RC):
        cnt.append(len(need))
        for j,n in enumerate(need):
            for o in n: by.setdefault(o,[]).append((i,j))
    done=[set() for _ in RC]; q=[]
    def got(x,w):
        if x in have or x in block: return
        have.add(x); why[x]=w; q.append(x)
    for x in base: got(x,"world")
    for i,(rid,need,outs) in enumerate(RC):
        if not need:
            for o in outs: got(o,rid)
    h=0
    while h<len(q):
        x=q[h]; h+=1
        if x=="special:nether": [got(y,"nether") for y in neth]
        if x=="special:end": [got(y,"end") for y in end]
        for i,j in by.get(x,()):
            if j not in done[i]:
                done[i].add(j)
                if len(done[i])==cnt[i]:
                    for o in RC[i][2]: got(o,RC[i][0])
    return have,why,q
def path(x,why,RC,order,depth=4,ind=0,seen=None):
    seen=seen if seen is not None else set(); rc={r[0]:r for r in RC}; pos={k:i for i,k in enumerate(order)}
    w=why.get(x); print("  "*ind+x,"<-",w)
    if w in rc and depth and x not in seen:
        seen.add(x)
        for n in rc[w][1]:
            c=sorted([o for o in n if o in why],key=lambda o:pos[o])
            if c and why[c[0]]!="world": path(c[0],why,RC,order,depth-1,ind+1,seen)
if __name__=="__main__":
    RC=build(R)+extra(); b,n,e=sources()
    have,why,order=solve(RC,b,n,e)
    print("recipes",len(RC),"reachable",len(have),"unmodelled",UNK)
    for x in sys.argv[1:]:
        if x in have: path(x,why,RC,order,6)
        else: print(x,"UNREACHABLE")
