"""The picture for the pack: every part, then a small ring at work with its detector hall open. Run: python3 tools/scene.py folder_with_hall_json out.png"""
import sys, math, pathlib
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, str(pathlib.Path(__file__).parent))
from render import View, quads
from render_hall import load
TURN = {"n": (0, -1), "e": (1, 0), "s": (0, 1), "w": (-1, 0)}
def ring(w, h):
    """[(x, z, model, y rotation)] clockwise from the north west corner"""
    out = [(0, 0, "bending_magnet_corner", 90)]
    north = {3: "injector", 5: "accelerator_cavity", 6: "accelerator_cavity", 8: "accelerator_cavity", 9: "accelerator_cavity", 11: "cryo_pump", 13: "bending_magnet_straight"}
    out += [(i, 0, north.get(i, "beam_pipe_straight"), 90) for i in range(1, w - 1)] + [(w - 1, 0, "bending_magnet_corner", 180)]
    east = {4: "cryo_pump", 6: "accelerator_cavity", 7: "accelerator_cavity"}
    out += [(w - 1, i, east.get(i, "beam_pipe_straight"), 0) for i in range(1, h - 1)] + [(w - 1, h - 1, "bending_magnet_corner", 270)]
    south = {w - 5: "collider_controller_on"}
    out += [(i, h - 1, south.get(i, "beam_pipe_straight"), 180 if i in south else 90) for i in range(w - 2, 0, -1) if i != 7] + [(0, h - 1, "bending_magnet_corner", 0)]
    return out + [(0, i, "accelerator_cavity" if i in (4, 5, 7) else "beam_pipe_straight", 0) for i in range(h - 2, 0, -1)]
def ball(v, p, r, col, a):
    n = 16; c = np.array(p, float); R = v.R.T; L = []
    for i in range(n):
        q = [c] + [c + R @ (np.array([math.cos(t), math.sin(t), 0]) * r) for t in (i / n * math.tau, (i + 1) / n * math.tau, (i + 1) / n * math.tau)]
        L.append((np.array(q), np.array([[a, 0], [0, 0], [0, 0], [0, 0]]), col, 1))
    v.glow(L)
def scene(folder):
    w, h = 17, 12; v = View(1500, 900, 205, 27, 62, (w / 2 - .4, .6, h / 2 + .6), bg=(24, 28, 36))
    floor = [(np.array([[x, -2, z], [x, -2, z + 1], [x + 1, -2, z + 1], [x + 1, -2, z]], float), np.zeros((4, 2)), ((.21, .235, .27, 1) if (x + z) % 2 else (.19, .215, .25, 1)), 0) for x in range(-3, w + 3) for z in range(-3, h + 4)]
    v.draw(floor); R = ring(w, h)
    for x, z, m, y in R:
        v.draw(quads(m, y, (x, 0, z)))
        if (x + z) % 4 == 0 and m == "beam_pipe_straight":        # legs
            for a, b in ((.3, .44), (.56, .7)):
                P = lambda *q: np.array(q, float)
                s = [(np.array([[x + a, 0, z + .6], [x + a, -2, z + .6], [x + b, -2, z + .6], [x + b, 0, z + .6]], float), None), (np.array([[x + b, 0, z + .4], [x + b, -2, z + .4], [x + a, -2, z + .4], [x + a, 0, z + .4]], float), None), (np.array([[x + a, 0, z + .4], [x + a, -2, z + .4], [x + a, -2, z + .6], [x + a, 0, z + .6]], float), None)]
                v.draw([(q, np.array([[0, 0], [0, 1], [.2, 1], [.2, 0]]), "block/steel_dark", 0) for q, _ in s])
    solid, light = load(f"{folder}/hall_open.json", (7.5, .5, h - .5), True); v.draw(solid)
    col = (.45, .55, 1.0); path = [(i + .5, .5) for i in range(w - 1)] + [(w - .5, i + .5) for i in range(h - 1)] + [(i + .5, h - .5) for i in range(w - 1, 0, -1)] + [(.5, i + .5) for i in range(h - 1, 0, -1)]
    for i in range(0, len(path), 5):
        for k in range(4):
            j = (i - k * .35) % len(path); a, b = path[int(j)], path[(int(j) + 1) % len(path)]; f = j - int(j); ball(v, (a[0] + (b[0] - a[0]) * f, .5, a[1] + (b[1] - a[1]) * f), .5 - k * .1, col, .85 - k * .2)
        ball(v, (path[i][0], .5, path[i][1]), .17, (1, 1, 1), 1)
    v.glow(light); return v.image()
if __name__ == "__main__":
    names = [("beam_pipe_straight", "Beam Pipe"), ("bending_magnet_corner", "Bending Magnet"), ("accelerator_cavity", "Accelerator Cavity"), ("injector", "Injector"), ("cryo_pump", "Cryo Pump"), ("detector", "Detector"), ("collider_controller_on", "Collider Desk"), ("detector_tracker", "Tracker Shell"), ("detector_yoke", "Iron Yoke"), ("bending_magnet_corner_scorched", "Scorched Magnet")]
    big = scene(sys.argv[1]); W = 300; sheet = Image.new("RGB", (1500, 900 + 2 * W), (30, 34, 42)); sheet.paste(big, (0, 0)); d = ImageDraw.Draw(sheet)
    try: font = ImageFont.truetype("DejaVuSans.ttf", 17)
    except OSError: font = None
    for i, (n, t) in enumerate(names):
        v = View(W, W, 215, 26, 165, (.5, .5, .5)); v.draw(quads(n)); x, y = i % 5 * W, 900 + i // 5 * W; sheet.paste(v.image(), (x, y)); d.text((x + 10, y + 8), t, fill=(225, 230, 235), font=font)
    sheet.save(sys.argv[2])
