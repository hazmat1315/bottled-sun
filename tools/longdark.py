"""the Long Dark (bottledsun:long_dark): a flat generator with no layers, so it costs next to nothing. The suns and islands are laid by 59_longdark.js.
Eight more biomes hold the colour that comes back when a sun is lit (applied with /fillbiome), plus one for the ninth."""
import json,os
D="overrides/kubejs/data/bottledsun/"
def w(p,o): os.makedirs(os.path.dirname(D+p),exist_ok=True); json.dump(o,open(D+p,"w"),indent=1)
def wt(*e): return {"type":"minecraft:weighted_state_provider","entries":[{"data":{"Name":n},"weight":k} for n,k in e]}
w("dimension_type/long_dark.json",{"ambient_light":0.1,"bed_works":True,"coordinate_scale":1.0,"effects":"minecraft:the_end","fixed_time":18000,"has_ceiling":False,"has_raids":False,"has_skylight":False,"height":256,"infiniburn":"#minecraft:infiniburn_overworld","logical_height":256,"min_y":0,"monster_spawn_block_light_limit":0,"monster_spawn_light_level":0,"natural":False,"piglin_safe":False,"respawn_anchor_works":False,"ultrawarm":False})
w("dimension/long_dark.json",{"type":"bottledsun:long_dark","generator":{"type":"minecraft:flat","settings":{"biome":"bottledsun:long_dark","features":True,"lakes":False,"layers":[{"block":"minecraft:air","height":1}],"structure_overrides":[]}}})
# islets: lumps of old rock and dark glass, well above and below the sling lanes (y 72 to 150)
ISL={"rock":((("bottledsun:dark_stone",16),("minecraft:basalt",4),("bottledsun:dead_ember",1)),(1.7,2.3,3.0,3.8),8,(24,48)),
"glass":((("minecraft:purple_stained_glass",10),("minecraft:tinted_glass",6),("minecraft:amethyst_block",3)),(1.2,1.6,2.1,2.7),10,(174,214)),
"high":((("bottledsun:dark_stone",12),("minecraft:crying_obsidian",3),("minecraft:amethyst_block",1)),(1.7,2.2,3.2,4.2),14,(172,206))}
for k,(mix,r,every,h) in ISL.items():
    w(f"worldgen/configured_feature/dark_islet_{k}.json",{"type":"minecraft:geode","config":{"blocks":{"filling_provider":wt(*mix),"inner_layer_provider":wt(*mix),"alternate_inner_layer_provider":wt(*mix),"middle_layer_provider":wt(*mix),"outer_layer_provider":wt(*mix[:2]),"inner_placements":[{"Name":mix[0][0]}],"cannot_replace":"#minecraft:features_cannot_replace","invalid_blocks":"#bottledsun:none"},"layers":{"filling":r[0],"inner_layer":r[1],"middle_layer":r[2],"outer_layer":r[3]},"crack":{"generate_crack_chance":0.0,"base_crack_size":0.0,"crack_point_offset":0},"use_potential_placements_chance":0.0,"use_alternate_layer0_chance":0.1,"placements_require_layer0_alternate":True,"outer_wall_distance":{"type":"minecraft:uniform","min_inclusive":4,"max_inclusive":6},"distribution_points":{"type":"minecraft:uniform","min_inclusive":3,"max_inclusive":4},"point_offset":{"type":"minecraft:uniform","min_inclusive":1,"max_inclusive":2},"min_gen_offset":-16,"max_gen_offset":16,"noise_multiplier":0.05,"invalid_blocks_threshold":100000}})
    w(f"worldgen/placed_feature/dark_islet_{k}.json",{"feature":f"bottledsun:dark_islet_{k}","placement":[{"type":"minecraft:rarity_filter","chance":every},{"type":"minecraft:in_square"},{"type":"minecraft:height_range","height":{"type":"minecraft:uniform","min_inclusive":{"absolute":h[0]},"max_inclusive":{"absolute":h[1]}}}]})
F=[f"bottledsun:dark_islet_{k}" for k in ISL]
SP={k:[] for k in("ambient","axolotls","creature","misc","monster","underground_water_creature","water_ambient","water_creature")}
# the End sky multiplies fog by 0.15, so these are much brighter than they look in game
def biome(name,fog,water,part,prob,music,mood):
    fx={"fog_color":fog,"sky_color":0,"water_color":water,"water_fog_color":329011,"particle":{"options":part,"probability":prob},"music":{"sound":music,"min_delay":1200,"max_delay":6000,"replace_current_music":False}}
    if mood: fx["mood_sound"]={"sound":"minecraft:ambient.cave","tick_delay":6000,"block_search_extent":8,"offset":2.0}
    w(f"worldgen/biome/{name}.json",{"carvers":{},"downfall":0.0,"effects":fx,"features":[F],"has_precipitation":False,"spawn_costs":{},"spawners":SP,"temperature":0.5})
biome("long_dark",0x5A3CA8,0x2B1B55,{"type":"minecraft:white_ash"},0.002,"minecraft:music.end",True)
RGB=[(1,.42,.18),(1,.68,.12),(.62,.92,1),(.35,1,.5),(.15,.6,1),(.82,1,.2),(.72,.4,1),(1,.72,.95),(1,.86,.45)]   # same as BK.suns in 59_longdark.js
for i,c in enumerate(RGB):
    v=0
    for x in c: v=v*256+int(255*x)
    biome(f"kindled_{i+1}",v,v,{"type":"minecraft:dust","color":[round(x,2) for x in c],"scale":1.2},0.004,"minecraft:music.creative",False)
