"""Builds DEAD ORBIT structure templates (.nbt), worldgen JSON, chest loot, block assets and lore lang.
Run from repo root: python3 tools/gen_structures.py"""
import gzip, json, os, random, struct, sys, zlib
from PIL import Image
sys.path.insert(0, "tools")
from lore_stage4 import LORE

A = "src/main/resources/assets/deadorbit"; D = "src/main/resources/data"
def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True); json.dump(obj, open(path, "w"), indent=1)

# ---------------- NBT writer ----------------
class Byte(int): pass
class Int(int): pass
class Double(float): pass
class Float(float): pass
def _s(x): b = x.encode(); return struct.pack(">H", len(b)) + b
def _payload(v):
    if isinstance(v, Byte): return 1, struct.pack(">b", v)
    if isinstance(v, bool): return 1, struct.pack(">b", int(v))
    if isinstance(v, Int) or isinstance(v, int): return 3, struct.pack(">i", v)
    if isinstance(v, Float): return 5, struct.pack(">f", v)
    if isinstance(v, (Double, float)): return 6, struct.pack(">d", v)
    if isinstance(v, str): return 8, _s(v)
    if isinstance(v, list):
        if not v: return 9, bytes([0]) + struct.pack(">i", 0)
        items = [_payload(x) for x in v]; t = items[0][0]
        return 9, bytes([t]) + struct.pack(">i", len(v)) + b"".join(p for _, p in items)
    if isinstance(v, dict):
        out = b""
        for k, x in v.items():
            t, p = _payload(x); out += bytes([t]) + _s(k) + p
        return 10, out + b"\x00"
    raise TypeError(v)
def nbt_file(root): t, p = _payload(root); return gzip.compress(bytes([t]) + _s("") + p)

# ---------------- template builder ----------------
P, R, G, L, N = "deadorbit:arcology_plating", "deadorbit:rusted_plating", "deadorbit:cracked_glass", "deadorbit:emergency_light", "deadorbit:nanite_crust"
FLOOR, CONC, AIR = "minecraft:polished_deepslate", "minecraft:gray_concrete", "minecraft:air"

class T:
    def __init__(self, sx, sy, sz, seed):
        self.size = (sx, sy, sz); self.b = {}; self.nbt = {}; self.ents = []; self.r = random.Random(seed)
    def set(self, x, y, z, st, nbt=None):
        if 0 <= x < self.size[0] and 0 <= y < self.size[1] and 0 <= z < self.size[2]:
            self.b[(x, y, z)] = st
            if nbt: self.nbt[(x, y, z)] = nbt
            else: self.nbt.pop((x, y, z), None)
    def fill(self, x0, y0, z0, x1, y1, z1, st):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1): self.set(x, y, z, st)
    def box(self, x0, y0, z0, x1, y1, z1, wall, floor=FLOOR, ceil=None, decay=0.0):
        self.fill(x0, y0, z0, x1, y1, z1, AIR)
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                self.set(x, y0, z, floor)
                if ceil and self.r.random() >= decay: self.set(x, y1, z, ceil)
        for y in range(y0 + 1, y1 + (0 if ceil else 1)):
            for x in range(x0, x1 + 1):
                for z in (z0, z1):
                    if self.r.random() >= decay: self.set(x, y, z, wall() if callable(wall) else wall)
            for z in range(z0, z1 + 1):
                for x in (x0, x1):
                    if self.r.random() >= decay: self.set(x, y, z, wall() if callable(wall) else wall)
    def chest(self, x, y, z, table, facing="north"):
        self.set(x, y, z, f"minecraft:chest[facing={facing},type=single,waterlogged=false]", {"id": "minecraft:chest", "LootTable": f"deadorbit:chests/{table}"})
    def terminal(self, x, y, z, entry, facing="north"):
        self.set(x, y, z, f"deadorbit:terminal[facing={facing}]", {"id": "deadorbit:terminal", "entry": entry})
    def emitter(self, x, y, z, frag): self.set(x, y, z, f"deadorbit:signal_emitter[fragment={frag}]")
    def mob(self, x, y, z, eid, extra=None):
        n = {"id": f"deadorbit:{eid}", "PersistenceRequired": Byte(1)}; n.update(extra or {})
        self.ents.append({"pos": [Double(x + 0.5), Double(y), Double(z + 0.5)], "blockPos": [Int(x), Int(y), Int(z)], "nbt": n})
    def ladder(self, x, z, y0, y1, facing):
        for y in range(y0, y1 + 1): self.set(x, y, z, f"minecraft:ladder[facing={facing},waterlogged=false]")
    def save(self, name):
        palette, idx, blocks = [], {}, []
        for pos, st in sorted(self.b.items()):
            if st not in idx:
                idx[st] = len(palette)
                if "[" in st:
                    nm, props = st[:-1].split("[")
                    palette.append({"Name": nm, "Properties": dict(kv.split("=") for kv in props.split(","))})
                else: palette.append({"Name": st})
            e = {"pos": [Int(pos[0]), Int(pos[1]), Int(pos[2])], "state": Int(idx[st])}
            if pos in self.nbt: e["nbt"] = self.nbt[pos]
            blocks.append(e)
        root = {"DataVersion": Int(3955), "size": [Int(s) for s in self.size], "palette": palette, "blocks": blocks, "entities": self.ents}
        os.makedirs(f"{D}/deadorbit/structure", exist_ok=True)
        open(f"{D}/deadorbit/structure/{name}.nbt", "wb").write(nbt_file(root))
        print(f"  {name}: {len(blocks)} blocks, {len(self.ents)} mobs")

def wallmix(t): return lambda: t.r.choice([P, P, P, R, R, CONC])

SURVIVORS = {"ruin_a": [(10, 15, 11, "mira"), (11, 15, 10, "juno")], "ruin_b": [(11, 8, 11, "okafor"), (3, 15, 3, "ramos")],
             "lab_a": [(4, 1, 20, "hollis")], "lab_b": [(20, 1, 4, "sato")]}

# ---------------- POD 07 (start chamber, placed at spawn) ----------------
def pod07():
    t = T(21, 11, 19, 7)
    t.box(0, 0, 0, 20, 9, 18, wallmix(t), ceil=P, decay=0.0)
    for x in range(3, 18):                       # cracked skylight
        for z in range(5, 13):
            if t.r.random() < 0.55: t.set(x, 9, z, G)
            elif t.r.random() < 0.3: t.set(x, 9, z, AIR)
    # pods: two rows of four; Pod 07 open at (10,1,9)
    pods = [(4, 4), (7, 4), (13, 4), (16, 4), (4, 14), (7, 14), (13, 14), (16, 14)]
    for (x, z) in pods:
        t.set(x, 1, z, "deadorbit:cryo_pod"); t.set(x, 2, z, "deadorbit:cryo_pod"); t.set(x, 3, z, P)
    # Pod 07 frame (open front)
    for dx in (-1, 1): t.set(10 + dx, 1, 9, "deadorbit:cryo_pod"); t.set(10 + dx, 2, 9, "deadorbit:cryo_pod")
    t.set(10, 1, 10, P); t.set(10, 2, 10, P); t.set(10, 3, 9, P); t.set(9, 3, 9, P); t.set(11, 3, 9, P)
    t.set(10, 0, 9, "minecraft:sea_lantern")
    t.terminal(12, 1, 7, "pod07_first", "west")
    t.terminal(2, 1, 9, "pod07_roster", "east")
    t.terminal(18, 1, 2, "pod07_maintenance", "west")
    t.chest(8, 1, 7, "pod07_start", "east")
    t.terminal(8, 1, 11, "pod07_kit", "east")
    for (x, y, z) in [(0, 6, 9), (20, 6, 9), (10, 6, 0), (10, 6, 18), (5, 8, 9), (15, 8, 9)]: t.set(x, y, z, L)
    # exit (north wall z=0) - collapsed doorway
    t.fill(9, 1, 0, 11, 3, 0, AIR)
    # sealed vault C-3 on east wall: door at x=20 leads to vault behind (built as extension inside bounds)
    t.fill(16, 1, 14, 19, 5, 17, AIR)
    t.box(15, 0, 13, 20, 5, 18, P, ceil=P)
    t.set(15, 1, 15, "deadorbit:sealed_blast_door"); t.set(15, 2, 15, "deadorbit:sealed_blast_door")
    t.set(15, 1, 16, "deadorbit:sealed_blast_door"); t.set(15, 2, 16, "deadorbit:sealed_blast_door")
    t.set(16, 1, 14, AIR); t.set(16, 2, 14, AIR)
    t.set(16, 1, 4, AIR)
    t.terminal(19, 1, 15, "vault_letter", "west")
    t.terminal(19, 1, 17, "vault_steward", "west")
    t.emitter(18, 1, 14, 7)
    t.set(17, 4, 16, L)
    # vines / nanite growth creeping in
    for _ in range(40):
        x, z = t.r.randrange(1, 15), t.r.randrange(1, 18)
        if t.b.get((x, 1, z)) == AIR: t.set(x, 0, z, N if t.r.random() < 0.4 else "minecraft:moss_block")
    t.save("pod07")

# ---------------- ARCOLOGY RUIN TOWERS ----------------
def ruin(name, frag, entries, seed):
    t = T(15, 26, 15, seed)
    t.fill(0, 0, 0, 14, 0, 14, FLOOR)
    floors = [0, 7, 14, 20]
    top = 20 + t.r.randrange(0, 5)
    for i, fy in enumerate(floors):
        if fy > top: break
        ceil_y = min(fy + 6, top)
        t.box(0, fy, 0, 14, ceil_y, 14, wallmix(t), ceil=None, decay=0.08 + 0.12 * i)
        for x in range(2, 13, 3):   # windows
            for y in range(fy + 2, min(fy + 5, ceil_y)):
                for z in (0, 14):
                    if t.r.random() < 0.7: t.set(x, y, z, G if t.r.random() < 0.6 else AIR)
        if fy: 
            for x in range(1, 14):
                for z in range(1, 14):
                    if t.r.random() < 0.15: t.set(x, fy, z, AIR)  # holes in floors
            t.set(1, fy, 1, AIR); t.set(1, fy, 2, AIR)
        t.set(7, fy + 5, 7, L)
    t.ladder(1, 1, 1, top - 1, "south")
    for y in range(1, top): t.set(1, y, 0, P)
    t.fill(6, 1, 0, 8, 3, 0, AIR)  # entrance
    t.chest(12, 1, 12, "ruin"); t.chest(2, 8, 12, "ruin", "east"); t.chest(12, 15, 2, "ruin_upper", "west")
    t.terminal(7, 1, 12, entries[0]); t.terminal(12, 8, 7, entries[1], "west"); t.terminal(7, 15, 12, entries[2])
    t.emitter(7, 15, 7, frag)
    for (x, y, z) in [(5, 1, 6), (9, 1, 9), (10, 8, 4)]: t.mob(x, y, z, "keeper")
    t.mob(4, 15, 10, "spitter")
    for (sx, sy, sz, sname) in SURVIVORS.get(name, []): t.mob(sx, sy, sz, "survivor", {"SurvivorName": sname})
    for _ in range(60):
        x, y, z = t.r.randrange(1, 14), t.r.randrange(1, top), t.r.randrange(1, 14)
        if t.b.get((x, y, z)) in (P, R, CONC): t.set(x, y, z, N)
    t.save(name)

# ---------------- LABS (buried, shaft to surface) ----------------
def lab(name, frag, entries, seed):
    t = T(25, 30, 25, seed)
    t.box(0, 0, 0, 24, 9, 24, P, ceil=P)
    t.box(0, 0, 0, 12, 9, 12, P, ceil=P); t.box(12, 0, 0, 24, 9, 12, P, ceil=P)
    t.box(0, 0, 12, 12, 9, 24, P, ceil=P); t.box(12, 0, 12, 24, 9, 24, P, ceil=P)
    for (x, z) in [(12, 6), (6, 12), (18, 12), (12, 18)]:   # doorways between wings
        t.fill(x, 1, z, x, 3, z, AIR)
        if x == 12: t.fill(x, 1, z - 1, x, 3, z + 1, AIR)
        else: t.fill(x - 1, 1, z, x + 1, 3, z, AIR)
    for (x, z) in [(6, 6), (18, 6), (6, 18), (18, 18)]: t.set(x, 8, z, L)
    t.set(7, 1, 2, "deadorbit:fabricator[facing=south]"); t.set(21, 1, 3, "deadorbit:purifier[facing=south]")
    for x in range(14, 23, 2): t.set(x, 1, 10, "minecraft:iron_bars")
    t.chest(10, 1, 2, "lab", "west"); t.chest(14, 1, 2, "lab", "east"); t.chest(2, 1, 22, "lab", "east")
    t.terminal(6, 1, 2, entries[0], "south"); t.terminal(18, 1, 22, entries[1]); t.terminal(22, 1, 14, entries[2], "west")
    # vault (south-east wing) behind iron door with button
    t.box(16, 0, 16, 23, 6, 23, R, ceil=R)
    t.set(16, 1, 19, "minecraft:iron_door[facing=east,half=lower,hinge=left,open=false,powered=false]")
    t.set(16, 2, 19, "minecraft:iron_door[facing=east,half=upper,hinge=left,open=false,powered=false]")
    t.set(15, 2, 18, "minecraft:stone_button[face=wall,facing=west,powered=false]")
    t.chest(22, 1, 22, "lab_vault", "west"); t.emitter(20, 1, 22, frag); t.terminal(22, 1, 17, entries[3], "west")
    for (sx, sy, sz, sname) in SURVIVORS.get(name, []): t.mob(sx, sy, sz, "survivor", {"SurvivorName": sname})
    t.mob(6, 1, 18, "keeper"); t.mob(18, 1, 6, "plated"); t.mob(8, 1, 8, "burnout"); t.mob(20, 1, 20, "ghost")
    # shaft to the surface (template top = ground level)
    t.fill(2, 9, 2, 4, 25, 4, P); t.fill(3, 1, 3, 3, 25, 3, AIR); t.set(3, 1, 3, AIR)
    t.set(3, 9, 3, AIR)
    for y in range(1, 26):
        t.set(3, y, 2, P)
        t.set(3, y, 3, "minecraft:ladder[facing=south,waterlogged=false]")
    t.set(3, 0, 4, FLOOR)
    t.set(3, 1, 4, AIR); t.set(4, 1, 3, AIR)
    t.box(0, 24, 0, 6, 29, 6, wallmix(t), floor=P, ceil=P)   # hatch hut on the surface
    t.set(3, 24, 3, "minecraft:ladder[facing=south,waterlogged=false]")
    t.fill(3, 25, 0, 3, 26, 0, AIR)
    t.set(5, 28, 5, L)
    t.save(name)

# ---------------- NEST ----------------
def nest():
    t = T(19, 9, 19, 55)
    for x in range(19):
        for z in range(19):
            d = ((x - 9) ** 2 + (z - 9) ** 2) ** 0.5
            if d < 9.5:
                depth = max(0, int(3 - d / 3))
                t.set(x, 0, z, N if t.r.random() < 0.7 else "minecraft:sculk")
                for y in range(1, 9): t.set(x, y, z, AIR)
                if d > 7.5:
                    for y in range(1, 1 + t.r.randrange(1, 5)): t.set(x, y, z, N)
    t.mob(9, 1, 9, "hive_node")
    for (x, z) in [(5, 5), (13, 6), (6, 13), (12, 12)]: t.mob(x, 1, z, "crawler")
    t.chest(3, 1, 9, "nest", "east"); t.chest(15, 1, 9, "nest", "west")
    t.terminal(9, 1, 3, "nest_hive", "south"); t.terminal(9, 1, 15, "nest_song")
    t.emitter(9, 1, 16, 5)
    t.save("nest")

# ---------------- ORBITAL RELAY ----------------
def relay():
    t = T(17, 44, 17, 66)
    t.fill(0, 0, 0, 16, 0, 16, FLOOR)
    for lvl, y0 in enumerate(range(0, 40, 8)):
        t.box(1, y0, 1, 15, y0 + 8, 15, wallmix(t), ceil=None, decay=0.05 * lvl)
        t.set(8, y0 + 7, 8, L)
        if y0: t.set(2, y0, 2, AIR)
    for y in range(1, 41): t.set(2, y, 2, "minecraft:ladder[facing=south,waterlogged=false]"); t.set(2, y, 1, P)
    t.fill(7, 1, 1, 9, 3, 1, AIR)
    # top platform + uplink gate
    t.fill(0, 40, 0, 16, 40, 16, P)
    t.fill(1, 41, 1, 15, 43, 15, AIR)
    for (x, z) in [(0, 0), (16, 0), (0, 16), (16, 16)]: t.fill(x, 41, z, x, 43, z, "minecraft:iron_bars")
    t.fill(7, 41, 7, 9, 41, 9, "deadorbit:uplink_gate")
    t.set(2, 40, 2, AIR)
    t.chest(13, 41, 3, "relay", "west"); t.terminal(3, 41, 13, "relay_last", "east")
    t.terminal(8, 1, 13, "relay_uplink"); t.terminal(13, 17, 8, "relay_aegis", "west")
    t.emitter(8, 33, 8, 6)
    t.mob(8, 1, 6, "juggernaut"); t.mob(5, 9, 10, "leaper"); t.mob(10, 17, 5, "drone_host"); t.mob(8, 25, 8, "hive_node"); t.mob(5, 33, 5, "shrieker")
    t.chest(13, 9, 13, "ruin_upper", "west"); t.chest(3, 25, 13, "lab", "east")
    t.mob(12, 41, 12, "survivor", {"SurvivorName": "ndiaye"})
    t.save("relay")

# ---------------- worldgen ----------------
SURFACE_BIOMES = ["minecraft:plains", "minecraft:sunflower_plains", "minecraft:desert", "minecraft:savanna", "minecraft:forest", "minecraft:birch_forest",
                  "minecraft:taiga", "minecraft:snowy_plains", "minecraft:badlands", "minecraft:dark_forest", "minecraft:meadow", "minecraft:swamp",
                  "minecraft:jungle", "minecraft:sparse_jungle", "minecraft:windswept_hills", "minecraft:old_growth_pine_taiga", "minecraft:cherry_grove",
                  "minecraft:flower_forest", "minecraft:snowy_taiga", "minecraft:wooded_badlands", "minecraft:savanna_plateau"]
def worldgen():
    w(f"{D}/deadorbit/tags/worldgen/biome/has_arcology.json", {"replace": False, "values": SURFACE_BIOMES})
    def structure(name, pools, step, adapt, height, salt, spacing, sep, proj="WORLD_SURFACE_WG"):
        w(f"{D}/deadorbit/worldgen/template_pool/{name}/start.json", {"fallback": "minecraft:empty", "elements": [
            {"weight": 1, "element": {"element_type": "minecraft:single_pool_element", "location": f"deadorbit:{p}", "projection": "rigid", "processors": "minecraft:empty"}} for p in pools]})
        w(f"{D}/deadorbit/worldgen/structure/{name}.json", {"type": "minecraft:jigsaw", "biomes": "#deadorbit:has_arcology", "step": step,
            "spawn_overrides": {}, "terrain_adaptation": adapt, "start_pool": f"deadorbit:{name}/start", "size": 1,
            "start_height": {"absolute": height}, "project_start_to_heightmap": proj, "max_distance_from_center": 80, "use_expansion_hack": False})
        w(f"{D}/deadorbit/worldgen/structure_set/{name}.json", {"structures": [{"structure": f"deadorbit:{name}", "weight": 1}],
            "placement": {"type": "minecraft:random_spread", "spacing": spacing, "separation": sep, "salt": salt}})
    structure("arcology_ruin", ["ruin_a", "ruin_b"], "surface_structures", "beard_thin", 0, 24910001, 22, 8)
    structure("research_lab", ["lab_a", "lab_b"], "underground_structures", "none", -24, 24910002, 34, 12)
    structure("lattice_nest", ["nest"], "surface_structures", "beard_thin", -1, 24910003, 28, 10)
    structure("orbital_relay", ["relay"], "surface_structures", "beard_thin", 0, 24910004, 64, 24)

# ---------------- chest loot ----------------
def entry(item, w_=1, lo=1, hi=1, comps=None):
    e = {"type": "minecraft:item", "name": item, "weight": w_, "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]}
    if comps: e["functions"].append({"function": "minecraft:set_components", "components": comps})
    return e
SHARDS = [k for k in LORE if k.startswith("shard_")]
def shard_pool(chance):
    es = [entry("deadorbit:audio_log" if LORE[k][0] == "AUDIO LOG" else "deadorbit:data_shard", 1, 1, 1, {"deadorbit:lore_entry": k}) for k in SHARDS]
    return {"rolls": 1, "entries": es, "conditions": [{"condition": "minecraft:random_chance", "chance": chance}]}
def pool(rolls, *es): return {"rolls": {"type": "minecraft:uniform", "min": rolls[0], "max": rolls[1]}, "entries": list(es)}
def loot():
    C = {
     "pod07_start": [pool((1, 1), entry("deadorbit:med_gel")), pool((1, 1), entry("deadorbit:filtered_water", 1, 2, 2)),
                     pool((1, 1), entry("minecraft:bread", 1, 3, 3)), pool((1, 1), entry("minecraft:stone_axe")), pool((1, 1), entry("minecraft:torch", 1, 6, 6))],
     "ruin": [pool((2, 5), entry("deadorbit:scrap_metal", 10, 1, 4), entry("deadorbit:nanite_dust", 6, 1, 3), entry("minecraft:rotten_flesh", 6, 1, 3),
                     entry("minecraft:bread", 4, 1, 2), entry("minecraft:iron_nugget", 6, 2, 6), entry("minecraft:copper_ingot", 4, 1, 3),
                     entry("deadorbit:rail_slug", 2, 1, 3), entry("deadorbit:med_gel", 2), entry("deadorbit:filtered_water", 3), entry("minecraft:leather", 4, 1, 3)),
              shard_pool(0.35)],
     "ruin_upper": [pool((2, 4), entry("deadorbit:scrap_metal", 8, 2, 5), entry("deadorbit:refined_alloy", 3, 1, 2), entry("deadorbit:circuit_board", 2),
                     entry("deadorbit:med_gel", 3), entry("deadorbit:scrambler_grenade", 1), entry("deadorbit:rail_slug", 3, 2, 5), entry("minecraft:iron_ingot", 4, 1, 3)),
                    shard_pool(0.5)],
     "lab": [pool((3, 5), entry("deadorbit:refined_alloy", 8, 1, 3), entry("deadorbit:circuit_board", 6, 1, 2), entry("deadorbit:purified_nanites", 6, 1, 2),
                     entry("deadorbit:med_gel", 5, 1, 2), entry("deadorbit:suppressant_shot", 3), entry("deadorbit:power_cell", 2), entry("minecraft:redstone", 5, 2, 6),
                     entry("minecraft:glass_bottle", 4, 1, 3), entry("deadorbit:plasma_cell", 2)), shard_pool(0.6)],
     "lab_vault": [pool((1, 1), {"type": "minecraft:item", "name": "deadorbit:prototype_schematic"}) | {"conditions": [{"condition": "minecraft:random_chance", "chance": 0.4}]},
                   pool((2, 4), entry("deadorbit:power_cell", 6, 1, 2), entry("deadorbit:trauma_kit", 4), entry("deadorbit:plasma_cell", 4, 1, 3),
                        entry("deadorbit:lattice_antigen", 1), entry("deadorbit:ion_thruster", 1))],
     "nest": [pool((2, 4), entry("deadorbit:hive_tissue", 8, 1, 3), entry("deadorbit:nanite_dust", 10, 2, 6), entry("deadorbit:camo_fiber", 4, 1, 2),
                    entry("deadorbit:lattice_thread", 2), entry("deadorbit:acid_glob", 5, 1, 3)), shard_pool(0.3)],
     "relay": [pool((1, 1), entry("deadorbit:orbital_schematic")), pool((1, 1), entry("deadorbit:prototype_schematic")),
               pool((3, 5), entry("deadorbit:juggernaut_core", 3), entry("deadorbit:power_cell", 6, 2, 4), entry("deadorbit:ion_thruster", 4, 1, 2),
                    entry("deadorbit:orbital_plating", 4, 2, 4), entry("deadorbit:trauma_kit", 3), entry("deadorbit:lattice_antigen", 2))],
    }
    for k, pools in C.items(): w(f"{D}/deadorbit/loot_table/chests/{k}.json", {"type": "minecraft:chest", "pools": pools})

# ---------------- block assets ----------------
TEAL = (0x2F, 0xF3, 0xE0); RED = (0xE0, 0x31, 0x3B)
def tex(name, base, seed, accent=None, pattern=None, alpha=255):
    r = random.Random(seed); img = Image.new("RGBA", (16, 16)); p = img.load()
    for y in range(16):
        for x in range(16):
            c = base[r.randrange(len(base))]
            if pattern == "plate" and (x in (0, 15) or y in (0, 15) or (x == 7 and y < 8)): c = tuple(max(0, k - 30) for k in c)
            if pattern == "plate" and (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13)): c = (150, 156, 164)
            a = alpha
            if pattern == "glass":
                edge = x in (0, 15) or y in (0, 15); crack = abs(x - y) < 1 or (abs(x + y - 18) < 1 and x > 6)
                a = 255 if edge or crack else 70; c = (190, 230, 235) if crack else (120, 170, 180) if not edge else (90, 96, 104)
            if pattern == "light": c = RED if 3 <= x <= 12 and 3 <= y <= 12 else (60, 64, 70)
            if pattern == "crust" and r.random() < 0.12: c = TEAL
            if pattern == "screen":
                c = (12, 18, 20) if 2 <= x <= 13 and 2 <= y <= 11 else c
                if 3 <= x <= 12 and y in (4, 6, 8) and r.random() < 0.7: c = TEAL
            if pattern == "emitter" and ((x - 7.5) ** 2 + (y - 7.5) ** 2) < 12: c = TEAL if (x + y) % 3 else (180, 255, 250)
            if pattern == "door" and (y in (5, 10) or x in (7, 8)): c = (200, 170, 40) if (x + y) % 2 else (30, 30, 30)
            if pattern == "gate": c = (20, 24, 30) if 2 <= x <= 13 and 2 <= y <= 13 else (230, 235, 240); c = TEAL if (x - 7.5) ** 2 + (y - 7.5) ** 2 < 9 and r.random() < .6 else c
            if pattern == "pod":
                edge = x in (0, 1, 14, 15); c = (150, 156, 164) if edge else (60, 150, 160); a = 255 if edge else 120
            p[x, y] = c + (a,)
    os.makedirs(f"{A}/textures/block", exist_ok=True); img.save(f"{A}/textures/block/{name}.png")
METAL = [(92, 98, 106), (82, 88, 96), (104, 110, 118)]; RUST = [(122, 66, 38), (104, 54, 30), (140, 80, 46), (92, 98, 106)]
def blocks(lang):
    tex("arcology_plating", METAL, 1, pattern="plate"); tex("rusted_plating", RUST, 2, pattern="plate")
    tex("cracked_glass", METAL, 3, pattern="glass"); tex("emergency_light", METAL, 4, pattern="light")
    tex("nanite_crust", [(30, 50, 52), (24, 40, 42), (40, 64, 66)], 5, pattern="crust"); tex("terminal_screen", METAL, 6, pattern="screen")
    tex("signal_emitter", [(40, 44, 50), (34, 38, 44)], 7, pattern="emitter"); tex("sealed_blast_door", [(70, 74, 80), (62, 66, 72)], 8, pattern="door")
    tex("uplink_gate", METAL, 9, pattern="gate"); tex("cryo_pod", METAL, 10, pattern="pod")
    simple = {"arcology_plating": None, "rusted_plating": None, "emergency_light": None, "nanite_crust": None,
              "signal_emitter": None, "sealed_blast_door": None, "uplink_gate": None,
              "cracked_glass": "minecraft:cutout", "cryo_pod": "minecraft:translucent"}
    for b, rt in simple.items():
        m = {"parent": "minecraft:block/cube_all", "textures": {"all": f"deadorbit:block/{b}"}}
        if rt: m["render_type"] = rt
        w(f"{A}/models/block/{b}.json", m)
        w(f"{A}/models/item/{b}.json", {"parent": f"deadorbit:block/{b}"})
        if b == "signal_emitter": w(f"{A}/blockstates/{b}.json", {"variants": {f"fragment={i}": {"model": f"deadorbit:block/{b}"} for i in range(1, 8)}})
        else: w(f"{A}/blockstates/{b}.json", {"variants": {"": {"model": f"deadorbit:block/{b}"}}})
    w(f"{A}/models/block/terminal.json", {"parent": "minecraft:block/block", "textures": {"particle": "deadorbit:block/arcology_plating", "body": "deadorbit:block/arcology_plating", "screen": "deadorbit:block/terminal_screen"},
        "elements": [
            {"from": [2, 0, 3], "to": [14, 3, 13], "faces": {d: {"texture": "#body"} for d in ("north", "south", "east", "west", "up", "down")}},
            {"from": [3, 3, 7], "to": [13, 14, 10], "faces": {"north": {"texture": "#screen"}, **{d: {"texture": "#body"} for d in ("south", "east", "west", "up", "down")}}}]})
    w(f"{A}/models/item/terminal.json", {"parent": "deadorbit:block/terminal"})
    w(f"{A}/blockstates/terminal.json", {"variants": {f"facing={f}": {"model": "deadorbit:block/terminal", **({"y": r} if r else {})}
                                                       for f, r in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    for b in ("arcology_plating", "rusted_plating", "cracked_glass", "emergency_light", "nanite_crust", "cryo_pod"):
        w(f"{D}/deadorbit/loot_table/blocks/{b}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"deadorbit:{b}"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    pick = json.load(open(f"{D}/minecraft/tags/block/mineable/pickaxe.json"))
    pick["values"] = sorted(set(pick["values"] + ["deadorbit:arcology_plating", "deadorbit:rusted_plating", "deadorbit:emergency_light", "deadorbit:cryo_pod"]))
    w(f"{D}/minecraft/tags/block/mineable/pickaxe.json", pick)
    w(f"{D}/minecraft/tags/block/mineable/hoe.json", {"replace": False, "values": ["deadorbit:nanite_crust"]})
    names = {"terminal": "Arcology Terminal", "signal_emitter": "Signal Emitter", "sealed_blast_door": "Sealed Blast Door", "uplink_gate": "Uplink Gate",
             "arcology_plating": "Arcology Plating", "rusted_plating": "Rusted Plating", "cracked_glass": "Cracked Glass", "emergency_light": "Emergency Light",
             "nanite_crust": "Nanite Crust", "cryo_pod": "Cryo Pod Glass"}
    for k, v in names.items(): lang[f"block.deadorbit.{k}"] = v
    # icons for shard / audio log
    os.makedirs(f"{A}/textures/item", exist_ok=True)
    for name, col in (("data_shard", TEAL), ("audio_log", (230, 180, 60))):
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); p = img.load()
        for y in range(3, 13):
            for x in range(4, 12):
                if abs(x - 7.5) + abs(y - 7.5) < 6.5: p[x, y] = (40, 44, 50, 255) if (x + y) % 4 else col + (255,)
        img.save(f"{A}/textures/item/{name}.png")
        w(f"{A}/models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"deadorbit:item/{name}"}})
    lang["item.deadorbit.data_shard"] = "Data Shard"; lang["item.deadorbit.audio_log"] = "Audio Log"

def lore_lang(lang):
    for k, (typ, title, body) in LORE.items():
        lang[f"lore.deadorbit.{k}.type"] = typ
        lang[f"lore.deadorbit.{k}.title"] = title
        lang[f"lore.deadorbit.{k}.body"] = body

if __name__ == "__main__":
    print("structures:")
    pod07()
    ruin("ruin_a", 1, ["ruin_release", "ruin_evac", "ruin_hum"], 101)
    ruin("ruin_b", 2, ["ruin_family", "ruin_daylight", "ruin_noise"], 202)
    lab("lab_a", 3, ["lab_directive", "lab_bodies", "lab_keepers", "lab_override"], 303)
    lab("lab_b", 4, ["lab_evolution", "lab_steward", "lab_signal", "lab_prototype"], 404)
    nest(); relay(); worldgen(); loot()
    lang = json.load(open(f"{A}/lang/en_us.json")); blocks(lang); lore_lang(lang)
    json.dump(lang, open(f"{A}/lang/en_us.json", "w"), indent=2)
    print("ok")
