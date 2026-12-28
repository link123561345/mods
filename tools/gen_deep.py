"""2.5.0: подземелья, их блоки и добыча, блеск предметов, колея, белая обшивка ракеты."""
exec(open("tools/gen_more.py").read())
SUNP = ["6a3a2c", "9a5a34", "c8863c", "e2ac50", "f4d484", "fff0bc"]; SD = "56302a"
sb = grain(brick(SUNP, SD), 301, .03)
cr = crack(crack(sb.copy(), 302, "3c1f20", "f4d484", 12), 303, "3c1f20", "f4d484", 10)
cv = canvas(SUNP, 2); bevel(cv, 0, 0, 15, 15, SUNP, 3); bevel(cv, 2, 2, 13, 13, SUNP, 1)
for y in range(16):
    for x in range(16):
        dx, dy = x-7.5, y-7.5; r = (dx*dx+dy*dy)**.5; w = np.arctan2(dy, dx)/np.pi*4
        if r < 2.6: cv[y, x] = rgb("fff0bc" if dx+dy < 0 else "f4b444")
        elif r < 5.6 and abs(w-round(w)) < .2: cv[y, x] = rgb("f4d484" if dx+dy < 0 else "c8863c")
cv = grain(cv, 304, .03)
lamp = canvas(SUNP, 1); bevel(lamp, 0, 0, 15, 15, SUNP, 2); rect(lamp, 3, 3, 12, 12, rgb("f8a83c")); rect(lamp, 4, 4, 11, 11, rgb("ffcf6a")); rect(lamp, 6, 6, 9, 9, rgb("fff6d0"))
for k in range(3, 13): lamp[k, 7] = lamp[7, k] = lamp[k, 7]*.55+rgb("fff0bc")*.45
for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)): lamp[y, x] = c_(SUNP, 1)
sp = canvas(SUNP, 2)
for x in range(16): sp[:, x] = c_(SUNP, [0, 2, 4, 3, 1, 3, 4, 3, 1, 3, 4, 2, 1, 3, 2, 0][x])
rect(sp, 0, 0, 15, 0, c_(SUNP, 4)); rect(sp, 0, 1, 15, 1, c_(SUNP, 1)); rect(sp, 0, 14, 15, 14, c_(SUNP, 3)); rect(sp, 0, 15, 15, 15, c_(SUNP, 0))
st_ = canvas(SUNP, 2); bevel(st_, 0, 0, 15, 15, SUNP, 3); bevel(st_, 3, 3, 12, 12, SUNP, 2); bevel(st_, 6, 6, 9, 9, SUNP, 4)
rune = new["mars_bricks"]*.62; rect(rune, 2, 2, 13, 13, rgb("3a2230")); bevel(rune, 1, 1, 14, 14, ["2a1620", "3a2230", "4e2e3a", "6a3f46", "8a5650"], 2, False)
for y, r_ in enumerate(["..X..XXX..", "..X....X..", "XXXXX..XX.", "..X.......", "..X..X.X..", ".....XXX..", ".XX....X..", ".X...XXX..", ".XXX...X..", "..........."]):
    for x, ch in enumerate(r_[:10]):
        if ch == "X": rune[3+y, 3+x] = rgb("8ff5ff" if (x+y) % 3 else "3cc4e8")
crumb = crack(crack(cv.copy()*.94, 311, "3c1f20", "fff0bc", 13), 312, "3c1f20", "f4d484", 11)
vent = new["ancient_tile"].copy(); rect(vent, 3, 3, 12, 12, rgb("0d1418"))
for y in (4, 6, 8, 10): rect(vent, 3, y, 12, y, rgb("48706a")); rect(vent, 3, y+1, 12, y+1, rgb("1c2c30"))
for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)): vent[y, x] = rgb("a8ffe0")
WH = ["6a6875", "8b8994", "c4c6d0", "dcdde4", "eeeef3", "ffffff"]
def plating(seed, mark=None):
    a = canvas(WH, 3); a = grain(a, seed, .02)
    for x0, y0, x1, y1 in ((0, 0, 15, 7), (0, 8, 15, 15)): bevel(a, x0, y0, x1, y1, WH, 3)
    for x, y in ((2, 2), (13, 2), (2, 5), (13, 5), (2, 10), (13, 10), (2, 13), (13, 13)): a[y, x] = rgb("8b8994")
    if mark == "stripe": rect(a, 4, 10, 11, 11, rgb("e8853a")); rect(a, 4, 12, 11, 12, rgb("c2562a"))
    if mark == "worn": blend(a, tnoise(8, seed+4) > .7, "a8887c", .55)
    return a
for n, a in {"sun_brick": sb, "cracked_sun_brick": cr, "carved_sun_brick": cv, "sun_lamp": lamp, "rune_block": rune, "crumbling_brick": crumb, "vent_tile": vent}.items(): save("block", n, a); model(n, "cube_all", {"all": n}); both(n)
save("block", "sun_pillar", sp); save("block", "sun_pillar_top", st_); model("sun_pillar", "cube_column", {"side": "sun_pillar", "end": "sun_pillar_top"}); item_block("sun_pillar")
state("sun_pillar", {"axis=y": {"model": i("block/sun_pillar")}, "axis=x": {"model": i("block/sun_pillar"), "x": 90, "y": 90}, "axis=z": {"model": i("block/sun_pillar"), "x": 90}})
s1 = crack(sb.copy(), 321, "56302a", "fff0bc", 8); s2 = sb.copy(); blend(s2, tnoise(8, 322) > .72, "d3773c", .5)
save("block", "sun_brick_1", s1); save("block", "sun_brick_2", s2); [model(f"sun_brick_{k}", "cube_all", {"all": f"sun_brick_{k}"}) for k in (1, 2)]
state("sun_brick", {"": [{"model": i("block/sun_brick"), "weight": 6}, {"model": i("block/sun_brick_1")}, {"model": i("block/sun_brick_2")}]})
for k, m in enumerate((None, "stripe", "worn")): save("block", "rocket_plating"+(f"_{k}" if k else ""), plating(330+k, m)); model("rocket_plating"+(f"_{k}" if k else ""), "cube_all", {"all": "rocket_plating"+(f"_{k}" if k else "")})
state("rocket_plating", {"": [{"model": i("block/rocket_plating"), "weight": 7}, {"model": i("block/rocket_plating_1")}, {"model": i("block/rocket_plating_2")}]}); item_block("rocket_plating")
import glob as _g
for f_ in _g.glob(A+"blockstates/mars_brick_stairs.json")+_g.glob(A+"models/*/mars_brick_stairs*.json"):
    t_ = open(f_).read().replace("mars_brick_stairs", "sun_brick_stairs").replace("mars_bricks", "sun_brick"); open(f_.replace("mars_brick_stairs", "sun_brick_stairs"), "w").write(t_)
# саркофаг и урна
sc = soft(["4a2c30", "6a4038", "8a5648", "a87058", "c49070"], 341, .2, .7); top = sc.copy(); bevel(top, 0, 0, 15, 15, ["4a2c30", "6a4038", "8a5648", "a87058", "c49070"], 2, False)
for y, r_ in enumerate(["......GG........", ".....GyyG.......", ".....GyyG.......", "......GG........", "....GGGGGG......", "...G.GGGG.G.....", "...G.GggG.G.....", "....GGggGG......", ".....GGGG.......", ".....GGGG.......", ".....G..G.......", ".....G..G......."]):
    for x, ch in enumerate(r_):
        if ch != ".": top[2+y, x+1] = rgb({"G": "c8863c", "y": "fff0bc", "g": "8ff5ff"}[ch])
side = sc.copy(); rect(side, 0, 3, 15, 3, rgb("4a2c30")); rect(side, 0, 5, 15, 5, rgb("c8863c")); rect(side, 0, 13, 15, 13, rgb("c8863c"))
for x in (2, 7, 12): rect(side, x, 7, x+1, 11, rgb("3a2230")); side[8, x] = rgb("48c8a4")
save("block", "sarcophagus_top", top); save("block", "sarcophagus_side", side)
f = lambda uv, t, c=None: {"uv": uv, "texture": "#"+t, **({"cullface": c} if c else {})}
boxmodel("sarcophagus", [
 el([0, 0, 0], [16, 9, 16], {**{d: f([0, 7, 16, 16], "s", d) for d in ("north", "south", "east", "west")}, "down": f([0, 0, 16, 16], "s", "down"), "up": f([0, 0, 16, 16], "s")}),
 el([1, 9, 1], [15, 13, 15], {**{d: f([1, 1, 15, 5], "s") for d in ("north", "south", "east", "west")}, "up": f([0, 0, 16, 16], "t")})], {"s": "sarcophagus_side", "t": "sarcophagus_top", "particle": "sarcophagus_side"})
state("sarcophagus", {f"facing={d}": {"model": i("block/sarcophagus"), **({"y": r} if r else {})} for d, r in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}); item_block("sarcophagus")
CL = ["5a2a26", "8a4030", "b05c3c", "cc7c4c", "e8a468"]; ur = soft(CL, 351, .3, .6)
for y, c in ((3, "3a2230"), (4, "f4d484"), (9, "3a2230")): rect(ur, 0, y, 15, y, rgb(c))
for x in range(16): ur[6+(abs(x % 4-2)), x] = rgb("f4d484"); ur[11+(x % 2), x] = rgb("48c8a4")
save("block", "clay_urn", ur); ut = canvas(CL, 3); bevel(ut, 3, 3, 12, 12, CL, 2); rect(ut, 6, 6, 9, 9, rgb("1d1218")); save("block", "clay_urn_top", ut)
ring = lambda a, b, v: {**{d: f([a, v, b, v+0], "s") for d in ()}}
def ubox(x0, y0, x1, y1): return el([x0, y0, x0], [x1, y1, x1], {**{d: f([x0, 16-y1, x1, 16-y0], "s") for d in ("north", "south", "east", "west")}, "up": f([x0, x0, x1, x1], "t"), "down": f([x0, x0, x1, x1], "t")})
boxmodel("clay_urn", [ubox(5, 0, 11, 1), ubox(3, 1, 13, 10), ubox(5, 10, 11, 12), ubox(4, 12, 12, 14)], {"s": "clay_urn", "t": "clay_urn_top", "particle": "clay_urn"}); both("clay_urn")
NEWB = ["sun_brick", "cracked_sun_brick", "carved_sun_brick", "sun_lamp", "rune_block", "vent_tile", "sun_pillar", "rocket_plating", "sun_brick_stairs", "sarcophagus"]
for n in NEWB: lt(n, {"type": "minecraft:item", "name": i(n)})
dump(D+"loot_table/blocks/crumbling_brick.json", {"type": "minecraft:block", "pools": []})
more(R+"data/minecraft/tags/block/mineable/pickaxe.json", NEWB+["crumbling_brick"])
for k in ("block", "item"): more(R+f"data/minecraft/tags/{k}/stairs.json", ["sun_brick_stairs"])
shaped("sun_brick", ["OO", "OO"], {"O": "ochre_stone"}, 4); shaped("carved_sun_brick", ["S", "S"], {"S": "sun_brick"}, 2); shaped("sun_lamp", [" S ", "SAS", " S "], {"S": "sun_brick", "A": "aurorite_crystal"}, 2)
shaped("sun_pillar", ["S", "S", "S"], {"S": "sun_brick"}, 3); shaped("sun_brick_stairs", ["S  ", "SS ", "SSS"], {"S": "sun_brick"}, 4); smelt("cracked_sun_brick", "sun_brick", "cracked_sun_brick", .1, False)
shaped("rocket_plating", ["TQT", "QTQ", "TQT"], {"T": "titanium_plate", "Q": "minecraft:quartz"}, 16)
# --- добыча
def tb(n): return e("martian_tablet", 1, fns=[{"function": "minecraft:set_components", "components": {i("tablet"): n}}])
U = lambda a, b_: {"type": "minecraft:uniform", "min": a, "max": b_}
good = [e("titanium_ingot", 9, 2, 6), e("ancient_coin", 9, 2, 5), e("oxygen_canister", 7, 1, 3), e("data_crystal", 6), e("aurorite_crystal", 6, 2, 5), e("sun_idol", 5), e("clay_doll", 5), e("star_shard", 4, 1, 2), e("helium_crystal", 4, 1, 3), e("minecraft:gold_ingot", 6, 2, 6), e("minecraft:diamond", 3, 1, 2), e("minecraft:emerald", 3, 1, 3)]
chest("sun_temple", [{"rolls": U(3, 6), "entries": good}, {"rolls": 1, "entries": [tb(7)]}])
chest("sun_treasure", [{"rolls": U(5, 8), "entries": good}, one("star_shard", 1, 1, 3), {"rolls": 1, "entries": [e("rover_core"), e("minecraft:golden_apple", 2), e("minecraft:diamond", 2, 2, 4)]}])
tech = [e("titanium_plate", 9, 2, 8), e("copper_plate", 7, 2, 8), e("fuel_cell", 6, 1, 3), e("rover_battery", 5), e("cable", 7, 4, 12), e("oxygen_canister", 8, 1, 4), e("solar_wing", 2), e("drill_head", 2), e("rover_chassis", 2), e("data_crystal", 5), e("helium_crystal", 5, 1, 3)]
chest("ark", [{"rolls": U(4, 7), "entries": tech}]); chest("ark_bridge", [{"rolls": 1, "entries": [tb(8)]}, {"rolls": U(5, 8), "entries": tech}, one("rover_core"), one("data_crystal", 1, 1, 2)])
chest("catacomb", [{"rolls": U(3, 5), "entries": good}, {"rolls": 1, "entries": [tb(9), {"type": "minecraft:empty", "weight": 2}]}]); chest("catacomb_lord", [{"rolls": 1, "entries": [tb(10)]}, {"rolls": U(5, 8), "entries": good}, one("star_shard", 1, 2, 4)])
dump(D+"loot_table/blocks/clay_urn.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:alternatives", "children": [{"type": "minecraft:item", "name": i("clay_urn"), "conditions": [silk]}, {"type": "minecraft:group", "children": [{"type": "minecraft:empty", "weight": 34}, e("ancient_coin", 26, 1, 3), e("minecraft:brick", 20, 1, 3), e("minecraft:bone", 12, 1, 2), e("oxyfruit", 8, 1, 2), e("clay_doll", 6), e("aurorite_crystal", 6), e("sun_idol", 2), e("star_shard", 1)]}]}]}]})
dump(D+"loot_table/entities/high_sentinel.json", {"type": "minecraft:entity", "pools": [one("breath_amulet"), one("star_shard", 1, 2, 4), one("titanium_ingot", 1, 4, 9), one("data_crystal", 1, 1, 2)]})
for n in ("spark", "twin", "atlas", "nomad"):
    p_ = D+f"loot_table/chests/derelict_{n}.json"; o = json.load(open(p_)); o["pools"][2] = {"rolls": U(1, 2), "entries": [record(k) for k in range(9, 17)]}; dump(p_, o)
p_ = D+"loot_table/chests/earth_fragment.json"; o = json.load(open(p_)); o["pools"].append({"rolls": 1, "entries": [{"type": "minecraft:empty", "weight": 8}]+[record(k) for k in range(9, 17)]}); dump(p_, o)
# --- структуры
for n, step, sp_, se, salt, b_ in (("sun_temple", "surface_structures", 30, 13, 90412277, ["rust_plains", "dune_sea", "table_mountains", "salt_flats"]), ("ark", "surface_structures", 36, 16, 55120934, ["rust_plains", "dune_sea", "salt_flats", "tharsis_highlands", "polar_cap"]), ("catacombs", "underground_structures", 28, 12, 13377720, ["rust_plains", "table_mountains", "salt_flats", "tharsis_highlands", "dune_sea"])):
    tag("worldgen/biome", "has_"+n, b_); dump(D+f"worldgen/structure/{n}.json", {"type": i("ruin"), "kind": n, "biomes": "#"+i("has_"+n), "step": step, "spawn_overrides": {}, "terrain_adaptation": "none"})
    dump(D+f"worldgen/structure_set/{n}.json", {"structures": [{"structure": i(n), "weight": 1}], "placement": {"type": "minecraft:random_spread", "salt": salt, "spacing": sp_, "separation": se}})
tag("worldgen/structure", "ruins", ["sun_temple", "ark", "catacombs"])
inside = lambda n: {"done": {"trigger": "minecraft:location", "conditions": {"player": [{"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"location": {"structures": i(n)}}}]}}}
adv("sun_temple", "not_first", "carved_sun_brick", inside("sun_temple")); adv("ark", "not_first", "hull_plating", inside("ark")); adv("catacombs", "not_first", "sarcophagus", inside("catacombs")); adv("guardian", "sun_temple", "breath_amulet", has("breath_amulet"), "challenge")
# --- предметы
PAL["S"] = "8ff5ff"
sprite("breath_amulet", ["....33....33....", "...3..3..3..3...", "..3....33....3..", "..3..........3..", "...3........3...", "....3......3....", ".....3HLLH3.....", ".....HLMMKH.....", "....HLMSSKJH....", "....HLSWWVJH....", "....HKSWVVJH....", "....HKKVVJJH....", ".....HJJJIH.....", "......HHHH......"]); item_flat("breath_amulet")
base_ = np.array(Image.open(A+"textures/item/oxygen_canister.png").convert("RGBA"))
blue = [(y, x) for y in range(16) for x in range(16) if base_[y, x, 3] and base_[y, x, 2] > 150 and int(base_[y, x, 2])-int(base_[y, x, 0]) > 60]; ys = sorted({y for y, _ in blue})
ov = []
for k in range(1, 5):
    a = base_.copy()
    for y, x in blue:
        if y < ys[0]+len(ys)*k/4: a[y, x, :3] = (43, 40, 52)
    Image.fromarray(a).save(A+f"textures/item/oxygen_canister_{k}.png"); item_flat(f"oxygen_canister_{k}"); ov.append({"predicate": {i("drained"): (.2, .45, .7, .95)[k-1]}, "model": i(f"item/oxygen_canister_{k}")})
item_flat("oxygen_canister"); m_ = json.load(open(A+"models/item/oxygen_canister.json")); m_["overrides"] = ov; dump(A+"models/item/oxygen_canister.json", m_)
def shimmer(name, tint_="fff6d0", hold=46):
    p_ = A+f"textures/item/{name}.png"; a = np.array(Image.open(p_).convert("RGBA")).astype(float)[:16]; fr = [a]
    for k in range(9):
        b_ = a.copy()
        for y in range(16):
            for x in range(16):
                d = abs(x+y-(k*4-2)); g = .75 if d < 1 else .38 if d < 2.1 else 0
                if a[y, x, 3] and g and a[y, x, :3].sum() > 150: b_[y, x, :3] = a[y, x, :3]*(1-g)+rgb(tint_)*g
        fr.append(b_)
    Image.fromarray(np.vstack(fr).clip(0, 255).astype("uint8")).save(p_); dump(p_+".mcmeta", {"animation": {"frametime": 2, "frames": [{"index": 0, "time": hold}]+list(range(1, 10))}})
for n, t_, h_ in (("data_crystal", "e0ffff", 40), ("helium_crystal", "ffffff", 52), ("star_shard", "ffffff", 30), ("navigation_core", "e0ffff", 44), ("sun_idol", "fff6d0", 60), ("fuel_cell", "fff0bc", 64), ("rover_core", "e0ffff", 48), ("earth_record", "c0f0ff", 56), ("breath_amulet", "ffffff", 50), ("rover_battery", "d0ffd8", 70)): shimmer(n, t_, h_)
# колея: отпечатки грунтозацепов, прозрачный край
tr = np.zeros((16, 16, 4), "uint8")
for y in range(16):
    for x in range(1, 15):
        k = (y+abs(x-8)//2) % 4; al = 150 if k < 2 else 70
        if x in (1, 14): al = 60 if k < 2 else 110
        tr[y, x] = (*((70, 30, 26) if k < 2 else (124, 62, 42)), al)
Image.fromarray(tr).save(A+"textures/entity/rover_track.png")
print("deep ok")
