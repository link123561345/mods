"""Данные и текстуры Марса: блоки, предметы, рецепты, генерация мира. Запуск из корня проекта."""
import json, os, shutil
import numpy as np
from PIL import Image

NS = "pocketsun"
R = "src/main/resources/"
A, D = R + f"assets/{NS}/", R + f"data/{NS}/"

def dump(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(obj, open(path, "w"), indent=1, ensure_ascii=False)

def i(n): return n if ":" in n else f"{NS}:{n}"

# ====================================================================== текстуры
rng = np.random.default_rng(2)
def rgb(h): return np.array([int(h[k:k+2], 16) for k in (0, 2, 4)], float)

def tnoise(n, seed, size=16):
    """Бесшовный шум с n ячейками на сторону."""
    g = np.random.default_rng(seed).random((n, n)); out = np.zeros((size, size))
    for y in range(size):
        for x in range(size):
            u, v = x*n/size, y*n/size; a, b = int(u), int(v); f, h = u-a, v-b
            f, h = f*f*(3-2*f), h*h*(3-2*h)
            out[y, x] = (g[b%n, a%n]*(1-f)+g[b%n, (a+1)%n]*f)*(1-h)+(g[(b+1)%n, a%n]*(1-f)+g[(b+1)%n, (a+1)%n]*f)*h
    return out

def ramp(v, cols):
    cols = [rgb(c) for c in cols]
    k = np.clip((v*len(cols)).astype(int), 0, len(cols)-1)
    return np.array(cols)[k]

def save(kind, name, arr, alpha=None):
    os.makedirs(A + f"textures/{kind}", exist_ok=True)
    arr = np.clip(arr, 0, 255).astype("uint8")
    if alpha is not None: arr = np.dstack([arr, (alpha*255).astype("uint8")])
    Image.fromarray(arr).save(A + f"textures/{kind}/{name}.png")

def rough(cols, seed, a=.45, b=.3, c=.25):
    v = a*tnoise(4, seed) + b*tnoise(8, seed+1) + c*np.random.default_rng(seed+2).random((16, 16))
    v = (v - v.min())/(v.max() - v.min())
    return ramp(v*.999, cols)

STONE = ["6b3423", "7b3e29", "884730", "935037", "9d5a40"]
REG = ["8f4322", "a24e28", "b05a2f", "bb6636", "c57442"]
SAND = ["b8683a", "c47544", "cd824e", "d58d59", "dc9966"]
OCHRE = ["a8703a", "b67d43", "c28a4d", "cc9759", "d6a567"]
PALE = ["b69a82", "c2a78f", "ccb39c", "d5bea8", "decab6"]
BASALT = ["241d1f", "2e2527", "382d2f", "423638", "4c3f40"]
SALT = ["c9b8ae", "d8cac1", "e4d9d1", "eee5de", "f7f1ec"]
ICE = ["86a9bd", "9abccd", "aecddb", "c4dde7", "dcedf3"]
METAL = ["8b929c", "9aa2ac", "aab1ba", "b9c0c8", "c8ced5"]
OLD = ["2c3534", "36423f", "414f4b", "4c5c57", "586a63"]

tex = {}
tex["mars_regolith"] = rough(REG, 10)
tex["mars_sand"] = rough(SAND, 20, .3, .2, .5)
s = rough(STONE, 30)
for y in range(16):          # слоистость
    if y % 5 == 2: s[y] *= .88
tex["mars_stone"] = s
def layered(cols, seed):
    v = .5*tnoise(8, seed) + .2*np.random.default_rng(seed).random((16, 16)) + .3*(np.sin(np.arange(16)*2*np.pi/8 + 1)*.5+.5)[:, None]
    return ramp(np.clip(v, 0, .999), cols)
tex["ochre_stone"] = layered(OCHRE, 41)
tex["pale_stone"] = layered(PALE, 43)
b = rough(BASALT, 50)
for x, y in ((3, 4), (10, 2), (6, 11), (13, 9), (1, 13), (8, 7)): b[y, x] = rgb("171213"); b[(y+1) % 16, x] = rgb("5a4b4c")
tex["mars_basalt"] = b
sc = rough(SALT, 60)
cr = tnoise(4, 61); cr2 = np.abs(cr - .5) < .035; sc[cr2] = rgb("b39e92"); tex["salt_crust"] = sc
ic = rough(ICE, 70, .7, .2, .1); d_ = np.abs(tnoise(3, 72) - .5) < .025; ic[d_] = rgb("f2fbff"); tex["mars_ice"] = ic

# булыжник и кирпичи
def cells(cols, seed, gap):
    r = np.random.default_rng(seed); pts = r.random((9, 2))*16; out = np.zeros((16, 16, 3)); base = rough(cols, seed+5)
    for y in range(16):
        for x in range(16):
            d = sorted((min(abs(x-p[0]), 16-abs(x-p[0]))**2 + min(abs(y-p[1]), 16-abs(y-p[1]))**2, k) for k, p in enumerate(pts))
            e = d[1][0]**.5 - d[0][0]**.5
            out[y, x] = rgb(gap) if e < .9 else base[y, x]*(.86 + .05*(d[0][1] % 6))*(1.1 if e > 3 else 1)
    return out
tex["mars_cobblestone"] = cells(STONE, 80, "4b2318")
def bricks(cols, seed, gap, light):
    o = rough(cols, seed)
    for y in range(16):
        for x in range(16):
            xx = (x + (8 if (y//8) % 2 else 0)) % 16
            if y % 8 == 7 or xx % 16 == 15: o[y, x] = rgb(gap)
            elif y % 8 == 0 or xx % 16 == 0: o[y, x] *= light
    return o
tex["mars_bricks"] = bricks(STONE, 90, "4b2318", 1.14)
p = rough(STONE, 95, .6, .3, .1); p[0] *= 1.18; p[:, 0] *= 1.12; p[15] *= .75; p[:, 15] *= .8; tex["polished_mars_stone"] = p

def ore(base, cols, seed, n=7):
    o = tex[base].copy(); r = np.random.default_rng(seed); c = [rgb(k) for k in cols]
    for _ in range(n):
        x, y = r.integers(1, 14, 2)
        shape = [(0, 0), (1, 0), (0, 1), (1, 1)][:int(r.integers(2, 5))] + ([(2, 1)] if r.random() < .4 else [])
        for k, (dx, dy) in enumerate(shape): o[(y+dy) % 16, (x+dx) % 16] = c[min(k, len(c)-1)] if k else c[0]
        o[(y+2) % 16, x] *= .72
    return o
tex["hematite_ore"] = ore("mars_stone", ["f0c8a0", "d8a078", "b8785a"], 101)
tex["mars_copper_ore"] = ore("mars_stone", ["f0935c", "5fc4a0", "3f9c80"], 102)
tex["titanium_ore"] = ore("mars_stone", ["f4f8ff", "c2cfe0", "8c9db4"], 103)
tex["sulfur_ore"] = ore("mars_basalt", ["fff27a", "ecd13c", "b8981f"], 104)
tex["cinnabar_ore"] = ore("mars_stone", ["ff5a4c", "e01c1c", "9c0f14"], 105)
tex["impact_diamond_ore"] = ore("mars_stone", ["e6ffff", "7ceff0", "33bcc4"], 106, 6)
tex["helium_ore"] = ore("mars_basalt", ["f0e0ff", "b48cff", "7a4be0"], 107, 6)

def plate(cols, seed, rivet="6c737d"):
    o = rough(cols, seed, .7, .2, .1); o[0] *= 1.1; o[:, 0] *= 1.07; o[15] *= .72; o[:, 15] *= .78; o[8] *= .86; o[9] *= 1.05
    for x in (2, 13):
        for y in (2, 6, 11, 13): o[y, x] = rgb(rivet)
    return o
tex["titanium_block"] = plate(["b8c4d4", "c5d0de", "d2dce8", "dfe7f0", "ecf2f8"], 110, "93a2b6")
h_ = plate(METAL, 111); h_[13:15, 3:13] = rgb("c8502c"); tex["hull_plating"] = h_
tex["ancient_metal"] = plate(OLD, 112, "1d2524")
at = rough(OLD, 113, .6, .3, .1)*.8
for k in range(16): at[k, 0] = at[k, 8] = at[0, k] = at[8, k] = rgb("1a2221")
tex["ancient_tile"] = at
al = tex["ancient_metal"].copy(); al[5:11, 5:11] = rgb("6fe0c4"); al[6:10, 6:10] = rgb("b8fff0"); tex["ancient_lamp"] = al
hl = tex["hull_plating"].copy(); hl[4:12, 3:13] = rgb("ffe9b8"); hl[5:11, 4:12] = rgb("fffaf0"); tex["hull_light"] = hl
fc = rough(["140f10", "1f1716", "2b1e1b", "3a2620", "4a2e23"], 120); m = np.abs(tnoise(4, 122)-.5) < .04; fc[m] = rgb("e2611c"); tex["fusion_crust"] = fc

# механизмы
def panel(lights, screen=None, seed=130):
    o = plate(METAL, seed)
    if screen:
        o[2:9, 3:13] = rgb("101820")
        for (x, y, c) in screen: o[y, x] = rgb(c)
    for x, y, c in lights: o[y, x] = rgb(c)
    return o
tex["oxygen_generator_side"] = panel([(12, 11, "58ff8c")])
v = tex["oxygen_generator_side"]
for y in range(3, 9): v[y, 3:13] = rgb("2c343c") if y % 2 else rgb("59636e")
tex["oxygen_generator_top"] = plate(METAL, 131); q = tex["oxygen_generator_top"]
for y in range(16):
    for x in range(16):
        r_ = np.hypot(x-7.5, y-7.5)
        if r_ < 5.6: q[y, x] = rgb("20272e") if int(np.arctan2(y-7.5, x-7.5)*4/np.pi+8) % 2 or r_ < 1.6 else rgb("6fd4ff")
wave = [(4+k, int(5.5+2*np.sin(k*1.1)), "58ff8c") for k in range(8)]
tex["rocket_console_front"] = panel([(4, 11, "ff5050"), (6, 11, "ffd050"), (8, 11, "58ff8c"), (10, 11, "6fd4ff")], wave, 132)
tex["rocket_console_side"] = plate(METAL, 133)
hs = plate(METAL, 134); hs[3:8, 2:14] = rgb("2e1f16"); tex["hydroponic_side"] = hs
ht = rough(["3a2416", "472d1c", "543723", "61412b", "6e4c34"], 135); ht[[0, 15]] = rgb("aab1ba"); ht[:, [0, 15]] = rgb("aab1ba"); ht[[4, 11], 1:15] = rgb("3f7fc0"); tex["hydroponic_top"] = ht
sv = rough(BASALT, 136)
for y in range(16):
    for x in range(16):
        r_ = np.hypot(x-7.5, y-7.5) + tnoise(4, 137)[y, x]*2
        if r_ < 4: sv[y, x] = rgb("1a0f08")
        elif r_ < 6.6: sv[y, x] = rgb("e8cc3a")*(.75+.35*rng.random())
tex["sulfur_vent_top"] = sv
ds = np.array(Image.open(A + "textures/block/pocket_sun.png").convert("RGB").crop((0, 0, 16, 16)), float).mean(2)
ds = (ds-ds.min())/(ds.max()-ds.min()); tex["dormant_sun"] = ramp(ds*.999, ["0b1016", "16212c", "223444", "31506a", "4d7c9c", "9fe0f4"])

for n, t in tex.items(): save("block", n, t)
g = np.zeros((16, 16, 3)); al_ = np.zeros((16, 16)); g[:] = rgb("bfe4ff")
al_[[0, 15]] = 1; al_[:, [0, 15]] = 1; g[[0, 15]] = rgb("9aa2ac"); g[:, [0, 15]] = rgb("8b929c")
for k in range(4): al_[3+k, 6-k] = .55; al_[9+k, 12-k] = .55
save("block", "hull_glass", g, al_)
lv = .5*tnoise(8, 140) + .5*tnoise(4, 141); la = (lv > .46).astype(float)
save("block", "mars_lichen", ramp(np.clip((lv-.4)*2.4, 0, .999), ["2f6f5a", "3f9470", "5cbf86", "9af0b0"]), la)
cg = np.zeros((16, 16, 3)); ca = np.zeros((16, 16))
for x0, h0, w0 in ((8, 14, 2), (4, 8, 1), (12, 10, 1), (6, 11, 1), (10, 6, 1)):
    for y in range(h0):
        half = w0 if y < h0-2 else 0
        for x in range(x0-half, x0+half+1):
            yy = 15-y
            if 0 <= x < 16: cg[yy, x] = rgb("7a4be0")*(1-y/h0) + rgb("f0dcff")*(y/h0); cg[yy, x] *= 1.15 if x < x0 else .9 if x > x0 else 1; ca[yy, x] = 1
save("block", "aurorite_crystal", cg, ca)
dt = plate(METAL, 150); db = plate(METAL, 151); dt[3:8, 4:12] = rgb("9fd6f4"); dt[3, 4:12] = rgb("d8f2ff"); db[7:9, 2:14] = rgb("e0a020"); db[7:9, 3:14:3] = rgb("202020"); dt[13, 12] = rgb("58ff8c")
save("block", "airlock_door_top", dt); save("block", "airlock_door_bottom", db)

# предметы: рисунок символами
PAL = {".": None, "k": "1c1e24", "d": "4a515c", "m": "8b929c", "l": "b9c0c8", "w": "eef2f6", "r": "c8502c", "R": "7c2c18", "o": "f0a040", "y": "ffe070", "b": "3f7fc0",
       "c": "9fe0ff", "g": "58ff8c", "G": "2f8f58", "p": "b48cff", "P": "7a4be0", "t": "c2cfe0", "T": "8c9db4", "s": "7a5a38", "S": "4c361f", "a": "6fe0c4", "A": "36786a", "Y": "b8981f"}
def sprite(name, rows):
    rows = [r.ljust(16, ".")[:16] for r in rows]; rows = ["."*16]*((16-len(rows))//2) + rows; rows += ["."*16]*(16-len(rows))
    arr = np.zeros((16, 16, 3)); al = np.zeros((16, 16))
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if PAL[c]: arr[y, x] = rgb(PAL[c]); al[y, x] = 1
    save("item", name, arr, al)
sprite("raw_titanium", ["", "......TTT", "....TTttwT", "...TttwttTT", "..TtwwttTtT", "..TttttTTtwT", "..TTtTttttTT", "...TttttwtT", "....TTtttT", "......TTT"])
sprite("titanium_ingot", ["", ".........TTT", "......TTTwwtT", "...TTTwwwtttT", "..TwwwttttttT", "..TttttttTTTk", "..TtttTTTkkk", "..TTTTkkk", "...kkk"])
sprite("sulfur", ["", "......YY", ".....YyyY.YY", "....YywyYYyyY", "...YyyyyYyyyY", "..YyyoyyyYyoY", "..YyoyyoyyyY", "...YYYyyyYYY", "......YYY"])
sprite("helium_crystal", ["", ".......PP", "......PppP", "......PwpP", ".....PpwpP", ".....PwppP", "....PpwppP", "....PwpppP", "....PppPPP", ".....PPPP", "......PP"])
sprite("star_shard", ["", "........o", "........o", ".......oyo", ".......oyo", "...oooowwwoooo", "....oyywwwyyo", ".....oywwwyo", ".....oywywyo", "....oyyo.oyyo", "....oo.....oo"])
sprite("oxygen_canister", ["......kk", ".....kmmk", "......kk", "....kkkkkk", "...kwlllmdk", "...kwbbbmdk", "...kwbcbmdk", "...kwbbbmdk", "...kwlllmdk", "...kwlllmdk", "...kwlllmdk", "...kmmmmddk", "....kkkkkk"])
sprite("signal_scanner", [".........k", ".........k", ".......kkk", "...kkkkkkkkk", "...kAAAAAAdk", "...kAaAAAAdk", "...kAAaaAAdk", "...kAAAAaAdk", "...kAAAAAAdk", "...kmrmgmmdk", "...kmmmmmmdk", "...kkkkkkkkk"])
sprite("martian_tablet", ["...kkkkkkkkk", "..kAAAAAAAAAk", "..kAaaAaAaaAk", "..kAAAAAAAAAk", "..kAaAaaaAaAk", "..kAAAAAAAAAk", "..kAaaaAaaAAk", "..kAAAAAAAAAk", "..kAaAaaAaaAk", "..kAAAAAAAAk", "...kkkkkkkk"])
sprite("navigation_core", ["......kkkk", "....kkAAAAkk", "...kAAaaaaAAk", "...kAawwccaAk", "..kAaawyycaaAk", "..kAaccyycaaAk", "...kAaccccaAk", "...kAAaaaaAAk", "....kkAAAAkk", "......kkkk"])
sprite("spacesuit_helmet", ["", "....kkkkkkkk", "...kwwwwwwllk", "..kwwkkkkkklmk", "..kwkoooooykmk", "..kwkoRRooykmk", "..kwkoRoooykmk", "..kwkooooookmk", "..kwwkkkkkklmk", "...klllllllmk", "....kkkkkkkk"])
sprite("spacesuit_chestplate", ["..kkkk....kkkk", ".kwwwwkkkkwwlk", ".kwwwwwwwwwllk", ".kkwwrwwwwllkk", "...kwrwwggllk", "...kwwwwbblmk", "...kwwwwwllmk", "...kwwwwwllmk", "...kddddddddk", "...kwwwwlllmk", "....kkkkkkkk"])
sprite("spacesuit_leggings", ["...kkkkkkkkk", "...kddddddddk", "...kwwwwwllmk", "...kwwwkwllmk", "...kwwk.kllmk", "...krrk.krrRk", "...kwwk.kllmk", "...kwwk.kllmk", "...kwwk.kllmk", "...kkkk.kkkkk"])
sprite("spacesuit_boots", ["", "...kkkk.kkkk", "...kwlk.kwlk", "...kwlk.kwlk", "...krrk.krrk", "..kwwlk.kwwlk", ".kwwllk.kwwllk", ".kddddk.kddddk", "..kkkk...kkkk"])
sprite("airlock_door", ["....kkkkkkk", "....kmllllk", "....kmcccmk", "....kmcccmk", "....kmcccmk", "....kmllllk", "....kmlllgk", "....kmoyoyk", "....kmyoyok", "....kmllllk", "....kmllllk", "....kmllllk", "....kkkkkkk"])
tool = {"pickaxe": ["", "....kkkkkk", "...kwttttTk", "....kkkkttTk", ".......ksktTk", "......ksSkktTk", ".....ksSk.kktk", "....ksSk...ktk", "...ksSk....ktk", "..ksSk......k", "..kSk", "...k"],
 "axe": ["", ".......kkk", "......kwttk", ".....kwttttk", ".....kttttsk", "......kttssSk", ".......kssSkk", "......ksSkk", ".....ksSk", "....ksSk", "...ksSk", "..ksSk", "...kk"],
 "shovel": ["", "..........kkk", ".........kwttk", "........kwtttk", "........ktttTk", ".........kttk", "........kskk", ".......ksSk", "......ksSk", ".....ksSk", "....ksSk", "...ksSk", "....kk"],
 "sword": [".............kk", "............kwtk", "...........kwttk", "..........kwttk", ".........kwttk", "........kwttk", ".......kwttk", "..kk..kwttk", "..kTkkwttk", "...kTTttk", "....kTTk", "...ksSkTk", "..ksSk.kk", "..kkk"]}
for n, r_ in tool.items(): sprite("titanium_"+n, r_)
def egg(name, a, b_):
    arr = np.zeros((16, 16, 3)); al = np.zeros((16, 16)); r = np.random.default_rng(len(name))
    for y in range(16):
        for x in range(16):
            w = 5.2 - max(0, (7-y))*.35
            e = ((x-7.5)/w)**2 + ((y-8.5)/6.6)**2
            if e < 1: al[y, x] = 1; arr[y, x] = rgb(b_ if r.random() < .22 else a)*(1.12 if x+y < 13 else .85 if x+y > 19 else 1)*(1 if e < .78 else .7)
    save("item", name, arr, al)
egg("dust_crawler_spawn_egg", "a24e28", "3a1a10"); egg("sentinel_spawn_egg", "414f4b", "6fe0c4")

# мобы и броня
def skin(path, w, h, cols, seed, paint):
    r = np.random.default_rng(seed); arr = np.zeros((h, w, 4)); c = [rgb(k) for k in cols]
    for y in range(h):
        for x in range(w): arr[y, x, :3] = c[int(r.integers(len(c)))]; arr[y, x, 3] = 255
    paint(arr); os.makedirs(os.path.dirname(A+path), exist_ok=True); Image.fromarray(np.clip(arr, 0, 255).astype("uint8")).save(A+path)
def box(arr, u, v, dx, dy, dz, f):
    """Грани прямоугольника в развёртке Minecraft: верх, низ, правая, передняя, левая, задняя."""
    for nm, x, y, w, h in (("up", u+dz, v, dx, dz), ("down", u+dz+dx, v, dx, dz), ("right", u, v+dz, dz, dy), ("front", u+dz, v+dz, dx, dy), ("left", u+dz+dx, v+dz, dz, dy), ("back", u+2*dz+dx, v+dz, dx, dy)):
        f(nm, arr[y:y+h, x:x+w], w, h)
def crawler(a):
    for y in range(32):
        for x in range(64):
            if (x//2 + y//2) % 5 == 0: a[y, x, :3] = rgb("5c2a18")
    def head(nm, t, w, h):
        if nm == "front":
            for x, y in ((1, 2), (6, 2), (2, 4), (5, 4), (3, 3), (4, 3)): t[y, x, :3] = rgb("8ff5ff")
            t[6:8, 2:6, :3] = rgb("2a120b")
    box(a, 32, 4, 8, 8, 8, head)
    def body(nm, t, w, h):
        if nm in ("up", "back"): t[::3, :, :3] = rgb("d58d59")
    box(a, 0, 12, 10, 8, 12, body)
skin("textures/entity/dust_crawler.png", 64, 32, ["7b3420", "8a3e26", "964a2c", "6b2c1a"], 5, crawler)
def sentinel(a):
    a[32:, :, 3] = 0; a[0:16, 32:, 3] = 0
    def edges(nm, t, w, h): t[0, :, :3] *= 1.35; t[-1, :, :3] *= .6; t[:, 0, :3] *= .8
    for u, v, dx, dy, dz in ((0, 0, 8, 8, 8), (16, 16, 8, 12, 4), (40, 16, 4, 12, 4), (0, 16, 4, 12, 4)): box(a, u, v, dx, dy, dz, edges)
    def head(nm, t, w, h):
        if nm == "front": t[3:5, 1:7, :3] = rgb("6fe0c4"); t[3, 3:5, :3] = rgb("e0fff8"); t[6, 2:6, :3] = rgb("18201f")
    box(a, 0, 0, 8, 8, 8, head)
    def chest(nm, t, w, h):
        if nm == "front": t[3:7, 3:5, :3] = rgb("6fe0c4"); t[8, 1:7, :3] = rgb("18201f")
    box(a, 16, 16, 8, 12, 4, chest)
    # левые конечности в формате 64x64
    a[48:64, 16:32] = a[16:32, 0:16]; a[48:64, 32:48] = a[16:32, 40:56]
skin("textures/entity/sentinel.png", 64, 64, OLD, 6, sentinel)
def suit(layer):
    def f(a):
        a[:, :, 3] = 0
        def fill(col, band=None, front=None):
            def g(nm, t, w, h):
                t[:, :, 3] = 255; t[:, :, :3] = rgb(col); t[-1, :, :3] *= .8; t[0, :, :3] *= .93
                if band: t[band[0]:band[1], :, :3] = rgb(band[2])
                if front and nm == "front": front(t)
            return g
        if layer == 1:
            def visor(t): t[2:7, 1:7, :3] = rgb("f0a040"); t[2:4, 1:3, :3] = rgb("ffe9b0"); t[6, 1:7, :3] = rgb("a85c20")
            def pack(t): t[3:6, 1:4, :3] = rgb("4a515c"); t[4, 2, :3] = rgb("58ff8c"); t[3:5, 5:7, :3] = rgb("c8502c")
            box(a, 0, 0, 8, 8, 8, fill("e4e8ec", None, visor))
            box(a, 16, 16, 8, 12, 4, fill("dfe4e9", (9, 11, "4a515c"), pack))
            box(a, 40, 16, 4, 12, 4, fill("dfe4e9", (3, 5, "c8502c")))
            def boots(nm, t, w, h):
                if nm in ("up",): return
                if nm == "down": t[:, :, 3] = 255; t[:, :, :3] = rgb("3a4048"); return
                t[7:, :, 3] = 255; t[7:, :, :3] = rgb("d5dbe1"); t[7:8, :, :3] = rgb("c8502c"); t[11:, :, :3] = rgb("3a4048")
            box(a, 0, 16, 4, 12, 4, boots)
        else:
            box(a, 16, 16, 8, 12, 4, fill("cfd6dc", (0, 7, "cfd6dc")))
            box(a, 0, 16, 4, 12, 4, fill("dfe4e9", (5, 7, "b9c0c8")))
    return f
for l in (1, 2): skin(f"textures/models/armor/spacesuit_layer_{l}.png", 64, 32, ["ffffff"], 1, suit(l))

# ====================================================================== блоки
simple = ["mars_regolith", "mars_sand", "mars_stone", "mars_cobblestone", "ochre_stone", "pale_stone", "mars_basalt", "salt_crust", "mars_ice", "mars_bricks", "polished_mars_stone",
          "hematite_ore", "mars_copper_ore", "titanium_ore", "sulfur_ore", "cinnabar_ore", "impact_diamond_ore", "helium_ore", "titanium_block", "hull_plating", "hull_glass", "hull_light",
          "ancient_metal", "ancient_tile", "ancient_lamp", "fusion_crust", "dormant_sun"]
def model(n, parent, t, rt=None):
    m = {"parent": "minecraft:block/"+parent, "textures": {k: i("block/"+v) if ":" not in v else v for k, v in t.items()}}
    if rt: m["render_type"] = "minecraft:"+rt
    dump(A+f"models/block/{n}.json", m)
def state(n, v): dump(A+f"blockstates/{n}.json", {"variants": v})
def item_block(n, m=None): dump(A+f"models/item/{n}.json", {"parent": i("block/"+(m or n))})
def item_flat(n, parent="generated", t=None): dump(A+f"models/item/{n}.json", {"parent": "minecraft:item/"+parent, "textures": {"layer0": i(t or "item/"+n)}})
for n in simple:
    model(n, "cube_all", {"all": n}, "translucent" if n == "hull_glass" else None)
    if n in ("mars_regolith", "mars_sand", "mars_stone", "salt_crust"): state(n, {"": [{"model": i("block/"+n), "y": y} for y in (0, 90, 180, 270)]})
    else: state(n, {"": {"model": i("block/"+n)}})
    item_block(n)
model("oxygen_generator", "cube_bottom_top", {"side": "oxygen_generator_side", "top": "oxygen_generator_top", "bottom": "rocket_console_side"}); state("oxygen_generator", {"": {"model": i("block/oxygen_generator")}}); item_block("oxygen_generator")
model("hydroponic_bed", "cube_bottom_top", {"side": "hydroponic_side", "top": "hydroponic_top", "bottom": "rocket_console_side"}); state("hydroponic_bed", {"": {"model": i("block/hydroponic_bed")}}); item_block("hydroponic_bed")
model("sulfur_vent", "cube_bottom_top", {"side": "mars_basalt", "top": "sulfur_vent_top", "bottom": "mars_basalt"}); state("sulfur_vent", {"": {"model": i("block/sulfur_vent")}}); item_block("sulfur_vent")
model("rocket_console", "orientable", {"side": "rocket_console_side", "top": "rocket_console_side", "front": "rocket_console_front"})
state("rocket_console", {f"facing={f}": {"model": i("block/rocket_console"), "y": y} for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}); item_block("rocket_console")
model("mars_lichen", "carpet", {"wool": "mars_lichen"}, "cutout"); state("mars_lichen", {"": [{"model": i("block/mars_lichen"), "y": y} for y in (0, 90, 180, 270)]}); item_flat("mars_lichen", t="block/mars_lichen")
model("aurorite_crystal", "cross", {"cross": "aurorite_crystal"}, "cutout"); item_flat("aurorite_crystal", t="block/aurorite_crystal")
state("aurorite_crystal", {f"facing={f}": {"model": i("block/aurorite_crystal"), **r} for f, r in {"up": {}, "down": {"x": 180}, "north": {"x": 90}, "south": {"x": 90, "y": 180}, "east": {"x": 90, "y": 90}, "west": {"x": 90, "y": 270}}.items()})
for base, t in (("mars_brick", "mars_bricks"), ("hull", "hull_plating")):
    T = {"bottom": t, "top": t, "side": t}
    for suf, par in (("_stairs", "stairs"), ("_stairs_inner", "inner_stairs"), ("_stairs_outer", "outer_stairs"), ("_slab", "slab"), ("_slab_top", "slab_top")): model(base+suf, par, T)
    state(base+"_slab", {"type=bottom": {"model": i(f"block/{base}_slab")}, "type=top": {"model": i(f"block/{base}_slab_top")}, "type=double": {"model": i("block/"+t)}})
    v = {}; ang = {"east": 0, "south": 90, "west": 180, "north": 270}
    for f, a0 in ang.items():
        for half in ("bottom", "top"):
            for sh in ("straight", "inner_left", "inner_right", "outer_left", "outer_right"):
                y = a0
                if half == "bottom" and sh.endswith("left"): y -= 90
                if half == "top" and sh.endswith("right"): y += 90
                e = {"model": i(f"block/{base}_stairs" + ("" if sh == "straight" else "_"+sh.split("_")[0]))}
                if half == "top": e["x"] = 180
                if y % 360: e["y"] = y % 360
                if len(e) > 1: e["uvlock"] = True
                v[f"facing={f},half={half},shape={sh}"] = e
    state(base+"_stairs", v); item_block(base+"_stairs"); item_block(base+"_slab")
for half in ("bottom", "top"):
    for hinge in ("left", "right"):
        for op in ("", "_open"): model(f"airlock_door_{half}_{hinge}{op}", f"door_{half}_{hinge}{op}", {"bottom": "airlock_door_bottom", "top": "airlock_door_top"}, "cutout")
v = {}
for f, a0 in {"east": 0, "south": 90, "west": 180, "north": 270}.items():
    for half, hm in (("lower", "bottom"), ("upper", "top")):
        for hinge in ("left", "right"):
            for op in (False, True):
                y = (a0 + ((90 if hinge == "left" else 270) if op else 0)) % 360
                e = {"model": i(f"block/airlock_door_{hm}_{hinge}" + ("_open" if op else ""))}
                if y: e["y"] = y
                v[f"facing={f},half={half},hinge={hinge},open={str(op).lower()}"] = e
state("airlock_door", v); item_flat("airlock_door")
flat = ["raw_titanium", "titanium_ingot", "sulfur", "helium_crystal", "star_shard", "oxygen_canister", "signal_scanner", "martian_tablet", "navigation_core", "spacesuit_helmet", "spacesuit_chestplate", "spacesuit_leggings", "spacesuit_boots", "dust_crawler_spawn_egg", "sentinel_spawn_egg"]
for n in flat: item_flat(n)
for n in tool: item_flat("titanium_"+n, "handheld")

# ====================================================================== добыча, теги, рецепты
def lt(n, entry, extra=None): dump(D+f"loot_table/blocks/{n}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [entry], "conditions": [{"condition": "minecraft:survives_explosion"}] if extra is None else []}]})
silk = {"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [{"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}
def drop(n, what, lo=1, hi=1, fortune=True):
    fn = ([{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}] if hi > 1 else []) + ([{"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"}] if fortune else []) + [{"function": "minecraft:explosion_decay"}]
    lt(n, {"type": "minecraft:alternatives", "children": [{"type": "minecraft:item", "name": i(n), "conditions": [silk]}, {"type": "minecraft:item", "name": i(what), "functions": fn}]}, 1)
special = {"mars_stone": ("mars_cobblestone", 1, 1, False), "hematite_ore": ("minecraft:raw_iron",), "mars_copper_ore": ("minecraft:raw_copper", 2, 4), "titanium_ore": ("raw_titanium",), "sulfur_ore": ("sulfur", 2, 4),
           "cinnabar_ore": ("minecraft:redstone", 3, 5), "impact_diamond_ore": ("minecraft:diamond",), "helium_ore": ("helium_crystal", 1, 2)}
blocks = simple + ["oxygen_generator", "hydroponic_bed", "sulfur_vent", "mars_lichen", "aurorite_crystal", "mars_brick_stairs", "hull_stairs"]
for n in blocks:
    if n in special: drop(n, *special[n])
    elif n not in ("dormant_sun",): lt(n, {"type": "minecraft:item", "name": i(n)})
for n in ("mars_brick_slab", "hull_slab"):
    lt(n, {"type": "minecraft:item", "name": i(n), "functions": [{"function": "minecraft:set_count", "count": 2, "add": False, "conditions": [{"condition": "minecraft:block_state_property", "block": i(n), "properties": {"type": "double"}}]}]})
lt("airlock_door", {"type": "minecraft:item", "name": i("airlock_door"), "conditions": [{"condition": "minecraft:block_state_property", "block": i("airlock_door"), "properties": {"half": "lower"}}]})

def tag(kind, name, vals, ns=NS): dump(R+f"data/{ns}/tags/{kind}/{name}.json", {"values": [v if v[0] == "#" or ":" in v else i(v) for v in vals]})
ores = [n for n in simple if n.endswith("_ore")]
pick = [n for n in simple if n not in ("mars_regolith", "mars_sand", "dormant_sun", "hull_glass")] + ["oxygen_generator", "hydroponic_bed", "sulfur_vent", "rocket_console", "aurorite_crystal", "mars_brick_stairs", "mars_brick_slab", "hull_stairs", "hull_slab", "airlock_door", "hull_glass"]
tag("block", "mineable/pickaxe", pick, "minecraft"); tag("block", "mineable/shovel", ["mars_regolith", "mars_sand"], "minecraft")
tag("block", "needs_stone_tool", ["hematite_ore", "mars_copper_ore", "sulfur_ore"], "minecraft")
tag("block", "needs_iron_tool", ["titanium_ore", "cinnabar_ore", "impact_diamond_ore", "titanium_block", "ancient_metal", "ancient_tile"], "minecraft")
tag("block", "needs_diamond_tool", ["helium_ore"], "minecraft"); tag("block", "doors", ["airlock_door"], "minecraft"); tag("item", "doors", ["airlock_door"], "minecraft")
for k in ("block", "item"):
    tag(k, "stairs", ["mars_brick_stairs", "hull_stairs"], "minecraft"); tag(k, "slabs", ["mars_brick_slab", "hull_slab"], "minecraft")
    tag(k, "ores", ores, "c"); tag(k, "ores/titanium", ["titanium_ore"], "c"); tag(k, "ores/sulfur", ["sulfur_ore"], "c"); tag(k, "storage_blocks/titanium", ["titanium_block"], "c")
tag("item", "stone_crafting_materials", ["mars_cobblestone"], "minecraft"); tag("item", "stone_tool_materials", ["mars_cobblestone"], "minecraft")
tag("item", "ingots/titanium", ["titanium_ingot"], "c"); tag("item", "ingots", ["titanium_ingot"], "c"); tag("item", "raw_materials/titanium", ["raw_titanium"], "c"); tag("item", "dusts/sulfur", ["sulfur"], "c")
for t, s_ in (("head_armor", "helmet"), ("chest_armor", "chestplate"), ("leg_armor", "leggings"), ("foot_armor", "boots")): tag("item", t, ["spacesuit_"+s_], "minecraft")
for t, s_ in (("pickaxes", "pickaxe"), ("axes", "axe"), ("shovels", "shovel"), ("swords", "sword")): tag("item", t, ["titanium_"+s_], "minecraft")
tag("block", "mars_ore_replaceables", ["mars_stone", "ochre_stone", "pale_stone", "mars_basalt"])
tag("block", "mars_ground", ["mars_regolith", "mars_sand", "mars_stone", "ochre_stone", "pale_stone", "mars_basalt", "salt_crust", "mars_ice", "fusion_crust", "sulfur_vent", "mars_lichen", "mars_cobblestone", "minecraft:magma_block", "minecraft:fire"] + ores)
tag("block", "storm_loose", ["minecraft:torch", "minecraft:wall_torch", "minecraft:lantern", "#minecraft:crops", "#minecraft:saplings", "#minecraft:small_flowers", "#minecraft:wool_carpets", "#minecraft:leaves", "minecraft:short_grass", "minecraft:hay_block", "minecraft:ladder", "mars_lichen"])
tag("item", "rations", ["minecraft:potato", "minecraft:baked_potato", "minecraft:bread", "minecraft:carrot", "minecraft:beetroot", "minecraft:apple", "minecraft:cooked_beef", "minecraft:cooked_porkchop", "minecraft:cooked_chicken", "minecraft:cooked_mutton", "minecraft:pumpkin_pie", "minecraft:dried_kelp"])
tag("worldgen/structure", "ancient_base", ["ancient_base"])

def rec(n, obj): dump(D+f"recipe/{n}.json", obj)
def ing(x): return {"tag": x[1:]} if x[0] == "#" else {"item": i(x)}
def shaped(n, pat, key, count=1, res=None): rec(n, {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pat, "key": {k: ing(v) for k, v in key.items()}, "result": {"id": i(res or n), "count": count}})
def shapeless(n, ins, res, count=1): rec(n, {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [ing(x) for x in ins], "result": {"id": i(res), "count": count}})
def smelt(n, a, res, xp, blast=True):
    for t, c in (("smelting", 200), ("blasting", 100))[:2 if blast else 1]: rec(f"{n}_{t}", {"type": "minecraft:"+t, "category": "misc", "ingredient": ing(a), "result": {"id": i(res)}, "experience": xp, "cookingtime": c})
smelt("titanium_ingot", "raw_titanium", "titanium_ingot", 1.0); smelt("mars_stone", "mars_cobblestone", "mars_stone", .1, False); smelt("glass_from_mars_sand", "mars_sand", "minecraft:glass", .1, False)
shaped("titanium_block", ["###"]*3, {"#": "titanium_ingot"}); shapeless("titanium_ingot_from_block", ["titanium_block"], "titanium_ingot", 9)
shaped("mars_bricks", ["##", "##"], {"#": "mars_stone"}, 4); shaped("polished_mars_stone", ["##", "##"], {"#": "mars_bricks"}, 4)
shaped("hull_plating", ["#i#", "i#i", "#i#"], {"#": "titanium_ingot", "i": "minecraft:iron_ingot"}, 16)
shaped("hull_glass", ["ggg", "gtg", "ggg"], {"g": "minecraft:glass", "t": "titanium_ingot"}, 8); shaped("hull_light", [" h ", "hah", " h "], {"h": "hull_plating", "a": "aurorite_crystal"}, 4)
for b_, t in (("mars_brick", "mars_bricks"), ("hull", "hull_plating")):
    shaped(b_+"_stairs", ["#  ", "## ", "###"], {"#": t}, 4); shaped(b_+"_slab", ["###"], {"#": t}, 6)
shaped("airlock_door", ["##", "g#", "##"], {"#": "hull_plating", "g": "minecraft:glass"}, 2)
shaped("oxygen_generator", ["ihi", "crc", "ibi"], {"i": "minecraft:iron_ingot", "h": "minecraft:glass", "c": "minecraft:copper_ingot", "r": "minecraft:redstone", "b": "minecraft:bucket"})
shaped("hydroponic_bed", ["rlr", "iwi"], {"r": "mars_regolith", "l": "mars_lichen", "i": "minecraft:iron_ingot", "w": "mars_ice"}, 4)
shaped("oxygen_canister", [" i ", "iwi", " i "], {"i": "minecraft:iron_ingot", "w": "mars_ice"}, 2)
shaped("signal_scanner", [" a ", "iri", "iii"], {"a": "aurorite_crystal", "i": "minecraft:iron_ingot", "r": "minecraft:redstone"})
shapeless("sticks_from_lichen", ["mars_lichen"]*3, "minecraft:stick", 2); shapeless("water_from_ice", ["mars_ice", "minecraft:bucket"], "minecraft:water_bucket"); shapeless("gunpowder_from_sulfur", ["sulfur", "sulfur", "minecraft:charcoal"], "minecraft:gunpowder", 3)
shapeless("green_dye_from_lichen", ["mars_lichen"], "minecraft:green_dye"); shaped("dirt_from_regolith", ["rl", "lr"], {"r": "mars_regolith", "l": "mars_lichen"}, 2, "minecraft:dirt")
for n, p_ in {"helmet": ["###", "#g#"], "chestplate": ["#c#", "###", "###"], "leggings": ["###", "# #", "# #"], "boots": ["# #", "# #"]}.items():
    shaped("spacesuit_"+n, p_, {"#": "titanium_ingot", **({"g": "minecraft:glass"} if n == "helmet" else {"c": "oxygen_canister"} if n == "chestplate" else {})})
for n, p_ in {"pickaxe": ["###", " s ", " s "], "axe": ["##", "#s", " s"], "shovel": ["#", "s", "s"], "sword": ["#", "#", "s"]}.items(): shaped("titanium_"+n, p_, {"#": "titanium_ingot", "s": "minecraft:stick"})

def chest(n, pools): dump(D+f"loot_table/chests/{n}.json", {"type": "minecraft:chest", "pools": pools})
def e(n, w=1, lo=1, hi=1, fns=None): return {"type": "minecraft:item", "name": i(n), "weight": w, "functions": ([{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}] if hi > 1 else []) + (fns or [])}
def one(*a, **k): return {"rolls": 1, "entries": [e(*a, **k)]}
def tab(n): return one("martian_tablet", fns=[{"function": "minecraft:set_components", "components": {i("tablet"): n}}])
# стартовый запас: хватает, чтобы не застрять
chest("crash_site", [one("minecraft:potato", 1, 8, 12), one("minecraft:oxygen_canister".replace("minecraft", NS), 1, 5, 6), one("mars_ice", 1, 12, 16), one("oxygen_generator"), one("minecraft:oak_log", 1, 10, 14), one("minecraft:oak_sapling", 1, 2, 3), one("hydroponic_bed", 1, 6, 8), one("hull_plating", 1, 32, 48), one("hull_glass", 1, 8, 12), one("airlock_door", 1, 2, 2), one("minecraft:iron_pickaxe"), one("minecraft:torch", 1, 16, 24), one("minecraft:bread", 1, 6, 9), one("signal_scanner"), one("minecraft:red_bed")])
earth = [e("minecraft:oak_sapling", 8, 1, 3), e("minecraft:birch_sapling", 6, 1, 2), e("minecraft:spruce_sapling", 6, 1, 2), e("minecraft:cherry_sapling", 3, 1, 2), e("minecraft:wheat_seeds", 8, 3, 8), e("minecraft:carrot", 7, 2, 5), e("minecraft:beetroot_seeds", 6, 2, 6), e("minecraft:sugar_cane", 5, 1, 4), e("minecraft:pumpkin_seeds", 4, 1, 3), e("minecraft:sweet_berries", 4, 2, 6), e("minecraft:bamboo", 4, 1, 4),
         e("minecraft:apple", 7, 1, 4), e("minecraft:bread", 7, 2, 5), e("minecraft:coal", 8, 3, 10), e("minecraft:iron_ingot", 7, 2, 6), e("minecraft:gold_ingot", 4, 1, 4), e("minecraft:string", 5, 2, 6), e("minecraft:leather", 5, 1, 5), e("minecraft:white_wool", 5, 1, 4), e("minecraft:book", 4, 1, 3), e("minecraft:emerald", 2, 1, 3), e("minecraft:music_disc_cat", 1), e("minecraft:painting", 2), e("minecraft:poppy", 3), e("minecraft:honey_bottle", 2, 1, 2), e("minecraft:golden_apple", 1), e("minecraft:filled_map".replace("filled_", ""), 2)]
chest("earth_fragment", [{"rolls": {"type": "minecraft:uniform", "min": 4, "max": 7}, "entries": earth}, {"rolls": 1, "entries": [e("star_shard", 3, 1, 2), {"type": "minecraft:empty", "weight": 2}]}])
relic = [e("titanium_ingot", 8, 1, 5), e("oxygen_canister", 7, 1, 3), e("aurorite_crystal", 6, 1, 4), e("minecraft:redstone", 6, 2, 8), e("helium_crystal", 4, 1, 3), e("minecraft:diamond", 2, 1, 2), e("minecraft:copper_ingot", 6, 2, 8), e("star_shard", 2), e("hull_glass", 4, 2, 6), e("minecraft:glow_berries", 3, 1, 4)]
R_ = {"rolls": {"type": "minecraft:uniform", "min": 3, "max": 6}, "entries": relic}
for k, n in enumerate(("ancient_dome", "ancient_greenhouse", "ancient_quarters", "ancient_lab", "ancient_reactor")): chest(n, [tab(k+1), R_])
chest("ancient_vault", [tab(6), one("navigation_core"), one("star_shard", 1, 3, 5), R_])
for n, it, hi in (("dust_crawler", "minecraft:string", 2), ("sentinel", "titanium_ingot", 2)):
    dump(D+f"loot_table/entities/{n}.json", {"type": "minecraft:entity", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": i(it), "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 0, "max": hi}}]}]}] + ([{"rolls": 1, "entries": [{"type": "minecraft:item", "name": i("mars_lichen")}]}] if n == "dust_crawler" else [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "minecraft:redstone", "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 0, "max": 3}}]}]}])})

# ====================================================================== достижения
def adv(n, parent, icon, crit, frame="task", bg=None):
    o = {"display": {"icon": {"id": i(icon)}, "title": {"translate": f"advancement.pocketsun.{n}"}, "description": {"translate": f"advancement.pocketsun.{n}.desc"}, "frame": frame}, "criteria": crit}
    if parent: o["parent"] = i("mars/"+parent)
    if bg: o["display"]["background"] = bg
    dump(D+f"advancement/mars/{n}.json", o)
code = {"done": {"trigger": "minecraft:impossible"}}
def has(x): return {"done": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": i(x)}]}}}
adv("landing", None, "mars_regolith", code, bg=i("textures/block/mars_stone.png")); adv("breathe", "landing", "oxygen_generator", code); adv("titanium", "landing", "titanium_ingot", has("titanium_ingot"))
adv("suit", "titanium", "spacesuit_helmet", has("spacesuit_chestplate")); adv("earth_rain", "landing", "fusion_crust", code); adv("not_first", "titanium", "martian_tablet", has("martian_tablet")); adv("second_sun", "not_first", "dormant_sun", has("navigation_core"), "goal")
adv("helium", "titanium", "helium_crystal", has("helium_crystal")); adv("hull", "titanium", "hull_plating", code, "goal"); adv("ready", "hull", "navigation_core", code, "challenge")

# ====================================================================== генерация мира
def df(t, **k): return {"type": "minecraft:"+t, **k}
def add(a, b_): return df("add", argument1=a, argument2=b_)
def mul(a, b_): return df("mul", argument1=a, argument2=b_)
def mn(a, b_): return df("min", argument1=a, argument2=b_)
def mx(a, b_): return df("max", argument1=a, argument2=b_)
def ab(a): return df("abs", argument=a)
def noise(n, xz=1.0, y=0.0): return df("noise", noise=i(n), xz_scale=xz, y_scale=y)
def flat2(a): return df("flat_cache", argument=df("cache_2d", argument=a))
def pts(l, slope=None):
    """Точки сплайна со сглаженными наклонами."""
    out = []
    for k, (x, v) in enumerate(l):
        d_ = 0.0
        if 0 < k < len(l)-1 and not isinstance(v, dict):
            a, b_ = l[k-1], l[k+1]
            if not isinstance(a[1], dict) and not isinstance(b_[1], dict) and (v-a[1])*(b_[1]-v) > 0: d_ = (b_[1]-a[1])/(b_[0]-a[0])
        out.append({"location": x, "value": v, "derivative": d_})
    return out
def spl(coord, l): return {"coordinate": coord, "points": pts(l)}
def spline(s_): return df("spline", spline=s_)
for n, (o, amp) in {"continent": (-9, [1, 1, .6, .35, .2]), "canyon": (-9, [1, .5, .3, .2, .1]), "region": (-9, [1, .8, .3]), "heat": (-10, [1, .8, .4]), "dryness": (-9, [1, .7, .3]), "hills": (-7, [1, .7, .5, .25]),
                    "dune": (-6, [1, .5, .15]), "mesa": (-8, [1, .7, .5, .3, .2]), "rough": (-6, [1, 1, .6, .4]), "tunnel_a": (-7, [1, .5, .3]), "tunnel_b": (-7, [1, .5, .3]), "cavern": (-7, [1, .8, .5, .3]), "surface_mix": (-6, [1, .8, .6]), "strata": (-7, [1, .5])}.items():
    dump(D+f"worldgen/noise/{n}.json", {"firstOctave": o, "amplitudes": amp})
def dfile(n, obj): dump(D+f"worldgen/density_function/mars/{n}.json", obj); return i("mars/"+n)
C = dfile("continent", flat2(noise("continent"))); CR = dfile("canyon", flat2(noise("canyon"))); RG = dfile("region", flat2(noise("region"))); HT = dfile("heat", flat2(noise("heat"))); DR = dfile("dryness", flat2(noise("dryness")))
CA = dfile("canyon_abs", flat2(ab(CR))); DU = dfile("dune", flat2(ab(noise("dune")))); ME = dfile("mesa", flat2(noise("mesa"))); HL = dfile("hills", flat2(noise("hills")))
U = 1/160   # один блок высоты в единицах плотности
def blk(l): return [(x, v*U if not isinstance(v, dict) else v) for x, v in l]
# вулканическое плато, впадины, холмы
base = spline(spl(C, blk([(-1.0, -16), (-.45, -13), (-.32, -9), (-.12, 0), (.12, 4), (.30, 12), (.42, 36), (.60, 52), (.80, 74), (1.1, 80)])))
hills = mul(5*U, HL)
# каньоны с террасами: только там, где region велик
canyon = spline(spl(RG, [(.06, 0.0), (.20, spl(CA, blk([(0.0, -58), (.035, -55), (.050, -34), (.075, -31), (.088, -13), (.115, -11), (.135, 2), (.20, 0)]))), (1.0, spl(CA, blk([(0.0, -58), (.035, -55), (.050, -34), (.075, -31), (.088, -13), (.115, -11), (.135, 2), (.20, 0)])))]))
mesa_l = blk([(.08, 0), (.13, 13), (.25, 15), (.29, 30), (.45, 32), (.50, 46), (.8, 48)])
mesa = spline(spl(RG, [(-1.0, spl(ME, mesa_l)), (-.24, spl(ME, mesa_l)), (-.12, 0.0)]))
dune_l = blk([(0.0, 11), (.06, 9), (.22, 2), (.45, 0)])
dune = spline(spl(DR, [(-1.0, spl(DU, dune_l)), (-.26, spl(DU, dune_l)), (-.14, 0.0)]))
OFF = dfile("offset", flat2(add(add(add(base, hills), add(canyon, mesa)), add(dune, 68*U - 96*U))))
DEPTH = dfile("depth", add(df("y_clamped_gradient", from_y=-64, to_y=256, from_value=1.0, to_value=-1.0), OFF))
# шероховатость и нависания сильнее в каньонах и столовых горах
rough3 = mul(add(.10, spline(spl(RG, [(-.3, .22), (-.1, 0.0), (.1, 0.0), (.25, .22)]))), noise("rough", 1.0, 1.4))
S = dfile("sloped", add(mul(5.0, DEPTH), rough3))
tun = mul(7.0, add(mx(ab(noise("tunnel_a", 1.0, 1.6)), ab(noise("tunnel_b", 1.0, 1.6))), -.052))
cav = add(add(.34, noise("cavern", 1.0, 2.0)), df("clamp", input=add(1.35, mul(-.64, S)), min=0.0, max=.6))
final = df("range_choice", input=S, min_inclusive=-1000000.0, max_exclusive=1.2, when_in_range=mn(S, tun), when_out_of_range=mn(cav, tun))
final = add(final, df("y_clamped_gradient", from_y=-64, to_y=-52, from_value=1.2, to_value=0.0))
final = df("squeeze", argument=mul(.64, df("interpolated", argument=df("blend_density", argument=final))))
biomes = {"rust_plains": "surface", "dune_sea": "surface", "valles_canyon": "surface", "table_mountains": "surface", "tharsis_highlands": "surface", "salt_flats": "surface", "polar_cap": "surface", "lichen_caves": "cave", "frozen_caves": "cave", "aurorite_caves": "cave"}

def cond(c, r): return {"type": "minecraft:condition", "if_true": c, "then_run": r}
def seq(*r): return {"type": "minecraft:sequence", "sequence": list(r)}
def put(n): return {"type": "minecraft:block", "result_state": {"Name": i(n)}}
def bio(*b_): return {"type": "minecraft:biome", "biome_is": [i(x) for x in b_]}
def floor(off=0, depth=False, sec=0): return {"type": "minecraft:stone_depth", "offset": off, "surface_type": "floor", "add_surface_depth": depth, "secondary_depth_range": sec}
def nt(n, lo, hi=10.0): return {"type": "minecraft:noise_threshold", "noise": i(n), "min_threshold": lo, "max_threshold": hi}
def yab(y): return {"type": "minecraft:y_above", "anchor": {"absolute": y}, "surface_depth_multiplier": 0, "add_stone_depth": False}
strata = []; r = np.random.default_rng(9); y = 200
cyc = ["mars_stone", "ochre_stone", "mars_stone", "pale_stone", "ochre_stone", "mars_stone", "mars_basalt", "mars_stone", "ochre_stone"]; k = 0
while y > 16:
    strata.append(cond(yab(y), put(cyc[k % len(cyc)]))); k += 1; y -= int(r.integers(2, 8)) if cyc[k % len(cyc)] != "mars_stone" else int(r.integers(5, 11))
steep = {"type": "minecraft:steep"}
surface = seq(
    cond({"type": "minecraft:vertical_gradient", "random_name": "minecraft:bedrock_floor", "true_at_and_below": {"above_bottom": 0}, "false_at_and_above": {"above_bottom": 5}}, put("minecraft:bedrock")),
    cond({"type": "minecraft:above_preliminary_surface"}, seq(
        cond(bio("polar_cap"), seq(cond(floor(0), cond(nt("surface_mix", -.25), put("minecraft:snow_block"))), cond(floor(3, True), put("mars_ice")))),
        cond(bio("salt_flats"), seq(cond(floor(0), seq(cond(nt("surface_mix", .25), put("mars_regolith")), put("salt_crust"))), cond(floor(1, True), put("pale_stone")))),
        cond(bio("dune_sea"), seq(cond(floor(3, True), put("mars_sand")), cond(floor(8, True), put("ochre_stone")))),
        cond(bio("tharsis_highlands"), seq(cond(floor(0), cond(nt("surface_mix", .30), put("mars_regolith"))), cond(floor(30, True), put("mars_basalt")))),
        cond({"type": "minecraft:not", "invert": steep}, seq(
            cond(bio("valles_canyon"), seq(cond(floor(0), seq(cond(nt("surface_mix", .1), put("mars_sand")), cond(nt("surface_mix", -.35, .1), put("mars_regolith")))))),
            cond(bio("table_mountains"), cond(floor(0, True), seq(cond(nt("surface_mix", -.2), put("mars_regolith"))))),
            cond(floor(0, True), seq(cond(nt("surface_mix", .32), put("mars_sand")), put("mars_regolith"))))))),
    cond(bio("tharsis_highlands"), cond(yab(0), put("mars_basalt"))),
    cond(bio("frozen_caves"), cond(floor(1, True), cond(nt("surface_mix", -.2), put("mars_ice")))),
    *strata,
    cond({"type": "minecraft:vertical_gradient", "random_name": "pocketsun:deep_basalt", "true_at_and_below": {"absolute": -8}, "false_at_and_above": {"absolute": 4}}, put("mars_basalt")))
z = 0.0
dump(D+"worldgen/noise_settings/mars.json", {"sea_level": -50, "disable_mob_generation": False, "aquifers_enabled": False, "ore_veins_enabled": False, "legacy_random_source": False,
    "default_block": {"Name": i("mars_stone")}, "default_fluid": {"Name": "minecraft:lava", "Properties": {"level": "0"}}, "noise": {"min_y": -64, "height": 320, "size_horizontal": 1, "size_vertical": 2},
    "noise_router": {"barrier": z, "fluid_level_floodedness": z, "fluid_level_spread": z, "lava": z, "temperature": HT, "vegetation": DR, "continents": C, "erosion": RG, "depth": dfile("biome_depth", mul(1.6, DEPTH)), "ridges": CR,
                     "initial_density_without_jaggedness": mul(8.0, DEPTH), "final_density": final, "vein_toggle": z, "vein_ridged": z, "vein_gap": z},
    "spawn_target": [], "surface_rule": surface})

ent = []; ALL = [-2.0, 2.0]; SUR = [-2.0, .30]; CAVE = [.30, 2.0]
def bp(n, t=ALL, h=ALL, c=ALL, er=ALL, w=ALL, d_=SUR): ent.append({"biome": i(n), "parameters": {"temperature": t, "humidity": h, "continentalness": c, "erosion": er, "weirdness": w, "depth": d_, "offset": 0.0}})
warm = [-.30, 2.0]; mid = [-.32, .34]
bp("polar_cap", t=[-2.0, -.30]); bp("tharsis_highlands", t=warm, c=[.34, 2.0]); bp("salt_flats", t=warm, c=[-2.0, -.32])
bp("valles_canyon", t=warm, c=mid, er=[.13, 2.0], w=[-.15, .15])
for w in ([-2.0, -.15], [.15, 2.0]):
    bp("dune_sea", t=warm, c=mid, er=[.13, 2.0], w=w, h=[-2.0, -.18]); bp("rust_plains", t=warm, c=mid, er=[.13, 2.0], w=w, h=[-.18, 2.0])
bp("table_mountains", t=warm, c=mid, er=[-2.0, -.16], h=[-.18, 2.0]); bp("dune_sea", t=warm, c=mid, er=[-2.0, .13], h=[-2.0, -.18]); bp("rust_plains", t=warm, c=mid, er=[-.16, .13], h=[-.18, 2.0])
bp("lichen_caves", t=[-.12, 2.0], h=[-.05, 2.0], d_=CAVE); bp("frozen_caves", t=[-2.0, -.12], d_=CAVE); bp("aurorite_caves", t=[-.12, 2.0], h=[-2.0, -.05], d_=CAVE)
dump(D+"dimension/mars.json", {"type": i("mars"), "generator": {"type": "minecraft:noise", "settings": i("mars"), "biome_source": {"type": "minecraft:multi_noise", "biomes": ent}}})
dump(D+"dimension_type/mars.json", {"ultrawarm": False, "natural": False, "coordinate_scale": 1.0, "has_skylight": True, "has_ceiling": False, "ambient_light": .04, "piglin_safe": False, "bed_works": True, "respawn_anchor_works": False, "has_raids": False, "logical_height": 320, "min_y": -64, "height": 320, "infiniburn": "#minecraft:infiniburn_overworld", "effects": i("mars"), "monster_spawn_light_level": {"type": "minecraft:uniform", "min_inclusive": 0, "max_inclusive": 7}, "monster_spawn_block_light_limit": 0})

def pf(n, feat, placement): dump(D+f"worldgen/placed_feature/{n}.json", {"feature": i(feat), "placement": placement})
def P(t, **k_): return {"type": "minecraft:"+t, **k_}
SQ, BI = P("in_square"), P("biome")
def surf(chance=None, count=None): return ([P("rarity_filter", chance=chance)] if chance else [P("count", count=count)]) + [SQ, P("heightmap", heightmap="WORLD_SURFACE_WG"), BI]
def under(count, lo=-56, hi=70): return [P("count", count=count), SQ, P("height_range", height={"type": "minecraft:uniform", "min_inclusive": {"absolute": lo}, "max_inclusive": {"absolute": hi}}), BI]
code_f = {"crater": 9, "big_crater": 60, "boulder": 3, "hoodoo": 2, "sulfur_vents": 3, "ice_spike": 2, "old_earth_fragment": 90}
for n, ch in code_f.items(): dump(D+f"worldgen/configured_feature/{n}.json", {"type": i(n), "config": {}}); pf(n, n, surf(ch))
for n, (cnt) in {"lichen_patch": 90, "crystal_cluster": 60, "frost_cluster": 50}.items(): dump(D+f"worldgen/configured_feature/{n}.json", {"type": i(n), "config": {}}); pf(n, n, under(cnt))
pf("lichen_patch_sparse", "lichen_patch", under(16)); pf("crystal_cluster_sparse", "crystal_cluster", under(8))
def orev(n, block, size, count, lo, hi, tri=True, disc=0.0):
    dump(D+f"worldgen/configured_feature/ore_{n}.json", {"type": "minecraft:ore", "config": {"size": size, "discard_chance_on_air_exposure": disc, "targets": [{"target": {"predicate_type": "minecraft:tag_match", "tag": i("mars_ore_replaceables")}, "state": {"Name": i(block)}}]}})
    pf("ore_"+n, "ore_"+n, [P("count", count=count), SQ, P("height_range", height={"type": "minecraft:trapezoid" if tri else "minecraft:uniform", "min_inclusive": {"absolute": lo}, "max_inclusive": {"absolute": hi}}), BI])
orev("hematite", "hematite_ore", 10, 22, -24, 110); orev("hematite_high", "hematite_ore", 9, 18, 70, 200); orev("copper", "mars_copper_ore", 11, 13, -16, 100); orev("titanium", "titanium_ore", 6, 9, -56, 56); orev("titanium_canyon", "titanium_ore", 7, 12, 0, 80, False)
orev("sulfur", "sulfur_ore", 9, 5, -40, 60); orev("sulfur_rich", "sulfur_ore", 13, 14, 20, 170, False); orev("cinnabar", "cinnabar_ore", 8, 7, -64, 24); orev("diamond", "impact_diamond_ore", 5, 5, -90, -10, True, .4); orev("helium", "helium_ore", 5, 5, -80, 0, True, .2); orev("ice", "mars_ice", 24, 5, -10, 90)
ORES = ["ore_ice", "ore_hematite", "ore_copper", "ore_titanium", "ore_sulfur", "ore_cinnabar", "ore_diamond", "ore_helium", "ore_hematite_high", "ore_titanium_canyon", "ore_sulfur_rich"]
def spawn(*l): return [{"type": i(n), "weight": w, "minCount": a, "maxCount": b_} for n, w, a, b_ in l]
def biome(n, fog, sky, extra=(), surfs=(), cave=(), mobs=(), temp=.2):
    ftr = [[] for _ in range(11)]
    ftr[1] = [i(x) for x in ("big_crater", "crater") if x in surfs]; ftr[3] = [i(x) for x in ("old_earth_fragment",) if x in surfs]
    ftr[2] = [i(x) for x in ("hoodoo", "boulder", "ice_spike", "sulfur_vents") if x in surfs]
    ftr[6] = [i(x) for x in ORES[:8] + [o for o in ORES[8:] if o in extra]]; ftr[9] = [i(x) for x in ("lichen_patch", "lichen_patch_sparse", "crystal_cluster", "crystal_cluster_sparse", "frost_cluster") if x in cave]
    dump(D+f"worldgen/biome/{n}.json", {"has_precipitation": False, "temperature": temp, "downfall": 0.0, "effects": {"fog_color": int(fog, 16), "sky_color": int(sky, 16), "water_color": int("5f8f9f", 16), "water_fog_color": int("2a3a40", 16),
        "music": {"sound": {"sound_id": i("music_mars")}, "min_delay": 3000, "max_delay": 9000, "replace_current_music": True}},
        "spawners": {"monster": spawn(*mobs)}, "spawn_costs": {}, "carvers": {}, "features": ftr})
SP = ("lichen_patch_sparse", "crystal_cluster_sparse"); G = ("big_crater", "crater", "old_earth_fragment", "boulder"); CW = [("dust_crawler", 60, 1, 3)]
biome("rust_plains", "c98a5c", "b98a66", surfs=G, cave=SP, mobs=CW); biome("dune_sea", "d69a68", "c49470", surfs=("crater", "old_earth_fragment"), cave=SP, mobs=[("dust_crawler", 90, 2, 4)])
biome("valles_canyon", "b87850", "a87a5c", ["ore_titanium_canyon"], ("hoodoo", "boulder"), SP, CW); biome("table_mountains", "c4845a", "b48664", ["ore_hematite_high"], ("hoodoo", "boulder", "crater"), SP, CW)
biome("tharsis_highlands", "9a6a50", "8c6a58", ["ore_hematite_high", "ore_sulfur_rich"], ("big_crater", "crater", "sulfur_vents", "boulder"), SP, CW); biome("salt_flats", "d8b498", "c8a890", surfs=("crater", "big_crater", "old_earth_fragment"), cave=SP, mobs=CW)
biome("polar_cap", "c8c0c4", "b0b4c4", surfs=("ice_spike", "crater", "boulder"), cave=("frost_cluster",), temp=-.6)
biome("lichen_caves", "3f6a58", "b98a66", cave=("lichen_patch", "crystal_cluster_sparse"), mobs=CW); biome("frozen_caves", "8fb4c8", "b0b4c4", cave=("frost_cluster", "crystal_cluster_sparse"), temp=-.6, mobs=CW); biome("aurorite_caves", "5a3f8a", "b98a66", cave=("lichen_patch_sparse", "crystal_cluster"), mobs=CW)
land = [n for n in biomes if n != "polar_cap"]
dump(D+"tags/worldgen/biome/has_ancient_base.json", {"values": [i(n) for n in ("rust_plains", "dune_sea", "table_mountains", "salt_flats", "tharsis_highlands", "lichen_caves", "aurorite_caves", "frozen_caves", "polar_cap")]})
dump(D+"worldgen/structure/ancient_base.json", {"type": i("ancient_base"), "biomes": "#"+i("has_ancient_base"), "step": "underground_structures", "spawn_overrides": {}, "terrain_adaptation": "none"})
dump(D+"worldgen/structure_set/ancient_bases.json", {"structures": [{"structure": i("ancient_base"), "weight": 1}], "placement": {"type": "minecraft:random_spread", "salt": 71830421, "spacing": 26, "separation": 12}})
print("ok", len(tex), "textures")
