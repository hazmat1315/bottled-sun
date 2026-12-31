"""Draws the textures of the ring itself. All of them are laid out along the tube (x) and round it (y), 16 dots to a block.
y 0 is the outside of the ring, a quarter of the height is the top. Run: python3 tools/ring_textures.py"""
import math, pathlib, random
from PIL import Image
OUT = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/haldencollider/textures/block"
W = (232, 237, 242); SEAM = (150, 162, 176); SOFT = (208, 216, 224); HI = (252, 254, 255); INK = (70, 80, 94)
DARK = (44, 50, 60); DARKER = (26, 30, 38); CYAN = (96, 232, 255); ICE = (190, 230, 246); ORANGE = (255, 142, 44); BLUE = (64, 116, 236); VIOLET = (190, 120, 255); GOLD = (228, 178, 84); COPPER = (216, 128, 74)
def cl(v): return max(0, min(255, int(round(v))))
def sh(c, k): return tuple(cl(x * k) for x in c[:3])
def mix(a, b, t): return tuple(cl(a[i] + (b[i] - a[i]) * t) for i in range(3))
class P:
    def __init__(s, name, w, h, base, noise=.012):
        s.name, s.w, s.h = name, w, h; s.r = random.Random(name); s.n = noise
        s.p = [[(base(x, y) if callable(base) else base) for x in range(w)] for y in range(h)]
    def px(s, x, y, c, a=1.0):
        x = int(x); y = int(y) % s.h
        if 0 <= x < s.w: s.p[y][x] = c if len(c) == 4 else mix(s.p[y][x], c, a)
    def rect(s, x0, y0, x1, y1, c, a=1.0):
        for y in range(int(y0), int(y1)):
            for x in range(int(x0), int(x1)): s.px(x, y, c, a)
    def panel(s, x0, y0, x1, y1, c=W, seam=SEAM):
        """a plate with a dark joint on two sides and light on the other two"""
        s.rect(x0, y0, x1, y1, c)
        for x in range(x0, x1): s.px(x, y0, HI); s.px(x, y1 - 1, seam)
        for y in range(y0, y1): s.px(x0, y, HI, .8); s.px(x1 - 1, y, seam)
    def bolts(s, pts, c=SEAM):
        for x, y in pts: s.px(x, y, c); s.px(x, y - 1, HI)
    def text(s, t, x, y, c=INK, side=0):
        """readable from outside: the outer side is seen mirrored, the inner one upside down"""
        F = {"0": "757", "1": "262", "2": "327", "3": "737", "4": "571", "5": "723", "6": "467", "7": "711", "8": "777", "9": "771", "H": "575", "W": "577", "K": "565", "-": "070", "X": "525"}
        n = len(t) * 4 - 1
        for i, ch in enumerate(t):
            for r, bits in enumerate(F[ch]):
                for b in range(3):
                    if int(bits) >> (2 - b) & 1:
                        dx = i * 4 + b
                        s.px(x + (dx if side == 2 else n - 1 - dx), y - 4 + r if side == 2 else y - r, c)
    def save(s):
        im = Image.new("RGBA", (s.w, s.h)); q = im.load()
        for y in range(s.h):
            for x in range(s.w):
                c = s.p[y][x]
                if len(c) == 4: q[x, y] = c
                else: q[x, y] = sh(c, 1 + s.r.uniform(-s.n, s.n)) + (255,)
        OUT.mkdir(parents=True, exist_ok=True); im.save(OUT / (s.name + ".png"))

# ---------------------------------------------------------------- the white skin: four panels, each 40 dots round
def hull(name, kind):
    t = P(name, 48, 160, W)
    for side in range(4):
        m = side * 40                                         # middle of this panel, in dots round
        def y(v): return m + v
        t.rect(0, y(-20), 48, y(20), W)
        if kind == 0:
            for a, b in ((3, 17), (17, 31), (31, 45)): t.panel(a, y(-16), b, y(-5)); t.panel(a, y(5), b, y(17))
            t.panel(3, y(-5), 45, y(5), SOFT)
            for x in range(8, 40, 2): t.px(x, y(-1), SEAM); t.px(x, y(1), SEAM)
            t.rect(34, y(8), 42, y(14), mix(W, DARK, .1))
            for k in range(4): t.rect(35, y(8 + k * 2) - 0, 42, y(9 + k * 2), INK)
            t.text("07", 6, y(12), INK, side); t.rect(20, y(-13), 28, y(-12), CYAN); t.rect(20, y(-10), 25, y(-9), ORANGE)
        elif kind == 1:
            t.panel(3, y(-16), 24, y(17)); t.panel(24, y(-16), 45, y(0)); t.panel(24, y(0), 45, y(17))
            t.rect(28, y(4), 41, y(13), DARK); t.rect(29, y(5), 40, y(12), DARKER)
            for k in range(3): t.rect(30, y(6 + k * 2), 30 + (8, 5, 9)[k], y(7 + k * 2), (CYAN, CYAN, ORANGE)[k])
            t.text("HW-3", 5, y(11), INK, side); t.rect(6, y(-12), 21, y(-11), SEAM); t.rect(6, y(-9), 21, y(-8), SEAM); t.rect(6, y(-6), 21, y(-5), SEAM)
            t.bolts([(27, y(-3)), (42, y(-3)), (27, y(-13)), (42, y(-13))])
        elif kind == 2:                                       # frost creeping in from both ends
            t.panel(3, y(-16), 24, y(17)); t.panel(24, y(-16), 45, y(17))
            t.text("4K", 8, y(9), BLUE, side)
            t.rect(27, y(-4), 42, y(4), BLUE); t.rect(28, y(-3), 41, y(3), sh(BLUE, 1.25)); 
            for k in range(29, 41, 3): t.rect(k, y(-3), k + 1, y(3), HI)
        for v in range(-20, 20):                              # shadow next to the grooves
            if abs(v) > 16: t.rect(0, y(v), 48, y(v) + 1, SEAM, .35)
        # orange ticks beside the collar
        for v in range(-14, 14, 4): t.rect(0, y(v), 2, y(v) + 2, ORANGE if side % 2 == 0 and kind != 2 else INK, .9); t.rect(46, y(v), 48, y(v) + 2, ORANGE if side % 2 == 0 and kind != 2 else INK, .9)
    if kind == 2:
        r = random.Random(5)
        for yy in range(160):
            d = 7 + 4 * math.sin(yy * .31) + 3 * math.sin(yy * .83 + 1) + r.random() * 2
            for x in range(48):
                e = min(x, 47 - x)
                if e < d: t.px(x, yy, HI if (x + yy) % 5 == 0 else ICE, .85 if e < d - 3 else .5)
    t.save()
hull("ring_hull", 0); hull("ring_hull_b", 1); hull("ring_frost", 2)

# ---------------------------------------------------------------- collars, light, edges
t = P("ring_collar", 16, 160, DARK)
for y in range(160):
    k = y % 20
    for x in range(16):
        c = sh(DARK, 1.35 if x in (1, 14) else .6 if x in (3, 12) else 1.0)
        if x in (7, 8): c = DARKER
        t.px(x, y, c)
    if 6 <= k < 14: t.rect(5, y, 6, y + 1, CYAN); t.rect(10, y, 11, y + 1, CYAN)
    if k in (1, 2): t.rect(1, y, 15, y + 1, sh(DARK, 1.5))
t.save()
def light(name, c, w=48, h=160):
    t = P(name, w, h, c, 0)
    for y in range(h):
        for x in range(w): t.px(x, y, mix(c, HI, .55) if x % 12 not in (0, 11) else sh(c, .72))
    t.save()
light("ring_light", CYAN)
t = P("ring_violet", 16, 16, mix(VIOLET, HI, .35), 0); t.save()
t = P("ring_edge", 48, 16, lambda x, y: sh(DARK, 1.1 if x % 6 else .7)); t.save()
t = P("ring_dark", 16, 16, lambda x, y: sh(DARK, 1.35 if y == 0 or x == 0 else .7 if y == 15 or x == 15 else 1)); t.bolts([(3, 3), (12, 3), (3, 12), (12, 12)], sh(DARK, .6)); t.save()
t = P("ring_white", 16, 16, lambda x, y: HI if y == 0 or x == 0 else SEAM if y == 15 or x == 15 else W); t.save()
t = P("ring_clamp", 16, 16, W); t.panel(0, 0, 16, 16); t.rect(4, 5, 12, 11, DARK); t.rect(6, 7, 10, 9, CYAN); t.save()
t = P("ring_leg", 16, 16, lambda x, y: sh(W, 1.05 if x < 2 else .84 if x > 13 else 1)); t.rect(6, 1, 10, 15, DARK); t.rect(7, 2, 9, 14, sh(DARK, 1.4)); t.save()
t = P("ring_spine", 48, 16, W)
t.panel(0, 0, 48, 16)
for x in range(4, 44, 10): t.rect(x, 3, x + 7, 13, DARK); [t.rect(x + 1, 4 + k * 2, x + 6, 5 + k * 2, sh(DARK, 1.7)) for k in range(5)]
t.rect(1, 1, 47, 2, CYAN); t.rect(1, 14, 47, 15, CYAN); t.save()

# ---------------------------------------------------------------- windows
t = P("ring_inside", 32, 16, DARKER)
for x in range(32):
    for y in range(16):
        c = sh(COPPER, (1.15, .8, .4, .3)[x % 4]) if y in range(1, 5) or y in range(11, 15) else sh(DARK, .7)
        if 5 <= y <= 10: c = mix(sh(DARK, .8), CYAN, .25 if y in (6, 9) else .5 if y in (7, 8) else .1)
        t.px(x, y, c)
t.save()
t = P("ring_beam", 16, 16, lambda x, y: HI if 6 <= y <= 9 else mix(CYAN, HI, .5) if 3 <= y <= 12 else CYAN, 0); t.save()
t = P("ring_glass", 32, 16, (0, 0, 0, 0), 0)
for y in range(16):
    for x in range(32):
        if x in (0, 31) or y in (0, 15): t.px(x, y, DARK + (255,))
        elif (x + y) % 32 in (9, 10, 13) and y < 8: t.px(x, y, HI + (255,))
t.save()

# ---------------------------------------------------------------- magnet
t = P("ring_coil", 48, 160, lambda x, y: sh(COPPER, (1.25, 1.0, .5)[x % 3])); t.save()
t = P("ring_rib", 16, 160, W)
for y in range(160):
    for x in range(16): t.px(x, y, HI if x in (3, 4) else SEAM if x in (12, 11) else W)
    if y % 20 in (0,): t.rect(0, y, 16, y + 1, SEAM)
    if y % 20 in (1,): t.rect(0, y, 16, y + 1, HI)
    if y % 40 in range(16, 24): t.rect(6, y, 10, y + 1, BLUE)
t.save()
t = P("ring_yoke", 48, 16, DARK); t.panel(0, 0, 48, 16, DARK, DARKER)
for x in range(48): t.px(x, 0, sh(DARK, 1.6))
t.rect(4, 4, 44, 12, sh(DARK, .75)); t.rect(6, 6, 42, 10, BLUE); t.rect(7, 7, 41, 9, mix(BLUE, HI, .55))
for x in range(12, 42, 6): t.rect(x, 5, x + 1, 11, DARKER)
t.save()

# ---------------------------------------------------------------- accelerator
t = P("ring_niobium", 80, 160, W)
for y in range(160):
    for x in range(80):
        k = x % 16 / 15; g = .62 + .5 * math.sin(math.pi * k); c = mix((196, 176, 232), (246, 226, 190), .5 + .5 * math.sin(y / 160 * math.pi * 4))
        t.px(x, y, sh(c, g))
    if y % 20 == 0: t.rect(0, y, 80, y + 1, (150, 130, 180), .5)
t.save()
t = P("ring_rail", 48, 16, W); t.panel(0, 0, 48, 16)
for x in range(3, 45, 7): t.rect(x, 4, x + 5, 12, SOFT); t.rect(x + 1, 6, x + 4, 10, VIOLET); t.rect(x + 1, 7, x + 4, 8, mix(VIOLET, HI, .6))
t.save()

# ---------------------------------------------------------------- pump
t = P("ring_pod", 32, 32, lambda x, y: sh(W, 1.04 - .2 * abs((y % 32) / 31 - .25)))
t.rect(5, 0, 7, 32, BLUE); t.rect(25, 0, 27, 32, BLUE); t.rect(12, 0, 20, 32, ICE)
for y in range(0, 32, 4): t.rect(12, y, 20, y + 1, SEAM)
t.save()
t = P("ring_pod_end", 16, 16, W); t.rect(4, 4, 12, 12, BLUE); t.rect(6, 6, 10, 10, mix(BLUE, HI, .6)); t.save()
t = P("ring_vent", 32, 32, W); t.panel(0, 0, 32, 32); t.rect(3, 3, 29, 29, DARK)
for y in range(5, 28, 4): t.rect(5, y, 27, y + 2, sh(DARK, 1.8)); t.rect(5, y + 2, 27, y + 3, ICE)
t.save()

# ---------------------------------------------------------------- injector
t = P("ring_port", 32, 32, W); t.panel(0, 0, 32, 32); 
for i in range(-32, 64):
    for y in range(32):
        for x in range(32):
            if (3 <= x < 29 and 3 <= y < 29) and not (7 <= x < 25 and 7 <= y < 25) and i == 0: t.px(x, y, ORANGE if (x + y) // 3 % 2 else DARKER)
t.rect(7, 7, 25, 25, DARK); t.rect(9, 9, 23, 23, DARKER)
for k in range(4): t.rect(11 + k, 11 + k, 21 - k, 21 - k, mix(DARKER, ORANGE, (k + 1) / 4))
t.rect(15, 15, 17, 17, HI); t.save()

# ---------------------------------------------------------------- detector
t = P("ring_plate", 48, 256, W)
for i in range(8):
    m = i * 32
    def y(v): return m + v
    t.panel(0, y(-15), 48, y(15)); t.panel(3, y(-12), 25, y(12), W); t.panel(25, y(-12), 37, y(12), SOFT)
    if i % 2 == 0:
        t.rect(7, y(-7), 21, y(7), DARK); t.rect(8, y(-6), 20, y(6), DARKER)
        for k in range(5): t.rect(9, y(-5 + k * 2), 9 + (9, 6, 10, 4, 8)[k], y(-4 + k * 2), (CYAN, CYAN, ORANGE, CYAN, CYAN)[k])
    else:
        for k in range(-8, 9, 4): t.rect(7, y(k), 21, y(k) + 2, INK)
    for k in range(-9, 9, 3): t.rect(28, y(k), 34, y(k) + 1, SEAM)
    t.rect(39, y(-13), 41, y(13), ORANGE); t.rect(42, y(-13), 43, y(13), INK)
    t.rect(1, y(-9), 2, y(9), CYAN)
t.save()
t = P("ring_plate_end", 16, 16, lambda x, y: sh(DARK, 1 + .5 * (x % 4 == 0))); t.rect(11, 0, 13, 16, ORANGE); t.save()
t = P("ring_frame", 48, 160, W)
for y in range(160):
    if y % 20 in (0, 1): t.rect(0, y, 48, y + 1, SEAM)
    if y % 20 in range(7, 13): t.rect(20, y, 28, y + 1, CYAN)
t.save()
t = P("ring_track", 64, 96, DARKER)
for y in range(96):
    for x in range(64):
        g = max(0, 1 - abs(x - 31.5) / 20); c = mix((24, 58, 56), CYAN, g * .55)
        if x % 4 == 3 or y % 6 == 5: c = sh(c, .45)
        elif (x // 4 * 7 + y // 6 * 5) % 11 == 0: c = mix(c, HI, .5 * g + .15)
        t.px(x, y, c)
t.save()
t = P("ring_calo", 32, 160, GOLD)
for y in range(160):
    for x in range(32): t.px(x, y, sh(GOLD, .5 if x % 5 == 4 or y % 8 == 7 else 1.2 if x % 5 == 0 or y % 8 == 0 else 1))
t.save()
t = P("ring_hoop", 16, 160, CYAN, 0)
for y in range(160): t.rect(0, y, 16, y + 1, HI if y % 40 < 6 else mix(CYAN, HI, .45) if y % 40 < 14 else CYAN if y % 40 < 30 else sh(CYAN, .55))
t.save()
t = P("ring_burn", 32, 32, (0, 0, 0, 0), 0); r = random.Random(3)
for y in range(32):
    for x in range(32):
        d = math.hypot(x - 16, y - 16) + r.uniform(-3.5, 3.5)
        if d < 5: t.px(x, y, (255, 150, 60, 255))
        elif d < 7: t.px(x, y, (200, 70, 24, 255))
        elif d < 13: t.px(x, y, (30, 26, 26, 255))
t.save()

# ---------------------------------------------------------------- the desk
def top(name, on):
    t = P(name, 32, 32, DARKER); t.rect(0, 0, 32, 2, W); t.rect(0, 30, 32, 32, W); t.rect(0, 0, 2, 32, W); t.rect(30, 0, 32, 32, W)
    c = CYAN if on else sh(CYAN, .55)
    t.rect(4, 4, 19, 19, (10, 34, 44))
    for a in range(64):
        x, y = 11.5 + 5.6 * math.cos(a * math.pi / 32), 11.5 + 5.6 * math.sin(a * math.pi / 32); t.px(round(x), round(y), c)
    t.rect(16, 9, 19, 14, ORANGE if on else sh(ORANGE, .55)); t.rect(11, 11, 13, 13, HI if on else c)
    for k in range(6): t.rect(21, 4 + k * 2, 21 + (7, 4, 6, 3, 7, 5)[k], 5 + k * 2, (c, c, ORANGE, c, VIOLET, c)[k])
    for yy in range(3):
        for x in range(8): t.rect(4 + x * 3, 21 + yy * 3, 6 + x * 3, 23 + yy * 3, (SOFT, W, SOFT)[yy] if (x + yy) % 5 else (CYAN if x < 4 else ORANGE))
    t.save()
top("desk_top", False); top("desk_top_on", True)
t = P("desk_side", 16, 16, lambda x, y: HI if x == 0 or y == 0 else SEAM if x == 15 or y == 15 else W); t.rect(3, 4, 13, 5, CYAN); t.rect(3, 7, 9, 8, SEAM); t.rect(3, 9, 9, 10, SEAM); t.rect(11, 7, 13, 13, DARK); t.save()
t = P("desk_front", 16, 16, W); t.panel(0, 0, 16, 16); t.panel(1, 3, 15, 15); t.rect(3, 5, 13, 6, CYAN); t.rect(4, 8, 12, 13, DARK)
for k in range(3): t.rect(5, 8 + k * 2, 11, 9 + k * 2, sh(DARK, 1.7))
t.save()
t = P("desk_back", 16, 16, W); t.panel(0, 0, 16, 16); t.rect(5, 6, 11, 14, DARK); t.rect(6, 7, 10, 13, DARKER); t.rect(7, 8, 9, 12, CYAN); t.save()
t = P("desk_lamp", 16, 16, lambda x, y: HI if math.hypot(x - 7.5, y - 7.5) < 3 else CYAN if math.hypot(x - 7.5, y - 7.5) < 6 else DARK, 0); t.save()

# ---------------------------------------------------------------- what goes into the detector
OUT = OUT.parent / "item"
C0 = (0, 0, 0, 0)
t = P("detector_tracker", 16, 16, C0, 0)
for y in range(2, 14):
    for x in range(1, 15):
        e = x in (1, 14) or y in (2, 13)
        c = W if e else sh((30, 84, 86), .6) if x % 4 == 1 or y % 4 == 1 else mix((30, 84, 86), CYAN, .25 + .3 * ((x * 5 + y * 3) % 7 == 0))
        t.px(x, y, c + (255,))
for x in range(3, 13, 2): t.px(x, 14, GOLD + (255,)); t.px(x, 1, GOLD + (255,))
t.px(12, 4, HI + (255,)); t.px(11, 5, HI + (255,)); t.save()
t = P("detector_yoke", 16, 16, C0, 0)
for y in range(1, 15):
    for x in range(1, 15):
        if (x < 3 or x > 12) and (y < 3 or y > 12) and (min(x, 15 - x) + min(y, 15 - y)) < 4: continue
        c = HI if y == 1 or x == 1 else SEAM if y == 14 or x == 14 else W
        t.px(x, y, c + (255,))
for y in range(4, 12):
    for x in range(4, 9): t.px(x, y, (DARK if y % 2 else sh(DARK, 1.6)) + (255,))
for y in range(2, 14): t.px(11, y, ORANGE + (255,)); t.px(12, y, INK + (255,))
t.save()
