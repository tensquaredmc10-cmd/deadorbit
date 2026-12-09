"""Stage 7: hover-bike model, defence blocks, icons, title art, Blockbench .bbmodel export, standalone resource pack."""
import base64, glob, io, json, math, os, random, shutil, subprocess, sys, uuid, zlib
from PIL import Image
sys.path.insert(0, "tools")
from gen_entities import cube, pack, paint, geo_json, PAL, TEAL, RED
from gen_stage3 import icon, MASKS, w, A, D

# ---------------- hover-bike ----------------
def bike():
    bones = [
        {"name": "body", "parent": "root", "pivot": [0, 6, 0], "cubes": [cube([-4, 4, -10], [8, 5, 20], "white"), cube([-3, 9, -2], [6, 2, 8], "dark"),
                                                                     cube([-5, 3, -11], [10, 2, 6], "chrome", 0.15), cube([-5, 3, 6], [10, 2, 6], "chrome", 0.15)]},
        {"name": "fork", "parent": "body", "pivot": [0, 9, -9], "cubes": [cube([-1, 8, -12], [2, 6, 2], "chrome"), cube([-4, 13, -12], [8, 1, 1], "dark")]},
        {"name": "jets", "parent": "body", "pivot": [0, 5, 10], "cubes": [cube([-3, 4, 10], [2, 3, 3], "dark", 0.6), cube([1, 4, 10], [2, 3, 3], "dark", 0.6)]},
        {"name": "light", "parent": "body", "pivot": [0, 7, -10], "cubes": [cube([-2, 6, -11], [4, 2, 1], "dark", 1.0)]},
    ]
    PAL["white"] = [(226, 230, 234), (206, 212, 218), (240, 242, 245), (188, 194, 200)]
    pack(bones, 64)
    w(f"{A}/geo/entity/hover_bike.geo.json", geo_json("hover_bike", bones, 64))
    img, glow = paint(bones, 64, random.Random(88), False)
    img.save(f"{A}/textures/entity/hover_bike.png"); glow.save(f"{A}/textures/entity/hover_bike_glowmask.png")
    kf = lambda p: {f"{t:.2f}": v for t, v in p}
    w(f"{A}/animations/entity/hover_bike.animation.json", {"format_version": "1.8.0", "animations": {
        "animation.hover_bike.idle": {"loop": True, "animation_length": 2, "bones": {"body": {"position": kf([(0, [0, 0, 0]), (1, [0, 0.5, 0]), (2, [0, 0, 0])])}}},
        "animation.hover_bike.move": {"loop": True, "animation_length": 0.5, "bones": {"body": {"rotation": kf([(0, [-4, 0, 0]), (0.25, [-5, 0, 1]), (0.5, [-4, 0, 0])])},
                                                                                         "jets": {"scale": kf([(0, [1, 1, 1]), (0.25, [1.15, 1.15, 1.3]), (0.5, [1, 1, 1])])}}}}})
    return bones

# ---------------- blocks / items ----------------
def blocks_items(lang):
    def tex(name, fn):
        img = Image.new("RGBA", (16, 16)); p = img.load(); r = random.Random(zlib.crc32(name.encode()))
        for y in range(16):
            for x in range(16): p[x, y] = fn(x, y, r)
        img.save(f"{A}/textures/block/{name}.png")
    tex("scrap_barricade", lambda x, y, r: (r.choice([(92, 98, 106), (122, 66, 38), (104, 54, 30)]) if (x // 4 + y // 4) % 2 else r.choice([(76, 82, 90), (64, 68, 74)])) + (255,)
        if not (x in (0, 15) or y in (0, 15)) else (150, 156, 164, 255))
    tex("spiked_barricade", lambda x, y, r: ((180, 186, 194, 255) if (x + y) % 4 == 0 or (x - y) % 4 == 0 else (0, 0, 0, 0)) if y < 12 else (96, 60, 40, 255))
    tex("auto_turret", lambda x, y, r: ((47, 243, 224, 255) if 6 <= x <= 9 and 6 <= y <= 9 else r.choice([(60, 64, 70), (50, 54, 60)]) + (255,)))
    w(f"{A}/models/block/scrap_barricade.json", {"parent": "minecraft:block/cube_all", "textures": {"all": "deadorbit:block/scrap_barricade"}})
    w(f"{A}/models/block/spiked_barricade.json", {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": {"particle": "deadorbit:block/spiked_barricade", "t": "deadorbit:block/spiked_barricade"},
        "elements": [{"from": [0, 0, 0], "to": [16, 2, 16], "faces": {f: {"texture": "#t"} for f in ("north", "south", "east", "west", "up", "down")}},
                     {"from": [0, 0, 8], "to": [16, 8, 8], "shade": False, "faces": {"north": {"texture": "#t"}, "south": {"texture": "#t"}}},
                     {"from": [8, 0, 0], "to": [8, 8, 16], "shade": False, "faces": {"east": {"texture": "#t"}, "west": {"texture": "#t"}}}]})
    all6 = lambda t: {f: {"texture": t} for f in ("north", "south", "east", "west", "up", "down")}
    w(f"{A}/models/block/auto_turret.json", {"parent": "minecraft:block/block", "textures": {"particle": "deadorbit:block/arcology_plating", "b": "deadorbit:block/arcology_plating", "h": "deadorbit:block/auto_turret"},
        "elements": [{"from": [2, 0, 2], "to": [14, 6, 14], "faces": all6("#b")}, {"from": [4, 6, 4], "to": [12, 12, 12], "faces": all6("#h")},
                     {"from": [7, 8, 0], "to": [9, 10, 4], "faces": all6("#b")}]})
    for b in ("scrap_barricade", "spiked_barricade", "auto_turret"):
        w(f"{A}/blockstates/{b}.json", {"variants": {"": {"model": f"deadorbit:block/{b}"}}})
        w(f"{A}/models/item/{b}.json", {"parent": f"deadorbit:block/{b}"})
        w(f"{D}/deadorbit/loot_table/blocks/{b}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"deadorbit:{b}"}]}]})
    pick = json.load(open(f"{D}/minecraft/tags/block/mineable/pickaxe.json"))
    pick["values"] = sorted(set(pick["values"] + ["deadorbit:scrap_barricade", "deadorbit:spiked_barricade", "deadorbit:auto_turret"]))
    w(f"{D}/minecraft/tags/block/mineable/pickaxe.json", pick)
    PAL["white"] = [(226, 230, 234), (206, 212, 218), (240, 242, 245), (188, 194, 200)]
    for k, nm, mask, pal, acc in (("bio_scanner", "Bio-Scanner", "board", "riot", (90, 230, 120)), ("hover_bike", "Hover-Bike", "pistol", "white", TEAL)):
        icon(MASKS[mask], PAL[pal], acc, zlib.crc32(k.encode())).save(f"{A}/textures/item/{k}.png")
        w(f"{A}/models/item/{k}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"deadorbit:item/{k}"}})
        lang[f"item.deadorbit.{k}"] = nm
    lang.update({"block.deadorbit.scrap_barricade": "Scrap Barricade", "block.deadorbit.spiked_barricade": "Spiked Barricade",
                 "block.deadorbit.auto_turret": "Auto Rail Turret", "entity.deadorbit.hover_bike": "Hover-Bike"})
    R = f"{D}/deadorbit/recipe/fabricating"
    def st(name, ins, out, n=1):
        w(f"{R}/{name}.json", {"type": "deadorbit:fabricating", "ingredients": [{"item": i, "count": c} for i, c in ins], "result": {"id": out, "count": n}})
    st("scrap_barricade", [("deadorbit:scrap_metal", 6), ("minecraft:iron_ingot", 1)], "deadorbit:scrap_barricade", 4)
    st("spiked_barricade", [("deadorbit:scrap_metal", 4), ("minecraft:iron_nugget", 6)], "deadorbit:spiked_barricade", 2)
    st("auto_turret", [("deadorbit:refined_alloy", 4), ("deadorbit:circuit_board", 2), ("deadorbit:power_cell", 1), ("deadorbit:rail_slug", 8)], "deadorbit:auto_turret")
    st("bio_scanner", [("deadorbit:circuit_board", 2), ("minecraft:glass_pane", 2), ("deadorbit:nanite_dust", 4)], "deadorbit:bio_scanner")
    st("hover_bike", [("deadorbit:refined_alloy", 6), ("deadorbit:power_cell", 2), ("deadorbit:overclock_gland", 4), ("deadorbit:scrap_metal", 8)], "deadorbit:hover_bike")

# ---------------- title art ----------------
def title_art():
    os.makedirs(f"{A}/textures/gui", exist_ok=True)
    subprocess.run([sys.executable, "tools/keyart.py", "/tmp/deadorbit_keyart.png"], check=True)
    Image.open("/tmp/deadorbit_keyart.png").convert("RGB").resize((1024, 576), Image.LANCZOS).save(f"{A}/textures/gui/title.png")

# ---------------- Blockbench export (.bbmodel, GeckoLib formats) ----------------
def bbmodel(geo_path, tex_paths, anim_path, out_path, fmt):
    geo = json.load(open(geo_path))["minecraft:geometry"][0]
    desc = geo["description"]; tw, th = desc["texture_width"], desc["texture_height"]
    elements, groups = [], {}
    for b in geo["bones"]:
        piv = b.get("pivot", [0, 0, 0]); rot = b.get("rotation", [0, 0, 0])
        g = {"name": b["name"], "origin": [-piv[0], piv[1], piv[2]], "rotation": [-rot[0], -rot[1], rot[2]], "color": 0, "uuid": str(uuid.uuid4()),
             "export": True, "isOpen": True, "locked": False, "visibility": True, "autouv": 0, "children": []}
        groups[b["name"]] = (g, b.get("parent"))
        for c in b.get("cubes", []):
            o, s = c["origin"], c["size"]; inf = c.get("inflate", 0)
            e = {"name": b["name"], "box_uv": True, "rescale": False, "locked": False, "render_order": "default", "allow_mirror_modeling": True,
                 "from": [-(o[0] + s[0]), o[1], o[2]], "to": [-o[0], o[1] + s[1], o[2] + s[2]], "autouv": 0, "color": 0, "inflate": inf,
                 "origin": [-piv[0], piv[1], piv[2]], "uv_offset": c["uv"], "type": "cube", "uuid": str(uuid.uuid4()), "faces": {}}
            u, v = c["uv"]; W_, H_, D_ = [int(round(x)) for x in s]
            e["faces"] = {"north": {"uv": [u + D_, v + D_, u + D_ + W_, v + D_ + H_], "texture": 0}, "east": {"uv": [u, v + D_, u + D_, v + D_ + H_], "texture": 0},
                          "south": {"uv": [u + 2 * D_ + W_, v + D_, u + 2 * D_ + 2 * W_, v + D_ + H_], "texture": 0}, "west": {"uv": [u + D_ + W_, v + D_, u + 2 * D_ + W_, v + D_ + H_], "texture": 0},
                          "up": {"uv": [u + D_ + W_, v + D_, u + D_, v], "texture": 0}, "down": {"uv": [u + 2 * D_ + W_, v, u + D_ + W_, v + D_], "texture": 0}}
            elements.append(e); g["children"].append(e["uuid"])
    outliner = []
    for name, (g, parent) in groups.items():
        if parent and parent in groups: groups[parent][0]["children"].append(g)
        else: outliner.append(g)
    textures = []
    for i, tp in enumerate(tex_paths):
        data = base64.b64encode(open(tp, "rb").read()).decode()
        textures.append({"path": "", "name": os.path.basename(tp), "folder": "", "namespace": "", "id": str(i), "width": tw, "height": th, "uv_width": tw, "uv_height": th,
                         "particle": i == 0, "render_mode": "emissive" if "glowmask" in tp else "default", "visible": True, "saved": False, "uuid": str(uuid.uuid4()),
                         "source": "data:image/png;base64," + data})
    anims = []
    if anim_path and os.path.exists(anim_path):
        for aname, a in json.load(open(anim_path))["animations"].items():
            animators = {}
            for bname, chans in a.get("bones", {}).items():
                kfs = []
                for ch, frames in chans.items():
                    if isinstance(frames, list): frames = {"0.0": frames}
                    for t, val in frames.items():
                        x, y, z = (val if isinstance(val, list) else [val] * 3)
                        if ch == "rotation": x, y = -x, -y
                        if ch == "position": x = -x
                        kfs.append({"channel": ch, "data_points": [{"x": x, "y": y, "z": z}], "uuid": str(uuid.uuid4()), "time": float(t), "color": -1, "interpolation": "linear"})
                gid = groups[bname][0]["uuid"] if bname in groups else str(uuid.uuid4())
                animators[gid] = {"name": bname, "type": "bone", "keyframes": kfs}
            anims.append({"uuid": str(uuid.uuid4()), "name": aname, "loop": "loop" if a.get("loop") else "once", "override": False,
                          "length": a.get("animation_length", 1), "snapping": 20, "selected": False, "anim_time_update": "", "blend_weight": "", "start_delay": "", "loop_delay": "", "animators": animators})
    model = {"meta": {"format_version": "4.10", "model_format": fmt, "box_uv": True}, "name": os.path.basename(out_path).replace(".bbmodel", ""),
             "model_identifier": "", "modded_entity_flip_y": True, "visible_box": [desc.get("visible_bounds_width", 2), desc.get("visible_bounds_height", 2), desc.get("visible_bounds_offset", [0, 0, 0])[1]],
             "variable_placeholders": "", "variable_placeholder_buttons": [], "timeline_setups": [], "unhandled_root_fields": {},
             "resolution": {"width": tw, "height": th}, "elements": elements, "outliner": outliner, "textures": textures, "animations": anims}
    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    json.dump(model, open(out_path, "w"))

def export_blockbench():
    out = "blockbench"
    n = 0
    for geo in sorted(glob.glob(f"{A}/geo/entity/*.geo.json")):
        name = os.path.basename(geo).replace(".geo.json", "")
        if name == "survivor": texs = [f"{A}/textures/entity/survivor_okafor.png"]
        else: texs = [p for p in (f"{A}/textures/entity/{name}.png", f"{A}/textures/entity/{name}_glowmask.png") if os.path.exists(p)]
        bbmodel(geo, texs, f"{A}/animations/entity/{name}.animation.json", f"{out}/entity/{name}.bbmodel", "animated_entity_model"); n += 1
    for geo in sorted(glob.glob(f"{A}/geo/item/armor/*.geo.json")):
        name = os.path.basename(geo).replace(".geo.json", "")
        texs = [f"{A}/textures/item/armor/{name}.png", f"{A}/textures/item/armor/{name}_glowmask.png"]
        bbmodel(geo, texs, f"{A}/animations/item/armor/{name}.animation.json", f"{out}/armor/{name}.bbmodel", "geckolib_armor"); n += 1
    print("bbmodels:", n)

# ---------------- standalone resource pack ----------------
def box_regions(u, v, w_, h, d):
    return {"top": (u + d, v, w_, d), "bottom": (u + d + w_, v, w_, d), "right": (u, v + d, d, h), "front": (u + d, v + d, w_, h),
            "left": (u + d + w_, v + d, d, h), "back": (u + 2 * d + w_, v + d, w_, h)}
def paint_boxes(size, boxes, seed, emissive=None):
    r = random.Random(seed); img = Image.new("RGBA", size, (0, 0, 0, 0)); p = img.load()
    for (u, v, w_, h, d, mat, glow, eyes) in boxes:
        pal = PAL[mat]
        for face, (fx, fy, fw, fh) in box_regions(u, v, w_, h, d).items():
            for y in range(fy, fy + fh):
                for x in range(fx, fx + fw):
                    col = pal[r.randrange(4)] if r.random() < .55 else pal[0]
                    if face != "top" and r.random() < glow:
                        col = TEAL
                        if emissive: emissive.putpixel((x, y), TEAL + (255,))
                    p[x, y] = col + (255,)
        if eyes:
            fx, fy, fw, fh = box_regions(u, v, w_, h, d)["front"]
            for ex in (fx + 1, fx + fw - 3):
                for dx in (0, 1):
                    p[ex + dx, fy + 3] = TEAL + (255,)
                    if emissive: emissive.putpixel((ex + dx, fy + 3), TEAL + (255,))
    return img

def resource_pack():
    RP = "resourcepack"
    if os.path.exists(RP): shutil.rmtree(RP)
    M = f"{RP}/assets/minecraft/textures"
    os.makedirs(f"{M}/entity/zombie", exist_ok=True); os.makedirs(f"{M}/models/armor", exist_ok=True)
    os.makedirs(f"{M}/item", exist_ok=True); os.makedirs(f"{M}/block", exist_ok=True)
    HUM = lambda mat_body, mat_skin, glow: [(0, 0, 8, 8, 8, mat_skin, glow * .5, True), (16, 16, 8, 12, 4, mat_body, glow, False),
        (40, 16, 4, 12, 4, mat_skin, glow, False), (32, 48, 4, 12, 4, mat_skin, glow, False), (0, 16, 4, 12, 4, "cloth", glow * .4, False), (16, 48, 4, 12, 4, "cloth", glow * .4, False)]
    for name, body, skin, g in (("zombie", "cloth", "skin", 0.07), ("husk", "rust", "flesh", 0.06), ("drowned", "dark", "flesh", 0.1)):
        em = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
        paint_boxes((64, 64), HUM(body, skin, g), zlib.crc32(name.encode()), em).save(f"{M}/entity/zombie/{name}.png")
        em.save(f"{M}/entity/zombie/{name}_e.png")   # OptiFine/Continuity emissive layer
    ARM1 = lambda m, a: [(0, 0, 8, 8, 8, m, 0, False), (16, 16, 8, 12, 4, m, 0, False), (40, 16, 4, 12, 4, a, 0, False), (0, 16, 4, 12, 4, a, 0, False)]
    ARM2 = lambda m: [(16, 16, 8, 12, 4, m, 0, False), (0, 16, 4, 12, 4, m, 0, False)]
    for mat, m, a, visor in (("iron", "riot", "chrome", TEAL), ("diamond", "white", "metal", TEAL)):
        img = paint_boxes((64, 32), ARM1(m, a), zlib.crc32(mat.encode()))
        for x in range(9, 15): img.putpixel((x, 11), visor + (255,)); img.putpixel((x, 12), visor + (255,))
        img.save(f"{M}/models/armor/{mat}_layer_1.png")
        paint_boxes((64, 32), ARM2(m), zlib.crc32(mat.encode()) + 1).save(f"{M}/models/armor/{mat}_layer_2.png")
        for piece in ("helmet", "chestplate", "leggings", "boots"):
            icon(MASKS[piece], PAL[m], visor, zlib.crc32((mat + piece).encode())).save(f"{M}/item/{mat}_{piece}.png")
    def btex(name, fn):
        img = Image.new("RGBA", (16, 16)); px = img.load(); r = random.Random(zlib.crc32(name.encode()))
        for y in range(16):
            for x in range(16): px[x, y] = fn(x, y, r)
        img.save(f"{M}/block/{name}.png")
    edge = lambda x, y: x in (0, 15) or y in (0, 15)
    btex("iron_block", lambda x, y, r: (r.choice([(150, 156, 164), (140, 146, 154)]) if not edge(x, y) else (100, 104, 110)) + (255,) if (x, y) not in ((2, 2), (13, 2), (2, 13), (13, 13)) else (200, 205, 210, 255))
    btex("stone_bricks", lambda x, y, r: (r.choice([(120, 122, 126), (112, 114, 118), (128, 130, 134)]) if y % 8 and (x + (y // 8) * 8) % 16 else (80, 82, 86)) + (255,))
    btex("smooth_stone", lambda x, y, r: (r.choice([(140, 142, 146), (134, 136, 140)]) if not edge(x, y) else (98, 100, 104)) + (255,))
    btex("cobblestone", lambda x, y, r: r.choice([(110, 110, 112), (96, 96, 98), (122, 76, 50), (84, 86, 88)]) + (255,))
    btex("bricks", lambda x, y, r: (r.choice([(122, 66, 38), (104, 54, 30), (140, 80, 46)]) if y % 4 and (x + (y // 4 % 2) * 4) % 8 else (70, 72, 76)) + (255,))
    btex("glass", lambda x, y, r: (90, 96, 104, 255) if edge(x, y) else ((200, 235, 240, 255) if abs(x - y) < 1 else (0, 0, 0, 0)))
    btex("glowstone", lambda x, y, r: TEAL + (255,) if r.random() < .55 else (30, 120, 112, 255))
    btex("redstone_lamp_on", lambda x, y, r: RED + (255,) if 2 <= x <= 13 and 2 <= y <= 13 else (60, 64, 70, 255))
    btex("polished_andesite", lambda x, y, r: (r.choice([(92, 98, 106), (82, 88, 96)]) if (x // 8 + y // 8) % 2 else r.choice([(104, 110, 118), (98, 104, 112)])) + (255,))
    # every DEAD ORBIT texture, so the pack can restyle the mod too
    shutil.copytree(f"{A}/textures", f"{RP}/assets/deadorbit/textures")
    json.dump({"pack": {"pack_format": 34, "description": "DEAD ORBIT - far-future retexture (zombies, iron/diamond armor, key blocks) + all mod textures"}},
              open(f"{RP}/pack.mcmeta", "w"), indent=2)
    Image.open("/tmp/deadorbit_keyart.png").convert("RGB").crop((420, 0, 1500, 1080)).resize((128, 128), Image.LANCZOS).save(f"{RP}/pack.png")
    open(f"{RP}/README.txt", "w").write("DEAD ORBIT standalone resource pack.\nRetextures: zombie, husk, drowned (with *_e.png emissive layers for OptiFine/Continuity), "
        "iron + diamond armor models and icons, iron_block, stone_bricks, smooth_stone, cobblestone, bricks, glass, glowstone, redstone_lamp_on, polished_andesite.\n"
        "Also contains every DEAD ORBIT mod texture under assets/deadorbit so you can restyle the mod.\nMinecraft 1.21.1 (pack_format 34).\n")
    print("resource pack ok")

lang = json.load(open(f"{A}/lang/en_us.json"))
bike(); blocks_items(lang); title_art()
json.dump(lang, open(f"{A}/lang/en_us.json", "w"), indent=2)
export_blockbench(); resource_pack()
