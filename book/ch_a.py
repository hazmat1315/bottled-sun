from dsl import *
# ============================================================ CHAPTER 0
C("start","Orientation","Sign here, here, and initial there","ftbquests:book","main",tier=1)
Q("welcome","Welcome to Halden Works","You are the entire staff",
 ["The Works went dark years ago. Officially it was 'restructuring'. Unofficially, someone put a fork in something.",
  "You found one thing in the site office worth keeping: a blueprint titled &6BOTTLED SUN, REV 9&r. The first eight revisions are not discussed. There is a crater.",
  "Your job, should you fail to find a better one, is to finish it. You will go from a wooden water wheel to a working fusion reactor, and you will do it with an amount of conveyor belt that concerns people.",
  "Tick the box to accept. There is no box for declining. Legal checked."],
 [("check","I have read the safety manual (I have not)")],["16 minecraft:bread","minecraft:iron_pickaxe","minecraft:iron_axe","minecraft:iron_shovel","minecraft:iron_sword","16 minecraft:torch"],[],shape="gear",size=2.0,icon="bottledsun:bottled_sun")
Q("howto","How This Book Works","Two minutes, then you can play",
 ["Chapters go top to bottom. Each one ends in a &6Core&r, and the next chapter's important machines refuse to exist without it. There is no skipping to the reactor on day two.",
  "Hexagon quests are the main path. Round ones are optional, and usually where the snacks are.",
  "Click a reward to claim it, and do it as you go, because most of them are parts for the next quest."],
 [("check","Understood")],["create:goggles"],["welcome"])
Q("jei","Press R. Press U. Press W.","The holy trinity",
 ["&bR&r over an item shows how to make it. &bU&r shows what it is used for. That is JEI, the recipe viewer.",
  "&bHold W&r over most Create things to &dPonder&r them: a small animated scene that shows the machine being built and working.",
  "If this book and JEI ever disagree, believe JEI. It was not written at 2am."],
 [("check","I will Ponder before I wander")],["16 minecraft:cooked_beef"],["howto"])
Q("ultimine","Mining, But Rude","Hold the grave key",
 ["Hold the &b` key&r (under Escape) while mining and you will take the whole vein, tree or tunnel at once. Hold it and scroll to change shape.",
  "The plan is about an hour of mining by hand, and then you build a machine to do it.",
  "By chapter 3 you will have drills on endless ore veins and may retire the pickaxe with full honours."],
 ["32 #minecraft:logs"],["16 minecraft:coal","create:wrench"],["jei"])
Q("mac","For the Fanless Among Us","MacBook Air owners, a moment",
 ["This pack ships with a full set of performance mods and gentle default settings: 9 chunks of render distance, 60 FPS cap, no cloud nonsense.",
  "If you are on an Air, there is no fan. Physics is now your coolant system. Give Minecraft &b6 GB&r of RAM, not all 16, and leave the render distance under 12.",
  "Shaders work (Iris is included) but they are the fastest way to turn a laptop into a panini press. If things chug: fewer items lying loose on belts, fewer entities, and turn down the nuclear mod's particle quality in its config screen."],
 [("check","My lap is ready")],["8 minecraft:snow_block"],["howto"],opt=True)
Q("music","The Good Tracks","You know the ones",
 ["Taswell, Dreiton, Aria Math, Haunt Muskie, Biome Fest and Blind Spots only ever played in Creative mode, which was a waste.",
  "They now play in survival, along with the old calm classics, and the long silence between songs is down to about two minutes.",
  "If a lone piano note makes you stare into the middle distance thinking about 2012, that is normal. Drink some water."],
 [("check","I am not crying, it is the furnace")],["minecraft:jukebox"],["howto"],opt=True)

# ============================================================ CHAPTER 1
C("gears","1. First Gears","It goes round. That is the whole pitch.","create:cogwheel","main",tier=1)
Q("alloy","Andesite Alloy","The grey stuff. It is delicious.",
 ["Andesite plus iron or zinc nuggets. This pack makes &b3 per craft&r instead of 1, because we respect your evenings.",
  "If there is no andesite nearby, three cobblestone and a gravel make four of it.",
  "You will need a truly silly amount, so make a stack or three."],
 ["16 create:andesite_alloy"],["16 create:andesite_alloy","8 minecraft:iron_ingot"],["ultimine"],shape="hexagon",size=1.5)
Q("casing","Andesite Casing","Right-click a log with a rock",
 ["Strip a log with an axe, then right-click it with andesite alloy. There is no crafting table involved. You just sort of insist at it.",
  "Every machine in this chapter is one of these with extra bits glued on."],
 ["4 create:andesite_casing"],["8 create:shaft","8 create:cogwheel"],["alloy"],shape="hexagon")
Q("wheel","Water Wheel","Rated for one (1) river",
 ["Plop it next to flowing water and it turns. Turning is called &bSU&r (stress units) for how much work you can do, and &bRPM&r for how fast you do it.",
  "Going faster costs more stress. If everything stops at once, you are overstressed. So is the network.",
  "A &blarge water wheel&r is a cheap upgrade, and it looks right on the side of a cottage."],
 ["create:water_wheel"],["create:stressometer","create:speedometer"],["casing"],shape="hexagon")
Q("windmill","Windmill","Free energy (terms apply)",
 ["Windmill bearing, some sails or wool, a bit of superglue. More sails means more power, up to 128.",
  "It needs no river, no fuel and no maintenance. Its one weakness is that you will spend three hours making it look like a proper Dutch one."],
 ["create:windmill_bearing"],["16 create:white_sail"],["casing"],opt=True)
Q("mill","Millstone","Gravel's natural predator",
 ["Grinds things into smaller things. Wheat to flour, gravel to flint, bones to more bone meal than a crafting table will ever admit to.",
  "Power goes in from the side, items go in the top."],
 ["create:millstone"],["16 minecraft:wheat"],["wheel"],opt=True)
Q("press","Mechanical Press","Bonk",
 ["The press turns ingots into &bsheets&r with one confident bonk. Put items on a depot or belt &bone block gap&r below it.",
  "Ponder it if you are unsure where the gap goes."],
 ["create:mechanical_press"],["8 minecraft:copper_ingot","8 minecraft:iron_ingot"],["wheel"],shape="hexagon")
Q("sheets","Sheet Happens","We apologise for the title",
 ["Iron sheets and copper sheets. You need both for the first Core, and for nearly every machine after it."],
 ["8 create:iron_sheet","8 create:copper_sheet"],["16 create:belt_connector"],["press"])
Q("mixer","Basin and Mixer","Stirred, not shaken",
 ["A mechanical mixer over a basin combines things. It works faster at higher RPM and it makes andesite alloy so you can stop doing it by hand like some kind of peasant.",
  "It needs at least &b30 RPM&r. If it just hovers there judging you, use a large cogwheel onto a small one to double the speed."],
 ["create:basin","create:mechanical_mixer"],["create:large_cogwheel","16 minecraft:andesite"],["press"],shape="hexagon")
Q("saw","Mechanical Saw","Mind your fingers",
 ["Cuts logs into six planks instead of four. Point it sideways at a tree and it becomes a lumberjack.",
  "It also hurts if you stand on it, as you would expect from a saw."],
 ["create:mechanical_saw"],["16 minecraft:oak_log"],["press"],opt=True)
Q("drill1","Mechanical Drill","Cobblestone, forever",
 ["One drill facing the spot where lava meets water gives you infinite cobble, as it has since 2011.",
  "Create Cobblestone also adds a proper mechanical generator if you would rather not play with lava indoors."],
 ["create:mechanical_drill"],["minecraft:lava_bucket","minecraft:water_bucket"],["press"],opt=True)
Q("belts","Belts","The first one is free",
 ["Two shafts and one belt connector. Belts carry items, and you, and the occasional surprised chicken.",
  "If you have no kelp, compacting leaves in a basin makes dried kelp here.",
  "If you catch yourself muttering 'the factory must grow', carry on."],
 ["8 create:belt_connector"],["4 create:andesite_funnel","2 create:chute"],["mixer"],shape="hexagon")
Q("fan","Encased Fan","Washing machine, smoker, exorcist",
 ["Blow air through &bwater&r to wash items, &bfire&r to smoke, &blava&r to blast and &bsoul fire&r to haunt.",
  "Washing crushed ore gives you bonus nuggets. Washing red sand gives you gold."],
 ["create:encased_fan"],["minecraft:lava_bucket"],["belts"],opt=True)
Q("crush1","Double Trouble","Crush first, smelt second",
 ["Mechanical crafting is for the next chapter, but the moment you have &bcrushing wheels&r, raw ore goes in and more than one ingot comes out.",
  "Until then, a pick with Fortune does nicely. Ultimine respects enchantments."],
 [("check","Noted, will crush")],["8 minecraft:raw_iron","8 minecraft:raw_copper","8 create:raw_zinc"],["fan"],opt=True)
Q("core1","The Andesite Core","Chapter 1 complete",
 ["Basin plus press: a casing, a small cog, a large cog, two copper sheets and two iron sheets. Bonk. &6Two Cores.&r",
  "It hums very faintly. Nobody designed it to do that.",
  "This opens up &bheat&r, and heat opens up brass, and brass opens up everything. If you ever wondered what the Bronze Age felt like from inside: this, but with more cogs."],
 ["bottledsun:andesite_core"],["4 bottledsun:andesite_core","xp 200"],["belts","sheets"],shape="gear",size=2.0)

# ============================================================ CHAPTER 2
C("brass","2. Brass and Bytes","Now with 100% more computer","create:brass_ingot","main",tier=2)
Q("nether","A Brief Trip to Hell","In and out, twenty minutes",
 ["You need a Blaze, and the Blaze lives in the Nether. Take a shield, take food, do not take a bed.",
  "Craft an &bempty blaze burner&r (it needs an Andesite Core) and right-click a Blaze with it. It lives in there now, and it does your chores.",
  "One Blaze is enough for this quest, though you will want more burners later."],
 ["create:blaze_burner"],["16 minecraft:quartz","8 minecraft:blaze_powder","16 minecraft:cooked_porkchop"],["core1"],shape="hexagon",size=1.5)
Q("brassingot","Brass","Copper plus zinc plus captive demon",
 ["Put the burner under a basin, feed it coal or logs, and mix copper and zinc. Two brass per go.",
  "A smouldering burner wants fuel, and a glowing one is fine. If it has gone blue, someone gave it cake."],
 ["16 create:brass_ingot"],["16 create:brass_ingot"],["nether"],shape="hexagon")
Q("tubes","Electron Tubes","It is 1947 in here",
 ["Rose quartz, polished with sandpaper, on an iron sheet. In a mixer, rose quartz takes &b3 redstone&r instead of 8. You are welcome.",
  "Out of Nether quartz? Sand and amethyst in a mixer makes more."],
 ["4 create:electron_tube"],["8 create:polished_rose_quartz"],["brassingot"],shape="hexagon")
Q("deployer","Deployer","A hand on a box",
 ["The deployer uses items the way a player does: placing, clicking and swinging.",
  "It is the star of &bassembly lines&r, where one item trundles down a belt and gets things stuck to it."],
 ["2 create:deployer"],["8 create:brass_sheet"],["tubes"],shape="hexagon")
Q("precision","Precision Mechanism","The one everyone complains about",
 ["Normally this takes five loops and fails when it feels like it. Here it takes &btwo loops and never fails&r.",
  "Gold sheet in, then small cog, large cog, iron nugget, twice round. Three deployers in a row over a belt makes it automatic, and watching it run is the closest this hobby gets to a spa day."],
 ["4 create:precision_mechanism"],["4 create:precision_mechanism"],["deployer"],shape="hexagon")
Q("crafter","Mechanical Crafters","Crafting table, but a wall",
 ["For recipes too big for a 3x3 grid and too important for you. Click the arrows with a wrench so they all flow to one exit.",
  "Your first job for them is a pair of &bcrushing wheels&r."],
 ["9 create:mechanical_crafter"],["4 create:brass_casing"],["tubes"])
Q("wheels","Crushing Wheels","Two enter. Gravel leaves.",
 ["Set them two apart, spinning &btowards&r each other. Feed from the top.",
  "They double your ore, make sand from gravel, and they will accept a cow."],
 ["2 create:crushing_wheel"],["16 create:crushed_raw_iron","16 create:crushed_raw_gold"],["crafter"])
Q("arm","Mechanical Arm","Please do not name it",
 ["Picks things up, puts things down. Set inputs and outputs by right-clicking blocks while holding the arm, then place it.",
  "It reaches about five blocks, and you will have named it by the end of the day."],
 ["create:mechanical_arm"],["create:brass_funnel","create:brass_tunnel"],["precision"],opt=True)
Q("certus","Certus Quartz, No Meteor Required","Astronomers furious",
 ["Applied Energistics usually sends you out to hunt meteorites with a compass. We have cancelled the meteorites.",
  "&bHeated mixing:&r quartz, amethyst and redstone gives two certus quartz. Make a small pile.",
  "This is early for a storage network, and that is on purpose. Nobody misses forty unsorted chests."],
 ["16 ae2:certus_quartz_crystal"],["8 minecraft:amethyst_shard"],["brassingot"],shape="hexagon")
Q("charger","Charger and Fluix","Shocking",
 ["The charger zaps certus into &bcharged certus&r. A hand crank from AE2 powers it early on.",
  "Charged certus, quartz and redstone in a mixer makes &bfluix&r. The old way, dropping it all in water, still works if you miss it."],
 ["ae2:charger","8 ae2:fluix_crystal"],["ae2:crank"],["certus"])
Q("presses","Inscriber Presses","The world's most stolen cookware",
 ["Four presses, all made in a &bheated basin press&r from an iron block plus the obvious ingredient: silicon, gold, certus or diamond.",
  "Smelt certus dust for silicon. Then the inscriber stamps processors, or you can skip straight to pressing them in a heated basin if you prefer your computing hot."],
 ["ae2:silicon_press","ae2:logic_processor_press","ae2:calculation_processor_press","ae2:engineering_processor_press"],["4 ae2:silicon"],["charger"])
Q("network","Hello, World","Your items have moved to the cloud",
 ["&bDrive&r, &bterminal&r, some &bfluix cable&r, a &bstorage cell&r and power. That is a working network. All your stuff, one search bar.",
  "Small networks of up to 8 devices do not need a controller. Past 8 they do, or nothing works.",
  "Power it with a &bvibration chamber&r, which burns coal and makes no jokes about its name, so neither will we."],
 ["ae2:drive","ae2:terminal","ae2:item_storage_cell_1k"],["2 ae2:item_storage_cell_1k","16 ae2:fluix_glass_cable"],["presses"],shape="hexagon",size=1.5)
Q("vibe","Power the Network","1.21 jiggawatts not required",
 ["Coal in, power out. Alternatively, a &bCreate alternator&r from the Power Routes book runs it off your water wheel."],
 ["ae2:vibration_chamber"],["32 minecraft:coal"],["network"],opt=True)
Q("craftterm","Crafting Terminal","The good one",
 ["A terminal with a crafting grid that pulls from your whole network. Once you have used it, ordinary crafting tables feel like churning butter."],
 ["ae2:crafting_terminal"],["ae2:item_storage_cell_4k"],["network"])
Q("core2","The Brass Core","Chapter 2 complete",
 ["Your first real assembly line: brass sheet, then precision mechanism, electron tube, Andesite Core, then a bonk. Two Cores per run.",
  "The Deep Dig is next. Bring torches."],
 ["bottledsun:brass_core"],["4 bottledsun:brass_core","xp 300"],["precision","network"],shape="gear",size=2.0)

# ============================================================ CHAPTER 3
C("deep","3. The Deep Dig","They delved, but responsibly","createoreexcavation:drilling_machine","main",tier=3)
Q("finder","Vein Finder","Dowsing, but peer reviewed",
 ["Right-click to sniff out &bore veins&r in the chunks around you. These are not the little blobs you mined as a child. They are chunk-sized and &aendless&r.",
  "The recipe is easy here: amethyst, copper sheet, redstone, stick. The &bVein Atlas&r remembers what you find, because you will not."],
 ["createoreexcavation:vein_finder"],["createoreexcavation:vein_atlas"],["core2"],shape="hexagon",size=1.5)
Q("driller","Drilling Machine","Strike the earth!",
 ["A multiblock that sits on a vein and pulls ore out until the sun burns out, or until you build your own.",
  "Feed it rotation, put a &bdrill&r in it, and collect from the output. Losing is fun, but this is not that game: there are no hidden fun things down here. Probably."],
 ["createoreexcavation:drilling_machine","createoreexcavation:drill"],["32 minecraft:raw_iron","16 minecraft:raw_gold"],["finder"],shape="hexagon",size=1.5)
Q("iron","Pumping Iron","And copper. And zinc.",
 ["Park a drill on an iron vein and connect it to your network. You have now automated the thing most people think Minecraft is about.",
  "Iron, copper, zinc, gold, coal, redstone, lapis and diamond veins all exist. So do certus, tin, osmium, lead, nickel, lithium, bauxite and sulfur."],
 ["64 #c:raw_materials/iron"],["4 minecraft:diamond"],["driller"])
Q("steam","Steam Engine","Choo",
 ["Fluid tank, water, heat underneath, steam engines on the sides. A maxed boiler (nine burners, all fed blaze cakes, nine engines) makes a frankly irresponsible amount of SU.",
  "Lava, coal or a big happy pile of blaze burners all work. Ponder it for the boiler levels."],
 ["create:steam_engine"],["8 create:fluid_tank","create:mechanical_pump"],["driller"],shape="hexagon")
Q("diesel1","Diesel Engine","Smells like a tractor",
 ["No oil yet, but plants burn too. &bPlant oil plus ethanol makes biodiesel&r, so your power source can now be potatoes.",
  "Somewhere, a Glados is very proud of you."],
 ["createdieselgenerators:diesel_engine"],["16 minecraft:potato","16 minecraft:wheat_seeds"],["steam"],opt=True)
Q("sample","Core Sample","What is down there?",
 ["Find a &bDeep Vein&r, which are common, and put a drill on it. Nothing else brings up &6core samples&r.",
  "The Soviets dug the Kola Superdeep Borehole to 12,262 metres and stopped because the rock turned to plastic. You stopped at one block down because the machine is magic."],
 ["8 bottledsun:core_sample"],["8 minecraft:obsidian"],["driller"],shape="hexagon")
Q("obsidian","Obsidian Sheets","Crunchy",
 ["Crush obsidian to powder, pour lava on it with a spout, press it twice. This is a &bsturdy sheet&r and yes, it counts as an obsidian plate.",
  "Trains need these too, if you hear the call of the rail."],
 ["2 create:sturdy_sheet"],["4 create:sturdy_sheet"],["driller"])
Q("doubling","Ore Doubling, a Buffet","Pick your poison",
 ["&bCrushing wheels&r then smelt: simple and good. &bCrush then wash&r with a fan: extra nuggets on top. &bBlast furnace&r for steel later. And in chapter 8, Mekanism takes it to x5 and shows off.",
  "Any of them will do. Start with the one you have parts for."],
 ["32 create:crushed_raw_iron"],["16 create:experience_nugget"],["iron"],opt=True)
Q("train","Trains","The user has discovered trains",
 ["Your best veins will be far away. A train fixes that.",
  "Steam 'n' Rails is included for the extra bogeys, semaphores and headstocks. If you know what a headstock is, we already lost you to this quest. See you in 40 hours."],
 ["create:railway_casing","16 create:track"],["64 create:track","create:schedule"],["obsidian"],opt=True)
Q("loader","Keep It Running","Schrodinger's quarry",
 ["Machines stop when nobody is near, because Minecraft only runs the chunks around you.",
  "Craft an empty chunk loader (one Brass Core), then right-click a &bGhast&r with it. The Ghast keeps the chunks awake by being upset. It needs rotation to run."],
 ["create_power_loader:andesite_chunk_loader"],["8 minecraft:ender_pearl"],["iron"],opt=True)
Q("core3","The Deep Core","Chapter 3 complete",
 ["A core sample goes down the line: Brass Core, obsidian sheet, electron tube, bonk. Two per run.",
  "Manual mining is now officially a hobby."],
 ["bottledsun:deep_core"],["4 bottledsun:deep_core","xp 400"],["sample","obsidian"],shape="gear",size=2.0)

# ============================================================ CHAPTER 4
C("steel","4. Heavy Industry","A small Sheffield","tfmg:blast_furnace_output","main",tier=4)
Q("castiron","Cast Iron","Iron with the carbon left in",
 ["Compact iron with coal in a heated basin. It is heavy and brittle, and the first iron bridge was made of it in 1779.",
  "You need it for pipes and coke ovens."],
 ["16 tfmg:cast_iron_ingot"],["16 tfmg:cast_iron_ingot"],["core3"],shape="hexagon",size=1.5)
Q("coke","Coke Ovens","The other kind",
 ["Coal goes in, &bcoal coke&r comes out, along with creosote and a smell that lowers local house prices.",
  "Coke burns hotter and cleaner than coal, and steel will not happen without it. One Deep Core makes four oven blocks. Ponder shows the shape."],
 ["tfmg:coke_oven","16 tfmg:coal_coke"],["16 tfmg:coal_coke"],["castiron"],shape="hexagon")
Q("fireclay","Fireproof Bricks","Bricks with a thick skin",
 ["Fireclay balls, smelted, stacked. They line the blast furnace so that the inside stays inside."],
 ["32 tfmg:fireproof_bricks"],["16 tfmg:fireproof_bricks"],["castiron"])
Q("blast","The Blast Furnace","Not the 3x3 crafting recipe one",
 ["A proper tower: output block at the base, fireproof brick walls, reinforcement round the outside, coke and iron and flux in the top, &bhot air&r blown in from blast stoves.",
  "Hold W on the output block and follow the scene step by step. This is the biggest build so far, so take it slowly.",
  "Flux is limesand, which is just limestone that has been crushed and is now sad."],
 ["tfmg:blast_furnace_output","tfmg:blast_stove"],["32 tfmg:limesand","4 tfmg:casting_basin"],["coke","fireclay"],shape="hexagon",size=1.5)
Q("crucible","The Lazy Steel Option","Route B",
 ["No blast furnace? No worries. Superheated mixing: one cast iron, one coal coke, one limesand, one steel.",
  "It needs &bblaze cake&r every time and it is slower. It exists so your first steel is not held hostage by a multiblock. The blast furnace wins on every other measure."],
 ["create:blaze_cake"],["4 create:blaze_cake"],["coke"],opt=True)
Q("steelq","Steel","Bessemer sends his regards",
 ["Better than iron at everything, and the start of proper industry.",
  "From here on almost everything wants it, so put a belt on the furnace and leave it running."],
 ["32 #c:ingots/steel"],["32 mekanism:ingot_steel"],["blast","crucible"],shape="hexagon",size=1.5,anydep=True)
Q("hmc","Heavy Machinery Casing","It has gravitas",
 ["Hardened planks (creosote on wood, so save that creosote), steel, then a steel sheet on top."],
 ["2 tfmg:heavy_machinery_casing"],["2 tfmg:heavy_machinery_casing"],["steelq"])
Q("steelmech","Steel Mechanism","Precision Mechanism's older brother",
 ["An assembly line with nickel, lead, screws and cogs. It got a gym membership and will tell you about it.",
  "Nickel and lead both have veins. Go visit one."],
 ["2 tfmg:steel_mechanism"],["2 tfmg:steel_mechanism"],["steelq"],shape="hexagon")
Q("boilerturbine","Steam, But Angry","A turbine before the reactor",
 ["Split the Atom's &breinforced tank&r over blaze burners makes pressurised steam, and a low-pressure &bturbine&r turns that into serious power.",
  "This is a practice run for chapter 7. The turbine and pipes are the same, but nothing here is radioactive. Above 15 MPa the tank bursts, so watch the goggles."],
 ["sta:reinforced_tank","sta:turbine_lp_stage"],["8 sta:reinforced_fluid_pipe"],["steelq"],opt=True)
Q("concrete","Pour Decisions","Factories deserve floors",
 ["Cement, sand, gravel, water. TFMG makes liquid concrete you can pour. You can also just use the blocks like a normal person.",
  "See the Architecture book for the other 1,000 ways to stop your factory looking like a shoebox."],
 ["64 #c:concretes"],["32 minecraft:white_concrete"],["steelq"],opt=True)
Q("core4","The Pressure Core","Chapter 4 complete",
 ["Heavy machinery casing, Deep Core, steel mechanism, steel sheet, bonk. Two per run.",
  "The next chapter starts with looking for oil, so pack for a walk."],
 ["bottledsun:pressure_core"],["4 bottledsun:pressure_core","xp 500"],["hmc","steelmech"],shape="gear",size=2.0)
