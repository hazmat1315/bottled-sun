# 2.5.0

You can carry on with the world you've got. Back it up first, same as always.

## Submarines you build yourself
- Create: Deep Seas is in, by Maxenonyme and team. Build a hull out of blocks, pump it full of air, and dive in it. It has rooms, ballast tanks, propellers, sonar, and an Onboard Computer that holds the depth you pick.
- What you build it from decides how deep it goes. Copper holds to 80 m, Hull Plating and Hull Glass to 180 m, and the new Pressure Alloy Plating and Pressure Alloy Glass to 400 m. The weakest block on the outside is the one that counts.
- Too deep, and it creaks, cracks and floods. Below 240 m, a wall that bursts takes the whole submarine with it.
- The main parts need a Pressure Core, so they open with the Deep.
- There's a new submarine blueprint, `starter_sub`, with everything in it. If you printed the old one, print it again.
- 4 new quests in The Deep, and 4 rewritten ones.
- Boats came with it: sails, rudders, anchors and a coal engine.
- Coloured light and sun rays under water. It's set for a laptop. To turn it off, go to Video Settings, find the Vortex Engine and switch it off, then restart. Or set `enabled = false` in `config/create_submarine-vortex.toml`.

## Changed
- **Submarines you built before this need an Oxygen Diffuser.** A sealed hull isn't enough any more. In the Deep you get a warning and 90 seconds the first time. A Habitat Core on board still keeps the pressure off, but you'll get wet.
- The little copper submarine is still there. You can't make the steel and alloy ones any more, because you build those yourself now. Any you already have still work.
- If you leave a dry hull deeper than your suit can take, you get 20 seconds to sort it out.
- Fixed things you build floating far too well in the Deep. Gravity on ships was set low there but the water still pushed at full strength, so submarines couldn't dive. Other things you've built down there will be heavier than before.
- Submarine propellers push a lot harder than the mod's default, and ballast tanks fill faster. The starter submarine goes under in well under a minute and does about 2 blocks a second.

# 2.4.1

You can carry on with the world you've got. Back it up first, same as always.

## Cars that drive themselves
- Create: Vehicle Path is in. Draw a road, put stations along it, sit a mob behind the steering wheel and hand it a schedule. The car does the rest.
- Cargo Hatches load and unload the car at a station, items and fluids both.
- 4 new quests in Airships and Cars, straight after your first car. The Path Planner and the stations need an Andesite Core, and the hatches need brass.
- To go easy on laptops, no more than 6 cars per world are kept loaded while you're away. Up to 24 more that are far off are only tracked along the path, with no physics.
- With the planner in your hand, V switches between curved and straight. The mod uses M, which is the map here.

# 2.4.0

**Back up your world first.** You can carry on with it, but this version adds a physics engine, and worlds don't like going back. Platinum ore only turns up in land you haven't explored yet.

## Build your own ships
- Create Aeronautics is in. Glue blocks together, put a Physics Assembler on them, and they fly, drive, float or fall over.
- Six blueprints in the Schematic Table: a balloon, an airship, a car, a submarine, a cargo plane and a jump jet that takes off straight up.
- A new quest book, Airships and Cars, with 32 quests. The main chapters point at it when something in it is useful.
- Parts unlock with the chapters: balloons and wheels in 1, engines and planes in 2, a drill you can drive in 3, helicopters and coal rockets in 4, real jet engines in 5, ion thrusters in 6, floating stone in 8.
- Jets burn the diesel, petrol and kerosene from your refinery. Ion thrusters run on electricity and work in space.
- Every world flies differently. The Moon has no air, the Crater has little gravity, and the Deep is thick.
- A submarine you build yourself is dry inside if it's sealed. With a Habitat Core on board it holds the pressure in the Deep too.

## New Create add-ons
- **Lasers** (Create Optical). Etch circuit boards without acid, and get more chips out of a wafer.
- **Fluids in jars** (Create Factory Logistics). Send liquids around with your parcels.
- **Smarter gauges** (Create: Extra Gauges). Make parts only when something needs them, and bin the extra.
- **Repeating blueprints** (Create: Pattern Schematics), for walls, bridges and long lines.
- **Cockpits and gyroscopes** (Create: Aeroworks), and ropes you can climb.

## Changed
- The smog line only shows when there's smog. `/smog hide` gets rid of it, `/smog show` keeps it on.
- Platinum is a new ore. You need it for ion thrusters that swivel, and for power cables.

## Fixed
- A crash in Create itself, when something sat dead centre in a moving machine. A rope pulley with a drill quarry could do it, and the world would crash again every time you loaded it.
- A crash when a cannon shell blew up a flying ship.

# 2.3.0

**Start a new world to get the new land.** An old world still loads, but anything you explore from now on won't line up with what's already there.

## The Overworld
- Terralith joins Biomes O' Plenty: basalt cliffs, yellow hot springs, highland lakes, blossom valleys and lots more.
- Biomes are bigger, so you get proper forests instead of patches.
- New worlds start you somewhere with trees when there's a good spot near water.
- Better graphics out of the box: see-through leaves, clouds, all particles and softer grass colours. If you've played before, your own settings are kept, so change these in Video Settings.

## The quest book
- Every chapter fits on one screen. No more scrolling along a line.

# 2.2.0

You can carry on with the world you've got.

## The quest book, step by step
- The main chapters are broken into small steps: gather this, place that, look at it, turn it on. There are over 170 new quests, and each gives you something for the next one.
- Chapters 1 to 9 got the most. The blast furnace, the oil tower, plastic, the reactor and the fusion reactor now walk you through each part.
- Every big order has a step for its halfway mark, with Works Tokens in it.
- If you've already got past a step, it ticks itself off and you still get its rewards.
- Quests that showed a picture of wheat have proper icons.
- Lots of corrections. A terminal drive needs two engineering processors, the smallest reactor vessel is exactly 90 blocks, and the cold loop needs two pumps.

## Changed
- The Diesel Generators pumpjack bearing recipe makes two, because a pumpjack needs two.
- The pumpjack quest gives 72 steel tanks, enough for the whole oil tower.

## Fixed
- A crash on Macs a few minutes into a game. It came from spark, the performance tool, watching the game in the background. That's switched off now. You can still run spark yourself.

# 2.1.0

**Start a new world to see the new landscape.** Old worlds still load, but new land won't line up with the old.

## The Overworld
- Bigger mountains, valleys and underground rivers, from the Tectonic mod.
- Biomes O' Plenty shows up much more, and the rare biomes are less rare. Five of its bare, brown ones are switched off.
- A new world now starts you on level ground near water, instead of wherever the game felt like.

## Places
- Our buildings pick level ground and stand on it. No more bases hanging off a cliff in the Deep.
- The Deep's slopes have lights and plants on them. Whale skeletons have all of their ribs. Every wreck and glass storm has something to find.

## The quest book
- All 405 quests rewritten in plain words. They're shorter, they say what to do first, and they explain things as they come up.
- Side books and late chapters appear when you get to them, so a new game starts with a short list.
- The gold line on screen shows your actual next quest.

## Fixed
- Netherite gear and the MekaSuit could not be made. They can now.
- Turning the difficulty down could leave a dead sun stuck for good.
- Pipes and cables could stay cut off from the Collider after loading a world, and big rings could stop by themselves when you walked away.
- Part of the Collider's ring could be invisible at certain heights.
- Visiting other worlds slowly filled up memory if you had a Collider.
- Running through the Star Gate sometimes did nothing.
- The first drills need a bit less power, so one steam engine runs a drill and a chunk loader. The first chunk loader is a reward.
- Mars drones bring volcanic ash.

# 2.0.0

**Start a new world.** The oceans and several dimensions generate differently now.

## After fusion
- Chapters 10 to 13: antimatter, the Crater, a Dyson swarm around the real sun, and the Long Dark with its eight dead suns.
- A particle collider: a real ring of white tube, three blocks thick and 18 to 95 blocks across. You pick the size on the desk and it shows you where the parts go.

## New places
- The Underworks, below your factory from chapter 3.
- The Deep, with pressure, submarines and domes, from chapter 4.
- The Crater, where Revision Eight went wrong.
- Space now has thirteen places to find, a jobs board, rescue calls, meteor showers, solar flares, a Shuttle and a Hauler.

## New factory work
- Long processing lines for nodules, slag, crater glass and chips. Every one has a slow plain way and a better clever way, and Easy has short cuts.
- The Small, where you lay out chips by hand.
- Living computers, which you breed.
- Two more factory orders, for ten in all.

## Fighting, or not
- Combat has its own switch on the title screen. With it off there are no monsters, raids or camps, and everything monsters dropped has a recipe.
- Raider camps, launch sites and missiles that are worth firing.
- Raids keep growing after fusion, but there are always at least ten minutes between them.
- Raid creepers no longer break machines or chests on Easy and Medium.

## Other
- A Replay button in the pause menu shows your factory being built from bare grass. It records by itself and can save a GIF.
- 95 Ponder guides: every machine we added, plus Mekanism, Applied Energistics, ComputerCraft and Ballistix turrets.
- 405 quests, more building blocks, and clearer links between the chapters.
- Fixed: on Easy, plastic could be made two chapters early.
