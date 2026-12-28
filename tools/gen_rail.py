"""2.12.0: реактор Сабатье и маглев."""
exec(open("tools/gen_wild.py").read())
# --- реактор
for lit in (0, 1):
    s_ = "_on" if lit else ""
    a = machine(); rect(a, 3, 3, 12, 11, c_(STEEL, 0)); bevel(a, 6, 3, 9, 11, STEEL, 1)
    rect(a, 7, 4, 8, 10, rgb("2a60c8" if lit else "2b2834"))
    if lit:
        for y, c in ((5, "9cd8ff"), (8, "e8f8ff"), (10, "6cb8ff")): a[y, 7] = rgb(c)
    for x, c in ((4, "8cf4dc"), (11, "3c8cf0")): rect(a, x, 5, x, 10, rgb(c) if lit else c_(STEEL, 2)); a[4, x] = c_(STEEL, 5)
    rect(a, 4, 7, 6, 7, c_(STEEL, 4)); rect(a, 9, 9, 11, 9, c_(STEEL, 4)); a[4, 13] = rgb("58ff8c" if lit else "7c1030"); save("block", "sabatier_reactor_front"+s_, a)
    dump(A+f"models/block/sabatier_reactor{s_}.json", {"parent": "minecraft:block/orientable_with_bottom", "textures": {"front": i("block/sabatier_reactor_front"+s_), "side": i("block/machine_side"), "top": i("block/machine_top"), "bottom": i("block/machine_bottom")}})
state("sabatier_reactor", rot4("sabatier_reactor", "_on")); item_block("sabatier_reactor"); pulse("sabatier_reactor_front_on", .72, t=5)
# --- рельсы: плита, два магнита и бегущая дорожка посередине
pl = canvas(IRON, 1); bevel(pl, 0, 0, 15, 15, IRON, 1); [rect(pl, 0, y, 15, y, c_(IRON, 0)) for y in (3, 11)]; save("block", "maglev_plate", grain(pl, 721, .04))
for m_, col in (("", "7ce8ff"), ("_stop", "f4f4ff"), ("_load", "58ff8c"), ("_unload", "ffa83c")):
    mg = canvas(["6a6875", "8b8994", "aeadb5", "d2d2da", "f4f4fa"], 3); rect(mg, 0, 0, 15, 0, c_(STEEL, 6)); mg[:, 7:9] = rgb(col); mg[::5] *= .82; save("block", "maglev_magnet"+m_, mg)
fr = []
for k in range(8):
    g = np.zeros((16, 16, 3)); g[:] = rgb("0c3c50")
    for y in range(16):
        q = (y+k*2) % 16
        for x in range(16): g[y, x] = rgb("e8ffff") if q in (0, 8) else rgb("7ce8ff") if q in (1, 9, 15, 7) else rgb("2a8cb0") if q in (2, 10) else rgb("0c3c50")
    fr.append(g)
Image.fromarray(np.vstack(fr).astype("uint8")).save(A+"textures/block/maglev_guide.png"); dump(A+"textures/block/maglev_guide.png.mcmeta", {"animation": {"frametime": 2, "interpolate": True}})
def bar(x0, y0, z0, x1, y1, z1, t, lift=0, ang=0):
    fs = {"up": {"texture": t, "uv": [x0, z0, x1, z1]}, "down": {"texture": t, "uv": [x0, z0, x1, z1]}}
    for f_, uv in (("north", [x0, 0, x1, max(.5, y1-y0)]), ("south", [x0, 0, x1, max(.5, y1-y0)]), ("east", [z0, 0, z1, max(.5, y1-y0)]), ("west", [z0, 0, z1, max(.5, y1-y0)])): fs[f_] = {"texture": t, "uv": uv}
    e_ = {"from": [x0, y0+lift, z0], "to": [x1, y1+lift, z1], "faces": fs}
    if ang: e_["rotation"] = {"origin": [8, 9, 8], "axis": "x", "angle": ang, "rescale": True}
    return e_
def straight(lift=0, ang=0): return [bar(2, 0, 0, 14, 1, 16, "#p", lift, ang), bar(3, 1, 0, 5, 2.4, 16, "#m", lift, ang), bar(11, 1, 0, 13, 2.4, 16, "#m", lift, ang), bar(7, 1, 0, 9, 1.4, 16, "#g", lift, ang)]
def curve():
    els = []
    for lo, hi, y0, y1, t in ((2, 14, 0, 1, "#p"), (3, 5, 1, 2.4, "#m"), (11, 13, 1, 2.4, "#m"), (7, 9, 1, 1.4, "#g")):
        for z in range(16):
            run = None
            for x in range(17):
                in_ = x < 16 and lo <= ((x+.5-16)**2+(z+.5-16)**2)**.5 < hi
                if in_ and run is None: run = x
                if not in_ and run is not None: els.append(bar(run, y0, z, x, y1, z+1, t)); run = None
    return els
TX = lambda m_: {"p": i("block/maglev_plate"), "m": i("block/maglev_magnet"+m_), "g": i("block/maglev_guide"), "particle": i("block/maglev_plate")}
def rmodel(n, els, m_=""): dump(A+f"models/block/{n}.json", {"parent": "minecraft:block/block", "ambientocclusion": False, "render_type": "minecraft:solid", "textures": TX(m_), "elements": els})
rmodel("maglev_rail", straight()); rmodel("maglev_rail_ne", straight(9, 45)); rmodel("maglev_rail_sw", straight(9, -45)); rmodel("maglev_rail_curve", curve())
def shapes(n): return {"north_south": {"model": i("block/"+n)}, "east_west": {"model": i("block/"+n), "y": 90}, "ascending_north": {"model": i("block/"+n+"_ne")}, "ascending_east": {"model": i("block/"+n+"_ne"), "y": 90}, "ascending_south": {"model": i("block/"+n+"_sw")}, "ascending_west": {"model": i("block/"+n+"_sw"), "y": 90}}
sh = shapes("maglev_rail"); sh.update({s_: {"model": i("block/maglev_rail_curve"), "y": y} for s_, y in (("south_east", 0), ("south_west", 90), ("north_west", 180), ("north_east", 270))}); state("maglev_rail", {"shape="+k: v for k, v in sh.items()})
st = {}
for m_ in ("stop", "load", "unload"):
    n = "maglev_station_"+m_; edge = [bar(1, 0, 0, 2, 3, 16, "#m"), bar(14, 0, 0, 15, 3, 16, "#m")]
    rmodel(n, straight()+edge, "_"+m_); rmodel(n+"_ne", straight(9, 45), "_"+m_); rmodel(n+"_sw", straight(9, -45), "_"+m_)
    st.update({f"mode={m_},shape={k}": v for k, v in shapes(n).items()})
state("maglev_station", st)
for n, m_ in (("maglev_rail", "maglev_rail"), ("maglev_station", "maglev_station_load")): dump(A+f"models/item/{n}.json", {"parent": i("block/"+m_), "display": {"gui": {"rotation": [40, 45, 0], "translation": [0, 3, 0], "scale": [.75, .75, .75]}}})
# --- предметы
tint("fuel_cell", "methane_cell", ["1d1a24", "2b4468", "3c6ca8", "6cb8ff", "c8ecff"])
art("superconductor", ["................", "...pppppppppp...", "..pPPPPPPPPPPp..", "..pPccccccccPp..", "..pPcwwwwwwcPp..", "..pPcwiiiiwcPp..", "..pPcwiWWiwcPp..", "..pPcwiWWiwcPp..", "..pPcwiiiiwcPp..", "..pPcwwwwwwcPp..", "..pPccccccccPp..", "..pPPPPPPPPPPp..", "...pppppppppp..."], {"p": "3a2e68", "P": "6a5aac", "c": "c06c3c", "w": "262430", "i": "a496e0", "W": "f4f0ff"})
art("maglev_engine", ["................", "................", ".........aa.....", "........aAa.....", "..gg....aAa.....", "..gGgdd.aAAddd..", "..gGgddddAAddd..", ".wwwwwwwwwwwwww.", "wwWWWWWWWWWWWWww", "cwoooooooooooowr", "cwwwwwwwwwwwwwwr", ".dddddddddddddd.", "..bbbbbbbbbbbb.."], {"g": "5c9cc4", "G": "b4e4f8", "a": "1c2c30", "A": "3f625e", "d": "33313e", "w": "bcbac4", "W": "ffffff", "o": "e8802c", "c": "8ff5ff", "r": "ff5040", "b": "3cc4e8"})
art("maglev_cargo", ["................", "................", ".kkkkkk..kkkkkk.", ".kLlLlk..kLlLlk.", ".kLlLlk..kLlLlk.", ".kooook..kooook.", ".kLlLlk..kLlLlk.", ".kLlLlk..kLlLlk.", "wwwwwwwwwwwwwwww", "wWWWWWWWWWWWWWWw", ".dddddddddddddd.", "..bbbbbbbbbbbb.."], {"k": "3c4658", "L": "94b0cc", "l": "7088a8", "o": "e8802c", "w": "bcbac4", "W": "ffffff", "d": "33313e", "b": "3cc4e8"})
for n in ("sabatier_reactor", "maglev_rail", "maglev_station"): lt(n, {"type": "minecraft:item", "name": i(n)})
more(TG+"mineable/pickaxe.json", ["sabatier_reactor", "maglev_rail", "maglev_station"])
tag("block", "rails", ["maglev_rail", "maglev_station"], "minecraft"); tag("item", "rails", ["maglev_rail", "maglev_station"], "minecraft")
RS = "minecraft:redstone"
shaped("sabatier_reactor", ["NGN", "TFT", "CBC"], {"N": "nickel_ingot", "G": "minecraft:glass", "T": "titanium_plate", "F": "machine_frame", "C": "copper_plate", "B": "minecraft:bucket"})
shaped("superconductor", [" S ", "IHI", " C "], {"S": "silicon", "I": "iridium_ingot", "H": "helium_crystal", "C": "copper_plate"}, 4)
shaped("maglev_rail", ["ICI", "PSP", "ICI"], {"I": "minecraft:iron_ingot", "C": "copper_plate", "P": "iron_plate", "S": "superconductor"}, 24)
shaped("maglev_station", ["RLR"], {"R": "maglev_rail", "L": "hull_light"}, 2)
shaped("maglev_engine", ["TG ", "SBS", "TCT"], {"T": "titanium_plate", "G": "hull_glass", "S": "superconductor", "B": "rover_battery", "C": "titanium_block"})
shaped("maglev_cargo", ["PHP", "TTT", "S S"], {"P": "iron_plate", "H": "minecraft:chest", "T": "titanium_plate", "S": "superconductor"})
ff_ = json.load(open(R+"data/neoforge/data_maps/item/furnace_fuels.json")); ff_["values"][i("methane_cell")] = {"burn_time": 1600}; dump(R+"data/neoforge/data_maps/item/furnace_fuels.json", ff_)
adv("methane", "power", "methane_cell", has("methane_cell")); adv("maglev", "meteorite", "maglev_engine", has("maglev_engine"), "goal")
print("rail ok")
