"""Writes lang, loot tables, tags, data maps, advancements and sounds.json of Halden Collider. Run: python3 tools/data.py"""
import json, pathlib
R = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources"
def put(path, d): f = R / path; f.parent.mkdir(parents=True, exist_ok=True); f.write_text(json.dumps(d, indent=1, ensure_ascii=False) + "\n", encoding="utf-8")
ID = "haldencollider"; PARTS = [f"{ID}:{n}" for n in ("beam_pipe", "bending_magnet", "accelerator_cavity", "injector", "cryo_pump", "detector", "ring_casing")]; DESK = f"{ID}:collider_controller"

L = {
 "itemGroup.haldencollider": "Halden Collider",
 "block.haldencollider.collider_controller": "Collider Desk",
 "block.haldencollider.collider_controller.tip1": "Put it down first. The ring goes behind it, and an outline shows where.",
 "block.haldencollider.collider_controller.tip2": "Right-click it to choose a size, and later to see what is wrong. Power goes in here or at any cavity.",
 "block.haldencollider.beam_pipe": "Beam Pipe",
 "block.haldencollider.beam_pipe.tip1": "Fills one slot of the ring: 3 blocks long and 3 blocks thick. Aim at the outline.",
 "block.haldencollider.beam_pipe.tip2": "Sneak to put up eight in a row. The other parts can take the place of a pipe.",
 "block.haldencollider.bending_magnet": "Bending Magnet",
 "block.haldencollider.bending_magnet.tip1": "Bends the beam. Every quarter of the ring needs one.",
 "block.haldencollider.bending_magnet.tip2": "Needs cooling. Warm magnets let go, and the beam leaves without you.",
 "block.haldencollider.accelerator_cavity": "Accelerator Cavity",
 "block.haldencollider.accelerator_cavity.tip1": "Pushes the beam once per lap. Four times as many cavities give twice the energy.",
 "block.haldencollider.accelerator_cavity.tip2": "25,000 FE per tick and 10 heat each at 100%% voltage. Takes power for the whole ring.",
 "block.haldencollider.injector": "Injector",
 "block.haldencollider.injector.tip1": "Two slots of things to throw at each other. Takes belts, funnels, hoppers and pipes on any side.",
 "block.haldencollider.injector.tip2": "One per ring. It only accepts things that some collision can use.",
 "block.haldencollider.cryo_pump": "Cryo Pump",
 "block.haldencollider.cryo_pump.tip1": "Drinks ice, Coolant Cells, cooling fluid or liquid oxygen. Colder things cool faster.",
 "block.haldencollider.cryo_pump.tip2": "Goes in any slot of the ring. The desk shows heat and cooling side by side.",
 "block.haldencollider.detector": "Detector",
 "block.haldencollider.detector.tip1": "Three slots long. Fill it with 40 Tracker Shells and 80 Iron Yokes.",
 "block.haldencollider.detector.tip2": "Just click it with a stack of them in your hand. Results come out of any side.",
 "block.haldencollider.ring_casing": "Particle Collider",
 "item.haldencollider.strange_matter": "Strange Matter",
 "item.haldencollider.strange_matter.tip1": "Up, down and strange. It would like everything else to be strange too.",
 "item.haldencollider.strange_matter.tip2": "Collide it with osmium to make antimatter.",
 "item.haldencollider.detector_tracker": "Tracker Shell",
 "item.haldencollider.detector_tracker.tip1": "Silicon that sees where everything went. A Detector takes 40.",
 "item.haldencollider.detector_tracker.tip2": "Click the Detector with a stack in your hand.",
 "item.haldencollider.detector_yoke": "Iron Yoke",
 "item.haldencollider.detector_yoke.tip1": "Armour plate, painted white so that it looks expensive. A Detector takes 80.",
 "item.haldencollider.detector_yoke.tip2": "Click the Detector with a stack in your hand.",
 "message.haldencollider.repaired": "Good as new. Nobody has to know.",
 "message.haldencollider.formed": "The detector closes with a very expensive clunk.",
 "message.haldencollider.missing": "Still needed: %s Tracker Shells and %s Iron Yokes",
 "message.haldencollider.blocked": "%s blocks are in the way. They are marked in red.",
 "message.haldencollider.placed": "%s of %s slots filled",
 "message.haldencollider.aim": "Aim at the blue outline of the ring.",
 "message.haldencollider.no_desk": "Put down a Collider Desk first. It shows where the ring goes.",
 "message.haldencollider.no_detector": "These go into a Detector. Aim at one.",
 "message.haldencollider.put.full": "There is no room for it here. Break the piece that is there first.",
 "message.haldencollider.put.needs_three": "A Detector needs three slots in a row, empty or with pipes in them.",
 "message.haldencollider.put.standing_in_it": "Somebody is standing in it.",
 "message.haldencollider.put.not_yours": "You can not build here.",
 "message.haldencollider.put.too_far": "That part of the ring is too far away.",
 "gui.haldencollider.on": "On",
 "gui.haldencollider.off": "Off",
 "gui.haldencollider.heat": "Heat %s, cooling %s",
 "gui.haldencollider.heat.tip": "If the heat is higher than the cooling, the ring runs warm and the beam gets weaker. Over 60 K it is lost.",
 "gui.haldencollider.energy": "Beam",
 "gui.haldencollider.energy.tip": "What the beam has, and the most this ring can give it. The yellow mark is what the collision needs. More than that makes it faster and luckier.",
 "gui.haldencollider.temperature": "Cold",
 "gui.haldencollider.temperature.tip": "Below 10 K is perfect. Over 60 K the magnets let go and the beam burns a hole in something.",
 "gui.haldencollider.power": "Power",
 "gui.haldencollider.run": "Collision",
 "gui.haldencollider.voltage": "Voltage",
 "gui.haldencollider.voltage.tip": "Turning it up gives more energy for more power and a lot more heat. Turning it down is cheap and cool.",
 "gui.haldencollider.draw": "Uses %sFE per tick",
 "gui.haldencollider.needs": "Needs %s TeV",
 "gui.haldencollider.fine": "The ring is in order. Enjoy it while it lasts.",
 "gui.haldencollider.find.tip": "Click to mark the place with a red light.",
 "gui.haldencollider.chance": "Chance: %s%%",
 "gui.haldencollider.rare": "Rare: a stronger beam and more detectors help",
 "gui.haldencollider.cold": "Cold left",
 "gui.haldencollider.cold.tip": "What is left of the last sip. The number is the heat it can take away per tick. Liquid is used before items.",
 "gui.haldencollider.takes": "Takes %s",
 "gui.haldencollider.tank_empty": "Empty tank",
 "gui.haldencollider.tank": "%s: %s mB",
 "gui.haldencollider.pieces": "%s of %s slots filled",
 "gui.haldencollider.across": "%s wide, %s magnets",
 "gui.haldencollider.cavities": "%s cavities",
 "gui.haldencollider.size": "%s slots",
 "status.haldencollider.waiting": "Part of the ring is too far away. Waiting.",
 "status.haldencollider.paused": "Paused: part of the ring is asleep.",
 "status.haldencollider.open": "Building: %s of %s slots filled.",
 "status.haldencollider.fault": "The ring needs attention.",
 "status.haldencollider.off": "Switched off.",
 "status.haldencollider.held": "Held by redstone.",
 "status.haldencollider.resting": "Starting again in a moment.",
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
 "status.haldencollider.empty": "Choose a size, then build the ring.",
 "notice.haldencollider.no_power": "The power ran out and the beam was lost.",
 "notice.haldencollider.no_coolant": "Too warm. The beam was lost.",
 "notice.haldencollider.inputs_gone": "Somebody took the atoms out.",
 "notice.haldencollider.weaker": "Not enough energy left for this one.",
 "fault.haldencollider.empty": "%s slots to fill. Start with an Injector.",
 "fault.haldencollider.gap": "%s slots still empty",
 "fault.haldencollider.scorched": "Scorched: use a wrench",
 "fault.haldencollider.hall": "Detector: %s parts to go",
 "fault.haldencollider.no_magnet": "No magnet in this quarter",
 "fault.haldencollider.no_injector": "There is no Injector in the ring.",
 "fault.haldencollider.two_injectors": "%s Injectors. One is enough.",
 "fault.haldencollider.no_detector": "There is no Detector in the ring.",
 "fault.haldencollider.no_cavity": "There is no Accelerator Cavity in it.",
 "fault.haldencollider.no_pump": "There is no Cryo Pump in the ring.",
 "jei.haldencollider.title": "Collider",
 "jei.haldencollider.energy": "Beam: %s TeV or more",
 "jei.haldencollider.time": "%s s, plus %s million FE",
 "jei.haldencollider.time_big": "%s s, plus %s billion FE",
 "jei.haldencollider.ring": "Put the desk down and click it to choose how big the ring will be: 16 to 96 slots, which is 18 to 95 blocks across. A blue outline shows where it goes. Hold a part, aim at the outline and click. Each part fills one slot, 3 blocks long and 3 blocks thick, and digs itself into the ground if it has to.\n\nA ring needs one Injector, a finished Detector, a Cryo Pump, some Accelerator Cavities and a Bending Magnet in every quarter. Beam Pipe fills the rest.\n\nA big ring bends the beam less, so it needs fewer cavities for the same energy and is much cheaper to run.",
 "jei.haldencollider.hall": "A Detector fills three slots of the ring. Click it with Tracker Shells (40) and Iron Yokes (80) until it is whole. It opens when something is happening inside.\n\nA ring can have several Detectors. Each one gets its own chance at the rare results.",
 "jei.haldencollider.cold": "Heat a pump can take away per tick: ice 20, packed ice 30, blue ice 40, cooling fluid 50, Coolant Cell 60, liquid oxygen 80.",
}
put(f"assets/{ID}/lang/en_us.json", L)
put(f"assets/{ID}/sounds.json", {n: {"sounds": [{"name": f"{ID}:{n}", **({"attenuation_distance": d} if d else {})}]} for n, d in (("hum", 20), ("collide", 32), ("dump", 48), ("form", 32))})
# the pieces of the ring drop themselves (ControllerBlockEntity.lost), so only the desk has a loot table
put(f"data/{ID}/loot_table/blocks/collider_controller.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": DESK}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
put("data/minecraft/tags/block/mineable/pickaxe.json", {"values": [DESK] + PARTS})
put("data/create/tags/block/wrench_pickup.json", {"values": [DESK] + PARTS})
put("data/create/tags/block/non_movable.json", {"values": [DESK] + PARTS})
put("data/c/tags/block/relocation_not_supported.json", {"values": [DESK] + PARTS})
def soft(*tags): return [{"id": t, "required": False} for t in tags]
put(f"data/{ID}/tags/block/ring_digs.json", {"values": soft("#minecraft:dirt", "#minecraft:sand", "#minecraft:base_stone_overworld", "#minecraft:base_stone_nether", "#minecraft:leaves", "#minecraft:logs_that_burn", "#minecraft:snow", "#minecraft:ice", "#minecraft:flowers", "#minecraft:terracotta", "#minecraft:nylium", "#minecraft:saplings", "#c:gravels", "#c:sands", "#c:sandstone/blocks", "#c:end_stones", "#c:cobblestones", "minecraft:clay", "minecraft:bamboo", "minecraft:cactus", "minecraft:sugar_cane", "minecraft:pumpkin", "minecraft:melon", "minecraft:mushroom_stem", "minecraft:red_mushroom_block", "minecraft:brown_mushroom_block", "minecraft:calcite", "minecraft:dripstone_block", "minecraft:pointed_dripstone", "minecraft:magma_block")})
put(f"data/{ID}/tags/item/patches.json", {"values": [{"id": "#c:plates/copper", "required": False}, {"id": "#c:plates/steel", "required": False}, {"id": "#c:plates/titanium", "required": False}, {"id": "minecraft:copper_ingot"}]})
def when(kind, i): return {} if i.startswith("minecraft:") else {"neoforge:conditions": [{"type": "neoforge:item_exists", "item": i} if kind == "item" else {"type": "neoforge:mod_loaded", "modid": i.split(":")[0]}]}
def coolants(kind, d): put(f"data/{ID}/data_maps/{kind}/coolant.json", {"values": {i: {**when(kind, i), "cold": c, "power": p} for i, (c, p) in d.items()}})
coolants("item", {"minecraft:snow_block": (3000, 15), "minecraft:ice": (6000, 20), "minecraft:packed_ice": (18000, 30), "minecraft:blue_ice": (48000, 40), "bottledsun:coolant_cell": (72000, 60)})
coolants("fluid", {"tfmg:cooling_fluid": (150, 50), "northstar:liquid_oxygen": (200, 80)})
for a in ("ring", "hall", "collision", "energy_100", "energy_200", "strange_matter", "dump"):
    put(f"data/{ID}/advancement/{a}.json", {"criteria": {"done": {"trigger": "minecraft:impossible"}}})
put("pack.mcmeta", {"pack": {"description": "Halden Collider", "pack_format": 34, "supported_formats": [34, 48]}})
print(len(L), "lines of text")
