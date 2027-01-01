"""The last pass over the whole book: links between chapters, gating, cuts and moves. Runs after every other chapter file."""
from dsl import CH
import dsl
E={q["key"]:q for c in CH for q in c["q"]}
def rep(k,a,b):
    q=E[k]; n=0
    for i,l in enumerate(q["desc"]):
        if a in l: q["desc"][i]=l.replace(a,b); n+=1
    assert n,(k,a)
def text(k,*l): E[k]["desc"][:]=l
def add(k,l): E[k]["desc"].append(l)
def first(k,l): E[k]["desc"].insert(0,l)
def sub(k,s): E[k]["sub"]=s
def deps(k,*d): E[k]["deps"]=list(d)
def pay(k,*r): E[k]["rewards"]=list(r)
def cut(*ks):
    for c in CH: c["q"][:]=[q for q in c["q"] if q["key"] not in ks]
def move(k,ch,*d):
    q=E[k]
    for c in CH:
        if q in c["q"]: c["q"].remove(q)
    [c for c in CH if c["key"]==ch][0]["q"].append(q); q["deps"]=list(d); q["pos"]=None

# ---- chapter 10 onwards says what it needs
deps("sw_gun","o10","sw_beam","sw_sail","am_pel")
rep("sw_gun","Build two. Each needs a &bBook of Answers&r, and so does the Ray Receiver. The Living Computers chapter shows two ways to make them.","Build two.")
first("sw_gun","Each gun takes a Works Seal X, an antimatter pellet, a Pressure Alloy and a &bBook of Answers&r. The Living Computers book shows both ways to get answers. Start one now, because it runs while you build the rest.")
add("sw_beam","On Medium the whole swarm takes 4,000 beams. That is 125 Pressure Alloy and 500 titanium sheets, so leave the Nodule Line running.")
rep("c11","&6Works Seal IX&r and a frame of pressure alloy make the &bCrater Gate&r. Right-click it.","The &bCrater Gate&r takes Works Seal IX, 4 &bPressure Alloy&r, 2 titanium sheets and 2 netherite scrap, on mechanical crafters. The alloy starts as nodules from the Deep. Place the gate and right-click it.")
rep("d_alloy","You will want a steady supply later. The Crater, the railguns and the Long Dark all ask for it.","You need about 300 of these after fusion, on Medium. Build the full Nodule Line from the Long Lines book, which makes 5 a minute.")
rep("d0","Optional until after fusion. Rewarding before it.","You can leave it until after fusion. The Crater Gate needs metal from down here, so an early start saves time later.")
rep("c_n","Type &b/notes&r to see what is on file. Copies cost two tokens.","Type &b/notes&r to see what is missing and where it was last seen. For Seven you need a rocket and a suit, which are in the &bUpwards&r book. If you lose a page you have already found, a copy costs two tokens.")

# ---- the main chapters point at the new places when they open
add("core2","Raiders now have camps in the hills. &b/camps&r lists the ones you know about, and the &cWar Room&r book covers what to do.")
add("core3","A Deep Core also makes a &bPit Cage&r, which goes down to the Underworks. The ore is better there and the air is worse.")
add("core4","A Pressure Core also makes a &bDive Bell&r. The Deep has titanium, and nothing else at this stage does.")
add("core4","&bThe Long Lines&r book opens here too. It is where nodules, slag and sand turn into better metals and chips.")
add("core5","The &bUpwards&r book opens here. It is about rockets.")
add("ultimate","One &bGrade A Chip&r makes an elite circuit and two make an ultimate. They come from the Clean Bench in the Long Lines book. After that, the Reducer lets you go and lay out the chip yourself.")
rep("epilogue","Thank you for playing &6Bottled Sun&r. The factory is yours. It does not have to grow any more.","That is the end of Revision 9. The factory is yours, and you can stop here with a clear conscience. If you would rather not, chapter 10 is open.")
add("am0","Two side books open today. &bThe Collider&r is a second way to make antimatter. &bLiving Computers&r is where answers come from, and the railguns in chapter 12 want those."); sub("am0","Handle with magnets")
add("howto","The gold line in the corner of the screen is your next job. Side books open as you reach them, and none of them are homework.")
add("bottle0","Press Escape and click &bReplay&r to watch the whole site being built from bare grass. It can save the film as a GIF.")
rep("calm","It works per world and you can change your mind.","The switch covers every world. Set it before you open one, and change your mind whenever you like.")
for k in("p0","g0","b0","k0","n0","pt0","l0"): deps(k,"core1")
deps("v0","order1"); deps("w0","core2"); deps("uw0","core3"); deps("d0","core4"); deps("l_start","core4")

# ---- gifts are worth knowing about before the work
for k,l in dict(ld_1="five more hearts, and nothing knocks you over.",ld_2="fire and lava do not hurt you.",ld_3="you never go hungry and never freeze.",ld_4="you break blocks twice as fast and reach further.",ld_5="you breathe water and swim freely.",
    ld_6="you set the time with &b/stars dawn&r, noon, dusk or midnight.",ld_7="you fly in the Long Dark, and &b/stars go&r takes you to any sun.",ld_8="once every ten minutes, you survive something that should have killed you.").items(): add(k,"&aYours for good:&r "+l)
add("ld_arrive","Work on two suns at once. Seven only eats in company, and its gift saves the most walking.")
for k,l in dict(h_moon="micrometeorites miss you, and you dig faster still up here.",h_orbit="solar flares no longer burn you.",h_mars="dust storms no longer blind you.",h_mercury="the daylight no longer sets you on fire.").items(): add(k,"&aThe full set:&r "+l)
text("h_fit","Four jobs earn &bThe Long Ear&r, which doubles the distress calls. Nine earn the &bMeteor Net&r, which doubles the size of meteorites. Fifteen earn the &bFlare Sail&r, so masts catch twice as much.","Right-click the Bottle Plinth with one to fit it. It works for ever.")

# ---- two ways to antimatter, and both count
deps("am_pel","am_sps","co_big"); E["am_pel"]["anydep"]=True
rep("am_pel","Several hundred lumps of nuclear waste went into this. Turn the antimatter gas solid in a &bChemical Crystallizer&r.","&aPick one:&r the Phase Shifter or the Collider. From the Phase Shifter, turn the gas solid in a &bChemical Crystallizer&r.")
E["co_anti"]["tasks"]=[t for t in E["co_anti"]["tasks"] if not isinstance(t,tuple)]
rep("o_job","It can run the Works Intake up to twice as fast,","It can run the Works Intake and feed the dead suns up to twice as fast,")
add("o_first","Spare answers are worth keeping. A Book of Answers works out how to cut 16 packages of sails from 4 sheets of plastic.")
rep("l_t_exotic","The far end of the game asks for this, so leave the machine running and forget about it.","Eight of these and a crystal make a &6Sunshard&r, which is the only way to build one instead of finding it.")
add("c_jet","The Yellow Order lets you fly near the Bottle, and First Light covers the whole Overworld. The jetpack is for the Nether, and for people who cannot wait.")

# ---- fewer books. Repeats go, the good ones move
move("r_ore2","lines","v_ore"); move("r_pol2","lines","v_pol")
CH[:]=[c for c in CH if c["key"]!="prod"]
cut("g_silo","g_icbm"); deps("g_nuke","g_cannon"); pay("w_pad","2 ballistix:missiletier1","4 ballistix:condensive")
add("w_nuke","It needs a &btier 3 missile&r on a &btier 3 platform&r.")
add("g_radar","Missiles, camps and what to aim at are in the &cWar Room&r book.")
for k,d in(("o_belt","l0"),("o_cc","l0"),("o_mon","o_cc"),("o_scram","o_cc"),("o_turtle","o_cc")): move(k,"logi",d)
CH[:]=[c for c in CH if c["key"]!="auto"]
cut("p_lp","p_pwr","p_fus"); add("p0","For scale, one fed steam engine makes 16,384 SU. A block of 3% reactor fuel is worth about 250,000.")
rep("b0","in case you develop a taste for it.","in case you develop a taste for it. With Combat off, HR signs each one for you as you progress, once, and the loops stay shut.")
rep("w_end","One large antimatter warhead, or an EMP","One large antimatter warhead, two on the harder settings, or an EMP")

# ---- text that was wrong or flat
deps("d_sub","d_press")
rep("d_nod","lie on the sea floor, thicker the deeper you go.","lie on the sea floor from about &b150 m&r down, which is far past a copper helmet. Until you have a better one, find a &bNodule Field&r vein under the shallow shelf and put a drill on it.")
rep("uw_post","Make them on a belt: &bcooling fluid&r into copper sheets gives three at a time.","Make them in a mixer: a copper sheet, 2 kelp, 1 quartz and 500 mB of water. Once you have oil, a spout of &bcooling fluid&r on a copper sheet gives three.")
rep("uw_heat","Any sealed suit slows it right down. A MekaSuit barely notices.","A netherite diving helmet, a space suit helmet or a MekaSuit helmet more than halves it. A copper one does nothing.")
rep("loader","The Ghast keeps the chunks awake by being upset.","The Ghast keeps the chunks awake by being upset. With Combat off, craft the empty loader with two ghast tears instead.")
for k in("uw_notes","d_notes"): rep(k,"Keep the notes. They matter at the end.","Keep the notes. Revision Eight needs them in chapter 11.")
rep("d_notes","Somebody got the lights working again. Somebody has been gone for forty years.","The lights are on. The tea on the bench is forty years old.")
rep("order2","Fix that, and it will find something else to be short of. This is called engineering.","Fix that and the next shortage takes its place, so leave room beside every machine for a second one.")
E["uw0"]["title"]="The Lower Levels"
for k,s in dict(ld_gate="Nine wide, nine tall, no handrail",sw_ray="The meter only goes backwards",sw_sail="Eight to a sheet of plastic",l_l_acid="Nine parts old, one part new",b_drag="Officially, the end of the game",spent="Hotter out than in",h_crew="Twelve bunks and one kettle",h_jobs="The plaque is in the post",h_fit="Better than a clock",h_box="Painted orange, as they always are",
    co_hall="Forty shells, eighty yokes",co_cold="Minus 271, give or take",co_big="Bigger circle, gentler bend",co_strange="Keep it off the carpet").items(): sub(k,s)
text("b_drag","Shoot the crystals on the towers first, because they heal it. The reward is an elytra, which is the one part of the jetpack a factory cannot make.")
text("co_ring","Put a Collider Desk down and click it to choose how big the ring will be. A blue outline shows where it goes. Hold a part, aim at the outline and click: each one fills a slot, three blocks long and three thick. The desk needs a Grade A Chip from the Clean Bench.","A ring needs a Bending Magnet in every quarter, an Injector, a Detector, a Cryo Pump and a few Accelerator Cavities. Beam Pipe fills the gaps, and sneaking puts up eight at a time. If something is wrong the desk lists it. Click the line and a red light shows you where.","It throws two very small things at each other and sorts through what falls out. The planning application called it a bicycle shed.")
text("co_hall","The Detector takes up three slots of the ring. It wants 40 Tracker Shells and 80 Iron Yokes.","Click it with a stack of either in your hand and it helps itself to as many as it needs. Click it with an empty hand to see what is missing. When it is whole it closes, and it only opens again when there is something to see.")
text("co_cold","Magnets stop working when they warm up, so a ring needs Cryo Pumps. They drink ice, Coolant Cells, cooling fluid or liquid oxygen. The desk shows heat on the left and cooling on the right. Keep the right one bigger.","If a pump runs dry, the desk beeps for five seconds and then the beam leaves through a wall. One part gets scorched, and a wrench fixes it.")
E["co_big"]["desc"][0]="A tight bend costs the beam energy, and a big ring bends less. Four times the ring gives double the beam, and so does four times the cavities, but only one of those makes your lights go dim."
text("co_strange","It takes 150 TeV on Medium and an antimatter pellet a go, and about four goes in ten give you a lump. A second detector on the same ring doubles your chances.","On Medium, one lump turns 16 osmium into four antimatter pellets.")

# ---- pay: nothing prints tokens, and late quests pay in the next step's parts
for k,n in(("k_plastic",4),("k_steel",3),("k_pm",4)): pay(k,f"{n} bottledsun:works_token")
pay("am_cas","6 mekanism:pellet_polonium","10 bottledsun:works_token"); pay("sw_beam","8 dysoncubeproject:beam_package"); pay("sw_sail","8 dysoncubeproject:solar_sail_package")
pay("sw_gun","1 bottledsun:answer_book","1 mekanism:pellet_antimatter","xp 500"); pay("d_alloy","4 bottledsun:benthium_ingot","6 bottledsun:works_token"); pay("o10","40 bottledsun:works_token","xp 500")
rep("core8","One per run, and you only need &bone&r.","One per run. You need &bone&r now and another for the last chapter, so keep your spare Seal VII.")

# ---- round 2: a new player's first evening
add("nether","With Combat off there are no Blazes. Bring home glowstone, magma blocks and lava. Two glowstone dust, a magma block and a splash of lava in a mixer make &bblaze powder&r. Craft the empty burner with one powder, a magma block and a gold ingot.")
add("blast","Steel comes out of the output block as a &bliquid&r, and so does &bslag&r. Pump the steel into &bCasting Basins&r, which make 6 ingots a minute each. Send the slag to basins of its own or a big tank, because the furnace stops when either one backs up. A &bSmart Fluid Pipe&r on each branch keeps them apart.")
rep("steelq","so put a belt on the furnace and leave it running.","so put a funnel and a belt on the casting basins and leave it running.")
rep("keys","&bCtrl Z&r undo a build","&bCmd Z&r undo a build (Ctrl Z on Windows)")
rep("wheel","is a cheap upgrade, and it looks right on the side of a cottage.","makes twice the power but turns at half the speed, so it needs one more pair of cogs. It looks right on the side of a cottage.")
rep("vibe","runs it off your water wheel.","runs it off your water wheel, through an &bEnergy Acceptor&r on the network.")
rep("p_alt","which is how you power AE2 without coal.","which is how you power AE2 without coal. Wire it to an &bEnergy Acceptor&r on the network.")
rep("t_bin","a circuit board 40","a circuit board 20")
rep("n0","See &cThe War Room&r.","&cThe War Room&r book covers it, and opens after the Brass Core.")
add("fireclay","That is 128 bricks. Blow a fan through lava at a belt or a pile of them and it bakes whole stacks at once.")

# ---- round 2: the long lines and the end
rep("l_f_faster","no superheat, and a boule in half the time. Add a &bTrinity Frit&r as well and 648 mB makes 2 boules.","ordinary heat is enough, and one boule in five comes out double. Add a &bTrinity Frit&r as well and every second one does.")
rep("l_f_faster","three times as fast as acid.","three times as fast as acid, and leaves a copper nugget to filter out.")
rep("l_f_faster","Get it with an Extractor on a Smoker Field and bring it home in tanks.","Put a drill in an Extractor on a Smoker Field, and carry it home in a Mekanism &bBasic Fluid Tank&r, which stays full when you pick it up.")
add("alu","It also makes &bcarbon dioxide&r. Pump that into an &bexhaust&r, or the vat stops after eight batches.")
add("l_c_arc","Bauxite gives off carbon dioxide in here too, so it needs a pump and an &bexhaust&r.")
add("l_n_lazy","Nodules shed copper nuggets as they crush. Filter them out, or they fill up the mixer.")
add("l_f_boule","Half the boules leave a silicon ingot as well. Give it its own funnel, or it ends up in the etching vat.")
add("l_f_mud","The first vat leaves a &bcement&r every batch. Take it out, or the vat stops at 64.")
add("l_n_noble","Nitrate is the hungry part: a full line eats about 36 dirt a minute. An Extractor on a &bBad Air Pocket&r in the Underworks gives it for nothing.")
add("d_nod","The finder names the nearest field, which is often in a trench. Keep swimming: a shallow one is usually within 350 blocks.")
dsl.Q("s_foil","Shop: Council Foil","20 tokens",["The Parish Council bought it for the bunting and then read your letters. 32 packages of sails and 12 of beams, about 1% of the swarm on Medium."],["!20 bottledsun:works_token"],["32 dysoncubeproject:solar_sail_package","12 dysoncubeproject:beam_package"],[],repeat=True,tier=12)
E["s_foil"]=CH[-1]["q"][-1]; move("s_foil","contract","t_hatch","sw_gun")
add("sw_gun","The guns only fire while their chunks are loaded. Give them, and the lines that feed them, a &bchunk loader&r before you leave the Overworld.")
add("ld_uplink","It stops when its chunk is not loaded, so give the uplink and the lines that feed it a &bchunk loader&r.")
add("o9","While it fills, find the notes from Revisions Three, Five and Seven. Seven is in orbit, and if you have never built a rocket that is the longest job in the next chapter.")
add("sw_25","&aYours for good:&r the swarm holds you up, so you can fly in every world it reaches.")
add("sw_50","At 75 percent something drops out of it. The next chapter is built round that, so you can make the parts while the last sails go up.")
deps("ld_heart","sw_50"); rep("ld_heart","A full swarm has a pulse, apparently.","At three quarters, a swarm has a pulse.")
rep("ld_gate","and now you have enough power to hold the door open.","and a full swarm has the power to hold the door open.")
deps("ld_arrive","ld_gate","sw_100")
add("order7","A &bGrade A Chip&r counts as a processor here.")
add("order8","Any &bGrade A&r or &bGrade B Chip&r counts as a basic circuit here.")
add("w_nuke","A computer in a 1983 film worked out that the only way to win this is not to play, and suggested chess.")

# ---- round 3: Easy, and Combat off
deps("am_pel","am_sps","co_first"); deps("co_anti","co_first")
rep("co_anti","This needs 100 TeV on Medium (120 on Hard, 140 on Impossible)","This needs 80 TeV on Easy, 100 on Medium, 120 on Hard and 140 on Impossible,")
rep("ignite","&cguns loaded&r.","&cguns loaded&r (not with Combat off).")
rep("ignite","Three waves. Keep it burning.","Three waves. With Combat off, the valley comes out to watch instead. Keep it burning.")
rep("bottle","Then get back on the wall.","Then get back on the wall, if you have Combat on.")
rep("core1","and they are not here to work.","and they are not here to work. With Combat off, nobody comes.")
rep("core2","and the &cWar Room&r book covers what to do.","and the &cWar Room&r book covers what to do. With Combat off they are empty buildings, and the Council pays you to knock them down.")
add("n0","With Combat off nobody visits. Smog then only spoils the Clean Bench, but the Council pays a few tokens for every morning with a clear sky.")
rep("n_mask","makes you weak.","makes you weak. On Easy it does not.")
rep("u_up","Mars is the cautious first choice and Venus is the greedy one.","Mars is the cautious first choice and Venus is the greedy one. With Combat off, Mars does nothing, so go to Venus.")
add("l_start","&aOn Easy&r a heated mixer skips whole steps. Rutile and coke dust make titanium. Four Noble Sand and 250 mB of acid make platinum and benthium. Four Rare Mud and 250 mB of acid make gallium and didymium. Eight wafers, a gallium and 400 mB of acid make Doped Wafers. Tiles have one too, in a heated press: 2 slag, 2 fireclay and a Cinder.")
rep("l_f_mud","smelting bauxite powder with fluoride.","smelting bauxite powder with fluoride. On Easy that vat gives Rare Mud straight away.")
rep("sw_beam","On Medium the whole swarm takes 4,000 beams.","On Medium the whole swarm takes 4,000 beams, and on Easy half that.")

# ---- 2.1: playtest round of 1 January
deps("ultimine","welcome"); deps("network","charger"); E["presses"]["opt"]=True
pay("charger",*E["charger"]["rewards"],"4 ae2:silicon"); pay("presses","4 ae2:silicon"); pay("certus",*E["certus"]["rewards"],"8 minecraft:amethyst_shard")
pay("iron",*E["iron"]["rewards"],"create_power_loader:andesite_chunk_loader")
E["am_cas"]["tasks"]=["60 mekanism:sps_casing"]
# a reward should help with the next quest, not finish it before you have read it
E["wheel"]["tasks"]=[("adv","create:water_wheel","Make a water wheel turn")]; E["belts"]["tasks"]=[("adv","create:belt","Place a belt")]
for k,i in dict(howto="ftbquests:book",jei="minecraft:crafting_table",mac="minecraft:snow_block",music="minecraft:jukebox",keys="minecraft:oak_button",calm="minecraft:white_bed",wheel="create:water_wheel",belts="create:belt_connector").items(): E[k]["icon"]=i
for k in("l0","pt0","b0","p0"): deps(k,"order1")   # seven new books at once is a lot
pay("casing","8 create:shaft","8 create:cogwheel","2 create:large_cogwheel"); pay("sheets","24 minecraft:dried_kelp","16 minecraft:iron_ingot"); E["loader"]["tasks"]=["2 create_power_loader:andesite_chunk_loader"]
deps("l_t_lazy","l_start","c11"); deps("n_start","l_f_bench","laser"); deps("k0","belts")

E["trit"]["tasks"]=[("check","Tritium's coming out")]; E["trit"]["icon"]="mekanism:solar_neutron_activator"   # the oxidizer was already in your pocket from chapter 8

pay("pumpjack","72 tfmg:steel_fluid_tank","16 create:fluid_pipe","2 create:mechanical_pump")

# ---- the small steps, structure and words together, live in book/steps/*.txt
import ch_steps; ch_steps.load(E)

# ---- every other word a player reads in the book lives in book/text/*.txt
import glob,os
_seen=set(ch_steps.STEPS); _q=_c=None
for _f in sorted(glob.glob(os.path.join(os.path.dirname(os.path.abspath(__file__)),"text","*.txt"))):
    for _l in open(_f,encoding="utf-8").read().split("\n"):
        if _l.startswith("=== "): _k,_t,_s=_l[4:].split(" | "); _c=[c for c in CH if c["key"]==_k][0]; _c["title"],_c["sub"]=_t,_s
        elif _l.startswith("--- "):
            _k,_t,_s=[x.strip() for x in _l[4:].split("|",2)]; _q=E[_k]; assert _k not in _seen,_k; _seen.add(_k)
            assert _q in _c["q"],(_k,_c["key"]); _q["title"],_q["sub"],_q["desc"]=_t,_s,[]
        elif _l.startswith("@ "):
            _i=[i for i,t in enumerate(_q["tasks"]) if isinstance(t,tuple) and t[0] in("check","adv")][0]; _o=_q["tasks"][_i]
            _q["tasks"]=list(_q["tasks"]); _q["tasks"][_i]=(_o[0],_l[2:]) if _o[0]=="check" else (_o[0],_o[1],_l[2:])
        elif _l.strip(): _q["desc"].append(_l)
_all={q["key"] for c in CH for q in c["q"]}; assert _seen==_all,_seen^_all
