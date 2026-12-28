"""2.8.0: обсерватория, ледяной склеп, шахта, цитадель; печати, ключ и пылинки."""
exec(open("tools/gen_life.py").read())
NAVY = ["10142a", "1a2244", "28346a", "3c4e90", "6078b8", "a8c0f0"]
# карта звёзд
a = canvas(NAVY, 1); bevel(a, 0, 0, 15, 15, NAVY, 2); st_r = _r.Random(9)
for y in range(16):
    for x in range(16):
        d = ((x-7.5)**2+(y-7.5)**2)**.5
        if 5.0 < d < 5.9: a[y, x] = rgb("c8863c")
        if d < 1.2: a[y, x] = rgb("fff0bc")
for x, y in ((4, 5), (6, 3), (11, 4), (12, 9), (9, 11), (4, 10)): a[y, x] = rgb("d8f4ff")
for x, y in ((5, 4), (8, 3), (9, 4), (12, 6), (11, 10), (6, 11), (3, 8)): a[y, x] = rgb("6078b8")
save("block", "star_map", a); model("star_map", "cube_all", {"all": "star_map"}); both("star_map"); pulse("star_map", .7, t=9)
# звёздное стекло: рамка и редкие искры, середина прозрачна
g_ = np.zeros((16, 16, 4)); g_[:] = (*rgb("3c5ab0"), 70)
for k in range(16):
    for y, x in ((0, k), (15, k), (k, 0), (k, 15)): g_[y, x] = (*rgb("8a7048" if (x+y) % 5 else "c8a868"), 255)
for k in range(5): g_[11-k, 3+k] = (*rgb("a8c0f0"), 130); g_[12-k, 5+k] = (*rgb("a8c0f0"), 90)
for x, y in ((4, 4), (11, 3), (12, 11), (6, 12), (8, 7)): g_[y, x] = (*rgb("f0f8ff"), 235)
Image.fromarray(g_.astype("uint8")).save(A+"textures/block/star_glass.png"); model("star_glass", "cube_all", {"all": "star_glass"}, "translucent") if False else dump(A+"models/block/star_glass.json", {"parent": "minecraft:block/cube_all", "render_type": "minecraft:translucent", "textures": {"all": i("block/star_glass")}}); both("star_glass")
# лёд
ci = canvas(ICE, 2); bevel(ci, 0, 0, 15, 15, ICE, 3); bevel(ci, 2, 2, 13, 13, ICE, 1)
for k in range(-4, 5):
    for dx, dy in ((k, 0), (0, k), (int(k*.7), int(k*.7)), (int(k*.7), -int(k*.7))): ci[int(7.5+dy), int(7.5+dx)] = rgb("f4ffff")
for x, y in ((5, 2), (9, 2), (5, 12), (9, 12), (2, 5), (2, 9), (12, 5), (12, 9)): ci[y+1, x] = rgb("d2f2fc")
save("block", "carved_ice_bricks", ci); model("carved_ice_bricks", "cube_all", {"all": "carved_ice_bricks"}); both("carved_ice_bricks")
def column(n, side, top):
    save("block", n, side); save("block", n+"_top", top); model(n, "cube_column", {"side": n, "end": n+"_top"}); item_block(n)
    state(n, {"axis=y": {"model": i("block/"+n)}, "axis=x": {"model": i("block/"+n), "x": 90, "y": 90}, "axis=z": {"model": i("block/"+n), "x": 90}})
fp = canvas(ICE, 2)
for x in range(16): fp[:, x] = c_(ICE, [1, 3, 5, 3, 2, 1, 3, 4, 3, 2, 1, 3, 5, 4, 2, 0][x])
fp = grain(fp, 501, .03); rect(fp, 0, 0, 15, 1, c_(ICE, 5)); rect(fp, 0, 14, 15, 15, c_(ICE, 1)); ft = canvas(ICE, 2); bevel(ft, 0, 0, 15, 15, ICE, 3); bevel(ft, 4, 4, 11, 11, ICE, 4); column("frost_pillar", fp, ft)
RUSTM = ["2a1a1c", "4a2c26", "6e4030", "94583a", "b8784a", "dca468"]
mb = canvas(RUSTM, 2)
for x in range(16): mb[:, x] = c_(RUSTM, [1, 4, 4, 3, 1, 2, 2, 2, 2, 2, 1, 4, 4, 3, 2, 0][x])
for y in (3, 11):
    for x in (2, 12): mb[y, x] = rgb("fff0c8"); mb[y+1, x] = c_(RUSTM, 0)
for k in range(8): mb[4+k, 5+k//2] = c_(RUSTM, 4); mb[4+k, 9-k//2] = c_(RUSTM, 3)
mb = grain(mb, 502, .06); mt_ = canvas(RUSTM, 2); bevel(mt_, 0, 0, 15, 15, RUSTM, 3); bevel(mt_, 4, 4, 11, 11, RUSTM, 1, False); column("mine_beam", mb, mt_)
# печать
s_ = new["ancient_metal"].copy()*.8; bevel(s_, 0, 0, 15, 15, ["0d1418", "1c2c30", "2c4446", "3f625e", "5c8a7e"], 2)
for y in range(16):
    for x in range(16):
        d = ((x-7.5)**2+(y-7.5)**2)**.5
        if 4.6 < d < 6.0: s_[y, x] = rgb("8ff5ff" if (x+y) % 4 else "3cc4e8")
        elif d < 2.4: s_[y, x] = rgb("ffe08c" if d > 1.2 else "2a1620")
for y in (9, 10, 11): s_[y, 7] = s_[y, 8] = rgb("ffe08c")
save("block", "ancient_seal", s_); model("ancient_seal", "cube_all", {"all": "ancient_seal"}); both("ancient_seal"); pulse("ancient_seal", .55, t=8)
# решётка
b_ = np.zeros((16, 16, 4), "uint8")
for x in (1, 5, 9, 13):
    for k, c in ((0, "5c8a7e"), (1, "2c4446")): b_[:, x+k] = (*rgb(c).astype(int), 255)
for y in (3, 12): b_[y] = (*rgb("deb058").astype(int), 255); b_[y+1] = (*rgb("8a5c28").astype(int), 255)
Image.fromarray(b_).save(A+"textures/block/ancient_bars.png"); T_ = {"particle": "ancient_bars", "bars": "ancient_bars", "edge": "ancient_bars"}
for p_ in ("post_ends", "post", "side", "side_alt"): dump(A+f"models/block/ancient_bars_{p_}.json", {"parent": "minecraft:block/iron_bars_"+p_, "render_type": "minecraft:cutout", "textures": {k: i("block/"+v) for k, v in T_.items()}})
m_ = lambda s, **k: {"model": i("block/ancient_bars_"+s), **k}
dump(A+"blockstates/ancient_bars.json", {"multipart": [{"apply": m_("post_ends")}, {"when": {d: "false" for d in ("north", "south", "east", "west")}, "apply": m_("post")}, {"when": {"north": "true"}, "apply": m_("side")}, {"when": {"east": "true"}, "apply": m_("side", y=90)}, {"when": {"south": "true"}, "apply": m_("side_alt")}, {"when": {"west": "true"}, "apply": m_("side_alt", y=90)}]}); item_flat("ancient_bars", t="block/ancient_bars")
# фонарь
l_ = np.zeros((16, 16, 4), "uint8"); px_ = lambda x, y, c: l_.__setitem__((y, x), (*rgb(c).astype(int), 255))
for y in range(2, 9):
    for x in range(6): px_(x, y, "2c4446" if y in (2, 8) or x in (0, 5) else "ffffff" if (x in (2, 3) and 4 <= y <= 6) else "8ff5ff")
for y in range(9, 15):
    for x in range(6): px_(x, y, "1c2c30" if x in (0, 5) or y in (9, 14) else "deb058" if x in (2, 3) and y in (11, 12) else "3f625e")
for y in range(0, 2):
    for x in range(1, 5): px_(x, y, "deb058" if y == 0 else "8a5c28")
for y in range(1, 13):
    for x in range(11, 14):
        if (x == 12) == (y % 3 != 1) or y % 3 == 1: px_(x, y, "5c8a7e" if y % 2 else "3f625e")
Image.fromarray(l_).save(A+"textures/block/ancient_lantern.png")
for n, par in (("ancient_lantern", "template_lantern"), ("ancient_lantern_hanging", "template_hanging_lantern")): dump(A+f"models/block/{n}.json", {"parent": "minecraft:block/"+par, "render_type": "minecraft:cutout", "textures": {"lantern": i("block/ancient_lantern")}})
state("ancient_lantern", {"hanging=false": {"model": i("block/ancient_lantern")}, "hanging=true": {"model": i("block/ancient_lantern_hanging")}})
sprite("ancient_lantern", ["......33......", ".....3..3.....", "......33......", "....HHHHHH....", "...HJJJJJJH...", "...HSSSSSSH...", "...HSWWWWSH...", "...HSWWWWSH...", "...HSWWWWSH...", "...HSSSSSSH...", "...HJJJJJJH...", "....HHHHHH...."]); item_flat("ancient_lantern")
sprite("seal_key", ["..........3333..", ".........3HHHH3.", "........3HSSSSH3", "........3HSWWSH3", "........3HSWWSH3", "........3HSSSSH3", ".........3HHHH3.", "........3H3333..", ".......3H3......", "......3H3.......", ".....3H3........", "....3H33........", "...3H3H3........", "..3H3.3.........", ".3H3H3..........", "..3..3.........."]); item_flat("seal_key"); shimmer("seal_key", "ffffff", 44)
VB = ["star_map", "carved_ice_bricks", "frost_pillar", "mine_beam", "ancient_bars", "ancient_lantern"]
for n in VB: lt(n, {"type": "minecraft:item", "name": i(n)})
lt("star_glass", {"type": "minecraft:item", "name": i("star_glass"), "conditions": [silk]})
more(R+"data/minecraft/tags/block/mineable/pickaxe.json", VB)
shaped("ancient_lantern", [" A ", "AGA", " A "], {"A": "ancient_metal", "G": "aurorite_crystal"}, 4); shaped("ancient_bars", ["AAA", "AAA"], {"A": "ancient_metal"}, 16); shaped("mine_beam", ["PC", "PC", "PC"], {"P": "iron_plate", "C": "copper_plate"}, 6)
shaped("frost_pillar", ["I", "I"], {"I": "ice_bricks"}, 2); shaped("carved_ice_bricks", ["S", "S"], {"S": "ice_brick_slab"}, 1); shaped("star_glass", ["GGG", "GSG", "GGG"], {"G": "minecraft:glass", "S": "star_shard"}, 8); shaped("star_map", ["SAS", "ABA", "SAS"], {"S": "polished_mars_basalt", "A": "aurorite_crystal", "B": "minecraft:gold_ingot"}, 4)
# --- добыча
key = one("seal_key"); recs = [record(k) for k in range(9, 17)]; best = [e("minecraft:diamond", 5, 2, 4), e("star_shard", 5, 1, 3), e("rover_core", 3), e("minecraft:golden_apple", 3, 1, 2), e("helium_crystal", 4, 2, 5), e("minecraft:emerald", 4, 2, 5), e("minecraft:ancient_debris", 1), e("titanium_ingot", 5, 4, 10)]
chest("seal_key", [key, {"rolls": U(2, 4), "entries": good}])
chest("observatory", [{"rolls": U(3, 5), "entries": good}, {"rolls": 1, "entries": [tb(11)]}, {"rolls": 1, "entries": recs}]); chest("observatory_vault", [{"rolls": U(3, 5), "entries": best}, {"rolls": U(2, 4), "entries": good}, one("star_glass", 1, 4, 10)])
chest("frost_crypt", [{"rolls": U(3, 6), "entries": good}, {"rolls": 1, "entries": [tb(12)]}]); chest("frost_vault", [{"rolls": U(3, 6), "entries": best}, {"rolls": U(2, 4), "entries": good}])
ores_ = [e("raw_titanium", 8, 3, 9), e("minecraft:raw_iron", 9, 4, 12), e("minecraft:raw_gold", 6, 2, 7), e("minecraft:coal", 9, 4, 12), e("minecraft:redstone", 6, 4, 10), e("minecraft:lapis_lazuli", 5, 3, 9), e("helium_crystal", 4, 1, 3), e("minecraft:diamond", 3, 1, 3), e("oxygen_canister", 6, 1, 2), e("drill_head", 2), e("minecraft:rail", 5, 4, 12), e("ancient_coin", 5, 1, 4)]
chest("mine", [{"rolls": U(4, 7), "entries": ores_}]); chest("mine_deep", [{"rolls": U(5, 8), "entries": ores_}, {"rolls": 1, "entries": [tb(13)]}, {"rolls": U(1, 2), "entries": best}])
chest("citadel", [{"rolls": U(3, 6), "entries": good}, {"rolls": 1, "entries": [tb(14), {"type": "minecraft:empty"}]}]); chest("citadel_vault", [{"rolls": U(4, 7), "entries": best}, {"rolls": U(3, 5), "entries": good}, one("sun_idol", 1, 1, 2)])
# --- структуры
for n, step, sp_, se, salt, b_ in (("observatory", "surface_structures", 32, 14, 71230455, ["table_mountains", "tharsis_highlands", "rust_plains"]), ("frost_crypt", "underground_structures", 16, 7, 20773104, ["polar_cap"]), ("mine", "underground_structures", 30, 13, 64091283, ["rust_plains", "table_mountains", "tharsis_highlands", "dune_sea"]), ("citadel", "surface_structures", 40, 18, 38840519, ["rust_plains", "dune_sea", "salt_flats", "tharsis_highlands"])):
    tag("worldgen/biome", "has_"+n, b_); dump(D+f"worldgen/structure/{n}.json", {"type": i("ruin"), "kind": n, "biomes": "#"+i("has_"+n), "step": step, "spawn_overrides": {}, "terrain_adaptation": "none"})
    dump(D+f"worldgen/structure_set/{n}.json", {"structures": [{"structure": i(n), "weight": 1}], "placement": {"type": "minecraft:random_spread", "salt": salt, "spacing": sp_, "separation": se}})
tag("worldgen/structure", "ruins", ["sun_temple", "ark", "catacombs", "observatory", "frost_crypt", "mine", "citadel"])
for n, ic in (("observatory", "star_map"), ("frost_crypt", "carved_ice_bricks"), ("mine", "mine_beam"), ("citadel", "ancient_seal")): adv(n, "not_first", ic, inside(n))
q_ = np.full((8, 8, 4), 0, "uint8"); q_[2:6, 2:6] = 255; Image.fromarray(q_).save(A+"textures/particle/dust_mote.png"); dump(A+"particles/dust_mote.json", {"textures": [i("dust_mote")]})
# --- обугленный блок и частицы жара
CHAR = ["100c0e", "1c1618", "2a2224", "3a3032", "4c4042"]
for k in range(3):
    a = soft([CHAR, ["1c1214", "2e1c1c", "442624", "5a302a", "6e3c30"], ["b8481c", "e87a28", "ffb040", "ffd878", "fff4c8"]][k], 601, .25, .5)
    if k < 2: a = crack(crack(a, 602, "0a0608" if k == 0 else "ff8a28", CHAR[4] if k == 0 else "ffd060", 13), 603, "0a0608" if k == 0 else "f4641c", CHAR[4] if k == 0 else "ffb040", 12)
    else: a = crack(crack(a, 602, "fffbe8", "ffffff", 13), 603, "fff0b8", "ffffff", 12)
    save("block", f"scorched_rock_{k}", a); model(f"scorched_rock_{k}", "cube_all", {"all": f"scorched_rock_{k}"})
state("scorched_rock", {f"heat={k}": {"model": i(f"block/scorched_rock_{k}")} for k in range(3)}); pulse("scorched_rock_1", .6, t=4); pulse("scorched_rock_2", .8, t=3); more(R+"data/minecraft/tags/block/mineable/pickaxe.json", ["scorched_rock"])
for k in range(4):
    a = np.zeros((16, 16, 4)); nz = tnoise(4, 720+k)*.6+tnoise(8, 740+k)*.4
    for y in range(16):
        for x in range(16):
            v = max(0, 1-((x-7.5)**2+(y-7.5)**2)**.5/7.6)*(.5+.9*nz[y, x]); a[y, x] = (*[225+30*nz[y, x]]*3, 255*min(.9, round(v*1.3*6)/6))
    Image.fromarray(a.clip(0, 255).astype("uint8")).save(A+f"textures/particle/steam_{k}.png")
for k, r_ in enumerate((["##..", "###.", ".##.", "...."], [".#..", "###.", ".###", "..#."], ["....", ".##.", "##..", "...."])):
    a = np.zeros((4, 4, 4), "uint8")
    for y, l in enumerate(r_):
        for x, ch in enumerate(l):
            if ch == "#": a[y, x] = 255
    Image.fromarray(a).save(A+f"textures/particle/ember_ash_{k}.png")
dump(A+"particles/steam.json", {"textures": [i(f"steam_{k}") for k in range(4)]}); dump(A+"particles/ember_ash.json", {"textures": [i(f"ember_ash_{k}") for k in range(3)]})
print("vaults ok")
