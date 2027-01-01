import json,os,glob,zipfile,tomllib,shutil
CLIENT={1300292,1001877,394468,447673,511319,455508,448233,686911,630104,949555,335493,1217518,1867567,248787*0,60089,250398,858542,232131*0}
r=json.load(open("mods.json")); os.makedirs("server/mods",exist_ok=True)
for f in glob.glob("server/mods/*"): os.remove(f)
for x in r:
    if x["project"] in CLIENT: continue
    os.link("mods/"+x["name"],"server/mods/"+x["name"])
for f in glob.glob("overrides/mods/*.jar"): os.link(f,"server/mods/"+os.path.basename(f))
print(len(os.listdir("server/mods")))
