"""Draws the detector hall from the numbers that HallMesh.java makes. Run: python3 tools/render_hall.py folder_with_json out.png"""
import json, sys, pathlib
import numpy as np
from PIL import Image
sys.path.insert(0, str(pathlib.Path(__file__).parent))
from render import View, quads
def load(f, off=(0, 0, 0), turn=False):
    solid, light = [], []
    for q in json.load(open(f)):
        P = np.array(q["p"], float).reshape(4, 3)
        if turn: P = np.stack([P[:, 2], P[:, 1], -P[:, 0]], 1)      # tube along x: the same turn as the renderer makes
        P = P + np.array(off)
        if "t" in q: solid.append((P, np.array(q["uv"], float).reshape(4, 2), q["t"], 0))
        else:
            c = np.array(q["c"], np.int64); light.append((P, np.stack([(c >> 24 & 255) / 255, np.zeros(4)], 1), tuple(((c[0] >> s) & 255) / 255 for s in (16, 8, 0)), 1))
    return solid, light
def scene(v, f, pipes=6):
    solid, light = load(f); v.draw(solid)
    for z in list(range(-pipes, 0)) + list(range(1, pipes + 1)): v.draw(quads("beam_pipe_straight", 0, (-.5, -.5, z - .5)))
    v.glow(light)
if __name__ == "__main__":
    d = sys.argv[1]; W, H = 760, 560; out = Image.new("RGB", (W * 2, H * 2))
    for i, (f, yaw, pitch, sc) in enumerate((("hall_shut", 215, 22, 78), ("hall_half", 250, 16, 78), ("hall_open", 262, 14, 82), ("hall_open", 225, 24, 78))):
        v = View(W, H, yaw, pitch, sc, (0, 0, 0)); scene(v, f"{d}/{f}.json"); out.paste(v.image(), (i % 2 * W, i // 2 * H))
    out.save(sys.argv[2])
