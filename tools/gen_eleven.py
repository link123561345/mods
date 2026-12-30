"""11.0.0: панели и синтезаторы руд по уровням, механическая кузня, ранцы 2-4, стержни инструментов, подъёмник, упрощённые рецепты."""
exec(open("tools/gen_station.py").read())
import colorsys, glob
def shade_(c, k): return "%02x%02x%02x" % tuple(int(np.clip(v*k, 0, 255)) for v in rgb(c))
def ramp_(c): return [shade_(c, k) for k in (.28, .45, .68, .92)]+[shade_("ffffff", 1) if k_ else "%02x%02x%02x" % tuple(int(v+(255-v)*.55) for v in rgb(c)) for k_ in (0, 1)]
# металл и свет уровня: рама и ячейки панелей, ядра синтезаторов
MET = {2: ("8c8c98", "d078ff"), 4: ("e8c068", "ffe890"), 5: ("4468a8", "4cf0d0"), 6: ("d0a858", "fff0a0"), 7: ("3c8890", "7cf4ff"), 8: ("38488c", "a070ff"), 9: ("f0d0c0", "ff9478"), 3: ("8c5c48", "ff8c40")}
CELL = {2: ["2c1c54", "4c2c84", "7044b4", "a470e4", "d8b0ff"], 4: ["4c3008", "8c5c10", "cc9420", "f4cc50", "fff4b8"], 5: ["082c3c", "0c5064", "148894", "3cd4c8", "b4fff0"], 6: ["3c2c0c", "745820", "b49038", "ecd070", "fffbdc"], 7: ["04303c", "086070", "18a0ac", "60e4e8", "d8ffff"], 8: ["140c40", "2c1c7c", "5038c4", "8c74f8", "dcd0ff"], 9: ["581c24", "983c40", "e07464", "ffb498", "fff0e4"]}
# ====================================================================== панели: чем выше уровень, тем крупнее ячейка и сложнее сетка
SOL = [2, 4, 5, 6, 7, 8, 9]
for n in SOL:
    fr, gl = MET[n]; p = ramp_(fr); c = CELL[n]; a = canvas([p[1]], 0); step = {2: 5, 4: 5, 5: 7, 6: 7, 7: 7, 8: 14, 9: 14}[n]
    rect(a, 0, 0, 15, 0, p[4]); rect(a, 0, 0, 0, 15, p[4]); rect(a, 0, 15, 15, 15, p[0]); rect(a, 15, 0, 15, 15, p[0])
    for y in range(14):
        for x in range(14):
            u, v = x % step, y % step
            if u == step-1 and step < 14 or v == step-1 and step < 14: a[y+1, x+1] = rgb(p[3] if n > 6 else p[2]); continue
            k = 1.2+1.1*np.sin((x+y)*(.55 if n < 7 else .38)+n)
            if n in (5, 8): k = 3.6-abs(np.hypot(x-6.5, y-6.5) % 5-2.5)*1.1
            if n in (6, 9): k = 3.4-(abs(x-6.5)+abs(y-6.5)) % 5*.75
            a[y+1, x+1] = rgb(c[int(np.clip(k, 0, 3))])
            if u == 0 and v == 0: a[y+1, x+1] = rgb(c[4])
    if n > 6: rect(a, 7, 1, 8, 14, c[4]); rect(a, 1, 7, 14, 8, c[4]); rect(a, 6, 6, 9, 9, "ffffff")
    save("block", f"solar_top_{n}", a)
    if n > 4: pulse(f"solar_top_{n}", .82, t=7)
    a = canvas([p[1]], 0); rect(a, 0, 10, 15, 15, p[2]); rect(a, 0, 10, 15, 10, p[4]); rect(a, 0, 15, 15, 15, p[0]); rect(a, 1, 13, 14, 13, shade_(gl, .5)); [a.__setitem__((13, x), rgb(gl)) for x in range(2, 14, 3)]; save("block", f"solar_side_{n}", a)
    m_ = json.load(open(A+"models/block/solar_panel.json")); m_["textures"].update({"top": i(f"block/solar_top_{n}"), "side": i(f"block/solar_side_{n}"), "particle": i(f"block/solar_side_{n}")})
    # старшие панели несут приподнятый концентратор
    if n > 5: m_["elements"] += [{"from": [5, 6, 5], "to": [11, 7, 11], "faces": {f: {"texture": "#side", "uv": [2, 11, 8, 12]} if f != "up" else {"texture": "#top", "uv": [5, 5, 11, 11]} for f in ("up", "north", "south", "east", "west")}}]
    if n > 7: m_["elements"] += [{"from": [x, 6, z], "to": [x+2, 8, z+2], "faces": {f: {"texture": "#side", "uv": [2, 12, 4, 14]} for f in ("up", "north", "south", "east", "west")}} for x in (1, 13) for z in (1, 13)]
    dump(A+f"models/block/solar_panel_{n}.json", m_)
    dump(A+f"blockstates/solar_panel_{n}.json", json.loads(open(A+"blockstates/solar_panel.json").read().replace("block/solar_panel", f"block/solar_panel_{n}"))); item_block(f"solar_panel_{n}")
# ====================================================================== синтезаторы руд: печать руды лучами на плите, цвет ядра по уровню
for n in range(2, 10):
    fr, gl = MET[n]; p = ramp_(fr); q = ramp_(gl)
    swirl(f"synth_core_{n}", [shade_(v, .42) for v in q[1:]], 11000+n); swirl(f"synth_core_{n}_on", q[1:], 11020+n); pulse(f"synth_core_{n}_on", .74, t=4)
    a = canvas([p[2]], 0); bevel(a, 0, 0, 15, 15, p, 3); rect(a, 3, 3, 12, 12, p[1]); [rect(a, 4+k*4, 4, 5+k*4, 11, p[3]) for k in range(2+(n > 5))]; [a.__setitem__((13, 2+k), rgb(gl)) for k in range(n)]; save("block", f"synth_side_{n}", grain(a, 11040+n, .03))
    lift_ = [0, .6, 1.2, 1.8, 2.4][(n-1)//2]
    SD = fa("#plate"); PO_ = lambda u0=2, v0=2, u1=14, v1=14: {f: {"texture": "#pool", "uv": [u0, v0, u1, v1]} for f in allf}
    for on in (0, 1):
        boxmodel(f"ore_synthesizer_{n}"+("_on" if on else ""), [el([0, 0, 0], [16, 4, 16], SD), el([1.6, 4, 1.6], [14.4, 5, 14.4], D_), glowing(el([4, 5, 4], [12, 5.6, 12], PO_()), on)]
            +[el([x, 4, z], [x+2.4, 13, z+2.4], M_) for x in (.4, 13.2) for z in (.4, 13.2)]+[el([0, 13, 0], [16, 16, 16], SD), el([6, 10.6-lift_*.4, 6], [10, 13, 10], GO_), glowing(el([7.2, 5.6, 7.2], [8.8, 10.6-lift_*.4, 8.8], PO_(6, 3, 8, 13)), on)]
            +[el([5.2, 5.6, 5.2], [7, 7.2+lift_*.5, 7], fa("#ore")), el([8.6, 5.6, 7.4], [10.8, 6.8+lift_*.5, 9.6], fa("#ore")), el([6.6, 5.6, 9.2], [8.4, 6.6+lift_*.4, 10.8], fa("#ore"))],
            {**SX, "plate": f"synth_side_{n}", "pool": f"synth_core_{n}"+("_on" if on else ""), "particle": f"synth_side_{n}",
             "ore": {2: "titanium_ore", 3: "phobosite_ore", 4: "tungsten_ore", 5: "chromium_ore", 6: "osmium_ore", 7: "tantalum_ore", 8: "niobium_ore", 9: "vanadium_ore"}[n]})
    lit4(f"ore_synthesizer_{n}")
# ====================================================================== механическая кузня: наковальня под паровым молотом и горн
swirl("mech_core", ["3c140c", "5c2010", "843014", "a84418"], 11061); swirl("mech_core_on", ["d84c10", "ff8c30", "ffc858", "fff4c0"], 11062); pulse("mech_core_on", .70, t=3)
machine_("mechanical_forge", "mech_core", lambda on: [el([0, 0, 0], [16, 3, 16], D_), el([2, 3, 6], [9, 6, 12], M_), el([3, 6, 7], [8, 7.4, 11], D_), el([1, 7.4, 5.6], [10, 9.8, 12.4], M_), glowing(el([3.4, 9.8, 7.6], [7.6, 10.6, 10.4], PO_(4, 4, 8, 8)), on),
    el([4, 11.2, 7.4], [7, 13, 10.6], GO_), el([4.8, 13, 8.2], [6.2, 16, 9.8], M_), el([0, 3, 13], [2, 16, 15], M_), el([9, 3, 13], [11, 16, 15], M_), el([0, 14.6, 7.6], [11, 16, 15], D_), el([11, 3, 1], [16, 13, 15], M_), glowing(el([10.8, 4.4, 3], [11, 9, 8], PO_(3, 4, 13, 12)), on), el([12, 13, 2], [15, 16, 5], CO_), el([12.4, 13, 9], [14.6, 15, 14], CO_)])
# ====================================================================== подъёмник: столб света, полосы бегут вверх
fr_ = []
for k in range(16):
    a = np.zeros((16, 16, 4))
    for y in range(16):
        for x in range(16):
            w_ = .5+.5*np.sin((y+k)*2*np.pi/8+.6*np.sin(x*np.pi/8)); a[y, x, :3] = rgb("58c8f8")*(1-w_)+rgb("e8fdff")*w_; a[y, x, 3] = 70+110*w_**2
    fr_.append(a)
Image.fromarray(np.vstack(fr_).astype("uint8")).save(A+"textures/block/gravity_lift.png"); dump(A+"textures/block/gravity_lift.png.mcmeta", {"animation": {"frametime": 1}})
for nm, r_ in (("gravity_lift", 4.5), ("gravity_beam", 6.2)):
    dump(A+f"models/block/{nm}.json", {"parent": "minecraft:block/block", "ambientocclusion": False, "render_type": "minecraft:translucent", "textures": {"t": i("block/gravity_lift"), "particle": i("block/gravity_lift")},
        "elements": [{"from": [r_, 0, r_], "to": [16-r_, 16, 16-r_], "shade": False, "faces": {f: {"texture": "#t", "uv": [r_, 0, 16-r_, 16]} for f in ("north", "south", "east", "west")}, "neoforge_data": {"block_light": 15, "sky_light": 15}}]})
state("gravity_lift", {"beam=false": {"model": i("block/gravity_lift")}, "beam=true": {"model": i("block/gravity_beam")}})
# ====================================================================== стержни инструментов и ранцы
src_ = np.array(Image.open(A+"textures/item/titanium_rod.png").convert("RGBA")).astype(float)
RODS_ = {"phobosite": "8c8c98", "tungsten": "7c8ca0", "refractory": "c07050", "solar": "e8c068", "jovian": "4878c0", "kronian": "e0bc68", "caelian": "48a8b0", "abyssal": "4c5cb0"}
for n, col in RODS_.items():
    p = [shade_(col, k) for k in (.35, .55, .75, 1)]+["%02x%02x%02x" % tuple(int(v+(255-v)*k) for v in rgb(col)) for k in (.4, .8)]; out = np.zeros((16, 16, 3)); al = src_[..., 3] > 0
    for y, x in zip(*np.where(al)): out[y, x] = rgb(p[int(np.clip(src_[y, x, :3].sum()/765*6.2, 0, 5))])
    save("item", f"{n}_rod", out, al.astype(float)); item_flat(f"{n}_rod", "handheld")
def rehue(im, hue, sat, val, dark):
    a = np.array(im.convert("RGBA")).astype(float); 
    for y, x in zip(*np.where(a[..., 3] > 0)):
        h_, s_, v_ = colorsys.rgb_to_hsv(*(a[y, x, :3]/255))
        if s_ > .35 and (h_ < .16 or h_ > .95): a[y, x, :3] = np.array(colorsys.hsv_to_rgb(hue, min(1, s_*sat), min(1, v_*val)))*255
        elif s_ < .35: a[y, x, :3] *= dark
    return Image.fromarray(np.clip(a, 0, 255).astype("uint8"))
for n, (h_, s_, v_, d_) in {2: (.125, .72, 1.08, 1.25), 3: (.47, .85, .95, .92), 4: (.70, .80, 1.05, .72)}.items():
    rehue(Image.open(A+"textures/item/jetpack.png"), h_, s_, v_, d_).save(A+f"textures/item/jetpack_{n}.png"); item_flat(f"jetpack_{n}"); rehue(Image.open(A+"textures/models/armor/jetpack.png"), h_, s_, v_, d_).save(A+f"textures/models/armor/jetpack_{n}.png")
# ====================================================================== выпадение, кирка, уровни
NEW = [f"solar_panel_{n}" for n in SOL]+[f"ore_synthesizer_{n}" for n in range(2, 10)]+["mechanical_forge"]
for n in NEW: lt(n, {"type": "minecraft:item", "name": i(n)})
more(TG+"mineable/pickaxe.json", NEW)
for t_ in range(2, 10): more(D+f"tags/item/tier_{t_}.json", [f"ore_synthesizer_{t_}"]+([f"solar_panel_{t_}"] if t_ in SOL else [])+{2: ["phobosite_rod"], 3: ["tungsten_rod", "refractory_rod", "mechanical_forge"], 4: ["solar_rod", "jetpack_2"], 5: ["jovian_rod"], 6: ["kronian_rod", "jetpack_3"], 7: ["caelian_rod"], 8: ["abyssal_rod", "jetpack_4"]}.get(t_, []))
# ====================================================================== инструменты как в обычной игре: слитки и стержни своего металла
ING_ = {"titanium": "titanium_ingot", "phobosite": "phobosite_ingot", "tungsten": "tungsten_ingot", "refractory": "refractory_ingot", "solar": "solar_steel_ingot", "jovian": "galilean_ingot", "kronian": "ringsteel_ingot", "caelian": "skysteel_ingot", "abyssal": "abyssal_ingot"}
SHAPE = {"pickaxe": ["###", " s ", " s "], "axe": ["##", "#s", " s"], "shovel": ["#", "s", "s"], "sword": ["#", "#", "s"]}
for n, g_ in ING_.items():
    if n != "titanium": shaped(f"{n}_rod", ["#", "#"], {"#": g_}, 4)
    for k_, sh in SHAPE.items():
        f_ = D+f"recipe/{n}_{k_}.json"; old = json.load(open(f_))
        # переплавка старого инструмента с чарами остаётся отдельным рецептом
        if old["type"] == "minecraft:smithing_transform": rec(f"{n}_{k_}_upgrade", old)
        shaped(f"{n}_{k_}", sh, {"#": g_, "s": f"{n}_rod"})
shaped("rhenium_hammer", ["###", "#s#", " s "], {"#": "rhenium_ingot", "s": "refractory_rod"}); shaped("bismuth_sabre", ["#", "#", "s"], {"#": "bismuth_ingot", "s": "refractory_rod"})
# ====================================================================== станки и ранцы
shaped("solar_forge", ["CRC", "TFT", "CCC"], {"C": "chromium_ingot", "R": "refractory_block", "T": "refractory_plate", "F": MF_})
shaped("mechanical_forge", ["PAP", "SFS", "PTP"], {"P": "tungsten_plate", "A": "minecraft:anvil", "S": "servo", "F": MF_, "T": "minecraft:lava_bucket"})
PL_ = {2: "phobosite_plate", 3: "refractory_plate", 4: "solar_steel_plate", 5: "galilean_plate", 6: "ringsteel_plate", 7: "skysteel_plate", 8: "abyssal_plate", 9: "dawnsteel_plate"}
WR_ = {2: "nickel_wire", 3: "tungsten_wire", 4: "tungsten_wire", 5: "tungsten_wire", 6: "tungsten_wire", 7: "niobium_wire", 8: "niobium_wire", 9: "optic_fiber"}
prev = {2: "solar_panel", 4: "bismuth_solar_panel", 5: "solar_panel_4", 6: "solar_panel_5", 7: "solar_panel_6", 8: "solar_panel_7", 9: "solar_panel_8"}
GL_ = {2: "hull_glass", 4: "tungsten_glass", 5: "diamond_glass", 6: "diamond_glass", 7: "diamond_glass", 8: "diamond_glass", 9: "diamond_glass"}
for n in SOL: shaped(f"solar_panel_{n}", ["GGG", "WSW", " P "], {"G": GL_[n], "W": WR_[n], "S": prev[n], "P": PL_[n]})
for n in range(2, 10): shaped(f"ore_synthesizer_{n}", ["PCP", "WFW", "PHP"], {"P": PL_[n], "C": "capacitor" if n < 6 else "capacitor_bank", "W": WR_[n], "F": MF_, "H": f"control_unit_{n}"})
shaped("jetpack_2", ["PGP", "MJM", "R R"], {"P": "solar_steel_plate", "G": "gyroscope", "M": "magnesium_ingot", "J": "jetpack", "R": "radiator"}); shaped("jetpack_3", ["PSP", "MJM", "C C"], {"P": "ringsteel_plate", "S": "superconductor", "M": "magnet_coil", "J": "jetpack_2", "C": "capacitor_bank"})
shaped("jetpack_4", ["PIP", "NJN", "S S"], {"P": "abyssal_plate", "I": "antimatter_injector", "N": "neptunium_ingot", "J": "jetpack_3", "S": "super_circuit"})
# ====================================================================== купол и узлы ракет на большом верстаке: у каждого свой рисунок, деталей втрое меньше
grand("dome_kit", [" GGG ", "GP PG", "SBFOS", "TTDTT"], {"G": "hull_glass", "P": "solar_panel", "S": "hull_section", "B": "battery_bank", "F": MF_, "O": "oxygen_generator", "T": "titanium_plate", "D": "pressure_door"})
shaped("hull_section", ["GTG", "TRT", "GTG"], {"G": "hull_glass", "T": "titanium_plate", "R": "titanium_rod"})
grand("stellar_engine", ["PPPPP", "PWHWP", "CXKXC", " PCP ", "F   F"], dict(zip("PWHCXKF", "solar_steel_plate tungsten_wire control_unit_4 chromium_ingot stellar_alloy copper_plate tungsten_ingot".split())))
grand("fusion_engine", [" PPP ", "PMMMP", "PMXMP", "PWHWP", " O O "], dict(zip("PMXWHO", "galilean_plate magnet_coil metallic_hydrogen tungsten_wire control_unit_5 osmium_ingot".split())))
grand("helion_engine", ["P   P", "PP PP", "HKXKH", " DMD ", " PPP "], dict(zip("PHKXDM", "ringsteel_plate hafnium_ingot kronium_ingot control_unit_6 deuterium_ice magnet_coil".split())))
grand("superionic_engine", ["  P  ", " PIP ", "PCXCP", " PIP ", "N P N"], dict(zip("PICXN", "skysteel_plate superionic_ice caelium_ingot control_unit_7 niobium_wire".split())))
grand("antimatter_engine", ["PPPPP", " V V ", "NAXAN", " V V ", "P   P"], dict(zip("PVNAX", "abyssal_plate vanadium_ingot neptunium_ingot antimatter_cell control_unit_8".split())))
grand("dawn_engine", ["  P  ", " LPL ", "PAXAP", " HSH ", "P   P"], dict(zip("PLAXHS", "dawnsteel_plate lutetium_ingot antimatter_cell control_unit_9 holmium_ingot plutonium_ingot".split())))
grand("giant_navigation_core", [" GGG ", "GCWCG", "GWDWG", "GCWCG", " GGG "], dict(zip("GCWD", "hull_glass chromium_ingot tungsten_wire data_crystal".split())))
grand("saturn_navigation_core", ["  G  ", " NRN ", "GRXRG", " NRN ", "  G  "], dict(zip("GNRX", "diamond_glass neodymium_ingot rhodium_ingot saturn_crystal".split())))
grand("uranus_navigation_core", ["H T H", " RWR ", "TWXWT", " RWR ", "H T H"], dict(zip("HTRWX", "hafnium_ingot tantalum_ingot ruthenium_ingot tungsten_wire kronium_ingot".split())))
grand("neptune_navigation_core", ["Y   Y", " FEF ", "  X  ", " FEF ", "Y   Y"], dict(zip("YFEX", "yttrium_ingot optic_fiber germanium_ingot storm_diamond".split())))
grand("pluto_navigation_core", [" SVS ", "S F S", "VFXFV", "S F S", " SVS "], dict(zip("SVFX", "scandium_ingot vanadium_ingot optic_fiber neptunium_ingot".split())))
grand("earth_navigation_core", ["  E  ", " FSF ", "ECXCE", " FSF ", "  E  "], dict(zip("EFSCX", "earth_record optic_fiber selenium_ingot cesium_ingot chip_9".split())))
for n, sh, key, c_n in (("rocket_fin", ["p ", "pc", "p "], {"p": "titanium_plate", "c": "copper_plate"}, 4), ("phobosite_fin", [" P", "PP", "PC"], {"P": "phobosite_plate", "C": "deimos_crystal"}, 4), ("refractory_fin", [" P", "PP", "PC"], {"P": "refractory_plate", "C": "venus_crystal"}, 4)): shaped(n, sh, key, c_n)
# ====================================================================== добыча с четвёртого уровня: из руды выходит больше, жил тоже больше
LATE = "chromium magnesium graphite core platinum osmium rhodium neodymium palladium tantalum hafnium ruthenium niobium germanium yttrium scandium vanadium plutonium cesium lutetium selenium holmium".split()
def visit(o, f):
    if isinstance(o, dict): f(o); [visit(v, f) for v in o.values()]
    elif isinstance(o, list): [visit(v, f) for v in o]
for n in LATE:
    f_ = D+f"loot_table/blocks/{n}_ore.json"; t = json.load(open(f_)); hit = []
    def rich(o):
        if o.get("type") == "minecraft:item" and not o["name"].endswith("_ore"):
            o["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 4}}]+[q for q in o.get("functions", []) if q["function"] != "minecraft:set_count"]; hit.append(1)
    visit(t, rich); assert hit, n; dump(f_, t)
    for f_ in glob.glob(D+f"worldgen/placed_feature/ore_*{n}.json"):
        t = json.load(open(f_)); hit = []
        def dense(o):
            if o.get("type") == "minecraft:count" and isinstance(o.get("count"), int): o["count"] = int(np.ceil(o["count"]*1.5)); hit.append(1)
        visit(t, dense); dump(f_, t)
        if not hit: print("без count:", f_)
adv("mech_forge", "refractory", "mechanical_forge", has("mechanical_forge")); adv("synth", "electronics", "ore_synthesizer_2", has("ore_synthesizer_2"), "goal"); adv("jetpack4", "jetpack", "jetpack_4", has("jetpack_4"), "challenge")
print("eleven ok", len(GR), "чертежей")
