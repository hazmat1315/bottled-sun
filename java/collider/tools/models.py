"""Writes every block model, blockstate and item model of Halden Collider. Run: python3 tools/models.py
Real octagons: four boxes, each a different eighth turn, only their outer faces drawn. Units are sixteenths of a block."""
import json, pathlib
ROOT = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/haldencollider"
B = "haldencollider:block/"
TAN = 0.41421356
def r3(v): return round(v, 3)
class M:
    def __init__(self, particle="steel", cutout=False): self.e = []; self.t = {"particle": B + particle}; self.cut = cutout
    def tex(self, n): self.t[n] = B + n; return "#" + n
    def box(self, a, b, t, only=None, rot=None, glow=0, uv=None, skip="", shade=True):
        """t: one texture for all faces, or a dict face -> texture ('*' is the rest). rot: (axis, angle, origin)"""
        f = {}
        for d in ("north", "south", "east", "west", "up", "down"):
            if only and d not in only: continue
            if d in skip.split(): continue
            n = t if isinstance(t, str) else t.get(d, t.get("*"))
            if not n: continue
            face = {"texture": self.tex(n)}
            if uv and d in uv: face["uv"], r = [r3(max(0, min(16, q))) for q in uv[d][0]], uv[d][1]; face.update({"rotation": r} if r else {})
            else:   # keep pixels square: use the size of the face, from the corner
                w, h = {"north": (b[0] - a[0], b[1] - a[1]), "south": (b[0] - a[0], b[1] - a[1]), "east": (b[2] - a[2], b[1] - a[1]), "west": (b[2] - a[2], b[1] - a[1]), "up": (b[0] - a[0], b[2] - a[2]), "down": (b[0] - a[0], b[2] - a[2])}[d]
                face["uv"] = [0, 0, 16, 16] if min(w, h) > 5 or n in FULL else [0, 0, r3(min(16, w)), r3(min(16, h))]
            if glow: face["neoforge_data"] = {"block_light": glow, "sky_light": glow, "ambient_occlusion": False}
            f[d] = face
        el = {"from": [r3(v) for v in a], "to": [r3(v) for v in b], "faces": f}
        if rot: el["rotation"] = {"origin": [r3(v) for v in rot[2]], "axis": rot[0], "angle": rot[1]}
        if not shade: el["shade"] = False
        self.e.append(el); return self
    def oct(self, axis, c, R, p0, p1, t, end0=None, end1=None, glow=0, v=None):
        """octagonal tube along an axis from p0 to p1 round the centre c (the two other coordinates). end0, end1: texture of the closed ends"""
        a = R * TAN; v0, v1 = v or (p0 % 16, p0 % 16 + (p1 - p0)); u0, u1 = 8 - a, 8 + a
        for i in range(4):
            wide = i % 2 == 0; ang = 45 if i > 1 else 0; j = .02 * i
            lo, hi = p0 + j, p1 - j
            s, tt = (a, R) if wide else (R, a)    # half size along the first and the second cross axis
            if axis == "z":
                A, Z, o = (c[0] - s, c[1] - tt, lo), (c[0] + s, c[1] + tt, hi), (c[0], c[1], 8)
                sides = ("up", "down") if wide else ("east", "west"); ends = ("north", "south")
                uv = {"up": ([u0, v0, u1, v1], 0), "down": ([u0, v1, u1, v0], 0), "east": ([u0, v0, u1, v1], 90), "west": ([u0, v1, u1, v0], 90)}
                e2 = [8 - s, 8 - tt, 8 + s, 8 + tt]
            elif axis == "x":
                A, Z, o = (lo, c[0] - tt, c[1] - s), (hi, c[0] + tt, c[1] + s), (8, c[0], c[1])
                sides = ("up", "down") if wide else ("north", "south"); ends = ("west", "east")
                uv = {"up": ([u0, v0, u1, v1], 90), "down": ([u0, v0, u1, v1], 90), "north": ([u0, v0, u1, v1], 90), "south": ([u0, v0, u1, v1], 90)}
                e2 = [8 - s, 8 - tt, 8 + s, 8 + tt]
            else:
                A, Z, o = (c[0] - s, lo, c[1] - tt), (c[0] + s, hi, c[1] + tt), (c[0], 8, c[1])
                sides = ("north", "south") if wide else ("east", "west"); ends = ("down", "up")
                uv = {k: ([u0, 16 - v1, u1, 16 - v0], 0) for k in ("north", "south", "east", "west")}
                e2 = [8 - s, 8 - tt, 8 + s, 8 + tt]
            T = {d: t for d in sides}
            if end0: T[ends[0]] = end0; uv[ends[0]] = (e2, 0)
            if end1: T[ends[1]] = end1; uv[ends[1]] = (e2, 0)
            self.box(A, Z, T, rot=(axis, ang, o) if ang else None, glow=glow, uv=uv)
        return self
    def save(self, name):
        d = {"parent": "minecraft:block/block"}
        if self.cut: d["render_type"] = "minecraft:cutout"
        d["textures"] = self.t; d["elements"] = self.e
        f = ROOT / f"models/block/{name}.json"; f.parent.mkdir(parents=True, exist_ok=True); f.write_text(json.dumps(d, separators=(",", ":")))
FULL = {"detector_end", "gauge", "screen_on", "screen_off", "graph_on", "graph_off", "keys", "hopper_top", "yoke_top", "yoke_top_burnt", "yoke_bend", "yoke_bend_burnt", "coil_top", "arrow_in"}
C8 = (8, 8)

def flange(m, ax, near, R=4.6, w=1.4):
    """a bolted ring where two blocks meet. near: is it on the low side of the axis"""
    p0, p1 = (0, w) if near else (16 - w, 16)
    return m.oct(ax, C8, R, p0, p1, "flange", "flange_end", "flange_end", v=(0, w))
def stand(m, z=8):
    m.box((3.5, 0, z - 2), (12.5, 1, z + 2), "steel_dark"); return m.box((7, 1, z - 1), (9, 4.8, z + 1), "steel")

def pipe(burnt=False):
    m = M("flange", True); skin, gl = ("collar_burnt", "collar_burnt") if burnt else ("collar", "tube_glass")
    flange(m, "z", True); flange(m, "z", False); stand(m)
    m.oct("z", C8, 3.5, 1.4, 3.2, skin); m.oct("z", C8, 3.5, 12.8, 14.6, skin)
    m.oct("z", C8, 3.0, 3.2, 12.8, gl, v=(0, 16)); m.oct("z", C8, 3.6, 7.2, 8.8, "brass" if not burnt else "collar_burnt")
    for x in (-1, 1):
        for y in (-1, 1): m.box((8 + x * 3.1 - .4, 8 + y * 3.1 - .4, 1.4), (8 + x * 3.1 + .4, 8 + y * 3.1 + .4, 14.6), "copper", only=("up", "down", "east", "west"))
    return m
def elbow(m, gl, R=3.0):
    """the bend, from the north side to the east side"""
    c = (9.75, 8, 6.25)
    for a, b, l in ((R * .98, R * .62, 3.9), (R * .62, R * .98, 3.9), (R * .86, R * .86, 3.7)):      # three boxes make it look round
        m.box((c[0] - a, c[1] - b, c[2] - l), (c[0] + a, c[1] + b, c[2] + l), gl, only=("up", "down", "east", "west"), rot=("y", BEND, c),
              uv={"up": ([4, 0, 12, 16], 0), "down": ([4, 0, 12, 16], 0), "east": ([4, 0, 12, 16], 90), "west": ([4, 0, 12, 16], 90)})
    return m
BEND = -45
def pipe_corner(burnt=False):
    m = M("flange", True); skin, gl = ("collar_burnt", "collar_burnt") if burnt else ("collar", "collar")
    flange(m, "z", True); flange(m, "x", False); stand(m)
    m.oct("z", C8, 3.5, 1.4, 4.2, skin); m.oct("x", C8, 3.5, 11.8, 14.6, skin); elbow(m, gl)
    m.oct("y", C8, 3.7, 3.8, 5, "brass", "brass", "brass")
    return m
def coils(m, x0, z0, x1, z1):
    """two racetracks of wire, one above and one below the tube"""
    for y0, y1 in ((3, 5), (11, 13)):
        w = 2.3; k = 1.2
        T = {"up": "copper", "down": "copper", "*": "coil"}
        m.box((x0 + k, y0, z0), (x1 - k, y1, z0 + w), T); m.box((x0 + k, y0, z1 - w), (x1 - k, y1, z1), T)
        m.box((x0, y0, z0 + k), (x0 + w, y1, z1 - k), T); m.box((x1 - w, y0, z0 + k), (x1, y1, z1 - k), T)
        m.box((x0 + 3.2, y0 + (.4 if y0 < 8 else -.6), z0 + 3.2), (x1 - 3.2, y1 + (.6 if y0 < 8 else -.4), z1 - 3.2), "steel")   # pole
def magnet(corner=True, burnt=False):
    m = M("yoke", True); y, top = ("yoke_burnt", "yoke_top_burnt") if burnt else ("yoke", "yoke_top"); gl = "collar_burnt" if burnt else "niobium"
    if corner: top = top.replace("yoke_top", "yoke_bend")
    side = {"up": top, "down": "steel_dark", "*": y}
    for x in (1.5, 11.5): m.box((x, 0, 2), (x + 3, .8, 14), "steel_dark")
    m.box((1, .8, 1), (15, 3, 15), side); m.box((1, 13, 1), (15, 15.2, 15), side)
    if corner:
        m.box((1, 3, 1), (3.4, 13, 15), y, skip="up down"); m.box((3.4, 3, 12.6), (15, 13, 15), y, skip="up down west")
        m.box((3.4, 3, 9.6), (6.4, 13, 12.6), y, only=("north", "east"))                                             # thick inner corner
        coils(m, 3.6, .7, 15.3, 12.4); flange(m, "z", True, 4.4, 1.2); flange(m, "x", False, 4.4, 1.2)
        m.oct("z", C8, 3.0, 1.2, 4.4, "collar"); m.oct("x", C8, 3.0, 11.6, 14.8, "collar"); elbow(m, gl, 2.7)
        m.box((12.4, 15.2, 2.2), (13.8, 16, 3.6), "copper"); m.box((2.2, 15.2, 12.4), (3.6, 16, 13.8), "copper")       # terminals
    else:
        m.box((1, 3, 1), (3.4, 13, 15), y, skip="up down"); m.box((12.6, 3, 1), (15, 13, 15), y, skip="up down")
        coils(m, 3.6, .7, 12.4, 15.3); flange(m, "z", True, 4.4, 1.2); flange(m, "z", False, 4.4, 1.2); m.oct("z", C8, 3.0, 1.2, 14.8, "collar")
        m.box((2.2, 15.2, 2.2), (3.6, 16, 3.6), "copper"); m.box((12.4, 15.2, 2.2), (13.8, 16, 3.6), "copper")
    return m
def cavity(burnt=False):
    m = M("niobium", True); n, f = ("niobium_burnt", "fin_burnt") if burnt else ("niobium", "fin")
    flange(m, "z", True, 4.6, 1); flange(m, "z", False, 4.6, 1); m.oct("z", C8, 3.0, 1, 15, n)
    for z in (3.6, 8, 12.4):                                                       # three cells, like beads on a string
        m.oct("z", C8, 4.9, z - 1.85, z + 1.85, n, f, f); m.oct("z", C8, 6.1, z - 1.2, z + 1.2, n, f, f); m.oct("z", C8, 6.9, z - .5, z + .5, n, f, f)
    m.box((6.3, 14.2, 2.4), (9.7, 16, 13.6), {"up": "warning", "*": "brass"}); m.box((7, 13.4, 7), (9, 14.2, 9), "copper")   # the waveguide
    for z in (5.8, 10.2):
        m.box((2, 0, z - .8), (14, 1.2, z + .8), "steel_dark"); m.box((2.2, 1.2, z - .6), (3.6, 8, z + .6), "steel"); m.box((12.4, 1.2, z - .6), (13.8, 8, z + .6), "steel")
    m.box((13.4, 8.2, 0), (14.8, 9.6, 16), "frost", only=("up", "down", "east", "west", "north", "south"))             # the cryo line
    for z in (1, 5.4, 9.8, 14.2): m.box((13.2, 8, z), (15, 9.8, z + .8), "copper")
    return m
def injector():
    m = M("teal", True); flange(m, "z", True); flange(m, "z", False); m.oct("z", C8, 3.2, 1.4, 14.6, "collar")
    m.oct("z", C8, 5.6, 3, 13, "teal", "steel", "steel", v=(3, 13)); m.oct("z", C8, 6.0, 4.4, 5.6, "brass", "brass", "brass"); m.oct("z", C8, 6.0, 10.4, 11.6, "brass", "brass", "brass")
    m.oct("y", C8, 3.6, 12.6, 14, "ceramic", v=(0, 4)); m.oct("y", C8, 2.8, 11, 14.5, "copper")
    m.box((3, 13.8, 3), (13, 16, 13), {"up": "hopper_top", "*": "steel"}); m.box((1.6, 4.6, 6), (2.6, 11, 10), {"west": "arrow_in", "*": "steel"}); m.box((13.4, 4.6, 6), (14.4, 11, 10), {"east": "arrow_in", "*": "steel"})
    m.box((3, 0, 3.5), (13, 1.2, 5.5), "steel_dark"); m.box((3, 0, 10.5), (13, 1.2, 12.5), "steel_dark"); m.box((6.5, 1.2, 4), (9.5, 3, 12), "steel")
    return m
def detector():
    m = M("red_iron", True); flange(m, "z", True, 4.4, .8); flange(m, "z", False, 4.4, .8)
    E = "detector_end"
    m.oct("z", C8, 3.6, .8, 15.2, "silicon", E, E); m.oct("z", C8, 5.6, 2, 14, "gold_cells", E, E); m.oct("z", C8, 7.6, 3.4, 12.6, "red_iron", E, E, v=(3, 13))
    m.oct("z", C8, 7.9, 5, 6, "steel", "steel", "steel"); m.oct("z", C8, 7.9, 10, 11, "steel", "steel", "steel")
    m.box((2, 0, 4.4), (14, 2, 6.6), "steel_dark"); m.box((2, 0, 9.4), (14, 2, 11.6), "steel_dark")
    m.box((6.4, 15, 6.6), (9.6, 16, 9.4), "warning")
    return m
def pump():
    m = M("dewar", True); flange(m, "z", True); flange(m, "z", False); m.oct("z", C8, 3.3, 1.4, 14.6, "collar"); m.oct("z", C8, 4.6, 3, 13, "frost", "frost", "frost")
    for x in (2.9, 13.1):                                                          # two flasks of something very cold
        m.oct("y", (x, 8), 2.75, 1.2, 13, "dewar", v=(0, 16)); m.oct("y", (x, 8), 1.9, 13, 14.2, "steel", None, "steel"); m.oct("y", (x, 8), 2.9, 0, 1.2, "steel_dark", None, "steel_dark")
        m.box((x - .6, 14.2, 7.4), (x + .6, 15.4, 8.6), "copper")
    m.box((2.3, 14.4, 7.3), (13.7, 15.8, 8.7), "copper"); m.box((7.2, 12, 7.2), (8.8, 14.4, 8.8), "copper")
    m.box((5.6, 11.4, 9.4), (10.4, 16, 10.6), {"south": "gauge", "north": "gauge", "*": "brass"})
    m.box((5, 0, 5), (11, 1, 11), "steel_dark"); m.box((7, 1, 7), (9, 4, 9), "steel")
    for z in (3.6, 11.2): m.box((4.8, 6.8, z), (11.2, 9.2, z + 1.2), "copper", only=("east", "west", "up", "down"))
    return m
def controller(on):
    """faces north: that is where you stand. The beam runs from west to east under the desk"""
    m = M("desk", True); g = 15 if on else 0; s, h = ("screen_on", "graph_on") if on else ("screen_off", "graph_off")
    m.oct("x", C8, 4.6, 0, 1, "flange", "flange_end", "flange_end", v=(0, 1)); m.oct("x", C8, 4.6, 15, 16, "flange", "flange_end", "flange_end", v=(0, 1))
    m.box((1, 0, 4.4), (15, 1.4, 15), "steel_dark"); m.box((1, 1.4, 5), (15, 10, 15.4), {"up": "steel", "*": "desk"})
    m.box((1.6, 1.4, 1.2), (2.8, 9, 5), "steel"); m.box((13.2, 1.4, 1.2), (14.4, 9, 5), "steel")
    m.box((1, 9, .6), (15, 10.2, 7.4), {"up": "keys", "*": "steel"}, rot=("x", -22.5, (8, 9, 7.4)), uv={"up": ([0, 16, 16, 0], 0)})
    m.box((1, 10, 13.2), (15, 11.4, 15.4), "steel_dark")
    m.box((4.7, 10.8, 10.6), (11.3, 16, 11.6), {"north": s, "*": "steel_dark"}, only=("north",), glow=g); m.box((4.7, 10.8, 10.61), (11.3, 16, 12), "steel_dark", skip="north")
    m.box((-.2, 10.8, 9.6), (4.6, 15.4, 10.6), {"north": h}, rot=("y", -22.5, (4.6, 12, 10.6)), glow=g); m.box((-.2, 10.8, 9.61), (4.6, 15.4, 10.8), "steel_dark", rot=("y", -22.5, (4.6, 12, 10.6)), skip="north")
    m.box((11.4, 10.8, 9.6), (16.2, 15.4, 10.6), {"north": h}, rot=("y", 22.5, (11.4, 12, 10.6)), glow=g); m.box((11.4, 10.8, 9.61), (16.2, 15.4, 10.8), "steel_dark", rot=("y", 22.5, (11.4, 12, 10.6)), skip="north")
    m.box((7.2, 10, 11.4), (8.8, 11, 12.8), "steel")
    m.box((13.4, 11.4, 13.6), (14.6, 13.4, 14.8), "warning" if not on else "copper", glow=g)
    return m
def hall_tracker():
    m = M("silicon"); m.box((1, 1, 1), (15, 15, 15), "silicon")
    frame(m, "steel"); return m
def frame(m, t, w=2.2):
    k = 16 - w
    for a in (0, k):
        for b in (0, k): m.box((a, 0, b), (a + w, 16, b + w), t); m.box((w, a, b), (k, a + w, b + w), t, skip="east west"); m.box((a, b, w), (a + w, b + w, k), t, skip="north south")
def hall_yoke():
    m = M("red_iron")
    for y0, y1 in ((0, 4.4), (5.8, 10.2), (11.6, 16)): m.box((0, y0, 0), (16, y1, 16), "red_iron", uv={d: ([0, y0, 16, y1], 0) for d in ("north", "south", "east", "west")})
    m.box((.8, 4.4, .8), (15.2, 5.8, 15.2), "gap", skip="up down"); m.box((.8, 10.2, .8), (15.2, 11.6, 15.2), "gap", skip="up down"); return m

BLOCKS = {}
def write():
    for old in (ROOT / "models/block").glob("*.json"): old.unlink()
    P = {"beam_pipe_straight": pipe(), "beam_pipe_straight_scorched": pipe(True), "beam_pipe_corner": pipe_corner(), "beam_pipe_corner_scorched": pipe_corner(True),
         "bending_magnet_corner": magnet(), "bending_magnet_corner_scorched": magnet(True, True), "bending_magnet_straight": magnet(False), "bending_magnet_straight_scorched": magnet(False, True),
         "accelerator_cavity": cavity(), "accelerator_cavity_scorched": cavity(True), "injector": injector(), "detector": detector(), "cryo_pump": pump(),
         "collider_controller": controller(False), "collider_controller_on": controller(True), "detector_tracker": hall_tracker(), "detector_yoke": hall_yoke()}
    for n, m in P.items(): m.save(n)
    (ROOT / "models/block/formed.json").write_text(json.dumps({"textures": {"particle": B + "red_iron"}}))
    def states(name, v): f = ROOT / f"blockstates/{name}.json"; f.parent.mkdir(parents=True, exist_ok=True); f.write_text(json.dumps({"variants": v}, separators=(",", ":")))
    def mod(n, y=0): return {"model": B + n, **({"y": y} if y else {})}
    for n in ("beam_pipe", "bending_magnet"):
        states(n, {f"scorched={str(s).lower()},shape={sh}": mod(f"{n}_{k}{'_scorched' if s else ''}", y) for s in (False, True)
                   for sh, k, y in (("ns", "straight", 0), ("ew", "straight", 90), ("ne", "corner", 0), ("se", "corner", 90), ("sw", "corner", 180), ("nw", "corner", 270))})
    states("accelerator_cavity", {f"axis={a},scorched={str(s).lower()}": mod("accelerator_cavity" + ("_scorched" if s else ""), y) for s in (False, True) for a, y in (("z", 0), ("x", 90))})
    for n in ("injector", "cryo_pump"): states(n, {f"axis={a}": mod(n, y) for a, y in (("z", 0), ("x", 90))})
    states("detector", {f"axis={a},formed={f}": mod("formed" if f == "true" else "detector", y if f == "false" else 0) for f in ("false", "true") for a, y in (("z", 0), ("x", 90))})
    states("collider_controller", {f"active={a},facing={f}": mod("collider_controller" + ("_on" if a == "true" else ""), y) for a in ("false", "true") for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))})
    for n in ("detector_tracker", "detector_yoke"): states(n, {"formed=false": mod(n), "formed=true": mod("formed")})
    items = ROOT / "models/item"; items.mkdir(parents=True, exist_ok=True)
    for n, p in {"beam_pipe": "beam_pipe_straight", "bending_magnet": "bending_magnet_corner", "collider_controller": "collider_controller_on"}.items(): (items / f"{n}.json").write_text(json.dumps({"parent": B + p}))
    for n in ("accelerator_cavity", "injector", "detector", "cryo_pump", "detector_tracker", "detector_yoke"): (items / f"{n}.json").write_text(json.dumps({"parent": B + n}))
    (items / "strange_matter.json").write_text(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": "haldencollider:item/strange_matter"}}))
    print(len(P), "models,", sum(len(m.e) for m in P.values()), "elements;", {n: len(m.e) for n, m in P.items() if "scorched" not in n})
if __name__ == "__main__": write()
