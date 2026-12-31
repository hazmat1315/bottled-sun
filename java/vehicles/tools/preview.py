"""Software preview of the real baked models: python3 tools/preview.py model texture out.png [z shift] (needs numpy and Pillow)
model is a text file from ModelDump. Four outside views and one from the pilot's eyes."""
import sys, math, numpy as np
from PIL import Image
quads = []; rows = [l.split() for l in open(sys.argv[1])]
for i in range(0, len(rows), 4): quads.append((rows[i][0], np.array([[float(q) for q in r[1:6]] for r in rows[i:i + 4]]), np.array([float(q) for q in rows[i][6:9]])))
t = np.asarray(Image.open(sys.argv[2]).convert("RGBA")).astype(float); th, tw = t.shape[:2]
def render(eye, look, fov, size, bg, inside=False):
    w, h = size; f = look - eye; f /= np.linalg.norm(f); r = np.cross(np.array([0., 1, 0]), f); r /= np.linalg.norm(r); d = np.cross(f, r); d = d if d[1] > 0 else -d
    scale = h / 2 / math.tan(math.radians(fov / 2)); img = np.zeros((h, w, 3)) + np.array(bg); zb = np.full((h, w), 1e9); light = np.array([.35, -.85, -.4]); light /= np.linalg.norm(light)
    for pas in (0, 1):
        for lay, q, n in quads:
            see = lay in ("glass", "flame")
            if see != bool(pas) or inside and lay == "flame": continue
            for tri in ((0, 1, 2), (0, 2, 3)):
                p = q[list(tri)]; c = (p[:, :3] - eye) @ np.stack([r, d, f]).T
                if (c[:, 2] < .5).all(): continue
                poly = [np.concatenate([c[i], p[i, 3:5]]) for i in range(3)]
                if (c[:, 2] < .5).any():      # clip at the near plane
                    out = []
                    for i in range(3):
                        A, B = poly[i], poly[(i + 1) % 3]
                        if A[2] >= .5: out.append(A)
                        if (A[2] < .5) != (B[2] < .5): out.append(A + (B - A) * (.5 - A[2]) / (B[2] - A[2]))
                    poly = out
                for k3 in range(1, len(poly) - 1):
                    tr = np.array([poly[0], poly[k3], poly[k3 + 1]]); sx = w / 2 + tr[:, 0] / tr[:, 2] * scale; sy = h / 2 + tr[:, 1] / tr[:, 2] * scale
                    x0, x1, y0, y1 = max(0, int(sx.min())), min(w, int(sx.max()) + 2), max(0, int(sy.min())), min(h, int(sy.max()) + 2)
                    if x0 >= x1 or y0 >= y1: continue
                    X, Y = np.meshgrid(np.arange(x0, x1) + .5, np.arange(y0, y1) + .5); den = (sy[1] - sy[2]) * (sx[0] - sx[2]) + (sx[2] - sx[1]) * (sy[0] - sy[2])
                    if abs(den) < 1e-6: continue
                    a = ((sy[1] - sy[2]) * (X - sx[2]) + (sx[2] - sx[1]) * (Y - sy[2])) / den; b = ((sy[2] - sy[0]) * (X - sx[2]) + (sx[0] - sx[2]) * (Y - sy[2])) / den; g = 1 - a - b
                    z = 1 / (a / tr[0, 2] + b / tr[1, 2] + g / tr[2, 2]); u = (a * tr[0, 3] / tr[0, 2] + b * tr[1, 3] / tr[1, 2] + g * tr[2, 3] / tr[2, 2]) * z; v = (a * tr[0, 4] / tr[0, 2] + b * tr[1, 4] / tr[1, 2] + g * tr[2, 4] / tr[2, 2]) * z
                    with np.errstate(invalid="ignore"): s = t[np.clip(np.nan_to_num(v * th).astype(int), 0, th - 1), np.clip(np.nan_to_num(u * tw).astype(int), 0, tw - 1)]
                    ok = (a >= 0) & (b >= 0) & (g >= 0) & (z < zb[y0:y1, x0:x1]) & (s[..., 3] > 25)
                    k = 1. if lay in ("lamps", "flame") else .58 + .42 * max(0, float(n @ light)) + .1 * abs(float(n[0])); al = s[..., 3:] / 255 if pas else np.ones_like(s[..., 3:])
                    reg = img[y0:y1, x0:x1]; reg[ok] = (s[..., :3] * k * al + reg * (1 - al))[ok]; 
                    if lay != "flame": zb[y0:y1, x0:x1][ok] = z[ok]      # the plume does not hide its own core
    return Image.fromarray(img.clip(0, 255).astype("uint8"))
V = np.array; big = len(sys.argv) > 4 and sys.argv[4] == "hauler"; ship = len(sys.argv) > 4; m = 1.75 if big else 1.1 if ship else 1.; c = V([0., 0, 14.]) if big else V([0., 0, 4.])
eye = V([-7.2, -14.3, -20.]) if big else V([0., -10.3, -3.2]) if ship else V([0., -5.3, -5.6]); bg = (22, 24, 40) if ship else (38, 92, 120)
shots = [(V([-62., -34, -66]) * m + c, c, 40), (V([60., -30, 66]) * m + c, c, 40), (V([-88., -3, 0]) * m + c, c, 40), (V([0.01, -96., -6]) * m + c, c, 40), (V([20., 30, -80]) * m + c, c, 40), (eye, eye + V([0., 0, -10]), 70)]
sheet = Image.new("RGB", (3 * 560, 2 * 420))
for i, (e, l, fv) in enumerate(shots): sheet.paste(render(e, l, fv, (560, 420), bg, i == 5), (i % 3 * 560, i // 3 * 420))
sheet.save(sys.argv[3])
