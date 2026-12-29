"""5.1.0: музыка пояса астероидов и Юпитера. Инструменты общие с gen_worlds_audio.py."""
import json
exec(open("tools/gen_worlds_audio.py").read().split('# ================================================================')[0])
# ================================================================ Пояс: «Осколки», ми минор: редкие колокольчики и щипки, у каждого свой круг
if go("belt_new"):
    b = 60/76; s = Song(b*4*56+12); s.air(.0016)
    P = [("E1", "E3 B3 F#4 G4"), ("C2", "E3 G3 B3 D4"), ("A1", "E3 A3 B3 C4"), ("B1", "D3 F#3 A3 E4")]
    m1 = "B4:3 A4:1 G4:4|E4:6 .:2|C5:3 B4:1 A4:4|F#4:6 .:2|G4:2 A4:2 B4:4|D5:6 B4:2|E5:4 C5:4|B4:6 .:2".split("|")
    for bar in range(56):
        at = bar*4*b; lo, up = P[bar//2 % 4]; u = ch(up); g_ = np.clip(bar/14, .35, 1)*np.clip((56-bar)/10, .3, 1); full = 28 <= bar < 44
        for k, (every, note_) in enumerate(((3, u[1]+12), (5, u[3]+12), (7, u[2]+24))):
            [glass(s, at+q*b, note_, 3.2, .030*g_, (-1)**k*(.35+.2*k)) for q in range(4) if (bar*4+q) % every == 0]
        [harp(s, at+q*b/2, u[(q*3+bar) % 4]+(12 if q % 3 == 0 else 0), (.20+.14*full)*g_, -.4+.11*q, 2.6, .995, .5) for q in ((0, 3, 5) if not full else (0, 2, 3, 5, 6, 7))]
        if bar % 2 == 0: saw(s, at, note(lo), 8*b, .085*g_, 170, send=.35, sub=1, att=1.8); [hall(s, at, q+12, 8*b+2.5, .026+.020*full) for q in u[1:]]
        if 12 <= bar < 28 or full:
            if bar % 2 == 0: lead(bow, s, at, b, m1[bar//2 % 8], v=.30+.12*full, bright=.9+.3*full, send=.65)
        if full and bar % 2 == 0: [choir(s, at, q+12, 8*b+1.5, .022, "ah") for q in u[1:]]
        if full: drum(s, at, .30, 52, 28, 4, .1)
        if bar in (27,): swell(s, at, 4*b, .05)
    s.save("belt_new", 7.)
# ================================================================ Юпитер: «Царь бурь», ре минор, медленный марш, хор и низкая медь
if go("jupiter_new"):
    b = 60/63; s = Song(b*4*52+13); s.air(.0030)
    P = [("D1", "D3 A3 D4 F4"), ("Bb1", "D3 F3 Bb3 D4"), ("G1", "D3 G3 Bb3 E4"), ("A1", "C#3 E3 A3 E4"), ("D1", "D3 A3 D4 F4"), ("F1", "C3 F3 A3 F4"), ("Eb1", "Eb3 G3 Bb3 G4"), ("A1", "C#3 G3 A3 E4")]
    m1 = "D4:3 E4:1|F4:3 D4:1|G4:2 Bb4:2|A4:4|D5:3 C5:1|A4:2 C5:2|Bb4:3 G4:1|A4:4".split("|"); m2 = "F5:3 E5:1|D5:2 F5:2|G5:3 E5:1|C#5:4|A5:3 G5:1|F5:2 C5:2|Bb5:2 G5:2|A5:4".split("|")
    for bar in range(52):
        at = bar*4*b; lo, up = P[bar % 8]; u = ch(up); sec = 0 if bar < 8 else 1 if bar < 20 else 2 if bar < 28 else 3 if bar < 44 else 4; big = sec == 3; g_ = (.55, .8, .6, 1.15, .5)[sec]
        saw(s, at, note(lo)+12, 4*b, .15*g_, 220+240*big, send=.35, sub=1, att=.25); [hall(s, at, q+(12 if big else 0), 4*b+1.8, (.036+.030*big)*g_) for q in u]
        if sec != 2: [choir(s, at, q+12, 4*b+1.4, .022+.022*big, "ah" if big else "oo") for q in u[1:]]
        if sec in (1, 3): lead(saw, s, at, b, m1[bar % 8], v=.080+.02*big, cut=900+900*big, send=.6, sub=.35, att=.07)
        if big: lead(bow, s, at, b, m2[bar % 8], v=.44, bright=1.35, send=.6)
        if sec == 2: s.key(at, note(lo)+24, .32, 5); s.key(at+2*b, u[3]+12, .30, 5); glass(s, at+3*b, u[2]+24, 3, .026, .4)
        if sec >= 1 and sec != 2: [drum(s, at+q*b, v_*g_, 48, 24, 3, .22) for q, v_ in ((0, .52), (2.5, .22), (3, .30))]
        if bar in (7, 27, 35): swell(s, at, 4*b, .07, (150, 2600))
        if bar % 8 == 7: s.bell(at+2*b, note("A4"), .05, .4)
    s.save("jupiter_new", 8.)
P_ = "src/main/resources/assets/pocketsun/sounds.json"; j = json.load(open(P_))
for k in ("belt", "jupiter"): j["music_"+k] = {"sounds": [{"name": f"pocketsun:{k}_new", "stream": True, "volume": .85}]}
json.dump(j, open(P_, "w"), indent=1, ensure_ascii=False); print("far audio ok")
