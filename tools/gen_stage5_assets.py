"""Survivor model/textures, story item icons, beacon block, recipes."""
import json, os, random, zlib, sys
from PIL import Image
sys.path.insert(0, "tools")
from gen_entities import humanoid, pack, geo_json, PAL
from gen_stage3 import icon, MASKS, w, A, D, TEAL, RED

SURV = {"okafor": (60, 90, 60), "sato": (220, 220, 225), "hollis": (200, 120, 40), "mira": (120, 60, 110),
        "ramos": (40, 50, 90), "juno": (230, 180, 60), "ndiaye": (110, 110, 70), "awakened": (90, 96, 100)}
SKIN = {"okafor": (92, 62, 44), "sato": (214, 180, 150), "hollis": (190, 150, 120), "mira": (170, 120, 90),
        "ramos": (150, 104, 74), "juno": (120, 84, 60), "ndiaye": (80, 54, 40), "awakened": (120, 134, 130)}

def survivor():
    bones = humanoid(arm_mat="skin", body_mat="cloth", head_mat="skin", leg_mat="cloth", glow=0.0)
    for b in bones:
        if b["name"] in ("right_arm", "left_arm"):
            b["cubes"].append({"origin": [b["cubes"][0]["origin"][0], 18, -2], "size": [4, 6, 4], "mat": "cloth", "glow": 0, "eyes": False, "inflate": 0.25})
    pack(bones, 64)
    w(f"{A}/geo/entity/survivor.geo.json", geo_json("survivor", bones, 64))
    def kf(p): return {f"{t:.2f}": v for t, v in p}
    w(f"{A}/animations/entity/survivor.animation.json", {"format_version": "1.8.0", "animations": {
        "animation.survivor.idle": {"loop": True, "animation_length": 3.0, "bones": {
            "head": {"rotation": kf([(0, [0, 0, 0]), (1.5, [3, 8, 0]), (3, [0, 0, 0])])},
            "right_arm": {"rotation": kf([(0, [0, 0, 2]), (1.5, [-3, 0, 4]), (3, [0, 0, 2])])},
            "left_arm": {"rotation": kf([(0, [0, 0, -2]), (1.5, [-3, 0, -4]), (3, [0, 0, -2])])}}},
        "animation.survivor.walk": {"loop": True, "animation_length": 1.0, "bones": {
            "right_leg": {"rotation": kf([(0, [30, 0, 0]), (0.5, [-30, 0, 0]), (1, [30, 0, 0])])},
            "left_leg": {"rotation": kf([(0, [-30, 0, 0]), (0.5, [30, 0, 0]), (1, [-30, 0, 0])])},
            "right_arm": {"rotation": kf([(0, [-25, 0, 0]), (0.5, [25, 0, 0]), (1, [-25, 0, 0])])},
            "left_arm": {"rotation": kf([(0, [25, 0, 0]), (0.5, [-25, 0, 0]), (1, [25, 0, 0])])}}}}})
    for name, shirt in SURV.items():
        r = random.Random(zlib.crc32(name.encode()))
        img = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); p = img.load()
        for b in bones:
            for c in b["cubes"]:
                u, v = c["uv"]; wd, h, d = c["_whd"]
                base = SKIN[name] if c["mat"] == "skin" else shirt if b["name"] in ("body", "right_arm", "left_arm") else (60, 56, 52)
                for yy in range(v, v + d + h):
                    for xx in range(u, u + 2 * (wd + d)):
                        if yy < v + d and not (u + d <= xx < u + d + 2 * wd): continue
                        k = r.randint(-10, 10)
                        col = tuple(max(0, min(255, ch + k)) for ch in base)
                        if b["name"] == "head" and yy < v + d + 2 and c["mat"] == "skin": col = (40, 30, 26)   # hair
                        p[xx, yy] = col + (255,)
                if b["name"] == "head" and c["mat"] == "skin":
                    fy = v + d + 4
                    for ex in (u + d + 2, u + d + 5): p[ex, fy] = (240, 240, 240, 255); p[ex + (1 if ex < u + d + 4 else -1), fy] = (30, 30, 40, 255)
        img.save(f"{A}/textures/entity/survivor_{name}.png")
    w(f"{A}/models/item/survivor_spawn_egg.json", {"parent": "minecraft:item/template_spawn_egg"})

def items(lang):
    for k, nm, mask, pal, acc in (("comm_link", "Comm Link", "cell", "chrome", TEAL), ("signal_recorder", "Signal Recorder", "board", "riot", TEAL),
                                  ("uplink_key", "Uplink Key", "thread", "white", TEAL)):
        icon(MASKS[mask], PAL[pal], acc, zlib.crc32(k.encode())).save(f"{A}/textures/item/{k}.png")
        w(f"{A}/models/item/{k}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"deadorbit:item/{k}"}})
        lang[f"item.deadorbit.{k}"] = nm
    lang["item.deadorbit.survivor_spawn_egg"] = "Survivor Spawn Egg"; lang["entity.deadorbit.survivor"] = "Survivor"
    # settlement beacon block
    img = Image.new("RGBA", (16, 16)); p = img.load()
    for y in range(16):
        for x in range(16):
            edge = x in (0, 15) or y in (0, 15)
            p[x, y] = (150, 156, 164, 255) if edge else ((240, 240, 230, 255) if 5 <= x <= 10 and 5 <= y <= 10 else (60, 64, 70, 255))
    img.save(f"{A}/textures/block/settlement_beacon.png")
    w(f"{A}/models/block/settlement_beacon.json", {"parent": "minecraft:block/cube_all", "textures": {"all": "deadorbit:block/settlement_beacon"}})
    w(f"{A}/models/item/settlement_beacon.json", {"parent": "deadorbit:block/settlement_beacon"})
    w(f"{A}/blockstates/settlement_beacon.json", {"variants": {"": {"model": "deadorbit:block/settlement_beacon"}}})
    w(f"{D}/deadorbit/loot_table/blocks/settlement_beacon.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "deadorbit:settlement_beacon"}]}]})
    lang["block.deadorbit.settlement_beacon"] = "Settlement Beacon"
    pick = json.load(open(f"{D}/minecraft/tags/block/mineable/pickaxe.json"))
    pick["values"] = sorted(set(pick["values"] + ["deadorbit:settlement_beacon"])); w(f"{D}/minecraft/tags/block/mineable/pickaxe.json", pick)

def recipes():
    R = f"{D}/deadorbit/recipe/fabricating"
    def st(name, ins, out, n=1):
        w(f"{R}/{name}.json", {"type": "deadorbit:fabricating", "ingredients": [{"item": i, "count": c} for i, c in ins], "result": {"id": out, "count": n}})
    st("settlement_beacon", [("deadorbit:refined_alloy", 2), ("deadorbit:circuit_board", 1), ("minecraft:torch", 4)], "deadorbit:settlement_beacon")
    st("signal_recorder", [("deadorbit:circuit_board", 2), ("deadorbit:nanite_dust", 4), ("minecraft:amethyst_shard", 2)], "deadorbit:signal_recorder")
    st("comm_link", [("deadorbit:circuit_board", 1), ("minecraft:copper_ingot", 2)], "deadorbit:comm_link")
    st("uplink_key", [("deadorbit:orbital_schematic", 1), ("deadorbit:juggernaut_core", 1), ("deadorbit:power_cell", 3), ("deadorbit:purified_nanites", 4)], "deadorbit:uplink_key")

lang = json.load(open(f"{A}/lang/en_us.json"))
survivor(); items(lang); recipes()
json.dump(lang, open(f"{A}/lang/en_us.json", "w"), indent=2)
print("stage5 assets ok")
