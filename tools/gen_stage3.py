"""Stage 3 assets: GeckoLib armour (geo/anim/texture/glowmask), item icons + models, station blocks, recipes, lang."""
import json, os, random, zlib
from PIL import Image
import sys; sys.path.insert(0, "tools")
from gen_entities import pack, PAL, TEAL, RED

A = "src/main/resources/assets/deadorbit"; D = "src/main/resources/data"
def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True); json.dump(obj, open(path, "w"), indent=1)
PAL["hazmat"] = [(150, 136, 62), (132, 118, 52), (168, 154, 76), (112, 100, 44)]
PAL["riot"] = [(46, 50, 58), (38, 42, 48), (58, 62, 70), (30, 32, 38)]
PAL["white"] = [(226, 230, 234), (206, 212, 218), (240, 242, 245), (188, 194, 200)]
PAL["proto"] = [(150, 154, 160), (132, 136, 142), (168, 172, 178), (112, 116, 122)]
ORANGE = (255, 140, 40)
PAL["weave"] = [(26, 40, 44), (20, 32, 36), (34, 52, 56), (16, 26, 30)]
WHITE = (235, 240, 240)

def c(origin, size, mat, glow=0.0, inflate=0.0, solid=None):
    return {"origin": origin, "size": size, "mat": mat, "glow": glow, "inflate": inflate, "solid": solid}

def armor_bones(set_):
    m = {"scavenger": ("hazmat", "rust", 0.0), "enforcer": ("riot", "chrome", 0.02), "vanguard": ("metal", "riot", 0.02), "lattice": ("weave", "dark", 0.16),
         "prototype": ("proto", "riot", 0.0), "orbital": ("white", "chrome", 0.0)}[set_]
    main, trim, g = m
    head = [c([-4, 24, -4], [8, 8, 8], main, g, 1.0)]
    body = [c([-4, 12, -2], [8, 12, 4], main, g, 0.8), c([-4, 15, -3.4], [8, 8, 1], trim, g, 0.4)]
    rarm = [c([-8, 12, -2], [4, 12, 4], main, g, 0.6)]
    larm = [c([4, 12, -2], [4, 12, 4], main, g, 0.6)]
    rleg = [c([-4, 3, -2], [4, 9, 4], main, g, 0.5)]
    lleg = [c([0, 3, -2], [4, 9, 4], main, g, 0.5)]
    rboot = [c([-4, 0, -2], [4, 4, 4], trim, 0, 0.9)]
    lboot = [c([0, 0, -2], [4, 4, 4], trim, 0, 0.9)]
    if set_ == "scavenger":
        head.append(c([-2, 24, -6.5], [4, 3, 2], "rust", 0, 0.2))           # respirator
        head.append(c([-3, 27, -5.2], [6, 2, 1], "dark", 0, 0.1, solid=(90, 110, 100)))  # goggles
        body.append(c([-3, 16, 2.5], [6, 7, 2], "cloth", 0, 0.2))           # air tank
        rarm.append(c([-8.5, 20, -2.5], [5, 3, 5], "rust", 0, 0.1))         # scrap plate
    elif set_ == "enforcer":
        head.append(c([-4, 26.5, -5.4], [8, 2, 1], "dark", 0, 0.2, solid=TEAL))  # visor glow
        rarm.append(c([-9, 20, -3], [6, 4, 6], "chrome", 0, 0.1))          # pauldrons
        larm.append(c([3, 20, -3], [6, 4, 6], "chrome", 0, 0.1))
        body.append(c([-1, 21, -3.8], [2, 2, 1], "dark", 0, 0, solid=RED))  # badge light
    elif set_ == "vanguard":
        head[0]["inflate"] = 1.4
        head.append(c([-4, 26.5, -5.8], [8, 2, 1], "dark", 0, 0.3, solid=TEAL))
        body.append(c([-4, 13, 2.5], [8, 10, 3], "riot", 0.05, 0.2))       # power pack
        rarm.append(c([-10, 19, -4], [7, 6, 8], "metal", 0, 0.1))          # big pauldrons
        larm.append(c([3, 19, -4], [7, 6, 8], "metal", 0, 0.1))
        rarm.append(c([-9, 25, -1], [2, 1, 2], "dark", 0, 0, solid=WHITE))  # shoulder lights
        larm.append(c([7, 25, -1], [2, 1, 2], "dark", 0, 0, solid=WHITE))
    elif set_ == "lattice":
        head.append(c([-1, 32.5, -4], [2, 2, 8], "weave", 0.6, 0))         # crest
        head.append(c([-4, 26.5, -5.2], [8, 1, 1], "dark", 0, 0.1, solid=TEAL))
        body.append(c([-0.5, 12, -3.6], [1, 12, 1], "dark", 0, 0, solid=TEAL))  # spine vein
    elif set_ == "prototype":
        head.append(c([-4, 26.5, -5.3], [8, 2, 1], "dark", 0, 0.2, solid=ORANGE))
        body.append(c([-3.5, 14, 2.5], [3, 8, 2], "riot", 0, 0.1))           # twin jet tanks
        body.append(c([0.5, 14, 2.5], [3, 8, 2], "riot", 0, 0.1))
        body.append(c([-3, 12.5, 3], [2, 1, 1], "dark", 0, 0, solid=ORANGE))
        body.append(c([1, 12.5, 3], [2, 1, 1], "dark", 0, 0, solid=ORANGE))
        rboot.append(c([-4, 0, 2], [4, 2, 1], "dark", 0, 0.2, solid=ORANGE))  # boot jets
        lboot.append(c([0, 0, 2], [4, 2, 1], "dark", 0, 0.2, solid=ORANGE))
    elif set_ == "orbital":
        head[0]["inflate"] = 1.2
        head.append(c([-4, 25.5, -5.5], [8, 4, 1], "dark", 0, 0.25, solid=(10, 12, 16)))   # faceless black visor
        head.append(c([-4, 27, -5.75], [8, 1, 1], "dark", 0, 0.1, solid=TEAL))           # teal visor line
        body.append(c([-4.5, 13, 2.5], [9, 10, 3], "white", 0, 0.2))                       # thruster pack
        body.append(c([-3.5, 11.5, 3], [2, 2, 2], "dark", 0, 0, solid=(120, 190, 255)))    # thruster nozzles
        body.append(c([1.5, 11.5, 3], [2, 2, 2], "dark", 0, 0, solid=(120, 190, 255)))
        rarm.append(c([-10, 20, -3], [6, 5, 6], "white", 0, 0.1))                          # rocket pod shoulder
        rarm.append(c([-10, 24.5, -4], [3, 2, 3], "chrome", 0, 0, solid=RED))
        larm.append(c([3.5, 20, -3], [5, 4, 6], "white", 0, 0.1))
        larm.append(c([7.6, 13, -2.5], [1, 4, 5], "chrome", 0, 0.1))                        # wrist laser
        larm.append(c([7.8, 14, -3.2], [1, 1, 1], "dark", 0, 0, solid=TEAL))
        body.append(c([-0.5, 15, -3.6], [1, 7, 1], "dark", 0, 0, solid=TEAL))
    return [
        {"name": "armorHead", "pivot": [0, 24, 0], "cubes": head},
        {"name": "armorBody", "pivot": [0, 24, 0], "cubes": body},
        {"name": "armorRightArm", "pivot": [-5, 22, 0], "cubes": rarm},
        {"name": "armorLeftArm", "pivot": [5, 22, 0], "cubes": larm},
        {"name": "armorRightLeg", "pivot": [-1.9, 12, 0], "cubes": rleg},
        {"name": "armorLeftLeg", "pivot": [1.9, 12, 0], "cubes": lleg},
        {"name": "armorRightBoot", "pivot": [-1.9, 12, 0], "cubes": rboot},
        {"name": "armorLeftBoot", "pivot": [1.9, 12, 0], "cubes": lboot},
    ]

def paint_armor(bones, tex, seed):
    rng = random.Random(seed)
    img = Image.new("RGBA", (tex, tex), (0, 0, 0, 0)); glow = Image.new("RGBA", (tex, tex), (0, 0, 0, 0))
    px, gx = img.load(), glow.load()
    for b in bones:
        for cb in b["cubes"]:
            u, v = cb["uv"]; wd, h, d = cb["_whd"]; pal = PAL[cb["mat"]]
            for yy in range(v, v + d + h):
                for xx in range(u, u + 2 * (wd + d)):
                    if yy < v + d and not (u + d <= xx < u + d + 2 * wd): continue
                    if cb["solid"]:
                        px[xx, yy] = cb["solid"] + (255,)
                        if cb["solid"] in (TEAL, RED, WHITE): gx[xx, yy] = cb["solid"] + (255,)
                        continue
                    col = pal[rng.randrange(4)] if rng.random() < 0.5 else pal[0]
                    if yy in (v + d, v + d + h - 1): col = tuple(max(0, k - 18) for k in col)  # edge shading
                    px[xx, yy] = col + (255,)
                    if cb["glow"] and rng.random() < cb["glow"]:
                        px[xx, yy] = TEAL + (255,); gx[xx, yy] = TEAL + (255,)
    return img, glow

def gen_armor():
    for set_ in ("scavenger", "enforcer", "vanguard", "lattice", "prototype", "orbital"):
        bones = armor_bones(set_)
        pack(bones, 128)
        geo = {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": f"geometry.{set_}", "texture_width": 128, "texture_height": 128,
               "visible_bounds_width": 3, "visible_bounds_height": 3, "visible_bounds_offset": [0, 1.5, 0]},
               "bones": [{"name": b["name"], "pivot": b["pivot"], "cubes": [{"origin": cb["origin"], "size": cb["size"], "uv": cb["uv"],
                          **({"inflate": cb["inflate"]} if cb["inflate"] else {})} for cb in b["cubes"]]} for b in bones]}]}
        w(f"{A}/geo/item/armor/{set_}.geo.json", geo)
        w(f"{A}/animations/item/armor/{set_}.animation.json", {"format_version": "1.8.0", "animations": {
            f"animation.{set_}.idle": {"loop": True, "animation_length": 2.0, "bones": {"armorHead": {"rotation": {"0.0": [0, 0, 0]}}}}}})
        img, glow = paint_armor(bones, 128, zlib.crc32(set_.encode()))
        os.makedirs(f"{A}/textures/item/armor", exist_ok=True)
        img.save(f"{A}/textures/item/armor/{set_}.png"); glow.save(f"{A}/textures/item/armor/{set_}_glowmask.png")
        os.makedirs(f"{A}/textures/models/armor", exist_ok=True)  # vanilla fallback layer (unused by GeckoLib renderer)
        Image.new("RGBA", (64, 32), (0, 0, 0, 0)).save(f"{A}/textures/models/armor/{set_}_layer_1.png")
        Image.new("RGBA", (64, 32), (0, 0, 0, 0)).save(f"{A}/textures/models/armor/{set_}_layer_2.png")

# ---------------- 16x16 icons from ascii masks ----------------
MASKS = {
 "helmet": ["................","................","....########....","...##########...","..############..","..############..","..#AAAAAAAAAA#..","..#AAAAAAAAAA#..","..##########...","..###....###....","..##......##....","................","................","................","................","................"],
 "chestplate": ["................","..###....###....","..####..####....","..##########....","...########.....","...###AA###.....","...########.....","...########.....","...########.....","...########.....","....######......","................","................","................","................","................"],
 "leggings": ["................","...#########....","...#########....","...###...###....","...###...###....","...###...###....","...###...###....","...###...###....","...###...###....","...AA.....AA....","................","................","................","................","................","................"],
 "boots": ["................","................","................","................","................","...###...###....","...###...###....","...###...###....","..####..####....","..AAAA..AAAA....","................","................","................","................","................","................"],
 "baton": [".............AA.","............AAA.","...........###..","..........###...",".........###....","........###.....",".......###......","......###.......",".....###........","....###.........","...##...........","..##............",".##.............","................","................","................"],
 "pistol": ["................","................","................","..############A.","..#AAAAAAAAAAA#.","..############..","..####..........","..###.#.........","..###...........","..###...........","..###...........","................","................","................","................","................"],
 "cutter": ["................","................","..........AA....","..#########AA...","..##########AA..","..#########AA...","...###....AA....","...###..........","...###..........","...##...........","................","................","................","................","................","................"],
 "grenade": ["................","......##........",".....#..#.......","......##........","....######......","...##AAAA##.....","...#A####A#.....","...#A####A#.....","...##AAAA##.....","....######......","................","................","................","................","................","................"],
 "vial": ["................","......####......","......#..#......","......#..#......",".....######.....","....#AAAAAA#....","....#AAAAAA#....","....#AAAAAA#....","....#AAAAAA#....",".....######.....","................","................","................","................","................","................"],
 "syringe": ["................","..............#.",".............#..","...........##...","..........#AA#..",".........#AA#...","........#AA#....",".......#AA#.....","......####......",".....##.........","....#...........","................","................","................","................","................"],
 "kit": ["................","................","......####......","...##########...","...#........#...","...#...AA...#...","...#..AAAA..#...","...#...AA...#...","...#........#...","...##########...","................","................","................","................","................","................"],
 "slug": ["................","................","................","................","......##........",".....#AA#.......",".....#AA#.......",".....#AA#.......",".....####.......",".....####.......","................","................","................","................","................","................"],
 "cell": ["................",".......##.......",".....######.....",".....#AAAA#.....",".....#AAAA#.....",".....#AAAA#.....",".....#AAAA#.....",".....#AAAA#.....",".....######.....","................","................","................","................","................","................","................"],
 "board": ["................","................","..############..","..#A..#..A...#..","..#.##.##..##.#.","..#.A.....A...#.","..##..####..#.#.","..#..A....A...#.","..############..","................","................","................","................","................","................","................"],
 "ingot": ["................","................","................","................","................","....########....","...#AAAAAAA#....","..##########....","..##########....","................","................","................","................","................","................","................"],
 "thread": ["................","...A............","....A...........",".....A....A.....","......A..A......",".......AA.......","......A..A......",".....A....A.....","....A......A....","...A........A...","................","................","................","................","................","................"],
}
def icon(mask, base, accent, seed):
    rng = random.Random(seed); img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); p = img.load()
    for y, row in enumerate(mask):
        for x, ch in enumerate(row[:16]):
            if ch == "#":
                col = base[rng.randrange(len(base))]
                if x == 0 or y == 0 or mask[y - 1][x] == "." : col = tuple(min(255, k + 30) for k in col)
                p[x, y] = col + (255,)
            elif ch == "A": p[x, y] = accent + (255,)
    return img

ITEMS = {
 # name: (display, mask, palette, accent)
 "refined_alloy": ("Refined Alloy", "ingot", "chrome", TEAL),
 "circuit_board": ("Circuit Board", "board", "riot", TEAL),
 "power_cell": ("Power Cell", "cell", "metal", RED),
 "purified_nanites": ("Purified Nanites", "vial", "chrome", TEAL),
 "lattice_thread": ("Lattice Thread", "thread", "weave", TEAL),
 "filtered_water": ("Filtered Water", "vial", "chrome", (70, 130, 220)),
 "med_gel": ("Med-Gel", "vial", "metal", (90, 230, 120)),
 "trauma_kit": ("Trauma Kit", "kit", "chrome", RED),
 "suppressant_shot": ("Suppressant Shot", "syringe", "chrome", (220, 200, 60)),
 "lattice_antigen": ("Lattice Antigen", "syringe", "chrome", TEAL),
 "purge_serum": ("Purge Serum", "vial", "dark", (240, 240, 255)),
 "shock_baton": ("Shock Baton", "baton", "riot", TEAL),
 "rail_pistol": ("Rail Pistol", "pistol", "metal", TEAL),
 "plasma_cutter": ("Plasma Cutter", "cutter", "hazmat", (120, 200, 255)),
 "scrambler_grenade": ("Nanite Scrambler Grenade", "grenade", "riot", TEAL),
 "rail_slug": ("Rail Slug", "slug", "metal", TEAL),
 "plasma_cell": ("Plasma Cell", "cell", "riot", (120, 200, 255)),
 "prototype_schematic": ("Prototype Jump-Jet Schematic", "board", "proto", ORANGE),
 "orbital_schematic": ("Orbital Aegis Schematic", "board", "white", TEAL),
 "ion_thruster": ("Ion Thruster", "cell", "white", (120, 190, 255)),
 "orbital_plating": ("Orbital Plating", "ingot", "white", TEAL),
 "aegis_core": ("Aegis Core", "grenade", "white", TEAL),
}
SETS = {"scavenger": ("Scavenger", "hazmat", (122, 66, 38)), "enforcer": ("Enforcer", "riot", TEAL),
        "vanguard": ("Vanguard", "metal", WHITE), "lattice": ("Lattice-Woven", "weave", TEAL),
        "prototype": ("Prototype Jump-Jet", "proto", ORANGE), "orbital": ("Orbital Aegis", "white", TEAL)}
PIECES = {"helmet": "Helmet", "chestplate": "Chestplate", "leggings": "Leggings", "boots": "Boots"}

def gen_items(lang):
    os.makedirs(f"{A}/textures/item", exist_ok=True)
    for k, (nm, mask, pal, acc) in ITEMS.items():
        icon(MASKS[mask], PAL[pal], acc, zlib.crc32(k.encode())).save(f"{A}/textures/item/{k}.png")
        parent = "minecraft:item/handheld" if k in ("shock_baton", "rail_pistol", "plasma_cutter") else "minecraft:item/generated"
        w(f"{A}/models/item/{k}.json", {"parent": parent, "textures": {"layer0": f"deadorbit:item/{k}"}})
        lang[f"item.deadorbit.{k}"] = nm
    for s, (nm, pal, acc) in SETS.items():
        for piece, pn in PIECES.items():
            k = f"{s}_{piece}"
            icon(MASKS[piece], PAL[pal], acc, zlib.crc32(k.encode())).save(f"{A}/textures/item/{k}.png")
            w(f"{A}/models/item/{k}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"deadorbit:item/{k}"}})
            lang[f"item.deadorbit.{k}"] = f"{nm} {pn}"

def face(seed, base, accent, kind):
    rng = random.Random(seed); img = Image.new("RGB", (16, 16)); p = img.load()
    for y in range(16):
        for x in range(16):
            col = base[rng.randrange(4)] if rng.random() < 0.5 else base[0]
            if x in (0, 15) or y in (0, 15): col = tuple(max(0, k - 25) for k in col)
            p[x, y] = col
    if kind == "front_fab":
        for y in range(3, 9):
            for x in range(3, 13): p[x, y] = (12, 20, 22) if (x + y) % 5 else accent
        for x in range(4, 12): p[x, 11] = accent
    elif kind == "front_pur":
        for y in range(3, 13):
            for x in range(5, 11): p[x, y] = accent if y > 6 else (18, 30, 34)
        for y in range(3, 13): p[4, y] = p[11, y] = (150, 156, 164)
    elif kind == "top":
        for x in range(3, 13): p[x, 7] = p[x, 8] = accent
    return img

def gen_blocks(lang):
    for name, nm, kind, acc in (("fabricator", "Fabricator", "front_fab", TEAL), ("purifier", "Purifier", "front_pur", (90, 230, 200))):
        os.makedirs(f"{A}/textures/block", exist_ok=True)
        face(1, PAL["metal"], acc, kind).save(f"{A}/textures/block/{name}_front.png")
        face(2, PAL["riot"], acc, "side").save(f"{A}/textures/block/{name}_side.png")
        face(3, PAL["metal"], acc, "top").save(f"{A}/textures/block/{name}_top.png")
        w(f"{A}/models/block/{name}.json", {"parent": "minecraft:block/orientable", "textures": {
            "front": f"deadorbit:block/{name}_front", "side": f"deadorbit:block/{name}_side", "top": f"deadorbit:block/{name}_top"}})
        w(f"{A}/models/item/{name}.json", {"parent": f"deadorbit:block/{name}"})
        w(f"{A}/blockstates/{name}.json", {"variants": {f"facing={f}": {"model": f"deadorbit:block/{name}", **({"y": r} if r else {})}
                                                         for f, r in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
        w(f"{D}/deadorbit/loot_table/blocks/{name}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"deadorbit:{name}"}],
                                                                                              "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
        lang[f"block.deadorbit.{name}"] = nm
    w(f"{D}/minecraft/tags/block/mineable/pickaxe.json", {"replace": False, "values": ["deadorbit:fabricator", "deadorbit:purifier"]})
    w(f"{D}/minecraft/tags/block/needs_stone_tool.json", {"replace": False, "values": ["deadorbit:fabricator", "deadorbit:purifier"]})

def gen_recipes():
    R = f"{D}/deadorbit/recipe"
    w(f"{R}/fabricator.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["III", "SCS", "SRS"],
        "key": {"I": {"item": "minecraft:iron_ingot"}, "S": {"item": "deadorbit:scrap_metal"}, "C": {"item": "minecraft:crafting_table"}, "R": {"item": "minecraft:redstone"}},
        "result": {"id": "deadorbit:fabricator", "count": 1}})
    w(f"{R}/purifier.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["GGG", "SCS", "SNS"],
        "key": {"G": {"item": "minecraft:glass"}, "S": {"item": "deadorbit:scrap_metal"}, "C": {"item": "minecraft:cauldron"}, "N": {"item": "deadorbit:nanite_dust"}},
        "result": {"id": "deadorbit:purifier", "count": 1}})
    def st(kind, name, ins, out, n=1):
        w(f"{R}/{kind}/{name}.json", {"type": f"deadorbit:{kind}", "ingredients": [
            ({"tag": i[1:]} if i.startswith("#") else {"item": i}) | {"count": c} for i, c in ins], "result": {"id": out, "count": n}})
    F, P = "fabricating", "purifying"
    st(F, "refined_alloy", [("deadorbit:scrap_metal", 3), ("minecraft:iron_ingot", 1)], "deadorbit:refined_alloy", 2)
    st(F, "circuit_board", [("deadorbit:refined_alloy", 1), ("minecraft:redstone", 2), ("minecraft:copper_ingot", 1)], "deadorbit:circuit_board")
    st(F, "power_cell", [("deadorbit:circuit_board", 1), ("deadorbit:drone_core", 1), ("deadorbit:refined_alloy", 1)], "deadorbit:power_cell")
    st(F, "lattice_thread", [("deadorbit:purified_nanites", 2), ("deadorbit:hive_tissue", 1), ("deadorbit:camo_fiber", 1)], "deadorbit:lattice_thread")
    st(F, "shock_baton", [("deadorbit:refined_alloy", 2), ("deadorbit:circuit_board", 1), ("minecraft:stick", 1)], "deadorbit:shock_baton")
    st(F, "rail_pistol", [("deadorbit:refined_alloy", 4), ("deadorbit:circuit_board", 2), ("deadorbit:power_cell", 1)], "deadorbit:rail_pistol")
    st(F, "plasma_cutter", [("deadorbit:refined_alloy", 5), ("deadorbit:power_cell", 2), ("deadorbit:overclock_gland", 2)], "deadorbit:plasma_cutter")
    st(F, "scrambler_grenade", [("deadorbit:purified_nanites", 1), ("deadorbit:circuit_board", 1), ("deadorbit:scrap_metal", 2)], "deadorbit:scrambler_grenade", 2)
    st(F, "rail_slug", [("deadorbit:scrap_metal", 2), ("minecraft:copper_ingot", 1)], "deadorbit:rail_slug", 6)
    st(F, "plasma_cell", [("deadorbit:acid_glob", 2), ("deadorbit:refined_alloy", 1), ("minecraft:glowstone_dust", 1)], "deadorbit:plasma_cell", 2)
    armor = {"scavenger": [("deadorbit:scrap_metal", None), ("minecraft:leather", None)],
             "enforcer": [("deadorbit:refined_alloy", None), ("deadorbit:circuit_board", 1)],
             "vanguard": [("deadorbit:refined_alloy", None), ("deadorbit:power_cell", 1), ("deadorbit:juggernaut_core", 1)],
             "lattice": [("deadorbit:lattice_thread", None), ("deadorbit:purified_nanites", 2), ("deadorbit:hive_tissue", 1)],
             "prototype": [("deadorbit:orbital_plating", None), ("deadorbit:ion_thruster", 1), ("deadorbit:power_cell", 2)],
             "orbital": [("deadorbit:orbital_plating", None), ("deadorbit:aegis_core", 1), ("deadorbit:ion_thruster", 2), ("deadorbit:lattice_thread", 2)]}
    size = {"helmet": 5, "chestplate": 8, "leggings": 7, "boots": 4}
    for s, ins in armor.items():
        for piece, n in size.items():
            st(F, f"{s}_{piece}", [(i, c if c else n) for i, c in ins], f"deadorbit:{s}_{piece}")
    st(F, "ion_thruster", [("deadorbit:prototype_schematic", 1), ("deadorbit:power_cell", 2), ("deadorbit:overclock_gland", 2), ("minecraft:blaze_powder", 2)], "deadorbit:ion_thruster")
    st(F, "orbital_plating", [("deadorbit:prototype_schematic", 1), ("deadorbit:refined_alloy", 3), ("deadorbit:purified_nanites", 1), ("minecraft:quartz", 4)], "deadorbit:orbital_plating", 2)
    st(F, "aegis_core", [("deadorbit:orbital_schematic", 1), ("deadorbit:juggernaut_core", 2), ("deadorbit:power_cell", 4), ("minecraft:nether_star", 1)], "deadorbit:aegis_core", 4)
    st(P, "purified_nanites", [("deadorbit:nanite_dust", 3), ("minecraft:glass_bottle", 1)], "deadorbit:purified_nanites")
    st(P, "filtered_water", [("minecraft:potion", 1), ("minecraft:charcoal", 1)], "deadorbit:filtered_water", 2)
    st(P, "med_gel", [("deadorbit:purified_nanites", 1), ("minecraft:slime_ball", 1), ("minecraft:glass_bottle", 1)], "deadorbit:med_gel", 2)
    st(P, "med_gel_kelp", [("deadorbit:purified_nanites", 1), ("minecraft:dried_kelp", 4), ("minecraft:glass_bottle", 1)], "deadorbit:med_gel")
    st(P, "trauma_kit", [("deadorbit:med_gel", 2), ("minecraft:paper", 2), ("minecraft:white_wool", 1)], "deadorbit:trauma_kit")
    st(P, "suppressant_shot", [("deadorbit:purified_nanites", 2), ("deadorbit:acid_glob", 1), ("minecraft:glass_bottle", 1)], "deadorbit:suppressant_shot")
    st(P, "lattice_antigen", [("deadorbit:hive_tissue", 2), ("deadorbit:purified_nanites", 3), ("deadorbit:camo_fiber", 1)], "deadorbit:lattice_antigen")
    st(P, "purge_serum", [("deadorbit:juggernaut_core", 1), ("deadorbit:lattice_antigen", 2), ("minecraft:nether_star", 1)], "deadorbit:purge_serum")

if __name__ == "__main__":
    lang = json.load(open(f"{A}/lang/en_us.json"))
    gen_armor(); gen_items(lang); gen_blocks(lang); gen_recipes()
    w(f"{A}/lang/en_us.json", lang)
    print("stage3 assets ok")
