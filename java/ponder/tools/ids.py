#!/usr/bin/env python3
"""ids.py <out>: every block and item the pack has, for the stand-ins in the test world. Also checks that each id our scenes name is real."""
import glob, json, pathlib, re, sys
M = pathlib.Path(__file__).resolve().parent.parent; P = M.parent
REAL = {"minecraft", "neoforge", "create", "voltaic", "ballistix", "dysoncubeproject", "ponder", "titanium", "haldencollider", "mekanism", "mekanismgenerators", "mekanismadditions", "ae2", "guideme", "computercraft", "sophisticatedcore", "sophisticatedstorage", "createaddition"}   # these mods are loaded for real
d = json.loads((P / "server/kubejs/dump_ids.json").read_text()); ids = {"block": set(d["block"]), "item": set(d["item"])}
# our own blocks may be newer than the dump
for f in glob.glob(str(P / "overrides/kubejs/startup_scripts/*.js")):
    for sec in re.split(r"(?=StartupEvents\.registry\()", open(f).read()):
        k = re.match(r"StartupEvents\.registry\('(block|item)'", sec)
        if not k: continue
        new = {"bottledsun:" + m for m in re.findall(r"\b(?:mach|base|bl|deco|bot|part|it|core)\('([a-z0-9_]+[a-z0-9])'", sec)} | {m for m in re.findall(r"create\('(bottledsun:[a-z0-9_]+[a-z0-9])'", sec)}
        ids["item"] |= new
        if k[1] == "block": ids["block"] |= new
# and so may the blocks of our other mods
for f in glob.glob(str(P / "mod*/src/main/resources/assets/*/blockstates/*.json")):
    q = pathlib.Path(f); i = f"{q.parent.parent.name}:{q.stem}"; ids["block"].add(i); ids["item"].add(i)
bad = []
for f in sorted((M / "src/main/java").rglob("*.java")):
    for m in re.finditer(r'"([a-z0-9_]+:[a-z0-9_/]+)(?:\[[^"]*\]|#\d+)?"', f.read_text()):
        if not m[1].startswith("ns:") and m[1] not in ids["block"] and m[1] not in ids["item"]: bad.append(f"{f.name}: {m[1]}")
pathlib.Path(sys.argv[1]).write_text("".join(f"{k} {i}\n" for k in ("block", "item") for i in sorted(ids[k]) if i.split(":")[0] not in REAL))
text = "".join(f.read_text() for f in (M / "src").rglob("*.java"))
if chr(0x2014) in text: bad.append("there is an em dash somewhere")
print("\n".join(["no such block or item:"] + bad) if bad else "every id in the scenes exists"); sys.exit(bool(bad))
