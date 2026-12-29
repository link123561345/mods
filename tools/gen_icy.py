"""8.0.0: Энцелад, Уран, Миранда, Титания, Нептун, Тритон, Протей, усилители энергии, «Наутилус», седьмой уровень, сердце системы."""
import os
I_ZONES = {"enceladus": ("enceladus_snow", "enceladus_stripes", "enceladus_craters"), "miranda": ("miranda_plains", "miranda_corona", "miranda_verona"), "titania": ("titania_plains", "titania_canyon", "titania_basin"), "triton": ("triton_rind", "triton_cap", "triton_lakes"), "proteus": ("proteus_plains", "proteus_pharos", "proteus_edges")}
for n in ["uranus_clouds", "neptune_clouds", *[z for l in I_ZONES.values() for z in l]]:
    if os.path.exists(f"src/main/resources/data/pocketsun/worldgen/biome/{n}.json"): os.remove(f"src/main/resources/data/pocketsun/worldgen/biome/{n}.json")
exec(open("tools/gen_kronian.py").read()); R = "src/main/resources/"
# ====================================================================== породы
ENI = ["a8c8d8", "c4dce8", "dcecf4", "f0f8fc", "ffffff"]; ENR = ["3c444c", "505a64", "68747e", "84909a", "a4b0b8"]; MII = ["70747c", "8c9098", "a8acb2", "c6c8cc", "e6e6e8"]; TAR = ["5c5048", "766860", "92837a", "b0a198", "d0c4bc"]
TRI = ["6c7c78", "889a94", "a8b8b0", "c8d4ca", "ecf2e8"]; PRO = ["1c1a1a", "2a2726", "3a3634", "4e4946", "666058"]
IB = {"enceladus_ice": crack(soft(ENI, 9001, .22, .7), 9002, "7ca8c4", "ffffff", 5), "enceladus_snow": pits(soft(["e0eaf2", "ebf2f8", "f4f8fc", "fbfdff", "ffffff"], 9005, 0, .6), 9006, 5, .94, 1.02), "enceladus_rock": pits(soft(ENR, 9009, .2, .85), 9010, 7, .76, 1.16), "vent_silica": crack(pits(soft(["b8b0a0", "d0c8b8", "e4decf", "f4f0e6", "ffffff"], 9013, .3, .8), 9014, 6, .82, 1.04), 9015, "8c8474", "ffffff", 4),
      "miranda_ice": crack(pits(soft(MII, 9017, .25, .85), 9018, 6, .80, 1.10), 9019, "545860", "f0f2f4", 6), "miranda_frost": pits(soft(["a4a8ae", "b8bcc0", "ccced2", "dee0e2", "f2f2f4"], 9021, 0, .65), 9022, 6, .90, 1.04), "titania_rock": crack(pits(soft(TAR, 9025, .30, .85), 9026, 7, .78, 1.12), 9027, "40362f", "e4d8d0", 5), "titania_dust": pits(soft(["8c7e76", "a2948b", "b8aaa2", "ccc0b8", "e2d8d2"], 9029, 0, .6), 9030, 5, .92, 1.05),
      "triton_ice": pits(soft(TRI, 9033, .15, .85), 9034, 9, .80, 1.10), "nitrogen_snow": pits(soft(["e8b8b4", "f0c8c2", "f6d8d2", "fbe8e2", "fff8f4"], 9037, 0, .6), 9038, 5, .94, 1.03), "triton_soot": pits(soft(["2c2628", "3c3436", "50464a", "6c6062", "94868a"], 9041, 0, .8), 9042, 7, .80, 1.2), "proteus_rock": crack(pits(soft(PRO, 9045, .25, .9), 9046, 8, .72, 1.2), 9047, "0c0a0a", "7c746c", 5), "proteus_dust": pits(soft(["2c2928", "3c3835", "4c4743", "5e5852", "747068"], 9049, 0, .7), 9050, 6, .84, 1.12)}
for n, a in IB.items(): new[n] = grain(a, 9090, .025); save("block", n, new[n])
# полосатый лёд корон Миранды, тигровый лёд, дно с конкрециями
a = soft(MII, 9053, .1, .7)
for y in range(16): a[y] = a[y]*(1.16 if y % 8 in (1, 2) else .70 if y % 8 in (5, 6) else .96)
new["miranda_ridge_ice"] = grain(a, 9054, .02); save("block", "miranda_ridge_ice", new["miranda_ridge_ice"])
a = np.zeros((16, 16, 3)); al = np.full((16, 16), .86); r_ = rnd(9057)
for y in range(16):
    for x in range(16):
        w_ = np.sin(x*np.pi/8*1+1.5*np.sin(y*np.pi/8))+.6*np.sin(y*np.pi/4+x*np.pi/8); a[y, x] = rgb(["2c7ca4", "4ca8cc", "84d4ec", "c0f0fc", "ffffff"][int(np.clip((w_+1.6)/3.2*4.6+(r_[y, x]-.5)*.8, 0, 4))])
save("block", "tiger_ice", a, al)
a = np.array(KB["titan_mud"]) if False else soft(["20201f", "2c2b2a", "3a3836", "4a4744", "5c5854"], 9061, .1, .8)
for cx, cy, r in ((4, 4, 2.6), (11, 3, 2.0), (8, 10, 3.0), (13, 12, 1.9), (2, 12, 2.0)):
    for y in range(16):
        for x in range(16):
            d = np.hypot((x-cx+8) % 16-8, (y-cy+8) % 16-8)
            if d < r: a[y, x] = rgb(["f0c8a0", "c08c60", "8c5c40", "5c3a2c"][int(min(3, d/r*2.6+((x-cx)+(y-cy) > 0)*.9))])
save("block", "nodule_bed", a)
IO = {"germanium_ore": (["f4fff4", "a4c0b0", "4c6c60"], "gem", "enceladus_rock"), "niobium_ore": (["ffffff", "b0b8e8", "4c5498"], "lump", "miranda_ice"), "yttrium_ore": (["fffff0", "e4dc9c", "8c8444"], "gem", "titania_rock"), "scandium_ore": (["fff8ec", "f0b488", "a05c34"], "gem", "triton_ice"), "vanadium_ore": (["f0fcff", "68b8d8", "245c80"], "lump", "proteus_rock")}
for n, (p, s_, b_) in IO.items(): save("block", n, ore3(p, s_, b_))
for n in [*IB, *IO, "miranda_ridge_ice", "nodule_bed"]: model(n, "cube_all", {"all": n}); both(n)
model("tiger_ice", "cube_all", {"all": "tiger_ice"}, "translucent"); both("tiger_ice")
for n in IB: dump(A+f"blockstates/{n}.json", {"variants": {"": [{"model": i("block/"+n), "y": y} for y in (0, 90, 180, 270)]}})
def geyser_top(name, base, ring, core):
    a = np.array(new[base]).copy()
    for y in range(16):
        for x in range(16):
            d = np.hypot(x-7.5, y-7.5)+.5*np.sin(np.arctan2(y-7.5, x-7.5)*5)
            if d < 2.4: a[y, x] = rgb(core[0] if d < 1.2 else core[1])
            elif d < 5.2: a[y, x] = rgb(ring[int(min(3, (d-2.4)/2.8*4))])
    save("block", name+"_top", a); model(name, "cube_bottom_top", {"top": name+"_top", "side": base, "bottom": base}); both(name)
geyser_top("cryo_geyser", "enceladus_ice", ["ffffff", "c8f4ff", "8cdcf4", "5cb4d8"], ("08243c", "1c5c84")); geyser_top("nitrogen_geyser", "nitrogen_snow", ["1c181a", "383032", "6c5c5e", "a88c8c"], ("0c0a10", "2c2430"))
# ====================================================================== металлы и плиты
SK = ["0e2830", "1c4450", "34687a", "5c98a8", "98ccd4", "e0fafa"]; CA = ["0c4a54", "14808c", "28bcc0", "6ce8e0", "b4fff4", "ffffff"]; NP = ["0c1450", "1c30a0", "3c5cf0", "7c9cff", "c0d4ff", "ffffff"]; AB = ["080c24", "141c44", "243068", "3c4c94", "6478c0", "a8b8ec"]
def glowblock(name, p, seed, k):
    a = np.zeros((16, 16, 3)); r_ = rnd(seed)
    for y in range(16):
        for x in range(16):
            v_ = np.sin(x*np.pi/8*k+1.6*np.sin(y*np.pi/8))+np.sin(y*np.pi/8*k+1.6*np.sin(x*np.pi/8+1)); a[y, x] = c_(p, int(np.clip((v_+2)/4*4.6+.4+(r_[y, x]-.5)*.7, 0, 5)))
    bevel(a, 0, 0, 15, 15, p, 4, False); save("block", name, a); pulse(name, .78, t=6)
glowblock("caelium_block", CA, 9203, 1); glowblock("neptunium_block", NP, 9207, 2)
def plating(name, p, trim, seed): a = canvas(p, 2); bevel(a, 0, 0, 7, 7, p, 2); bevel(a, 8, 0, 15, 7, p, 3); bevel(a, 0, 8, 15, 15, p, 2); rect(a, 0, 7, 15, 7, rgb(trim)); [a.__setitem__((y, x), rgb(trim)) for x, y in ((2, 10), (13, 10), (2, 13), (13, 13))]; save("block", name, grain(a, seed, .02))
plating("skysteel_plating", SK, "6ce8e0", 9211); plating("abyssal_plating", AB, "3c5cf0", 9213)
a = canvas(SK, 0); bevel(a, 0, 0, 15, 15, SK, 3); rect(a, 2, 2, 13, 13, c_(SK, 0)); bevel(a, 3, 3, 12, 12, SK, 1)
for k in range(3): rect(a, 4+k*3, 4, 5+k*3, 11, rgb(("28bcc0", "b4fff4", "28bcc0")[k]))
save("block", "skysteel_panel", a); pulse("skysteel_panel", .72, t=7)
IM = ["caelium_block", "neptunium_block", "skysteel_plating", "abyssal_plating", "skysteel_panel"]
for n in IM: model(n, "cube_all", {"all": n}); both(n)
families(("skysteel_plating", "abyssal_plating")); R = "src/main/resources/"
# ====================================================================== станки
def ibase(): a = canvas(SK, 1); bevel(a, 0, 0, 15, 15, SK, 3); rect(a, 2, 2, 13, 13, c_(SK, 2)); [bevel(a, x, y, x+2, y+2, CA, 3) for x in (0, 13) for y in (0, 13)]; return a
a = ibase(); [rect(a, 4, y, 11, y, c_(SK, 0)) for y in (6, 8, 10)]; rect(a, 3, 3, 12, 3, rgb("6ce8e0")); save("block", "ice_side", grain(a, 9221, .02)); a = ibase(); bevel(a, 3, 3, 12, 12, SK, 3); rect(a, 6, 6, 9, 9, c_(SK, 0)); rect(a, 7, 7, 8, 8, rgb("b4fff4")); save("block", "ice_top", grain(a, 9222, .02))
a = canvas(SK, 3); bevel(a, 0, 0, 15, 15, SK, 4); save("block", "ice_metal", grain(a, 9223, .03)); save("block", "ice_dark", grain(canvas(SK, 0), 9224, .06)); a = canvas(CA, 2); bevel(a, 0, 0, 15, 15, CA, 3); save("block", "ice_trim", grain(a, 9225, .03))
IX = {"metal": "ice_metal", "dark": "ice_dark", "gold": "ice_trim", "side": "ice_side", "top": "ice_top", "particle": "ice_side"}
def swirl(nm, c0_, seed, f=.8):
    a = np.zeros((16, 16, 3)); r_ = rnd(seed)
    for y in range(16):
        for x in range(16): a[y, x] = rgb(c0_[int(np.clip(1.6+1.5*np.sin(x*f+1.2*np.sin(y*.7))+(r_[y, x]-.5), 0, 3))])
    save("block", nm, a)
for nm, c0_, seed in (("brine_core", ["1c3c4c", "28505f", "346474", "44788a"], 1), ("brine_core_on", ["58b8d8", "94e4f4", "d0fbff", "ffffff"], 2), ("field_core", ["1c2c30", "283c40", "344c50", "446064"], 3), ("field_core_on", ["28bcc0", "6ce8e0", "b4fff4", "ffffff"], 4), ("anti_core", ["1c1430", "281c44", "362858", "48386c"], 5), ("anti_core_on", ["c83cf0", "f07cff", "ffc8ff", "ffffff"], 6)): swirl(nm, c0_, 9230+seed)
for n in ("brine_core_on", "field_core_on", "anti_core_on"): pulse(n, .74, t=3)
def catcher(on): return [base_(3), el([6.5, 3, 6.5], [9.5, 8, 9.5], D_), el([3, 8, 3], [13, 9, 13], M_), glowing(el([5, 9, 5], [11, 10, 11], {f: {"texture": "#pool", "uv": [4, 4, 12, 11]} for f in allf}), on)]+[el([x0, 9, z0], [x1, 13, z1], M_) for x0, z0, x1, z1 in ((2, 1, 14, 2.4), (2, 13.6, 14, 15), (1, 2, 2.4, 14), (13.6, 2, 15, 14))]+[el([x0, 13, z0], [x1, 15, z1], GO_) for x0, z0, x1, z1 in ((1, 0, 15, 1), (1, 15, 15, 16), (0, 1, 1, 15), (15, 1, 16, 15))]
def field(on): return [base_(3), glowing(el([5.5, 3, 5.5], [10.5, 16, 10.5], {f: {"texture": "#pool", "uv": [4, 3, 12, 16]} for f in allf}), on)]+[q for k in range(3) for q in (el([1.5, 4.4+k*4, 1.5], [14.5, 6+k*4, 4.4], GO_), el([1.5, 4.4+k*4, 11.6], [14.5, 6+k*4, 14.5], GO_), el([1.5, 4.4+k*4, 4.4], [4.4, 6+k*4, 11.6], GO_), el([11.6, 4.4+k*4, 4.4], [14.5, 6+k*4, 11.6], GO_))]+[el([x, 3, z], [x+1.4, 16, z+1.4], M_) for x in (1, 13.6) for z in (1, 13.6)]
for nm, f_, t_ in (("geyser_station", pump, "brine_core"), ("diamond_catcher", catcher, "field_core"), ("field_generator", field, "field_core")):
    for on in (0, 1): boxmodel(nm+("_on" if on else ""), f_(on), {**IX, "pool": t_+("_on" if on else "")})
    lit4(nm)
for on, nm in ((0, "annihilation_reactor"), (1, "annihilation_reactor_on")): boxmodel(nm, reactor(on), {**IX, "core": "anti_core_on" if on else "anti_core", "coil": "ice_trim"})
lit4("annihilation_reactor")
fr = {}
for on in (0, 1):
    s_ = "_on" if on else ""; a = ibase(); rect(a, 2, 2, 13, 13, rgb("060a14"))
    # коллайдер: кольцо разгона и две встречные частицы
    for y in range(2, 14):
        for x in range(2, 14):
            d = np.hypot(x-7.5, y-7.5); an = np.arctan2(y-7.5, x-7.5)
            if abs(d-5.2) < .62: a[y, x] = rgb(("ffffff" if abs(np.sin(an*2)) > .93 else "9c8cff") if on else "343058")
            elif d < 1.6: a[y, x] = rgb("ffffff" if on else "343058")
            elif on and (abs(y-7.5) < .6 or abs(x-7.5) < .6) and d < 4.4: a[y, x] = rgb("6ce8e0")
    fr["particle_collider"+s_] = lamp_(a, on, "58ff8c")
    a = ibase(); rect(a, 3, 2, 12, 13, rgb("060a14"))
    for k in range(5): rect(a, 4, 11-k*2, 11, 11-k*2, rgb(["1c30a0", "3c5cf0", "5ca8ff", "9cd8ff", "ffffff"][k] if on else "1c2440"))
    fr["energy_vault"+s_] = lamp_(a, on, "58ff8c")
for n, a in fr.items(): save("block", n+"_front", a)
for n in ("particle_collider_on", "energy_vault_on"): pulse(n+"_front", .74, t=3)
for n in ("particle_collider", "energy_vault"):
    for s_ in ("", "_on"): dump(A+f"models/block/{n}{s_}.json", {"parent": "minecraft:block/orientable", "textures": {"front": i(f"block/{n}{s_}_front"), "side": i("block/ice_side"), "top": i("block/ice_top")}})
    lit4(n)
IS = ["geyser_station", "diamond_catcher", "field_generator", "particle_collider", "annihilation_reactor", "energy_vault"]
# сверхпроводящий кабель: та же форма, другая оплётка
a = np.zeros((16, 16, 3))
for y in range(16):
    for x in range(16): a[y, x] = rgb(["0e2830", "28bcc0", "e0fafa", "ffffff", "6ce8e0", "14808c"][min(abs(y-7), 5) if (x//4) % 2 else (min(abs(y-7), 5)+1) % 6])
save("block", "super_cable", a); pulse("super_cable", .82, t=5)
for n in ("block/cable_arm", "block/cable_core"): dump(A+f"models/{n.replace('cable', 'super_cable')}.json", json.loads(open(A+f"models/{n}.json").read().replace("block/cable\"", "block/super_cable\"")))
dump(A+"models/item/super_cable.json", json.loads(open(A+"models/item/cable.json").read().replace("block/cable\"", "block/super_cable\""))); dump(A+"blockstates/super_cable.json", json.loads(open(A+"blockstates/cable.json").read().replace("block/cable_", "block/super_cable_")))
# сердце системы: чаша на постаменте
boxmodel("system_core", [el([1, 0, 1], [15, 2, 15], M_), el([3, 2, 3], [13, 4, 13], D_), el([5, 4, 5], [11, 7, 11], GO_), el([2, 7, 2], [14, 8, 14], M_), glowing(el([4, 8, 4], [12, 8.6, 12], {f: {"texture": "#pool", "uv": [4, 4, 12, 12]} for f in allf}))]+[el([x0, 8, z0], [x1, 10, z1], GO_) for x0, z0, x1, z1 in ((2, 2, 14, 3.4), (2, 12.6, 14, 14), (2, 3.4, 3.4, 12.6), (12.6, 3.4, 14, 12.6))]+[el([x, 2, z], [x+1.4, 7, z+1.4], M_) for x in (2, 12.6) for z in (2, 12.6)], {**IX, "gold": "kronian_gold", "metal": "neptunium_block", "pool": "field_core_on"})
state("system_core", {"": {"model": i("block/system_core")}}); item_block("system_core")
# ====================================================================== предметы
cell_("uranus_gas", ("28808c", "74d8d8", "e0ffff")); cell_("neptune_gas", ("1c3ca8", "5c8cff", "d0e4ff")); cell_("geyser_brine", ("4c94b4", "b0e8f8", "ffffff")); cell_("liquid_nitrogen_cell", ("6c8cd8", "c0d4ff", "ffffff"), ("141c44", "3c4c94", "6478c0", "d8e4ff")); cell_("antimatter_cell", ("8c1cb8", "f07cff", "ffffff"), ("080c24", "243068", "6478c0", "c0d4ff"))
FR_ = ["................", ".....kk.........", "....kYYk..kk....", "...kYWYgkkYgk...", "...kYYggkYWgk...", "..kYWYggkYYgdk..", "..kYYgggkYggdk..", "..kYYggdkgggdk..", ".kkgggddkggddkk.", "kYkggdddkgddkYgk", "kYgkgddkkddkYWgk", "kYggkddkkdkYYggk", ".kggdkkkkkkggdk.", "..kgddk..kgddk..", "...kkk....kkk...", "................"]
art("caelium_fragment", FR_, {"k": "0c4a54", "W": "ffffff", "Y": "b4fff4", "g": "28bcc0", "d": "14808c"}); art("neptunium_fragment", FR_, {"k": "0c1450", "W": "ffffff", "Y": "c0d4ff", "g": "3c5cf0", "d": "1c30a0"})
art("superionic_ice", ["................", "......kkkkk.....", "....kkWWWWckk...", "...kWWWWcccckk..", "..kWWkWccccckck.", "..kWcckccckccck.", ".kWWccckckcccbk.", ".kWccccckccccbk.", ".kWcccckokcccbk.", ".kcccckcccokcbk.", ".kccckcccccckbk.", "..kckccccccbbk..", "..kkcccccbbbbk..", "...kkcbbbbbkk...", ".....kkkkkk.....", "................"], {"k": "14142c", "W": "9c9cc8", "c": "3c3c6c", "b": "242448", "o": "ffb860"})
art("storm_diamond", ["................", "................", ".......kk.......", "......kWWk......", ".....kWWWck.....", "....kWWWcccbk...", "...kWWWkccccbk..", "..kWWWcckcccbbk.", "..kWWccckcccbbk.", "...kcccckccbbk..", "....kccckcbbk...", ".....kcckbbk....", "......kckbk.....", ".......kkk......", "................", "................"], {"k": "2c7c8c", "W": "ffffff", "c": "b8f8f8", "b": "6cd4dc"})
art("sea_nodule", ["................", "................", "................", ".....kkkkk......", "...kkhWhhhkk....", "..khWhhmmhhmk...", "..khhmmmmmmmdk..", ".khhmmkmmmmmddk.", ".khmmmmmmkmmddk.", ".khmmmmmmmmmddk.", ".kmmmkmmmmmdddk.", "..kmmmmmkmdddk..", "..kkmmmmdddddk..", "....kkkdddkkk...", ".......kkk......", "................"], {"k": "1c1410", "h": "9c7458", "W": "f0c8a0", "m": "6c4c3c", "d": "44302a"})
art("biopolymer", ["................", "................", "...kkkkkkkkkk...", "..kWWWWWWWWWgk..", ".kWggWggWggWgdk.", ".kWWWWWWWWWWgdk.", ".kWgWggWggWggdk.", ".kWWWWWWWWWWgdk.", ".kWggWggWggWgdk.", ".kWWWWWWWWWWgdk.", ".kWgWggWggWggdk.", ".kgggggggggggdk.", "..kddddddddddk..", "...kkkkkkkkkk...", "................", "................"], {"k": "1c4438", "W": "c8fce0", "g": "78d8a8", "d": "3c9c74"})
def cael(src, name):                                                    # белая керамика становится небесной сталью, золото бирюзой
    a = np.array(Image.open(A+f"textures/item/{src}.png").convert("RGBA")).astype(float)[:16]; al = a[..., 3] > 0; out = np.zeros((16, 16, 3)); lum = a[..., :3].sum(2)/765; acc = al & (a[..., 0]-a[..., 2] > 50); met = al & ~acc
    for y, x in zip(*np.where(al)):
        if lum[y, x] < .20: out[y, x] = rgb("0a1c22"); continue
        m_ = acc if acc[y, x] else met; l0, l1 = lum[m_].min(), lum[m_].max(); k = (lum[y, x]-l0)/max(.05, l1-l0); out[y, x] = rgb(CA[1+int(k*4)]) if acc[y, x] else rgb(SK[1+int(k**1.1*4)])
    save("item", name, out, al.astype(float)); item_flat(name)
for s_, n in (("kronian_fin", "skysteel_fin"), ("kronian_nose_cone", "skysteel_nose_cone"), ("helion_engine", "superionic_engine"), ("superfluid_tank", "cryoconductor_tank"), ("uranus_navigation_core", "neptune_navigation_core"), ("helion_rod", "superionic_rod"), ("kronian_upgrade", "caelian_upgrade")): cael(s_, n)
tint("vacuum_filter", "biopolymer_filter", ["10342c", "1c6c54", "50c090", "a8f0cc", "ffffff"])
for m_, p_ in (("germanium", ["2c4038", "50706a", "88ac9c", "c4dccc", "fbfffb"]), ("niobium", ["2c3064", "50589c", "8890d0", "c0c8f4", "ffffff"]), ("yttrium", ["5c5628", "948c4c", "ccc484", "f0ecb8", "ffffee"]), ("scandium", ["643818", "a0643c", "dc9c70", "f8d0b0", "fff8f0"]), ("vanadium", ["143c54", "2c6c90", "58a8d0", "a8dcf4", "f4feff"])): tint("raw_titanium", "raw_"+m_, p_); tint("titanium_ingot", m_+"_ingot", p_); smelt(m_+"_ingot", "raw_"+m_, m_+"_ingot", 5)
tint("titanium_ingot", "cryoconductor_ingot", ["1c3c5c", "3c78a8", "78bce8", "c0ecff", "ffffff"]); tint("titanium_ingot", "skysteel_ingot", SK[1:]); tint("titanium_plate", "skysteel_plate", SK[1:]); tint("titanium_ingot", "caelium_ingot", CA[1:]); tint("titanium_ingot", "abyssal_ingot", AB[1:]); tint("titanium_ingot", "neptunium_ingot", NP[1:])
# усилители: катушка в рамке, чем выше уровень, тем больше витков горит
AP = [("7a4a28", "c08848", "f0c890", "ff7040"), ("5c3c78", "9c6cc8", "dcb8f8", "f0a0ff"), ("4c4c54", "84848c", "c4c4c8", "ff9030"), ("8c7038", "d8b868", "fbf2d8", "ffe060"), ("17244c", "4464a4", "a8ccf0", "34e0c4"), ("84828a", "cecccf", "ffffff", "ffd25a"), ("1c4450", "5c98a8", "e0fafa", "6ce8e0")]
for k, (d_, m_, l_, g_) in enumerate(AP):
    a = np.zeros((16, 16, 3)); al = np.zeros((16, 16)); al[1:15, 2:14] = 1; rect(a, 2, 1, 13, 14, rgb("14121a")); bevel(a, 3, 2, 12, 13, [d_, d_, m_, l_, l_, "ffffff"], 2); rect(a, 5, 4, 10, 11, rgb("0c0a12"))
    for j in range(7): y = 11-j; rect(a, 5, y, 10, y, (rgb(g_)*(1 if j % 2 == 0 else .62)) if j <= k else rgb("2c2834"))
    rect(a, 7, 4, 8, 11, rgb(l_)); al[0, 5:7] = al[0, 9:11] = al[15, 5:7] = al[15, 9:11] = 1
    for y in (0, 15): a[y, 5:7] = a[y, 9:11] = rgb(l_)
    save("item", f"amplifier_{k+1}", a, al); item_flat(f"amplifier_{k+1}")
egg("comb_jelly_spawn_egg", "b4e4f0", "ff9ce0"); item_flat("comb_jelly_spawn_egg")
# ====================================================================== инструменты: небесная сталь, три кольца разной ширины
exec(next(l for l in open("tools/gen_tools3d.py").read().split("\n") if l.startswith("def R(ax")))
SET["caelian"] = {"metal": ["14323c", "285464", "44808f", "74aebc", "b4e0e6"], "edge": ["14a0b0", "3ce0e0", "90fff4", "d4fffc", "ffffff"], "grip": ["080c1c", "101834", "1c2850", "2c3c74", "44589c"], "trim": ["1c30a0", "3c5cf0", "7c9cff", "b4c8ff", "ffffff"]}
GLOW |= {("caelian", "edge"), ("caelian", "trim")}
for m_, p_ in SET["caelian"].items(): texture("caelian", m_, p_)
def cshaft(top=11, low=-10):
    s = Shape("caelian"); s.box("grip", -.6, low, .6, top, .6)
    for k in range(3): s.box("edge", -.85, low+1.6+k*3, .85, low+2.0+k*3, .85, 45)
    return s.box("metal", -1.2, low-1.6, 1.2, low+.4, 1.2, 45).box("edge", -.5, low-2.8, .5, low-1.4, .5, 45)
s = cshaft(); s.box("metal", -1.6, 9.4, 1.6, 13.4, 1.5, 45).box("trim", -.9, 10.4, .9, 12.4, 1.75); halo(s, 7.4, 2.4); halo(s, 5.9, 1.7)
for d in (-1, 1): s.limb(d, d*1.5, 12.2, [(4.2, 1.7, .9, 0, "metal"), (4.4, 1.3, .7, 22.5, "metal"), (4.4, .8, .45, 45, "edge")]); s.limb(d, d*1.6, 14.2, [(3.0, .7, .5, 0, "trim"), (3.0, .5, .35, 22.5, "trim")])
s.save("caelian_pickaxe")
s = cshaft(); s.box("metal", -1.5, 8, 1.5, 13.4, 1.4).box("trim", -.8, 9.8, .8, 11.6, 1.65, 45); halo(s, 6.4, 2.4)
for d in (-1, 1): s.box("metal", d*3.4-1.9, 8.2, d*3.4+1.9, 13.2, .7).box("metal", d*5.6-1.0, 6.6, d*5.6+1.0, 14.8, .55).box("edge", d*6.9-.5, 5.8, d*6.9+.5, 15.6, .3)
s.save("caelian_axe")
s = cshaft(8); s.box("metal", -1.3, 5.8, 1.3, 8.4, 1.2, 45).box("metal", -3.0, 8.2, 3.0, 13.6, .5).box("trim", -.4, 8.6, .4, 14.6, .66).box("edge", -3.5, 8.6, -3.0, 13.4, .3).box("edge", 3.0, 8.6, 3.5, 13.4, .3).box("edge", -2.2, 13.6, 2.2, 14.8, .3).box("edge", -1.1, 14.8, 1.1, 16.2, .24); halo(s, 7.0, 2.2); s.save("caelian_shovel")
s = Shape("caelian"); s.box("grip", -.8, -10.4, .8, -5.4, .8); [s.box("edge", -.95, y, .95, y+.4, .95, 45) for y in (-9.4, -7.8, -6.4)]; s.box("trim", -.8, -12, .8, -10.2, .8, 45).box("metal", -4.2, -5.4, 4.2, -4.3, .9).box("trim", -4.8, -6.2, -3.8, -3.4, .7).box("trim", 3.8, -6.2, 4.8, -3.4, .7); halo(s, -3.0, 3.0)
s.box("metal", -1.6, -4.2, 1.6, 11, .5).box("edge", -2.6, -2.2, -1.6, 9.4, .28).box("edge", 1.6, -2.2, 2.6, 9.4, .28).box("trim", -.4, -3, .4, 12.6, .66).box("edge", -1.1, 11, 1.1, 13.4, .4).box("edge", -.5, 13.2, .5, 15.6, .28, 45); s.save("caelian_sword")
R = "src/main/resources/"
# ====================================================================== добыча и теги
IALL = [*IB, *IO, "miranda_ridge_ice", "nodule_bed", "tiger_ice", "cryo_geyser", "nitrogen_geyser"]; IDUST = ["enceladus_snow", "miranda_frost", "titania_dust", "nitrogen_snow", "triton_soot", "proteus_dust"]
for n in [*IB, "miranda_ridge_ice", "tiger_ice", "cryo_geyser", "nitrogen_geyser", *IM, *IS, "super_cable", "system_core"]: lt(n, {"type": "minecraft:item", "name": i(n)})
for m_ in ("germanium", "niobium", "yttrium", "scandium", "vanadium"): drop(m_+"_ore", "raw_"+m_, 1, 2)
drop("nodule_bed", "sea_nodule", 1, 3); mobloot("comb_jelly", ("minecraft:glow_ink_sac", 1, .4))
more(TG+"mineable/pickaxe.json", [n for n in [*IALL, *IM, *IS, "super_cable", "system_core"] if n not in IDUST]); more(TG+"mineable/shovel.json", IDUST)
for k in ("block", "item"): more(R+f"data/c/tags/{k}/ores.json", list(IO))
more(D+"tags/block/mars_ground.json", [n for n in IALL if "geyser" not in n])
for w_, l_ in (("enceladus", ["enceladus_rock", "enceladus_ice"]), ("miranda", ["miranda_ice", "miranda_ridge_ice"]), ("titania", ["titania_rock"]), ("triton", ["triton_ice"]), ("proteus", ["proteus_rock"])): tag("block", w_+"_ore_replaceables", l_)
more(D+"tags/block/needs_tier_6.json", ["germanium_ore"]); tag("block", "needs_tier_7", ["niobium_ore", "yttrium_ore", "caelium_block", "skysteel_plating", "skysteel_panel"]); tag("block", "needs_tier_8", ["scandium_ore", "vanadium_ore", "neptunium_block", "abyssal_plating"]); more(TG+"needs_diamond_tool.json", [*IO, *IM])
for k in range(1, 9): tagraw(D+f"tags/block/incorrect_for_tier_{k}.json", ["#"+i(f"needs_tier_{j}") for j in range(2, 9) if j > k])
for t_ in ("pickaxes", "axes", "shovels", "swords"): more(R+f"data/minecraft/tags/item/{t_}.json", ["caelian_"+t_[:-1]])
for k, l_ in enumerate((["amplifier_1"], ["amplifier_2"], ["amplifier_3"], ["amplifier_4"], ["amplifier_5", "rover_nautilus"], ["amplifier_6", "geyser_brine", "germanium_ingot", "biopolymer", "geyser_station"])): more(D+f"tags/item/tier_{k+1}.json", l_)
tag("item", "tier_7", ["amplifier_7", "uranus_gas", "superionic_ice", "storm_diamond", "caelium_fragment", "caelium_ingot", "superionic_rod", "niobium_ingot", "yttrium_ingot", "cryoconductor_ingot", "skysteel_ingot", "skysteel_plate", "skysteel_fin", "skysteel_nose_cone", "biopolymer_filter", "superionic_engine", "cryoconductor_tank", "neptune_navigation_core", "caelian_upgrade", *["caelian_"+k for k in ("pickaxe", "axe", "shovel", "sword")], "diamond_catcher", "field_generator", "particle_collider", "energy_vault", "super_cable", "caelium_block", "skysteel_plating", "skysteel_panel"])
tag("item", "tier_8", ["neptune_gas", "liquid_nitrogen_cell", "neptunium_fragment", "neptunium_ingot", "scandium_ingot", "vanadium_ingot", "abyssal_ingot", "antimatter_cell", "annihilation_reactor", "neptunium_block", "abyssal_plating", "system_core"])
# ====================================================================== рецепты
SP, SI_, CI, CC, YI, BP = "skysteel_plate", "skysteel_ingot", "caelium_ingot", "cryoconductor_ingot", "yttrium_ingot", "biopolymer"
AMPR = [("titanium_plate", "minecraft:redstone_block", "superconductor", "copper_plate"), ("phobosite_plate", "deimos_crystal", "amplifier_1", "phobosite_plate"), ("refractory_plate", "venus_crystal", "amplifier_2", "refractory_plate"), ("solar_steel_plate", "stellar_alloy", "amplifier_3", "solar_steel_plate"), ("galilean_plate", "magnet_coil", "amplifier_4", "galilean_plate"), ("ringsteel_plate", "kronium_ingot", "amplifier_5", "ringsteel_plate"), (SP, CI, "amplifier_6", CC)]
for k, (p_, g_, c__, s_) in enumerate(AMPR): shaped(f"amplifier_{k+1}", ["PGP", "SCS", "PGP"] if k < 3 else ["PSP", "GCG", "PSP"], {"P": p_, "G": g_, "C": c__, "S": s_} if p_ != s_ or k >= 3 else {"P": p_, "G": g_, "C": c__, "S": s_})
shaped("geyser_station", ["PCP", "GMG", "PFP"], {"P": RP, "C": "copper_plate", "G": DG, "M": "methane_pump", "F": MF_}); shaped("diamond_catcher", ["K K", "CGC", "PFP"], {"K": KI, "C": RCE, "G": DG, "P": RP, "F": MF_}); shaped("field_generator", ["PMP", "CKC", "PFP"], {"P": RP, "M": "magnet_coil", "C": CC, "K": KI, "F": MF_})
shaped("particle_collider", ["PMP", "CQC", "PKP"], {"P": RP, "M": "magnet_coil", "C": CC, "Q": "quantum_cascade", "K": KI}); shaped("annihilation_reactor", ["NAN", "CFC", "NAN"], {"N": "neptunium_ingot", "A": "abyssal_ingot", "C": CI, "F": "fusion_reactor"}); shaped("energy_vault", ["CSC", "SBS", "CSC"], {"C": CC, "S": SP, "B": "battery_bank"}); shaped("super_cable", ["PPP", "CCC", "PPP"], {"P": BP, "C": CC}, 16)
for n, a_ in (("caelium_block", CI), ("neptunium_block", "neptunium_ingot")): shaped(n, ["PPP", "PPP", "PPP"], {"P": a_}); shapeless(n[:-6]+"_from_block", [n], a_, 9)
shaped("skysteel_plating", ["PP", "PP"], {"P": SP}, 16); shaped("abyssal_plating", ["PP", "PP"], {"P": "abyssal_ingot"}, 16); shaped("skysteel_panel", ["PCP"], {"P": SP, "C": "storm_diamond"}, 8)
shaped("skysteel_fin", [" P", "PP", "PC"], {"P": SP, "C": CI}, 4); shaped("skysteel_nose_cone", [" P ", "PGP", "PCP"], {"P": SP, "G": DG, "C": CI}); shaped("biopolymer_filter", [" B ", "BIB", " B "], {"B": BP, "I": "iridium_ingot"}, 2)
shaped("superionic_engine", ["PCP", "MSM", "TPT"], {"P": SP, "C": CI, "M": "magnet_coil", "S": "superionic_ice", "T": CC}); shaped("cryoconductor_tank", ["TLT", "PGP", "TLT"], {"T": CC, "L": LHE, "P": SP, "G": DG}); shaped("neptune_navigation_core", ["YDY", "CKC", "YDY"], {"Y": YI, "D": "storm_diamond", "C": CI, "K": "uranus_navigation_core"})
shaped("caelian_upgrade", ["I I", " R ", "I I"], {"I": SI_, "R": TRD})
for k in ("pickaxe", "axe", "shovel", "sword"): rec(f"caelian_{k}", {"type": "minecraft:smithing_transform", "template": {"item": i("caelian_upgrade")}, "base": {"item": i("kronian_"+k)}, "addition": {"item": i(CI if k in ("pickaxe", "sword") else SI_)}, "result": {"id": i("caelian_"+k), "count": 1}})
shaped("system_core", ["MVE", "JAK", "CSN"], {"M": "stellar_alloy", "V": "refractory_ingot", "E": "earth_record", "J": "jovium_ingot", "A": "antimatter_cell", "K": KI, "C": CI, "S": "star_shard", "N": "neptunium_ingot"})
# ====================================================================== достижения
adv("amplifier", "assembly", "amplifier_1", code, "goal"); adv("nautilus", "europa", "rover_nautilus", code, "challenge"); adv("methane_rain", "titan", "liquid_methane_bucket", code, "goal")
adv("enceladus", "saturn", "enceladus_snow", code, "challenge"); adv("plume_ride", "enceladus", "cryo_geyser", code, "goal"); adv("enceladus_ocean", "enceladus", "vent_silica", code, "challenge")
adv("uranus", "rocket6", "uranus_gas", code, "challenge"); adv("diamond_rain", "uranus", "storm_diamond", code, "goal"); adv("caelium_fragment", "uranus", "caelium_fragment", code, "challenge"); adv("miranda", "uranus", "miranda_ice", code, "challenge"); adv("verona_edge", "miranda", "miranda_ridge_ice", code, "challenge"); adv("titania", "uranus", "titania_rock", code, "challenge")
adv("skysteel", "uranus", SI_, has(SI_), "goal"); adv("caelian_tools", "caelium_fragment", "caelian_pickaxe", has("caelian_pickaxe"), "goal"); adv("rocket7", "skysteel", "superionic_engine", code, "challenge")
adv("neptune", "rocket7", "neptune_gas", code, "challenge"); adv("dark_spot", "neptune", "abyssal_plating", code, "goal"); adv("neptunium_fragment", "neptune", "neptunium_fragment", code, "challenge"); adv("triton", "neptune", "nitrogen_snow", code, "challenge"); adv("nitrogen_geyser", "triton", "nitrogen_geyser", code, "goal"); adv("proteus", "neptune", "proteus_rock", code, "challenge"); adv("pharos", "proteus", "proteus_dust", code, "goal")
adv("antimatter", "neptunium_fragment", "antimatter_cell", has("antimatter_cell"), "goal"); adv("annihilation", "antimatter", "annihilation_reactor", has("annihilation_reactor"), "challenge"); adv("whole_system", "antimatter", "system_core", code, "challenge")
# ====================================================================== миры
for w_, fog, sky in (("uranus", "8cdce0", "1c5868"), ("neptune", "3468dc", "0a1c58")):
    dt = json.load(open(D+"dimension_type/jupiter.json")); dt["effects"] = i(w_); dump(D+f"dimension_type/{w_}.json", dt); shutil.copy(D+"worldgen/noise_settings/jupiter.json", D+f"worldgen/noise_settings/{w_}.json")
    o = json.load(open(BIO+"jupiter_clouds.json")); o["effects"].update({"fog_color": int(fog, 16), "sky_color": int(sky, 16), **mus("music_"+w_)}); dump(BIO+w_+"_clouds.json", o)
    o = json.load(open(D+"dimension/jupiter.json")); o["type"] = i(w_); o["generator"]["settings"] = i(w_); o["generator"]["biome_source"]["biome"] = i(w_+"_clouds"); dump(D+f"dimension/{w_}.json", o)
for w_ in I_ZONES: dt = json.load(open(D+"dimension_type/callisto.json")); dt.update({"effects": i(w_), "ambient_light": .05}); dump(D+f"dimension_type/{w_}.json", dt)
IRK = {"enceladus": seq(bed, below(48, put("enceladus_rock")), top_(cond(is_("enceladus_stripes"), seq(skin_(0, sm(.46, "enceladus_snow"), sm(-10.0, "tiger_ice", -.10)), skin_(3, sm(.10, "enceladus_snow"), put("tiger_ice")))), cond(is_("enceladus_craters"), skin_(1, sm(.35, "enceladus_ice"), put("enceladus_snow"))), skin_(4, sm(.86, "enceladus_ice"), put("enceladus_snow"))), put("enceladus_ice")),
       "miranda": seq(bed, top_(cond(is_("miranda_corona"), seq(skin_(0, sm(.40, "miranda_frost")), skin_(3, put("miranda_ridge_ice")))), cond(is_("miranda_verona"), seq(cond(yab(196), skin_(1, sm(-.4, "miranda_frost"))), *layers(230, 70, ["miranda_ice", "miranda_ice", "miranda_ridge_ice", "miranda_ice", "miranda_frost", "miranda_ice"]))), skin_(2, sm(.44, "miranda_ice"), put("miranda_frost"))), put("miranda_ice")),
       "titania": seq(bed, top_(cond(is_("titania_canyon"), seq(skin_(0, sm(.30, "titania_dust")), *layers(130, 60, ["titania_rock", "titania_rock", "titania_dust", "titania_rock", "ancient_ice", "titania_rock"]))), skin_(2, sm(.50, "titania_rock"), sm(-10.0, "ancient_ice", -.82), put("titania_dust"))), put("titania_rock")),
       "triton": seq(bed, top_(cond(is_("triton_cap"), skin_(3, sm(.72, "triton_ice"), sm(-10.0, "triton_soot", -.74), put("nitrogen_snow"))), cond(is_("triton_lakes"), skin_(1, sm(.24, "nitrogen_snow"), put("ancient_ice"))), skin_(1, sm(.62, "nitrogen_snow"), put("triton_ice"))), put("triton_ice")),
       "proteus": seq(bed, top_(cond(is_("proteus_edges"), skin_(0, sm(.55, "proteus_dust"))), skin_(2, sm(.38, "proteus_rock"), put("proteus_dust"))), put("proteus_rock"))}
hore("germanium", "germanium_ore", 6, 13, 6, 84, "enceladus_ore_replaceables"); hore("niobium", "niobium_ore", 6, 12, 10, 210, "miranda_ore_replaceables"); hore("yttrium", "yttrium_ore", 6, 12, 10, 130, "titania_ore_replaceables"); hore("scandium", "scandium_ore", 6, 12, 10, 100, "triton_ore_replaceables"); hore("vanadium", "vanadium_ore", 6, 12, 10, 130, "proteus_ore_replaceables")
IORE = {"enceladus": ["germanium"], "miranda": ["niobium"], "titania": ["yttrium"], "triton": ["scandium"], "proteus": ["vanadium"]}; IROCK = {"enceladus": "enceladus_ice", "miranda": "miranda_ice", "titania": "titania_rock", "triton": "triton_ice", "proteus": "proteus_rock"}
ILIFE = {"water_ambient": spawn(("comb_jelly", 12, 2, 4), ("glimfish", 5, 3, 5))}
for w_, zs in I_ZONES.items():
    rf = lambda part: {"type": i("galilean_relief"), "noise": i("galilean"), "world": w_, "part": part}; sea = w_ == "enceladus"
    for p_ in ("height", "zone")+(("floor", "roof") if sea else ()): dump(D+f"worldgen/density_function/{w_}/{p_}.json", flat2(rf(p_)))
    gr_ = df("y_clamped_gradient", from_y=0, to_y=256, from_value=.8, to_value=-.8); dep_ = add(gr_, i(w_+"/height"))
    body = mx(mul(5.0, add(gr_, i(w_+"/floor"))), mn(mul(5.0, dep_), mul(-5.0, add(gr_, i(w_+"/roof"))))) if sea else mn(mul(5.0, dep_), tun_)
    fin_ = add(body, df("y_clamped_gradient", from_y=0, to_y=9, from_value=1.2, to_value=0.0)); ns = json.loads(json.dumps(base_ns))
    ns["noise_router"].update({"continents": i(w_+"/zone"), "depth": dep_, "initial_density_without_jaggedness": mul(8.0, dep_), "final_density": df("squeeze", argument=mul(.64, df("interpolated", argument=df("blend_density", argument=fin_))))})
    ns["default_block"] = {"Name": i(IROCK[w_])}; ns["surface_rule"] = IRK[w_]
    if sea: ns["sea_level"] = 62; ns["default_fluid"] = {"Name": "minecraft:water", "Properties": {"level": "0"}}
    dump(D+f"worldgen/noise_settings/{w_}.json", ns); ent = []
    for k, n in enumerate(zs):
        ft = [[] for _ in range(11)]; ft[6] = [i("ore_"+x) for x in IORE[w_]]; ft[7] = [i("galilean_decor")]
        dump(BIO+n+".json", {"has_precipitation": False, "temperature": 0.8, "downfall": 0.0, "effects": {"fog_color": 0, "sky_color": 0, "water_color": int("2c94c0", 16), "water_fog_color": int("06283c", 16), **mus("music_ice")}, "spawners": ILIFE if sea else {}, "spawn_costs": {}, "carvers": {}, "features": ft})
        c0 = -.8+.4*k; ent.append({"biome": i(n), "parameters": {"temperature": 0.0, "humidity": 0.0, "continentalness": [round(c0-.2, 3), round(c0+.2, 3)], "erosion": 0.0, "weirdness": 0.0, "depth": 0.0, "offset": 0.0}})
    dump(D+f"dimension/{w_}.json", {"type": i(w_), "generator": {"type": "minecraft:noise", "settings": i(w_), "biome_source": {"type": "minecraft:multi_noise", "biomes": ent}}})
print("icy ok")
