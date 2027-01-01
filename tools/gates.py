"""For each gate item: withhold it, and see whether anything from later chapters is still reachable. Then check nothing is stuck."""
import solver as S,sys,json
CORES=["andesite_core","brass_core","deep_core","pressure_core","logic_core","fissile_core","critical_core","plasma_core"]
C=lambda n:"bottledsun:"+CORES[n-1]
# signature items for each chapter: must be locked until the previous chapter's core exists
SIG={2:["createpropulsion:solid_burner","createpropulsion:stirling_engine","aeroworks:joystick","aeroworks:control_desk","aeroworks:gyroscope","bottledsun:seal_1","create:brass_ingot","create:brass_casing","create:precision_mechanism","create:blaze_burner","create:deployer","ae2:drive","ae2:terminal","ae2:inscriber","create:mechanical_arm","simulated:red_portable_engine","aeronautics:propeller_bearing","createvehiclepath:path_planner","createvehiclepath:vehicle_station","createvehiclepath:cargo_hatch_interface","create_high_seas:boat_engine"],
3:["bottledsun:seal_2","createoreexcavation:drilling_machine","bottledsun:core_sample","create:steam_engine","createdieselgenerators:diesel_engine","offroad:borehead_bearing"],
4:["create_submarine:electrolyzer","create_submarine:barometer","bottledsun:hull_plating","bottledsun:hull_glass","createpropulsion:solid_fuel_thruster","createpropulsion:single_rcs_thruster","createpropulsion:liquid_burner","bottledsun:seal_3","tfmg:coke_oven","tfmg:coal_coke","mekanism:ingot_steel","sta:steel_sheet","tfmg:steel_mechanism","tfmg:heavy_machinery_casing","tacz:gun_smith_table","ballistix:ciwsturret","ballistix:missiletier1","cgs:revolver","sta:steel_casing","sta:reinforced_tank","createbigcannons:nethersteel_ingot","createdieselgenerators:huge_diesel_engine","aeronautics:gyroscopic_propeller_bearing"],
5:["create_submarine:ballast_tank","create_submarine:oxygene_diffuser","create_submarine:submarine_propeller","create_submarine:sonar","create_submarine:water_thruster","create_submarine:decompression_chamber","bottledsun:dive_bell","createpropulsion:thruster","createpropulsion:liquid_vector_thruster","createpropulsion:coral_generator","bottledsun:seal_4","fluid:createdieselgenerators:gasoline","fluid:tfmg:gasoline","tfmg:plastic_sheet","tfmg:circuit_board"],
6:["createpropulsion:ion_thruster","createpropulsion:vector_thruster","bottledsun:seal_5","ae2:crafting_unit","ae2:molecular_assembler","ae2:pattern_encoding_terminal","sta:basic_centrifuge","sta:uranium_hexafluoride","sta:uranium_oxide_powder","sta:fuel_pellet","sta:fuel_rod","sta:nuclear_waste","ballistix:launchercontrolpaneltier1","ballistix:launchercontrolpaneltier2","ballistix:launchercontrolpaneltier3","ballistix:laserturret","ballistix:railgunturret","ae2wtlib:wireless_pattern_encoding_terminal","northstar:rocket_controls","special:orbit","bottledsun:helium3"],
7:["bottledsun:seal_6","sta:steel_vat","sta:control_rod","sta:pressuriser","special:sta_reactor","bottledsun:cherenkov_crystal"],
8:["createpropulsion:vector_core","bottledsun:seal_7","mekanism:metallurgic_infuser","mekanism:steel_casing","mekanism:basic_control_circuit","mekanism:alloy_infused","mekanism:enrichment_chamber","mekanism:crusher","mekanismgenerators:heat_generator","mekanismgenerators:wind_generator","mekanismgenerators:solar_generator","mekanism:digital_miner","mekanism:atomic_disassembler","mekanism:jetpack","ballistix:nuclear","sta:nuclear_bomb_small","sta:nuclear_bomb_medium","sta:nuclear_bomb_large","mekanism:laser","mekanism:pellet_polonium","mekanism:electrolytic_separator","fluid:aeronautics:levitite_blend"],
9:["bottledsun:seal_8","mekanismgenerators:fusion_reactor_controller","special:fusion","bottledsun:bottled_sun"],
10:["mekanism:sps_casing","bottledsun:seal_9","mekanism:pellet_antimatter","haldencollider:strange_matter"],
11:["bottledsun:crater_gate","bottledsun:crater_glass","bottledsun:notes_8","bottledsun:rev10_plan"],
12:["bottledsun:seal_10","dysoncubeproject:em_railejector_controller","dysoncubeproject:ray_receiver_controller"],
13:["bottledsun:star_gate","bottledsun:bottled_star"]}
HOLD={10:"bottledsun:bottled_sun",11:"bottledsun:seal_9",12:"bottledsun:rev10_plan",13:"special:swarm"}
RC=S.build(S.R)+S.extra(); b,n,e=S.sources()
bad=0
full,why,order=S.solve(RC,b,n,e)
for ch in range(2,10):
    have,w,o=S.solve(RC,b,n,e,block=[C(ch-1)])
    leaks=[x for c in range(ch,10) for x in SIG[c] if x in have]
    leakc=[C(k) for k in range(ch,9) if C(k) in have]
    print(f"chapter {ch}: withhold {CORES[ch-2]:14s} -> {len(have)} reachable;","LEAKS "+str(leaks+leakc) if leaks or leakc else "sealed")
    bad+=len(leaks+leakc)
    if ch<9:
        # solvable: core ch reachable without core ch+1..; signature items of this chapter reachable when only the NEXT core is withheld
        hv,_,_=S.solve(RC,b,n,e,block=[C(ch)])
        st=[x for x in SIG[ch] if x not in hv and x in S.ITEMS|{y for y in SIG[ch] if ":" in y}]
        prod=[r for r in RC if C(ch) in r[2]]
        ok=any(all(q&hv for q in r[1]) for r in prod)
        if st: print("    STUCK before core:",st); 
        if not ok: print("    CORE NOT CRAFTABLE",C(ch)); bad+=1
for ch,hold in HOLD.items():
    have,w,o=S.solve(RC,b,n,e,block=[hold,"bottledsun:swarm_heart"] if ch==13 else [hold])
    leaks=[x for c in range(ch,14) for x in SIG[c] if x in have]
    print(f"chapter {ch}: withhold {hold:26s} -> {len(have)} reachable;","LEAKS "+str(leaks) if leaks else "sealed"); bad+=len(leaks)
SIG={c:[x for x in v if x in S.ITEMS or x.startswith(("special","fluid","chem"))] for c,v in SIG.items()}
print("all signatures reachable at the end:",[x for c in SIG for x in SIG[c] if x not in full] or "yes"); print("total reachable",len(full),"problems",bad)
print("unmodelled:",S.UNK)
T10={ch:sorted(S.solve(RC,b,n,e,block=[h,"bottledsun:swarm_heart"] if ch==13 else [h])[0]) for ch,h in HOLD.items()}
json.dump({ch:sorted(S.solve(RC,b,n,e,block=[C(ch)])[0]) for ch in range(1,9)}|{9:T10[10],10:T10[11],11:T10[12],12:T10[13],13:sorted(full)},open("data/tiers.json","w"))
if "-p" in sys.argv:
    k=int(sys.argv[2]); have,w,o=S.solve(RC,b,n,e,block=[C(k-1)])
    for x in sys.argv[3:]: S.path(x,w,RC,o,5)
