"""Writes the block states and models of Halden Collider. The ring itself is drawn by RingMesh.java, so only the desk has a real model.
Run: python3 tools/models.py"""
import json, pathlib
A = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/haldencollider"; ID = "haldencollider:block/"
def put(path, d): f = A / path; f.parent.mkdir(parents=True, exist_ok=True); f.write_text(json.dumps(d, indent=1) + "\n")
def el(a, b, tex, rot=None, light=(), **own):
    """a box; tex for all sides, own: other textures for single sides; light: sides that shine"""
    f = {}
    for d in ("north", "south", "east", "west", "up", "down"):
        t = own.get(d, tex); i, j = {"north": (0, 1), "south": (0, 1), "east": (2, 1), "west": (2, 1), "up": (0, 2), "down": (0, 2)}[d]
        full = d in own
        uv = [0, 0, 16, 16] if full else [a[i], 16 - b[j] if j == 1 else a[j], b[i], 16 - a[j] if j == 1 else b[j]]
        f[d] = {"uv": [max(0, min(16, v)) for v in uv], "texture": "#" + t}
        if d in light: f[d]["neoforge_data"] = {"block_light": 15, "sky_light": 15}
    e = {"from": list(a), "to": list(b), "faces": f}
    if rot: e["rotation"] = {"origin": rot[0], "axis": rot[1], "angle": rot[2]}
    return e
# ---------------------------------------------------------------- the desk. You stand on the north side
for on in (False, True):
    lit = "up",
    put(f"models/block/collider_controller{'_on' if on else ''}.json", {
        "parent": "minecraft:block/block", "render_type": "minecraft:cutout",
        "textures": {"particle": ID + "ring_white", "w": ID + "ring_white", "d": ID + "ring_dark", "s": ID + "desk_side", "t": ID + ("desk_top_on" if on else "desk_top"), "f": ID + "desk_front", "p": ID + "desk_lamp", "b": ID + "desk_back"},
        "elements": [
            el((1, 0, 2), (15, 1.5, 15), "d"),
            el((2.5, 1.5, 4), (13.5, 9, 14), "w", north="f", south="b"),
            el((0.5, 0, 3), (2.5, 10.5, 15), "w", east="d", west="s"), el((13.5, 0, 3), (15.5, 10.5, 15), "w", east="s", west="d"),
            el((1.5, 9, 0.5), (14.5, 10.5, 10.5), "w", rot=([8, 9, 10.5], "x", -22.5), light=lit, up="t"),
            el((2.5, 9, 9.5), (13.5, 11.5, 14.5), "w", south="b"),
            el((5, 11.5, 9.5), (11, 12.5, 14.5), "d"), el((5.5, 12.5, 10), (10.5, 13, 14), "d", light=lit, up="p"),
        ],
        "display": {"gui": {"rotation": [30, 215, 0], "translation": [0, 1, 0], "scale": [0.62, 0.62, 0.62]}}})
put("blockstates/collider_controller.json", {"variants": {f"facing={f},active={a}": {"model": ID + "collider_controller" + ("_on" if a == "true" else ""), **({"y": y} if y else {})} for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)) for a in ("false", "true")}})
put("models/item/collider_controller.json", {"parent": ID + "collider_controller_on"})
# ---------------------------------------------------------------- the ring: only the bits that fly off when it is broken
put("models/block/ring_skin.json", {"textures": {"particle": ID + "ring_white"}})
for n in ("beam_pipe", "bending_magnet", "accelerator_cavity", "injector", "cryo_pump", "detector", "ring_casing"): put(f"blockstates/{n}.json", {"variants": {"": {"model": ID + "ring_skin"}}})
HAND = {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375] * 3}
DISPLAY = {"gui": {"rotation": [25, 205, 0], "scale": [1, 1, 1]}, "ground": {"translation": [0, 3, 0], "scale": [0.45] * 3}, "fixed": {"rotation": [0, 90, 0], "scale": [0.8] * 3},
    "thirdperson_righthand": HAND, "thirdperson_lefthand": HAND, "firstperson_righthand": {"rotation": [5, 60, 0], "translation": [1, 1, 0], "scale": [0.6] * 3}, "firstperson_lefthand": {"rotation": [5, 240, 0], "translation": [1, 1, 0], "scale": [0.6] * 3}}
for n in ("beam_pipe", "bending_magnet", "accelerator_cavity", "injector", "cryo_pump", "detector"): put(f"models/item/{n}.json", {"parent": "minecraft:builtin/entity", "gui_light": "front", "textures": {"particle": ID + "ring_white"}, "display": DISPLAY})
for n in ("detector_tracker", "detector_yoke"): put(f"models/item/{n}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "haldencollider:item/" + n}})
