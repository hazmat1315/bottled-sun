"""Downloads the exact mod files listed in mods.json into mods/, plus CC: Tweaked into overrides/mods/. Run this first."""
import hashlib, json, os, sys, urllib.request
from concurrent.futures import ThreadPoolExecutor
os.chdir(os.path.dirname(os.path.abspath(__file__)))
UA = {"User-Agent": "bottled-sun-pack"}
CC = ("overrides/mods/cc-tweaked-1.21.1-forge-1.123.1.jar", "https://cdn.modrinth.com/data/gu7yAYhd/versions/vNI1YrHg/cc-tweaked-1.21.1-forge-1.123.1.jar", "c7be9fcfac74a7856048a5bcdecbec3ed04eca3b11dc7bd9f22596f58d465f9845309bb4e9ab42cbb374e20b3fea051c8f45b027c61d0f79287588204d59c3ad")
def get(url, path):
    with urllib.request.urlopen(urllib.request.Request(url, headers=UA), timeout=120) as r: data = r.read()
    os.makedirs(os.path.dirname(path), exist_ok=True); open(path, "wb").write(data)
def one(m):
    p = "mods/" + m["name"]
    for _ in range(3):
        if os.path.exists(p) and os.path.getsize(p) == m["size"]: return None
        try: get(m["url"], p)
        except Exception as e: err = e
    return None if os.path.exists(p) and os.path.getsize(p) == m["size"] else m["name"]
with ThreadPoolExecutor(4) as ex: bad = [b for b in ex.map(one, json.load(open("mods.json"))) if b]
if not os.path.exists(CC[0]): get(CC[1], CC[0])
if hashlib.sha512(open(CC[0], "rb").read()).hexdigest() != CC[2]: bad.append("CC: Tweaked (checksum does not match)")
print("Failed: " + ", ".join(bad) if bad else "All mods downloaded."); sys.exit(bool(bad))
