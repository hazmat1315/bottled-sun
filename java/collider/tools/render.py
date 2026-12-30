"""A small software renderer for our own block models, so that they can be looked at without starting the game.
Run: python3 tools/render.py out.png   Draws every part big, then a little ring."""
import json, math, pathlib, sys
import numpy as np
from PIL import Image, ImageDraw
A = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/haldencollider"
_t = {}
def tex(name):
    n = name.split(":")[-1]
    if n not in _t: _t[n] = np.asarray(Image.open(A / f"textures/{n}.png").convert("RGBA")).astype(np.float32) / 255
    return _t[n]
# corner order of every face, as in FaceInfo: E or W, U or D, N or S
V = {"down": ["WDS", "WDN", "EDN", "EDS"], "up": ["WUN", "WUS", "EUS", "EUN"], "north": ["EUN", "EDN", "WDN", "WUN"], "south": ["WUS", "WDS", "EDS", "EUS"], "west": ["WUN", "WDN", "WDS", "WUS"], "east": ["EUS", "EDS", "EDN", "EUN"]}
def rotm(axis, deg):
    c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg))
    return np.array({"x": [[1, 0, 0], [0, c, -s], [0, s, c]], "y": [[c, 0, s], [0, 1, 0], [-s, 0, c]], "z": [[c, -s, 0], [s, c, 0], [0, 0, 1]]}[axis])
def quads(model, y=0, off=(0, 0, 0)):
    """list of (4x3 points in blocks, 4x2 uv 0..1, texture name, glow)"""
    m = json.loads((A / f"models/block/{model}.json").read_text()); out = []; R = rotm("y", -y)   # a blockstate turn is clockwise seen from above
    for e in m.get("elements", []):
        a, b = np.array(e["from"]), np.array(e["to"])
        for d, f in e["faces"].items():
            P = np.array([[(b if k[0] == "E" else a)[0], (b if k[1] == "U" else a)[1], (b if k[2] == "S" else a)[2]] for k in V[d]], float)
            if "rotation" in e: r = e["rotation"]; o = np.array(r["origin"]); P = (P - o) @ rotm(r["axis"], r["angle"]).T + o
            u = f["uv"]; k = f.get("rotation", 0) // 90; UV = []
            for i in range(4): j = (i + k) % 4; UV.append((u[0 if j in (0, 1) else 2] / 16, u[1 if j in (0, 3) else 3] / 16))
            P = (P - 8) @ R.T + 8
            out.append((P / 16 + np.array(off), np.array(UV), m["textures"][f["texture"][1:]], f.get("neoforge_data", {}).get("block_light", 0)))
    return out
class View:
    def __init__(self, w, h, yaw, pitch, scale, target, bg=(30, 34, 42), ss=2):
        self.w, self.h, self.ss = w * ss, h * ss, ss; self.s = scale * ss; self.t = np.array(target, float)
        self.R = rotm("x", pitch) @ rotm("y", yaw); self.z = np.full((self.h, self.w), -1e9, np.float32); self.c = np.zeros((self.h, self.w, 3), np.float32); self.c[:] = np.array(bg) / 255
    def proj(self, P):
        Q = (P - self.t) @ self.R.T; return np.stack([self.w / 2 + Q[:, 0] * self.s, self.h / 2 - Q[:, 1] * self.s, Q[:, 2]], 1)
    def draw(self, qs, add=False):
        for P, UV, t, glow in qs:
            S = self.proj(P); n = np.cross(P[1] - P[0], P[2] - P[0]); L = np.linalg.norm(n)
            if L < 1e-9: continue
            n = n / L
            if (self.R @ n)[2] <= 1e-4: continue                      # faces away: culled, as in the game
            shade = 1 if glow or add else min(1.0, .55 * n[1] ** 2 * (1 if n[1] < 0 else 1.82) + .8 * n[2] ** 2 + .6 * n[0] ** 2)
            for ia, ib, ic in ((0, 1, 2), (0, 2, 3)): self.tri(S[[ia, ib, ic]], UV[[ia, ib, ic]], t, shade, add)
    def glow(self, qs):
        """light: corners have their own strength (in u), seen from both sides, does not hide anything"""
        for P, UV, t, _ in qs:
            S = self.proj(P)
            for i in ((0, 1, 2), (0, 2, 3)): self.tri(S[list(i)], UV[list(i)], (*t, None), 1, True)
    def tri(self, S, UV, t, shade, add):
        x0, x1 = max(0, int(S[:, 0].min())), min(self.w - 1, int(S[:, 0].max()) + 1); y0, y1 = max(0, int(S[:, 1].min())), min(self.h - 1, int(S[:, 1].max()) + 1)
        if x1 < x0 or y1 < y0: return
        X, Y = np.meshgrid(np.arange(x0, x1 + 1) + .5, np.arange(y0, y1 + 1) + .5)
        (ax, ay, az), (bx, by, bz), (cx, cy, cz) = S; D = (by - cy) * (ax - cx) + (cx - bx) * (ay - cy)
        if abs(D) < 1e-9: return
        l1 = ((by - cy) * (X - cx) + (cx - bx) * (Y - cy)) / D; l2 = ((cy - ay) * (X - cx) + (ax - cx) * (Y - cy)) / D; l3 = 1 - l1 - l2
        ok = (l1 >= -1e-6) & (l2 >= -1e-6) & (l3 >= -1e-6); Z = l1 * az + l2 * bz + l3 * cz; zz = self.z[y0:y1 + 1, x0:x1 + 1]; ok &= Z > zz
        if not ok.any(): return
        if isinstance(t, tuple): col = np.broadcast_to(np.array(t[:3], np.float32), ok.shape + (3,)); al = l1 * UV[0, 0] + l2 * UV[1, 0] + l3 * UV[2, 0] if t[3] is None else np.full(ok.shape, t[3])
        else:
            T = tex(t); h, w = T.shape[:2]; u = l1 * UV[0, 0] + l2 * UV[1, 0] + l3 * UV[2, 0]; v = l1 * UV[0, 1] + l2 * UV[1, 1] + l3 * UV[2, 1]
            px = T[np.clip((v % 1.00001 * h).astype(int), 0, h - 1), np.clip((u % 1.00001 * w).astype(int), 0, w - 1)]; col, al = px[..., :3], px[..., 3]
        cc = self.c[y0:y1 + 1, x0:x1 + 1]
        if add: cc[ok] = np.minimum(1, cc[ok] + col[ok] * al[ok][:, None]); return
        ok &= al > .5; cc[ok] = col[ok] * shade; zz[ok] = Z[ok]
    def image(self): return Image.fromarray((np.clip(self.c, 0, 1) * 255).astype(np.uint8)).resize((self.w // self.ss, self.h // self.ss), Image.LANCZOS)
if __name__ == "__main__":
    names = ["beam_pipe_straight", "beam_pipe_corner", "bending_magnet_corner", "bending_magnet_straight", "accelerator_cavity", "injector", "detector", "cryo_pump", "collider_controller", "collider_controller_on", "detector_tracker", "detector_yoke", "beam_pipe_straight_scorched", "bending_magnet_corner_scorched", "accelerator_cavity_scorched"]
    W = 300; sheet = Image.new("RGB", (W * 5, W * 3)); d = ImageDraw.Draw(sheet)
    for i, n in enumerate(names):
        v = View(W, W, float(sys.argv[2]) if len(sys.argv) > 2 else 215, 28, 175, (.5, .5, .5)); v.draw(quads(n)); sheet.paste(v.image(), (i % 5 * W, i // 5 * W)); d.text((i % 5 * W + 6, i // 5 * W + 4), n, fill=(230, 230, 230))
    sheet.save(sys.argv[1])
