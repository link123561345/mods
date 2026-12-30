"""10.0.0: микросхемы, провода и узлы, верстак 9 на 9 с чертежами, орбитальная станция, добытчик, записи первой экспедиции."""
import os
if os.path.exists("src/main/resources/data/pocketsun/worldgen/biome/station_orbit.json"): os.remove("src/main/resources/data/pocketsun/worldgen/biome/station_orbit.json")
exec(open("tools/gen_kuiper.py").read()); R = "src/main/resources/"
# ====================================================================== рисование предметов: фигуры, свет слева сверху, тёмный контур
class Icon:
    def __init__(s): s.c = np.zeros((16, 16, 3)); s.a = np.zeros((16, 16), bool)
    def px(s, x, y, col):
        if 0 <= x < 16 and 0 <= y < 16: s.c[y, x] = rgb(col); s.a[y, x] = True
        return s
    def box(s, x0, y0, x1, y1, p):
        """p - тени от тёмной к светлой."""
        for y in range(y0, y1+1):
            for x in range(x0, x1+1): s.px(x, y, p[-1] if (x == x0 or y == y0) and x < x1 and y < y1 else p[0] if x == x1 or y == y1 else p[len(p)//2])
        return s
    def fill(s, x0, y0, x1, y1, col):
        for y in range(y0, y1+1):
            for x in range(x0, x1+1): s.px(x, y, col)
        return s
    def disc(s, cx, cy, r, p, hole=0):
        for y in range(16):
            for x in range(16):
                dx, dy = x-cx, y-cy; d = np.hypot(dx, dy)
                if d <= r and d >= hole: s.px(x, y, p[int(np.clip((.5-(dx+dy)/(r*2.8))*len(p), 0, len(p)-1))])
        return s
    def line(s, x0, y0, x1, y1, col, w=0):
        n = max(abs(x1-x0), abs(y1-y0), 1)
        for k in range(n+1):
            x, y = round(x0+(x1-x0)*k/n), round(y0+(y1-y0)*k/n)
            for i_ in range(w+1): s.px(x+i_, y, col)
        return s
    def save(s, name, dark="14121a"):
        out, al = s.c.copy(), s.a.copy()
        for y in range(16):
            for x in range(16):
                if not s.a[y, x] and any(0 <= y+j < 16 and 0 <= x+k < 16 and s.a[y+j, x+k] for j, k in ((0, 1), (0, -1), (1, 0), (-1, 0))): out[y, x] = rgb(dark); al[y, x] = True
        save("item", name, out, al.astype(float)); item_flat(name)
ST_ = ["4c545e", "78828e", "a4aeb8", "ccd4dc", "f0f4f8"]; DK_ = ["1c2028", "2a303a", "3a424e", "505a68", "6c7886"]; CU_ = ["6c3418", "a85428", "dc7c40", "f8a868", "ffd8a8"]; GD_ = ["7c5414", "b88428", "e8b848", "fce08c", "fffbd8"]
# --- пластина кремния и провода на катушках
ic = Icon().disc(7.5, 7.5, 6.2, ["34445c", "506888", "7898b8", "a8c8e0", "e4f4ff"])
for k in (4, 7, 10):
    for j in range(3, 13):
        if ic.a[j, k]: ic.px(k, j, "2c3c54")
        if ic.a[k, j]: ic.px(j, k, "2c3c54")
ic.px(5, 5, "b080ff").px(6, 6, "80e0ff").px(8, 9, "ff90c8").px(9, 5, "90ffc0").px(5, 9, "80c0ff"); ic.save("silicon_wafer")
def spool(name, p):
    ic = Icon().box(3, 2, 12, 3, ST_).box(3, 12, 12, 13, ST_)
    for y in range(4, 12):
        for x in range(4, 12): ic.px(x, y, p[(4-(x-4)//2) if (y % 2 == 0) else max(0, 3-(x-4)//2)])
    ic.line(12, 9, 14, 11, p[3]).line(14, 11, 13, 14, p[2]); ic.save(name)
spool("copper_wire", CU_); spool("nickel_wire", ["5c5848", "847e68", "b0a88c", "d8d0b4", "fcf8e4"]); spool("tungsten_wire", ["2c323c", "485260", "6c7888", "98a4b4", "ccd8e4"]); spool("niobium_wire", ["343c74", "545ca8", "8088dc", "b4bcfc", "f0f2ff"])
ic = Icon()
for k, (c0, c1) in enumerate((("38a8ff", "e0f8ff"), ("5cf0c8", "f0fffa"), ("a884ff", "f4ecff"))):
    for t in range(12): ic.px(3+t, int(round(12-k*2.2-3.2*np.sin(t*.42+k*.5))), c0 if t < 9 else c1)
ic.box(1, 9, 3, 13, DK_); ic.px(14, 9, "ffffff").px(14, 5, "ffffff"); ic.save("optic_fiber")
# --- плата, жгут, конденсатор, сервопривод
def board(name, trace, extra=()):
    ic = Icon().fill(2, 3, 13, 12, "1c6c3c")
    for x in range(2, 14): ic.px(x, 3, "3ca864").px(x, 12, "10482a")
    for y in range(3, 13): ic.px(2, y, "3ca864").px(13, y, "10482a")
    for a_ in ((4, 5, 8, 5), (8, 5, 8, 10), (5, 10, 11, 10), (11, 5, 11, 8), (4, 7, 6, 7)): ic.line(*a_, trace)
    for x, y in ((4, 5), (11, 5), (5, 10), (11, 8), (6, 7)): ic.px(x, y, "fff4c0")
    for a_ in extra: ic.fill(*a_)
    return ic
board("circuit_board", "e8b848").save("circuit_board")
ic = Icon()
for k, c_1 in enumerate(("e04838", "f0c040", "3c8cf0", "40c068")): ic.line(2, 4+k*2, 6, 5+k, c_1).line(6, 5+k, 10, 6+k, c_1).line(10, 6+k, 13, 4+k*3, c_1)
ic.box(5, 5, 7, 10, DK_).fill(1, 3, 2, 11, "d8dce4").fill(13, 3, 14, 13, "d8dce4"); ic.save("wire_harness")
Icon().box(4, 2, 11, 11, ["1c3470", "2c50a8", "4478dc", "74a4fc", "c0dcff"]).fill(4, 4, 11, 4, "e8f0ff").fill(9, 5, 10, 10, "dce8ff").line(6, 12, 6, 14, "ccd4dc").line(9, 12, 9, 14, "ccd4dc").save("capacitor")
Icon().box(2, 5, 10, 12, DK_).box(3, 3, 6, 5, ST_).disc(11, 8, 3.2, ST_).px(11, 8, "2a303a").line(4, 8, 8, 8, "f0a030").line(4, 10, 8, 10, "f0a030").save("servo")
# --- девять чипов: чем дальше планета, тем сложнее рисунок и ярче кристалл
TONE = [("c8683c", "ffb080"), ("9c60d8", "ecc0ff"), ("e85c30", "ffd070"), ("e8b030", "fffbd0"), ("4888d8", "c8ecff"), ("d8b868", "fff8e0"), ("30c0c4", "e0ffff"), ("4868f0", "d4deff"), ("ff8468", "fff0e0")]
for n, (t0, t1) in enumerate(TONE, 1):
    ic = Icon(); pins = [4, 6, 9, 11] if n < 4 else [3, 5, 7, 8, 10, 12]
    for k in pins: ic.px(k, 1, "f0d078").px(k, 2, "b88428").px(k, 14, "b88428").px(k, 13, "e8b848").px(1, k, "f0d078").px(2, k, "e8b848").px(14, k, "b88428").px(13, k, "b88428")
    ic.box(3, 3, 12, 12, ["0c0e14", "141820", "20262f", "303844", "4c5866"]); s_ = 2 if n < 3 else 3
    ic.box(8-s_, 8-s_, 7+s_, 7+s_, ["%02x%02x%02x" % tuple(int(v*f) for v in rgb(t0)) for f in (.45, .65, .85, 1.0)]+[t1])
    if n >= 2: ic.px(7, 7, t1).px(8, 8, t1)
    if n >= 4: ic.px(6, 8, t1).px(9, 7, t1)
    if n >= 6: ic.line(5, 5, 10, 5, t1).line(5, 10, 10, 10, t0)
    if n >= 7: ic.px(7, 8, "ffffff").px(8, 7, "ffffff")
    if n >= 8: ic.px(4, 4, t1).px(11, 4, t1).px(4, 11, t1).px(11, 11, t1)
    if n >= 9: ic.fill(7, 5, 8, 10, "ffffff").fill(5, 7, 10, 8, "ffffff")
    ic.px(4, 4, "8898a8") if n < 8 else None; ic.save(f"chip_{n}")
    # блок управления: корпус с экраном, разъёмы и лампы по числу уровней
    ic = Icon().box(1, 3, 14, 13, DK_ if n < 4 else ST_ if n < 7 else ["2c3464", "44508c", "6470b8", "98a4e4", "e0e6ff"] if n < 9 else ["8c6458", "c49484", "e4c4b4", "f6e4da", "ffffff"])
    ic.fill(3, 5, 9, 10, "0c1018"); h_ = [3, 1, 4, 2, 5, 3, 4]
    for k in range(7):
        for j in range(h_[(k+n) % 7]): ic.px(3+k, 10-j, t1 if j == h_[(k+n) % 7]-1 else t0)
    for k in range(n): ic.px(11+k % 3, 5+k//3*2, t1)
    ic.fill(3, 12, 5, 12, "e8b848").fill(8, 12, 10, 12, "e8b848").fill(4, 2, 5, 2, "ccd4dc").fill(10, 2, 11, 2, "ccd4dc"); ic.save(f"control_unit_{n}")
# --- особые узлы каждой ракеты
Icon().box(2, 6, 9, 13, ST_).disc(11, 5, 3.4, CU_).disc(11, 5, 1.4, DK_).fill(4, 3, 6, 6, "a4aeb8").fill(4, 2, 6, 2, "f0f4f8").fill(3, 9, 8, 9, "f07838").line(9, 11, 13, 11, "ccd4dc").save("fuel_pump")
ic = Icon().disc(7.5, 7.5, 6.6, GD_, 5.2).disc(7.5, 7.5, 2.6, ["6c3c9c", "a060d8", "d098ff", "f4d8ff", "ffffff"]); ic.line(1, 8, 14, 7, "e8b848").line(7, 1, 8, 14, "b88428"); ic.disc(7.5, 7.5, 2.4, ["6c3c9c", "a060d8", "d098ff", "f4d8ff", "ffffff"]).save("gyroscope")
ic = Icon()
for k in range(5): ic.fill(2, 3+k*2+k//5, 13, 3+k*2, "a85428" if k % 2 else "f8a868")
for k in range(4): ic.fill(2, 4+k*2, 13, 4+k*2, "505a68")
ic.box(1, 2, 2, 13, ST_).box(13, 2, 14, 13, ST_).line(4, 13, 11, 13, "6cd8ff").px(3, 12, "6cd8ff").px(12, 12, "ff7030").save("heat_exchanger")
ic = Icon()
for k in range(12):
    for j in range(9): ic.px(2+k, 3+j+(k//4), "ffffff" if j == 0 else "e8b848" if k % 3 == 0 else "f4ecd8" if j < 5 else "ccc0a0")
ic.line(7, 12, 7, 14, "78828e").line(8, 13, 8, 14, "505a68").save("radiator")
Icon().disc(7.5, 7.5, 6.6, ["28407c", "4464a4", "7494d4", "a8ccf0", "e4f4ff"], 3.6).disc(7.5, 7.5, 2, ["109c80", "34e0c4", "b4fff0", "ffffff"]).fill(6, 1, 9, 3, "dc7c40").fill(6, 12, 9, 14, "a85428").fill(1, 6, 3, 9, "dc7c40").fill(12, 6, 14, 9, "a85428").save("deflector")
ic = Icon()
for k in range(3): ic.box(2+k*4, 3, 5+k*4, 12, ["84642c", "b89040", "e4c06c", "fce8ac", "fffbe8"]).fill(2+k*4, 5, 5+k*4, 5, "3c4450").px(3+k*4, 8, "ffffff").px(3+k*4, 9, "fff0a0")
ic.fill(2, 13, 13, 14, "505a68").fill(3, 2, 4, 2, "ccd4dc").fill(11, 2, 12, 2, "ccd4dc").save("capacitor_bank")
ic = Icon().box(1, 1, 14, 14, ["123c44", "1c5c68", "2c8494", "5cb8c4", "b0ecf0"])
for k in range(3): ic.line(3+k, 3+k, 12-k, 3+k, "e0ffff" if k % 2 == 0 else "7c84e0").line(12-k, 3+k, 12-k, 12-k, "e0ffff" if k % 2 == 0 else "7c84e0").line(3+k, 12-k, 12-k, 12-k, "b4c0ff").line(3+k, 5+k, 3+k, 12-k, "b4c0ff")
ic.fill(7, 7, 8, 8, "ffffff").save("super_circuit")
Icon().box(1, 5, 5, 11, ["141c44", "26336c", "42549c", "7c90d0", "c0d4ff"]).box(6, 6, 11, 10, ["2c3464", "44508c", "6470b8", "98a4e4", "e0e6ff"]).fill(12, 7, 13, 9, "f07cff").px(14, 8, "ffffff").fill(7, 8, 10, 8, "f07cff").fill(2, 3, 4, 4, "ccd4dc").fill(2, 7, 4, 7, "7c9cff").fill(2, 9, 4, 9, "7c9cff").save("antimatter_injector")
ic = Icon().disc(7.5, 7.5, 6.6, ["a87868", "d8a894", "f4d4c4", "fff0e6", "ffffff"], 4.6)
for a_ in range(6):
    x, y = 7.5+3.4*np.cos(a_*1.047), 7.5+3.4*np.sin(a_*1.047); ic.line(8, 8, round(x), round(y), "ff9c7c")
ic.disc(7.5, 7.5, 1.8, ["ff8468", "ffc8a8", "ffffff", "ffffff"]).px(7, 1, "ff8468").px(8, 14, "ff8468").px(1, 8, "ff8468").px(14, 7, "ff8468").save("phase_circuit")
# --- приборы
Icon().disc(7.5, 8.5, 5.8, DK_, 4).box(5, 1, 10, 5, ["7c1c14", "b43024", "e85040", "ff8c78", "ffd8d0"]).fill(5, 4, 6, 5, "f0f4f8").fill(9, 4, 10, 5, "f0f4f8").px(7, 2, "ffffff").save("magnet_bracelet")
Icon().box(1, 5, 14, 11, DK_).disc(4.5, 8, 2.4, ["0c5c2c", "1ca04c", "50f088", "c0ffd4", "ffffff"]).disc(10.5, 8, 2.4, ["0c5c2c", "1ca04c", "50f088", "c0ffd4", "ffffff"]).fill(6, 3, 9, 4, "78828e").save("night_visor")
Icon().box(3, 2, 7, 10, ST_).box(3, 10, 12, 13, ST_).fill(4, 14, 11, 14, "7c9cff").fill(4, 5, 6, 5, "7c9cff").fill(8, 11, 11, 11, "c0d4ff").save("fall_stabilizer")
Icon().box(1, 4, 14, 13, ["98a0ac", "c0c8d0", "e4e8ec", "f8fafc", "ffffff"]).fill(7, 6, 8, 11, "20a868").fill(5, 8, 10, 9, "20a868").fill(7, 6, 7, 10, "50d898").fill(5, 2, 10, 3, "78828e").fill(6, 3, 9, 3, "2a303a").save("medkit")
ic = Icon().line(7, 1, 7, 13, "ccd4dc", 1)
for k in range(6): ic.fill(7-k, 6+k//2, 6, 6+k//2+1, "a4aeb8").fill(9, 6+k//2, 8+k, 6+k//2+1, "78828e")
ic.fill(7, 2, 8, 4, "6cd8ff").fill(1, 8, 2, 12, "505a68").fill(13, 8, 14, 12, "505a68").px(1, 13, "f08030").px(14, 13, "f08030").fill(7, 12, 8, 14, "f0a030").save("miner_craft")
# ====================================================================== блоки станции и станки
a = canvas(["0c1c48", "14306c", "1c4490", "2c60b8", "5c94e4", "b8dcff"], 1)
for y in range(16):
    for x in range(16):
        u, v = x % 8, y % 8; a[y, x] = rgb("b8c4d4") if u == 0 or v == 0 else rgb("2c60b8" if (u+v) % 7 == 3 else "1c4490" if u < 5 and v < 5 else "14306c")
save("block", "station_solar", a); model("station_solar", "cube_all", {"all": "station_solar"}); both("station_solar")
def screen_(name, bg, lines, seed):
    a = np.tile(rgb(bg), (16, 16, 1)).astype(float); r = np.random.default_rng(seed)
    for k in range(5): a[2+k*3, 2:int(5+r.integers(2, 9))] = rgb(lines[k % len(lines)])
    a[10:14, 10:14] = rgb(lines[0])*.6; a[11:13, 11:13] = rgb(lines[-1]); save("block", name, a); pulse(name, .80, t=6)
screen_("log_screen", "301810", ["ffc890", "ff9c58", "ffe8c8"], 10011); screen_("station_screen", "081c30", ["58c8ff", "a8ecff", "ffc45c"], 10017); screen_("holo_plan", "0c2440", ["ffc45c", "58c8ff", "e0f4ff"], 10023)
a = canvas(["2c323c", "3c4450", "505a68", "6c7886", "8c98a4", "c8d0d8"], 3)
for y in range(16):
    for x in range(16):
        if x in (0, 15) or y in (0, 15): a[y, x] = rgb("c8d0d8" if x == 0 or y == 0 else "3c4450")
        elif (x-1) % 14 % 3 == 0 or (y-1) % 14 % 3 == 0: a[y, x] = rgb("ffb858" if x == 8 or y == 8 else "2c323c")
save("block", "grand_top", a)
SX = {"metal": "titanium_panel", "dark": "hull_plating", "gold": "kronian_gold", "side": "jovian_side", "top": "jovian_top", "particle": "titanium_panel"}
CO_ = fa("#copper"); PO_ = lambda u0=2, v0=2, u1=14, v1=14: {f: {"texture": "#pool", "uv": [u0, v0, u1, v1]} for f in allf}
for n, p in (("wire_core", ["a85428", "dc7c40", "f8a868", "ffd8a8"]), ("litho_core", ["3c1c7c", "6c3cc8", "a878ff", "e8d8ff"]), ("solder_core", ["0c4c28", "1c8c48", "48d078", "c0ffd4"]), ("lab_core", ["1c4c8c", "4c94dc", "a8dcff", "ffffff"]), ("node_core", ["8c6414", "dca428", "ffdc68", "fffbd8"])):
    swirl(n, [("%02x%02x%02x" % tuple(int(v*.42) for v in rgb(q))) for q in p], 10031+len(n)); swirl(n+"_on", p, 10037+len(n)); pulse(n+"_on", .76, t=4)
def machine_(name, core, els):
    for on in (0, 1): boxmodel(name+("_on" if on else ""), els(on), {**SX, "pool": core+("_on" if on else ""), "copper": "copper_wire_side"})
    lit4(name)
a = np.zeros((16, 16, 3))
for y in range(16):
    for x in range(16): a[y, x] = rgb(CU_[[1, 3, 2, 0][(x+y//5) % 4]])
save("block", "copper_wire_side", a)
base_el = lambda h=3: [el([0, 0, 0], [16, h, 16], D_), el([0, h, 0], [16, h+1, 1.4], M_), el([0, h, 14.6], [16, h+1, 16], M_)]
machine_("wire_mill", "wire_core", lambda on: base_el()+[el([1, 3, 4], [3, 13, 12], M_), el([13, 3, 4], [15, 13, 12], M_), el([3, 5, 5], [7.4, 11, 11], CO_), el([8.6, 5, 5], [13, 11, 11], CO_), glowing(el([7, 4, 6.6], [9, 12, 9.4], PO_(6, 2, 8, 14)), on), el([3, 13, 6], [13, 14.6, 10], GO_), el([4, 3, 1.6], [12, 6, 3.6], M_)])
machine_("lithograph", "litho_core", lambda on: base_el()+[el([2, 4, 2], [14, 5, 14], M_), glowing(el([4, 5, 4], [12, 5.5, 12], PO_()), on), el([1, 4, 11], [4, 13, 14.8], M_), el([12, 4, 11], [15, 13, 14.8], M_), el([1, 13, 4], [15, 16, 15], D_), el([5, 9.5, 5], [11, 13, 11], M_), el([6, 8, 6], [10, 9.5, 10], GO_), glowing(el([7, 5.5, 7], [9, 8, 9], PO_(6, 6, 8, 9)), on)])
machine_("solder_station", "solder_core", lambda on: base_el(2)+[el([1, 3, 1], [15, 8, 15], M_), el([0, 8, 0], [16, 9.4, 16], D_), glowing(el([3, 9.4, 3], [13, 9.8, 11], PO_()), on), el([2, 9.4, 12], [5, 15, 15], M_), el([3, 13.4, 5], [4.4, 14.8, 13], M_), el([3.2, 10.6, 5], [4.2, 13.4, 6], GO_), el([11, 9.4, 12], [14, 13, 15], CO_)])
machine_("orbital_lab", "lab_core", lambda on: base_el()+[el([x, 3, z], [x+1.6, 14, z+1.6], M_) for x in (.6, 13.8) for z in (.6, 13.8)]+[el([0, 14, 0], [16, 16, 16], M_), el([5, 13, 5], [11, 14, 11], GO_), el([5, 3, 5], [11, 4, 11], GO_), glowing(el([6, 6.4, 6], [10, 11, 10], PO_(4, 4, 8, 9)), on), glowing(el([7, 5.4, 7], [9, 12, 9], PO_(9, 3, 11, 10)), on)])
machine_("power_node", "node_core", lambda on: [el([1, 2, 1], [15, 14, 15], M_), el([0, 0, 0], [16, 2, 16], D_), el([0, 14, 0], [16, 16, 16], D_)]+[glowing(el([x0, 4, z0], [x1, 12, z1], PO_(3, 4, 13, 12)), on) for x0, z0, x1, z1 in ((4, .8, 12, 1), (4, 15, 12, 15.2), (.8, 4, 1, 12), (15, 4, 15.2, 12))])
# большой верстак: стол с сеткой, инструмент по краям и голограмма чертежа
boxmodel("grand_table", [el([x, 0, z], [x+3, 11, z+3], D_) for x in (0, 13) for z in (0, 13)]+[el([1.5, 3, 1.5], [14.5, 4.4, 14.5], M_), el([2, 4.4, 5], [7, 9, 12], fa("#gold")), el([9, 4.4, 5], [14, 8, 12], M_), {"from": [0, 11, 0], "to": [16, 14, 16], "faces": {"up": {"texture": "#grid", "uv": [0, 0, 16, 16]}, "down": {"texture": "#metal"}, **{f: {"texture": "#metal", "uv": [0, 2, 16, 5]} for f in S4}}},
    el([1, 14, 13.6], [2.4, 22, 15], M_), el([13.6, 14, 13.6], [15, 22, 15], M_), el([1, 22, 13.4], [15, 23.4, 15.2], D_), glowing({"from": [2.4, 15.6, 14.2], "to": [13.6, 21.6, 14.4], "faces": {f: {"texture": "#holo", "uv": [0, 0, 16, 16]} for f in ("north", "south")}}), el([.6, 14, 1], [2, 15, 9], GO_), el([14, 14, 1], [15.4, 15, 7], fa("#copper"))], {**SX, "grid": "grand_top", "holo": "holo_plan", "copper": "copper_wire_side"})
FACE4 = {f"facing={f}": {"model": None, "y": y} for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}
def faced(n, **more_): state(n, {k: {**v, "model": i("block/"+n)} for k, v in FACE4.items()}); item_block(n)
faced("grand_table")
# пульт станции и планшет экспедиции
boxmodel("station_console", [el([1, 0, 5], [15, 9, 14], D_), el([0, 0, 4], [16, 2, 15], M_), {**el([1, 9, 3], [15, 10.4, 14], M_), "rotation": {"origin": [8, 9, 14], "axis": "x", "angle": 22.5}}, {**glowing({"from": [2, 10.4, 4], "to": [14, 10.6, 13], "faces": {"up": {"texture": "#pool", "uv": [0, 0, 16, 16]}}}), "rotation": {"origin": [8, 9, 14], "axis": "x", "angle": 22.5}}, el([2, 13, 13], [14, 16, 14.4], M_), glowing({"from": [3, 13.4, 12.9], "to": [13, 15.6, 13], "faces": {"north": {"texture": "#pool", "uv": [0, 0, 16, 5]}}})], {**SX, "pool": "station_screen"}); faced("station_console")
LOGM = [el([4, 0, 3.4], [12, 1, 12.6], D_), el([4.4, 1, 3.8], [11.6, 1.2, 12.2], M_), glowing({"from": [5, 1.2, 4.4], "to": [11, 1.3, 11], "faces": {"up": {"texture": "#pool", "uv": [0, 0, 16, 16]}}}), glowing({"from": [7.4, 1.2, 11.3], "to": [8.6, 1.35, 11.9], "faces": {"up": {"texture": "#pool", "uv": [11, 11, 13, 13]}}}), el([9.6, 1, 2.6], [10.4, 1.8, 3.4], GO_)]
boxmodel("expedition_log", [{**q, "rotation": {"origin": [8, 0, 8], "axis": "y", "angle": 22.5}} for q in LOGM], {**SX, "pool": "log_screen"})
state("expedition_log", {f"facing={f},log={n}": {"model": i("block/expedition_log"), "y": y} for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)) for n in range(1, 40)}); item_block("expedition_log")
# причал и сам добытчик: два поворотных двигателя, бур в носу, трюм под брюхом
boxmodel("miner_dock", [el([0, 0, 0], [16, 3, 16], D_), {"from": [1, 3, 1], "to": [15, 3.6, 15], "faces": {"up": {"texture": "#pad", "uv": [0, 0, 16, 16]}, **{f: {"texture": "#metal"} for f in S4}}}]+[el([x, 3, z], [x+1.6, 5.4, z+1.6], GO_) for x in (0, 14.4) for z in (0, 14.4)], {**SX, "pad": "hazard_panel"}); state("miner_dock", {"": {"model": i("block/miner_dock")}}); item_block("miner_dock")
boxmodel("miner_craft", [el([5, 3, -4], [11, 8, 16], M_), el([5.6, 8, -2], [10.4, 9.6, 8], D_), glowing({"from": [6, 5, -4.4], "to": [10, 7.6, -4], "faces": {f: {"texture": "#pool", "uv": [2, 2, 14, 10]} for f in ("north", "up", "down", "east", "west")}}), el([6.6, 3.4, -9], [9.4, 6.2, -4.4], GO_), el([7.3, 4.1, -12], [8.7, 5.5, -9], D_),
    el([-9, 6, 2], [5, 7.2, 9], M_), el([11, 6, 2], [25, 7.2, 9], M_), el([-12, 3.6, 1], [-8, 9.4, 10], D_), el([24, 3.6, 1], [28, 9.4, 10], D_), glowing(el([-11.4, 3, 1.8], [-8.6, 3.6, 9.2], PO_()), 1), glowing(el([24.6, 3, 1.8], [27.4, 3.6, 9.2], PO_()), 1), el([5.6, .6, 1], [10.4, 3, 12], GO_), el([7.4, 8, 12], [8.6, 14, 18], M_), el([2, 12.6, 13], [14, 13.8, 18], M_), el([5, 0, 1], [5.8, 3, 2], D_), el([10.2, 0, 1], [11, 3, 2], D_), el([5, 0, 11], [5.8, 3, 12], D_), el([10.2, 0, 11], [11, 3, 12], D_)], {**SX, "pool": "lab_core_on"})
# стапель: плита, две фермы с захватами; части станции, которые на нём растут
boxmodel("station_yard", [el([0, 0, 0], [16, 5, 16], D_), {"from": [.6, 5, .6], "to": [15.4, 6, 15.4], "faces": {"up": {"texture": "#pad", "uv": [0, 0, 16, 16]}, **{f: {"texture": "#metal"} for f in S4}}}, el([-15, 0, 5], [0, 3, 11], M_), el([16, 0, 5], [31, 3, 11], M_), el([-15, 3, 6], [-11, 32, 10], M_), el([27, 3, 6], [31, 32, 10], M_)]
    + [el([-11, y, 7], [-5, y+1.4, 9], GO_) for y in (12, 26)]+[el([21, y, 7], [27, y+1.4, 9], GO_) for y in (12, 26)]+[glowing(el([x, 31, 7], [x+2, 32.0, 9], PO_()), 1) for x in (-14, 28)], {**SX, "pad": "hazard_panel", "pool": "node_core_on"}); state("station_yard", {"": {"model": i("block/station_yard")}}); item_block("station_yard")
WHT = fa("#white"); GLS = fa("#glass"); SOL = fa("#solar"); PX = {**SX, "white": "rocket_plating", "glass": "hull_glass", "solar": "station_solar", "shell": "rocket_shell", "pool": "lab_core_on", "fire": "node_core_on"}
boxmodel("station_part_1", [el([0, 0, 0], [16, 16, 16], WHT), el([-1, 6, -1], [17, 9, 17], fa("#shell")), el([-1.4, 0, 3], [-.0, 5, 13], M_), el([16, 0, 3], [17.4, 5, 13], M_)], PX)
boxmodel("station_part_2", [el([1, 0, 1], [15, 16, 15], WHT), el([-4, 1, 4], [1, 15, 12], SOL), el([15, 1, 4], [20, 15, 12], SOL), el([-4.6, 0, 3.4], [-4, 16, 12.6], GO_), el([20, 0, 3.4], [20.6, 16, 12.6], GO_), el([0, 6.6, 0], [16, 9.4, 16], D_)], PX)
boxmodel("station_part_3", [el([0, 0, 0], [16, 12, 16], WHT), el([2, 12, 2], [14, 18, 14], M_), el([4, 18, 4], [12, 23, 12], fa("#shell")), el([6.4, 23, 6.4], [9.6, 28, 9.6], M_), glowing(el([-.2, 4, 3], [0, 9, 13], PO_()), 1), glowing(el([16, 4, 3], [16.2, 9, 13], PO_()), 1), glowing(el([3, 4, -.2], [13, 9, 0], PO_()), 1), glowing(el([3, 4, 16], [13, 9, 16.2], PO_()), 1), el([7.6, 28, 7.6], [8.4, 32, 8.4], GO_)], PX)
boxmodel("station_part_4", [el([1, 6, 1], [15, 20, 15], fa("#shell")), el([0, 17, 0], [16, 20, 16], D_)]+[el([x, 1, z], [x+4, 6, z+4], D_) for x in (1, 11) for z in (1, 11)]+[glowing(el([x+.6, 0, z+.6], [x+3.4, 1, z+3.4], {f: {"texture": "#fire", "uv": [4, 4, 12, 12]} for f in allf}), 1) for x in (1, 11) for z in (1, 11)]+[el([-3, 5, 6], [1, 16, 10], M_), el([15, 5, 6], [19, 16, 10], M_), el([6, 5, -3], [10, 16, 1], M_), el([6, 5, 15], [10, 16, 19], M_)], PX)
NB = ["wire_mill", "lithograph", "solder_station", "orbital_lab", "power_node", "grand_table", "miner_dock", "station_yard", "station_console", "station_solar"]
for n in NB: lt(n, {"type": "minecraft:item", "name": i(n)})
more(TG+"mineable/pickaxe.json", NB+["expedition_log"])
TOOLB = {1: ["silicon_wafer", "copper_wire", "nickel_wire", "circuit_board", "wire_harness", "capacitor", "servo", "fuel_pump", "wire_mill", "lithograph", "solder_station", "grand_table"], 2: ["gyroscope"], 3: ["tungsten_wire", "heat_exchanger"], 4: ["radiator"], 5: ["deflector", "miner_craft", "miner_dock", "station_yard", "station_console", "station_solar", "orbital_lab", "power_node", "magnet_bracelet"], 6: ["capacitor_bank", "medkit", "night_visor", "optic_fiber"], 7: ["niobium_wire", "super_circuit"], 8: ["antimatter_injector", "fall_stabilizer"], 9: ["phase_circuit"]}
for t_, l_ in TOOLB.items(): more(D+f"tags/item/tier_{t_}.json", l_+[f"chip_{t_}", f"control_unit_{t_}"])
# ====================================================================== рецепты обычного верстака
smelt("silicon", "minecraft:quartz", "silicon", .3)
shaped("wire_mill", ["ITI", "CFC", "ISI"], {"I": "iron_plate", "T": "titanium_rod", "C": "copper_plate", "F": MF_, "S": "minecraft:redstone"})
shaped("lithograph", ["GDG", "WFW", "PRP"], {"G": "hull_glass", "D": "minecraft:diamond", "W": "copper_wire", "F": MF_, "P": "titanium_plate", "R": "minecraft:redstone_block"})
shaped("solder_station", ["PHP", "WFW", "PCP"], {"P": "iron_plate", "H": "helium_crystal", "W": "copper_wire", "F": MF_, "C": "copper_plate"})
shaped("circuit_board", ["WWW", "PSP"], {"W": "copper_wire", "P": "copper_plate", "S": "silicon"}, 2); shaped("wire_harness", ["CNC", "CNC", "CNC"], {"C": "copper_wire", "N": "nickel_wire"}, 2)
shaped("capacitor", [" W ", "NGN", " W "], {"W": "copper_wire", "N": "nickel_ingot", "G": "hull_glass"}, 2); shaped("servo", ["IRI", "WTW"], {"I": "iron_plate", "R": "minecraft:redstone", "W": "copper_wire", "T": "titanium_rod"}, 2)
shaped("fuel_pump", ["NSN", "PTP", "NSN"], {"N": "nickel_ingot", "S": "servo", "P": "titanium_plate", "T": "fuel_tank"}); shaped("gyroscope", ["PRP", "RSR", "PRP"], {"P": "phobosite_plate", "R": "titanium_rod", "S": "servo"}, 2)
shaped("heat_exchanger", ["TCT", "BKB", "TCT"], {"T": "tungsten_plate", "C": "copper_plate", "B": "bismuth_ingot", "K": "coolant_cell"}, 2); shaped("radiator", ["MSM", "CSC", "MSM"], {"M": "magnesium_ingot", "S": "solar_steel_plate", "C": "chromium_ingot"}, 3)
shaped("grand_table", ["CHC", "FTF", "PPP"], {"C": "copper_plate", "H": "control_unit_1", "F": MF_, "T": "minecraft:crafting_table", "P": "titanium_plate"})
shaped("miner_dock", ["PLP", "CFC", "PSP"], {"P": "galilean_plate", "L": "hull_light", "C": "capacitor", "F": MF_, "S": "superconductor"}); shaped("orbital_lab", ["DSD", "CLC", "DSD"], {"D": "diamond_glass", "S": "superconductor", "C": "control_unit_5", "L": "lithograph"})
shaped("station_solar", ["GSG", "PPP"], {"G": "hull_glass", "S": "silicon_wafer", "P": "iron_plate"}, 8)
# вторая жизнь металлам: те же вещи, но дешевле из того, что добыли дальше
shaped("superconductor_from_niobium", ["WWW", "WHW", "WWW"], {"W": "niobium_wire", "H": "liquid_helium_cell"}, 12, "superconductor"); shaped("magnet_coil_from_neodymium", ["NCN", "C C", "NCN"], {"N": "neodymium_ingot", "C": "copper_wire"}, 2, "magnet_coil")
shaped("battery_bank_from_nickel", ["PNP", "CFC", "PNP"], {"P": "iron_plate", "N": "nickel_ingot", "C": "capacitor", "F": MF_}, 2, "battery_bank"); shaped("solar_panel_from_selenium", ["GGG", "ESE", " C "], {"G": "tungsten_glass", "E": "selenium_ingot", "S": "bismuth_solar_panel", "C": "cable"}, 3, "bismuth_solar_panel")
shaped("focus_lens_from_yttrium", [" G ", "GYG", " G "], {"G": "diamond_glass", "Y": "yttrium_ingot"}, 3, "focus_lens"); shaped("empty_fuel_rod_from_hafnium", [" H ", "H H", " H "], {"H": "hafnium_ingot"}, 12, "empty_fuel_rod"); shaped("rtg_from_plutonium", ["PUP", "UCU", "PUP"], {"P": "tungsten_plate", "U": "plutonium_ingot", "C": "capacitor_bank"}, 2, "voyager_rtg")
shaped("medkit", [" T ", "HGH", " T "], {"T": "tantalum_ingot", "H": "hafnium_ingot", "G": "cryo_gel"}, 3); shaped("diamond_glass_from_germanium", ["GGG", "GEG", "GGG"], {"G": "hull_glass", "E": "germanium_ingot"}, 8, "diamond_glass")
shaped("coolant_cell_from_ruthenium", ["PIP", "IRI", "PIP"], {"P": "iron_plate", "I": "mars_ice", "R": "ruthenium_ingot"}, 8, "coolant_cell"); shaped("amplifier_7_from_saturnite", ["PSP", "GCG", "PSP"], {"P": "skysteel_plate", "S": "saturnite_ingot", "G": "caelium_ingot", "C": "amplifier_6"}, 1, "amplifier_7")
# ====================================================================== чертежи большого верстака
def grand(n, rows, key, count=1):
    w_ = max(len(r) for r in rows); rows = [r.ljust(w_) for r in rows]; used = {c for r in rows for c in r}-{" "}
    assert used == set(key) and len(rows) <= 9 and w_ <= 9, (n, used ^ set(key)); f_ = D+f"recipe/{n}.json"
    if os.path.exists(f_): os.remove(f_)
    GR[n] = {k: sum(r.count(k) for r in rows) for k in key}, key, count
    rec(f"grand/{n}", {"type": i("grand"), "pattern": rows, "key": {k: ing(v) for k, v in key.items()}, "result": {"id": i(n), "count": count}})
GR = {}
ENG = ["  PPPPP  ", " PWWHWWP ", " PWCECWP ", " PKCXCKP ", " PMCECMP ", "  PMCMP  ", "  FPPPF  ", " FF   FF ", "FF     FF"]
for n, m_ in (("stellar_engine", "iron_plate solar_steel_plate tungsten_wire control_unit_4 stellar_alloy copper_plate chromium_ingot magnesium_ingot tungsten_block"), ("fusion_engine", "titanium_plate galilean_plate tungsten_wire control_unit_5 jovium_ingot copper_plate osmium_ingot magnet_coil metallic_hydrogen"),
              ("helion_engine", "titanium_plate ringsteel_plate tungsten_wire control_unit_6 kronium_ingot nickel_ingot hafnium_ingot magnet_coil deuterium_ice"), ("superionic_engine", "tungsten_plate skysteel_plate niobium_wire control_unit_7 caelium_ingot niobium_ingot cryoconductor_ingot magnet_coil superionic_ice"),
              ("antimatter_engine", "tungsten_plate abyssal_plate niobium_wire control_unit_8 neptunium_ingot tantalum_ingot vanadium_ingot magnet_coil antimatter_cell"), ("dawn_engine", "tungsten_plate dawnsteel_plate optic_fiber control_unit_9 lutetium_ingot scandium_ingot holmium_ingot plutonium_ingot antimatter_cell")): grand(n, ENG, dict(zip("PFWHECMKX", m_.split())))
CORE_ = ["   GGG   ", "  GSSSG  ", " GSBCBSG ", "GSBWRWBSG", "GSCRXRCSG", "GSBWRWBSG", " GSBCBSG ", "  GSSSG  ", "   GGG   "]
for n, m_ in (("giant_navigation_core", "graphite chromium_ingot stellar_alloy tungsten_wire magnesium_ingot data_crystal"), ("saturn_navigation_core", "nickel_ingot neodymium_ingot palladium_ingot tungsten_wire rhodium_ingot saturn_crystal"), ("uranus_navigation_core", "nickel_ingot hafnium_ingot ruthenium_ingot tungsten_wire tantalum_ingot saturn_navigation_core"),
              ("neptune_navigation_core", "niobium_wire yttrium_ingot germanium_ingot optic_fiber storm_diamond uranus_navigation_core"), ("pluto_navigation_core", "niobium_wire scandium_ingot vanadium_ingot optic_fiber storm_diamond neptune_navigation_core")): grand(n, CORE_, dict(zip("GSBCWRX", ["hull_glass"]+m_.split())))
grand("earth_navigation_core", ["   GGG   ", "  GSSSG  ", " GSBYBSG ", "GSBWRWBSG", "GSDRXRDSG", "GSBWRWBSG", " GSBYBSG ", "  GSSSG  ", "   GGG   "], dict(zip("GSBYDWRX", "diamond_glass optic_fiber cesium_ingot earth_record dawnsteel_ingot selenium_ingot chip_9 pluto_navigation_core".split())))
BOX_ = ["TTTTTTTTT", "TWWWHWWWT", "TWMMKMMWT", "TWMCCCMWT", "THKCXCKHT", "TWMCCCMWT", "TWMMKMMWT", "TWWWHWWWT", "TTTTTTTTT"]
for n, m_ in (("fusion_reactor", "titanium_plate copper_wire galilean_plate capacitor magnet_coil platinum_ingot stellar_block"), ("quantum_cascade", "titanium_plate tungsten_wire ringsteel_plate superconductor magnet_coil tantalum_ingot cryostat"), ("particle_collider", "tungsten_plate tungsten_wire ringsteel_plate capacitor_bank magnet_coil germanium_ingot quantum_cascade"),
              ("annihilation_reactor", "tungsten_plate niobium_wire abyssal_plate neptunium_ingot super_circuit vanadium_ingot fusion_reactor"), ("energy_vault", "titanium_plate niobium_wire skysteel_plate capacitor_bank superconductor cryoconductor_ingot battery_bank"), ("field_generator", "titanium_plate tungsten_wire ringsteel_plate capacitor_bank magnet_coil niobium_ingot "+MF_),
              ("relic_drill", "tungsten_plate optic_fiber abyssal_plate storm_diamond magnet_coil scandium_ingot mining_drill"), ("telescope", "titanium_plate copper_wire iron_plate superconductor focus_lens osmium_ingot "+MF_)): grand(n, BOX_, dict(zip("TWMHKCX", m_.split())))
grand("saturn_probe", ["    G    ", "   GTG   ", "S  PCP  S", "SSSPHPSSS", "S  PMP  S", "   GWG   ", "    K    "], {"G": "platinum_ingot", "T": "signal_scanner", "S": "titanium_plate", "C": "metallic_hydrogen", "P": "palladium_ingot", "M": "magnet_coil", "H": "control_unit_5", "W": "bismuth_solar_panel", "K": "crystal_engine"})
grand("miner_craft", ["    G    ", "   TGT   ", "W  TCT  W", "WTTTHTTTW", "TPKTSTKPT", "WTTTHTTTW", "W  TMT  W", "   EDE   ", "    D    "], {"G": "hull_glass", "T": "titanium_plate", "W": "galilean_plate", "C": "control_unit_5", "H": "servo", "P": "palladium_ingot", "K": "crystal_engine", "S": "minecraft:chest", "M": "gyroscope", "E": "capacitor", "D": "drill_head"})
grand("station_yard", ["L       L", "T       T", "TS     ST", "T       T", "TS  C  ST", "T  FFF  T", "TTTTTTTTT", "TWWWKWWWT", "TTTTTTTTT"], {"L": "hull_light", "T": "titanium_plate", "S": "servo", "C": "control_unit_4", "F": MF_, "W": "tungsten_wire", "K": "superconductor"})
grand("magnet_bracelet", [" NNNNN ", "NN   NN", "N     N", "WD   DW", " WCHCW ", "  WWW  "], {"N": "nickel_ingot", "D": "neodymium_ingot", "W": "copper_wire", "C": "magnet_coil", "H": "control_unit_5"})
grand("night_visor", ["TTTTTTTTT", "TGEGTGEGT", "TEEETEEET", "TGEGWGEGT", "TTT H TTT"], {"T": "titanium_plate", "G": "hull_glass", "E": "germanium_ingot", "W": "optic_fiber", "H": "control_unit_6"})
grand("fall_stabilizer", ["SS   SS", "SG   GS", "SV   VS", "SVVHVVS", "SSSSSSS", "N N N N"], {"S": "skysteel_plate", "G": "gyroscope", "V": "vanadium_ingot", "H": "control_unit_7", "N": "saturnite_ingot"})
grand("system_core", ["   GGG   ", "  GSOSG  ", " GMVJVMG ", "GSVWWWVSG", "GEKWAWKEG", "GSVWWWVSG", " GMVCVMG ", "  GNONG  ", "   GGG   "], dict(zip("GSOMVJWEKACN", "diamond_glass star_shard osmium_ingot stellar_alloy refractory_ingot jovium_ingot optic_fiber earth_record kronium_ingot antimatter_cell caelium_ingot neptunium_ingot".split())))
# ====================================================================== достижения
adv("electronics", "assembly", "chip_1", has("chip_1"), "goal"); adv("grand_table", "electronics", "grand_table", code, "goal"); adv("miner", "jupiter", "miner_craft", code, "challenge"); adv("station_launch", "jupiter", "station_yard", code, "challenge"); adv("station", "station_launch", "station_console", code, "challenge"); adv("station_full", "station", "orbital_lab", code, "challenge")
adv("first_log", "landing", "expedition_log", code); adv("whole_story", "first_log", "expedition_log", code, "challenge")
# ====================================================================== мир станции: пустота у Земли
dt = json.load(open(D+"dimension_type/belt.json")); dt.update({"effects": i("station"), "ambient_light": .10, "fixed_time": 6000}); dump(D+"dimension_type/station.json", dt)
dump(BIO+"station_orbit.json", {"has_precipitation": False, "temperature": 0.8, "downfall": 0.0, "effects": {"fog_color": 0, "sky_color": 0, "water_color": int("3c8cc8", 16), "water_fog_color": int("08243c", 16), **mus("music_station")}, "spawners": {}, "spawn_costs": {}, "carvers": {}, "features": []})
dump(D+"dimension/station.json", {"type": i("station"), "generator": {"type": "minecraft:flat", "settings": {"biome": i("station_orbit"), "lakes": False, "features": False, "layers": [{"block": "minecraft:air", "height": 1}], "structure_overrides": []}}})
print("station ok", len(GR), "чертежей")
