#!/usr/bin/env python3
"""Gera a versao bebe do House Head (house_head_baby) a partir do modelo adulto.
Altura total = 1 bloco; cabeca ~25% maior que o corpo (pernas + disco).
Uso: python3 tools/make_house_head_baby.py src/main/resources/assets/headmobs
"""
import json, sys, copy, itertools, shutil, os
import numpy as np

ROOT = sys.argv[1] if len(sys.argv) > 1 else "src/main/resources/assets/headmobs"
TARGET_H = 16.0      # pixels = 1 bloco
HEAD_OVER_BODY = 1.25  # altura da cabeca / altura do corpo

geo = json.load(open(f"{ROOT}/geo/house_head.geo.json"))
g = geo["minecraft:geometry"][0]
bones = {b["name"]: b for b in g["bones"]}

def R(r):
    x, y, z = np.radians(r)
    Rx = np.array([[1,0,0],[0,np.cos(x),-np.sin(x)],[0,np.sin(x),np.cos(x)]])
    Ry = np.array([[np.cos(y),0,np.sin(y)],[0,1,0],[-np.sin(y),0,np.cos(y)]])
    Rz = np.array([[np.cos(z),-np.sin(z),0],[np.sin(z),np.cos(z),0],[0,0,1]])
    return Rz @ Ry @ Rx

def pts(bs, bmap):
    out = []
    for b in bs:
        chain, x = [], b
        while x: chain.append(x); x = bmap.get(x.get("parent"))
        for c in b.get("cubes", []):
            o = np.array(c["origin"], float); s = np.array(c["size"], float)
            for d in itertools.product([0,1], repeat=3):
                p = o + s*np.array(d)
                if "rotation" in c:
                    pv = np.array(c["pivot"]); p = pv + R(c["rotation"]) @ (p-pv)
                for bb in chain:
                    if "rotation" in bb:
                        pv = np.array(bb["pivot"]); p = pv + R(bb["rotation"]) @ (p-pv)
                out.append(p)
    return np.array(out)

head = [bones["head"]]
body = [b for n, b in bones.items() if n != "head"]
Pb, Ph = pts(body, bones), pts(head, bones)
Hb = Pb[:,1].max() - Pb[:,1].min(); Hh = Ph[:,1].max() - Ph[:,1].min()
print(f"adulto: corpo {Hb:.1f}px, cabeca {Hh:.1f}px")

HP = np.array(bones["head"]["pivot"], float)
def build(sb, sh):
    new = copy.deepcopy(geo)
    nb = {b["name"]: b for b in new["minecraft:geometry"][0]["bones"]}
    for n, b in nb.items():
        ishead = n == "head"
        def f(v):
            v = np.array(v, float)
            return (HP*sb + (v-HP)*sh) if ishead else v*sb
        k = sh if ishead else sb
        b["pivot"] = [round(x,5) for x in f(b["pivot"])]
        if ishead: b["pivot"] = [round(x,5) for x in HP*sb]
        for c in b.get("cubes", []):
            c["origin"] = [round(x,5) for x in f(c["origin"])]
            c["size"] = [round(x*k,5) for x in c["size"]]
            if "pivot" in c: c["pivot"] = [round(x,5) for x in f(c["pivot"])]
            if "inflate" in c: c["inflate"] = round(c["inflate"]*k,5)
    return new, nb

# razao sh/sb para cabeca = 1.25x corpo, depois escala global para 16px
ratio = HEAD_OVER_BODY * Hb / Hh
new, nb = build(1.0, ratio)
P = pts(list(nb.values()), nb)
sb = TARGET_H / (P[:,1].max() - P[:,1].min())
new, nb = build(sb, sb*ratio)
P = pts(list(nb.values()), nb)
dy = -P[:,1].min()
for b in nb.values():
    b["pivot"][1] = round(b["pivot"][1]+dy, 5)
    for c in b.get("cubes", []):
        c["origin"][1] = round(c["origin"][1]+dy, 5)
        if "pivot" in c: c["pivot"][1] = round(c["pivot"][1]+dy, 5)
P = pts(list(nb.values()), nb)
print(f"bebe: sb={sb:.4f} sh={sb*ratio:.4f} altura={(P[:,1].max()-P[:,1].min())/16:.3f} blocos "
      f"largura={(P[:,0].max()-P[:,0].min())/16:.3f} prof={(P[:,2].max()-P[:,2].min())/16:.3f}")
d = new["minecraft:geometry"][0]["description"]
d["identifier"] = "geometry.house_head_baby"
d["visible_bounds_width"] = 3; d["visible_bounds_height"] = 2; d["visible_bounds_offset"] = [0, 0.5, 0]
json.dump(new, open(f"{ROOT}/geo/house_head_baby.geo.json", "w"), indent=2)

# animacoes: renomeia e escala "position" pela escala do corpo (pivos dos ossos do corpo)
anim = json.load(open(f"{ROOT}/animations/house_head.animation.json"))
out = {"format_version": anim["format_version"], "animations": {}}
def scale_pos(o, k):
    if isinstance(o, list): return [round(v*k,5) if isinstance(v,(int,float)) else v for v in o]
    if isinstance(o, dict): return {kk: scale_pos(v,k) for kk,v in o.items()}
    return o
for n, a in anim["animations"].items():
    a = copy.deepcopy(a)
    for b, ch in a.get("bones", {}).items():
        if "position" in ch: ch["position"] = scale_pos(ch["position"], sb)
    out["animations"][n.replace("house_head", "house_head_baby")] = a
json.dump(out, open(f"{ROOT}/animations/house_head_baby.animation.json", "w"), indent=2)
shutil.copy(f"{ROOT}/textures/entity/house_head.png", f"{ROOT}/textures/entity/house_head_baby.png")
