"""9.0.0: летучие острова Урана и Нептуна, восьмой уровень, Плутон, Харон, Хаумеа, Макемаке, Эрида, реликвии и последняя, девятая ракета."""
import os
QU_ZONES = {"pluto": ("pluto_highlands", "pluto_sputnik", "pluto_blades"), "charon": ("charon_plains", "charon_serenity", "charon_mordor"), "haumea": ("haumea_plains", "haumea_spot", "haumea_shards"), "makemake": ("makemake_plains", "makemake_tholin", "makemake_warm"), "eris": ("eris_plains", "eris_ridges", "eris_rift")}
for n in [z for l in QU_ZONES.values() for z in l]:
    if os.path.exists(f"src/main/resources/data/pocketsun/worldgen/biome/{n}.json"): os.remove(f"src/main/resources/data/pocketsun/worldgen/biome/{n}.json")
exec(open("tools/gen_icy.py").read()); R = "src/main/resources/"
# ====================================================================== породы
KB_ = {"clathrate_ice": crack(soft(["8cc8cc", "a4d8da", "bce6e6", "d6f4f2", "f2ffff"], 9501, .12, .7), 9502, "6cb0b8", "ffffff", 4), "wind_ice": crack(soft(["4c7cd0", "6494e0", "84b0f0", "acccfa", "dcecff"], 9505, .55, .75), 9506, "3460b4", "f4faff", 3),
      "pluto_ice": crack(pits(soft(["8c7460", "a48c76", "bca690", "d2c0ac", "e8dccc"], 9509, .25, .8), 9510, 6, .82, 1.10), 9511, "6c5646", "f4ece0", 5), "pluto_tholin": pits(soft(["3c1c14", "52281c", "6a3626", "844a34", "a4644a"], 9513, 0, .75), 9514, 7, .82, 1.14), "nitrogen_ice": soft(["e4d6bc", "eee2cc", "f6ecda", "fbf5e8", "fffdf6"], 9517, .08, .55), "blade_ice": soft(["b89c8c", "ccb2a2", "dec8ba", "eedccf", "fbf0e6"], 9521, .70, .8),
      "charon_ice": crack(pits(soft(["545456", "6a6a6c", "828284", "9c9c9c", "bababa"], 9525, .25, .8), 9526, 7, .78, 1.14), 9527, "3c3c40", "d4d4d4", 5), "charon_dust": pits(soft(["6e6c6c", "807e7e", "929090", "a6a4a4", "bebcbc"], 9529, 0, .6), 9530, 7, .88, 1.08), "mordor_tholin": pits(soft(["4c2418", "643222", "7c4430", "985a42", "b87a5e"], 9533, 0, .7), 9534, 7, .84, 1.12),
      "haumea_ice": crack(soft(["b8c0d0", "ccd4e0", "dee6ee", "eef4fa", "ffffff"], 9537, .15, .75), 9538, "94a0b8", "ffffff", 6), "haumea_frost": pits(soft(["d4dae6", "e0e6f0", "ecf0f8", "f6f9ff", "ffffff"], 9541, 0, .6), 9542, 5, .94, 1.02), "haumea_red": pits(soft(["581c18", "702822", "8a3a30", "a65246", "c4766a"], 9545, 0, .7), 9546, 6, .84, 1.12),
      "makemake_ice": crack(pits(soft(["98583c", "b0704e", "c88a66", "dea684", "f2c8a8"], 9549, .2, .75), 9550, 5, .86, 1.08), 9551, "7c442c", "ffe0c8", 4), "makemake_tar": crack(soft(["1c1210", "2a1c18", "3a2822", "4e382f", "6c5044"], 9553, .1, .8), 9554, "0c0606", "a4684c", 4),
      "eris_ice": crack(pits(soft(["c4c8cc", "d6dade", "e6eaec", "f4f6f8", "ffffff"], 9557, .2, .7), 9558, 5, .88, 1.04), 9559, "a0a8b4", "ffffff", 4), "eris_snow": pits(soft(["eceef2", "f3f5f8", "f9fafc", "fdfeff", "ffffff"], 9561, 0, .5), 9562, 4, .96, 1.01), "eris_deep_ice": crack(soft(["1c3c8c", "2c54ac", "4474cc", "6c9ce8", "a4c8ff"], 9565, .15, .75), 9566, "102868", "d4e8ff", 5)}
# метан слежался зёрнами величиной с горошину
a = soft(["9c6044", "b47656", "cc8e6c", "e0aa88", "f4ccae"], 9569, 0, .6); r_ = rnd(9570)
for cx, cy, r in [(2, 2, 2.1), (7, 1, 1.7), (12, 3, 2.3), (4, 7, 1.8), (9, 6, 2.2), (14, 9, 1.8), (1, 11, 2.0), (6, 12, 2.3), (11, 12, 2.0), (15, 15, 1.7)]:
    for y in range(16):
        for x in range(16):
            dx, dy = (x-cx+8) % 16-8, (y-cy+8) % 16-8; d = np.hypot(dx, dy)
            if d < r: a[y, x] = a[y, x]*(1.0-.16*d/r+.16*(-(dx+dy)/(r*1.4)))+np.array([16, 12, 10])
            elif d < r+.8: a[y, x] = a[y, x]*.86
KB_["methane_pebbles"] = np.clip(a, 0, 255)
for n, a in KB_.items(): new[n] = grain(a, 9590, .02); save("block", n, new[n]); model(n, "cube_all", {"all": n}); both(n); dump(A+f"blockstates/{n}.json", {"variants": {"": [{"model": i("block/"+n), "y": y} for y in (0, 90, 180, 270)]}})
a = crack(soft(["a8bcdc", "c4d6f0", "dceafc", "f0f8ff", "ffffff"], 9573, .30, .7), 9574, "88a0cc", "ffffff", 4); al = np.full((16, 16), .62); al[0] = al[:, 0] = al[15] = al[:, 15] = .85
save("block", "haumea_crystal", a, al); model("haumea_crystal", "cube_all", {"all": "haumea_crystal"}, "translucent"); both("haumea_crystal")
KO = {"plutonium_ore": (["f4ffd8", "a8f05c", "3c8c1c"], "gem", "pluto_ice"), "cesium_ore": (["fffbe0", "f0cc6c", "9c7420"], "lump", "charon_ice"), "lutetium_ore": (["ffffff", "a4a8c8", "444868"], "lump", "haumea_ice"), "selenium_ore": (["ffd8cc", "e0544c", "7c1814"], "gem", "makemake_ice"), "holmium_ore": (["fff0ff", "e89cdc", "8c3c80"], "gem", "eris_ice")}
for n, (p, s_, b_) in KO.items(): save("block", n, ore3(p, s_, b_)); model(n, "cube_all", {"all": n}); both(n)
# грозовой кристалл: четыре возраста
def shard_(a, al, x0, y1, h, w, tilt, p):
    for k in range(int(h)):
        c0 = x0+tilt*k; w_ = w*min(1, (h-k)/(w*1.3+.01)); y = int(y1-k)
        for x in range(16):
            u = (x+.5-c0)/max(.6, w_)
            if abs(u) <= 1 and 0 <= y < 16: a[y, x] = rgb(p[0] if abs(u) > .72 else p[4] if u < -.15 else p[2] if u < .35 else p[1]); al[y, x] = 1
CRP_ = ["2c8c9c", "6cd4dc", "a0f0f0", "d0fcfc", "ffffff"]
for k, sh in enumerate([[(8, 5, 1.6, 0)], [(8, 8, 1.9, 0), (5, 5, 1.3, -.15), (11, 4, 1.2, .15)], [(8, 12, 2.3, .02), (4.6, 8, 1.7, -.13), (11.5, 7, 1.6, .15), (7, 4, 1.2, -.3)], [(8, 15.5, 2.8, .02), (4, 11, 2.0, -.12), (12, 10, 2.0, .13), (6, 6, 1.5, -.35), (10.5, 5, 1.4, .4)]]):
    a = np.zeros((16, 16, 3)); al = np.zeros((16, 16))
    for x0, h, w, t in sorted(sh, key=lambda q: -q[1]): shard_(a, al, x0, 15, h, w, t, CRP_)
    save("block", f"storm_crystal_{k}", a, al); dump(A+f"models/block/storm_crystal_{k}.json", {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": i(f"block/storm_crystal_{k}")}})
state("storm_crystal", {f"age={k}": {"model": i(f"block/storm_crystal_{k}")} for k in range(4)}); dump(A+"models/item/storm_crystal.json", {"parent": "minecraft:item/generated", "textures": {"layer0": i("block/storm_crystal_3")}})
# ====================================================================== металлы и плиты: глубинный сплав и рассветная сталь
DW = ["8c6458", "c49484", "e4c4b4", "f6e4da", "fffaf6", "ffffff"]; DG_ = ["ffa48c", "ffbc9c", "ffd2b4", "ffe6d0", "fff6ea", "ffffff"]
glowblock("dawn_block", DG_, 9603, 1); plating("dawn_plating", ["bcb2b0", "d8d0ce", "ece6e4", "f8f4f2", "ffffff", "ffffff"], "ffb088", 9611)
def panel_(name, p, g3):
    a = canvas(p, 0); bevel(a, 0, 0, 15, 15, p, 3); rect(a, 2, 2, 13, 13, c_(p, 0)); bevel(a, 3, 3, 12, 12, p, 1)
    for k in range(3): rect(a, 4+k*3, 4, 5+k*3, 11, rgb(g3[k]))
    save("block", name, a); pulse(name, .74, t=7)
panel_("abyssal_panel", AB, ("3c5cf0", "c0d4ff", "3c5cf0")); panel_("dawn_panel", ["8c8280", "b4a8a4", "d4cac6", "ece4e0", "faf6f4", "ffffff"], ("ff9c7c", "fff2dc", "ff9c7c"))
KM_ = ["abyssal_panel", "dawn_plating", "dawn_panel", "dawn_block"]
for n in KM_: model(n, "cube_all", {"all": n}); both(n)
# светящиеся блоки ракет горят сами и в тени не тускнеют
for n in ("dawn_block", "neptunium_block", "caelium_block"): dump(A+f"models/block/{n}.json", {"parent": "minecraft:block/block", "ambientocclusion": False, "textures": {"all": i("block/"+n), "particle": i("block/"+n)}, "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "shade": False, "faces": {f: {"texture": "#all", "cullface": f} for f in ("up", "down", "north", "south", "east", "west")}, "neoforge_data": {"block_light": 15, "sky_light": 15}}]})
families(("dawn_plating",)); R = "src/main/resources/"
# ====================================================================== реликтовый бур: тренога, полая коронка и керн внутри
swirl("relic_core", ["2c1c18", "3c2a24", "4e3830", "60483e"], 9621); swirl("relic_core_on", ["f07c6c", "ffb088", "ffe0c0", "ffffff"], 9622); pulse("relic_core_on", .74, t=3)
def relic(on): return [el([2, 0, 2], [14, 1.4, 14], D_), glowing(el([6, 0, 6], [10, 12, 10], {f: {"texture": "#pool", "uv": [4, 2, 12, 16]} for f in allf}), on), el([5, 12, 5], [11, 16, 11], M_), el([5.4, 1.4, 5.4], [10.6, 3, 10.6], GO_), el([5.4, 6, 5.4], [10.6, 7.4, 10.6], GO_), el([5.4, 10.4, 5.4], [10.6, 12, 10.6], GO_)]+[el([x, 0, z], [x+2, 13, z+2], M_) for x in (0, 14) for z in (0, 14)]+[el(f_, t_, M_) for f_, t_ in (([2, 11, .4], [14, 12.6, 1.6]), ([2, 11, 14.4], [14, 12.6, 15.6]), ([.4, 11, 2], [1.6, 12.6, 14]), ([14.4, 11, 2], [15.6, 12.6, 14]))]+[el([7, 13, .4], [9, 14.6, 5], D_), el([7, 13, 11], [9, 14.6, 15.6], D_), el([.4, 13, 7], [5, 14.6, 9], D_), el([11, 13, 7], [15.6, 14.6, 9], D_)]
AX = {"metal": "abyssal_plating", "dark": "ice_dark", "gold": "ice_trim", "side": "ice_side", "top": "ice_top", "particle": "abyssal_plating"}
for on in (0, 1): boxmodel("relic_drill"+("_on" if on else ""), relic(on), {**AX, "pool": "relic_core"+("_on" if on else "")})
lit4("relic_drill")
# ====================================================================== предметы
def recol(src, name, met, acc_, dark="0a0c1a"):
    a = np.array(Image.open(A+f"textures/item/{src}.png").convert("RGBA")).astype(float)[:16]; al = a[..., 3] > 0; out = np.zeros((16, 16, 3)); lum = a[..., :3].sum(2)/765; sp_ = a[..., :3].max(2)-a[..., :3].min(2); acc = al & ((sp_ > 100) | (lum > .80) & (sp_ > 58)); m0 = al & ~acc
    for y, x in zip(*np.where(al)):
        if lum[y, x] < .16: out[y, x] = rgb(dark); continue
        m_ = acc if acc[y, x] else m0; l0, l1 = lum[m_].min(), lum[m_].max(); k = (lum[y, x]-l0)/max(.05, l1-l0); out[y, x] = rgb(acc_[1+int(k*4)]) if acc[y, x] else rgb(met[1+int(k**1.1*4)])
    save("item", name, out, al.astype(float)); item_flat(name)
WD = ["6c6260", "988c88", "c0b4b0", "ded4d0", "f4eeec", "ffffff"]
for s_, n in (("skysteel_fin", "abyssal_fin"), ("skysteel_nose_cone", "abyssal_nose_cone"), ("superionic_engine", "antimatter_engine"), ("cryoconductor_tank", "containment_tank"), ("neptune_navigation_core", "pluto_navigation_core"), ("superionic_rod", "antimatter_rod"), ("caelian_upgrade", "abyssal_upgrade")): recol(s_, n, AB, NP)
for s_, n in (("skysteel_fin", "dawn_fin"), ("skysteel_nose_cone", "dawn_nose_cone"), ("superionic_engine", "dawn_engine"), ("neptune_navigation_core", "earth_navigation_core")): recol(s_, n, WD, DG_, "3c2420")
tint("vacuum_filter", "nitrogen_filter", ["141c44", "3c4c94", "7c9cff", "c0d4ff", "ffffff"]); tint("vacuum_filter", "dawn_filter", ["7c3c30", "c87458", "ffb088", "ffe0c0", "ffffff"])
for m_, p_ in (("plutonium", ["2c4414", "4c7424", "7cac3c", "b8e87c", "f4ffdc"]), ("cesium", ["6c5014", "a88030", "dcb454", "f8dc94", "fffbe0"]), ("lutetium", ["34384c", "5c6080", "8c90b0", "c0c4dc", "f8f8ff"]), ("selenium", ["4c1410", "8c2c24", "cc5044", "f09484", "ffdcd0"]), ("holmium", ["542450", "8c4484", "c878bc", "f0b4e4", "fff0ff"])): tint("raw_titanium", "raw_"+m_, p_); tint("titanium_ingot", m_+"_ingot", p_); smelt(m_+"_ingot", "raw_"+m_, m_+"_ingot", 2.8)
tint("titanium_plate", "abyssal_plate", AB[1:]); tint("titanium_ingot", "dawnsteel_ingot", ["a87868", "d8a894", "f4d4c4", "fff0e6", "ffffff"]); tint("titanium_plate", "dawnsteel_plate", ["a87868", "d8a894", "f4d4c4", "fff0e6", "ffffff"])
# керны: столбик льда в прозрачной гильзе, у каждого карлика свой слой
def core_(name, p):
    a = np.zeros((16, 16, 3)); al = np.zeros((16, 16))
    for k in range(13):
        cx, cy = 3.2+k*.78, 12.8-k*.78
        for y in range(16):
            for x in range(16):
                u, v = (x-cx)*.707+(y-cy)*.707, (x-cx)*.707-(y-cy)*.707
                if abs(u) < 3.1 and abs(v) < .6: al[y, x] = 1; a[y, x] = rgb("d8e8f4" if u < -2.2 else "5c6c80" if u > 2.2 else p[(k*7//5+(1 if u > .6 else 0)) % len(p)])
    for (cx, cy) in ((2.8, 13.2), (13.0, 3.0)):
        for y in range(16):
            for x in range(16):
                u, v = (x-cx)*.707+(y-cy)*.707, (x-cx)*.707-(y-cy)*.707
                if abs(u) < 3.6 and abs(v) < 1.1: al[y, x] = 1; a[y, x] = rgb("e4e8f0" if u < -1 else "9aa4b8" if u < 1.6 else "4c566c")
    save("item", name, a, al); item_flat(name)
for n, p in (("pluto", ["fbf5e8", "e4d6bc", "844a34", "f6ecda", "bca690"]), ("charon", ["9c9c9c", "7c4430", "6a6a6c", "985a42", "bababa"]), ("haumea", ["ffffff", "dee6ee", "b8c0d0", "a65246", "eef4fa"]), ("makemake", ["de9a74", "c88a66", "3a2822", "f2c8a8", "b0704e"]), ("eris", ["ffffff", "a4c8ff", "e6eaec", "6c9ce8", "f4f6f8"])): core_(n+"_sample", p)
art("pluto_heart", ["................", "...kkkk..kkkk...", "..kWWYYkkYYYgk..", ".kWWYYYYYYYYggk.", ".kWYYYYoYYYYgdk.", ".kWYYYooYYYggdk.", ".kYYYooooYYggdk.", ".kYYYYoooYggddk.", "..kYYYYoYYgddk..", "...kYYYYYggdk...", "....kYYYggdk....", ".....kYggdk.....", "......kgdk......", ".......kk.......", "................", "................"], {"k": "4c2418", "W": "ffffff", "Y": "f6e4c8", "g": "d8b890", "d": "a47c5c", "o": "a8f05c"})
art("charon_key", ["................", ".....kkkkk......", "....kWggggk.....", "...kWgkkkggk....", "...kgk...kgk....", "...kgk.r.kgk....", "...kggk.kgdk....", "....kggggdk.....", ".....kkgdk......", "......kgk.......", "......kgk.......", "......kgkkk.....", "......kgggk.....", "......kgkkk.....", "......kgggk.....", "......kkkkk....."], {"k": "2c2c34", "W": "ffffff", "g": "b8b8c0", "d": "7c7c88", "r": "e0644c"})
art("haumea_flywheel", ["................", ".....kkkkkk.....", "...kkWWWgggkk...", "..kWWkkkkkkggk..", "..kWk..kg..kgk..", ".kWk...kg...kgk.", ".kWk..kkkk..kdk.", ".kgkkkkcckkkkdk.", ".kgggggccggggdk.", ".kgk..kkkk..kdk.", ".kgk...kg...kdk.", "..kgk..kg..kdk..", "..kggkkkkkkddk..", "...kkgggdddkk...", ".....kkkkkk.....", "................"], {"k": "34384c", "W": "ffffff", "g": "c0c4dc", "d": "8c90b0", "c": "f07c9c"})
art("makemake_lens", ["................", ".....kkkkkk.....", "...kkggggggkk...", "..kggrrrrrrggk..", "..kgrWWrrrrrgk..", ".kgrWWrrrrrrrgk.", ".kgrWrrrrrrrdgk.", ".kgrrrrooorrdgk.", ".kgrrrooooordgk.", ".kgrrrrooorddgk.", ".kgrrrrrrrrddgk.", "..kgrrrrrrddgk..", "..kggdddddddgk..", "...kkggggggkk...", ".....kkkkkk.....", "................"], {"k": "3c1814", "g": "e8c4a0", "W": "ffffff", "r": "e0544c", "o": "ff9c84", "d": "8c2c24"})
art("eris_apple", ["................", "........kk......", ".......knk.kk...", ".......kn.kLk...", "....kkkknkkkk...", "...kWWYYkYYggk..", "..kWWYYYYYYYggk.", "..kWYYYYYYYYggk.", "..kYYYYYYYYYgdk.", "..kYYYYYYYYYgdk.", "..kYYYYYYYYggdk.", "..kYYYYYYYYggdk.", "...kgYYYYYggdk..", "...kkgggggddk...", ".....kkkkkkk....", "................"], {"k": "6c4408", "W": "ffffff", "Y": "ffdc5c", "g": "f0a830", "d": "b87018", "n": "6c4c2c", "L": "e89cdc"})
# усилитель восьмого уровня и скафандр
a = np.zeros((16, 16, 3)); al = np.zeros((16, 16)); al[1:15, 2:14] = 1; d_, m_, l_, g_ = "141c44", "3c4c94", "a8b8ec", "7c9cff"; rect(a, 2, 1, 13, 14, rgb("14121a")); bevel(a, 3, 2, 12, 13, [d_, d_, m_, l_, l_, "ffffff"], 2); rect(a, 5, 4, 10, 11, rgb("0c0a12"))
for j in range(7): rect(a, 5, 11-j, 10, 11-j, rgb(g_)*(1 if j % 2 == 0 else .72))
rect(a, 7, 4, 8, 11, rgb("ffffff")); al[0, 5:7] = al[0, 9:11] = al[15, 5:7] = al[15, 9:11] = 1
for y in (0, 15): a[y, 5:7] = a[y, 9:11] = rgb(l_)
save("item", "amplifier_8", a, al); item_flat("amplifier_8")
ST7 = (["080c1c", "141c44", "202c60", "344688", "5870bc", "94a8dc", "dce4f4"], ["1c30a0", "3c5cf0", "6c90ff", "a8c4ff", "ffffff"])
for p_ in PARTS_: redye(Image.open(A+f"textures/item/refractory_suit_{p_}.png"), *ST7).save(A+f"textures/item/abyssal_suit_{p_}.png"); item_flat("abyssal_suit_"+p_)
for t_, p_ in (("head_armor", "helmet"), ("chest_armor", "chestplate"), ("leg_armor", "leggings"), ("foot_armor", "boots")): more(R+f"data/minecraft/tags/item/{t_}.json", ["abyssal_suit_"+p_])
# ====================================================================== инструменты: глубинный сплав, раздвоенные лезвия, между ними горит нептуний
exec(next(l for l in open("tools/gen_tools3d.py").read().split("\n") if l.startswith("def R(ax")))
SET["abyssal"] = {"metal": ["0a0e26", "161e4a", "26336c", "42549c", "7c90d0"], "edge": ["1c30a0", "3c5cf0", "7c9cff", "c0d4ff", "ffffff"], "grip": ["14181c", "242a30", "363e46", "4c5660", "68747e"], "trim": ["5c646c", "8c98a4", "b4c0cc", "d8e2ea", "ffffff"]}
GLOW |= {("abyssal", "edge")}
for m_, p_ in SET["abyssal"].items(): texture("abyssal", m_, p_)
def ashaft(top=11, low=-10):
    s = Shape("abyssal"); s.box("grip", -.7, low, .7, top, .7).box("edge", -.28, low+7.6, .28, top, .82)
    for k in range(4): s.box("trim", -.95, low+.8+k*1.9, .95, low+1.4+k*1.9, .95)
    return s.box("metal", -1.3, low-1.8, 1.3, low+.4, 1.3, 45).box("trim", -.6, low-3.2, .6, low-1.6, .6, 45)
s = ashaft(); s.box("metal", -1.8, 9.2, 1.8, 14.0, 1.4).box("trim", -2.1, 10.2, 2.1, 11.0, 1.65).box("trim", -2.1, 12.4, 2.1, 13.2, 1.65).box("edge", -.8, 11.1, .8, 12.3, 1.85, 45)
for d in (-1, 1): s.limb(d, d*1.6, 13.0, [(3.6, 1.3, .8, 0, "metal"), (3.8, 1.1, .65, 22.5, "metal"), (3.6, .8, .45, 45, "metal")]); s.limb(d, d*1.6, 10.8, [(3.4, .9, .7, 0, "metal"), (3.2, .8, .55, 22.5, "metal"), (2.4, .6, .4, 45, "metal")]); s.limb(d, d*1.8, 11.9, [(3.2, .5, .35, 0, "edge"), (3.3, .5, .3, 22.5, "edge"), (4.4, .4, .25, 45, "edge")])
s.save("abyssal_pickaxe")
s = ashaft(); s.box("metal", -1.6, 7.6, 1.6, 14.0, 1.3).box("trim", -1.9, 8.6, 1.9, 9.4, 1.55).box("trim", -1.9, 12.2, 1.9, 13.0, 1.55).box("edge", -.8, 10.0, .8, 11.6, 1.7, 45)
for d in (-1, 1): s.box("metal", d*3.3-1.7, 11.6, d*3.3+1.7, 14.2, .75).box("metal", d*3.3-1.7, 7.4, d*3.3+1.7, 10.0, .75).box("metal", d*5.7-1.0, 11.2, d*5.7+1.0, 15.6, .6).box("metal", d*5.7-1.0, 6.0, d*5.7+1.0, 10.4, .6).box("trim", d*7.1-.45, 5.0, d*7.1+.45, 16.6, .32).box("edge", d*4.2-1.8, 10.4, d*4.2+1.8, 11.2, .4)
s.save("abyssal_axe")
s = ashaft(8); s.box("metal", -1.5, 5.6, 1.5, 8.2, 1.2).box("trim", -1.8, 6.2, 1.8, 7.0, 1.45).box("metal", -3.2, 8.2, -.7, 14.2, .55).box("metal", .7, 8.2, 3.2, 14.2, .55).box("edge", -.5, 8.6, .5, 14.8, .4).box("trim", -3.7, 8.8, -3.2, 14.0, .32).box("trim", 3.2, 8.8, 3.7, 14.0, .32).box("trim", -2.6, 14.2, -.7, 15.4, .32).box("trim", .7, 14.2, 2.6, 15.4, .32); s.save("abyssal_shovel")
s = Shape("abyssal"); s.box("grip", -.8, -10.4, .8, -5.4, .8); [s.box("trim", -.98, y, .98, y+.5, .98) for y in (-9.6, -8.2, -6.8)]; s.box("metal", -1.2, -12.4, 1.2, -10.2, 1.0, 45).box("metal", -4.6, -5.4, 4.6, -4.2, 1.0).box("trim", -5.4, -5.0, -4.4, -2.0, .7).box("trim", 4.4, -5.0, 5.4, -2.0, .7).box("edge", -.9, -5.7, .9, -3.9, 1.25, 45)
s.box("metal", -2.4, -4.2, -.7, 11.0, .55).box("metal", .7, -4.2, 2.4, 11.0, .55).box("edge", -.45, -4.2, .45, 12.6, .38).box("trim", -3.0, -3.4, -2.4, 10.4, .3).box("trim", 2.4, -3.4, 3.0, 10.4, .3).box("metal", -2.0, 11.0, -.6, 13.6, .45).box("metal", .6, 11.0, 2.0, 13.6, .45).box("trim", -1.6, 13.6, -.6, 15.8, .3).box("trim", .6, 13.6, 1.6, 15.8, .3); s.save("abyssal_sword")
R = "src/main/resources/"
# ====================================================================== добыча и теги
KALL = [*KB_, *KO, "haumea_crystal"]; KDUST = ["pluto_tholin", "charon_dust", "mordor_tholin", "haumea_frost", "haumea_red", "methane_pebbles", "eris_snow"]
for n in [*KB_, "haumea_crystal", *KM_, "relic_drill"]: lt(n, {"type": "minecraft:item", "name": i(n)})
for m_ in ("plutonium", "cesium", "lutetium", "selenium", "holmium"): drop(m_+"_ore", "raw_"+m_, 1, 2)
dump(D+"loot_table/blocks/storm_crystal.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "conditions": [{"condition": "minecraft:block_state_property", "block": i("storm_crystal"), "properties": {"age": "3"}}], "entries": [{"type": "minecraft:item", "name": i("storm_diamond"), "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 2}}]}]}]})
more(TG+"mineable/pickaxe.json", [n for n in [*KALL, *KM_, "relic_drill", "storm_crystal"] if n not in KDUST]); more(TG+"mineable/shovel.json", KDUST)
for k in ("block", "item"): more(R+f"data/c/tags/{k}/ores.json", list(KO))
more(D+"tags/block/mars_ground.json", [n for n in KALL if n != "haumea_crystal"])
KROCK = {"pluto": "pluto_ice", "charon": "charon_ice", "haumea": "haumea_ice", "makemake": "makemake_ice", "eris": "eris_ice"}
for w_, l_ in KROCK.items(): tag("block", w_+"_ore_replaceables", [l_])
tag("block", "needs_tier_9", [*KO, "dawn_block", "dawn_plating", "dawn_panel"]); more(D+"tags/block/needs_tier_8.json", ["abyssal_panel"]); more(TG+"needs_diamond_tool.json", [*KO, *KM_])
for k in range(1, 10): tagraw(D+f"tags/block/incorrect_for_tier_{k}.json", ["#"+i(f"needs_tier_{j}") for j in range(2, 10) if j > k])
for t_ in ("pickaxes", "axes", "shovels", "swords"): more(R+f"data/minecraft/tags/item/{t_}.json", ["abyssal_"+t_[:-1]])
more(D+"tags/item/tier_8.json", ["amplifier_8", "abyssal_plate", "abyssal_panel", "abyssal_fin", "abyssal_nose_cone", "nitrogen_filter", "antimatter_engine", "containment_tank", "pluto_navigation_core", "antimatter_rod", "abyssal_upgrade", *["abyssal_"+k for k in ("pickaxe", "axe", "shovel", "sword")], *["abyssal_suit_"+k for k in PARTS_]])
RELICS = ["pluto_heart", "charon_key", "haumea_flywheel", "makemake_lens", "eris_apple"]
tag("item", "tier_9", ["relic_drill", *[m_+"_ingot" for m_ in ("plutonium", "cesium", "lutetium", "selenium", "holmium", "dawnsteel")], *[w_+"_sample" for w_ in KROCK], *RELICS, "dawnsteel_plate", "dawn_fin", "dawn_nose_cone", "dawn_filter", "dawn_engine", "earth_navigation_core", "dawn_block", "dawn_plating", "dawn_panel"])
# ====================================================================== рецепты
AI_, AP_, NI_, DI_, DP_ = "abyssal_ingot", "abyssal_plate", "neptunium_ingot", "dawnsteel_ingot", "dawnsteel_plate"
shaped("amplifier_8", ["PSP", "GCG", "PSP"], {"P": AP_, "G": NI_, "C": "amplifier_7", "S": "vanadium_ingot"})
shaped("abyssal_panel", ["PCP"], {"P": AP_, "C": "storm_diamond"}, 8); shaped("abyssal_plating_from_plate", ["PP", "PP"], {"P": AP_}, 16, "abyssal_plating")
shaped("abyssal_fin", [" P", "PP", "PC"], {"P": AP_, "C": NI_}, 4); shaped("abyssal_nose_cone", [" P ", "PGP", "PCP"], {"P": AP_, "G": DG, "C": NI_}); shaped("nitrogen_filter", [" N ", "SFS", " N "], {"N": "liquid_nitrogen_cell", "S": "scandium_ingot", "F": "biopolymer_filter"}, 2)
shaped("antimatter_engine", ["PCP", "MAM", "TET"], {"P": AP_, "C": NI_, "M": "magnet_coil", "A": "antimatter_cell", "T": CC, "E": "superionic_engine"}); shaped("containment_tank", ["TMT", "PGP", "TMT"], {"T": CC, "M": "magnet_coil", "P": AP_, "G": DG}); shaped("pluto_navigation_core", ["SDS", "CKC", "SDS"], {"S": "scandium_ingot", "D": "storm_diamond", "C": NI_, "K": "neptune_navigation_core"})
shaped("abyssal_upgrade", ["I I", " R ", "I I"], {"I": AI_, "R": TRD})
for k in ("pickaxe", "axe", "shovel", "sword"): rec(f"abyssal_{k}", {"type": "minecraft:smithing_transform", "template": {"item": i("abyssal_upgrade")}, "base": {"item": i("caelian_"+k)}, "addition": {"item": i(NI_ if k in ("pickaxe", "sword") else AI_)}, "result": {"id": i("abyssal_"+k), "count": 1}})
shaped("abyssal_suit_helmet", ["PNP", "SHS", "PGP"], {"P": AP_, "N": NI_, "S": "biopolymer", "H": "kronian_suit_helmet", "G": DG}); shaped("abyssal_suit_chestplate", ["PLP", "SHS", "PNP"], {"P": AP_, "N": NI_, "S": "biopolymer", "H": "kronian_suit_chestplate", "L": "liquid_nitrogen_cell"})
shaped("abyssal_suit_leggings", ["PNP", "SHS", "P P"], {"P": AP_, "N": NI_, "S": "biopolymer", "H": "kronian_suit_leggings"}); shaped("abyssal_suit_boots", ["PSP", "NHN"], {"P": AP_, "N": NI_, "S": "biopolymer", "H": "kronian_suit_boots"})
shaped("relic_drill", ["PMP", "DLD", "PFP"], {"P": AP_, "M": "magnet_coil", "D": "storm_diamond", "L": "mining_drill", "F": MF_})
shaped("dawn_plating", ["PP", "PP"], {"P": DP_}, 16); shaped("dawn_panel", ["PCP"], {"P": DP_, "C": "selenium_ingot"}, 8); shaped("dawn_block", ["PPP", "PPP", "PPP"], {"P": DI_}); shapeless("dawnsteel_from_block", ["dawn_block"], DI_, 9)
shaped("dawn_fin", [" P", "PP", "PC"], {"P": DP_, "C": "lutetium_ingot"}, 4); shaped("dawn_nose_cone", [" P ", "PLP", "PSP"], {"P": DP_, "L": "makemake_lens", "S": "selenium_ingot"}); shaped("dawn_filter", [" C ", "SFS", " C "], {"C": "cesium_ingot", "S": "selenium_ingot", "F": "nitrogen_filter"}, 2)
shaped("dawn_engine", ["PUP", "HEH", "PUP"], {"P": DP_, "U": "plutonium_ingot", "H": "holmium_ingot", "E": "antimatter_engine"}); shaped("earth_navigation_core", ["CDC", "RKR", "CDC"], {"C": "cesium_ingot", "D": DI_, "R": "earth_record", "K": "pluto_navigation_core"})
# ====================================================================== сундуки
_u = lambda a, b: {"type": "minecraft:uniform", "min": a, "max": b}
chest("aerostat", [{"rolls": 1, "entries": [e("storm_diamond", 1, 4, 7)]}, {"rolls": _u(4, 6), "entries": [e("skysteel_plate", 4, 2, 5), e("superionic_ice", 4, 2, 5), e("cryoconductor_ingot", 3, 2, 4), e("oxygen_canister", 4, 4, 8), e("biopolymer", 3, 2, 5), e("caelium_fragment", 2, 1, 2), e("minecraft:golden_carrot", 3, 6, 14), e("amplifier_5", 1, 1, 1), e("liquid_helium_cell", 2, 2, 4)]}])
chest("dwarf_camp", [{"rolls": 1, "entries": [e("antimatter_rod", 1, 1, 1), e("antimatter_cell", 1, 1, 2)]}, {"rolls": _u(4, 6), "entries": [e("abyssal_plate", 4, 2, 5), e("oxygen_canister", 4, 6, 12), e("minecraft:golden_carrot", 3, 8, 16), e("storm_diamond", 3, 1, 3), e("neptunium_ingot", 1, 1, 1), e("magnet_coil", 2, 1, 2), e("superionic_rod", 2, 1, 2)]}])
# ====================================================================== достижения
adv("aerostat", "uranus", "clathrate_ice", code, "challenge"); adv("abyssal", "neptune", AP_, has(AP_), "goal"); adv("abyssal_tools", "abyssal", "abyssal_pickaxe", has("abyssal_pickaxe"), "goal"); adv("suit7", "abyssal", "abyssal_suit_helmet", anyof("abyssal_suit"), "challenge"); adv("rocket8", "abyssal", "antimatter_engine", code, "challenge")
adv("pluto", "rocket8", "nitrogen_ice", code, "challenge"); adv("pluto_heart_walk", "pluto", "nitrogen_ice", code, "goal"); adv("wright_mons", "pluto", "pluto_ice", code, "goal"); adv("nitrogen_wind", "pluto", "pluto_tholin", code); adv("charon", "pluto", "charon_ice", code, "challenge"); adv("serenity", "charon", "mordor_tholin", code, "goal")
adv("haumea", "rocket8", "haumea_ice", code, "challenge"); adv("shard_field", "haumea", "haumea_crystal", code, "goal"); adv("makemake", "rocket8", "methane_pebbles", code, "challenge"); adv("eris", "rocket8", "eris_ice", code, "challenge"); adv("air_fall", "eris", "eris_snow", code, "goal"); adv("discord", "eris", "eris_deep_ice", code, "goal")
for n, w_ in zip(RELICS, KROCK): adv(n, w_, n, has(n), "goal")
adv("dawnsteel", "eris_apple", DI_, has(DI_), "goal"); adv("rocket9", "dawnsteel", "dawn_engine", code, "challenge")
# ====================================================================== миры
for w_ in QU_ZONES:
    dt = json.load(open(D+"dimension_type/callisto.json")); dt.update({"effects": i(w_), "ambient_light": .06})
    # на Хаумеа сутки свои: светом и небом управляет клиент, а обычное солнце стоит в зените
    if w_ == "haumea": dt["fixed_time"] = 6000
    dump(D+f"dimension_type/{w_}.json", dt)
KRK = {"pluto": seq(bed, top_(cond(is_("pluto_sputnik"), skin_(7, sm(-10.0, "pluto_ice", -.93), put("nitrogen_ice"))), cond(is_("pluto_blades"), seq(skin_(0, sm(.66, "pluto_tholin")), skin_(5, put("blade_ice")))), skin_(0, sm(.10, "pluto_tholin"), sm(.72, "nitrogen_ice")), skin_(2, sm(.42, "pluto_tholin"))), put("pluto_ice")),
       "charon": seq(bed, top_(cond(is_("charon_mordor"), skin_(2, sm(.80, "charon_ice"), put("mordor_tholin"))), cond(is_("charon_serenity"), seq(skin_(0, sm(.45, "charon_dust")), *layers(120, 60, ["charon_ice", "charon_ice", "charon_dust", "charon_ice", "ancient_ice", "charon_ice"]))), skin_(1, sm(.40, "charon_ice"), put("charon_dust"))), put("charon_ice")),
       "haumea": seq(bed, top_(cond(is_("haumea_spot"), skin_(3, sm(.70, "haumea_ice"), put("haumea_red"))), cond(is_("haumea_shards"), skin_(0, sm(.20, "haumea_frost"))), skin_(1, sm(.30, "haumea_ice"), put("haumea_frost"))), put("haumea_ice")),
       "makemake": seq(bed, top_(cond(is_("makemake_warm"), skin_(3, sm(.66, "makemake_ice"), put("makemake_tar"))), cond(is_("makemake_tholin"), skin_(1, sm(.46, "makemake_ice"), sm(-10.0, "pluto_tholin", -.30), put("methane_pebbles"))), skin_(2, sm(.60, "makemake_ice"), put("methane_pebbles"))), put("makemake_ice")),
       "eris": seq(bed, top_(cond(is_("eris_rift"), skin_(4, sm(.56, "eris_ice"), put("eris_deep_ice"))), cond(is_("eris_ridges"), skin_(0, sm(.16, "eris_snow"))), skin_(2, sm(.74, "eris_ice"), put("eris_snow"))), put("eris_ice"))}
KORE = {"pluto": "plutonium", "charon": "cesium", "haumea": "lutetium", "makemake": "selenium", "eris": "holmium"}
for w_, o_ in KORE.items(): hore(o_, o_+"_ore", 7, 14, 10, 130, w_+"_ore_replaceables")
for w_, zs in QU_ZONES.items():
    rf = lambda part: {"type": i("galilean_relief"), "noise": i("galilean"), "world": w_, "part": part}
    for p_ in ("height", "zone"): dump(D+f"worldgen/density_function/{w_}/{p_}.json", flat2(rf(p_)))
    gr_ = df("y_clamped_gradient", from_y=0, to_y=256, from_value=.8, to_value=-.8); dep_ = add(gr_, i(w_+"/height")); fin_ = add(mn(mul(5.0, dep_), tun_), df("y_clamped_gradient", from_y=0, to_y=9, from_value=1.2, to_value=0.0)); ns = json.loads(json.dumps(base_ns))
    ns["noise_router"].update({"continents": i(w_+"/zone"), "depth": dep_, "initial_density_without_jaggedness": mul(8.0, dep_), "final_density": df("squeeze", argument=mul(.64, df("interpolated", argument=df("blend_density", argument=fin_))))})
    ns["default_block"] = {"Name": i(KROCK[w_])}; ns["surface_rule"] = KRK[w_]; dump(D+f"worldgen/noise_settings/{w_}.json", ns); ent = []
    for k, n in enumerate(zs):
        ft = [[] for _ in range(11)]; ft[6] = [i("ore_"+KORE[w_])]; ft[7] = [i("galilean_decor")]
        dump(BIO+n+".json", {"has_precipitation": False, "temperature": 0.8, "downfall": 0.0, "effects": {"fog_color": 0, "sky_color": 0, "water_color": int("2c94c0", 16), "water_fog_color": int("06283c", 16), **mus("music_kuiper")}, "spawners": {}, "spawn_costs": {}, "carvers": {}, "features": ft})
        c0 = -.8+.4*k; ent.append({"biome": i(n), "parameters": {"temperature": 0.0, "humidity": 0.0, "continentalness": [round(c0-.2, 3), round(c0+.2, 3)], "erosion": 0.0, "weirdness": 0.0, "depth": 0.0, "offset": 0.0}})
    dump(D+f"dimension/{w_}.json", {"type": i(w_), "generator": {"type": "minecraft:noise", "settings": i(w_), "biome_source": {"type": "minecraft:multi_noise", "biomes": ent}}})
print("kuiper ok")
