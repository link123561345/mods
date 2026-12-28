"""2.11.0: вулканические плато, экстремофилы, метеориты, статическое электричество, датчики скафандра."""
exec(open("tools/gen_base.py").read())
TG = R+"data/minecraft/tags/block/"
# --- блоки
BAS = "mars_basalt"
save("block", "nickel_ore", ore3(["f8f4dc", "cfc598", "857a52"], "lump", BAS)); model("nickel_ore", "cube_all", {"all": "nickel_ore"}); both("nickel_ore")
IRON = ["17151c", "262430", "3a3844", "55535f", "7c7a86", "a8a6b0"]
def meteor(seed):
    a = soft(IRON[:5], seed, .1, .9); r = _r.Random(seed)
    for _ in range(6):                                          # ямки, как от пальцев на глине
        x, y = r.randrange(16), r.randrange(16)
        for dx, dy, k in ((0, 0, 0), (1, 0, 0), (0, 1, 0), (1, 1, 1), (-1, 0, 4), (0, -1, 4), (2, 1, 3)): a[(y+dy) % 16, (x+dx) % 16] = c_(IRON, k)
    for k in range(3):                                          # видманштеттеновы линии
        x, y = r.randrange(16), r.randrange(16); d = r.choice((1, -1))
        for q in range(7): a[(y+q) % 16, (x+q*d) % 16] = c_(IRON, 4)
    return a
save("block", "meteorite_iron", meteor(701)); model("meteorite_iron", "cube_all", {"all": "meteorite_iron"}); both("meteorite_iron")
ir = meteor(705)
for cx, cy, n_ in ((4, 4, 3), (11, 6, 2), (6, 12, 2), (13, 13, 2)):
    for dy in range(-n_, n_+1):
        for dx in range(-n_, n_+1):
            if abs(dx)+abs(dy) <= n_: ir[(cy+dy) % 16, (cx+dx) % 16] = rgb("ffffff" if dx == -1 and dy == -1 or n_ == 3 and dx == dy == 0 else "d8d0ff" if dx+dy < 0 else "9a8cd8" if dx+dy < 2 else "5c4c98")
save("block", "iridium_ore", ir); model("iridium_ore", "cube_all", {"all": "iridium_ore"}); both("iridium_ore"); pulse("iridium_ore", .75, t=10)
rp = np.zeros((16, 16, 3)); LV = ["16121a", "241e28", "342c38", "463c48", "5c505c"]
for y in range(16):
    for x in range(16):
        d = (((x-7.5)**2*.6+(y-19)**2)**.5+1.2*math.sin(x*math.pi/8)) % 4; rp[y, x] = c_(LV, 0 if d < .9 else 2 if d < 1.7 else 4 if d < 2.5 else 3 if d < 3.2 else 1)
save("block", "lava_rope", grain(rp, 711, .06)); model("lava_rope", "cube_all", {"all": "lava_rope"}); item_block("lava_rope")
dump(A+"blockstates/lava_rope.json", {"variants": {"": [{"model": i("block/lava_rope"), "y": y} for y in (0, 90, 180, 270)]}})
sp_ = np.zeros((16, 16, 3)); sa = np.zeros((16, 16)); SPG = ["0c4a50", "148088", "2cc4b8", "8cf4dc", "f0fff8"]
def dot(x, y, c): sp_[y, x] = rgb(c); sa[y, x] = 1
for x0, top_, r0 in ((4, 6, 2), (11, 8, 2), (8, 2, 3)):
    for y in range(top_+r0, 16): dot(x0, y, "3c6a5c" if y % 3 else "528a74")
    for dy in range(-r0, r0+1):
        for dx in range(-r0, r0+1):
            q = dx*dx+dy*dy
            if q <= r0*r0+1 and 0 <= top_+dy < 16: dot(x0+dx, top_+dy, SPG[0] if q >= r0*r0 else SPG[4] if dx == -1 and dy == -1 else SPG[3] if dx+dy < 0 else SPG[2] if dx+dy < 2 else SPG[1])
for x, y in ((2, 14), (6, 13), (13, 13), (14, 15)): dot(x, y, "528a74")
save("block", "spore_pod", sp_, sa); dump(A+"models/block/spore_pod.json", {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": i("block/spore_pod")}}); state("spore_pod", {"": {"model": i("block/spore_pod")}}); item_flat("spore_pod", t="block/spore_pod"); pulse("spore_pod", .6, t=8)
# --- заземлитель
gr = canvas(["5a2c1c", "8a4828", "c06c3c", "e89858", "ffc890"], 2)
for y in range(16): gr[y] = c_(["5a2c1c", "8a4828", "c06c3c", "e89858", "ffc890"], 1 if y % 4 == 3 else 3 if y % 4 == 0 else 2); gr[y, 0:16:5] = c_(["5a2c1c", "8a4828", "c06c3c", "e89858", "ffc890"], 4)
save("block", "grounding_rod", gr)
boxmodel("grounding_rod", [el([5, 0, 5], [11, 2, 11], fc("#leg")), el([7, 2, 7], [9, 14, 9], fc("#t")), el([6, 4, 6], [10, 5, 10], fc("#t")), el([6, 7, 6], [10, 8, 10], fc("#t")), el([6, 10, 6], [10, 11, 10], fc("#t")), el([7.5, 14, 7.5], [8.5, 16, 8.5], fc("#t"))], {"t": "grounding_rod", "leg": "machine_bottom", "particle": "grounding_rod"}); both("grounding_rod")
# --- предметы: перекраска готовых силуэтов
def tint(src, name, pal):
    a = np.array(Image.open(A+f"textures/item/{src}.png").convert("RGBA")).astype(float)[:16]; lum = a[..., :3].mean(2); al = a[..., 3] > 0; lo, hi = lum[al].min(), lum[al].max()
    out = np.zeros((16, 16, 3)); k = ((lum-lo)/max(1, hi-lo)*(len(pal)-.01)).clip(0, len(pal)-1).astype(int)
    for y, x in zip(*np.where(al)): out[y, x] = rgb(pal[k[y, x]])
    save("item", name, out, al.astype(float)); item_flat(name)
NIP, IRP = ["4c4430", "857a52", "b4a878", "dcd2a4", "fffae0"], ["3a2e68", "6a5aac", "a496e0", "d8d0ff", "ffffff"]
tint("raw_titanium", "raw_nickel", NIP); tint("titanium_ingot", "nickel_ingot", NIP); tint("raw_titanium", "raw_iridium", IRP); tint("titanium_ingot", "iridium_ingot", IRP); tint("sulfur", "silicon", ["20262e", "3c4854", "66788a", "9cb0be", "e4f0f6"])
def art(name, rows, pal):
    a = np.zeros((16, 16, 3)); al = np.zeros((16, 16)); o = (16-len(rows))//2
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch in pal: a[y+o, x] = rgb(pal[ch]); al[y+o, x] = 1
    save("item", name, a, al); item_flat(name)
art("cryo_gel", ["......kkkk......", "......kooK......", "......kkkk......", ".......ww.......", "......wggw......", ".....wggggw.....", "....wgGgggGw....", "....wggggggw....", "....wgggWggw....", "....wGgggggw....", ".....wggGgw.....", "......wwww......"], {"k": "4a3020", "o": "b8783c", "K": "8a5428", "w": "d8f0f4", "g": "f0c8b8", "G": "c89488", "W": "ffffff"})
art("grounding_strap", ["....llllllll....", "...lLLLLLLLLl...", "..lL........Ll..", "..lL........Ll..", "..lL..bbbb..Ll..", "..lL..bYyb..Ll..", "..lLLLbyybLLLl..", "...lllbbbblll...", "......cc........", ".......cc.......", "........cc......", ".........cC.....", "..........Cc....", "...........cc..."], {"l": "2c3a58", "L": "4a6290", "b": "8a4828", "y": "ffc890", "Y": "fff0d0", "c": "e89858", "C": "c06c3c"})
# --- добыча, теги, рецепты
drop("nickel_ore", "raw_nickel"); drop("meteorite_iron", "raw_nickel", 1, 2); drop("iridium_ore", "raw_iridium"); [lt(n, {"type": "minecraft:item", "name": i(n)}) for n in ("lava_rope", "spore_pod", "grounding_rod")]
more(TG+"mineable/pickaxe.json", ["nickel_ore", "meteorite_iron", "iridium_ore", "lava_rope", "grounding_rod"]); more(TG+"needs_iron_tool.json", ["nickel_ore", "meteorite_iron"]); more(TG+"needs_diamond_tool.json", ["iridium_ore"])
for k in ("block", "item"): more(R+f"data/c/tags/{k}/ores.json", ["nickel_ore", "iridium_ore"])
more(D+"tags/block/mars_ground.json", ["nickel_ore", "meteorite_iron", "iridium_ore", "lava_rope"])
smelt("nickel_ingot", "raw_nickel", "nickel_ingot", .8); smelt("iridium_ingot", "raw_iridium", "iridium_ingot", 2); smelt("silicon", "minecraft:quartz", "silicon", .2)
shaped("grounding_rod", [" C ", " R ", "PPP"], {"C": "minecraft:copper_ingot", "R": "titanium_rod", "P": "copper_plate"}, 2); shaped("grounding_strap", ["LLL", "LCL", " C "], {"L": "minecraft:leather", "C": "copper_plate"})
shaped("mars_ice_from_gel", ["GG", "GG"], {"G": "cryo_gel"}, 1, "mars_ice") if False else None
mobloot("tardigrade", ("cryo_gel", 1, .5), ("mars_lichen", 3, .8)); mobloot("silicon_worm", ("silicon", 4, 1), ("minecraft:quartz", 3, .7), ("minecraft:diamond", 1, .06))
dump(D+"damage_type/static.json", {"message_id": "pocketsun.static", "scaling": "never", "exhaustion": .1}); more(R+"data/minecraft/tags/damage_type/bypasses_armor.json", ["static"]); more(R+"data/minecraft/tags/damage_type/no_knockback.json", ["static"])
adv("volcano", "landing", "lava_rope", {"done": {"trigger": "minecraft:location", "conditions": {"player": [{"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"location": {"biomes": i("olympus_plateau")}}}]}}}, "goal")
adv("meteorite", "landing", "iridium_ore", code, "goal"); adv("tardigrade", "not_first", "cryo_gel", has("cryo_gel"))
# --- вулканы в генераторе: высота, маска биома, пустоты
dump(D+"worldgen/noise/volcano.json", {"firstOctave": -8, "amplitudes": [1, .8, .5]})
vol = lambda part: {"type": i("volcano"), "noise": i("volcano"), "part": part}
VH, VM = dfile("volcano_height", flat2(vol("height"))), dfile("volcano_mask", flat2(vol("mask")))
of = json.load(open(D+"worldgen/density_function/mars/offset.json")); inner = of["argument"]["argument"]; dump(D+"worldgen/density_function/mars/offset.json", flat2(mx(inner, VH)))
ns = json.load(open(D+"worldgen/noise_settings/mars.json")); rt = ns["noise_router"]
rt["continents"] = df("range_choice", input=VM, min_inclusive=.5, max_exclusive=10.0, when_in_range=1.8, when_out_of_range=C)
bl = rt["final_density"]["argument"]["argument2"]["argument"]; assert bl["type"].endswith("blend_density"); bl["argument"] = mn(bl["argument"], vol("hollow"))
top_seq = ns["surface_rule"]["sequence"]; assert top_seq[1]["if_true"]["type"].endswith("above_preliminary_surface")
OL = bio("olympus_plateau")
top_seq[1]["then_run"]["sequence"].insert(0, cond(OL, seq(cond(floor(0), seq(cond(nt("surface_mix", .46), put("mars_regolith")), cond(nt("surface_mix", -.08), put("lava_rope")))), cond(floor(2, True), put("mars_basalt")))))
top_seq.insert(2, cond(OL, seq(cond(floor(0), seq(cond(nt("strata", .42), put("minecraft:magma_block")), cond(nt("strata", .12), put("fusion_crust")), cond(nt("strata", -.25), put("lava_rope")))), put("mars_basalt"))))
dump(D+"worldgen/noise_settings/mars.json", ns)
dm = json.load(open(D+"dimension/mars.json")); bs = dm["generator"]["biome_source"]["biomes"]
for b_ in bs: b_["parameters"]["continentalness"][1] = min(1.35, b_["parameters"]["continentalness"][1])
bs.append({"biome": i("olympus_plateau"), "parameters": {"temperature": ALL, "humidity": ALL, "continentalness": [1.45, 2.0], "erosion": ALL, "weirdness": ALL, "depth": ALL, "offset": 0.0}}); dump(D+"dimension/mars.json", dm)
orev("nickel", "nickel_ore", 9, 20, 0, 220, False)
for n, ch in (("spore_field", 1), ("fumaroles", 2)): dump(D+f"worldgen/configured_feature/{n}.json", {"type": i(n), "config": {}})
pf("spore_field", "spore_field", surf(count=2)); pf("fumaroles", "fumaroles", surf(2))
BIO = D+"worldgen/biome/"; o = json.load(open(BIO+"tharsis_highlands.json")); o["effects"]["fog_color"] = int("6e4c42", 16); o["effects"]["sky_color"] = int("7a5c52", 16)
o["effects"]["particle"] = {"options": {"type": "minecraft:white_ash"}, "probability": .004}
o["features"][1] = []; o["features"][2] = [i(x) for x in ("boulder", "sulfur_vents", "fumaroles")]; o["features"][3] = []
six = o["features"][6]; six.insert(six.index(i("ore_hematite_high"))+1, i("ore_titanium_canyon")); six.append(i("ore_nickel")); o["features"][9] = [i("crystal_cluster_sparse")]
o["spawners"]["creature"] = []; o["spawners"]["monster"] = spawn(("dust_crawler", 40, 1, 3), ("rock_crab", 40, 1, 3), ("silicon_worm", 25, 1, 2)); o["spawners"]["ambient"] = spawn(("tardigrade", 10, 1, 2)); dump(BIO+"olympus_plateau.json", o)
for n in ("lichen_caves", "frozen_caves", "aurorite_caves", "polar_cap"):
    o = json.load(open(BIO+n+".json")); o["spawners"]["ambient"] = spawn(("tardigrade", 10, 1, 2))
    if n != "polar_cap": o["spawners"]["monster"] += spawn(("silicon_worm", 22, 1, 2))
    dump(BIO+n+".json", o)
o = json.load(open(BIO+"valles_canyon.json")); o["features"][9] = o["features"][9]+[i("spore_field")]; dump(BIO+"valles_canyon.json", o)
print("wild ok")
