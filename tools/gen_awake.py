"""3.4.0: пробуждение марсиан - облики пяти ролей, открытый саркофаг, печать друга, достижения."""
exec(open("tools/gen_server.py").read())
# --- одна модель, у каждой роли своя одежда
ROLES = [("5a1e24", "842c30", "b04038", "d4644a", "f09468", "3a2a14", "6a4a1c", "a07828", "d8a840", "f8dc90"),   # хранитель: алое и золото
         ("1c4030", "2c6040", "428458", "64a870", "98d09a", "4a3018", "74502a", "a07840", "c8a464", "ecd49c"),   # садовница: зелень
         ("33302e", "524a44", "786858", "9c8a70", "c4b090", "7a3410", "a85018", "dc7a28", "f8a850", "ffd890"),   # инженер: рабочая роба
         ("9a9cb0", "bcc0cc", "dadde4", "eef0f4", "ffffff", "1c5a68", "2c8290", "48aeb8", "80d4d8", "c4f4f4"),   # врач: белое
         ("1c1840", "2c2860", "443c86", "6256ac", "8c80d0", "141030", "241c50", "3c3078", "6050a8", "a090e0"),   # звездочёт: ночь
         ("7a4a20", "a86a2c", "d8963e", "f0bc64", "ffe4a4", "1c5a68", "2c8290", "48aeb8", "80d4d8", "c4f4f4"),   # дети
         ("1c5a68", "2c8290", "48aeb8", "80d4d8", "c4f4f4", "8a3c18", "b85820", "e8802c", "f8a848", "ffd080")]
for r_, pal in enumerate(ROLES):
    MP["robe"], MP["cloth"] = list(pal[:5]), list(pal[5:]); rr = _r.Random(900+r_); tex_ = np.array(Image.open(A+"textures/entity/martian.png")).copy()
    for pv, rot_, c, (u, v_, w, h, d) in MGEOM["martian"]:
        for nm, a_, b_, fw, fh in (("up", u+d, v_, w, d), ("down", u+d+w, v_, w, d), ("right", u, v_+d, d, h), ("front", u+d, v_+d, w, h), ("left", u+d+w, v_+d, d, h), ("back", u+2*d+w, v_+d, w, h)):
            f_ = mface(c[0], fw, fh, nm, rr)
            if c[0] == "mskin" and nm == "front" and (w, h, d) == (7, 7, 7): f_[5, 2:5] = rgb("5a323c"); f_[4, 0] = f_[4, 6] = rgb("d8a840"); f_[6, 3] = c_(MP["mskin"], 1)   # рот и роспись на скулах
            if c[0] == "glow": f_[:] = rgb("2f8ea0"); f_[0, 0] = rgb("bff4fa")
            if c[0] == "robe" and nm in ("front", "back") and h > 6: f_[:, w//2] = f_[:, w//2]*.82; f_[-3, :] = f_[-3, :]*.85
            tex_[b_:b_+fh, a_:a_+fw, :3] = np.clip(f_, 0, 255)
    Image.fromarray(tex_).save(A+f"textures/entity/martian_{r_}.png")
gl = np.array(Image.open(A+"textures/entity/martian_glow.png")).copy(); gl[..., :3] = gl[..., :3]*np.array([.18, .52, .56]); Image.fromarray(gl.astype("uint8")).save(A+"textures/entity/martian_glow.png")
egg("martian_spawn_egg", "b27a7c", "48aeb8"); dump(A+"models/item/martian_spawn_egg.json", json.loads(json.dumps(crawl_model).replace("dust_crawler", "martian")))
# --- печать друга: слово, которое забыли стражи
art("friend_seal", ["......yy........", "....yyGGyy......", "...yGGggGGy.....", "..yGgccccgGy....", "..yGcCWWCcGy....", ".yGgcWWWWcgGy...", ".yGgcWccWcgGy...", ".yGgcWWWWcgGy...", "..yGcCWWCcGy....", "..yGgccccgGy....", "...yGGggGGy.....", "....yyGGyy......", "....rRyyRr......", "....rR..Rr......", "....r....r......"], {"y": "5a3a1c", "G": "deb058", "g": "b8843a", "c": "1c5a68", "C": "48aeb8", "W": "c4f4f4", "r": "842c30", "R": "c86a4c"})
# --- саркофаг со сдвинутой крышкой
o_ = json.load(open(A+"models/block/sarcophagus.json")); base_ = [e_ for e_ in o_["elements"] if e_["to"][1] <= 9]; T_ = {"s": "#s", "t": "#t"}
def fc(uv, t): return {"uv": uv, "texture": "#"+t}
def box_(a, b): return {"from": a, "to": b, "faces": {**{d_: fc([1, 5, 15, 12], "s") for d_ in ("north", "south", "east", "west")}, "up": fc([0, 0, 16, 2], "s"), "down": fc([0, 0, 16, 16], "s")}}
o_["elements"] = [box_([0, 0, 0], [16, 2, 16]), box_([0, 2, 0], [16, 9, 2]), box_([0, 2, 14], [16, 9, 16]), box_([0, 2, 2], [2, 9, 14]), box_([14, 2, 2], [16, 9, 14]),
    {"from": [1, 9, 7], "to": [15, 12, 21], "rotation": {"origin": [8, 9, 14], "axis": "x", "angle": -45}, "faces": {**{d_: fc([1, 1, 15, 4], "s") for d_ in ("north", "south", "east", "west")}, "up": fc([0, 0, 16, 16], "t"), "down": fc([0, 0, 16, 16], "s")}}]
dump(A+"models/block/sarcophagus_open.json", o_)
state("sarcophagus", {f"facing={d},open={q}": {"model": i("block/sarcophagus"+("_open" if q == "true" else "")), **({"y": r} if r else {})} for d, r in (("north", 0), ("east", 90), ("south", 180), ("west", 270)) for q in ("false", "true")})
# --- достижения
adv("awakening", "new_world", "friend_seal", code, "challenge"); adv("river_folk", "awakening", "ancient_lantern", code, "goal"); adv("trade_martian", "river_folk", "ancient_coin", code); adv("wet_feet", "river_folk", "clay_doll", code, "challenge")
dump(D+"loot_table/entities/martian.json", {"type": "minecraft:entity", "pools": []})
print("awake ok")
