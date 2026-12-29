"""2.4.0: вариации текстур, марсианские руды, растения предшественников, сборочный стол, марсоходы.
Запускать после правок вместо gen_style.py (он вызывается внутри). Все рисунки оригинальные."""
exec(open("tools/gen_style.py").read())

# ====================================================================== вариации грунта и камня
def blend(a, mask, col, k=1.0): a[mask] = a[mask]*(1-k)+(rgb(col) if isinstance(col, str) else col)*k
def crack(a, seed, col, light, n=11):
    r = np.random.default_rng(seed); x, y = r.integers(3, 12), 0
    for _ in range(n+5):
        a[y % 16, x % 16] = a[y % 16, x % 16]*.25+rgb(col)*.75; a[(y+1) % 16, (x+1) % 16] = a[(y+1) % 16, (x+1) % 16]*.6+rgb(light)*.4
        x += int(r.integers(-1, 2)); y += 1 if r.random() < .8 else 0
    return a
def pebbles(a, seed, p, n=4):
    r = np.random.default_rng(seed)
    for _ in range(n):
        x, y = r.integers(1, 13, 2); w = int(r.integers(2, 4))
        for d in range(w): a[y, x+d] = c_(p, 4); a[y+1, x+d] = c_(p, 2); a[min(15, y+2), x+d] = a[min(15, y+2), x+d]*.68
        a[y+1, x] = c_(p, 3)
    return a
DARK, LITE = "5c2730", "f6bd78"
S5 = RUST[:5]
var = {
 "mars_stone": [crack(soft(S5, 231, .35), 1, DARK, LITE), soft(S5, 237, .55), pebbles(soft(S5, 243, .3), 3, RUST, 3)],
 "mars_regolith": [pebbles(soft(RUST[1:], 214, .0, .7), 4, RUST, 4), soft(RUST[1:], 218, .15, .75), crack(soft(RUST[1:], 216, 0, .6), 6, "9c442f", LITE, 7)],
 "mars_sand": [soft(RUST[2:]+["f8c47e"], 223, .65, .75), pebbles(soft(RUST[2:]+["f8c47e"], 226, .5, .7), 8, RUST[1:]+["f6bd78"], 2)],
 "mars_cobblestone": [cobble(RUST, 9, "64282c")[::-1], np.rot90(cobble(RUST, 13, "64282c")).copy()],
 "mars_basalt": [crack(soft(["241c2a", "302634", "40323e", "523f48", "655054"], 263, .2), 11, "150f1a", "7a6266"), soft(["241c2a", "302634", "40323e", "523f48", "655054"], 267, .1)],
 "ochre_stone": [soft(["9a5a34", "b87840", "cf954c", "e0ae5e", "eec478"], 246, .6), crack(soft(["9a5a34", "b87840", "cf954c", "e0ae5e", "eec478"], 249, .4), 14, "7a4228", "ffe0a0", 8)],
 "pale_stone": [soft(["a07868", "bd9680", "d2b096", "e4c8aa", "f2dcc0"], 256, .6), crack(soft(["a07868", "bd9680", "d2b096", "e4c8aa", "f2dcc0"], 259, .4), 17, "82584e", "fff2dc", 8)],
 "salt_crust": [crack(crack(new["salt_crust"].copy(), 21, "a88c8c", "ffffff"), 22, "a88c8c", "ffffff"), soft(["bfa8a8", "d6c2ba", "e8d8cc", "f6ebdf", "fffaf0"], 275)],
 "mars_ice": [crack(soft(["6c9ed0", "8ec0e6", "b0dcf4", "d2f2fc", "f4ffff"], 283), 24, "f4ffff", "6c9ed0"), soft(["6c9ed0", "8ec0e6", "b0dcf4", "d2f2fc", "f4ffff"], 286)],
}
b1 = crack(new["mars_bricks"].copy(), 31, "4a1c24", LITE, 9); b2 = new["mars_bricks"].copy(); lm = tnoise(8, 33) > .66; blend(b2, lm, "3f9470", .75); blend(b2, tnoise(8, 33) > .76, "8fe0a8", .6)
var["mars_bricks"] = [b1, b2]
h1 = new["hull_plating"].copy(); [rect(h1, 9, y, 13, y, c_(STEEL, 0)) for y in (10, 12)]; h2 = new["hull_plating"].copy(); blend(h2, tnoise(8, 41) > .72, "8e4a34", .55); h3 = new["hull_plating"].copy(); rect(h3, 2, 3, 5, 3, rgb("f0a830")); h3[4, 2] = rgb("58ff8c")
var["hull_plating"] = [h1, h2, h3]
o1 = new["ancient_metal"].copy(); crack(o1, 43, "0a1216", "68998a", 9); o2 = new["ancient_metal"].copy(); rect(o2, 6, 6, 9, 6, rgb("48c8a4")); rect(o2, 6, 9, 9, 9, rgb("48c8a4")); o2[7:9, 7] = rgb("a8ffe0")
var["ancient_metal"] = [o1, o2]; t1 = new["ancient_tile"].copy(); crack(t1, 47, "0a1216", "68998a", 10); var["ancient_tile"] = [t1]
WEIGHT = {"mars_bricks": 8, "hull_plating": 9, "ancient_metal": 5, "ancient_tile": 3, "mars_stone": 3, "mars_basalt": 3, "salt_crust": 2}
VARIED = list(var)
for n, l in var.items():
    st = [{"model": i("block/"+n), "weight": WEIGHT.get(n, 2)}]
    for k, a in enumerate(l, 1): save("block", f"{n}_{k}", a); model(f"{n}_{k}", "cube_all", {"all": f"{n}_{k}"}); st.append({"model": i(f"block/{n}_{k}")})
    if n in ("mars_regolith", "mars_cobblestone", "mars_ice", "salt_crust"): st = [{**s_, **({"y": y} if y else {})} for s_ in st for y in (0, 90, 180, 270)]
    state(n, {"": st})

# ====================================================================== руды: все в марсианском камне
MASK = {
"lump": ["................", "..hmm.....hm....", ".hmmmd...hmmd...", ".mmmdo..hmmmdo..", "..ddoo...mddo...", "...o......oo....", "......hm........", ".hm..hmmd...hmm.", "hmmd.mmmdo.hmmmd", ".mdo..ddo..mmmdo", "..o....o....ddo.", "....hm.......o..", "...hmmd..hmm....", "...mmdo.hmmmd...", "....do...mddo...", "..........oo...."],
"gem": ["................", "....h......h....", "...hmd....hmd...", "..hmmmd...mmdo..", "...mmdo....do...", "....do..........", ".h.......h......", "hmd.....hmd...h.", "mdo....hmmmd.hmd", ".o......mmdo.mdo", "...h.....do...o.", "..hmd...........", ".hmmmd....h.....", "..mmdo...hmd....", "...do.....mdo...", "...........o...."],
"dust": ["................", "..h...m....h....", ".hmd..o...hmdo..", "..do.......do...", ".......h........", "...m..hmd....m..", "...o...mdo..hmd.", "........o....do.", ".h...m..........", "hmdo.o....h...m.", ".do......hmd..o.", ".....h....mdo...", "....hmdo...o....", ".m...do......h..", ".o.......m..hmdo", ".........o...do."],
}
def ore3(p, style, base="mars_stone"):
    a = new[base].copy()
    for y, r_ in enumerate(MASK[style]):
        for x, ch in enumerate(r_):
            if ch != ".": a[y, x] = a[y, x]*.5 if ch == "o" else rgb(p[{"h": 0, "m": 1, "d": 2}[ch]])
    return a
ORE3 = {"hematite_ore": (["ffe6cc", "e0ac88", "a86c58"], "lump"), "mars_copper_ore": (["ffb98c", "e8764a", "3f9c80"], "lump"), "titanium_ore": (["f2ffff", "93b6d0", "3f5078"], "lump"), "mars_coal_ore": (["6a6474", "36303e", "17121c"], "lump"), "mars_gold_ore": (["fffbd0", "ffd23c", "c8861c"], "lump"),
        "sulfur_ore": (["ffffc0", "f0e03c", "a8901c"], "dust"), "cinnabar_ore": (["ffb0a0", "f02c2c", "8c0f1c"], "dust"), "mars_lapis_ore": (["9cc0ff", "2f62e0", "173490"], "dust"),
        "impact_diamond_ore": (["ffffff", "6cecea", "1f9ca8"], "gem"), "helium_ore": (["f4e8ff", "a57cff", "5a34b8"], "gem"), "mars_emerald_ore": (["d8ffe0", "2fe070", "0f8c40"], "gem"), "mars_quartz_ore": (["ffffff", "ece0d8", "b09c94"], "gem")}
for n, (p, s_) in ORE3.items(): save("block", n, ore3(p, s_))
NEW_ORES = ["mars_coal_ore", "mars_gold_ore", "mars_lapis_ore", "mars_emerald_ore", "mars_quartz_ore"]
for n in NEW_ORES: model(n, "cube_all", {"all": n}); both(n)
drop("mars_coal_ore", "minecraft:coal"); drop("mars_gold_ore", "minecraft:raw_gold"); drop("mars_lapis_ore", "minecraft:lapis_lazuli", 4, 9); drop("mars_emerald_ore", "minecraft:emerald"); drop("mars_quartz_ore", "minecraft:quartz", 1, 2)
T_ = R+"data/minecraft/tags/block/"
more(T_+"mineable/pickaxe.json", NEW_ORES); more(T_+"needs_stone_tool.json", ["mars_lapis_ore"]); more(T_+"needs_iron_tool.json", ["mars_gold_ore", "mars_emerald_ore"])
for k in ("block", "item"): more(R+f"data/c/tags/{k}/ores.json", NEW_ORES)
more(D+"tags/block/mars_ground.json", NEW_ORES)
orev("coal", "mars_coal_ore", 12, 14, 0, 150); orev("gold", "mars_gold_ore", 8, 5, -60, 32); orev("lapis", "mars_lapis_ore", 7, 4, -50, 40); orev("emerald", "mars_emerald_ore", 3, 9, 0, 180); orev("quartz", "mars_quartz_ore", 9, 7, -20, 110)

# ====================================================================== растения предшественников
def bsprite(name, rows): sprite(name, rows); shutil.move(A+f"textures/item/{name}.png", A+f"textures/block/{name}.png")
PAL.update({"1": "1d4a4a", "2": "2f7a6c", "3": "52b08c", "4": "a0f0c0", "e": "ff9a4a", "f": "ffe08c", "E": "d0442c", "v": "7a4be0", "V": "3cc4e8", "W": "c0fbff", "n": "5c2a3c", "N": "8c3c4a", "O": "c86048", "q": "e8a878", "x": "a8306c", "X": "ff6cb0", "Z": "ffd0e8"})
bsprite("ember_bloom", ["", ".......e", ".....E.f.E", "....EeefeeE", ".....effffe", "...EefWWfeeE", ".....effffe", "....EeefeeE", ".....E3e.E", ".......2", "...4...2...4", "...33..2..33", "....33.2.33", ".....3323", "......22", ".......1"])
bsprite("night_bell", ["", ".....222", "....2...2.22", "....2...22..2", "...VVV..2...2", "..VVWVV.2..VVV", "..VWWWV.2.VVWVV", "..VWWWv.2.VWWWv", "...v.v..2..v.v", "........2", ".3......2..4", ".33.4...2.33", "..33.3..2.3", "...33.3.233", "....332222", "......111"])
bsprite("rust_fern", ["", ".......q", "......qOq", "..q....O....q", ".qO.q.OON.q.Oq", "..OO.O.N.O.OO", "...NOO.N.OON", ".q...NONON...q", ".qO..q.N.q..Oq", "..OOO.ON.OOOO", "...NNONNNONN", "......NNN", "..q.O..N..O.q", "...ONO.n.ONO", ".....NNnNN", ".......n"])
PAL["E"] = "c6e2ec"
bsprite("glass_reed_bottom", ["....D...E....D"]*2+["...CD...ED...D", "....D..DE....C", "....D...E...CD", "....CD..E....D", "....D...ED...D", "...CD...E....D", "....D..CE....DC", "....C...D....D", "....CD..D...CC", "....C...DC...C", "...BC..BC....C", "....B...C...BB", "....BB.BBB..B", ".....BBBBBBB"])
bsprite("glass_reed_top", ["", "........F", "...F...FWF", "...W...FWF...F", "..FWF...W....W", "..FWF...F...FWF", "...W....E...FWF", "....D...E....W", "....D..DE....D", "...CD...E....D", "....D...ED...DC", "....D...E....D", "....DC..E....D", "....D...E...CD", "....D..DE....D", "....D...E....D"])
base_b = ["", "", "", "......3343", "....33223433", "...3422332243", "..332232233223", "..322332232332", ".34223223322343", ".32233222332233", "..223322332223", "..322223222322", "...2232232222", "....12212221", "......1nn1", ".......nn"]
def bush(k):
    r_ = [list(x.ljust(16, ".")) for x in base_b]
    if k == 0: r_ = [list("."*16)]*6 + [list(x) for x in (["......33........", ".....3443.......", "....342243......", "....32232.......", "...33223233.....", "....2322322.....", "....122322......", ".....1221.......", "......nn........", "......nn........"])]
    for x, y in {2: [(4, 7), (9, 5), (11, 9), (6, 11)], 3: [(4, 7), (9, 5), (11, 9), (6, 11), (7, 8), (12, 6), (3, 10)]}.get(k, []):
        for dx, dy, c in ((0, 0, "Z" if k == 3 else "4"), (1, 0, "X" if k == 3 else "3"), (0, 1, "X" if k == 3 else "3"), (1, 1, "x" if k == 3 else "2")): r_[y+dy][x+dx] = c
    return ["".join(x) for x in r_]
for k in range(4): bsprite(f"oxy_bush_{k}", bush(k))
sprite("oxyfruit", ["", ".........22", "........24", ".....xxx2xx", "....xXXXXXXx", "...xXZZXXXXXx", "...xXZWZXXXXx", "..xXXZZXXXXXXx", "..xXXXXXXXXXxx", "..xXXXXXXXXXxx", "...xXXXXXXXxx", "...xxXXXXXxxx", "....xxxxxxxx", "......xxxx"])
sl = soft(["1a2c34", "24403f", "2f5a50", "44795f", "5a9a72"], 320); pebbles(sl, 9, ["16282c", "21393c", "30504e", "48c8a4", "a8ffe0"], 3); save("block", "ancient_soil_top", sl)
sd = soft(["2a1a28", "3a2430", "4a3038", "5c4042"], 322); [blend(sd[y:y+1], np.ones((1, 16), bool), c_(["1a2c34", "2f5a50", "44795f", "5a9a72"], 3-y), .9 if y < 2 else .5) for y in range(3)]; save("block", "ancient_soil_side", sd); save("block", "ancient_soil_bottom", soft(["2a1a28", "3a2430", "4a3038", "5c4042"], 324))
model("ancient_soil", "cube_bottom_top", {"side": "ancient_soil_side", "top": "ancient_soil_top", "bottom": "ancient_soil_bottom"}); both("ancient_soil")
for n in ("ember_bloom", "night_bell", "rust_fern"): model(n, "cross", {"cross": n}, "cutout"); state(n, {"": {"model": i("block/"+n)}}); item_flat(n, t="block/"+n); lt(n, {"type": "minecraft:item", "name": i(n)})
for h in ("bottom", "top"): model("glass_reed_"+h, "cross", {"cross": "glass_reed_"+h}, "cutout")
state("glass_reed", {"half=lower": {"model": i("block/glass_reed_bottom")}, "half=upper": {"model": i("block/glass_reed_top")}}); item_flat("glass_reed", t="block/glass_reed_top")
lt("glass_reed", {"type": "minecraft:item", "name": i("glass_reed"), "conditions": [{"condition": "minecraft:block_state_property", "block": i("glass_reed"), "properties": {"half": "lower"}}]})
for k in range(4): model(f"oxy_bush_{k}", "cross", {"cross": f"oxy_bush_{k}"}, "cutout")
state("oxy_bush", {f"age={k}": {"model": i(f"block/oxy_bush_{k}")} for k in range(4)}); item_flat("oxy_bush", t="block/oxy_bush_3"); lt("oxy_bush", {"type": "minecraft:item", "name": i("oxy_bush")}); item_flat("oxyfruit")
lt("ancient_soil", {"type": "minecraft:item", "name": i("mars_regolith")}); more(T_+"mineable/shovel.json", ["ancient_soil"]); more(T_+"mineable/hoe.json" if os.path.exists(T_+"mineable/hoe.json") else T_+"mineable/shovel.json", ["ancient_soil"])
shapeless("orange_dye_from_ember", ["ember_bloom"], "minecraft:orange_dye"); shapeless("light_blue_dye_from_bell", ["night_bell"], "minecraft:light_blue_dye"); shapeless("brown_dye_from_fern", ["rust_fern"], "minecraft:brown_dye"); shapeless("glass_from_reed", ["glass_reed"]*2, "minecraft:glass", 2)

# ====================================================================== предметы сюжета и детали
for k_ in "012345Z": PAL[k_] = {"0": "1d1a24", "1": "2b2834", "2": "3b3846", "3": "504d5b", "4": "6a6875", "5": "8b8994", "Z": "7c1030"}[k_]
PAL.update({"V": "3cc4e8", "W": "c0fbff", "X": "58ff8c", "E": "c6e2ec", "N": "7a3c34", "O": "b06048"})
sprite("earth_record", ["", "..00000000000", ".0677777777660", ".0700000000060", ".070VVV00X0060", ".07VVWXX0XX060", ".070VXXVV0V060", ".07VVXVVVVX060", ".070VVVXXV0060", ".0700000000060", ".0666666666650", ".0L0333333X0K0"[:14], ".0555555555540", "..00000000000"])
sprite("data_crystal", ["", ".......00", "......0WW0", ".....0WWVV0", "....0WWVVBB0", "....0WVVBWB0", "...0WWVBBWBA0", "...0WVVBWBBA0", "...0WVBBWBAA0", "...0VVBWBBAA0", "....0VBBWBA0", "....0VBBBAA0", ".....0BBAA0", "......0AA0", ".......00"])
sprite("sun_idol", ["", ".......M", "...M...L...M", "....L00000L", "....0LMMML0", "...0LMM7MMK0", ".ML0LM0M0MK0LM", "...0LMMMMMK0", "...0KM000LJ0", "....0KLLLJ0", "...0J0000JI0", "..0KJ0LK0JJI0", "..0KJ0KJ0JII0", "...00JJII00", "...0IIIIHH0", "...00000000"])
sprite("clay_doll", ["", "......0000", ".....0QQOO0", ".....0Q0O00", ".....0QQON0", "......0QO0", "....00QQON00", "...0QQOLLONN0", "...0Q0OLLO0N0", "...00.0QON.00", "......0QON0", ".....0QO0ON0", ".....0QO0ON0", ".....0QO0ON0", "....0QQO0OON0", "....0000.0000"])
sprite("ancient_coin", ["", "", ".....000000", "....0MMLLKK0", "...0MLLKKKKJ0", "..0MLL0000KJJ0", "..0LL0JMMJ0KJ0", "..0LK0M00M0KJ0", "..0LK0M00M0KJ0", "..0LK0JMMJ0JJ0", "..0KKK0000JJI0", "...0KKKJJJJI0", "....0JJJIII0", ".....000000"])
sprite("rover_wheel", ["", ".....000000", "....05444430", "...0420000240", "..042033330240", "..040356530030"[:14], "..040365563030"[:14], "..040365563030"[:14], "..040356530030"[:14], "..042033330240", "...0420000240", "....03444330", ".....000000"])
sprite("rover_chassis", ["", "", "......0000", "....005665000", "..00566666554400", ".05666LLLL655440", ".04566LKKL655430", ".00456LLLL544300", ".0.004566554300", ".040.0045430.040"[:16], ".0300..000..0030"[:16], "..00.........00"])
sprite("rover_battery", ["", ".....00..00", ".....0L0.0V0"[:12], "...0000000000", "...0XXXXXXGG0", "...0000000000", "...0566666540", "...0560MM0540", "...050MM00540", "...050MMMM540", "...05000MM540", "...0560MM0540", "...0566M66540", "...0555555440", "...0000000000"])
sprite("rover_core", ["", "...0.0.00.0.0", "..000000000000", "...0BBCCCCBB0", ".000BWVVVVBB000"[:15], "...0CVDDDDVC0", ".000CVDFFDVC000", "...0CVDFWDVC0", ".000CVDDDDVC000", "...0BBVVVVBB0", ".000BBCCCCBB000", "..000000000000", "...0.0.00.0.0"])
sprite("camera_mast", ["", "..000000000000", "..077766666550", "..070007700050", "..0708V7070850"[:14].replace("8", "V"), "..070007700050", "..077666665550", "..000000000000", "......0650", "......0650", "......0650", "......0650", ".....005500", ".....054430", ".....000000"])
sprite("drill_head", ["", "....00000000", "....05666540", "....00000000", "....0M776KJ0", "....0077KJ00", "....0M76KKJ0", ".....07KJJ0", ".....0M6KJ0", ".....007K00", "......06J0", "......0M50", ".......60", ".......00"])
sprite("solar_wing", ["", "", "..............00", "...........000550", "........000BD0AB0"[:16], ".....000BD0CB0AB"[:16], "..000BD0CB0AB000"[:16], ".0BD0CB0AB000DB0"[:16], ".0CB0AB000DB0CB0"[:16], ".0AB000DB0CB0AB0"[:16], ".000DB0CB0AB000", ".0DB0CB0AB000", ".0CB0AB000", ".0AB000", "..000"])
for n in ("earth_record", "data_crystal", "sun_idol", "clay_doll", "ancient_coin", "rover_wheel", "rover_chassis", "rover_battery", "rover_core", "camera_mast", "drill_head", "solar_wing"): item_flat(n)
shaped("rover_wheel", [" r ", "tpt", " r "], {"r": "minecraft:iron_ingot", "t": "titanium_rod", "p": "titanium_plate"}, 2)
shaped("rover_chassis", ["rpr", "pfp", "rpr"], {"r": "titanium_rod", "p": "titanium_plate", "f": "machine_frame"}); shaped("rover_battery", ["cgc", "prp", "psp"], {"c": "copper_plate", "g": "minecraft:gold_ingot", "p": "iron_plate", "r": "minecraft:redstone_block", "s": "sulfur"})
shaped("rover_core", ["gqg", "cdc", "ghg"], {"g": "minecraft:gold_ingot", "q": "minecraft:quartz", "c": "copper_plate", "d": "data_crystal", "h": "helium_crystal"}); shaped("camera_mast", ["gdg", "crc", " t "], {"g": "hull_glass", "d": "minecraft:diamond", "c": "copper_plate", "r": "minecraft:redstone", "t": "titanium_rod"})
shaped("drill_head", ["ptp", "dtd", " d "], {"p": "titanium_plate", "t": "titanium_block", "d": "minecraft:diamond"}); shaped("solar_wing", ["sss", "tct"], {"s": "solar_panel", "t": "titanium_rod", "c": "cable"})
shaped("gold_from_coins", ["cc", "cc"], {"c": "ancient_coin"}, 1, "minecraft:gold_ingot")

# ====================================================================== сборочный стол
a = canvas(STEEL, 0); bevel(a, 0, 0, 15, 15, STEEL, 4); rect(a, 1, 1, 14, 14, rgb("16365c"))
for k in range(1, 15, 3): rect(a, 1, k, 14, k, rgb("24508a")); rect(a, k, 1, k, 14, rgb("24508a"))
for y, (x0, x1) in enumerate([(7, 8), (6, 9), (6, 9), (6, 9), (6, 9), (6, 9), (5, 10), (4, 11), (4, 11)], 3): a[y, x0] = a[y, x1] = rgb("c0fbff")
rect(a, 7, 3, 8, 3, rgb("c0fbff")); rect(a, 6, 12, 9, 12, rgb("f0a830")); save("block", "assembly_table_top", a)
a = machine(); bevel(a, 3, 3, 12, 7, STEEL, 1); rect(a, 6, 4, 9, 4, c_(STEEL, 5)); bevel(a, 3, 8, 12, 11, STEEL, 1); rect(a, 6, 9, 9, 9, c_(STEEL, 5)); save("block", "assembly_table_front", a)
a = frame(OR); rect(a, 3, 3, 12, 12, c_(OR, 2)); hazard(a, 6, 9, 3, 12); save("block", "assembly_arm", a)
al6 = lambda t, uv=None: {f: {"texture": t, **({"uv": uv} if uv else {})} for f in S4+("up", "down")}
boxmodel("assembly_table", [el([1, 0, 1], [15, 11, 15], {**{f: {"texture": "#side", "uv": [1, 5, 15, 16]} for f in ("south", "east", "west")}, "north": {"texture": "#front", "uv": [1, 2, 15, 13]}, "down": {"texture": "#bottom", "cullface": "down"}}),
    el([0, 11, 0], [16, 14, 16], {**{f: {"texture": "#hull", "uv": [0, 0, 16, 3], "cullface": f} for f in S4}, "up": {"texture": "#top"}, "down": {"texture": "#hull"}}),
    el([12, 14, 12], [15, 24, 15], al6("#arm", [6, 0, 9, 10])), el([4, 21, 12.5], [12, 23.5, 14.5], al6("#arm", [0, 6, 8, 8])), el([4, 18, 12.5], [6, 21, 14.5], al6("#hull", [2, 2, 4, 5])), el([4.5, 16, 13], [5.5, 18, 14], al6("#lens", [6, 6, 8, 8]))],
    {"side": "machine_side", "front": "assembly_table_front", "top": "assembly_table_top", "bottom": "machine_bottom", "hull": "hull_plating", "arm": "assembly_arm", "lens": "glowing_pillar_top", "particle": "hull_plating"})
state("assembly_table", {f"facing={f}": {"model": i("block/assembly_table"), "y": y} for f, y in rots}); item_block("assembly_table"); lt("assembly_table", {"type": "minecraft:item", "name": i("assembly_table")}); more(T_+"mineable/pickaxe.json", ["assembly_table"])
shaped("assembly_table", ["ptp", "cfc", "hbh"], {"p": "titanium_plate", "t": "minecraft:crafting_table", "c": "copper_plate", "f": "machine_frame", "h": "hull_plating", "b": "minecraft:redstone_block"})

# ====================================================================== марсоходы: модель и текстура из одного описания
import random as _r
W_T = 256
def wheels(xs, zs, r, w):
    out = []
    for x in xs:
        for z in zs:
            x0 = x-(w if x < 0 else 0)
            for q in (0, 1): out.append((f"wheel{len(out)}", (x0+w/2, r, z), (math.pi/4*q, 0, 0), [("wheel" if not q else "tread", x0+q*.25, r-r*.92, z-r*.92, w-q*.5, r*1.84, r*1.84)]))
    return out
def strut(x, y, z, l, side): return ("dark", x, y, z-l/2, 1, 1, l)
ROVERS = {
"rover_spark": wheels((-6, 6), (-6, 0, 6), 2.5, 2) + [("body", (0, 0, 0), (0, 0, 0), [("gold", -5, 4, -6, 10, 4, 12), ("solar", -6, 8, -7, 12, 1, 14), ("dark", -6, 3, -6, 1, 1, 12), ("dark", 5, 3, -6, 1, 1, 12), ("lens", -3, 5, -7, 2, 2, 1), ("lens", 1, 5, -7, 2, 2, 1)]), ("mast", (4, 9, 5), (0, 0, 0), [("dark", 3.5, 9, 4.5, 1, 9, 1), ("orange", 2.5, 17, 3.5, 3, 2, 3)])],
"rover_twin": wheels((-9, 9), (-9, 0, 9), 3.5, 3) + [("body", (0, 0, 0), (0, 0, 0), [("gold", -6, 6, -7, 12, 6, 14), ("solar", -7, 12, -8, 14, 1, 17), ("dark", -8, 6, -9, 1, 2, 18), ("dark", 7, 6, -9, 1, 2, 18), ("white", -4, 7, -8, 8, 4, 1)]),
    ("wing_l", (-7, 12.5, 0), (0, 0, .16), [("solar", -18, 12, -7, 11, 1, 14)]), ("wing_r", (7, 12.5, 0), (0, 0, -.16), [("solar", 7, 12, -7, 11, 1, 14)]), ("tail", (0, 12.5, 9), (-.16, 0, 0), [("solar", -5, 12, 9, 10, 1, 9)]),
    ("mast", (0, 13, -6), (0, 0, 0), [("white", -1, 13, -7, 2, 11, 2), ("white", -4, 24, -8, 8, 3, 4), ("lens", -3.5, 24.5, -9, 2, 2, 1), ("lens", 1.5, 24.5, -9, 2, 2, 1)]), ("dish", (5, 13, 4), (-.5, .6, 0), [("dark", 4.5, 13, 3.5, 1, 4, 1), ("white", 2.5, 17, 1.5, 5, 1, 5)])],
"rover_atlas": wheels((-10, 10), (-12, 0, 12), 4.5, 4) + [("body", (0, 0, 0), (0, 0, 0), [("white", -8, 8, -11, 16, 8, 22), ("dark", -9, 7, -13, 2, 3, 26), ("dark", 7, 7, -13, 2, 3, 26), ("orange", -8.2, 11, -9, 16.4, 2, 18), ("white", -7, 16, -4, 9, 3, 11)]), ("rtg", (0, 14, 11), (.45, 0, 0), [("rtg", -4, 13, 11, 8, 7, 9)]),
    ("mast", (-5, 16, -8), (0, 0, 0), [("dark", -6, 16, -9, 2, 9, 2), ("white", -9, 25, -11, 8, 5, 5), ("lens", -7, 26, -12, 4, 3, 1)]), ("arm", (4, 13, -11), (.35, 0, 0), [("dark", 3, 12, -20, 2, 2, 9), ("orange", 1.5, 10, -24, 5, 5, 4)]), ("drill", (4, 12.5, -24), (.35, 0, 0), [("drill", 2.5, 11, -29, 3, 3, 5), ("drill", 3.2, 11.7, -32, 1.6, 1.6, 3)])],
"rover_nomad": wheels((-14, 14), (-17, 0, 17), 5.5, 5) + [("body", (0, 0, 0), (0, 0, 0), [("white", -12, 8, -20, 24, 5, 40), ("dark", -13, 7, -21, 3, 3, 42), ("dark", 10, 7, -21, 3, 3, 42), ("orange", -12.2, 10, -20.2, 24.4, 2, 8), ("seat", -5, 13, -3, 10, 2, 9), ("seat", -5, 15, 5, 10, 11, 2), ("dark", -10, 13, -14, 20, 5, 4), ("lens", -9, 9, -21, 4, 3, 1), ("lens", 5, 9, -21, 4, 3, 1), ("white", -11, 13, 8, 22, 9, 11), ("tank", -10, 22, 9, 6, 6, 9), ("tank", 4, 22, 9, 6, 6, 9)]),
    ("cage", (0, 0, 0), (0, 0, 0), [("orange", -11, 18, -13, 1, 20, 1), ("orange", 10, 18, -13, 1, 20, 1), ("orange", -11, 22, 7, 1, 16, 1), ("orange", 10, 22, 7, 1, 16, 1), ("solar", -11, 38, -13, 22, 1, 21)]), ("mast", (9, 22, 17), (0, 0, 0), [("dark", 8.5, 22, 16.5, 1, 15, 1), ("orange", 8, 37, 16, 2, 2, 2)])],
# «Саламандра»: вольфрамовый корпус на плитке, закрытая кабина на двоих, сзади радиаторы
"rover_salamander": wheels((-14, 14), (-16, 0, 16), 5.5, 5) + [("body", (0, 0, 0), (0, 0, 0), [("tile", -12, 5, -20, 24, 4, 40), ("tung", -14, 9, -19, 28, 5, 39), ("ember", -14.2, 11, -16, 28.4, 1, 33), ("tung", -10, 7, -23, 20, 6, 4), ("lamp", -9, 9, -24, 4, 3, 1), ("lamp", 5, 9, -24, 4, 3, 1), ("tung", -11, 14, 11, 22, 9, 9),
    ("seat", -5, 14, -11, 10, 2, 8), ("seat", -5, 16, -3, 10, 9, 2), ("seat", -5, 14, 1, 10, 2, 8), ("tile", -9, 14, -16, 18, 5, 4)]),
    ("cabin", (0, 0, 0), (0, 0, 0), [("tung", -11, 36, -14, 22, 2, 25), ("tung", -11, 14, -14, 1.5, 22, 1.5), ("tung", 9.5, 14, -14, 1.5, 22, 1.5), ("tung", -11, 14, 9.5, 1.5, 22, 1.5), ("tung", 9.5, 14, 9.5, 1.5, 22, 1.5), ("glass", -9.5, 14, -13.6, 19, 22, .8), ("glass", -10.6, 14, -12.5, .8, 22, 22), ("glass", 9.8, 14, -12.5, .8, 22, 22), ("ember", -8, 38, -10, 16, 1, 2)]),
    ("fin_l", (-8, 23, 15), (0, 0, .28), [("rtg", -9, 23, 11, 2, 11, 8)]), ("fin_r", (8, 23, 15), (0, 0, -.28), [("rtg", 7, 23, 11, 2, 11, 8)]), ("mast", (0, 23, 18), (0, 0, 0), [("dark", -.5, 23, 17.5, 1, 18, 1), ("ember", -1, 41, 17, 2, 2, 2)])],
# «Наутилус»: подлодка с прозрачным носом, балластными цистернами, рулями и рукой для конкреций
"rover_nautilus": [("body", (0, 14, 0), (0, 0, 0), [("subw", -10, 6, -8, 20, 20, 24), ("subw", -8, 4, -6, 16, 2, 20), ("subw", -8, 26, -4, 16, 2, 18), ("orange", -10.3, 14, -8, 20.6, 3, 24), ("subw", -7, 8, 16, 14, 15, 8), ("dark", -4, 11, 24, 8, 9, 3), ("dark", -10.6, 6, -9, 21.2, 20, 1.6),
    ("tank", -14, 4, -8, 5, 6, 26), ("tank", 9, 4, -8, 5, 6, 26), ("dark", -9, 2, -12, 2, 2, 28), ("dark", 7, 2, -12, 2, 2, 28), ("lamp", -13, 10, -10, 4, 3, 2), ("lamp", 9, 10, -10, 4, 3, 2), ("lamp", -2, 26, -6, 4, 2, 2), ("seat", -8, 6.5, -16, 16, 1.5, 7), ("subw", -4, 28, 2, 8, 6, 9), ("dark", -4.6, 34, 1.4, 9.2, 1.2, 10.2)]),
    ("cabin", (0, 14, -8), (0, 0, 0), [("glass", -9, 7, -18, 18, 18, 10), ("glass", -6, 10, -21, 12, 12, 3)]), ("fin_l", (-10, 15, 14), (0, 0, 0), [("orange", -20, 14, 11, 10, 1.4, 7)]), ("fin_r", (10, 15, 14), (0, 0, 0), [("orange", 10, 14, 11, 10, 1.4, 7)]), ("tail", (0, 22, 20), (0, 0, 0), [("orange", -.7, 22, 17, 1.4, 11, 8)]),
    ("prop", (0, 15.5, 28), (0, 0, 0), [("dark", -1.5, 14, 27, 3, 3, 3), ("gold", -8, 14.5, 28, 16, 2, 1), ("gold", -1, 7.5, 28, 2, 16, 1)]), ("arm", (6, 5, -12), (.25, 0, 0), [("dark", 5, 4, -22, 2, 2, 11), ("orange", 4, 3, -26, 4, 4, 4)]), ("mast", (0, 35, 6), (0, 0, 0), [("dark", -.5, 35, 5.5, 1, 7, 1), ("lens", -1.5, 41, 4, 3, 2, 3)])],
}
ptab = {"subw": ["6c8490", "94acb8", "bcd0d8", "dcecf0", "ffffff"], "gold": ["7a4414", "b06c1c", "dc9a30", "f6c85c", "ffeca0"], "white": ["8b8994", "aeadb5", "cfd0d8", "e8e8ee", "ffffff"], "dark": ["1d1a24", "2b2834", "3b3846", "504d5b", "6a6875"], "orange": ["5a1f24", "8e3524", "c2562a", "e8853a", "f8b456"], "wheel": ["15131a", "24212c", "3b3846", "6a6875", "aeadb5"], "tread": ["15131a", "24212c", "302d3a", "504d5b", "6a6875"], "seat": ["3a2018", "54301f", "74462c", "94603c", "b48054"], "rtg": ["1d1a24", "2b2834", "504d5b", "8b8994", "aeadb5"], "tank": ["2a6c98", "3c9ccc", "7cd4f0", "dcf6ff", "ffffff"], "drill": ["504d5b", "8b8994", "c8a040", "f8d860", "fff6c0"], "tung": ["2c343c", "465260", "66737f", "8c9ca8", "c4d0d8"], "tile": ["15161a", "22242a", "32353d", "484c56", "646a76"], "ember": ["a03410", "e06818", "ffa038", "ffd070", "fff4c0"], "lamp": ["8c5a20", "f0b050", "ffe08c", "fff4c8", "ffffff"], "glass": ["3c4650", "5e6c78", "8c9ca8", "c8ecf8", "ffffff"]}
def face(mat, w, h, side, rr):
    w, h = max(1, w), max(1, h); f = np.zeros((h, w, 3)); p = ptab.get(mat, ptab["dark"]); sh = {"up": 1, "down": -1, "front": 0, "back": 0, "left": 0, "right": 0}[side]
    for y in range(h):
        for x in range(w):
            k = 2+sh
            if mat == "gold": k = 2+(rr.random() < .34)-(rr.random() < .3)+sh*(rr.random() < .6)
            elif y == 0 or x == 0: k += 1
            elif y == h-1 or x == w-1: k -= 1
            f[y, x] = c_(p, k)
    if mat == "solar":
        for y in range(h):
            for x in range(w): f[y, x] = rgb("aeadb5" if side != "up" else "1c3a78" if (x % 4 and y % 4) else "0f1c3c")
            if side == "up":
                for x in range(w):
                    if x % 4 == 1 and y % 4: f[y, x] = rgb("3c74c8")
                    if x % 4 == 2 and y % 4 == 1: f[y, x] = rgb("8cc4f8")
    if mat == "lens": f[:] = rgb("1d1a24"); 
    if mat == "lens" and side == "front": f[:] = rgb("2a8cc0"); f[0, 0] = rgb("c0fbff"); f[-1, -1] = rgb("16365c")
    if mat in ("wheel", "tread") and side in ("up", "down", "front", "back"):
        for y in range(h): f[y] = c_(p, 3 if y % 2 else 1)
    if mat == "wheel" and side in ("left", "right") and w > 3: f[1:-1, 1:-1] = c_(p, 1); f[h//2-1:h//2+1, 1:-1] = c_(p, 3); f[1:-1, w//2-1:w//2+1] = c_(p, 3); f[h//2-1:h//2+1, w//2-1:w//2+1] = rgb("e8853a")
    if mat == "rtg" and side != "front": f[:, ::2] = c_(p, 1)
    if mat == "white" and w > 6 and h > 3: f[1, 1] = f[1, -2] = f[-2, 1] = f[-2, -2] = rgb("6a6875"); f[:, w//2] *= .9
    if mat == "white" and w > 14 and h >= 5 and side in ("left", "right"): f[h-2, 3:9] = rgb("3c74c8"); f[h-3, 3:6] = rgb("c2562a")
    if mat == "drill":
        for y in range(h):
            for x in range(w): f[y, x] = c_(p, (x+y) % 3+1)
    if mat == "subw" and w > 6 and h > 5: f[1, 1] = f[1, -2] = f[-2, 1] = f[-2, -2] = c_(p, 0); f[:, w//2] *= .9
    if mat == "tung" and w > 9 and h > 3: f[1, 1] = f[1, -2] = f[-2, 1] = f[-2, -2] = c_(p, 0); f[:, w//3] *= .86; f[:, 2*w//3] *= .86
    if mat == "tile":
        for y in range(h):
            for x in range(w): f[y, x] = c_(p, 0 if x % 4 == 0 or y % 4 == 0 else 2 if (x//4+y//4) % 2 else 3)
    if mat == "tank" and side in ("left", "right", "up") and w > 5: f[:, 1] = rgb("f0a830"); f[:, -2] = rgb("f0a830")
    return f
java = ['package dev.holyalt.pocketsun.client.mars;', '', 'import net.minecraft.client.model.geom.PartPose;', 'import net.minecraft.client.model.geom.builders.CubeListBuilder;', 'import net.minecraft.client.model.geom.builders.LayerDefinition;', 'import net.minecraft.client.model.geom.builders.MeshDefinition;', 'import net.minecraft.client.model.geom.builders.PartDefinition;', '', '/** Создано tools/gen_more.py: модели и текстуры марсоходов описаны там. */', 'final class RoverShapes {']
F_ = lambda v: ("%.3f" % v).rstrip("0").rstrip(".")+"f"
GEOM = {}
for name, parts_ in ROVERS.items():
    rr = _r.Random(name); tex_ = np.zeros((W_T, W_T, 4), "uint8"); keys = {}
    dims = lambda c: (max(1, round(c[4])), max(1, round(c[5])), max(1, round(c[6])))
    for _, _, _, cs in parts_:
        for c in cs: keys.setdefault((c[0],)+dims(c), None)
    x = y = row = 0
    for k in sorted(keys, key=lambda k: -(k[2]+k[3])):
        _, w, h, d = k; nw, nh = 2*(w+d), h+d
        if x+nw > W_T: x = 0; y += row; row = 0
        assert y+nh <= W_T, (name, k, y+nh); keys[k] = (x, y); row = max(row, nh)
        for nm, u, v_, fw, fh in (("up", x+d, y, w, d), ("down", x+d+w, y, w, d), ("right", x, y+d, d, h), ("front", x+d, y+d, w, h), ("left", x+d+w, y+d, d, h), ("back", x+2*d+w, y+d, w, h)):
            tex_[v_:v_+fh, u:u+fw, :3] = np.clip(face(k[0], fw, fh, nm, rr), 0, 255); tex_[v_:v_+fh, u:u+fw, 3] = 255
            # стекло: рамка и пара косых бликов, остальное прозрачно
            if k[0] == "glass":
                for yy in range(fh):
                    for xx in range(fw): tex_[v_+yy, u+xx, 3] = 255 if fw > 3 and fh > 3 and (yy in (0, fh-1) or xx in (0, fw-1) or (xx+yy) % 17 == 5 and 3 < yy < fh-6) else 0
        x += nw
    os.makedirs(A+"textures/entity", exist_ok=True); Image.fromarray(tex_).save(A+f"textures/entity/{name}.png")
    old = tex_.astype(float); n_ = np.kron(np.random.default_rng(3).random((W_T//2, W_T//2)), np.ones((2, 2))); k_ = np.where(n_ > .72, .8, np.where(n_ > .35, .5, .28))[..., None]
    old[..., :3] = (old[..., :3]*.72)*(1-k_)+rgb("c07044")*k_; Image.fromarray(np.clip(old, 0, 255).astype("uint8")).save(A+f"textures/entity/{name}_old.png")
    java += ['', f'    static LayerDefinition {name[6:]}() {{', '        MeshDefinition mesh = new MeshDefinition();', '        PartDefinition root = mesh.getRoot();']; GEOM[name] = []
    for pn, pv, rot_, cs in parts_:
        s_ = 'CubeListBuilder.create()'
        for c in cs:
            u, v_ = keys[(c[0],)+dims(c)]; w, h, d = dims(c); gx, gy, gz = (c[4]-w)/2, (c[5]-h)/2, (c[6]-d)/2
            # точный размер куба достигается деформацией, развёртка остаётся целой
            bx, by, bz = c[1]+gx-pv[0], -(c[2]+gy+h-pv[1]), c[3]+gz-pv[2]
            s_ += f'\n                .texOffs({u}, {v_}).addBox({F_(bx)}, {F_(by)}, {F_(bz)}, {w}, {h}, {d}, new net.minecraft.client.model.geom.builders.CubeDeformation({F_(gx)}, {F_(gy)}, {F_(gz)}))'
            GEOM[name].append((pv, rot_, c, (u, v_, w, h, d)))
        java.append(f'        root.addOrReplaceChild("{pn}", {s_},\n                PartPose.offsetAndRotation({F_(pv[0])}, {F_(24-pv[1])}, {F_(pv[2])}, {F_(rot_[0])}, {F_(rot_[1])}, {F_(rot_[2])}));')
    java += [f'        return LayerDefinition.create(mesh, {W_T}, {W_T});', '    }']
open("src/main/java/dev/holyalt/pocketsun/client/mars/RoverShapes.java", "w").write("\n".join(java)+"\n}\n")

# ====================================================================== добыча, генерация, достижения
def record(n): return e("earth_record", 1, fns=[{"function": "minecraft:set_components", "components": {i("record"): n}}])
parts_l = [e("rover_wheel", 8, 1, 3), e("titanium_plate", 8, 2, 6), e("copper_plate", 7, 2, 6), e("rover_battery", 4), e("cable", 6, 2, 8), e("minecraft:redstone", 6, 3, 9), e("titanium_rod", 5, 1, 4), e("camera_mast", 2), e("rover_chassis", 2), e("minecraft:gold_ingot", 4, 1, 3), e("fuel_cell", 3, 1, 2)]
finds = [e("ancient_coin", 14, 1, 3), e("clay_doll", 7), e("sun_idol", 4), e("data_crystal", 4), e("star_shard", 3), e("aurorite_crystal", 6, 1, 3), e("martian_tablet", 2, fns=[{"function": "minecraft:set_components", "components": {i("tablet"): 2}}]), e("titanium_ingot", 5, 1, 3), e("minecraft:diamond", 1)]
for k, n in enumerate(list(ROVERS)[:5]): chest("derelict_"+n[6:], [{"rolls": 1, "entries": [record(2*k+1)]}, {"rolls": 1, "entries": [record(2*k+2)]}, {"rolls": 1, "entries": [{"type": "minecraft:empty", "weight": 3}, {**record(1+(2*k+3) % 8), "weight": 2}]}, {"rolls": {"type": "minecraft:uniform", "min": 3, "max": 6}, "entries": parts_l}, {"rolls": 1, "entries": [e("data_crystal"), {"type": "minecraft:empty", "weight": 1}]}])
dump(D+"loot_table/gameplay/rover_finds.json", {"type": "minecraft:gift", "pools": [{"rolls": 1, "entries": finds}]})
for n in ("ancient_dome", "ancient_greenhouse", "ancient_quarters", "ancient_lab", "ancient_reactor", "ancient_vault"):
    p_ = D+f"loot_table/chests/{n}.json"; o = json.load(open(p_)); o["pools"].append({"rolls": {"type": "minecraft:uniform", "min": 1, "max": 3}, "entries": finds[:4]}); dump(p_, o)
chest("ancient_garden", [{"rolls": {"type": "minecraft:uniform", "min": 2, "max": 4}, "entries": finds[:6]}, one("oxyfruit", 1, 2, 4)])
for n, ch in (("ancient_garden", 120), ("derelict_rover", 46)): dump(D+f"worldgen/configured_feature/{n}.json", {"type": i(n), "config": {}}); pf(n, n, surf(ch))
import glob as _g
for f_ in _g.glob(D+"worldgen/biome/*.json"):
    o = json.load(open(f_)); n = os.path.basename(f_)[:-5]; o["features"][6] += [i("ore_"+k) for k in ("coal", "gold", "lapis", "emerald", "quartz")]
    if not n.endswith("caves"):
        if n in ("rust_plains", "salt_flats", "table_mountains", "dune_sea"): o["features"][3].append(i("ancient_garden"))
        o["features"][3].append(i("derelict_rover"))
    dump(f_, o)
adv("earth_voice", "landing", "earth_record", has("earth_record")); adv("old_garden", "not_first", "oxyfruit", has("oxyfruit")); adv("assembly", "plates", "assembly_table", has("assembly_table")); adv("own_rover", "assembly", "rover_chassis", code, "challenge")
crash = json.load(open(D+"loot_table/chests/crash_site.json")); dump(D+"loot_table/chests/crash_site.json", crash)
print("more ok")
