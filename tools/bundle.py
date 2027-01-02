"""Packs our own mods from halden/ into one jar, overrides/mods/haldenworks-<version>.jar, so there is one thing to upload. python3 bundle.py"""
import zipfile,json,glob,os,re,tomllib
VERSION="1.1.1"; HERE=os.path.dirname(os.path.abspath(__file__)); ROOT=HERE if os.path.isdir(HERE+"/halden") else os.path.dirname(HERE)
jars=sorted(glob.glob(ROOT+"/halden/halden*.jar")); out=f"{ROOT}/overrides/mods/haldenworks-{VERSION}.jar"; D=(2027,1,2,0,0,0); meta=[]
def put(z,n,b): i=zipfile.ZipInfo(n,D); i.compress_type=zipfile.ZIP_DEFLATED; z.writestr(i,b)
for f in glob.glob(ROOT+"/overrides/mods/haldenworks-*.jar"): os.remove(f)
with zipfile.ZipFile(out,"w") as z:
    put(z,"META-INF/MANIFEST.MF",f"Manifest-Version: 1.0\nImplementation-Title: Halden Works\nImplementation-Version: {VERSION}\n")
    put(z,"META-INF/LICENSE",open(ROOT+"/LICENSE").read())
    put(z,"META-INF/neoforge.mods.toml",f'''modLoader = "lowcodefml"
loaderVersion = "[1,)"
license = "MIT"
issueTrackerURL = "https://github.com/hazmat1315/bottled-sun/issues"

[[mods]]
modId = "haldenworks"
version = "{VERSION}"
displayName = "Halden Works"
authors = "hazmat, with help from Claude"
displayURL = "https://github.com/hazmat1315/bottled-sun"
description = \'\'\'
The machines made for the Bottled Sun modpack, in one file: a particle collider ring, small submarines and space shuttles, a replay of your whole factory, and animated guides.
\'\'\'

[[dependencies.haldenworks]]
modId = "neoforge"
type = "required"
versionRange = "[21.1.200,)"
side = "BOTH"

[[dependencies.haldenworks]]
modId = "minecraft"
type = "required"
versionRange = "[1.21.1]"
side = "BOTH"

[[dependencies.haldenworks]]
modId = "create"
type = "required"
versionRange = "[6.0.8,)"
side = "BOTH"
''')
    for j in jars:
        m=tomllib.loads(zipfile.ZipFile(j).read("META-INF/neoforge.mods.toml").decode())["mods"][0]; n="META-INF/jarjar/"+os.path.basename(j)
        meta.append({"identifier":{"group":"works.halden","artifact":m["modId"]},"version":{"range":f"[{m['version']},)","artifactVersion":m["version"]},"path":n,"isObfuscated":False}); put(z,n,open(j,"rb").read())
    put(z,"META-INF/jarjar/metadata.json",json.dumps({"jars":meta},indent=1))
print("built",os.path.relpath(out,ROOT),[x["identifier"]["artifact"]+" "+x["version"]["artifactVersion"] for x in meta],os.path.getsize(out)//1024,"KB")
