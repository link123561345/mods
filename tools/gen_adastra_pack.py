"""Набор ресурсов для установленного Ad Astra. Файлов Ad Astra здесь нет:
модели только ссылаются на текстуры ad_astra:..., которые загружает сам Ad Astra."""
import json, os, shutil
exec(open("tools/gen_style.py").read())
PK = R + "resourcepacks/ad_astra_mars/"
shutil.rmtree(PK, ignore_errors=True)
PA = PK + "assets/pocketsun/"
dump(PK + "pack.mcmeta", {"pack": {"pack_format": 34, "description": "Ad Astra: Mars"}})
aa = lambda t: "ad_astra:block/" + t
def m(n, parent, tx, rt=None):
    o = {"parent": "minecraft:block/"+parent, "textures": tx}
    if rt: o["render_type"] = "minecraft:"+rt
    dump(PA+f"models/block/{n}.json", o)
cube = {"mars_regolith": "mars_sand", "mars_sand": "mars_sand", "mars_stone": "mars_stone", "mars_cobblestone": "mars_cobblestone", "ochre_stone": "polished_mars_stone", "pale_stone": "conglomerate", "mars_basalt": "sky_stone",
        "mars_bricks": "mars_stone_bricks", "polished_mars_stone": "polished_mars_stone", "chiseled_mars_stone": "chiseled_mars_stone_bricks", "hematite_ore": "mars_iron_ore", "impact_diamond_ore": "mars_diamond_ore", "titanium_ore": "mars_ostrum_ore",
        "titanium_block": "ostrum_block", "titanium_factory_block": "ostrum_factory_block", "titanium_panel": "ostrum_panel"}
for n, t in cube.items(): m(n, "cube_all", {"all": aa(t)})
for n, t in (("mars_pillar", "mars_pillar"), ("titanium_pillar", "ostrum_pillar"), ("glowing_pillar", "glowing_ostrum_pillar")): m(n, "cube_column", {"side": aa(t), "end": aa(t+"_top")})
for s_, p in (("_stairs", "stairs"), ("_stairs_inner", "inner_stairs"), ("_stairs_outer", "outer_stairs"), ("_slab", "slab"), ("_slab_top", "slab_top")): m("mars_brick"+s_, p, {k: aa("mars_stone_bricks") for k in ("bottom", "top", "side")})
m("sulfur_vent", "cube_bottom_top", {"side": aa("sky_stone"), "bottom": aa("sky_stone"), "top": i("block/sulfur_vent_top")})
# полосы на текстурах не любят случайного поворота
for n in ("mars_regolith", "mars_sand", "mars_stone"): dump(PA+f"blockstates/{n}.json", {"variants": {"": {"model": i("block/"+n)}}})
# руды, которых нет в Ad Astra: их порода и наши самородки поверх
for n, base, p, s_ in (("mars_copper_ore", "mars_stone", ["2c4a48", "3c7a68", "4fb490", "e8885a", "ffb27e", "ffdcb4"], 2), ("cinnabar_ore", "mars_stone", ["4a0a24", "7c1030", "b81a34", "ea3a40", "ff7a6a", "ffd0c0"], 5),
                       ("sulfur_ore", "mars_basalt", ["6a5418", "a07c1c", "d0a824", "f0d23c", "fff07a", "ffffd0"], 4), ("helium_ore", "mars_basalt", ["3a2470", "5a3cb0", "8260e4", "b090ff", "dcc8ff", "ffffff"], 7)):
    full = nuggets(base, p, s_); alpha = (np.abs(full-new[base]).sum(2) > .5).astype(float)
    dark = (np.abs(full-new[base]*.55).sum(2) < .5) & (alpha > 0); full[dark] = c_(p, 0)*.8
    path = PA+"textures/block/"; os.makedirs(path, exist_ok=True)
    Image.fromarray(np.dstack([np.clip(full, 0, 255), alpha*255]).astype("uint8")).save(path+n+"_overlay.png")
    face = lambda t: {f: {"texture": t, "cullface": f} for f in S4+("up", "down")}
    dump(PA+f"models/block/{n}.json", {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": {"base": aa(cube[base]), "ore": i("block/"+n+"_overlay"), "particle": aa(cube[base])}, "elements": [el([0, 0, 0], [16, 16, 16], face("#base")), el([0, 0, 0], [16, 16, 16], face("#ore"))]})
for n, t in {"raw_titanium": "raw_ostrum", "titanium_ingot": "ostrum_ingot", "titanium_plate": "ostrum_plate", "titanium_rod": "ostrum_rod", "rocket_engine": "ostrum_engine", "fuel_tank": "ostrum_tank"}.items():
    dump(PA+f"models/item/{n}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "ad_astra:item/"+t}})
missing = [t for t in set(v for f_ in __import__("glob").glob(PA+"models/**/*.json", recursive=True) for v in json.load(open(f_)).get("textures", {}).values()) if t.startswith("ad_astra:") and os.path.isdir("/home/claude/ref/aaj") and not os.path.exists("/home/claude/ref/aaj/assets/ad_astra/textures/"+t.split(":")[1]+".png")]
print("missing in Ad Astra:", missing)
