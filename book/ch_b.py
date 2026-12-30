from dsl import *
# ============================================================ CHAPTER 5
C("oil","5. Oil and Silicon","There will be spreadsheets","tfmg:circuit_board","main",tier=5)
Q("scan","Finding Oil","I drink your milkshake",
 ["Two ways to find crude: &bTFMG&r deposits, or the &bDiesel Generators&r oil scanner. Both count, and both sorts of crude end up in the same tanks.",
  "Deserts and oceans tend to be generous. If a scan says 'low', keep walking. If it says 'high', build an empire and alienate your family."],
 ["createdieselgenerators:oil_scanner"],["8 create:fluid_tank"],["core4"],shape="hexagon",size=1.5)
Q("pumpjack","Pumpjack","The nodding donkey",
 ["It bobs. It pumps. It bobs again. There is no more hypnotic machine on Earth, and now it is next to your bedroom.",
  "TFMG's pumpjack and Diesel Generators' pumpjack are both fine. Either finishes this quest."],
 ["1 tfmg:pumpjack_base|createdieselgenerators:pumpjack_bearing"],["16 create:fluid_pipe","2 create:mechanical_pump"],["scan"],shape="hexagon")
Q("distill","Distillation","It is just a very tall kettle",
 ["Crude goes in the bottom, and different things float to different heights. Heavy oil low, diesel middle, petrol and LPG up top.",
  "The diesel powers engines. The gases become plastic. The heavy stuff becomes rubber. The smell becomes permanent."],
 ["1 tfmg:steel_distillation_controller|createdieselgenerators:distillation_controller"],["4 tfmg:steel_fluid_tank"],["pumpjack"],shape="hexagon",size=1.5)
Q("bigdiesel","Huge Diesel Engine","It said 'huge' and it meant it",
 ["With real fuel on tap you can run the big engines. TFMG also has its own: gasoline, LPG, turbine and a properly enormous simple engine.",
  "You now have at least six ways to make power. The Power Routes book ranks them. Arguing about the ranking is a cherished tradition."],
 ["createdieselgenerators:huge_diesel_engine"],["createdieselgenerators:engine_turbocharger"],["distill"],opt=True)
Q("plastic","Plastic","I just want to say one word to you",
 ["Crack your oil products in a &bchemical vat&r to get ethylene or propylene, then molten plastic, then pour it in a casting basin.",
  "There is a great future in plastics. Think about it. Will you think about it?"],
 ["16 tfmg:plastic_sheet"],["16 tfmg:plastic_sheet"],["distill"],shape="hexagon")
Q("silicon","Silicon","Sand with ambition",
 ["Quartz in the blast furnace makes liquid silicon. AE2's certus route makes the other kind of silicon. They are not the same item, and yes, we also think that is annoying."],
 ["8 tfmg:silicon_ingot"],["8 tfmg:silicon_ingot"],["distill"])
Q("circuit","Circuit Boards","Your first GregTech moment",
 ["Transistors, capacitors, resistors, an etched board and a sulfuric acid bath. This is the longest line in the first half of the pack.",
  "Build it once, properly, with filters, and it runs forever. Build it badly and it will still run forever, but you will hear it at night.",
  "Any veterans in the room experiencing flashbacks may proceed to the next quest."],
 ["2 tfmg:circuit_board"],["2 tfmg:circuit_board"],["plastic","silicon"],opt=True,shape="hexagon")
Q("processors","The Other Way: Processors","Route B",
 ["Hate acid? Use one each of AE2's &blogic, calculation and engineering processors&r on the Core instead of a circuit board.",
  "It is simpler, but you get &bone Core per run instead of two&r. Convenience has a price, and the price is half."],
 ["4 ae2:logic_processor","4 ae2:calculation_processor","4 ae2:engineering_processor"],["2 ae2:engineering_processor"],["plastic"],opt=True)
Q("core5","The Logic Core","Chapter 5 complete",
 ["Pressure Core, plastic, then &beither&r a circuit board and a precision mechanism &bor&r three processors. Bonk.",
  "It can do maths now. It mostly uses this to count the days."],
 ["bottledsun:logic_core"],["4 bottledsun:logic_core","xp 600"],["plastic"],shape="gear",size=2.0)
Q("autocraft","Autocrafting","You are now management",
 ["&bCrafting unit&r plus crafting storage makes a CPU. &bPattern providers&r hold recipes. &bMolecular assemblers&r do the work. Encode a pattern, press a button, go make tea.",
  "Pattern providers can push into Create machines too. That is when it stops being a storage mod and starts being a lifestyle."],
 ["ae2:pattern_encoding_terminal","ae2:molecular_assembler","ae2:1k_crafting_storage"],["4 ae2:pattern_provider","16 ae2:blank_pattern"],["core5"],shape="hexagon",size=1.5,tier=6)
Q("wireless","Your Factory In Your Pocket","Bathroom mode",
 ["A wireless crafting terminal means you can check stock levels from anywhere. We both know where."],
 ["ae2:wireless_crafting_terminal"],["ae2:wireless_access_point"],["autocraft"],opt=True)

# ============================================================ CHAPTER 6
C("yellow","6. Yellowcake","It is not a cake. Stop asking.","sta:yellowcake","main",tier=6)
Q("geiger","Tick Tick Tick","The friendly sound of doom",
 ["Before anything else: a &bGeiger counter&r and a &bdosimeter&r. One says how bad it is here. The other says how bad it has already been.",
  "Slow ticking is fine. If it sounds like a dial-up modem, leave.",
  "&cThree rules:&r distance, shielding, and do not keep fuel in your bedroom."],
 ["sta:geiger_counter","sta:dosimeter"],["sta:decontamination_soap","8 sta:potassium_iodide"],["core5"],shape="hexagon",size=1.5)
Q("hazmat","Dressed for Success","Freeman's Mind not included",
 ["Hazmat gear catches fallout dust and filters your air. It does &cnothing&r against radiation shining straight at you from fuel or waste. For that you want iron, concrete and a sense of shame.",
  "The hood, suit, trousers and boots are mostly leather and dried kelp. This was the lowest bidder."],
 ["sta:hazmat_hood","sta:hazmat_suit","sta:hazmat_trousers","sta:hazmat_boots"],["4 sta:prussian_blue"],["geiger"])
Q("uranium","Uranium","Heavy metal, the original",
 ["Uranium, fluorite and zirconium each have ordinary ore underground and an &bendless vein&r. The veins need a &bdiamond drill&r.",
  "Pro tip: do not store it next to where you sleep. Marie Curie's notebooks are still kept in lead boxes, and she did not even have a mod for this."],
 ["16 sta:raw_uranium","16 sta:raw_fluorite","16 sta:raw_zirconium"],["createoreexcavation:diamond_drill"],["geiger"],shape="hexagon")
Q("cake","Yellowcake","Do not eat the yellowcake",
 ["Crush the ore, mix it with water into &buranium solution&r, then cook that in a heated mixer until it becomes a bright, cheerful, extremely not edible powder.",
  "There is an advancement for not eating it. There are consequences for eating it. Fun fact: it also superheats a blaze burner."],
 ["8 sta:yellowcake"],["8 sta:yellowcake"],["uranium"],shape="hexagon")
Q("fluoride","Fluoride","Great for teeth",
 ["Crush fluorite, wash it with a fan. The centrifuge needs one fluoride for every yellowcake."],
 ["8 sta:fluoride"],["8 sta:fluoride"],["uranium"])
Q("centrifuge","The Centrifuge","Is it still spinning?",
 ["Open the lid, put in yellowcake and fluoride, close the lid. It needs at least &b32 RPM&r and is happiest at &b256&r.",
  "Out comes &buranium hexafluoride&r and a pile of &bnuclear waste&r. If either slot is full it stops, so keep both emptied.",
  "Do not plug a USB stick you found in the car park into it. (Look it up. It is a great story.)"],
 ["sta:basic_centrifuge","sta:uranium_hexafluoride"],["2 sta:steel_casing"],["cake","fluoride"],shape="hexagon",size=1.5)
Q("cascade","The Cascade","Good. Now do it three more times.",
 ["One run gives 1.08% U-235. Reactor fuel wants about &b3%&r. Feed the product of one centrifuge into the next: each pass takes two and returns one, richer.",
  "Three passes after the first run gives &b3.54%&r, which costs eight yellowcake. Lovely fuel. Only identical grades stack, so keep each stage in its own lane.",
  "You &ocan&r keep going to 90%. It costs 131,072 yellowcake each. At that point somebody from the IAEA would like a word."],
 ["3 sta:basic_centrifuge"],["8 sta:uranium_hexafluoride"],["centrifuge"])
Q("waste","Waste Not","There is no 'away'",
 ["Nuclear waste goes in a &bwaste drum&r. One drum holds 2,048. Bury it behind concrete, away from anything you love.",
  "Do not throw it away! Chapter 8 turns this exact rubbish into the most expensive stuff in the pack. Your future self is going to feel like a genius."],
 ["sta:nuclear_waste_drum"],["sta:nuclear_waste_drum"],["centrifuge"],shape="hexagon")
Q("pellet","Fuel Pellets","Spicy Tic Tacs",
 ["Crush the hexafluoride into oxide powder, then press it. One pellet is about the size of a fingertip and holds roughly as much energy as a tonne of coal.",
  "That is a real number, by the way. The universe is showing off."],
 ["8 sta:fuel_pellet"],["4 sta:zirconium_ingot"],["cascade"])
Q("rod","Fuel Rod","One rod to power them all",
 ["Pellets down the middle, zirconium either side. Fresh rods are only mildly radioactive, so you can carry them. Used rods are a very different conversation.",
  "Zirconium is used because it barely notices neutrons. It is the most unbothered metal."],
 ["4 sta:fuel_rod"],["2 sta:fuel_rod"],["pellet"],shape="hexagon",size=1.5)
Q("core6","The Fissile Core","Chapter 6 complete",
 ["Fuel rod, Logic Core, zirconium, steel casing, bonk. &bThree&r per run, because you are about to need a lot of vat.",
  "You have placed uranium in a hydraulic press for science. The internet would be proud."],
 ["bottledsun:fissile_core"],["6 bottledsun:fissile_core","xp 800"],["rod","waste"],shape="gear",size=2.0)

# ============================================================ CHAPTER 7
C("atom","7. Split the Atom","Not great, not terrible","sta:control_rod","main",tier=7)
Q("plan","Read This One Properly","No jokes in this one. Well, one.",
 ["A pressurised water reactor has &bthree separate water loops&r. Never connect them.",
  "&61. Primary:&r reactor to steam generator and back, through &bheat pipes&r, under pressure. &62. Feedwater:&r steam generator to turbine to condenser and back. &63. Cooling:&r condenser to cooling tower and back.",
  "Every liquid only moves if a &bpump&r pushes it. Steam moves by itself.",
  "&cBuild it at least 50 blocks from your base.&r An open core is deadly out to 48. Take a backup of your world before first start. The joke is that you will not."],
 [("check","I have backed up my world")],["sta:music_disc_geiger"],["core6"],shape="hexagon",size=1.5)
Q("vat","The Vessel","A bucket with a PhD",
 ["Steel vats make a floor, walls and lid: a square with its corners cut off, around a diamond-shaped inside of &bradius 1 to 5&r. Walls stand 4 to 32 tall. One Core makes &b16&r vats here, so it is not a slog.",
  "Place a vat on top of a wall to lay a whole ring at once. When it is complete, red and blue nozzles appear on each flat side.",
  "Swap in &breactor glass&r anywhere to watch. You will want to watch."],
 ["64 sta:steel_vat"],["16 sta:steel_vat","8 sta:reactor_glass_casing"],["plan"],shape="hexagon")
Q("rods","Control Rods First","ALWAYS control rods first",
 ["&cBefore the fuel gets wet, at least one control rod must touch it.&r Otherwise it runs away and explodes about 45 seconds later.",
  "Two rods beside a fuel rod shut it off completely. One halves it. Hang a column through a &bcontrol rod guide&r in the lid from a rope pulley to move them while running.",
  "In 1942 the emergency plan for the first ever reactor included a man with an axe standing next to the control rod rope. You have redstone. Use the redstone."],
 ["4 sta:control_rod","sta:control_rod_guide"],["create:rope_pulley","create:gearshift"],["vat"],shape="hexagon")
Q("press7","Pressure","Pushing down on water",
 ["The &bpressuriser&r stands on the hot leg and stops the water boiling. &bKeep it above about 155 RPM.&r That gets you past 15 MPa of comfort: at 15 MPa the core throttles itself before it can ever boil dry.",
  "256 RPM is 20 MPa, and tanks burst at 15. So: over 155, not 256. Around 190 is lovely.",
  "Run it off a power source that is &nnot&r the reactor. Think about why for a second. There it is."],
 ["sta:pressuriser"],["create:rotation_speed_controller"],["vat"])
Q("primary","The Primary Loop","Round and round",
 ["Heat pipes from a &cred&r outlet to a &breinforced tank&r (this is your steam generator), and heat pipes back to a &9blue&r inlet. One pump, pointing along the loop.",
  "Keep the hot and cold legs from touching anywhere except the tank. If they touch, they short-circuit and carry no heat at all, and you will spend an hour blaming the pump."],
 ["16 sta:reactor_heat_pipe","4 sta:reinforced_tank"],["16 sta:reactor_heat_pipe"],["press7"],shape="hexagon")
Q("turbine","The Turbine","It goes whoosh, professionally",
 ["Guide vanes, then a stage. Vanes, then a stage. High pressure ones first, then low pressure. Then right-click the line with &bsteel casing&r to wrap it, one per block.",
  "Steam goes in the top. Exhaust comes out underneath into a &bcondenser&r. Five condenser blocks per stage is plenty."],
 ["2 sta:turbine_hp_stage","2 sta:turbine_lp_stage","8 sta:condenser"],["4 sta:turbine_hp_vanes","4 sta:turbine_lp_vanes"],["plan"],shape="hexagon")
Q("tower","Cooling Tower","The Simpsons intro",
 ["Basins on the floor, sprays above, one over each. Build a tall shell around it with an open top. That is not smoke, it is a cloud. Please tell your relatives.",
  "Or just pump cold water from a lake and pretend you planned a scenic location."],
 ["16 sta:cooling_tower_basin","16 sta:cooling_tower_spray"],["64 minecraft:light_gray_concrete"],["turbine"],opt=True)
Q("generator","Generators and Cables","Turning turning into electricity",
 ["The generator turns rotation into &bFE&r, 0.125 per SU per tick, and bigger blocks waste less. &bAccumulators&r hold 2 million FE per block.",
  "Live cables hurt. Insulate them with kelp. This is not a joke, that is really the recipe."],
 ["sta:electric_generator","sta:accumulator"],["8 sta:insulated_cable","4 sta:cable_connector"],["turbine"],shape="hexagon")
Q("control","Mission Control","It is all lies until it has a gauge",
 ["&bSystem links&r, &breadout screens&r, &bannunciator panels&r. You do not strictly need a control room. You &nneed&r a control room.",
  "Point a comparator at things that matter and wire them to the control rod gearshift. That is a SCRAM, and one day it will save your sheep."],
 ["sta:system_link","sta:readout_screen"],["2 sta:annunciator_panel","sta:civil_defense_siren"],["generator"],opt=True)
Q("critical","Going Critical","'Critical' is the good one",
 ["Final checks. Control rod touching fuel? Lid closed? Pressuriser spinning on its own power? Three loops, three sets of pumps, none touching? Somewhere to run?",
  "Now pump water in through a blue inlet and stand nearby. When it lights up &bblue&r, that is Cherenkov light: particles outrunning light in water. It is the prettiest warning sign in physics.",
  "3.6 roentgen. Not great, not terrible."],
 [("adv","sta:reactor/doctor_manhattan","Be nearby when a reactor first lights up")],["4 bottledsun:cherenkov_crystal","xp 1000"],["rods","primary","generator"],shape="gear",size=2.0,icon="sta:fuel_rod")
Q("respare","Lost Your Crystal?","It happens to the best of us",
 ["Dropped it in lava? Fed it to a cactus? Click here as often as you need. No judgement. A bit of judgement."],
 [("check","I am careless")],["bottledsun:cherenkov_crystal"],["critical"],opt=True,repeat=True,icon="bottledsun:cherenkov_crystal")
Q("spent","Spent Fuel","Do not lick",
 ["Rods last about 30 in-game days and come out much, much angrier than they went in. Move them with contraptions or arms, store them deep under water, and give them half an hour to calm down.",
  "Minutes next to a hot one can kill you. It will not even be dramatic. You will just feel a bit off."],
 ["sta:fuel_grapple"],["sta:nuclear_waste_drum"],["critical"],opt=True)
Q("core7","The Critical Core","Chapter 7 complete",
 ["Fissile Core, a Cherenkov Crystal (the deployer &bdoes not&r use it up), an accumulator, a generator, bonk. Two per run.",
  "You have split the atom. There is only one thing left to do with atoms, and it is the exact opposite."],
 ["bottledsun:critical_core"],["4 bottledsun:critical_core","xp 1000"],["critical"],shape="gear",size=2.0)

# ============================================================ CHAPTER 8
C("physics","8. New Physics","Now it is a different mod","mekanism:metallurgic_infuser","main",tier=8)
Q("infuser","Metallurgic Infuser","Everything starts here",
 ["Welcome to &bMekanism&r. It is loud, it is powerful, and it has been waiting behind a locked door for seven chapters.",
  "The infuser puts redstone, carbon or diamond &ointo&r metals. Feed it FE. You have some of that now."],
 ["mekanism:metallurgic_infuser"],["32 mekanism:ingot_osmium"],["core7"],shape="hexagon",size=1.5)
Q("circuits","Circuits and Alloys","Basic, Advanced, Elite, Ultimate, Show-off",
 ["Osmium plus redstone makes a basic circuit. Copper plus redstone makes infused alloy. Then diamond, then refined obsidian, and you are at the top.",
  "You already have autocrafting. This is the exact moment it pays for itself."],
 ["4 mekanism:basic_control_circuit","8 mekanism:alloy_infused"],["8 mekanism:basic_control_circuit"],["infuser"],shape="hexagon")
Q("mekcasing","Steel Casing","Three mods, three steel casings",
 ["Yes, there are now three things called Steel Casing. This is the grey one with the attitude. One Core makes four."],
 ["4 mekanism:steel_casing"],["4 mekanism:steel_casing"],["infuser"],shape="hexagon")
Q("ultimate","Ultimate Circuit","The shiny purple one",
 ["Reinforced alloy with diamond, atomic alloy with refined obsidian. Refined obsidian wants an &bosmium compressor&r.",
  "It takes a while the first time. The second time takes one click. This is called progress."],
 ["2 mekanism:ultimate_control_circuit","4 mekanism:alloy_atomic"],["2 mekanism:ultimate_control_circuit"],["circuits","mekcasing"],shape="hexagon")
Q("x5","Five Times The Ore","Drake meme, but it is ore doubling",
 ["Mekanism's top chain turns one raw ore into &bfive ingots&r. It takes about nine machines and several acids.",
  "Do you need it? No. You have endless veins. Will you build it? You were always going to build it."],
 ["mekanism:chemical_dissolution_chamber"],["mekanism:chemical_washer"],["ultimate"],opt=True)
Q("hdpe","Plastic, Again","But fancier",
 ["The &bpressurised reaction chamber&r turns biofuel and water into substrate, then ethene, then &bHDPE&r. Now you have two plastics and can start a collection.",
  "You need sheets of it for the solar neutron activator."],
 ["mekanism:pressurized_reaction_chamber","4 mekanism:hdpe_sheet"],["4 mekanism:hdpe_sheet"],["mekcasing","circuits"],shape="hexagon")
Q("sna","Solar Neutron Activator","A magnifying glass for the sun",
 ["Put it outside under open sky. It does two jobs you care about: &bwaste into polonium&r and &blithium into tritium&r. You will want several.",
  "It does not work at night. Neither do we."],
 ["2 mekanism:solar_neutron_activator"],["mekanism:solar_neutron_activator"],["hdpe"],shape="hexagon")
Q("polonium","Polonium","Remember that waste?",
 ["Told you to keep it. Drop &bSplit the Atom nuclear waste&r in a &bchemical oxidizer&r, pipe it to the activator, and combine the polonium with fluorite and water in the reaction chamber.",
  "Mekanism also has its own fission reactor if you want a second one. Same result, more ways to lose your house.",
  "You need about &b40 pellets&r for the finale."],
 ["40 mekanism:pellet_polonium"],["8 mekanism:pellet_polonium"],["sna"],shape="hexagon",size=1.5)
Q("laser","Lasers","Pew",
 ["The &blaser amplifier&r stores laser energy and lets it all go at once. You need about &b1 GJ&r in one shot to start a star, so charge it well.",
  "Do not look into the laser with your remaining eye."],
 ["2 mekanism:laser","mekanism:laser_amplifier"],["2 mekanism:laser"],["ultimate"],shape="hexagon")
Q("wind","Wind and Sun","The polite option",
 ["Wind turbines and solar panels. Quiet, clean and utterly outclassed by everything around them. Put them on a hill. They look lovely."],
 ["mekanismgenerators:wind_generator"],["mekanism:basic_energy_cube"],["circuits"],opt=True)
Q("suit","MekaSuit","I am inevitable",
 ["Flight, radiation shielding, auto-feeding and a general sense of having won. It costs a fortune and you will wear it to go and get milk."],
 ["mekanism:mekasuit_bodyarmor"],["mekanism:pellet_polonium"],["polonium"],opt=True)
Q("core8","The Plasma Core","Chapter 8 complete",
 ["Critical Core, ultimate circuit, atomic alloy, polonium pellet, laser amplifier, bonk. One per run, and you only need &bone&r.",
  "It is slightly warm on one side. We are not sure which side. It changes."],
 ["bottledsun:plasma_core"],["mekanism:ultimate_energy_cube","xp 1500"],["ultimate","polonium","laser"],shape="gear",size=2.0)

# ============================================================ CHAPTER 9
C("sun","9. A Small Sun","Thirty years away, every year since 1955","mekanismgenerators:fusion_reactor_controller","main",tier=9)
Q("deut","Deuterium","Water, but heavier",
 ["An &belectric pump&r with a &bfilter upgrade&r pulls heavy water out of ordinary water. An electrolytic separator splits it into &bdeuterium&r.",
  "About one in every 6,400 hydrogen atoms in the sea is already deuterium. You are just picking out the good ones."],
 ["mekanism:electric_pump","mekanism:upgrade_filter","mekanism:electrolytic_separator"],["mekanism:upgrade_speed"],["core8"],shape="hexagon",size=1.5)
Q("trit","Tritium","Glow-in-the-dark hydrogen",
 ["&bLithium&r into the solar neutron activator. Get lithium by drilling it and oxidising the ingot, or by evaporating brine in a thermal evaporation plant.",
  "Two routes, same gas. The brine one looks cooler. The drill one lets you go to bed."],
 ["mekanism:chemical_oxidizer"],["32 tfmg:lithium_ingot"],["deut"],shape="hexagon")
Q("dt","D-T Fuel","Shaken and very much stirred",
 ["Equal parts deuterium and tritium in a &bchemical infuser&r makes D-T fuel. Then fill a &bhohlraum&r, a tiny gold can that is about to have the worst day of any object ever made.",
  "'Hohlraum' is German for 'hollow space'. It is also just really fun to say."],
 ["mekanism:chemical_infuser","mekanismgenerators:hohlraum"],["mekanismgenerators:hohlraum"],["trit"],shape="hexagon")
Q("frames","The Cage","36 frames, no scaffolding, good luck",
 ["The reactor is a &b5x5x5&r box where &bevery face is a diamond&r: rows of 1, 3, 5, 3 and 1. Frames go around the edge of the diamond. The five spots in the middle can be glass, ports or adapters.",
  "That comes to 36 frames and 30 middle blocks. &bThe controller replaces the middle block of the top face.&r Everything inside must be empty.",
  "It will not look like a cube. It looks like a cube that has been to a spa."],
 ["36 mekanismgenerators:fusion_reactor_frame","16 mekanismgenerators:reactor_glass"],["8 mekanismgenerators:reactor_glass"],["deut"],shape="hexagon",size=1.5)
Q("ports","Ports and Controller","Plugs and a big red button",
 ["&bFusion ports&r take fuel in and give power out. Two or three is plenty. Set one to output with a configurator.",
  "One side needs a &blaser focus matrix&r for the starting shot. Aim the amplifier straight at it. Straight. At it."],
 ["mekanismgenerators:fusion_reactor_controller","2 mekanismgenerators:fusion_reactor_port","mekanismgenerators:laser_focus_matrix"],["mekanism:configurator"],["frames"],shape="hexagon")
Q("ignite","Ignition","Let there be light. Specifically, there.",
 ["Fuel hooked up. Loaded hohlraum in the controller. Laser amplifier charged to at least 1 GJ and pointed at the focus matrix. Injection rate on 2 to begin with.",
  "Now fire. It needs to reach &b100 million degrees&r, which is about six times hotter than the middle of the actual Sun. The Sun cheats by being enormous.",
  "Everyone said fusion was thirty years away. You did it in one modpack.",
  "Take the screen from this quest. &bPlace it against a fusion port set to output.&r You will see why."],
 [("check","It is lit. Literally.")],["ftbquests:screen_1!sun_fe","ftbquests:task_screen_configurator","64 minecraft:firework_rocket"],["ports","dt"],shape="gear",size=2.0,icon="mekanism:laser_amplifier")
Q("bottle","Bottle It","25,000,000,000 FE",
 ["This is the whole job. Fill the jar.",
  "Push &625 billion FE&r into the task screen. It drinks as fast as you can pour. If the screen forgot what it is for, right-click it with the configurator and pick this quest.",
  "A single water wheel would need about a year and a half with no toilet breaks. A decent fission plant could do it in an evening. A small sun does it in roughly the time it takes to make a cup of tea.",
  "Put the kettle on."],
 [("fe",25000000000,"sun_fe")],["bottledsun:bottled_sun","xp 5000"],["ignite"],shape="gear",size=3.0,icon="bottledsun:bottled_sun")
Q("epilogue","The Lights Come On","Halden Works, reopened",
 ["Every window in the valley lights up at once. Somewhere, a man who signed off on revision 8 feels a sudden chill.",
  "You started with a bucket, a log and a rock. You now have a star in a jar on your shelf, next to the good mug.",
  "Thank you for playing &6Bottled Sun&r. The factory is yours. It does not have to grow any more.",
  "(It will, though. You already have an idea. We can tell.)"],
 [("check","The end (it is never the end)")],["64 minecraft:cake","64 minecraft:firework_rocket"],["bottle"],shape="hexagon",size=2.0,icon="minecraft:cake")
