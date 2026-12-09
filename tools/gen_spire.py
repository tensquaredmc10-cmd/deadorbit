"""Spire dimension, final arena template, boss + conduit models/animations/textures."""
import json, math, os, random, sys
sys.path.insert(0, "tools")
from gen_structures import T, P, R, G, L, N, FLOOR, AIR, w, D, A
from gen_entities import cube, pack, paint, geo_json

def dimension():
    w(f"{D}/deadorbit/dimension_type/spire.json", {"ultrawarm": False, "natural": False, "coordinate_scale": 1.0, "has_skylight": True, "has_ceiling": False,
        "ambient_light": 0.15, "fixed_time": 18000, "monster_spawn_light_level": 0, "monster_spawn_block_light_limit": 0, "piglin_safe": False, "bed_works": False,
        "respawn_anchor_works": False, "has_raids": False, "logical_height": 256, "min_y": 0, "height": 256, "infiniburn": "#minecraft:infiniburn_end", "effects": "minecraft:the_end"})
    w(f"{D}/deadorbit/worldgen/biome/orbital_void.json", {"has_precipitation": False, "temperature": 0.5, "downfall": 0.0,
        "effects": {"fog_color": 1310740, "sky_color": 0, "water_color": 3142624, "water_fog_color": 329011, "mood_sound": {"sound": "minecraft:ambient.basalt_deltas.mood", "tick_delay": 6000, "block_search_extent": 8, "offset": 2.0}},
        "spawners": {}, "spawn_costs": {}, "carvers": {}, "features": []})
    w(f"{D}/deadorbit/dimension/spire.json", {"type": "deadorbit:spire", "generator": {"type": "minecraft:flat", "settings": {
        "biome": "deadorbit:orbital_void", "layers": [], "lakes": False, "features": False, "structure_overrides": []}}})

def arena():
    t = T(49, 26, 49, 4911)
    c = 24
    for x in range(49):
        for z in range(49):
            d = math.hypot(x - c, z - c)
            if d <= 23.5:
                ring = int(d) % 6 == 0
                t.set(x, 0, z, "minecraft:sea_lantern" if ring and t.r.random() < 0.5 else (P if t.r.random() < 0.8 else R))
            if 22.5 < d <= 23.5:
                for y in range(1, 4): t.set(x, y, z, "minecraft:iron_bars[east=false,north=false,south=false,waterlogged=false,west=false]")
            if d <= 5.5: t.set(x, 1, z, N if d > 2 else "minecraft:sea_lantern")
    for i in range(12):
        a = i * math.pi / 6
        px, pz = int(round(c + math.cos(a) * 20)), int(round(c + math.sin(a) * 20))
        for y in range(1, 16 + (i % 3) * 3):
            for dx in (0, 1):
                for dz in (0, 1): t.set(px + dx, y, pz + dz, P if y % 5 else "minecraft:sea_lantern")
        t.set(px, 16 + (i % 3) * 3, pz, L)
    for i in range(4):  # conduit sockets
        a = i * math.pi / 2
        sx, sz = int(round(c + math.cos(a) * 14)), int(round(c + math.sin(a) * 14))
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1): t.set(sx + dx, 0, sz + dz, "minecraft:polished_deepslate")
    # arrival pad + return gate (south)
    for x in range(21, 28):
        for z in range(40, 47): t.set(x, 0, z, FLOOR)
    t.set(24, 1, 46, "deadorbit:uplink_gate")
    t.set(24, 1, 43, AIR); t.set(24, 2, 43, AIR)
    for x in range(22, 27): t.set(x, 1, 47, "minecraft:iron_bars[east=true,north=false,south=false,waterlogged=false,west=true]")
    t.save("spire_arena")

def boss_model():
    bones = [
        {"name": "base", "parent": "root", "pivot": [0, 0, 0], "cubes": [cube([-9, 0, -9], [18, 8, 18], "flesh", 0.3), cube([-6, 8, -6], [12, 4, 12], "flesh", 0.4)]},
        {"name": "torso", "parent": "base", "pivot": [0, 12, 0], "cubes": [cube([-8, 12, -5], [16, 22, 10], "chrome", 0.08), cube([-4, 22, -6], [8, 8, 2], "dark", 1.0)]},
        {"name": "head", "parent": "torso", "pivot": [0, 34, 0], "cubes": [cube([-5, 34, -5], [10, 11, 10], "skin", 0.1, eyes=True)]},
        {"name": "halo", "parent": "head", "pivot": [0, 50, 0], "cubes": [cube([-10, 49, -1], [20, 2, 2], "dark", 1.0), cube([-1, 49, -10], [2, 2, 20], "dark", 1.0)]},
        {"name": "right_arm", "parent": "torso", "pivot": [-10, 32, 0], "cubes": [cube([-16, 8, -3], [6, 26, 6], "chrome", 0.1), cube([-17, 4, -4], [8, 6, 8], "flesh", 0.5)]},
        {"name": "left_arm", "parent": "torso", "pivot": [10, 32, 0], "cubes": [cube([10, 8, -3], [6, 26, 6], "chrome", 0.1), cube([9, 4, -4], [8, 6, 8], "flesh", 0.5)]},
        {"name": "tendril_a", "parent": "base", "pivot": [8, 4, 8], "cubes": [cube([8, 1, 8], [4, 4, 16], "flesh", 0.4)]},
        {"name": "tendril_b", "parent": "base", "pivot": [-8, 4, 8], "cubes": [cube([-12, 1, 8], [4, 4, 16], "flesh", 0.4)]},
        {"name": "tendril_c", "parent": "base", "pivot": [0, 4, -8], "cubes": [cube([-2, 1, -24], [4, 4, 16], "flesh", 0.4)]},
        {"name": "wing_l", "parent": "torso", "pivot": [6, 30, 5], "cubes": [cube([6, 18, 5], [2, 18, 14], "dark", 0.5)]},
        {"name": "wing_r", "parent": "torso", "pivot": [-6, 30, 5], "cubes": [cube([-8, 18, 5], [2, 18, 14], "dark", 0.5)]},
    ]
    pack(bones, 256)
    w(f"{A}/geo/entity/keeper_of_all.geo.json", geo_json("keeper_of_all", bones, 256))
    img, glow = paint(bones, 256, random.Random(4911), True)
    img.save(f"{A}/textures/entity/keeper_of_all.png"); glow.save(f"{A}/textures/entity/keeper_of_all_glowmask.png")
    def kf(p): return {f"{t:.2f}": v for t, v in p}
    def a(length, loop, bones_): return {"loop": loop, "animation_length": length, "bones": bones_}
    halo_spin = {"rotation": kf([(0, [0, 0, 0]), (4, [0, 360, 0])])}
    A_ = {
     "animation.keeper_of_all.idle": a(4, True, {"halo": halo_spin, "torso": {"rotation": kf([(0, [0, 0, 0]), (2, [4, 0, 2]), (4, [0, 0, 0])])},
        "tendril_a": {"rotation": kf([(0, [0, 0, 0]), (2, [0, 20, 0]), (4, [0, 0, 0])])}, "tendril_b": {"rotation": kf([(0, [0, 0, 0]), (2, [0, -20, 0]), (4, [0, 0, 0])])},
        "wing_l": {"rotation": kf([(0, [0, 10, 0]), (2, [0, 25, 0]), (4, [0, 10, 0])])}, "wing_r": {"rotation": kf([(0, [0, -10, 0]), (2, [0, -25, 0]), (4, [0, -10, 0])])}}),
     "animation.keeper_of_all.walk": a(2, True, {"halo": halo_spin, "base": {"position": kf([(0, [0, 0, 0]), (1, [0, 1, 0]), (2, [0, 0, 0])])},
        "right_arm": {"rotation": kf([(0, [-15, 0, 0]), (1, [15, 0, 0]), (2, [-15, 0, 0])])}, "left_arm": {"rotation": kf([(0, [15, 0, 0]), (1, [-15, 0, 0]), (2, [15, 0, 0])])}}),
     "animation.keeper_of_all.hover": a(3, True, {"halo": halo_spin, "base": {"scale": kf([(0, [0.7, 0.7, 0.7]), (1.5, [0.75, 0.6, 0.75]), (3, [0.7, 0.7, 0.7])])},
        "wing_l": {"rotation": kf([(0, [0, 40, 0]), (1.5, [0, 70, 0]), (3, [0, 40, 0])])}, "wing_r": {"rotation": kf([(0, [0, -40, 0]), (1.5, [0, -70, 0]), (3, [0, -40, 0])])},
        "right_arm": {"rotation": kf([(0, [0, 0, 30]), (3, [0, 0, 30])])}, "left_arm": {"rotation": kf([(0, [0, 0, -30]), (3, [0, 0, -30])])}}),
     "animation.keeper_of_all.attack": a(1.0, False, {"right_arm": {"rotation": kf([(0, [0, 0, 0]), (0.3, [-150, 0, 20]), (0.6, [-30, 0, -20]), (1, [0, 0, 0])])},
        "left_arm": {"rotation": kf([(0, [0, 0, 0]), (0.35, [-150, 0, -20]), (0.65, [-30, 0, 20]), (1, [0, 0, 0])])}, "torso": {"rotation": kf([(0, [0, 0, 0]), (0.4, [20, 0, 0]), (1, [0, 0, 0])])}}),
     "animation.keeper_of_all.ability": a(1.5, False, {"torso": {"rotation": kf([(0, [0, 0, 0]), (0.4, [-20, 0, 0]), (1.2, [-20, 0, 0]), (1.5, [0, 0, 0])])},
        "right_arm": {"rotation": kf([(0, [0, 0, 0]), (0.4, [-90, 0, 40]), (1.2, [-90, 0, 40]), (1.5, [0, 0, 0])])},
        "left_arm": {"rotation": kf([(0, [0, 0, 0]), (0.4, [-90, 0, -40]), (1.2, [-90, 0, -40]), (1.5, [0, 0, 0])])}, "halo": {"scale": kf([(0, [1, 1, 1]), (0.6, [1.6, 1.6, 1.6]), (1.5, [1, 1, 1])])}}),
     "animation.keeper_of_all.sing": a(3, False, {"head": {"rotation": kf([(0, [0, 0, 0]), (0.5, [-35, 0, 0]), (2.5, [-35, 0, 0]), (3, [0, 0, 0])])},
        "halo": {"rotation": kf([(0, [0, 0, 0]), (3, [0, 720, 0])]), "scale": kf([(0, [1, 1, 1]), (1.5, [1.4, 1.4, 1.4]), (3, [1, 1, 1])])}}),
     "animation.keeper_of_all.subdue": a(2, False, {"torso": {"rotation": kf([(0, [0, 0, 0]), (2, [35, 0, 0])])}, "head": {"rotation": kf([(0, [0, 0, 0]), (2, [25, 0, 0])])},
        "right_arm": {"rotation": kf([(0, [0, 0, 0]), (2, [20, 0, 10])])}, "left_arm": {"rotation": kf([(0, [0, 0, 0]), (2, [20, 0, -10])])}}),
     "animation.keeper_of_all.subdued": a(4, True, {"torso": {"rotation": kf([(0, [35, 0, 0]), (2, [33, 0, 0]), (4, [35, 0, 0])])}, "head": {"rotation": kf([(0, [25, 0, 0]), (4, [25, 0, 0])])},
        "right_arm": {"rotation": kf([(0, [20, 0, 10]), (4, [20, 0, 10])])}, "left_arm": {"rotation": kf([(0, [20, 0, -10]), (4, [20, 0, -10])])}}),
    }
    w(f"{A}/animations/entity/keeper_of_all.animation.json", {"format_version": "1.8.0", "animations": A_})

def conduit_model():
    bones = [{"name": "base", "parent": "root", "pivot": [0, 0, 0], "cubes": [cube([-5, 0, -5], [10, 4, 10], "metal"), cube([-2, 4, -2], [4, 28, 4], "dark", 0.35)]},
             {"name": "crystal", "parent": "base", "pivot": [0, 37, 0], "cubes": [cube([-4, 33, -4], [8, 8, 8], "flesh", 0.85)]}]
    pack(bones, 64)
    w(f"{A}/geo/entity/lattice_conduit.geo.json", geo_json("lattice_conduit", bones, 64))
    for ev in (False, True):
        img, glow = paint(bones, 64, random.Random(77), ev)
        suf = "_evolved" if ev else ""
        img.save(f"{A}/textures/entity/lattice_conduit{suf}.png"); glow.save(f"{A}/textures/entity/lattice_conduit{suf}_glowmask.png")
    def kf(p): return {f"{t:.2f}": v for t, v in p}
    spin = {"crystal": {"rotation": kf([(0, [0, 0, 0]), (3, [0, 360, 0])]), "position": kf([(0, [0, 0, 0]), (1.5, [0, 1.5, 0]), (3, [0, 0, 0])])}}
    pulse = {"crystal": {"scale": kf([(0, [1, 1, 1]), (0.3, [1.3, 1.3, 1.3]), (0.6, [1, 1, 1])])}}
    w(f"{A}/animations/entity/lattice_conduit.animation.json", {"format_version": "1.8.0", "animations": {
        "animation.lattice_conduit.idle": {"loop": True, "animation_length": 3, "bones": spin},
        "animation.lattice_conduit.walk": {"loop": True, "animation_length": 3, "bones": spin},
        "animation.lattice_conduit.attack": {"loop": False, "animation_length": 0.6, "bones": pulse},
        "animation.lattice_conduit.ability": {"loop": False, "animation_length": 0.6, "bones": pulse}}})

dimension(); arena(); boss_model(); conduit_model()
lang_p = f"{A}/lang/en_us.json"; lang = json.load(open(lang_p))
lang.update({"entity.deadorbit.keeper_of_all": "The Keeper of All", "entity.deadorbit.lattice_conduit": "Lattice Conduit", "survivor.deadorbit.awakened": "Awakened"})
json.dump(lang, open(lang_p, "w"), indent=2)
print("spire ok")
