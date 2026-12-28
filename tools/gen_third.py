"""4.3.0: третий уровень - детали ракеты, инструменты, панели, реактивный ранец."""
exec(open("tools/gen_refit.py").read())
RF = ["171110", "261c1a", "392b27", "50403a", "6e5a52", "967a6c"]; EM = ["8c2c08", "c8481c", "ff8c30", "ffb84c", "ffe49c", "fffbe4"]; ALY = ["17110f", "2a1f1c", "42322d", "5e4a42", "826a5e", "b09484", "dcc4b4"]
def hot(im, k=1.):                                              # серое - в тёмный сплав, цветное - в раскалённые кристаллы
    a = np.array(im.convert("RGBA")).astype(float)[:16, :16]; out = np.zeros((16, 16, 3)); al = a[..., 3] > 0
    for y, x in zip(*np.where(al)):
        c = a[y, x, :3]; l_ = c.sum()/765*k; w_ = c.max()-c.min() > 45; q = EM if w_ else ALY; out[y, x] = rgb(q[min(len(q)-1, int((l_*.86-.12 if w_ else l_)*len(q)))])
    return out, al.astype(float)
def hots(kind, src, name, k=1.): out, al = hot(Image.open(A+f"textures/{kind}/{src}.png"), k); save(kind, name, out, al) if kind == "item" else save(kind, name, out)
for s_, n in (("phobosite_fin", "refractory_fin"), ("phobosite_nose_cone", "refractory_nose_cone"), ("crystal_engine", "rhenium_engine"), ("crystal_tank", "refractory_tank"), ("deep_navigation_core", "stellar_navigation_core"), ("deimos_fuel_rod", "ember_fuel_rod")): hots("item", s_, n); item_flat(n)
tint("titanium_plate", "refractory_plate", ["2a1c1c", "5a3428", "8c4c34", "c07844", "f4c488"])
art("heat_filter", ["................", "...kkkkkkkkkk...", "..kWwwwwwwwwwk..", "..kwkkkkkkkkwk..", "..kwkabcdefkwk..", "..kwkkkkkkkkwk..", "..kwkbcdefakwk..", "..kwkkkkkkkkwk..", "..kwkcdefabkwk..", "..kwkkkkkkkkwk..", "..kwkkkkkkkkwk..", "..kwwwwwwwwwwk..", "...kkkkkkkkkk..."],
    {"k": "1c1412", "w": "6e5a52", "W": "c4a898", "a": "ffe08c", "b": "f09c70", "c": "e070b8", "d": "8c50b4", "e": "4c8cd8", "f": "48b4b8"})
art("jetpack", ["....y......y....", "...khk....khk...", "..khhhk..khhhk..", "..kooOkkkkooOk..", ".koggOhhhhoggOk.", ".koggOkddkoggOk.", ".kogGOkyykogGOk.", ".kogGOkddkogGOk.", ".koggOhhhhoggOk.", ".kooOOkkkkooOOk.", "..kddk....kddk..", "..ksSk....ksSk..", ".kssSSk..kssSSk.", "..fyyf....fyyf..", "..fYYf....fYYf..", "...ff......ff..."],
    {"k": "1c1a22", "h": "9c9aa8", "o": "ec8044", "O": "a8401c", "g": "1c2834", "G": "ffb84c", "d": "2a2c34", "y": "ffc868", "Y": "fff4c8", "s": "7c7e8c", "S": "5c5e6a", "f": "ff7a28"})
# --- инструменты: рукоять прежняя, голова раскалена по кромке
def blade(src, name):                                           # тёмный сплав, а кромка, обращённая вверх и вправо, раскалена
    a = np.array(Image.open(A+f"textures/item/{src}.png").convert("RGBA")).astype(float)[:16]; al = a[..., 3] > 0; out = np.zeros((16, 16, 3)); lum = a[..., :3].sum(2)/765
    cold = al & (a[..., 2] > a[..., 0]+6) & (lum > .3); hot_ = lambda y, x: 0 <= y < 16 and 0 <= x < 16 and cold[y, x]
    for y, x in zip(*np.where(al)):
        if not cold[y, x]: out[y, x] = rgb("241410") if a[y, x, 2] > a[y, x, 0]+6 else a[y, x, :3]; continue
        edge = (not hot_(y-1, x))+(not hot_(y, x+1)); far = (not hot_(y+1, x))+(not hot_(y, x-1)); out[y, x] = rgb("ffe49c" if edge == 2 else "ff9c30" if edge else "5e3a30" if far else "a04a24")
    save("item", name, out, al.astype(float)); item_flat(name, "handheld")
for t_ in ("pickaxe", "axe", "shovel", "sword"): blade("titanium_"+t_, "refractory_"+t_)
art("bismuth_sabre", ["..............kk", ".............kak", "............kabk", "...........kabk.", "..........kabck.", ".........kbcck..", "........kbcdk...", ".......kbcdk....", "......kcdek.....", ".gg..kcdek......", ".gyg.kdek.......", "..gygkek........", "...gygk.........", "..wkgyg.........", ".wsk.ggg........", "ksk............."],
    {"k": "20183c", "a": "ffe08c", "b": "f09c70", "c": "e070b8", "d": "8c50b4", "e": "4c8cd8", "g": "7a4a18", "y": "ffc850", "w": "a4a6b4", "s": "5c5e6a"}); item_flat("bismuth_sabre", "handheld")
art("rhenium_hammer", ["....kkkkk.......", "...kLhhhlk......", "..kLhhhhmmk.....", "..khhhhmmmlk....", "..khhhmmommlk...", "..khhmmoyommlk..", "..klmmmmommmdk..", "...klmmmmmmmdk..", "....klmmmmmddk..", ".....klmmmddk...", "....wskmdddk....", "...wsk.kkkk.....", "..wsk...........", ".wsk............", ".sk.............", "................"],
    {"k": "231c38", "L": "f4f0ff", "h": "c4b8e8", "l": "a496cc", "m": "8478ac", "d": "5c5080", "o": "ff8c30", "y": "ffe49c", "w": "a4a6b4", "s": "5c5e6a"}); item_flat("rhenium_hammer", "handheld")
# --- блоки
a = canvas(RF, 3); bevel(a, 0, 0, 15, 15, RF, 4); bevel(a, 3, 3, 12, 12, RF, 2); [a.__setitem__((y, x), rgb("ff9c30")) for x, y in ((2, 2), (13, 2), (2, 13), (13, 13))]; rect(a, 6, 7, 9, 8, rgb("c8481c")); rect(a, 7, 7, 8, 8, rgb("ffb84c")); save("block", "refractory_block", grain(a, 4301, .05))
a = canvas(RF, 2); bevel(a, 0, 0, 15, 7, RF, 3); bevel(a, 0, 8, 15, 15, RF, 2); rect(a, 1, 7, 14, 7, rgb("a83c10")); [a.__setitem__((7, x), rgb("ff9c30")) for x in (3, 4, 9, 10, 11)]; rect(a, 10, 3, 13, 3, c_(RF, 1)); rect(a, 2, 12, 5, 12, c_(RF, 0)); [a.__setitem__((y, x), c_(RF, 5)) for x, y in ((1, 1), (14, 1), (1, 14), (14, 14))]; save("block", "refractory_plating", grain(a, 4302, .05))
def panel_(p, inner): a = canvas(p, 3); bevel(a, 0, 0, 15, 15, p, 4); rect(a, 2, 2, 13, 13, c_(p, 0)); inner(a); [a.__setitem__((y, x), c_(p, 5)) for x, y in ((1, 1), (14, 1), (1, 14), (14, 14))]; return a
def in_r(a): rect(a, 3, 3, 12, 12, c_(RF, 2)); [rect(a, 3, y, 12, y, c_(RF, 1)) for y in (5, 8, 11)]; [rect(a, 3, y, 12, y, c_(RF, 3)) for y in (3, 6, 9, 12)]; rect(a, 3, 8, 12, 8, rgb("c8481c")); rect(a, 5, 8, 10, 8, rgb("ffb84c"))
def in_w(a): bevel(a, 3, 3, 12, 12, WO, 3); rect(a, 5, 5, 10, 10, c_(WO, 2)); [rect(a, 5, y, 10, y, c_(WO, 1)) for y in (6, 8, 10)]
def in_b(a):
    for y in range(3, 13):
        for x in range(3, 13): a[y, x] = rgb(BI_[(x+y)//2 % 8])*(1.1 if (x-y) % 5 == 0 else .9)
save("block", "refractory_panel", grain(panel_(RF, in_r), 4303, .04)); save("block", "tungsten_panel", grain(panel_(WO, in_w), 4304, .04)); save("block", "bismuth_panel", panel_(WO, in_b))
src = np.array(Image.open(A+"textures/block/deimos_crystal_block.png").convert("RGB")).astype(float)[:16, :16]; l_ = src.mean(2); l_ = (l_-l_.min())/(l_.max()-l_.min()); a = np.zeros((16, 16, 3))
for y in range(16):
    for x in range(16): a[y, x] = rgb(EM[min(5, int(l_[y, x]*5.4))])
save("block", "ember_crystal_block", a); pulse("ember_crystal_block", .8, t=8)
a = canvas(RF, 3); rect(a, 0, 0, 15, 0, c_(RF, 5)); rect(a, 0, 0, 0, 15, c_(RF, 5))                    # ячейки ловят свет под любым углом: каждая с радужным отливом
for r_ in range(3):
    for q in range(3):
        x0, y0 = 1+q*5, 1+r_*5
        for y in range(4):
            for x in range(4): a[y0+y, x0+x] = rgb(BI_[(x+y+q*2+r_*3) % 8])*.5+rgb("141c46")*.5
        a[y0, x0] = rgb("fff4c8")
save("block", "bismuth_solar_top", a); a = canvas(RF, 1); bevel(a, 0, 10, 15, 15, RF, 3); rect(a, 1, 13, 14, 13, rgb("c8481c")); [a.__setitem__((13, x), rgb("ffb84c")) for x in (3, 4, 8, 9, 12)]; save("block", "bismuth_solar_side", a)
CUBE3 = ["refractory_block", "refractory_plating", "refractory_panel", "tungsten_panel", "bismuth_panel", "ember_crystal_block"]
for n in CUBE3: model(n, "cube_all", {"all": n}); both(n) if False else (state(n, {"": {"model": i("block/"+n)}}), item_block(n))
m_ = json.load(open(A+"models/block/solar_panel.json")); m_["textures"].update({"top": i("block/bismuth_solar_top"), "side": i("block/bismuth_solar_side"), "particle": i("block/bismuth_solar_side")}); dump(A+"models/block/bismuth_solar_panel.json", m_)
dump(A+"blockstates/bismuth_solar_panel.json", json.loads(open(A+"blockstates/solar_panel.json").read().replace("block/solar_panel", "block/bismuth_solar_panel"))); item_block("bismuth_solar_panel")
B3 = CUBE3+["bismuth_solar_panel"]
for n in B3: lt(n, {"type": "minecraft:item", "name": i(n)})
families(("refractory_plating", "refractory_panel"))
F3 = [f"{b_}{s_}" for b_ in ("refractory_plating", "refractory_panel") for s_ in ("", "_stairs", "_slab", "_wall")]
more(TG+"mineable/pickaxe.json", B3); more(TG+"needs_diamond_tool.json", ["refractory_block", "refractory_plating", "refractory_panel", "ember_crystal_block"]); more(D+"tags/block/pressure_proof.json", F3+["refractory_block", "tungsten_panel", "bismuth_panel", "ember_crystal_block"])
# --- рецепты
RI, RP_, VC, BM, RH, TUB, TRD = "refractory_ingot", "refractory_plate", "venus_crystal", "bismuth_ingot", "rhenium_ingot", "tungsten_block", "titanium_rod"
shaped("refractory_block", ["PPP", "PPP", "PPP"], {"P": RI}); shapeless("refractory_from_block", ["refractory_block"], RI, 9); shaped("ember_crystal_block", ["PPP", "PPP", "PPP"], {"P": VC}); shapeless("venus_crystal_from_block", ["ember_crystal_block"], VC, 9)
shaped("refractory_plating", ["RT", "TR"], {"R": RP_, "T": "tungsten_plate"}, 8); shaped("refractory_panel", ["R", "R"], {"R": RP_}, 8); shaped("tungsten_panel", ["R", "R"], {"R": "tungsten_plate"}, 8); shaped("bismuth_panel", ["TBT"], {"T": "tungsten_plate", "B": BM}, 8)
shaped("bismuth_solar_panel", ["GGG", "BSB", "RCR"], {"G": "tungsten_glass", "B": BM, "S": "solar_panel", "R": RI, "C": "cable"})
shaped("refractory_fin", [" P", "PP", "PC"], {"P": RP_, "C": VC}, 2); shaped("refractory_nose_cone", [" P ", "PTP", "PCP"], {"P": RP_, "T": TUB, "C": VC}); shaped("heat_filter", [" B ", "BAB", " P "], {"B": BM, "A": "acid_flask", "P": RP_}, 2)
shaped("rhenium_engine", ["PRP", "CTC", "RRR"], {"P": RP_, "R": RH, "C": VC, "T": TUB}); shaped("refractory_tank", ["PBP", "PGP", "PBP"], {"P": RP_, "B": BM, "G": "tungsten_glass"}); shaped("stellar_navigation_core", ["BCB", "RDR", "BCB"], {"B": BM, "C": VC, "R": RI, "D": "data_crystal"})
shaped("jetpack", ["PCP", "TBT", "R R"], {"P": RP_, "C": VC, "T": "refractory_tank", "B": BM, "R": RH})
shaped("refractory_pickaxe", ["PPP", " S ", " S "], {"P": RI, "S": TRD}); shaped("refractory_axe", ["PP", "PS", " S"], {"P": RI, "S": TRD}); shaped("refractory_shovel", ["P", "S", "S"], {"P": RI, "S": TRD}); shaped("refractory_sword", ["P", "P", "S"], {"P": RI, "S": TRD})
shaped("bismuth_sabre", ["  B", " BR", "S  "], {"B": "bismuth_block", "R": RI, "S": TRD}); shaped("rhenium_hammer", ["HHH", "HTH", " S "], {"H": RH, "T": TUB, "S": TRD})
for t_ in ("pickaxes", "axes", "shovels", "swords"): more(R+f"data/minecraft/tags/item/{t_}.json", ["refractory_"+t_[:-1]]+{"pickaxes": ["rhenium_hammer"], "swords": ["bismuth_sabre"]}.get(t_, []))
more(D+"tags/item/tier_3.json", ["refractory_fin", "refractory_nose_cone", "heat_filter", "rhenium_engine", "refractory_tank", "stellar_navigation_core", "ember_fuel_rod", "jetpack", "bismuth_solar_panel", "refractory_pickaxe", "refractory_axe", "refractory_shovel", "refractory_sword", "bismuth_sabre", "rhenium_hammer"])
# --- достижения
adv("fuel3", "ember", "ember_fuel_rod", has("ember_fuel_rod"), "goal"); adv("rocket3", "fuel3", "rhenium_engine", code, "challenge"); adv("jetpack", "refractory", "jetpack", code, "goal"); adv("hammer", "refractory", "rhenium_hammer", has("rhenium_hammer"))
print("third ok")
