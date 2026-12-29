"""6.0.0: музыка спутников Юпитера. Инструменты общие с gen_worlds_audio.py."""
import json
exec(open("tools/gen_worlds_audio.py").read().split('# ================================================================')[0])
# ================================================================ Спутники: «Четыре луны», ля дорийский. Четыре круга разной длины - каждый спутник идёт по своей орбите
if go("moons_new"):
    b = 60/72; s = Song(b*4*56+13); s.air(.0018)
    P = [("A1", "E3 A3 C4 E4"), ("F1", "F3 A3 C4 G4"), ("D2", "D3 A3 C4 F4"), ("G1", "D3 G3 B3 E4"), ("A1", "E3 A3 C4 E4"), ("C2", "E3 G3 C4 E4"), ("B1", "D3 F#3 B3 D4"), ("E1", "E3 G#3 B3 E4")]
    m1 = "E5:3 D5:1|C5:4|A4:3 C5:1|B4:4|E5:2 G5:2|E5:3 D5:1|F#5:2 D5:2|E5:4".split("|"); m2 = "A5:4|G5:2 F5:2|F5:3 E5:1|D5:2 E5:2|C6:3 B5:1|G5:4|F#5:3 D5:1|G#5:4".split("|")
    for bar in range(56):
        at = bar*4*b; lo, up = P[bar % 8]; u = ch(up); sec = 0 if bar < 8 else 1 if bar < 24 else 2 if bar < 32 else 3 if bar < 48 else 4; big = sec == 3; g_ = (.5, .8, .65, 1.1, .5)[sec]
        # Ио обходит Юпитер вчетверо быстрее Ганимеда, Европа - вдвое: 1, 2, 4 и ленивая Каллисто
        [harp(s, at+q*b, u[(q+bar) % 4]+12, .26*g_, -.35+.2*q, 2.8, .995, .5) for q in range(4)]
        [glass(s, at+q*b, u[2]+24, 3.0, .026*g_, .35) for q in (0, 2)]
        if bar % 1 == 0: s.key(at, u[0]+12, .22*g_, 4)
        if bar % 3 == 1: s.bell(at+b, u[3]+12, .040*g_, .5)
        if bar % 2 == 0: saw(s, at, note(lo)+(12 if note(lo) < 30 else 0), 8*b, .080*g_, 190, send=.35, sub=1, att=1.6)
        [hall(s, at, q+(12 if big else 0), 4*b+2., (.026+.022*big)*g_) for q in u]
        if sec in (1, 3): lead(bow, s, at, b, m1[bar % 8], v=.30+.14*big, bright=.95+.25*big, send=.62)
        if big: lead(saw, s, at, b, m2[bar % 8], v=.060, cut=1500, send=.65, sub=.2, att=.06); [choir(s, at, q+12, 4*b+1.4, .020, "ah") for q in u[1:]]
        elif sec in (2, 4): [choir(s, at, q+12, 4*b+1.4, .018) for q in u[1:3]]
        if big: [drum(s, at+q*b, v_, 54, 28, 3.6, .12) for q, v_ in ((0, .34), (2.5, .16))]
        if bar in (7, 31): swell(s, at, 4*b, .05)
    s.save("moons_new", 7.)
P_ = "src/main/resources/assets/pocketsun/sounds.json"; j = json.load(open(P_))
j["music_moons"] = {"sounds": [{"name": "pocketsun:moons_new", "stream": True, "volume": .85}]}
json.dump(j, open(P_, "w"), indent=1, ensure_ascii=False); print("jovian audio ok")
