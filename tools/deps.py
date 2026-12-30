import zipfile,tomllib,glob,io,re
have={};need=[]
def scan(z,name):
    for m in ("META-INF/neoforge.mods.toml",):
        if m in z.namelist():
            t=z.read(m).decode("utf8","replace")
            try: d=tomllib.loads(t)
            except Exception as e: print("toml",name,e); continue
            for x in d.get("mods",[]): have[x["modId"]]=(x.get("version"),name)
            for k,v in d.get("dependencies",{}).items():
                for q in v:
                    if q.get("type","required")!="optional" : need.append((k,q["modId"],q.get("type","required"),q.get("versionRange"),q.get("side")))
    for n in z.namelist():
        if n.startswith("META-INF/jarjar/") and n.endswith(".jar"):
            try: scan(zipfile.ZipFile(io.BytesIO(z.read(n))),name+"!"+n.split("/")[-1])
            except Exception as e: pass
for f in glob.glob("mods/*.jar"): scan(zipfile.ZipFile(f),f[5:])
for n in need:
    if n[1] in("minecraft","neoforge"): 
        if n[1]=="neoforge" and n[3] and "21.1.2" in n[3]: print(n)
        continue
    if n[2]=="required" and n[1] not in have: print("MISSING",n)
    if n[2]=="incompatible" and n[1] in have: print("INCOMPAT",n)
print(len(have))
