"""Flow charts for the Long Lines (server_scripts/31_long_lines.js), same look as charts.py. Numbers are for Medium.
python3 charts2.py writes textures/gui/lines/{nodule,cinder,trinity,chips,loops}.png and their sizes to charts2.json. It never touches charts.json, because charts.py rewrites that one"""
import json
exec(open("charts.py").read().split("\nS={}")[0])   # the chart() function, colours and fonts
S={}
def C(n,*a,**k): S[n]=chart(n,*a,**k)
C("nodule","The Nodule Line, 16 nodules a minute",{
 "n":(0,0,"i","16 nodules","from the Deep"),"c":(1,0,"m","Crushing wheels","24 fines"),"l":(2,0,"m","Mixer vat, heat 2","4 fines, 500 mB acid"),"q":(3,0,"f","Nodule Liquor","500 mB a batch"),"e":(4,0,"m","Electrode vat","steel, 2 copper"),"ni":(5,0,"o","12 nickel","copper, manganese"),
 "z":(1,1,"m","Lazy: heated mixer","4 fines + coke dust"),"zo":(0,1,"o","A third of it","crush the matte"),"r":(2,1,"i","18 Leach Residue",""),"w":(3,1,"m","Fan over water","3 metals, rare mud"),"s":(4,1,"w","Spent Acid","2,700 mB"),"al":(5,1,"m","Acid loop","89% comes back"),
 "ru":(3,2,"i","14 rutile",""),"ch":(2,2,"m","Superheated mixer","2 rutile, 2 salt, coke"),"rd":(1,2,"m","Heated mixer","3 aluminium nuggets"),"ti":(0,2,"o","14 titanium","and all the salt"),
 "ns":(4,2,"i","7 Noble Sand",""),"d":(5,2,"m","Mixer vat, heat 2","4 sand, Royal Water"),
 "nl":(5,3,"f","Liquor + residue","they part here"),"zn":(4,3,"m","Mixer","500 mB + 1 zinc"),"pt":(3,3,"o","11 platinum","nuggets"),
 "p":(5,4,"m","Superheated press","residue, 50 mB coolant"),"b":(4,4,"o","5 benthium","nuggets")},
 [("n","c"),("c","l"),("l","q"),("q","e"),("e","ni"),("c","z"),("z","zo"),("l","r"),("r","w"),("e","s"),("s","al"),("w","ru"),("ru","ch"),("ch","rd"),("rd","ti"),("w","ns"),("ns","d"),("d","nl"),("nl","zn"),("zn","pt"),("nl","p"),("p","b")],note="Hard: clean the liquor with limesand first")
C("cinder","The Cinder and Slag Line",{
 "m":(0,0,"i","Lost machine","or a Buried Works drill"),"c":(1,0,"m","Crushing wheels","4 scrap each"),"w":(2,0,"m","Fan over water","1 shard from 3 scrap"),"s":(3,0,"i","3 Hotwork Shards",""),"x":(4,0,"m","Superheated mixer","3 steel, 1 Cinder"),"h":(5,0,"f","Hotwork Melt","432 mB, or 576"),
 "z":(1,1,"m","Lazy: heated mixer","4 scrap, steel, Cinder"),"zo":(0,1,"o","Half an ingot","72 mB of melt"),"mn":(3,1,"i","Manganese Dust","optional, for the 576"),"q":(5,1,"m","Mixer","144 mB, 50 coolant"),"i":(4,1,"o","1 Hotwork Steel",""),
 "sl":(0,2,"w","3 slag + 1 Cinder",""),"f":(1,2,"m","Superheated mixer","4 wool, Flue Dust"),"wo":(2,2,"i","2 Slag Wool",""),"p":(3,2,"m","Superheated press","2 fireclay, 100 coolant"),"t":(4,2,"o","2 Refractory Tiles",""),"v":(5,2,"o","Fireproof vats","tiles, steel vat, Hotwork"),
 "ms":(0,3,"f","Molten slag","250 mB"),"sp":(1,3,"m","Centrifuge vat","2 wool, no heat")},
 [("m","c"),("c","w"),("w","s"),("s","x"),("mn","x"),("x","h"),("h","q"),("q","i"),("c","z"),("z","zo"),("sl","f"),("f","wo"),("wo","p"),("p","t"),("t","v"),("ms","sp"),("sp","wo")],note="no coolant? a casting basin works two times in three")
C("trinity","The Trinity Line",{
 "g":(0,0,"i","Crater Glass",""),"c1":(1,0,"m","Crushing wheels","2 frit each"),"a":(2,0,"m","3x3 arc vat","3 frit + 1 copper"),"t":(3,0,"f","Trinity Melt","750 mB"),"gr":(4,0,"m","Electrode vat","250 melt, 100 coolant"),"q":(5,0,"o","Quasicrystal","one per seed"),
 "r":(0,1,"i","Crater Rock",""),"c2":(1,1,"m","Crushing wheels","1 or 2 grit each"),"gt":(2,1,"i","Shocked Grit",""),"s":(3,1,"m","Spout","100 mB of melt"),"sd":(4,1,"i","Seed",""),"p":(5,1,"m","Heated press","platinum, 2 plastic"),
 "z":(2,2,"m","Lazy: superheated","4 frit, 2 grit, copper"),"zo":(3,2,"o","1 quasicrystal","for twice the glass"),"f":(5,2,"o","24 Mirror Film","15 with osmium")},
 [("g","c1"),("c1","a"),("a","t"),("t","gr"),("gr","q"),("r","c2"),("c2","gt"),("gt","s"),("t","s"),("s","sd"),("sd","gr"),("q","p"),("p","f"),("gt","z"),("z","zo")],note="a crystal also turns into Exotic Matter with 10 mB of antimatter")
C("chips","The Chip Fab, one boule",{
 "si":(0,0,"f","Liquid silicon","432 mB, 11 quartz"),"b":(1,0,"m","Superheated press","+ 1 redstone"),"bo":(2,0,"i","Silicon Boule",""),"sw":(3,0,"m","Mechanical saw",""),"w":(4,0,"i","8 wafers",""),"e":(5,0,"m","Mixer vat","4 wafers, 200 mB acid"),
 "ew":(5,1,"i","8 etched wafers",""),"dp":(4,1,"m","Heated mixer","8 wafers, 1 gallium"),"dw":(3,1,"i","8 Doped Wafers",""),"cb":(2,1,"m","Clean Bench","on a barrel"),"c":(1,1,"i","32 chips","19 of them grade A"),"o":(0,1,"o","47 circuit boards",""),
 "ga":(4,2,"i","2 gallium","or Flue Dust"),"sp":(5,2,"m","Centrifuge vat","100 mB kerosene"),"z":(3,2,"m","Lazy: saw them","3 of 32 grade A"),"zo":(2,2,"o","22 circuit boards","and 26 tubes"),
 "bx":(0,3,"i","3 bauxite powder","+ 1 fluoride"),"ar":(1,3,"m","3x3 arc vat","2 aluminium, 1 red mud"),"rd":(2,3,"m","Heated mixer","4 red mud + coke dust"),"rm":(3,3,"i","Rare Mud","also from residue"),"rl":(4,3,"m","Mixer vat, heat 2","4 mud, 250 mB acid"),"rq":(5,3,"f","Rare Liquor","500 mB")},
 [("si","b"),("b","bo"),("bo","sw"),("sw","w"),("w","e"),("e","ew"),("ew","dp"),("dp","dw"),("dw","cb"),("cb","c"),("c","o"),("dw","z"),("z","zo"),("ga","dp"),("sp","ga"),("rq","sp"),("rl","rq"),("rm","rl"),("rd","rm"),("ar","rd"),("bx","ar")],note="both rare mud vats must be steel")
C("loops","Things that come back",{
 "u":(0,1,"m","Any acid job","leach, etch, split"),"s":(1,0,"w","Spent Acid","500 mB"),"h":(2,0,"m","Heated mixer","+ 1 sulfur dust"),"a":(3,0,"f","Sulfuric acid","450 mB, or 475"),"o":(2,1,"m","Mixer, no heat","+ 100 mB Living Ooze"),"pv":(4,0,"m","Mixer vat, heat 2","3 sulfur, 1,000 water"),"pt":(5,0,"i","Platinum Nugget","95% comes back"),
 "fc":(4,1,"f","Foul Condensate","500 mB"),"fm":(5,1,"m","Heated mixer","250 spent acid, sulfur"),
 "u2":(0,3,"m","Any hot job","quench, tiles, crystals"),"w":(1,2,"f","Warm Coolant","250 mB"),"c":(2,2,"m","Mixer, no heat","ice, snow or water"),"cf":(3,2,"f","Cooling Fluid","240 mB, or 200"),
 "s1":(4,2,"i","2 salt","in with the rutile"),"s2":(5,2,"o","2 salt","out with the titanium"),"k1":(4,3,"f","Kerosene","100 mB to split mud"),"k2":(5,3,"f","Kerosene","90 mB back")},
 [("u","s"),("s","h"),("h","a"),("s","o"),("o","a"),("a","u"),("pt","pv"),("pv","a"),("fc","fm"),("u2","w"),("w","c"),("c","cf"),("cf","u2"),("s1","s2"),("k1","k2")],note="green lines go round again. top up, do not refill")
json.dump(S,open("charts2.json","w")); print(S)
