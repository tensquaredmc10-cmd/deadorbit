"""DEAD ORBIT art pipeline v2: rebuilds creature + armour models and paints AAA-style textures.
Run from repo root after the other generators:  python3 tools/gen_art_v2.py
Writes geo.json, base/evolved textures + glowmasks (4x texel density), Blockbench .bbmodel files
and refreshes the copies in the standalone resource pack. Animations are left untouched."""
import base64, json, os, shutil, sys, uuid, zlib
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.dirname(__file__))
from art_painter import paint_model, pack_auto, DENSITY
from art_models import CREATURES, ARMORS, BOSSES

A = "src/main/resources/assets/deadorbit"
RP = "resourcepack/assets/deadorbit/textures"

def geo_json(name, bones, tex):
    out = [{"name": "root", "pivot": [0, 0, 0]}] if any(b.get("parent") == "root" for b in bones) else []
    for b in bones:
        e = {"name": b["name"], "pivot": b["pivot"]}
        if b.get("parent"): e["parent"] = b["parent"]
        if b.get("rotation"): e["rotation"] = b["rotation"]
        cubes = []
        for c in b["cubes"]:
            q = {"origin": c["origin"], "size": c["size"], "uv": c["uv"]}
            if c.get("inflate"): q["inflate"] = c["inflate"]
            if c.get("rotation"): q["pivot"] = c["pivot"]; q["rotation"] = c["rotation"]
            cubes.append(q)
        e["cubes"] = cubes; out.append(e)
    return {"format_version": "1.12.0", "minecraft:geometry": [{
        "description": {"identifier": f"geometry.{name}", "texture_width": tex, "texture_height": tex,
                        "visible_bounds_width": 4, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1.5, 0]},
        "bones": out}]}

def save(arr, path):
    os.makedirs(os.path.dirname(path), exist_ok=True); Image.fromarray(arr, "RGBA").save(path)

# ---------------- Blockbench export (box UV, GeckoLib formats, per-cube rotation) ----------------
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
            cp = c.get("pivot", piv); cr = c.get("rotation", [0, 0, 0])
            e = {"name": b["name"], "box_uv": True, "rescale": False, "locked": False, "render_order": "default", "allow_mirror_modeling": True,
                 "from": [-(o[0] + s[0]), o[1], o[2]], "to": [-o[0], o[1] + s[1], o[2] + s[2]], "autouv": 0, "color": 0, "inflate": inf,
                 "origin": [-cp[0], cp[1], cp[2]], "uv_offset": c["uv"], "type": "cube", "uuid": str(uuid.uuid4())}
            if any(cr): e["rotation"] = [-cr[0], -cr[1], cr[2]]
            elements.append(e); g["children"].append(e["uuid"])
    outliner = []
    for name, (g, parent) in groups.items():
        if parent and parent in groups: groups[parent][0]["children"].append(g)
        else: outliner.append(g)
    textures = []
    for i, tp in enumerate(tex_paths):
        im = Image.open(tp)
        textures.append({"path": "", "name": os.path.basename(tp), "folder": "", "namespace": "", "id": str(i), "width": im.width, "height": im.height,
                         "uv_width": tw, "uv_height": th, "particle": i == 0, "render_mode": "emissive" if "glowmask" in tp else "default",
                         "visible": True, "saved": False, "uuid": str(uuid.uuid4()),
                         "source": "data:image/png;base64," + base64.b64encode(open(tp, "rb").read()).decode()})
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
                          "length": a.get("animation_length", 1), "snapping": 20, "selected": False, "anim_time_update": "", "blend_weight": "",
                          "start_delay": "", "loop_delay": "", "animators": animators})
    model = {"meta": {"format_version": "4.10", "model_format": fmt, "box_uv": True}, "name": os.path.basename(out_path).replace(".bbmodel", ""),
             "model_identifier": "", "modded_entity_flip_y": True, "visible_box": [desc.get("visible_bounds_width", 2), desc.get("visible_bounds_height", 2), desc.get("visible_bounds_offset", [0, 0, 0])[1]],
             "variable_placeholders": "", "variable_placeholder_buttons": [], "timeline_setups": [], "unhandled_root_fields": {},
             "resolution": {"width": tw, "height": th}, "elements": elements, "outliner": outliner, "textures": textures, "animations": anims}
    os.makedirs(os.path.dirname(out_path), exist_ok=True); json.dump(model, open(out_path, "w"))

def main(only=None):
    written = []
    for name, (build, tex, glow, eye) in CREATURES.items():
        if only and name not in only: continue
        bones = build(); tex = pack_auto(bones, tex); seed = zlib.crc32(name.encode()) % 997
        json.dump(geo_json(name, bones, tex), open(f"{A}/geo/entity/{name}.geo.json", "w"), indent=1)
        for ev in (False, True):
            img, em = paint_model(bones, tex, seed, evolved=ev, glow=glow, eye=eye)
            sfx = "_evolved" if ev else ""
            save(img, f"{A}/textures/entity/{name}{sfx}.png"); save(em, f"{A}/textures/entity/{name}{sfx}_glowmask.png")
            written += [f"textures/entity/{name}{sfx}.png", f"textures/entity/{name}{sfx}_glowmask.png"]
        bbmodel(f"{A}/geo/entity/{name}.geo.json", [f"{A}/textures/entity/{name}.png", f"{A}/textures/entity/{name}_glowmask.png"],
                f"{A}/animations/entity/{name}.animation.json", f"blockbench/entity/{name}.bbmodel", "animated_entity_model")
        print("creature", name, sum(len(b["cubes"]) for b in bones), "cubes")
    for name, (build, tex, glow, eye, menace) in BOSSES.items():
        if only and name not in only: continue
        bones = build(); tex = pack_auto(bones, tex); seed = zlib.crc32(name.encode()) % 997
        json.dump(geo_json(name, bones, tex), open(f"{A}/geo/entity/{name}.geo.json", "w"), indent=1)
        img, em = paint_model(bones, tex, seed, evolved=menace, glow=glow, eye=eye)
        save(img, f"{A}/textures/entity/{name}.png"); save(em, f"{A}/textures/entity/{name}_glowmask.png")
        written += [f"textures/entity/{name}.png", f"textures/entity/{name}_glowmask.png"]
        bbmodel(f"{A}/geo/entity/{name}.geo.json", [f"{A}/textures/entity/{name}.png", f"{A}/textures/entity/{name}_glowmask.png"],
                f"{A}/animations/entity/{name}.animation.json", f"blockbench/entity/{name}.bbmodel", "animated_entity_model")
        print("boss", name, sum(len(b["cubes"]) for b in bones), "cubes")
    for name, (build, glow) in ARMORS.items():
        if only and name not in only: continue
        bones = build(); at = pack_auto(bones, 128); seed = zlib.crc32(name.encode()) % 997
        json.dump(geo_json(name, bones, at), open(f"{A}/geo/item/armor/{name}.geo.json", "w"), indent=1)
        img, em = paint_model(bones, at, seed, glow=glow, eye=glow)
        save(img, f"{A}/textures/item/armor/{name}.png"); save(em, f"{A}/textures/item/armor/{name}_glowmask.png")
        written += [f"textures/item/armor/{name}.png", f"textures/item/armor/{name}_glowmask.png"]
        bbmodel(f"{A}/geo/item/armor/{name}.geo.json", [f"{A}/textures/item/armor/{name}.png", f"{A}/textures/item/armor/{name}_glowmask.png"],
                f"{A}/animations/item/armor/{name}.animation.json", f"blockbench/armor/{name}.bbmodel", "geckolib_armor")
        print("armor", name, sum(len(b["cubes"]) for b in bones), "cubes")
    if os.path.isdir(RP):
        for w in written:
            os.makedirs(os.path.dirname(f"{RP}/{w[9:]}"), exist_ok=True); shutil.copy(f"{A}/{w}", f"{RP}/{w[9:]}")

if __name__ == "__main__":
    main(sys.argv[1:] or None)
