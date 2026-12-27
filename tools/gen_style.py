"""Космотехнический стиль: тёмная сталь, панели, станки. Запускает gen_mars.py и дополняет его.
Все рисунки оригинальные, рисуются этим скриптом."""
exec(open("tools/gen_mars.py").read())
import math
STEEL = ["1d1a24", "2b2834", "3b3846", "504d5b", "6a6875", "8b8994", "aeadb5"]
TI = ["28304e", "3f5078", "6382a8", "93b6d0", "c6e2ec", "f2ffff"]
OR = ["5a1f24", "8e3524", "c2562a", "e8853a", "f8b456", "ffe08c"]
RUST = ["7a3230", "9c442f", "bd5c33", "d3773c", "e3924b", "f0ae66"]
c_ = lambda p, k: rgb(p[max(0, min(len(p)-1, k))])

def canvas(p, k): return np.tile(c_(p, k), (16, 16, 1)).astype(float)
def rect(a, x0, y0, x1, y1, col): a[y0:y1+1, x0:x1+1] = rgb(col) if isinstance(col, str) else col
def bevel(a, x0, y0, x1, y1, p, k, fill=True):
    """Выпуклая пластина: свет сверху слева, тень снизу справа."""
    if fill: rect(a, x0, y0, x1, y1, c_(p, k))
    rect(a, x0, y0, x1, y0, c_(p, k+1)); rect(a, x0, y0, x0, y1, c_(p, k+1)); rect(a, x0, y1, x1, y1, c_(p, k-1)); rect(a, x1, y0, x1, y1, c_(p, k-1)); a[y0, x0] = c_(p, k+2)
def frame(p=STEEL, inner=1):
    """Общая рама станков: тёмный контур, угловые накладки с болтами."""
    a = canvas(p, 0); bevel(a, 0, 0, 15, 15, p, 3); rect(a, 2, 2, 13, 13, c_(p, 0)); rect(a, 3, 3, 12, 12, c_(p, inner))
    for x in (0, 12):
        for y in (0, 12): bevel(a, x, y, x+3, y+3, p, 4); a[y+1+(y > 0), x+1+(x > 0)] = c_(p, 1)
    return a
def hazard(a, y0, y1, x0=1, x1=14):
    for y in range(y0, y1+1):
        for x in range(x0, x1+1): a[y, x] = rgb("f0a830" if (x+y) % 6 < 3 else "2b2834")*(1 if y == y0 else .86)
new = {}
def grain(a, seed, k=.05):
    r = np.random.default_rng(seed).random((16, 16)); return a*(1 + (np.round(r*3)/3-.5)[..., None]*2*k)

# --- грунт и камень: крупные мягкие пятна, тени уходят в пурпур, свет в жёлтый
def soft(p, seed, bands=0.0, contrast=1.0):
    y = np.arange(16)[:, None]; x = np.arange(16)[None, :]
    v = .6*tnoise(4, seed) + .4*tnoise(8, seed+1)
    if bands: v = v*(1-bands) + bands*(.5+.5*np.sin((y*2 + 2.0*np.sin(x*2*np.pi/16))*2*np.pi/16*1.0 + seed))
    v = (v-v.min())/(v.max()-v.min()); v = np.clip(.5+(v-.5)*contrast, 0, .999)
    return ramp(v, p)
new["mars_regolith"] = soft(RUST[1:], 210, .0, .8); new["mars_sand"] = soft(RUST[2:]+["f8c47e"], 220, .55, .8)
new["mars_stone"] = soft(RUST[:5], 230, .35); new["ochre_stone"] = soft(["9a5a34", "b87840", "cf954c", "e0ae5e", "eec478"], 240, .5); new["pale_stone"] = soft(["a07868", "bd9680", "d2b096", "e4c8aa", "f2dcc0"], 250, .5)
new["mars_basalt"] = soft(["241c2a", "302634", "40323e", "523f48", "655054"], 260, .2); new["salt_crust"] = soft(["bfa8a8", "d6c2ba", "e8d8cc", "f6ebdf", "fffaf0"], 270); new["mars_ice"] = soft(["6c9ed0", "8ec0e6", "b0dcf4", "d2f2fc", "f4ffff"], 280)
def cobble(p, seed, dark):
    r = np.random.default_rng(seed); out = np.zeros((16, 16, 3)); q = [(2, 2), (8, 1), (13, 4), (4, 7), (10, 8), (15, 11), (1, 12), (7, 13), (12, 15)]
    for y in range(16):
        for x in range(16):
            d = sorted(((min(abs(x-a), 16-abs(x-a))**2*.7 + min(abs(y-b), 16-abs(y-b))**2)**.5, k, (x-a+8) % 16-8, (y-b+8) % 16-8) for k, (a, b) in enumerate(q))
            e = d[1][0]-d[0][0]; lit = -(d[0][2]+d[0][3]*1.4)
            out[y, x] = rgb(dark) if e < .75 else c_(p, 2+(lit > 1.5)+(lit > 3.2)-(lit < -2)+(d[0][1] % 3 == 0 and 1 or 0)-0)
    return out
new["mars_cobblestone"] = cobble(RUST, 5, "64282c")
def brick(p, dark, rows=2):
    a = canvas(p, 2)
    for r in range(2):
        for k in (0, 1):
            x0 = k*8 + (4 if r else 0)
            for y in range(8):
                for x in range(8):
                    X = (x0+x) % 16; a[r*8+y, X] = rgb(dark) if y == 7 or x == 7 else c_(p, 4 if y == 0 or x == 0 else 1 if y == 6 or x == 6 else 2+(k ^ r))
    return a
new["mars_bricks"] = grain(brick(RUST, "64282c"), 7, .03)
a = canvas(RUST, 2); bevel(a, 0, 0, 15, 15, RUST, 3); new["polished_mars_stone"] = grain(a, 8, .04)
a = canvas(RUST, 2); bevel(a, 0, 0, 15, 15, RUST, 3); bevel(a, 3, 3, 12, 12, RUST, 1); rect(a, 6, 4, 9, 11, c_(RUST, 4)); rect(a, 4, 6, 11, 9, c_(RUST, 4)); rect(a, 6, 6, 9, 9, c_(RUST, 0)); rect(a, 7, 7, 8, 8, rgb("8ff5ff")); new["chiseled_mars_stone"] = grain(a, 9, .03)
a = canvas(RUST, 2)
for x in range(16): a[:, x] = c_(RUST, [0, 3, 4, 2, 1, 3, 4, 2, 1, 3, 4, 2, 1, 3, 4, 0][x])
new["mars_pillar"] = grain(a, 10, .03); a = canvas(RUST, 2); bevel(a, 0, 0, 15, 15, RUST, 3); bevel(a, 3, 3, 12, 12, RUST, 2); bevel(a, 6, 6, 9, 9, RUST, 1); new["mars_pillar_top"] = a

# --- руды: крупные огранённые самородки с тёмным контуром
def nuggets(base, p, seed):
    a = new[base].copy(); r = np.random.default_rng(seed); shapes = [[(0, 0), (1, 0), (2, 0), (0, 1), (1, 1), (2, 1), (1, 2)], [(1, 0), (2, 0), (0, 1), (1, 1), (2, 1), (0, 2), (1, 2)], [(0, 0), (1, 0), (1, 1), (2, 1), (2, 2)], [(1, 0), (0, 1), (1, 1), (1, 2), (2, 2)], [(0, 0), (1, 0), (0, 1)]]
    for k, (x, y) in enumerate(((1, 1), (8, 2), (12, 7), (4, 7), (8, 11), (1, 12))):
        x += int(r.integers(0, 2)); y += int(r.integers(0, 2)); s_ = shapes[(k+seed) % 5]
        for dx, dy in s_: a[(y+dy+1) % 16, (x+dx+1) % 16] = a[(y+dy+1) % 16, (x+dx+1) % 16]*.55
        for n_, (dx, dy) in enumerate(s_): a[(y+dy) % 16, (x+dx) % 16] = c_(p, 5 if n_ == 0 else 4 if dy == 0 else 3 if dx < 2 else 2)
    return a
for n, b_, p, s_ in (("hematite_ore", "mars_stone", ["5a2a30", "7c4640", "a8705c", "d8a488", "f4cdb0", "fff0dc"], 1), ("mars_copper_ore", "mars_stone", ["2c4a48", "3c7a68", "4fb490", "e8885a", "ffb27e", "ffdcb4"], 2), ("titanium_ore", "mars_stone", TI, 3), ("sulfur_ore", "mars_basalt", ["6a5418", "a07c1c", "d0a824", "f0d23c", "fff07a", "ffffd0"], 4),
    ("cinnabar_ore", "mars_stone", ["4a0a24", "7c1030", "b81a34", "ea3a40", "ff7a6a", "ffd0c0"], 5), ("impact_diamond_ore", "mars_stone", ["1c5a78", "2a8ca4", "3cc4cc", "7cecea", "c0fff8", "ffffff"], 6), ("helium_ore", "mars_basalt", ["3a2470", "5a3cb0", "8260e4", "b090ff", "dcc8ff", "ffffff"], 7)): new[n] = nuggets(b_, p, s_)

# --- металлы и панели
def plates(p):
    a = canvas(p, 0)
    for y in (0, 8):
        for x in (0, 8): bevel(a, x, y, x+7, y+7, p, 3); a[y+2, x+2] = c_(p, 1); a[y+5, x+5] = c_(p, 1)
    return a
new["hull_plating"] = grain(plates(STEEL), 20, .03)
a = canvas(TI, 1)
for y in range(16): a[y] = c_(TI, [3, 4, 3, 2, 1, 3, 4, 3, 2, 1, 3, 4, 3, 2, 1, 1][y])
bevel(a, 0, 0, 15, 15, TI, 3, False); new["titanium_block"] = a
def factory(p, core):
    a = frame(p); bevel(a, 3, 3, 12, 12, STEEL, 2); rect(a, 4, 4, 11, 11, c_(STEEL, 0)); rect(a, 5, 5, 10, 10, core)
    for y in (6, 8): rect(a, 5, y, 10, y, rgb(core)*1.25 if isinstance(core, str) else core)
    a[5, 5:8] = rgb("ffffff"); return a
new["titanium_factory_block"] = factory(TI, "5f9ea8"); a = frame(TI); rect(a, 3, 3, 12, 12, c_(STEEL, 1)); rect(a, 3, 3, 12, 3, c_(STEEL, 0)); rect(a, 4, 12, 12, 12, c_(STEEL, 3)); new["titanium_panel"] = a
def pillar(p, glow=None):
    a = canvas(p, 1)
    for x in range(16): a[:, x] = c_(p, [1, 4, 3, 0, 2, 4, 3, 2, 2, 3, 4, 2, 0, 3, 2, 0][x])
    for y in (0, 1, 14, 15): a[y] = c_(p, 4 if y in (0, 14) else 1); 
    if glow: rect(a, 6, 2, 9, 13, rgb(glow)); rect(a, 7, 2, 8, 13, np.minimum(255, rgb(glow)*1.35+40)); rect(a, 5, 2, 5, 13, c_(STEEL, 0)); rect(a, 10, 2, 10, 13, c_(STEEL, 0))
    return a
new["titanium_pillar"] = pillar(TI); new["glowing_pillar"] = pillar(STEEL, "3cc4e8"); a = frame(TI); bevel(a, 4, 4, 11, 11, TI, 2); bevel(a, 6, 6, 9, 9, TI, 1); new["titanium_pillar_top"] = a
a = frame(); rect(a, 5, 5, 10, 10, rgb("3cc4e8")); rect(a, 6, 6, 9, 9, rgb("c0fbff")); new["glowing_pillar_top"] = a
a = frame(); hazard(a, 3, 12, 3, 12); new["hazard_panel"] = a
a = frame(OR); bevel(a, 3, 3, 12, 12, OR, 2); [rect(a, 4, y, 11, y, c_(OR, 1)) for y in (5, 7, 9)]; new["rocket_shell"] = a
a = canvas(STEEL, 1); bevel(a, 0, 0, 15, 15, STEEL, 3)
for y in range(1, 15):
    for x in range(1, 15):
        d = max(abs(x-7.5), abs(y-7.5)); a[y, x] = c_(STEEL, 0 if int(d) % 3 == 0 else 2) if abs(x-7.5) != abs(y-7.5) else c_(STEEL, 4)
hazard(a, 0, 0, 0, 15); hazard(a, 15, 15, 0, 15); new["launch_pad"] = a
a = frame(); rect(a, 4, 4, 11, 11, rgb("ffd890")); rect(a, 5, 5, 10, 10, rgb("fff6dc")); rect(a, 3, 7, 12, 8, c_(STEEL, 2)); new["hull_light"] = a
new["machine_frame"] = frame(); bevel(new["machine_frame"], 4, 4, 11, 11, STEEL, 2); rect(new["machine_frame"], 6, 6, 9, 9, c_(STEEL, 0))
OLDP = ["0e1a1e", "16282c", "21393c", "30504e", "467068", "68998a", "9ccab4"]
a = frame(OLDP); bevel(a, 4, 4, 11, 11, OLDP, 2); new["ancient_metal"] = grain(a, 30, .06); a = canvas(OLDP, 1)
for y in (0, 8):
    for x in (0, 8): bevel(a, x, y, x+7, y+7, OLDP, 2); rect(a, x+3, y+3, x+4, y+4, c_(OLDP, 1))
new["ancient_tile"] = grain(a, 31, .06); a = frame(OLDP); rect(a, 4, 4, 11, 11, rgb("48c8a4")); rect(a, 5, 5, 10, 10, rgb("a8ffe0")); rect(a, 7, 3, 8, 12, c_(OLDP, 1)); new["ancient_lamp"] = a

# --- станки
def machine(bottom=True):
    a = frame(); rect(a, 2, 2, 13, 13, c_(STEEL, 2)); bevel(a, 2, 2, 13, 13, STEEL, 2)
    if bottom: hazard(a, 13, 14)
    return a
side = machine(); [rect(side, 4, y, 11, y, c_(STEEL, 0)) for y in (5, 7, 9)]; new["machine_side"] = side
top = frame(); bevel(top, 3, 3, 12, 12, STEEL, 3); [rect(top, 5, y, 10, y, c_(STEEL, 0)) for y in (5, 7, 9)]; new["machine_top"] = top; new["machine_bottom"] = plates(STEEL)
for lit in (0, 1):
    s_ = "_on" if lit else ""
    a = machine(); rect(a, 3, 3, 12, 7, c_(STEEL, 0)); hot = ["ffe08c", "f8b456", "e8853a", "c2562a"] if lit else ["3b3846", "2b2834", "2b2834", "1d1a24"]
    for x in range(4, 12): h = [2, 3, 4, 3, 4, 2, 3, 2][x-4]; [rect(a, x, 7-k, x, 7-k, hot[min(3, k)]) for k in range(h)]
    rect(a, 3, 5, 12, 5, c_(STEEL, 3)); a[10, 4] = rgb("58ff8c" if lit else "7c1030"); rect(a, 7, 10, 11, 10, c_(STEEL, 0)); new["combustion_generator_front"+s_] = a
    a = machine(); rect(a, 4, 3, 11, 11, c_(STEEL, 0)); bevel(a, 4, 3 if not lit else 4, 11, 5 if not lit else 6, STEEL, 4); bevel(a, 4, 9, 11, 11, STEEL, 4); rect(a, 6, 8, 9, 8, rgb("f8b456" if lit else "504d5b")); a[4, 13] = rgb("58ff8c" if lit else "7c1030"); new["compressor_front"+s_] = a
    a = machine(); bevel(a, 3, 3, 12, 11, STEEL, 1)
    for y in range(4, 11):
        for x in range(4, 12):
            d = math.hypot(x-7.5, y-7); blade = (math.atan2(y-7, x-7.5)+(math.pi/4 if lit else 0)) % (math.pi/2) < .75
            if d < 3.9: a[y, x] = rgb("7cecff" if lit else "8b8994") if d < 1.2 else rgb("3cc4e8" if lit else "6a6875") if blade else c_(STEEL, 0)
    a[4, 13] = rgb("58ff8c" if lit else "7c1030"); new["oxygen_generator_front"+s_] = a
    a = machine(); 
    for x0, col in ((3, "f0d23c"), (7, "b090ff"), (11, "ff9a4a")): rect(a, x0, 3, x0+2, 11, c_(STEEL, 0)); rect(a, x0, 6 if lit else 9, x0+1, 11, rgb(col)); rect(a, x0, 6 if lit else 9, x0, 11, np.minimum(255, rgb(col)*1.2))
    new["fuel_refinery_front"+s_] = a
a = canvas(STEEL, 0); bevel(a, 0, 0, 15, 15, STEEL, 4)
for y0 in (1, 6, 11):
    for x0 in (1, 6, 11): rect(a, x0, y0, x0+3, y0+3, rgb("1c3a78")); rect(a, x0, y0, x0+3, y0, rgb("3c74c8")); rect(a, x0, y0, x0, y0+3, rgb("2f5ca8")); a[y0+1, x0+1] = rgb("8cc4f8")
new["solar_panel_top"] = a; a = canvas(STEEL, 2); bevel(a, 0, 10, 15, 15, STEEL, 3); hazard(a, 13, 13, 1, 14); new["solar_panel_side"] = a
a = machine(False); rect(a, 2, 2, 13, 9, c_(STEEL, 0)); rect(a, 3, 3, 12, 8, rgb("0c2430"))
for x, y in ((4, 7), (5, 6), (6, 6), (7, 5), (8, 4), (9, 4), (10, 5), (11, 6)): a[y, x] = rgb("3cf0c8")
[rect(a, 3, y, 12, y, rgb("123a48")) for y in (5,)]; a[4, 9] = rgb("e0fff8")
for x, col in ((3, "ea3a40"), (5, "f0a830"), (7, "58ff8c"), (9, "3cc4e8"), (11, "b090ff")): rect(a, x, 11, x, 12, rgb(col))
new["rocket_console_front"] = a; new["rocket_console_side"] = new["machine_side"]
a = machine(); rect(a, 2, 2, 13, 5, rgb("4a2c24")); rect(a, 2, 2, 13, 2, rgb("6e4434")); [rect(a, x, 7, x+1, 11, rgb("3c74c8")) for x in (4, 7, 10)]; new["hydroponic_side"] = a
a = soft(["3a2030", "4a2c34", "5c3a3a", "6e4a42"], 300); bevel(a, 0, 0, 15, 15, STEEL, 3, False); [rect(a, 1, y, 14, y, rgb("3c74c8")) for y in (4, 11)]; [rect(a, 1, y, 14, y, rgb("8cc4f8")) for y in ()]; new["hydroponic_top"] = a
for n in ("oxygen_generator_side", "oxygen_generator_top"): new[n] = new["machine_side" if n.endswith("side") else "machine_top"]
a = canvas(STEEL, 2); [rect(a, 0, y, 15, y, c_(STEEL, k)) for y, k in ((5, 4), (6, 3), (7, 2), (8, 2), (9, 1), (10, 0))]; rect(a, 0, 7, 15, 8, rgb("f0a830")); new["cable"] = a
sv = new["mars_basalt"].copy()
for y in range(16):
    for x in range(16):
        r_ = max(abs(x-7.5), abs(y-7.5)) + tnoise(4, 137)[y, x]*1.6
        if r_ < 3.6: sv[y, x] = rgb("1d1020")
        elif r_ < 6.4: sv[y, x] = rgb(["d0a824", "f0d23c", "fff07a"][int(rng.integers(3))])
new["sulfur_vent_top"] = sv
for n, t in new.items(): save("block", n, t)
g = np.tile(rgb("a8e4ff"), (16, 16, 1)); al_ = np.full((16, 16), .16); f_ = canvas(STEEL, 0); bevel(f_, 0, 0, 15, 15, STEEL, 4)
for y in range(16):
    for x in range(16):
        if min(x, y, 15-x, 15-y) < 1 or (min(x, 15-x) < 2 and min(y, 15-y) < 2): g[y, x] = f_[y, x]; al_[y, x] = 1
for x, y in ((3, 5), (4, 4), (5, 3), (9, 12), (10, 11), (11, 10), (12, 9), (4, 6), (5, 5), (6, 4)): g[y, x] = 255; al_[y, x] = .75
save("block", "hull_glass", g, al_)
dt, db = canvas(STEEL, 2), canvas(STEEL, 2); bevel(dt, 0, 0, 15, 17-1, STEEL, 3); bevel(db, 0, 0, 15, 15, STEEL, 3)
bevel(dt, 2, 3, 13, 10, STEEL, 1); rect(dt, 3, 4, 12, 9, rgb("3c7a94")); rect(dt, 3, 4, 12, 5, rgb("8fe0f0")); rect(dt, 4, 4, 6, 4, rgb("ffffff")); rect(dt, 7, 0, 8, 15, c_(STEEL, 0)); hazard(dt, 13, 14, 1, 14)
hazard(db, 1, 2, 1, 14); bevel(db, 2, 5, 6, 12, STEEL, 2); bevel(db, 9, 5, 13, 12, STEEL, 2); rect(db, 7, 0, 8, 15, c_(STEEL, 0)); rect(db, 11, 3, 13, 3, rgb("58ff8c"))
save("block", "airlock_door_top", dt); save("block", "airlock_door_bottom", db)

# --- предметы
PAL.update({"0": "1d1a24", "1": "2b2834", "2": "3b3846", "3": "504d5b", "4": "6a6875", "5": "8b8994", "6": "aeadb5", "7": "e4e4ea", "A": "28304e", "B": "3f5078", "C": "6382a8", "D": "93b6d0", "E": "c6e2ec", "F": "f2ffff",
            "H": "5a1f24", "I": "8e3524", "J": "c2562a", "K": "e8853a", "L": "f8b456", "M": "ffe08c", "N": "7a3c34", "O": "b06048", "Q": "e8a080", "U": "ffd8b8", "V": "3cc4e8", "W": "c0fbff", "X": "58ff8c", "Z": "7c1030"})
def plate_item(name, d, m, l, h):
    rows = ["", "", "", ".......hhl", ".....hhllllm", "...hhlllllllm", "..hllllllllmmd", "..dmlllllmmmdd", "...ddmlmmmdd", ".....ddmdd", ".......d"]
    sprite(name, [r.replace("h", h).replace("l", l).replace("m", m).replace("d", d) if True else r for r in rows])
plate_item("titanium_plate", "B", "C", "D", "F"); plate_item("iron_plate", "3", "5", "6", "7"); plate_item("copper_plate", "I", "J", "K", "M")
sprite("titanium_rod", ["", "............EE", "...........EDCB", "..........EDCB", ".........EDCB", "........EDCB", ".......EDCB", "......EDCB", ".....EDCB", "....EDCB", "...EDCB", "..EDCB", "..CCB", "...B"])
sprite("raw_titanium", ["", ".......BBB", ".....BBDEDB", "....BDEFEDCB", "...BCDEEDCCB", "...BDDCDDCBB", "..BDEDCCCBDCB", "..BCDCCBBDDCB", "...BCCBBCDCCB", "....BBB.BCCB", ".........BB"])
sprite("titanium_ingot", ["", "", ".........AAA", "......AAAFEDA", "...AAAFFEEDDCA", "..AFFFEEEEDDCA", "..AEEEEEDDDCBA", "..ADEEDDDCCBBA", "..ACDDCCCBBAA", "..ABCCBBAAA", "...AAAA"])
sprite("rocket_nose_cone", [".......00", ".......LL", "......0MJ0", "......0LJ0", ".....0MLKJ0", ".....0LKKJ0", "....0MLKKJI0", "....0LKKKJI0", "...0MLKKKJJI0", "...0LKKKKJJI0", "..04555554432", "..03444443321", "...0000000000"])
sprite("rocket_fin", ["", "....00", "....0L0", "....0LK0", "....0LKK0", "....0LKKJ0", "....05KKJJ0", "....05KJJJI0", "....05KJJIII0", "....05400JII0", "....0540.0II0", "....0540..0H0", "....000...00"])
sprite("rocket_engine", ["", "....00000000", "....05666543", "....00000000", ".....0566540", "....05000030", "....0V0WV030", "....05000030", ".....0566430", ".....0554430", "....056554430", "...05665544330", "...0000000000", "....JKLMLKJ", ".....JKLKJ"])
sprite("fuel_tank", ["......0000", ".....056540", "....00000000", "...0566655430", "...05KKLLKJ30", "...05KKLLKJ30", "...0566655430", "...0554444330", "...0566655430", "...05KKLLKJ30", "...05KKLLKJ30", "...0566655430", "....00000000", ".....05..30", ".....00..00"])
sprite("fuel_cell", ["", "......0000", "......0560", ".....000000", ".....05LM30", ".....0KLM30", ".....0KLM30", ".....0JKL30", ".....0JKL30", ".....0JKL30", ".....000000", "......0560", "......0000"])
sprite("oxygen_canister", ["......000", ".....05640", "......030", "....0000000", "...0F777650", "...07VVVV50", "...07VWWV50", "...07VWVV50", "...07VVVV50", "...07766640", "...07666540", "...06655430", "....0000000"])
sprite("signal_scanner", [".........LM", ".........L0", "........00", "...000000000", "..05666666540", "..05000000040", "..050XGGGG040", "..050GXXGG040", "..050GGGXG040", "..05000000040", "..054Z4K4V430", "..05444444330", "...000000000"])
suitp = {"o": "0", "w": "7", "l": "6", "m": "5", "d": "3"}
sprite("spacesuit_helmet", ["", "....00000000", "...0777777660", "..077000000660", "..07LMMLKKJ050", "..07LMLKKJJ050", "..07KLKKJJI050", "..07KKKJJII050", "..066000000550", "...0665555540", "....00000000", ".....0VV0"])
sprite("spacesuit_chestplate", ["..0000....0000", ".077760000776650"[:16], ".07776666666550", ".0077KK77665500", "...07KK66VV50", "...0777666VV0"[:14], "...0776666550", "...0333333330", "...0776666550", "...0766665540", "....00000000"])
sprite("spacesuit_leggings", ["...0000000000", "...0333333330", "...0777666550", "...0777066550", "...077000655"+"0", "...0KK0.0KJ0", "...0770.0650", "...0760.0650", "...0760.0550", "...0000.0000"])
sprite("spacesuit_boots", ["", "", "...0000.0000", "...0760.0760", "...0KK0.0KJ0", "..07660.07660", ".0776600776650"[:15], ".0333330333330", "..00000.00000"])
sprite("airlock_door", ["...0000000000", "...0566005540", "...05VW00WV40", "...05VV00VV40", "...0556005540", "...0LL000LL00", "...05540054"+"40", "...0532005320", "...0532005320", "...0532005320", "...0554005440", "...0000000000"])
item_flat("airlock_door")

# --- баллоны кислорода для экрана (62x26: пустые, затем полные)
hud = np.zeros((52, 60, 4), "uint8")
tank = [".....0000000000.....", ".....0555666630.....", "......00055000......", "...00000000000000...", "..0777777777777760.."] + [".077cccccccccccc650."]*15 + ["..0766666666665550..", "...00000000000000..."]
for v_, full in ((0, 0), (26, 1)):
    for k in (0, 1):
        for y, r_ in enumerate(tank):
            for x, ch in enumerate(r_):
                if ch == ".": continue
                col = rgb("1d1a24") if ch == "c" and not full else rgb("7ce8ff" if x < 8 else "3cc4e8" if x < 13 else "2a8cc0") if ch == "c" else rgb(PAL[ch])
                hud[v_+2+y, k*22+1+x] = (*col.astype(int), 255)
        for x, y in ((8, 9), (9, 8), (10, 8), (11, 9), (8, 10), (11, 10), (8, 11), (11, 11), (9, 12), (10, 12), (13, 12), (13, 14), (14, 13), (14, 15), (13, 15)):
            if True: hud[v_+2+y, k*22+1+x-1] = (*(rgb("f2ffff") if full else rgb("504d5b")).astype(int), 255)
os.makedirs(A+"textures/gui", exist_ok=True); Image.fromarray(hud).save(A+"textures/gui/oxygen.png")

# ====================================================================== модели и данные новых блоков
def both(n): state(n, {"": {"model": i("block/"+n)}}); item_block(n)
cubes = ["titanium_factory_block", "titanium_panel", "hazard_panel", "rocket_shell", "chiseled_mars_stone", "machine_frame"]
for n in cubes: model(n, "cube_all", {"all": n}); both(n)
for n in ("titanium_pillar", "glowing_pillar", "mars_pillar"):
    model(n, "cube_column", {"side": n, "end": n+"_top"}); item_block(n)
    state(n, {"axis=y": {"model": i("block/"+n)}, "axis=z": {"model": i("block/"+n), "x": 90}, "axis=x": {"model": i("block/"+n), "x": 90, "y": 90}})
def boxmodel(n, els, tx, rt=None): dump(A+f"models/block/{n}.json", {"parent": "minecraft:block/block", "textures": {**{k: i("block/"+v) for k, v in tx.items()}}, "elements": els})
def el(f, t, faces): return {"from": f, "to": t, "faces": faces}
S4 = ("north", "south", "east", "west")
boxmodel("launch_pad", [el([0, 0, 0], [16, 4, 16], {"up": {"texture": "#top"}, "down": {"texture": "#side", "cullface": "down"}, **{f: {"texture": "#side", "uv": [0, 12, 16, 16], "cullface": f} for f in S4}})], {"top": "launch_pad", "side": "hull_plating", "particle": "launch_pad"}); both("launch_pad")
boxmodel("solar_panel", [el([0, 0, 0], [16, 6, 16], {"up": {"texture": "#top"}, "down": {"texture": "#bottom", "cullface": "down"}, **{f: {"texture": "#side", "uv": [0, 10, 16, 16], "cullface": f} for f in S4}})], {"top": "solar_panel_top", "side": "solar_panel_side", "bottom": "machine_bottom", "particle": "solar_panel_side"})
MACH = ["combustion_generator", "compressor", "oxygen_generator", "fuel_refinery"]
rots = (("north", 0), ("east", 90), ("south", 180), ("west", 270))
for n in MACH:
    for s_ in ("", "_on"): dump(A+f"models/block/{n}{s_}.json", {"parent": "minecraft:block/orientable_with_bottom", "textures": {"front": i(f"block/{n}_front{s_}"), "side": i("block/machine_side"), "top": i("block/machine_top"), "bottom": i("block/machine_bottom")}})
    state(n, {f"facing={f},lit={l}": {"model": i("block/"+n+("_on" if l == "true" else "")), "y": y} for f, y in rots for l in ("false", "true")}); item_block(n)
state("solar_panel", {f"facing={f},lit={l}": {"model": i("block/solar_panel"), "y": y} for f, y in rots for l in ("false", "true")}); item_block("solar_panel")
dump(A+"models/block/rocket_console.json", {"parent": "minecraft:block/orientable_with_bottom", "textures": {"front": i("block/rocket_console_front"), "side": i("block/machine_side"), "top": i("block/machine_top"), "bottom": i("block/machine_bottom")}})
boxmodel("cable_core", [el([5, 5, 5], [11, 11, 11], {f: {"texture": "#c", "uv": [5, 5, 11, 11]} for f in S4+("up", "down")})], {"c": "cable", "particle": "cable"})
boxmodel("cable_arm", [el([5, 5, 0], [11, 11, 5], {**{f: {"texture": "#c", "uv": [0, 5, 5, 11]} for f in ("east", "west")}, "up": {"texture": "#c", "uv": [0, 5, 5, 11], "rotation": 90}, "down": {"texture": "#c", "uv": [0, 5, 5, 11], "rotation": 90}, "north": {"texture": "#c", "uv": [5, 5, 11, 11]}})], {"c": "cable", "particle": "cable"})
dump(A+"blockstates/cable.json", {"multipart": [{"apply": {"model": i("block/cable_core")}}] + [{"when": {f: "true"}, "apply": {"model": i("block/cable_arm"), **r_}} for f, r_ in (("north", {}), ("east", {"y": 90}), ("south", {"y": 180}), ("west", {"y": 270}), ("up", {"x": 270}), ("down", {"x": 90}))]})
dump(A+"models/item/cable.json", {"parent": "minecraft:block/block", "textures": {"c": i("block/cable")}, "elements": [el([5, 5, 0], [11, 11, 16], {f: {"texture": "#c", "uv": [0, 5, 16, 11], **({"rotation": 90} if f in ("up", "down") else {})} if f not in ("north", "south") else {"texture": "#c", "uv": [5, 5, 11, 11]} for f in S4+("up", "down")})]})
parts = ["titanium_plate", "iron_plate", "copper_plate", "titanium_rod", "rocket_nose_cone", "rocket_fin", "rocket_engine", "fuel_tank", "fuel_cell"]
for n in parts: item_flat(n)
added = cubes + ["titanium_pillar", "glowing_pillar", "mars_pillar", "launch_pad", "solar_panel", "cable"] + [m_ for m_ in MACH if m_ != "oxygen_generator"]
for n in added: lt(n, {"type": "minecraft:item", "name": i(n)})
def more(path, vals): o = json.load(open(path)); o["values"] = list(dict.fromkeys(o["values"]+[v if ":" in v else i(v) for v in vals])); dump(path, o)
more(R+"data/minecraft/tags/block/mineable/pickaxe.json", added)
for t, n in (("plates/titanium", "titanium_plate"), ("plates/iron", "iron_plate"), ("plates/copper", "copper_plate"), ("rods/titanium", "titanium_rod")): tag("item", t, [n], "c")
dump(R+"data/neoforge/data_maps/item/furnace_fuels.json", {"values": {i("sulfur"): {"burn_time": 800}, i("fuel_cell"): {"burn_time": 12800}}})

# --- прогрессия: руда -> слиток -> пластина -> детали ракеты
P_, I_, Cp = "titanium_plate", "iron_plate", "copper_plate"
shaped("machine_frame", ["#i#", "i i", "#i#"], {"#": "minecraft:iron_ingot", "i": "minecraft:copper_ingot"})
shaped("solar_panel", ["ggg", "crc", "iii"], {"g": "minecraft:glass", "c": "minecraft:copper_ingot", "r": "minecraft:redstone", "i": "minecraft:iron_ingot"}); shaped("cable", ["ccc", "rrr", "ccc"], {"c": "minecraft:copper_ingot", "r": "minecraft:redstone"}, 12)
shaped("combustion_generator", ["iri", "mfm", "ccc"], {"i": "minecraft:iron_ingot", "r": "minecraft:redstone", "m": "minecraft:copper_ingot", "f": "machine_frame", "c": "mars_cobblestone"})
shaped("compressor", ["iai", "rfr", "ccc"], {"i": "minecraft:iron_ingot", "a": "titanium_ingot", "r": "minecraft:redstone", "f": "machine_frame", "c": "mars_cobblestone"})
shaped("oxygen_generator", ["ghg", "rfr", "cbc"], {"g": "minecraft:glass", "h": "minecraft:iron_ingot", "r": "minecraft:redstone", "f": "machine_frame", "c": "minecraft:copper_ingot", "b": "minecraft:bucket"})
shaped("fuel_refinery", ["ptp", "rfr", "ccc"], {"p": P_, "t": "oxygen_canister", "r": "minecraft:redstone", "f": "machine_frame", "c": Cp})
shaped("titanium_rod", ["#", "#"], {"#": "titanium_ingot"}, 4); shaped("hull_plating", ["ip", "pi"], {"i": I_, "p": P_}, 16); shaped("titanium_panel", ["p", "p"], {"p": P_}, 8); shaped("titanium_factory_block", ["pip", "ili", "pip"], {"p": P_, "i": I_, "l": "aurorite_crystal"}, 16)
shaped("titanium_pillar", ["r", "p", "r"], {"r": "titanium_rod", "p": P_}, 6); shaped("glowing_pillar", ["iri", "iai", "iri"], {"i": I_, "r": "titanium_rod", "a": "aurorite_crystal"}, 6); shaped("hazard_panel", ["pyp", "ypy", "pyp"], {"p": I_, "y": "sulfur"}, 8)
shaped("rocket_shell", ["pcp", "c c", "pcp"], {"p": P_, "c": Cp}, 8); shaped("launch_pad", ["ppp", "hhh"], {"p": I_, "h": "hull_plating"}, 9); shaped("chiseled_mars_stone", ["#", "#"], {"#": "polished_mars_stone"}); shaped("mars_pillar", ["#", "#"], {"#": "mars_bricks"}, 2)
shaped("rocket_nose_cone", [" r ", " c ", "ppp"], {"r": "titanium_rod", "c": Cp, "p": P_}); shaped("rocket_fin", ["p ", "pc", "p "], {"p": P_, "c": Cp}, 2); shaped("fuel_tank", ["pip", "p p", "pip"], {"p": P_, "i": I_}); shaped("rocket_engine", ["pfp", "chc", "p p"], {"p": P_, "f": "machine_frame", "c": Cp, "h": "helium_crystal"})
for n, p_ in {"helmet": ["###", "#g#"], "chestplate": ["#c#", "#w#", "###"], "leggings": ["###", "#w#", "# #"], "boots": ["# #", "#w#"]}.items(): shaped("spacesuit_"+n, p_, {"#": P_, **({"g": "hull_glass"} if n == "helmet" else {"w": "#minecraft:wool"}), **({"c": "oxygen_canister"} if n == "chestplate" else {})})
shaped("spacesuit_padding", ["ll", "ll"], {"l": "mars_lichen"}, 1, "minecraft:green_wool")
crash = json.load(open(D+"loot_table/chests/crash_site.json")); crash["pools"] += [one("solar_panel"), one("cable", 1, 6, 8)]; dump(D+"loot_table/chests/crash_site.json", crash)
adv("power", "landing", "solar_panel", has("solar_panel")); adv("plates", "titanium", "titanium_plate", has("titanium_plate")); adv("engine", "plates", "rocket_engine", has("rocket_engine"), "goal")
print("style", len(new))

# ====================================================================== 2.3.0: справочник, визор, урон, логотип не здесь
sprite("colonist_guide", ["", "...000000000", "..0KKKKKKKKI0", "..0KLLLLLLKI0", "..0KL0000LKI0", "..0KL0VV0LKI0", "..0KL0VW0LKI0", "..0KL0000LKI0", "..0KLLLLLLKI0", "..0KK5555KKI0", "..0KKKKKKKKI0", "..06777777760", "..0IIIIIIIII0", "...000000000"])
item_flat("colonist_guide"); shapeless("colonist_guide", ["minecraft:book", "mars_regolith"], "colonist_guide")
W_, H_ = 256, 144
vi = np.zeros((H_, W_, 4))
for y in range(H_):
    for x in range(W_):
        u, v = (x+.5)/W_*2-1, (y+.5)/H_*2-1
        d = (abs(u)**5 + abs(v)**5)**.2; e = (d-.955)/.045
        if d > 1.0: vi[y, x] = (24, 22, 30, 235)
        elif d > .985: vi[y, x] = (106, 104, 117, 220)
        elif d > .80: vi[y, x] = (20, 14, 18, 95*((d-.80)/.185)**2)
        s_ = u*.8+v+1.05                           # косой блик в левом верхнем углу
        if d < .95 and u < -.35 and v < .1 and (.12 < s_ < .20 or .25 < s_ < .28): vi[y, x] = (255, 236, 205, 16)
Image.fromarray(vi.astype("uint8")).save(A+"textures/gui/visor.png")
for n, (sc, ex) in {"no_air": ("never", 0.0), "star": ("never", .1), "meteor": ("never", .1)}.items(): dump(D+f"damage_type/{n}.json", {"message_id": "pocketsun."+n, "scaling": sc, "exhaustion": ex, **({"effects": "burning"} if n == "star" else {})})
tag("damage_type", "bypasses_armor", ["no_air"], "minecraft"); tag("damage_type", "no_knockback", ["no_air", "star"], "minecraft"); tag("damage_type", "is_fire", ["star"], "minecraft"); tag("damage_type", "is_explosion", ["meteor"], "minecraft")
