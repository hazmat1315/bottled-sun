"""Writes lang, loot tables, tags, data maps, advancements and sounds.json of Halden Collider. Run: python3 tools/data.py"""
import json, pathlib
R = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources"
def put(path, d): f = R / path; f.parent.mkdir(parents=True, exist_ok=True); f.write_text(json.dumps(d, indent=1, ensure_ascii=False) + "\n", encoding="utf-8")
ID = "haldencollider"; B = [f"{ID}:{n}" for n in ("collider_controller", "beam_pipe", "bending_magnet", "accelerator_cavity", "injector", "cryo_pump", "detector", "detector_tracker", "detector_yoke")]

L = {
 "itemGroup.haldencollider": "Halden Collider",
 "block.haldencollider.collider_controller": "Collider Desk",
 "block.haldencollider.collider_controller.tip1": "One per ring. The beam runs under the keys. Give it power here or at any cavity.",
 "block.haldencollider.collider_controller.tip2": "Right-click it. If something is wrong with the ring, it says what and where.",
 "block.haldencollider.beam_pipe": "Beam Pipe",
 "block.haldencollider.beam_pipe.tip1": "Joins up by itself. Make a closed loop on one level, 20 to 400 blocks long.",
 "block.haldencollider.beam_pipe.tip2": "Corners need Bending Magnets: click a pipe with one to swap it. A wrench turns it.",
 "block.haldencollider.bending_magnet": "Bending Magnet",
 "block.haldencollider.bending_magnet.tip1": "Goes in every corner. Fewer corners and longer straights mean a stronger beam.",
 "block.haldencollider.bending_magnet.tip2": "Needs cooling. Warm magnets let go, and the beam leaves without you.",
 "block.haldencollider.accelerator_cavity": "Accelerator Cavity",
 "block.haldencollider.accelerator_cavity.tip1": "Pushes the beam once per lap. Four times as many cavities give twice the energy.",
 "block.haldencollider.accelerator_cavity.tip2": "25,000 FE per tick and 10 heat each at 100%% voltage. Straights only.",
 "block.haldencollider.injector": "Injector",
 "block.haldencollider.injector.tip1": "Two slots of things to throw at each other. Takes belts, funnels, hoppers and pipes.",
 "block.haldencollider.injector.tip2": "One per ring. It only accepts things that some collision can use.",
 "block.haldencollider.cryo_pump": "Cryo Pump",
 "block.haldencollider.cryo_pump.tip1": "Drinks ice, Coolant Cells, cooling fluid or liquid oxygen. Colder things cool faster.",
 "block.haldencollider.cryo_pump.tip2": "Place it anywhere in the ring. The desk shows heat and cooling side by side.",
 "block.haldencollider.detector": "Detector",
 "block.haldencollider.detector.tip1": "Goes between two pipes on each side. Wrap it in 40 Tracker Shells, then 80 Iron Yokes.",
 "block.haldencollider.detector.tip2": "Click it with the shells in your hand and it puts them in place. Dig two blocks down first.",
 "block.haldencollider.detector_tracker": "Tracker Shell",
 "block.haldencollider.detector_tracker.tip1": "The inner layer of a detector hall. 40 of them.",
 "block.haldencollider.detector_tracker.tip2": "Click the Detector with these and they go where they belong.",
 "block.haldencollider.detector_yoke": "Iron Yoke",
 "block.haldencollider.detector_yoke.tip1": "The outer layer of a detector hall. 80 of them.",
 "block.haldencollider.detector_yoke.tip2": "Once the hall is complete, take the results out of any of its blocks.",
 "item.haldencollider.strange_matter": "Strange Matter",
 "item.haldencollider.strange_matter.tip1": "Up, down and strange. It would like everything else to be strange too.",
 "item.haldencollider.strange_matter.tip2": "Do not lick it.",
 "message.haldencollider.repaired": "Good as new. Nobody has to know.",
 "message.haldencollider.formed": "The detector closes with a very expensive clunk.",
 "message.haldencollider.missing": "Still needed: %s Tracker Shells (teal dust) and %s Iron Yokes (red dust)",
 "message.haldencollider.missing_pipe": "The Detector needs two straight Beam Pipes on each side. %s missing.",
 "message.haldencollider.blocked": "Something is in the way. The hall is 5 by 5 by 5 blocks.",
 "gui.haldencollider.on": "On", "gui.haldencollider.off": "Off",
 "gui.haldencollider.length": "%s blocks of ring", "gui.haldencollider.corners": "%s corners", "gui.haldencollider.cavities": "%s cavities",
 "gui.haldencollider.heat": "Heat %s, cooling %s",
 "gui.haldencollider.heat.tip": "If the heat is higher than the cooling, the ring runs warm and the beam gets weaker. Over 60 K it is lost.",
 "gui.haldencollider.energy": "Beam",
 "gui.haldencollider.energy.tip": "What the beam has, and the most this ring can give it. The yellow mark is what the collision needs. More than that makes it faster and luckier.",
 "gui.haldencollider.temperature": "Cold",
 "gui.haldencollider.temperature.tip": "Below 10 K is perfect. Over 60 K the magnets let go and the beam burns a hole in something.",
 "gui.haldencollider.power": "Power", "gui.haldencollider.run": "Collision",
 "gui.haldencollider.voltage": "Voltage",
 "gui.haldencollider.voltage.tip": "Turning it up gives more energy for more power and a lot more heat. Turning it down is cheap and cool.",
 "gui.haldencollider.draw": "Uses %sFE per tick",
 "gui.haldencollider.needs": "Needs %s TeV",
 "gui.haldencollider.fine": "The ring is in order. Enjoy it while it lasts.",
 "gui.haldencollider.find.tip": "Click to mark the place with a red light.",
 "gui.haldencollider.chance": "Chance: %s%%", "gui.haldencollider.rare": "Rare: a stronger beam and more detectors help",
 "gui.haldencollider.cold": "Cold left",
 "gui.haldencollider.cold.tip": "What is left of the last sip. The number is the heat it can take away per tick. Liquid is used before items.",
 "gui.haldencollider.takes": "Takes %s",
 "gui.haldencollider.tank_empty": "Empty tank", "gui.haldencollider.tank": "%s: %s mB",
 "status.haldencollider.waiting": "Part of the ring is too far away. Waiting.",
 "status.haldencollider.paused": "Paused: part of the ring is asleep.",
 "status.haldencollider.open": "The ring is not closed yet.",
 "status.haldencollider.fault": "The ring needs attention.",
 "status.haldencollider.off": "Switched off.",
 "status.haldencollider.held": "Held by redstone.",
 "status.haldencollider.resting": "Having a moment.",
 "status.haldencollider.no_input": "Ready. Put something in the Injector.",
 "status.haldencollider.no_coolant": "No coolant in the Cryo Pumps.",
 "status.haldencollider.short_coolant": "Too hot: %s heat, only %s cooling.",
 "status.haldencollider.too_weak": "Needs %s TeV. This ring reaches %s.",
 "status.haldencollider.full": "The Detector is full.",
 "status.haldencollider.low_power": "Waiting for power. It uses %sFE per tick.",
 "status.haldencollider.slow": "Short of power. Running at %s%%.",
 "status.haldencollider.cool": "Cooling down.",
 "status.haldencollider.ramp": "Speeding up. Listen to it.",
 "status.haldencollider.collide": "Colliding!",
 "status.haldencollider.warming": "Getting warm! It needs more cooling.",
 "notice.haldencollider.no_power": "The power ran out and the beam was lost.",
 "notice.haldencollider.no_coolant": "Too warm. The beam was lost.",
 "notice.haldencollider.inputs_gone": "Somebody took the atoms out.",
 "notice.haldencollider.weaker": "Not enough energy left for this one.",
 "fault.haldencollider.gap": "The tube stops here",
 "fault.haldencollider.turned": "Turned the wrong way",
 "fault.haldencollider.too_long": "Too long (over %s blocks)",
 "fault.haldencollider.too_short": "Only %s blocks long. It needs 20.",
 "fault.haldencollider.corner_pipe": "Corner needs a magnet",
 "fault.haldencollider.scorched": "Scorched: use a wrench",
 "fault.haldencollider.hall": "Hall unfinished, %s to go",
 "fault.haldencollider.two_desks": "A second desk. One will do.",
 "fault.haldencollider.no_injector": "There is no Injector in the ring.",
 "fault.haldencollider.two_injectors": "%s Injectors. The beam needs just one.",
 "fault.haldencollider.no_detector": "There is no Detector in the ring.",
 "fault.haldencollider.no_cavity": "There is no Accelerator Cavity in it.",
 "fault.haldencollider.no_pump": "There is no Cryo Pump in the ring.",
 "jei.haldencollider.title": "Collider",
 "jei.haldencollider.energy": "Beam: %s TeV or more",
 "jei.haldencollider.time": "%s s, plus %s million FE",
 "jei.haldencollider.time_big": "%s s, plus %s billion FE",
 "jei.haldencollider.ring": "A ring is any closed loop of beam parts on one level, 20 to 400 blocks long. It needs one desk, one Injector, a finished Detector hall, a Cryo Pump and some Accelerator Cavities, with a Bending Magnet in every corner.\n\nLong straights make a strong beam. A big ring with few cavities is as good as a small one with many, and much cheaper to run.",
 "jei.haldencollider.hall": "Put the Detector in the ring with two straight Beam Pipes on each side. Then click it with Tracker Shells (40) and Iron Yokes (80). The hall is 5 blocks wide and tall, so the pipe must be at least two blocks above the floor.\n\nA ring can have several halls. Each one gets its own chance at the rare results.",
 "jei.haldencollider.cold": "Heat a pump can take away per tick: ice 20, packed ice 30, blue ice 40, cooling fluid 50, Coolant Cell 60, liquid oxygen 80.",
}
put(f"assets/{ID}/lang/en_us.json", L)
put(f"assets/{ID}/sounds.json", {n: {"sounds": [{"name": f"{ID}:{n}", **({"attenuation_distance": d} if d else {})}]} for n, d in (("hum", 20), ("collide", 32), ("dump", 48), ("form", 32))})
for b in B:
    n = b.split(":")[1]
    put(f"data/{ID}/loot_table/blocks/{n}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": b}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
put("data/minecraft/tags/block/mineable/pickaxe.json", {"values": B})
put("data/create/tags/block/wrench_pickup.json", {"values": B})
put("data/create/tags/block/non_movable.json", {"values": [f"{ID}:collider_controller", f"{ID}:detector", f"{ID}:injector", f"{ID}:cryo_pump"]})
put("data/c/tags/block/relocation_not_supported.json", {"values": [f"{ID}:collider_controller", f"{ID}:detector", f"{ID}:injector", f"{ID}:cryo_pump"]})
put(f"data/{ID}/tags/item/patches.json", {"values": [{"id": "#c:plates/copper", "required": False}, {"id": "#c:plates/steel", "required": False}, {"id": "#c:plates/titanium", "required": False}, {"id": "minecraft:copper_ingot"}]})
def when(kind, i): return {} if i.startswith("minecraft:") else {"neoforge:conditions": [{"type": "neoforge:item_exists", "item": i} if kind == "item" else {"type": "neoforge:mod_loaded", "modid": i.split(":")[0]}]}
def coolants(kind, d): put(f"data/{ID}/data_maps/{kind}/coolant.json", {"values": {i: {**when(kind, i), "cold": c, "power": p} for i, (c, p) in d.items()}})
coolants("item", {"minecraft:snow_block": (3000, 15), "minecraft:ice": (6000, 20), "minecraft:packed_ice": (18000, 30), "minecraft:blue_ice": (48000, 40), "bottledsun:coolant_cell": (72000, 60)})
coolants("fluid", {"tfmg:cooling_fluid": (150, 50), "northstar:liquid_oxygen": (200, 80)})
for a in ("ring", "hall", "collision", "energy_100", "energy_200", "strange_matter", "dump"):
    put(f"data/{ID}/advancement/{a}.json", {"criteria": {"done": {"trigger": "minecraft:impossible"}}})
put("pack.mcmeta", {"pack": {"description": "Halden Collider", "pack_format": 34, "supported_formats": [34, 48]}})
print(len(L), "lines of text")
