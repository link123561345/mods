"""6.0.0: Церера и четыре спутника Юпитера, газовая промышленность, лазерный бур, телескоп, зонд, пятый уровень."""
import os
J_ZONES = {"ceres": ("ceres_plains", "occator", "ahuna_mons"), "io": ("io_plains", "io_rings", "io_frost", "io_patera"), "europa": ("europa_plains", "europa_lineae", "europa_chaos", "europa_rift"),
           "ganymede": ("ganymede_dark", "ganymede_grooves", "ganymede_peaks"), "callisto": ("callisto_plains", "callisto_spires", "valhalla")}
for z_ in J_ZONES.values():
    for n in z_:
        if os.path.exists(f"src/main/resources/data/pocketsun/worldgen/biome/{n}.json"): os.remove(f"src/main/resources/data/pocketsun/worldgen/biome/{n}.json")
exec(open("tools/gen_far.py").read()); R = "src/main/resources/"
def has(x): return {"done": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": i(x)}]}}}      # gen_textures5 занимает это имя под проверку файла
rnd = lambda s: np.random.default_rng(s).random((16, 16))
def veins(a, seed, cols, n=3, wide=1):
    """Извилистые трещины через весь блок, стыкуются на краях."""
    r = _r.Random(seed); a = a.copy()
    for k in range(n):
        x, y, side = r.randrange(16), 0, r.random() < .5
        for _ in range(16):
            for w_ in range(wide): p = ((y+w_) % 16, x % 16) if side else (x % 16, (y+w_) % 16); a[p] = rgb(cols[(k+w_) % len(cols)])
            y += 1; x += r.choice((-1, 0, 0, 1))
    return a
# ====================================================================== породы
CRK, CRG = ["2a2a2c", "3a3a3c", "4b4a4a", "5e5c5a", "74716c"], ["38383a", "4a4948", "5b5956", "6c6964", "7e7a74"]
BSL = ["b8c4cc", "d4dde2", "e8eef0", "f6faf9", "ffffff"]; IOR = ["17140f", "25201a", "352d24", "473c2e", "5c4e38"]
SUL = ["b08a1c", "ccA62a".lower(), "e2c040", "f0d662", "fbea94"]; RSU = ["6c1c0c", "8e2c12", "b0431c", "cc6028", "e48844"]; SFR = ["cfc698", "e0dab4", "eeeacd", "f8f6e4", "ffffff"]
EIC = ["8fb4cc", "aecbdc", "c9dfea", "e2f0f5", "f8fdff"]; ERK = ["241f22", "332c2f", "443b3c", "564a49", "6a5c58"]
GRK, GDU, GIC = ["2c2622", "3d352f", "50463e", "645850", "7a6c62"], ["453e39", "564d46", "675d55", "796d64", "8c7f75"], ["8c9aa2", "a8b4ba", "c2ccd0", "dae2e4", "f2f7f8"]
CAK, CAD, CAI = ["1e1916", "2b2420", "3a312b", "4a3f37", "5c4f45"], ["2c2520", "3a312a", "493e35", "594c41", "6b5c4f"], ["9ca4a8", "b8c0c2", "d2d8d8", "e8ecea", "ffffff"]
JB = {"ceres_rock": crack(pits(soft(CRK, 7001, .1, .85), 7002, 9, .72, 1.12), 7003, "1a1a1c", "868480", 4), "ceres_regolith": pits(soft(CRG, 7005, 0, .7), 7006, 6, .82, 1.10),
      "bright_salt": crack(soft(BSL, 7009, .1, .7), 7010, "a8b8c2", "ffffff", 7), "io_rock": crack(pits(soft(IOR, 7013, .1, .9), 7014, 9, .66, 1.2), 7015, "0c0a07", "8c7434", 5),
      "yellow_sulfur": pits(soft(SUL, 7017, .1, .8), 7018, 6, .86, 1.10), "red_sulfur": pits(soft(RSU, 7021, .1, .85), 7022, 6, .82, 1.12), "sulfur_frost": pits(soft(SFR, 7025, 0, .7), 7026, 4, .92, 1.04),
      "europa_ice": crack(soft(EIC, 7029, .25, .7), 7030, "7ca6c2", "ffffff", 5), "europa_red_ice": veins(crack(soft(["a4644a", "bc8064", "d09c80", "e0bca4", "f0dcd0"], 7033, .25, .9), 7035, "7c3c28", "f4e8e0", 4), 7034, ["8c4a30", "7c3c24", "a05838"], 2, 2), "europa_rock": pits(soft(ERK, 7037, .1, .85), 7038, 9, .70, 1.15),
      "ganymede_rock": crack(pits(soft(GRK, 7041, .2, .85), 7042, 8, .72, 1.14), 7043, "1c1714", "8c7e72", 4), "ganymede_dust": pits(soft(GDU, 7045, 0, .7), 7046, 6, .84, 1.10), "ganymede_ice": crack(soft(GIC, 7049, .55, .8), 7050, "74848e", "ffffff", 4),
      "callisto_rock": crack(pits(soft(CAK, 7053, .1, .85), 7054, 10, .68, 1.18), 7055, "120e0c", "74665a", 4), "callisto_dust": pits(soft(CAD, 7057, 0, .75), 7058, 8, .80, 1.22), "callisto_ice": crack(soft(CAI, 7061, .15, .75), 7062, "7c868c", "ffffff", 6)}
for n, a in JB.items(): new[n] = grain(a, 7090, .03); save("block", n, new[n])
JO = {"osmium_ore": (["e8f4ff", "8cb4d8", "3c5c8c"], "gem", "io_rock"), "rhodium_ore": (["ffffff", "ffb8c8", "c05c7c"], "gem", "europa_rock"), "neodymium_ore": (["f4d8ff", "b888d8", "68408c"], "gem", "ganymede_rock"), "palladium_ore": (["fff8e0", "e0c8a0", "98785c"], "lump", "callisto_rock")}
for n, (p, s_, b_) in JO.items(): save("block", n, ore3(p, s_, b_))
for n in [*JB, *JO]: model(n, "cube_all", {"all": n}); both(n)
for n in JB: dump(A+f"blockstates/{n}.json", {"variants": {"": [{"model": i("block/"+n), "y": y} for y in (0, 90, 180, 270)]}})
# фумарола: трещина с горячим краем
a = new["io_rock"].copy(); q = np.hypot(yy_-7.5, xx_-7.5)+rnd(7101)*1.4
for y in range(16):
    for x in range(16):
        if q[y, x] < 3.0: a[y, x] = rgb("0a0604" if q[y, x] < 2.2 else "ff8a28")
        elif q[y, x] < 5.6: a[y, x] = rgb(["e2c040", "cc6028", "f0d662"][int(rnd(7102)[y, x]*3)])
save("block", "galilean_vent_top", a); pulse("galilean_vent_top", .72, t=5); model("galilean_vent", "cube_top", {"side": "io_rock", "top": "galilean_vent_top"}); both("galilean_vent")
# ====================================================================== простая жизнь
MO = ["0e3a40", "165058", "1f6c70", "2f8c88", "58b8a8", "a0f0dc"]; r_ = rnd(7111); a = soft(MO[:4], 7112, 0, .95)
for y in range(16):
    for x in range(16):
        if r_[y, x] > .90: a[y, x] = rgb(MO[5])
        elif r_[y, x] > .78: a[y, x] = rgb(MO[4])
save("block", "cryo_moss", a); model("cryo_moss", "cube_all", {"all": "cryo_moss"}); both("cryo_moss")
art("cryo_sprout", ["................", "......w.........", ".....wCw....w...", ".....cCc...wCw..", "..w...c....cCc..", ".wCw..g.....c...", ".cCc..g..w..g...", "..c...gG.Cw.g...", "..g....ggc.gG...", "..gG...Gg..g....", "...gg..gg.gG....", "....Gg.gggg.....", ".....gggGg......", "......ggg.......", "......Ggg.......", ".....GgggG......"], {"w": "f4ffff", "C": "a8f4ff", "c": "48b8d0", "g": "2f8c88", "G": "165058"})
art("spore_bulb", ["................", "................", "......vvvv......", "....vvVWVVvv....", "...vVWWVVVVVv...", "...vVWVVyVVVv...", "..vVVVVyYyVVVv..", "..vVVyVVyVVVVv..", "..vVyYyVVVyVVv..", "...vVyVVVyYyv...", "...vvVVVVVyvv...", ".....vvggvv.....", ".......gG.......", "....g..gG..g....", ".....g.gG.gG....", "......ggGgG....."], {"v": "4c3078", "V": "8c60c8", "W": "e0c8ff", "y": "ffd870", "Y": "fff8d0", "g": "2f8c88", "G": "165058"})
import shutil
for n in ("cryo_sprout", "spore_bulb"):
    shutil.copy(A+f"textures/item/{n}.png", A+f"textures/block/{n}.png"); dump(A+f"models/block/{n}.json", {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": i("block/"+n)}}); state(n, {"": {"model": i("block/"+n)}})
# ледяная тихоходка: та же выкройка, шкура голубая и полупрозрачная на вид
im = np.array(Image.open(A+"textures/entity/tardigrade.png").convert("RGBA")).astype(float); l_ = im[..., :3].mean(2)/255
for y, x in zip(*np.where(im[..., 3] > 0)): im[y, x, :3] = rgb(["12303c", "1f5464", "3c8494", "78bcc8", "b8e8ee", "f4ffff"][min(5, int(l_[y, x]**.9*6.6))])
Image.fromarray(im.astype("uint8"), "RGBA").save(A+"textures/entity/ice_tardigrade.png"); egg("ice_tardigrade_spawn_egg", "3c8494", "f4ffff"); item_flat("ice_tardigrade_spawn_egg")
# ====================================================================== металл и плиты пятого уровня
JV = ["0c1430", "17244c", "243a6e", "385694", "5c80bc", "a4c8ec"]; GA = ["26343c", "3c505a", "5a7480", "809ca6", "aec8ce", "e4f6f6"]; TQ = ["0c5c5c", "14988c", "34e0c4", "9cfff0", "ffffff"]; AMB_ = "ffb040"
a = canvas(GA, 3); bevel(a, 0, 0, 15, 15, GA, 4); bevel(a, 3, 3, 12, 12, GA, 2); bevel(a, 6, 6, 9, 9, GA, 5); [a.__setitem__((y, x), rgb("34e0c4")) for x, y in ((2, 2), (13, 2), (2, 13), (13, 13))]; save("block", "galilean_block", grain(a, 7121, .03))
a = np.zeros((16, 16, 3)); r_ = rnd(7123); BND = ["8c3c1c", "c06a34", "dc9c64", "f0cc9c", "fff0dc"]          # полосы Юпитера и пятно
for y in range(16):
    for x in range(16): a[y, x] = rgb(BND[int(np.clip([2, 3, 3, 1, 1, 2, 4, 3, 4, 2, 1, 1, 2, 3, 2, 2][y]+(.8*np.sin(x*np.pi/8+y) > .55)-(r_[y, x] > .88), 0, 4))])
rect(a, 8, 9, 12, 11, rgb("d84820")); rect(a, 9, 10, 11, 10, rgb("ff8c50"))
bevel(a, 0, 0, 15, 15, JV, 2, False); save("block", "jovium_block", a); pulse("jovium_block", .78, t=6)
a = canvas(JV, 2); bevel(a, 0, 0, 7, 7, JV, 2); bevel(a, 8, 0, 15, 7, JV, 3); bevel(a, 0, 8, 15, 15, JV, 2); rect(a, 0, 7, 15, 7, rgb("14988c")); [a.__setitem__((y, x), c_(JV, 5)) for x, y in ((2, 10), (13, 10), (2, 13), (13, 13))]; save("block", "jovian_plating", grain(a, 7125, .03))
a = canvas(JV, 1); bevel(a, 0, 0, 15, 15, JV, 3); rect(a, 2, 2, 13, 13, c_(JV, 0)); bevel(a, 3, 3, 12, 12, JV, 2); [rect(a, 3, y, 12, y, rgb("34e0c4")) for y in (5, 10)]; [rect(a, 6, y, 9, y, rgb("9cfff0")) for y in (5, 10)]; rect(a, 6, 7, 9, 8, rgb("17244c")); save("block", "jovian_panel", a); pulse("jovian_panel", .70, t=7)
JM = ["galilean_block", "jovium_block", "jovian_plating", "jovian_panel"]
for n in JM: model(n, "cube_all", {"all": n}); both(n)
families(("jovian_plating",))
# ====================================================================== станки
JS = ["10182c", "1c2844", "2c3c5e", "42567e", "6480a8", "98b4d4"]
def jbase(): a = canvas(JS, 0); bevel(a, 0, 0, 15, 15, JS, 3); rect(a, 2, 2, 13, 13, c_(JS, 1)); [bevel(a, x, y, x+2, y+2, JS, 4) for x in (0, 13) for y in (0, 13)]; return a
a = jbase(); [rect(a, 4, y, 11, y, c_(JS, 0)) for y in (5, 7, 9, 11)]; rect(a, 3, 3, 12, 3, rgb("c8782c")); save("block", "jovian_side", grain(a, 7131, .03))
a = jbase(); bevel(a, 3, 3, 12, 12, JS, 3); rect(a, 6, 6, 9, 9, c_(JS, 0)); rect(a, 7, 7, 8, 8, rgb("c8782c")); save("block", "jovian_top", grain(a, 7132, .03))
a = canvas(JS, 2); bevel(a, 0, 0, 15, 15, JS, 3); save("block", "jovian_metal", grain(a, 7133, .05)); save("block", "jovian_dark", grain(canvas(JS, 1), 7134, .08))
def lamp_(a, on, col): a[2, 13] = rgb(col if on else "4c1824"); return a
fr = {}
for on in (0, 1):
    s_ = "_on" if on else ""
    # разделитель: три колонны разной высоты
    a = jbase()
    for x0, hi, col in ((3, 4, "8cc8ff"), (7, 6, "c8e060"), (11, 8, "ffd060")): rect(a, x0, 3, x0+2, 12, rgb("0a1020")); y1 = hi if on else 10; rect(a, x0, y1, x0+1, 12, rgb(col)*(1 if on else .55)); rect(a, x0, y1, x0+1, y1, rgb("ffffff")*(1 if on else .5))
    fr["gas_separator"+s_] = lamp_(a, on, "58ff8c")
    # пресс: две алмазные наковальни
    a = jbase(); rect(a, 3, 3, 12, 12, rgb("0a1020")); d_ = 1 if on else 0
    for k in range(4): rect(a, 4+k, 3+k+d_, 11-k, 3+k+d_, rgb(["5aa8c8", "8cd8f0", "c0f4ff", "ffffff"][k])); rect(a, 4+k, 12-k-d_, 11-k, 12-k-d_, rgb(["5aa8c8", "8cd8f0", "c0f4ff", "ffffff"][k]))
    if on: rect(a, 6, 7, 9, 8, rgb("ffd8ff"))
    fr["diamond_press"+s_] = lamp_(a, on, "58ff8c")
    # криостат: окно в инее
    a = jbase(); rect(a, 3, 3, 12, 12, rgb("0c2c48")); r_ = rnd(7141)
    for y in range(3, 13):
        for x in range(3, 13):
            e_ = min(x-3, 12-x, y-3, 12-y)
            if r_[y, x] > .35+.2*e_: a[y, x] = rgb("d8f6ff" if on else "7898ac")
    for k in range(-3, 4): a[7, 7+k] = a[7+k, 7] = rgb("ffffff" if on else "a8c0cc"); a[7+k*2//3, 7+k*2//3] = a[7+k*2//3, 7-k*2//3] = rgb("a8ecff" if on else "7898ac")
    fr["cryostat"+s_] = lamp_(a, on, "58ff8c")
    # плазменная печь: круглая камера
    a = jbase(); qq = np.hypot(xx_-7.5, yy_-7.5)
    for y in range(16):
        for x in range(16):
            if qq[y, x] < 5.4: a[y, x] = c_(JS, 4) if qq[y, x] > 4.4 else rgb((["ffffff", "f0c8ff", "c070ff", "7030c0", "401880"] if on else ["2c2040", "241a36", "1e162e", "181226", "140e20"])[int(min(4, qq[y, x]+.6*np.sin(np.arctan2(y-7.5, x-7.5)*5)))])
    fr["plasma_furnace"+s_] = lamp_(a, on, "58ff8c")
    # синтезатор: спираль стержня
    a = jbase(); rect(a, 3, 3, 12, 12, rgb("0a1020")); rect(a, 7, 3, 8, 12, rgb("ffb040" if on else "6c4c28"))
    for y in range(3, 13): x = int(round(7.5+3.6*np.sin(y*.95))); a[y, x] = rgb("9cfff0" if on else "2c5c60"); x = int(round(7.5-3.6*np.sin(y*.95))); a[y, x] = rgb("34e0c4" if on else "1c4448")
    fr["fuel_synthesizer"+s_] = lamp_(a, on, "58ff8c")
for n, a in fr.items(): save("block", n+"_front", a)
for n in ("plasma_furnace_on", "fuel_synthesizer_on"): pulse(n+"_front", .74, t=3)
JF = ("gas_separator", "diamond_press", "cryostat", "plasma_furnace", "fuel_synthesizer")
for n in JF:
    for s_ in ("", "_on"): dump(A+f"models/block/{n}{s_}.json", {"parent": "minecraft:block/orientable", "textures": {"front": i(f"block/{n}{s_}_front"), "side": i("block/jovian_side"), "top": i("block/jovian_top")}})
def lit4(n):
    state(n, {f"facing={f},lit={l}": {"model": i(f"block/{n}"+("_on" if l == "true" else "")), "y": y} for f, y in rots for l in ("false", "true")}); item_block(n)
def glowing(e_, on=True): return {**e_, "neoforge_data": {"block_light": 15, "sky_light": 15}} if on else e_
for n in JF: lit4(n)
M_, D_ = fa("#metal"), fa("#dark"); TX = {"metal": "jovian_metal", "dark": "jovian_dark", "side": "jovian_side", "top": "jovian_top", "particle": "jovian_side"}
# газозаборник: раструб на треноге, внутри вращается решётка
for nm, c0_ in (("scoop_core", ["2a1c10", "3c2a18", "523a22"]), ("scoop_core_on", ["c87830", "f0b060", "ffe8b8"])):
    a = np.zeros((16, 16, 3))
    for y in range(16):
        for x in range(16): a[y, x] = rgb(c0_[int((np.arctan2(y-7.5, x-7.5)*3+np.hypot(x-7.5, y-7.5)*.9) % 3)])
    save("block", nm, a)
pulse("scoop_core_on", .7, t=2)
def scoop(on): return [el([2, 0, 2], [14, 5, 14], {**{f: {"texture": "#side", "uv": [2, 6, 14, 11]} for f in S4}, "up": {"texture": "#top"}, "down": {"texture": "#dark", "cullface": "down"}}), el([5, 5, 5], [11, 9, 11], D_), glowing(el([3, 9, 3], [13, 10, 13], {f: {"texture": "#core", "uv": [3, 3, 13, 13] if f == "up" else [3, 0, 13, 1]} for f in allf}), on)]+[el(f_, t_, M_) for f_, t_ in (([1, 9, 1], [15, 14, 3]), ([1, 9, 13], [15, 14, 15]), ([1, 9, 3], [3, 14, 13]), ([13, 9, 3], [15, 14, 13]), ([0, 14, 0], [16, 16, 2]), ([0, 14, 14], [16, 16, 16]), ([0, 14, 2], [2, 16, 14]), ([14, 14, 2], [16, 16, 14]))]
for on, nm in ((0, "gas_scoop"), (1, "gas_scoop_on")): boxmodel(nm, scoop(on), {**TX, "core": "scoop_core_on" if on else "scoop_core"})
lit4("gas_scoop")
# реактор: прозрачная камера, внутри горит звезда, вокруг кольцо магнитов
for nm, c0_ in (("fusion_core", ["182030", "202c40", "2c3c54", "3c506c"]), ("fusion_core_on", ["ff9838", "ffd878", "fffbe0", "ffffff"])):
    a = np.zeros((16, 16, 3)); r_ = rnd(7151)
    for y in range(16):
        for x in range(16): a[y, x] = rgb(c0_[int(np.clip(3.8-np.hypot(x-7.5, y-7.5)*.40+(r_[y, x]-.5)*1.2, 0, 3))])
    save("block", nm, a)
pulse("fusion_core_on", .62, t=3); COP = ["5c2410", "8c3c18", "c06028", "e89048", "ffc888"]; a = canvas(COP, 2)
for y in range(16): a[y] = c_(COP, 1+(y % 4 > 0)+(y % 4 == 1)*2)
save("block", "magnet_winding", a); W_ = {f: {"texture": "#coil", "uv": [0, 0, 4, 8]} for f in allf}
def reactor(on): return [el([0, 0, 0], [16, 3, 16], {**{f: {"texture": "#side", "uv": [0, 11, 16, 14]} for f in S4}, "up": {"texture": "#top"}, "down": {"texture": "#dark", "cullface": "down"}}), el([0, 13, 0], [16, 16, 16], {**{f: {"texture": "#side", "uv": [0, 1, 16, 4]} for f in S4}, "up": {"texture": "#top", "cullface": "up"}, "down": {"texture": "#dark"}}), glowing(el([4, 4, 4], [12, 12, 12], {f: {"texture": "#core"} for f in allf}), on)]+[el([x, 3, z], [x+3, 13, z+3], W_) for x in (0, 13) for z in (0, 13)]+[el(f_, t_, M_) for f_, t_ in (([3, 7, .5], [13, 9, 2]), ([3, 7, 14], [13, 9, 15.5]), ([.5, 7, 3], [2, 9, 13]), ([14, 7, 3], [15.5, 9, 13]))]
for on, nm in ((0, "fusion_reactor"), (1, "fusion_reactor_on")): boxmodel(nm, reactor(on), {**TX, "core": "fusion_core_on" if on else "fusion_core", "coil": "magnet_winding"})
lit4("fusion_reactor")
# лазерный бур: корпус с радиаторами, снизу излучатель; линза - стекло в кольце
for nm, c0_ in (("laser_eye", ["1c0c10", "2c1218", "401a24", "5c2834"]), ("laser_eye_on", ["b01028", "ff3850", "ffa0a8", "ffffff"])):
    a = np.zeros((16, 16, 3))
    for y in range(16):
        for x in range(16): a[y, x] = rgb(c0_[int(np.clip(4.2-np.hypot(x-7.5, y-7.5)*.62, 0, 3))])
    save("block", nm, a)
pulse("laser_eye_on", .7, t=2)
def bore(on): return [el([1, 6, 1], [15, 16, 15], {**{f: {"texture": "#side", "uv": [1, 3, 15, 13]} for f in S4}, "up": {"texture": "#top", "cullface": "up"}, "down": {"texture": "#dark"}}), el([3, 3, 3], [13, 6, 13], M_), glowing(el([5, 0, 5], [11, 3, 11], {f: {"texture": "#eye", "uv": [4, 4, 12, 12]} for f in allf}), on)]+[el([x, 7+k*3, .2], [x+2, 8.4+k*3, 1], M_) for x in (3, 7, 11) for k in range(3)]+[el([x, 7+k*3, 15], [x+2, 8.4+k*3, 15.8], M_) for x in (3, 7, 11) for k in range(3)]+[el([.4, 9, 4], [1, 13, 12], {f: {"texture": "#eye", "uv": [2, 6, 14, 10]} for f in allf}), el([15, 9, 4], [15.6, 13, 12], {f: {"texture": "#eye", "uv": [2, 6, 14, 10]} for f in allf})]
for on, nm in ((0, "laser_drill"), (1, "laser_drill_on")): boxmodel(nm, bore(on), {**TX, "eye": "laser_eye_on" if on else "laser_eye"})
lit4("laser_drill")
g_ = np.zeros((16, 16, 3)); al = np.zeros((16, 16)); rect(g_, 0, 0, 15, 15, rgb("ffb0b8")); al[:] = .34
for k in range(16):
    for d in (-1, 0): x_ = k+d; (0 <= x_ < 16 and k % 5 == 2) and (g_.__setitem__((15-k, x_), rgb("ffffff")), al.__setitem__((15-k, x_), .8))
save("block", "lens_glass", g_, al); G_ = fa("#glass")
boxmodel("focus_lens", [el([3, 5, 3], [13, 11, 13], {f: {"texture": "#glass", "uv": [3, 3, 13, 13] if f in ("up", "down") else [3, 5, 13, 11]} for f in allf})]+[el(f_, t_, M_) for f_, t_ in (([1, 6, 1], [15, 10, 3]), ([1, 6, 13], [15, 10, 15]), ([1, 6, 3], [3, 10, 13]), ([13, 6, 3], [15, 10, 13]))]+[el([x, 0, z], [x+1.6, 16, z+1.6], D_) for x in (1.4, 13) for z in (1.4, 13)], {"metal": "platinum_block", "dark": "jovian_dark", "glass": "lens_glass", "particle": "platinum_block"})
o = json.load(open(A+"models/block/focus_lens.json")); o["render_type"] = "minecraft:translucent"; dump(A+"models/block/focus_lens.json", o); both("focus_lens")
# телескоп: поворотная вилка, труба рисуется отдельно
a = canvas(GA, 3); [rect(a, 0, y, 15, y, c_(GA, 4 if y in (1, 9) else 1)) for y in (1, 7, 9, 15)]; rect(a, 0, 4, 15, 4, rgb("ffb040")); save("block", "telescope_metal", grain(a, 7161, .03))
a = np.zeros((16, 16, 3))
for y in range(16):
    for x in range(16): a[y, x] = rgb(["081028", "102048", "1c3c78", "4878c0", "c8e8ff"][int(np.clip((np.hypot(x-4, y-4) < 2.4)*4+2.6-np.hypot(x-7.5, y-7.5)*.32, 0, 4))])
save("block", "telescope_lens", a); T_M = fa("#tube")
tube_ = [el([5, 5, -6], [11, 11, 12], T_M), el([4.4, 4.4, -9], [11.6, 11.6, -4], M_), el([5, 5, -9.1], [11, 11, -8.9], {f: {"texture": "#lens"} for f in allf}), el([6.4, 6.4, 12], [9.6, 9.6, 16], D_), el([7, 11, 2], [9, 13, 11], M_), el([7.2, 11.2, 1.8], [8.8, 12.8, 2], {f: {"texture": "#lens"} for f in allf}), el([4, 7, 6.5], [12, 9, 9.5], D_)]
boxmodel("telescope_tube", tube_, {**TX, "tube": "telescope_metal", "lens": "telescope_lens"})
tb = [el([2, 0, 2], [14, 3, 14], {**{f: {"texture": "#side", "uv": [2, 11, 14, 14]} for f in S4}, "up": {"texture": "#top"}, "down": {"texture": "#dark", "cullface": "down"}}), el([5.5, 3, 5.5], [10.5, 8, 10.5], M_), el([2.2, 8, 6], [13.8, 9.6, 10], D_), el([2.2, 9.6, 6.6], [3.8, 16.6, 9.4], M_), el([12.2, 9.6, 6.6], [13.8, 16.6, 9.4], M_)]
for nm in ("telescope", "telescope_on"): boxmodel(nm, tb, {**TX})
lit4("telescope"); up_ = json.loads(json.dumps(tube_))
for e_ in up_: e_["from"][1] += 7.2; e_["to"][1] += 7.2; e_["rotation"] = {"origin": [8, 15.2, 8], "axis": "x", "angle": 22.5}
dump(A+"models/item/telescope.json", {"parent": "minecraft:block/block", "textures": {k: i("block/"+v) for k, v in {**TX, "tube": "telescope_metal", "lens": "telescope_lens"}.items()}, "elements": tb+up_, "display": {"gui": {"rotation": [30, 225, 0], "translation": [0, -1.4, 0], "scale": [.46]*3}, "ground": {"scale": [.25]*3, "translation": [0, 3, 0]}, "fixed": {"scale": [.5]*3}}})
# площадка и зонд
a = canvas(JS, 1); bevel(a, 0, 0, 15, 15, JS, 3)
for y in range(16):
    for x in range(16):
        d = np.hypot(x-7.5, y-7.5)
        if 5.2 < d < 6.4: a[y, x] = rgb("34e0c4")
        elif d < 2.2: a[y, x] = rgb("ffb040")
save("block", "probe_pad_top", a)
boxmodel("probe_pad", [el([0, 0, 0], [16, 4, 16], {**{f: {"texture": "#side", "uv": [0, 8, 16, 12]} for f in S4}, "up": {"texture": "#ring"}, "down": {"texture": "#dark", "cullface": "down"}})]+[el([x, 4, z], [x+3, 6, z+3], M_) for x in (1, 12) for z in (1, 12)], {**TX, "ring": "probe_pad_top"}); both("probe_pad")
PN = fa("#gold"); prb = [el([5.5, 1, 5.5], [10.5, 9, 10.5], PN), el([6.5, 0, 6.5], [9.5, 1, 9.5], D_), el([7, 9, 7], [9, 11, 9], M_), el([4, 11, 4], [12, 11.8, 12], M_), el([5, 11.8, 5], [11, 12.4, 11], {f: {"texture": "#lens"} for f in allf}), el([7.6, 12.4, 7.6], [8.4, 15, 8.4], D_), el([-3, 4, 7.4], [5.5, 7, 8.6], {f: {"texture": "#wing", "uv": [0, 0, 16, 6]} for f in allf}), el([10.5, 4, 7.4], [19, 7, 8.6], {f: {"texture": "#wing", "uv": [0, 0, 16, 6]} for f in allf}), el([7.6, 6, 10.5], [8.4, 6.8, 16], M_)]
PT = {**TX, "gold": "solar_steel_plating", "lens": "telescope_lens", "wing": "solar_panel_top"}; boxmodel("probe_flying", prb, PT)
dump(A+"models/item/saturn_probe.json", {"parent": "minecraft:block/block", "textures": {k: i("block/"+v) for k, v in PT.items()}, "elements": prb, "display": {"gui": {"rotation": [30, 215, 0], "translation": [0, .4, 0], "scale": [.62]*3}, "ground": {"scale": [.35]*3, "translation": [0, 3, 0]}, "fixed": {"scale": [.7]*3}, "firstperson_righthand": {"scale": [.4]*3, "rotation": [0, 45, 0]}, "thirdperson_righthand": {"scale": [.375]*3, "rotation": [75, 45, 0], "translation": [0, 2.5, 0]}}})
MK = [*JF, "gas_scoop", "fusion_reactor", "laser_drill", "telescope", "focus_lens", "probe_pad"]
# ====================================================================== предметы
def cell_(name, core, shell=("1c2430", "4a5a70", "8ca0b8", "dce8f4")):
    k, s0, s1, s2 = shell; c0, c1, c2 = core
    art(name, ["......kkkk......", "......kSSk......", ".....kkkkkk.....", "....ksSSSSsk....", "....kSWSSSSk....", "....kkkkkkkk....", "....kaAbbaak....", "....kabBBbak....", "....kaBWbAak....", "....kabbBaak....", "....kaAbbBak....", "....kkkkkkkk....", "....kSWSSSSk....", "....ksSSSSsk....", ".....kkkkkk.....", "................"], {"k": k, "s": s0, "S": s1, "W": s2, "a": c0, "b": c1, "A": c1, "B": c2})
cell_("gas_cylinder", ("141c28", "1c2634", "26323f")); cell_("jovian_gas", ("8c4818", "d08838", "ffd898")); cell_("hydrogen_cell", ("1c5ca8", "58b0f0", "d8f4ff")); cell_("ammonia_cell", ("5c7818", "a8c838", "f0ffa8")); cell_("helium3_cell", ("a86c10", "ffc840", "fff8c8")); cell_("cryofluid_cell", ("107890", "40d8e8", "e0ffff"), ("0c2c3c", "3c7890", "90c8d8", "f4ffff"))
art("metallic_hydrogen", ["................", ".......kk.......", "......kWck......", "......kcbk......", ".....kWccbk.....", ".....kcccbk.....", "....kWccccbk....", "...kWWcccccbk...", "..kWWccccccbbk..", "..kWcccccccbbk..", "..kccccccccbdk..", "..kccccccccbdk..", "...kccccccbdk...", "....kbbbbddk....", ".....kkkkkk.....", "................"], {"k": "14203c", "W": "ffffff", "c": "b8c8e8", "b": "7088b8", "d": "3c4c80"})
art("core_fragment", ["................", ".........kk.....", "........kYok....", "...kk..kYyok....", "..kYok.kYyork...", "..kYyokkyyorrk..", "..kyyokYWyorrk..", "...kyokyWyorrk..", "...koorkyyorrk..", "..kkoorkyoorkk..", ".kYokorkoorrk...", ".kyyokkkorrk.k..", ".koorrkkorrkkok.", "..korrk.krk.kok.", "...kkk...k...k..", "................"], {"k": "2c0c08", "W": "ffffff", "Y": "fff4b0", "y": "ffc048", "o": "f06820", "r": "981c10"})
art("saturn_crystal", ["................", ".......kk.......", "......kWck......", ".....kWcbk......", ".....kWcbbk..yy.", "....kWWcbbk.yYy.", "....kWccbbkyYy..", "....kWccbbYYy...", "...kkWccYYYykk..", "..yYkWYYYybdk...", ".yYYYYYYbbbdk...", ".yYYyykcbbdk....", "..yy..kcbddk....", ".......kbdk.....", "........kk......", "................"], {"k": "2c2410", "W": "ffffff", "c": "fff0c0", "b": "e8c070", "d": "a87c38", "y": "c89848", "Y": "ffe8a8"})
def jov(src, name, warm=False):                                         # светлая сталь прошлого уровня темнеет до синевы Юпитера, золото становится бирюзой
    a = np.array(Image.open(A+f"textures/item/{src}.png").convert("RGBA")).astype(float)[:16]; al = a[..., 3] > 0; out = np.zeros((16, 16, 3))
    lum = a[..., :3].sum(2)/765; gold_ = al & (a[..., 0]-a[..., 2] > 70) & (lum >= .26); met = al & ~gold_ & (lum >= .26)
    for y, x in zip(*np.where(al)):
        if lum[y, x] < .26: out[y, x] = rgb("080e20"); continue
        m_ = gold_ if gold_[y, x] else met; lo, hi = lum[m_].min(), lum[m_].max(); k = (lum[y, x]-lo)/max(.05, hi-lo)
        out[y, x] = rgb((["b84c14", "f08828", "ffb848", "ffe494", "ffffff"] if warm else TQ)[int(k*4)]) if gold_[y, x] else rgb(JV[1+int(k**1.6*4)])
    save("item", name, out, al.astype(float)); item_flat(name)
for s_, n in (("stellar_fin", "jovian_fin"), ("stellar_nose_cone", "jovian_nose_cone"), ("stellar_engine", "fusion_engine"), ("stellar_tank", "metallic_tank"), ("giant_navigation_core", "saturn_navigation_core"), ("magnesium_fuel_rod", "plasma_rod")): jov(s_, n)
jov("magnesium_fuel_rod", "fusion_rod", True); tint("vacuum_filter", "palladium_filter", ["0c1430", "385694", "34e0c4", "e0c8a0", "fff8e0"])
OSP, RHP, NDP, PDP = ["243c64", "4870a0", "84acd4", "bcdcf4", "ffffff"], ["80405c", "b8708c", "e8a4b8", "ffd4de", "ffffff"], ["4a2c68", "7c50a4", "b084d0", "dcb8f0", "fcf0ff"], ["7c6048", "a88c68", "d4b88c", "f0dcb8", "fffaec"]
for m_, p_ in (("osmium", OSP), ("rhodium", RHP), ("neodymium", NDP), ("palladium", PDP)): tint("raw_titanium", "raw_"+m_, p_); tint("titanium_ingot", m_+"_ingot", p_); smelt(m_+"_ingot", "raw_"+m_, m_+"_ingot", 3)
tint("titanium_ingot", "galilean_ingot", GA[1:]); tint("titanium_plate", "galilean_plate", GA[1:]); tint("titanium_ingot", "magnet_ingot", ["2c1c48", "543484", "a03c6c", "e8685c", "ffc8a0"]); tint("titanium_ingot", "jovium_ingot", ["5c140c", "b03414", "f07828", "ffc060", "fff4d0"])
art("magnet_coil", ["................", "...kkkkkkkkkk...", "..kpppppppppPk..", ".kpkkkkkkkkkkPk.", ".kpkcCWcCWcCkPk.", ".kpkcCccCccCkPk.", ".kpkkkkkkkkkkPk.", ".kpkcCWcCWcCkPk.", ".kpkcCccCccCkPk.", ".kpkkkkkkkkkkPk.", ".kpkcCWcCWcCkPk.", ".kpkcCccCccCkPk.", ".kpkkkkkkkkkkPk.", "..kPPPPPPPPPPk..", "...kkkkkkkkkk...", "................"], {"k": "1c1028", "p": "a084c8", "P": "543484", "c": "8c3c18", "C": "e08840", "W": "ffd8a0"})
art("jovian_upgrade", ["................", "..kkkkkkkkkkkk..", ".kbbbbbbbbbbbbk.", ".kbwbwbwbwbwbbk.", ".kbbbbbbbbbbbbk.", ".kbbmmMMMMmmbbk.", ".kbmMkbbbbkMmbk.", ".kbMkbbGGbbkMbk.", ".kbbbbbGGbbbbbk.", ".kbbbbbMMbbbbbk.", ".kbbbbbmmbbbbbk.", ".kbbbbbmmbbbbbk.", ".kbwbbbmmbbbwbk.", ".kbbbbbbbbbbbbk.", "..kkkkkkkkkkkk..", "................"], {"k": "101c30", "b": "1c4468", "w": "4c90c0", "m": "385694", "M": "a4c8ec", "G": "34e0c4"})
# скафандр: тёмно-синяя ткань, бирюзовые швы, янтарное стекло
def recolor4(im):
    a = np.array(im.convert("RGBA")).astype(float); out = a.copy()
    for y, x in zip(*np.where(a[..., 3] > 0)):
        r__, g__, b_ = a[y, x, :3]; hi, lo_ = max(r__, g__, b_), min(r__, g__, b_); l_ = (r__+g__+b_)/765
        out[y, x, :3] = rgb(["0c5c5c", "14988c", "34e0c4", "9cfff0", "ffffff"][min(4, int(l_*5.4))]) if hi-lo_ > 60 else rgb(["0a1022", "121c3a", "1e2e58", "30467c", "4c6aa4", "88acd8", "dcecfa"][min(6, int(l_**1.05*8.2))])
    return Image.fromarray(out.astype("uint8"), "RGBA")
for l_ in (1, 2): recolor4(Image.open(A+f"textures/models/armor/refractory_suit_layer_{l_}.png")).save(A+f"textures/models/armor/jovian_suit_layer_{l_}.png")
for p_ in PARTS_: recolor4(Image.open(A+f"textures/item/refractory_suit_{p_}.png")).save(A+f"textures/item/jovian_suit_{p_}.png"); item_flat("jovian_suit_"+p_)
for t_, p_ in (("head_armor", "helmet"), ("chest_armor", "chestplate"), ("leg_armor", "leggings"), ("foot_armor", "boots")): more(R+f"data/minecraft/tags/item/{t_}.json", ["jovian_suit_"+p_])
# ====================================================================== инструменты: раздвоенные лезвия, между ними бежит разряд
exec(next(l for l in open("tools/gen_tools3d.py").read().split("\n") if l.startswith("def R(ax")))
SET["jovian"] = {"metal": ["17244c", "2a4278", "4464a4", "6c90cc", "a8ccf0"], "edge": ["14b8a4", "34e0c4", "80f8e4", "c8fff4", "ffffff"], "grip": ["0a0e1c", "141c34", "20304e", "304468", "4a6490"], "trim": ["a8501c", "e07c28", "ffb040", "ffd888", "fff6d8"]}
GLOW |= {("jovian", "edge"), ("jovian", "trim")}
for m_, p_ in SET["jovian"].items(): texture("jovian", m_, p_)
def jshaft(top=11, low=-10):
    s = Shape("jovian"); s.box("grip", -.6, low, .6, top, .6)
    for k in range(3): s.box("metal", -1.05, low+1+k*2.6, 1.05, low+2.4+k*2.6, 1.05)
    return s.box("metal", -1.2, low-1.4, 1.2, low+.4, 1.2).box("trim", -.55, low-2.3, .55, low-1.2, .55, 45).box("edge", -.32, low+9.4, .32, top-2.4, .74)
s = jshaft(); s.box("metal", -1.7, 8.8, 1.7, 13.4, 1.4).box("trim", -.9, 10.2, .9, 12, 1.62, 45)
for d in (-1, 1):
    s.limb(d, d*1.6, 12.8, [(3.4, 1.5, .85, 0, "metal"), (3.8, 1.3, .7, 22.5, "metal"), (4.6, .9, .45, 45, "metal")]); s.limb(d, d*1.6, 10.2, [(3.0, 1.2, .7, 0, "metal"), (3.4, 1.0, .55, 22.5, "metal"), (3.0, .7, .4, 45, "metal")]); s.limb(d, d*1.6, 11.5, [(3.2, .5, .3, 0, "edge"), (3.8, .5, .26, 22.5, "edge"), (4.8, .5, .22, 45, "edge")])
    s.box("trim", d*2.6, 13.4, d*3.4, 15.2, .45, d*-22.5)
s.save("jovian_pickaxe")
s = jshaft(); s.box("metal", -1.6, 7.4, 1.6, 13.4, 1.4).box("trim", -.9, 9.6, .9, 11.4, 1.62, 45).box("metal", 1.4, 11.4, 5.4, 13.6, .85).box("metal", 1.4, 7.2, 5.4, 9.2, .85).box("metal", 5.0, 11.2, 7.4, 15.4, .65, -22.5).box("metal", 5.0, 5.4, 7.4, 9.6, .65, 22.5).box("edge", 7.0, 6.2, 7.9, 14.6, .32).box("edge", 3.0, 9.9, 7.0, 10.7, .24).box("metal", -4.6, 9.2, -1.5, 11.6, .8).box("edge", -5.6, 9.6, -4.6, 11.2, .4); s.save("jovian_axe")
s = jshaft(8); s.box("metal", -1.4, 5.6, 1.4, 8.6, 1.25).box("metal", -3.2, 8.2, -1.5, 14.6, .6).box("metal", 1.5, 8.2, 3.2, 14.6, .6).box("metal", -3.0, 8, 3.0, 9.4, .75).box("edge", -1.5, 9.4, 1.5, 14.2, .2).box("edge", -2.6, 14.4, -1.2, 16, .35, 22.5).box("edge", 1.2, 14.4, 2.6, 16, .35, -22.5).box("trim", -.8, 6.2, .8, 7.8, 1.42, 45); s.save("jovian_shovel")
s = Shape("jovian"); s.box("grip", -.8, -10.4, .8, -5.4, .8).box("metal", -1.05, -9.2, 1.05, -8.2, 1.05).box("metal", -1.05, -7.2, 1.05, -6.4, 1.05).box("trim", -.9, -12, .9, -10.2, .9, 45).box("metal", -3.8, -5.4, 3.8, -4, 1.0).box("metal", -5.2, -5.4, -3.6, -1.6, .7, -22.5).box("metal", 3.6, -5.4, 5.2, -1.6, .7, 22.5).box("trim", -1.0, -5.7, 1.0, -3.7, 1.35, 45)
s.box("metal", -2.2, -3.8, -.9, 9.8, .55).box("metal", .9, -3.8, 2.2, 11.4, .55).box("edge", -.5, -3.4, .5, 12.4, .26).box("edge", -2.7, -3, -2.2, 9.2, .28).box("edge", 2.2, -3, 2.7, 10.8, .28).box("metal", -2.0, 9.2, -.8, 11.8, .45, -22.5).box("metal", .8, 10.8, 2.0, 13.4, .45, 22.5); s.save("jovian_sword")
R = "src/main/resources/"
# ====================================================================== добыча и теги
for n in [*JB, *MK, *JM, "galilean_vent", "cryo_moss"]: lt(n, {"type": "minecraft:item", "name": i(n)})
for n in ("cryo_sprout", "spore_bulb"): dump(D+f"loot_table/blocks/{n}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": i(n)}]}]})
for n, w, lo, hi in (("osmium_ore", "raw_osmium", 1, 2), ("rhodium_ore", "raw_rhodium", 1, 2), ("neodymium_ore", "raw_neodymium", 1, 2), ("palladium_ore", "raw_palladium", 1, 2)): drop(n, w, lo, hi)
SOFT = ["ceres_regolith", "yellow_sulfur", "red_sulfur", "sulfur_frost", "ganymede_dust", "callisto_dust"]
more(TG+"mineable/pickaxe.json", [n for n in [*JB, *JO, *MK, *JM, "galilean_vent"] if n not in SOFT]); more(TG+"mineable/shovel.json", SOFT); more(TG+"mineable/hoe.json", ["cryo_moss"]) if os.path.exists(TG+"mineable/hoe.json") else tag("block", "mineable/hoe", ["cryo_moss"], "minecraft")
for k in ("block", "item"): more(R+f"data/c/tags/{k}/ores.json", list(JO))
more(D+"tags/block/mars_ground.json", [*JB, *JO, "cryo_moss"]); more(D+"tags/item/rations.json", ["cryo_sprout"])
for w_, l_ in (("io", ["io_rock"]), ("europa", ["europa_rock"]), ("ganymede", ["ganymede_rock"]), ("callisto", ["callisto_rock"]), ("ceres", ["ceres_rock"])): tag("block", w_+"_ore_replaceables", l_)
more(D+"tags/block/needs_tier_5.json", list(JO)); tag("block", "needs_tier_6", ["jovium_block", "galilean_block"]); more(TG+"needs_diamond_tool.json", [*JO, *JM, "focus_lens"])
for k in range(1, 7): tagraw(D+f"tags/block/incorrect_for_tier_{k}.json", ["#"+i(f"needs_tier_{j}") for j in range(2, 7) if j > k])
more(R+"data/minecraft/tags/block/incorrect_for_diamond_tool.json", ["#pocketsun:needs_tier_6"]); more(R+"data/minecraft/tags/block/incorrect_for_netherite_tool.json", ["#pocketsun:needs_tier_6"])
for t_ in ("pickaxes", "axes", "shovels", "swords"): more(R+f"data/minecraft/tags/item/{t_}.json", ["jovian_"+t_[:-1]])
J5 = ["jovian_gas", "hydrogen_cell", "ammonia_cell", "helium3_cell", "cryofluid_cell", "metallic_hydrogen", "core_fragment", "saturn_crystal", "plasma_rod", "fusion_rod", "osmium_ingot", "rhodium_ingot", "neodymium_ingot", "palladium_ingot", "galilean_ingot", "magnet_ingot", "jovium_ingot", "galilean_plate", "magnet_coil", "jovian_fin", "jovian_nose_cone", "palladium_filter", "fusion_engine", "metallic_tank", "saturn_navigation_core", "saturn_probe", *MK, "jovian_upgrade", *["jovian_"+k for k in ("pickaxe", "axe", "shovel", "sword")], *["jovian_suit_"+p_ for p_ in PARTS_]]
tag("item", "tier_5", J5)
# ====================================================================== рецепты
SP5, PLT, SC_, MF_, DG, GP, GI, JI, MI = "solar_steel_plate", "platinum_ingot", "superconductor", "machine_frame", "diamond_glass", "galilean_plate", "galilean_ingot", "jovium_ingot", "magnet_ingot"
shaped("gas_cylinder", [" C ", "P P", "PPP"], {"P": "titanium_plate", "C": "copper_plate"}, 8)
shaped("gas_scoop", ["P P", "PSP", "CFC"], {"P": SP5, "S": SC_, "C": "copper_plate", "F": MF_}); shaped("gas_separator", ["PGP", "GFG", "PCP"], {"P": SP5, "G": "tungsten_glass", "F": MF_, "C": "coolant_cell"})
shaped("diamond_press", ["PBP", "DFD", "PBP"], {"P": SP5, "B": "minecraft:piston", "D": "minecraft:diamond", "F": MF_}); shaped("fuel_synthesizer", ["PEP", "SFS", "PLP"], {"P": SP5, "E": "empty_fuel_rod", "S": SC_, "F": MF_, "L": PLT})
shaped("cryostat", ["PGP", "CFC", "PLP"], {"P": SP5, "G": DG, "C": "cooler", "F": MF_, "L": PLT}); shaped("plasma_furnace", ["PSP", "GOG", "PLP"], {"P": SP5, "S": SC_, "G": DG, "O": "solar_forge", "L": PLT})
shaped("focus_lens", ["RGR", "GDG", "RGR"], {"R": "rhodium_ingot", "G": DG, "D": "minecraft:diamond"}, 2); shaped("laser_drill", ["PSP", "MFM", "PLP"], {"P": GP, "S": SC_, "M": MI, "F": MF_, "L": "focus_lens"})
shaped("magnet_coil", ["MCM", "C C", "MCM"], {"M": MI, "C": "copper_plate"}); shaped("fusion_reactor", ["MPM", "PBP", "MPM"], {"M": "magnet_coil", "P": GP, "B": "stellar_block"})
shaped("telescope", ["LOR", " FO", "PSP"], {"L": "focus_lens", "O": "osmium_ingot", "R": "rhodium_ingot", "F": MF_, "P": GP, "S": SC_}); shaped("probe_pad", ["MRM", "PLP"], {"M": MI, "R": "minecraft:redstone_block", "P": GP, "L": "launch_pad"})
shaped("saturn_probe", ["GTG", "SCS", "PMP"], {"G": "solar_wing" if False else "platinum_ingot", "T": "signal_scanner", "S": "bismuth_solar_panel", "C": "metallic_hydrogen", "P": "palladium_ingot", "M": "magnet_coil"})
for n, a_ in (("galilean_block", GI), ("jovium_block", JI)): shaped(n, ["PPP", "PPP", "PPP"], {"P": a_}); shapeless(n.split("_")[0]+"_from_block", [n], a_, 9)
shaped("jovian_plating", ["PP", "PP"], {"P": GP}, 16); shaped("jovian_panel", ["PCP"], {"P": GP, "C": "cryofluid_cell"}, 8)
shaped("jovian_fin", [" P", "PP", "PJ"], {"P": GP, "J": JI}, 4); shaped("jovian_nose_cone", [" P ", "PGP", "PJP"], {"P": GP, "G": DG, "J": JI}); shaped("palladium_filter", [" G ", "PCP", " G "], {"G": "graphite", "P": "palladium_ingot", "C": "cryofluid_cell"}, 2)
shaped("fusion_engine", ["PJP", "MCM", "JPJ"], {"P": GP, "J": JI, "M": "magnet_coil", "C": "metallic_hydrogen"}); shaped("metallic_tank", ["PHP", "PGP", "PHP"], {"P": GP, "H": "palladium_ingot", "G": DG}); shaped("saturn_navigation_core", ["RNR", "JCJ", "RNR"], {"R": "rhodium_ingot", "N": "neodymium_ingot", "J": JI, "C": "saturn_crystal"})
shaped("jovian_upgrade", ["I I", " R ", "I I"], {"I": GI, "R": TRD})
for k in ("pickaxe", "axe", "shovel", "sword"): rec(f"jovian_{k}", {"type": "minecraft:smithing_transform", "template": {"item": i("jovian_upgrade")}, "base": {"item": i("solar_"+k)}, "addition": {"item": i(GI)}, "result": {"id": i("jovian_"+k), "count": 1}})
shaped("jovian_suit_helmet", ["GJG", "PHP", " C "], {"G": GI, "J": JI, "P": "palladium_ingot", "H": "refractory_suit_helmet", "C": "cryofluid_cell"}); shaped("jovian_suit_chestplate", ["GCG", "PKP", "GJG"], {"G": GI, "J": JI, "P": "palladium_ingot", "K": "refractory_suit_chestplate", "C": "cryofluid_cell"})
shaped("jovian_suit_leggings", ["GJG", "PLP", "G G"], {"G": GI, "J": JI, "P": "palladium_ingot", "L": "refractory_suit_leggings"}); shaped("jovian_suit_boots", ["G G", "JBJ"], {"G": GI, "J": JI, "B": "refractory_suit_boots"})
# ====================================================================== достижения
any4 = {"done": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": i("jovian_suit_"+p_)} for p_ in PARTS_]}}}
adv("ceres", "belt", "bright_salt", code, "challenge"); adv("occator", "ceres", "ceres_rock", code, "goal"); adv("gas", "jupiter", "gas_scoop", has("jovian_gas")); adv("metallic", "gas", "metallic_hydrogen", has("metallic_hydrogen"), "goal"); adv("plasma_rod", "metallic", "plasma_rod", has("plasma_rod"), "goal"); adv("red_storm", "jupiter", "red_sulfur", code, "goal")
adv("io", "jupiter", "yellow_sulfur", code, "challenge"); adv("patera", "io", "io_rock", code, "goal"); adv("europa", "jupiter", "europa_red_ice", code, "challenge"); adv("europa_ocean", "europa", "rhodium_ore", code, "goal"); adv("ganymede", "jupiter", "ganymede_ice", code, "challenge"); adv("callisto", "jupiter", "callisto_ice", code, "challenge"); adv("valhalla", "callisto", "callisto_rock", code, "goal"); adv("simple_life", "ganymede", "cryo_sprout", code, "goal")
adv("galilean", "io", GI, has(GI), "goal"); adv("jovian_tools", "galilean", "jovian_pickaxe", has("jovian_pickaxe"), "goal"); adv("laser", "galilean", "laser_drill", code, "goal"); adv("core_fragment", "laser", "core_fragment", code, "challenge"); adv("suit4", "core_fragment", "jovian_suit_helmet", any4, "challenge"); adv("fusion", "galilean", "fusion_reactor", has("fusion_reactor"), "goal")
adv("telescope", "callisto", "telescope", code, "goal"); adv("saturn_window", "telescope", "telescope", code, "challenge"); adv("saturn_probe", "saturn_window", "saturn_probe", code, "goal"); adv("saturn_crystal", "saturn_probe", "saturn_crystal", code, "challenge"); adv("fusion_rod", "saturn_crystal", "fusion_rod", has("fusion_rod"), "goal"); adv("rocket5", "fusion_rod", "fusion_engine", code, "challenge")
# ====================================================================== миры
dump(D+"worldgen/noise/galilean.json", {"firstOctave": -7, "amplitudes": [1, .7, .4, .2]})
for w_ in J_ZONES: dt = json.load(open(D+"dimension_type/belt.json")); dt.pop("fixed_time", None); dt.update({"effects": i(w_), "ambient_light": .05, "bed_works": True, "has_skylight": True}); dump(D+f"dimension_type/{w_}.json", dt)
bed = cond({"type": "minecraft:vertical_gradient", "random_name": "minecraft:bedrock_floor", "true_at_and_below": {"above_bottom": 0}, "false_at_and_above": {"above_bottom": 5}}, put("minecraft:bedrock"))
sm = lambda lo, b_, hi=10.0: cond(nt("surface_mix", lo, hi), put(b_)); top_ = lambda *r: cond({"type": "minecraft:above_preliminary_surface"}, seq(*r)); skin_ = lambda d, *r: cond(floor(d, True), seq(*r))
ROCK = {"ceres": "ceres_rock", "io": "io_rock", "europa": "europa_ice", "ganymede": "ganymede_rock", "callisto": "callisto_rock"}
SR = {"ceres": seq(bed, top_(cond(is_("occator"), skin_(2, sm(.30, "bright_salt"), put("ceres_regolith"))), cond(is_("ahuna_mons"), seq(skin_(0, sm(.10, "bright_salt"), sm(-10.0, "ancient_ice", -.30)), *layers(200, 90, ["ceres_rock", "ancient_ice", "ceres_rock", "ceres_rock", "bright_salt", "ceres_rock"]))), skin_(2, sm(.55, "ceres_rock"), sm(-10.0, "bright_salt", -.86), put("ceres_regolith"))), put("ceres_rock")),
      "io": seq(bed, top_(cond(is_("io_patera"), skin_(1, sm(.34, "red_sulfur"), put("io_rock"))), cond(yab(112), seq(skin_(0, sm(.22, "sulfur_frost")), *layers(230, 112, ["io_rock", "io_rock", "yellow_sulfur", "io_rock", "red_sulfur", "io_rock"]))), cond(is_("io_rings"), skin_(2, sm(.42, "yellow_sulfur"), put("red_sulfur"))), cond(is_("io_frost"), skin_(2, sm(.34, "yellow_sulfur"), put("sulfur_frost"))), skin_(3, sm(.48, "red_sulfur"), sm(-10.0, "sulfur_frost", -.46), put("yellow_sulfur"))), put("io_rock")),
      "europa": seq(bed, below(48, put("europa_rock")), top_(cond(is_("europa_lineae"), skin_(3, sm(.52, "europa_ice"), put("europa_red_ice"))), cond(is_("europa_chaos"), skin_(2, sm(.16, "europa_red_ice"), put("europa_ice"))), skin_(1, sm(.70, "europa_red_ice"))), put("europa_ice")),
      "ganymede": seq(bed, top_(cond(is_("ganymede_peaks"), seq(cond(yab(138), skin_(2, sm(-.20, "ganymede_ice"))), skin_(0, sm(.30, "ganymede_dust")), *layers(200, 96, ["ganymede_rock", "ganymede_rock", "ganymede_ice", "ganymede_rock", "ganymede_dust", "ganymede_rock"]))), cond(is_("ganymede_grooves"), skin_(2, sm(.36, "ganymede_dust"), put("ganymede_ice"))), skin_(2, sm(.50, "ganymede_rock"), sm(-10.0, "ganymede_ice", -.70), put("ganymede_dust"))), put("ganymede_rock")),
      "callisto": seq(bed, top_(cond(is_("callisto_spires"), seq(cond(yab(104), skin_(3, put("callisto_ice"))), skin_(2, sm(.20, "callisto_ice"), put("callisto_dust")))), cond(is_("valhalla"), seq(cond(yab(128), skin_(2, sm(-.10, "callisto_ice"))), skin_(1, sm(.30, "callisto_ice"), sm(-.40, "callisto_dust")))), skin_(2, sm(.62, "callisto_ice"), sm(-10.0, "callisto_rock", -.40), put("callisto_dust"))), put("callisto_rock"))}
hore("osmium", "osmium_ore", 6, 11, 20, 190, "io_ore_replaceables"); hore("rhodium", "rhodium_ore", 6, 11, 5, 36, "europa_ore_replaceables"); hore("neodymium", "neodymium_ore", 6, 11, 12, 170, "ganymede_ore_replaceables"); hore("palladium", "palladium_ore", 6, 11, 12, 170, "callisto_ore_replaceables"); hore("ceres_salt", "bright_salt", 14, 8, 20, 90, "ceres_ore_replaceables"); hore("ceres_nickel", "belt_nickel_ore", 7, 9, 12, 110, "ceres_ore_replaceables"); hore("ceres_ice", "ancient_ice", 20, 7, 20, 90, "ceres_ore_replaceables")
dump(D+"worldgen/configured_feature/galilean_decor.json", {"type": i("galilean_decor"), "config": {}}); pf("galilean_decor", "galilean_decor", [])
ORES_ = {"ceres": ("ceres_salt", "ceres_nickel", "ceres_ice"), "io": ("osmium",), "europa": ("rhodium",), "ganymede": ("neodymium",), "callisto": ("palladium",)}
WT = {"ceres": ("3f7fc8", "0c2c50"), "io": ("8c8c30", "2c2c0c"), "europa": ("1c5c8c", "041c34"), "ganymede": ("38a8a8", "0c3c44"), "callisto": ("38a8a8", "0c3c44")}
FGJ = {"io": "2a200c", "ceres": "000000", "europa": "04060a", "ganymede": "000000", "callisto": "000000"}
base_ns = json.load(open(D+"worldgen/noise_settings/mercury.json"))
for w_, zs in J_ZONES.items():
    rf = lambda part: {"type": i("galilean_relief"), "noise": i("galilean"), "world": w_, "part": part}
    for p_ in ("height", "zone")+(("floor", "roof") if w_ == "europa" else ()): dump(D+f"worldgen/density_function/{w_}/{p_}.json", flat2(rf(p_)))
    gr_ = df("y_clamped_gradient", from_y=0, to_y=256, from_value=.8, to_value=-.8); dep_ = add(gr_, i(w_+"/height"))
    body = mul(5.0, dep_) if w_ == "io" else mx(mul(5.0, add(gr_, i(w_+"/floor"))), mn(mul(5.0, dep_), mul(-5.0, add(gr_, i(w_+"/roof"))))) if w_ == "europa" else mn(mul(5.0, dep_), tun_)
    fin_ = add(body, df("y_clamped_gradient", from_y=0, to_y=9, from_value=1.2, to_value=0.0)); ns = json.loads(json.dumps(base_ns))
    ns["noise_router"].update({"continents": i(w_+"/zone"), "depth": dep_, "initial_density_without_jaggedness": mul(8.0, dep_), "final_density": df("squeeze", argument=mul(.64, df("interpolated", argument=df("blend_density", argument=fin_))))})
    ns["default_block"] = {"Name": i(ROCK[w_])}; ns["surface_rule"] = SR[w_]
    if w_ == "io": ns["sea_level"] = 62; ns["default_fluid"] = {"Name": "minecraft:lava", "Properties": {"level": "0"}}
    if w_ == "europa": ns["sea_level"] = 62; ns["default_fluid"] = {"Name": "minecraft:water", "Properties": {"level": "0"}}
    dump(D+f"worldgen/noise_settings/{w_}.json", ns); ent = []
    for k, n in enumerate(zs):
        ft = [[] for _ in range(11)]; ft[6] = [i("ore_"+x) for x in ORES_[w_]]; ft[7] = [i("galilean_decor")]
        dump(BIO+n+".json", {"has_precipitation": False, "temperature": 0.8, "downfall": 0.0, "effects": {"fog_color": int(FGJ[w_], 16), "sky_color": 0, "water_color": int(WT[w_][0], 16), "water_fog_color": int(WT[w_][1], 16), **mus("music_belt" if w_ == "ceres" else "music_moons")}, "spawners": {}, "spawn_costs": {}, "carvers": {}, "features": ft})
        c0 = -.8+.4*k; ent.append({"biome": i(n), "parameters": {"temperature": 0.0, "humidity": 0.0, "continentalness": [round(c0-.2, 3), round(c0+.2, 3)], "erosion": 0.0, "weirdness": 0.0, "depth": 0.0, "offset": 0.0}})
    dump(D+f"dimension/{w_}.json", {"type": i(w_), "generator": {"type": "minecraft:noise", "settings": i(w_), "biome_source": {"type": "minecraft:multi_noise", "biomes": ent}}})
print("jovian ok")
