"""DEAD ORBIT art pipeline v2 - texture painter.

AAA-style layered texturing adapted to GeckoLib box-UV models:
  * every texel knows its 3D position on the model, so noise, wear and veins run seamlessly across faces
  * baked ambient occlusion from neighbouring cubes + a top-down light gradient (hand-painted look)
  * colour ramps with hue-shifted shadows (cool) and highlights (warm)
  * material layers: panel seams, rivets, edge wear on convex edges, rust streaks running down,
    flesh mottling/bruises/veins, cloth weave/stains/tears, crystalline nanite facets
  * emissive layer written to a matching _glowmask for GeckoLib's AutoGlowingGeoLayer
Textures are painted at DENSITY texels per model pixel (4x = 256px for a 64-UV model).
"""
import math
import numpy as np

DENSITY = 4

GLOWS = {
    "teal": (0.18, 0.95, 0.88), "red": (0.95, 0.19, 0.23), "heat": (1.0, 0.55, 0.15),
    "acid": (0.70, 1.0, 0.22), "violet": (0.72, 0.45, 1.0), "white": (0.92, 0.97, 1.0),
    "orange": (1.0, 0.50, 0.10),
}

# ---------------------------------------------------------------- noise
def _hash(ix, iy, iz, seed):
    h = (ix * 374761393 + iy * 668265263 + iz * 2147483647 + seed * 1274126177) & 0xFFFFFFFF
    h = ((h ^ (h >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((h ^ (h >> 16)) & 0xFFFF) / 65535.0

def vnoise(P, seed=0):
    P = np.asarray(P, np.float64)
    i = np.floor(P).astype(np.int64); f = P - i; u = f * f * (3 - 2 * f)
    out = 0
    for dx in (0, 1):
        for dy in (0, 1):
            for dz in (0, 1):
                w = (u[:, 0] if dx else 1 - u[:, 0]) * (u[:, 1] if dy else 1 - u[:, 1]) * (u[:, 2] if dz else 1 - u[:, 2])
                out = out + w * _hash(i[:, 0] + dx, i[:, 1] + dy, i[:, 2] + dz, seed)
    return out

def fbm(P, freq, octaves=4, seed=0):
    tot, amp, norm = 0, 1.0, 0
    for o in range(octaves):
        tot = tot + amp * vnoise(P * freq * (2 ** o), seed + o * 17); norm += amp; amp *= 0.5
    return tot / norm

def ridged(P, freq, seed=0):
    """thin bright lines where noise crosses 0.5 -> veins / cracks"""
    n = fbm(P, freq, 3, seed)
    return 1 - np.clip(np.abs(n - 0.5) * 16, 0, 1)

def voronoi(P, freq, seed=0):
    Q = P * freq; i = np.floor(Q).astype(np.int64)
    best = np.full(len(Q), 9.0); second = np.full(len(Q), 9.0); cid = np.zeros(len(Q))
    for dx in (-1, 0, 1):
        for dy in (-1, 0, 1):
            for dz in (-1, 0, 1):
                c = i + np.array([dx, dy, dz])
                jit = np.stack([_hash(c[:, 0], c[:, 1], c[:, 2], seed + k) for k in range(3)], 1)
                d = np.linalg.norm(Q - (c + jit), axis=1)
                idv = _hash(c[:, 0], c[:, 1], c[:, 2], seed + 9)
                closer = d < best
                second = np.where(closer, best, np.minimum(second, d))
                cid = np.where(closer, idv, cid); best = np.where(closer, d, best)
    return best, second, cid

# ---------------------------------------------------------------- colour
def ramp(stops, t):
    stops = np.array(stops, np.float64) / 255.0; t = np.clip(t, 0, 1) * (len(stops) - 1)
    i = np.clip(np.floor(t).astype(int), 0, len(stops) - 2); f = (t - i)[:, None]
    return stops[i] * (1 - f) + stops[i + 1] * f

# dark (cool, hue-shifted) -> light (warm)
RAMPS = {
    "skin":    [(20, 26, 34), (40, 52, 58), (66, 82, 82), (98, 112, 104), (138, 146, 128), (176, 178, 152)],
    "skin_ev": [(18, 18, 30), (38, 40, 56), (62, 70, 80), (92, 100, 100), (128, 132, 122), (168, 164, 144)],
    "bruise":  [(30, 20, 40), (60, 40, 66), (90, 62, 84)],
    "suit":    [(24, 30, 42), (44, 54, 70), (66, 78, 96), (92, 104, 118), (128, 136, 144)],
    "suit_dark":[(14, 14, 22), (28, 30, 40), (46, 48, 60), (68, 70, 82), (98, 100, 110)],
    "cloth":   [(26, 18, 18), (50, 36, 30), (76, 56, 44), (102, 80, 60), (130, 106, 80)],
    "hazmat":  [(60, 44, 10), (126, 98, 20), (188, 156, 36), (222, 196, 72), (244, 228, 140)],
    "coat":    [(70, 76, 86), (128, 134, 140), (176, 180, 182), (212, 214, 210), (236, 236, 230)],
    "hair":    [(8, 8, 12), (18, 18, 26), (32, 30, 42), (50, 46, 60), (74, 70, 84)],
    "rubber":  [(12, 13, 16), (26, 28, 32), (42, 44, 50), (62, 64, 70), (88, 90, 96)],
    "metal":   [(22, 26, 32), (44, 50, 58), (70, 77, 86), (100, 107, 116), (140, 146, 152), (190, 194, 196)],
    "scrap":   [(30, 22, 20), (60, 46, 40), (88, 74, 66), (112, 104, 98), (146, 142, 136)],
    "rust":    [(40, 16, 8), (84, 36, 16), (128, 62, 28), (168, 96, 46), (200, 134, 78)],
    "chrome":  [(40, 44, 52), (86, 92, 102), (140, 146, 156), (190, 196, 204), (236, 240, 244)],
    "ceramic": [(70, 78, 92), (130, 140, 154), (184, 192, 202), (220, 226, 232), (246, 248, 250)],
    "proto":   [(40, 44, 50), (74, 80, 88), (110, 116, 124), (146, 152, 158), (184, 188, 192)],
    "power":   [(20, 24, 22), (38, 46, 42), (60, 70, 62), (86, 96, 84), (118, 126, 108)],
    "bone":    [(60, 52, 44), (110, 100, 84), (162, 152, 128), (204, 196, 170), (232, 228, 206)],
    "nanite":  [(4, 10, 14), (10, 22, 28), (18, 38, 44), (30, 62, 66), (50, 92, 92)],
    "crystal": [(8, 30, 36), (20, 70, 76), (40, 130, 130), (90, 200, 190), (190, 250, 240)],
    "flesh_mass":[(14, 10, 20), (36, 24, 40), (64, 44, 62), (96, 70, 84), (130, 104, 110)],
    "sac":     [(30, 40, 10), (70, 90, 20), (120, 150, 40), (170, 200, 80), (210, 236, 140)],
    "camo":    [(10, 12, 18), (22, 28, 36), (36, 44, 54), (54, 64, 76), (80, 92, 104)],
    "lens":    [(4, 20, 24), (10, 50, 56), (30, 110, 110), (110, 210, 200), (220, 255, 250)],
}
HAZARD_Y = np.array((230, 176, 20)) / 255.0
HAZARD_K = np.array((18, 18, 20)) / 255.0

# 3x5 stencil font
FONT = {"0": "111101101101111", "1": "010110010010111", "2": "111001111100111", "3": "111001111001111", "4": "101101111001001",
        "5": "111100111001111", "6": "111100111101111", "7": "111001010010010", "8": "111101111101111", "9": "111101111001111",
        "A": "010101111101101", "B": "110101110101110", "D": "110101101101110", "E": "111100110100111", "F": "111100110100100",
        "N": "101111111111101", "O": "111101101101111", "R": "110101110101101", "S": "111100111001111", "T": "111010010010010",
        "V": "101101101101010", "-": "000000111000000", "G": "111100101101111", "U": "101101101101111", "L": "100100100100111"}

# ---------------------------------------------------------------- geometry helpers
def rotm(rx, ry, rz):
    a, b, c = [math.radians(v) for v in (-rx, -ry, rz)]
    Rx = np.array([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]])
    Ry = np.array([[math.cos(b), 0, math.sin(b)], [0, 1, 0], [-math.sin(b), 0, math.cos(b)]])
    Rz = np.array([[math.cos(c), -math.sin(c), 0], [math.sin(c), math.cos(c), 0], [0, 0, 1]])
    return Rz @ Ry @ Rx

def face_defs(c):
    """box-UV face layout (Bedrock/GeckoLib). returns name, (u,v,w,h) in uv units, origin corner, s-axis, t-axis (3D)"""
    (x0, y0, z0), (w, h, d) = c["origin"], c["size"]; x1, y1, z1 = x0 + w, y0 + h, z0 + d; u, v = c["uv"]
    P = lambda *a: np.array(a, float)
    return [
        ("north", (u + d, v + d, w, h), P(x0, y1, z0), P(x1, y1, z0), P(x0, y0, z0)),
        ("south", (u + 2 * d + w, v + d, w, h), P(x1, y1, z1), P(x0, y1, z1), P(x1, y0, z1)),
        ("west",  (u, v + d, d, h), P(x0, y1, z1), P(x0, y1, z0), P(x0, y0, z1)),
        ("east",  (u + d + w, v + d, d, h), P(x1, y1, z0), P(x1, y1, z1), P(x1, y0, z0)),
        ("up",    (u + d, v, w, d), P(x0, y1, z1), P(x1, y1, z1), P(x0, y1, z0)),
        ("down",  (u + d + w, v, w, d), P(x0, y0, z0), P(x1, y0, z0), P(x0, y0, z1)),
    ]

def bone_mats(bones):
    """rest-pose transforms: returns name -> (R, t) mapping local->model"""
    by = {b["name"]: b for b in bones}; out = {}
    def get(n):
        if n in out: return out[n]
        b = by[n]; p = np.array(b.get("pivot", [0, 0, 0]), float); R = rotm(*b.get("rotation", [0, 0, 0]))
        t = p - R @ p
        if b.get("parent") in by:
            PR, Pt = get(b["parent"]); R, t = PR @ R, PR @ t + Pt
        out[n] = (R, t); return out[n]
    for n in by: get(n)
    return out

def cube_mat(c, bone_R, bone_t):
    R = np.eye(3); t = np.zeros(3)
    if c.get("rotation"):
        p = np.array(c["pivot"], float); R = rotm(*c["rotation"]); t = p - R @ p
    return bone_R @ R, bone_R @ t + bone_t

def box_dist(Pw, c, R, t):
    """distance from model-space points to a (rotated, inflated) cube"""
    local = (Pw - t) @ R  # inverse rotation
    inf = c.get("inflate", 0) or 0
    lo = np.array(c["origin"], float) - inf; hi = lo + np.array(c["size"], float) + 2 * inf
    q = np.maximum(np.maximum(lo - local, local - hi), 0)
    return np.linalg.norm(q, axis=1)

# ---------------------------------------------------------------- materials
class Ctx:
    pass

def _metal_layers(x, base_ramp, rust_amt=0.5, wear=1.0, panel=7, rivets=True):
    P, s = x.P, x.seed
    v = 0.52 + 0.16 * (fbm(P, 0.12, 3, s) - 0.5) + 0.08 * (fbm(P, 0.9, 2, s + 3) - 0.5)
    v = v + x.light
    # panel seams on a per-face grid (in texel space so they stay crisp)
    seam = np.zeros(len(P)); rv = np.zeros(len(P))
    if panel and x.fw > panel * DENSITY and x.fh > 3 * DENSITY:
        gx = (x.sx % (panel * DENSITY)); gy = (x.sy % (panel * DENSITY))
        seam = ((gx == 0) | (gy == 0)).astype(float)
        hl = ((gx == 1) | (gy == 1)).astype(float)
        v = v - seam * 0.28 + hl * 0.08
        if rivets:
            rx = np.minimum(gx, panel * DENSITY - gx); ry = np.minimum(gy, panel * DENSITY - gy)
            rv = ((np.abs(rx - 3) <= 1) & (np.abs(ry - 3) <= 1)).astype(float)
    # bevel: bright rim on the top/left border, dark cavity bottom/right
    v = v + 0.10 * (x.e_top < 1.5 * DENSITY / 4 * 2) - 0.12 * (x.e_bot < DENSITY / 2)
    col = ramp(base_ramp, v)
    # rivets
    if rivets:
        rc = ramp(RAMPS["chrome"], np.full(len(P), 0.75)); col = np.where(rv[:, None] > 0, rc, col)
    # edge wear: bare metal chips where an edge would get knocked
    chip = (x.edge < (0.6 + 3.0 * np.clip(fbm(P, 0.7, 2, s + 5) - 0.4, 0, 1)) * wear) & (fbm(P, 1.3, 3, s + 6) > 0.56)
    chip |= (fbm(P, 1.7, 3, s + 14) > 0.80 - 0.04 * wear) & (x.edge < 6)
    col = np.where(chip[:, None], ramp(RAMPS["chrome"], 0.5 + 0.2 * fbm(P, 2, 1, s + 7)), col)
    # rust patches + streaks running down from seams/edges
    if rust_amt > 0:
        Ps = P * np.array([1, 0.18, 1])
        streak = fbm(Ps, 0.9, 3, s + 11) * (0.6 + 0.4 * (x.ynorm < 0.6))
        patch = fbm(P, 0.25, 3, s + 12)
        rmask = np.clip((patch - (0.68 - 0.18 * rust_amt)) * 6, 0, 1) + np.clip((streak - (0.74 - 0.12 * rust_amt)) * 5, 0, 1) * 0.7
        rmask = np.clip(rmask, 0, 1)[:, None]
        rc = ramp(RAMPS["rust"], 0.35 + 0.4 * fbm(P, 1.4, 2, s + 13) + x.light)
        col = col * (1 - rmask) + rc * rmask
    # scratches: short bright diagonal lines
    sc = ridged(P * np.array([1, 3, 1]), 0.5, s + 21) * (fbm(P, 0.3, 2, s + 22) > 0.6)
    col = col + sc[:, None] * 0.10
    return col

def m_metal(x):  return _metal_layers(x, RAMPS["metal"], 0.35)
def m_scrap(x):  return _metal_layers(x, RAMPS["scrap"], 1.0, 1.6, panel=5)
def m_power(x):  return _metal_layers(x, RAMPS["power"], 0.25, 1.2, panel=6)
def m_proto(x):  return _metal_layers(x, RAMPS["proto"], 0.0, 0.8, panel=6)
def m_chrome(x):
    col = _metal_layers(x, RAMPS["chrome"], 0.0, 0.5, panel=8, rivets=False)
    band = np.exp(-((x.ynorm_face - 0.3) ** 2) / 0.01) * (x.face in ("north", "south", "east", "west"))
    return col + band[:, None] * 0.18           # fake environment reflection band
def m_ceramic(x):
    col = _metal_layers(x, RAMPS["ceramic"], 0.0, 0.35, panel=6, rivets=False)
    dirt = np.clip((fbm(x.P, 0.3, 3, x.seed + 4) - 0.6) * 3, 0, 1) * (1 - x.ynorm) * 0.5
    return col * (1 - dirt[:, None] * 0.35)
def m_riot(x):   return _metal_layers(x, RAMPS["rubber"], 0.0, 0.6, panel=0, rivets=False) * 1.0

def m_skin(x):
    P, s = x.P, x.seed
    rp = RAMPS["skin_ev" if x.evolved else "skin"]
    v = 0.48 + 0.18 * (fbm(P, 0.18, 3, s) - 0.5) + 0.14 * (fbm(P, 1.2, 2, s + 1) - 0.5) + x.light
    col = ramp(rp, v)
    br = np.clip((fbm(P, 0.22, 3, s + 2) - 0.6) * 4, 0, 1)[:, None] * 0.7
    col = col * (1 - br) + ramp(RAMPS["bruise"], 0.5 + 0.3 * (fbm(P, 1, 2, s + 3) - 0.5)) * br
    vein = ridged(P, 0.35, s + 4) * 0.55
    col = col * (1 - vein[:, None] * 0.45)
    if x.evolved:  # split, cracked skin
        crack = ridged(P, 0.6, s + 5) > 0.75
        col = np.where(crack[:, None], col * 0.35, col)
    return col

def m_bone(x):
    v = 0.55 + 0.2 * (fbm(x.P, 0.6, 3, x.seed) - 0.5) + x.light - 0.25 * (x.e_bot < DENSITY)
    return ramp(RAMPS["bone"], v)

def _cloth(x, rp, stain=0.5, tear=0.4):
    P, s = x.P, x.seed
    weave = 0.04 * (((x.sx + x.sy) % 2) - 0.5)
    v = 0.5 + 0.2 * (fbm(P, 0.2, 3, s) - 0.5) + weave + x.light
    wr = fbm(P * np.array([2.5, 0.4, 2.5]), 0.4, 2, s + 1)           # wrinkles/folds
    v = v + 0.16 * (wr - 0.5)
    col = ramp(RAMPS[rp], v)
    st = np.clip((fbm(P, 0.3, 3, s + 2) - (0.75 - 0.2 * stain)) * 4, 0, 1)[:, None]
    col = col * (1 - st * 0.55) + np.array([0.12, 0.07, 0.05]) * st * 0.5   # grime / old blood
    if tear > 0:   # torn holes showing skin, with dark frayed rim
        hole = fbm(P, 0.28, 3, s + 3) + 0.22 * (x.ynorm_face)
        t = 0.95 - 0.25 * tear
        skin = m_skin(x)
        col = np.where((hole > t)[:, None], skin, np.where((hole > t - 0.025)[:, None], col * 0.45, col))
    return col

def m_cloth(x):  return _cloth(x, "cloth", 0.6, 0.5)
def m_suit(x):   return _cloth(x, "suit", 0.5, 0.35)
def m_suit_dark(x): return _cloth(x, "suit_dark", 0.3, 0.2)
def m_hazmat(x):
    col = _cloth(x, "hazmat", 0.8, 0.0)
    dirt = np.clip((1 - x.ynorm) * 1.4 - 0.5, 0, 1)[:, None] * (fbm(x.P, 0.5, 3, x.seed + 9)[:, None] > 0.4)
    return col * (1 - dirt * 0.5)
def m_coat(x):   return _cloth(x, "coat", 0.9, 0.45)
def m_hair(x):
    v = 0.45 + 0.3 * (fbm(x.P * np.array([3, 0.3, 3]), 0.6, 3, x.seed) - 0.5) + x.light
    return ramp(RAMPS["hair"], v)
def m_rubber(x):
    v = 0.45 + 0.15 * (fbm(x.P, 0.5, 3, x.seed) - 0.5) + x.light + 0.08 * (x.e_top < DENSITY / 2)
    return ramp(RAMPS["rubber"], v)
def m_camo(x):
    P = x.P
    d1, d2, cid = voronoi(P, 0.45, x.seed)
    hexline = ((d2 - d1) < 0.035) & (fbm(P, 0.2, 2, x.seed + 2) > 0.5)
    v = 0.45 + 0.25 * (cid - 0.5) * 0.5 + x.light
    col = ramp(RAMPS["camo"], v)
    irid = np.stack([0.5 + 0.5 * np.sin(cid * 9 + k) for k in (0, 2, 4)], 1)   # oil-slick shimmer
    col = col * 0.85 + irid * 0.04
    x.emit_mask = np.maximum(x.emit_mask, hexline * 0.25)
    return np.where(hexline[:, None], col * 1.4, col)
def m_nanite(x):
    d1, d2, cid = voronoi(x.P, 0.32, x.seed)
    facet = 0.35 + 0.45 * cid + x.light + 0.15 * (x.face == "up") - 0.25 * np.clip(d1 - 0.5, 0, 1)
    col = ramp(RAMPS["nanite"], facet)
    edge = ((d2 - d1) < 0.045) & (fbm(x.P, 0.25, 2, x.seed + 3) > 0.42)
    x.emit_mask = np.maximum(x.emit_mask, edge * 0.8 * x.glowamt)
    return np.where(edge[:, None], ramp(RAMPS["crystal"], np.full(len(col), 0.6)), col)
def m_crystal(x):
    d1, d2, cid = voronoi(x.P, 0.8, x.seed)
    v = 0.08 + 0.38 * cid + 0.22 * (1 - x.ynorm_face) ** 2 + x.light
    edge = (d2 - d1) < 0.06
    v = v + 0.35 * edge + 0.25 * (x.edge < 2)
    col = ramp(RAMPS["crystal"], v)
    x.emit_mask = np.maximum(x.emit_mask, np.clip(v - 0.62, 0, 1) * 2.0 * x.glowamt)
    return col
def m_flesh_mass(x):
    P, s = x.P, x.seed
    v = 0.45 + 0.25 * (fbm(P, 0.15, 4, s) - 0.5) + x.light
    col = ramp(RAMPS["flesh_mass"], v)
    pore = fbm(P, 1.4, 2, s + 1) > 0.68
    return np.where(pore[:, None], col * 0.45, col)
def m_sac(x):
    v = 0.4 + 0.3 * (fbm(x.P, 0.3, 3, x.seed) - 0.5) + x.light
    col = ramp(RAMPS["sac"], v)
    x.emit_mask = np.maximum(x.emit_mask, np.clip(fbm(x.P, 0.5, 3, x.seed + 2) - 0.45, 0, 1) * 1.6 * x.glowamt)
    return col
def m_lens(x):
    v = 0.3 + 0.6 * (1 - x.ynorm_face) * 0.5 + 0.35 * (np.abs(x.sx / max(x.fw, 1) - x.sy / max(x.fh, 1) - 0.2) < 0.08)
    return ramp(RAMPS["lens"], v)
def m_visor(x):
    col = m_lens(x)
    if x.face == "north": x.emit_mask = np.maximum(x.emit_mask, 0.85 - 0.4 * x.ynorm_face)
    return col
def m_core(x):
    cx = x.sx / max(x.fw, 1) - 0.5; cy = x.sy / max(x.fh, 1) - 0.5; r = np.sqrt(cx * cx + cy * cy)
    col = ramp(RAMPS["metal"], 0.35 + x.light + np.zeros(len(r)))
    inner = r < 0.36
    x.emit_mask = np.maximum(x.emit_mask, inner * (1.0 - r))
    return np.where(inner[:, None], np.array(x.glowcol) * (0.6 + 0.6 * (0.36 - r)[:, None]), col)
def m_lamp(x):
    x.emit_mask = np.maximum(x.emit_mask, np.ones(len(x.P)) * 0.9); return np.ones((len(x.P), 3)) * 0.95
def m_rotor(x):
    col = ramp(RAMPS["rubber"], 0.4 + np.zeros(len(x.P)))
    if x.face in ("up", "down"):
        cx = x.sx / max(x.fw, 1) - 0.5; cy = x.sy / max(x.fh, 1) - 0.5
        blade = (np.abs(cx - cy) < 0.07) | (np.abs(cx + cy) < 0.07); hub = cx * cx + cy * cy < 0.012
        ring = np.abs(np.sqrt(cx * cx + cy * cy) - 0.46) < 0.03
        x.alpha = (blade | hub | ring).astype(float)
    else:
        x.alpha = np.zeros(len(x.P))
    return col

MATS = {k[2:]: v for k, v in globals().items() if k.startswith("m_")}

# ---------------------------------------------------------------- decals (face-space overlays)
def stencil_text(x, text, s0, t0, scale, color):
    """draw stencil text onto the north face; s0,t0 in face texels"""
    col_on = np.zeros(len(x.P), bool)
    cx = 0
    for ch in text:
        g = FONT.get(ch)
        if g:
            for gy in range(5):
                for gx in range(3):
                    if g[gy * 3 + gx] == "1":
                        x0 = s0 + (cx + gx) * scale; y0 = t0 + gy * scale
                        col_on |= (x.sx >= x0) & (x.sx < x0 + scale) & (x.sy >= y0) & (x.sy < y0 + scale)
        cx += 4
    return col_on

def apply_decals(x, col, decals):
    for d in decals:
        k = d[0]
        if k == "stripe":           # trim band wrapping the cube between model-space y0..y1
            _, y0, y1, c = d
            m = (x.P[:, 1] >= y0) & (x.P[:, 1] < y1) & (x.face not in ("up", "down"))
            cc = np.array(c) / 255.0 * (0.85 + 0.3 * x.light[:, None] + 0.1 * (fbm(x.P, 1, 2, 5)[:, None] - 0.5))
            col = np.where(m[:, None], cc, col)
        elif k == "hazard":
            _, y0, y1 = d
            m = (x.P[:, 1] >= y0) & (x.P[:, 1] < y1) & (x.face not in ("up", "down"))
            stripes = (((x.P[:, 0] + x.P[:, 2] + x.P[:, 1]) * 0.5) % 2) < 1
            cc = np.where(stripes[:, None], HAZARD_Y, HAZARD_K) * (0.8 + 0.4 * fbm(x.P, 0.8, 2, 3)[:, None])
            worn = fbm(x.P, 1.3, 2, 4) > 0.62
            col = np.where((m & ~worn)[:, None], cc, col)
        elif k == "text" and x.face == d[1]:
            _, _, text, sf, tf, scale, c = d
            on = stencil_text(x, text, int(sf * x.fw), int(tf * x.fh), scale, c)
            worn = fbm(x.P, 1.8, 2, 8) > 0.66
            col = np.where((on & ~worn)[:, None], np.array(c) / 255.0, col)
        elif k == "eyes" and x.face == "north":
            for (es, et, er) in d[1]:
                dx = x.sx / x.fw - es; dy = (x.sy / x.fh - et) * x.fh / x.fw
                r = np.sqrt(dx * dx + dy * dy)
                sock = r < er * 1.8
                col = np.where(sock[:, None], col * 0.18, col)
                core = r < er
                x.emit_mask = np.maximum(x.emit_mask, core * (1.2 - r / er * 0.5))
                col = np.where(core[:, None], np.array(x.eyecol), col)
        elif k == "slit" and x.face == "north":
            _, s0, s1, t0, t1 = d
            m = (x.sx >= s0 * x.fw) & (x.sx < s1 * x.fw) & (x.sy >= t0 * x.fh) & (x.sy < t1 * x.fh)
            x.emit_mask = np.maximum(x.emit_mask, m * 1.0)
            col = np.where(m[:, None], np.array(x.eyecol), col)
        elif k == "grille" and x.face == "north":
            m = (x.sy % 4 < 2) & (x.sx > 1) & (x.sx < x.fw - 2) & (x.sy > 1) & (x.sy < x.fh - 2)
            x.emit_mask = np.maximum(x.emit_mask, m * 0.8)
            col = np.where(m[:, None], np.array(x.glowcol) * 0.9, col * 0.5)
        elif k == "mouth" and x.face == "north":
            _, s0, s1, t0, t1 = d
            jag = 0.06 * np.sin(x.sx * 1.3) * (fbm(x.P, 2, 1, 3) + 0.5)
            m = (x.sx >= s0 * x.fw) & (x.sx < s1 * x.fw) & (x.sy / x.fh >= t0 + jag) & (x.sy / x.fh < t1 - jag)
            teeth = m & ((x.sx // 2) % 2 == 0) & ((x.sy / x.fh < t0 + 0.08) | (x.sy / x.fh > t1 - 0.08))
            col = np.where(m[:, None], np.array([0.05, 0.02, 0.03]), col)
            throat = m & ~teeth & (np.abs(x.sx / x.fw - (s0 + s1) / 2) < (s1 - s0) * 0.18)
            x.emit_mask = np.maximum(x.emit_mask, throat * 0.35)
            col = np.where(throat[:, None], np.array(x.glowcol) * 0.35, col)
            col = np.where(teeth[:, None], ramp(RAMPS["bone"], np.full(len(col), 0.7)), col)
        elif k == "emitface" and x.face == d[1]:
            cx = x.sx / max(x.fw, 1) - 0.5; cy = x.sy / max(x.fh, 1) - 0.5; r = np.sqrt(cx * cx + cy * cy)
            m = r < 0.45
            x.emit_mask = np.maximum(x.emit_mask, m * (1.1 - r))
            col = np.where(m[:, None], np.array(x.glowcol) * (1.2 - r)[:, None], col * 0.4)
        elif k == "vents" and x.face == d[1]:
            m = (x.sx % 3 == 0) & (x.sy > 2) & (x.sy < x.fh - 3) & (x.sx > 2) & (x.sx < x.fw - 3)
            col = np.where(m[:, None], col * 0.25, col)
            if len(d) > 2 and d[2]:
                x.emit_mask = np.maximum(x.emit_mask, m * 0.5)
                col = np.where(m[:, None], np.array(x.glowcol) * 0.6, col)
    return col

# ---------------------------------------------------------------- main painter
def paint_model(bones, tex_units, seed, evolved=False, glow="teal", glow_ev="red", eye="teal"):
    S = tex_units * DENSITY
    img = np.zeros((S, S, 4), np.float64); emi = np.zeros((S, S, 4), np.float64)
    BM = bone_mats(bones)
    cubes = []
    for b in bones:
        for c in b.get("cubes", []):
            R, t = cube_mat(c, *BM[b["name"]]); cubes.append((c, R, t))
    ys = [c["origin"][1] for c, _, _ in cubes] + [c["origin"][1] + c["size"][1] for c, _, _ in cubes]
    ylo, yhi = min(ys), max(ys)
    gcol = GLOWS[glow]; gev = GLOWS[glow_ev]
    for ci, (c, R, t) in enumerate(cubes):
        inf = c.get("inflate", 0) or 0
        cc = dict(c); cc["origin"] = [o - inf for o in c["origin"]]; cc["size"] = [sz + 2 * inf for sz in c["size"]]
        for face, (fu, fv, fw_u, fh_u), o, a, bb in face_defs({**c, "origin": cc["origin"], "size": cc["size"]}):
            # UV region uses the un-inflated size
            fw_u2 = {"north": c["size"][0], "south": c["size"][0], "west": c["size"][2], "east": c["size"][2], "up": c["size"][0], "down": c["size"][0]}[face]
            fh_u2 = {"north": c["size"][1], "south": c["size"][1], "west": c["size"][1], "east": c["size"][1], "up": c["size"][2], "down": c["size"][2]}[face]
            u0, v0 = c["uv"]; w_, h_, d_ = [int(math.ceil(q)) for q in c["size"]]
            reg = {"north": (u0 + d_, v0 + d_), "south": (u0 + 2 * d_ + w_, v0 + d_), "west": (u0, v0 + d_),
                   "east": (u0 + d_ + w_, v0 + d_), "up": (u0 + d_, v0), "down": (u0 + d_ + w_, v0)}[face]
            fw = int(round(fw_u2 * DENSITY)); fh = int(round(fh_u2 * DENSITY))
            if fw <= 0 or fh <= 0: continue
            px0, py0 = int(reg[0] * DENSITY), int(reg[1] * DENSITY)
            sy, sx = np.mgrid[0:fh, 0:fw]; sx = sx.ravel(); sy = sy.ravel()
            fs = (sx + 0.5) / fw; ft = (sy + 0.5) / fh
            P = o + np.outer(fs, a - o) + np.outer(ft, bb - o)
            Pw = P @ R.T + t
            x = Ctx(); x.P = P + seed * 0.0; x.Pw = Pw; x.face = face; x.sx = sx; x.sy = sy; x.fw = fw; x.fh = fh
            x.seed = seed + ci * 7; x.evolved = evolved
            x.ynorm = (Pw[:, 1] - ylo) / max(yhi - ylo, 1e-6); x.ynorm_face = ft
            x.edge = np.minimum(np.minimum(sx, fw - 1 - sx), np.minimum(sy, fh - 1 - sy)).astype(float)
            x.e_top = sy.astype(float); x.e_bot = (fh - 1 - sy).astype(float)
            fl = {"up": 0.12, "down": -0.28, "north": 0.0, "south": -0.04, "west": -0.03, "east": -0.03}[face]
            x.light = 0.16 * (x.ynorm - 0.55) + fl - (0.10 * ft if face not in ("up", "down") else 0)
            # baked AO from neighbouring cubes
            ao = np.zeros(len(P))
            for cj, (c2, R2, t2) in enumerate(cubes):
                if cj == ci: continue
                dd = box_dist(Pw, c2, R2, t2)
                ao += np.exp(-dd / 0.8) * 0.35
            x.light = x.light - np.clip(ao, 0, 0.28)
            x.emit_mask = np.zeros(len(P)); x.alpha = np.ones(len(P))
            amt = c.get("veins", 0) * (1.7 if evolved else 1.0) + (0.12 if evolved else 0)
            x.glowamt = 1.0 + (0.6 if evolved else 0)
            x.glowcol = gev if (evolved and c.get("evcore")) else gcol
            x.eyecol = GLOWS[eye] if not evolved else gev
            col = MATS[c["mat"]](x)
            col = apply_decals(x, col, c.get("decals", []))
            # emissive veins (seamless in 3D), evolved adds hot red cores
            if amt > 0:
                dens = np.clip((fbm(Pw, 0.12, 2, seed + 50) - (0.62 - 0.35 * min(amt, 1.2))) * 4, 0, 1)
                vein = ridged(Pw, 0.42, seed + 51) * dens
                vm = vein > 0.62
                halo = (vein > 0.3) & ~vm
                use_red = evolved & (fbm(Pw, 0.2, 2, seed + 52) > 0.58)
                vc = np.where(use_red[:, None], np.array(gev), np.array(gcol))
                col = np.where(halo[:, None], col * 0.7 + vc * 0.18, col)
                col = np.where(vm[:, None], vc * (0.75 + 0.35 * vein[:, None]), col)
                x.emit_mask = np.maximum(x.emit_mask, vm * vein)
                emc = vc
            else:
                emc = np.tile(np.array(x.glowcol), (len(P), 1))
            if c.get("emit_all"):
                x.emit_mask = np.maximum(x.emit_mask, 0.7)
            col = np.clip(col, 0, 1)
            # emissive colour: use the painted colour where it's bright, else glow colour
            em_rgb = np.where((x.emit_mask > 0)[:, None], np.maximum(col, emc * 0.6), 0)
            region = img[py0:py0 + fh, px0:px0 + fw]
            if region.shape[0] != fh or region.shape[1] != fw:
                raise ValueError(f"UV region out of bounds for cube {c['origin']} {c['size']} face {face}")
            region[sy, sx, :3] = col; region[sy, sx, 3] = x.alpha
            er = emi[py0:py0 + fh, px0:px0 + fw]
            em = np.clip(x.emit_mask, 0, 1) * (x.alpha > 0)
            er[sy, sx, :3] = em_rgb; er[sy, sx, 3] = (em > 0.05) * np.clip(em * 1.2, 0, 1)
    return (np.clip(img * 255, 0, 255).astype(np.uint8), np.clip(emi * 255, 0, 255).astype(np.uint8))

def pack_uv(bones, tex_units):
    """shelf-pack box-UV regions; sizes are ceil'd to whole UV units"""
    items = []
    for b in bones:
        for c in b.get("cubes", []):
            w, h, d = [int(math.ceil(q)) for q in c["size"]]
            items.append((c, 2 * (w + d), d + h))
    items.sort(key=lambda it: -it[2])
    x = y = rowh = 0
    for c, uw, uh in items:
        if x + uw > tex_units: x, y, rowh = 0, y + rowh, 0
        c["uv"] = [x, y]; x += uw; rowh = max(rowh, uh)
    if y + rowh > tex_units: raise ValueError(f"texture {tex_units} too small (needs {y + rowh})")
    return tex_units

def pack_auto(bones, start):
    for t in (start, start * 2, start * 4):
        try: return pack_uv(bones, t)
        except ValueError: pass
    raise ValueError("model too big to pack")
