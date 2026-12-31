"""Mekanism's shapes for preview.py: pipes (an OBJ file cut up by side), energy cubes, and whatever its own renderers drew. Same tools as preview.py, handed in as P."""
import re
import numpy as np
_o = {}
def parts(P, big):
    n = f"assets/mekanism/models/block/transmitter_{'large' if big else 'small'}.obj.mek"
    if n in _o: return _o[n]
    v, vt, out, g, mt = [], [], {}, None, None
    for l in P.raw(n).decode().split("\n"):
        w = l.split()
        if not w: continue
        if w[0] == "v": v.append([float(a) for a in w[1:4]])
        elif w[0] == "vt": vt.append([float(w[1]), 1 - float(w[2])])
        elif w[0] in "go": g = w[1]
        elif w[0] == "usemtl": mt = w[1]
        elif w[0] == "f": ix = [[int(a or 0) for a in q.split("/")] for q in w[1:]]; out.setdefault(g, []).append((np.array([v[a[0] - 1] for a in ix]), np.array([vt[a[1] - 1] for a in ix]), mt))
    _o[n] = out; return out
def pipe(P, s):
    """mekpipe:basic_pressurized_tube[down=NONE,...,c=ff00ff]"""
    n = s[8:s.index("[")]; pr = dict(k.split("=") for k in s[s.index("[") + 1:-1].split(",")); kind = re.sub(r"^(basic|advanced|elite|ultimate)_", "", n); big = kind in ("mechanical_pipe",) or "transporter" in kind
    tier = n[:-len(kind) - 1] or None; base = f"mekanism:block/transmitter/{'large' if big else 'small'}/{kind}" + (f"/{tier}" if tier else ""); T = P.model(base)["textures"]; q = []
    def t(m):
        k = "side" if not m or "ent" not in m else "center_down"; x = "#" + k
        for _ in range(6):
            if not x.startswith("#"): break
            x = T.get(x[1:], "missingno")
        return x
    sides = ("down", "up", "north", "south", "west", "east"); on = [d for d in sides if pr[d] != "NONE"]
    straight = len(on) == 2 and {*on} in ({"down", "up"}, {"north", "south"}, {"west", "east"})
    for d in sides:
        for V, U, m in parts(P, big).get(d + pr[d], []):
            tx = t("x") if straight and pr[d] == "NONE" else t(m)
            if len(V) == 3: V, U = np.vstack([V, V[2:]]), np.vstack([U, U[2:]])
            if V.min() < -.1: V = V + .5
            q.append((V, U, tx, None))
    if pr["c"] != "none":   # what is in it, as a bar down the middle
        r = .24 if big else .12; col = "tint/" + pr["c"]
        for d in sides:
            a, b = np.array([.5 - r] * 3), np.array([.5 + r] * 3); ax = {"down": 1, "up": 1, "north": 2, "south": 2, "west": 0, "east": 0}[d]
            if pr[d] != "NONE": (b if d in ("up", "south", "east") else a)[ax] = 1 if d in ("up", "south", "east") else 0
            e = {"textures": {"a": col}, "elements": [{"from": list(a * 16), "to": list(b * 16), "faces": {k: {"texture": "#a"} for k in P.V}}]}; q += P.quads(e)
    return q
def cube(j):
    """an energy cube with its front as an output and the rest as inputs, as it is when placed"""
    out = list(j["frame"])
    for k in j:
        if k.endswith("Port") or k.endswith("LEDs"): out += j[k]
    return out
def drawn(P, quad, late, mek):
    for m in mek:
        v = np.array(m[1:], float).reshape(4, 9); t = m[0]; c = v[:, 5:9].mean(0)
        if t.startswith("mekanism") and ("render" in t or "energy_core" in t) or c[3] < .99 or "block/" in t or "liquid" in t or "energy_core" in t or "fluid" in t: late.append((float(v[:, 2].mean()) * -1, v[:, :3], v[:, 3:5], t, tuple(c[:3]), max(.35, c[3])))
        else: quad(v[:, :3], v[:, 3:5], t, tint=tuple(c[:3]), both=True)
