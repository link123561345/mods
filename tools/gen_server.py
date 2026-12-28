"""3.3.0: баланс после прогона выживания, детали ракеты второго уровня, рецепт карманного солнца."""
exec(open("tools/gen_tier2.py").read())
# руды: на корпус первой ракеты уходило почти два километра штольни
def richer(n, count):
    p_ = D+f"worldgen/placed_feature/ore_{n}.json"; o = json.load(open(p_)); c = [m for m in o["placement"] if m["type"] == "minecraft:count"]; assert c, n; c[0]["count"] = count; dump(p_, o)
for n, c in (("titanium", 16), ("titanium_canyon", 18), ("helium", 7), ("phobosite", 19), ("phobos_titanium", 11), ("deimos_crystal", 12), ("deimos_titanium", 11), ("deimos_helium", 9)): richer(n, c)
# --- детали второго уровня: те же силуэты, серый металл и розовые кристаллы
for src, n in (("rocket_fin", "phobosite_fin"), ("rocket_nose_cone", "phobosite_nose_cone"), ("rocket_engine", "crystal_engine"), ("fuel_tank", "crystal_tank"), ("navigation_core", "deep_navigation_core")):
    im = Image.open(A+f"textures/item/{src}.png").convert("RGBA").crop((0, 0, 16, 16)); recolor(im).save(A+f"textures/item/{n}.png"); item_flat(n)
art("crystal_filter", ["................", "...kkkkkkkkkk...", "..kWwwwwwwwwwk..", "..kwkkkkkkkkwk..", "..kwkLgLgLgkwk..", "..kwkgHgLgHkwk..", "..kwkLgLgLgkwk..", "..kwkgLgHgLkwk..", "..kwkLgLgLgkwk..", "..kwkgHgLgLkwk..", "..kwkkkkkkkkwk..", "..kwwwwwwwwwwk..", "...kkkkkkkkkk..."], {"k": "2b2834", "w": "7e7d86", "W": "dcdce4", "L": "e060c4", "g": "3f9470", "H": "ffe4fa"})
shaped("phobosite_fin", [" P", "PP", "PC"], {"P": PPL, "C": DC}, 2); shaped("phobosite_nose_cone", [" P ", "PNP", "PCP"], {"P": PPL, "N": "rocket_nose_cone", "C": DC})
shaped("crystal_filter", [" C ", "CLC", " P "], {"C": DC, "L": "mars_lichen", "P": PPL}, 2); shaped("crystal_engine", ["PSP", "CEC", "PPP"], {"P": PPL, "S": "superconductor", "C": DC, "E": "rocket_engine"})
shaped("crystal_tank", ["PCP", "PTP", "PCP"], {"P": PPL, "C": DC, "T": "fuel_tank"}); shaped("deep_navigation_core", ["CSC", "IDI", "CSC"], {"C": DC, "S": "superconductor", "I": "iridium_ingot", "D": "data_crystal"})
more(D+"tags/item/tier_2.json", ["phobosite_fin", "phobosite_nose_cone", "crystal_filter", "crystal_engine", "crystal_tank", "deep_navigation_core"]); more(D+"tags/item/tier_1.json", ["rocket_fin", "rocket_nose_cone", "rocket_engine", "fuel_tank", "navigation_core"])
# карманное солнце собирается на Земле: золото, огонь Незера и око Края
shaped("pocket_sun", ["GBG", "BEB", "GBG"], {"G": "minecraft:gold_block", "B": "minecraft:blaze_rod", "E": "minecraft:ender_eye"})
# в хранилище базы осколков хватает на навигацию, вторая база не нужна
o = json.load(open(D+"loot_table/chests/ancient_vault.json"))
for p_ in o["pools"]:
    if len(p_["entries"]) == 1 and p_["entries"][0].get("name") == i("star_shard"): p_["entries"][0]["functions"][0]["count"] = {"type": "minecraft:uniform", "min": 4, "max": 6}
dump(D+"loot_table/chests/ancient_vault.json", o)
print("server ok")
