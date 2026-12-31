"""Концовка: блоки раны и якорей, огурцы, экипаж, мир осколков, достижения."""
import os
if os.path.exists("src/main/resources/data/pocketsun/worldgen/biome/earth_wound.json"): os.remove("src/main/resources/data/pocketsun/worldgen/biome/earth_wound.json")
exec(open("tools/gen_eleven.py").read())
# ====================================================================== ложе и якоря
swirl("wound_core", ["3c1008", "7c2008", "b84010", "f08820"], 12001); swirl("wound_core_on", ["f8b030", "ffd868", "fff0b0", "ffffff"], 12002); pulse("wound_core_on", .78, t=3)
a = canvas(["2c2830"], 0); bevel(a, 0, 0, 15, 15, ["141218", "201c24", "2c2830", "443c48", "6c6070"], 2); [rect(a, 3+k*4, 6, 4+k*4, 9, "c88838") for k in range(3)]; save("block", "wound_side", a)
WS = {**SX, "plate": "wound_side", "particle": "wound_side"}; PL = fa("#plate")
for on in (0, 1):
    cr = [el([0, 0, 0], [16, 3, 16], PL), el([2, 3, 2], [14, 5, 14], D_), glowing(el([4, 5, 4], [12, 5.8, 12], {f: {"texture": "#pool", "uv": [2, 2, 14, 14]} for f in allf}), 1)]
    cr += [el([x, 3, z], [x+3, 8.6, z+3], PL) for x in (.5, 12.5) for z in (.5, 12.5)]+[el([x+.6, 8.6, z+.6], [x+2.4, 9.4, z+2.4], GO_) for x in (.5, 12.5) for z in (.5, 12.5)]
    if on: cr += [glowing(el([5.4, 6.4, 5.4], [10.6, 11.6, 10.6], {f: {"texture": "#pool", "uv": [3, 3, 13, 13]} for f in allf}), 1), {**el([5, 7.6, 5], [11, 8.4, 11], GO_), "rotation": {"origin": [8, 8, 8], "axis": "x", "angle": 22.5}}]
    boxmodel("earth_cradle"+("_on" if on else ""), cr, {**WS, "pool": "wound_core"+("_on" if on else "")})
state("earth_cradle", {f"full={'true' if on else 'false'}": {"model": i("block/earth_cradle"+("_on" if on else ""))} for on in (0, 1)}); item_block("earth_cradle")
# у каждого якоря свой цвет: Тарас, Ингрид, Самир, Юн, Анна
WHO = ["5cd060", "f0a040", "58c8f8", "c088ff", "ff6870"]
for k, c in enumerate(WHO):
    dk = ["%02x%02x%02x" % tuple(int(v*q) for v in rgb(c)) for q in (.22, .32, .45, .6)]; lt_ = ["%02x%02x%02x" % tuple(int(v+(255-v)*q) for v in rgb(c)) for q in (0, .3, .6, .95)]
    swirl(f"anchor_{k}", dk, 12010+k); swirl(f"anchor_{k}_on", lt_, 12020+k); pulse(f"anchor_{k}_on", .76, t=4)
    for on in (0, 1):
        P = {f: {"texture": "#pool", "uv": [4, 2, 12, 14]} for f in allf}
        boxmodel(f"earth_anchor_{k}"+("_on" if on else ""), [el([2, 0, 2], [14, 2, 14], PL), el([4, 2, 4], [12, 4, 12], M_), glowing(el([6, 4, 6], [10, 19, 10], P), on)]
            +[el([x, 2, z], [x+1.6, 17+(on*2), z+1.6], D_) for x in (3.4, 11) for z in (3.4, 11)]+[el([3, 9+on, 3], [13, 10.2+on, 13], GO_) if 0 else el([3.2, 16.4+on*2, 3.2], [12.8, 18+on*2, 12.8], M_)]
            +[{**el([-1.4, 5.6, 7], [17.4, 7.2, 9], GO_), "rotation": {"origin": [8, 6.4, 8], "axis": "y", "angle": 45}}, {**el([7, 5.6, -1.4], [9, 7.2, 17.4], GO_), "rotation": {"origin": [8, 6.4, 8], "axis": "y", "angle": 45}}]
            +([glowing(el([6.6, 20.4, 6.6], [9.4, 26, 9.4], P), 1)] if on else []), {**WS, "pool": f"anchor_{k}"+("_on" if on else "")})
state("earth_anchor", {f"lit={'true' if on else 'false'},who={k}": {"model": i(f"block/earth_anchor_{k}"+("_on" if on else ""))} for on in (0, 1) for k in range(5)}); item_block("earth_anchor", "earth_anchor_3_on")
# ====================================================================== огурцы: плеть на колышке, цветы, потом плоды
for g_ in range(4):
    r_ = np.random.default_rng(77); a = np.zeros((16, 16, 3)); al = np.zeros((16, 16)); top = 11-g_*3
    def dot(x, y, c):
        if 0 <= x < 16 and 0 <= y < 16: a[y, x] = rgb(c); al[y, x] = 1
    for y in range(max(1, top-1), 16): dot(8, y, "8c6438" if y % 4 else "6c4a28")
    for y in range(top, 16):
        x = int(round(8+4.2*np.sin(y*.75))); dot(x, y, "3c8c34"); dot(x+(1 if y % 2 else -1), y, "2c6c28")
        if y % 3 == 0:
            for dx, dy, c in ((-2, 0, "58b048"), (-3, 0, "48a03c"), (-2, -1, "78cc60"), (-3, 1, "38842f"), (2, 1, "58b048"), (3, 1, "48a03c"), (2, 0, "78cc60"), (3, 2, "38842f")): dot(x+dx, y+dy, c)
    if g_ == 2: [dot(x, y, c) for x, y, c in ((4, 7, "ffe040"), (5, 7, "fff088"), (11, 10, "ffe040"), (12, 10, "fff088"), (6, 13, "ffe040"))]
    if g_ == 3:
        for x, y in ((3, 6), (11, 5), (12, 10), (5, 11)):
            for q in range(4): dot(x, y+q, "4ca03c" if q % 2 else "3c8830"); dot(x+1, y+q, "78c858" if q % 2 else "64b848")
            dot(x, y+4, "f0e080")
    save("block", f"cucumbers_{g_}", a, al); dump(A+f"models/block/cucumbers_{g_}.json", {"parent": "minecraft:block/crop", "render_type": "minecraft:cutout", "textures": {"crop": i(f"block/cucumbers_{g_}")}})
state("cucumbers", {f"age={g_}": {"model": i(f"block/cucumbers_{g_}")} for g_ in range(4)})
ic = Icon()
for t in range(11):
    x, y = 3+t, 12-t*.85+1.4*np.sin(t*.3)
    for d_, c in ((-1, "8cd868"), (0, "5cb048"), (1, "3c8834"), (2, "28682a")): ic.px(int(round(x+d_*.4)), int(round(y+d_)), c if (t+d_) % 4 else "a8e484")
ic.px(14, 3, "2c5c20").px(14, 2, "3c7c2c").px(3, 13, "e8dc70"); ic.save("cucumber"); item_flat("cucumber")
lt("cucumbers", {"type": "minecraft:item", "name": i("cucumber")})
# ====================================================================== экипаж: пять обычных людей в рабочих комбинезонах
def skin(k, skin_, hair, suit, trim, eye, style):
    im = np.zeros((64, 64, 4)); r_ = np.random.default_rng(500+k)
    def box(x, y, w, h, c, n=.05):
        for yy in range(y, y+h):
            for xx in range(x, x+w): im[yy, xx, :3] = np.clip(np.array(rgb(c))*(1+n*(r_.random()*2-1)), 0, 255); im[yy, xx, 3] = 255
    def px(x, y, c): im[y, x, :3] = rgb(c); im[y, x, 3] = 255
    box(0, 0, 32, 16, skin_, .03); box(8, 0, 8, 8, hair, .12); box(24, 8, 8, 6 if style != "long" else 8, hair, .12)
    for x0 in (0, 16): box(x0, 8, 8, 3, hair, .12); box(x0+(0 if x0 else 4) if 0 else x0, 11, 3 if x0 == 0 else 8, 2, hair, .12)
    box(16, 11, 8, 5, skin_, .03); box(21, 8, 3, 5, hair, .12); box(8, 8, 8, 2, hair, .12); px(8, 10, hair); px(15, 10, hair)
    for ex in (9, 13): px(ex, 12, "ffffff" if ex == 9 else eye); px(ex+1, 12, eye if ex == 9 else "ffffff")
    for ex in (9, 10, 13, 14): px(ex, 11, shade_(hair, .8))
    px(11, 13, shade_(skin_, .84)); px(12, 13, shade_(skin_, .84)); [px(x, 14, shade_(skin_, .62)) for x in (11, 12)]
    if style == "beard": box(8, 13, 8, 3, hair, .12); px(11, 14, shade_(skin_, .6)); px(12, 14, shade_(skin_, .6)); box(5, 12, 3, 4, hair, .12); box(16, 12, 3, 4, hair, .12)
    if style == "long": box(0, 11, 3, 5, hair, .12); box(21, 11, 3, 5, hair, .12); box(56, 8, 8, 8, hair, .1); box(32, 8, 2, 8, hair, .1); box(54, 8, 2, 8, hair, .1)
    if style == "cap": box(40, 0, 8, 8, trim, .05); box(40, 8, 8, 2, trim, .05); box(32, 8, 8, 2, trim, .05); box(48, 8, 16, 2, trim, .05)
    if style == "glasses":
        for x in (9, 10, 13, 14): px(x+32, 12, "a8d8f0")
        for x in (8, 11, 12, 15): px(x+32, 12, "383840")
    box(16, 16, 24, 16, suit); box(20, 20, 8, 1, trim); box(23, 21, 2, 9, shade_(suit, .8)); box(16, 30, 24, 1, "3c3430"); px(23, 30, "e8c068"); px(24, 30, "e8c068"); box(21, 23, 2, 2, trim); box(33, 22, 6, 4, trim); px(35, 23, "ffffff"); px(36, 24, "ffffff")
    for ax, ay in ((40, 16), (32, 48)): box(ax, ay, 16, 16, suit); box(ax, ay+5, 16, 1, trim); box(ax, ay+13, 16, 3, skin_, .03); box(ax+8, ay, 4, 4, skin_, .03)
    for lx, ly in ((0, 16), (16, 48)): box(lx, ly, 16, 16, shade_(suit, .82)); box(lx, ly+12, 16, 4, "3c3430"); box(lx, ly+8, 16, 1, trim)
    os.makedirs(A+"textures/entity", exist_ok=True); Image.fromarray(im.astype("uint8")).save(A+f"textures/entity/crew_{k}.png")
skin(0, "e0ac84", "6c4424", "d87830", "f4e4c0", "3c6c3c", "beard"); skin(1, "f4d0b4", "e8c878", "8c7458", "f0b050", "3c78a8", "long"); skin(2, "b07850", "1c1410", "e8ecf0", "48a8d8", "3c2414", "glasses")
skin(3, "f0c8a0", "181418", "5c5c8c", "c088ff", "241814", "cap"); skin(4, "e8b896", "8c3020", "384860", "ff6870", "4c7c50", "long")
# ====================================================================== записи: сороковая, у раны Земли
state("expedition_log", {f"facing={f},log={n}": {"model": i("block/expedition_log"), "y": y} for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)) for n in range(1, 41)})
# ====================================================================== мир осколков
dt = json.load(open(D+"dimension_type/station.json")); dt.update({"effects": i("earth"), "ambient_light": .14}); dump(D+"dimension_type/earth.json", dt)
dump(BIO+"earth_wound.json", {"has_precipitation": False, "temperature": 0.8, "downfall": 0.0, "effects": {"fog_color": 0, "sky_color": 0, "water_color": int("3c8cc8", 16), "water_fog_color": int("08243c", 16), "particle": {"options": {"type": "minecraft:ash"}, "probability": .006}, **mus("music_station")}, "spawners": {}, "spawn_costs": {}, "carvers": {}, "features": []})
dump(D+"dimension/earth.json", {"type": i("earth"), "generator": {"type": "minecraft:flat", "settings": {"biome": i("earth_wound"), "lakes": False, "features": False, "layers": [{"block": "minecraft:air", "height": 1}], "structure_overrides": []}}})
adv("earth", "whole_system", "earth_cradle", code, "challenge"); adv("five_anchors", "earth", "earth_anchor", code, "challenge"); adv("sixth", "five_anchors", "system_core", code, "challenge"); adv("home", "sixth", "minecraft:lantern", code, "challenge"); adv("watered", "home", "cucumber", code)
dump(D+"damage_type/shard.json", {"message_id": "pocketsun.shard", "scaling": "never", "exhaustion": 0.1, "effects": "burning"}); more("src/main/resources/data/minecraft/tags/damage_type/bypasses_armor.json", ["shard"])
print("ending ok")
