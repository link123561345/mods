"""9.0.0: музыка пояса Койпера. Инструменты общие с gen_worlds_audio.py."""
import json
exec(open("tools/gen_worlds_audio.py").read().split('# ================================================================')[0])
# ================================================================ «Последний свет»: ре дорийский, 3/4, медленный вальс для виолончели, челесты и далёкого хора
if go("kuiper_new"):
    b = 60/66; s = Song(b*3*56+15); s.air(.0022)
    P = [("D2", "F3 A3 D4 E4"), ("C2", "E3 G3 C4 D4"), ("G1", "D3 G3 B3 F4"), ("A1", "E3 A3 C4 G4"), ("A#1", "D3 F3 A#3 C4"), ("F1", "C3 F3 A3 G4"), ("G1", "D3 G3 B3 E4"), ("A1", "E3 A3 C#4 G4")]
    m1 = "A4:2 F4:1|G4:3|B4:2 D5:1|C5:3|A#4:1 C5:1 D5:1|C5:2 A4:1|B4:3|C#5:2 E5:1".split("|"); m2 = "D5:2 A5:1|G5:3|F5:2 G5:1|E5:3|F5:1 E5:1 D5:1|C5:2 F5:1|G5:2 B5:1|A5:3".split("|")
    for bar in range(56):
        at = bar*3*b; lo, up = P[bar % 8]; u = ch(up); sec = 0 if bar < 8 else 1 if bar < 24 else 2 if bar < 40 else 3 if bar < 48 else 4; big = sec == 2; g_ = (.55, .85, 1.15, .7, .45)[sec]
        s.key(at, u[0]-(12 if u[0] > 52 else 0), .22*g_, 4.5); [s.key(at+q*b, u[(q+bar) % 4], .13*g_, 3) for q in (1, 2)]
        [glass(s, at+q*b/2, u[(q*2+bar) % 4]+24, 2.6, .026*g_, -.5+.2*q) for q in range(6) if (q+bar) % 3]
        saw(s, at, note(lo)+(12 if note(lo) < 30 else 0), 3*b, .062*g_, 160, send=.35, sub=1, att=1.2)
        [hall(s, at, q, 3*b+2.6, (.022+.016*big)*g_) for q in u]
        if sec in (1, 2, 3): lead(bow, s, at, b, m1[bar % 8], v=.26+.12*big, bright=.62+.35*big, send=.75)
        if big: lead(saw, s, at, b, m2[bar % 8], v=.046, cut=1400, send=.75, sub=.2, att=.10); [choir(s, at, q+12, 3*b+1.8, .020, "ah") for q in u[1:]]
        elif sec in (0, 3, 4) and bar % 2 == 0: [choir(s, at, q+12, 6*b+1.6, .014, "oo") for q in u[1:3]]
        if big and bar % 4 == 0: drum(s, at, .22, 48, 25, 4.2, .12)
        if bar % 8 == 7: s.bell(at+b, u[3]+12, .032*g_, .3); s.bell(at+2*b, u[2]+24, .020*g_, -.3)
    s.save("kuiper_new", 8.)
P_ = "src/main/resources/assets/pocketsun/sounds.json"; j = json.load(open(P_))
j["music_kuiper"] = {"sounds": [{"name": "pocketsun:kuiper_new", "stream": True, "volume": .85}]}
json.dump(j, open(P_, "w"), indent=1, ensure_ascii=False); print("kuiper audio ok")
