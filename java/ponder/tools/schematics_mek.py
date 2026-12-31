#!/usr/bin/env python3
"""Draws the schematics for the Mekanism scenes.  python3 tools/schematics_mek.py [part of a name]  (build.sh runs it)
Same rules as schematics.py, whose Plan and scene are used here. New in here: pipes that are joined up, and machines that stand in a row.
A Mekanism machine that faces north takes things in on its left as you look at it (east), and gives them out on its right (west)."""
import sys
import schematics as S
from nbtlib import Byte, Int, IntArray
S.SCENES.clear(); scene = S.scene
M, G, B = "mekanism:", "mekanismgenerators:", "bottledsun:"
SIDES = ["down", "up", "north", "south", "west", "east"]; STEP = {"down": (0, -1, 0), "up": (0, 1, 0), "north": (0, 0, -1), "south": (0, 0, 1), "west": (-1, 0, 0), "east": (1, 0, 0)}
MODE = {"normal": 0, "push": 1, "pull": 2, "none": 3}
KIND = {"cable": "universal_cable", "pipe": "mechanical_pipe", "tube": "pressurized_tube", "transporter": "logistical_transporter", "heat": "thermodynamic_conductor"}
def machine(p, x, y, z, name, facing="north", active=False, mod=M):
    s = [f"facing={facing}"] if facing else []
    if active is not None: s.append(f"active={'true' if active else 'false'}")
    p.put(x, y, z, mod + name + (f"[{','.join(s)}]" if s else ""))
def line(p, kind, *cells, tier="basic", ends=()):
    """pipes at the given places, joined to each other wherever they touch. cells are places, or pairs of places for a straight run between them.
    ends: (x, y, z, side, mode) for each place where one is joined to a machine. mode is normal, push or pull"""
    at = []
    for c in cells:
        if len(c) == 3: at.append(tuple(c)); continue
        a, b = c; d = [(b[i] > a[i]) - (b[i] < a[i]) for i in range(3)]; q = tuple(a); at.append(q)
        while q != tuple(b): q = tuple(q[i] + d[i] for i in range(3)); at.append(q)
    here = set(at)
    for q in here:
        con = sum(1 << i for i, s in enumerate(SIDES) if tuple(q[j] + STEP[s][j] for j in range(3)) in here); acc, modes = 0, [0] * 6
        for x, y, z, s, m in ends:
            if (x, y, z) == q: acc |= 1 << SIDES.index(s); modes[SIDES.index(s)] = MODE[m]
        p.put(*q, f"{M}{tier}_{KIND[kind]}", connections=Byte(con), acceptors=Byte(acc), connection=IntArray(modes))
def cube(p, x, y, z, facing, tier="basic"): p.put(x, y, z, f"{M}{tier}_energy_cube[facing={facing}]")
def tank(p, x, y, z, facing="north", tier="basic"): p.put(x, y, z, f"{M}{tier}_chemical_tank[facing={facing}]")
def single(p, name, y=2):
    """one machine on a step, with a belt that brings things to its left side and one that takes them away from its right. Power comes from behind"""
    p.put(3, 1, 3, B + "works_plating"); machine(p, 3, y, 3, name)
    p.drive(6, 1, 3, "z", 4, p.belt(6, 3, 4, 3)); p.funnel(4, 2, 3, "east")
    p.drive(0, 1, 3, "z", 4, p.belt(2, 3, 0, 3)); p.funnel(2, 2, 3, "west")
    cube(p, 3, 1, 5, "north"); line(p, "cable", (3, 1, 4), (3, 2, 4), ends=[(3, 1, 4, "south", "normal"), (3, 2, 4, "north", "normal")])

# ------------------------------------------------------------------ one machine at a time
@scene("metallurgic_infuser/alloys", 8, 6, 8)
def _(p):
    single(p, "metallurgic_infuser"); p.put(3, 1, 3, "minecraft:air"); p.barrel(3, 1, 0)
    line(p, "transporter", ((3, 1, 1), (3, 1, 3)), ends=[(3, 1, 1, "north", "pull"), (3, 1, 3, "up", "normal")])
@scene("enrichment_chamber/basics", 8, 6, 8)
def _(p): single(p, "enrichment_chamber")
@scene("crusher/pair", 8, 6, 8)
def _(p):
    """the crusher is on the belt. The combiner stands in for it later, three blocks up in the air until it is wanted"""
    single(p, "crusher"); machine(p, 3, 5, 3, "combiner")
@scene("configurator/sides", 9, 6, 9, 0, 9)
def _(p):
    machine(p, 4, 2, 4, "enrichment_chamber"); p.put(4, 1, 4, B + "works_plating"); machine(p, 3, 2, 4, "energized_smelter"); p.put(3, 1, 4, B + "works_plating"); p.put(2, 1, 4, B + "works_plating"); p.barrel(2, 2, 4)

# ------------------------------------------------------------------ ore lines: machines shoulder to shoulder, first one in the east
def row(p, z, x, *names, y=1, power=True):
    """stands them on the plate from x going west, with a cable along their backs"""
    for i, n in enumerate(names): machine(p, x - i, y, z, n)
    if power: line(p, "cable", ((x, y, z + 1), (x - len(names) + 1, y, z + 1)), ends=[(x - i, y, z + 1, "north", "normal") for i in range(len(names))])
def ends(p, z, a, b):
    """a barrel of ore in the east, and one for the ingots in the west"""
    p.barrel(a + 2, 1, z); line(p, "transporter", (a + 1, 1, z), ends=[(a + 1, 1, z, "east", "pull"), (a + 1, 1, z, "west", "normal")]); p.barrel(b, 1, z)
@scene("ore/two", 8, 5, 8, 0, 8)
def _(p): row(p, 3, 4, "enrichment_chamber", "energized_smelter"); ends(p, 3, 4, 2)
@scene("ore/three", 9, 5, 9, 0, 9)
def _(p):
    row(p, 2, 5, "purification_chamber", "crusher", "enrichment_chamber", "energized_smelter"); ends(p, 2, 5, 1)
    machine(p, 6, 1, 5, "electrolytic_separator"); p.put(6, 1, 7, M + "basic_fluid_tank[active=true]"); line(p, "pipe", (6, 1, 6), ends=[(6, 1, 6, "north", "normal"), (6, 1, 6, "south", "pull")])
    line(p, "tube", (5, 1, 5), (5, 2, 5), (5, 2, 4), (5, 2, 3), (5, 2, 2), ends=[(5, 1, 5, "east", "normal"), (5, 2, 2, "down", "normal")])
@scene("ore/four", 10, 5, 10, 0, 10)
def _(p):
    row(p, 2, 6, "chemical_injection_chamber", "purification_chamber", "crusher", "enrichment_chamber", "energized_smelter"); ends(p, 2, 6, 1)
    p.fill(5, 1, 6, 7, 1, 6, B + "works_plating"); machine(p, 6, 2, 6, "chemical_infuser"); tank(p, 7, 2, 6, "west"); tank(p, 5, 2, 6, "east")
    line(p, "tube", ((6, 2, 5), (6, 2, 2)), ends=[(6, 2, 5, "south", "normal"), (6, 2, 2, "down", "normal")])
    tank(p, 5, 2, 3); line(p, "tube", (5, 2, 2), ends=[(5, 2, 2, "south", "normal"), (5, 2, 2, "down", "normal")])
@scene("ore/five", 12, 5, 12, 0, 12)
def _(p):
    row(p, 3, 9, "chemical_dissolution_chamber", "chemical_washer", "chemical_crystallizer", "chemical_injection_chamber", "purification_chamber", "crusher", "enrichment_chamber", "energized_smelter"); ends(p, 3, 9, 1)
    for x in (9, 6, 5): tank(p, x, 2, 4); line(p, "tube", (x, 2, 3), ends=[(x, 2, 3, "south", "normal"), (x, 2, 3, "down", "normal")])
    p.put(8, 2, 4, M + "basic_fluid_tank[active=true]"); line(p, "pipe", (8, 2, 3), ends=[(8, 2, 3, "south", "pull"), (8, 2, 3, "down", "normal")])

# ------------------------------------------------------------------ moving things about
@scene("pipes/tiers", 9, 8, 9, 0, 9)
def _(p):
    """the same three lines twice: basic on the ground, better ones four up, which the scene brings down"""
    for y, tier in ((1, "basic"), (5, "elite")):
        line(p, "cable", ((6, y, 1), (2, y, 1)), tier=tier, ends=[(6, y, 1, "east", "normal"), (2, y, 1, "west", "normal")])
        line(p, "pipe", ((6, y, 4), (2, y, 4)), tier=tier, ends=[(6, y, 4, "east", "normal" if y == 1 else "pull"), (2, y, 4, "west", "normal")])
        line(p, "tube", ((6, y, 7), (2, y, 7)), tier=tier, ends=[(6, y, 7, "east", "normal"), (2, y, 7, "west", "normal")])
    cube(p, 7, 1, 1, "west"); p.put(7, 1, 4, M + "basic_fluid_tank[active=false]"); tank(p, 7, 1, 7, "west")
    machine(p, 1, 1, 1, "crusher"); machine(p, 1, 1, 4, "chemical_washer"); machine(p, 1, 1, 7, "purification_chamber")
@scene("logistical_transporter/sorting", 9, 6, 9, 0, 9)
def _(p):
    p.barrel(7, 1, 4); p.put(6, 1, 4, M + "logistical_sorter[facing=west,active=false]")
    line(p, "transporter", ((5, 1, 4), (3, 1, 4)), (3, 1, 3), (3, 1, 2), (3, 1, 5), (3, 1, 6), (2, 1, 4), ends=[(5, 1, 4, "east", "normal"), (3, 1, 2, "west", "normal"), (3, 1, 6, "west", "normal"), (2, 1, 4, "west", "normal")])
    p.barrel(2, 1, 2); p.barrel(1, 1, 4); p.barrel(2, 1, 6)
@scene("energy_cube/basics", 9, 6, 9, 0, 9)
def _(p):
    cube(p, 4, 1, 4, "west"); line(p, "cable", ((7, 1, 4), (5, 1, 4)), ends=[(5, 1, 4, "west", "normal"), (7, 1, 4, "east", "normal")]); machine(p, 8, 1, 4, "heat_generator", "north", mod=G)
    line(p, "cable", (3, 1, 4), (2, 1, 4), ends=[(3, 1, 4, "east", "normal"), (2, 1, 4, "west", "normal")]); machine(p, 1, 1, 4, "crusher")
    for i, t in enumerate(("basic", "advanced", "elite", "ultimate")): cube(p, 7 - 2 * i, 1, 1, "north", t)
@scene("factory/tiers", 9, 6, 9, 0, 9)
def _(p):
    machine(p, 4, 1, 4, "energized_smelter")
    for i, t in enumerate(("basic", "advanced", "elite", "ultimate")): machine(p, 4, 2 + i, 4, t + "_smelting_factory")

# ------------------------------------------------------------------ chemistry
@scene("solar_neutron_activator/polonium", 10, 6, 10, 0, 10)
def _(p):
    machine(p, 7, 1, 4, "chemical_oxidizer"); machine(p, 6, 1, 4, "solar_neutron_activator"); p.barrel(9, 1, 4); line(p, "transporter", (8, 1, 4), ends=[(8, 1, 4, "east", "pull"), (8, 1, 4, "west", "normal")])
    line(p, "tube", (6, 1, 3), (5, 1, 3), (4, 1, 3), ends=[(6, 1, 3, "south", "normal"), (4, 1, 3, "west", "normal")])
    machine(p, 3, 1, 3, "pressurized_reaction_chamber"); p.put(2, 1, 3, M + "radioactive_waste_barrel[facing=up,active=false]")
    line(p, "pipe", (3, 1, 4), (3, 1, 5), ends=[(3, 1, 4, "north", "normal"), (3, 1, 5, "south", "pull")]); p.put(3, 1, 6, M + "basic_fluid_tank[active=true]")
    p.barrel(3, 3, 3); p.put(3, 2, 3, "hopper[facing=down,enabled=true]"); p.barrel(3, 1, 1); line(p, "transporter", (3, 1, 2), ends=[(3, 1, 2, "south", "pull"), (3, 1, 2, "north", "normal")])
    line(p, "cable", (7, 1, 5), (6, 1, 5), (5, 1, 5), (4, 1, 5), (4, 1, 4), ends=[(7, 1, 5, "north", "normal")])
@scene("chemical_oxidizer/acid", 10, 6, 10, 0, 10)
def _(p):
    """sulfur, then oxygen, then water vapour. Every step leaves through the front of an infuser"""
    machine(p, 7, 1, 6, "chemical_oxidizer"); p.barrel(9, 1, 6); line(p, "transporter", (8, 1, 6), ends=[(8, 1, 6, "east", "pull"), (8, 1, 6, "west", "normal")])
    machine(p, 6, 1, 6, "chemical_infuser"); tank(p, 5, 1, 6, "east"); line(p, "tube", (6, 1, 5), ends=[(6, 1, 5, "south", "normal"), (6, 1, 5, "north", "normal")])
    machine(p, 6, 1, 4, "chemical_infuser", "west"); machine(p, 6, 1, 2, "rotary_condensentrator", "north"); line(p, "tube", (7, 1, 2), (7, 1, 3), (6, 1, 3), ends=[(7, 1, 2, "west", "normal"), (6, 1, 3, "south", "normal")])
    p.put(4, 1, 2, M + "basic_fluid_tank[active=false]"); line(p, "pipe", (5, 1, 2), ends=[(5, 1, 2, "west", "pull"), (5, 1, 2, "east", "normal")])
    line(p, "tube", (5, 1, 4), (4, 1, 4), ends=[(5, 1, 4, "east", "normal"), (4, 1, 4, "west", "normal")]); tank(p, 3, 1, 4, "north", "advanced")
@scene("electric_pump/deuterium", 10, 6, 10, 0, 10)
def _(p):
    p.fill(5, 0, 5, 8, 0, 8, "water"); p.put(6, 1, 6, M + "electric_pump[facing=north,active=false]"); p.put(6, 0, 6, "water")
    line(p, "pipe", (6, 2, 6), (6, 2, 5), (6, 2, 4), (6, 1, 4), ends=[(6, 2, 6, "down", "pull"), (6, 1, 4, "north", "normal")])
    machine(p, 6, 1, 3, "electrolytic_separator"); line(p, "tube", (7, 1, 3), ends=[(7, 1, 3, "west", "normal"), (7, 1, 3, "east", "normal")]); tank(p, 8, 1, 3)
    line(p, "tube", (5, 1, 3), (4, 1, 3), ends=[(5, 1, 3, "east", "normal"), (4, 1, 3, "west", "normal")]); tank(p, 3, 1, 3)
@scene("chemical_infuser/fuel", 9, 6, 9, 0, 9)
def _(p):
    machine(p, 4, 1, 5, "chemical_infuser"); tank(p, 5, 1, 5, "west"); tank(p, 3, 1, 5, "east"); line(p, "tube", (4, 1, 4), ends=[(4, 1, 4, "south", "normal"), (4, 1, 4, "north", "normal")]); tank(p, 4, 1, 3)
@scene("laser/charge", 11, 6, 11, 0, 11)
def _(p):
    for x, f in ((9, "west"), (6, None)):
        if f: p.put(x, 1, 5, M + f"laser[facing={f},active=false]")
    p.put(5, 1, 9, M + "laser[facing=north,active=false]"); p.put(5, 1, 5, M + "laser_amplifier[facing=west]"); p.put(1, 1, 5, G + "laser_focus_matrix")
    cube(p, 10, 1, 5, "west"); cube(p, 5, 1, 10, "north")

# ------------------------------------------------------------------ the big ones. tools/harness/MekForm.java asks Mekanism itself whether each of these would form
def shell(p, x, y, z, w, h, d, edge, face, top=True):
    """a hollow box: edge on the twelve edges and the floor, face in the walls and the lid"""
    for i in range(w):
        for j in range(h if top else h - 1):
            for k in range(d):
                n = (i in (0, w - 1)) + (j in (0, h - 1)) + (k in (0, d - 1))
                if n: p.put(x + i, y + j, z + k, edge if n > 1 or j == 0 else face)
def round_shell(p, x, y, z, rows, edge, face):
    """a box with its corners cut away. rows is one side of it: 0 nothing, 1 edge, 2 face"""
    n = len(rows)
    for i in range(n):
        for j in range(n):
            for k in range(n):
                v = [rows[a][b] for a, b, on in ((j, k, i in (0, n - 1)), (i, k, j in (0, n - 1)), (i, j, k in (0, n - 1))) if on]
                if v and min(v): p.put(x + i, y + j, z + k, edge if 1 in v else face)
FUSION = [[0, 0, 1, 0, 0], [0, 1, 2, 1, 0], [1, 2, 2, 2, 1], [0, 1, 2, 1, 0], [0, 0, 1, 0, 0]]
SPS = [[0, 0, 1, 1, 1, 0, 0], [0, 1, 2, 2, 2, 1, 0]] + [[1, 2, 2, 2, 2, 2, 1]] * 3 + [[0, 1, 2, 2, 2, 1, 0], [0, 0, 1, 1, 1, 0, 0]]

@scene("fusion_reactor/frame", 9, 8, 9, 0, 9)
def _(p):
    round_shell(p, 2, 1, 2, FUSION, G + "fusion_reactor_frame", G + "reactor_glass")
    p.put(4, 5, 4, G + "fusion_reactor_controller[active=false]"); p.put(4, 3, 2, G + "laser_focus_matrix")
    for q in ((2, 3, 4), (2, 3, 3)): p.put(*q, G + "fusion_reactor_port[active=false]")
@scene("fusion_reactor/ignition", 14, 9, 14, 0, 13)
def _(p):
    round_shell(p, 6, 1, 6, FUSION, G + "fusion_reactor_frame", G + "reactor_glass")
    p.put(8, 5, 8, G + "fusion_reactor_controller[active=false]"); p.put(8, 3, 6, G + "laser_focus_matrix")
    p.put(6, 3, 7, G + "fusion_reactor_port[active=false]"); p.put(6, 3, 9, G + "fusion_reactor_port[active=false]"); p.put(6, 2, 8, G + "fusion_reactor_port[active=true]")
    for z in (7, 9): line(p, "tube", (5, 3, z), (4, 3, z), (4, 2, z), (4, 1, z), ends=[(5, 3, z, "east", "normal"), (4, 1, z, "west", "normal")], tier="elite"); tank(p, 3, 1, z, "east", "elite")
    line(p, "cable", (5, 2, 8), (5, 1, 8), (4, 1, 8), (3, 1, 8), ends=[(5, 2, 8, "east", "normal"), (3, 1, 8, "west", "normal")], tier="ultimate"); cube(p, 2, 1, 8, "west", "ultimate")
    p.fill(8, 1, 3, 8, 2, 3, B + "works_brick"); p.put(8, 3, 3, M + "laser_amplifier[facing=south]"); p.fill(8, 1, 0, 8, 2, 0, B + "works_brick"); p.put(8, 3, 0, M + "laser[facing=south,active=false]"); p.fill(12, 1, 3, 12, 2, 3, B + "works_brick"); p.put(12, 3, 3, M + "laser[facing=west,active=false]")
@scene("sps/build", 11, 9, 11, 0, 11)
def _(p):
    round_shell(p, 2, 1, 2, SPS, M + "sps_casing", M + "structural_glass")
    for q in ((2, 4, 5), (2, 5, 4)): p.put(*q, M + "sps_port[active=false]")
    p.put(5, 4, 2, M + "sps_port[active=false]"); p.put(5, 4, 3, M + "supercharged_coil[facing=south]")
@scene("dynamic_tank/build", 9, 7, 9, 0, 9)
def _(p):
    shell(p, 2, 1, 2, 5, 5, 5, M + "dynamic_tank", M + "structural_glass"); p.put(4, 5, 4, M + "dynamic_valve"); p.put(2, 2, 4, M + "dynamic_valve")
@scene("digital_miner/dig", 11, 9, 11, 0, 11)
def _(p):
    """the ground is four thick, so the miner has something to eat"""
    for x in range(1, 10):
        for z in range(1, 10):
            for y in range(1, 5): p.put(x, y, z, ("stone", "stone", "andesite", "stone", "mekanism:osmium_ore" if y < 4 else "stone", "stone", "iron_ore" if y < 4 else "stone")[(x * x * 5 + z * z * 3 + y * y * 11 + x * z * 7 + x * y * 3 + z * y) % 23 % 7])
    for x in range(4, 7):
        for z in range(4, 7): p.put(x, 4, z, B + "works_plating")
    p.put(5, 5, 5, M + "digital_miner[facing=north,active=false]"); p.barrel(5, 6, 7); p.put(5, 5, 7, B + "works_plating")
@scene("quantum_entangloporter/pair", 11, 6, 11, 0, 11)
def _(p):
    p.fill(1, 1, 6, 3, 1, 9, "netherrack"); p.put(2, 1, 5, "soul_sand")
    p.put(8, 1, 3, M + "quantum_entangloporter[facing=north]"); p.put(2, 2, 7, M + "quantum_entangloporter[facing=north]")
    cube(p, 9, 1, 3, "west"); tank(p, 7, 1, 3, "east"); machine(p, 2, 2, 6, "chemical_washer", "west")
@scene("thermal_evaporation/tower", 10, 11, 10, 0, 9)
def _(p):
    for y in range(1, 8):
        for x in range(4):
            for z in range(4):
                if y == 1 or x in (0, 3) or z in (0, 3): p.put(3 + x, y, 3 + z, M + "thermal_evaporation_block")
    for x, z in ((3, 3), (6, 3), (3, 6), (6, 6)): p.put(x, 7, z, G + "advanced_solar_generator[facing=north,active=false]")
    p.put(4, 3, 3, M + "thermal_evaporation_controller[facing=north,active=false]"); p.put(3, 2, 4, M + "thermal_evaporation_valve"); p.put(3, 4, 5, M + "thermal_evaporation_valve")
@scene("fission_reactor/build", 9, 8, 9, 0, 9)
def _(p):
    shell(p, 2, 1, 2, 5, 6, 5, G + "fission_reactor_casing", G + "reactor_glass")
    for x, z in ((3, 3), (5, 3), (4, 4), (3, 5), (5, 5)): p.fill(x, 2, z, x, 4, z, G + "fission_fuel_assembly"); p.put(x, 5, z, G + "control_rod_assembly")
    p.put(2, 3, 3, G + "fission_reactor_port[mode=input]"); p.put(2, 3, 4, G + "fission_reactor_port[mode=output_coolant]"); p.put(2, 3, 5, G + "fission_reactor_port[mode=output_waste]"); p.put(4, 2, 2, G + "fission_reactor_logic_adapter"); p.put(4, 6, 4, G + "fission_reactor_port[mode=input]")
    for z, k, t in ((3, "pipe", "ultimate"), (4, "tube", "ultimate"), (5, "tube", "basic")): line(p, k, ((1, 3, z), (0, 3, z)), ends=[(1, 3, z, "east", "normal")], tier=t)
    line(p, "tube", (4, 7, 4), ends=[(4, 7, 4, "down", "normal")])
@scene("boiler/build", 9, 9, 9, 0, 9)
def _(p):
    shell(p, 2, 1, 2, 5, 7, 5, M + "boiler_casing", M + "structural_glass"); p.fill(3, 2, 3, 5, 2, 5, M + "superheating_element[active=false]"); p.fill(3, 5, 3, 5, 5, 5, M + "pressure_disperser")
    p.put(2, 3, 3, M + "boiler_valve[mode=input]"); p.put(2, 3, 5, M + "boiler_valve[mode=output_coolant]"); p.put(2, 6, 4, M + "boiler_valve[mode=output_steam]"); p.put(2, 3, 4, M + "boiler_valve[mode=input]")
    for y, z, k in ((3, 3, "pipe"), (3, 4, "tube"), (3, 5, "tube"), (6, 4, "tube")): line(p, k, ((1, y, z), (0, y, z)), ends=[(1, y, z, "east", "normal")], tier="elite")
@scene("industrial_turbine/build", 9, 12, 9, 0, 9)
def _(p):
    shell(p, 2, 1, 2, 5, 9, 5, G + "turbine_casing", M + "structural_glass"); [p.put(4, y, 4, G + "turbine_rotor", blades=Int(2)) for y in range(2, 6)]; p.fill(3, 6, 3, 5, 6, 5, M + "pressure_disperser"); p.put(4, 6, 4, G + "rotational_complex")
    p.fill(4, 7, 4, 5, 7, 4, G + "electromagnetic_coil"); p.fill(3, 7, 5, 5, 7, 5, G + "saturating_condenser"); p.fill(3, 7, 3, 3, 7, 4, G + "saturating_condenser")
    for a in (3, 4, 5):
        for y in (6, 7, 8): p.put(2, y, a, G + "turbine_vent"); p.put(a, y, 2, G + "turbine_vent")
    p.put(2, 3, 4, G + "turbine_valve"); p.put(4, 2, 2, G + "turbine_valve")
    line(p, "tube", ((1, 3, 4), (0, 3, 4)), ends=[(1, 3, 4, "east", "normal")], tier="elite"); line(p, "cable", (4, 2, 1), (4, 1, 1), (4, 1, 0), ends=[(4, 2, 1, "south", "normal")], tier="elite")
@scene("induction_matrix/build", 9, 7, 9, 0, 9)
def _(p):
    shell(p, 2, 1, 2, 5, 5, 5, M + "induction_casing", M + "structural_glass"); p.put(2, 3, 4, M + "induction_port[active=false]"); p.put(4, 3, 2, M + "induction_port[active=true]")
    for y in (2, 3): p.fill(3, y, 3, 5, y, 5, M + "basic_induction_cell")
    p.fill(3, 4, 3, 5, 4, 3, M + "basic_induction_provider")
@scene("teleporter/gate", 9, 7, 9, 0, 9)
def _(p):
    for x in range(3, 6):
        for y in range(1, 5):
            if x in (3, 5) or y in (1, 4): p.put(x, y, 4, M + "teleporter_frame")
    p.put(4, 1, 4, M + "teleporter")

if __name__ == "__main__": S.main()
