"""7.0.0: Сатурн, Титан, Рея и Япет, жидкости и пыль колец, шестой уровень, «Вояджер», звёздный скафандр."""
import os
K_ZONES = {"titan": ("titan_dunes", "titan_highlands", "titan_lakes"), "rhea": ("rhea_plains", "rhea_cliffs", "rhea_basin"), "iapetus": ("iapetus_bright", "iapetus_dark", "iapetus_ridge")}
for n in ["saturn_clouds", *[z for l in K_ZONES.values() for z in l]]:
    if os.path.exists(f"src/main/resources/data/pocketsun/worldgen/biome/{n}.json"): os.remove(f"src/main/resources/data/pocketsun/worldgen/biome/{n}.json")
exec(open("tools/gen_jovian.py").read()); R = "src/main/resources/"
# ====================================================================== породы
TIC = ["4a3a30", "5e4a3c", "75604c", "8e765c", "a88e70"]; THS = ["7c4a1c", "9a5e24", "b87630", "d08e40", "e6aa5c"]; THC = ["5a3216", "74421c", "8e5626", "a86c34", "c0864a"]; MUD = ["1c1a1c", "282426", "363032", "463e3e", "584e4c"]
RHI = ["a4acb4", "bcc4ca", "d2d8dc", "e6eaec", "fafcfc"]; IAI = ["a8a094", "c0b8aa", "d6cec0", "e8e2d6", "faf6ee"]; IAD = ["100c0b", "1a1412", "261d19", "342822", "46362e"]
KB = {"titan_ice": crack(pits(soft(TIC, 8001, .25, .85), 8002, 7, .76, 1.14), 8003, "34281f", "c4a884", 5), "tholin_sand": pits(soft(THS, 8005, .55, .55), 8006, 4, .90, 1.08), "tholin_crust": crack(pits(soft(THC, 8009, .15, .85), 8010, 8, .74, 1.12), 8011, "3c200e", "d8a062", 6),
      "titan_mud": pits(soft(MUD, 8013, .1, .85), 8014, 8, .78, 1.18), "rhea_ice": crack(soft(RHI, 8017, .30, .75), 8018, "8894a0", "ffffff", 7), "rhea_frost": pits(soft(["c8ced4", "d8dee2", "e6eaee", "f2f5f7", "ffffff"], 8021, 0, .6), 8022, 5, .92, 1.03),
      "iapetus_ice": crack(pits(soft(IAI, 8025, .2, .8), 8026, 5, .84, 1.06), 8027, "8c8274", "ffffff", 4), "iapetus_frost": pits(soft(["d8d0c2", "e4ddd0", "eee8dd", "f7f3ea", "ffffff"], 8029, 0, .6), 8030, 6, .90, 1.03), "iapetus_dust": pits(soft(IAD, 8033, 0, .85), 8034, 9, .72, 1.35)}
for n, a in KB.items(): new[n] = grain(a, 8090, .03); save("block", n, new[n])
KO = {"tantalum_ore": (["fff0d0", "8ca4c0", "3c506c"], "lump", "titan_ice"), "hafnium_ore": (["f0fff0", "7cc88c", "2c7048"], "gem", "rhea_ice"), "ruthenium_ore": (["ffffff", "e86c5c", "8c2430"], "gem", "iapetus_ice")}
for n, (p, s_, b_) in KO.items(): save("block", n, ore3(p, s_, b_))
for n in [*KB, *KO]: model(n, "cube_all", {"all": n}); both(n)
for n in KB: dump(A+f"blockstates/{n}.json", {"variants": {"": [{"model": i("block/"+n), "y": y} for y in (0, 90, 180, 270)]}})
# ====================================================================== метан: тёмный янтарь с бегущими бликами
def liquid(n, frames, flow, t):
    S_ = 32 if flow else 16; fr = []
    for k in range(frames):
        ph = 2*np.pi*k/frames; yy2, xx2 = np.mgrid[0:S_, 0:S_]; u = 2*np.pi*xx2/16; v = 2*np.pi*yy2/16
        q = np.sin(u+1.3*np.sin(v+ph))+np.sin(2*v-u+ph+(2*ph if flow else 0))+.7*np.sin(2*u+v-ph)+.5*np.sin(3*u-2*v+2*ph)
        q = (q-q.min())/(q.max()-q.min()); im_ = np.zeros((S_, S_, 4))
        for y in range(S_):
            for x in range(S_): v_ = q[y, x]; im_[y, x] = (*(rgb("80441a")*(1-v_)+rgb("a4642a")*v_+(rgb("5c3814")*max(0, v_-.80)*1.6)), 196)          # почти гладкий: большое озеро не должно рябить клеткой
        fr.append(im_)
    Image.fromarray(np.vstack(fr).clip(0, 255).astype("uint8"), "RGBA").save(A+f"textures/block/{n}.png"); dump(A+f"textures/block/{n}.png.mcmeta", {"animation": {"frametime": t, "interpolate": True}})
liquid("liquid_methane_still", 16, False, 4); liquid("liquid_methane_flow", 16, True, 2)
dump(A+"models/block/liquid_methane.json", {"textures": {"particle": i("block/liquid_methane_still")}}); state("liquid_methane", {"": {"model": i("block/liquid_methane")}})
bk = np.array(Image.open(A+"textures/item/acid_bucket.png").convert("RGBA")) if os.path.exists(A+"textures/item/acid_bucket.png") else None
art("liquid_methane_bucket", ["................", "................", "................", "....kkkkkkkk....", "...kGmMmmMmGk...", "..kGkmmMmmmkGk..", "..kWkkkkkkkkgk..", "..kWGGgggggggk..", "...kWGgggggdk...", "...kWGgggggdk...", "...kWGgggggdk...", "....kWGgggdk....", "....kWGgggdk....", ".....kggddk.....", "......kkkk......", "................"], {"k": "202020", "G": "d8d8d8", "W": "ffffff", "g": "a0a0a0", "d": "686868", "m": "965016", "M": "ffc070"})
# ====================================================================== жизнь под корой Титана
LM = ["0c2838", "123c4c", "1a5460", "24746e", "40a888", "90f0b0"]; r_ = rnd(8111); a = soft(LM[:4], 8112, 0, .95)
for y in range(16):
    for x in range(16):
        if r_[y, x] > .92: a[y, x] = rgb(LM[5])
        elif r_[y, x] > .80: a[y, x] = rgb(LM[4])
save("block", "lumen_moss", a)
def coral(name, p, seed):
    a = np.zeros((16, 16, 3)); r_ = rnd(seed); q = np.sin(xx_*np.pi/4+1.6*np.sin(yy_*np.pi/8))+np.sin(yy_*np.pi/4+1.6*np.sin(xx_*np.pi/8+2))
    for y in range(16):
        for x in range(16): a[y, x] = rgb(p[int(np.clip((q[y, x]+2)/4*4.4+(r_[y, x]-.5)*1.1, 0, 4))])
    save("block", name, a)
coral("reef_coral", ["6c1c48", "a03064", "d84c80", "ff84a0", "ffd0cc"], 8121); coral("golden_reef_coral", ["6c3c0c", "a86414", "e09428", "ffc860", "fff0b4"], 8123)
a = np.zeros((16, 16, 3)); r_ = rnd(8131)
for y in range(16):
    for x in range(16): d = np.hypot((x % 8)-3.5, (y % 8)-3.5); a[y, x] = rgb(["fffbe0", "ffe898", "ffc850", "e89828", "a85c14"][int(np.clip(d*.95+(r_[y, x]-.5), 0, 4))])
save("block", "amber_light", a); pulse("amber_light", .82, t=8)
a = canvas(["241040", "381c60", "542c88", "7844b0", "a870dc", "dcb0ff"], 1); r_ = rnd(8141)
for y in range(16):
    for x in range(16): a[y, x] = rgb(["381c60", "542c88", "7844b0", "a870dc"][int(np.clip(1.2+1.2*np.sin(x*.9+y*.4)+(r_[y, x]-.5)*1.6, 0, 3))])
for x, y, z in ((3, 3, 1), (11, 5, 2), (6, 11, 2), (13, 13, 1), (1, 9, 1)):
    for q_ in range(-z, z+1):
        for w_ in range(-z, z+1):
            if abs(q_)+abs(w_) <= z: a[(y+q_) % 16, (x+w_) % 16] = rgb("ffe8b0" if q_ == w_ == 0 else "ffb8e8")
save("block", "lantern_cap", a)
a = canvas(["8c7c74", "a89890", "c4b4a8", "dccec0", "efe6da", "fffaf0"], 2); r_ = rnd(8151)
for x in range(16): a[:, x] = c_(["8c7c74", "a89890", "c4b4a8", "dccec0", "efe6da", "fffaf0"], [1, 3, 4, 3, 2, 1, 3, 4, 4, 3, 2, 1, 2, 4, 3, 2][x])
for y in range(16):
    for x in range(16):
        if r_[y, x] > .93: a[y, x] = rgb("a8ffd8")
save("block", "lantern_stem", a); a = canvas(["8c7c74", "a89890", "c4b4a8", "dccec0", "efe6da", "fffaf0"], 3); bevel(a, 0, 0, 15, 15, ["8c7c74", "a89890", "c4b4a8", "dccec0", "efe6da", "fffaf0"], 2); bevel(a, 4, 4, 11, 11, ["8c7c74", "a89890", "c4b4a8", "dccec0", "efe6da", "fffaf0"], 3); rect(a, 7, 7, 8, 8, rgb("a8ffd8")); save("block", "lantern_stem_top", a)
for n in ("lumen_moss", "reef_coral", "golden_reef_coral", "amber_light", "lantern_cap"): model(n, "cube_all", {"all": n}); both(n)
model("lantern_stem", "cube_column", {"side": "lantern_stem", "end": "lantern_stem_top"}); state("lantern_stem", {"axis=y": {"model": i("block/lantern_stem")}, "axis=x": {"model": i("block/lantern_stem"), "x": 90, "y": 90}, "axis=z": {"model": i("block/lantern_stem"), "x": 90}}); item_block("lantern_stem")
CP = {"g": "1a5460", "G": "0c2838", "l": "24a088", "L": "7cf0b8", "w": "f0fff0", "a": "e89828", "A": "ffc850", "Y": "fffbe0", "p": "a03084", "P": "f070c0", "W": "ffd8f4", "v": "2c5c8c", "V": "5cb0e8"}
ART = {"glow_frond": ["................", ".........L......", "..L.....Ll......", "..lL....lL...L..", "...l...Ll...Ll..", "L..lL..lL..Ll...", "lL..l..l...lL...", ".lL.lL.lL.Ll..L.", "..l..l.l..l..Ll.", "..lL.lgl.Ll.Ll..", "...lgg.g.l.Ll...", "...Gg.gggggl....", "....gg.ggGg.....", ".....gggGg......", "......GgG.......", "......GgG......."],
       "amber_bulb": ["................", "................", "......aaaa......", ".....aAAAAa.....", "....aAYYAAAa....", "....aAYAAAAa....", "....aAAAAAAa....", ".....aAAAAa.....", "......aaaa......", ".......gG.......", "..Ll...gG...lL..", "...ll..gG..ll...", "....lg.gG.gl....", ".....gggGgg.....", "......ggGg......", ".......gG......."],
       "star_lily": ["................", ".......P........", "...P..PWP..P....", "...PPpPWPpPP....", "....PWpPpWP.....", "..PPPpAYApPPP...", ".PWWPPYwYPPWWP..", "..PPPpAYApPPP...", "....PWpPpWP.....", "...PPpPgPpPP....", "...P..PgP..P....", ".......gG.......", "..l....gG...l...", "...lg..gG.gl....", "....gggGGgg.....", "......ggG......."],
       "lumen_vine": [".......gG.......", ".......gG.......", ".....l.gG.......", "....lLlgG.......", ".....l.gGgl.....", ".......gG.lL....", ".......gG..l....", "...l...gG.......", "..lLlggGg.......", "...l...gG.......", ".......gGgl.....", ".......gG.lLl...", "......AgG..l....", ".....AYAG.......", "......AgG.......", ".......gG......."],
       "reef_grass": ["..V.............", "..vV.....V......", "...v....Vv...V..", "...vV...v...Vv..", "....v..Vv...v...", "V...vV.v...Vv...", "vV...v.vV..v....", ".v...vVv.V.vV...", ".vV..vvv.vvv....", "..v...vv..v.....", "..vV..vv.Vv..V..", "...vv.vv.v..Vv..", "....vvvvvv.vv...", ".....vvvvvvv....", "......vvvv......", "......vvvv......"],
       "reef_fan": ["................", "..P...P..P...P..", "..pP.Pp..pP.Pp..", "P..pPp.PP.pPp..P", "pP..p.PppP.p..Pp", ".pP.pPp..pPp.Pp.", "..ppPp.PP.pPpp..", "P..pp.PppP.pp..P", "pPpPpPp..pPpPpPp", ".ppp.pp..pp.ppp.", "...pp.pPPp.pp...", "....pppppppp....", "......pppp......", ".......pp.......", ".......pp.......", "......pppp......"]}
for n, rows in ART.items():
    art(n, rows, CP); shutil.copy(A+f"textures/item/{n}.png", A+f"textures/block/{n}.png"); dump(A+f"models/block/{n}.json", {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": i("block/"+n)}}); state(n, {"": {"model": i("block/"+n)}})
for n, c1, c2 in (("lumen_jelly", "8c60d0", "ffdcf0"), ("shellback", "3c5450", "8affd0"), ("skitter", "2c3a50", "a8ff70"), ("cave_stalker", "2a2234", "ff5a78"), ("glimfish", "2c84a4", "ff8c94"), ("leviathan", "1e2a4c", "6cc8ff"), ("tube_worm", "d0c4b0", "e05c78")): egg(n+"_spawn_egg", c1, c2); item_flat(n+"_spawn_egg")
# ====================================================================== металл и плиты шестого уровня
RC = ["5c5a62", "84828a", "acaab0", "cecccf", "e8e6e4", "ffffff"]; KG = ["4a3210", "7c5818", "b48428", "e4b444", "ffdc84", "fff8d8"]; KD = ["16141c", "24222c", "34323e", "484654", "605e6e", "84829a"]
a = np.zeros((16, 16, 3)); r_ = rnd(8203); RB = [1, 2, 2, 3, 1, 3, 4, 4, 3, 4, 5, 1, 3, 3, 2, 1]          # кольца Сатурна, если смотреть сбоку
for y in range(16):
    for x in range(16): d = np.hypot(x-7.5, (y-7.5)*1.0); a[y, x] = c_(KG, int(np.clip(RB[int(min(15, d*1.7))]+(r_[y, x] > .9)-(r_[y, x] < .08), 0, 5)))
bevel(a, 0, 0, 15, 15, KG, 3, False); save("block", "kronium_block", a); pulse("kronium_block", .80, t=6)
a = canvas(RC, 3); bevel(a, 0, 0, 15, 15, RC, 4); [rect(a, 1, y, 14, y, c_(RC, 2 if y % 5 == 2 else 5)) for y in (2, 3, 7, 8, 12, 13)]; save("block", "ring_ceramic_block", grain(a, 8207, .02))
a = canvas(RC, 3); bevel(a, 0, 0, 7, 7, RC, 3); bevel(a, 8, 0, 15, 7, RC, 4); bevel(a, 0, 8, 15, 15, RC, 3); rect(a, 0, 7, 15, 7, rgb("d8a83c")); [a.__setitem__((y, x), c_(KG, 4)) for x, y in ((2, 10), (13, 10), (2, 13), (13, 13))]; save("block", "kronian_plating", grain(a, 8211, .02))
a = canvas(KD, 1); bevel(a, 0, 0, 15, 15, RC, 4); rect(a, 2, 2, 13, 13, c_(KD, 0)); bevel(a, 3, 3, 12, 12, KD, 2); [rect(a, 3, y, 12, y, rgb("ffd25a")) for y in (5, 10)]; [rect(a, 6, y, 9, y, rgb("fffbe0")) for y in (5, 10)]; rect(a, 6, 7, 9, 8, rgb("7ce8ff")); save("block", "kronian_panel", a); pulse("kronian_panel", .72, t=7)
KM = ["kronium_block", "ring_ceramic_block", "kronian_plating", "kronian_panel"]
for n in KM: model(n, "cube_all", {"all": n}); both(n)
families(("kronian_plating",)); R = "src/main/resources/"
# ====================================================================== станки
def kbase(): a = canvas(RC, 2); bevel(a, 0, 0, 15, 15, RC, 4); rect(a, 2, 2, 13, 13, c_(RC, 3)); [bevel(a, x, y, x+2, y+2, KG, 3) for x in (0, 13) for y in (0, 13)]; return a
a = kbase(); [rect(a, 4, y, 11, y, c_(RC, 1)) for y in (6, 8, 10)]; rect(a, 3, 3, 12, 3, rgb("d8a83c")); save("block", "kronian_side", grain(a, 8221, .02))
a = kbase(); bevel(a, 3, 3, 12, 12, RC, 3); rect(a, 6, 6, 9, 9, c_(KD, 1)); rect(a, 7, 7, 8, 8, rgb("ffd25a")); save("block", "kronian_top", grain(a, 8222, .02))
a = canvas(RC, 3); bevel(a, 0, 0, 15, 15, RC, 4); save("block", "kronian_metal", grain(a, 8223, .03)); save("block", "kronian_dark", grain(canvas(KD, 1), 8224, .06)); a = canvas(KG, 3); bevel(a, 0, 0, 15, 15, KG, 3); save("block", "kronian_gold", grain(a, 8225, .03))
fr = {}
for on in (0, 1):
    s_ = "_on" if on else ""
    # печь керамики: свод с жаром и три струйки пыли
    a = kbase()
    for y in range(4, 13):
        for x in range(3, 13):
            if y >= 7 or np.hypot(x-7.5, y-8) < 4.9:
                h_ = (y-4)/8; a[y, x] = rgb((["3c1408", "8c2c0c", "e06818", "ffb848", "fff4c0"] if on else ["100e14", "16141a", "1c1a20", "242028", "2c2830"])[int(np.clip(h_*4.2+np.sin(x*1.9)*.5, 0, 4))])
    for x, c in ((5, "e8dcc0"), (7, "ffe0a0"), (10, "b0a898")): rect(a, x, 4 if x == 7 else 5, x, 11, rgb(c)*(1 if on else .55))
    fr["ring_kiln"+s_] = lamp_(a, on, "58ff8c")
    # каскад: вложенные кольца, в середине точка
    a = kbase(); rect(a, 2, 2, 13, 13, rgb("0a0a12"))
    for y in range(2, 14):
        for x in range(2, 14):
            d = np.hypot(x-7.5, y-7.5); an = np.arctan2(y-7.5, x-7.5)
            if abs(d-5.3) < .6: a[y, x] = rgb("ffd25a" if on else "7c5818")
            elif abs(d-3.4) < .55 and np.sin(an*3+on) > -.5: a[y, x] = rgb("7ce8ff" if on else "2c5464")
            elif d < 1.5: a[y, x] = rgb("ffffff" if on else "484654")
    fr["quantum_cascade"+s_] = lamp_(a, on, "58ff8c")
for n, a in fr.items(): save("block", n+"_front", a)
for n in ("ring_kiln_on", "quantum_cascade_on"): pulse(n+"_front", .72, t=3)
for n in ("ring_kiln", "quantum_cascade"):
    for s_ in ("", "_on"): dump(A+f"models/block/{n}{s_}.json", {"parent": "minecraft:block/orientable", "textures": {"front": i(f"block/{n}{s_}_front"), "side": i("block/kronian_side"), "top": i("block/kronian_top")}})
    lit4(n)
KX = {"metal": "kronian_metal", "dark": "kronian_dark", "gold": "kronian_gold", "side": "kronian_side", "top": "kronian_top", "particle": "kronian_side"}; GO_ = fa("#gold")
for nm, c0_ in (("helium_pool", ["28404c", "34525e", "446874", "56808c"]), ("helium_pool_on", ["58b8d8", "94e4f4", "d0fbff", "ffffff"]), ("methane_core", ["3c200c", "4c2a10", "5c3414", "6c401c"]), ("methane_core_on", ["965016", "d08030", "ffb860", "fff0c8"])):
    a = np.zeros((16, 16, 3)); r_ = rnd(8231)
    for y in range(16):
        for x in range(16): a[y, x] = rgb(c0_[int(np.clip(1.6+1.5*np.sin(x*.8+1.2*np.sin(y*.7))+(r_[y, x]-.5), 0, 3))])
    save("block", nm, a)
pulse("helium_pool_on", .8, t=4); pulse("methane_core_on", .78, t=4)
base_ = lambda h: el([0, 0, 0], [16, h, 16], {**{f: {"texture": "#side", "uv": [0, 16-h, 16, 16]} for f in S4}, "up": {"texture": "#top"}, "down": {"texture": "#dark", "cullface": "down"}})
def condenser(on): return [base_(4), glowing(el([4, 4, 4], [12, 11, 12], {f: {"texture": "#pool", "uv": [4, 4, 12, 11]} for f in allf}), on)]+[el([x, 4, z], [x+2, 13, z+2], GO_) for x in (2, 12) for z in (2, 12)]+[el([1.5, 11, 1.5], [14.5, 12.4, 14.5], M_)]+[el([.4, 13+k*.01, .8+k*2.6], [15.6, 16, 1.6+k*2.6], D_ if k % 2 else M_) for k in range(6)]
def pump(on): return [base_(3), el([3, 3, 3], [13, 5, 13], M_), glowing(el([4, 5, 4], [12, 12, 12], {f: {"texture": "#pool", "uv": [4, 4, 12, 11]} for f in allf}), on), el([3, 12, 3], [13, 14, 13], M_), el([6.5, 14, 6.5], [9.5, 16, 9.5], GO_), el([7, 6, 12], [9, 8, 16], D_), el([7, 6, 0], [9, 8, 4], D_), el([12, 6, 7], [16, 8, 9], D_), el([0, 6, 7], [4, 8, 9], D_)]+[el([x, 5, z], [x+1.6, 12, z+1.6], GO_) for x in (3, 11.4) for z in (3, 11.4)]
drone_ = [el([5, 5, 5], [11, 9, 11], M_), el([6, 9, 6], [10, 10.4, 10], GO_), el([-1, 6.4, 7], [5, 7.2, 9], {f: {"texture": "#wing", "uv": [0, 0, 16, 6]} for f in allf}), el([11, 6.4, 7], [17, 7.2, 9], {f: {"texture": "#wing", "uv": [0, 0, 16, 6]} for f in allf}), el([6.4, 5.6, 2.6], [9.6, 8.4, 5], D_), el([4.6, 4, 4.6], [5.8, 6, 5.8], D_), el([10.2, 4, 4.6], [11.4, 6, 5.8], D_), el([4.6, 4, 10.2], [5.8, 6, 11.4], D_), el([10.2, 4, 10.2], [11.4, 6, 11.4], D_)]
a = canvas(KD, 1); bevel(a, 0, 0, 15, 15, RC, 3)
for y in range(16):
    for x in range(16):
        d = np.hypot(x-7.5, y-7.5)
        if 6.2 < d < 7.2: a[y, x] = rgb("e8dcc0")
        elif 4.6 < d < 5.8: a[y, x] = rgb("ffe0a0")
        elif 3.4 < d < 4.2: a[y, x] = rgb("8c8478")
        elif d < 2: a[y, x] = rgb("7ce8ff")
save("block", "ring_dock_top", a)
def dock(on): return [{**base_(4), "faces": {**base_(4)["faces"], "up": {"texture": "#ring"}}}]+[el([x, 4, z], [x+1.6, 7, z+1.6], GO_) for x in (.4, 14) for z in (.4, 14)]+([] if on else drone_)
for nm, f_, t_ in (("helium_condenser", condenser, "helium_pool"), ("methane_pump", pump, "methane_core"), ("ring_harvester", dock, "helium_pool")):
    for on in (0, 1): boxmodel(nm+("_on" if on else ""), f_(on), {**KX, "pool": t_+("_on" if on else ""), "ring": "ring_dock_top", "wing": "solar_panel_top"})
    lit4(nm)
KS = ["helium_condenser", "methane_pump", "ring_harvester", "ring_kiln", "quantum_cascade"]
# ====================================================================== «Вояджер»: шестиугольный корпус, тарелка, штанга с батареями и магнитометр
VT = {**KX, "white": "ring_ceramic_block", "gold2": "kronium_block"}; WH = fa("#white"); G2 = fa("#gold")
def dish(z): return [el([1, z, 1], [15, z+1, 15], WH), el([-1, z+1, -1], [17, z+2, 17], WH), el([6.8, z+2, 6.8], [9.2, z+5.4, 9.2], M_), el([6.2, z+5.4, 6.2], [9.8, z+6.2, 9.8], G2)]
voy = [el([4, 3, 5], [12, 7, 11], G2), el([5, 3, 4], [11, 7, 12], G2), el([6, 7, 6], [10, 9, 10], D_), *dish(9), el([12, 4.4, 7.4], [22, 5.2, 8.2], M_), el([17, 3.4, 6.6], [24, 6.2, 9], D_), el([-14, 4.6, 7.6], [4, 5.2, 8.2], M_), el([-9, 3.6, 6.8], [-5, 6.4, 9.2], M_), el([-6, 6.4, 7.2], [-4.6, 8, 8.8], D_), el([5.6, 0, 5.6], [10.4, 3, 10.4], D_), el([7.2, 3.6, 3.7], [10, 6.4, 4], G2)]
boxmodel("voyager_flying", voy, VT)
view_ = lambda sc, ty=0: {"gui": {"rotation": [28, 215, 0], "translation": [0, ty, 0], "scale": [sc]*3}, "ground": {"scale": [.3]*3, "translation": [0, 3, 0]}, "fixed": {"scale": [.55]*3}, "firstperson_righthand": {"scale": [.36]*3, "rotation": [0, 45, 0]}, "thirdperson_righthand": {"scale": [.34]*3, "rotation": [75, 45, 0], "translation": [0, 2.5, 0]}}
itm = lambda n, els, tx, sc, ty=0: dump(A+f"models/item/{n}.json", {"parent": "minecraft:block/block", "textures": {k: i("block/"+v) for k, v in tx.items()}, "elements": els, "display": view_(sc, ty)})
itm("voyager_craft", voy, VT, .42, -.6); itm("voyager_dish", dish(5), VT, .60)
itm("voyager_rtg", [el([5, 1, 5], [11, 15, 11], D_), *[el([4, 2+k*4.4, 4], [12, 3.2+k*4.4, 12], GO_) for k in range(3)], el([7.4, 2, 2.4], [8.6, 14, 13.6], M_), el([2.4, 2, 7.4], [13.6, 14, 8.6], M_)], KX, .62)
art("golden_record", ["................", ".....kkkkkk.....", "...kkGGYYYGkk...", "..kGGgGGGGYYGk..", "..kGgGgggGGYGk..", ".kGgGgGGGgGGYGk.", ".kGgGGkkkkGgGGk.", ".kGGgGkWWkGgGGk.", ".kGGgGkWWkGgGGk.", ".kYGgGkkkkGgGGk.", ".kYGGgGGGGgGgGk.", "..kYGGgggggGgk..", "..kGYYGGGGGgGk..", "...kkGYYGGGkk...", ".....kkkkkk.....", "................"], {"k": "4a3210", "g": "b48428", "G": "e4b444", "Y": "fff0a8", "W": "2c2418"})
art("voyager_tablet", ["................", ".kkkkkkkkkkkkkk.", ".kWWWWWWWWWWWGk.", ".kWnnnnnnnnnnGk.", ".kWnnnsnnnynnGk.", ".kWnsnnooonnnGk.", ".kWnnnoOOOonnGk.", ".kWnrrOOOoorrGk.", ".kWrrroOoorrnGk.", ".kWnnnnooonnnGk.", ".kWnsnnnnnnsnGk.", ".kWnnnnnnnnnnGk.", ".kWGGGGccGGGGGk.", ".kGGGGGGGGGGGGk.", ".kkkkkkkkkkkkkk.", "................"], {"k": "16141c", "W": "ffffff", "G": "acaab0", "n": "0c1024", "s": "ffffff", "y": "a8c8ff", "o": "c08c48", "O": "f4d494", "r": "d8b880", "c": "7ce8ff"})
# ====================================================================== предметы
cell_("saturn_gas", ("8c6c30", "d8b468", "fff0c0")); cell_("deuterium_cell", ("6c2c9c", "b868f0", "f0d4ff")); cell_("liquid_helium_cell", ("3c98b8", "a0ecfc", "ffffff"), ("0c2c3c", "5890a8", "b0e0ec", "ffffff")); cell_("liquid_methane_cell", ("7a3c10", "d08030", "ffd090"), ("2c1c10", "7c6450", "b8a088", "f4e8d8"))
def powder(name, p): art(name, ["................", "................", "................", ".......h........", "......hWh.......", "....w.hmh..w....", ".....hmWmh......", "....hmmmmmh.....", "...hmWmmmWmh....", "..hmmmmdmmmmh...", "..hmmdmmmmdmmh..", ".hmmmmmmdmmmmmh.", ".hdmmdmmmmmdmdh.", "..hhddddddddhh..", "....hhhhhhhh....", "................"], dict(zip("hdmWw", p)))
powder("ring_dust_a", ("5c564c", "a89c88", "d8ccb4", "ffffff", "fff8e4")); powder("ring_dust_b", ("6c4c1c", "c08c3c", "f0c478", "fff4cc", "ffe0a0")); powder("ring_dust_c", ("24222a", "4c4850", "7c7680", "d8d0e0", "b0a8b8"))
art("kronium_fragment", ["................", ".....kk.........", "....kYYk..kk....", "...kYWYgkkYgk...", "...kYYggkYWgk...", "..kYWYggkYYgdk..", "..kYYgggkYggdk..", "..kYYggdkgggdk..", ".kkgggddkggddkk.", "kYkggdddkgddkYgk", "kYgkgddkkddkYWgk", "kYggkddkkdkYYggk", ".kggdkkkkkkggdk.", "..kgddk..kgddk..", "...kkk....kkk...", "................"], {"k": "4a3210", "W": "ffffff", "Y": "fff0a0", "g": "e4b444", "d": "9c6c1c"})
art("deuterium_ice", ["................", "......kkkk......", "....kkWWWckk....", "...kWWWccccck...", "..kWWcccpcccbk..", "..kWcccpPpccbk..", ".kWWccpPWPpcbbk.", ".kWcccPWWWPcbbk.", ".kWcccpPWPpcbbk.", ".kccccc pPpccbbk.".replace(" ", ""), "..kccccpcccbbk..", "..kcccccccbbbk..", "...kbbccbbbbk...", "....kkbbbbkk....", "......kkkk......", "................"], {"k": "1c3c5c", "W": "ffffff", "c": "c0f0fc", "b": "70b8dc", "p": "a860e8", "P": "e0b0ff"})
art("ring_ceramic", ["................", "................", ".....kkkkkk.....", "...kkWWWWWwkk...", "..kWWwwggggwwk..", ".kWwwgkkkkkgwwk.", ".kWwgk....kgwbk.", ".kWwgk....kgwbk.", ".kWwwgkkkkkgwbk.", ".kwWwwggggwwbbk.", ".kbwwwwwwwwbbbk.", "..kbbwwwwbbbbk..", "...kkbbbbbbkk...", ".....kkkkkk.....", "................", "................"], {"k": "4c4a52", "W": "ffffff", "w": "e8e6e4", "g": "e4b444", "b": "acaab0"})
art("amber_resin", ["................", "................", ".......kk.......", "......kWYk......", ".....kWYYk......", ".....kYYYYk.....", "....kYYaaYk.....", "...kYWYaaaYk....", "...kYYaabaak....", "..kYYaabbaaak...", "..kYaaabaaaak...", "..kYaaaaaaaok...", "...kaaaaaaok....", "....kkaaokk.....", "......kkk.......", "................"], {"k": "6c3408", "W": "ffffff", "Y": "ffe490", "a": "ffb43c", "b": "7c4410", "o": "d07818"})
art("lumen_jelly", ["................", "................", ".....vvvvvv.....", "...vvPPPPPPvv...", "..vPPWWPPPPPPv..", ".vPPWPPyYyPPPPv.", ".vPPPPyYWYyPPPv.", ".vPPPPPyYyPPPPv.", ".vpPPPPPPPPPPpv.", "..vppPPPPPPppv..", "...vvppppppvv...", ".....vvvvvv.....", "................", "................", "................", "................"], {"v": "4a2a78", "p": "8c60d0", "P": "b48cf0", "W": "f4ecff", "y": "ffd070", "Y": "fff0b8"})
FISH = ["................", "................", "..........kk....", ".....kkkkkfk....", "...kkcCCCCkkk...", "..kcCCCCCCCckk.k", ".kcWkCCyyyCCckfk", ".kcCCCyYYYyCCcfk", ".kccCCCyyyCCckfk", "..kbccCCCCcbkkkk", "...kkbbbbbbkk..k", ".....kkfkkk.....", "......kfk.......", ".......k........", "................", "................"]
art("raw_glimfish", FISH, {"k": "0c2438", "c": "1e5c80", "C": "50b0c4", "b": "98e0e0", "W": "ffffff", "f": "ff8c94", "y": "7cf8ff", "Y": "ffffff"}); art("cooked_glimfish", FISH, {"k": "3c1c0c", "c": "8c4c1c", "C": "d08c44", "b": "f0c484", "W": "ffffff", "f": "a8582c", "y": "ffe098", "Y": "fff8d8"})
def kron(src, name, cold=False):                                        # синева Юпитера светлеет до керамики колец, бирюза становится золотом
    a = np.array(Image.open(A+f"textures/item/{src}.png").convert("RGBA")).astype(float)[:16]; al = a[..., 3] > 0; out = np.zeros((16, 16, 3)); lum = a[..., :3].sum(2)/765; hi, lo = a[..., :3].max(2), a[..., :3].min(2)
    acc = al & ((a[..., 1]-a[..., 0] > 60) & (a[..., 1] > a[..., 2]*.88) | (a[..., 0]-a[..., 2] > 60)); met = al & ~acc
    for y, x in zip(*np.where(al)):
        if lum[y, x] < .075: out[y, x] = rgb("2c2a34"); continue
        m_ = acc if acc[y, x] else met; l0, l1 = lum[m_].min(), lum[m_].max(); k = (lum[y, x]-l0)/max(.05, l1-l0)
        out[y, x] = rgb((["2c98b8", "5cd0ec", "a0f0ff", "dcfcff", "ffffff"] if cold else KG[1:])[int(k*4)]) if acc[y, x] else rgb(RC[1+int(k**1.1*4)])
    save("item", name, out, al.astype(float)); item_flat(name)
for s_, n in (("jovian_fin", "kronian_fin"), ("jovian_nose_cone", "kronian_nose_cone"), ("fusion_engine", "helion_engine"), ("metallic_tank", "superfluid_tank"), ("saturn_navigation_core", "uranus_navigation_core")): kron(s_, n, n in ("superfluid_tank", "uranus_navigation_core"))
kron("plasma_rod", "helion_rod"); tint("vacuum_filter", "ruthenium_filter", ["3c1418", "8c2430", "e86c5c", "ffd0b8", "ffffff"])
TAP, HFP, RUP, SAP = ["2c3a50", "50668a", "8098b8", "b4c8dc", "ffffff"], ["1c4c34", "38805c", "70bc88", "b0ecbc", "f8fff8"], ["5c1824", "983440", "d86058", "ffa48c", "fff0e8"], ["5c4014", "947030", "cca858", "f0d898", "fffbe8"]
for m_, p_ in (("tantalum", TAP), ("hafnium", HFP), ("ruthenium", RUP), ("saturnite", SAP)): tint("raw_titanium", "raw_"+m_, p_); tint("titanium_ingot", m_+"_ingot", p_); smelt(m_+"_ingot", "raw_"+m_, m_+"_ingot", 4)
tint("titanium_ingot", "tanhaf_ingot", ["24404c", "407c7c", "6cb4a0", "acdcb8", "f4fff0"]); tint("titanium_ingot", "ringsteel_ingot", RC[1:]); tint("titanium_plate", "ringsteel_plate", RC[1:]); tint("titanium_ingot", "kronium_ingot", KG[1:])
im = Image.open(A+"textures/item/jovian_upgrade.png").convert("RGBA"); px_ = np.array(im); sw = {"101c30": "2c2410", "1c4468": "8c6c34", "4c90c0": "e4c070", "385694": "acaab0", "a4c8ec": "ffffff", "34e0c4": "7ce8ff"}
for y, x in zip(*np.where(px_[..., 3] > 0)): px_[y, x, :3] = rgb(sw.get("%02x%02x%02x" % tuple(px_[y, x, :3]), "ffffff"))
Image.fromarray(px_).save(A+"textures/item/kronian_upgrade.png"); item_flat("kronian_upgrade")
# скафандры: звёздный (четвёртый) - светлая солнечная сталь и янтарь, кроносовый (шестой) - белая керамика и золото
def redye(im, metal, glow):
    a = np.array(im.convert("RGBA")).astype(float); out = a.copy()
    for y, x in zip(*np.where(a[..., 3] > 0)):
        r__, g__, b_ = a[y, x, :3]; l_ = (r__+g__+b_)/765
        out[y, x, :3] = rgb(glow[min(4, int(l_*5.4))]) if max(r__, g__, b_)-min(r__, g__, b_) > 60 else rgb(metal[min(6, int(l_**1.05*8.2))])
    return Image.fromarray(out.astype("uint8"), "RGBA")
ST4 = (["2a2018", "463828", "6e5c44", "9a8462", "c2ac84", "e4d4b0", "fffbec"], ["c04c10", "f08820", "ffc040", "ffe898", "ffffff"]); ST6 = (["24222c", "56545e", "908e96", "b8b6bc", "d8d6d6", "eeece8", "ffffff"], ["a8741c", "e0a838", "ffd25a", "ffe89c", "fffbe0"])
for l_ in (1, 2): redye(Image.open(A+f"textures/models/armor/refractory_suit_layer_{l_}.png"), *ST4).save(A+f"textures/models/armor/stellar_suit_layer_{l_}.png")
for p_ in PARTS_:
    for n, st in (("stellar_suit", ST4), ("kronian_suit", ST6)): redye(Image.open(A+f"textures/item/refractory_suit_{p_}.png"), *st).save(A+f"textures/item/{n}_{p_}.png"); item_flat(f"{n}_{p_}")
for t_, p_ in (("head_armor", "helmet"), ("chest_armor", "chestplate"), ("leg_armor", "leggings"), ("foot_armor", "boots")): more(R+f"data/minecraft/tags/item/{t_}.json", ["stellar_suit_"+p_, "kronian_suit_"+p_])
# ====================================================================== инструменты: белая керамика, золотое кольцо парит вокруг головы
exec(next(l for l in open("tools/gen_tools3d.py").read().split("\n") if l.startswith("def R(ax")))
SET["kronian"] = {"metal": ["84828a", "acaab0", "cecccf", "e8e6e4", "ffffff"], "edge": ["3cb4d8", "7ce8ff", "b4f4ff", "e4fcff", "ffffff"], "grip": ["1c1a24", "2c2a36", "403e4c", "565466", "74728a"], "trim": ["b48428", "e4b444", "ffd25a", "ffe89c", "fffbe0"]}
GLOW |= {("kronian", "edge"), ("kronian", "trim")}
for m_, p_ in SET["kronian"].items(): texture("kronian", m_, p_)
def kshaft(top=11, low=-10):
    s = Shape("kronian"); s.box("grip", -.6, low, .6, top, .6)
    for k in range(4): s.box("trim", -.8, low+1.4+k*2.2, .8, low+1.9+k*2.2, .8)
    return s.box("metal", -1.1, low-1.4, 1.1, low+.6, 1.1).box("trim", -.6, low-2.4, .6, low-1.2, .6, 45).box("edge", -.3, low+10.4, .3, top-2.4, .72)
def halo(s, y, r=3.2, h=.34):                                           # кольцо вокруг древка
    s.box("trim", -r, y-h, r, y+h, .5); s.box("trim", -r, y-h, -r+.9, y+h, r*.72); s.box("trim", r-.9, y-h, r, y+h, r*.72); return s
s = kshaft(); s.box("metal", -1.8, 9.2, 1.8, 13.6, 1.4).box("edge", -.8, 10.4, .8, 12.2, 1.6, 45); halo(s, 7.4)
for d in (-1, 1): s.limb(d, d*1.6, 11.8, [(3.6, 1.9, .9, 0, "metal"), (3.8, 1.6, .75, 22.5, "metal"), (4.8, 1.0, .5, 45, "metal")]); s.limb(d, d*1.8, 13.5, [(3.4, .5, .35, 0, "trim"), (3.8, .5, .3, 22.5, "trim")]); s.limb(d, d*1.8, 10.4, [(3.2, .5, .3, 0, "edge"), (4.0, .5, .26, 22.5, "edge"), (4.6, .5, .22, 45, "edge")])
s.save("kronian_pickaxe")
s = kshaft(); s.box("metal", -1.6, 7.8, 1.6, 13.6, 1.4).box("edge", -.8, 9.8, .8, 11.6, 1.6, 45).box("metal", 1.4, 8.0, 5.2, 13.2, .8).box("metal", 4.6, 11.4, 7.0, 16, .6, -22.5).box("metal", 4.6, 5.2, 7.0, 9.8, .6, 22.5).box("edge", 6.6, 6.2, 7.6, 15, .3).box("trim", 2.4, 8.6, 3.2, 12.6, .95).box("metal", -4.4, 9.4, -1.5, 12, .8).box("edge", -5.4, 9.8, -4.4, 11.6, .4); halo(s, 6.4, 2.8); s.save("kronian_axe")
s = kshaft(8); s.box("metal", -1.4, 5.8, 1.4, 8.6, 1.25).box("metal", -3.2, 8.4, 3.2, 14.4, .5).box("trim", -.4, 8.8, .4, 14, .66).box("edge", -2.6, 14.4, 2.6, 15.4, .3).box("edge", -1.4, 15.4, 1.4, 16.4, .24); halo(s, 7.2, 2.6); s.save("kronian_shovel")
s = Shape("kronian"); s.box("grip", -.8, -10.4, .8, -5.4, .8); [s.box("trim", -.95, y, .95, y+.5, .95) for y in (-9.4, -7.8, -6.4)]; s.box("edge", -.8, -12, .8, -10.2, .8, 45).box("metal", -3.4, -5.4, 3.4, -4.2, 1.0); halo(s, -3.4, 4.4)
s.box("metal", -1.9, -4.2, 1.9, 10.6, .5).box("edge", -2.5, -2.6, -1.9, 10, .26).box("edge", 1.9, -2.6, 2.5, 10, .26).box("trim", -.45, -2.8, .45, 11, .66).box("metal", -1.3, 10.6, 1.3, 12.6, .44).box("edge", -.7, 12.4, .7, 14.4, .3, 45); s.save("kronian_sword")
R = "src/main/resources/"
# ====================================================================== добыча и теги
KL = ["lumen_moss", "reef_coral", "golden_reef_coral", "amber_light", "lantern_cap", "lantern_stem"]; KP = ["glow_frond", "amber_bulb", "star_lily", "lumen_vine", "reef_grass", "reef_fan"]
for n in [*KB, *KS, *KM, *KL]: lt(n, {"type": "minecraft:item", "name": i(n)})
for n in KP: dump(D+f"loot_table/blocks/{n}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": i(n)}]}]})
for n, w in (("tantalum_ore", "raw_tantalum"), ("hafnium_ore", "raw_hafnium"), ("ruthenium_ore", "raw_ruthenium")): drop(n, w, 1, 2)
NS_, name_ = NS, None
mobloot("lumen_jelly", ("pocketsun:lumen_jelly", 2, .9)); mobloot("shellback", ("pocketsun:amber_resin", 2, 1), ("minecraft:turtle_scute", 2, .5)); mobloot("skitter", ("pocketsun:lumen_moss", 1, .3)); mobloot("cave_stalker", ("pocketsun:amber_resin", 2, .8), ("minecraft:leather", 2, .8)); mobloot("glimfish", ("pocketsun:raw_glimfish", 1, 1)); mobloot("leviathan", ("minecraft:heart_of_the_sea", 1, .15), ("pocketsun:raw_glimfish", 6, 1)); mobloot("tube_worm", ("pocketsun:amber_bulb", 1, .5))
SOFT2 = ["tholin_sand", "titan_mud", "rhea_frost", "iapetus_frost", "iapetus_dust"]
more(TG+"mineable/pickaxe.json", [n for n in [*KB, *KO, *KS, *KM, "reef_coral", "golden_reef_coral"] if n not in SOFT2]); more(TG+"mineable/shovel.json", SOFT2); more(TG+"mineable/hoe.json", ["lumen_moss", "lantern_cap", "amber_light"]); tag("block", "mineable/axe", ["lantern_stem"], "minecraft")
for k in ("block", "item"): more(R+f"data/c/tags/{k}/ores.json", list(KO))
more(D+"tags/block/mars_ground.json", [*KB, *KO, "lumen_moss", "reef_coral", "golden_reef_coral"]); more(D+"tags/item/rations.json", ["lumen_jelly", "cooked_glimfish"])
for w_, l_ in (("titan", ["titan_ice"]), ("rhea", ["rhea_ice"]), ("iapetus", ["iapetus_ice"])): tag("block", w_+"_ore_replaceables", l_)
more(D+"tags/block/needs_tier_6.json", [*KO, *KM]); tag("block", "needs_tier_7", []); more(TG+"needs_diamond_tool.json", [*KO, *KM])
for k in range(1, 8): tagraw(D+f"tags/block/incorrect_for_tier_{k}.json", ["#"+i(f"needs_tier_{j}") for j in range(2, 8) if j > k])
for t_ in ("pickaxes", "axes", "shovels", "swords"): more(R+f"data/minecraft/tags/item/{t_}.json", ["kronian_"+t_[:-1]])
more(D+"tags/item/tier_4.json", ["stellar_suit_"+p_ for p_ in PARTS_])
tag("item", "tier_6", ["saturn_gas", "deuterium_cell", "liquid_helium_cell", "liquid_methane_cell", "ring_dust_a", "ring_dust_b", "ring_dust_c", "kronium_fragment", "deuterium_ice", "helion_rod", "saturnite_ingot", "tantalum_ingot", "hafnium_ingot", "ruthenium_ingot", "ring_ceramic", "tanhaf_ingot", "ringsteel_ingot", "ringsteel_plate", "kronium_ingot", "amber_resin", "kronian_fin", "kronian_nose_cone", "ruthenium_filter", "helion_engine", "superfluid_tank", "uranus_navigation_core", "voyager_dish", "voyager_rtg", "golden_record", "voyager_craft", "voyager_tablet", *KS, *KM, "kronian_upgrade", *["kronian_"+k for k in ("pickaxe", "axe", "shovel", "sword")], *["kronian_suit_"+p_ for p_ in PARTS_]])
tag("fluid", "liquid_methane", ["liquid_methane", "flowing_liquid_methane"])
# ====================================================================== рецепты
RP, RSI, KI, TH, RCE, LHE = "ringsteel_plate", "ringsteel_ingot", "kronium_ingot", "tanhaf_ingot", "ring_ceramic", "liquid_helium_cell"
# четвёртый скафандр из сплавов Меркурия, пятый теперь собирают из него
shaped("stellar_suit_helmet", ["SAS", "SHS", " G "], {"S": SP5, "A": "stellar_alloy", "G": DG, "H": "refractory_suit_helmet"}); shaped("stellar_suit_chestplate", ["S S", "SHS", "SAS"], {"S": SP5, "A": "stellar_alloy", "H": "refractory_suit_chestplate"})
shaped("stellar_suit_leggings", ["SAS", "SHS", "S S"], {"S": SP5, "A": "stellar_alloy", "H": "refractory_suit_leggings"}); shaped("stellar_suit_boots", ["S S", "SHS"], {"S": SP5, "H": "refractory_suit_boots"})
shaped("jovian_suit_helmet", ["GJG", "PHP", " C "], {"G": GI, "J": JI, "P": "palladium_ingot", "H": "stellar_suit_helmet", "C": "cryofluid_cell"}); shaped("jovian_suit_chestplate", ["GCG", "PKP", "GJG"], {"G": GI, "J": JI, "P": "palladium_ingot", "K": "stellar_suit_chestplate", "C": "cryofluid_cell"})
shaped("jovian_suit_leggings", ["GJG", "PLP", "G G"], {"G": GI, "J": JI, "P": "palladium_ingot", "L": "stellar_suit_leggings"}); shaped("jovian_suit_boots", ["G G", "JBJ"], {"G": GI, "J": JI, "B": "stellar_suit_boots"})
shaped("kronian_suit_helmet", ["TKT", "RHR", "ALA"], {"T": TH, "K": KI, "R": RCE, "H": "jovian_suit_helmet", "A": "amber_resin", "L": LHE}); shaped("kronian_suit_chestplate", ["TLT", "RHR", "TKT"], {"T": TH, "K": KI, "R": RCE, "H": "jovian_suit_chestplate", "L": LHE})
shaped("kronian_suit_leggings", ["TKT", "RHR", "TAT"], {"T": TH, "K": KI, "R": RCE, "H": "jovian_suit_leggings", "A": "amber_resin"}); shaped("kronian_suit_boots", ["TAT", "KHK"], {"T": TH, "K": KI, "H": "jovian_suit_boots", "A": "amber_resin"})
shaped("helium_condenser", ["PPP", "CGC", "PFP"], {"P": GP, "C": "cryofluid_cell", "G": "gas_scoop", "F": MF_}); shaped("methane_pump", ["PCP", "GBG", "PFP"], {"P": GP, "C": "copper_plate", "G": DG, "B": "minecraft:bucket", "F": MF_})
shaped("ring_harvester", ["PDP", "MRM", "PFP"], {"P": GP, "D": "signal_scanner", "M": "magnet_coil", "R": "probe_pad", "F": MF_}); shaped("ring_kiln", ["PSP", "GOG", "PJP"], {"P": GP, "S": "saturnite_ingot", "G": DG, "O": "plasma_furnace", "J": JI})
shaped("quantum_cascade", ["RSR", "MCM", "RJR"], {"R": RP, "S": SC_, "M": "magnet_coil", "C": "cryostat", "J": JI})
for n, a_ in (("kronium_block", KI), ("ring_ceramic_block", RCE)): shaped(n, ["PPP", "PPP", "PPP"], {"P": a_}); shapeless(n[:-6]+"_from_block", [n], a_, 9)
shaped("kronian_plating", ["PP", "PP"], {"P": RP}, 16); shaped("kronian_panel", ["PCP"], {"P": RP, "C": "deuterium_cell"}, 8)
shaped("kronian_fin", [" P", "PP", "PK"], {"P": RP, "K": KI}, 4); shaped("kronian_nose_cone", [" P ", "PGP", "PKP"], {"P": RP, "G": DG, "K": KI}); shaped("ruthenium_filter", [" A ", "RCR", " A "], {"A": "amber_resin", "R": "ruthenium_ingot", "C": "liquid_methane_cell"}, 2)
shaped("helion_engine", ["PKP", "MIM", "TPT"], {"P": RP, "K": KI, "M": "magnet_coil", "I": "deuterium_ice", "T": TH}); shaped("superfluid_tank", ["TLT", "PGP", "TLT"], {"T": TH, "L": LHE, "P": RP, "G": DG}); shaped("uranus_navigation_core", ["RHR", "KCK", "RHR"], {"R": "ruthenium_ingot", "H": "hafnium_ingot", "K": KI, "C": "saturn_navigation_core"})
shaped("kronian_upgrade", ["I I", " R ", "I I"], {"I": RSI, "R": TRD})
for k in ("pickaxe", "axe", "shovel", "sword"): rec(f"kronian_{k}", {"type": "minecraft:smithing_transform", "template": {"item": i("kronian_upgrade")}, "base": {"item": i("jovian_"+k)}, "addition": {"item": i(KI if k in ("pickaxe", "sword") else RSI)}, "result": {"id": i("kronian_"+k), "count": 1}})
shaped("voyager_dish", ["C C", "CGC", " M "], {"C": RCE, "G": "minecraft:gold_ingot", "M": "magnet_coil"}); shaped("voyager_rtg", ["PDP", "PFP", "PDP"], {"P": GP, "D": "deuterium_cell", "F": "plasma_rod"}); shaped("golden_record", ["GCG", "CDC", "GCG"], {"G": "minecraft:gold_ingot", "C": "copper_plate", "D": "minecraft:diamond"})
shaped("voyager_craft", [" D ", "RBT", "SGE"], {"D": "voyager_dish", "R": "voyager_rtg", "B": "saturn_probe", "T": "voyager_rtg", "S": "signal_scanner", "G": "golden_record", "E": "fusion_engine"}); shaped("voyager_tablet", ["PGP", "PSP", "PRP"], {"P": GP, "G": "tungsten_glass", "S": "signal_scanner", "R": "minecraft:redstone_block"})
rec("cooked_glimfish", {"type": "minecraft:smelting", "category": "food", "ingredient": {"item": i("raw_glimfish")}, "result": {"id": i("cooked_glimfish")}, "experience": .35, "cookingtime": 200}); rec("cooked_glimfish_smoking", {"type": "minecraft:smoking", "category": "food", "ingredient": {"item": i("raw_glimfish")}, "result": {"id": i("cooked_glimfish")}, "experience": .35, "cookingtime": 100})
# ====================================================================== достижения
anyof = lambda n: {"done": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": i(n+"_"+p_)} for p_ in PARTS_]}}}
adv("stellar_suit", "rocket4", "stellar_suit_helmet", anyof("stellar_suit"), "goal")
adv("saturn", "rocket5", "saturn_gas", code, "challenge"); adv("helium_rain", "saturn", "liquid_helium_cell", code, "goal"); adv("ring_dust", "saturn", "ring_dust_b", code, "goal"); adv("kronium_fragment", "saturn", "kronium_fragment", code, "challenge"); adv("titan", "saturn", "tholin_sand", code, "challenge"); adv("under_titan", "titan", "amber_bulb", code, "challenge"); adv("rhea", "saturn", "rhea_ice", code, "challenge"); adv("iapetus", "saturn", "iapetus_dust", code, "challenge"); adv("iapetus_ridge", "iapetus", "iapetus_ice", code, "goal")
adv("ringsteel", "ring_dust", RSI, has(RSI), "goal"); adv("kronium", "kronium_fragment", KI, has(KI), "goal"); adv("kronian_tools", "kronium", "kronian_pickaxe", has("kronian_pickaxe"), "goal"); adv("suit6", "kronium", "kronian_suit_helmet", anyof("kronian_suit"), "challenge"); adv("helion_rod", "ringsteel", "helion_rod", has("helion_rod"), "goal"); adv("rocket6", "helion_rod", "helion_engine", code, "challenge")
adv("voyager", "rocket5", "voyager_craft", code, "challenge"); adv("first_photo", "voyager", "voyager_tablet", code, "goal"); adv("pale_dot", "first_photo", "golden_record", code, "challenge")
# ====================================================================== миры
dt = json.load(open(D+"dimension_type/jupiter.json")); dt["effects"] = i("saturn"); dump(D+"dimension_type/saturn.json", dt); shutil.copy(D+"worldgen/noise_settings/jupiter.json", D+"worldgen/noise_settings/saturn.json")
o = json.load(open(BIO+"jupiter_clouds.json")); o["effects"].update({"fog_color": int("c0a468", 16), "sky_color": int("6c5c3c", 16), **mus("music_saturn")}); dump(BIO+"saturn_clouds.json", o)
o = json.load(open(D+"dimension/jupiter.json")); o["type"] = i("saturn"); o["generator"]["settings"] = i("saturn"); o["generator"]["biome_source"]["biome"] = i("saturn_clouds"); dump(D+"dimension/saturn.json", o)
for w_ in K_ZONES: dt = json.load(open(D+"dimension_type/callisto.json")); dt.update({"effects": i(w_), "ambient_light": .07 if w_ == "titan" else .05}); dump(D+f"dimension_type/{w_}.json", dt)
SRK = {"titan": seq(bed, top_(cond(yab(126), seq(skin_(0, sm(.25, "rhea_frost")), *layers(200, 126, ["titan_ice", "tholin_crust", "titan_ice", "titan_ice"]))), cond(is_("titan_highlands"), seq(skin_(0, sm(.10, "tholin_crust"), sm(-10.0, "tholin_sand", -.5)), skin_(2, sm(.45, "tholin_crust")))), cond(is_("titan_lakes"), skin_(2, sm(.30, "tholin_crust"), sm(-10.0, "titan_ice", -.6), put("titan_mud"))), skin_(4, sm(.78, "tholin_crust"), put("tholin_sand"))), put("titan_ice")),
       "rhea": seq(bed, top_(cond(is_("rhea_cliffs"), skin_(1, sm(.05, "rhea_frost"))), skin_(2, sm(.44, "rhea_ice"), put("rhea_frost"))), put("rhea_ice")),
       "iapetus": seq(bed, top_(cond(is_("iapetus_dark"), skin_(3, sm(.74, "iapetus_ice"), put("iapetus_dust"))), cond(is_("iapetus_ridge"), seq(cond(yab(176), skin_(1, sm(-.3, "iapetus_frost"))), skin_(0, sm(.25, "iapetus_dust")), *layers(240, 100, ["iapetus_ice", "iapetus_ice", "iapetus_frost", "iapetus_ice", "iapetus_dust", "iapetus_ice"]))), skin_(2, sm(.52, "iapetus_ice"), sm(-10.0, "iapetus_dust", -.78), put("iapetus_frost"))), put("iapetus_ice"))}
hore("tantalum", "tantalum_ore", 6, 13, 8, 120, "titan_ore_replaceables"); hore("hafnium", "hafnium_ore", 6, 12, 10, 160, "rhea_ore_replaceables"); hore("ruthenium", "ruthenium_ore", 6, 12, 10, 220, "iapetus_ore_replaceables")
KORE = {"titan": ["tantalum"], "rhea": ["hafnium"], "iapetus": ["ruthenium"]}; KROCK = {"titan": "titan_ice", "rhea": "rhea_ice", "iapetus": "iapetus_ice"}; KFOG = {"titan": "b06c28", "rhea": "000000", "iapetus": "000000"}
LIFE_ = {"ambient": spawn(("lumen_jelly", 10, 1, 3), ("skitter", 12, 3, 6), ("tube_worm", 7, 2, 5)), "creature": spawn(("shellback", 8, 1, 2)), "monster": spawn(("cave_stalker", 10, 1, 1)), "water_ambient": spawn(("glimfish", 10, 4, 7)), "water_creature": spawn(("leviathan", 1, 1, 1))}
for w_, zs in K_ZONES.items():
    rf = lambda part: {"type": i("galilean_relief"), "noise": i("galilean"), "world": w_, "part": part}
    for p_ in ("height", "zone"): dump(D+f"worldgen/density_function/{w_}/{p_}.json", flat2(rf(p_)))
    gr_ = df("y_clamped_gradient", from_y=0, to_y=256, from_value=.8, to_value=-.8); dep_ = add(gr_, i(w_+"/height"))
    body = mn(mul(5.0, dep_), rf("under")) if w_ == "titan" else mn(mul(5.0, dep_), tun_)
    fin_ = add(body, df("y_clamped_gradient", from_y=0, to_y=9, from_value=1.2, to_value=0.0)); ns = json.loads(json.dumps(base_ns))
    ns["noise_router"].update({"continents": i(w_+"/zone"), "depth": dep_, "initial_density_without_jaggedness": mul(8.0, dep_), "final_density": df("squeeze", argument=mul(.64, df("interpolated", argument=df("blend_density", argument=fin_))))})
    ns["default_block"] = {"Name": i(KROCK[w_])}; ns["surface_rule"] = SRK[w_]
    if w_ == "titan": ns["sea_level"] = 23; ns["default_fluid"] = {"Name": "minecraft:water", "Properties": {"level": "0"}}
    dump(D+f"worldgen/noise_settings/{w_}.json", ns); ent = []
    for k, n in enumerate(zs):
        ft = [[] for _ in range(11)]; ft[6] = [i("ore_"+x) for x in KORE[w_]]; ft[7] = [i("galilean_decor")]
        dump(BIO+n+".json", {"has_precipitation": False, "temperature": 0.8, "downfall": 0.0, "effects": {"fog_color": int(KFOG[w_], 16), "sky_color": 0, "water_color": int("3ce0d0", 16), "water_fog_color": int("0c4c58", 16), **mus("music_titan" if w_ == "titan" else "music_moons")}, "spawners": LIFE_ if w_ == "titan" else {}, "spawn_costs": {}, "carvers": {}, "features": ft})
        c0 = -.8+.4*k; ent.append({"biome": i(n), "parameters": {"temperature": 0.0, "humidity": 0.0, "continentalness": [round(c0-.2, 3), round(c0+.2, 3)], "erosion": 0.0, "weirdness": 0.0, "depth": 0.0, "offset": 0.0}})
    dump(D+f"dimension/{w_}.json", {"type": i(w_), "generator": {"type": "minecraft:noise", "settings": i(w_), "biome_source": {"type": "minecraft:multi_noise", "biomes": ent}}})
print("kronian ok")
