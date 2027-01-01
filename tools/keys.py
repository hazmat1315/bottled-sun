"""default controls for a MacBook keyboard: no number pad, no middle button needed, one job per key unless the thing in your hands decides"""
import json,collections
K=json.load(open("data/keys.json"))["keys"]; P="key.keyboard."; N=P+"unknown"
S={}
def b(name,key,mod=""): S[name]=((P+key) if key else N,mod)
# everyday
b("key.ftbquests.quests","l"); b("key.advancements",""); b("key.socialInteractions",""); b("key.corpse.death_history","u","ALT")
b("key.sophisticatedbackpacks.inventory_interaction","b","CONTROL"); b("gui.xaero_new_waypoint","n","ALT"); b("gui.xaero_waypoints_key","u"); b("gui.xaero_minimap_settings",""); b("gui.xaero_enlarge_map",""); b("gui.xaero_instant_waypoint",""); b("gui.xaero_open_settings",""); b("gui.xaero_quick_confirm","")
b("key.ae2.wireless_terminal","o"); b("key.curios.open.desc","e","ALT"); b("supplementaries.keybind.quiver","q","ALT")
b("create_mobile_packages.keyinfo.open_portable_stock_ticker","p"); b("create_mobile_packages.keyinfo.open_player_networks_screen","p","ALT"); b("rechiseled.keys.open_chisel","c","ALT")
# mining and building
b("ftbultimine.change_shape.next",""); b("ftbultimine.change_shape.prev",""); b("key.effortlessbuilding.open_radial_menu","backslash"); b("key.effortlessbuilding.open_modifiers_screen","backslash","ALT")
b("key.effortlessbuilding.undo.desc","z","CONTROL"); b("key.effortlessbuilding.redo.desc","y","CONTROL"); b("key.effortlessbuilding.anchor","comma"); b("key.constructionstick.undo",""); b("key.constructionstick.open_gui","period")
# guns: both gun mods answer to the same keys, only the one in your hand listens
b("key.ntgl.inspect","h"); b("key.ntgl.fire_select","g"); b("key.ntgl.unload","r","ALT"); b("key.ntgl.ammo_select","y"); b("key.ntgl.key_tips",""); b("key.ntgl.leave",""); b("key.tacz.zoom.desc","x"); b("key.tacz.interact.desc","i"); b("key.tacz.open_config.desc","")
b("keybinds.combat_roll.roll","z"); b("key.tacz.refit.desc","semicolon"); b("key.ntgl.attachments","semicolon")   # dodge sits under the left hand, attachments can wait
# flying and driving
b("key.jetpack.toggle_active.description","j"); b("key.jetpack.toggle_hover.description","k"); b("key.immersive_aircraft.boost","left.control"); b("key.immersive_aircraft.dismount","j","ALT"); b("key.immersive_aircraft.mouse_control","m","ALT")
b("tfmg.keyinfo.transmission_shift_up","right.bracket"); b("tfmg.keyinfo.transmission_shift_down","left.bracket"); b("tfmg.keyinfo.custom_button","i","ALT")
b("key.createvehiclepath.cycle_mode","v")   # M is the map
# Mekanism suit: Option plus a letter
b("key.mekanism.head_mode","v","ALT"); b("key.mekanism.chest_mode","g","ALT"); b("key.mekanism.legs_mode","h","ALT"); b("key.mekanism.feet_mode","b","ALT"); b("key.mekanism.key_hud",""); b("key.mekanism.module_tweaker","k","ALT")
# never needed, and all of them fought over good keys
for n in("iris.keybind.reload","iris.keybind.toggleShaders","iris.keybind.shaderPackSelection","key.kubejs.kubedex","placebo.toggleWings","placebo.toggleTrails","key.jade.config","key.jade.show_overlay","key.jade.toggle_liquid","key.jade.show_recipes","key.jade.show_uses","key.jade.narrate","key.saveToolbarActivator","key.loadToolbarActivator","key.ftbfiltersystem.get_or_filter_hotbar","key.ftbfiltersystem.get_or_filter_inv"): b(n,"")
names={k[0] for k in K}
for n in S: assert n in names,n
out=[]; R={}
for k in K:
    key,mod=S.get(k[0],(k[1],"" if k[2]=="NONE" else k[2])); R[k[0]]=(key,mod,k); out.append(f"key_{k[0]}:{key}:{mod or 'NONE'}")
open("overrides/config/defaultoptions/keybindings.txt","w").write("\n".join(out)+"\n")
# what still overlaps while playing (menus have their own keys and do not count)
G=collections.defaultdict(list)
for n,(key,mod,k) in R.items():
    if key==N or "GUI" in k[3] or k[3].startswith("net.p3pp"): continue
    G[(key,mod)].append(k[5]+" ["+k[6][:18]+"]")
for g,v in sorted(G.items()):
    if len(v)>1: print(g[0].replace(P,""),g[1],"|","; ".join(v))
