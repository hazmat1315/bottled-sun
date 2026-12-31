"""Paints the shuttle and the hauler from the layout that the models hand out. Original pixel art made by arithmetic.
Run through tools/ships.sh. Usage: python3 tools/ships.py layout-folder (needs Pillow)"""
import math, pathlib, random, sys, zlib
from PIL import Image
OUT = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/haldensub/textures"
W, H = 512, 256
DARK = (50, 52, 60)
PAL = {
    "shuttle": dict(hull=(226, 228, 224), trim=(92, 104, 124), stripe=(236, 112, 52), seat=(64, 98, 134), glass=(120, 208, 236), flame=(90, 190, 255), core=(226, 248, 255), engine=(120, 214, 255)),
    "hauler": dict(hull=(198, 168, 92), trim=(104, 100, 96), stripe=(236, 190, 60), seat=(120, 62, 52), glass=(150, 214, 214), flame=(255, 150, 60), core=(255, 240, 200), engine=(255, 176, 92)),
}
BOXA, BOXB, TANK = (176, 72, 52), (58, 126, 132), (214, 210, 196)
SIDE = {"top": 1.06, "under": .74, "west": .93, "east": .93, "north": 1.0, "south": .88}

def shade(c, k): return tuple(max(0, min(255, round(x * k))) for x in c[:3]) + (255,)
def mix(a, b, t): return tuple(round(x + (y - x) * t) for x, y in zip(a[:3], b[:3])) + (255,)

def faces(u, v, w, h, d):
    return {"top": (u + d, v, w, d), "under": (u + d + w, v, w, d), "west": (u, v + d, d, h), "north": (u + d, v + d, w, h), "east": (u + d + w, v + d, d, h), "south": (u + 2 * d + w, v + d, w, h)}

def paint(name):
    P = PAL[name]; im = Image.new("RGBA", (W, H), (0, 0, 0, 0)); px = im.load(); area = 0
    for line in open(pathlib.Path(sys.argv[1]) / f"{name}_layout.txt"):
        mat, *n = line.split(); w, h, d, u, v = map(float, n); r = random.Random(zlib.crc32(line.encode())); area += 2 * (w + d) * (h + d)
        for f, (fu, fv, fw, fh) in faces(u, v, w, h, d).items():
            x0, y0, x1, y1 = math.floor(fu), math.floor(fv), math.ceil(fu + fw), math.ceil(fv + fh); X, Y = x1 - x0, y1 - y0
            seams_x = {s + r.randint(-1, 1) for s in range(9, X - 4, 10)}; seams_y = {s + r.randint(-1, 1) for s in range(8, Y - 4, 9)}
            hatch = (r.randrange(2, X - 6), r.randrange(2, Y - 5)) if X > 14 and Y > 10 else None
            for x in range(X):
                for y in range(Y):
                    edge = x in (0, X - 1) or y in (0, Y - 1); k = SIDE[f] * (1 + r.uniform(-.025, .025)); big = X > 5 and Y > 5
                    if mat == "hull":
                        c = shade(P["hull"], k)
                        if big and (x in seams_x or y in seams_y): c = shade(c, .84)
                        elif big and (x - 1 in seams_x or y - 1 in seams_y): c = shade(c, 1.07)
                        if big and edge: c = shade(c, 1.06 if x == 0 or y == 0 else .86)
                        if hatch and 0 <= x - hatch[0] < 5 and 0 <= y - hatch[1] < 4:
                            c = shade(P["trim"], k * (1.1 if (x - hatch[0]) in (0, 4) or (y - hatch[1]) in (0, 3) else .9))
                        if name == "hauler" and r.random() < .035: c = mix(c, (112, 74, 48), .55)      # honest rust
                        if name == "shuttle" and big and f in ("west", "east") and Y > 7 and y == Y - 3: c = shade(P["stripe"], k)
                    elif mat == "trim":
                        c = shade(P["trim"], k * (1.14 if edge and (x == 0 or y == 0) else .84 if edge else 1))
                    elif mat == "stripe":
                        c = shade(P["stripe"], k * (.86 if edge and big else 1))
                        if big and f in ("west", "east") and y in (Y - 5, Y - 4): c = shade(P["hull"], k)
                    elif mat == "hazard":
                        c = shade((238, 190, 48) if (x + y) // 3 % 2 else (44, 42, 44), k)
                    elif mat in ("boxa", "boxb"):
                        c = shade(BOXA if mat == "boxa" else BOXB, k * (1.08 if x % 3 == 0 else .9 if x % 3 == 2 else 1))
                        if edge or y == 1 or y == Y - 2: c = shade(BOXA if mat == "boxa" else BOXB, k * .7)
                        if f in ("west", "east") and 6 <= x <= 11 and 5 <= y <= 9: c = shade((232, 226, 206), k * (.95 if (x * 7 + y * 3) % 5 else .6))   # a shipping label
                        elif r.random() < .02: c = mix(c, (112, 74, 48), .5)
                    elif mat == "tank":
                        c = shade(TANK, k * (.8 if y % 9 == 0 and f in ("top", "under") else 1))
                        if f in ("top", "under") and y in (4, 5): c = shade((226, 90, 60), k)
                    elif mat == "dark":
                        c = shade(DARK, k * (1.25 if edge and big else 1) * (1.15 if big and (x + y * 2) % 7 == 0 else 1))
                    elif mat == "deck":
                        c = shade((96, 100, 106), k * (1.18 if (x + y) % 4 == 0 and (x // 2 + y) % 2 else 1))
                    elif mat == "liner":
                        c = shade((206, 200, 184), k * (.82 if x % 6 == 0 or y % 7 == 0 else 1))
                        if y == Y // 2: c = shade(P["stripe"], k * .9)
                    elif mat == "seat":
                        c = shade(P["seat"], k * (.76 if edge else 1.12 if x % 4 == 2 and y % 4 == 2 else 1))
                    elif mat == "dash":
                        c = shade((78, 82, 92), k * (1.2 if edge else 1))
                        if f == "top" and not edge and x % 3 == 1 and y % 2 == 1: c = r.choice(((255, 98, 76), (255, 208, 92), (92, 226, 190), (210, 214, 220))) + (255,)
                    elif mat == "screen":
                        c = (18, 46, 54, 255) if not edge else (70, 92, 100, 255)
                        if not edge and (y == Y // 2 and x % 2 or x == X // 2 or (x * 5 + y * 3) % 11 == 0): c = (110, 244, 206, 255)
                    elif mat == "lamp": c = (255, 250, 220, 255) if not edge else (255, 226, 150, 255)
                    elif mat == "beacon": c = (255, 84, 64, 255)
                    elif mat == "laser": c = (255, 120, 84, 255) if edge else (255, 232, 200, 255)
                    elif mat == "engine":
                        c = shade(P["engine"], 1.0 - .22 * min(1, max(abs(x - (X - 1) / 2) / X, abs(y - (Y - 1) / 2) / max(X, Y)) * 2))
                    elif mat == "glass":
                        c = P["glass"] + (58,)
                        if big and (x + y) % 23 in (4, 5, 8): c = (255, 255, 255, 92)
                        if edge and big: c = P["trim"] + (255,)
                    elif mat == "clear":       # what the pilot looks through: only a rim
                        c = P["trim"] + (255,) if edge else (0, 0, 0, 0)
                    elif mat in ("flame", "flamecore"):
                        # along the plume: bright at the bell, gone at the end. In these faces z runs along y (top, under) or x (sides)
                        t = 1 - (y + .5) / Y if f in ("top", "under") else (x + .5) / X if f == "east" else 1 - (x + .5) / X
                        c = (P["flame"] if mat == "flame" else P["core"]) + (max(0, round((150 if mat == "flame" else 215) * (1 - t) ** 1.3)),)
                        if f in ("north", "south"): c = (0, 0, 0, 0)
                    else: raise SystemExit("no paint for " + mat)
                    px[x0 + x, y0 + y] = c
    im.save(OUT / f"entity/{name}.png", optimize=True); print(name, "uses", round(100 * area / W / H), "% of the sheet")

ICONS = {
"shuttle": """
................
............ss..
...........sHs..
..........sHs...
.....ttt..sHs...
....tGGGttHHt...
...tGGwGGtHHHtt.
..tGGwGGGtHHHHtf
.tHGGGGGHHHHHHte
tHHHHHHHHHHHHHte
lHHHssssssHHHHtf
.tHHHHHhhhhhhtt.
...thhHHHHHHs...
....d.tHHHHs.d..
...ddd..tts.ddd.
................
""", "hauler": """
................
....r...........
....t..kkkkkkk..
.ttttttkkkkkkk..
.tHHHHtttttttttt
.tGGGHtaaatbbbtd
tGwGGHtaaatbbbHe
tGGGGHtaaatbbbHe
tHHHHHtaaatbbbHd
tHyHyHtaaatbbbHe
lyHyHytaaatbbbHe
.tttttttttttttHd
..dd.......dd...
..dd.......dd...
.yyyy.....yyyy..
................
"""}
def icon(name):
    P = PAL[name]; r = random.Random(5); im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    col = {"s": P["stripe"], "H": P["hull"], "h": shade(P["hull"], .8), "t": P["trim"], "G": P["glass"], "w": (250, 255, 255), "f": P["flame"], "e": P["core"] if name == "shuttle" else P["engine"], "l": (255, 120, 84),
           "d": DARK, "r": (255, 84, 64), "k": TANK, "a": BOXA, "b": BOXB, "y": (238, 190, 48)}
    for y, row in enumerate(ICONS[name].strip("\n").split("\n")):
        assert len(row) == 16, (name, y, len(row))
        for x, c in enumerate(row):
            if c != ".": im.putpixel((x, y), shade(col[c], 1 + r.uniform(-.03, .03)))
    im.save(OUT / f"item/{name}.png", optimize=True)

for n in PAL: paint(n); icon(n)
