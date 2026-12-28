"""3.2.0: топливо, ракета и скафандр второго уровня, радиация."""
exec(open("tools/gen_moons.py").read())
# --- упаковщик: окно, в котором пресс набивает стержень кристаллами
for lit in (0, 1):
    s_ = "_on" if lit else ""
    a = machine(); rect(a, 3, 2, 12, 12, c_(STEEL, 0)); bevel(a, 4, 3, 11, 11, STEEL, 1); rect(a, 5, 4, 10, 11, rgb("1a1024" if lit else "1c1a24"))
    rect(a, 6, 3, 9, 4, c_(PH, 5)); rect(a, 7, 5, 8, 5, c_(PH, 4))
    for y in range(7, 12): rect(a, 6, y, 9, y, c_(CR, 5 if y == 7 else 4 if y % 2 else 3) if lit else c_(PH, 1)); a[y, 6] = c_(CR, 5) if lit else c_(PH, 2); a[y, 9] = c_(CR, 1) if lit else c_(PH, 0)
    a[3, 13] = rgb("58ff8c" if lit else "7c1030"); save("block", "crystal_packer_front"+s_, a)
    dump(A+f"models/block/crystal_packer{s_}.json", {"parent": "minecraft:block/orientable_with_bottom", "textures": {"front": i("block/crystal_packer_front"+s_), "side": i("block/machine_side"), "top": i("block/machine_top"), "bottom": i("block/machine_bottom")}})
state("crystal_packer", rot4("crystal_packer", "_on")); item_block("crystal_packer"); pulse("crystal_packer_front_on", .74, t=5); lt("crystal_packer", {"type": "minecraft:item", "name": i("crystal_packer")}); more(TG+"mineable/pickaxe.json", ["crystal_packer"])
rod_ = ["...........kkk..", "..........kWwk..", ".........kwWwk..", "........kwgkk...", ".......kwggwk...", "......kwggwk....", ".....kwggwk.....", "....kwggwk......", "...kwggwk.......", "..kkkgwk........", "..kwWwk.........", "..kwWk..........", "..kkk..........."]
art("empty_fuel_rod", rod_, {"k": "2b2834", "w": "8b8994", "W": "f4f4fa", "g": "2f3c4c"})
rod2 = [r_ for r_ in rod_]; rod2[3] = "........kwLkk..."; rod2[4] = ".......kwLlwk..."; rod2[5] = "......kwLlwk...."; rod2[6] = ".....kwLHwk....."; rod2[7] = "....kwHlwk......"; rod2[8] = "...kwLlwk......."; rod2[9] = "..kkkLwk........"
art("deimos_fuel_rod", rod2, {"k": "2b2834", "w": "8b8994", "W": "f4f4fa", "L": "ff9ce0", "l": "e060c4", "H": "ffe4fa"})
# --- скафандр: та же выкройка, металл фобосита, розовое стекло
def recolor(im):
    a = np.array(im.convert("RGBA")).astype(float); out = a.copy()
    for y, x in zip(*np.where(a[..., 3] > 0)):
        r_, g_, b_ = a[y, x, :3]; hi, lo_ = max(r_, g_, b_), min(r_, g_, b_); l_ = (r_+g_+b_)/765
        if r_ > b_+38: out[y, x, :3] = rgb(CR[min(5, 1+int(l_*5.6))])              # оранжевое стекло и полосы
        elif hi-lo_ > 60: out[y, x, :3] = rgb(CR[min(5, 2+int(l_*4))])
        else: out[y, x, :3] = rgb(["1d1c22", "2b2a31", "3d3c44", "52515a", "6b6a74", "8a8994", "b0afba"][min(6, int(l_**1.25*7))])
    return Image.fromarray(out.astype("uint8"), "RGBA")
for l_ in (1, 2): recolor(Image.open(A+f"textures/models/armor/spacesuit_layer_{l_}.png")).save(A+f"textures/models/armor/phobosite_suit_layer_{l_}.png")
for p_ in ("helmet", "chestplate", "leggings", "boots"): recolor(Image.open(A+f"textures/item/spacesuit_{p_}.png")).save(A+f"textures/item/phobosite_suit_{p_}.png"); item_flat("phobosite_suit_"+p_)
for t_, p_ in (("head_armor", "helmet"), ("chest_armor", "chestplate"), ("leg_armor", "leggings"), ("foot_armor", "boots")): more(R+f"data/minecraft/tags/item/{t_}.json", ["phobosite_suit_"+p_])
tag("item", "tier_2", ["phobosite_suit_"+p_ for p_ in ("helmet", "chestplate", "leggings", "boots")]+["deimos_fuel_rod"])
# --- рецепты
DC = "deimos_crystal"
shaped("empty_fuel_rod", [" RG", "RGR", "GR "], {"R": "titanium_rod", "G": "minecraft:glass"}, 4); shaped("crystal_packer", ["PCP", "IFI", "PSP"], {"P": PPL, "C": DC, "I": "iridium_ingot", "F": "machine_frame", "S": "superconductor"})
shaped("phobosite_suit_helmet", ["PCP", "PHP", " G "], {"P": PPL, "C": DC, "H": "spacesuit_helmet", "G": "oxygen_generator"}); shaped("phobosite_suit_chestplate", ["PHP", "CKC", "PPP"], {"P": PPL, "C": DC, "K": "spacesuit_chestplate", "H": "superconductor"})
shaped("phobosite_suit_leggings", ["PPP", "CLC", "P P"], {"P": PPL, "C": DC, "L": "spacesuit_leggings"}); shaped("phobosite_suit_boots", ["P P", "CBC"], {"P": PPL, "C": DC, "B": "spacesuit_boots"})
dump(D+"damage_type/radiation.json", {"message_id": "pocketsun.radiation", "scaling": "never", "exhaustion": .1})
for t_ in ("bypasses_armor", "no_knockback"): more(R+f"data/minecraft/tags/damage_type/{t_}.json", ["radiation"])
adv("fuel2", "deimos", "deimos_fuel_rod", has("deimos_fuel_rod"), "goal"); adv("suit2", "phobosite", "phobosite_suit_helmet", {"done": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": i("phobosite_suit_"+p_)} for p_ in ("helmet", "chestplate", "leggings", "boots")]}}}, "goal"); adv("rocket2", "fuel2", "phobosite_plating", code, "challenge")
print("tier2 ok")
