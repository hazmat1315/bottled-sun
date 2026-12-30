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
deps("sw_gun","o10","sw_beam","sw_sail","am_pel","o_start")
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
add("core5","Two books open here. &bUpwards&r is rockets, and &bThe Long Lines&r is where nodules, slag and sand turn into better metals and chips.")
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
    ld_6="you set the time with &b/stars dawn&r, noon, dusk or midnight.",ld_7="you fly in the Long Dark, and &b/stars go&r takes you to any sun.",ld_8="once in ten minutes, dying does not take.").items(): add(k,"&aYours for good:&r "+l)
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
add("w_nuke","It needs a &btier 3 missile&r on a &btier 3 platform&r. An old computer once worked out that the best way to win this is to go and play chess.")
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
    co_hall="Forty shells, eighty yokes",co_cold="Minus 271, give or take",co_big="Four corners and no wiggles",co_strange="Keep it off the carpet").items(): sub(k,s)
text("b_drag","Shoot the crystals on the towers first, because they heal it. The reward is an elytra, which is the one part of the jetpack a factory cannot make.")
text("co_ring","Build a loop of Beam Pipe, any size from 20 blocks to 400. Put a Bending Magnet in each corner and a Collider Desk where you would like to sit. The desk needs a Grade A Chip from the Clean Bench.","If the ring is wrong, the desk lists what and where. Click a line and a red light shows you the block.","It throws two very small things at each other and sorts through what falls out. The planning application called it a bicycle shed.")
text("co_hall","The Detector goes in a straight, with two plain pipes on each side and two blocks of air underneath. It wants 40 Tracker Shells and 80 Iron Yokes round it.","Hold either one and click the Detector, or any part of the hall. It puts them in place eight at a time, so there is no need to count.")
text("co_cold","Magnets stop working when they warm up, so a ring needs Cryo Pumps. They drink ice, Coolant Cells, cooling fluid or liquid oxygen. The desk shows heat on the left and cooling on the right. Keep the right one bigger.","If a pump runs dry, the desk beeps for five seconds and then the beam leaves through a wall. One part gets scorched, and a wrench fixes it.")
E["co_big"]["desc"][0]="Every corner costs the beam energy, and tight corners cost more, so build long straights and only four corners. Four times the ring gives double the beam, and so does four times the cavities."
text("co_strange","It takes 150 TeV on Medium and an antimatter pellet a go, and about four goes in ten give you a lump. A second detector on the same ring doubles your chances.","One lump turns 16 osmium into four antimatter pellets.")

# ---- pay: nothing prints tokens, and late quests pay in the next step's parts
for k,n in(("k_plastic",4),("k_steel",3),("k_pm",4)): pay(k,f"{n} bottledsun:works_token")
pay("am_cas","6 mekanism:pellet_polonium","10 bottledsun:works_token"); pay("sw_beam","8 dysoncubeproject:beam_package"); pay("sw_sail","8 dysoncubeproject:solar_sail_package")
pay("sw_gun","1 bottledsun:answer_book","1 mekanism:pellet_antimatter","xp 500"); pay("d_alloy","4 bottledsun:benthium_ingot","6 bottledsun:works_token"); pay("o10","40 bottledsun:works_token","xp 500")
rep("core8","One per run, and you only need &bone&r.","One per run. You need &bone&r now and another for the last chapter, so keep your spare Seal VII.")
