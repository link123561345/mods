"""5.1.0: пояс астероидов, Юпитер, живое железо, магнитный экран, терминал связи и маяк."""
import os
for n in ("belt_carbon", "belt_stone", "belt_metal", "belt_ice", "jupiter_clouds"):
    if os.path.exists(f"src/main/resources/data/pocketsun/worldgen/biome/{n}.json"): os.remove(f"src/main/resources/data/pocketsun/worldgen/biome/{n}.json")
exec(open("tools/gen_mercury.py").read()); R = "src/main/resources/"
# --- породы пояса
AC = ["15151a", "212228", "2e3038", "3d4049", "50545e"]; AS = ["3c342e", "564a40", "726455", "8e7e6b", "aa9a84"]; AM = ["3c4048", "585e68", "767d88", "969da8", "b8bec6", "dde2e8"]
save("block", "asteroid_carbon", grain(crack(pits(soft(AC, 6001, .1, .85), 6002, 8, .70, 1.14), 6003, "0b0b0f", "6a7080", 4), 6004, .03)); save("block", "asteroid_stone", grain(pits(soft(AS, 6005, .15, .85), 6006, 11, .72, 1.12), 6007, .03))
a = np.zeros((16, 16, 3)); r_ = np.random.default_rng(6011).random((16, 16))
for y in range(16):
    for x in range(16): k = 2+(1.2 if (x+2*y) % 8 < 2 else 0)+(1.2 if (2*x-y) % 8 < 2 else 0)-(1.3 if (x*3+y) % 16 < 2 else 0)+(r_[y, x]-.5)*1.0; a[y, x] = rgb(AM[int(np.clip(k, 0, 5))])
save("block", "asteroid_metal", grain(a, 6012, .02))
for n in ("asteroid_carbon", "asteroid_stone", "asteroid_metal"): new[n] = np.array(Image.open(A+f"textures/block/{n}.png").convert("RGB")).astype(float)
FO = {"platinum_ore": (["ffffff", "e4f0ea", "94b4ac"], "lump", "asteroid_metal"), "belt_nickel_ore": (["fff6d8", "d4c490", "8c7c50"], "lump", "asteroid_stone"), "belt_diamond_ore": (["ffffff", "8cf0f0", "2ca8b8"], "gem", "asteroid_carbon"), "living_iron_ore": (["f4ffff", "7ce8ff", "2878d8"], "gem", "core_iron")}
for n, (p, s_, b_) in FO.items(): save("block", n, ore3(p, s_, b_))
PL = ["6c8884", "94b0aa", "bcd4ce", "e0f0ea", "ffffff"]
a = canvas(PL, 2); bevel(a, 0, 0, 15, 15, PL, 3); bevel(a, 3, 3, 12, 12, PL, 2); bevel(a, 6, 6, 9, 9, PL, 4); save("block", "platinum_block", grain(a, 6021, .03))
FB = ["asteroid_carbon", "asteroid_stone", "asteroid_metal", *FO, "platinum_block"]
for n in FB: model(n, "cube_all", {"all": n}); state(n, {"": {"model": i("block/"+n)}}); item_block(n)
for n in ("asteroid_carbon", "asteroid_stone"): dump(A+f"blockstates/{n}.json", {"variants": {"": [{"model": i("block/"+n), "y": y} for y in (0, 90, 180, 270)]}})
pulse("living_iron_ore", .55, t=4)
# --- терминал: карта из узлов, соединённых линиями
a = machine(False); rect(a, 1, 2, 14, 12, rgb("0a1420")); rect(a, 2, 3, 13, 11, rgb("0e2234"))
for x, y in ((4, 9), (5, 8), (6, 7), (7, 6), (8, 5), (9, 5), (8, 7), (9, 8), (10, 9), (11, 9)): a[y, x] = rgb("2c7ca8")
for (x, y), c_n in zip(((3, 9), (7, 6), (10, 4), (12, 9)), ("ff9a48", "ffd070", "8ce0ff", "80f0a8")): a[y, x] = rgb(c_n); a[y-1, x] = rgb("d8f4ff")
rect(a, 3, 13, 5, 13, rgb("80f0a8")); rect(a, 7, 13, 8, 13, rgb("ffd070")); save("block", "relay_terminal_front", a)
dump(A+"models/block/relay_terminal.json", {"parent": "minecraft:block/orientable", "textures": {"front": i("block/relay_terminal_front"), "side": i("block/machine_side"), "top": i("block/machine_top")}})
state("relay_terminal", {f"facing={f}": {"model": i("block/relay_terminal"), "y": y} for f, y in rots}); item_block("relay_terminal")
# --- маяк: лампа в клетке на мачте
for nm, cols in (("beacon_lamp", ["241c1a", "38302c", "4c4440", "5c544e"]), ("beacon_lamp_on", ["e07818", "ffb040", "ffe08c", "ffffff"])):
    a = np.zeros((16, 16, 3)); r_ = np.random.default_rng(6031).random((16, 16))
    for y in range(16):
        for x in range(16): a[y, x] = rgb(cols[int(np.clip(3.6-np.hypot(x-7.5, y-7.5)*.42+(r_[y, x]-.5)*.8, 0, 3))])
    save("block", nm, a)
pulse("beacon_lamp_on", .6, t=5)
for nm, lamp in (("relay_beacon", "beacon_lamp"), ("relay_beacon_on", "beacon_lamp_on")):
    P_, Q_, L_ = fa("#metal"), fa("#dark"), fa("#lamp")
    boxmodel(nm, [el([3, 0, 3], [13, 2, 13], Q_), el([5, 2, 5], [11, 9, 11], L_), el([3, 9, 3], [13, 11, 13], P_), el([7.5, 11, 7.5], [8.5, 16, 8.5], Q_), el([5, 13, 7.6], [11, 14, 8.4], P_)]+[el([x, 2, z], [x+1, 9, z+1], P_) for x in (3, 12) for z in (3, 12)], {"metal": "rocket_plating", "dark": "machine_bottom", "lamp": lamp, "particle": "machine_bottom"})
state("relay_beacon", {f"lit={l}": {"model": i("block/relay_beacon"+("_on" if l == "true" else ""))} for l in ("false", "true")}); item_block("relay_beacon")
# --- предметы
tint("raw_titanium", "raw_platinum", PL); tint("titanium_ingot", "platinum_ingot", PL); smelt("platinum_ingot", "raw_platinum", "platinum_ingot", 2)
art("living_iron", ["................", ".......kk.......", "......kWck......", "..k..kccbk......", ".kWk.kcbbk.kk...", ".kcbkkcbbkkWck..", "..kbbkcbkkccbk..", "...kbbccbccbk...", "...kkcWWccbkk...", "..kccWWccbbbk...", ".kcckcccbbkbbk..", ".kbk.kcbbk.kbbk.", "..k..kcbbk..kck.", "......kbbk...k..", ".......kk.......", "................"], {"k": "0c1c38", "W": "f4ffff", "c": "7ce8ff", "b": "2878d8"})
art("magnetic_shield", ["................", "....kkkkkkkk....", "..kkpPPPPPPpkk..", ".kpPkkkkkkkkPpk.", ".kPkbbbccbbbkPk.", ".kPkbccWWccbkPk.", ".kPkbckrrkcbkPk.", ".kPkcWkrrkWckPk.", ".kPkcWkddkWckPk.", ".kPkbckddkcbkPk.", ".kPkbccWWccbkPk.", ".kpkkbbccbbkkpk.", "..kpPkkkkkkPpk..", "...kkpPPPPpkk...", ".....kkkkkk.....", "................"], {"k": "10222c", "p": "94b0aa", "P": "e0f0ea", "b": "184890", "c": "38a0e8", "W": "c8f8ff", "r": "e04838", "d": "3c60c8"})
# --- добыча и теги
for n in ("asteroid_carbon", "asteroid_stone", "asteroid_metal", "platinum_block", "relay_terminal", "relay_beacon"): lt(n, {"type": "minecraft:item", "name": i(n)})
for n, w, lo, hi in (("platinum_ore", "raw_platinum", 1, 2), ("belt_nickel_ore", "raw_nickel", 1, 3), ("belt_diamond_ore", "minecraft:diamond", 1, 2), ("living_iron_ore", "living_iron", 1, 1)): drop(n, w, lo, hi)
more(TG+"mineable/pickaxe.json", FB+["relay_terminal", "relay_beacon"])
for k in ("block", "item"): more(R+f"data/c/tags/{k}/ores.json", list(FO))
more(D+"tags/block/mars_ground.json", ["asteroid_carbon", "asteroid_stone", "asteroid_metal", "platinum_ore", "belt_nickel_ore", "belt_diamond_ore"]); tag("block", "belt_stone", ["asteroid_stone"]); tag("block", "belt_carbon", ["asteroid_carbon"]); tag("block", "belt_metal", ["asteroid_metal"])
more(D+"tags/block/needs_tier_4.json", ["asteroid_metal", "belt_nickel_ore", "belt_diamond_ore"]); more(D+"tags/block/needs_tier_5.json", ["platinum_ore", "platinum_block", "living_iron_ore"]); more(TG+"needs_diamond_tool.json", FB[2:])
# --- рецепты и достижения
shaped("platinum_block", ["PPP", "PPP", "PPP"], {"P": "platinum_ingot"}); shapeless("platinum_from_block", ["platinum_block"], "platinum_ingot", 9)
shaped("magnetic_shield", ["LPL", "PSP", "LPL"], {"L": "living_iron", "P": "platinum_ingot", "S": "superconductor"}); shaped("relay_terminal", ["PPP", "RFR", "PCP"], {"P": "titanium_plate", "R": "minecraft:redstone", "F": "machine_frame", "C": "copper_plate"})
adv("network", "breathe", "relay_terminal", code); adv("contract", "network", "ancient_coin", code); adv("trusted", "contract", "star_shard", code, "challenge"); adv("schedule", "cargo", "cargo_rocket", code)
adv("dawn_crack", "mercury", "chromium_ore", code); adv("core_storm", "core", "living_iron", code, "goal"); adv("belt", "rocket4", "asteroid_stone", code, "challenge"); adv("clean_flight", "belt", "asteroid_metal", code, "goal"); adv("shield", "belt", "magnetic_shield", code, "goal"); adv("jupiter", "shield", "magnesium_fuel_rod", code, "challenge")
# --- миры
for w_, amb in (("belt", .06), ("jupiter", .10)): dt = json.load(open(D+"dimension_type/mercury.json")); dt.update({"effects": i(w_), "ambient_light": amb}); dump(D+f"dimension_type/{w_}.json", dt)
dump(D+"worldgen/noise/belt.json", {"firstOctave": -5, "amplitudes": [1, .6, .35]})
ns = json.load(open(D+"worldgen/noise_settings/mercury.json")); zero = {k: 0.0 for k in ns["noise_router"]}; ns["noise"].update({"size_horizontal": 1, "size_vertical": 1}); ns["default_block"] = {"Name": i("asteroid_stone")}
bfn = lambda part: {"type": i("belt_relief"), "noise": i("belt"), "part": part}
ns["noise_router"] = {**zero, "continents": bfn("kind"), "final_density": df("interpolated", argument=bfn("rock"))}
ns["surface_rule"] = seq(cond(is_("belt_metal"), put("asteroid_metal")), cond(is_("belt_carbon"), put("asteroid_carbon")), cond(is_("belt_ice"), seq(cond(nt("surface_mix", -.08), put("ancient_ice")), put("asteroid_carbon"))), put("asteroid_stone")); dump(D+"worldgen/noise_settings/belt.json", ns)
ns = json.loads(json.dumps(ns)); ns["noise_router"] = {**zero, "final_density": -1.0}; ns["surface_rule"] = put("asteroid_stone"); dump(D+"worldgen/noise_settings/jupiter.json", ns)
hore("belt_nickel", "belt_nickel_ore", 8, 30, 10, 240, "belt_stone"); hore("belt_diamond", "belt_diamond_ore", 5, 22, 10, 240, "belt_carbon"); hore("platinum", "platinum_ore", 6, 36, 10, 240, "belt_metal")
mus = lambda s_: {"music": {"sound": {"sound_id": i(s_)}, "min_delay": 1500, "max_delay": 4600, "replace_current_music": True}}
ent = []
for k, n in enumerate(("belt_carbon", "belt_stone", "belt_metal", "belt_ice")):
    ft = [[] for _ in range(11)]; ft[6] = [i("ore_"+x) for x in ("belt_nickel", "belt_diamond", "platinum")]
    dump(BIO+n+".json", {"has_precipitation": False, "temperature": 0.8, "downfall": 0.0, "effects": {"fog_color": 0, "sky_color": 0, "water_color": int("3f7fc8", 16), "water_fog_color": int("0c2c50", 16), **mus("music_belt")}, "spawners": {}, "spawn_costs": {}, "carvers": {}, "features": ft})
    c0 = -.8+.4*k; ent.append({"biome": i(n), "parameters": {"temperature": 0.0, "humidity": 0.0, "continentalness": [round(c0-.2, 3), round(c0+.2, 3)], "erosion": 0.0, "weirdness": 0.0, "depth": 0.0, "offset": 0.0}})
dump(BIO+"jupiter_clouds.json", {"has_precipitation": False, "temperature": 0.8, "downfall": 0.0, "effects": {"fog_color": int("b48458", 16), "sky_color": int("3c4058", 16), "water_color": int("3f7fc8", 16), "water_fog_color": int("0c2c50", 16), **mus("music_jupiter")}, "spawners": {}, "spawn_costs": {}, "carvers": {}, "features": []})
dump(D+"dimension/belt.json", {"type": i("belt"), "generator": {"type": "minecraft:noise", "settings": i("belt"), "biome_source": {"type": "minecraft:multi_noise", "biomes": ent}}})
dump(D+"dimension/jupiter.json", {"type": i("jupiter"), "generator": {"type": "minecraft:noise", "settings": i("jupiter"), "biome_source": {"type": "minecraft:fixed", "biome": i("jupiter_clouds")}}})
print("far ok")
