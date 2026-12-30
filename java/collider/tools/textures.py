"""Draws every texture of Halden Collider. Original pixel art made by arithmetic. Run: python3 tools/textures.py (needs Pillow)"""
import math, pathlib, random
from PIL import Image
OUT = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/haldencollider/textures"
STEEL = (106, 114, 124); LIGHT = (156, 164, 172); DARK = (50, 54, 62); BLUE = (44, 98, 158); COPPER = (204, 116, 68); BRASS = (214, 164, 72)
NIOB = (168, 164, 184); RED = (164, 54, 46); GOLD = (222, 162, 58); TEAL = (54, 150, 140); GREEN = (34, 92, 74); WHITE = (226, 228, 224); FROST = (196, 226, 236)
GLOW = (120, 240, 255); SOOT = (34, 30, 30); EMBER = (232, 104, 36)

def cl(v): return max(0, min(255, int(round(v))))
def sh(c, k): return tuple(cl(x * k) for x in c[:3]) + ((c[3],) if len(c) > 3 else (255,))
def mix(a, b, t): return tuple(cl(a[i] + (b[i] - a[i]) * t) for i in range(3)) + (255,)
class T:
    """one square texture; fn(x, y) gives a colour, a little noise is added"""
    def __init__(self, name, fn, n=16, noise=.035, seed=None):
        self.r = random.Random(seed or name); self.name = name
        im = Image.new("RGBA", (n, n)); p = im.load()
        for y in range(n):
            for x in range(n):
                c = fn(x, y)
                if c is None: continue
                p[x, y] = c if len(c) > 3 and c[3] < 255 else sh(c, 1 + self.r.uniform(-noise, noise))
        f = OUT / (name + ".png"); f.parent.mkdir(parents=True, exist_ok=True); im.save(f)
def lit(x, y, c, n=16, hi=1.24, lo=.68):
    return sh(c, lo) if x == n - 1 or y == n - 1 else sh(c, hi) if x == 0 or y == 0 else sh(c, 1)
def bolts(x, y, pts, c, base):
    if (x, y) in pts: return sh(c, 1.3)
    if (x - 1, y - 1) in pts or (x, y - 1) in pts: return sh(base, .62)
    return None

# ---------------------------------------------------------------- shared metals
T("block/steel", lambda x, y: lit(x, y, STEEL))
T("block/steel_dark", lambda x, y: lit(x, y, DARK, hi=1.4))
T("block/flange", lambda x, y: sh(LIGHT, 1.32 if y % 8 == 0 else .72 if x % 4 == 3 else 1.02))
def port(x, y):
    d = math.hypot(x - 7.5, y - 7.5)
    return sh(DARK, .55) if d < 2 else sh(DARK, 1.1) if d < 2.9 else sh(LIGHT, 1.12) if d < 3.7 else sh(LIGHT, .8)
T("block/flange_end", port)
T("block/collar", lambda x, y: sh(STEEL, 1.25 if y % 4 == 0 else .74 if y % 4 == 3 else 1))
T("block/copper", lambda x, y: sh(COPPER, 1.2 if x % 5 == 1 else .8 if x % 5 == 4 else 1))
T("block/brass", lambda x, y: lit(x, y, BRASS))
# windings: thin shining wires with a dark gap, wrapped with a glass tape band
def coil(x, y):
    if x in (3, 12): return sh((222, 208, 176), 1.05 if y % 3 else .8)
    return sh(COPPER, (1.28, .98, .52)[y % 3])
T("block/coil", coil)
T("block/coil_top", lambda x, y: sh(COPPER, (1.28, .98, .52)[min(x, y, 15 - x, 15 - y) % 3]))
# painted iron, made of thin sheets
def yoke(x, y):
    c = sh(BLUE, 1.0 if y % 2 else .9)
    if y in (0,): c = sh(BLUE, 1.35)
    if y == 15: c = sh(BLUE, .6)
    return bolts(x, y, {(2, 7), (13, 7)}, LIGHT, BLUE) or c
T("block/yoke", yoke)
def yoke_top(x, y):
    c = lit(x, y, BLUE, hi=1.35, lo=.6)
    if 3 <= x <= 12 and 3 <= y <= 12 and (x in (3, 12) or y in (3, 12)): c = sh(WHITE, .92)
    if 5 <= x <= 10 and y in (6, 9): c = sh(WHITE, .95)                                   # two lines: straight on
    return bolts(x, y, {(1, 1), (14, 1), (1, 14), (14, 14)}, LIGHT, BLUE) or c
T("block/yoke_top", yoke_top)
def yoke_bend(x, y):
    """the lid of a corner: a white bend from the north side to the east side"""
    c = lit(x, y, BLUE, hi=1.35, lo=.6); r = math.hypot(x - 15.5, y + .5)
    if 6.4 < r < 8.6: c = sh(WHITE, .95)
    if 10.6 < r < 11.4: c = sh(WHITE, .7)
    return bolts(x, y, {(1, 1), (14, 1), (1, 14), (14, 14)}, LIGHT, BLUE) or c
T("block/yoke_bend", yoke_bend)
# ---------------------------------------------------------------- the see-through tube: only frames and a highlight are opaque
def glass(x, y):
    if y in (0, 1, 14, 15): return sh(LIGHT, 1.1 if y in (0, 14) else .8)
    if x == 9: return (226, 248, 252, 255) if y not in (6, 9) else None
    if x == 7 and 3 <= y <= 5: return (180, 224, 236, 255)
    return (0, 0, 0, 0)
T("block/tube_glass", glass, noise=0)
def burnt(name, fn, amount=.75):
    """the same metal after the beam went through it: soot in soft blotches, a few glowing cracks"""
    r = random.Random(name); spots = [(r.uniform(0, 16), r.uniform(0, 16), r.uniform(2.5, 5)) for _ in range(6)]
    def f(x, y):
        k = max(max(0, 1 - math.hypot((x - a + 8) % 16 - 8, (y - b + 8) % 16 - 8) / s) for a, b, s in spots)
        c = mix(fn(x, y), SOOT, min(.96, amount * .55 + k))
        return mix(EMBER, (255, 214, 120), r.random() * .4) if .60 < k < .70 and r.random() < .55 else c
    T("block/" + name + "_burnt", f)
burnt("collar", lambda x, y: sh(STEEL, 1.25 if y % 4 == 0 else .74 if y % 4 == 3 else 1))
burnt("yoke", yoke); burnt("yoke_top", yoke_top); burnt("yoke_bend", yoke_bend)
# ---------------------------------------------------------------- cavity
T("block/niobium", lambda x, y: sh(NIOB, 1.3 if x % 8 == 2 else 1.12 if x % 8 in (1, 3) else .82 if x % 8 == 6 else 1))
burnt("niobium", lambda x, y: sh(NIOB, 1.3 if x % 8 == 2 else .82 if x % 8 == 6 else 1))
def fin(x, y):
    d = math.hypot(x - 7.5, y - 7.5)
    return sh(NIOB, (1.18, .92, .74)[int(d) % 3])
T("block/fin", fin); burnt("fin", fin)
T("block/frost", lambda x, y: mix(FROST, (255, 255, 255), .6 if (x * 7 + y * 3) % 5 == 0 else .1) if x % 7 else sh(FROST, .84))
T("block/warning", lambda x, y: sh((238, 184, 40), 1) if (x + y) % 8 < 4 else sh((38, 36, 36), 1))
# ---------------------------------------------------------------- injector
T("block/ceramic", lambda x, y: sh(WHITE, (1.05, 1, .86, .62)[y % 4]))
def paint(x, y):
    c = lit(x, y, TEAL)
    if y in (4, 5): c = sh(WHITE, .95)
    return c
T("block/teal", paint)
def hopper_top(x, y):
    d = min(x, y, 15 - x, 15 - y)
    return sh(LIGHT, 1.05) if d < 3 else sh(DARK, 1.15 - .16 * (d - 3))
T("block/hopper_top", hopper_top)
def arrow(x, y):
    c = lit(x, y, STEEL)
    if (6 <= x <= 9 and 3 <= y <= 8) or (8 <= y <= 12 and abs(x - 7.5) <= 12.5 - y): c = GLOW
    return c
T("block/arrow_in", arrow, noise=0)
# ---------------------------------------------------------------- detector, its hall parts
def red(x, y):
    c = lit(x, y, RED, hi=1.3, lo=.62)
    if y in (7, 8): c = sh(LIGHT, .9 if y == 7 else .7)
    return bolts(x, y, {(2, 2), (13, 2), (2, 11), (13, 11)}, LIGHT, RED) or c
T("block/red_iron", red)
def det_end(x, y):
    d = math.hypot(x - 7.5, y - 7.5); a = (math.atan2(y - 7.5, x - 7.5) / math.tau * 12) % 1
    if d < 2.4: return sh(DARK, .9)
    if d < 3.9: return sh(TEAL, 1.3 if a > .5 else 1)
    if d < 5.6: return sh(GOLD, 1.12 if a > .15 else .6)
    return sh(RED, 1.1 if a > .12 else .55)
T("block/detector_end", det_end)
T("block/gold_cells", lambda x, y: sh(GOLD, .6 if x % 4 == 3 or y % 4 == 3 else 1.15 if x % 4 == 0 or y % 4 == 0 else 1))
def silicon(x, y):
    if x % 8 == 7 or y % 8 == 7: return sh(DARK, 1)
    if (x % 8, y % 8) in {(1, 1), (5, 5)}: return BRASS + (255,)
    if y % 8 == 3 and x % 8 < 6: return sh((120, 226, 180), .9)
    return sh(GREEN, 1.15 if (x + y) % 3 else .9)
T("block/silicon", silicon)
T("block/gap", lambda x, y: sh(DARK, .7 if y % 2 else .95))
# ---------------------------------------------------------------- cryo pump
def dewar(x, y):
    c = sh(WHITE, 1.05 if x % 8 in (1, 2) else .84 if x % 8 == 6 else .97)
    if y in (4, 11): c = sh(STEEL, 1.1)
    if y > 11 and (x * 5 + y * 3) % 4 == 0: c = sh(FROST, 1.05)
    return c
T("block/dewar", dewar)
def gauge(x, y):
    d = math.hypot(x - 7.5, y - 7.5)
    if d > 7.4: return sh(BRASS, .9)
    if d > 6: return sh(BRASS, 1.15)
    if abs((x - 7.5) - (7.5 - y) * .8) < .9 and x > 7: return (206, 40, 40)
    return sh(WHITE, .8 if d > 5 and (x + y) % 3 == 0 else 1)
T("block/gauge", gauge)
# ---------------------------------------------------------------- control desk
def desk(x, y):
    c = lit(x, y, (74, 82, 92))
    if 3 <= x <= 12 and y in (5, 7, 9): c = sh(DARK, .8)
    if (x, y) == (12, 12): c = (255, 170, 60)
    return c
T("block/desk", desk)
def keys(x, y):
    if x in (0, 15) or y in (0, 15): return sh((74, 82, 92), .8)
    if x > 11: return [(214, 60, 48), (238, 184, 40), (92, 210, 120), (92, 170, 230)][(y // 3) % 4] if x % 2 and y % 3 else sh(DARK, .9)
    if y > 10: return sh(DARK, 1.1) if x % 5 else sh(BRASS, 1)
    return sh((190, 196, 200), .95 if (x + y) % 4 else .8) if x % 2 and y % 2 else sh(DARK, .9)
T("block/keys", keys)
def screen(on):
    def f(x, y):
        if x in (0, 15) or y in (0, 15): return sh(DARK, .8)
        bg = (12, 34, 42) if on else (22, 26, 30)
        d = math.hypot(x - 7.5, y - 7.5)
        if 4.1 < d < 5.3: return GLOW if on else (46, 58, 62)
        if on and (x, y) in {(12, 7), (12, 8)}: return (255, 244, 190)
        if on and (x, y) in {(3, 4), (3, 5)}: return (255, 170, 60)
        return sh(bg, 1.35 if y % 2 else 1)
    return f
T("block/screen_off", screen(False), noise=.01); T("block/screen_on", screen(True), noise=0)
def graph(on):
    def f(x, y):
        if x in (0, 15) or y in (0, 15): return sh(DARK, .8)
        h = 12 - int(9 * (1 - math.exp(-(x - 1) / 4)))
        if y == h: return ((120, 255, 150) if on else (46, 58, 50)) + (255,)
        if on and y > h: return sh((20, 70, 46), 1.3 if y % 2 else 1)
        return sh((12, 28, 26) if on else (22, 26, 30), 1.3 if x % 4 == 0 or y % 4 == 0 else 1)
    return f
T("block/graph_off", graph(False), noise=.01); T("block/graph_on", graph(True), noise=0)

# ---------------------------------------------------------------- the big detector, drawn on a mesh. u goes round, v goes along
def big_yoke(x, y):
    c = sh(RED, 1.06 - .06 * ((y // 16) % 2))
    if y % 16 == 0: c = sh(RED, 1.4)
    if y % 16 == 15: c = sh(RED, .5)
    if x % 32 in (0,): c = sh(RED, .55)
    if x % 32 == 1: c = sh(RED, 1.3)
    m = (x % 32, y % 16)
    if 6 <= m[0] <= 25 and 4 <= m[1] <= 11:
        c = sh(STEEL, 1.15 if m[1] == 4 or m[0] == 6 else .7 if m[1] == 11 or m[0] == 25 else 1)
        if m[1] in (7, 8) and 9 <= m[0] <= 22: c = sh(GOLD, 1 if m[0] % 3 else .6)
    if m in {(3, 3), (3, 12), (28, 3), (28, 12)}: c = sh(LIGHT, 1.2)
    return c
T("entity/hall_yoke", big_yoke, 64)
def big_coil(x, y):
    if y % 32 in (0, 31): return sh(LIGHT, 1.25 if y % 32 == 0 else .6)
    if 4 <= y % 32 <= 27: return sh(COPPER, (1.3, 1.02, .55)[(y % 32 - 4) % 3]) if x % 16 > 1 else sh((222, 208, 176), 1)
    return sh(LIGHT, 1.05 if x % 4 else .85)
T("entity/hall_coil", big_coil, 64)
def big_calo(x, y):
    if x % 8 == 7 or y % 8 == 7: return sh(GOLD, .5)
    if x % 8 == 0 or y % 8 == 0: return sh(GOLD, 1.25)
    return sh(GOLD, .92 + .1 * ((x // 8 * 5 + y // 8 * 3) % 3))
T("entity/hall_calo", big_calo, 64)
def big_track(x, y):
    m = (x % 16, y % 16)
    if m[0] == 15 or m[1] == 15: return sh(DARK, .9)
    if m[1] in (4, 9): return sh((110, 236, 190), 1 if m[0] % 2 else .7)
    if m in {(2, 2), (12, 2), (2, 12), (12, 12)}: return sh(BRASS, 1.2)
    return sh(GREEN, 1.25 if (x + y) % 3 else .95)
T("entity/hall_track", big_track, 64)
def big_end(x, y):
    """the whole end face, 2.5 blocks from the middle to the edge of the picture"""
    dx, dy = (x - 63.5) / 25.6, (y - 63.5) / 25.6; r = math.hypot(dx, dy); a = math.atan2(dy, dx) / math.tau * 16 + .5; f = a % 1
    edge = min(f, 1 - f) * r * math.tau / 16   # blocks from the nearest spoke
    if r < .34: return sh(DARK, .9)
    if r < .92: return sh((110, 236, 190), .95) if abs((r * 12) % 1 - .5) < .14 else sh(GREEN, 1.2 if edge > .02 else .6)
    if r < 1.38: return sh(GOLD, .5) if edge < .025 or (r * 7) % 1 < .16 else sh(GOLD, 1.12 - .1 * (int(a) % 2))
    if r < 1.72: return sh(COPPER, (1.3, 1.02, .55)[int(r * 24) % 3])
    if edge < .03: return sh(RED, .45)
    if edge < .07: return sh(RED, 1.35)
    if 1.95 < r < 2.02 or 2.2 < r < 2.25: return sh(LIGHT, .9)
    if .12 < edge < .17 and abs((r * 5) % 1 - .5) < .14: return sh(LIGHT, 1.25)
    return sh(RED, 1.05 - .1 * (int(a) % 2))
T("entity/hall_end", big_end, 128)
# ---------------------------------------------------------------- strange matter: a lump that does not agree about being a lump
def strange(x, y):
    dx, dy = x - 7.5, y - 7.6; r = math.hypot(dx, dy); a = math.atan2(dy, dx)
    edge = 5.1 + .9 * math.sin(a * 3 + .6) + .4 * math.sin(a * 7)
    if r > edge + 1: return None if (x * 7 + y * 11) % 29 else (150, 90, 230, 255)
    if r > edge: return (30, 14, 48)
    swirl = math.sin(a * 2 + r * 1.35)
    if r < 1.5: return (255, 250, 255)
    c = mix((86, 30, 150), (236, 92, 220), (swirl + 1) / 2)
    if swirl > .82: c = mix(c, (150, 255, 240), .75)
    return sh(c, 1.25 - .07 * (dx + dy) / 2)
T("item/strange_matter", strange, noise=.02)
print("textures done")
