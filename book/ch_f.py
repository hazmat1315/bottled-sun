"""round 2 fixes: seven playtesters"""
import dsl,ch_d,ch_e
from ch_d import E,BY,add
from dsl import Q
BY.update({q['key']:q for c in dsl.CH for q in c['q']})
def D(k,i,t): BY[k]["desc"][i-1]=t
def rep(k,a,b):
    n=0
    for i,p in enumerate(BY[k]["desc"]):
        if a in p: BY[k]["desc"][i]=p.replace(a,b); n+=1
    assert n,(k,a)
def rw(k,*new): BY[k]["rewards"]=BY[k]["rewards"]+list(new)
# ---- comedy editor
E("presses",desc=[BY["presses"]["desc"][0],"For silicon, &bmill&r certus into dust, then smelt the dust. The finished presses go in the inscriber to stamp processors. Or skip it: &bmix&r gold, certus or diamond with silicon and redstone in a heated basin."])
E("r_core2",desc=["AE2 processors, mixed in a heated basin. A third of the Cores, a tenth of the plumbing. Not on Impossible."])
E("r_core1",sub="Three per run",desc=["Acid, transistors, tears. Three times the output for all your suffering. Double that again on Easy."])
D("n0",3,"Water, wind and solar are clean. So is a steam engine, but the blaze burners under it are not. Nor are coke ovens, blast furnaces and diesel. Every power choice is now also a defence choice. Sorry. (Not sorry.)")
D("epilogue",2,"You started with a loaf, a pickaxe and a blueprint with a crater in its past. You now have a star in a jar. It is a real block, so put it where everyone can see it. Next to the good mug.")
E("distill",tasks=["tfmg:naphtha_bucket"],desc=["Crude goes in, heat goes underneath, and six things come out, heaviest at the bottom: heavy oil, diesel, kerosene, naphtha, gasoline (petrol, to you and me) and LPG.","TFMG's tower is a tank &b2 wide and 12 tall&r (48 tanks, all in your last reward) with &bsix outputs&r stacked above the controller and an industrial pipe between each. The outputs take 24 more tanks. Set the ones you do not need to &bVoid When Full&r, because one blocked output stops the lot.","The Diesel Generators tower makes fuel only. &bPlastic needs naphtha&r, and naphtha needs TFMG's.","&aOn Easy&r a plain heated basin turns crude straight into naphtha and diesel instead."],rewards=["24 tfmg:steel_fluid_tank","8 create:fluid_pipe"])
E("pumpjack",rewards=["48 tfmg:steel_fluid_tank","16 create:fluid_pipe","2 create:mechanical_pump"])
add("pumpjack","It needs a well: run &bindustrial pipe&r straight down from the pumpjack to the bottom of the world, no gaps. One steel cuts into eight in a stonecutter, so about 16 steel does it.")
E("order1",tasks=["bottledsun:intake","bottledsun:seal_1"],rewards=["64 create:iron_sheet","4 create:andesite_funnel","xp 200"],desc=["The next Core needs a &6Works Seal&r, and seals only come from the &6Works Intake&r. The whole pack works like this.","Put down a &b3x3 of barrels&r with the Intake on top of the middle one. Belts cannot push into a barrel by themselves, so stick an &bandesite funnel&r on the barrel where the belt ends. Any of the nine will do. Every 10 seconds it eats 3 iron sheets, 2 copper sheets and 4 andesite alloy.","Two presses and a mixer at 32 RPM keep up nicely, on about three water wheels. Right-click the Intake to see what is left. Finished seals land in the &bmiddle barrel&r.","You could carry it all by hand. Once. That is the entire educational point.","&aPerk:&r "+ch_e.P[0]])
D("core1",3,"This opens up &bheat&r, and heat opens up brass. It also opens the gates: from now on, smog brings back the old &cnight shift&r, and they are not here to work. Read &6The Night Shift&r before you light many fires.")
E("rods",desc=["&cDo this before any water goes in.&r A control rod must touch the fuel, or it runs away and explodes about 45 seconds later.","Two rods beside a fuel rod shut it off. One halves it. &bFit at least one that never moves.&r Hang the others from a rope pulley, through a &bcontrol rod guide&r in the lid, and raise those for more power. &cNever raise them all.&r","In 1942 the first reactor's emergency plan included a man with an axe, standing by the rope. You have redstone. Use the redstone."])
E("ignite",desc=["Checklist: fuel piped in, loaded hohlraum in the controller, amplifier charged to 1 GJ and aimed at the focus matrix, injection rate on 2, &cguns loaded&r.","Fire. It needs &b100 million degrees&r, about six times hotter than the middle of the Sun. The Sun cheats by being enormous.","A minute later, every shift that ever clocked off comes back at once. Three waves. Keep it burning.","Take the screen from this quest, right-click it, pick &bBottle It&r, and place it against the output port."])
D("ports",1,"&bFusion ports&r take fuel in and give power out. Two or three is plenty. Take the configurator from the rewards, then sneak and right-click one port to set it to output.")
D("autocraft",1,"Encode a recipe onto a &bblank pattern&r in the pattern terminal. Put the pattern in a &bpattern provider&r. Stand a &bmolecular assembler&r against the provider. Add &bcrafting storage&r, which is your CPU. Now order the item from a terminal and go and make tea.")
D("network",1,"Put the &bstorage cell&r in the &bdrive&r, then join drive, &bterminal&r and power with &bfluix cable&r. That is a working network. All your stuff, one search bar.")
E("steam",desc=["Start small: four fluid tanks, water pumped in, heat underneath, a steam engine on the side and a shaft on the engine. Goggles show the boiler level.","Each level runs one more engine and wants more water, tank and heat. Lava only gives a trickle. Fed blaze burners give &b16,384 SU per engine&r. Level 18 is a 3x3 tank 8 tall, with nine burners on blaze cakes. Ordinary fuel stops at 9. The choo is free."],rewards=["8 create:fluid_tank","create:mechanical_pump","create:blaze_burner"])
E("wheel",desc=["Put it next to flowing water and it turns. &bRPM&r is how fast. &bSU&r (stress units) is how much work it can do before it gives up.","Faster machines use more SU. If everything stops at once, the network is overstressed. So are you. Add another wheel.",BY["wheel"]["desc"][2]],rewards=["create:stressometer","2 create:large_cogwheel","4 create:cogwheel"])
D("windmill",1,"Place the bearing and build at least 8 sails or wool on its front. Sails stick together; wool needs superglue. Right-click the bearing to start it. More sails, more power, up to 128.")
E("fireclay",desc=["Mix two clay balls and a sand for four fireclay balls. Smelt each into a brick, then craft four bricks into a block. They line the blast furnace so that the inside stays inside."])
E("driller",sub="Dwarf approved"); D("driller",2,"Feed it rotation, put a &bdrill&r in it, and collect from the output. It needs &b32 RPM&r, which costs 4,096 SU on most ores and half that on a Deep Vein. Double the speed, double the ore, double the stress, so build the steam engine first. Unlike a certain fortress, there is no hidden fun at the bottom. Probably.")
D("critical",3,"If your dosimeter tops out at 3.6, that is not good news. Get a better dosimeter.")
E("scan",sub="Bring a long straw"); E("nether",sub="Twenty minutes, tops. Famous last words."); E("alloy",sub="Grey stuff. The crockery recommends it."); E("suit",sub="Some assembly required. No snapping.")
E("g_icbm",title="The Big Board",sub="Keep the general away from the phone"); E("n_wall",sub="Hadrian had the right idea"); E("g_silo",sub="Some assembly required, some distance advised")
add("v_acid","Sulfur, nitrate and water go in the vat. What comes out will etch a circuit board, your ore and, if you are careless, the floor.")
add("v_u","Crush, dissolve, cook, spin, and spin again. Keep each grade in its own lane, like a very strict swimming pool.")
add("v_fus","Pick one road to tritium and finish it. Three half-built roads is called a motorway upgrade.")
rep("mixer"," like some kind of peasant",""); 
# ---- repeated jokes thinned out
E("certus",sub="Astronomers furious" if BY["certus"]["sub"]!="Astronomers furious" else BY["certus"]["sub"]); E("vibe",sub="It burns coal and hums"); E("hazmat",sub="A crowbar would complete the look"); E("g_shotgun",sub="Rip, tear, reload politely"); E("g_cannon",sub="Please do not aim at the cottage")
rep("music","that is normal. Drink some water.","you are among friends. Drink some water."); rep("l_train","that is normal and you should show everyone.","you should show everyone. They will leave.")
rep("alu","solid electricity in a trench coat","electricity you can stub your toe on"); rep("p_pwr","about a thousand water wheels wearing a trench coat","about a thousand water wheels, and only one of them glows")
rep("steelmech","It got a gym membership and will tell you about it.","It is the same idea, but it could bench press the first one."); D("frames",3,"It will not look like a cube. It looks like a cube that has been to a jeweller.")
# ---- beginner route
D("order1",3,BY["order1"]["desc"][2])
E("order2",desc=["Brass sheets, electron tubes and more andesite alloy. Time for a proper tube line: four mechanical crafters for the rose quartz, a deployer holding sandpaper over a belt, then two crafters for the tube. Sandpaper lasts 8 goes, so keep it fed. Bring about 420 redstone.","The Intake says what it is short of on the edge of your screen. Fix that, and it will find something else to be short of. This is called engineering.","&aPerk:&r "+ch_e.P[1]],rewards=["32 create:electron_tube","64 minecraft:redstone","xp 200"])
D("nether",1,"You need a Blaze, and the Blaze lives in the Nether. No diamond pick? Pour water over a lava pool to make obsidian, or cast the portal with buckets. The &bExplorer's Compass&r from the last quest finds a fortress. Take a shield, take food, do not take a bed.")
add("nether","While you are there, mine about &b64 quartz&r and a few &bglowstone&r. You will need both, and it saves a second trip.")
E("core1",rewards=["4 bottledsun:andesite_core","explorerscompass:explorerscompass","xp 200"])
add("press","Slow? A large cog driving a small one doubles the speed. Do it twice. The cogs came with your water wheel."); E("mixer",rewards=["create:water_wheel","16 minecraft:andesite"])
rep("precision","Three deployers in a row over a belt makes it automatic, and watching it run is the closest this hobby gets to a spa day.","Three deployers over a belt that loops back round, or six in a row, makes it automatic. Watching it run is the closest this hobby gets to a spa day.")
E("deployer",rewards=["create:deployer"]); E("precision",rewards=["2 create:precision_mechanism","8 create:brass_sheet"])
add("core2","Four deployers and a press in a row, in that order. Or one deployer over a depot, and you swap its item by hand like an intern.")
add("tubes","Sandpaper in one hand, rose quartz in the other, hold right-click."); rep("certus","Make a small pile.","Make about 32. The network eats most of it as dust.")
rw("casing","create:water_wheel"); E("alloy",rewards=["16 create:andesite_alloy","16 minecraft:iron_ingot"])
# ---- chapters 3 and 4
E("castiron",rewards=["16 tfmg:cast_iron_ingot","2 tfmg:exhaust"])
E("coke",desc=["Coal goes in, &bcoal coke&r comes out, along with creosote and a smell that lowers local house prices.","&bEvery single block is its own oven&r, about one coke a minute, so build a row. Coke drops out of the front. &bCarbon dioxide&r leaves from the top and needs an &bexhaust&r. &bCreosote&r leaves from any other side and needs a tank. If either fills up, the oven stops and says nothing about it.","Save the creosote: it hardens planks and fires the blast stoves."],rewards=["16 tfmg:coal_coke","2 tfmg:coke_oven"])
E("blast",tasks=["tfmg:blast_furnace_output","tfmg:blast_stove","2 tfmg:blast_furnace_hatch"],desc=["A tower, 3x3 and 3 to 10 tall. &bFireproof brick&r sides and floor, &bFireproof Brick Reinforcement&r corners, hollow above the floor. Taller is faster.","One &bhatch in the wall&r lets hot air in. A second hatch in the top hole collects furnace gas. In goes coke, limesand (crushed limestone), and &braw or crushed iron&r. Not ingots. It has standards.","&bBlast stoves&r, 3 tall, burn creosote first and then that furnace gas. They breathe through &bair intakes&r: a 3x3 of nine at 128 RPM feeds one furnace. Hold W on the output block to see it all move."],rewards=["9 tfmg:air_intake","32 tfmg:limesand","4 tfmg:casting_basin"])
E("crucible",desc=["&aPick one:&r this, or the blast furnace. Superheated mixing: one cast iron, one coal coke, one limesand, one steel.","It runs on &bblaze cake&r and does about 5 a minute with a fast mixer. Lovely for your first stack, hopeless for the Steel Order. Not available on Impossible, where nobody gets to be lazy."])
E("r_steel2",desc=["Superheated basin: cast iron, coke, limesand. No multiblock, but slow, and it eats blaze cakes like a teenager eats cereal. Not on Impossible."])
D("order3",1,"Crushed iron, crushed copper, core samples and a few brass sheets. Three or four drills and a pair of crushing wheels will do it without you, as long as their chunks stay loaded (see &bKeep It Running&r). Which is good, because you are going to go and look at some steel.")
rep("finder","The &bVein Atlas&r writes down what you find, because you will not.","The &bVein Atlas&r keeps a record: click it on a drill that has finished a cycle.")
rep("steelmech","An assembly line with a &bheavy plate&r, nickel, lead, screws","An assembly line with a &bheavy plate&r, nickel, lead, steel cogwheels (one small, one large), screws")
for k in("core3","core4"): rep(k,"Two per run.","Two per run on Medium.")
# ---- chapters 5 and 6
E("circuit",desc=["Transistors, capacitors, resistors, an etched board and a sulfuric acid bath. This is the longest line in the first half of the pack.","&aPick one:&r this route or Processors next door, not both. Circuits make &bthree Cores a run&r on Medium. Processors make one.","Build it once, properly, with filters, and it runs forever. Veterans experiencing flashbacks may proceed to the next quest."])
E("processors",desc=["&aPick one:&r this, or Circuit Boards. Hate acid? Use one each of AE2's &blogic, calculation and engineering processors&r on the Core instead.","It is much simpler, but you get &bone Core per run instead of three&r. Impossible has no processor route, because of course it does not."])
add("acid","One batch makes half a bucket, so run it twice. Nitrate is a small chance per dirt: allow about 40 dirt."); add("alu","The last step is four powder in a &bsteel vat&r (not cast iron) with two copper electrodes and heat level 2.")
add("rod","The Core takes any grade of rod. Save the good ones for the reactor.")
# ---- chapters 7 to 9
E("generator",deps=["turbine"]); E("vat",deps=["plan","generator"])
add("generator","Test it now, before the reactor: the blaze-heated &breinforced tank&r from chapter 4 will spin it. A reactor is only a very rude kettle on the same pipes.")
c8=[c for c in dsl.CH if c["key"]=="physics"][0]; dsl.CH.append(dict(key="_t",title="",sub="",icon="",group="main",tier=8,q=[]))
Q("enrich","Enrichment and Crushing","The two you will use every day",["The &benrichment chamber&r squeezes more out of nearly everything: ore blocks become two dusts, diamonds become enriched diamond. The &bcrusher&r does the opposite job, with enthusiasm.","Your old plastic works too: &btwo TFMG plastic sheets make one HDPE&r in the enrichment chamber. One less chemistry set to build."],["mekanism:enrichment_chamber","mekanism:crusher"],["4 mekanism:enriched_diamond","8 mekanism:alloy_infused"],["infuser"],shape="hexagon")
c8["q"]+=dsl.CH.pop()["q"]; BY.update({q['key']:q for q in c8["q"]})
E("mekcasing",desc=["Yes, there are now three things called Steel Casing. This is the grey one with the attitude. One Core makes &beight&r."],rewards=["8 mekanism:steel_casing"])
E("ultimate",deps=["circuits","mekcasing","enrich"])
E("hdpe",sub="But fancier, and mostly the same plastic",deps=["enrich","circuits"],tasks=["8 mekanism:hdpe_sheet"],desc=["Mekanism wants its own plastic, &bHDPE&r. Enrich two of your TFMG sheets for each one, and carry on with your day.","The proper route is biofuel through a pressurised reaction chamber, and it is there if you like glassware. You need sheets of HDPE for the solar neutron activator."])
E("polonium",tasks=["mekanism:pressurized_reaction_chamber","4 mekanism:pellet_polonium"]); rep("polonium","You need about &b45 pellets&r for the finale.","You only need one pellet for the Core, but the reactor cage wants about &b44 more&r, so leave it running. Two oxidizers halve the wait.")
E("laser",deps=["ultimate"]); add("laser","Two lasers take about 8 minutes to charge it. Four take 4.")
E("r_pol1",tasks=["mekanism:chemical_oxidizer"])
rep("order8","from chapter 1 and 2","from chapters 1 and 2")
add("frames","The frames use about 44 polonium pellets, which is why that machine has been humming since last chapter. &cBuild it in the Overworld&r, or nobody will see the light."); E("frames",sub="36 frames, no scaffolding, good luck",rewards=["16 mekanismgenerators:reactor_glass"])
E("deut",rewards=["4 mekanism:upgrade_speed"]); E("trit",rewards=["64 tfmg:lithium_ingot"]); E("dt",rewards=["3 mekanismgenerators:hohlraum"])
add("dt","Before you light it, store about &b70,000 mB of each&r. That is roughly 70 lithium ingots, and a bit more than one basic chemical tank each. If either runs dry, the star goes out.")
rep("bottle","Turn injection up to about &b20&r and it takes &baround five minutes&r. Leave it on 2 and you have time to learn the piano.","Turn injection up to about &b20&r and, with full tanks, it takes &babout six minutes&r. Leave it on 2 and you have time to learn the piano.")
# perk swap
ch_e.P[5]="&6Flight&r within 160 blocks of the Bottle. Actual flight. You are about to build a reactor, and you have earned it."; ch_e.P[6]="&6Site radio&r: you move faster, and prospector drones can fly."; ch_e.P[7]="Fly anywhere in the Overworld. And the seal for the fusion controller."; ch_e.P[3]="The &6Heavy Mould&r: heavy plate, steel sheet and pipe in bulk."
for i in(4,6,7,8): BY[f"order{i}"]["desc"][-1]="&aPerk:&r "+ch_e.P[i-1]
E("u_drone",deps=["u_moon","order7"]); rep("u_drone","Needs the site radio from the Yellow Order.","Needs the site radio from the Casing Order.")
# steady trickle of surprises
for k in("sample","core4","uranium","cascade","core6","vat","primary","polonium","frames"): rw(k,"bottledsun:sealed_patent")
E("s_steel",sub="16 tokens",tasks=["!16 bottledsun:works_token"]); E("s_ore",sub="8 tokens")
rep("t_hatch","click &7[swap]&r if one is boring","click &7[swap]&r if one is boring (three a day)")
rep("pt_best","cast iron into steel. No coke, no furnace, no smoke.","cast iron into steel, one time in two. No coke, no furnace, no smoke.")
rep("pt0","You are only ever offered things you are nearly ready to use.","You are only ever offered things you are nearly ready to use. If there is nothing new to read yet, keep it for after the next Core.")
rep("loader","Schrodinger","Schrödinger") if any("Schrodinger" in p for p in BY["loader"]["desc"]) else E("loader",sub="Schrödinger's quarry")
rep("diesel1","a Glados","GLaDOS"); 
E("mac",desc=[BY["mac"]["desc"][0],"There is no fan in an Air, so give Minecraft &b6 GB&r of RAM (not all 16) and keep render distance under 12.","If things chug: fewer items lying loose on belts, fewer animals, and turn down the nuclear mod's particle quality in its config screen."])
E("welcome",desc=["The Works went dark years ago. Officially it was 'restructuring'. Unofficially, someone put a fork in something.","You found one thing worth keeping: a blueprint titled &6BOTTLED SUN, REV 9&r. The first eight revisions are not discussed. There is a crater.","Your job is to finish it. You will go from a wooden water wheel to a working fusion reactor, using an amount of conveyor belt that concerns people.","Tick the box to accept. There is no box for declining. Legal checked."])
for k in("vibe","concrete","bigdiesel","acid"):
    for i,p in enumerate(BY[k]["desc"]): BY[k]["desc"][i]=p.replace("Power Routes book","Power Routes section").replace("Architecture book","Architecture section").replace("&bProcess Lines&r book","&bProcess Lines&r section")

# ================= round 3
E("n_turret",tasks=["1 ballistix:ciwsturret|ballistix:laserturret|ballistix:railgunturret"]); D("n_turret",1,"Cannons and autocannons can be aimed by contraption. &bBallistix turrets aim themselves.&r Power a CIWS, laser or railgun turret from below, feed it ammo (the laser needs none), and set Target Mode to Hostile Mobs. No radar needed for anything on legs.")
D("n_diff",2,"On &bHard&r, raiders dig through wood, stone, brick and even Soot Brick, but &bdeepslate bricks hold&r. On &bImpossible&r, build in obsidian, and you do not heal by yourself. They never break machines or anything holding items. We are cruel, not evil.")
E("n_wall",tasks=["64 minecraft:cobblestone_wall|minecraft:stone_bricks|bottledsun:works_brick|minecraft:cobblestone|minecraft:deepslate_bricks"])
D("n0",2,"The word in the corner is your air. The bar under it is how close the next attack is, with a rough guess in minutes. Type &b/smog&r for the full report.")
D("n_guns",1,"The &bgun smith table&r builds modern guns from real factory parts: steel, mechanisms, plastic and whatever the last raid dropped. The better the factory, the better the gun.")
D("r_ore2",1,"Crush cobble to gravel to sand and wash each step. Gravel gives flint and iron nuggets, sand gives clay. Crushed diorite gives some quartz. Crushing Create's coloured stones (asurine, crimsite, veridium, ochrum) gives zinc, iron, copper and gold.")
D("v_steel",2,"Slag is not rubbish. &bCrush it&r for a little limesand, which goes straight back in the top, plus a few iron nuggets and some gravel.")
D("g_nuke",3,"It will not stop the raids. It will give you a much better view of them coming.")
D("a_copy",1,"Cut zinc ingots in a stonecutter to make them. A copycat takes on the look of any block you click it with. Steel-looking stairs, concrete-looking gears, a door that looks like a regrettable decision.")
E("v_core",sub="Learn this one, reuse it seven times"); rep("trit","Moon dust","moon sand")
E("g_revolver",sub="Six reasons to be polite"); E("g_shotgun",sub="Knock knock"); E("s_duck",desc=["A cake. A real one. We checked twice."]); E("rod",sub="Handle with tongs"); E("l_me",sub="Plumbing for the cloud"); E("dt",sub="Two gases, one very small can"); E("a_light",title="Lamps, Finally")
E("o_scram",sub="It never sleeps, so you can"); rep("o_scram","Ten lines of code, and one day it will save your sheep.","Ten lines of code, and it never blinks."); BY["o0"]["tasks"]=[("check","All of the above")]
D("network",3,"Power it with a &bvibration chamber&r, which burns coal and asks for nothing except more coal.")
rep("nether","No diamond pick? Pour water over a lava pool to make obsidian, or cast the portal with buckets.","No diamond pick? Cast the portal in place with lava and water buckets, or let a &bMechanical Drill&r mine the obsidian. It is slow, but it does not care about pickaxes.")
rep("nether","mine about &b64 quartz&r","mine about &b200 quartz&r"); rep("order2","Bring about 420 redstone.","Bring about 420 redstone and 140 quartz.")
add("order3","Run the drills at &b128 RPM&r, about one steam engine per ore drill, and it takes half an hour. At 32 RPM it takes most of an evening."); BY["order3"]["desc"][-1],BY["order3"]["desc"][-2]=BY["order3"]["desc"][-2],BY["order3"]["desc"][-1]
rep("blast","They breathe through &bair intakes&r: a 3x3 of nine at 128 RPM feeds one furnace.","They breathe through &bair intakes&r: a 3x3 of nine at 128 RPM and one stove feed a furnace on crushed iron. Raw iron makes twice the steel, but wants 192 RPM and two stoves.")
D("steelmech",1,"Heavy plate in, then small steel cog, nickel sheet, large steel cog, lead sheet, screw, &bscrewdriver&r, twice round. The deployer keeps the screwdriver for 256 uses. It is the same idea as the brass one, but it could bench press it.")
rep("generator","Test it now, before the reactor: the blaze-heated &breinforced tank&r from chapter 4 will spin it. A reactor is only a very rude kettle on the same pipes.","Test it now, before the reactor. Build a second, short turbine with &blow pressure&r vanes and stages only, and run it from a reinforced tank over blaze burners. High pressure stages will not turn on burner steam unless the burners get blaze cakes.")
rep("pumpjack","It needs a well: run &bindustrial pipe&r straight down from the pumpjack to the bottom of the world, no gaps.","It needs a well of &bindustrial pipe&r, no gaps. &bDiesel Generators:&r from a Pumpjack Hole down to bedrock, anywhere in the oil chunk. &bTFMG:&r the pipe must end on the Oil Deposit block at the very bottom.")
rep("order7","Be rude about electricity.","Be rude about electricity. Each processor eats a diamond, so get a &bdiamond drill&r running first."); E("order7",rewards=["8 mekanism:upgrade_speed","xp 200"])
E("s_ore",tier=2,sub="12 tokens",desc=["A stack each of crushed iron, copper and zinc. For when you simply cannot face the hole today."],tasks=["!12 bottledsun:works_token"],rewards=["64 create:crushed_raw_iron","64 create:crushed_raw_copper","64 create:crushed_raw_zinc"])
# ================= controls
dsl.CH.append(dict(key="_t",title="",sub="",icon="",group="main",tier=1,q=[]))
Q("keys","Controls, Sorted","310 keys walked into a bar",["Every mod in here wanted the G key. We have had words with them. All of this can be changed under Options, Controls.","&bL&r this book   &bM&r map   &bB&r backpack   &bO&r wireless terminal   &bP&r parcels   &bU&r waypoints","&b`&r mine a whole vein (hold, then Shift and scroll for shapes)   &b\\\\&r build menu   &b.&r construction stick   &bCtrl Z&r undo a build","&bR&r reload   &bG&r fire mode   &bV&r melee   &bX&r zoom   &bZ&r attachments   &bC&r crawl","&bJ&r jetpack   &bK&r hover   &bOption G&r suit flight mode   &bHold W&r over an item to Ponder","No number pad needed, because somebody at Apple decided that for you."],[("check","My fingers are ready")],["8 minecraft:bread"],["howto"],opt=True)
[c for c in dsl.CH if c["key"]=="start"][0]["q"]+=dsl.CH.pop()["q"]
rep("ultimine","Hold the &b` key&r (under Escape)","Hold the &b` key&r (under Escape, or next to Z on some Macs)")
rep("a_gadget","look for its build menu key under Controls","press &b\\\\&r for its build menu")
rep("wireless","We both know where.","We both know where. The key is &bO&r.")
