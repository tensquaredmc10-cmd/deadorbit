"""Generates GeckoLib geo models, animations and 64x/128x pixel-art textures (+glowmask, +evolved)
for every DEAD ORBIT creature. Run from repo root: python3 tools/gen_entities.py"""
import json, os, random, zlib
from PIL import Image

ROOT = "src/main/resources/assets/deadorbit"
TEAL = (0x2F, 0xF3, 0xE0); RED = (0xE0, 0x31, 0x3B)
PAL = {
    "skin":  [(78, 86, 84), (66, 74, 72), (90, 98, 94), (58, 64, 62)],
    "cloth": [(70, 52, 44), (60, 44, 38), (82, 62, 50), (52, 38, 32)],
    "rust":  [(122, 66, 38), (104, 54, 30), (140, 80, 46), (88, 46, 26)],
    "metal": [(92, 98, 106), (76, 82, 90), (112, 118, 126), (64, 68, 74)],
    "chrome":[(150, 156, 164), (128, 134, 142), (176, 182, 190), (110, 114, 120)],
    "flesh": [(40, 70, 66), (32, 58, 56), (52, 86, 80), (26, 48, 46)],
    "dark":  [(34, 36, 40), (28, 30, 34), (44, 46, 52), (22, 24, 28)],
}

def cube(origin, size, mat, glow=0.0, eyes=False, inflate=0):
    return {"origin": origin, "size": size, "mat": mat, "glow": glow, "eyes": eyes, "inflate": inflate}

def humanoid(arm_mat="skin", body_mat="cloth", head_mat="skin", leg_mat="cloth", glow=0.06, hunch=0):
    return [
        {"name": "body", "parent": "root", "pivot": [0, 24, 0], "rotation": [hunch, 0, 0], "cubes": [cube([-4, 12, -2], [8, 12, 4], body_mat, glow)]},
        {"name": "head", "parent": "body", "pivot": [0, 24, 0], "cubes": [cube([-4, 24, -4], [8, 8, 8], head_mat, glow * 0.6, eyes=True)]},
        {"name": "right_arm", "parent": "body", "pivot": [-5, 22, 0], "cubes": [cube([-8, 12, -2], [4, 12, 4], arm_mat, glow)]},
        {"name": "left_arm", "parent": "body", "pivot": [5, 22, 0], "cubes": [cube([4, 12, -2], [4, 12, 4], arm_mat, glow)]},
        {"name": "right_leg", "parent": "root", "pivot": [-1.9, 12, 0], "cubes": [cube([-3.9, 0, -2], [4, 12, 4], leg_mat, glow * 0.5)]},
        {"name": "left_leg", "parent": "root", "pivot": [1.9, 12, 0], "cubes": [cube([-0.1, 0, -2], [4, 12, 4], leg_mat, glow * 0.5)]},
    ]

def bone(bones, name): return next(b for b in bones if b["name"] == name)

def variants():
    V = {}
    b = humanoid(hunch=8); V["keeper"] = (b, 64)
    b = humanoid(body_mat="flesh", glow=0.12, hunch=14)
    bone(b, "body")["cubes"].append(cube([-3, 16, 2], [6, 6, 2], "rust", 0.3)); V["burnout"] = (b, 64)
    b = humanoid(body_mat="rust", arm_mat="metal")
    bone(b, "body")["cubes"].append(cube([-5, 11, -4], [10, 14, 2], "rust", 0.0))
    bone(b, "head")["cubes"].append(cube([-4.5, 26, -5], [9, 4, 1], "metal", 0.0))
    bone(b, "left_arm")["cubes"].append(cube([4, 17, -3.5], [5, 8, 1], "metal"))
    V["plated"] = (b, 64)
    b = humanoid(body_mat="flesh", glow=0.1)
    bone(b, "head")["cubes"].append(cube([-2, 25, -6], [4, 3, 2], "flesh", 0.5))
    bone(b, "body")["cubes"].append(cube([-3, 14, -3], [6, 6, 1], "flesh", 0.4)); V["spitter"] = (b, 64)
    b = humanoid(body_mat="dark", head_mat="flesh", glow=0.14)
    bone(b, "head")["cubes"].append(cube([-1, 32, -1], [2, 5, 2], "metal", 0.6))
    bone(b, "body")["cubes"].append(cube([-5, 20, 2], [10, 3, 2], "metal", 0.3)); V["shrieker"] = (b, 64)
    leaper = [
        {"name": "body", "parent": "root", "pivot": [0, 12, 0], "rotation": [70, 0, 0], "cubes": [cube([-4, 4, -2], [8, 12, 4], "flesh", 0.1)]},
        {"name": "head", "parent": "root", "pivot": [0, 13, -7], "cubes": [cube([-3.5, 11, -14], [7, 6, 7], "skin", 0.05, eyes=True)]},
        {"name": "right_arm", "parent": "root", "pivot": [-5, 12, -6], "rotation": [-30, 0, 0], "cubes": [cube([-8, 0, -8], [3, 13, 3], "skin", 0.08)]},
        {"name": "left_arm", "parent": "root", "pivot": [5, 12, -6], "rotation": [-30, 0, 0], "cubes": [cube([5, 0, -8], [3, 13, 3], "skin", 0.08)]},
        {"name": "right_leg", "parent": "root", "pivot": [-3, 8, 5], "rotation": [-40, 0, 0], "cubes": [cube([-5, 0, 3], [3, 9, 4], "cloth")]},
        {"name": "left_leg", "parent": "root", "pivot": [3, 8, 5], "rotation": [-40, 0, 0], "cubes": [cube([2, 0, 3], [3, 9, 4], "cloth")]},
    ]
    V["leaper"] = (leaper, 64)
    b = humanoid(body_mat="chrome", arm_mat="dark", leg_mat="dark", head_mat="dark", glow=0.05)
    bone(b, "head")["cubes"].append(cube([-4, 27, -4.5], [8, 2, 1], "chrome", 0.9)); V["ghost"] = (b, 64)
    b = humanoid(glow=0.08, hunch=10)
    b.append({"name": "drone", "parent": "body", "pivot": [0, 26, 4], "cubes": [cube([-3, 24, 2], [6, 4, 5], "metal", 0.3), cube([-6, 26, 3], [12, 1, 3], "dark", 0.0)]})
    V["drone_host"] = (b, 64)
    drone = [{"name": "drone", "parent": "root", "pivot": [0, 4, 0], "cubes": [cube([-3, 2, -3], [6, 4, 6], "metal", 0.25, eyes=True), cube([-7, 5, -1], [14, 1, 2], "dark"), cube([-1, 5, -7], [2, 1, 14], "dark")]}]
    V["security_drone"] = (drone, 64)
    crawler = [
        {"name": "body", "parent": "root", "pivot": [0, 4, 0], "cubes": [cube([-3, 2, -4], [6, 4, 8], "flesh", 0.15)]},
        {"name": "head", "parent": "body", "pivot": [0, 4, -4], "cubes": [cube([-2.5, 2, -8], [5, 4, 4], "skin", 0.1, eyes=True)]},
        {"name": "right_arm", "parent": "body", "pivot": [-3, 4, -3], "cubes": [cube([-6, 0, -5], [2, 5, 2], "skin")]},
        {"name": "left_arm", "parent": "body", "pivot": [3, 4, -3], "cubes": [cube([4, 0, -5], [2, 5, 2], "skin")]},
        {"name": "right_leg", "parent": "body", "pivot": [-3, 4, 3], "cubes": [cube([-6, 0, 2], [2, 5, 2], "skin")]},
        {"name": "left_leg", "parent": "body", "pivot": [3, 4, 3], "cubes": [cube([4, 0, 2], [2, 5, 2], "skin")]},
    ]
    V["crawler"] = (crawler, 64)
    jug = [
        {"name": "body", "parent": "root", "pivot": [0, 30, 0], "rotation": [10, 0, 0], "cubes": [cube([-10, 18, -6], [20, 18, 12], "metal", 0.05), cube([-6, 22, 6], [12, 10, 4], "dark", 0.4)]},
        {"name": "head", "parent": "body", "pivot": [0, 36, -2], "cubes": [cube([-4, 34, -8], [8, 7, 8], "chrome", 0.0, eyes=True)]},
        {"name": "right_arm", "parent": "body", "pivot": [-12, 33, 0], "cubes": [cube([-19, 12, -5], [8, 22, 9], "metal"), cube([-20, 30, -6], [10, 6, 11], "rust")]},
        {"name": "left_arm", "parent": "body", "pivot": [12, 33, 0], "cubes": [cube([11, 12, -5], [8, 22, 9], "metal"), cube([10, 30, -6], [10, 6, 11], "rust")]},
        {"name": "right_leg", "parent": "root", "pivot": [-5, 18, 0], "cubes": [cube([-10, 0, -4], [8, 18, 8], "dark")]},
        {"name": "left_leg", "parent": "root", "pivot": [5, 18, 0], "cubes": [cube([2, 0, -4], [8, 18, 8], "dark")]},
    ]
    V["juggernaut"] = (jug, 128)
    hive = [
        {"name": "body", "parent": "root", "pivot": [0, 0, 0], "cubes": [cube([-10, 0, -10], [20, 10, 20], "flesh", 0.2), cube([-7, 10, -7], [14, 10, 14], "flesh", 0.3)]},
        {"name": "head", "parent": "body", "pivot": [0, 20, 0], "cubes": [cube([-4, 20, -4], [8, 8, 8], "flesh", 0.6)]},
        {"name": "tendril_a", "parent": "body", "pivot": [8, 4, 0], "cubes": [cube([10, 2, -2], [10, 3, 3], "skin", 0.3)]},
        {"name": "tendril_b", "parent": "body", "pivot": [-8, 4, 0], "cubes": [cube([-20, 2, 0], [10, 3, 3], "skin", 0.3)]},
    ]
    V["hive_node"] = (hive, 128)
    return V

# ---------------- UV packing + painting ----------------
def pack(bones, tex):
    x = y = rowh = 0
    for b in bones:
        for c in b["cubes"]:
            w, h, d = [int(round(v)) for v in c["size"]]
            uw, uh = 2 * (w + d), d + h
            if x + uw > tex: x, y, rowh = 0, y + rowh, 0
            c["uv"] = [x, y]; c["_whd"] = (w, h, d)
            x += uw; rowh = max(rowh, uh)
    assert y + rowh <= tex, "texture too small"

def paint(bones, tex, rng, evolved):
    img = Image.new("RGBA", (tex, tex), (0, 0, 0, 0))
    glow = Image.new("RGBA", (tex, tex), (0, 0, 0, 0))
    px, gx = img.load(), glow.load()
    for b in bones:
        for c in b["cubes"]:
            u, v = c["uv"]; w, h, d = c["_whd"]
            pal = PAL[c["mat"]]
            for yy in range(v, v + d + h):
                for xx in range(u, u + 2 * (w + d)):
                    in_top = yy < v + d
                    if in_top and not (u + d <= xx < u + d + 2 * w): continue
                    col = pal[rng.randrange(4)] if rng.random() < 0.55 else pal[0]
                    if c["mat"] in ("metal", "chrome") and rng.random() < 0.08: col = PAL["rust"][rng.randrange(4)]
                    if rng.random() < 0.04: col = tuple(max(0, k - 25) for k in col)
                    px[xx, yy] = col + (255,)
                    chance = c["glow"] * (1.8 if evolved else 1.0)
                    if not in_top and rng.random() < chance:
                        gcol = TEAL if not (evolved and rng.random() < 0.25) else RED
                        px[xx, yy] = gcol + (255,); gx[xx, yy] = gcol + (255,)
            if c["eyes"] and w >= 4 and h >= 3:
                fy = v + d + max(1, h // 3)
                for ex in (u + d + w // 4, u + d + w - 1 - w // 4):
                    col = RED if evolved else TEAL
                    px[ex, fy] = col + (255,); gx[ex, fy] = col + (255,)
    return img, glow

def geo_json(name, bones, tex):
    out = []
    for b in bones:
        e = {"name": b["name"], "pivot": b["pivot"]}
        if b.get("parent"): e["parent"] = b["parent"]
        if b.get("rotation"): e["rotation"] = b["rotation"]
        e["cubes"] = [{"origin": c["origin"], "size": c["size"], "uv": c["uv"], **({"inflate": c["inflate"]} if c["inflate"] else {})} for c in b["cubes"]]
        out.append(e)
    return {"format_version": "1.12.0", "minecraft:geometry": [{
        "description": {"identifier": f"geometry.{name}", "texture_width": tex, "texture_height": tex,
                        "visible_bounds_width": 4, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1.5, 0]},
        "bones": [{"name": "root", "pivot": [0, 0, 0]}] + out}]}

def kf(pairs): return {f"{t:.2f}": v for t, v in pairs}

def animations(name, bones):
    names = {b["name"] for b in bones}
    has = lambda n: n in names
    A = {}
    idle, walk, attack, ability = {}, {}, {}, {}
    if has("right_arm") and name not in ("crawler",):
        reach = -75 if name in ("keeper", "burnout", "drone_host", "spitter", "ghost") else -20
        idle["right_arm"] = {"rotation": kf([(0, [reach, 0, 0]), (1.5, [reach - 6, 0, 3]), (3, [reach, 0, 0])])}
        idle["left_arm"] = {"rotation": kf([(0, [reach, 0, 0]), (1.5, [reach - 4, 0, -3]), (3, [reach, 0, 0])])}
        walk["right_arm"] = {"rotation": kf([(0, [reach - 15, 0, 0]), (0.5, [reach + 15, 0, 0]), (1, [reach - 15, 0, 0])])}
        walk["left_arm"] = {"rotation": kf([(0, [reach + 15, 0, 0]), (0.5, [reach - 15, 0, 0]), (1, [reach + 15, 0, 0])])}
        attack["right_arm"] = {"rotation": kf([(0, [reach, 0, 0]), (0.15, [-150, 0, 10]), (0.35, [-40, 0, 0]), (0.5, [reach, 0, 0])])}
        attack["left_arm"] = {"rotation": kf([(0, [reach, 0, 0]), (0.2, [-140, 0, -10]), (0.4, [-30, 0, 0]), (0.5, [reach, 0, 0])])}
    if has("right_leg"):
        walk["right_leg"] = {"rotation": kf([(0, [25, 0, 0]), (0.5, [-25, 0, 0]), (1, [25, 0, 0])])}
        walk["left_leg"] = {"rotation": kf([(0, [-25, 0, 0]), (0.5, [25, 0, 0]), (1, [-25, 0, 0])])}
    if has("head"):
        idle["head"] = {"rotation": kf([(0, [0, 0, 0]), (1.5, [6, 0, 8]), (3, [0, 0, 0])])}
    if has("body") and name != "hive_node":
        idle["body"] = {"position": kf([(0, [0, 0, 0]), (1.5, [0, -0.4, 0]), (3, [0, 0, 0])])}
        walk["body"] = {"position": kf([(0, [0, 0, 0]), (0.25, [0, 0.6, 0]), (0.5, [0, 0, 0]), (0.75, [0, 0.6, 0]), (1, [0, 0, 0])])}
    # variant abilities
    if name == "burnout":
        ability["head"] = {"rotation": kf([(0, [0, 0, 0]), (0.2, [-45, 0, 0]), (0.9, [-45, 10, 0]), (1.2, [0, 0, 0])])}
        ability["right_arm"] = {"rotation": kf([(0, [-75, 0, 0]), (0.2, [-30, 0, 60]), (1.2, [-75, 0, 0])])}
        ability["left_arm"] = {"rotation": kf([(0, [-75, 0, 0]), (0.2, [-30, 0, -60]), (1.2, [-75, 0, 0])])}
    elif name == "spitter":
        ability["head"] = {"rotation": kf([(0, [0, 0, 0]), (0.25, [-30, 0, 0]), (0.4, [35, 0, 0]), (0.7, [0, 0, 0])]),
                           "scale": kf([(0, [1, 1, 1]), (0.25, [1.25, 1.25, 1.25]), (0.45, [1, 1, 1])])}
    elif name == "shrieker":
        ability["head"] = {"rotation": kf([(0, [0, 0, 0]), (0.3, [-50, 0, 0]), (1.5, [-50, 0, 0]), (1.8, [0, 0, 0])])}
        ability["right_arm"] = {"rotation": kf([(0, [-20, 0, 0]), (0.3, [-170, 0, 30]), (1.5, [-170, 0, 30]), (1.8, [-20, 0, 0])])}
        ability["left_arm"] = {"rotation": kf([(0, [-20, 0, 0]), (0.3, [-170, 0, -30]), (1.5, [-170, 0, -30]), (1.8, [-20, 0, 0])])}
        ability["body"] = {"scale": kf([(0, [1, 1, 1]), (0.4, [1.08, 1.08, 1.08]), (0.6, [1, 1, 1]), (0.8, [1.08, 1.08, 1.08]), (1.0, [1, 1, 1])])}
    elif name == "leaper":
        ability["root"] = {"position": kf([(0, [0, 0, 0]), (0.1, [0, -2, 0]), (0.3, [0, 1, -3]), (0.8, [0, 0, 0])])}
        ability["right_arm"] = {"rotation": kf([(0, [-30, 0, 0]), (0.2, [-110, 0, 0]), (0.8, [-30, 0, 0])])}
        ability["left_arm"] = {"rotation": kf([(0, [-30, 0, 0]), (0.2, [-110, 0, 0]), (0.8, [-30, 0, 0])])}
    elif name == "drone_host":
        ability["drone"] = {"position": kf([(0, [0, 0, 0]), (0.4, [0, 6, 2]), (0.6, [0, 10, 4])]),
                            "scale": kf([(0, [1, 1, 1]), (0.55, [1, 1, 1]), (0.6, [0, 0, 0])])}
        ability["body"] = {"rotation": kf([(0, [10, 0, 0]), (0.3, [35, 0, 0]), (0.8, [10, 0, 0])])}
    elif name == "juggernaut":
        ability["body"] = {"rotation": kf([(0, [10, 0, 0]), (0.3, [35, 0, 0]), (1.6, [35, 0, 0]), (2.0, [10, 0, 0])])}
        ability["right_arm"] = {"rotation": kf([(0, [0, 0, 0]), (0.3, [-60, 0, 20]), (1.6, [-60, 0, 20]), (2.0, [0, 0, 0])])}
        ability["left_arm"] = {"rotation": kf([(0, [0, 0, 0]), (0.3, [-60, 0, -20]), (1.6, [-60, 0, -20]), (2.0, [0, 0, 0])])}
    elif name == "hive_node":
        idle["body"] = {"scale": kf([(0, [1, 1, 1]), (1.5, [1.04, 0.97, 1.04]), (3, [1, 1, 1])])}
        idle["tendril_a"] = {"rotation": kf([(0, [0, 0, 0]), (1.5, [0, 15, 10]), (3, [0, 0, 0])])}
        idle["tendril_b"] = {"rotation": kf([(0, [0, 0, 0]), (1.5, [0, -15, -10]), (3, [0, 0, 0])])}
        ability["body"] = {"scale": kf([(0, [1, 1, 1]), (0.3, [1.15, 0.85, 1.15]), (0.6, [0.95, 1.1, 0.95]), (1.0, [1, 1, 1])])}
        attack = dict(ability)
    elif name == "security_drone":
        idle["drone"] = {"position": kf([(0, [0, 0, 0]), (1, [0, 1, 0]), (2, [0, 0, 0])]), "rotation": kf([(0, [0, 0, 0]), (2, [0, 360, 0])])}
        walk["drone"] = {"rotation": kf([(0, [15, 0, 0]), (1, [15, 0, 0])])}
        attack["drone"] = {"position": kf([(0, [0, 0, 0]), (0.1, [0, 0, -4]), (0.3, [0, 0, 0])])}
        ability = dict(attack)
    elif name == "crawler":
        walk["right_arm"] = {"rotation": kf([(0, [30, 0, 0]), (0.25, [-30, 0, 0]), (0.5, [30, 0, 0])])}
        walk["left_arm"] = {"rotation": kf([(0, [-30, 0, 0]), (0.25, [30, 0, 0]), (0.5, [-30, 0, 0])])}
        attack["head"] = {"rotation": kf([(0, [0, 0, 0]), (0.15, [-25, 0, 0]), (0.3, [20, 0, 0]), (0.4, [0, 0, 0])])}
        ability = dict(attack)
    else:  # keeper, plated, ghost: ability = slam/brace/shimmer
        ability["body"] = {"rotation": kf([(0, [0, 0, 0]), (0.3, [-15, 0, 0]), (0.6, [20, 0, 0]), (1, [0, 0, 0])])}
    def wrap(bones_, length, loop):
        return {"loop": loop, "animation_length": length, "bones": bones_}
    walk_len = 0.5 if name in ("crawler",) else 1.0
    A[f"animation.{name}.idle"] = wrap(idle or {"root": {"position": kf([(0, [0, 0, 0])])}}, 3.0 if name != "security_drone" else 2.0, True)
    A[f"animation.{name}.walk"] = wrap(walk or idle, walk_len, True)
    A[f"animation.{name}.attack"] = wrap(attack or ability, 0.5, False)
    alen = max(float(k) for bb in ability.values() for ch in bb.values() for k in ch) if ability else 0.5
    A[f"animation.{name}.ability"] = wrap(ability or attack, round(alen, 2), False)
    return {"format_version": "1.8.0", "animations": A}

def main():
    rng = random.Random(2491)
    for d in ("geo/entity", "animations/entity", "textures/entity"):
        os.makedirs(f"{ROOT}/{d}", exist_ok=True)
    for name, (bones, tex) in variants().items():
        pack(bones, tex)
        json.dump(geo_json(name, bones, tex), open(f"{ROOT}/geo/entity/{name}.geo.json", "w"), indent=1)
        json.dump(animations(name, bones), open(f"{ROOT}/animations/entity/{name}.animation.json", "w"), indent=1)
        for evolved in (False, True):
            img, glow = paint(bones, tex, random.Random(zlib.crc32(name.encode()) + evolved), evolved)
            suf = "_evolved" if evolved else ""
            img.save(f"{ROOT}/textures/entity/{name}{suf}.png")
            glow.save(f"{ROOT}/textures/entity/{name}{suf}_glowmask.png")
        print("generated", name)

if __name__ == "__main__":
    main()
