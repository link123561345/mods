"""4.0.0: Венера. Одна поверхность, пять биомов, ничего живого."""
import os
V_ZONES = ("lava_plains", "volcanic_domes", "folded_plateau", "deep_chasm", "metal_peaks")
# ранние генераторы обходят все биомы, а на Венере нет ни мобов, ни погоды
for n in V_ZONES:
    if os.path.exists(f"src/main/resources/data/pocketsun/worldgen/biome/{n}.json"): os.remove(f"src/main/resources/data/pocketsun/worldgen/biome/{n}.json")
exec(open("tools/gen_awake.py").read())
VB = ["1a1412", "281d19", "382a24", "4c3a31", "645044"]; VR = ["5c3318", "7c4a24", "9c6432", "b87e44", "d09a5c", "e6b87c"]; VG = ["6c4426", "8a5a32", "a67442", "c08e56", "d8aa72"]; TE = ["4c403a", "685850", "85746a", "a29086", "beaea2", "d8cabe"]
MF = ["6c7682", "909ca8", "b6c2cc", "d6e0e8", "f0f6fa", "ffffff"]; SU = ["8a7238", "a48a46", "bba05a", "d0b974", "e4d298"]; WO = ["2c3038", "434a55", "5e6874", "808c99", "a8b4c0", "d2dce4"]
def plates(p, seed):                                            # плоские каменные плиты, как на снимках «Венер»: трещины без направления, чтобы на равнине не было полос
    a = soft(p[1:5], seed, 0, .55)
    for k in range(2): a = np.rot90(crack(a, seed+7*k, p[0], p[4], 6), 1+k).copy()
    return pits(a, seed+3, 2, .93, 1.04)
vb = {"venus_basalt": pits(soft(VB, 1001, .1, .9), 1002, 7, .72, 1.12), "venus_rock": plates(VR, 1005), "venus_regolith": pits(soft(VG, 1011, 0, .8), 1012, 6, .82, 1.10), "tessera_rock": crack(soft(TE[:5], 1015, .45, .60), 1016, "5c4e46", "b8a698", 6),
      "sulfur_crust": pits(soft(SU, 1021, 0, .7), 1022, 5, .86, 1.06)}
a = soft(MF[1:5], 1025, 0, .8); r = _r.Random(1026)
for _ in range(16): x, y = r.randrange(16), r.randrange(16); a[y, x] = rgb("ffffff"); a[(y+1) % 16, x] = rgb(r.choice(("c8d4ff", "ffe0c4", "d0ffe8")))
vb["metal_frost"] = a
a = vb["venus_basalt"].copy()*.85; r = _r.Random(1031)         # сеть горячих трещин
for x0, y0, dx, dy in ((0, 4, 1, 0), (5, 0, 0, 1), (11, 7, 0, 1), (0, 12, 1, 0)):
    x, y = x0, y0
    for _ in range(16):
        a[y % 16, x % 16] = rgb("ffb040"); 
        for ax, ay in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            if a[(y+ay) % 16, (x+ax) % 16].max() < 170: a[(y+ay) % 16, (x+ax) % 16] = rgb("a03410")
        x += dx or r.choice((-1, 0, 0, 1)); y += dy or r.choice((-1, 0, 0, 1))
vb["glowing_basalt"] = a
for n, a in vb.items(): new[n] = grain(a, 1040, .04); save("block", n, new[n])
OV = {"tungsten_ore": (["e8f0f4", "8c9ca8", "3a4650"], "lump", "venus_basalt"), "rhenium_ore": (["ffffff", "c4b8e0", "6c5c98"], "gem", "venus_basalt"), "bismuth_ore": (["ffe08c", "e070b8", "4c8cd8"], "gem", "tessera_rock"), "venus_crystal_ore": (["fff4c0", "ffa038", "c8481c"], "gem", "venus_basalt"),
      "venus_titanium_ore": (["f2ffff", "93b6d0", "3f5078"], "lump", "venus_rock"), "venus_iron_ore": (["f8dcc4", "d8a080", "8c5438"], "lump", "venus_rock")}
for n, (p, s_, b_) in OV.items(): save("block", n, ore3(p, s_, b_))
def bricks_(p, dark, seed): return grain(brick(p, dark), seed, .03)
save("block", "venus_bricks", bricks_(VR, "40220e", 1051)); save("block", "tessera_bricks", bricks_(TE, "38302c", 1052)); save("block", "polished_venus_basalt", grain((lambda a: (bevel(a, 0, 0, 15, 15, VB, 3), a)[1])(canvas(VB, 2)), 1053, .05))
a = canvas(WO, 3); bevel(a, 0, 0, 15, 15, WO, 4); bevel(a, 3, 3, 12, 12, WO, 3); [a.__setitem__((y, x), c_(WO, 5)) for x, y in ((2, 2), (13, 2), (2, 13), (13, 13))]; save("block", "tungsten_block", grain(a, 1055, .05))
a = canvas(WO, 2); bevel(a, 0, 0, 7, 15, WO, 3); bevel(a, 8, 0, 15, 15, WO, 2); rect(a, 2, 3, 5, 3, c_(WO, 1)); rect(a, 10, 12, 13, 12, c_(WO, 1)); [a.__setitem__((y, x), c_(WO, 5)) for x, y in ((1, 1), (6, 14), (9, 1), (14, 14))]; save("block", "tungsten_plating", grain(a, 1056, .05))
HT_ = ["15161a", "22242a", "32353d", "484c56", "646a76"]; a = canvas(HT_, 2)
for x0 in (0, 8):
    for y0 in (0, 8): bevel(a, x0, y0, x0+7, y0+7, HT_, 2); rect(a, x0+2, y0+2, x0+5, y0+5, c_(HT_, 1)); a[y0+1, x0+1] = c_(HT_, 4)
save("block", "heat_tiles", grain(a, 1057, .06))
BI_ = ["2c3c8c", "3c74c8", "48b4b8", "8cd48c", "ecd870", "f09c70", "dc6cac", "8c50b4"]; a = np.zeros((16, 16, 3))  # радужные ступени кристалла висмута
for y in range(16):
    for x in range(16):
        k = min(x % 8, 7-x % 8, y % 8, 7-y % 8); a[y, x] = rgb(BI_[(k*2+(x//8)*3+(y//8)*5) % 8])*(1.12 if (x % 8 in (k, ) or y % 8 == k) else .92)
save("block", "bismuth_block", a)
VALL = [*vb, *OV, "venus_bricks", "tessera_bricks", "polished_venus_basalt", "tungsten_block", "tungsten_plating", "heat_tiles", "bismuth_block"]
for n in VALL: model(n, "cube_all", {"all": n}); both(n)
for n in ("venus_basalt", "venus_rock", "venus_regolith", "sulfur_crust", "metal_frost", "glowing_basalt"): dump(A+f"blockstates/{n}.json", {"variants": {"": [{"model": i("block/"+n), "y": y} for y in (0, 90, 180, 270)]}})
pulse("glowing_basalt", .6, t=8); pulse("venus_crystal_ore", .7, t=9)
def families(bases):                                            # ступени, плиты и стены по образцу gen_life
    mk = {k: [] for k in ALL3}
    for b_ in bases:
        s_ = stem(b_); T = {"bottom": b_, "top": b_, "side": b_}
        for k in ALL3:
            n = f"{s_}_{k}"; mk[k].append(n); shaped(n, {"stairs": ["#  ", "## ", "###"], "slab": ["###"], "wall": ["###", "###"]}[k], {"#": b_}, {"stairs": 4, "slab": 6, "wall": 6}[k])
            rec(n+"_cut", {"type": "minecraft:stonecutting", "ingredient": ing(b_), "result": {"id": i(n), "count": 2 if k == "slab" else 1}})
            if k == "stairs":
                for suf, par in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")): model(n+suf, par, T)
                state(n, json.loads(json.dumps(STAIRS_["variants"]).replace("mars_brick_stairs", n))); item_block(n); lt(n, {"type": "minecraft:item", "name": i(n)})
            if k == "slab":
                model(n, "slab", T); model(n+"_top", "slab_top", T); state(n, {"type=bottom": {"model": i("block/"+n)}, "type=top": {"model": i(f"block/{n}_top")}, "type=double": {"model": i("block/"+b_)}}); item_block(n)
                lt(n, {"type": "minecraft:item", "name": i(n), "functions": [{"function": "minecraft:set_count", "count": 2, "add": False, "conditions": [{"condition": "minecraft:block_state_property", "block": i(n), "properties": {"type": "double"}}]}]})
            if k == "wall":
                for suf, par in (("_post", "template_wall_post"), ("_side", "template_wall_side"), ("_side_tall", "template_wall_side_tall"), ("_inventory", "wall_inventory")): model(n+suf, par, {"wall": b_})
                mp = [{"when": {"up": "true"}, "apply": {"model": i(f"block/{n}_post")}}]
                for d, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
                    for h_, suf in (("low", "_side"), ("tall", "_side_tall")): mp.append({"when": {d: h_}, "apply": {"model": i(f"block/{n}{suf}"), "uvlock": True, **({"y": y} if y else {})}})
                dump(A+f"blockstates/{n}.json", {"multipart": mp}); item_block(n, n+"_inventory"); lt(n, {"type": "minecraft:item", "name": i(n)})
    ev = [n for l in mk.values() for n in l]; more(R+"data/minecraft/tags/block/mineable/pickaxe.json", ev)
    for k in ("block", "item"): more(R+f"data/minecraft/tags/{k}/stairs.json", mk["stairs"]); more(R+f"data/minecraft/tags/{k}/slabs.json", mk["slab"]); more(R+f"data/minecraft/tags/{k}/walls.json", mk["wall"])
families(("venus_rock", "venus_bricks", "tessera_bricks", "polished_venus_basalt", "tungsten_plating"))
for n, s_ in (("venus_bricks", "venus_rock"), ("tessera_bricks", "tessera_rock"), ("polished_venus_basalt", "venus_basalt")): shaped(n, ["##", "##"], {"#": s_}, 4)
# --- предметы
TUP = ["20252c", "3c4650", "5e6c78", "8c9ca8", "c4d0d8"]; REP = ["3c3458", "5c5080", "8478ac", "b4a8d8", "e4dcff"]; BIP = ["2c3c8c", "48a4c0", "8cd48c", "f0c070", "e878b4"]
for r_, g_, p_ in (("raw_tungsten", "tungsten_ingot", TUP), ("raw_rhenium", "rhenium_ingot", REP), ("raw_bismuth", "bismuth_ingot", BIP)): tint("raw_titanium", r_, p_); tint("titanium_ingot", g_, p_); smelt(g_, r_, g_, 2)
tint("titanium_ingot", "refractory_ingot", ["2a1c1c", "5a3428", "9c5a38", "dc9450", "ffe4a8"]); tint("titanium_plate", "tungsten_plate", TUP); tint("deimos_crystal", "venus_crystal", ["7c2410", "c8481c", "ff8c30", "ffc864", "fff4c8"])
art("coolant_cell", ["......kkkk......", ".....kwWWwk.....", "....kkkkkkkk....", "...kWwwwwwmmk...", "...kWccccccmk...", "...kWcCCcccmk...", "...kWcCbbCcmk...", "...kWcCbBCcmk...", "...kWccCCccmk...", "...kWcbccbcmk...", "...kWccbbccmk...", "...kWccccccmk...", "...kwmmmmmmmk...", "....kkkkkkkk...."], {"k": "1c2430", "w": "a8b8c8", "W": "e4f0f8", "m": "6c7c90", "c": "2c90c8", "C": "6cd0f0", "b": "c4f4ff", "B": "ffffff"})
def head2(src, name, pal):                                      # рукоять прежняя, голова из вольфрама
    a = np.array(Image.open(A+f"textures/item/{src}.png").convert("RGBA")).astype(float)[:16]; al = a[..., 3] > 0; out = np.zeros((16, 16, 3))
    for y, x in zip(*np.where(al)):
        r_, g_, b_ = a[y, x, :3]; cold = b_ > r_+6; l_ = (r_+g_+b_)/765; out[y, x] = rgb(pal[min(4, int(l_*5.2))]) if cold else a[y, x, :3]
    save("item", name, out, al.astype(float)); item_flat(name, "handheld")
for t_ in ("pickaxe", "axe", "shovel", "sword"): head2("titanium_"+t_, "tungsten_"+t_, TUP)
TU, TR = "tungsten_ingot", "titanium_rod"
shaped("tungsten_pickaxe", ["PPP", " S ", " S "], {"P": TU, "S": TR}); shaped("tungsten_axe", ["PP", "PS", " S"], {"P": TU, "S": TR}); shaped("tungsten_shovel", ["P", "S", "S"], {"P": TU, "S": TR}); shaped("tungsten_sword", ["P", "P", "S"], {"P": TU, "S": TR})
shaped("tungsten_block", ["PPP", "PPP", "PPP"], {"P": TU}); shapeless("tungsten_from_block", ["tungsten_block"], TU, 9); shaped("bismuth_block", ["PPP", "PPP", "PPP"], {"P": "bismuth_ingot"}); shapeless("bismuth_from_block", ["bismuth_block"], "bismuth_ingot", 9)
shaped("tungsten_plating", ["PP", "PP"], {"P": "tungsten_plate"}, 4); shaped("heat_tiles", ["PSP", "SPS", "PSP"], {"P": "tungsten_plate", "S": "silicon"}, 8)
shaped("refractory_ingot", ["TRT", "RCR", "TRT"], {"T": TU, "R": "rhenium_ingot", "C": "venus_crystal"}, 4)
shaped("coolant_cell", ["PIP", "IGI", "PIP"], {"P": "iron_plate", "I": "mars_ice", "G": "cryo_gel"}, 4)
for t_ in ("pickaxes", "axes", "shovels", "swords"): more(R+f"data/minecraft/tags/item/{t_}.json", ["tungsten_"+t_[:-1]])
# --- добыча и теги
for n in VALL:
    if n not in OV and n != "sulfur_crust": lt(n, {"type": "minecraft:item", "name": i(n)})
drop("sulfur_crust", "sulfur", 1, 3); drop("tungsten_ore", "raw_tungsten"); drop("rhenium_ore", "raw_rhenium"); drop("bismuth_ore", "raw_bismuth", 1, 2); drop("venus_crystal_ore", "venus_crystal", 1, 2); drop("venus_titanium_ore", "raw_titanium"); drop("venus_iron_ore", "minecraft:raw_iron", 1, 2)
dust_ = ["venus_regolith", "metal_frost", "sulfur_crust"]; more(TG+"mineable/pickaxe.json", [n for n in VALL if n not in dust_]); more(TG+"mineable/shovel.json", dust_)
more(TG+"needs_diamond_tool.json", ["tungsten_ore", "rhenium_ore", "bismuth_ore", "venus_crystal_ore", "tungsten_block", "tungsten_plating", "heat_tiles"]); more(TG+"needs_iron_tool.json", ["venus_titanium_ore", "venus_iron_ore", "bismuth_block"])
for k in ("block", "item"): more(R+f"data/c/tags/{k}/ores.json", list(OV))
more(D+"tags/block/mars_ground.json", [*vb, *OV]); tag("block", "venus_ore_replaceables", ["venus_basalt", "venus_rock", "tessera_rock"])
for n, src in (("venus", "radiation"),):
    o = json.load(open(D+f"damage_type/{src}.json")); o["message_id"] = "pocketsun.venus"; o["effects"] = "burning"; dump(D+f"damage_type/{n}.json", o); more(R+"data/minecraft/tags/damage_type/bypasses_armor.json", [n]); more(R+"data/minecraft/tags/damage_type/no_knockback.json", [n])
# --- достижения: ступень за ступенью
adv("venus", "rocket2", "venus_rock", code, "challenge"); adv("tungsten", "venus", TU, has(TU)); adv("bismuth", "venus", "bismuth_ingot", has("bismuth_ingot")); adv("refractory", "tungsten", "refractory_ingot", has("refractory_ingot"), "goal"); adv("metal_frost", "venus", "metal_frost", has("metal_frost")); adv("eruption", "venus", "glowing_basalt", code, "goal")
# --- мир
dt = json.load(open(D+"dimension_type/mars.json")); dt.update({"effects": i("venus"), "min_y": 0, "height": 256, "logical_height": 256, "ambient_light": .10, "ultrawarm": True, "fixed_time": 6000}); dump(D+"dimension_type/venus.json", dt)
dump(D+"worldgen/noise/venus.json", {"firstOctave": -7, "amplitudes": [1, .7, .4, .2]})
def vfn(part): return {"type": i("venus_relief"), "noise": i("venus"), "part": part}
dump(D+"worldgen/density_function/venus/height.json", flat2(vfn("height"))); dump(D+"worldgen/density_function/venus/zone.json", flat2(vfn("zone")))
dep = add(df("y_clamped_gradient", from_y=0, to_y=256, from_value=.8, to_value=-.8), i("venus/height"))
tun_ = mul(6.5, add(mx(ab(noise("tunnel_a", .9, 1.7)), ab(noise("tunnel_b", .9, 1.7))), -.050))
fin = add(mn(mul(5.0, dep), tun_), df("y_clamped_gradient", from_y=0, to_y=9, from_value=1.2, to_value=0.0))
def is_(*z): return {"type": "minecraft:biome", "biome_is": [i(x) for x in z]}
def layers(top, low, cyc):
    out, y, k = [], top, 0; r = np.random.default_rng(77)
    while y > low: out.append(cond(yab(int(y)), put(cyc[k % len(cyc)]))); y -= int(r.integers(2, 7)); k += 1
    return out
yn = lambda y, m: {"type": "minecraft:y_above", "anchor": {"absolute": y}, "surface_depth_multiplier": m, "add_stone_depth": False}
face = seq(cond({"type": "minecraft:vertical_gradient", "random_name": "minecraft:bedrock_floor", "true_at_and_below": {"above_bottom": 0}, "false_at_and_above": {"above_bottom": 5}}, put("minecraft:bedrock")),
  cond({"type": "minecraft:above_preliminary_surface"}, seq(
    cond(is_("deep_chasm"), seq(cond(floor(1, True), cond({"type": "minecraft:not", "invert": yab(34)}, seq(cond(nt("surface_mix", .05), put("glowing_basalt")), put("venus_basalt")))), cond(nt("strata", .52), put("sulfur_crust")), *layers(82, 20, ["venus_rock", "venus_basalt", "tessera_rock", "venus_basalt", "venus_rock", "venus_basalt", "venus_rock", "tessera_rock"]))),
    cond(is_("metal_peaks"), seq(cond(yn(112, 3), cond(floor(1, True), put("metal_frost"))), cond(yn(96, 3), cond(nt("surface_mix", .12), cond(floor(0, False), put("metal_frost")))), cond(floor(3, True), seq(cond(nt("strata", .20), put("venus_rock")), put("tessera_rock"))))),
    cond(is_("folded_plateau"), cond(floor(4, True), seq(cond(nt("strata", .26), put("venus_rock")), cond(nt("surface_mix", .46), put("venus_regolith")), put("tessera_rock")))),
    cond(is_("volcanic_domes"), cond(floor(2, True), seq(cond(nt("surface_mix", .60), put("glowing_basalt")), cond(nt("surface_mix", -10.0, -.40), put("venus_regolith")), cond(nt("strata", .44), put("sulfur_crust")), put("venus_basalt")))),
    cond(floor(3, True), seq(cond(nt("surface_mix", .44), put("venus_basalt")), cond(nt("surface_mix", -10.0, -.26), put("venus_regolith")), put("venus_rock"))))), put("venus_basalt"))
dump(D+"worldgen/noise_settings/venus.json", {"sea_level": 22, "disable_mob_generation": True, "aquifers_enabled": False, "ore_veins_enabled": False, "legacy_random_source": False, "default_block": {"Name": i("venus_basalt")}, "default_fluid": {"Name": "minecraft:lava", "Properties": {"level": "0"}}, "noise": {"min_y": 0, "height": 256, "size_horizontal": 1, "size_vertical": 2},
    "noise_router": {**{k: 0.0 for k in ("barrier", "fluid_level_floodedness", "fluid_level_spread", "lava", "temperature", "vegetation", "erosion", "ridges", "vein_toggle", "vein_ridged", "vein_gap")}, "continents": i("venus/zone"), "depth": dep, "initial_density_without_jaggedness": mul(8.0, dep), "final_density": df("squeeze", argument=mul(.64, df("interpolated", argument=df("blend_density", argument=fin))))}, "spawn_target": [], "surface_rule": face})
def vore(n, block, size, count, lo, hi, disc=0.0):
    dump(D+f"worldgen/configured_feature/ore_{n}.json", {"type": "minecraft:ore", "config": {"size": size, "discard_chance_on_air_exposure": disc, "targets": [{"target": {"predicate_type": "minecraft:tag_match", "tag": i("venus_ore_replaceables")}, "state": {"Name": i(block)}}]}}); pf("ore_"+n, "ore_"+n, under(count, lo, hi))
vore("tungsten", "tungsten_ore", 7, 13, 6, 120); vore("rhenium", "rhenium_ore", 4, 6, 6, 40); vore("bismuth", "bismuth_ore", 7, 15, 60, 190); vore("venus_crystal", "venus_crystal_ore", 5, 7, 6, 46); vore("venus_titanium", "venus_titanium_ore", 6, 9, 6, 130); vore("venus_iron", "venus_iron_ore", 8, 9, 6, 130); vore("sulfur_pocket", "sulfur_crust", 26, 3, 24, 110)
vf = {"venus_lake": [], "venus_slabs": surf(2), "venus_fumarole": surf(5), "venus_columns": surf(7), "venus_probe": surf(420)}
for n, pl in vf.items(): dump(D+f"worldgen/configured_feature/{n}.json", {"type": i(n), "config": {}}); pf(n, n, pl)
FG = {"lava_plains": ("c8823c", "b87434"), "volcanic_domes": ("a86430", "9c5c2c"), "folded_plateau": ("d09c5c", "c08c4c"), "deep_chasm": ("a04c1c", "8c4018"), "metal_peaks": ("d8bc8c", "c8ac7c")}
EX = {"lava_plains": ["venus_slabs", "venus_probe"], "volcanic_domes": ["venus_slabs", "venus_fumarole"], "folded_plateau": ["venus_slabs", "venus_probe"], "deep_chasm": ["venus_columns", "venus_fumarole"], "metal_peaks": ["venus_slabs"]}
ent = []
for k, n in enumerate(V_ZONES):
    ft = [[] for _ in range(11)]; ft[1] = [i("venus_lake")]; ft[2] = [i(x) for x in EX[n]]; ft[6] = [i("ore_"+x) for x in ("sulfur_pocket", "tungsten", "rhenium", "bismuth", "venus_crystal", "venus_titanium", "venus_iron")]
    dump(BIO+n+".json", {"has_precipitation": False, "temperature": 2.0, "downfall": 0.0, "effects": {"fog_color": int(FG[n][0], 16), "sky_color": int(FG[n][1], 16), "water_color": int("3f7fc8", 16), "water_fog_color": int("0c2c50", 16), "ambient_sound": {"sound_id": i("venus_wind")}, "music": {"sound": {"sound_id": i("music_venus")}, "min_delay": 1800, "max_delay": 5000, "replace_current_music": True}}, "spawners": {}, "spawn_costs": {}, "carvers": {}, "features": ft})
    c0 = -.8+.4*k; ent.append({"biome": i(n), "parameters": {"temperature": 0.0, "humidity": 0.0, "continentalness": [round(c0-.2, 3), round(c0+.2, 3)], "erosion": 0.0, "weirdness": 0.0, "depth": 0.0, "offset": 0.0}})
dump(D+"dimension/venus.json", {"type": i("venus"), "generator": {"type": "minecraft:noise", "settings": i("venus"), "biome_source": {"type": "minecraft:multi_noise", "biomes": ent}}})
dump(D+"loot_table/chests/venus_probe.json", {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [e("data_crystal", 1, 1, 1)]}, {"rolls": {"type": "minecraft:uniform", "min": 3, "max": 5}, "entries": [e("titanium_plate", 4, 2, 6), e("superconductor", 2, 1, 2), e("iridium_ingot", 2, 1, 3), e("coolant_cell", 4, 1, 3), e("earth_record", 2, 1, 1), e("solar_wing", 1, 1, 1)]}]})
print("venus ok")
# мягкое свечение лавового фонтана
y_, x_ = np.mgrid[0:64, 0:64]; d_ = np.hypot(x_-31.5, y_-31.5)/31.5; g_ = np.zeros((64, 64, 4), "uint8"); g_[..., :3] = 255; g_[..., 3] = (np.clip(np.clip(1-d_, 0, 1)**1.8*.75+np.clip(1-d_*2.2, 0, 1)**.7*.45, 0, 1)*255).astype("uint8")
import os as os_; from PIL import Image as Im_; os_.makedirs(A+"textures/misc", exist_ok=True); Im_.fromarray(g_, "RGBA").save(A+"textures/misc/lava_glow.png"); dump(A+"textures/misc/lava_glow.png.mcmeta", {"texture": {"blur": True, "clamp": True}})
