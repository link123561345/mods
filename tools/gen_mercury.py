"""5.0.0: Меркурий, солнечная кузница, ракета четвёртого уровня, ступени инструментов."""
import os
M_ZONES = ("crater_plains", "caloris_basin", "fault_scarps", "eternal_shadow", "bright_hollows")
for n in M_ZONES:
    if os.path.exists(f"src/main/resources/data/pocketsun/worldgen/biome/{n}.json"): os.remove(f"src/main/resources/data/pocketsun/worldgen/biome/{n}.json")
exec(open("tools/gen_third.py").read())
MR = ["3a3632", "524c46", "6b645c", "857d73", "a0978b", "bab1a4"]; MG = ["2c2a29", "3f3c3a", "524e4a", "67625c", "7c766f"]; MB = ["16171c", "22242b", "30333c", "40444f", "525764"]; HS = ["68727a", "7c878e", "919ca2", "a6b0b4", "bcc4c6"]
IC = ["5c98b8", "84bcd4", "acd8e8", "d0eef6", "f4fdff"]; CI = ["2e2a2c", "4a4446", "686062", "8a8082", "aca2a2", "d0c8c6"]; SS = ["a08860", "c8b48c", "e6d8b8", "f6eeda", "ffffff", "ffffff"]; GO = ["8c5a14", "c08824", "f0b83c", "ffdc78", "fff6cc"]
mb = {"mercury_rock": pits(soft(MR[:5], 5001, .15, .8), 5002, 9, .70, 1.10), "mercury_regolith": pits(soft(MG, 5005, 0, .7), 5006, 5, .80, 1.12), "mercury_basalt": crack(soft(MB, 5009, .1, .8), 5010, "0e0f13", "646a78", 6), "hollow_stone": pits(soft(HS, 5013, 0, .75), 5014, 8, .74, 1.05), "ancient_ice": crack(soft(IC, 5017, .3, .7), 5018, "4c88a8", "ffffff", 5)}
# железо ядра: видманштеттеновы фигуры - пластины в трёх направлениях
a = np.zeros((16, 16, 3)); r_ = np.random.default_rng(5021).random((16, 16))
for y in range(16):
    for x in range(16): k = 2+(1 if (x+y) % 8 < 2 else 0)+(1 if (x-y) % 8 < 2 else 0)-(1 if y % 8 == 3 else 0)+(r_[y, x]-.5)*1.1; a[y, x] = rgb(CI[int(np.clip(k, 0, 5))])
mb["core_iron"] = a; h_ = a.copy()*.8; r = _r.Random(5023)
for x0, y0, dx, dy in ((0, 3, 1, 0), (4, 0, 0, 1), (0, 10, 1, 0), (12, 0, 0, 1)):
    x, y = x0, y0
    for _ in range(16):
        h_[y % 16, x % 16] = rgb(r.choice(("ffd070", "ff9c30", "fff0c0")))
        for ax, ay in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            if h_[(y+ay) % 16, (x+ax) % 16].max() < 170: h_[(y+ay) % 16, (x+ax) % 16] = rgb("a83410")
        x += dx or r.choice((-1, 0, 0, 1)); y += dy or r.choice((-1, 0, 0, 1))
mb["hot_core"] = h_
for n, a in mb.items(): new[n] = grain(a, 5031, .03); save("block", n, new[n])
OM = {"magnesium_ore": (["ffffff", "d8dce0", "8c949c"], "lump", "mercury_rock"), "chromium_ore": (["d8fff0", "70c8b0", "2c7868"], "gem", "mercury_rock"), "graphite_ore": (["9298a4", "4c505a", "101216"], "lump", "mercury_basalt"), "mercury_diamond_ore": (["ffffff", "8cf0f0", "2ca8b8"], "gem", "mercury_basalt"), "core_ore": (["fff4c4", "f0b83c", "a85c14"], "gem", "core_iron")}
for n, (p, s_, b_) in OM.items(): save("block", n, ore3(p, s_, b_))
save("block", "mercury_bricks", bricks_(MR, "2a2622", 5041)); save("block", "polished_mercury_basalt", grain((lambda a: (bevel(a, 0, 0, 15, 15, MB, 3), bevel(a, 4, 4, 11, 11, MB, 2), a)[2])(canvas(MB, 2)), 5042, .04))
gold = lambda a, *ps: [a.__setitem__((y, x), rgb("ffcc48")) for x, y in ps]
a = canvas(SS, 2); bevel(a, 0, 0, 15, 15, SS, 3); bevel(a, 3, 3, 12, 12, SS, 1); rect(a, 6, 6, 9, 9, rgb("ffcc48")); rect(a, 7, 7, 8, 8, rgb("fff6cc")); gold(a, (2, 2), (13, 2), (2, 13), (13, 13)); save("block", "solar_steel_block", grain(a, 5051, .03))
a = canvas(SS, 2); bevel(a, 0, 0, 15, 7, SS, 3); bevel(a, 0, 8, 7, 15, SS, 2); bevel(a, 8, 8, 15, 15, SS, 2); rect(a, 0, 7, 15, 7, rgb("e0a028")); gold(a, (1, 1), (14, 1)); [a.__setitem__((y, x), c_(SS, 0)) for x, y in ((1, 14), (6, 14), (9, 14), (14, 14))]; save("block", "solar_steel_plating", grain(a, 5052, .03))
def in_s(a): rect(a, 3, 3, 12, 12, c_(SS, 2)); [rect(a, 3, y, 12, y, rgb("e0a028")) for y in (4, 11)]; bevel(a, 5, 6, 10, 9, SS, 1)
save("block", "solar_steel_panel", grain(panel_(SS, in_s), 5053, .03))
yy_, xx_ = np.mgrid[0:16, 0:16]; q = np.hypot(xx_-7.5, yy_-7.5); a = np.zeros((16, 16, 3))
for y in range(16):
    for x in range(16): k = 3.8-q[y, x]*.42+.9*np.cos(np.arctan2(y-7.5, x-7.5)*4)*(q[y, x] < 7)+(r_[y, x]-.5)*.6; a[y, x] = rgb(GO[int(np.clip(k, 0, 4))])
save("block", "stellar_block", a); pulse("stellar_block", .82, t=8)
g_ = np.zeros((16, 16, 3)); al = np.zeros((16, 16)); rect(g_, 0, 0, 15, 15, rgb("c8f4ff")); al[:] = .10; ed_ = [(y, x) for y in range(16) for x in range(16) if x in (0, 15) or y in (0, 15)]
for y, x in ed_: g_[y, x] = rgb("e0a028" if (x+y) % 7 == 0 else "f0e4c4"); al[y, x] = 1
for x, y in ((3, 5), (4, 4), (5, 3), (4, 8), (5, 7), (6, 6), (7, 5), (8, 4), (10, 12), (11, 11), (12, 10)): g_[y, x] = rgb("ffffff"); al[y, x] = .55
save("block", "diamond_glass", g_, al)
# гелиостат: зеркало на стойке, наклонённое к небу; кузница: чаша тигля в кольце
a = canvas(["9cb8d0", "bcd4e6", "d8eaf6", "f0f9ff", "ffffff"], 2)
for y in range(16):
    for x in range(16): a[y, x] = rgb(["8cb0cc", "acccdf", "ccE4f2".lower(), "ecf8ff"][int(np.clip((x+y)/9+((x-y) % 9 < 2), 0, 3))])
[rect(a, 0, y, 15, y, rgb("5c7488")) for y in (0, 5, 10, 15)]; [rect(a, x, 0, x, 15, rgb("5c7488")) for x in (0, 5, 10, 15)]; save("block", "heliostat_mirror", a)
P_, Q_ = fa("#metal"), fa("#dark"); tilt = {"origin": [8, 9, 8], "axis": "x", "angle": 22.5}
els = [el([4, 0, 4], [12, 2, 12], Q_), el([7, 2, 7], [9, 9, 9], P_), {**el([0, 9, 1], [16, 10, 15], {f: {"texture": "#dark", "uv": [0, 0, 16, 1]} for f in allf}), "rotation": tilt}, {**el([.6, 10, 1.6], [15.4, 10.4, 14.4], {"up": {"texture": "#mirror", "uv": [0, 0, 16, 16]}, **{f: {"texture": "#metal", "uv": [0, 0, 16, 1]} for f in S4}}), "rotation": tilt}]
boxmodel("heliostat", els, {"metal": "solar_steel_plating", "dark": "machine_bottom", "mirror": "heliostat_mirror", "particle": "heliostat_mirror"}); state("heliostat", {"": {"model": i("block/heliostat")}}); item_block("heliostat")
a = canvas(["2a1408", "6c2c0c", "c85c14", "ffa838", "fff0b0"], 0)
for y in range(16):
    for x in range(16): a[y, x] = rgb(["c85c14", "ff8c28", "ffb84c", "ffe08c", "fff8d8"][int(np.clip(4.6-q[y, x]*.62+(r_[y, x]-.5)*1.4, 0, 4))])
save("block", "forge_melt", a); pulse("forge_melt", .7, t=6); save("block", "forge_cold", grain(canvas(MB, 1), 5061, .1))
a = machine(False); rect(a, 3, 4, 12, 11, rgb("22242b")); rect(a, 4, 5, 11, 10, rgb("16171c")); rect(a, 0, 1, 15, 1, rgb("e0a028")); rect(a, 0, 13, 15, 13, rgb("e0a028")); save("block", "forge_side", a); b = a.copy(); rect(b, 4, 5, 11, 10, rgb("c85c14")); rect(b, 5, 6, 10, 9, rgb("ffb84c")); rect(b, 6, 7, 9, 8, rgb("fff0b0")); save("block", "forge_side_on", b)
def forge(on): return [el([0, 0, 0], [16, 11, 16], {**{f: {"texture": "#side", "uv": [0, 5, 16, 16] if False else [0, 0, 16, 16]} for f in S4}, "up": {"texture": "#dark"}, "down": {"texture": "#dark", "cullface": "down"}}), el([2, 11, 2], [14, 12, 14], {f: {"texture": "#melt", "uv": [2, 2, 14, 14] if f == "up" else [0, 0, 12, 1]} for f in allf})]+[el(f_, t_, {f: {"texture": "#metal"} for f in allf}) for f_, t_ in (([0, 11, 0], [16, 14, 2]), ([0, 11, 14], [16, 14, 16]), ([0, 11, 2], [2, 14, 14]), ([14, 11, 2], [16, 14, 14]))]+[el([x, 14, z], [x+2, 16, z+2], {f: {"texture": "#gold", "uv": [6, 6, 10, 10]} for f in allf}) for x, z in ((0, 0), (14, 0), (0, 14), (14, 14))]
for on, nm in ((False, "solar_forge"), (True, "solar_forge_on")): boxmodel(nm, forge(on), {"side": "forge_side_on" if on else "forge_side", "melt": "forge_melt" if on else "forge_cold", "metal": "solar_steel_plating", "gold": "stellar_block", "dark": "machine_bottom", "particle": "forge_side"})
state("solar_forge", {f"facing={f},lit={l}": {"model": i("block/solar_forge"+("_on" if l == "true" else "")), "y": y} for f, y in rots for l in ("false", "true")}); item_block("solar_forge")
a = machine(False); rect(a, 2, 3, 13, 12, rgb("1c2430")); [rect(a, 3, y, 12, y, rgb("3a4c60")) for y in (4, 6, 8, 10)]; rect(a, 6, 5, 9, 10, rgb("26323f")); save("block", "climate_front", a); b = a.copy()
for x_, y_ in ((7, 4), (8, 4), (6, 6), (9, 6), (5, 8), (10, 8), (6, 9), (9, 9), (7, 10), (8, 10)): b[y_, x_] = rgb("70f0b8")
rect(b, 7, 6, 8, 8, rgb("d8ffe8")); rect(b, 0, 13, 15, 13, rgb("70f0b8")); save("block", "climate_front_on", b)
for on, nm in ((False, "climate_module"), (True, "climate_module_on")): dump(A+f"models/block/{nm}.json", {"parent": "minecraft:block/orientable", "textures": {"front": i("block/climate_front"+("_on" if on else "")), "side": i("block/machine_side"), "top": i("block/machine_top")}})
state("climate_module", {f"facing={f},lit={l}": {"model": i("block/climate_module"+("_on" if l == "true" else "")), "y": y} for f, y in rots for l in ("false", "true")}); item_block("climate_module")
CU = [*mb, *OM, "mercury_bricks", "polished_mercury_basalt", "solar_steel_block", "solar_steel_plating", "solar_steel_panel", "stellar_block"]
for n in CU: model(n, "cube_all", {"all": n}); state(n, {"": {"model": i("block/"+n)}}); item_block(n)
dump(A+"models/block/diamond_glass.json", {"parent": "minecraft:block/cube_all", "render_type": "minecraft:translucent", "textures": {"all": i("block/diamond_glass")}}); state("diamond_glass", {"": {"model": i("block/diamond_glass")}}); item_block("diamond_glass")
for n in ("mercury_rock", "mercury_regolith", "hollow_stone", "ancient_ice", "core_iron", "hot_core"): dump(A+f"blockstates/{n}.json", {"variants": {"": [{"model": i("block/"+n), "y": y} for y in (0, 90, 180, 270)]}})
pulse("hot_core", .65, t=8)
families(("mercury_bricks", "polished_mercury_basalt", "solar_steel_plating"))
for n, s_ in (("mercury_bricks", "mercury_rock"), ("polished_mercury_basalt", "mercury_basalt")): shaped(n, ["##", "##"], {"#": s_}, 4)
# --- предметы
MGP = ["5c646c", "848e98", "b0bac4", "d8e0e6", "ffffff"]; CRP = ["1c4a44", "2c7868", "58b09c", "9ce4d0", "ecfff8"]; SSP = ["8c7038", "c0a060", "e6d4a4", "fbf2d8", "ffffff"]; STP = ["a0600c", "e09820", "ffcc48", "ffeca0", "ffffff"]
for r__, g__, p_ in (("raw_magnesium", "magnesium_ingot", MGP), ("raw_chromium", "chromium_ingot", CRP)): tint("raw_titanium", r__, p_); tint("titanium_ingot", g__, p_); smelt(g__, r__, g__, 2)
tint("silicon", "graphite", ["0c0d10", "1c1e24", "30343c", "4a505c", "707888"]); tint("raw_titanium", "raw_core", ["3a3234", "685c5e", "a06c30", "f0b83c", "fff4c4"]); tint("titanium_ingot", "solar_steel_ingot", SSP); tint("titanium_ingot", "stellar_alloy", STP); tint("titanium_plate", "solar_steel_plate", SSP)
def bright(src, name):                                           # тёмный сплав прошлого уровня становится светлой сталью, раскалённое - золотом
    a = np.array(Image.open(A+f"textures/item/{src}.png").convert("RGBA")).astype(float)[:16]; al = a[..., 3] > 0; out = np.zeros((16, 16, 3))
    for y, x in zip(*np.where(al)):
        c = a[y, x, :3]; l_ = c.sum()/765; hot_ = c[0]-c[2] > 60; edge = l_ < .12; out[y, x] = rgb("3a2c14") if edge else rgb(STP[min(4, int(l_*5.2))]) if hot_ else rgb(["8c7038", "c0a060", "e6d4a4", "fbf2d8", "ffffff"][min(4, int(l_*9))])
    save("item", name, out, al.astype(float)); item_flat(name)
for s_, n in (("refractory_fin", "stellar_fin"), ("refractory_nose_cone", "stellar_nose_cone"), ("rhenium_engine", "stellar_engine"), ("refractory_tank", "stellar_tank"), ("stellar_navigation_core", "giant_navigation_core"), ("ember_fuel_rod", "magnesium_fuel_rod")): bright(s_, n)
art("vacuum_filter", ["................", "...kkkkkkkkkk...", "..kWwwwwwwwwwk..", "..kwkkkkkkkkwk..", "..kwkgcgcgckwk..", "..kwkcCcCcgkwk..", "..kwkgcWcgckwk..", "..kwkcgcCcgkwk..", "..kwkgcgcgckwk..", "..kwkcCcgcgkwk..", "..kwkkkkkkkkwk..", "..kwwwwwwwwwwk..", "...kkkkkkkkkk..."], {"k": "3a2c14", "w": "e6d4a4", "W": "ffffff", "g": "e0a028", "c": "8cd8f0", "C": "d8f8ff"})
for n, (m1, m2, m3) in {"phobosite": ("4e4d58", "888794", "f078d8"), "tungsten": ("343c46", "8494a2", "48b8d8"), "refractory": ("44322b", "7c6052", "ff9430"), "solar": ("c0a060", "fbf2d8", "ffcc48")}.items():
    art(n+"_upgrade", ["................", "..kkkkkkkkkkkk..", ".kbbbbbbbbbbbbk.", ".kbwbwbwbwbwbbk.", ".kbbbbbbbbbbbbk.", ".kbbmmMMMMmmbbk.", ".kbmMkbbbbkMmbk.", ".kbMkbbGGbbkMbk.", ".kbbbbbGGbbbbbk.", ".kbbbbbMMbbbbbk.", ".kbbbbbmmbbbbbk.", ".kbbbbbmmbbbbbk.", ".kbwbbbmmbbbwbk.", ".kbbbbbbbbbbbbk.", "..kkkkkkkkkkkk..", "................"], {"k": "101c30", "b": "1c4468", "w": "4c90c0", "m": m1, "M": m2, "G": m3})
# --- добыча, теги, ступени инструментов
for n in CU+["heliostat", "solar_forge", "diamond_glass", "climate_module"]:
    if n not in OM: lt(n, {"type": "minecraft:item", "name": i(n)})
for n, w, lo, hi in (("magnesium_ore", "raw_magnesium", 1, 2), ("chromium_ore", "raw_chromium", 1, 1), ("graphite_ore", "graphite", 1, 3), ("mercury_diamond_ore", "minecraft:diamond", 1, 1), ("core_ore", "raw_core", 1, 1)): drop(n, w, lo, hi)
more(TG+"mineable/pickaxe.json", [n for n in CU if n != "mercury_regolith"]+["heliostat", "solar_forge", "diamond_glass", "climate_module"]); more(TG+"mineable/shovel.json", ["mercury_regolith"])
for k in ("block", "item"): more(R+f"data/c/tags/{k}/ores.json", list(OM))
more(D+"tags/block/mars_ground.json", [*mb, *OM]); tag("block", "mercury_ore_replaceables", ["mercury_rock", "mercury_basalt", "hollow_stone"]); tag("block", "core_ore_replaceables", ["core_iron"])
STEP = {2: ["tungsten_ore", "bismuth_ore"], 3: ["rhenium_ore", "venus_crystal_ore", "ember_cluster", "tungsten_block"], 4: ["magnesium_ore", "chromium_ore", "graphite_ore", "mercury_diamond_ore", "refractory_block", "refractory_plating"], 5: ["core_iron", "hot_core", "core_ore", "stellar_block"]}
more(TG+"needs_diamond_tool.json", [b_ for l_ in STEP.values() for b_ in l_]+["diamond_glass", "solar_steel_block", "solar_steel_plating"])
for k, l_ in STEP.items(): tag("block", f"needs_tier_{k}", l_)
def tagraw(path, vals): dump(path, {"values": vals})
for k in range(1, 6): tagraw(D+f"tags/block/incorrect_for_tier_{k}.json", ["#"+i(f"needs_tier_{j}") for j in range(2, 6) if j > k]+(["#minecraft:needs_netherite_tool"] if False else []))
# ванильный алмаз равен титану, незерит - фобоситу
tagraw(R+"data/minecraft/tags/block/incorrect_for_diamond_tool.json", ["#pocketsun:needs_tier_"+str(j) for j in (2, 3, 4, 5)]); tagraw(R+"data/minecraft/tags/block/incorrect_for_netherite_tool.json", ["#pocketsun:needs_tier_"+str(j) for j in (3, 4, 5)])
# --- рецепты
SOL, STE, SPL, CHR, MAG, TRD = "solar_steel_ingot", "stellar_alloy", "solar_steel_plate", "chromium_ingot", "magnesium_ingot", "titanium_rod"
PREV = {"phobosite": ("titanium", "phobosite_ingot"), "tungsten": ("phobosite", "tungsten_ingot"), "refractory": ("tungsten", "refractory_ingot"), "solar": ("refractory", SOL)}
for t_, (was, ing_) in PREV.items():
    shaped(t_+"_upgrade", ["I I", " R ", "I I"], {"I": ing_, "R": TRD})
    for k in ("pickaxe", "axe", "shovel", "sword"): rec(f"{t_}_{k}", {"type": "minecraft:smithing_transform", "template": {"item": i(t_+"_upgrade")}, "base": {"item": i(f"{was}_{k}")}, "addition": {"item": i(ing_)}, "result": {"id": i(f"{t_}_{k}"), "count": 1}})
for t_ in ("pickaxes", "axes", "shovels", "swords"): more(R+f"data/minecraft/tags/item/{t_}.json", ["solar_"+t_[:-1]])
shaped("solar_steel_block", ["PPP", "PPP", "PPP"], {"P": SOL}); shapeless("solar_steel_from_block", ["solar_steel_block"], SOL, 9); shaped("stellar_block", ["PPP", "PPP", "PPP"], {"P": STE}); shapeless("stellar_from_block", ["stellar_block"], STE, 9)
shaped("solar_steel_plating", ["PP", "PP"], {"P": SPL}, 16); shaped("solar_steel_panel", ["P", "P"], {"P": SPL}, 8)
shaped("bunker_kit", ["PLP", "CKB", "PSP"], {"P": "refractory_plate", "L": "minecraft:ladder", "C": "climate_module", "K": "dome_kit", "B": "battery_bank", "S": "solar_panel"}); shaped("climate_module", ["PTP", "CFC", "PRP"], {"P": "refractory_plate", "T": "thermo_plate", "C": "coolant_cell", "F": "machine_frame", "R": RI}); shaped("heliostat", ["GGG", "CMC", " C "], {"G": "minecraft:glass_pane", "C": CHR, "M": MAG}, 2); shaped("solar_forge", ["CRC", "TBT", "CCC"], {"C": CHR, "R": "refractory_block", "T": "refractory_plate", "B": "minecraft:blast_furnace"})
shaped("stellar_fin", [" P", "PP", "PS"], {"P": SPL, "S": STE}, 4); shaped("stellar_nose_cone", [" P ", "PGP", "PSP"], {"P": SPL, "G": "diamond_glass", "S": STE}); shaped("vacuum_filter", [" G ", "MIM", " P "], {"G": "graphite", "M": MAG, "I": "ancient_ice", "P": SPL}, 2)
shaped("stellar_engine", ["PSP", "CEC", "SSS"], {"P": SPL, "S": STE, "C": CHR, "E": "tungsten_block"}); shaped("stellar_tank", ["PMP", "PGP", "PMP"], {"P": SPL, "M": MAG, "G": "diamond_glass"}); shaped("giant_navigation_core", ["GSG", "SDS", "GSG"], {"G": "graphite", "S": STE, "D": "diamond_glass"})
tag("item", "tier_4", ["solar_steel_ingot", "stellar_alloy", "stellar_fin", "stellar_nose_cone", "vacuum_filter", "stellar_engine", "stellar_tank", "giant_navigation_core", "magnesium_fuel_rod", "solar_forge", "heliostat", "solar_upgrade", "solar_pickaxe", "solar_axe", "solar_shovel", "solar_sword"])
o = json.load(open(D+"damage_type/radiation.json")); o["message_id"] = "pocketsun.cold"; o["effects"] = "freezing"; dump(D+"damage_type/cold.json", o); more(R+"data/minecraft/tags/damage_type/bypasses_armor.json", ["cold"]); more(R+"data/minecraft/tags/damage_type/no_knockback.json", ["cold"])
# --- достижения
adv("mercury", "rocket3", "mercury_rock", code, "challenge"); adv("climate", "mercury", "climate_module", code, "goal"); adv("flare", "mercury", "stellar_block", code, "goal"); adv("eternal_shadow", "mercury", "ancient_ice", code, "goal"); adv("forge", "mercury", "solar_forge", has("solar_forge")); adv("solar_steel", "forge", SOL, has(SOL), "goal"); adv("core", "mercury", "core_ore", code, "goal"); adv("solar_tools", "solar_steel", "solar_pickaxe", has("solar_pickaxe"), "goal"); adv("stellar", "solar_steel", STE, has(STE), "goal"); adv("rocket4", "stellar", "stellar_engine", code, "challenge")
# --- мир
dt = json.load(open(D+"dimension_type/mars.json")); dt.update({"effects": i("mercury"), "min_y": 0, "height": 256, "logical_height": 256, "ambient_light": .04, "ultrawarm": False, "natural": False, "fixed_time": 6000}); dump(D+"dimension_type/mercury.json", dt)
dump(D+"worldgen/noise/mercury.json", {"firstOctave": -7, "amplitudes": [1, .7, .4, .2]})
def mfn(part): return {"type": i("mercury_relief"), "noise": i("mercury"), "part": part}
dump(D+"worldgen/density_function/mercury/height.json", flat2(mfn("height"))); dump(D+"worldgen/density_function/mercury/zone.json", flat2(mfn("zone")))
dep = add(df("y_clamped_gradient", from_y=0, to_y=256, from_value=.8, to_value=-.8), i("mercury/height"))
tun_ = mul(6.5, add(mx(ab(noise("tunnel_a", .8, 1.5)), ab(noise("tunnel_b", .8, 1.5))), -.038))
fin = add(mn(mul(5.0, dep), tun_), df("y_clamped_gradient", from_y=0, to_y=9, from_value=1.2, to_value=0.0))
low = lambda y: cond({"type": "minecraft:not", "invert": yab(y)}, None)
def below(y, then): return cond({"type": "minecraft:not", "invert": yab(y)}, then)
face = seq(cond({"type": "minecraft:vertical_gradient", "random_name": "minecraft:bedrock_floor", "true_at_and_below": {"above_bottom": 0}, "false_at_and_above": {"above_bottom": 5}}, put("minecraft:bedrock")),
  cond({"type": "minecraft:vertical_gradient", "random_name": "pocketsun:iron_core", "true_at_and_below": {"absolute": 35}, "false_at_and_above": {"absolute": 40}}, put("core_iron")),
  cond({"type": "minecraft:above_preliminary_surface"}, seq(
    cond(is_("eternal_shadow"), cond(floor(2, True), seq(cond(nt("surface_mix", .30), put("mercury_basalt")), put("mercury_regolith")))),
    cond(is_("bright_hollows"), cond(floor(3, True), seq(cond(nt("surface_mix", -.12), put("hollow_stone")), put("mercury_regolith")))),
    cond(is_("caloris_basin"), cond(floor(2, True), seq(cond(nt("surface_mix", .46), put("mercury_regolith")), put("mercury_basalt")))),
    cond(is_("fault_scarps"), seq(cond(floor(0, False), cond(nt("surface_mix", .10), put("mercury_regolith"))), *layers(200, 92, ["mercury_rock", "mercury_basalt", "mercury_rock", "hollow_stone", "mercury_rock", "mercury_basalt"]))),
    cond(floor(2, True), seq(cond(nt("surface_mix", .52), put("mercury_rock")), cond(nt("surface_mix", -10.0, -.52), put("hollow_stone")), put("mercury_regolith"))))), below(78, put("mercury_basalt")), put("mercury_rock"))
dump(D+"worldgen/noise_settings/mercury.json", {"sea_level": 0, "disable_mob_generation": True, "aquifers_enabled": False, "ore_veins_enabled": False, "legacy_random_source": False, "default_block": {"Name": i("mercury_rock")}, "default_fluid": {"Name": "minecraft:air"}, "noise": {"min_y": 0, "height": 256, "size_horizontal": 1, "size_vertical": 2},
    "noise_router": {**{k: 0.0 for k in ("barrier", "fluid_level_floodedness", "fluid_level_spread", "lava", "temperature", "vegetation", "erosion", "ridges", "vein_toggle", "vein_ridged", "vein_gap")}, "continents": i("mercury/zone"), "depth": dep, "initial_density_without_jaggedness": mul(8.0, dep), "final_density": df("squeeze", argument=mul(.64, df("interpolated", argument=df("blend_density", argument=fin))))}, "spawn_target": [], "surface_rule": face})
def hore(n, block, size, count, lo, hi, tg="mercury_ore_replaceables"):
    dump(D+f"worldgen/configured_feature/ore_{n}.json", {"type": "minecraft:ore", "config": {"size": size, "discard_chance_on_air_exposure": 0.0, "targets": [{"target": {"predicate_type": "minecraft:tag_match", "tag": i(tg)}, "state": {"Name": i(block)}}]}}); pf("ore_"+n, "ore_"+n, under(count, lo, hi))
hore("magnesium", "magnesium_ore", 7, 11, 50, 190); hore("chromium", "chromium_ore", 6, 8, 42, 150); hore("graphite", "graphite_ore", 8, 8, 40, 110); hore("mercury_diamond", "mercury_diamond_ore", 4, 4, 38, 70); hore("core", "core_ore", 5, 7, 6, 38, "core_ore_replaceables"); hore("caloris_chromium", "chromium_ore", 11, 12, 60, 110); hore("caloris_magnesium", "magnesium_ore", 12, 9, 60, 130)
for n, pl in {"mercury_carve": [], "mercury_boulder": surf(3)}.items(): dump(D+f"worldgen/configured_feature/{n}.json", {"type": i(n), "config": {}}); pf(n, n, pl)
ent = []
for k, n in enumerate(M_ZONES):
    ft = [[] for _ in range(11)]; ft[2] = [i("mercury_boulder")]; ft[6] = [i("ore_"+x) for x in ("magnesium", "chromium", "graphite", "mercury_diamond", "core")+(("caloris_chromium", "caloris_magnesium") if n == "caloris_basin" else ())]; ft[7] = [i("mercury_carve")]
    dump(BIO+n+".json", {"has_precipitation": False, "temperature": 0.8, "downfall": 0.0, "effects": {"fog_color": 0, "sky_color": 0, "water_color": int("3f7fc8", 16), "water_fog_color": int("0c2c50", 16), "music": {"sound": {"sound_id": i("music_mercury")}, "min_delay": 1800, "max_delay": 5000, "replace_current_music": True}}, "spawners": {}, "spawn_costs": {}, "carvers": {}, "features": ft})
    c0 = -.8+.4*(0, 1, 2, 3, 4)[k]; ent.append({"biome": i(n), "parameters": {"temperature": 0.0, "humidity": 0.0, "continentalness": [round(c0-.2, 3), round(c0+.2, 3)], "erosion": 0.0, "weirdness": 0.0, "depth": 0.0, "offset": 0.0}})
dump(D+"dimension/mercury.json", {"type": i("mercury"), "generator": {"type": "minecraft:noise", "settings": i("mercury"), "biome_source": {"type": "minecraft:multi_noise", "biomes": ent}}})
# --- значок бункера: будка наверху, шахта и освещённая комната под камнем
a = np.zeros((16, 16, 3)); al = np.ones((16, 16)); r_ = np.random.default_rng(9)
for y in range(16):
    for x in range(16): a[y, x] = rgb("6a6460" if r_.random() < .3 else "544e4c" if r_.random() < .6 else "443f40")
al[:4] = 0; a[4] = rgb("a89c90"); al[0:4, 9:14] = 1; a[0:4, 9:14] = rgb("8b8994"); a[0, 9:14] = rgb("d0d0dc"); a[1:4, 11] = rgb("1d1a24"); a[1, 12] = rgb("ffd070"); a[3, 1:8] = rgb("2c5c98"); al[3, 1:8] = 1; a[3, 1:8:2] = rgb("5a9ce0")
a[4:14, 10:13] = rgb("2b2834"); a[4:13, 11] = rgb("8a6a40"); a[5:13:2, 11] = rgb("c8a060"); a[8:15, 1:10] = rgb("8b8994"); a[14, 1:13] = rgb("504d5b"); a[9:13, 2:9] = rgb("ffe8b0"); a[9, 2:9] = rgb("fff8e0"); a[12, 2:9] = rgb("d8b070"); a[11:13, 2:4] = rgb("f08030"); a[10:13, 7:9] = rgb("3b3846"); a[11, 7] = rgb("70f0b8"); a[11:13, 9] = rgb("3b3846")
save("item", "bunker_kit", a, al); item_flat("bunker_kit")
exec(open("tools/gen_tools3d.py").read())
exec(open("tools/gen_textures5.py").read())
print("mercury ok")
