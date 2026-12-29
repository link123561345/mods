"""4.2.1: скафандры второго и третьего уровня со своей формой: модель и текстура из одного описания."""
import numpy as np, random, os
from PIL import Image
A = "src/main/resources/assets/pocketsun/"; W = 128
h2 = lambda s: np.array([int(s[k:k+2], 16) for k in (0, 2, 4)], float)
PAL = {
 "2": {"hull": ["6c6878", "8a8696", "a8a4b2", "c4c0cc", "dcdae4"], "plate": ["8c889c", "acaaba", "cccad6", "e4e2ec", "f8f6fc"], "dark": ["1c1a22", "2a2832", "3a3844", "504e5c", "6a6878"], "glow": ["8c2c80", "c04cb0", "f078d8", "ffa8ec", "ffe4fa"], "visor": ["4c1c54", "7c2c84", "b44cb4", "f090e0", "ffe0fa"], "tank": ["544c68", "766c90", "9c92b8", "c0b8d8", "e4e0f4"]},
 "3": {"hull": ["181c24", "262c36", "363e4a", "48525f", "5e6a78"], "plate": ["343c48", "4a5462", "627080", "8090a0", "a4b4c2"], "dark": ["0c0e12", "14171c", "1e2229", "2a3039", "3a424e"], "glow": ["a03808", "e06814", "ff9c30", "ffc868", "fff0b8"], "visor": ["6c3808", "b06814", "f0a428", "ffd468", "fff6c8"], "tank": ["3c2c24", "5c4030", "7c5a40", "a07c58", "c8a880"]}}
# материал, x, y, z, ширина, высота, глубина - в координатах части тела, y вниз
def both(cs): return cs, [(m, -x-w, y, z, w, h, d) for m, x, y, z, w, h, d in cs]
SUITS = {"2": {}, "3": {}}
s = SUITS["2"]
s["head"] = {"head": [("hull", -4.6, -8.7, -4.6, 9.2, 8.6, 9.2), ("dark", -4.0, -7.2, -5.0, 8, 5.6, .8), ("visor", -3.5, -6.8, -5.7, 7, 4.8, 1.2), ("plate", -5.6, -6.4, -1.8, 1.4, 4, 4.2), ("plate", 4.2, -6.4, -1.8, 1.4, 4, 4.2), ("glow", -5.9, -5.2, -.6, .6, 1.6, 1.8), ("glow", 5.3, -5.2, -.6, .6, 1.6, 1.8),
             ("plate", -1.4, -9.8, -3.6, 2.8, 1.4, 7.6), ("glow", -.6, -10.6, -1.6, 1.2, 1.2, 3.4), ("plate", -4.9, -1.0, -4.9, 9.8, 1.7, 9.8)]}
ra = [("hull", -3.5, -2.4, -2.5, 5, 12.4, 5), ("plate", -4.4, -3.3, -3.1, 5.4, 4.4, 6.2), ("glow", -4.7, -1.4, -1.0, .6, 1.4, 2), ("plate", -3.9, 5.6, -2.9, 5.8, 1.6, 5.8), ("dark", -3.7, 8.2, -2.7, 5.4, 2.2, 5.4)]; ra, la = both(ra)
s["chest"] = {"body": [("hull", -4.6, -.3, -2.6, 9.2, 12.5, 5.2), ("plate", -4.2, .5, -3.6, 8.4, 5.4, 1.3), ("glow", -1.0, 1.9, -4.1, 2, 2.4, .8), ("dark", -2.4, 6.6, -3.4, 4.8, 2.6, 1), ("glow", 1.0, 7.2, -3.7, .9, .9, .5), ("plate", -3.9, .2, 2.4, 7.8, 10, 2.6), ("tank", -3.5, 1.0, 4.7, 3.2, 8.2, 2.4), ("tank", .3, 1.0, 4.7, 3.2, 8.2, 2.4), ("dark", -3.7, 3.2, 4.6, 7.4, .9, 2.8), ("dark", 3.4, -4.6, 3.2, .6, 6, .6), ("glow", 3.2, -5.4, 3.0, 1, 1, 1)], "right_arm": ra, "left_arm": la}
rl = [("hull", -2.4, -.2, -2.4, 4.8, 9.4, 4.8), ("plate", -2.0, 4.0, -3.4, 4, 3.4, 1.4), ("glow", -.6, 5.2, -3.7, 1.2, .9, .5), ("plate", -3.2, .8, -1.6, 1.1, 3.6, 3.2)]; rl, ll = both(rl)
s["legs"] = {"body": [("dark", -4.8, 10.0, -2.8, 9.6, 2.3, 5.6), ("plate", -1.4, 9.8, -3.3, 2.8, 2.7, .8)], "right_leg": rl, "left_leg": ll}
rf = [("plate", -2.7, 7.0, -2.7, 5.4, 4.6, 5.4), ("dark", -2.9, 11.2, -3.6, 5.8, 1.1, 6.8), ("hull", -2.4, 9.4, -3.8, 4.8, 2.2, 1.6), ("glow", -2.9, 8.2, -.8, .5, 1, 1.6)]; rf, lf = both(rf); s["feet"] = {"right_leg": rf, "left_leg": lf}
s = SUITS["3"]
s["head"] = {"head": [("hull", -4.8, -8.8, -4.6, 9.6, 8.8, 9.4), ("visor", -4.2, -7.0, -5.3, 8.4, 4.4, 1), ("visor", -5.1, -6.6, -4.4, .6, 3.6, 3.6), ("visor", 4.5, -6.6, -4.4, .6, 3.6, 3.6), ("plate", -5.1, -9.3, -5.9, 10.2, 2.2, 4), ("glow", -3.6, -9.6, -5.4, 7.2, .5, .8), ("dark", -2.4, -2.5, -6.2, 4.8, 2.7, 2), ("glow", -1.4, -1.7, -6.5, 2.8, .7, .5),
             ("tank", -4.6, -2.3, -5.7, 2, 2, 2.6), ("tank", 2.6, -2.3, -5.7, 2, 2, 2.6), ("plate", -1.0, -10.8, -2.6, 2, 2.4, 8.2), ("glow", -.4, -11.2, -1.4, .8, .7, 6), ("plate", -5.8, -5.8, -.6, 1.3, 4.6, 4.8), ("plate", 4.5, -5.8, -.6, 1.3, 4.6, 4.8), ("dark", -5.1, -1.1, -5.0, 10.2, 1.9, 10)]}
ra = [("hull", -3.6, -2.4, -2.6, 5.2, 12.5, 5.2), ("plate", -5.0, -4.0, -3.5, 6, 3.4, 7), ("hull", -5.3, -1.0, -3.2, 3, 2.4, 6.4), ("glow", -5.2, -.9, -3.6, 5.6, .5, 7.2), ("plate", -4.2, 4.6, -3.1, 5, 4.2, 6.2), ("glow", -4.4, 5.6, -1.6, .5, 2, 3.2), ("dark", -3.8, 8.6, -2.8, 5.6, 2, 5.6)]; ra, la = both(ra)
s["chest"] = {"body": [("hull", -4.8, -.3, -2.7, 9.6, 12.5, 5.4), ("plate", -4.5, .2, -4.0, 9, 5.8, 1.8), ("glow", -3.4, 1.4, -4.3, 2.4, .7, .6), ("glow", 1.0, 1.4, -4.3, 2.4, .7, .6), ("visor", -1.2, 2.6, -4.5, 2.4, 2.4, .9), ("dark", -3.6, 6.3, -3.5, 7.2, 1.4, 1.2), ("dark", -3.0, 8.2, -3.4, 6, 1.3, 1), ("plate", -5.0, -2.4, 1.4, 10, 3.6, 2.2), ("hull", -4.2, .4, 2.5, 8.4, 10.6, 3.2)]
  +[c for x in (-4.0, -1.8, .4, 2.6) for c in (("plate", x, .8, 5.4, 1.4, 9.4, 2.8), ("glow", x+.4, 1.4, 8.0, .6, 8.2, .5))], "right_arm": ra, "left_arm": la}
rl = [("hull", -2.5, -.2, -2.5, 5, 9.4, 5), ("plate", -3.2, -.4, -3.1, 4.4, 4.2, 6.2), ("glow", -3.3, 3.6, -3.2, 4.5, .5, 6.4), ("plate", -2.2, 4.6, -3.8, 4.4, 3.4, 1.8), ("glow", -.5, 5.2, -4.1, 1, 2, .5)]; rl, ll = both(rl)
s["legs"] = {"body": [("dark", -5.0, 9.8, -3.0, 10, 2.5, 6), ("plate", -1.8, 9.4, -3.7, 3.6, 3.8, 1), ("glow", -.7, 10.4, -3.9, 1.4, 1.2, .4)], "right_leg": rl, "left_leg": ll}
rf = [("plate", -2.9, 6.8, -2.9, 5.8, 4.8, 5.8), ("dark", -3.1, 11.0, -4.2, 6.2, 1.4, 7.8), ("hull", -2.6, 8.8, -4.4, 5.2, 2.6, 2), ("glow", -2.6, 10.9, -4.5, 5.2, .5, .5), ("tank", -1.5, 7.8, 2.6, 3, 3.4, 1.6), ("glow", -1.0, 11.0, 2.9, 2, .8, 1.2)]; rf, lf = both(rf); s["feet"] = {"right_leg": rf, "left_leg": lf}
# реактивный ранец: две капсулы по бокам от ранца жизнеобеспечения, чтобы подходил к любому скафандру
PAL["4"] = {**PAL["2"], "plate": ["7a2c14", "a8401c", "d05a28", "ec8044", "ffb078"], "hull": ["5a5864", "7c7a88", "9c9aa8", "bcbac8", "dcdae4"], "glow": ["a03808", "e06814", "ff9c30", "ffc868", "fff0b8"], "visor": ["0c1218", "141c26", "1c2834", "283846", "3c5064"], "tank": ["2a2c34", "42444e", "5c5e6a", "7c7e8c", "a4a6b4"]}
pod = [("plate", 4.4, .6, 2.9, 3.8, 9.6, 3.8), ("hull", 4.9, -.8, 3.4, 2.8, 1.6, 2.8), ("glow", 5.7, -1.5, 4.2, 1.2, .8, 1.2), ("dark", 4.2, 3.0, 2.7, 4.2, .7, 4.2), ("dark", 4.2, 8.4, 2.7, 4.2, .7, 4.2), ("hull", 5.0, 10.1, 3.5, 2.6, 1.2, 2.6),
       ("tank", 4.5, 11.1, 3.0, 3.6, 2.5, 3.6), ("visor", 5.55, 1.5, 6.6, 1.5, 8.0, .4), ("plate", 8.1, 3.8, 4.2, 1.7, 4.8, 1.2)]; pod, pod_ = both(pod)
SUITS["4"] = {"pack": {"body": pod+pod_+[("dark", -4.6, 2.2, 2.6, 9.2, 1.6, 1.2), ("dark", -4.6, 7.4, 2.6, 9.2, 1.4, 1.2), ("hull", -2.4, 1.6, 2.2, 4.8, 7.6, 2), ("glow", -1, 3, 4.1, 2, 1, .3)]}}
# шестой уровень: гладкая кольцевая керамика, золотые жилы крония, вокруг ворота кольцо, как у Сатурна
PAL["6"] = {"hull": ["6c6a70", "94929a", "bab8be", "d8d6d8", "eeece8"], "plate": ["a8a4a4", "cac6c2", "e4e0da", "f4f2ec", "ffffff"], "dark": ["14141c", "20202a", "2e2e3a", "40404e", "565666"], "glow": ["a8741c", "e0a838", "ffd25a", "ffe89c", "fffbe0"], "visor": ["1c1408", "50380c", "a07820", "e8c050", "fff4c0"], "tank": ["2c5c74", "4c90ac", "7cc4d8", "b4ecf4", "f0ffff"], "gold": ["7c5c24", "ac8438", "d8b058", "f4d488", "fff0c4"]}
SUITS["6"] = {}; s = SUITS["6"]
_ring = [("gold", -7.4, -.9, -7.4, 14.8, .6, 1.8), ("gold", -7.4, -.9, 5.6, 14.8, .6, 1.8), ("gold", -7.4, -.9, -5.6, 1.8, .6, 11.2), ("gold", 5.6, -.9, -5.6, 1.8, .6, 11.2), ("glow", -8.3, -.8, -5.0, .5, .4, 10), ("glow", 7.8, -.8, -5.0, .5, .4, 10), ("glow", -5.0, -.8, -8.3, 10, .4, .5)]
s["head"] = {"head": [("plate", -4.7, -8.9, -4.7, 9.4, 8.8, 9.4), ("visor", -4.1, -7.4, -5.5, 8.2, 5.4, 1.2), ("visor", -5.0, -6.8, -4.6, .6, 4.2, 4.4), ("visor", 4.4, -6.8, -4.6, .6, 4.2, 4.4), ("hull", -4.4, -9.6, -5.0, 8.8, 1.6, 8.6), ("gold", -.7, -10.3, -4.8, 1.4, 1.2, 9.6), ("glow", -.4, -10.6, -3.4, .8, .5, 6.4), ("hull", -3.0, -2.0, -5.9, 6, 1.6, 1.4), ("glow", -1.4, -1.5, -6.1, 2.8, .5, .4), ("gold", -5.6, -5.4, .4, 1.1, 3, 3), ("gold", 4.5, -5.4, .4, 1.1, 3, 3)]}
ra = [("hull", -3.5, -2.3, -2.5, 5, 12.3, 5), ("plate", -4.8, -3.6, -3.4, 5.8, 3.6, 6.8), ("gold", -5.0, -.4, -3.5, 6, .7, 7), ("plate", -4.0, 4.2, -3.0, 4.8, 4.4, 6), ("glow", -4.2, 5.2, -.5, .4, 2.6, 1), ("dark", -3.7, 9.0, -2.7, 5.4, 1.8, 5.4)]; ra, la = both(ra)
s["chest"] = {"body": _ring+[("hull", -4.7, -.2, -2.6, 9.4, 12.4, 5.2), ("plate", -4.4, .6, -3.8, 8.8, 5.6, 1.6), ("gold", -1.8, 1.4, -4.2, 3.6, 3.6, .7), ("glow", -1.1, 2.1, -4.6, 2.2, 2.2, .6), ("dark", -3.4, 6.8, -3.3, 6.8, 3.4, .9), ("glow", -2.6, 7.6, -3.6, 1, 1.6, .4), ("glow", 1.6, 7.6, -3.6, 1, 1.6, .4), ("plate", -4.2, .4, 2.6, 8.4, 9.6, 2.4), ("tank", -3.7, 1.2, 4.8, 2.4, 8.4, 2.4), ("tank", 1.3, 1.2, 4.8, 2.4, 8.4, 2.4), ("gold", -4.0, 3.8, 4.6, 8, .9, 2.9), ("glow", -.5, 1.6, 5.0, 1, 7.4, .6)], "right_arm": ra, "left_arm": la}
rl = [("hull", -2.4, -.2, -2.4, 4.8, 9.4, 4.8), ("plate", -3.0, -.3, -2.9, 4.2, 4.4, 5.8), ("gold", -3.1, 3.8, -3.0, 4.4, .6, 6), ("plate", -2.1, 4.8, -3.5, 4.2, 3.2, 1.6), ("glow", -.5, 5.5, -3.7, 1, 1.6, .4)]; rl, ll = both(rl)
s["legs"] = {"body": [("dark", -4.9, 9.9, -2.9, 9.8, 2.4, 5.8), ("gold", -1.5, 9.7, -3.5, 3, 3, .9), ("glow", -.6, 10.6, -3.7, 1.2, 1.1, .4)], "right_leg": rl, "left_leg": ll}
rf = [("plate", -2.8, 6.9, -2.8, 5.6, 4.7, 5.6), ("gold", -2.9, 8.8, -2.9, 5.8, .6, 5.8), ("dark", -3.0, 11.1, -4.0, 6, 1.3, 7.4), ("hull", -2.5, 9.2, -4.2, 5, 2.2, 1.8), ("glow", -2.5, 11.0, -4.3, 5, .4, .4)]; rf, lf = both(rf); s["feet"] = {"right_leg": rf, "left_leg": lf}
def face(p, m, w, h, side, rr):
    P = p[m]; f = np.zeros((h, w, 3)); sh = {"up": 1, "down": -1}.get(side, 0)
    for y in range(h):
        for x in range(w):
            k = 2+sh
            if m == "visor": k = 1+int(2.6*(1-y/max(1, h-1)))+(1 if (x+y) % max(5, w) == 2 else 0)
            elif m == "glow": k = 2+(1 if (y == h//2 or x == w//2) else 0)
            else:
                if y == 0 or x == 0: k += 1
                elif y == h-1 or x == w-1: k -= 1
                elif rr.random() < .10: k += rr.choice((-1, 1))
            f[y, x] = h2(P[max(0, min(4, k))])
    if m in ("hull", "plate") and w > 5 and h > 4: f[1, 1] = f[1, -2] = f[-2, 1] = f[-2, -2] = h2(P[0]); f[h//2, 1:-1] *= .84
    if m == "tank" and h > 4: f[1] = f[-2] = h2(p["glow"][2])
    return f
F = lambda v: ("%.3f" % v).rstrip("0").rstrip(".")+"f"
PIV = {"head": (0, 0, 0), "body": (0, 0, 0), "right_arm": (-5, 2, 0), "left_arm": (5, 2, 0), "right_leg": (-1.9, 12, 0), "left_leg": (1.9, 12, 0)}
java = ["package dev.holyalt.pocketsun.client.mars;", "", "import net.minecraft.client.model.geom.PartPose;", "import net.minecraft.client.model.geom.builders.CubeDeformation;", "import net.minecraft.client.model.geom.builders.CubeListBuilder;", "import net.minecraft.client.model.geom.builders.LayerDefinition;", "import net.minecraft.client.model.geom.builders.MeshDefinition;", "import net.minecraft.client.model.geom.builders.PartDefinition;", "", "/** Создано tools/gen_suits.py: форма и текстуры скафандров описаны там. */", "final class SuitShapes {"]
GEOM = {}
for tier, slots in SUITS.items():
    rr = random.Random(tier); tex = np.zeros((W, W, 4), "uint8"); keys = {}
    dims = lambda c: (max(1, round(c[4])), max(1, round(c[5])), max(1, round(c[6])))
    for ps in slots.values():
        for cs in ps.values():
            for c in cs: keys.setdefault((c[0],)+dims(c), None)
    x = y = row = 0
    for k in sorted(keys, key=lambda k: -(k[2]+k[3])):
        m, w, h, d = k; nw, nh = 2*(w+d), h+d
        if x+nw > W: x = 0; y += row; row = 0
        assert y+nh <= W, (tier, k, y+nh); keys[k] = (x, y); row = max(row, nh)
        for nm, u, v, fw, fh in (("up", x+d, y, w, d), ("down", x+d+w, y, w, d), ("right", x, y+d, d, h), ("front", x+d, y+d, w, h), ("left", x+d+w, y+d, d, h), ("back", x+2*d+w, y+d, w, h)):
            tex[v:v+fh, u:u+fw, :3] = np.clip(face(PAL[tier], m, fw, fh, nm, rr), 0, 255); tex[v:v+fh, u:u+fw, 3] = 255
        x += nw
    name = {"2": "phobosite_suit", "3": "refractory_suit", "4": "jetpack", "6": "kronian_suit"}[tier]
    for l in (1, 2): Image.fromarray(tex).save(A+f"textures/models/armor/{name}{'' if tier == '4' else f'_layer_{l}'}.png")
    GEOM[tier] = (tex, [])
    for slot, ps in slots.items():
        java += ["", f"    static LayerDefinition {slot}{tier}() {{", "        MeshDefinition mesh = new MeshDefinition();", "        PartDefinition root = mesh.getRoot();"]
        for part in ("head", "hat", "body", "right_arm", "left_arm", "right_leg", "left_leg"):
            b = "CubeListBuilder.create()"
            for c in ps.get(part, []):
                u, v = keys[(c[0],)+dims(c)]; w, h, d = dims(c); gx, gy, gz = (c[4]-w)/2, (c[5]-h)/2, (c[6]-d)/2
                b += f"\n                .texOffs({u}, {v}).addBox({F(c[1]+gx)}, {F(c[2]+gy)}, {F(c[3]+gz)}, {w}, {h}, {d}, new CubeDeformation({F(gx)}, {F(gy)}, {F(gz)}))"; GEOM[tier][1].append((PIV[part], c, (u, v, w, h, d)))
            p = PIV.get(part, (0, 0, 0)); java.append(f'        root.addOrReplaceChild("{part}", {b}, PartPose.offset({F(p[0])}, {F(p[1])}, {F(p[2])}));')
        java += [f"        return LayerDefinition.create(mesh, {W}, {W});", "    }"]
open("src/main/java/dev/holyalt/pocketsun/client/mars/SuitShapes.java", "w").write("\n".join(java)+"\n}\n")
print("suits ok")
