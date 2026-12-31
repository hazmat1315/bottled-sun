"""Draws Strange Matter. The ring has its own file, ring_textures.py. Run: python3 tools/textures.py (needs Pillow)"""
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
