"""4.1.0: лавовые трубки, жар-кристаллы, давление, станки Венеры, метеостанция, скафандр третьего уровня и «Саламандра»."""
exec(open("tools/gen_venus.py").read())
fa = lambda t: {f: {"texture": t} for f in allf}
# ====================================================================== камень трубок
a = soft(["0e0b0c", "1a1416", "2a2024", "3e3034", "5c4a4c"], 1101, 0, .8); r = _r.Random(1102)
for _ in range(9):                                              # потёки: светлая кромка, тёмный след
    x, y, h = r.randrange(16), r.randrange(16), r.randrange(4, 9)
    for k in range(h): a[(y+k) % 16, x] = rgb("6c5658" if k < h-1 else "a08488"); a[(y+k) % 16, (x+1) % 16] = a[(y+k) % 16, (x+1) % 16]*.7
save("block", "glazed_basalt", grain(a, 1103, .05)); model("glazed_basalt", "cube_all", {"all": "glazed_basalt"}); item_block("glazed_basalt")
dump(A+"blockstates/glazed_basalt.json", {"variants": {"": [{"model": i("block/glazed_basalt"), "y": y} for y in (0, 90, 180, 270)]}})
for up in (0, 1):                                               # сосулька из базальта: толстая у камня, острая на конце
    a = np.zeros((16, 16, 3)); al = np.zeros((16, 16))
    for x0, w0, h in ((8, 3.2, 15), (4, 1.7, 9), (12, 2.0, 11)):
        for y in range(h):
            w = w0*(1-y/h)**.8+.35
            for x in range(16):
                d = x-x0+.0
                if abs(d) <= w: q = y if not up else 15-y; a[q, x] = c_(["1a1416", "2a2024", "4a3a3e", "7c6468"], 0 if d > w-1 else 3 if d < -w+1.3 else 2 if d < 0 and (y*7+x0) % 5 else 1); al[q, x] = 1
    save("block", "basalt_fang"+("_up" if up else ""), a, al)
for s_ in ("", "_up"): model("basalt_fang"+s_, "cross", {"cross": "basalt_fang"+s_}, "cutout")
state("basalt_fang", {"hanging=true": {"model": i("block/basalt_fang")}, "hanging=false": {"model": i("block/basalt_fang_up")}}); item_flat("basalt_fang", t="block/basalt_fang")
# --- жар-кристаллы: горячая и остывшая друза, остывшая руда
HOTP, COLP = ["6c1808", "b83814", "f07028", "ffb048", "fff0b0"], ["1c3450", "34648c", "5ca4cc", "a8e0f4", "f4ffff"]
for s_, P_c in (("", HOTP), ("_cold", COLP)):
    a = np.zeros((16, 16, 3)); al = np.zeros((16, 16))
    for x0, top_, w0, lean in ((8, 1, 2.3, 0), (4, 6, 1.7, -.35), (12, 5, 1.8, .3), (6, 9, 1.4, -.2), (14, 11, 1.2, .3), (2, 12, 1.1, -.2)):
        for y in range(top_, 16):
            w = min(w0, (y-top_+1)*.8); xc = x0-lean*(16-y)*-.5-(lean*(16-y)*.9)
            for x in range(16):
                d = x-xc
                if abs(d) <= w: a[y, x] = c_(P_c, 1 if d > w-1 else 4 if -w+.4 < d < -w+1.6 and (y+x0) % 5 else 3 if d < 0 else 2); al[y, x] = 1
    save("block", "ember_cluster"+s_, a, al); model("ember_cluster"+s_, "cross", {"cross": "ember_cluster"+s_}, "cutout")
cl = {"up": {}, "down": {"x": 180}, "north": {"x": 90}, "south": {"x": 90, "y": 180}, "east": {"x": 90, "y": 90}, "west": {"x": 90, "y": 270}}
state("ember_cluster", {f"cold={c},facing={f}": {"model": i("block/ember_cluster"+("_cold" if c == "true" else "")), **q} for f, q in cl.items() for c in ("false", "true")}); item_flat("ember_cluster", t="block/ember_cluster"); pulse("ember_cluster", .62, t=7)
save("block", "venus_crystal_ore_cold", ore3(["f4ffff", "7cc8e8", "2c5c84"], "gem", "venus_basalt")); model("venus_crystal_ore_cold", "cube_all", {"all": "venus_crystal_ore_cold"})
state("venus_crystal_ore", {f"cold={c}": {"model": i("block/venus_crystal_ore"+("_cold" if c == "true" else ""))} for c in ("false", "true")})
# ====================================================================== вольфрамовые стекло и свет
a = np.zeros((16, 16, 3)); al = np.full((16, 16), .16); a[:] = rgb("c8dce4")
for k in range(16):
    for q in ((0, k), (15, k), (k, 0), (k, 15)): a[q] = c_(WO, 4 if q[0] == 0 or q[1] == 0 else 2); al[q] = 1
for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)): a[y, x] = c_(WO, 5); al[y, x] = 1
for k in range(5): a[4+k, 7-k] = rgb("ffffff"); al[4+k, 7-k] = .5
for k in range(3): a[5+k, 9-k] = rgb("ffffff"); al[5+k, 9-k] = .36
save("block", "tungsten_glass", a, al); model("tungsten_glass", "cube_all", {"all": "tungsten_glass"}, "translucent"); both("tungsten_glass")
a = canvas(WO, 2); bevel(a, 0, 0, 15, 15, WO, 3); bevel(a, 3, 3, 12, 12, WO, 1); rect(a, 4, 4, 11, 11, rgb("ffcf8c")); rect(a, 5, 5, 10, 10, rgb("fff2d4")); rect(a, 7, 3, 8, 12, c_(WO, 2)); save("block", "tungsten_light", a); model("tungsten_light", "cube_all", {"all": "tungsten_light"}); both("tungsten_light")
# ====================================================================== станки Венеры
for lit in (0, 1):
    s_ = "_on" if lit else ""
    a = canvas(WO, 1); bevel(a, 0, 0, 15, 15, WO, 3)             # термоэлемент: радужные слои висмута между медными рёбрами
    for y in range(2, 14):
        for x in range(2, 14): a[y, x] = rgb(["8a4828", "c06c3c"][x % 2]) if y % 4 == 1 else rgb(BI_[(y//4*2+x//2+(x+y)//5) % 8])*(1.12 if lit else .62)
    if lit: a[3, 3] = a[6, 11] = a[11, 5] = rgb("ffffff")
    save("block", "thermo_plate"+s_, np.minimum(255, a)); model("thermo_plate"+s_, "cube_all", {"all": "thermo_plate"+s_})
    a = machine()                                               # охладитель: вентилятор в инее
    bevel(a, 2, 2, 13, 12, STEEL, 1)
    for y in range(3, 12):
        for x in range(3, 13):
            d = math.hypot(x-7.5, y-7); bl = (math.atan2(y-7, x-7.5)+d*.18) % (math.pi/3) < .55
            if d < 4.8: a[y, x] = rgb("f4ffff" if d < 1.1 else "9ce8ff" if bl else "1c4868") if lit else rgb("8b8994") if d < 1.1 else c_(STEEL, 4 if bl else 0)
    if lit:
        for x, y in ((2, 2), (3, 2), (2, 3), (13, 2), (13, 3), (2, 12), (12, 12), (13, 11)): a[y, x] = rgb("e4fbff")
    save("block", "cooler_front"+s_, a)
    a = machine(); rect(a, 4, 3, 11, 11, c_(STEEL, 0)); rect(a, 5, 4, 10, 10, rgb("28301c")); lv = 5 if lit else 8     # окно с кислотой
    rect(a, 5, lv, 10, 10, rgb("9cac20" if lit else "5c6418")); rect(a, 5, lv, 10, lv, rgb("ecf48c" if lit else "8c9830"))
    if lit: a[7, 6] = a[9, 9] = a[6, 8] = rgb("f8ffb0")
    a[4, 13] = rgb("58ff8c" if lit else "7c1030"); save("block", "acid_collector_front"+s_, a)
a = machine(False); rect(a, 2, 4, 13, 5, rgb("7cd8f8")); [rect(a, 4, y, 11, y, c_(STEEL, 0)) for y in (8, 10)]; rect(a, 2, 12, 13, 12, rgb("7cd8f8")); save("block", "cooler_side", a)
a = frame(); rect(a, 2, 2, 13, 13, c_(STEEL, 1)); 
for k in range(5): bevel(a, 2+k, 2+k, 13-k, 13-k, WO, 4-k)
rect(a, 7, 7, 8, 8, rgb("c8d83c")); [rect(a, x, 3, x, 12, c_(WO, 2)) for x in (5, 10)]; save("block", "acid_collector_top", a)
for n, side_, top_ in (("cooler", "cooler_side", "machine_top"), ("acid_collector", "machine_side", "acid_collector_top")):
    for s_ in ("", "_on"): dump(A+f"models/block/{n}{s_}.json", {"parent": "minecraft:block/orientable_with_bottom", "textures": {"front": i(f"block/{n}_front{s_}"), "side": i("block/"+side_), "top": i("block/"+top_), "bottom": i("block/machine_bottom")}})
    state(n, rot4(n, "_on")); item_block(n); pulse(n+"_front_on", .76, t=6)
state("thermo_plate", {f"facing={f},lit={l}": {"model": i("block/thermo_plate"+("_on" if l == "true" else ""))} for f, _ in rots for l in ("false", "true")}); item_block("thermo_plate"); pulse("thermo_plate_on", .8, t=5)
# --- ветряк: неподвижная мачта в блоке, ротор рисуется отдельно
bl = canvas(["8b8994", "aeadb5", "cfd0d8", "e8e8ee", "ffffff"], 3)
for y in range(16): bl[y, 0] = rgb("ffffff"); bl[y, 15] = rgb("aeadb5")
rect(bl, 0, 0, 15, 2, rgb("e8853a")); rect(bl, 0, 13, 15, 15, rgb("e8853a")); save("block", "wind_blade", bl)
boxmodel("wind_turbine", [el([2, 0, 2], [14, 4, 14], {**{f: {"texture": "#side", "uv": [2, 10, 14, 14]} for f in S4}, "up": {"texture": "#top"}, "down": {"texture": "#leg", "cullface": "down"}}), el([6, 4, 6], [10, 14, 10], fa("#leg")), el([5, 13, 5], [11, 15, 11], fa("#side"))], {"side": "machine_side", "top": "machine_top", "leg": "machine_bottom", "particle": "machine_side"})
rt = [el([7, 14, 7], [9, 31, 9], fa("#leg"))]
for y in (17, 28): rt += [el([1, y, 7.4], [15, y+1, 8.6], fa("#leg")), el([7.4, y, 1], [8.6, y+1, 15], fa("#leg"))]
rt += [el([.4, 15.5, 5], [1.5, 31.5, 10.4], fa("#b")), el([14.5, 15.5, 5.6], [15.6, 31.5, 11], fa("#b")), el([5.6, 15.5, .4], [11, 31.5, 1.5], fa("#b")), el([5, 15.5, 14.5], [10.4, 31.5, 15.6], fa("#b"))]
boxmodel("wind_rotor", rt, {"b": "wind_blade", "leg": "machine_bottom", "particle": "wind_blade"})
state("wind_turbine", {f"facing={f},lit={l}": {"model": i("block/wind_turbine")} for f, _ in rots for l in ("false", "true")})
j_ = json.load(open(A+"models/block/wind_turbine.json")); it = json.loads(json.dumps(j_)); it["textures"]["b"] = i("block/wind_blade"); it["elements"] += json.loads(json.dumps(rt)); it["display"] = {"gui": {"rotation": [30, 225, 0], "translation": [0, -3.2, 0], "scale": [.40, .40, .40]}, "fixed": {"scale": [.4, .4, .4], "translation": [0, -3, 0]}, "ground": {"scale": [.25, .25, .25], "translation": [0, 2, 0]}}; dump(A+"models/item/wind_turbine.json", it)
# --- метеостанция: ящик с экраном, мачта; чашки и флюгер вращаются отдельно
a = machine(False); rect(a, 2, 2, 13, 11, c_(STEEL, 0)); rect(a, 3, 3, 12, 10, rgb("0c2430"))
for x, y in ((4, 8), (5, 7), (6, 7), (7, 5), (8, 6), (9, 4), (10, 5), (11, 3)): a[y, x] = rgb("7cecff")
a[9, 4:12] = rgb("2a5c70"); a[13, 4] = rgb("58ff8c"); a[13, 7] = rgb("f0a830"); a[13, 10] = rgb("ea3a40"); save("block", "weather_station_front", a)
boxmodel("weather_station", [el([1, 0, 1], [15, 6, 15], {"north": {"texture": "#front", "uv": [1, 1, 15, 13]}, **{f: {"texture": "#side", "uv": [1, 4, 15, 12]} for f in ("south", "east", "west")}, "up": {"texture": "#top"}, "down": {"texture": "#leg", "cullface": "down"}}), el([7, 6, 7], [9, 16, 9], fa("#leg")), el([5, 6, 5], [11, 7.5, 11], fa("#side"))], {"front": "weather_station_front", "side": "machine_side", "top": "machine_top", "leg": "machine_bottom", "particle": "machine_side"})
cup = [el([7.3, 15, 7.3], [8.7, 18.4, 8.7], fa("#leg")), el([2.4, 16.6, 7.6], [13.6, 17.4, 8.4], fa("#leg")), el([7.6, 16.6, 2.4], [8.4, 17.4, 13.6], fa("#leg"))]+[el(p, [p[0]+2.6, 18.4, p[2]+2.6], fa("#b")) for p in ([.4, 15.8, 6.7], [13, 15.8, 6.7], [6.7, 15.8, .4], [6.7, 15.8, 13])]
van = [el([7.6, 18.4, 7.6], [8.4, 22, 8.4], fa("#leg")), el([7.6, 20.4, 2.4], [8.4, 21.2, 13], fa("#leg")), el([7, 19.8, .6], [9, 21.8, 2.6], fa("#b")), el([7.7, 19.2, 11.6], [8.3, 22.6, 15.4], fa("#b"))]
for n, e_ in (("station_cups", cup), ("station_vane", van)): boxmodel(n, e_, {"b": "wind_blade", "leg": "machine_bottom", "particle": "wind_blade"})
state("weather_station", {f"facing={f},powered={p}": {"model": i("block/weather_station"), "y": y} for f, y in rots for p in ("false", "true")})
it = json.load(open(A+"models/block/weather_station.json")); it["textures"]["b"] = i("block/wind_blade"); it["elements"] += json.loads(json.dumps(cup+van)); it["display"] = {"gui": {"rotation": [30, 225, 0], "translation": [0, -1.6, 0], "scale": [.52, .52, .52]}, "fixed": {"scale": [.5, .5, .5]}, "ground": {"scale": [.25, .25, .25], "translation": [0, 3, 0]}}; dump(A+"models/item/weather_station.json", it)
# ====================================================================== предметы
art("acid_flask", ["......kkkk......", "......kooK......", "......kkkk......", ".......ww.......", "......wggw......", ".....wggggw.....", "....wggGgggw....", "...waaaaaaaaw...", "...wAaaaaaBaw...", "...waaBaaaaaw...", "...waaaaaAaaw...", "....waaaaaaw....", ".....wwwwww....."], {"k": "4a3020", "o": "b8783c", "K": "8a5428", "w": "d0e4ec", "g": "8cacbc", "G": "ffffff", "a": "a8b828", "A": "dcec5c", "B": "fbffc0"})
STEEL_ = STEEL; STEEL = WO+["f0f6fa"]; kit("vault_kit", ("ffe0b0", "c0905c"), [(7, 11, "ff9a48"), (8, 11, "ff9a48"), (7, 9, "2c3038"), (8, 9, "2c3038"), (7, 8, "2c3038"), (8, 8, "2c3038")]); STEEL = STEEL_
AMB = ["5c2408", "a04810", "e07c1c", "ffb040", "ffdc84", "fff8d8"]
def recolor3(im, dim=1.):                                              # та же выкройка: тёмный сплав, раскалённые швы, золотое стекло
    a = np.array(im.convert("RGBA")).astype(float); out = a.copy()
    for y, x in zip(*np.where(a[..., 3] > 0)):
        r_, g_, b_ = a[y, x, :3]; hi, lo_ = max(r_, g_, b_), min(r_, g_, b_); l_ = (r_+g_+b_)/765*dim
        if r_ > b_+38: out[y, x, :3] = rgb(AMB[min(5, 1+int(l_*5.6))])
        elif hi-lo_ > 60: out[y, x, :3] = rgb(AMB[min(5, 2+int(l_*4))])
        else: out[y, x, :3] = rgb(["15181e", "232830", "363e4a", "4c5866", "6a7886", "96a4b0", "d4dee6"][min(6, int(l_**1.15*7))])
    return Image.fromarray(out.astype("uint8"), "RGBA")
PARTS_ = ("helmet", "chestplate", "leggings", "boots")
for l_ in (1, 2): recolor3(Image.open(A+f"textures/models/armor/spacesuit_layer_{l_}.png"), .66).save(A+f"textures/models/armor/refractory_suit_layer_{l_}.png")
for p_ in PARTS_: recolor3(Image.open(A+f"textures/item/spacesuit_{p_}.png")).save(A+f"textures/item/refractory_suit_{p_}.png"); item_flat("refractory_suit_"+p_)
for t_, p_ in (("head_armor", "helmet"), ("chest_armor", "chestplate"), ("leg_armor", "leggings"), ("foot_armor", "boots")): more(R+f"data/minecraft/tags/item/{t_}.json", ["refractory_suit_"+p_])
tag("item", "tier_3", ["refractory_suit_"+p_ for p_ in PARTS_])
# ====================================================================== добыча, теги, рецепты
VM = ["wind_turbine", "thermo_plate", "cooler", "acid_collector", "weather_station"]; VB_ = ["glazed_basalt", "basalt_fang", "tungsten_glass", "tungsten_light"]
for n in VM+VB_: lt(n, {"type": "minecraft:item", "name": i(n)})
drop("ember_cluster", "venus_crystal", 1, 3)
more(TG+"mineable/pickaxe.json", VM+VB_+["ember_cluster"]); more(TG+"needs_diamond_tool.json", ["tungsten_glass", "tungsten_light", "ember_cluster"]); more(D+"tags/block/mars_ground.json", ["glazed_basalt"])
TF = [f"tungsten_plating{s_}" for s_ in ("", "_stairs", "_slab", "_wall")]
tag("block", "pressure_proof", TF+["tungsten_block", "tungsten_glass", "tungsten_light", "heat_tiles", "pressure_door", "airlock_door", "refractory_block" if False else "bismuth_block", "venus_bricks", "tessera_bricks", "polished_venus_basalt", "minecraft:obsidian", "minecraft:crying_obsidian", "minecraft:netherite_block", "minecraft:reinforced_deepslate", "minecraft:bedrock"])
tag("block", "pressure_tough", ["titanium_block", "phobosite_block", "phobosite_plating", "rocket_plating", "titanium_panel", "titanium_factory_block", "ancient_metal", "minecraft:iron_block"])
TP, MF_ = "tungsten_plate", "machine_frame"
shaped("tungsten_glass", ["GPG", "PGP", "GPG"], {"G": "hull_glass", "P": TP}, 8); shaped("tungsten_light", [" P ", "PLP", " P "], {"P": TP, "L": "hull_light"}, 4)
shaped("wind_turbine", ["PRP", "PRP", "CFC"], {"P": "titanium_plate", "R": "titanium_rod", "C": "copper_plate", "F": MF_}); shaped("thermo_plate", ["CBC", "BSB", "CBC"], {"C": "copper_plate", "B": "bismuth_ingot", "S": "superconductor"}, 2)
shaped("cooler", ["PGP", "CFC", "PTP"], {"P": TP, "G": "cryo_gel", "C": "coolant_cell", "F": MF_, "T": "thermo_plate"}); shaped("acid_collector", ["G G", "PFP", "PBP"], {"G": "tungsten_glass", "P": TP, "F": MF_, "B": "minecraft:bucket"})
shaped("weather_station", [" R ", "CKC", "PFP"], {"R": "titanium_rod", "C": "copper_plate", "K": "minecraft:clock", "P": "iron_plate", "F": MF_}); shaped("vault_kit", ["GGG", "PKP", "PCP"], {"G": "tungsten_glass", "P": "tungsten_plating", "K": "dome_kit", "C": "cooler"})
for m_ in ("tungsten", "rhenium", "bismuth", "titanium"): shapeless(f"{m_}_leaching", [f"raw_{m_}", f"raw_{m_}", "acid_flask"], f"{m_}_ingot", 3)
smelt("glazed_basalt", "venus_basalt", "glazed_basalt", .1, False); shaped("basalt_fang", ["#", "#"], {"#": "glazed_basalt"}, 4)
RI = "refractory_ingot"
shaped("refractory_suit_helmet", ["RGR", "RHR", " C "], {"R": RI, "G": "tungsten_glass", "H": "phobosite_suit_helmet", "C": "coolant_cell"}); shaped("refractory_suit_chestplate", ["RAR", "BKB", "RCR"], {"R": RI, "A": "acid_flask", "B": "thermo_plate", "K": "phobosite_suit_chestplate", "C": "coolant_cell"})
shaped("refractory_suit_leggings", ["RCR", "BLB", "R R"], {"R": RI, "B": "bismuth_ingot", "L": "phobosite_suit_leggings", "C": "coolant_cell"}); shaped("refractory_suit_boots", ["R R", "BOB"], {"R": RI, "B": "bismuth_ingot", "O": "phobosite_suit_boots"})
o = json.load(open(D+"damage_type/radiation.json")); o["message_id"] = "pocketsun.crush"; dump(D+"damage_type/crush.json", o); more(R+"data/minecraft/tags/damage_type/bypasses_armor.json", ["crush"]); more(R+"data/minecraft/tags/damage_type/no_knockback.json", ["crush"])
# --- достижения
adv("tube", "venus", "basalt_fang", code); adv("ember", "tube", "venus_crystal", code, "goal"); adv("thermo", "bismuth", "thermo_plate", has("thermo_plate")); adv("acid", "venus", "acid_flask", has("acid_flask")); adv("station", "venus", "weather_station", has("weather_station"))
adv("crushed", "venus", "hull_glass", code); adv("reinforce", "tungsten", "tungsten_plating", code); adv("vault", "reinforce", "vault_kit", code, "goal"); adv("salamander", "refractory", "rover_salamander", code, "goal")
adv("suit3", "refractory", "refractory_suit_helmet", {"done": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": i("refractory_suit_"+p_)} for p_ in PARTS_]}}}, "challenge")
# ====================================================================== мир: трубки режут камень поверх обычного рельефа
def tubef(part): return df("interpolated", argument=flat2(vfn(part)))
ns_ = json.load(open(D+"worldgen/noise_settings/venus.json")); ns_["noise_router"]["final_density"] = mn(ns_["noise_router"]["final_density"], {"type": i("venus_tube"), "side": tubef("tube_side"), "wide": tubef("tube_wide"), "open": tubef("tube_open")}); dump(D+"worldgen/noise_settings/venus.json", ns_)
dump(D+"worldgen/configured_feature/venus_tube.json", {"type": i("venus_tube"), "config": {}}); pf("venus_tube", "venus_tube", [])
for n in V_ZONES: b_ = json.load(open(BIO+n+".json")); b_["features"][7] = [i("venus_tube")]; dump(BIO+n+".json", b_)
print("tubes ok")
