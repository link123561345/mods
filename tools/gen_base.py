"""2.10.0: своя база (купола, шлюз, аккумулятор, бур, фитолампа, пульт), сейсмограф и кристаллы недр."""
exec(open("tools/gen_adastra_pack.py").read())
# --- станки
for lit in (0, 1):
    s_ = "_on" if lit else ""
    a = machine()
    for k in range(4):
        x0 = 3+(k % 2)*5; y0 = 3+(k//2)*4; rect(a, x0, y0, x0+4, y0+2, c_(STEEL, 0)); rect(a, x0+1, y0+1, x0+3, y0+1, rgb("7ce8ff" if lit else "2b2834")); rect(a, x0, y0+2, x0+4, y0+2, rgb("2a8cc0" if lit else "1d1a24"))
    a[4, 13] = rgb("58ff8c" if lit else "7c1030"); save("block", "battery_bank_front"+s_, a)
    a = frame(); rect(a, 2, 2, 13, 13, c_(STEEL, 0))
    for y in range(3, 13):
        for x in range(3, 13): a[y, x] = rgb(("ffd8f8" if (x+y) % 3 == 0 else "ff8ae0") if lit else ("5a4660" if (x+y) % 3 == 0 else "46364c")) if y % 3 != 2 else c_(STEEL, 1)
    save("block", "grow_lamp_bottom"+s_, a)
a = machine(False); rect(a, 2, 9, 13, 13, c_(STEEL, 1)); rect(a, 2, 12, 13, 13, rgb("c060b0")); [rect(a, x, 4, x, 7, c_(STEEL, 0)) for x in (4, 6, 8, 10, 12)]; save("block", "grow_lamp_side", a)
rot4 = lambda n, on: {f"facing={f},lit={l}": {"model": i("block/"+n+(on if l == "true" else "")), "y": y} for f, y in rots for l in ("false", "true")}
for s_ in ("", "_on"):
    dump(A+f"models/block/battery_bank{s_}.json", {"parent": "minecraft:block/orientable_with_bottom", "textures": {"front": i("block/battery_bank_front"+s_), "side": i("block/machine_side"), "top": i("block/machine_top"), "bottom": i("block/machine_bottom")}})
    model("grow_lamp"+s_, "cube_bottom_top", {"bottom": "grow_lamp_bottom"+s_, "top": "machine_top", "side": "grow_lamp_side"})
for n in ("battery_bank", "grow_lamp"): state(n, rot4(n, "_on")); item_block(n)
pulse("battery_bank_front_on", .8, t=9)
# --- бур: рама, мотор и сверло отдельно, потому что оно вращается
b_ = canvas(STEEL, 3)
for y in range(16):
    for x in range(16): b_[y, x] = c_(STEEL, 6 if (x+y) % 5 == 0 else 5 if (x+y) % 5 == 1 else 3 if (x+y) % 5 < 4 else 2)
rect(b_, 0, 12, 15, 15, rgb("f0a830")); save("block", "drill_bit", b_)
dk = canvas(STEEL, 2); bevel(dk, 0, 0, 15, 15, STEEL, 2); hazard(dk, 1, 3, 1, 14); rect(dk, 5, 6, 10, 10, c_(STEEL, 0)); rect(dk, 6, 7, 9, 9, rgb("f8b456")); save("block", "mining_drill_side", dk)
allf = S4+("up", "down"); fc = lambda t: {f: {"texture": t} for f in allf}
post = [el([x, 0, z], [x+3, 11, z+3], fc("#leg")) for x in (0, 13) for z in (0, 13)]; rail = [el([3, 1, z], [13, 3, z+2], fc("#leg")) for z in (0, 14)]+[el([x, 1, 3], [x+2, 3, 13], fc("#leg")) for x in (0, 14)]
boxmodel("mining_drill", post+rail+[el([0, 11, 0], [16, 16, 16], {**{f: {"texture": "#side", "cullface": f} for f in S4}, "up": {"texture": "#top", "cullface": "up"}, "down": {"texture": "#leg"}}), el([5, 9, 5], [11, 11, 11], fc("#leg"))], {"side": "mining_drill_side", "leg": "machine_bottom", "top": "machine_top", "particle": "mining_drill_side"})
bit = []
for k in range(7):
    w = 1+k*.55; e_ = el([8-w, -3+k*2, 8-w], [8+w, -1+k*2, 8+w], fc("#t")); e_["rotation"] = {"origin": [8, 0, 8], "axis": "y", "angle": [0, 22.5, 45, -22.5][k % 4]}; bit.append(e_)
bit.append(el([7, 11, 7], [9, 14, 9], fc("#t"))); boxmodel("drill_bit", bit, {"t": "drill_bit", "particle": "drill_bit"})
state("mining_drill", rot4("mining_drill", "")); item_block("mining_drill")
j_ = json.load(open(A+"models/block/mining_drill.json")); it = json.loads(json.dumps(j_)); it["textures"]["t"] = i("block/drill_bit"); it["elements"] += [{**e_, "faces": fc("#t")} for e_ in bit]; dump(A+"models/item/mining_drill.json", it)
# --- пульт базы
a = machine(False); rect(a, 1, 1, 14, 11, c_(STEEL, 0)); rect(a, 2, 2, 13, 10, rgb("0c2430"))
for x, y in ((5, 4), (6, 4), (7, 4), (4, 5), (8, 5), (4, 6), (8, 6), (5, 7), (6, 7), (7, 7)): a[y, x] = rgb("7cecff")
for x, h, c in ((10, 4, "58ff8c"), (11, 2, "f0a830"), (12, 5, "58ff8c")): rect(a, x, 9-h, x, 9, rgb(c))
rect(a, 3, 9, 8, 9, rgb("2a8cc0")); a[5, 6] = rgb("ffffff")
for x, col in ((3, "ea3a40"), (5, "f0a830"), (7, "58ff8c"), (10, "3cc4e8"), (12, "b090ff")): rect(a, x, 13, x, 13, rgb(col))
save("block", "base_monitor_front", a)
dump(A+"models/block/base_monitor.json", {"parent": "minecraft:block/orientable_with_bottom", "textures": {"front": i("block/base_monitor_front"), "side": i("block/machine_side"), "top": i("block/machine_top"), "bottom": i("block/machine_bottom")}})
state("base_monitor", {f"facing={f}": {"model": i("block/base_monitor"), "y": y} for f, y in rots}); item_block("base_monitor"); pulse("base_monitor_front", .82, t=8)
# --- сейсмограф
sg = canvas(STEEL, 2); bevel(sg, 0, 0, 15, 15, STEEL, 2); rect(sg, 0, 11, 15, 15, c_(STEEL, 3)); hazard(sg, 14, 14, 1, 14); [rect(sg, x, 12, x, 12, rgb(c)) for x, c in ((3, "58ff8c"), (5, "f0a830"), (12, "ea3a40"))]; save("block", "seismograph_side", sg)
boxmodel("seismograph", [el([0, 0, 0], [16, 5, 16], {**{f: {"texture": "#side", "cullface": f} for f in S4}, "up": {"texture": "#top"}, "down": {"texture": "#top", "cullface": "down"}}), el([0, 5, 5], [2, 13, 13], fc("#leg")), el([14, 5, 5], [16, 13, 13], fc("#leg")), el([6, 5, 1], [10, 7, 3], fc("#leg"))], {"side": "seismograph_side", "top": "machine_top", "leg": "machine_bottom", "particle": "seismograph_side"})
state("seismograph", {f"facing={f},powered={p}": {"model": i("block/seismograph"), "y": y} for f, y in rots for p in ("false", "true")}); item_block("seismograph")
# --- шлюзовая дверь: два светлых окна и жёлтые стрелки
dt = canvas(STEEL, 3); bevel(dt, 0, 0, 15, 15, STEEL, 4); bevel(dt, 3, 3, 12, 11, STEEL, 1); al = np.ones((16, 16))
for y in range(4, 11):
    for x in range(4, 12): dt[y, x] = rgb("bfeeff" if x+y < 12 else "7cc8e8"); al[y, x] = .55
rect(dt, 1, 13, 14, 14, rgb("2b2834")); hazard(dt, 13, 14, 1, 14); save("block", "pressure_door_top", dt, al)
db = canvas(STEEL, 3); bevel(db, 0, 0, 15, 15, STEEL, 4); bevel(db, 2, 2, 13, 9, STEEL, 3); bevel(db, 2, 11, 13, 13, STEEL, 2)
for k in range(4): db[3+k, 7-k:9+k] = rgb("f0a830")
for k in range(3): db[7, 5+k*2] = rgb("58ff8c")
save("block", "pressure_door_bottom", db)
for half in ("top", "bottom"):
    for hinge in ("left", "right"):
        for op in ("", "_open"): model(f"pressure_door_{half}_{hinge}{op}", f"door_{half}_{hinge}{op}", {"bottom": "pressure_door_bottom", "top": "pressure_door_top"}, "translucent")
dump(A+"blockstates/pressure_door.json", json.loads(open(A+"blockstates/airlock_door.json").read().replace("airlock_door", "pressure_door")))
ic = np.zeros((16, 16, 3)); ia = np.zeros((16, 16)); ic[0:16, 4:12] = 0; ia[0:16, 4:12] = 1
ic[1:8, 5:11] = np.array(dt)[2:16:2, 2:14:2]; ic[8:15, 5:11] = np.array(db)[1:15:2, 2:14:2]; save("item", "pressure_door", ic, ia); item_flat("pressure_door")
# --- кристалл недр
DEEP = ["3a0c1c", "8a1c24", "d8442c", "ff8a3c", "ffd070", "fff8d8"]
ob = soft(["241c2a", "302634", "40323e", "523f48", "655054"], 260, .2)
for cx, cy, h in ((4, 5, 4), (11, 4, 3), (7, 11, 4), (13, 12, 3), (2, 12, 2)):
    for dy in range(-h, h+1):
        for dx in range(-2, 3):
            q = abs(dx)*1.6+abs(dy)
            if q <= h and 0 <= cy+dy < 16 and 0 <= cx+dx < 16: ob[cy+dy, cx+dx] = c_(DEEP, 5 if q < 1 else 4 if dx < 0 and q < h-1 else 3 if q < h-1 else 1)
save("block", "depth_crystal_ore", ob); model("depth_crystal_ore", "cube_all", {"all": "depth_crystal_ore"}); both("depth_crystal_ore"); pulse("depth_crystal_ore", .6, t=9)
ci_ = np.zeros((16, 16, 3)); ca = np.zeros((16, 16))
for cx, top_, bot, w in ((5, 6, 14, 1.6), (11, 5, 14, 1.8), (8, 1, 15, 2.6)):
    for y in range(top_, bot+1):
        ww = min(w, (y-top_+1)*.9, (bot-y+1)*1.4)
        for x in range(16):
            d = x-cx
            if abs(d) <= ww: ci_[y, x] = c_(DEEP, 1 if abs(d) > ww-1 else 5 if d == -1 or y == top_+2 else 4 if d < 1 else 3 if (y+x) % 3 else 2); ca[y, x] = 1
save("item", "depth_crystal", ci_, ca); item_flat("depth_crystal")
# --- складные наборы: маленький купол на ящике
def kit(n, glass, deco):
    a = np.zeros((16, 16, 3)); al = np.zeros((16, 16)); p = lambda x, y, c: (a.__setitem__((y, x), rgb(c) if isinstance(c, str) else c), al.__setitem__((y, x), 1))
    for y in range(1, 10):
        for x in range(16):
            d = ((x-7.5)**2+((y-9)*.92)**2)**.5
            if d < 7.4: p(x, y, "1d1a24" if d > 6.5 else c_(STEEL, 5) if x in (7, 8) or abs(d-6) < .5 else glass[0] if x+y < 11 else glass[1])
    for y in range(10, 15):
        for x in range(1, 15): p(x, y, "1d1a24" if x in (1, 14) or y == 14 else c_(STEEL, 4) if y == 10 else ("f0a830" if (x+y) % 4 < 2 else "2b2834") if y == 12 else c_(STEEL, 3))
    for x, y, c in deco: p(x, y, c)
    save("item", n, a, al); item_flat(n)
kit("dome_kit", ("c0f0ff", "7cc0e0"), [(7, 11, "ffd070"), (8, 11, "ffd070"), (7, 9, "2b2834"), (8, 9, "2b2834"), (7, 8, "2b2834"), (8, 8, "2b2834")])
kit("greenhouse_kit", ("d0ffd8", "80d090"), [(4, 9, "3c8c40"), (4, 8, "7ce070"), (5, 9, "3c8c40"), (10, 9, "3c8c40"), (11, 8, "7ce070"), (11, 9, "3c8c40"), (3, 9, "3c8c40"), (12, 9, "3c8c40")])
a = np.zeros((16, 16, 3)); al = np.zeros((16, 16))
for y in range(4, 13):
    for x in range(0, 16): a[y, x] = rgb("1d1a24") if y in (4, 12) else c_(STEEL, 5) if x % 5 == 0 or y == 5 else c_(STEEL, 3) if y > 9 else rgb("c0f0ff" if (x+y) % 7 < 3 else "7cc0e0"); al[y, x] = 1
for y in range(3, 14):
    for x in (0, 1, 14, 15): a[y, x] = rgb("f0a830") if y in (3, 13) else c_(STEEL, 4 if x in (0, 14) else 2); al[y, x] = 1
save("item", "tunnel_kit", a, al); item_flat("tunnel_kit")
# --- добыча, теги, рецепты
BB = ["battery_bank", "grow_lamp", "mining_drill", "base_monitor", "seismograph"]
for n in BB: lt(n, {"type": "minecraft:item", "name": i(n)})
lt("pressure_door", {"type": "minecraft:item", "name": i("pressure_door"), "conditions": [{"condition": "minecraft:block_state_property", "block": i("pressure_door"), "properties": {"half": "lower"}}]})
drop("depth_crystal_ore", "depth_crystal", 1, 2)
more(R+"data/minecraft/tags/block/mineable/pickaxe.json", BB+["pressure_door", "depth_crystal_ore"]); more(R+"data/minecraft/tags/block/needs_diamond_tool.json", ["depth_crystal_ore"])
for k in ("block", "item"): more(R+f"data/minecraft/tags/{k}/doors.json", ["pressure_door"])
more(D+"tags/block/mars_ground.json", ["depth_crystal_ore"])
RS = "minecraft:redstone"
shaped("battery_bank", ["PCP", "RFR", "PCP"], {"P": "iron_plate", "C": "copper_plate", "R": RS, "F": "machine_frame"})
shaped("grow_lamp", ["PCP", "RAR", "GGG"], {"P": "iron_plate", "C": "cable", "R": RS, "A": "aurorite_crystal", "G": "hull_glass"})
shaped("mining_drill", ["PFP", "CDC", "KTK"], {"P": "titanium_plate", "F": "machine_frame", "C": "cable", "D": "minecraft:diamond", "K": "depth_crystal", "T": "titanium_block"})
shaped("base_monitor", ["PGP", "RFR", "PCP"], {"P": "iron_plate", "G": "minecraft:glass", "R": RS, "F": "machine_frame", "C": "copper_plate"})
shaped("seismograph", ["QCQ", "RIR", "PPP"], {"Q": "minecraft:quartz", "C": "minecraft:copper_ingot", "R": RS, "I": "minecraft:iron_ingot", "P": "iron_plate"})
shaped("pressure_door", ["DRD"], {"D": "airlock_door", "R": RS}, 2)
shaped("dome_kit", ["GGG", "SFS", "DBO"], {"G": "hull_glass", "S": "solar_panel", "F": "machine_frame", "D": "pressure_door", "B": "battery_bank", "O": "oxygen_generator"})
shaped("greenhouse_kit", ["GLG", "HKH"], {"G": "hull_glass", "L": "grow_lamp", "H": "hydroponic_bed", "K": "dome_kit"})
shaped("tunnel_kit", ["PGP", "GDG", "PGP"], {"P": "hull_plating", "G": "hull_glass", "D": "pressure_door"}, 2)
ff_ = json.load(open(R+"data/neoforge/data_maps/item/furnace_fuels.json")); ff_["values"][i("depth_crystal")] = {"burn_time": 24000}; dump(R+"data/neoforge/data_maps/item/furnace_fuels.json", ff_)
adv("dome", "breathe", "dome_kit", code, "goal"); adv("rift", "landing", "depth_crystal", has("depth_crystal"), "goal"); adv("deep_drill", "rift", "mining_drill", has("mining_drill"))
print("base ok")
