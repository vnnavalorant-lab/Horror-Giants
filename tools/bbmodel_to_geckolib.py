#!/usr/bin/env python3
"""Converte um .bbmodel (formato GeckoLib do Blockbench) em:
   <name>.geo.json, <name>.animation.json e <name>.png
Uso: bbmodel_to_geckolib.py arquivo.bbmodel <nome_saida> <pasta_assets_modid>
"""
import json, sys, base64, os

def num(v):
    try:
        f = float(v)
        return int(f) if f == int(f) else round(f, 5)
    except (ValueError, TypeError):
        return v  # expressao molang

def r(v): return [round(x, 5) for x in v]

def convert(path, name, out_root):
    d = json.load(open(path, encoding="utf-8"))
    els = {e["uuid"]: e for e in d["elements"]}
    groups = {g["uuid"]: g for g in d["groups"]}
    bones = []
    bounds = [[1e9, 1e9, 1e9], [-1e9, -1e9, -1e9]]

    def cube_json(e):
        f, t = e["from"], e["to"]
        size = [t[i] - f[i] for i in range(3)]
        for i in range(3):
            bounds[0][i] = min(bounds[0][i], f[i]); bounds[1][i] = max(bounds[1][i], t[i])
        c = {"origin": r([-t[0], f[1], f[2]]), "size": r(size)}
        inf = e.get("inflate", 0)
        if inf: c["inflate"] = inf
        rot = e.get("rotation")
        if rot and any(rot):
            o = e["origin"]
            c["pivot"] = r([-o[0], o[1], o[2]])
            c["rotation"] = r([-rot[0], -rot[1], rot[2]])
        if e.get("box_uv", True):
            c["uv"] = r(e.get("uv_offset", [0, 0]))
            if e.get("mirror_uv"): c["mirror"] = True
        else:
            uv = {}
            for k, face in e["faces"].items():
                if face.get("texture") is None: continue
                u = face["uv"]
                uv[k] = {"uv": [u[0], u[1]], "uv_size": [u[2] - u[0], u[3] - u[1]]}
            c["uv"] = uv
        return c

    def walk(node, parent):
        g = groups[node["uuid"]]
        b = {"name": g["name"]}
        if parent: b["parent"] = parent
        b["pivot"] = r([-g["origin"][0], g["origin"][1], g["origin"][2]])
        rot = g.get("rotation") or [0, 0, 0]
        if any(rot): b["rotation"] = r([-rot[0], -rot[1], rot[2]])
        cubes, kids = [], []
        for ch in node["children"]:
            if isinstance(ch, str): cubes.append(cube_json(els[ch]))
            else: kids.append(ch)
        if cubes: b["cubes"] = cubes
        bones.append(b)
        for k in kids: walk(k, g["name"])

    for n in d["outliner"]:
        if isinstance(n, str):  # cubo solto na raiz -> bone "root"
            raise SystemExit("cubo solto na raiz nao suportado: agrupe no Blockbench")
        walk(n, None)

    w, h = d["resolution"]["width"], d["resolution"]["height"]
    span = max(abs(bounds[0][0]), abs(bounds[1][0]), abs(bounds[0][2]), abs(bounds[1][2])) * 2 / 16
    height = bounds[1][1] / 16
    geo = {"format_version": "1.12.0", "minecraft:geometry": [{
        "description": {"identifier": f"geometry.{name}",
                        "texture_width": w, "texture_height": h,
                        "visible_bounds_width": round(span + 1, 2),
                        "visible_bounds_height": round(height + 1, 2),
                        "visible_bounds_offset": [0, round(height / 2, 2), 0]},
        "bones": bones}]}

    # ----- animacoes -----
    anims = {}
    for a in d.get("animations", []):
        loop = a.get("loop", "once")
        anim = {"loop": True if loop == "loop" else ("hold_on_last_frame" if loop == "hold" else False),
                "animation_length": a.get("length", 0)}
        bn = {}
        for ani in a["animators"].values():
            kfs = ani.get("keyframes", [])
            if not kfs or ani.get("type") != "bone": continue
            chans = {}
            for kf in sorted(kfs, key=lambda k: k["time"]):
                ch = kf["channel"]
                if ch not in ("rotation", "position", "scale"): continue
                def vec(dp):
                    v = [num(dp.get("x", 0)), num(dp.get("y", 0)), num(dp.get("z", 0))]
                    if ch == "rotation" and all(isinstance(x, (int, float)) for x in v): v[0] = -v[0]; v[1] = -v[1]
                    if ch == "position" and isinstance(v[0], (int, float)): v[0] = -v[0]
                    return v
                dps = kf["data_points"]
                val = vec(dps[0])
                if len(dps) > 1:
                    val = {"pre": vec(dps[0]), "post": vec(dps[1])}
                else:
                    easing = kf.get("easing", "linear")
                    if kf.get("interpolation") == "catmullrom":
                        val = {"vector": val, "lerp_mode": "catmullrom"}
                    elif kf.get("interpolation") == "step":
                        val = {"vector": val, "easing": "step"}
                    elif easing and easing != "linear":
                        val = {"vector": val, "easing": easing}
                        if kf.get("easingArgs"): val["easingArgs"] = kf["easingArgs"]
                chans.setdefault(ch, {})[format(kf["time"], "g") if kf["time"] != int(kf["time"]) else f"{int(kf['time'])}.0"] = val
            if chans: bn[ani["name"]] = chans
        if bn: anim["bones"] = bn
        anims[f"animation.{name}.{a['name']}"] = anim
    animation = {"format_version": "1.8.0", "animations": anims}

    # ----- saida -----
    for sub in ("geo", "animations", "textures/entity"):
        os.makedirs(os.path.join(out_root, sub), exist_ok=True)
    json.dump(geo, open(os.path.join(out_root, "geo", f"{name}.geo.json"), "w"), indent=2)
    json.dump(animation, open(os.path.join(out_root, "animations", f"{name}.animation.json"), "w"), indent=2)
    src = d["textures"][0]["source"]
    open(os.path.join(out_root, "textures/entity", f"{name}.png"), "wb").write(base64.b64decode(src.split(",", 1)[1]))
    print(f"{name}: {len(bones)} bones, {sum(len(b.get('cubes', [])) for b in bones)} cubos, "
          f"{len(anims)} animacoes, tex {w}x{h}, X[{bounds[0][0]:.1f},{bounds[1][0]:.1f}] "
          f"Y[{bounds[0][1]:.1f},{bounds[1][1]:.1f}] Z[{bounds[0][2]:.1f},{bounds[1][2]:.1f}]")

if __name__ == "__main__":
    convert(sys.argv[1], sys.argv[2], sys.argv[3])
