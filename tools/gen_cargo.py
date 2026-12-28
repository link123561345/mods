"""4.2.0: грузовая ракета, площадка для неё и журнал экспедиции."""
exec(open("tools/gen_tubes.py").read())
CW = ["5a6068", "8b929c", "b8bec6", "dce0e6", "f4f6f8", "ffffff"]; ORC = ["7a2c10", "b04a18", "e07c2c", "f8a850"]
# --- обшивка беспилотника: белые панели, оранжевый пояс, люк трюма, тёмное сопло
def hull_(k=3): a = canvas(CW, k); [rect(a, 0, y, 15, y, c_(CW, 1)) for y in (0, 15)]; [rect(a, x, 0, x, 15, c_(CW, 2)) for x in (0, 8)]; [rect(a, x+1, 0, x+1, 15, c_(CW, 5)) for x in (0, 8)]; return a
a = hull_(); rect(a, 0, 11, 15, 14, rgb("e07c2c")); rect(a, 0, 11, 15, 11, rgb("f8a850")); rect(a, 0, 14, 15, 14, rgb("b04a18"))
for x, y in ((2, 2), (6, 2), (10, 2), (14, 2), (2, 8), (14, 8)): a[y, x] = c_(CW, 1)
save("block", "cargo_hull", a)
a = hull_(); bevel(a, 2, 2, 13, 13, CW, 2); rect(a, 3, 3, 12, 12, c_(CW, 3)); rect(a, 7, 3, 8, 12, c_(CW, 1)); hazard(a, 10, 12, 3, 12); rect(a, 5, 6, 5, 8, rgb("3c4450")); rect(a, 10, 6, 10, 8, rgb("3c4450")); a[4, 11] = rgb("58ff8c"); save("block", "cargo_hatch", a)
a = canvas(["26282e", "34373f", "484c56", "646a76"], 1); [rect(a, 0, y, 15, y, rgb("484c56")) for y in (2, 7, 12)]; [rect(a, 0, y+1, 15, y+1, rgb("1c1d22")) for y in (2, 7, 12)]; save("block", "cargo_dark", grain(a, 4201, .05))
a = canvas(ORC, 2); rect(a, 0, 0, 15, 1, rgb("f8a850")); rect(a, 0, 14, 15, 15, rgb("b04a18")); save("block", "cargo_orange", a)
H_, D_, O_, L_ = fa("#hull"), fa("#dark"), fa("#orange"), {f: {"texture": "#hatch"} for f in allf}
# восьмигранный корпус из двух коробок, баки по бокам, стабилизаторы, опоры
body = [el([5, 0, 5], [11, 2, 11], D_), el([6, 2, 6], [10, 5, 10], D_), el([3.4, 5, 3.4], [12.6, 7, 12.6], O_),
        el([3, 7, 4.6], [13, 32, 11.4], {**{f: {"texture": "#hull"} for f in allf}, "east": {"texture": "#hatch", "uv": [2, 0, 14, 16]}, "west": {"texture": "#hatch", "uv": [2, 0, 14, 16]}}), el([4.6, 7, 3], [11.4, 32, 13], {**{f: {"texture": "#hull"} for f in allf}, "north": {"texture": "#hatch", "uv": [2, 0, 14, 16]}, "south": {"texture": "#hatch", "uv": [2, 0, 14, 16]}})]
for x0, z0 in ((1.2, 7), (12.8, 7), (7, 1.2), (7, 12.8)):
    dx, dz = (2, 2)
    body += [el([x0, 9, z0], [x0+dx, 20, z0+dz], D_), el([x0+.3, 20, z0+.3], [x0+dx-.3, 21.4, z0+dz-.3], O_)]
for f_, t_ in (([-.6, 0, 7.5], [3.2, 9, 8.5]), ([12.8, 0, 7.5], [16.6, 9, 8.5]), ([7.5, 0, -.6], [8.5, 9, 3.2]), ([7.5, 0, 12.8], [8.5, 9, 16.6])): body.append(el(f_, t_, O_))
tx = {"hull": "cargo_hull", "hatch": "cargo_hatch", "dark": "cargo_dark", "orange": "cargo_orange", "particle": "cargo_hull"}; boxmodel("cargo_drone", body, tx)
nose = [el([3.6, 0, 4.8], [12.4, 3, 11.2], O_), el([4.8, 0, 3.6], [11.2, 3, 12.4], O_), el([4.4, 3, 4.4], [11.6, 6, 11.6], H_), el([5.4, 6, 5.4], [10.6, 9, 10.6], H_), el([6.4, 9, 6.4], [9.6, 11.4, 9.6], O_), el([7.6, 11.4, 7.6], [8.4, 15.5, 8.4], D_)]
boxmodel("cargo_nose", nose, tx)
# --- площадка: плита с креплениями и светлым кругом, вокруг низкий настил на соседние блоки
a = canvas(STEEL, 2); yy_, xx_ = np.mgrid[0:16, 0:16]; q = np.hypot(xx_-7.5, yy_-7.5)
a[(q < 7.6) & (q > 6.2)] = rgb("f8a850"); a[q < 5.2] = c_(STEEL, 1); a[(q < 3.4)] = rgb("26232e"); a[(q < 3.4) & ((xx_+yy_) % 4 == 0)] = rgb("3b3846"); bevel_ = [(0, 0), (15, 0), (0, 15), (15, 15)]
for y, x in bevel_: a[y, x] = rgb("58ff8c")
save("block", "cargo_dock_top", grain(a, 4202, .04)); a = machine(False); rect(a, 0, 10, 15, 10, rgb("f8a850")); hazard(a, 12, 14, 0, 15); save("block", "cargo_dock_side", a)
a = canvas(STEEL, 1); [rect(a, 0, y, 15, y, c_(STEEL, 0)) for y in (3, 7, 11, 15)]; [rect(a, 0, y, 15, y, c_(STEEL, 3)) for y in (0, 4, 8, 12)]; save("block", "cargo_apron", grain(a, 4203, .05))
base_ = [el([0, 0, 0], [16, 5, 16], {**{f: {"texture": "#side", "uv": [0, 10, 16, 15]} for f in S4}, "up": {"texture": "#top"}, "down": {"texture": "#dark", "cullface": "down"}})]
ap = [([-14, 0, -2], [0, 1, 18]), ([16, 0, -2], [30, 1, 18]), ([-2, 0, -14], [18, 1, 0]), ([-2, 0, 16], [18, 1, 30]), ([-10, 0, -10], [-2, .9, -2]), ([18, 0, -10], [26, .9, -2]), ([-10, 0, 18], [-2, .9, 26]), ([18, 0, 18], [26, .9, 26])]
def full(t): return {f: {"texture": t, "uv": [0, 0, 16, 16] if f in ("up", "down") else [0, 0, 16, 1]} for f in allf}
apron = [el(f_, t_, full("#apron")) for f_, t_ in ap]+[el([x, 1, z], [x+1.6, 2.2, z+1.6], O_) for x, z in ((-13, -1), (-13, 15.4), (27.4, -1), (27.4, 15.4), (-1, -13), (15.4, -13), (-1, 27.4), (15.4, 27.4))]
dt_ = {"top": "cargo_dock_top", "side": "cargo_dock_side", "dark": "machine_bottom", "apron": "cargo_apron", "orange": "cargo_orange", "particle": "cargo_dock_side"}
boxmodel("cargo_dock", base_+apron, dt_); state("cargo_dock", {f"powered={p}": {"model": i("block/cargo_dock")} for p in ("false", "true")})
dump(A+"models/item/cargo_dock.json", {"parent": "minecraft:block/block", "textures": {k: i("block/"+v) for k, v in dt_.items()}, "elements": base_+apron, "display": {"gui": {"rotation": [30, 225, 0], "translation": [0, 1, 0], "scale": [.36, .36, .36]}, "fixed": {"scale": [.4, .4, .4]}, "ground": {"scale": [.2, .2, .2], "translation": [0, 3, 0]}, "firstperson_righthand": {"scale": [.25, .25, .25], "rotation": [0, 45, 0]}, "thirdperson_righthand": {"scale": [.22, .22, .22], "rotation": [75, 45, 0], "translation": [0, 2, 0]}}})
# --- предметы
art("cargo_rocket", [".......kk.......", "......kook......", "......kOok......", ".....kwwWGk.....", ".....kwwWGk.....", ".....kooook.....", ".....kwwWGk.....", ".....kwkkGk.....", ".....kwkkGk.....", ".....kwwWGk.....", "....kkooookk....", "...kookwGkook...", "..kookkddkkook..", "..kok..kk..kok..", "..kk..fyyf..kk..", ".......yf......."], {"k": "2a2c34", "o": "e07c2c", "O": "f8a850", "w": "ffffff", "W": "dce0e6", "G": "9aa2ac", "d": "484c56", "f": "f07028", "y": "ffe08c"})
art("expedition_journal", ["..kkkkkkkkkkk...", ".kbBBBBBBBBBpk..", ".kbBcccccccBpk..", ".kbBcsssssmcBpk.", ".kbBcsssmmmcBpk.", ".kbBcsrrmmmcBpk.", ".kbBcrrrrmmcBpk.", ".kbBcccccccBBpk.", ".kbBBBBBBBBBBpk.", ".kbBgggggggBBpk.", ".kbBBBBBBBBBBpk.", ".kbBgggggBBBBpk.", ".kbBBBBBBBBBBpk.", ".kbbbbbbbbbbbbk.", "..kpppppppppppk.", "...kkkkkkkkkkk.."], {"k": "1c1420", "b": "3a4c6c", "B": "56709c", "c": "e8dcc0", "s": "f0b878", "m": "c86c3c", "r": "8c3c28", "g": "f8c868", "p": "f0e8d4"})
lt("cargo_dock", {"type": "minecraft:item", "name": i("cargo_dock")}); more(TG+"mineable/pickaxe.json", ["cargo_dock"])
shaped("cargo_dock", ["PLP", "TFT", "PCP"], {"P": "titanium_plate", "L": "hull_light", "T": "titanium_rod", "F": "machine_frame", "C": "copper_plate"}); shaped("cargo_rocket", [" T ", "PCP", "FEF"], {"T": "titanium_plate", "P": "titanium_plate", "C": "minecraft:chest", "F": "titanium_rod", "E": "rover_core"})
shapeless("expedition_journal", ["minecraft:book", "copper_plate", "minecraft:redstone"], "expedition_journal", 1)
adv("cargo", "phobos", "cargo_rocket", code); adv("chronicler", "landing", "expedition_journal", code, "goal"); adv("atlas", "chronicler", "minecraft:filled_map", code, "challenge")
print("cargo ok")
