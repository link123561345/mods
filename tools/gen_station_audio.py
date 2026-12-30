"""10.0.0: музыка орбитальной станции. Инструменты общие с gen_worlds_audio.py."""
import json
exec(open("tools/gen_worlds_audio.py").read().split('# ================================================================')[0])
# «Огонёк на орбите»: ля минор, 4/4, тихое фортепиано повторяет одну ноту, как маяк, под ним виолончель и хор
if go("station_new"):
    b = 60/58; s = Song(b*4*40+15); s.air(.0020)
    P = [("A1", "E3 A3 C4 E4"), ("F1", "F3 A3 C4 E4"), ("C2", "E3 G3 C4 G4"), ("G1", "D3 G3 B3 D4"), ("A1", "E3 A3 C4 B4"), ("D2", "F3 A3 D4 F4"), ("F1", "F3 A3 C4 G4"), ("E1", "E3 G#3 B3 D4")]
    m1 = "E4:2 C5:2|B4:1 A4:3|G4:2 E4:2|D4:4|E4:2 C5:1 D5:1|F5:2 E5:2|C5:3 A4:1|B4:4".split("|"); m2 = "A5:4|C6:2 A5:2|G5:4|B5:2 G5:2|A5:3 B5:1|D6:2 A5:2|G5:2 F5:2|E5:4".split("|")
    for bar in range(40):
        at = bar*4*b; lo, up = P[bar % 8]; u = ch(up); sec = 0 if bar < 8 else 1 if bar < 16 else 2 if bar < 28 else 3; big = sec == 2; g_ = (.55, .85, 1.10, .50)[sec]
        [s.key(at+q*b, u[0]+24, .085*g_ if q else .14*g_, 3.2) for q in (0, 1.5, 3)]
        s.key(at, u[0]-12 if u[0] > 50 else u[0], .20*g_, 5)
        s.key(at+2*b, u[(bar+1) % 4], .12*g_, 4)
        saw(s, at, note(lo)+(12 if note(lo) < 30 else 0), 4*b, .055*g_, 150, send=.38, sub=1, att=1.4)
        [hall(s, at, q, 4*b+2.6, (.020+.016*big)*g_) for q in u]
        if sec in (1, 2): lead(bow, s, at, b, m1[bar % 8], v=.25+.12*big, bright=.55+.35*big, send=.78)
        if big: lead(saw, s, at, b, m2[bar % 8], v=.036, cut=1500, send=.8, sub=.2, att=.12); [choir(s, at, q+12, 4*b+1.8, .018, "ah") for q in u[1:]]
        elif bar % 2 == 0: [choir(s, at, q+12, 8*b+1.6, .013, "oo") for q in u[1:3]]
        if bar % 4 == 3: s.bell(at+3*b, u[3]+12, .028*g_, .3)
    s.save("station_new", 8.)
P_ = "src/main/resources/assets/pocketsun/sounds.json"; j = json.load(open(P_))
j["music_station"] = {"sounds": [{"name": "pocketsun:station_new", "stream": True, "volume": .85}]}
json.dump(j, open(P_, "w"), indent=1, ensure_ascii=False); print("station audio ok")
