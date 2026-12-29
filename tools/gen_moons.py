"""3.1.0: Фобос, Деймос, пульт управления, уровни снаряжения."""
import os
# ранние генераторы обходят все биомы, а у спутников нет ни мобов, ни погоды
for n in ("phobos", "deimos"):
    if os.path.exists(f"src/main/resources/data/pocketsun/worldgen/biome/{n}_plains.json"): os.remove(f"src/main/resources/data/pocketsun/worldgen/biome/{n}_plains.json")
exec(open("tools/gen_terra.py").read())
GR = ["2e2d30", "424145", "57565a", "6c6a6d", "838083", "9c9897", "b6b1ad"]; TAN = ["3a2f28", "54463a", "6e5d4c", "8a7660", "a69078", "c2ae92", "dccbb0"]
SL = ["17161c", "23222b", "31303b", "42414e", "565564"]; CH = ["2b2624", "3f3834", "564d47", "6f655c"]
def pits(a, seed, n, lo, hi):
    r = _r.Random(seed)
    for _ in range(n):
        x, y, q = r.randrange(16), r.randrange(16), r.choice((1, 1, 2))
        for dy in range(-q, q+1):
            for dx in range(-q, q+1):
                if abs(dx)+abs(dy) <= q: a[(y+dy) % 16, (x+dx) % 16] = a[(y+dy) % 16, (x+dx) % 16]*(lo if dx+dy <= 0 else hi)
    return a
rk = {"phobos_stone": crack(soft(GR[1:5], 901, .15, .9), 902, "2e2d30", "9c9897", 7), "phobos_regolith": pits(soft(GR[3:], 905, 0, .8), 906, 6, .80, 1.10),
      "deimos_stone": crack(soft(TAN[1:5], 911, .25, .9), 912, "3a2f28", "c2ae92", 6), "deimos_regolith": pits(soft(TAN[3:], 915, 0, .7), 916, 4, .88, 1.06),
      "deimos_slate": soft(SL, 921, .55, 1.0), "deimos_chondrite": soft(CH, 925, 0, .9)}
r = _r.Random(927)
for _ in range(11):                                             # хондры: круглые капельки застывшей породы
    x, y = r.randrange(16), r.randrange(16); t_ = r.choice(("c8b49c", "a88a6c", "8c9ca8"))
    for dx, dy, k in ((0, 0, 1.0), (1, 0, .82), (0, 1, .82), (1, 1, .62)): rk["deimos_chondrite"][(y+dy) % 16, (x+dx) % 16] = rgb(t_)*k
for n, a in rk.items(): new[n] = grain(a, 930, .04); save("block", n, new[n])
PHB = ["f0eeea", "b4b0ac", "6a676a"]                            # серо-каменный фобосит с холодным блеском
ores = {"phobosite_ore": (["ffffff", "c4c6cc", "8a8c96"], "gem", "phobos_stone"), "phobos_titanium_ore": (["f2ffff", "93b6d0", "3f5078"], "lump", "phobos_stone"), "deimos_gold_ore": (["fff6b0", "f8c83c", "b07818"], "lump", "deimos_stone"),
        "deimos_diamond_ore": (["ffffff", "6cecea", "1f9ca8"], "gem", "deimos_stone"), "deimos_titanium_ore": (["f2ffff", "93b6d0", "3f5078"], "lump", "deimos_stone"), "deimos_helium_ore": (["f4e8ff", "a57cff", "5a34b8"], "gem", "deimos_stone"),
        "deimos_crystal_ore": (["fff0ff", "ff8cd8", "a83c9c"], "gem", "deimos_slate")}
for n, (p, s_, b_) in ores.items(): save("block", n, ore3(p, s_, b_))
PH = ["343338", "4a494f", "63626a", "7e7d86", "9c9ba4", "bcbbc4", "dcdce4"]; CR = ["4c1c50", "7c2c78", "a83c9c", "e060c4", "ff9ce0", "ffe4fa"]
a = canvas(PH, 3); bevel(a, 0, 0, 15, 15, PH, 4); bevel(a, 3, 3, 12, 12, PH, 3); [a.__setitem__((y, x), c_(PH, 6)) for x, y in ((2, 2), (13, 2), (2, 13), (13, 13))]; save("block", "phobosite_block", grain(a, 941, .05))
a = canvas(PH, 3); bevel(a, 0, 0, 15, 7, PH, 3); bevel(a, 0, 8, 15, 15, PH, 3); rect(a, 7, 1, 7, 6, c_(PH, 2)); rect(a, 3, 9, 3, 14, c_(PH, 2)); rect(a, 11, 9, 11, 14, c_(PH, 2)); [a.__setitem__((y, x), c_(PH, 5)) for x, y in ((2, 2), (13, 2), (5, 10), (13, 10))]; save("block", "phobosite_plating", grain(a, 943, .05))
a = np.zeros((16, 16, 3))
for y in range(16):
    for x in range(16):
        q = (x*3+y*5) % 16+4*math.sin(x*.7)*math.cos(y*.6); a[y, x] = c_(CR, int(1+(q % 9)/9*3.9))
bevel(a, 0, 0, 15, 15, CR, 3, False)
for x, y in ((4, 4), (10, 6), (6, 11), (12, 12)): a[y, x] = rgb("ffffff"); a[y, (x+1) % 16] = c_(CR, 5)
save("block", "deimos_crystal_block", a)
allb = [*rk, *ores, "phobosite_block", "phobosite_plating", "deimos_crystal_block"]
for n in allb: model(n, "cube_all", {"all": n}); both(n)
for n in ("phobos_regolith", "deimos_regolith"): dump(A+f"blockstates/{n}.json", {"variants": {"": [{"model": i("block/"+n), "y": y} for y in (0, 90, 180, 270)]}})
pulse("deimos_crystal_ore", .75, t=9); pulse("deimos_helium_ore", .8, t=11); pulse("deimos_crystal_block", .82, t=8)
# пульт: экран с картой, под ним кнопки
a = machine(False); rect(a, 1, 1, 14, 10, c_(STEEL, 0)); rect(a, 2, 2, 13, 9, rgb("0a1024"))
for x, y, c in ((3, 3, "8c9cc0"), (12, 3, "c8d4f0"), (4, 8, "6c7ca0"), (11, 8, "8c9cc0"), (9, 2, "6c7ca0")): a[y, x] = rgb(c)
for k in range(14): a[int(round(5.5+2.6*math.sin(k*math.pi/7))), int(round(7.5+4.6*math.cos(k*math.pi/7)))] = rgb("3c5c9c")
rect(a, 7, 5, 8, 6, rgb("e8853a")); a[5, 7] = rgb("ffe08c"); a[4, 11] = rgb("7ce8ff"); a[7, 4] = rgb("ff8cd8")
for x, c in ((2, "ff5040"), (4, "ffa83c"), (6, "58ff8c"), (9, "7ce8ff"), (11, "7ce8ff"), (13, "f4f4ff")): rect(a, x, 12, x, 13, rgb(c))
save("block", "flight_console_front", a); dump(A+"models/block/flight_console.json", {"parent": "minecraft:block/orientable_with_bottom", "textures": {"front": i("block/flight_console_front"), "side": i("block/machine_side"), "top": i("block/machine_top"), "bottom": i("block/machine_bottom")}})
state("flight_console", {f"facing={f_}": {"model": i("block/flight_console"), **({"y": y} if y else {})} for f_, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}); item_block("flight_console"); pulse("flight_console_front", .8, t=7)
# --- предметы
PHI = ["2b2a2f", "47464d", "66656e", "8b8a93", "bab9c2"]; tint("raw_titanium", "raw_phobosite", PHI); tint("titanium_ingot", "phobosite_ingot", PHI); tint("titanium_plate", "phobosite_plate", PHI)
art("deimos_crystal", ["........w.......", ".......wLw......", ".......wLl......", "..w...wLLl......", ".wLw..wLlm......", ".wLl..wLlm..w...", ".wLlm.wLlm.wLw..", "..wLm.wLlm.wLl..", "..wLlmwLlmwLlm..", "...wLmwLlmwLm...", "...wLlLllmLlm...", "....wLllmmlm....", ".....mmmmmm....."], {"w": "ffe4fa", "L": "ff9ce0", "l": "e060c4", "m": "7c2c78"})
def head(src, name):                                            # рукоять остаётся титановой, меняется только голова
    a = np.array(Image.open(A+f"textures/item/{src}.png").convert("RGBA")).astype(float)[:16]; al = a[..., 3] > 0; out = np.zeros((16, 16, 3))
    for y, x in zip(*np.where(al)):
        r_, g_, b_ = a[y, x, :3]; cold = b_ > r_+6; l_ = (r_+g_+b_)/765
        out[y, x] = rgb(PHI[min(4, int(l_*5.2))]) if cold else a[y, x, :3]
    save("item", name, out, al.astype(float)); item_flat(name, "handheld")
for t_ in ("pickaxe", "axe", "shovel", "sword"): head("titanium_"+t_, "phobosite_"+t_)
# --- добыча, теги, рецепты
for n in (*rk, "phobosite_block", "phobosite_plating", "deimos_crystal_block"): lt(n, {"type": "minecraft:item", "name": i(n)})
drop("phobosite_ore", "raw_phobosite", 1, 2); drop("phobos_titanium_ore", "raw_titanium"); drop("deimos_titanium_ore", "raw_titanium"); drop("deimos_gold_ore", "minecraft:raw_gold", 1, 2); drop("deimos_diamond_ore", "minecraft:diamond"); drop("deimos_helium_ore", "helium_crystal"); drop("deimos_crystal_ore", "deimos_crystal", 1, 2)
soil_ = ["phobos_regolith", "deimos_regolith"]; more(TG+"mineable/pickaxe.json", [n for n in allb if n not in soil_]+["flight_console"]); more(TG+"mineable/shovel.json", soil_)
more(TG+"needs_iron_tool.json", ["phobos_titanium_ore", "deimos_titanium_ore", "deimos_gold_ore", "deimos_diamond_ore", "deimos_helium_ore"]); more(TG+"needs_diamond_tool.json", ["phobosite_ore", "deimos_crystal_ore", "phobosite_block", "phobosite_plating"])
for k in ("block", "item"): more(R+f"data/c/tags/{k}/ores.json", list(ores))
natural = [*rk, *ores]; more(D+"tags/block/mars_ground.json", natural); tag("block", "moon_ore_replaceables", ["phobos_stone", "phobos_regolith", "deimos_stone", "deimos_slate", "deimos_chondrite"])
tag("item", "tier_1", ["spacesuit_helmet", "spacesuit_chestplate", "spacesuit_leggings", "spacesuit_boots", "methane_cell", "fuel_cell"]); tag("item", "tier_2", [])
for t_ in ("pickaxes", "axes", "shovels", "swords"): more(R+f"data/minecraft/tags/item/{t_}.json", ["phobosite_"+t_[:-1]])
smelt("phobosite_ingot", "raw_phobosite", "phobosite_ingot", 1.5); PHO, PPL, STK = "phobosite_ingot", "phobosite_plate", "titanium_rod"
shaped("phobosite_block", ["PPP", "PPP", "PPP"], {"P": PHO}); shapeless("phobosite_from_block", ["phobosite_block"], PHO, 9); shaped("phobosite_plating", ["PP", "PP"], {"P": PPL}, 4)
shaped("deimos_crystal_block", ["CC", "CC"], {"C": "deimos_crystal"}); shapeless("deimos_crystal_from_block", ["deimos_crystal_block"], "deimos_crystal", 4)
shaped("phobosite_pickaxe", ["PPP", " S ", " S "], {"P": PHO, "S": STK}); shaped("phobosite_axe", ["PP", "PS", " S"], {"P": PHO, "S": STK}); shaped("phobosite_shovel", ["P", "S", "S"], {"P": PHO, "S": STK}); shaped("phobosite_sword", ["P", "P", "S"], {"P": PHO, "S": STK})
adv("phobos", "ready", "phobosite_ore", code, "goal"); adv("deimos", "phobos", "deimos_crystal", code, "goal"); adv("phobosite", "phobos", PHO, has(PHO))
# страж: амулет через раз, достижение за победу
o = json.load(open(D+"loot_table/entities/high_sentinel.json")); o["pools"][0]["conditions"] = [{"condition": "minecraft:random_chance", "chance": .5}]; dump(D+"loot_table/entities/high_sentinel.json", o)
o = json.load(open(D+"advancement/mars/guardian.json")); o["criteria"] = code; o.pop("requirements", None); dump(D+"advancement/mars/guardian.json", o)
# --- миры спутников
dt = json.load(open(D+"dimension_type/mars.json")); dt.update({"effects": i("moon"), "min_y": 0, "height": 192, "logical_height": 192, "ambient_light": .05}); dump(D+"dimension_type/moon.json", dt)
dump(D+"worldgen/noise/moon.json", {"firstOctave": -7, "amplitudes": [1, .7, .4, .2]})
def ore(n, block, size, count, lo, hi, disc=0.0):
    st_ = {"Name": block if ":" in block else i(block)}
    dump(D+f"worldgen/configured_feature/ore_{n}.json", {"type": "minecraft:ore", "config": {"size": size, "discard_chance_on_air_exposure": disc, "targets": [{"target": {"predicate_type": "minecraft:tag_match", "tag": i("moon_ore_replaceables")}, "state": st_}]}}); pf("ore_"+n, "ore_"+n, under(count, lo, hi))
ore("phobosite", "phobosite_ore", 7, 11, 5, 85); ore("phobos_titanium", "phobos_titanium_ore", 6, 8, 5, 85); ore("phobos_ice", "mars_ice", 22, 5, 10, 85)
ore("deimos_slate", "deimos_slate", 56, 5, 5, 90); ore("deimos_chondrite", "deimos_chondrite", 48, 6, 5, 95); ore("deimos_gold", "deimos_gold_ore", 8, 8, 5, 80); ore("deimos_diamond", "deimos_diamond_ore", 5, 5, 5, 45); ore("deimos_titanium", "deimos_titanium_ore", 6, 8, 5, 85); ore("deimos_helium", "deimos_helium_ore", 5, 7, 5, 60); ore("deimos_crystal", "deimos_crystal_ore", 6, 7, 5, 70)
dump(D+"worldgen/configured_feature/moon_boulder.json", {"type": i("moon_boulder"), "config": {}}); pf("moon_boulder", "moon_boulder", surf(4))
bed = cond({"type": "minecraft:vertical_gradient", "random_name": "minecraft:bedrock_floor", "true_at_and_below": {"above_bottom": 0}, "false_at_and_above": {"above_bottom": 5}}, put("minecraft:bedrock")); pre = {"type": "minecraft:above_preliminary_surface"}
faces = {"phobos": seq(bed, cond(pre, cond(floor(1, True), seq(cond(nt("surface_mix", .34), put("phobos_stone")), put("phobos_regolith")))), put("phobos_stone")),
         "deimos": seq(bed, cond(pre, seq(cond(nt("surface_mix", .40), cond(floor(1, True), put("deimos_chondrite"))), cond(floor(3, True), put("deimos_regolith")))), cond(nt("strata", .28), put("deimos_slate")), put("deimos_stone"))}
steps = {"phobos": ["ore_phobosite", "ore_phobos_titanium", "ore_phobos_ice"], "deimos": ["ore_deimos_slate", "ore_deimos_chondrite", "ore_deimos_gold", "ore_deimos_diamond", "ore_deimos_titanium", "ore_deimos_helium", "ore_deimos_crystal"]}
for n in ("phobos", "deimos"):
    H_ = dfile("../moon/"+n, flat2({"type": i("moon_relief"), "noise": i("moon"), "phobos": n == "phobos"})).replace("mars/../", "")
    dep = add(df("y_clamped_gradient", from_y=0, to_y=192, from_value=.6, to_value=-.6), H_)
    tun_ = mul(6.0, add(mx(ab(noise("tunnel_a", 1.3, 2.0)), ab(noise("tunnel_b", 1.3, 2.0))), -.040))
    fin = add(mn(mul(5.0, dep), tun_), df("y_clamped_gradient", from_y=0, to_y=12, from_value=1.2, to_value=0.0))
    dump(D+f"worldgen/noise_settings/{n}.json", {"sea_level": 0, "disable_mob_generation": True, "aquifers_enabled": False, "ore_veins_enabled": False, "legacy_random_source": False, "default_block": {"Name": i(n+"_stone")}, "default_fluid": {"Name": "minecraft:air"}, "noise": {"min_y": 0, "height": 192, "size_horizontal": 1, "size_vertical": 2},
        "noise_router": {**{k: 0.0 for k in ("barrier", "fluid_level_floodedness", "fluid_level_spread", "lava", "temperature", "vegetation", "continents", "erosion", "ridges", "vein_toggle", "vein_ridged", "vein_gap")}, "depth": dep, "initial_density_without_jaggedness": mul(8.0, dep), "final_density": df("squeeze", argument=mul(.64, df("interpolated", argument=df("blend_density", argument=fin))))}, "spawn_target": [], "surface_rule": faces[n]})
    ft = [[] for _ in range(11)]; ft[2] = [i("moon_boulder")]; ft[6] = [i(x) for x in steps[n]]
    dump(BIO+n+"_plains.json", {"has_precipitation": False, "temperature": .5, "downfall": 0.0, "effects": {"fog_color": 0, "sky_color": 0, "water_color": int("3f7fc8", 16), "water_fog_color": int("0c2c50", 16), "music": {"sound": {"sound_id": i("music_moons")}, "min_delay": 1500, "max_delay": 6000, "replace_current_music": True}}, "spawners": {}, "spawn_costs": {}, "carvers": {}, "features": ft})
    dump(D+f"dimension/{n}.json", {"type": i("moon"), "generator": {"type": "minecraft:noise", "settings": i(n), "biome_source": {"type": "minecraft:fixed", "biome": i(n+"_plains")}}})
print("moons ok")
