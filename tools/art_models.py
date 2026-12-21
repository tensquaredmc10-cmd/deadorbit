"""DEAD ORBIT art pipeline v2 - model definitions.

Each creature keeps its original bone names + pivots (animations and DOZombieModel's 'drone' bone
still work); the silhouettes are rebuilt with extra cubes and rotated sub-parts so every role reads
at a glance: Burnout = lean + glowing hot spine, Plated = slab armour + shield, Spitter = bloated sacs,
Shrieker = tall + antenna fan, Juggernaut = walking armour shell, etc.
"""
import copy

def C(o, s, mat, **kw):
    c = {"origin": list(o), "size": list(s), "mat": mat}
    if "rot" in kw: c["rotation"] = list(kw.pop("rot")); c["pivot"] = list(kw.pop("piv"))
    c.update(kw); return c

def mx(c):
    """mirror a cube across x (character's right <-> left)"""
    m = copy.deepcopy(c); m["origin"][0] = -(c["origin"][0] + c["size"][0])
    if "rotation" in m:
        m["rotation"] = [m["rotation"][0], -m["rotation"][1], -m["rotation"][2]]; m["pivot"][0] = -m["pivot"][0]
    m["decals"] = [d for d in m.get("decals", []) if d[0] != "text"]
    return m

def B(name, parent, pivot, cubes, rot=None):
    b = {"name": name, "pivot": list(pivot), "cubes": cubes}
    if parent: b["parent"] = parent
    if rot: b["rotation"] = list(rot)
    return b

EYES2 = ("eyes", [(0.3, 0.42, 0.07), (0.7, 0.42, 0.07)])

def humanoid(body, head, rarm, larm, rleg, lleg, hunch=0, extra=()):
    return [B("body", "root", [0, 24, 0], body, [hunch, 0, 0] if hunch else None),
            B("head", "body", [0, 24, 0], head),
            B("right_arm", "body", [-5, 22, 0], rarm), B("left_arm", "body", [5, 22, 0], larm),
            B("right_leg", "root", [-1.9, 12, 0], rleg), B("left_leg", "root", [1.9, 12, 0], lleg), *extra]

def legs(mat, boots=True, veins=0.0):
    r = [C([-3.9, 0, -2], [4, 12, 4], mat, veins=veins)]
    if boots: r.append(C([-4.1, 0, -2.6], [4, 3, 5], "rubber", inflate=0.15))
    return r, [mx(c) for c in r]

# ===================================================================== creatures
def keeper():
    rl, ll = legs("suit")
    body = [C([-4, 12, -2], [8, 12, 4], "suit", veins=0.15, decals=[("stripe", 21, 22, (200, 96, 30)), ("text", "south", "07", 0.3, 0.25, 2, (210, 200, 180))]),
            C([-3, 16, -2.7], [4, 5, 1], "nanite", veins=0.9),
            C([2.5, 22.5, -1.5], [3, 3, 3], "crystal", rot=[20, 15, 25], piv=[4, 24, 0]),
            C([4, 23.5, 0], [2, 4, 2], "crystal", rot=[-10, 0, -35], piv=[5, 24, 1])]
    head = [C([-4, 24, -4], [8, 8, 8], "skin", veins=0.12, decals=[EYES2, ("mouth", 0.25, 0.75, 0.68, 0.9)]),
            C([-4.2, 29, -4.2], [5, 3, 5], "skin", inflate=0.2, rot=[0, 0, 8], piv=[-2, 30, -2], veins=0.5)]
    rarm = [C([-7.5, 12, -1.5], [3, 12, 3], "skin", veins=0.2), C([-8, 18, -2], [4, 5, 4], "suit", inflate=0.2)]
    larm = [C([4.5, 12, -1.5], [3, 12, 3], "skin", veins=0.35)]
    return humanoid(body, head, rarm, larm, rl, ll, hunch=8)

def burnout():
    spine = [C([-1, 13 + 3 * k, 1.2], [2, 2, 2], "bone", veins=1.2) for k in range(4)]
    body = [C([-3.5, 12, -1.5], [7, 12, 3], "skin", veins=0.45), *spine,
            C([-3.5, 17, 1.5], [1, 5, 3], "metal", rot=[0, 0, 25], piv=[-3, 19, 2]),
            C([2.5, 17, 1.5], [1, 5, 3], "metal", rot=[0, 0, -25], piv=[3, 19, 2])]
    head = [C([-3.5, 24, -3.5], [7, 7, 7], "skin", veins=0.3, decals=[("eyes", [(0.3, 0.45, 0.09), (0.7, 0.45, 0.09)])]),
            C([-2, 30.6, -2], [4, 1, 4], "bone", veins=1.5)]
    rarm = [C([-7, 10, -1.5], [3, 14, 3], "skin", veins=0.3), C([-7.3, 8, -2.2], [3, 2, 3], "bone", inflate=0.1)]
    larm = [mx(c) for c in rarm]; larm[0]["origin"][0] = 4; larm[1]["origin"][0] = 4.3
    rl = [C([-3.4, 0, -1.5], [3, 12, 3], "cloth"), C([-3.6, 0, -2], [3, 2, 4], "bone")]
    return humanoid(body, head, rarm, larm, rl, [mx(c) for c in rl], hunch=16)

def plated():
    rl, ll = legs("cloth")
    knee = C([-4.2, 4, -2.9], [4, 4, 1], "scrap"); rl.append(knee); ll.append(mx(knee))
    body = [C([-4, 12, -2], [8, 12, 4], "cloth"),
            C([-5, 13, -3.6], [10, 10, 2], "scrap", decals=[("hazard", 13, 15), ("text", "north", "B-12", 0.18, 0.2, 3, (225, 220, 200))]),
            C([-4.5, 14, 2], [9, 9, 1], "scrap"),
            C([-4.5, 12, -2.5], [9, 2, 5], "rubber")]
    head = [C([-4, 24, -4], [8, 8, 8], "skin"),
            C([-4.5, 24.5, -5.2], [9, 7, 2], "scrap", decals=[("slit", 0.12, 0.88, 0.36, 0.48)])]
    rarm = [C([-8, 12, -2], [4, 12, 4], "skin", veins=0.15),
            C([-9.5, 20, -3], [6, 4, 6], "scrap", rot=[0, 0, -14], piv=[-6, 22, 0])]
    larm = [C([4, 12, -2], [4, 12, 4], "skin", veins=0.15),
            C([8, 8, -6], [1, 14, 10], "riot", decals=[("hazard", 19, 21)]),
            C([8.6, 15, -3], [1, 4, 5], "lens")]
    return humanoid(body, head, rarm, larm, rl, ll)

def spitter():
    rl, ll = legs("suit")
    body = [C([-4.5, 12, -2.5], [9, 12, 5], "skin", veins=0.25),
            C([-3.5, 13, -4.2], [7, 6, 2], "sac", veins=0.6, inflate=0.3),
            C([-2.5, 14, -5.4], [5, 4, 1], "sac", veins=0.8, inflate=0.3),
            C([-4.6, 15, -3.4], [2, 3, 2], "sac", veins=0.7, rot=[0, 0, 20], piv=[-3.6, 16, -2.4]),
            C([-2, 20, 2.3], [4, 3, 2], "sac", veins=0.6)]
    head = [C([-3.5, 25, -3.5], [7, 7, 7], "skin", decals=[("eyes", [(0.28, 0.35, 0.07), (0.72, 0.35, 0.07)])]),
            C([-3, 22, -5], [6, 4, 4], "sac", veins=1.0, inflate=0.3),
            C([-2.5, 23.5, -6.2], [5, 2, 3], "skin", rot=[28, 0, 0], piv=[0, 25, -4], decals=[("mouth", 0.05, 0.95, 0.05, 0.95)])]
    rarm = [C([-7.5, 12, -1.5], [3, 12, 3], "skin", veins=0.2)]
    return humanoid(body, head, rarm, [mx(c) for c in rarm], rl, ll, hunch=6)

def shrieker():
    spines = [C([-0.5, 22, 1.5], [1, 10, 1], "metal", decals=[("emitface", "up")], rot=r, piv=[0, 22, 2])
              for r in ([-22, 0, 0], [-18, 0, 32], [-18, 0, -32], [-12, 0, 58], [-12, 0, -58])]
    body = [C([-3.5, 12, -1.5], [7, 13, 3], "suit_dark", veins=0.2),
            C([-2.5, 17, -2.1], [5, 5, 1], "metal", decals=[("grille",)]), *spines]
    head = [C([-3, 24, -3], [6, 10, 6], "skin", veins=0.25, decals=[("mouth", 0.15, 0.85, 0.5, 0.92), ("eyes", [(0.3, 0.3, 0.06), (0.7, 0.3, 0.06)])]),
            C([-0.5, 33.5, -0.5], [1, 5, 1], "metal", decals=[("emitface", "up")])]
    rarm = [C([-6.5, 10, -1], [2, 15, 2], "skin", veins=0.2)]
    rl = [C([-3.4, 0, -1.5], [3, 12, 3], "suit_dark")]
    return humanoid(body, head, rarm, [mx(c) for c in rarm], rl, [mx(c) for c in rl])

def leaper():
    return [
        B("body", "root", [0, 12, 0], [C([-4, 4, -2], [8, 12, 4], "skin", veins=0.25),
                                        *[C([-0.5, 6 + 3.5 * k, 2], [1, 2, 2], "bone") for k in range(3)],
                                        C([-4.3, 10, -2.3], [9, 5, 5], "cloth", inflate=0.1)], [70, 0, 0]),
        B("head", "root", [0, 13, -7], [C([-3.5, 11, -14], [7, 6, 7], "skin", veins=0.15, decals=[("eyes", [(0.3, 0.4, 0.07), (0.7, 0.4, 0.07)])]),
                                        C([-3, 9.5, -15], [6, 2, 6], "skin", rot=[24, 0, 0], piv=[0, 11, -10], decals=[("mouth", 0.05, 0.95, 0.05, 0.95)])]),
        B("right_arm", "root", [-5, 12, -6], [C([-8, 0, -8], [3, 13, 3], "skin", veins=0.15), C([-8.5, -3, -8.5], [4, 3, 1], "bone"),
                                              C([-8.5, -3, -7.2], [4, 3, 1], "bone")], [-30, 0, 0]),
        B("left_arm", "root", [5, 12, -6], [C([5, 0, -8], [3, 13, 3], "skin", veins=0.15), C([4.5, -3, -8.5], [4, 3, 1], "bone"),
                                            C([4.5, -3, -7.2], [4, 3, 1], "bone")], [-30, 0, 0]),
        B("right_leg", "root", [-3, 8, 5], [C([-5, 0, 3], [3, 9, 4], "skin"), C([-5.3, 4, 2.6], [4, 5, 5], "cloth")], [-40, 0, 0]),
        B("left_leg", "root", [3, 8, 5], [C([2, 0, 3], [3, 9, 4], "skin"), C([1.3, 4, 2.6], [4, 5, 5], "cloth")], [-40, 0, 0]),
    ]

def ghost():
    rl, ll = legs("camo", boots=False)
    body = [C([-4, 12, -2], [8, 12, 4], "camo"),
            C([-4.5, 15, -2.5], [9, 2, 5], "rubber"),
            C([-2, 16, 2], [4, 6, 2], "metal", decals=[("vents", "south", True)])]
    head = [C([-4, 24, -4], [8, 8, 8], "camo"),
            C([-4, 27, -4.6], [8, 2, 1], "visor"),
            C([-4.5, 24, -1], [9, 8, 5], "camo", inflate=0.2)]
    rarm = [C([-7.5, 12, -1.5], [3, 12, 3], "camo")]
    return humanoid(body, head, rarm, [mx(c) for c in rarm], rl, ll)

def drone_host():
    rl, ll = legs("suit")
    body = [C([-4, 12, -2], [8, 12, 4], "suit", veins=0.4, decals=[("stripe", 21, 22, (200, 96, 30))]),
            C([-3.8, 21, 1.5], [1, 4, 2], "metal"), C([2.8, 21, 1.5], [1, 4, 2], "metal"),
            C([-0.5, 24, 0], [1, 1, 3], "rubber"), C([1, 23.5, 0.5], [1, 1, 3], "rubber")]
    head = [C([-4, 24, -4], [8, 8, 8], "skin", veins=0.3, decals=[("eyes", [(0.3, 0.42, 0.07)])])]
    rarm = [C([-7.5, 12, -1.5], [3, 12, 3], "skin", veins=0.25)]
    drone = B("drone", "body", [0, 26, 4], [
        C([-3, 24, 2], [6, 4, 5], "metal", decals=[("emitface", "up")], evcore=True),
        C([-7, 26.5, 3.5], [14, 1, 2], "rubber"),
        C([-9, 27.5, 2.5], [4, 1, 4], "rotor"), C([5, 27.5, 2.5], [4, 1, 4], "rotor"),
        C([-1.5, 25, 6.8], [3, 2, 1], "lens", decals=[("emitface", "south")])])
    return humanoid(body, head, rarm, [mx(c) for c in rarm], rl, ll, hunch=12, extra=[drone])

def crawler():
    legs_ = []
    for nm, px, pz, sgn in (("right_arm", -3, -3, -1), ("left_arm", 3, -3, 1), ("right_leg", -3, 3, -1), ("left_leg", 3, 3, 1)):
        x0 = -6 if sgn < 0 else 4
        legs_.append(B(nm, "body", [px, 4, pz], [C([x0, 1, pz - 1], [2, 5, 2], "skin", rot=[0, 0, -35 * sgn], piv=[px, 4, pz]),
                                                 C([x0 + (-1.2 if sgn < 0 else 1.2), -1, pz - 1], [2, 3, 2], "bone")]))
    return [B("body", "root", [0, 4, 0], [C([-3, 2, -4], [6, 4, 8], "skin", veins=0.5),
                                          *[C([-0.5, 5.5, -2.5 + 2.5 * k], [1, 1, 2], "bone") for k in range(3)]]),
            B("head", "body", [0, 4, -4], [C([-2.5, 2, -8], [5, 4, 4], "bone", decals=[("eyes", [(0.25, 0.4, 0.08), (0.5, 0.3, 0.1), (0.75, 0.4, 0.08)])])]),
            *legs_]

def juggernaut():
    ra = [C([-19, 18, -5], [8, 16, 9], "power", veins=0.1, decals=[("hazard", 30, 32)]),
          C([-21, 29, -7], [11, 7, 13], "power", rot=[0, 0, -8], piv=[-15, 32, 0]),
          C([-20, 8, -6], [10, 12, 11], "metal"),
          C([-20.5, 6, -7], [11, 3, 6], "scrap")]
    la = [mx(c) for c in ra]
    rl = [C([-10, 8, -4], [8, 11, 8], "rubber", veins=0.3), C([-10.5, 9, -5.5], [9, 6, 2], "power"),
          C([-11, 0, -6], [10, 7, 11], "power", decals=[("hazard", 5, 7)])]
    return [
        B("body", "root", [0, 30, 0], [C([-10, 24, -6], [20, 12, 12], "power", veins=0.1, decals=[("hazard", 24, 25.5), ("text", "north", "JG-01", 0.06, 0.12, 4, (230, 176, 20))]),
                                       C([-7, 17, -4.5], [14, 7, 9], "rubber", veins=0.6),
                                       C([-4, 18, -5.2], [8, 6, 1], "nanite", veins=1.2),
                                       C([-7, 20, 6], [14, 12, 5], "metal", decals=[("vents", "south", True)]),
                                       C([-3, 23, 10.6], [6, 6, 1], "core", evcore=True),
                                       C([-6, 30, 7], [3, 7, 3], "scrap", decals=[("emitface", "up")]),
                                       C([3, 30, 7], [3, 7, 3], "scrap", decals=[("emitface", "up")])], [10, 0, 0]),
        B("head", "body", [0, 36, -2], [C([-6, 33, -7], [12, 3, 10], "metal"),
                                        C([-4, 35, -9], [8, 7, 8], "power", decals=[("slit", 0.1, 0.9, 0.4, 0.62)]),
                                        C([-1, 42, -6], [2, 2, 5], "metal")]),
        B("right_arm", "body", [-12, 33, 0], ra), B("left_arm", "body", [12, 33, 0], la),
        B("right_leg", "root", [-5, 18, 0], rl), B("left_leg", "root", [5, 18, 0], [mx(c) for c in rl]),
    ]

def hive_node():
    spires = []
    for i, (x, z, rx, rz, h) in enumerate(((-9, -9, -18, 20, 12), (7, -8, -15, -22, 10), (-8, 6, 16, 18, 14), (6, 7, 20, -16, 11), (0, -11, -25, 0, 9), (-11, 0, 0, 28, 9))):
        spires.append(C([x - 1.5, 6, z - 1.5], [3, h, 3], "crystal", rot=[rx, 0, rz], piv=[x, 6, z], veins=0.4))
    return [B("body", "root", [0, 0, 0], [C([-10, 0, -10], [20, 10, 20], "flesh_mass", veins=0.6),
                                          C([-7, 10, -7], [14, 10, 14], "flesh_mass", veins=0.8), *spires]),
            B("head", "body", [0, 20, 0], [C([-4, 20, -4], [8, 8, 8], "core", emit_all=True, evcore=True),
                                           C([-5, 19, -5], [10, 2, 10], "nanite", veins=1)]),
            B("tendril_a", "body", [8, 4, 0], [C([10, 2, -2], [10, 3, 3], "flesh_mass", veins=0.5), C([19, 2.5, -1.5], [3, 2, 2], "bone")]),
            B("tendril_b", "body", [-8, 4, 0], [C([-20, 2, 0], [10, 3, 3], "flesh_mass", veins=0.5), C([-22, 2.5, 0.5], [3, 2, 2], "bone")])]

def security_drone():
    rot_ = lambda x, z: C([x - 2.5, 5.6, z - 2.5], [5, 1, 5], "rotor")
    return [B("drone", "root", [0, 4, 0], [
        C([-3, 2, -3], [6, 4, 6], "ceramic", decals=[("stripe", 3, 4, (230, 120, 30))], evcore=True),
        C([-1.5, 2.5, -3.8], [3, 3, 1], "lens", decals=[("emitface", "north")]),
        C([-8, 4.5, -1], [16, 1, 2], "rubber"), C([-1, 4.5, -8], [2, 1, 16], "rubber"),
        C([-9, 4, -1.5], [3, 2, 3], "metal"), C([6, 4, -1.5], [3, 2, 3], "metal"),
        C([-1.5, 4, -9], [3, 2, 3], "metal"), C([-1.5, 4, 6], [3, 2, 3], "metal"),
        rot_(-7.5, 0), rot_(7.5, 0), rot_(0, -7.5), rot_(0, 7.5),
        C([-0.5, 6, 1], [1, 3, 1], "metal", decals=[("emitface", "up")]),
        C([-1, 1, -1], [2, 1, 2], "lamp")])]

CREATURES = {
    # name: (builder, tex units, glow, eye colour)
    "keeper": (keeper, 64, "teal", "teal"), "burnout": (burnout, 64, "heat", "heat"), "plated": (plated, 64, "teal", "teal"),
    "spitter": (spitter, 64, "acid", "acid"), "shrieker": (shrieker, 64, "violet", "violet"), "leaper": (leaper, 64, "teal", "teal"),
    "ghost": (ghost, 64, "teal", "teal"), "drone_host": (drone_host, 64, "teal", "red"), "crawler": (crawler, 64, "teal", "teal"),
    "juggernaut": (juggernaut, 128, "teal", "teal"), "hive_node": (hive_node, 128, "teal", "teal"), "security_drone": (security_drone, 64, "red", "red"),
}

def keeper_of_all():
    # ---- base: the Lattice throne-mass, jagged and spiked
    base = [C([-11, 0, -11], [22, 6, 22], "flesh_mass", veins=1.0),
            C([-8, 6, -8], [16, 6, 16], "nanite", veins=1.2)]
    for k, (x, z, rx, rz, h) in enumerate(((-10, -9, -28, 30, 16), (9, -9, -26, -32, 14), (-10, 8, 26, 28, 15), (9, 8, 28, -26, 17),
                                           (-12, 0, 0, 40, 12), (12, 0, 0, -38, 12))):
        base.append(C([x - 1.5, 3, z - 1.5], [3, h, 3], "crystal", rot=[rx, 0, rz], piv=[x, 3, z], veins=0.6))
    # ---- torso: taller, leaning forward over the player; coat torn open on an exposed ribcage and burning heart
    torso = [C([-5, 12, -3.5], [10, 9, 7], "nanite", veins=1.4),
             C([-6.5, 21, -4.5], [13, 14, 9], "coat", veins=0.3),
             C([-4, 22, -5.2], [8, 10, 1], "flesh_mass", veins=1.0),                  # chest cavity
             C([-2, 25, -5.6], [4, 4, 1], "core", evcore=True),                         # the heart
             *[C([-4.5, 22.5 + 2.3 * k, -6.2], [9, 1, 1], "bone") for k in range(4)],   # ribs over it
             C([-7, 9, -5], [5, 13, 1], "coat", rot=[-14, 0, 10], piv=[-4, 21, -4]),
             C([2, 9, -5], [5, 13, 1], "coat", rot=[-14, 0, -10], piv=[4, 21, -4]),
             C([-6.5, 7, 4.4], [13, 15, 1], "coat", rot=[18, 0, 0], piv=[0, 21, 4.5]),
             *[C([-1, 22 + 3.2 * k, 4], [2, 7 - k, 2], "crystal", rot=[-50, 0, 0], piv=[0, 23 + 3.2 * k, 5], veins=0.8) for k in range(4)],
             # shoulder horns
             C([-9, 33, -1.5], [3, 10, 3], "crystal", rot=[0, 0, 32], piv=[-7, 33, 0], veins=0.8),
             C([6, 33, -1.5], [3, 10, 3], "crystal", rot=[0, 0, -32], piv=[7, 33, 0], veins=0.8),
             C([-9.5, 31, 0], [2, 7, 2], "crystal", rot=[20, 0, 55], piv=[-7, 32, 1]),
             C([7.5, 31, 0], [2, 7, 2], "crystal", rot=[20, 0, -55], piv=[7, 32, 1])]
    # ---- head: elongated skull-face, unhinged glowing jaw, many eyes, crown of crystal horns
    crown = [C([x - 1, 45, z - 1], [2, h, 2], "crystal", rot=[rx, 0, rz], piv=[x, 45, z], veins=0.8)
             for x, z, rx, rz, h in ((-3.5, -2, -18, 28, 10), (3.5, -2, -18, -28, 10), (0, -3, -25, 0, 12), (-4.5, 1, 0, 42, 8), (4.5, 1, 0, -42, 8))]
    head = [C([-1.5, 34, -1.5], [3, 2, 3], "skin", veins=0.6),
            C([-5, 35, -5], [10, 10, 9], "skin", veins=0.5, decals=[("eyes", [(0.27, 0.36, 0.09), (0.66, 0.34, 0.07), (0.83, 0.2, 0.045), (0.62, 0.16, 0.04)]),
                                                                       ("mouth", 0.18, 0.82, 0.58, 0.98)]),
            C([-3.5, 31.5, -5.8], [7, 4, 5], "skin", veins=0.5, rot=[34, 0, 0], piv=[0, 35.5, -1.5], decals=[("mouth", 0.05, 0.95, 0.0, 0.85)]),   # unhinged jaw
            C([1.5, 36.5, -5.7], [3, 8, 1], "crystal", veins=1.0),
            C([-5.5, 45, -5.5], [11, 1, 10], "hair"), *crown,
            C([-5.5, 26, 3], [11, 20, 3], "hair", rot=[22, 0, 0], piv=[0, 45, 4]),
            C([-5.5, 30, 1], [2, 13, 2], "hair", rot=[10, 0, 18], piv=[-4.5, 43, 2]),
            C([3.5, 30, 1], [2, 13, 2], "hair", rot=[10, 0, -18], piv=[4.5, 43, 2])]
    # ---- halo: bigger broken ring of shards with spikes turned inward at her
    halo = []
    for k in range(10):
        if k in (3, 7): continue
        halo.append(C([-3.5, 52.5, -13.5], [7, 1, 1], "crystal", rot=[0, k * 36, 0], piv=[0, 53, 0], decals=[("emitface", "up"), ("emitface", "down")]))
        halo.append(C([-0.5, 52.5, -13], [1, 1, 4], "crystal", rot=[0, k * 36, 0], piv=[0, 53, 0]))
    # ---- arms: longer; the human one ends in elongated claw-fingers, the Lattice one in a cleaver of crystal
    rarm = [C([-16, 20, -3.5], [7, 14, 7], "nanite", veins=1.2),
            C([-17, 4, -5], [9, 16, 10], "crystal", veins=1.0),
            C([-15, -6, -4], [4, 14, 8], "crystal", veins=0.8, rot=[-35, 0, 4], piv=[-13, 5, 0]),       # the cleaver blade
            *[C([-17.5, 12 - 4 * k, -1], [2, 6, 2], "crystal", rot=[0, 0, 40], piv=[-16.5, 13 - 4 * k, 0]) for k in range(3)]]
    larm = [C([8, 16, -2.5], [5, 17, 5], "coat", veins=0.2),
            C([8.5, 8, -2], [4, 8, 4], "skin", veins=1.0),
            *[C([8.6 + 1.3 * k, -2, -1.5 + 0.5 * k], [1, 11, 1], "bone", rot=[-10, 0, 6 - 6 * k], piv=[9 + 1.3 * k, 8, -1]) for k in range(3)],
            C([12.4, 0, -0.5], [1, 8, 1], "bone", rot=[0, 0, 30], piv=[12.5, 8, 0])]
    def tendril(x0, z0, dx, dz):
        segs = []
        for k in range(4):
            segs.append(C([x0 + dx * k * 5, 1, z0 + dz * k * 5], [4, 4 - 0.5 * k, 4], "flesh_mass" if k < 2 else "nanite", veins=0.8))
            segs.append(C([x0 + dx * k * 5 + 1.5, 4.5, z0 + dz * k * 5 + 1.5], [1, 3, 1], "crystal"))
        segs.append(C([x0 + dx * 20 + 0.5, 1.5, z0 + dz * 20 + 0.5], [3, 3, 3], "crystal", veins=0.8))
        return segs
    def wing(sgn):
        x0 = 6 if sgn > 0 else -8
        return [C([x0, 30 - L, 6], [2, L, 3], "crystal", veins=0.7, rot=[-38, 0, sgn * (145 - 22 * k)], piv=[x0 + 1, 30, 7])
                for k, L in enumerate((28, 24, 20, 15, 11))]
    return [B("base", "root", [0, 0, 0], base), B("torso", "base", [0, 12, 0], torso, rot=[14, 0, 0]),
            B("head", "torso", [0, 34, 0], head, rot=[-6, 0, 0]),
            B("halo", "head", [0, 50, 0], halo),
            B("right_arm", "torso", [-10, 32, 0], rarm, rot=[-12, 0, 8]), B("left_arm", "torso", [10, 32, 0], larm, rot=[-20, 0, -10]),
            B("tendril_a", "base", [8, 4, 8], tendril(8, 9, 0.6, 0.8)), B("tendril_b", "base", [-8, 4, 8], tendril(-12, 9, -0.6, 0.8)),
            B("tendril_c", "base", [0, 4, -8], tendril(-2, -13, 0, -0.8)),
            B("wing_l", "torso", [6, 30, 5], wing(1)), B("wing_r", "torso", [-6, 30, 5], wing(-1))]

BOSSES = {"keeper_of_all": (keeper_of_all, 128, "teal", "white", True)}

# ===================================================================== armour
def armor_rig(head, body, rarm, rleg, rboot, larm=None):
    return [B("armorHead", None, [0, 24, 0], head), B("armorBody", None, [0, 24, 0], body),
            B("armorRightArm", None, [-5, 22, 0], rarm), B("armorLeftArm", None, [5, 22, 0], larm if larm is not None else [mx(c) for c in rarm]),
            B("armorRightLeg", None, [-1.9, 12, 0], rleg), B("armorLeftLeg", None, [1.9, 12, 0], [mx(c) for c in rleg]),
            B("armorRightBoot", None, [-1.9, 12, 0], rboot), B("armorLeftBoot", None, [1.9, 12, 0], [mx(c) for c in rboot])]

def scavenger():
    head = [C([-4, 24, -4], [8, 8, 8], "hazmat", inflate=1.0),
            C([-3.5, 24.8, -5.8], [7, 5, 1], "rubber", decals=[("eyes", [(0.28, 0.32, 0.13), (0.72, 0.32, 0.13)])]),
            C([-4.6, 24, -6.6], [2, 2, 2], "metal", rot=[0, 30, 0], piv=[-3.6, 25, -5.6], decals=[("stripe", 24.6, 25.2, (200, 90, 20))]),
            C([2.6, 24, -6.6], [2, 2, 2], "metal", rot=[0, -30, 0], piv=[3.6, 25, -5.6], decals=[("stripe", 24.6, 25.2, (200, 90, 20))])]
    body = [C([-4, 12, -2], [8, 12, 4], "hazmat", inflate=0.8, decals=[("stripe", 17, 18, (190, 200, 205)), ("text", "north", "07", 0.55, 0.12, 3, (30, 30, 30))]),
            C([-3, 14, 2.8], [6, 9, 3], "proto", decals=[("hazard", 21, 22.5)]),
            C([-4.5, 12, -2.6], [9, 2, 5], "rubber", inflate=0.2),
            C([1, 17.5, -3.2], [3, 3, 1], "rubber")]
    rarm = [C([-8, 12, -2], [4, 12, 4], "hazmat", inflate=0.6), C([-8, 12, -2], [4, 3, 4], "rubber", inflate=0.9),
            C([-9, 21, -3], [5, 3, 6], "scrap", rot=[0, 0, -15], piv=[-6, 22, 0])]
    larm = [C([4, 12, -2], [4, 12, 4], "hazmat", inflate=0.6), C([4, 12, -2], [4, 3, 4], "rubber", inflate=0.9)]
    rleg = [C([-3.9, 3, -2], [4, 9, 4], "hazmat", inflate=0.5), C([-4, 5.5, -3], [4, 3, 1], "rubber", inflate=0.2)]
    rboot = [C([-3.9, 0, -2], [4, 4, 4], "rubber", inflate=0.8), C([-3.9, 0, -3.6], [4, 2, 2], "rubber", inflate=0.5)]
    return armor_rig(head, body, rarm, rleg, rboot, larm)

def enforcer():
    head = [C([-4, 24, -4], [8, 8, 8], "riot", inflate=1.2),
            C([-4, 26.3, -5.5], [8, 4, 1], "visor", inflate=0.2),
            C([-1, 32.3, -4], [2, 1, 8], "chrome", inflate=0.3),
            C([-3.5, 23.6, -5.4], [7, 2, 1], "chrome", decals=[("vents", "north")])]
    body = [C([-4, 12, -2], [8, 12, 4], "riot", inflate=0.9),
            C([-4, 15, -3.3], [8, 7, 1], "chrome", inflate=0.3, decals=[("stripe", 18.5, 19.5, (47, 243, 224)), ("text", "north", "ENF", 0.22, 0.12, 3, (20, 22, 26))]),
            C([-4, 14, 2.5], [8, 9, 1], "chrome", inflate=0.3)]
    rarm = [C([-8, 12, -2], [4, 12, 4], "riot", inflate=0.6), C([-9.5, 20, -3], [6, 4, 6], "chrome", inflate=0.1),
            C([-8.3, 12.5, -2.5], [4, 6, 5], "chrome", inflate=0.4, decals=[("stripe", 15, 15.5, (47, 243, 224))])]
    rleg = [C([-3.9, 3, -2], [4, 9, 4], "riot", inflate=0.5), C([-4, 1.5, -3.1], [4, 7, 1], "chrome", inflate=0.2)]
    rboot = [C([-3.9, 0, -2], [4, 4, 4], "rubber", inflate=0.9)]
    return armor_rig(head, body, rarm, rleg, rboot)

def vanguard():
    head = [C([-4, 24, -4], [8, 8, 8], "power", inflate=1.5, decals=[("slit", 0.15, 0.85, 0.38, 0.5)]),
            C([-5.5, 22.8, -5], [11, 2, 10], "metal"),
            C([-5.8, 26, -1], [1, 4, 4], "metal", decals=[("vents", "west")]), C([4.8, 26, -1], [1, 4, 4], "metal", decals=[("vents", "east")])]
    body = [C([-4, 12, -2], [8, 12, 4], "power", inflate=1.2, decals=[("text", "north", "V-7", 0.08, 0.72, 3, (230, 176, 20))]),
            C([-2, 18, -4.2], [4, 4, 1], "core"),
            C([-4, 13, 3], [8, 10, 4], "power", decals=[("vents", "south", True)]),
            C([-3.5, 22, 6.5], [2, 3, 2], "metal", decals=[("emitface", "up")]), C([1.5, 22, 6.5], [2, 3, 2], "metal", decals=[("emitface", "up")])]
    rarm = [C([-8, 12, -2], [4, 12, 4], "power", inflate=0.9),
            C([-10.5, 19.5, -4], [7, 6, 8], "power", decals=[("hazard", 19.5, 21)]),
            C([-10.2, 23.6, -4.6], [2, 2, 1], "lamp"),
            C([-8.5, 12, -2.5], [5, 5, 5], "metal", inflate=0.3)]
    rleg = [C([-3.9, 3, -2], [4, 9, 4], "power", inflate=0.9), C([-4.2, 5.5, -3.6], [4, 4, 2], "metal")]
    rboot = [C([-4.5, 0, -3], [5, 5, 6], "power", inflate=0.4)]
    return armor_rig(head, body, rarm, rleg, rboot)

def lattice():
    crown = [C([x, 31.5, z], [2, 5, 2], "crystal", rot=[rx, 0, rz], piv=[x + 1, 32, z + 1])
             for x, z, rx, rz in ((-4, -1, -10, 25), (-1, -3, -25, 0), (2, -1, -10, -25))]
    head = [C([-4, 24, -4], [8, 8, 8], "nanite", inflate=1.1, decals=[("eyes", [(0.3, 0.45, 0.06), (0.7, 0.45, 0.06)])]), *crown]
    body = [C([-4, 12, -2], [8, 12, 4], "nanite", inflate=0.9, veins=0.6),
            *[C([-1, 15 + 3.2 * k, 2.6], [2, 4, 2], "crystal", rot=[-35, 0, 0], piv=[0, 16 + 3.2 * k, 3]) for k in range(3)]]
    rarm = [C([-8, 12, -2], [4, 12, 4], "nanite", inflate=0.7, veins=0.5),
            C([-9, 22, -1], [2, 5, 2], "crystal", rot=[0, 0, 35], piv=[-8, 22, 0]),
            C([-9.5, 19.5, -2], [2, 4, 2], "crystal", rot=[15, 0, 50], piv=[-8, 20, -1])]
    rleg = [C([-3.9, 3, -2], [4, 9, 4], "nanite", inflate=0.5, veins=0.5)]
    rboot = [C([-3.9, 0, -2], [4, 4, 4], "nanite", inflate=0.8)]
    return armor_rig(head, body, rarm, rleg, rboot)

def prototype():
    head = [C([-4, 24, -4], [8, 8, 8], "proto", inflate=1.2, decals=[("hazard", 31, 33)]),
            C([-3.8, 26.5, -5.4], [8, 3, 1], "visor", inflate=0.1),
            C([4.6, 28, 0], [1, 6, 1], "metal", decals=[("emitface", "up")])]
    jets = [C([-4.6, 13, 4], [3, 8, 3], "metal", decals=[("hazard", 19, 20)]), C([1.6, 13, 4], [3, 8, 3], "metal", decals=[("hazard", 19, 20)]),
            C([-4.6, 11, 4], [3, 2, 3], "rubber", decals=[("emitface", "down")]), C([1.6, 11, 4], [3, 2, 3], "rubber", decals=[("emitface", "down")])]
    body = [C([-4, 12, -2], [8, 12, 4], "proto", inflate=1.0, decals=[("text", "north", "TEST-5", 0.02, 0.15, 2, (240, 120, 20)), ("hazard", 12, 13.5)]),
            C([-4, 15, 2.8], [8, 8, 2], "metal"), *jets]
    rarm = [C([-8, 12, -2], [4, 12, 4], "proto", inflate=0.7, decals=[("stripe", 19, 20, (240, 120, 20))]), C([-9.5, 20, -3], [5, 4, 6], "proto")]
    rleg = [C([-3.9, 3, -2], [4, 9, 4], "proto", inflate=0.7)]
    rboot = [C([-4.2, 0, -2.4], [4, 4, 5], "proto", inflate=0.5, decals=[("hazard", 2, 3)]),
             C([-3.4, 1, 2.2], [3, 5, 2], "metal"), C([-3.4, -0.5, 2.2], [3, 2, 2], "rubber", decals=[("emitface", "down")])]
    return armor_rig(head, body, rarm, rleg, rboot)

def orbital():
    T = (47, 243, 224)
    head = [C([-4, 24, -4], [8, 8, 8], "rubber", inflate=1.0),                                   # undersuit hood
            C([-4, 25.5, -4], [8, 7, 8], "ceramic", inflate=1.35, decals=[("stripe", 31.5, 32.2, T)]),   # main shell
            C([-4.6, 26.2, -5.9], [4, 2, 1], "visor", inflate=0.15, rot=[0, 0, -14], piv=[0, 26.6, -5.4]),  # V-visor left half
            C([0.6, 26.2, -5.9], [4, 2, 1], "visor", inflate=0.15, rot=[0, 0, 14], piv=[0, 26.6, -5.4]),    # V-visor right half
            C([-3, 23.4, -5.8], [6, 2, 2], "ceramic", inflate=0.2, decals=[("vents", "north")]),       # chin guard / rebreather
            C([-5.6, 24.2, -4], [1, 4, 6], "ceramic", inflate=0.2, rot=[0, 12, 0], piv=[-5, 26, -4]),   # cheek plates
            C([4.6, 24.2, -4], [1, 4, 6], "ceramic", inflate=0.2, rot=[0, -12, 0], piv=[5, 26, -4]),
            C([-0.5, 32.4, -5], [1, 2, 9], "ceramic", inflate=0.25, decals=[("stripe", 33.6, 34.4, T)]),  # crest fin
            C([5, 28, 2.5], [1, 5, 1], "ceramic", rot=[-25, 0, 0], piv=[5.5, 28, 3], decals=[("emitface", "up")]),   # HUD antenna
            C([-6, 27, -1.5], [1, 3, 3], "rubber", decals=[("emitface", "west")])]                     # HUD sensor
    body = [C([-4, 12, -2], [8, 12, 4], "rubber", inflate=0.85),                                 # undersuit
            C([-4.5, 18.5, -3.2], [9, 5, 2], "ceramic", inflate=0.4, decals=[("stripe", 18.5, 19.1, T)]),  # upper chest plate
            C([-1.5, 19.4, -4.4], [3, 3, 1], "core"),                                              # reactor core
            *[C([-3.5, 13.2 + 1.8 * k, -3.0], [7, 1, 1], "ceramic", inflate=0.3) for k in range(3)],      # segmented abdomen
            C([-4.5, 22.6, -2.5], [9, 2, 5], "ceramic", inflate=0.35),                             # collar ring
            C([-5.2, 15, -1.5], [1, 6, 3], "rubber", decals=[("vents", "west", True)]),            # side vents
            C([4.2, 15, -1.5], [1, 6, 3], "rubber", decals=[("vents", "east", True)]),
            # ---- jetpack
            C([-3, 13, 2.8], [6, 10, 3], "ceramic", decals=[("text", "south", "06", 0.18, 0.12, 2, (40, 60, 80)), ("stripe", 21, 21.6, T)]),
            C([-6, 11, 4.5], [3, 12, 3], "ceramic", rot=[0, 0, 8], piv=[-4.5, 17, 6]),            # thruster pods (angled out)
            C([3, 11, 4.5], [3, 12, 3], "ceramic", rot=[0, 0, -8], piv=[4.5, 17, 6]),
            C([-6, 9, 4.5], [3, 2, 3], "metal", rot=[0, 0, 8], piv=[-4.5, 17, 6], decals=[("emitface", "down")]),
            C([3, 9, 4.5], [3, 2, 3], "metal", rot=[0, 0, -8], piv=[4.5, 17, 6], decals=[("emitface", "down")]),
            C([-6.4, 14, 7.6], [1, 7, 1], "rubber", rot=[0, 0, 8], piv=[-4.5, 17, 6], decals=[("vents", "south", True)]),
            C([5.4, 14, 7.6], [1, 7, 1], "rubber", rot=[0, 0, -8], piv=[4.5, 17, 6], decals=[("vents", "south", True)]),
            C([-12, 19, 5], [7, 1, 4], "ceramic", rot=[0, -35, -32], piv=[-5, 19.5, 6.5], decals=[("stripe", 19, 20, T)]),   # swept-back wings, tips up
            C([5, 19, 5], [7, 1, 4], "ceramic", rot=[0, 35, 32], piv=[5, 19.5, 6.5], decals=[("stripe", 19, 20, T)]),
            C([-12.4, 18.8, 5.5], [1, 1, 3], "lamp", rot=[0, -35, -32], piv=[-5, 19.5, 6.5]),
            C([11.4, 18.8, 5.5], [1, 1, 3], "lamp", rot=[0, 35, 32], piv=[5, 19.5, 6.5])]
    pauldron = lambda x0, sgn: [C([x0, 20.5, -3.5], [6, 3, 7], "ceramic", inflate=0.3, rot=[0, 0, -12 * sgn], piv=[x0 + 3, 22, 0], decals=[("stripe", 21.2, 21.8, T)]),
                                C([x0 + (0.4 if sgn > 0 else -0.4), 18.6, -3], [6, 2, 6], "ceramic", inflate=0.2, rot=[0, 0, -20 * sgn], piv=[x0 + 3, 20, 0])]
    rarm = [C([-8, 12, -2], [4, 12, 4], "rubber", inflate=0.6),
            *pauldron(-10.2, 1),
            C([-8.6, 12.4, -2.6], [5, 6, 5], "ceramic", inflate=0.2, decals=[("stripe", 16.8, 17.4, T)]),        # gauntlet
            # shoulder cannon: housing + twin barrels + muzzle glow
            C([-10.5, 24, -2.5], [5, 3, 6], "proto", decals=[("vents", "west", True)]),
            C([-10, 24.5, -6.5], [1, 1, 4], "metal", decals=[("emitface", "north")]),
            C([-8, 24.5, -6.5], [1, 1, 4], "metal", decals=[("emitface", "north")]),
            C([-9.5, 27, 0], [3, 1, 2], "rubber", decals=[("emitface", "up")])]
    larm = [C([4, 12, -2], [4, 12, 4], "rubber", inflate=0.6),
            *pauldron(4.2, -1),
            C([3.6, 12.4, -2.6], [5, 6, 5], "ceramic", inflate=0.2, decals=[("stripe", 16.8, 17.4, T)]),
            # hard-light shield emitter: three fanned blades with glowing edges
            *[C([8.4, 12 + k, -4 + k * 0.6], [1, 7, 2], "ceramic", rot=[0, 0, -10 - 12 * k], piv=[8.6, 14, -3], decals=[("emitface", "east")]) for k in range(3)],
            C([8.2, 13.5, -1.5], [1, 3, 3], "core")]
    rleg = [C([-3.9, 3, -2], [4, 9, 4], "rubber", inflate=0.55),
            C([-4, 7, -2.6], [4, 4, 1], "ceramic", inflate=0.35),                                   # thigh plate
            C([-4.2, 4.6, -3.2], [4, 2, 2], "ceramic", inflate=0.25, rot=[-15, 0, 0], piv=[-2, 5.5, -2], decals=[("stripe", 4.6, 5.2, T)]),  # knee cap
            C([-4.6, 6, -1.5], [1, 5, 3], "ceramic", inflate=0.2)]                                  # hip/side plate
    rboot = [C([-4.4, 0, -3.2], [5, 4, 6], "ceramic", inflate=0.3),
             C([-4.2, 3, -3.6], [4, 3, 1], "ceramic", inflate=0.3),                                # shin guard
             C([-3.9, -0.6, 1.4], [4, 1, 2], "metal", decals=[("emitface", "down")]),             # heel thruster
             C([-4.9, 1, -1], [1, 2, 3], "rubber", decals=[("emitface", "west")])]                # ankle jet
    return armor_rig(head, body, rarm, rleg, rboot, larm)

ARMORS = {"scavenger": (scavenger, "orange"), "enforcer": (enforcer, "teal"), "vanguard": (vanguard, "teal"),
          "lattice": (lattice, "teal"), "prototype": (prototype, "orange"), "orbital": (orbital, "teal")}
