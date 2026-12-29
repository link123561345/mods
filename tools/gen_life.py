"""2.6.0: существа, семейства блоков (ступени, плиты, стены), мерцание светящихся блоков."""
exec(open("tools/gen_deep.py").read())
# ====================================================================== новые блоки
BAS = ["241c2a", "302634", "40323e", "523f48", "655054", "7a6266"]; OCH = ["7a4228", "9a5a34", "b87840", "cf954c", "e0ae5e", "eec478"]; PAL_ = ["82584e", "a07868", "bd9680", "d2b096", "e4c8aa", "f2dcc0"]; SAL = ["a88c8c", "bfa8a8", "d6c2ba", "e8d8cc", "f6ebdf", "fffaf0"]; ICE = ["5080b8", "6c9ed0", "8ec0e6", "b0dcf4", "d2f2fc", "f4ffff"]
fresh = {"basalt_bricks": grain(brick(BAS, "150f1a"), 401, .04), "ochre_bricks": grain(brick(OCH, "6a3a24"), 402, .03), "pale_bricks": grain(brick(PAL_, "704a42"), 403, .03), "salt_bricks": grain(brick(SAL, "947878"), 404, .02), "ice_bricks": grain(brick(ICE, "4070a8"), 405, .02)}
a = canvas(BAS, 2); bevel(a, 0, 0, 15, 15, BAS, 3); fresh["polished_mars_basalt"] = grain(a, 406, .05)
fresh["cracked_mars_bricks"] = crack(crack(new["mars_bricks"].copy(), 407, "4a1c24", "f6bd78", 12), 408, "4a1c24", "f6bd78", 11)
a = new["mars_bricks"].copy(); q_ = tnoise(8, 409)*.6+tnoise(16, 410)*.4; blend(a, q_ > .52, "3f9470", .85); blend(a, q_ > .62, "5fc090", .8); blend(a, q_ > .74, "a8f0c0", .7); fresh["mossy_mars_bricks"] = a
a = canvas(STEEL, 1)
for x0 in (0, 8):
    for y0 in (0, 8): bevel(a, x0, y0, x0+7, y0+7, STEEL, 3 if (x0+y0) % 16 else 2); a[y0+2, x0+2] = a[y0+5, x0+5] = c_(STEEL, 1)
fresh["hull_tiles"] = a
for n, a in fresh.items(): save("block", n, a); new[n] = a; model(n, "cube_all", {"all": n}); both(n); lt(n, {"type": "minecraft:item", "name": i(n)})
ALL3 = ("stairs", "slab", "wall")
FAM = {n: ALL3 for n in ["mars_stone", "mars_cobblestone", "mars_basalt", "ochre_stone", "pale_stone", "polished_mars_stone", "ancient_metal", "ancient_tile", "rocket_plating", "titanium_panel", "cracked_sun_brick"]+list(fresh)}
FAM.update({"mars_bricks": ("wall",), "hull_plating": ("wall",), "sun_brick": ("slab", "wall")})
stem = lambda n: "hull" if n == "hull_plating" else n[:-1] if n.endswith(("bricks", "tiles")) else n
STAIRS_ = json.load(open(A+"blockstates/mars_brick_stairs.json")); made = {k: [] for k in ALL3}
for b_, kinds in FAM.items():
    s_ = stem(b_); T = {"bottom": b_, "top": b_, "side": b_}
    for k in kinds:
        n = f"{s_}_{k}"; made[k].append(n); shaped(n, {"stairs": ["#  ", "## ", "###"], "slab": ["###"], "wall": ["###", "###"]}[k], {"#": b_}, {"stairs": 4, "slab": 6, "wall": 6}[k])
        rec(n+"_cut", {"type": "minecraft:stonecutting", "ingredient": ing(b_), "result": {"id": i(n), "count": 2 if k == "slab" else 1}})
        if k == "stairs":
            for suf, par in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")): model(n+suf, par, T)
            state(n, json.loads(json.dumps(STAIRS_["variants"]).replace("mars_brick_stairs", n))); item_block(n); lt(n, {"type": "minecraft:item", "name": i(n)})
        if k == "slab":
            model(n, "slab", T); model(n+"_top", "slab_top", T); state(n, {"type=bottom": {"model": i("block/"+n)}, "type=top": {"model": i(f"block/{n}_top")}, "type=double": {"model": i("block/"+b_)}}); item_block(n)
            lt(n, {"type": "minecraft:item", "name": i(n), "functions": [{"function": "minecraft:set_count", "count": 2, "add": False, "conditions": [{"condition": "minecraft:block_state_property", "block": i(n), "properties": {"type": "double"}}]}]})
        if k == "wall":
            for suf, par in (("_post", "template_wall_post"), ("_side", "template_wall_side"), ("_side_tall", "template_wall_side_tall"), ("_inventory", "wall_inventory")): model(n+suf, par, {"wall": b_})
            mp = [{"when": {"up": "true"}, "apply": {"model": i(f"block/{n}_post")}}]
            for d, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
                for h_, suf in (("low", "_side"), ("tall", "_side_tall")): mp.append({"when": {d: h_}, "apply": {"model": i(f"block/{n}{suf}"), "uvlock": True, **({"y": y} if y else {})}})
            dump(A+f"blockstates/{n}.json", {"multipart": mp}); item_block(n, n+"_inventory"); lt(n, {"type": "minecraft:item", "name": i(n)})
every = [n for l in made.values() for n in l]; more(R+"data/minecraft/tags/block/mineable/pickaxe.json", every+list(fresh))
for k in ("block", "item"):
    more(R+f"data/minecraft/tags/{k}/stairs.json", made["stairs"]); more(R+f"data/minecraft/tags/{k}/slabs.json", made["slab"]); tag(k, "walls", made["wall"], "minecraft")
for n, s_ in (("basalt_bricks", "polished_mars_basalt"), ("polished_mars_basalt", "mars_basalt"), ("ochre_bricks", "sun_brick"), ("salt_bricks", "salt_crust"), ("ice_bricks", "mars_ice"), ("pale_bricks", "pale_stone")):
    if n != "ochre_bricks": shaped(n, ["##", "##"], {"#": s_}, 4)
rec("ochre_bricks", {"type": "minecraft:stonecutting", "ingredient": ing("ochre_stone"), "result": {"id": i("ochre_bricks"), "count": 1}}); smelt("cracked_mars_bricks", "mars_bricks", "cracked_mars_bricks", .1, False)
shapeless("mossy_mars_bricks", ["mars_bricks", "mars_lichen"], "mossy_mars_bricks"); shaped("hull_tiles", ["##", "##"], {"#": "hull_plating"}, 4)
# мерцание: плавное дыхание света
def pulse(n, lo=.72, frames=6, t=5):
    p_ = A+f"textures/block/{n}.png"; a = np.array(Image.open(p_).convert("RGBA")).astype(float)[:16]; lum = a[..., :3].max(2) > 175; fr = []
    for k in range(frames):
        g = lo+(1.08-lo)*(.5+.5*math.cos(2*math.pi*k/frames)); b_ = a.copy(); b_[lum, :3] = np.clip(a[lum, :3]*g, 0, 255); fr.append(b_)
    Image.fromarray(np.vstack(fr).astype("uint8")).save(p_); dump(p_+".mcmeta", {"animation": {"frametime": t, "interpolate": True}})
for n, lo, t in (("sun_lamp", .8, 7), ("ancient_lamp", .7, 9), ("rune_block", .5, 11), ("hull_light", .85, 8), ("aurorite_crystal", .75, 8), ("night_bell", .7, 10), ("glowing_pillar", .75, 6)):
    if os.path.exists(A+f"textures/block/{n}.png"): pulse(n, lo, t=t)
# ====================================================================== существа: +y вверх, морда к -z. Имя "родитель/часть" вкладывает деталь
def two(f): return f(1)+f(-1)
def mir(s, x, w): return x if s > 0 else -x-w
sd = lambda s: "l" if s > 0 else "r"
MOBS = {
"dust_crawler": [("body", (0, 6, 2), (0, 0, 0), [("shell", -6, 4, -5, 12, 5, 13), ("plate", -5, 9, -4, 10, 2, 5), ("plate", -5, 9, 2, 10, 2, 5), ("flesh", -5, 3, -4, 10, 1, 11)]),
  ("head", (0, 7, -5), (0, 0, 0), [("shell", -4, 4, -10, 8, 5, 5), ("plate", -3, 9, -9, 6, 1, 4), ("eye", -3.2, 6.5, -10.3, 2, 1, 1), ("eye", 1.2, 6.5, -10.3, 2, 1, 1), ("eye", -1.8, 8, -10.2, 1, 1, 1), ("eye", .8, 8, -10.2, 1, 1, 1), ("bone", -3, 3, -12, 1, 2, 3), ("bone", 2, 3, -12, 1, 2, 3)]),
  ("tail", (0, 7, 7), (0, 0, 0), [("shell", -3, 5, 7, 6, 4, 6)]), ("tail/tail2", (0, 8, 12), (0, 0, 0), [("shell", -2, 7, 11, 4, 8, 4)]), ("tail/tail2/sting", (0, 14, 13), (0, 0, 0), [("shell", -1.5, 13, 7, 3, 3, 7), ("bone", -.5, 11, 5, 1, 3, 3)])]
 + two(lambda s: [(f"claw_{sd(s)}", (s*5, 6, -5), (0, 0, 0), [("shell", mir(s, 5, 3), 4, -9, 3, 3, 5), ("plate", mir(s, 4, 5), 3.5, -15, 5, 4, 6), ("bone", mir(s, 4, 1), 4.5, -18, 1, 2, 3), ("bone", mir(s, 8, 1), 4.5, -18, 1, 2, 3)])]
   + [(f"leg{k*2+(s < 0)}", (s*5, 6, z), (0, 0, 0), [("leg", mir(s, 5, 7), 5.5, z-1, 7, 2, 2), ("leg", mir(s, 11, 2), 0, z-1, 2, 6, 2)]) for k, z in enumerate((-2, 2, 6))]),
"sentinel": [("body", (0, 12, 0), (0, 0, 0), [("anc", -5, 13, -3, 10, 11, 6), ("anc", -4, 11, -2, 8, 2, 4), ("glow", -2, 17, -3.5, 4, 4, 1), ("ancg", -5.3, 21, -3.3, 10.6, 2, 6.6), ("cloth", -3, 4, -2.6, 6, 8, 1), ("cloth", -4, 5, 2, 8, 17, 1), ("ancg", -3, 14, 3, 6, 7, 2)]),
  ("body/head", (0, 24, 0), (0, 0, 0), [("anc", -4, 24, -4, 8, 7, 8), ("glow", -3, 27, -4.3, 6, 1, 1), ("glow", -.5, 25, -4.3, 1, 3, 1), ("ancg", -1, 31, -4.5, 2, 2, 8), ("ancg", -5, 27, -1, 1, 5, 3), ("ancg", 4, 27, -1, 1, 5, 3)])]
 + two(lambda s: [(f"body/arm_{sd(s)}", (s*6.5, 22, 0), (0, 0, 0), [("anc", mir(s, 5, 4), 11, -2, 4, 11, 4), ("ancg", mir(s, 4.6, 5), 19, -2.5, 5, 5, 5), ("glow", mir(s, 8.6, 1), 15, -.5, 1, 3, 1)]+([("blade", -8, 0, -1.5, 1, 11, 3)] if s < 0 else [("anc", 5, 8, -2.5, 4, 3, 5)])), (f"leg_{sd(s)}", (s*2.5, 12, 0), (0, 0, 0), [("anc", mir(s, .6, 4), 0, -2, 4, 12, 4), ("ancg", mir(s, .4, 4.4), 5, -2.4, 4.4, 3, 2)])]),
"dust_ray": [("body", (0, 5, 0), (0, 0, 0), [("hide", -4, 3, -8, 8, 3, 15), ("hide", -3, 6, -6, 6, 1, 10), ("belly", -3, 2, -6, 6, 1, 11), ("eye", -4.3, 4, -7, 1, 1, 2), ("eye", 3.3, 4, -7, 1, 1, 2), ("hide", -4, 3, -11, 2, 2, 3), ("hide", 2, 3, -11, 2, 2, 3)]),
  ("body/tail", (0, 5, 7), (0, 0, 0), [("hide", -1, 4, 7, 2, 2, 9)]), ("body/tail/tail2", (0, 5, 16), (0, 0, 0), [("hide", -.5, 4.5, 16, 1, 1, 9), ("glow", -1, 4, 25, 2, 2, 2)])]
 + two(lambda s: [(f"body/wing_{sd(s)}", (s*4, 5, 0), (0, 0, 0), [("hide", mir(s, 4, 8), 4, -7, 8, 1, 12), ("glow", mir(s, 6, 1), 4.6, -4, 1, 1, 6)]), (f"body/wing_{sd(s)}/tip_{sd(s)}", (s*12, 5, 0), (0, 0, 0), [("hide", mir(s, 12, 8), 4, -5, 8, 1, 8), ("belly", mir(s, 20, 3), 4, -2, 3, 1, 4)])]),
"rust_hopper": [("body", (0, 6, 2), (0, 0, 0), [("fur", -3, 3, -2, 6, 6, 8), ("furw", -2, 2.6, -2.4, 4, 4, 5)]), ("head", (0, 8, -2), (0, 0, 0), [("fur", -2.5, 7, -7, 5, 5, 5), ("furw", -1.5, 7, -8, 3, 2, 1), ("nose", -.5, 8.6, -8.2, 1, 1, 1), ("eyeb", -2.8, 9, -6, 1, 2, 2), ("eyeb", 1.8, 9, -6, 1, 2, 2)]),
  ("tail", (0, 6, 6), (0, 0, 0), [("fur", -.5, 5, 6, 1, 1, 8)]), ("tail/tuft", (0, 5.5, 14), (0, 0, 0), [("furw", -1.5, 4, 13, 3, 3, 4)])]
 + two(lambda s: [(f"head/ear_{sd(s)}", (s*1.8, 12, -4), (0, 0, s*-.2), [("fur", mir(s, .6, 3), 12, -5, 3, 8, 1), ("ear", mir(s, 1.1, 2), 13, -5.2, 2, 6, 1)]), (f"hind_{sd(s)}", (s*2.5, 5, 4), (0, 0, 0), [("fur", mir(s, 2, 2), 2, 1, 2, 5, 5), ("furw", mir(s, 2, 2), 0, -2, 2, 1, 8), ("fur", mir(s, 2.4, 1.2), 0, 5, 1.2, 3, 1.2)]), (f"fore_{sd(s)}", (s*2, 4, -1), (0, 0, 0), [("furw", mir(s, 1.2, 1.4), 0, -2, 1.4, 4, 1.4)])]),
"rock_crab": [("body", (0, 5, 0), (0, 0, 0), [("rock", -8, 4, -7, 16, 7, 14), ("rock", -6, 11, -5, 12, 3, 10), ("rock2", 1, 13, -3, 5, 3, 5), ("rock2", -7, 9, 2, 4, 5, 4), ("ore", -4, 13.4, -4, 3, 1, 2), ("flesh", -6, 3, -6, 12, 1, 12)])]
 + two(lambda s: [(f"stalk_{sd(s)}", (s*2.5, 7, -7), (0, 0, 0), [("flesh", mir(s, 2, 1), 7, -8, 1, 4, 1), ("eye", mir(s, 1.5, 2), 11, -8.5, 2, 2, 2)]), (f"claw_{sd(s)}", (s*8, 6, -5), (0, 0, 0), [("flesh", mir(s, 7, 2), 4, -9, 2, 2, 5), ("rock", mir(s, 6, 6), 3, -15, 6, 5, 6), ("bone", mir(s, 7, 1.5), 4, -18, 1.5, 3, 3)])]
   + [(f"leg{k*2+(s < 0)}", (s*7, 5, z), (0, 0, 0), [("flesh", mir(s, 7, 5), 4, z-1, 5, 2, 2), ("flesh", mir(s, 11, 2), 0, z-1, 2, 5, 2)]) for k, z in enumerate((-2, 2, 6))]),
"sand_worm": [("base", (0, 0, 0), (0, 0, 0), [("worm", -7, -6, -7, 14, 14, 14), ("wormb", -7.5, 5, -7.5, 15, 3, 15)]), ("base/mid", (0, 8, 0), (0, 0, 0), [("worm", -6, 8, -6, 12, 12, 12), ("wormb", -6.5, 17, -6.5, 13, 3, 13)]), ("base/mid/top", (0, 20, 0), (0, 0, 0), [("worm", -5, 20, -5, 10, 11, 10), ("wormb", -5.5, 27, -5.5, 11, 3, 11), ("maw", -4, 30.6, -4, 8, 1, 8)])]
 + [(f"base/mid/top/jaw{k}", (x*5, 31, z*5), (0, 0, 0), [("wormb", x*5-3 if z else x*5-(1 if x > 0 else 1), 31, z*5-3 if x else z*5-1, 6 if z else 2, 8, 6 if x else 2), ("bone", x*3.4-.5, 35, z*3.4-.5, 1, 3, 1)]) for k, (x, z) in enumerate(((0, -1), (1, 0), (0, 1), (-1, 0)))],
"shard_wisp": [("core", (0, 8, 0), (0, 0, 0), [("gem", -2.5, 5, -2.5, 5, 6, 5), ("gem", -1.5, 11, -1.5, 3, 3, 3), ("gem", -1.5, 2, -1.5, 3, 3, 3), ("glow", -1.8, 8, -3, 1, 2, 1), ("glow", .8, 8, -3, 1, 2, 1)])]
 + [(f"orbit{k}", (0, 8, 0), (0, 0, 0), [("gem", 6 if k % 2 == 0 else -8, 6-(k > 1)*2, -1, 2, 5+(k > 1)*2, 2)]) for k in range(4)],
"tardigrade": [("body", (0, 9, 0), (0, 0, 0), [("tardi", -7, 4, -9, 14, 12, 6), ("tband", -6.5, 4.5, -3, 13, 11, 1), ("tardi", -8, 3.5, -2, 16, 13, 6), ("tband", -6.5, 4.5, 4, 13, 11, 1), ("tardi", -7.5, 4, 5, 15, 12, 5)]),
  ("head", (0, 10, -9), (0, 0, 0), [("tardi", -5, 5, -15, 10, 9, 6), ("tmaw", -2.5, 6.5, -18, 5, 5, 3), ("tband", -1.5, 7.5, -18.6, 3, 3, 1), ("eyeb", -5.3, 10, -13.5, 1, 2, 2), ("eyeb", 4.3, 10, -13.5, 1, 2, 2)]),
  ("rump", (0, 9, 10), (0, 0, 0), [("tardi", -5.5, 4.5, 10, 11, 9, 4)])]
 + two(lambda s: [(f"leg{k*2+(s < 0)}", (s*(6 if k < 3 else 4), 6, z), (0, 0, 0), [("tardi", mir(s, 5 if k < 3 else 2.5, 5), 1, z-2.5, 5, 6, 5), ("bone", mir(s, 5.5 if k < 3 else 3, 1), 0, z-3.5, 1, 2, 2), ("bone", mir(s, 7.2 if k < 3 else 4.7, 1), 0, z-3.8, 1, 2, 2), ("bone", mir(s, 8.8 if k < 3 else 6.3, 1), 0, z-3.5, 1, 2, 2)]) for k, z in enumerate((-6, 1, 7.5, 12))]),
"silicon_worm": [("seg0", (0, 4, -14), (0, 0, 0), [("silw", -4.5, 0, -23, 9, 8, 9), ("gem2", -1.5, 7.6, -20, 3, 3, 3), ("gem2", -3.8, 5, -23.5, 1, 1, 1), ("gem2", 2.8, 5, -23.5, 1, 1, 1), ("gem2", -2, 6, -23.5, 1, 1, 1), ("gem2", 1, 6, -23.5, 1, 1, 1)]),
  ("seg0/jaw_l", (-3, 2, -23), (0, 0, 0), [("bone", -4, 1, -28, 2, 2, 5)]), ("seg0/jaw_r", (3, 2, -23), (0, 0, 0), [("bone", 2, 1, -28, 2, 2, 5)])]
 + [("/".join(f"seg{q}" for q in range(1, k+1)), (0, 4, -14+(k-1)*8), (0, 0, 0), [("silw", -4.5+k*.35, 0, -14+(k-1)*8, 9-k*.7, 7.6-k*.7, 7), ("silb", -4+k*.35, .4, -7+(k-1)*8, 8-k*.7, 6.6-k*.7, 1)]+([("gem2", -1+(k % 2)*.6-.5, 7-k*.7, -12+(k-1)*8, 2, 3 if k % 2 else 2, 2), ("gem2", -2.6, 6.6-k*.7, -9.5+(k-1)*8, 1, 2, 1)] if k < 6 else [])) for k in range(1, 7)],
"martian": [("body", (0, 13, 0), (0, 0, 0), [("robe", -4, 12.6, -2.5, 8, 10.4, 5), ("ancg", -5.4, 21, -3.2, 10.8, 2.6, 6.4), ("robe", -4.6, 23.4, -2.6, 9.2, 1.2, 5.2), ("ancg", -4.3, 12.6, -2.8, 8.6, 1.4, 5.6), ("glow", -1.2, 18, -3, 2.4, 2.4, 1)]),
  ("body/tabard", (0, 13.5, -2.8), (0, 0, 0), [("cloth", -2, 3, -3.3, 4, 11, .8)]), ("body/cape", (0, 23, 2.6), (0, 0, 0), [("cloth", -4, 5, 2.5, 8, 18, .8)]),
  ("body/head", (0, 24.4, 0), (0, 0, 0), [("mskin", -1.5, 24, -1.5, 3, 3, 3), ("mskin", -3.5, 26, -4, 7, 7, 7), ("mskin", -3, 30.6, -2, 6, 4.4, 9), ("mskin", -2.4, 31.4, 6, 4.8, 3, 3), ("ancg", -3.8, 31.4, -4.3, 7.6, 1.2, 6), ("eyeb", -3.7, 27.8, -4.35, 2.8, 2.6, 1), ("eyeb", .9, 27.8, -4.35, 2.8, 2.6, 1)]),
  ("body/head/eyes", (0, 29, -4.4), (0, 0, 0), [("glow", -2.7, 28.3, -4.7, 1.2, 1.6, .8), ("glow", 1.5, 28.3, -4.7, 1.2, 1.6, .8)]),
  ("body/head/p2", (0, 31, 0), (0, 0, 0), [("dark", -3.9, 32.8, -4.8, 7.8, 2.6, 2), ("ore", -3.2, 33.1, -5.3, 2.4, 2, 1), ("ore", .8, 33.1, -5.3, 2.4, 2, 1)]),
  ("body/head/p3", (0, 31, 0), (0, 0, 0), [("white", -4, 33, -4.1, 8, 2.6, 11), ("white", -4.2, 26, -1, 1, 8, 6), ("white", 3.2, 26, -1, 1, 8, 6), ("glow", -1, 33.4, -4.6, 2, 2, 1)]),
  ("body/head/p4", (0, 34, 0), (0, 0, 0), [("cloth", -4.6, 34, -3.6, 9.2, 1.2, 9), ("cloth", -3, 35, -2, 6, 3, 6), ("cloth", -1.6, 38, 0, 3.2, 3, 3.2), ("glow", -.8, 41, 1, 1.6, 1.6, 1.6)]),
  ("body/p1", (0, 13, 2.6), (0, 0, 0), [("wood", -3.5, 13, 3, 7, 6, 4), ("leaf", -3, 18.6, 3.4, 6, 4, 3), ("fruit", -2.4, 21.4, 4, 2, 2, 2), ("fruit", .8, 20.6, 3, 2, 2, 2)]),
  ("body/p2b", (0, 13, 2.6), (0, 0, 0), [("anc", -3, 13, 3, 6, 9, 3), ("glow", -1, 15, 5.4, 2, 5, 1), ("ancg", -3.4, 20, 2.8, 6.8, 1.2, 3.6)]),
  ("body/p3b", (4, 13, 0), (0, 0, 0), [("white", 4, 8.6, -2.5, 2, 5, 5), ("ore", 5.4, 10, -.7, 1, 2, 1.4)])]
 + two(lambda s: [(f"body/head/ear_{sd(s)}", (s*3.5, 30, 0), (0, s*-.35, 0), [("mskin", mir(s, 3.4, 1), 28.4, 0, 1, 3.6, 6), ("ancg", mir(s, 3.3, 1.2), 28, 1, 1.2, 1, 1.2)]),
   (f"body/arm_{sd(s)}", (s*5, 22.4, 0), (0, 0, 0), [("robe", mir(s, 4.2, 3.4), 13.6, -2, 3.4, 9.6, 4), ("ancg", mir(s, 4, 3.8), 12.8, -2.2, 3.8, 1.4, 4.4), ("mskin", mir(s, 4.9, 2), 9, -1, 2, 4.6, 2)]),
   (f"leg_{sd(s)}", (s*2, 13, 0), (0, 0, 0), [("robe", mir(s, .1, 3.8), 1, -2.4, 3.8, 12, 4.8), ("ancg", mir(s, 0, 4), 1, -2.6, 4, 1.2, 5.2), ("mskin", mir(s, .7, 2.6), 0, -3.4, 2.6, 1.4, 5)])])
 + [("body/arm_r/p0", (-5.9, 10.5, 0), (0, 0, 0), [("ancg", -6.4, 0, -.5, 1, 31, 1), ("ancg", -8.4, 31, -.5, 5, 1, 1), ("ancg", -8.4, 36, -.5, 5, 1, 1), ("ancg", -9, 31.4, -.5, 1, 5, 1), ("ancg", -3.8, 31.4, -.5, 1, 5, 1), ("glow", -7.1, 32.6, -1.2, 2.4, 2.8, 2.4)]),
  ("body/arm_r/p2c", (-5.9, 10, 0), (0, 0, 0), [("white", -6.4, 9, -7, 1, 1.4, 8), ("white", -7.2, 8.6, -9.4, 2.6, 2.2, 3)]),
  ("body/arm_l/orb", (5.9, 7, -3), (0, 0, 0), [("gem2", 4.9, 6, -4, 2, 2, 2)])],
"maglev_engine": [("body", (0, 0, 0), (0, 0, 0), [("dark", -9, 1, -16, 18, 3, 32), ("white", -9, 4, -19, 18, 5, 38), ("tang", -9.3, 6, -17, 18.6, 1, 34), ("glow", -8, 0, -14, 2, 1, 28), ("glow", 6, 0, -14, 2, 1, 28),
   ("white", -7, 3.5, -23, 14, 4, 4), ("white", -7, 3.5, 19, 14, 4, 4), ("glow", -6, 5, -23.4, 3, 1, 1), ("glow", 3, 5, -23.4, 3, 1, 1), ("lamp", -6, 5, 22.4, 3, 1, 1), ("lamp", 3, 5, 22.4, 3, 1, 1),
   ("dark", -7, 9, -13, 1, 3, 24), ("dark", 6, 9, -13, 1, 3, 24), ("glassb", -7, 9, -16, 14, 8, 1), ("dark", -7, 9, 10, 14, 6, 4), ("anc", -5, 8.4, 2, 10, 2, 6), ("anc", -5, 10, 7, 10, 9, 2), ("dark", -4, 9, -13, 8, 3, 3), ("glow", -3, 11.5, -12, 6, 1, 1)])],
"maglev_cargo": [("body", (0, 0, 0), (0, 0, 0), [("dark", -9, 1, -16, 18, 3, 32), ("glow", -8, 0, -14, 2, 1, 28), ("glow", 6, 0, -14, 2, 1, 28), ("white", -8.5, 4, -18, 17, 2, 36), ("crate", -7.5, 6, -16, 15, 11, 14), ("crate", -7.5, 6, 2, 15, 11, 14), ("tang", -8, 9, -14, 16, 2, 10), ("tang", -8, 9, 4, 16, 2, 10), ("dark", -2, 4, -21, 4, 2, 4), ("dark", -2, 4, 17, 4, 2, 4)])],
}
MP = {"mskin": ["6a3f4c", "8e5a62", "b27a7c", "cf9c96", "e8c0b4"], "robe": ["1e3a48", "2c5564", "3f7682", "5a9aa0", "82bcb8"], "wood": ["3a2430", "5a3a34", "7c5440", "9c7050", "bc9068"], "leaf": ["1e4a34", "2e6e44", "48945a", "6cba74", "a0dc98"], "fruit": ["a03828", "c85a30", "ec8c3c", "fcb85c", "ffe09c"], "shell": ["4a1c24", "742c2c", "a04830", "c46a3c", "e09450"], "plate": ["5a2626", "8e3e30", "c2622f", "e08c44", "f8c070"], "flesh": ["3a1c26", "5a2c34", "7c4244", "a06058", "c48470"], "leg": ["2e1620", "4a2028", "6c3030", "8e4838", "b06a48"], "bone": ["8a7060", "b09880", "d4c0a4", "ece0c8", "fffaf0"],
 "anc": ["0d1418", "1c2c30", "2c4446", "3f625e", "5c8a7e"], "ancg": ["5a3a1c", "8a5c28", "b8843a", "deb058", "f8dc90"], "cloth": ["3a1420", "5c1e28", "842c30", "a84438", "c86a4c"], "blade": ["3f5078", "6382a8", "93b6d0", "c6e2ec", "ffffff"], "hide": ["8a4a34", "b06840", "d08a50", "e8ac6c", "f8d094"], "belly": ["a88870", "ccb094", "e8d4b8", "f8ecd8", "ffffff"],
 "fur": ["6a2c20", "98442a", "c4683a", "e08c50", "f4b47c"], "furw": ["b08c78", "d4b89c", "f0dcc4", "fcf0e0", "ffffff"], "ear": ["a04848", "c46a60", "e09080", "f4b4a0", "ffd0c0"], "nose": ["3a1c26"]*5, "rock": RUST[:5], "rock2": RUST[1:6], "ore": ["1f9ca8", "3cc4c8", "6cecea", "b0ffff", "ffffff"], "worm": ["5a2430", "843840", "b05850", "d08068", "eca888"], "wormb": ["6a3a2c", "9a5a34", "c8863c", "e2ac50", "f4d484"], "maw": ["1a0810", "3a1018", "601820", "8a2830", "b04040"], "white": ["9a98a4", "bcbac4", "dcdce2", "f0f0f4", "ffffff"], "dark": ["17151c", "262430", "33313e", "454352", "5c5a6a"], "tang": ["8a3c18", "b85820", "e8802c", "f8a848", "ffd080"], "glassb": ["3c78a0", "5c9cc4", "84c4e4", "b4e4f8", "f0ffff"], "crate": ["3c4658", "546480", "7088a8", "94b0cc", "c0d8e8"], "tardi": ["6e5a60", "9a8086", "c0a6a4", "dcc6bc", "f2e4d8"], "tband": ["4e3e48", "6e5860", "8c7478", "a89090", "c4b0aa"], "tmaw": ["5a3a40", "844e50", "a86a64", "c88c80", "e4b4a4"], "silw": ["28303c", "445060", "687888", "94a4ae", "d0dee4"], "silb": ["1c222c", "303a48", "465464", "5e6e7e", "7e909c"], "gem2": ["0c5a6a", "1c90a0", "3cc8d0", "90f0f0", "e8ffff"], "gem": ["3a2288", "5a34b8", "7c58e0", "a88cff", "dcd0ff"]}
GLOW = {"eye": "ffd84a", "glow": "8ff5ff", "lamp": "ff5040", "eyeb": None}
# ---- жители Титана (7.0.0)
import math as _m
_arm = lambda k: (3.4*_m.sin(k*_m.tau/6), -3.4*_m.cos(k*_m.tau/6))
MOBS["lumen_jelly"] = ([("bell", (0, 10, 0), (0, 0, 0), [("jell", -5, 10, -5, 10, 4, 10), ("jell", -4, 14, -4, 8, 2, 8), ("jell", -2, 16, -2, 4, 1, 4), ("jrim", -6, 9, -6, 12, 2, 12), ("glow", -.5, 14.5, -4.3, 1, 1, .6), ("glow", -4.3, 14.5, -.5, .6, 1, 1), ("glow", 3.7, 14.5, -.5, .6, 1, 1), ("glow", -.5, 14.5, 3.7, 1, 1, .6)]), ("bell/core", (0, 9, 0), (0, 0, 0), [("glow", -1.5, 6.6, -1.5, 3, 4, 3), ("jrim", -2.5, 8, -2.5, 5, 1.4, 5)])]
 + [(f"bell/arm{k}", (_arm(k)[0], 9.4, _arm(k)[1]), (0, 0, 0), [("jrim", _arm(k)[0]-.6, 4.6, _arm(k)[1]-.6, 1.2, 5, 1.2)]) for k in range(6)] + [(f"bell/arm{k}/tip{k}", (_arm(k)[0], 4.8, _arm(k)[1]), (0, 0, 0), [("jell", _arm(k)[0]-.4, .6, _arm(k)[1]-.4, .8, 4.4, .8), ("glow", _arm(k)[0]-.6, 0, _arm(k)[1]-.6, 1.2, 1, 1.2)]) for k in range(6)])
MOBS["shellback"] = ([("body", (0, 8, 1), (0, 0, 0), [("scute", -8, 7, -7, 16, 6, 17), ("scute", -6.5, 13, -5.5, 13, 3, 13), ("scute", -4, 16, -3, 8, 1.6, 8), ("belly2", -7, 5, -6, 14, 2.4, 15), ("srim", -8.6, 7, -7.6, 17.2, 1.4, 18.2), ("mossy", -5, 16.6, 1, 4, 1.6, 4), ("mossy", 2, 15.8, -4, 4, 1, 5), ("amber", -7.4, 12.6, 2, 2, 2, 2), ("amber", 5.4, 12.6, 5, 2, 2, 2)]),
  ("body/cap0", (2.5, 17.6, 2), (0, 0, -.12), [("jrim", 2, 17, 1.5, 1, 4, 1), ("jell", 0, 20.6, -.5, 5, 1.6, 5), ("glow", 1.4, 22, .9, 2.2, .8, 2.2)]), ("body/cap1", (-3, 17.6, -1), (0, 0, .15), [("jrim", -3.4, 17, -1.4, .8, 3, .8), ("jell", -4.6, 19.6, -2.6, 3.4, 1.4, 3.4)]), ("body/cap2", (4.6, 16, 6), (.2, 0, -.2), [("jrim", 4.2, 15.4, 5.6, .8, 2.6, .8), ("jell", 3, 17.6, 4.4, 3.2, 1.3, 3.2)]),
  ("head", (0, 9, -6.5), (0, 0, 0), [("belly2", -2.5, 7, -10, 5, 4.4, 5), ("belly2", -3.5, 6.4, -15, 7, 5.4, 6), ("srim", -3, 5.6, -16, 6, 3, 2), ("scute", -3.8, 10.8, -14, 7.6, 1.6, 5.6), ("eyeb", -3.9, 8.6, -13.4, .8, 1.8, 1.8), ("eyeb", 3.1, 8.6, -13.4, .8, 1.8, 1.8)]), ("tail", (0, 8, 10.5), (0, 0, 0), [("belly2", -1.6, 6, 9.6, 3.2, 2.6, 5), ("srim", -1, 6.6, 14, 2, 1.4, 3)])]
 + [(f"leg_{f}{sd(s)}", (s*6, 7, z), (0, 0, 0), [("belly2", mir(s, 4, 4), 0, z-2, 4, 7, 4), ("srim", mir(s, 3.7, 4.6), 0, z-2.6, 4.6, 1.6, 5)]) for f, z in (("f", -4), ("b", 7)) for s in (1, -1)])
MOBS["skitter"] = ([("body", (0, 3, 0), (0, 0, 0), [("chit", -2, 2, -3, 4, 3, 6), ("chit", -1.6, 2.4, -6, 3.2, 2.4, 3), ("eyeb", -1.8, 3.4, -6.3, 1, 1, .6), ("eyeb", .8, 3.4, -6.3, 1, 1, .6), ("srim", -1.4, 4.8, -2, 2.8, .8, 4)]), ("body/light", (0, 4, 4), (0, 0, 0), [("glow", -1.8, 2.6, 2.6, 3.6, 3.4, 4)])]
 + [(f"body/ant_{sd(s)}", (s*.9, 4.6, -5.8), (-.5, s*-.3, 0), [("chit", mir(s, .7, .5), 4.6, -10.4, .5, .5, 4.6), ("glow", mir(s, .5, .9), 4.4, -11, .9, .9, .9)]) for s in (1, -1)]
 + [(f"body/leg_{sd(s)}{k}", (s*1.8, 3, z), (0, s*(.35-.35*k), 0), [("chit", mir(s, 1.6, 4), 3, z-.4, 4, .8, .8), ("chit", mir(s, 5, .8), 0, z-.4, .8, 3.2, .8)]) for k, z in enumerate((-2, 0, 2)) for s in (1, -1)])
MOBS["cave_stalker"] = ([("body", (0, 13, 0), (0, 0, 0), [("skin", -4.5, 10, -9, 9, 8, 9), ("skin", -3.5, 10.6, 0, 7, 6.4, 10), ("skin2", -3, 9, -8, 6, 2, 8), ("glow", -4.8, 14, -7, .5, 1, 5), ("glow", 4.3, 14, -7, .5, 1, 5), ("glow", -3.8, 14, 2, .5, 1, 5), ("glow", 3.3, 14, 2, .5, 1, 5)])]
 + [(f"body/spine{k}", (0, 17.6-k*.35, -6+k*4), (-.6, 0, 0), [("bone", -.8, 17.4-k*.35, -6.6+k*4, 1.6, 5-k*.7, 1.4), ("glow", -.5, 21.8-k*1.0, -6.4+k*4, 1, 1.2, 1)]) for k in range(4)]
 + [("head", (0, 15, -9), (0, 0, 0), [("skin", -3.5, 12.6, -16, 7, 5.6, 8), ("skin", -2.4, 12.6, -20, 4.8, 3.6, 5), ("bone", -2.4, 11.6, -19.6, .8, 1.4, .8), ("bone", 1.6, 11.6, -19.6, .8, 1.4, .8), ("eye", -3.8, 15.6, -15.4, .7, 1, 2), ("eye", 3.1, 15.6, -15.4, .7, 1, 2), ("eye", -2.6, 16.8, -16.3, 1, 1, .6), ("eye", 1.6, 16.8, -16.3, 1, 1, .6), ("bone", -4.6, 17, -12, 1.4, 1.4, 6), ("bone", 3.2, 17, -12, 1.4, 1.4, 6)]), ("head/jaw", (0, 13, -11), (0, 0, 0), [("skin2", -2.2, 10.9, -19, 4.4, 1.8, 8), ("bone", -2, 12.4, -18.8, .7, 1.2, .7), ("bone", 1.3, 12.4, -18.8, .7, 1.2, .7)]),
  ("tail", (0, 15, 10), (-.25, 0, 0), [("skin", -2, 13, 9.4, 4, 3.6, 8)]), ("tail/tail2", (0, 15, 17), (.1, 0, 0), [("skin", -1.2, 13.8, 17, 2.4, 2.2, 8), ("glow", -1.6, 13.4, 24.4, 3.2, 3, 2.4)])]
 + [(f"leg_{f}{sd(s)}", (s*3.8, 13, z), (0, 0, 0), [("skin", mir(s, 2.6, 3), 6, z-2, 3, 8, 4)]) for f, z in (("f", -6), ("b", 7)) for s in (1, -1)] + [(f"leg_{f}{sd(s)}/foot_{f}{sd(s)}", (s*4, 6.6, z+.6), (0, 0, 0), [("skin2", mir(s, 3, 2.2), 0, z-.6, 2.2, 7, 2.4), ("bone", mir(s, 2.6, 3), 0, z-3, 3, 1.2, 3)]) for f, z in (("f", -6), ("b", 7)) for s in (1, -1)])
MOBS["glimfish"] = ([("body", (0, 3, 0), (0, 0, 0), [("fish", -1.4, 1.2, -4, 2.8, 4.4, 6), ("fish", -1, 1.8, -5.4, 2, 3, 1.6), ("eyeb", -1.6, 3.6, -4, .5, 1.1, 1.1), ("eyeb", 1.1, 3.6, -4, .5, 1.1, 1.1), ("glow", -1.6, 2.6, -2.4, 3.2, .7, 4), ("fishf", -.3, 5.4, -2.6, .6, 2, 4)]), ("body/tail", (0, 3.2, 2), (0, 0, 0), [("fish", -.8, 2, 1.8, 1.6, 2.6, 2.4), ("fishf", -.3, .6, 3.8, .6, 5.4, 3)]), ("body/lure", (0, 5.4, -4), (-.5, 0, 0), [("fishf", -.2, 5.2, -4.2, .5, 3, .5), ("glow", -.7, 7.8, -4.7, 1.4, 1.4, 1.4)])]
 + [(f"body/fin_{sd(s)}", (s*1.4, 2.6, -1.4), (0, 0, s*.3), [("fishf", mir(s, 1.3, 2.4), 2.4, -2, 2.4, .5, 2)]) for s in (1, -1)])
MOBS["leviathan"] = ([("body", (0, 7, 0), (0, 0, 0), [("whale", -6, 3, -12, 12, 9, 18), ("whale", -5, 4, -17, 10, 7, 6), ("wbelly", -5, 2, -11, 10, 2, 16), ("glow", -6.3, 8.6, -10, .6, 1, 14), ("glow", 5.7, 8.6, -10, .6, 1, 14), ("glow", -.5, 12, -12, 1, .5, 16), ("eye", -5.3, 6.6, -14.4, .6, 1.2, 1.2), ("eye", 4.7, 6.6, -14.4, .6, 1.2, 1.2), ("bone", -2, 11, -16.6, 1.2, 3, 1.2), ("bone", .8, 11, -16.6, 1.2, 3, 1.2)]), ("body/jaw", (0, 4.6, -10), (0, 0, 0), [("wbelly", -4.6, 2, -17.4, 9.2, 2.4, 8)]),
  ("body/tail", (0, 7.4, 6), (0, 0, 0), [("whale", -4.4, 4, 5.6, 8.8, 7, 9), ("glow", -4.7, 8, 6, .6, .8, 8), ("glow", 4.1, 8, 6, .6, .8, 8)]), ("body/tail/tail2", (0, 7.6, 14), (0, 0, 0), [("whale", -2.6, 5.4, 14, 5.2, 4.4, 9), ("fishf", -.4, 9.4, 15, .8, 3, 5)]), ("body/tail/tail2/fluke", (0, 7.6, 22.4), (0, 0, 0), [("whale", -8, 7, 22, 16, 1.2, 5), ("glow", -8, 7.2, 26.6, 16, .8, .8)])]
 + [(f"body/fin_{sd(s)}", (s*5.6, 4.6, -6), (0, s*-.35, s*-.2), [("whale", mir(s, 5.4, 11), 4, -8, 11, 1.2, 5), ("glow", mir(s, 15.6, 1), 4.1, -7.6, 1, 1, 4.2)]) for s in (1, -1)] + [(f"body/rear_{sd(s)}", (s*4.6, 5, 2.4), (0, s*-.4, s*-.15), [("whale", mir(s, 4.4, 5), 4.6, 1, 5, 1, 3)]) for s in (1, -1)])
MOBS["tube_worm"] = ([("tube", (0, 0, 0), (0, 0, 0), [("tubew", -3, 0, -3, 6, 8, 6), ("tubew", -2.5, 8, -2.5, 5, 8, 5), ("srim", -3.2, 7, -3.2, 6.4, 1.4, 6.4), ("srim", -3, 15, -3, 6, 1.6, 6)]), ("head", (0, 16, 0), (0, 0, 0), [("fishf", -1.5, 12, -1.5, 3, 7, 3), ("glow", -1, 18.6, -1, 2, 1.4, 2)])]
 + [(f"head/frond{k}", (1.3*_m.sin(k*_m.tau/6), 18, -1.3*_m.cos(k*_m.tau/6)), (0, k*_m.tau/6, 0), [("fishf", 1.3*_m.sin(k*_m.tau/6)-1.5, 18, -1.3*_m.cos(k*_m.tau/6)-.3, 3, 8, .6), ("glow", 1.3*_m.sin(k*_m.tau/6)-.4, 24.6, -1.3*_m.cos(k*_m.tau/6)-.5, .8, 1.6, 1)]) for k in range(6)])
# ---- гребневик Энцелада (8.0.0): прозрачное тело, восемь радужных гребней
MOBS["comb_jelly"] = ([("bell", (0, 9, 0), (0, 0, 0), [("cjel", -4, 3, -4, 8, 11, 8), ("cjel", -3, 14, -3, 6, 2, 6), ("cjel", -3, 1, -3, 6, 2, 6), ("jrim", -1.5, 5, -1.5, 3, 7, 3)]
  + [("comb", sx*4.1-.3 if ax else sx*1.8-.3, 3.4, sx*1.8-.3 if ax else sz*4.1-.3, .6, 10.4, .6) for ax, sx, sz in ((0, 1, 1), (0, -1, 1), (0, 1, -1), (0, -1, -1))] + [("comb", sz*4.1-.3, 3.4, sx*1.8-.3, .6, 10.4, .6) for sx, sz in ((1, 1), (-1, 1), (1, -1), (-1, -1))])]
 + [(f"bell/lash{k}", (s*2, 2, 0), (0, 0, s*.12), [("cjel", s*2-.3, -8, -.3, .6, 10, .6), ("glow", s*2-.5, -9, -.5, 1, 1, 1)]) for k, s in enumerate((1, -1))])
MP.update({"cjel": ["7cb0c8", "98cce0", "b4e4f0", "d0f4fa", "f0ffff"], "comb": ["ffffff"]*5, "jell": ["4a2a78", "6a40a8", "8c60d0", "b48cf0", "dcc4ff"], "jrim": ["78407c", "a05a9c", "cc80bc", "eeb0d8", "ffdcf0"], "scute": ["2a3a3c", "3c5450", "527064", "72907c", "9cb498"], "srim": ["5c4630", "80643e", "a88850", "ccac6c", "ecd498"], "belly2": ["4c4a58", "686474", "888290", "aaa2ac", "ccc4c8"], "mossy": ["124a48", "1c706a", "2c9c8c", "58c8ac", "a0f0d0"], "amber": ["a85c10", "d88420", "ffb43c", "ffd470", "fff0b0"], "chit": ["1c2434", "2c3a50", "40546c", "5c748c", "84a0b0"],
 "skin": ["181420", "2a2234", "3e324a", "584866", "7a6688"], "skin2": ["4a2430", "6c3640", "8c4a50", "ac6464", "cc8880"], "fish": ["143a5c", "1e5c80", "2c84a4", "50b0c4", "98e0e0"], "fishf": ["8c2850", "b83c64", "e05c78", "ff8c94", "ffc4b8"], "whale": ["141c34", "1e2a4c", "2c3e68", "405888", "6080ac"], "wbelly": ["58688c", "7484a4", "94a4bc", "b8c4d4", "dce4ec"], "tubew": ["6c5c50", "8c7c6c", "b0a08c", "d0c4b0", "ece4d4"]})
GLOW_BY = {"comb_jelly": "a0f0ff", "lumen_jelly": "ffe08a", "shellback": "8affd0", "skitter": "a8ff70", "cave_stalker": "ff5a78", "glimfish": "7cf8ff", "leviathan": "6cc8ff", "tube_worm": "ffd070"}
_face = face
def mface(mat, w, h, side, rr):
    w, h = max(1, w), max(1, h)
    if mat == "comb":
        import colorsys; f = np.zeros((h, w, 3))
        for y in range(h): f[y] = [255*q for q in colorsys.hsv_to_rgb((y/max(1, h)*1.6+.45) % 1, .62, 1)]
        return f
    if mat in ("eye", "glow", "lamp"):
        f = np.zeros((h, w, 3)); f[:] = rgb(GLOW_BY.get(name, GLOW[mat]) if mat == "glow" else GLOW[mat])
        if w*h > 2 or name not in GLOW_BY: f[0, 0] = 255
        return f
    if mat == "eyeb": f = np.zeros((h, w, 3)); f[:] = rgb("1a1018"); f[0, 0] = 60 if w*h < 3 and name in GLOW_BY else 255; return f
    p = MP[mat]; sh = {"up": 1, "down": -1}.get(side, 0); f = np.zeros((h, w, 3)); hard = mat in ("anc", "ancg", "blade", "bone", "silw", "white", "dark", "tang", "crate", "glassb")
    for y in range(h):
        for x in range(w):
            k = 2+sh; e_ = (y == 0 or x == 0)-(y == h-1 or x == w-1)
            if w > 2 and h > 2: k += e_ if hard else (y == 0)-(y == h-1)
            if not hard and rr.random() < .24: k += rr.choice((-1, 1))
            f[y, x] = c_(p, max(0, min(4, k)))
    if mat == "anc" and w > 5 and h > 5: f[2, 2] = f[2, -3] = f[-3, 2] = f[-3, -3] = c_(p, 0); f[h//2, 2:-2] = c_(p, 1)
    if mat in ("shell", "worm") and h > 3 and side != "down": f[::4] *= .8
    if mat == "cloth" and h > 6 and side in ("front", "back"): f[-1, ::2] *= .5; f[h//2, 1:-1] = rgb("deb058")
    if mat == "hide" and side == "up" and w > 5:
        for y in range(1, h-1, 3): f[y, 1+(y//3) % 2::3] = rgb("6e3a2a")
    if mat == "rock" and side != "down":
        for _ in range(w*h//30): x, y = rr.randrange(w), rr.randrange(h); f[y, x] = rgb(DARK); f[y, min(w-1, x+1)] = rgb(DARK)
    if mat == "crate" and h > 6 and w > 6 and side not in ("up", "down"): f[:, ::4] *= .8; f[2, 2] = f[2, -3] = f[-3, 2] = f[-3, -3] = c_(p, 0)
    if mat == "white" and w > 8 and h > 3: f[h//2, 3:-3:6] = c_(p, 0)
    if mat in ("gem", "gem2"):
        for y in range(h):
            for x in range(w): f[y, x] = c_(p, min(4, 1+((x+y)//2+(side == "up")) % 3+(x == 0)))
    if mat == "scute" and h > 2 and w > 4: f[::4] *= .78; f[:, 2::5] *= .84
    if mat == "whale" and side in ("up", "right", "left"):
        for _ in range(w*h//26): x, y = rr.randrange(w), rr.randrange(h); f[y, x] = rgb("8cb0d8")
    if mat == "skin" and w > 3 and side != "down": f[:, ::4] *= .82
    if mat in ("jrim", "tubew") and h > 3: f[::2] *= .86
    if mat == "wormb" and side not in ("up", "down"): f[:, ::3] *= .75
    return f
java = [l.replace("RoverShapes", "MobShapes").replace("gen_more.py: модели и текстуры марсоходов", "gen_life.py: модели и текстуры существ") for l in java[:10]]; MGEOM = {}
for name, parts_ in MOBS.items():
    rr = _r.Random(name); SZ = 256 if name.startswith("maglev") else 128; tex_ = np.zeros((SZ, SZ, 4), "uint8"); glow_ = tex_.copy(); keys = {}
    for _, _, _, cs in parts_:
        for c in cs: keys.setdefault((c[0],)+dims(c), None)
    x = y = row = 0
    for k in sorted(keys, key=lambda k: -(k[2]+k[3])):
        _, w, h, d = k; nw, nh = 2*(w+d), h+d
        if x+nw > SZ: x = 0; y += row; row = 0
        assert y+nh <= SZ, (name, k, y+nh); keys[k] = (x, y); row = max(row, nh)
        for nm, u, v_, fw, fh in (("up", x+d, y, w, d), ("down", x+d+w, y, w, d), ("right", x, y+d, d, h), ("front", x+d, y+d, w, h), ("left", x+d+w, y+d, d, h), ("back", x+2*d+w, y+d, w, h)):
            tex_[v_:v_+fh, u:u+fw, :3] = np.clip(mface(k[0], fw, fh, nm, rr), 0, 255); tex_[v_:v_+fh, u:u+fw, 3] = 96 if k[0] == "glassb" else 255
            if k[0] in ("eye", "glow", "ore", "gem2", "lamp", "amber", "comb") or name in ("lumen_jelly", "comb_jelly"): glow_[v_:v_+fh, u:u+fw] = tex_[v_:v_+fh, u:u+fw]
        x += nw
    Image.fromarray(tex_).save(A+f"textures/entity/{name}.png"); Image.fromarray(glow_).save(A+f"textures/entity/{name}_glow.png")
    var_ = {"": "root"}; piv = {"": (0, 24, 0)}; MGEOM[name] = []; low = "".join(q.capitalize() if n_ else q for n_, q in enumerate(name.split("_")))
    java += ['', f'    static LayerDefinition {low}() {{', '        MeshDefinition mesh = new MeshDefinition();', '        PartDefinition root = mesh.getRoot();']
    for pn, pv, rot_, cs in parts_:
        par, _, nm = pn.rpartition("/"); vn = "p_"+pn.replace("/", "_"); var_[pn] = vn; piv[pn] = pv; s_ = 'CubeListBuilder.create()'; o_ = (pv[0], 24-pv[1], pv[2]) if not par else (pv[0]-piv[par][0], piv[par][1]-pv[1], pv[2]-piv[par][2])
        for c in cs:
            u, v_ = keys[(c[0],)+dims(c)]; w, h, d = dims(c); gx, gy, gz = (c[4]-w)/2, (c[5]-h)/2, (c[6]-d)/2; bx, by, bz = c[1]+gx-pv[0], -(c[2]+gy+h-pv[1]), c[3]+gz-pv[2]
            s_ += f'\n                .texOffs({u}, {v_}).addBox({F_(bx)}, {F_(by)}, {F_(bz)}, {w}, {h}, {d}, new net.minecraft.client.model.geom.builders.CubeDeformation({F_(gx)}, {F_(gy)}, {F_(gz)}))'; MGEOM[name].append((pv, rot_, c, (u, v_, w, h, d)))
        java.append(f'        PartDefinition {vn} = {var_[par]}.addOrReplaceChild("{nm}", {s_},\n                PartPose.offsetAndRotation({F_(o_[0])}, {F_(o_[1])}, {F_(o_[2])}, {F_(rot_[0])}, {F_(rot_[1])}, {F_(rot_[2])}));')
    java += ['        return LayerDefinition.create(mesh, '+f'{SZ}, {SZ});', '    }']
open("src/main/java/dev/holyalt/pocketsun/client/mars/MobShapes.java", "w").write("\n".join(java)+"\n}\n")
for n, a_, b_ in (("dust_ray", "d08a50", "8ff5ff"), ("rust_hopper", "c4683a", "fcf0e0"), ("rock_crab", "a04830", "6cecea"), ("sand_worm", "843840", "e2ac50"), ("shard_wisp", "5a34b8", "dcd0ff"), ("tardigrade", "c0a6a4", "6e5a60"), ("silicon_worm", "687888", "3cc8d0")): egg(n+"_spawn_egg", a_, b_)
crawl_model = json.load(open(A+"models/item/dust_crawler_spawn_egg.json"))
for n in ("dust_ray", "rust_hopper", "rock_crab", "sand_worm", "shard_wisp", "tardigrade", "silicon_worm"): dump(A+f"models/item/{n}_spawn_egg.json", json.loads(json.dumps(crawl_model).replace("dust_crawler", n)))
def mobloot(n, *pools): dump(D+f"loot_table/entities/{n}.json", {"type": "minecraft:entity", "pools": [{"rolls": 1, "entries": [e(k, 1, 1, hi)], "conditions": ([{"condition": "minecraft:random_chance", "chance": ch}] if ch < 1 else [])} for k, hi, ch in pools]})
mobloot("dust_ray", ("minecraft:phantom_membrane", 1, .7), ("minecraft:leather", 2, .8)); mobloot("rust_hopper", ("minecraft:rabbit", 1, 1), ("minecraft:leather", 1, .8), ("minecraft:rabbit_foot", 1, .1)); mobloot("rock_crab", ("mars_cobblestone", 3, 1), ("minecraft:raw_iron", 2, .5), ("minecraft:diamond", 1, .04)); mobloot("sand_worm", ("ancient_coin", 4, .8), ("minecraft:bone", 3, 1), ("helium_crystal", 2, .4), ("star_shard", 1, .15)); mobloot("shard_wisp", ("aurorite_crystal", 2, .9), ("data_crystal", 1, .06))
for f_ in _g.glob(D+"worldgen/biome/*.json"):
    o = json.load(open(f_)); n = os.path.basename(f_)[:-5]; sp = o["spawners"]; cave = n.endswith("caves")
    if cave: sp["monster"] += spawn(("shard_wisp", 40, 1, 3)); o["effects"]["music"]["sound"]["sound_id"] = i("music_caves"); o["effects"]["music"]["min_delay"] = 2000
    else:
        sp["creature"] = spawn(("rust_hopper", 12, 2, 4), ("dust_ray", 7, 1, 3)); sp["monster"] += spawn(("rock_crab", 28, 1, 2)); o["creature_spawn_probability"] = .09
        if n in ("dune_sea", "rust_plains", "salt_flats"): sp["monster"] += spawn(("sand_worm", 26 if n == "dune_sea" else 9, 1, 1))
    dump(f_, o)
kill = lambda n: {"done": {"trigger": "minecraft:player_killed_entity", "conditions": {"entity": [{"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"type": i(n)}}]}}}
adv("worm", "not_first", "sand_worm_spawn_egg", kill("sand_worm"), "challenge")
print("life ok", len(every), "shapes")

# ====================================================================== частицы: клубы пыли и снежинки
os.makedirs(A+"textures/particle", exist_ok=True); os.makedirs(A+"particles", exist_ok=True)
for k in range(4):
    a = np.zeros((16, 16, 4)); nz = tnoise(4, 700+k*2)*.65+tnoise(8, 701+k*2)*.35
    for y in range(16):
        for x in range(16):
            r = ((x-7.5)**2+(y-7.5)**2)**.5/8; v = (1-r)*1.55*(.45+nz[y, x])
            a[y, x] = (*[255*(.80+.20*min(1, max(0, .5+(7.5-y)/16+(nz[y, x]-.5))))]*3, 255*(0 if v < .22 else .35 if v < .42 else .65 if v < .66 else 1))
    Image.fromarray(a.clip(0, 255).astype("uint8")).save(A+f"textures/particle/dust_puff_{k}.png")
for k, r_ in enumerate((["...#....", ".#.#.#..", "..###...", "#######.", "..###...", ".#.#.#..", "...#...."], ["........", "...#....", "..#.#...", ".#.#.#..", "..#.#...", "...#...."], ["........", "...##...", "..####..", "..####..", "...##..."])):
    a = np.zeros((8, 8, 4), "uint8")
    for y, l in enumerate(r_):
        for x, ch in enumerate(l):
            if ch == "#": a[y, x] = 255
    Image.fromarray(a).save(A+f"textures/particle/dry_snow_{k}.png")
dump(A+"particles/dust_puff.json", {"textures": [i(f"dust_puff_{k}") for k in range(4)]}); dump(A+"particles/dry_snow.json", {"textures": [i(f"dry_snow_{k}") for k in range(3)]})
