"""5.0.0: объёмные инструменты. У каждого уровня своя форма: титан, фобосит, вольфрам, тугоплавкий сплав, солнечная сталь."""
import json, os, random as _t, numpy as np
from PIL import Image
A3 = "src/main/resources/assets/pocketsun/"; os.makedirs(A3+"textures/item/tool", exist_ok=True)
h3 = lambda s: np.array([int(s[k:k+2], 16) for k in (0, 2, 4)], float)
# материалы уровня: металл, кромка, рукоять, отделка
SET = {
 "titanium": {"metal": ["4c6478", "6c8aa0", "8cacc0", "b0ccdc", "d8ecf6"], "edge": ["a8c4d4", "c8e0ec", "e4f4fa", "f6fcff", "ffffff"], "grip": ["3a2416", "54361f", "70492a", "8a5e38", "a4764a"], "trim": ["8c4414", "b8601c", "e08428", "f6a848", "ffd088"]},
 "phobosite": {"metal": ["34333c", "4e4d58", "6a6976", "888794", "aaa9b6"], "edge": ["b8b6c4", "d2d0dc", "e8e6f0", "f6f4fc", "ffffff"], "grip": ["1e1c26", "2e2b38", "3e3a4a", "504c5e", "646074"], "trim": ["8c2c80", "c04cb0", "f078d8", "ffa8ec", "ffe4fa"]},
 "tungsten": {"metal": ["22272e", "343c46", "4a5562", "64727f", "8494a2"], "edge": ["8ca0ae", "acc0cc", "ccdce4", "e6f0f4", "ffffff"], "grip": ["141a20", "202830", "2e3842", "3e4a56", "50606c"], "trim": ["1c5c78", "2c88a8", "48b8d8", "84dcf4", "d0f6ff"]},
 "refractory": {"metal": ["1c1412", "2e211d", "44322b", "5e473d", "7c6052"], "edge": ["d84c10", "ff7c1c", "ffa838", "ffd070", "fff0c0"], "grip": ["120e0d", "1e1816", "2c2421", "3c322e", "50443e"], "trim": ["a03410", "d85c14", "ff9430", "ffc060", "ffe8a8"]},
 "solar": {"metal": ["a08860", "c8b48c", "e6d8b8", "f6eeda", "ffffff"], "edge": ["ffb428", "ffd050", "ffe68c", "fff6c8", "ffffff"], "grip": ["20242e", "303644", "444c5e", "5c667a", "788498"], "trim": ["b87818", "e0a028", "ffcc48", "ffe48c", "fffad8"]},
 "bismuth": {"metal": ["3c3478", "6450a8", "a868c0", "e088b8", "ffc89c"], "edge": ["48b4c0", "8cdcc0", "d8f0a0", "ffe48c", "ffffff"], "grip": ["241a3a", "362a52", "4a3c6c", "604f88", "7864a4"], "trim": ["7a4a18", "a86c24", "d89838", "ffc85c", "ffeaa8"]},
 "rhenium": {"metal": ["3a3052", "544878", "74669c", "9a8cc0", "c4b8e0"], "edge": ["b0a4d0", "ccc2e6", "e4dcf6", "f4f0ff", "ffffff"], "grip": ["1c1826", "2a2438", "3a324c", "4c4262", "60547a"], "trim": ["c04c14", "ec7820", "ffa43c", "ffcc74", "fff0c4"]}}
GLOW = {("refractory", "edge"), ("refractory", "trim"), ("solar", "edge"), ("solar", "trim"), ("phobosite", "trim"), ("tungsten", "trim"), ("rhenium", "trim"), ("bismuth", "edge")}
def texture(tier, mat, pal):
    r = _t.Random(tier+mat); a = np.zeros((32, 32, 3)); wave = np.random.default_rng(r.randrange(9999)).random((32, 32))
    for y in range(32):
        for x in range(32):
            if mat == "grip": k = 1.6+1.1*((x+y) % 6 < 3)-.9*((x+y) % 6 == 0)+.5*(wave[y, x]-.5)
            elif mat == "metal": k = 2.0+.9*np.sin(y*.42+x*.10)+.45*(wave[y//2, x]-.5)-(1.3 if (y % 16 == 0 or x % 16 == 0) else 0)
            elif tier == "bismuth" and mat == "edge": k = (x+y)/5 % 5
            elif mat == "edge": k = 2.4+1.1*np.sin(x*.5+y*.3)+.7*(wave[y, x]-.5)
            else: k = 2.2+1.3*np.sin((x+y)*.6)+.6*(wave[y, x]-.5)
            a[y, x] = h3(pal[int(np.clip(k, 0, 4))])
    Image.fromarray(a.astype("uint8")).save(A3+f"textures/item/tool/{tier}_{mat}.png")
for t_, ms in SET.items():
    for m_, p_ in ms.items(): texture(t_, m_, p_)
class Shape:
    def __init__(s, tier): s.tier, s.els, s.used, s.n = tier, [], set(), 0
    def box(s, mat, x0, y0, x1, y1, z, ang=0, at=None, z0=None):
        """Коробка в плоскости инструмента; z - полутолщина."""
        z0 = -z if z0 is None else z0; f, t = [x0+8, y0+8, 8+z0], [x1+8, y1+8, 8+z]; f, t = [min(a, b) for a, b in zip(f, t)], [max(a, b) for a, b in zip(f, t)]
        w, h, d = (b-a for a, b in zip(f, t)); s.n += 1; ou, ov = (s.n*3) % 7, (s.n*5) % 5; faces = {}
        for side, a, b in (("north", w, h), ("south", w, h), ("east", d, h), ("west", d, h), ("up", w, d), ("down", w, d)):
            a, b = min(a, 9), min(b, 11); faces[side] = {"uv": [ou, ov, round(ou+a, 2), round(ov+b, 2)], "texture": "#"+mat}
        e = {"from": [round(v, 3) for v in f], "to": [round(v, 3) for v in t], "faces": faces}
        if ang: ox, oy = at or ((x0+x1)/2, (y0+y1)/2); e["rotation"] = {"origin": [round(ox+8, 3), round(oy+8, 3), 8], "axis": "z", "angle": ang}
        if (s.tier, mat) in GLOW: e["neoforge_data"] = {"block_light": 15, "sky_light": 15}
        s.used.add(mat); s.els.append(e); return s
    def limb(s, side, x, y, segs):
        """Цепочка звеньев от точки: длина, высота, полутолщина, наклон вниз, материал. Каждое следующее начинается там, где кончилось прошлое."""
        for ln, hi, z, ang, mat in segs:
            a = np.radians(-ang); s.box(mat, x, y-hi/2, x+side*ln, y+hi/2, z, -side*ang if ang else 0, (x, y)); x += side*ln*np.cos(a); y += ln*np.sin(a)
        return x, y
    def save(s, name):
        tx = {m: f"pocketsun:item/tool/{s.tier}_{m}" for m in sorted(s.used)}; tx["particle"] = tx.get("metal", list(tx.values())[0])
        G = R("z", -45)@R("x", 14)@R("y", -28); pts = []             # в ячейке инвентаря инструмент виден целиком
        for e in s.els:
            for i_ in range(8):
                q = np.array([e[("from", "to")[i_ >> k & 1]][k] for k in range(3)])
                if "rotation" in e: o_ = np.array(e["rotation"]["origin"]); q = R("z", e["rotation"]["angle"])@(q-o_)+o_
                pts.append(G@(q-8))
        pts = np.array(pts); lo, hi = pts.min(0), pts.max(0); k = min(1, 15.6/max(hi[0]-lo[0], hi[1]-lo[1])); m = (lo+hi)/2*k
        show = json.loads(json.dumps(SHOW)); show["gui"].update({"scale": [round(float(k), 3)]*3, "translation": [round(float(-m[0]), 2), round(float(-m[1]), 2), 0]}); show["fixed"].update({"scale": [round(float(k)*1.05, 3)]*3, "translation": [round(float(m[0]), 2), round(float(-m[1]), 2), 0]})
        json.dump({"credit": "Collapse planet", "gui_light": "front", "ambientocclusion": False, "textures": tx, "elements": s.els, "display": show}, open(A3+f"models/item/{name}.json", "w"), indent=1)
def euler(m):                                                     # углы для поворота X·Y·Z
    y = np.arcsin(np.clip(m[0, 2], -1, 1)); return [round(float(np.degrees(v)), 2) for v in (np.arctan2(-m[1, 2], m[2, 2]), y, np.arctan2(-m[0, 1], m[0, 0]))]
def R(ax, d): c, s_ = np.cos(np.radians(d)), np.sin(np.radians(d)); return np.array({"x": [[1, 0, 0], [0, c, -s_], [0, s_, c]], "y": [[c, 0, s_], [0, 1, 0], [-s_, 0, c]], "z": [[c, -s_, 0], [s_, c, 0], [0, 0, 1]]}[ax])
SHOW = {"thirdperson_righthand": {"rotation": [0, -90, 10], "translation": [0, 5.2, .6], "scale": [.78]*3}, "thirdperson_lefthand": {"rotation": [0, 90, -10], "translation": [0, 5.2, .6], "scale": [.78]*3},
        "firstperson_righthand": {"rotation": [0, -90, -20], "translation": [1.13, 4.0, 1.13], "scale": [.64]*3}, "firstperson_lefthand": {"rotation": [0, 90, 20], "translation": [1.13, 4.0, 1.13], "scale": [.64]*3},
        "gui": {"rotation": euler(R("z", -45)@R("x", 14)@R("y", -28)), "translation": [-.6, -.6, 0], "scale": [.78]*3}, "ground": {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [.5]*3}, "fixed": {"rotation": euler(R("y", 180)@R("z", -45)), "translation": [0, 0, 0], "scale": [.85]*3}}
def shaft(s, top=11, low=-10):
    t = s.tier
    if t == "titanium": s.box("grip", -.7, low, .7, top, .7).box("trim", -.95, low+1, .95, low+2, .95).box("trim", -.95, low+7, .95, low+8, .95)
    elif t == "phobosite": s.box("metal", -.6, low+6, .6, top, .6).box("grip", -.9, low, .9, low+7, .9).box("trim", -.5, low-1.2, .5, low, .5).box("metal", -1.1, low+6.6, 1.1, low+7.6, 1.1)
    elif t == "tungsten": s.box("metal", -.8, low, .8, top, .8).box("grip", -1.1, low+.8, 1.1, low+3.2, 1.1).box("grip", -1.1, low+4, 1.1, low+6.4, 1.1).box("metal", -1.3, low-1.4, 1.3, low+.4, 1.3).box("trim", -.4, low+8, .4, top-3, .9)
    elif t == "refractory": s.box("metal", -.75, low, .75, top, .75).box("grip", -1.0, low+.6, 1.0, low+7.4, 1.0).box("edge", -1.05, low+3.6, 1.05, low+4.2, 1.05).box("metal", -1.3, low-1, 1.3, low+.6, 1.3, 0).box("edge", -.35, low+8.4, .35, top-2.5, .85)
    elif t == "solar": s.box("grip", -.65, low, .65, top, .65).box("metal", -1.0, low+1, 1.0, low+2, 1.0).box("metal", -1.0, low+4, 1.0, low+5, 1.0).box("metal", -1.0, low+7, 1.0, low+8, 1.0).box("trim", -.8, low-1.6, .8, low, .8, 45).box("edge", -.3, low+8.6, .3, top-2.4, .75)
    else: s.box("grip", -.8, low, .8, top, .8).box("trim", -1.05, low, 1.05, low+1, 1.05).box("trim", -1.05, low+6.4, 1.05, low+7.2, 1.05)
    return s
def pick(t):
    s = shaft(Shape(t))
    if t == "titanium":
        s.box("metal", -1.9, 9.6, 1.9, 12.6, 1.3).box("trim", -.6, 12.6, .6, 13.3, .9)
        for d in (-1, 1): s.limb(d, d*1.7, 11.2, [(3.6, 2.2, .9, 0, "metal"), (3.4, 1.8, .75, 22.5, "metal"), (2.6, 1.1, .55, 45, "edge")])
    elif t == "phobosite":
        s.box("metal", -2.1, 9.4, 2.1, 13, 1.5).box("trim", -.9, 10.2, .9, 12.2, 1.75, 45)
        for d in (-1, 1): s.limb(d, d*2, 11.4, [(3.2, 2.6, 1.0, 0, "metal"), (3.8, 2.1, .85, 22.5, "metal"), (3.6, 1.2, .5, 45, "edge")]); s.box("trim", d*3.2, 12.5, d*4.4, 14.6, .5, d*-22.5)
    elif t == "tungsten":
        s.box("metal", -2.4, 8.8, 2.4, 13.4, 1.8).box("trim", -1.2, 9.8, 1.2, 10.5, 1.95).box("trim", -1.2, 11.6, 1.2, 12.3, 1.95)
        for d in (-1, 1): s.limb(d, d*2.2, 11.4, [(3.0, 3.4, 1.3, 0, "metal"), (3.2, 2.8, 1.1, 22.5, "metal"), (2.6, 2.0, .9, 22.5, "metal"), (2.0, 1.4, .6, 45, "edge")]); s.box("edge", d*2.6, 13.1, d*5.0, 13.8, .7)
    elif t == "refractory":
        s.box("metal", -2.3, 9, 2.3, 13.6, 1.6).box("edge", -1.5, 10.1, 1.5, 12.3, 1.72).box("metal", -.5, 9.6, .5, 13, 1.85)
        for d in (-1, 1):
            s.limb(d, d*2.1, 11.9, [(3.4, 2.4, 1.1, 0, "metal"), (3.8, 2.0, .9, 22.5, "metal"), (3.4, 1.2, .6, 45, "metal")]); s.limb(d, d*2.1, 10.55, [(3.2, .55, .5, 0, "edge"), (3.7, .55, .5, 22.5, "edge"), (4.2, .6, .4, 45, "edge")])
            for k in range(3): s.box("metal", d*(2.8+k*1.5), 13.2-k*.35, d*(3.5+k*1.5), 14.6-k*.5, .8)
    else:
        s.box("metal", -1.5, 8.6, 1.5, 14, 1.4).box("trim", -1.7, 10.2, 1.7, 13.6, .9, 45).box("edge", -.8, 11.1, .8, 12.7, 1.7, 45)
        for d in (-1, 1): s.limb(d, d*2.2, 12.6, [(3.2, 1.7, .8, 0, "metal"), (3.6, 1.5, .7, 22.5, "metal"), (4.2, .9, .45, 45, "edge")]); s.limb(d, d*2.4, 10.6, [(2.6, .7, .5, 0, "trim"), (3.0, .6, .45, 22.5, "trim"), (2.2, .5, .35, 45, "edge")])
    s.save(t+"_pickaxe")
def axe(t):
    s = shaft(Shape(t))
    if t == "titanium": s.box("metal", -1.3, 8.2, 1.3, 12.2, 1.1).box("metal", 1.2, 8.2, 4.4, 12.2, .8).box("metal", 3.8, 7.2, 5.8, 13.2, .6).box("edge", 5.8, 6.6, 6.8, 13.8, .35).box("trim", -2.1, 9.2, -1.3, 11.2, .7)
    elif t == "phobosite": s.box("metal", -1.6, 7.8, 1.6, 12.6, 1.3).box("metal", 1.4, 8.6, 5, 12.8, .9).box("metal", 4, 6.4, 6.2, 13.6, .7).box("edge", 5.6, 11.8, 7.4, 15, .4, 22.5).box("edge", 6.2, 6.2, 7.3, 13.4, .4).box("edge", 5.2, 4.6, 6.9, 7.6, .4, -22.5).box("trim", -.8, 9.3, .8, 10.9, 1.55, 45).box("metal", -4.2, 9.4, -1.5, 11.2, .6)
    elif t == "tungsten": s.box("metal", -2, 7, 2, 13, 1.7).box("metal", 1.8, 7.4, 5.6, 13.4, 1.3).box("metal", 5, 5.6, 7.4, 14.6, 1.0).box("edge", 7.4, 5, 8.6, 15.2, .5).box("trim", 2.6, 9.2, 4.6, 9.9, 1.45).box("trim", 2.6, 10.9, 4.6, 11.6, 1.45).box("metal", -4.6, 8, -2, 12.4, 1.4).box("edge", -5.4, 8.4, -4.6, 12, 1.0)
    elif t == "refractory":
        s.box("metal", -1.7, 7.4, 1.7, 13.4, 1.4).box("metal", 1.6, 8.4, 5, 13, 1.0).box("metal", 4.2, 6.2, 6.8, 14.8, .85).box("edge", 6.8, 5.6, 7.8, 15.4, .45).box("edge", 6.0, 3.8, 7.2, 6.8, .45, -22.5).box("edge", 2.4, 10.2, 4.4, 11.4, 1.15).box("metal", -4.4, 11, -1.6, 12.6, .7, 22.5).box("metal", -4, 8.4, -1.6, 9.6, .6, -22.5)
        for k in range(3): s.box("metal", 4.6, 14.6-k*2.9, 5.4, 15.8-k*2.9, 1.05)
    else:
        for d in (-1, 1): s.box("metal", d*1.2, 9, d*4, 12.4, .8).box("metal", d*3.6, 7.6, d*5.4, 13.8, .65).box("edge", d*5.4, 6.8, d*6.5, 14.6, .4).box("edge", d*4.6, 14, d*6.2, 16, .4, d*22.5).box("edge", d*4.6, 5.4, d*6.2, 7.4, .4, d*-22.5)
        s.box("metal", -1.5, 8, 1.5, 13.4, 1.3).box("trim", -1.6, 9.1, 1.6, 12.3, 1.05, 45).box("edge", -.8, 9.9, .8, 11.5, 1.6, 45).box("trim", -.5, 13.4, .5, 15.6, .5)
    s.save(t+"_axe")
def shovel(t):
    s = shaft(Shape(t), 8)
    if t == "titanium": s.box("metal", -1.2, 6.4, 1.2, 8.6, 1.1).box("metal", -2.4, 8.2, 2.4, 13, .5).box("metal", -1.7, 12.4, 1.7, 14.4, .45).box("edge", -.9, 14.2, .9, 15.4, .4).box("trim", -.5, 8.2, .5, 11.4, .75)
    elif t == "phobosite": s.box("metal", -1.4, 6, 1.4, 8.6, 1.3).box("metal", -2.8, 8.2, 2.8, 13.2, .55).box("edge", -1.95, 11.2, 1.95, 15.1, .4, 45).box("trim", -.45, 8.4, .45, 12.8, .85).box("metal", -3.4, 7.8, -2.4, 11, .8).box("metal", 2.4, 7.8, 3.4, 11, .8)
    elif t == "tungsten": s.box("metal", -1.8, 5.6, 1.8, 8.6, 1.6).box("metal", -3.4, 8, 3.4, 14, .8).box("edge", -3, 14, 3, 15.4, .5).box("metal", -4, 7.6, -3.2, 13.2, 1.1).box("metal", 3.2, 7.6, 4, 13.2, 1.1).box("trim", -2, 9.4, 2, 10, 1.0).box("trim", -2, 11.4, 2, 12, 1.0)
    elif t == "refractory": s.box("metal", -1.6, 5.8, 1.6, 8.8, 1.4).box("metal", -3, 8.2, 3, 13.4, .65).box("edge", -2.1, 11.3, 2.1, 15.5, .45, 45).box("metal", -.6, 8.2, .6, 14, .95).box("edge", -2.2, 9, -1.4, 12.8, .8).box("edge", 1.4, 9, 2.2, 12.8, .8).box("metal", -3.6, 7.8, -2.8, 10.4, .9).box("metal", 2.8, 7.8, 3.6, 10.4, .9)
    else: s.box("metal", -1.3, 5.8, 1.3, 8.4, 1.2).box("metal", -2.7, 8.6, -.5, 13.6, .5).box("metal", .5, 8.6, 2.7, 13.6, .5).box("edge", -.35, 8.4, .35, 16.4, .5).box("edge", -1.9, 12, 1.9, 15.8, .35, 45).box("trim", -1.2, 6, 1.2, 8.4, 1.0, 45).box("trim", -3.3, 8.2, -2.6, 11.6, .7).box("trim", 2.6, 8.2, 3.3, 11.6, .7)
    s.save(t+"_shovel")
def sword(t):
    s = Shape(t)
    if t == "titanium": s.box("grip", -.8, -10, .8, -5, .8).box("trim", -1.1, -11.2, 1.1, -10, 1.1).box("trim", -3.6, -5, 3.6, -3.7, 1.1).box("metal", -1.4, -3.7, 1.4, 11.4, .5).box("edge", -1.9, -3.4, -1.4, 11, .3).box("edge", 1.4, -3.4, 1.9, 11, .3).box("edge", -1.1, 10.4, 1.1, 12.6, .35, 45)
    elif t == "phobosite": s.box("grip", -.9, -10.4, .9, -5, .9).box("trim", -.7, -11.8, .7, -10.4, .7, 45).box("metal", -4.2, -5.2, -.4, -3.8, 1.1, 22.5).box("metal", .4, -5.2, 4.2, -3.8, 1.1, -22.5).box("trim", -.8, -5, .8, -3.4, 1.35, 45).box("metal", -1.3, -3.6, 1.3, 9, .55).box("edge", 1.2, -3, 2.1, 9.4, .3).box("edge", -2.1, -3, -1.2, 6.4, .3).box("metal", -.9, 8.8, 1.5, 12, .45, 0).box("edge", -.4, 10.6, 2, 13.2, .3, 22.5).box("trim", -.3, -2.6, .3, 7.6, .68)
    elif t == "tungsten": s.box("grip", -1, -10.6, 1, -5.2, 1).box("metal", -1.5, -12, 1.5, -10.4, 1.5).box("metal", -4.4, -5.4, 4.4, -3.4, 1.4).box("trim", -3.6, -4.8, 3.6, -4, 1.55).box("metal", -2.2, -3.4, 2.2, 11, .7).box("edge", -2.9, -3, -2.2, 10.8, .4).box("edge", 2.2, -3, 2.9, 10.8, .4).box("metal", -1.5, 11, 1.5, 12.4, .6).box("edge", -1.55, 10.6, 1.55, 13.7, .4, 45).box("trim", -.4, -2.6, .4, 9.8, .85)
    elif t == "refractory":
        s.box("grip", -.95, -10.6, .95, -5.2, .95).box("metal", -1.3, -12, 1.3, -10.5, 1.3).box("metal", -4, -5.4, 4, -4, 1.2).box("metal", -4.8, -5, -3.4, -1.8, .9, -22.5).box("metal", 3.4, -5, 4.8, -1.8, .9, 22.5).box("metal", -1.5, -4, 1.5, 11, .7).box("edge", -2.3, -3.4, -1.5, 10.4, .4).box("edge", 1.5, -3.4, 2.3, 10.4, .4).box("edge", -1.5, 9.9, 1.5, 12.9, .42, 45).box("edge", -.3, -3, .3, 10, .82)
        for k in range(4): s.box("metal", -2.6, -1+k*3, -1.6, .2+k*3, .55).box("metal", 1.6, -1+k*3, 2.6, .2+k*3, .55)
    else: s.box("grip", -.8, -10.4, .8, -5.4, .8).box("metal", -1.0, -9, 1.0, -8.3, 1.0).box("trim", -1, -12.2, 1, -10.2, 1, 45).box("metal", -4.6, -5.2, 4.6, -4.2, .9).box("trim", -5.4, -5.6, -4.2, -2.6, .7, -22.5).box("trim", 4.2, -5.6, 5.4, -2.6, .7, 22.5).box("edge", -1.1, -5.8, 1.1, -3.6, 1.3, 45).box("metal", -1.9, -3, -.7, 10.6, .5).box("metal", .7, -3, 1.9, 10.6, .5).box("edge", -.4, -3.4, .4, 13.6, .45).box("edge", -2.4, -2.4, -1.9, 9.6, .28).box("edge", 1.9, -2.4, 2.4, 9.6, .28).box("metal", -1.35, 10.2, -.35, 12.4, .4, -22.5).box("metal", .35, 10.2, 1.35, 12.4, .4, 22.5)
    s.save(t+"_sword")
for t_ in ("titanium", "phobosite", "tungsten", "refractory", "solar"): pick(t_); axe(t_); shovel(t_); sword(t_)
s = Shape("bismuth"); s.box("grip", -.8, -10.4, .8, -5, .8).box("trim", -1.1, -11.6, 1.1, -10.3, 1.1).box("trim", -2.2, -5, 2.6, -4, 1.3).box("trim", 1.8, -10.6, 2.6, -4.6, .6).box("trim", .6, -11.2, 2.6, -10.4, .6)
x, y = 0, -4
for k, (a_, l_, w_) in enumerate(((0, 4.4, 2.6), (0, 3.6, 2.7), (-22.5, 0, 0), (0, 0, 0))): 
    if l_: s.box("metal", x-w_/2, y, x+w_/2, y+l_, .5).box("edge", x+w_/2, y, x+w_/2+.6, y+l_, .28); y += l_
s.box("metal", -1.5, 3.4, 1.1, 8.6, .48, 22.5, (0, 3.6)).box("edge", 1.1, 3.8, 1.8, 8.8, .28, 22.5, (0, 3.6)).box("metal", -3.6, 7.2, -1.2, 11.6, .44, 45, (-2.0, 8.2)).box("edge", -1.2, 7.4, -.5, 12.6, .26, 45, (-2.0, 8.2))
for k in range(4): s.box("trim", -1.7, -3+k*2.1, -1.2, -2.2+k*2.1, .6)
s.save("bismuth_sabre")
s = shaft(Shape("rhenium"), 9); s.box("metal", -5.4, 7.6, 5.4, 14, 3).box("edge", -7, 8.2, -5.4, 13.4, 2.5).box("edge", 5.4, 8.2, 7, 13.4, 2.5).box("trim", -5.6, 10.4, 5.6, 11.2, 3.2).box("metal", -1.6, 6.8, 1.6, 14.9, 3.4).box("trim", -.9, 10, .9, 11.8, 3.6, 45).box("metal", -4.4, 7.2, -3, 14.4, 3.2).box("metal", 3, 7.2, 4.4, 14.4, 3.2); s.save("rhenium_hammer")
print("tools3d ok")
