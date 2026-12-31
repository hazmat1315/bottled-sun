#!/usr/bin/env python3
"""Draws the frames that tools/check.sh wrote, so that the scenes can be looked at without the game.
python3 tools/preview.py <dump dir> <out dir> [scene name part]   One contact sheet per scene, one picture per text.
Same camera as Ponder. Block entity models (spinning parts, chests) and particles are not drawn, except the collider's barrel, and blended glass is only roughly right."""
import io, json, math, pathlib, re, sys, zipfile
import numpy as np
import preview_mek as mek
from PIL import Image, ImageDraw, ImageFont
PACK = pathlib.Path(__file__).resolve().parent.parent.parent
JARS = [zipfile.ZipFile(p) for p in [next((PACK / "client/libraries/net/minecraft/client").glob("*/*-extra.jar"))] + [next((PACK / "mods").glob(g)) for g in ("create-1*.jar", "ballistix*.jar", "dysoncube*.jar", "Northstar*.jar", "Mekanism-1*.jar", "MekanismGenerators*.jar", "MekanismAdditions*.jar", "sta-0*.jar", "tfmg*.jar", "createaddition*.jar", "voltaic*.jar", "appliedenergistics2*.jar", "sophisticatedstorage-*.jar", "sophisticatedcore*.jar") if list((PACK / "mods").glob(g))] + sorted((PACK / "overrides/mods").glob("haldencollider-*.jar"))[-1:] + sorted((PACK / "overrides/mods").glob("cc-tweaked-*.jar"))[-1:]]
FILES = {n: z for z in JARS for n in z.namelist() if n.startswith("assets/")}
def raw(path):
    p = PACK / "overrides/kubejs" / path
    if p.exists(): return p.read_bytes()
    z = FILES.get(path); return z.read(path) if z else None
def ns(s, d="minecraft"): return s.split(":") if ":" in s else (d, s)
_t, _m = {}, {}
def tex(name):
    if name not in _t:
        if name.startswith("tint/"): _t[name] = np.array([int(name[5 + i:7 + i], 16) / 255 for i in (0, 2, 4)] + [1], np.float32).reshape(1, 1, 4); return _t[name]
        if name == "light": _t[name] = np.ones((1, 1, 4), np.float32); return _t[name]
        a, b = ns(name); d = raw(f"assets/{a}/textures/{b}.png") or raw(f"assets/{a}/{b}.png")
        if d is None: _t[name] = np.ones((1, 1, 4), np.float32) * np.array([.8, .2, .8, 1], np.float32)
        else:
            im = Image.open(io.BytesIO(d)).convert("RGBA"); w, h = im.size
            if h > w: im = im.crop((0, 0, w, w))
            _t[name] = np.asarray(im).astype(np.float32) / 255
    return _t[name]
def model(name):
    if name in _m: return _m[name]
    a, b = ns(name); d = raw(f"assets/{a}/models/{b}.json"); m = {"textures": {}, "elements": None}
    if d:
        try: j = json.loads(d)
        except ValueError: j = {}
        if "parent" in j and "builtin" not in j["parent"]: p = model(j["parent"]); m = {"textures": dict(p["textures"]), "elements": p["elements"]}
        m["textures"].update({k: v if isinstance(v, str) else v.get("sprite", "") for k, v in j.get("textures", {}).items()})
        if j.get("elements"): m["elements"] = j["elements"]
        if j.get("loader") == "mekanism:energy_cube": m["elements"] = mek.cube(j)
        for k in ("children",):
            for c in j.get(k, {}).values():
                if isinstance(c, dict): q = model(c["parent"]) if "parent" in c else {"textures": {}, "elements": None}; m["elements"] = (m["elements"] or []) + [dict(e, _t={**q["textures"], **c.get("textures", {})}) for e in (c.get("elements") or q["elements"] or [])]
    _m[name] = m; return m
V = {"down": ["WDS", "WDN", "EDN", "EDS"], "up": ["WUN", "WUS", "EUS", "EUN"], "north": ["EUN", "EDN", "WDN", "WUN"], "south": ["WUS", "WDS", "EDS", "EUS"], "west": ["WUN", "WDN", "WDS", "WUS"], "east": ["EUS", "EDS", "EDN", "EUN"]}
def rotm(axis, deg):
    c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg)); return np.array({"x": [[1, 0, 0], [0, c, -s], [0, s, c]], "y": [[c, 0, s], [0, 1, 0], [-s, 0, c]], "z": [[c, -s, 0], [s, c, 0], [0, 0, 1]]}[axis])
def quads(m, x=0, y=0, z=0):
    out = []; R = rotm("y", -y) @ rotm("x", -x) @ rotm("z", -z)
    for e in m["elements"] or []:
        a, b = np.array(e["from"], float), np.array(e["to"], float); T = e.get("_t", m["textures"])
        for d, f in e.get("faces", {}).items():
            P = np.array([[(b if k[0] == "E" else a)[0], (b if k[1] == "U" else a)[1], (b if k[2] == "S" else a)[2]] for k in V[d]], float)
            if e.get("rotation") and "axis" in e["rotation"]: r = e["rotation"]; o = np.array(r["origin"], float); P = (P - o) @ rotm(r["axis"], r["angle"]).T + o
            u = f.get("uv") or {"up": [a[0], a[2], b[0], b[2]], "down": [a[0], 16 - b[2], b[0], 16 - a[2]], "north": [16 - b[0], 16 - b[1], 16 - a[0], 16 - a[1]], "south": [a[0], 16 - b[1], b[0], 16 - a[1]], "west": [a[2], 16 - b[1], b[2], 16 - a[1]], "east": [16 - b[2], 16 - b[1], 16 - a[2], 16 - a[1]]}[d]
            k = f.get("rotation", 0) // 90; UV = []
            for i in range(4): j = (i + k) % 4; UV.append((u[0 if j in (0, 1) else 2] / 16, u[1 if j in (0, 3) else 3] / 16))
            t = f["texture"]
            for _ in range(9):
                if not t.startswith("#"): break
                t = T.get(t[1:], m["textures"].get(t[1:], "missingno"))
            out.append((((P - 8) @ R.T + 8) / 16, np.array(UV), t, d if x == y == z == 0 else None))
    return out
def gun(yaw, pitch):
    """the same turns as EMRailEjectorRender"""
    M = np.eye(4)
    def tr(*v): m = np.eye(4); m[:3, 3] = v; return m
    def ro(ax, d): m = np.eye(4); m[:3, :3] = rotm(ax, d); return m
    around = lambda r, *p: tr(*p) @ r @ tr(*[-v for v in p])
    for m in (tr(0, 2.5, 0), ro("y", -90), tr(1, 0, 0), ro("y", -90), ro("z", 90), around(ro("x", 360 - yaw), 0, .5, .5), around(ro("z", 360 - pitch), 0, .5, .5)): M = M @ m
    return [(P @ M[:3, :3].T + M[:3, 3], u, t, None) for P, u, t, _ in quads(model("dysoncubeproject:block/em_railejector_gun"))]
_b = {}
FULL = re.compile(r"(concrete|snow_block|works_|crust_|sun_|dark_(stone|tile)|sand|deepslate|plating|frame|_wool|casing|quartz|crater_rock|barrel|clay|gravel|dirt|rust_|bottle_light|dead_ember|smoker_vent|ooze_bed|brick)")
def block(s):
    if s in _b: return _b[s]
    if s.startswith("mekpipe:"): _b[s] = mek.pipe(sys.modules[__name__], s); return _b[s]
    n, props = s.split("[")[0], dict(k.split("=") for k in s[s.index("[") + 1:-1].split(",")) if "[" in s else {}
    a, b = ns(n); q = []
    if b == "water": w = {"textures": {"a": "minecraft:block/water_still"}, "elements": [{"from": [0, 0, 0], "to": [16, 14, 16], "faces": {d: {"texture": "#a"} for d in V}}]}; q = quads(w)
    elif n == "create:belt": q = quads({"textures": {"a": "create:block/belt"}, "elements": [{"from": [0, 3, 1] if props["facing"] in ("east", "west") else [1, 3, 0], "to": [16, 13, 15] if props["facing"] in ("east", "west") else [15, 13, 16], "faces": {d: {"texture": "#a"} for d in V}}]})
    elif a == "dysoncubeproject" and "eject" in b: q = quads(model(f"{a}:block/em_railejector_base")) + gun(180, float(props.get("pitch", 55)))
    elif a == "dysoncubeproject":
        for part, dy in (("base", 0), ("plate", 0), ("lens_stands", 0), ("lens", 0)): q += [(P + np.array([0, dy, 0]), u, t, None) for P, u, t, _ in quads(model(f"{a}:block/ray_receiver_{part}"))]
    elif a == "bottledsun" and raw(f"assets/{a}/blockstates/{b}.json") is None:
        base = f"{a}:block/{b}_base"; q = quads(model(base)) if raw(f"assets/{a}/models/block/{b}_base.json") else quads({"textures": {"a": f"{a}:block/{b}"}, "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": {d: {"texture": "#a"} for d in V}}]})
    else:
        d = raw(f"assets/{a}/blockstates/{b}.json"); j = json.loads(d) if d else {}; use = []
        ok = lambda w: any(ok(x) for x in w["OR"]) if "OR" in w else all(ok(x) for x in w["AND"]) if "AND" in w else all(props.get(k) in str(v).split("|") for k, v in w.items())
        for k, v in j.get("variants", {}).items():
            if all(props.get(x.split("=")[0]) == x.split("=")[1] for x in k.split(",") if "=" in x): use.append(v); break
        for part in j.get("multipart", []):
            if "when" not in part or ok(part["when"]): use.append(part["apply"])
        for v in use:
            v = v[0] if isinstance(v, list) else v; q += quads(model(v["model"]), v.get("x", 0), v.get("y", 0), v.get("ae2:z", 0))
    _b[s] = q; return q
W, H, SS = 640, 380, 1.5
NRM = {"down": (0, -1, 0), "up": (0, 1, 0), "north": (0, 0, -1), "south": (0, 0, 1), "west": (-1, 0, 0), "east": (1, 0, 0)}
def draw(s, fr):
    w, h = int(W * SS), int(H * SS); z = np.full((h, w), -1e9, np.float32); c = np.zeros((h, w, 3), np.float32); c[:] = (.13, .14, .18); k = 30 * s["scale"] * SS
    R = rotm("x", -35) @ rotm("y", fr["yaw"]) @ np.diag([1, -1, 1]); T = np.array([-s["size"] / 2 - s["ox"], -1 + s["yoff"], -s["size"] / 2 - s["oz"]])
    pr = lambda P: (lambda Q: np.stack([w / 2 + Q[:, 0] * k, h / 2 + Q[:, 1] * k, Q[:, 2]], 1))((np.asarray(P, float) + T) @ R.T)
    solid = {(round(b[0]), round(b[1]), round(b[2])): b[3] for b in fr["blocks"]}; late = []
    def tri(S, UV, t, sh, glass, tint=(1, 1, 1)):
        x0, x1 = max(0, int(S[:, 0].min())), min(w - 1, int(S[:, 0].max()) + 1); y0, y1 = max(0, int(S[:, 1].min())), min(h - 1, int(S[:, 1].max()) + 1)
        if x1 < x0 or y1 < y0: return
        X, Y = np.meshgrid(np.arange(x0, x1 + 1) + .5, np.arange(y0, y1 + 1) + .5); (ax, ay, az), (bx, by, bz), (cx, cy, cz) = S; D = (by - cy) * (ax - cx) + (cx - bx) * (ay - cy)
        if abs(D) < 1e-9: return
        a = ((by - cy) * (X - cx) + (cx - bx) * (Y - cy)) / D; b = ((cy - ay) * (X - cx) + (ax - cx) * (Y - cy)) / D; g = 1 - a - b; ok = (a >= -1e-6) & (b >= -1e-6) & (g >= -1e-6); Z = a * az + b * bz + g * cz; zz = z[y0:y1 + 1, x0:x1 + 1]; ok &= Z > zz - 1e-4
        if not ok.any(): return
        q = tex(t); th, tw = q.shape[:2]; px = q[np.clip(((a * UV[0, 1] + b * UV[1, 1] + g * UV[2, 1]) % 1.00001 * th).astype(int), 0, th - 1), np.clip(((a * UV[0, 0] + b * UV[1, 0] + g * UV[2, 0]) % 1.00001 * tw).astype(int), 0, tw - 1)]
        cc = c[y0:y1 + 1, x0:x1 + 1]; col = px[..., :3] * sh * np.array(tint)
        if t == "light": cc[ok] = np.minimum(1, cc[ok] + np.array(tint))
        elif glass: al = np.clip(px[..., 3] * (1 if glass is True else glass), 0, .75)[..., None]; cc[ok] = (cc * (1 - al) + col * al)[ok]
        else: ok &= px[..., 3] > .5; cc[ok] = col[ok]; zz[ok] = Z[ok]
    def quad(P, UV, t, glass=False, tint=(1, 1, 1), both=False):
        S = pr(P); n = np.cross(P[1] - P[0], P[2] - P[0]); L = np.linalg.norm(n)
        if L < 1e-9: return
        n = n / L
        if (R @ n)[2] <= 1e-4 and not both: return
        sh = min(1.0, .6 * n[0] ** 2 + .8 * n[2] ** 2 + (1 if n[1] > 0 else .5) * n[1] ** 2)
        for i in ((0, 1, 2), (0, 2, 3)): tri(S[list(i)], UV[list(i)], t, sh, glass, tint)
    clear = lambda b: bool(re.search(r"glass|water$|water\[|veil|slime", b.split("[")[0] + "["))
    for x, y, zc, b in fr["blocks"]:
        off = np.array([x, y, zc]); g = clear(b)
        for P, UV, t, d in block(b):
            if d and abs(x - round(x)) < .01:
                m = solid.get(tuple(int(round(v)) for v in off + NRM[d]))
                if m and (FULL.search(m) and not clear(m) and not re.search("bud\\[|cluster|inscriber|charger", m) or g and m == b): continue
            if g: late.append((float((R @ (P.mean(0) + off))[2]), P + off, UV, t, (.25, .45, 1) if b.startswith("minecraft:water") else (1, 1, 1)))
            else: quad(P + off, UV, t)
    for m in fr.get("mesh", []):   # the barrel of the collider, as its own renderer drew it. Light is added at the end
        if m[0] and clear(m[0]): v = np.array(m[1:21], float).reshape(4, 5); late.append((float((R @ v[:, :3].mean(0))[2]), v[:, :3], v[:, 3:], m[0], (1, 1, 1)))
        elif m[0]: v = np.array(m[1:21], float).reshape(4, 5); quad(v[:, :3], v[:, 3:], m[0], tint=m[21:24] or (1, 1, 1))
        else: v = np.array(m[1:], float).reshape(4, 7); late.append((9e9, v[:, :3], np.zeros((4, 2)), "light", v[:, 3:6].mean(0) * v[:, 6].max()))
    mek.drawn(sys.modules[__name__], quad, late, fr.get("mek", []))
    signs = [i for i in fr["items"] if i[3].startswith("text:")]; bodies = [i for i in fr["items"] if i[3] == "zombie"]
    for i in fr["items"]:
        if i in signs or i in bodies: continue
        a, b = ns(i[3]); v = np.array(i[:3]); r = .55 if i[4] else .3
        if i[3] == "ballistix:condensive" or raw(f"assets/{a}/textures/item/{b}.png") is None and (raw(f"assets/{a}/blockstates/{b}.json") or raw(f"assets/{a}/models/item/{b}.json")):
            bl = quads(model(f"{a}:item/{b}")) or block(i[3])
            for P, UV, t, d in bl: quad((P - .5) * r * 1.3 + v, UV, t)
            continue
        t = f"{a}:item/{b}"; m = model(f"{a}:item/{b}")["textures"].get("layer0"); t = m or t; ex, ey = R.T @ [1, 0, 0], R.T @ [0, 1, 0]
        quad(np.array([v - ex * r - ey * r, v - ex * r + ey * r, v + ex * r + ey * r, v + ex * r - ey * r]) / 1, np.array([(0, 0), (0, 1), (1, 1), (1, 0)], float), t, both=True)
    for _, P, UV, t, tint, *thick in sorted(late, key=lambda q: q[0]): quad(P, UV, t, thick[0] if thick else True, tint, t == "light" or bool(thick))
    im = Image.fromarray((np.clip(c, 0, 1) * 255).astype(np.uint8)); d = ImageDraw.Draw(im); f = ImageFont.load_default(15)
    for i in bodies: X, Y = pr([i[:3]])[0][:2]; d.rectangle([X - 10, Y - 60, X + 10, Y], fill=(60, 120, 60))
    for i in signs:   # words in the scene, as Screens writes them: only roughly the right size
        j = json.loads(i[3][5:]); t = j["text"] if isinstance(j, dict) else j; X, Y = pr([i[:3]])[0][:2]; q = d.multiline_textbbox((X, Y), t, font=f, anchor="md"); d.rectangle(q, fill=(16, 20, 24)); d.multiline_text((X, Y), t, font=f, anchor="md", fill=(108, 255, 122))
    for tx in fr["text"]:
        X, Y = pr([tx[:3]])[0][:2] if tx[0] is not None else (w * .4, h * .3); words, lines = tx[3].replace("\n", " \n ").split(" "), [""]
        for q in words: lines = lines + [""] if q == "\n" else lines + [q] if d.textlength(lines[-1] + " " + q, f) > 285 else lines[:-1] + [(lines[-1] + " " + q).strip()]
        bx, by = min(w - 305, X + 60), max(4, min(h - 20 * len(lines) - 6, Y - 10)); d.line([(X, Y), (bx, by + 10)], fill=(255, 255, 255), width=2); d.rectangle([bx - 5, by - 4, bx + 293, by + 19 * len(lines) + 3], fill=(16, 0, 16), outline=(90, 60, 160))
        for i, l in enumerate(lines): d.text((bx, by + 19 * i), l, fill=(238, 238, 238), font=f)
    d.text((6, 4), f"{s['id']}  {fr['tick'] / 20:.0f}s", fill=(255, 220, 120), font=f); return im
def sheet(job):
    p, out = job; s = json.loads(p.read_text()); ims = [draw(s, f) for f in s["frames"]]
    if not ims: return
    n = 3 if len(ims) > 4 else 2; w, h = ims[0].size; sh = Image.new("RGB", (w * n, h * -(-len(ims) // n)))
    for i, im in enumerate(ims): sh.paste(im, (i % n * w, i // n * h))
    sh.save(out / f"{s['id']}.png")
if __name__ == "__main__":
    import multiprocessing
    out = pathlib.Path(sys.argv[2]); out.mkdir(parents=True, exist_ok=True)
    jobs = [(p, out) for p in sorted(pathlib.Path(sys.argv[1]).glob("*.json")) if len(sys.argv) < 4 or sys.argv[3] in p.stem]
    with multiprocessing.get_context("spawn").Pool(2) as pool: pool.map(sheet, jobs, chunksize=1)
    print(len(jobs), "sheets in", out)
