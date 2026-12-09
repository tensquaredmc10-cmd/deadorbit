"""Item textures/models, lang, loot tables, spawn rules and loot modifiers. Run from repo root."""
import json, os, random
from PIL import Image

A = "src/main/resources/assets/deadorbit"; D = "src/main/resources/data"
TEAL = (0x2F, 0xF3, 0xE0, 255); RED = (0xE0, 0x31, 0x3B, 255)
def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True); json.dump(obj, open(path, "w"), indent=2)

MATERIALS = {
    "nanite_dust": ("Nanite Dust", [(40, 60, 64), (47, 243, 224), (30, 160, 150)], "dust"),
    "scrap_metal": ("Scrap Metal", [(92, 98, 106), (122, 66, 38), (64, 68, 74)], "plate"),
    "acid_glob": ("Nanite Acid Glob", [(120, 200, 60), (47, 243, 224), (70, 120, 40)], "blob"),
    "drone_core": ("Drone Core", [(76, 82, 90), (224, 49, 59), (40, 44, 50)], "core"),
    "juggernaut_core": ("Juggernaut Reactor Core", [(110, 114, 120), (224, 49, 59), (47, 243, 224)], "core"),
    "hive_tissue": ("Hive Tissue", [(40, 70, 66), (47, 243, 224), (26, 48, 46)], "blob"),
    "camo_fiber": ("Camo Fiber", [(150, 156, 164), (176, 182, 190), (47, 243, 224)], "strand"),
    "overclock_gland": ("Overclock Gland", [(90, 42, 34), (224, 49, 59), (140, 80, 46)], "blob"),
}

def icon(kind, pal, seed):
    r = random.Random(seed); img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); p = img.load()
    base, hi, dark = [c + (255,) for c in pal]
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            inside = {"dust": r.random() < 0.5 and dx*dx+dy*dy < 30 and y > 5,
                      "plate": 3 <= x <= 12 and 4 <= y <= 11 and not (x + y) % 11 == 0,
                      "blob": dx*dx/36 + dy*dy/28 < 1,
                      "core": abs(dx) + abs(dy) < 7,
                      "strand": abs((x - y)) < 2 or abs((x + y) - 15) < 1}[kind]
            if inside:
                p[x, y] = dark if (dx + dy) > 4 else base
                if r.random() < 0.18: p[x, y] = hi
    if kind == "core": p[7, 7] = p[8, 8] = p[7, 8] = p[8, 7] = hi
    return img

lang = json.load(open(f"{A}/lang/en_us.json"))
for i, (key, (nm, pal, kind)) in enumerate(MATERIALS.items()):
    os.makedirs(f"{A}/textures/item", exist_ok=True)
    icon(kind, pal, i).save(f"{A}/textures/item/{key}.png")
    w(f"{A}/models/item/{key}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"deadorbit:item/{key}"}})
    lang[f"item.deadorbit.{key}"] = nm

MOBS = {"keeper": "Keeper", "burnout": "Burnout", "plated": "Plated", "spitter": "Spitter", "shrieker": "Shrieker",
        "leaper": "Leaper", "ghost": "Ghost", "drone_host": "Drone-Host", "security_drone": "Security Drone",
        "crawler": "Crawler", "juggernaut": "Juggernaut", "hive_node": "Hive Node"}
for k, nm in MOBS.items():
    lang[f"entity.deadorbit.{k}"] = nm
    lang[f"item.deadorbit.{k}_spawn_egg"] = f"{nm} Spawn Egg"
    w(f"{A}/models/item/{k}_spawn_egg.json", {"parent": "minecraft:item/template_spawn_egg"})
lang["entity.deadorbit.acid_glob"] = "Nanite Acid Glob"
lang["key.deadorbit.dodge"] = "Dodge Roll"
lang["key.categories.deadorbit"] = "DEAD ORBIT"
w(f"{A}/lang/en_us.json", lang)

# ---- loot tables ----
def item(name, lo, hi, chance=None, looting=True):
    e = {"type": "minecraft:item", "name": name, "functions": [
        {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]}
    if looting: e["functions"].append({"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}})
    pool = {"rolls": 1, "entries": [e]}
    if chance: pool["conditions"] = [{"condition": "minecraft:random_chance_with_enchanted_bonus", "enchantment": "minecraft:looting", "unenchanted_chance": chance, "enchanted_chance": {"type": "minecraft:linear", "base": chance + 0.02, "per_level_above_first": 0.02}}]
    return pool
LOOT = {
    "keeper": [item("minecraft:rotten_flesh", 0, 2), item("deadorbit:nanite_dust", 1, 1, 0.25)],
    "burnout": [item("deadorbit:overclock_gland", 1, 1, 0.3), item("minecraft:rotten_flesh", 0, 1)],
    "plated": [item("deadorbit:scrap_metal", 1, 3), item("minecraft:iron_nugget", 0, 3, 0.4)],
    "spitter": [item("deadorbit:acid_glob", 1, 2, 0.6), item("deadorbit:nanite_dust", 1, 1, 0.3)],
    "shrieker": [item("deadorbit:nanite_dust", 1, 3), item("minecraft:redstone", 1, 2, 0.5)],
    "leaper": [item("minecraft:string", 0, 2), item("deadorbit:nanite_dust", 1, 1, 0.3)],
    "ghost": [item("deadorbit:camo_fiber", 1, 2, 0.6), item("deadorbit:nanite_dust", 1, 1, 0.3)],
    "drone_host": [item("deadorbit:scrap_metal", 0, 2), item("deadorbit:nanite_dust", 1, 1, 0.3)],
    "security_drone": [item("deadorbit:drone_core", 1, 1, 0.5), item("deadorbit:scrap_metal", 0, 1)],
    "crawler": [item("deadorbit:nanite_dust", 1, 1, 0.1, looting=False)],
    "juggernaut": [item("deadorbit:juggernaut_core", 1, 1), item("deadorbit:scrap_metal", 3, 6), item("deadorbit:nanite_dust", 2, 5)],
    "hive_node": [item("deadorbit:hive_tissue", 2, 4), item("deadorbit:nanite_dust", 3, 6)],
}
for k, pools in LOOT.items():
    w(f"{D}/deadorbit/loot_table/entities/{k}.json", {"type": "minecraft:entity", "pools": pools})

# ---- natural spawns: replace vanilla zombies with the Lattice ----
w(f"{D}/deadorbit/neoforge/biome_modifier/remove_vanilla_zombies.json", {
    "type": "neoforge:remove_spawns", "biomes": "#minecraft:is_overworld",
    "entity_types": ["minecraft:zombie", "minecraft:husk", "minecraft:zombie_villager"]})
spawns = [("keeper", 100, 2, 4), ("burnout", 30, 1, 2), ("crawler", 25, 2, 4), ("spitter", 15, 1, 1), ("plated", 15, 1, 2),
          ("leaper", 12, 1, 1), ("shrieker", 6, 1, 1), ("ghost", 6, 1, 1), ("drone_host", 6, 1, 1)]
w(f"{D}/deadorbit/neoforge/biome_modifier/lattice_spawns.json", {
    "type": "neoforge:add_spawns", "biomes": "#minecraft:is_overworld",
    "spawners": [{"type": f"deadorbit:{k}", "weight": wt, "minCount": a, "maxCount": b} for k, wt, a, b in spawns]})

# ---- global loot modifier (chest scarcity) ----
w(f"{D}/deadorbit/loot_modifiers/scarcity.json", {"type": "deadorbit:scarcity", "conditions": []})
w(f"{D}/neoforge/loot_modifiers/global_loot_modifiers.json", {"replace": False, "entries": ["deadorbit:scarcity"]})
print("data ok")
