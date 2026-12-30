"""factory orders, the Bottle, patents, town orders, drones; and route labels"""
from dsl import *
import dsl
from ch_d import E,add,swap,BY
import ch_d
BY.update({q['key']:q for c in dsl.CH for q in c['q']})
def insert(chap,after=None):
    q=dsl.CH.pop()["q"]; c=[c for c in dsl.CH if c["key"]==chap][0]; c["q"]+=q
def tmp(t): dsl.CH.append(dict(key="_tmp",title="",sub="",icon="",group="main",tier=t,q=[]))
# ---------- factory orders on the main path. Each sits between two Cores
O=[None,
 ("gears",2,"core1","The First Order","The factory must earn its keep",["Here is how the whole pack works. A Core gets you started, but the &bnext Core needs a Works Seal&r, and seals only come from feeding the &6Works Intake&r a steady stream of parts.","Put down a &b3x3 of barrels&r with the Intake on top of the middle one. Point belts, funnels or hoppers at the barrels. It wants iron sheets, copper sheets and andesite alloy, and right-clicking it tells you how many.","You could carry it all over by hand. Once. You will not want to do it twice, and that is the entire educational point."],["bottledsun:intake","9 minecraft:barrel"],["64 create:iron_sheet","2 minecraft:hopper"]),
 ("brass",3,"core2","The Brass Order","Tubes. So many tubes.",["Brass sheets, electron tubes and more andesite alloy. Time for a proper tube line: polish, press, repeat.","The Intake says what it is short of on the edge of your screen. Fix that, and it will find something else to be short of. This is called engineering."],[],["16 create:electron_tube"]),
 ("deep",4,"core3","The Deep Order","Bring the whole vein",["Crushed iron, crushed copper and core samples. Three drills and a pair of crushing wheels will do it without you, which is good, because you are going to go and look at some steel."],[],["2 createoreexcavation:drilling_machine"]),
 ("steel",5,"core4","The Steel Order","Sheffield called. They are impressed.",["Steel, cast iron and tubes, in the sort of numbers that make a crucible cry. If you have been putting off the blast furnace, this is it tapping you on the shoulder."],[],["64 tfmg:coal_coke"]),
 ("oil",6,"core5","The Plastics Order","It goes in the ocean later",["Plastic, steel and precision mechanisms. Autocrafting is open now, so let the network do the fiddly one."],[],["2 ae2:pattern_provider"]),
 ("yellow",7,"core6","The Yellow Order","The customer has asked not to be named",["Yellowcake, zirconium and plastic. Everything here comes out of a hole in the ground, so the answer is more holes."],[],["32 sta:yellowcake"]),
 ("atom",8,"core7","The Casing Order","Powered by the thing you just turned on",["Steel casings, engineering processors and a great deal of steel. You own a nuclear reactor. Be rude about electricity."],[],["8 sta:steel_casing"]),
 ("physics",9,"core8","First Light","Everybody, all at once",["The last order wants a bit of &beverything&r: iron and brass from chapter 1 and 2, samples from the deep, steel, plastic, yellowcake, casings and circuits. Every line you ever built has one more job to do.","If you tore something down, this is where you find out. If you never did, you get to stand in the middle and watch the entire works run at once. Take a screenshot. This is the good bit."],[],["64 minecraft:firework_rocket"])]
P=["The &6Stamping Die&r: eight ingots become eight sheets, by hand or by AE2. Hand-pressing is over.","The &6Fitting Jig&r: pipes, funnels, chutes and belts by the armful.","&6Long arms&r: reach and build three blocks further.","The &6Heavy Mould&r: heavy plate and steel sheet, eight at a time.","&6Site boots&r: walk up full blocks, and falling stops being a problem.","&6Site radio&r: you move faster, and drones can fly.","&6Flight&r near the Bottle. Actual flight. You have earned it.","The seal for the fusion controller."]
for i in range(1,9):
    ch,tier,dep,t,sub,desc,tasks,rew=O[i]; tmp(tier)
    Q(f"order{i}",t,sub,desc+["&aPerk:&r "+P[i-1]],tasks+[f"bottledsun:seal_{i}"],rew+["xp 200"],[dep],shape="diamond",size=1.75,icon="bottledsun:intake" if i==1 else f"bottledsun:seal_{i}",tier=tier); insert(ch)
for q,i in(("nether",0),("finder",0),("castiron",0),("scan",0),("geiger",0),("plan",0),("infuser",0),("deut",8)): pass
for core,i in(("core2",1),("core3",2),("core4",3),("core5",4),("core6",5),("core7",6),("core8",7),("ports",8)): BY[core]["deps"]=BY[core]["deps"]+[f"order{i}"]
swap("core2","brass sheet, then precision mechanism, electron tube, Andesite Core, then a bonk.","brass sheet, then precision mechanism, electron tube, Andesite Core, a &bWorks Seal&r, then a bonk.")
swap("core3","Brass Core, obsidian sheet, electron tube, bonk.","Brass Core, obsidian sheet, electron tube, seal, bonk.")
swap("core4","Heavy machinery casing, Deep Core, steel mechanism, steel sheet, bonk.","Heavy machinery casing, Deep Core, steel mechanism, steel sheet, seal, bonk.")
swap("core5","precision mechanism &bor&r three processors. Bonk.","precision mechanism &bor&r three processors. Seal. Bonk.")
swap("core6","Fuel rod, Logic Core, zirconium, steel casing, bonk.","Fuel rod, Logic Core, zirconium, steel casing, seal, bonk.")
swap("core7","an accumulator, a generator, bonk.","an accumulator, a generator, seal, bonk.")
swap("core8","polonium pellet, laser amplifier, bonk.","polonium pellet, laser amplifier, seal, bonk.")
swap("howto","Each one ends in a &6Core&r, and the next chapter's important machines refuse to exist without it.","Each one ends in a &6Core&r, and the next chapter's important machines refuse to exist without it. Between Cores comes a &6factory order&r (the diamonds), which only a real production line can fill.")
# ---------- the Bottle and blueprints
tmp(2); Q("bottle0","The Bottle","Build it somewhere with a view",["Place the &6Bottle Plinth&r on open, flat ground: &b9 wide and 19 tall&r. Every factory order you fill, the Bottle grows by itself. By the end there is something rather bright inside it.","Break the Plinth and the whole thing folds away, so you can move it. Right-click it to see your current order.","It is a monument to a jar. The Greeks did worse."],["bottledsun:bottle_plinth"],["8 bottledsun:works_lamp"],["core1"],shape="gear",size=1.5,tier=2)
insert("gears")
tmp(2); Q("a_print","Blueprints","Copy. Paste. Cottage.",["Create can save anything you build and print it again. Make an &bempty schematic&r into a &bschematic and quill&r, mark two corners, and the &bschematicannon&r fires the whole thing into place. Both are cheap here.","Do this with a working machine &nbefore&r you need the fourth one. Future you sends regards."],["create:schematicannon","create:schematic_table"],["4 create:empty_schematic","16 minecraft:gunpowder"],["a_stick"],tier=2)
insert("arch")
# ---------- town and surplus
tmp(2)
Q("t_hatch","Town Orders","The neighbours need things",["Put a &6Dispatch Hatch&r on a barrel. Three orders are always open, they come from people in the valley, and they &bnever expire&r. Right-click to read them, click &7[swap]&r if one is boring. &b/orders&r works from anywhere.","Tokens come back in the same barrel. So do the thanks, but those are harder to spend."],["bottledsun:dispatch_hatch"],["4 bottledsun:works_token"],["k0"],shape="hexagon",tier=1)
Q("t_bin","Surplus Bin","Nothing is wasted, some of it is just early",["Put a &6Surplus Bin&r on a barrel and send your overflow there. It pays a token per 100 points: a steel ingot is 3, a mechanism 12, a circuit board 40. After 40 tokens in a day it pays half, because the valley only has so many cakes.","The best use is at the &bend of a full line&r, so nothing upstream ever jams."],["bottledsun:surplus_bin"],["2 bottledsun:works_token"],["t_hatch"],tier=1)
Q("s_patent","Shop: Lost Patent","12 tokens",["Not lost any more, technically."],["!12 bottledsun:works_token"],["bottledsun:sealed_patent"],["t_hatch"],repeat=True,tier=1)
Q("s_shard","Shop: Sunshard","60 tokens",["One of the few. The seller would not say where he got it. He was glowing slightly."],["!60 bottledsun:works_token"],["bottledsun:sunshard"],["s_patent"],repeat=True,tier=2)
Q("s_brass","Shop: Bulk Brass","6 tokens",["Two stacks. For when you have made brass a thousand times and would like to stop having opinions about it."],["!6 bottledsun:works_token"],["128 create:brass_ingot"],["t_hatch","order2"],repeat=True,tier=3)
Q("s_steel","Shop: Bulk Steel","8 tokens",["Two stacks, slightly warm."],["!8 bottledsun:works_token"],["128 mekanism:ingot_steel"],["t_hatch","order4"],repeat=True,tier=5)
Q("s_deco","Shop: Works Blocks","2 tokens",["A stack of plating, a stack of soot brick and some lamps. Interior design for people with forklifts."],["!2 bottledsun:works_token"],["64 bottledsun:works_plating","64 bottledsun:works_brick","16 bottledsun:works_lamp"],["t_hatch"],repeat=True,tier=1)
insert("contract")
# ---------- patents
C("patent","Lost Patents","Other people's good ideas","bottledsun:sealed_patent","side",tier=9)
Q("pt0","Paperwork In The Ruins","Finders, filers",["Old buildings hold &6Lost Patents&r. Right-click one and three ideas fall out. &bYou keep one.&r The other two go back in the pile, so nothing is gone for good.","You are only ever offered things you are nearly ready to use. Ruins, bunkers and the token shop all have them."],["bottledsun:sealed_patent"],["4 bottledsun:works_token"],[],shape="hexagon",size=1.5,tier=1)
Q("pt1","Putting One To Work","The deployer has read it",["A patent goes in a &bdeployer's hand&r, over a belt. Whatever passes underneath gets the clever treatment, and the patent is never used up. JEI shows each one.","Some save a step, some skip a whole machine, and a few make no smog at all, which is a polite way of saying fewer visitors.","Lost it in lava? &b/patent copy&r. Three tokens. The clerk will sigh."],["create:deployer"],["create:deployer"],["pt0"],shape="hexagon",tier=2)
Q("pt_best","A Reading List","Which ones are worth rebuilding for",["&eOne-Pass Mechanism:&r a gold sheet, one hit, a precision mechanism two times in three.","&eDirect Reduction:&r cast iron into steel. No coke, no furnace, no smoke.","&eKelp Plastic:&r plastic from seaweed. The oil industry hates this one weird trick.","&ePrinted Circuits:&r an engineering processor becomes a circuit board, half the time.","&eCast Vessel:&r two reactor blocks from one casing.","&ePolonium Seeding:&r your waste, but profitable."],[("check","I have a favourite")],["8 create:brass_sheet"],["pt1"],tier=2)
Q("pt_sun","Sunshards","Left over from revision 8",["About as rare as a quiet night. Give a &6Sunshard&r to a deployer and it turns each raw ore into &bfour crushed ore&r. It is never used up, so the only question is which line deserves it.","There is one in the token shop if the ruins are being stingy. Do not hold it up to your eye."],["bottledsun:sunshard"],["8 bottledsun:works_token"],["pt1"],shape="gear",tier=2)
# ---------- drones and planets
tmp(8)
Q("u_drone","Prospector Drones","They always come back",["Once you have been somewhere, a drone can go for you. &6Drone Pad&r on a barrel, a &bdrone&r and &b4 firework rockets&r inside. Six minutes later the cargo lands in the same barrel. Feed it rockets and it keeps going forever.","Needs the site radio from the Yellow Order. Right-click the pad to pick a destination."],["bottledsun:drone_pad","bottledsun:prospector_drone"],["32 minecraft:firework_rocket"],["u_moon","order6"],shape="hexagon",tier=8)
Q("u_up","Souvenirs","One from each world",["Every world gives you something for home. Build it, then use it on the &6Bottle Plinth&r.","&bMoon:&r scrubbers work twice as hard. &bMars:&r 90 seconds of warning and smaller attacks. &bVenus:&r the Intake runs twice as fast. &bMercury:&r drones bring double.","Go in any order. Mars first is the cautious choice. Venus first is the greedy one."],["1 bottledsun:upgrade_moon|bottledsun:upgrade_mars|bottledsun:upgrade_venus|bottledsun:upgrade_mercury"],["8 bottledsun:works_token"],["u_moon"],shape="hexagon",size=1.5,tier=9)
insert("space")
E("u_far",desc=["Each one has its own rule. &bMars&r has dust storms, so stay near a roof. &bVenus&r eats armour in the open. &bMercury&r burns by day and is quick and rich at night. You need an interplanetary navigator to reach any of them.","Martian steel is worth the trip. Venus is worth avoiding, so naturally you will go there twice."])
# ---------- routes and oil
swap("circuit","This is the longest line in the first half of the pack.","This is the longest line in the first half of the pack. &aPick one:&r this route or Processors next door, not both. Circuits give &btwice the Cores&r.")
swap("processors","Hate acid?","&aPick one:&r this, or Circuit Boards. Hate acid?")
swap("crucible","No blast furnace? No worries.","&aPick one:&r this, or the blast furnace. No blast furnace? No worries.")
swap("plastic","&bNaphtha&r goes in a","&bNaphtha&r (or LPG) goes in a"); swap("h_oil","&bLPG:&r engines and burners.","&bLPG:&r cracks into plastic too, or burns.")
add("distill","&aOn Easy&r a plain heated basin turns crude straight into naphtha and diesel, so the tower is optional. Everywhere else, it is a rite of passage.")
add("n0","The gold line above your air tells you what to do next. &b/goal&r hides it.")
E("k_steel",rewards=["6 bottledsun:works_token"])

tmp(2); Q("v_loop","Line: The Whole Works","Start here",[ch_d.pic("loop"),"One barrel per part keeps a flood of one thing from blocking the others. When an order is done, the Intake goes on making spare seals from the same parts until you tell it to stop."],["bottledsun:intake"],["4 create:andesite_funnel"],["v0"],shape="hexagon",size=1.5,tier=2); insert("lines")
