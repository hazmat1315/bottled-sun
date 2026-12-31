"""The schematics of the scenes about other people's mods (Ae*, Cc*, Air*, Store*).  schematics.py hands itself over at the end:  schematics_ae.add(module)
AE2 puts cables, buses and terminals in one block, "ae2:cable_bus", and keeps the difference in the block entity. cable() writes it, wire() works out what touches what.
wire() has to come last: it looks at everything that has been put down."""
from nbtlib import Byte, Compound, Double, Float, Int, List, Long, String
WAY = {"down": (0, -1, 0), "up": (0, 1, 0), "north": (0, 0, -1), "south": (0, 0, 1), "west": (-1, 0, 0), "east": (1, 0, 0)}
BACK = {"down": "up", "up": "down", "north": "south", "south": "north", "west": "east", "east": "west"}
ALL = set(WAY)
# what a cable joins on to, and on which sides. "axis" is top and bottom of a block that can be turned
JOINS = {n: ALL for n in ("drive", "vibration_chamber", "energy_acceptor", "energy_cell", "controller", "interface", "pattern_provider", "molecular_assembler", "crafting_unit", "crafting_accelerator", "crafting_monitor",
    "1k_crafting_storage", "4k_crafting_storage", "quantum_ring", "inscriber", "chest")}
JOINS |= {"charger": {"up", "down"}, "wireless_access_point": {"down"}}
ID = {"1k_crafting_storage": "crafting_storage", "4k_crafting_storage": "crafting_storage", "crafting_accelerator": "crafting_unit", "quantum_link": "quantum_ring"}

def on(d=True): return Compound({"powered": Byte(int(d)), "missingChannel": Byte(0)})
def ae(p, x, y, z, block, **nbt):
    """any AE2 block that is not a cable"""
    n = block.split("[")[0]; p.put(x, y, z, "ae2:" + block, id=String("ae2:" + ID.get(n, n)), visual=nbt.pop("visual", Compound()), **nbt)
def cable(p, x, y, z, kind="fluix_glass_cable", ch=0, no=(), **parts):
    """ch: channels to show on a smart cable. no: sides it must not join. north="terminal" and so on: what is stuck on that side. A tuple adds nbt"""
    if not hasattr(p, "ae"): p.ae = {}
    p.ae[x, y, z] = (kind, ch, set(no), parts); glow = 9 if any("terminal" in str(v) for v in parts.values()) else 0
    n = {"id": String("ae2:cable_bus"), "hasRedstone": Int(2), "visual": Compound(), "cable": Compound({"id": String("ae2:" + kind)})}
    for side, part in parts.items():
        part, more = part if isinstance(part, tuple) else (part, {}); v = on(); v.update(more.get("visual", {}))
        n[side] = Compound({"id": String("ae2:" + part), "visual": v, **{k: w for k, w in more.items() if k != "visual"}, **({"spin": Byte(0)} if "terminal" in part or "monitor" in part else {})})
    p.put(x, y, z, f"ae2:cable_bus[light_level={glow},waterlogged=false]", **n)
def drive(p, x, y, z, facing, *cells, spin=0, online=True):
    """cells: what is in the slots, as "1k", "4k:types_full", None. States are empty, not_empty, types_full, full"""
    v = Compound({"online": Byte(int(online))})
    for i, c in enumerate(cells):
        if c: a, _, st = c.partition(":"); v[f"cell{i}"] = Compound({"id": String(f"ae2:item_storage_cell_{a}"), "state": String(st or "not_empty")})
    ae(p, x, y, z, f"drive[facing={facing},spin={spin}]", visual=v)
def family(a, b):
    """do two cables join? fluix joins everything, colours only themselves"""
    c = [k.split("_glass")[0].split("_covered")[0].split("_smart")[0] for k in (a, b)]; return c[0] == c[1] or "fluix" in c
def wire(p, power=True):
    for (x, y, z), (kind, ch, no, parts) in getattr(p, "ae", {}).items():
        v = on(power); con = []
        for d, (i, j, k) in WAY.items():
            q = (x + i, y + j, z + k); o = p.b.get(q, "")
            if d in no or d in parts: continue
            if q in p.ae: other = p.ae[q]; ok = BACK[d] not in other[2] and BACK[d] not in other[3] and family(kind, other[0])
            elif o.startswith("ae2:growth_accelerator"): f = o.split("facing=")[1].split(",")[0]; ok = BACK[d] in (f, BACK[f])
            else: ok = o.startswith("ae2:") and BACK[d] in JOINS.get(o.split("[")[0][4:], ())
            if ok: con.append(String(d)); n = ch.get(d, 0) if isinstance(ch, dict) else ch; v["channels" + d.capitalize()] = Int(n)
        v["connections"] = List[String](con); p.nbt[x, y, z]["cable"]["visual"] = v

def add(S):
    scene, B = S.scene, S.B
    def cogs(p, x, y, z, n, rpm, dz=0, dx=1):
        """a row of cogs with upright axles, each driving the next"""
        for i in range(n): p.turn(x + dx * i, y, z + dz * i, "cogwheel", "y", rpm * (-1) ** i)
    # ------------------------------------------------------------------ Applied Energistics: the network
    @scene("ae/first", 8, 5, 8)
    def _(p):
        ae(p, 5, 1, 2, "vibration_chamber[active=false,facing=north,spin=0]")
        for x in (2, 3, 4): cable(p, x, 1, 2, **({"north": "terminal"} if x == 3 else {}))
        drive(p, 1, 1, 2, "north", online=False)
        ae(p, 4, 1, 3, "energy_acceptor"); p.put(4, 1, 4, "createaddition:alternator[facing=south]", id=String("createaddition:alternator"), Speed=Float(64))
        for z in (5, 6): p.turn(4, 1, z, "shaft", "z", 64)
        p.turn(4, 1, 7, "cogwheel", "z", 64); p.turn(5, 0, 7, "large_cogwheel", "z", -32)
        wire(p, False)
    @scene("ae/drive", 6, 5, 6)
    def _(p):
        drive(p, 1, 1, 2, "north"); cable(p, 2, 1, 2); cable(p, 3, 1, 2, north="terminal"); ae(p, 4, 1, 2, "energy_cell[fullness=4]", internalCurrentPower=Double(200000)); wire(p)
    @scene("ae/channels", 8, 5, 8)
    def _(p):
        k = "fluix_smart_cable"; T = ("terminal", "crafting_terminal", "import_bus", "export_bus")
        for x in range(2, 7): cable(p, x, 1, 3, k, 8)
        for x in range(2, 7): drive(p, x, 1, 4, "north", "1k", "1k")
        for i, x in enumerate((2, 3, 4, 5)): cable(p, x, 2, 3, "fluix_smart_cable", 8, no=("east", "west"), north="terminal" if i % 2 else "crafting_terminal")
        ae(p, 1, 1, 3, "energy_acceptor"); wire(p)
    @scene("ae/controller", 9, 6, 9)
    def _(p):
        k = "fluix_smart_cable"
        ae(p, 4, 1, 5, "controller[state=online,type=block]"); ae(p, 4, 1, 6, "energy_acceptor")
        cable(p, 3, 1, 5, k, {"east": 4, "west": 3, "up": 1}); cable(p, 2, 1, 5, k, {"east": 3, "west": 2, "south": 1}); cable(p, 1, 1, 5, k, {"east": 2, "south": 1, "up": 1})
        for x in (2, 1): drive(p, x, 1, 6, "north", "1k", "1k", "1k")
        for x in (3, 1): cable(p, x, 2, 5, k, 1, no=("east", "west"), north="terminal" if x == 3 else "crafting_terminal")
        for z in (4, 3): cable(p, 4, 1, z, "fluix_smart_dense_cable", 32, no=("west", "east"))
        cable(p, 4, 1, 2, "fluix_smart_dense_cable", {"south": 32, "west": 8, "east": 8, "north": 8, "up": 8})
        for x, y, z in ((5, 1, 2), (6, 1, 2), (3, 1, 2), (2, 1, 2), (4, 1, 1), (4, 2, 2)): cable(p, x, y, z, k, 8)
        for q in ((7, 1, 2), (1, 1, 2), (4, 1, 0), (4, 3, 2)): ae(p, *q, "interface")
        wire(p)
    @scene("ae/shape", 8, 6, 8)
    def _(p):
        for y in (1, 2, 3): ae(p, 3, y, 3, f"controller[state=online,type={'block' if y != 2 else 'column_y'}]")
        for q in ((1, 1, 3), (1, 2, 3), (1, 3, 3), (2, 3, 3), (2, 1, 3)): ae(p, *q, "controller[state=online,type=%s]" % ("column_y" if q == (1, 2, 3) else "column_x" if q[0] == 2 else "block"))
        ae(p, 3, 1, 4, "energy_acceptor")
    @scene("ae/buses", 9, 6, 8, 0, 7)
    def _(p):
        for x in (1, 3): p.put(x, 1, 3, B + "works_plating")
        p.barrel(1, 2, 3); p.drive(1, 1, 0, "x", 2, p.belt(1, 0, 1, 2)); p.funnel(1, 2, 2, "north")
        cable(p, 2, 2, 3, west="import_bus", east="export_bus"); cable(p, 2, 2, 4); cable(p, 3, 2, 4, north="import_bus"); drive(p, 2, 3, 4, "north", "1k"); ae(p, 4, 2, 4, "energy_cell[fullness=4]")
        p.put(3, 2, 3, "create:millstone", id=String("create:millstone"), Speed=Float(64)); cogs(p, 3, 1, 3, 5, 64)
        p.put(4, 1, 4, B + "works_plating"); wire(p)
    @scene("ae/storage_bus", 8, 6, 8)
    def _(p):
        p.barrel(1, 1, 3); p.put(2, 1, 3, "chest[facing=north,type=single,waterlogged=false]", id=String("minecraft:chest")); p.put(3, 1, 3, "create:item_vault[axis=z,large=false]", id=String("create:item_vault"), Size=Int(1), Length=Int(1))
        for x in (1, 2, 3): cable(p, x, 2, 3, down="storage_bus")
        cable(p, 4, 2, 3, north="terminal"); ae(p, 5, 2, 3, "energy_acceptor"); p.fill(5, 1, 3, 5, 1, 3, B + "works_plating"); wire(p)
    @scene("ae/interface", 9, 6, 8, 0, 7)
    def _(p):
        p.put(3, 1, 3, B + "works_plating"); ae(p, 3, 2, 3, "interface")
        p.drive(3, 1, 0, "x", 4, p.belt(3, 0, 3, 2)); p.funnel(3, 2, 2, "north")
        sp = p.belt(2, 3, 0, 3); p.funnel(2, 2, 3, "west", "brass"); p.drive(0, 1, 3, "z", 4, sp)
        cable(p, 4, 2, 3); drive(p, 5, 2, 3, "north", "1k", "1k"); cable(p, 4, 2, 4); ae(p, 5, 2, 4, "energy_cell[fullness=4]"); p.fill(5, 1, 3, 5, 1, 4, B + "works_plating"); wire(p)
    @scene("ae/emitter", 8, 6, 8)
    def _(p):
        p.put(3, 1, 3, B + "works_plating"); p.barrel(3, 2, 3); p.drive(0, 1, 3, "z", 4, p.belt(0, 3, 2, 3)); p.funnel(2, 2, 3, "west")
        cable(p, 3, 3, 3, down="storage_bus"); cable(p, 2, 3, 3, down="level_emitter"); cable(p, 4, 3, 3, north="terminal"); ae(p, 5, 3, 3, "energy_cell[fullness=4]"); p.fill(5, 1, 3, 5, 2, 3, B + "works_brick"); wire(p)
    # ------------------------------------------------------------------ Applied Energistics: making its parts
    @scene("ae/charger", 8, 6, 8)
    def _(p):
        p.put(1, 1, 2, B + "works_plating"); ae(p, 1, 2, 2, "charger[facing=north,spin=0]"); ae(p, 1, 3, 2, "crank[facing=up]")
        p.put(4, 1, 2, "create:basin"); p.put(4, 3, 2, "create:mechanical_mixer", id=String("create:mechanical_mixer"), Speed=Float(64)); cogs(p, 4, 3, 3, 2, -64, 1, 0)
        for y in (1, 2): p.turn(4, y, 4, "shaft", "y", 64)
        cable(p, 1, 3, 3); cable(p, 1, 2, 3, no=("north",)); ae(p, 1, 1, 3, "energy_acceptor"); wire(p)
    @scene("ae/certus", 8, 6, 8)
    def _(p):
        p.put(3, 2, 3, "ae2:flawed_budding_quartz")
        ae(p, 3, 1, 3, "growth_accelerator[facing=east,powered=false]"); ae(p, 4, 2, 3, "growth_accelerator[facing=up,powered=false]"); ae(p, 3, 2, 4, "growth_accelerator[facing=up,powered=false]")
        for q in ((4, 1, 3), (4, 1, 4), (3, 1, 4)): cable(p, *q)
        ae(p, 5, 1, 4, "energy_acceptor"); p.put(1, 1, 1, "water[level=0]"); wire(p, False)
    @scene("ae/inscriber", 6, 6, 6)
    def _(p): p.put(2, 1, 2, B + "works_plating"); ae(p, 2, 2, 2, "inscriber[facing=north,spin=0,waterlogged=false]"); cable(p, 2, 2, 3); ae(p, 2, 1, 3, "energy_acceptor"); wire(p)
    @scene("ae/processors", 8, 6, 8)
    def _(p):
        for x in (2, 4): p.put(x, 1, 3, B + "works_plating")
        for x in (2, 3, 4): ae(p, x, 2, 3, "inscriber[facing=north,spin=0,waterlogged=false]"); cable(p, x, 2, 4)
        p.barrel(3, 1, 3); ae(p, 5, 2, 4, "energy_acceptor"); p.put(5, 1, 4, B + "works_plating")
        p.drive(0, 1, 3, "z", 4, p.belt(0, 3, 1, 3)); p.funnel(1, 2, 3, "west")
        p.drive(6, 1, 3, "z", 4, p.belt(6, 3, 5, 3)); p.funnel(5, 2, 3, "east")
        p.drive(3, 1, 0, "x", 4, p.belt(3, 0, 3, 2)); p.funnel(3, 2, 2, "north"); wire(p)
    # ------------------------------------------------------------------ Applied Energistics: autocrafting
    @scene("ae/autocraft", 8, 6, 8)
    def _(p):
        drive(p, 1, 1, 3, "north", "1k", "1k"); cable(p, 2, 1, 3, north="pattern_encoding_terminal"); cable(p, 3, 1, 3); cable(p, 4, 1, 3, north="crafting_terminal")
        ae(p, 5, 1, 3, "1k_crafting_storage[formed=true,powered=true]"); ae(p, 3, 2, 3, "pattern_provider[push_direction=all]"); ae(p, 3, 3, 3, "molecular_assembler[powered=true]"); ae(p, 3, 1, 4, "energy_acceptor"); wire(p)
    @scene("ae/provider", 9, 6, 8, 0, 7)
    def _(p):
        ae(p, 2, 1, 3, "pattern_provider[push_direction=all]"); p.put(3, 1, 3, "create:basin"); p.put(3, 3, 3, "create:mechanical_mixer", id=String("create:mechanical_mixer"), Speed=Float(64)); cogs(p, 3, 3, 4, 2, -64, 1, 0)
        for y in (1, 2): p.turn(3, y, 5, "shaft", "y", 64)
        cable(p, 4, 1, 3, west="import_bus"); cable(p, 4, 1, 4); cable(p, 3, 1, 4); cable(p, 2, 1, 4); drive(p, 1, 1, 4, "north", "1k", "1k"); ae(p, 5, 1, 4, "energy_cell[fullness=4]"); ae(p, 5, 1, 3, "4k_crafting_storage[formed=true,powered=true]"); wire(p)
    @scene("ae/cpu", 8, 6, 8)
    def _(p):
        for x in (2, 3, 4):
            for y in (1, 2):
                for z in (3, 4): ae(p, x, y, z, {(4, 1, 3): "4k_crafting_storage", (3, 1, 3): "4k_crafting_storage", (2, 1, 3): "4k_crafting_storage", (4, 2, 3): "crafting_accelerator", (2, 2, 3): "crafting_accelerator"}.get((x, y, z), "crafting_unit") + "[formed=false,powered=false]")
        ae(p, 3, 2, 3, "crafting_monitor[facing=north,formed=false,powered=false,spin=0]")
        cable(p, 5, 1, 4); ae(p, 6, 1, 4, "energy_cell[fullness=4]"); wire(p)
    # ------------------------------------------------------------------ Applied Energistics: far away
    @scene("ae/p2p", 10, 5, 8, 0, 7)
    def _(p):
        for x in range(7, 9):
            for z in range(7): p.put(x, 0, z, "white_concrete" if (x + z) % 2 else "snow_block")
        for z in (3, 4): ae(p, 1, 1, z, "controller[state=online,type=block]")
        ae(p, 1, 1, 5, "energy_acceptor"); o = "orange_smart_cable"
        cable(p, 2, 1, 3, o, 2, west=("me_p2p_tunnel", {"freq": S.nbtlib.Short(4711), "output": Byte(0)})); cable(p, 2, 1, 4, o, 2, west="quartz_fiber")
        for x in (3, 4, 5): cable(p, x, 1, 3, o, 2)
        cable(p, 6, 1, 3, o, 2, east=("me_p2p_tunnel", {"freq": S.nbtlib.Short(4711), "output": Byte(1)}))
        cable(p, 7, 1, 3, "fluix_smart_dense_cable", {"north": 8, "up": 8, "south": 8}); cable(p, 7, 1, 2, "fluix_smart_cable", 8); cable(p, 7, 1, 4, "fluix_smart_cable", 8); cable(p, 7, 2, 3, "fluix_smart_cable", 8)
        drive(p, 7, 1, 1, "north", "4k", "4k"); drive(p, 7, 1, 5, "west", "4k", "4k"); ae(p, 7, 3, 3, "interface"); wire(p)
    @scene("ae/quantum", 12, 7, 9, 0, 8)
    def _(p):
        p.b.clear()
        for x in list(range(0, 5)) + list(range(7, 12)):
            for z in range(1, 7): p.put(x, 0, z, ("white_concrete" if (x + z) % 2 else "snow_block") if x < 6 else "northstar:moon_sand" if (x * 5 + z * 3) % 4 else "northstar:moon_stone")
        for cx in (2, 9):
            for a in (-1, 0, 1):
                for h in (-1, 0, 1): ae(p, cx + a, 2 + h, 3, ("quantum_ring" if a or h else "quantum_link") + "[formed=false,waterlogged=false]")
        cable(p, 0, 2, 3); drive(p, 0, 1, 3, "west", "16k", "16k"); ae(p, 0, 2, 4, "energy_cell[fullness=4]"); p.put(0, 1, 4, B + "works_plating")
        cable(p, 11, 2, 3, north="crafting_terminal"); wire(p)
    @scene("ae/wireless", 8, 7, 8)
    def _(p):
        p.fill(3, 1, 3, 3, 2, 3, B + "works_brick"); ae(p, 3, 4, 3, "wireless_access_point[facing=up,state=has_channel,waterlogged=false]"); cable(p, 3, 3, 3); cable(p, 4, 3, 3); ae(p, 5, 3, 3, "energy_cell[fullness=4]"); drive(p, 5, 2, 3, "north", "4k", "4k"); p.put(5, 1, 3, B + "works_brick"); cable(p, 4, 2, 3); wire(p)
    # ------------------------------------------------------------------ ComputerCraft
    CC = "computercraft:"
    def cc(p, x, y, z, block, **nbt): p.put(x, y, z, CC + block, id=String(CC + block.split("[")[0]), **nbt)
    @scene("cc/first", 6, 6, 6)
    def _(p): cc(p, 2, 1, 2, "computer_normal[facing=north,state=off]", On=Byte(0)); p.put(2, 1, 3, "redstone_lamp[lit=false]")
    @scene("cc/peripherals", 8, 6, 8)
    def _(p):
        cc(p, 1, 1, 2, "computer_normal[facing=north,state=on]", On=Byte(1))
        side = lambda **k: "cable[cable=true,waterlogged=false," + ",".join(f"{d}={'true' if k.get(d) else 'false'}" for d in WAY) + ",modem=" + k["modem"] + "]"
        cc(p, 2, 1, 2, side(west=1, east=1, modem="west_on_peripheral")); cc(p, 3, 1, 2, side(west=1, east=1, up=1, modem="up_off")); cc(p, 4, 1, 2, side(west=1, east=1, modem="east_off"))
        p.barrel(3, 2, 2); p.put(5, 1, 2, "create:speedometer[facing=up,axis_along_first=false,waterlogged=false]", id=String("create:speedometer"), Speed=Float(64), Value=Float(.25))
        for z in range(3, 7): p.turn(5, 1, z, "shaft", "z", 64)
        p.turn(5, 1, 7, "cogwheel", "z", 64); p.turn(6, 0, 7, "large_cogwheel", "z", -32)
    @scene("cc/monitor", 7, 6, 7)
    def _(p):
        for y in (1, 2):
            for i, x in enumerate((3, 2, 1)): cc(p, x, y, 3, f"monitor_advanced[facing=north,orientation=north,state={('r', 'lr', 'l')[i]}{'u' if y == 1 else 'd'}]", XIndex=Int(i), YIndex=Int(y - 1), Width=Int(3), Height=Int(2))
        cc(p, 4, 1, 3, "computer_advanced[facing=north,state=on]", On=Byte(1))
    @scene("cc/turtle", 8, 6, 8)
    def _(p):
        for x in range(3, 7):
            for z in range(3, 6):
                for y in (1, 2): p.put(x, y, z, "stone" if (x * 5 + y * 3 + z * 7) % 6 else "iron_ore" if x % 2 else "coal_ore")
        cc(p, 1, 1, 3, "turtle_normal[facing=east,waterlogged=false]", On=Byte(1), Fuel=Int(100), RightUpgrade=Compound({"id": String("minecraft:diamond_pickaxe")}))
    @scene("cc/scram", 8, 5, 8)
    def _(p):
        cc(p, 3, 1, 3, "computer_advanced[facing=north,state=on]", On=Byte(1)); p.put(4, 1, 3, "comparator[facing=east,mode=compare,powered=false]", id=String("minecraft:comparator"), OutputSignal=Int(4)); p.barrel(5, 1, 3)
        p.put(2, 1, 3, "create:clutch[axis=z,powered=false]", id=String("create:clutch"), Speed=Float(64))
        for z in (2, 4, 5, 6): p.turn(2, 1, z, "shaft", "z", 64)
        p.turn(2, 1, 7, "cogwheel", "z", 64); p.turn(3, 0, 7, "large_cogwheel", "z", -32); p.put(2, 1, 1, "create:mechanical_drill[facing=north,waterlogged=false]", id=String("create:drill"), Speed=Float(64)); p.put(2, 1, 0, "stone")
    # ------------------------------------------------------------------ Ballistix, the part that shoots back
    @scene("air/turret", 9, 7, 9, 0, 8)
    def _(p):
        for x in (2, 5):
            for y in (1, 2): p.put(x, y, 4, "waxed_copper_block")
            for q in ((x - 1, 1, 4), (x + 1, 1, 4), (x, 1, 3), (x, 1, 5)): p.put(*q, B + "works_brick")
        p.fill(3, 1, 4, 4, 1, 4, "waxed_copper_block"); p.fill(6, 1, 4, 7, 1, 4, "waxed_copper_block")
        p.put(2, 3, 4, "ballistix:ciwsturret[facing=north]"); p.put(5, 3, 4, "ballistix:laserturret[facing=north]")
    @scene("air/defence", 10, 9, 10, 0, 9)
    def _(p):
        for x in (2, 6): p.fill(x - 1, 1, 4, x + 1, 1, 6, B + "works_plating"); p.put(x, 2, 5, "waxed_copper_block"); p.put(x, 1, 5, "waxed_copper_block")
        p.put(4, 1, 5, "waxed_copper_block"); p.put(2, 3, 5, "ballistix:firecontrolradar[facing=north]"); p.put(6, 3, 5, "ballistix:samturret[facing=north]"); p.put(7, 2, 6, "ballistix:airraidsiren[facing=north]"); p.put(9, 8, 9, "light[level=0,waterlogged=false]")
