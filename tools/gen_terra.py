"""3.0.0: терраформирование."""
exec(open("tools/gen_rail.py").read())
for lit in (0, 1):
    s_ = "_on" if lit else ""
    # пульт генератора: труба с газом и три огонька
    a = machine(); rect(a, 2, 3, 13, 12, c_(STEEL, 0)); bevel(a, 3, 4, 8, 11, STEEL, 1); rect(a, 4, 5, 7, 10, rgb("16301e" if lit else "24222c"))
    if lit:
        for x, y, c in ((5, 9, "58ff8c"), (6, 7, "b8ffd0"), (4, 6, "3cc870"), (7, 10, "3cc870"), (5, 5, "8cf4b0")): a[y, x] = rgb(c)
    for k, y in enumerate((4, 6, 8)): rect(a, 10, y, 12, y, rgb(("ffa83c", "58ff8c", "7ce8ff")[k]) if lit else c_(STEEL, 2))
    rect(a, 10, 10, 12, 11, rgb("ff5040" if lit else "5c2a24")); save("block", "greenhouse_core_front"+s_, a)
    # пульт зеркал: планета и отражённый луч
    a = machine(); rect(a, 2, 3, 13, 12, c_(STEEL, 0)); rect(a, 3, 4, 12, 11, rgb("0a0c18" if lit else "1c1a24"))
    for y in range(4, 12):
        for x in range(3, 13):
            q = ((x-9.5)**2+(y-8.5)**2)**.5
            if q < 2.6: a[y, x] = rgb(("e8a060", "c86c3c", "7c3420")[min(2, int(max(0, (x-y+3)/2.2)))]) if lit else c_(STEEL, 2)
    for k in range(5): a[5+k//2, 4+k] = rgb("fff0b0") if lit else c_(STEEL, 1)
    rect(a, 3, 4, 4, 5, rgb("ffffff") if lit else c_(STEEL, 4)); a[10, 4] = a[6, 11] = rgb("9cb8ff" if lit else "33313e"); save("block", "mirror_station_front"+s_, a)
    for n in ("greenhouse_core", "mirror_station"): dump(A+f"models/block/{n}{s_}.json", {"parent": "minecraft:block/orientable_with_bottom", "textures": {"front": i(f"block/{n}_front"+s_), "side": i("block/machine_side"), "top": i("block/machine_top"), "bottom": i("block/machine_bottom")}})
for n in ("greenhouse_core", "mirror_station"):
    state(n, rot4(n, "_on")); item_block(n); pulse(n+"_front_on", .75, t=5); lt(n, {"type": "minecraft:item", "name": i(n)})
more(TG+"mineable/pickaxe.json", ["greenhouse_core", "mirror_station"])
art("orbital_mirror", ["................", "......kkkk......", "....kkwwwwkk....", "...kwWWWgggwk...", "..kwWWWgggggwk..", "..kwWWggggyywk..", ".kwWWggggyyygwk.", ".kwWggooggyggwk.", ".kwggg oo gggwk.".replace(" ", "g"), ".kwgyyggggWWgwk.", "..kwyyggggWWwk..", "..kwyggggWWWwk..", "...kwgggWWWwk...", "....kkwwwwkk....", "......kkkk......"], {"k": "3a3846", "w": "aeadb5", "W": "ffffff", "g": "f8d878", "y": "e8a840", "o": "4c2a78"})
SC = "superconductor"
shaped("greenhouse_core", ["IMI", "SFS", "PTP"], {"I": "iridium_ingot", "M": "methane_cell", "S": SC, "F": "machine_frame", "P": "titanium_plate", "T": "fuel_tank"})
shaped("mirror_station", ["IGI", "SFS", "PCP"], {"I": "iridium_ingot", "G": "star_glass", "S": SC, "F": "machine_frame", "P": "titanium_plate", "C": "camera_mast"})
shaped("orbital_mirror", ["PIP", "WSW", "PIP"], {"P": "titanium_plate", "I": "iridium_ingot", "W": "solar_wing", "S": SC})
adv("titan", "maglev", "greenhouse_core", code, "goal"); adv("blue_sky", "titan", "orbital_mirror", code, "goal"); adv("new_world", "blue_sky", "minecraft:oak_sapling", code, "challenge")
# вода не должна замерзать, трава и листва получают свой цвет: у холодных и сухих биомов они были бы бурыми
for fn in sorted(os.listdir(BIO)):
    o = json.load(open(BIO+fn)); cold = fn.startswith("polar"); o["temperature"] = max(.5, o["temperature"])
    o["effects"].update({"grass_color": int("6fa860" if cold else "86b34c" if fn[:4] in ("rust", "vall", "thar") else "9cb450", 16), "foliage_color": int("5c9450" if cold else "6ea33c", 16), "water_color": int("3f7fc8", 16), "water_fog_color": int("0c2c50", 16)}); dump(BIO+fn, o)
print("terra ok")
