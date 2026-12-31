"""Draws every texture of Halden Vehicles. Original pixel art made by arithmetic. Run: python3 tools/textures.py (needs Pillow)
BOXES holds the texture offsets of client/SubmarineModel.java: name -> u, v, width, height, depth of the box."""
import math, pathlib, random
from PIL import Image, ImageDraw
OUT = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/haldensub/textures"
W, H = 256, 128
BOXES = {
    "tube": (0, 0, 13.25, 1, 32), "tube_window": (92, 0, 13.25, 1, 32), "tube_keel": (0, 34, 13.25, 1, 32),
    "collar_front": (184, 0, 14.1, 2, 3), "collar_back": (184, 6, 13.75, 2, 2.4),
    "bubble1": (184, 11, 12.1, .6, 3), "bubble2": (184, 15, 9.95, .6, 2.5), "bubble_step": (184, 22, 12.1, 2.8, .5),
    "pane": (184, 28, 23.9, 9.9, .4), "pane_rim": (184, 40, 23.9, 9.9, .4),
    "tail_step1": (124, 34, 13.2, 2.5, 1), "tail_step2": (124, 39, 12, 3, 1), "tail_step3": (124, 44, 10.4, 3.5, 1), "tail_step4": (124, 49, 8.3, 4, 1),
    "tail1": (92, 34, 12, 1, 3), "tail2": (92, 39, 10.4, 1, 3), "tail3": (92, 44, 8.3, 1, 2.5), "tail4": (92, 49, 5.8, 1, 2), "tail_cap": (124, 55, 13.9, 5.8, .8),
    "guard": (92, 54, 8.7, .8, 4),
    "floor": (0, 68, 20, 1, 30), "seat": (102, 68, 10, 2, 9), "seat_back": (142, 68, 10, 11, 1.5), "dash": (168, 68, 16, 8, 3),
    "yoke": (210, 68, 6, 1, 1), "column": (210, 72, 1, 3.5, 4),
    "fin": (102, 82, 9, 1, 9), "tail_fin": (142, 82, 1, 9.5, 8), "rudder": (162, 82, 1, 12, 4), "hub": (176, 82, 4, 4, 4), "blade": (194, 82, 3, 8, 1),
    "lamp": (216, 82, 5, 5, 5), "arm": (202, 92, 3, 3, 2), "lens": (216, 94, 4, 4, .5),
    "skid": (102, 102, 2, 2.5, 21), "hatch": (150, 102, 14, 4, 5.8), "lid": (150, 113, 12, 1, 5), "wheel": (196, 102, 6, 1, 1),
}

def shade(c, k):
    return tuple(max(0, min(255, round(x * k))) for x in c[:3]) + (255,)
def mix(a, b, t):
    return tuple(round(x + (y - x) * t) for x, y in zip(a[:3], b[:3])) + (255,)

BRASS = (214, 164, 72); DARK = (52, 48, 50); CREAM = (240, 226, 192); WOOD = (150, 100, 62); LINEN = (214, 200, 172); GLASS = (150, 226, 232)
SKINS = {  # hull, stripe, trim, cushion, small patina or sheen
    "copper": dict(hull=(206, 118, 78), stripe=CREAM, trim=BRASS, seat=(62, 128, 122), fleck=(104, 172, 146), flecks=.05),
    "steel": dict(hull=(134, 150, 164), stripe=(224, 104, 62), trim=(226, 220, 206), seat=(176, 74, 58), fleck=(168, 184, 196), flecks=.04),
    "alloy": dict(hull=(48, 66, 92), stripe=(92, 220, 204), trim=(232, 184, 84), seat=(110, 78, 150), fleck=(84, 108, 142), flecks=.05),
}

class Sheet:
    def __init__(self, skin, seed):
        self.im = Image.new("RGBA", (W, H), (0, 0, 0, 0)); self.p = self.im.load(); self.s = skin; self.r = random.Random(seed)
    def faces(self, name):
        u, v, w, h, d = BOXES[name]
        return {"top": (u + d, v, w, d), "under": (u + d + w, v, w, d), "west": (u, v + d, d, h), "north": (u + d, v + d, w, h),
                "east": (u + d + w, v + d, d, h), "south": (u + d + w + d, v + d, w, h)}
    def paint(self, name, fn, faces=None):
        """fn(x, y, w, h) -> colour or None, in whole pixels of that face"""
        for f, (fu, fv, fw, fh) in self.faces(name).items():
            if faces and f not in faces: continue
            x0, y0, x1, y1 = math.floor(fu), math.floor(fv), math.ceil(fu + fw), math.ceil(fv + fh)
            for x in range(x0, x1):
                for y in range(y0, y1):
                    c = fn(x - x0, y - y0, x1 - x0, y1 - y0)
                    if c is not None and x < W and y < H: self.p[x, y] = c
    def metal(self, base, rivets=False, edge=True, k=1.0):
        def fn(x, y, w, h):
            c = shade(base, k * (1 + self.r.uniform(-.045, .045)))
            if self.r.random() < self.s["flecks"]: c = mix(c, self.s["fleck"], .45)
            if edge and w > 3 and x == 0: c = shade(c, 1.13)
            if edge and w > 3 and x == w - 1: c = shade(c, .84)
            if rivets and x in (1, w - 2) and y % 5 == 2: c = shade(base, 1.32)
            if rivets and x in (1, w - 2) and y % 5 == 3: c = shade(base, .74)
            return c
        return fn

def tube(s, name, window=False, keel=False):
    hull, stripe, trim = s.s["hull"], s.s["stripe"], s.s["trim"]
    s.paint(name, s.metal(hull, edge=False, k=.8))
    base = s.metal(hull, rivets=True, k=.8 if keel else 1)
    def outer(x, y, w, h):
        c = base(x, y, w, h)
        if y in (10, 21): c = shade(c, .78)            # seams between plates
        if y in (11, 22): c = shade(c, 1.12)
        if window and 9 <= x <= 10: c = shade(stripe, 1 + s.r.uniform(-.03, .03))
        if keel and 5 <= x <= 8: c = shade(DARK, 1.2 + s.r.uniform(-.06, .06))
        return c
    s.paint(name, outer, ["top"])
    def inner(x, y, w, h):
        c = shade(LINEN, (.80 if (x // 2) % 2 else .84) + s.r.uniform(-.015, .015))   # painted boards
        if y in (0, 10, 21, h - 1): c = shade(trim, .72)  # ribs
        if not window and x in (6,) and y not in (0, 10, 21, h - 1): c = shade((120, 74, 52), 1.05)  # a pipe
        return c
    s.paint(name, inner, ["under"])
    if window:
        for face, tint in (("top", 1.0), ("under", .85)):
            u, v, w, d = s.faces(name)[face]
            for cy in (9.0, 24.0):                     # round portholes, holes right through
                cx = 6.6 if face == "top" else w - 6.6
                for x in range(14):
                    for y in range(int(cy) - 6, int(cy) + 7):
                        r = math.hypot(x + .5 - cx, y + .5 - cy - .5)
                        if r < 3.3: s.p[int(u) + x, int(v) + y] = (0, 0, 0, 0)
                        elif r < 4.6: s.p[int(u) + x, int(v) + y] = shade(trim, tint * (1.1 if x + y < cx + cy else .82))

def sun(s, u, v, c):
    """The Works' little sun."""
    for x, y in ((3, 0), (3, 6), (0, 3), (6, 3), (1, 1), (5, 5), (1, 5), (5, 1), (2, 3), (3, 2), (3, 3), (4, 3), (3, 4), (2, 2), (4, 4), (2, 4), (4, 2)):
        s.p[u + x, v + y] = shade(c, 1.0 if (x, y) != (3, 3) else 1.12)

def glass(s):
    trim = s.s["trim"]
    def ring(x, y, w, h):
        if x in (0, w - 1): return shade(trim, .95)
        return GLASS + (64 if (x + y) % 7 else 96,)
    for n in ("bubble1", "bubble2"):
        s.paint(n, ring)
    s.paint("bubble_step", lambda x, y, w, h: shade(trim, .95) if x in (0, w - 1) else GLASS + (58,))
    def pane(rim_only):
        def fn(x, y, w, h):
            if x in (0, w - 1): return shade(trim, 1.02)
            if rim_only: return (0, 0, 0, 0)
            if x in (2, 3) and 2 <= y <= 6 and x + y in (5, 6, 7, 8): return (255, 255, 255, 120)
            return (0, 0, 0, 0)
        return fn
    s.paint("pane", pane(False), ["north", "south"]); s.paint("pane_rim", pane(True), ["north", "south"])

def skin(name, seed):
    k = SKINS[name]; s = Sheet(k, seed); hull, trim = k["hull"], k["trim"]
    tube(s, "tube"); tube(s, "tube_window", window=True); tube(s, "tube_keel", keel=True); glass(s)
    u, v, w, d = s.faces("tube_window")["top"]; sun(s, int(u) + 2, int(v) + 13, k["stripe"] if name != "copper" else BRASS)
    for n in ("collar_front", "collar_back"): s.paint(n, s.metal(trim, rivets=False))
    for i in range(1, 5):
        s.paint(f"tail{i}", s.metal(hull, k=1 - .03 * i)); s.paint(f"tail_step{i}", s.metal(hull, k=.86 - .02 * i, edge=False))
    s.paint("tail_cap", s.metal(hull, k=.72, edge=False)); s.paint("guard", s.metal(k["stripe"]))
    def boards(x, y, w, h): return shade(WOOD, (.92 if (x // 4) % 2 else 1.0) * (.74 if x % 4 == 3 else 1) + s.r.uniform(-.03, .03))
    s.paint("floor", boards)
    def cushion(x, y, w, h): return shade(k["seat"], (.78 if x in (0, w - 1) or y in (0, h - 1) else 1.1 if (x % 4 == 2 and y % 4 == 2) else 1) + s.r.uniform(-.03, .03))
    s.paint("seat", cushion); s.paint("seat_back", cushion)
    s.paint("dash", lambda x, y, w, h: shade(WOOD, .8 + s.r.uniform(-.03, .03)))
    s.paint("dash", s.metal(trim, k=.9, edge=False), ["top"])
    fu, fv, fw, fh = s.faces("dash")["south"]          # the side the driver looks at
    for cx, tick in ((3, (255, 92, 70)), (8, (86, 230, 200)), (13, (255, 210, 96))):
        for x in range(-2, 3):
            for y in range(-2, 3):
                if abs(x) + abs(y) < 4: s.p[int(fu) + cx + x, int(fv) + 3 + y] = shade((22, 34, 40), 1) if abs(x) + abs(y) < 3 else shade(trim, 1.1)
        s.p[int(fu) + cx, int(fv) + 3] = tick + (255,); s.p[int(fu) + cx, int(fv) + 2] = tick + (255,)
    tu, tv, tw, td = s.faces("dash")["top"]
    for x, c in ((3, (255, 92, 70)), (6, (255, 210, 96)), (9, (86, 230, 200)), (12, CREAM)): s.p[int(tu) + x, int(tv) + 1] = c + (255,)
    s.paint("yoke", s.metal(DARK, edge=False, k=1.3)); s.paint("column", s.metal(DARK, edge=False, k=1.5))
    def fin(x, y, w, h): return shade(k["stripe"], .97) if x >= w - 2 else s.metal(hull, k=.95)(x, y, w, h)
    s.paint("fin", fin); s.paint("tail_fin", s.metal(hull, k=.95)); s.paint("rudder", s.metal(k["stripe"], k=.96))
    s.paint("hub", s.metal(trim)); s.paint("blade", s.metal(BRASS, k=1.05))
    s.paint("lamp", s.metal(trim, k=.96)); s.paint("arm", s.metal(DARK, edge=False, k=1.4))
    s.paint("lens", lambda x, y, w, h: (255, 250, 214, 255) if 0 < x < w - 1 and 0 < y < h - 1 else (255, 226, 140, 255))
    s.paint("skid", s.metal(DARK, edge=False, k=1.35)); s.paint("hatch", s.metal(hull, k=.93, edge=False)); s.paint("lid", s.metal(trim, edge=False))
    s.paint("wheel", s.metal((196, 62, 50), edge=False))
    return s.im

ICON = """
.......r........
.....rrrrr......
......ttt.......
....tttttt..f...
..tHHHHHHHHtf...
.tHHHHHHHHHHHt.b
tGGtSSSSSSSSHHtb
tGGGtHowHHowHHtb
tGGGtHwwHHwwHhtn
tGGGtHHHHHHHHhtb
tGGthhhhhhhhhhtb
.tGthhhhhhhhht.b
..tdhhhhhhhhtf..
....dd....dd....
...dddddddddd...
................
"""
def icon(name):
    k = SKINS[name]; im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); r = random.Random(9)
    pal = {"r": (196, 62, 50), "t": shade(k["trim"], .92), "f": k["stripe"], "H": k["hull"], "h": shade(k["hull"], .78), "S": k["stripe"], "G": GLASS,
           "o": (250, 255, 250), "w": (120, 206, 216), "b": BRASS, "n": shade(BRASS, .7), "d": DARK}
    for y, row in enumerate(ICON.strip().split("\n")):
        for x, c in enumerate(row):
            if c != ".":
                f = 1 + r.uniform(-.03, .03)
                if c == "G": f = 1.12 if x + y in (8, 9) else .9
                im.putpixel((x, y), shade(pal[c], f))
    return im

def check():
    taken = {}
    for n, (u, v, w, h, d) in BOXES.items():
        us, vs = math.ceil(u + 2 * (w + d)), math.ceil(v + d + h)
        assert us <= W and vs <= H, (n, us, vs)
        for x in range(math.floor(u), us):
            for y in range(math.floor(v), vs):
                assert (x, y) not in taken, (n, taken[x, y]); taken[x, y] = n

if __name__ == "__main__":
    check()
    for i, name in enumerate(SKINS):
        (OUT / "entity").mkdir(parents=True, exist_ok=True); (OUT / "item").mkdir(parents=True, exist_ok=True)
        skin(name, 40 + i).save(OUT / f"entity/submarine_{name}.png", optimize=True); icon(name).save(OUT / f"item/submarine_{name}.png", optimize=True)
    print("textures written to", OUT)
