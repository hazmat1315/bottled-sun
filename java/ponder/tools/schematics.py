#!/usr/bin/env python3
"""Draws every schematic the ponder scenes stand on.  python3 tools/schematics.py  (build.sh runs it)
One function per schematic, named in the @scene line. x runs east, z runs south, y 0 is the base plate.
The camera looks at the NORTH side (left on screen) and the WEST side (right on screen), so keep x and z small for whatever matters
and hide the cogs at the far edges. Block ids are checked against server/kubejs/dump_ids.json when that file is there."""
import json, math, pathlib, re, sys
import nbtlib
from nbtlib import Byte, Compound, File, Float, Int, IntArray, List, String
HERE = pathlib.Path(__file__).resolve().parent
OUT = HERE.parent / "src/main/resources/assets/haldenponder/ponder"
DUMP = HERE.parent.parent / "server/kubejs/dump_ids.json"
SCENES = {}
def scene(name, w, h, d, off=0, plate=None):
    def deco(fn): SCENES[name] = (fn, w, h, d, off, plate if plate is not None else min(w, d) - 1 - off); return fn
    return deco
STEP = {"west": (-1, 0), "east": (1, 0), "north": (0, -1), "south": (0, 1)}
class Plan:
    def __init__(s, w, h, d, off, plate):
        s.size, s.b, s.nbt = (w, h, d), {}, {}
        for x in range(off, off + plate):
            for z in range(off, off + plate): s.put(x, 0, z, "white_concrete" if (x + z) % 2 else "snow_block")
    def put(s, x, y, z, block, **nbt):
        assert 0 <= x < s.size[0] and 0 <= y < s.size[1] and 0 <= z < s.size[2], f"{block} at {x} {y} {z} is outside {s.size}"
        if ":" not in block.split("[")[0]: block = "minecraft:" + block
        s.b[x, y, z] = block; s.nbt.pop((x, y, z), None)
        if nbt: s.nbt[x, y, z] = nbt
    def fill(s, x, y, z, X, Y, Z, block):
        for i in range(x, X + 1):
            for j in range(y, Y + 1):
                for k in range(z, Z + 1): s.put(i, j, k, block)
    # ---- Create parts
    def turn(s, x, y, z, kind, axis, rpm): s.put(x, y, z, f"create:{kind}[axis={axis},waterlogged=false]", id=String("create:simple_kinetic"), Speed=Float(rpm))
    def belt(s, x, z, X, Z, rpm=64, y=1):
        """from the first block to the last, running that way. Returns the signed speed, for whatever drives it"""
        f = "east" if X > x else "west" if X < x else "south" if Z > z else "north"; n = abs(X - x) + abs(Z - z) + 1; sp = rpm if f in ("west", "south") else -rpm
        for i in range(n):
            p = (x + STEP[f][0] * i, y, z + STEP[f][1] * i)
            head = {"IsController": Byte(1), "Inventory": Compound({"Items": List[Compound](), "PositiveOrder": Byte(1)})} if i == 0 else {"IsController": Byte(0)}   # Create's own ponder plugin tells the others who is in charge
            s.put(*p, f"create:belt[casing=false,facing={f},part={'start' if i == 0 else 'end' if i == n - 1 else 'middle'},slope=horizontal,waterlogged=false]", id=String("create:belt"), Speed=Float(sp), Index=Int(i), Length=Int(n), Casing=String("NONE"), **head)
        return sp
    def drive(s, x, y, z, axis, to, sp):
        """a shaft from here to the far edge, and two cogs there going over the side"""
        end = s.size[0] - 1 if axis == "x" else s.size[2] - 1
        for i in range(to, end): s.turn(*((i, y, z) if axis == "x" else (x, y, i)), "shaft", axis, sp)
        s.turn(*((end, y, z) if axis == "x" else (x, y, end)), "cogwheel", axis, sp)
        s.turn(*((end, y - 1, z + 1) if axis == "x" else (x + 1, y - 1, end)), "large_cogwheel", axis, -sp / 2)
    def funnel(s, x, y, z, away, kind="andesite", shape="retracted"): s.put(x, y, z, f"create:{kind}_belt_funnel[facing={away},powered=false,shape={shape},waterlogged=false]", id=String("create:funnel"))
    def barrel(s, x, y, z): s.put(x, y, z, "barrel[facing=up,open=false]")
    def save(s, path, known):
        pal, index, blocks = [], {}, List[Compound]()
        for (x, y, z), name in sorted(s.b.items(), key=lambda q: (q[0][1], q[0][2], q[0][0])):
            if name not in index:
                m = re.fullmatch(r"([a-z0-9_.:/]+)(?:\[(.*)\])?", name); assert m, name
                if known and m[1] not in known: raise SystemExit(f"{path.name}: there is no block called {m[1]}")
                c = Compound({"Name": String(m[1])})
                if m[2]: c["Properties"] = Compound({k: String(v) for k, v in (q.split("=") for q in m[2].split(","))})
                index[name] = len(pal); pal.append(c)
            e = Compound({"pos": List[Int]([Int(x), Int(y), Int(z)]), "state": Int(index[name])})
            if (x, y, z) in s.nbt: e["nbt"] = Compound(s.nbt[x, y, z])
            blocks.append(e)
        path.parent.mkdir(parents=True, exist_ok=True)
        File(Compound({"size": List[Int]([Int(v) for v in s.size]), "entities": List[Compound](), "blocks": blocks, "palette": List[Compound](pal), "DataVersion": Int(3955)}), gzipped=True).save(path)
        return len(blocks)
B = "bottledsun:"

# ------------------------------------------------------------------ the factory floor
@scene("intake/orders", 10, 6, 10)
def _(p):
    p.fill(3, 1, 3, 5, 1, 5, B + "works_plating")
    for x in range(3, 6):
        for z in range(3, 6): p.barrel(x, 2, z)
    p.put(4, 3, 4, B + "intake")
    p.drive(0, 1, 4, "z", 5, p.belt(0, 4, 2, 4)); p.funnel(2, 2, 4, "west")
    p.drive(4, 1, 0, "x", 5, p.belt(4, 0, 4, 2)); p.funnel(4, 2, 2, "north")
    p.put(3, 3, 3, "hopper[facing=down,enabled=true]")
@scene("intake/seals", 10, 7, 10)
def _(p):
    for x, z in ((3, 3), (5, 3), (3, 5), (5, 5)): p.fill(x, 1, z, x, 2, z, B + "works_brick")
    for x in range(3, 6):
        for z in range(3, 6): p.barrel(x, 3, z)
    p.put(4, 4, 4, B + "intake")
    p.put(4, 2, 4, "create:brass_funnel[facing=down,extracting=true,powered=false,waterlogged=false]", id=String("create:funnel"))
    p.drive(4, 1, 4, "z", 5, p.belt(4, 4, 1, 4)); p.put(0, 1, 4, B + "works_plating"); p.barrel(0, 2, 4); p.funnel(1, 2, 4, "east")
def onebarrel(p, top, base="works_plating"):
    p.put(3, 1, 3, B + base); p.barrel(3, 2, 3); p.put(3, 3, 3, B + top)
@scene("surplus_bin/intro", 8, 6, 8)
def _(p):
    onebarrel(p, "surplus_bin")
    p.drive(0, 1, 3, "z", 4, p.belt(0, 3, 2, 3)); p.funnel(2, 2, 3, "west")
    p.drive(3, 1, 2, "x", 4, p.belt(3, 2, 3, 1)); p.funnel(3, 2, 2, "north", "brass"); p.put(3, 1, 0, B + "works_brick"); p.barrel(3, 2, 0); p.funnel(3, 2, 1, "south")
@scene("dispatch_hatch/orders", 8, 7, 8)
def _(p):
    onebarrel(p, "dispatch_hatch", "works_brick")
    p.drive(3, 1, 0, "x", 4, p.belt(3, 0, 3, 2)); p.funnel(3, 2, 2, "north")
    p.put(5, 1, 5, B + "works_sign_nine"); p.put(5, 2, 5, B + "works_lamp")
@scene("drone_pad/flights", 8, 10, 8)
def _(p):
    p.fill(2, 1, 2, 4, 1, 4, B + "works_plating"); p.put(2, 1, 2, B + "hazard_plating"); p.put(4, 1, 2, B + "hazard_plating"); p.put(2, 1, 4, B + "hazard_plating"); p.put(4, 1, 4, B + "hazard_plating")
    p.barrel(3, 2, 3); p.put(3, 3, 3, B + "drone_pad"); p.put(3, 2, 2, "hopper[facing=south,enabled=true]")
    sp = p.belt(2, 3, 1, 3); p.funnel(2, 2, 3, "west", "brass"); p.funnel(1, 2, 3, "east"); p.put(0, 1, 3, B + "works_brick"); p.barrel(0, 2, 3)
    p.drive(1, 1, 3, "z", 4, sp)

# ------------------------------------------------------------------ the Bottle. Same sums as bfLayer in 55_factory.js
RAD = [4] * 11 + [3, 3] + [2] * 6
def ring(r, fill): return [(x, z) for x in range(-r, r + 1) for z in range(-r, r + 1) if math.hypot(x, z) < r + .5 and (fill or math.hypot(x, z) >= r - .5)]
def layer(y):
    r = RAD[y] if y < 18 else 0; o = []
    if y == 0: return [(x, -1, z, "bottle_frame") for x, z in ring(r, True) if x or z] + [(x, 0, z, "bottle_frame") for x, z in ring(r, False) if not (z == r and abs(x) <= 1)]
    if y == 18: return [(x, 8, z, "bottle_frame") for x, z in ring(7, False)]
    if y == 19: return [(x, 12, z, "bottle_frame" if i % 3 else "bottle_light_gold") for i, (x, z) in enumerate(ring(9, False))]
    if y == 17: return [(x, y, z, "bottle_frame") for x, z in ring(r, True)]
    shelf = RAD[y - 1] > r
    for x, z in ring(RAD[y - 1] if shelf else r, shelf):
        if shelf and math.hypot(x, z) < r - .5: continue
        if y < 3 and z == r and abs(x) <= 1: continue
        rib = x == 0 or z == 0 or y == 10
        o.append((x, y, z, "bottle_frame" if rib and not (y < 3 and z == r) else "bottle_glass"))
    return o
@scene("bottle_plinth/growth", 19, 21, 19, 3, 13)
def _(p):
    p.put(9, 1, 9, B + "works_brick"); p.put(9, 2, 9, B + "bottle_plinth")
    for y in range(20):
        for x, h, z, b in layer(y): p.put(9 + x, 2 + h, 9 - z, B + b)   # turned round, so that the door faces the camera
    for x in range(-2, 3):
        for y in range(-2, 3):
            for z in range(-2, 3):
                if x * x + y * y + z * z < 5.6: p.put(9 + x, 9 + y, 9 + z, B + "bottle_light")
@scene("bottle_plinth/fittings", 6, 6, 6)
def _(p):
    p.fill(1, 1, 1, 3, 1, 3, B + "bottle_frame"); p.put(2, 2, 2, B + "bottle_plinth")
    for x, z in ((1, 1), (3, 1), (1, 3), (3, 3)): p.put(x, 2, z, B + "bottle_glass")
@scene("smog_scrubber/air", 8, 7, 8)
def _(p):
    p.put(2, 1, 2, B + "works_plating"); p.barrel(2, 2, 2); p.put(2, 3, 2, B + "smog_scrubber")
    p.drive(2, 1, 0, "x", 3, p.belt(2, 0, 2, 1)) ; p.funnel(2, 2, 1, "north")
    for x, z in ((4, 5), (5, 3)): p.put(x, 1, z, "create:blaze_burner[blaze=kindled,facing=north,waterlogged=false]", id=String("create:blaze_heater"), fuelLevel=Int(1), burnTimeRemaining=Int(9999)); p.put(x, 2, z, "create:basin")
    p.put(5, 1, 5, "furnace[facing=north,lit=true]"); p.put(5, 2, 5, B + "works_brick"); p.put(5, 3, 5, B + "works_brick"); p.put(5, 4, 5, "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")

# ------------------------------------------------------------------ the Deep. Same shell as BD_SHELL in 56_depths.js
SHELL = [(x, y, z, "hull_plating" if y < 0 or x == 0 or z == 0 or y == 4 else "hull_glass") for x in range(-7, 8) for y in range(-3, 8) for z in range(-7, 8)
         if (math.sqrt(x * x + y * y + z * z) < 7.5 if y == -3 else 6.5 <= math.sqrt(x * x + y * y + z * z) < 7.5) and not (z == 7 and x == 0 and y in (-2, -1))]
def dome(p, cx, oy, cz):
    for x, y, z, b in SHELL: p.put(cx + x, oy + y, cz - z, B + b)
    for x, z in ((4, 4), (-4, 4), (4, -4), (-4, -4)): p.put(cx + x, oy - 3, cz + z, B + "hull_light")
    p.put(cx, oy - 2, cz - 7, "waxed_copper_door[facing=north,half=lower,hinge=left,open=false,powered=false]"); p.put(cx, oy - 1, cz - 7, "waxed_copper_door[facing=north,half=upper,hinge=left,open=false,powered=false]")
def seabed(p, w, off=0):
    for x in range(off, w):
        for z in range(off, w):
            n = (x * 7 + z * 13 + x * z * 3) % 11
            p.put(x, 1, z, "gravel" if n < 3 else "sand" if n < 9 else "clay")
def core(p): p.put(8, 3, 8, B + "hull_plating"); p.barrel(8, 4, 8); p.put(8, 5, 8, B + "habitat_core")
@scene("habitat_core/dome", 17, 13, 17, 0, 17)
def _(p):
    seabed(p, 17); p.fill(0, 2, 0, 16, 4, 16, "water"); core(p); p.put(16, 12, 16, "light[level=0,waterlogged=false]")   # that one is invisible, and there because ponder sets no blocks outside the box a schematic fills. DepthScenes builds the dome block by block
@scene("habitat_core/breach", 17, 13, 17, 0, 17)
def _(p):
    seabed(p, 17)
    for x in range(17):
        for y in (2, 3, 4):
            for z in range(17):
                if math.sqrt((x - 8) ** 2 + (y - 5) ** 2 + (z - 8) ** 2) >= 7.5: p.put(x, y, z, "water")
    dome(p, 8, 5, 8); core(p)
@scene("dive_bell/descent", 8, 6, 8)
def _(p):
    for x in range(7):
        for z in range(7):
            if x < 4 and 1 <= z <= 5 and x >= 1: p.put(x, 1, z, "water")
            else: p.put(x, 1, z, "sand" if (x * 3 + z) % 5 else "sandstone")
    p.put(4, 2, 3, B + "dive_bell")
    p.put(5, 2, 5, "sugar_cane[age=0]"); p.put(5, 3, 5, "sugar_cane[age=0]"); p.put(4, 1, 5, "sand")
    p.put(4, 1, 3, "water")
def pad(p, y, plate, lamp, back, grille=None):
    """the arrival pad from bdPad: 7 wide with the corners off, a lamp two out on each diagonal, the way home in the middle"""
    for a in range(-3, 4):
        for b in range(-3, 4):
            if abs(a) == 3 and abs(b) == 3: continue
            p.put(4 + a, y, 4 + b, B + (lamp if abs(a) == 2 and abs(b) == 2 else plate if (a + b) % 2 or not grille else grille))
    p.put(4, y + 1, 4, B + back)
@scene("dive_bell/arrival", 10, 9, 10)
def _(p):
    seabed(p, 9); pad(p, 2, "hull_plating", "hull_light", "dive_bell")
    for x in range(9):
        for z in range(9):
            if (x, 2, z) not in p.b: p.put(x, 2, z, "water")
    p.put(0, 2, 7, B + "smoker_vent"); p.put(1, 2, 0, B + "vent_crystal"); p.put(8, 2, 1, B + "nodule_ore"); p.put(8, 2, 7, B + "ooze_bed"); p.put(8, 3, 7, B + "spore_lamp[waterlogged=false]")
@scene("pit_cage/descent", 8, 7, 8)
def _(p):
    p.fill(0, 1, 0, 6, 1, 6, "deepslate"); p.fill(5, 2, 0, 6, 5, 6, "deepslate"); p.fill(0, 2, 5, 6, 5, 6, "deepslate")
    for q, b in (((5, 3, 2), "deepslate_iron_ore"), ((3, 3, 5), "deepslate_diamond_ore"), ((5, 4, 4), "deepslate_redstone_ore[lit=false]"), ((1, 2, 5), "deepslate_gold_ore")): p.put(*q, b)
    p.put(2, 2, 2, B + "pit_cage"); p.put(4, 2, 4, "lantern[hanging=false,waterlogged=false]")
@scene("pit_cage/arrival", 10, 9, 10)
def _(p):
    p.fill(0, 1, 0, 8, 1, 8, "deepslate_tiles")
    for x, z in ((0, 0), (8, 8), (8, 0), (0, 8)): p.put(x, 1, z, "magma_block")
    pad(p, 2, "rust_plating", "works_lamp", "pit_cage", "rust_grille"); p.put(8, 2, 8, B + "lost_machine"); p.put(8, 3, 8, B + "lost_machine"); p.put(0, 2, 8, B + "cinder_ore"); p.put(8, 2, 0, B + "scrap_heap")
@scene("crater_gate/crossing", 10, 9, 10)
def _(p):
    p.fill(1, 1, 1, 7, 1, 7, B + "crater_rock")
    pad(p, 2, "works_plating", "works_lamp", "crater_gate"); p.put(0, 1, 8, B + "crater_glass"); p.put(8, 1, 8, B + "crater_glass"); p.put(8, 2, 8, B + "crater_glass"); p.put(8, 1, 7, B + "crater_glass"); p.put(8, 1, 0, B + "fallout_ash"); p.put(7, 1, 8, B + "bloom_bed"); p.put(7, 2, 8, B + "glass_bloom")
@scene("coolant_post/cooling", 10, 7, 10)
def _(p):
    for x in range(9):
        for z in range(9): p.put(x, 1, z, B + ("rust_grille" if (x * 5 + z * 3) % 7 == 0 else "rust_plating"))
    for x, z in ((8, 7), (8, 8), (7, 8)): p.put(x, 1, z, "magma_block")
    p.barrel(4, 2, 4); p.put(4, 3, 4, B + "coolant_post"); p.put(4, 2, 3, "hopper[facing=south,enabled=true]")

# ------------------------------------------------------------------ raiders, and what to do about them
@scene("camp_heart/shielded", 17, 9, 17, 0, 17)
def _(p):
    for x in range(1, 16):
        for z in range(1, 16):
            if math.hypot(x - 8, z - 8) < 8: p.put(x, 1, z, ("coarse_dirt", "gravel", "dirt")[(x * 7 + z * 5 + x * z) % 3])
    p.fill(7, 1, 7, 9, 1, 9, B + "hazard_plating"); p.put(8, 2, 8, B + "camp_heart")
    for x, z in ((3, 3), (13, 3), (3, 13), (13, 13)): p.fill(x, 2, z, x, 4, z, B + "works_plating"); p.put(x, 5, z, B + "camp_shield"); p.put(x, 6, z, "lightning_rod[facing=up,powered=false,waterlogged=false]")
    for d in range(-2, 3):   # a tent, as in bcPlan
        for x, y in ((10, 2), (14, 2), (11, 3), (13, 3), (12, 4)): p.put(x, y, 8 + d, "orange_wool")
    p.barrel(9, 2, 10)
    p.put(8, 2, 5, B + "camp_banner"); p.put(6, 2, 10, "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]"); p.put(5, 2, 10, "hay_block[axis=y]")
@scene("launch_pad/setup", 8, 9, 8)
def _(p):
    p.fill(1, 1, 1, 5, 1, 5, B + "works_plating")
    for i in range(1, 6): p.put(i, 1, 1, B + "hazard_plating"); p.put(i, 1, 5, B + "hazard_plating")
    # the panel looks away from the platform, the frame stands on the far side of it: that is how the panel searches
    p.put(2, 2, 3, "ballistix:launchercontrolpaneltier1[facing=west]"); p.put(3, 2, 3, "ballistix:launcherplatformtier1[facing=west]"); p.put(4, 2, 3, "ballistix:launchersupportframetier1[facing=east]")

# ------------------------------------------------------------------ the swarm
def deck(p):
    """up on legs, because everything these two machines have to do with the rest of the factory happens underneath them"""
    p.fill(2, 3, 2, 4, 3, 4, B + "works_plating"); p.fill(1, 1, 1, 5, 1, 5, B + "works_brick")
    for x, z in ((4, 2), (2, 4), (4, 4)): p.put(x, 2, z, B + "works_panel")   # no leg at the front corner: it would stand between the camera and the middle
@scene("railgun/swarm", 8, 11, 8)
def _(p):
    deck(p); del p.b[3, 3, 3]; p.put(3, 1, 3, B + "works_grille")
    p.put(3, 4, 3, "dysoncubeproject:em_railejector_controller", currentPitch=Float(90), currentYaw=Float(180), targetPitch=Float(90), targetYaw=Float(180))
@scene("ray_receiver/power", 8, 12, 8)
def _(p):
    deck(p); p.put(3, 3, 3, "mekanism:steel_casing"); p.put(3, 2, 3, "waxed_copper_block"); p.put(3, 1, 3, "waxed_copper_block"); p.put(2, 1, 3, "waxed_copper_block"); p.put(1, 1, 3, "waxed_copper_block"); p.put(0, 1, 3, "waxed_copper_block")
    p.put(3, 4, 3, "dysoncubeproject:ray_receiver_controller")

# ------------------------------------------------------------------ chips and living things
@scene("clean_bench/grades", 8, 7, 8)
def _(p):
    p.fill(1, 1, 1, 5, 1, 5, "smooth_quartz"); p.barrel(3, 2, 3); p.put(3, 3, 3, B + "clean_bench")
    p.fill(1, 5, 1, 5, 5, 5, "white_stained_glass"); p.fill(5, 2, 1, 5, 4, 5, "white_concrete"); p.fill(1, 2, 5, 5, 4, 5, "white_concrete"); p.put(3, 5, 3, B + "works_lamp")
@scene("ooze_bed/lamps", 8, 6, 8)
def _(p):
    seabed(p, 7)
    for x in (1, 2, 3): p.put(x, 2, 2, B + "ooze_bed"); p.put(x, 3, 2, B + "spore_lamp[waterlogged=false]")
    p.put(1, 3, 3, "create:mechanical_drill[facing=north,waterlogged=false]", id=String("create:drill"), Speed=Float(64))
    p.drive(1, 3, 3, "z", 4, 64)
@scene("smoker_vent/heat", 8, 9, 8)
def _(p):
    seabed(p, 7); hot = B + "smoker_vent[blaze=kindled]"
    p.put(1, 2, 4, hot); p.put(1, 3, 4, "create:basin"); p.put(1, 5, 4, "create:mechanical_mixer", id=String("create:mechanical_mixer"), Speed=Float(64))
    p.turn(1, 5, 5, "cogwheel", "y", -64)
    for y in (2, 3, 4): p.turn(1, y, 5, "shaft", "y", -64)
    # a small boiler: the corner tank is in charge, the others know where it is
    p.fill(4, 2, 1, 5, 2, 2, hot)
    for x in (4, 5):
        for z in (1, 2):
            for y in (3, 4):
                who = {"Size": Int(2), "Height": Int(2), "Window": Byte(0), "Boiler": Compound({"ActiveHeat": Int(4), "Engines": Int(1), "Supply": Float(20)})} if (x, y, z) == (4, 3, 1) else {"Controller": IntArray([4, 3, 1])}
                p.put(x, y, z, f"create:fluid_tank[bottom={'true' if y == 3 else 'false'},top={'true' if y == 4 else 'false'},shape=plain,light_level=0]", id=String("create:fluid_tank"), LastKnownPos=IntArray([x, y, z]), **who)
    p.put(3, 4, 1, "create:steam_engine[face=wall,facing=west,waterlogged=false]"); p.put(1, 4, 1, "create:powered_shaft[axis=z,waterlogged=false]", id=String("create:powered_shaft"), Speed=Float(32))
    p.turn(1, 4, 0, "shaft", "z", 32); p.turn(1, 4, 2, "large_cogwheel", "z", 32)
    p.put(4, 2, 5, hot); p.put(4, 2, 6, "create:encased_fan[facing=north]", id=String("create:encased_fan"), Speed=Float(64))

# ------------------------------------------------------------------ space, and the Long Dark
@scene("relay_mast/jobs", 8, 8, 8)
def _(p):
    p.fill(0, 1, 0, 6, 1, 6, "northstar:moon_sand")
    for q in ((1, 1, 5), (5, 1, 1), (4, 1, 5)): p.put(*q, "northstar:moon_stone")
    p.put(3, 1, 3, B + "works_plating"); p.barrel(3, 2, 3); p.put(3, 3, 3, B + "relay_mast"); p.put(3, 2, 2, "hopper[facing=south,enabled=true]")
    p.put(6, 2, 6, "northstar:moon_stone"); p.put(6, 2, 5, "northstar:moon_stone")
@scene("star_gate/ring", 12, 12, 12, 0, 11)
def _(p):
    p.put(5, 1, 5, B + "star_gate")
    for a in range(-4, 5):
        for h in range(0, 9):
            d = math.hypot(a, h - 4)
            if (a or h) and d < 4.5: p.put(5 + a, 1 + h, 5, B + ("gate_ring" if d >= 3.5 else "gate_veil"))
@scene("ignition_dock/relight", 13, 11, 13, 0, 12)
def _(p):
    p.fill(1, 1, 1, 6, 1, 6, B + "dark_stone"); p.fill(2, 1, 2, 4, 1, 4, B + "dark_tile")
    for x in range(2, 5):
        for z in range(2, 5): p.barrel(x, 2, z)
    p.put(3, 3, 3, B + "dead_dock"); p.put(1, 2, 6, B + "dark_pylon"); p.put(1, 3, 6, B + "dark_pylon"); p.put(1, 4, 6, B + "pylon_light"); p.put(6, 2, 1, B + "sling_pad"); 
    for x in range(-3, 4):
        for y in range(-3, 4):
            for z in range(-3, 4):
                d = math.sqrt(x * x + y * y + z * z)
                if d < 3.3: p.put(8 + x, 6 + y, 8 + z, B + ("dead_ember" if (x * 5 + y * 3 + z * 7) % 6 == 0 else "crust_2"))
@scene("star_uplink/post", 10, 9, 10)
def _(p):
    p.fill(3, 1, 3, 5, 1, 5, B + "dark_tile")
    for x in range(3, 6):
        for z in range(3, 6): p.barrel(x, 2, z)
    p.put(4, 3, 4, B + "star_uplink")
    p.drive(0, 1, 4, "z", 5, p.belt(0, 4, 2, 4)); p.funnel(2, 2, 4, "west")

# ------------------------------------------------------------------ the collider. Pipes know their own shape: the two sides that are open
C = "haldencollider:"
def track(p, x0, z0, x1, z1, y, parts, corner="bending_magnet"):
    """a closed ring of beam pipe. parts: what stands where instead of a straight pipe, as (x, z): name. The way it runs is worked out here"""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            ew, ns = z in (z0, z1), x in (x0, x1)
            if not (ew or ns): continue
            if ew and ns: p.put(x, y, z, f"{C}{corner}[scorched=false,shape={'s' if z == z0 else 'n'}{'e' if x == x0 else 'w'}]"); continue
            what = parts.get((x, z), "beam_pipe"); axis = "x" if ew else "z"
            if what == "beam_pipe": p.put(x, y, z, f"{C}beam_pipe[scorched=false,shape={'ew' if ew else 'ns'}]")
            elif what == "collider_controller": p.put(x, y, z, f"{C}{what}[active=false,facing={'north' if ew else 'west'}]")
            elif what == "accelerator_cavity": p.put(x, y, z, f"{C}{what}[axis={axis},scorched=false]")
            elif what.startswith("detector"): p.put(x, y, z, f"{C}detector[axis={axis},formed={'true' if what.endswith('!') else 'false'}]")
            else: p.put(x, y, z, f"{C}{what}[axis={axis}]")
def hall(p, cx, cy, cz, formed="false"):
    """40 shells and 80 yokes round a detector whose tube runs along x"""
    for x in range(cx - 2, cx + 3):
        for y in range(-2, 3):
            for z in range(-2, 3):
                r = max(abs(y), abs(z))
                if r: p.put(x, cy + y, cz + z, f"{C}detector_{'tracker' if r == 1 else 'yoke'}[formed={formed}]")
def posts(p, *at):
    for x, z in at: p.fill(x, 1, z, x, 2, z, B + "works_brick")
@scene("collider/ring", 9, 6, 9, 0, 9)
def _(p):
    posts(p, (0, 0), (8, 0), (0, 8), (8, 8))
    track(p, 0, 0, 8, 8, 3, {(4, 0): "collider_controller", (0, 4): "injector", (2, 0): "accelerator_cavity", (6, 0): "accelerator_cavity", (8, 3): "accelerator_cavity", (8, 5): "accelerator_cavity", (0, 2): "cryo_pump", (0, 6): "cryo_pump", (4, 8): "detector"}, "beam_pipe")   # the scene swaps the corners
@scene("collider/hall", 11, 7, 11, 0, 11)
def _(p):
    posts(p, (0, 5), (10, 5))
    for x in range(11): p.put(x, 3, 5, C + ("detector[axis=x,formed=false]" if x == 5 else "beam_pipe[scorched=false,shape=ew]"))
    hall(p, 5, 3, 5)
@scene("collider/cold", 13, 7, 13, 0, 12)
def _(p):
    posts(p, (0, 5), (11, 5), (0, 11), (11, 11))
    track(p, 0, 5, 11, 11, 3, {(1, 5): "cryo_pump", (2, 5): "cryo_pump", (3, 5): "accelerator_cavity", (4, 5): "accelerator_cavity", (8, 5): "detector!", (0, 7): "collider_controller", (0, 9): "injector"})
    hall(p, 8, 3, 5, "true")
    p.put(1, 4, 5, "hopper[facing=down,enabled=true]")
    p.fill(4, 1, 5, 4, 2, 5, "waxed_copper_block"); p.fill(4, 1, 0, 4, 1, 4, "waxed_copper_block")
    p.drive(8, 1, 2, "x", 9, p.belt(8, 2, 8, 1)); p.funnel(8, 2, 2, "north", "brass"); p.put(8, 1, 0, B + "works_brick"); p.barrel(8, 2, 0); p.funnel(8, 2, 1, "south")

# ------------------------------------------------------------------ living computers. look: 0 empty, 1 to 9 a kind that is awake, 10 to 18 the same ones asleep
def inout(p, top):
    """one barrel, a belt that brings things from the west and one that takes them away to the north"""
    onebarrel(p, top)
    p.drive(0, 1, 3, "z", 4, p.belt(0, 3, 2, 3)); p.funnel(2, 2, 3, "west")
    p.drive(3, 1, 2, "x", 4, p.belt(3, 2, 3, 1)); p.funnel(3, 2, 2, "north", "brass"); p.put(3, 1, 0, B + "works_brick"); p.barrel(3, 2, 0); p.funnel(3, 2, 1, "south")
@scene("culture_tank/first", 8, 7, 8)
def _(p):
    inout(p, "culture_tank[look=0]"); p.fill(4, 1, 3, 4, 2, 3, B + "works_brick"); p.put(4, 3, 3, B + "culture_tank[look=0]"); p.put(1, 1, 1, "composter[level=0]")
@scene("culture_tank/company", 8, 6, 8)
def _(p):
    p.fill(1, 1, 2, 3, 1, 3, B + "works_plating"); p.barrel(2, 1, 2)
    for x, z, k in ((1, 2, 2), (2, 2, 4), (3, 2, 3), (1, 3, 5), (2, 3, 4), (3, 3, 7)): p.put(x, 2, z, B + f"culture_tank[look={k}]")
    p.fill(0, 1, 2, 0, 1, 3, "packed_ice"); p.fill(5, 1, 2, 5, 1, 3, "magma_block")
@scene("culture_nursery/breed", 8, 7, 8)
def _(p):
    onebarrel(p, "culture_nursery[look=0]")
    for x, k in ((2, 1), (4, 2)): p.fill(x, 1, 3, x, 2, 3, B + "works_brick"); p.put(x, 3, 3, B + f"culture_tank[look={k}]")
    p.drive(3, 1, 0, "x", 4, p.belt(3, 0, 3, 2)); p.funnel(3, 2, 2, "north")
@scene("seed_bank/copies", 8, 6, 8)
def _(p): p.put(3, 1, 3, B + "works_plating"); p.put(3, 2, 3, B + "seed_bank"); p.put(5, 1, 1, B + "works_plating"); p.put(5, 2, 1, B + "seed_bank")
@scene("number_cruncher/chips", 8, 7, 8)
def _(p): inout(p, "number_cruncher")

# ------------------------------------------------------------------ the Small
@scene("reducer/trip", 9, 8, 9, 0, 9)
def _(p):
    p.fill(3, 1, 3, 5, 1, 5, B + "works_plating"); p.put(4, 2, 4, B + "reducer")
    # the die hangs in the air up here. The scene brings it down three blocks when it is wanted. As in small.py the desk is on the south side, with the way home at its left end
    p.fill(0, 4, 8, 8, 4, 8, B + "sm_silicon"); p.fill(0, 4, 0, 8, 4, 7, B + "sm_rim"); p.fill(1, 4, 1, 7, 4, 6, B + "sm_die")
    for i, n in enumerate(("exit", "brief", "tray", "test", "save", "print", "wipe")): p.put(1 + i, 5, 8, B + "sm_" + n)
    p.put(1, 5, 4, B + "sm_pad_a[lit=false]"); p.put(4, 5, 4, B + "sm_gate_amp[lit=false]"); p.put(7, 5, 4, B + "sm_pad_q[lit=false]")
    for x in (2, 3, 5, 6): p.put(x, 5, 4, B + "sm_trace[north=false,east=true,south=false,west=true,age=0]")
@scene("reducer/mask", 8, 7, 8)
def _(p): inout(p, "clean_bench")

def main():
    known = set(json.loads(DUMP.read_text())["block"]) if DUMP.exists() else None
    if known: known |= {"minecraft:air"}
    # blocks from our own start-up scripts that are newer than the dump
    for f in (HERE.parent.parent / "overrides/kubejs/startup_scripts").glob("*.js") if known else []:
        known |= {B + m for m in re.findall(r"(?:mach|base|bl|deco|bot|part)\('([a-z0-9_]+)'", f.read_text())} | set(re.findall(r"create\('(bottledsun:[a-z0-9_]+)'", f.read_text()))
    only = sys.argv[1:]; total = 0
    for name, (fn, w, h, d, off, plate) in SCENES.items():
        if only and not any(o in name for o in only): continue
        p = Plan(w, h, d, off, plate); fn(p); total += p.save(OUT / (name + ".nbt"), known)
    print(f"{len(SCENES)} schematics, {total} blocks")
if __name__ == "__main__": main()
