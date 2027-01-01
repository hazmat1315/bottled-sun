"""Airships and Cars (Create Aeronautics): a side book of its own, and one optional quest in each main chapter it touches.
Structure is here, words are in book/text/5_air.txt"""
import dsl
from dsl import C,Q
A="aeronautics:"; S="simulated:"; O="offroad:"
C("air","Airships and Cars","",A+"adjustable_burner","side",9)
q=lambda k,t,r,d,tier,**f: Q("af_"+k,"","",[],t,r,d,tier=tier,**f)
q("start",[S+"physics_assembler"],[S+"honey_glue","8 minecraft:paper"],["sheets"],1,shape="gear",size=1.5)
q("print",["create:schematic_table"],["3 create:empty_schematic"],["af_start"],1)
q("glue",[S+"honey_glue"],["8 create:andesite_alloy"],["af_start"],1)
q("env",["64 #aeronautics:envelope"],["64 "+A+"white_envelope"],["af_start"],1)
q("burn",[A+"adjustable_burner"],["create:analog_lever","4 minecraft:coal_block"],["af_env"],1)
q("up",[("adv",A+"head_in_the_clouds","Fill a balloon with hot air")],[A+"aviators_goggles","xp 100"],["af_burn","af_glue","af_print"],1,shape="gear",size=1.25,icon=A+"white_envelope")
q("rope",[S+"rope_winch",S+"rope_connector"],["4 "+S+"rope_coupling"],["af_start"],1)
q("eng",["2 "+S+"red_portable_engine"],["8 minecraft:coal_block","2 create:clutch"],["af_up","core1"],2)
q("prop",["2 "+A+"propeller_bearing"],["18 create:white_sail"],["af_eng","+b_bcase"],2)
q("ship",[("adv",A+"in_thrust_we_trust","Spin up a Propeller Bearing")],[S+"white_nameplate","6 bottledsun:works_token","xp 300"],["af_prop"],2,shape="gear",size=1.5,icon=A+"propeller_bearing")
q("keel",[S+"contraption_diagram"],["64 minecraft:stone"],["af_ship"],2)
q("steer",[S+"steering_wheel",S+"swivel_bearing"],["4 "+S+"white_symmetric_sail"],["af_ship"],2)
q("keys",[S+"linked_typewriter"],["4 create:redstone_link"],["af_steer"],2)
q("dock",["2 "+S+"docking_connector",("adv",S+"a_calculated_connection","Dock two Docking Connectors")],["2 create:brass_funnel","4 bottledsun:works_token"],["af_ship"],2)
q("nav",[S+"navigation_table"],["2 create:redstone_link","minecraft:compass"],["af_ship"],2)
q("wheel",["4 "+O+"wheel_mount","4 "+O+"tire"],["2 create:clutch","4 create:shaft"],["af_start"],1)
q("car",[S+"red_portable_engine"],["4 "+O+"large_tire","xp 100"],["af_wheel","core1"],2,icon=O+"large_tire")
V="createvehiclepath:"
q("path",[V+"path_planner"],["minecraft:compass","2 create:andesite_casing"],["af_car"],2)
q("stop",["2 "+V+"vehicle_station"],["minecraft:lead","4 minecraft:paper"],["af_path"],2)
q("auto",[V+"vehicle_schedule",S+"steering_wheel",("check","The car's driving itself between two stations")],["32 minecraft:coal","4 bottledsun:works_token","xp 200"],["af_stop"],2,shape="gear",size=1.25)
q("hatch",["2 "+V+"cargo_hatch_interface",V+"station_redstone_emitter"],["2 create:brass_funnel","2 "+V+"vehicle_station"],["af_auto","+b_bcase"],2)
q("bore",[O+"borehead_bearing","4 "+O+"rockcutting_wheel"],["create:item_vault","4 "+S+"auger_shaft"],["af_car","core2","wheels"],3)
q("heli",[A+"gyroscopic_propeller_bearing"],["16 create:white_sail"],["af_ship","hmc"],4)
q("gun",[A+"mounted_potato_cannon"],["64 minecraft:potato"],["af_ship"],2)
q("lev",[A+"levitite_blend_bucket",("adv",A+"unidentified_floating_object","Set Levitite Blend into Levitite")],["16 minecraft:end_stone","xp 500"],["af_ship","infuser"],8)
q("where",[S+"altitude_sensor"],["xp 200"],["af_ship","core2"],3)
P="createpropulsion:"; W="aeroworks:"
q("sub",[("check","Mine's under water and the inside is dry")],["16 bottledsun:hull_glass","8 minecraft:coal_block","xp 300"],["af_ship","d_air","d_ballast"],5,shape="gear",size=1.25,icon="create_submarine:submarine_propeller")   # the parts are in the Deep's book
q("gyro",[W+"gyroscope"],["2 create:gearbox","create:large_cogwheel"],["af_ship"],2)
q("cargo",[("check","The cargo plane is flying")],["create:item_vault","4 create:redstone_link","xp 300"],["af_gyro","af_wheel"],2,shape="gear",size=1.5,icon="create:item_vault")
q("desk",[W+"control_desk|"+W+"joystick"],["4 create:redstone_link"],["af_cargo"],2)
q("rocket",["4 "+P+"solid_fuel_thruster","2 "+P+"single_rcs_thruster"],["4 minecraft:barrel","32 minecraft:coal"],["af_cargo","hmc"],4)
q("jet",[("check","I took off straight up and landed the same way")],["64 minecraft:coal","6 bottledsun:works_token","xp 500"],["af_rocket"],4,shape="gear",size=1.5,icon=P+"solid_fuel_thruster")
q("fighter",[("check","It has guns on it now")],["64 minecraft:potato","6 bottledsun:works_token"],["af_jet"],4,icon="createbigcannons:cast_iron_autocannon_barrel")
q("thr",["2 "+P+"thruster"],["4 create:fluid_tank","2 "+P+"liquid_vector_thruster"],["af_jet","circuit"],5,shape="gear",size=1.25)
q("ion",["4 "+P+"ion_thruster"],["16 "+P+"cable"],["af_thr","core5"],6)
q("vcore",[P+"vector_core"],["simulated:gyroscopic_mechanism","xp 500"],["af_ion","af_lev"],8)
# ---- one quest in each main chapter that flying is useful for
BY={c["key"]:c for c in dsl.CH}
def main(ch,k,*a,**f):
    dsl.CH.append(dict(key="_t",title="",sub="",icon="",group="main",tier=1,q=[])); Q(k,"","",[],*a,opt=True,**f); BY[ch]["q"]+=dsl.CH.pop()["q"]
main("gears","m_balloon",[S+"physics_assembler"],["32 "+A+"white_envelope"],["sheets"])
main("brass","m_airship",[A+"propeller_bearing"],["16 create:white_sail"],["+b_bcase"])
main("deep","m_bore",[O+"borehead_bearing"],["2 "+O+"rockcutting_wheel"],["driller"])
main("steel","m_heli",[A+"gyroscopic_propeller_bearing"],["8 create:white_sail"],["hmc"])
main("oil","m_tanker",["2 "+S+"docking_connector","4 create:fluid_tank"],["2 create:mechanical_pump","8 create:fluid_pipe"],["pumpjack"])
main("physics","m_lev",[A+"levitite_blend_bucket"],["16 minecraft:end_stone"],["infuser"])
main("brass","m_cargo",[W+"gyroscope"],["16 create:white_sail"],["m_airship"])
main("steel","m_jet",["2 "+P+"solid_fuel_thruster"],["16 minecraft:coal"],["hmc"])
main("oil","m_thr",["2 "+P+"thruster"],["2 create:fluid_tank"],["circuit"])
main("oil","m_laser",["create_optical:optical_source","create_optical:beam_focuser"],["4 create_optical:optical_device","4 create_optical:mirror"],["acid"])
main("yellow","m_ion",[P+"ion_thruster"],["8 "+P+"cable"],["core5"])
# ---- factory parts, in the Moving Things book
L="extra_gauges:"
main("logi","l_jar",["create_factory_logistics:jar_packager","create_factory_logistics:factory_fluid_gauge"],["2 create:fluid_tank"],["l_gauge"])
main("logi","l_gauges",[L+"passive_gauge",L+"overflow_gauge"],["2 "+L+"filter_gauge"],["l_gauge"])
main("logi","l_pattern",["create_pattern_schematics:empty_pattern_schematic"],["2 create:empty_schematic"],["l0"])
