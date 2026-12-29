"""8.0.0: музыка Урана, Нептуна и ледяных лун. Инструменты общие с gen_worlds_audio.py."""
import json
exec(open("tools/gen_worlds_audio.py").read().split('# ================================================================')[0])
# ================================================================ Уран: «На боку», 5/4, соль миксолидийский с пониженной шестой. Мотив приходит каждый раз со сдвигом на долю
if go("uranus_new"):
    b = 60/84; s = Song(b*5*48+13); s.air(.0018)
    P = [("G1", "D3 G3 B3 F4"), ("E1", "E3 G3 B3 D4"), ("C2", "E3 G3 C4 D4"), ("D#1", "D#3 G3 A#3 F4"), ("G1", "D3 F3 B3 E4"), ("A1", "E3 G3 C4 D4"), ("C2", "D#3 G3 C4 F4"), ("D2", "F#3 A3 C4 E4")]
    m1 = "D5:3 B4:2|G4:2 A4:3|E5:3 D5:2|A#4:5|B4:2 C5:1 D5:2|E5:3 C5:2|D#5:2 G5:3|F#5:3 A5:2".split("|"); m2 = "G5:2 B5:3|D5:5|C5:2 E5:3|G5:3 F5:2|D5:2 B5:3|C6:3 A5:2|G5:5|A5:2 F#5:3".split("|")
    for bar in range(48):
        at = bar*5*b; lo, up = P[bar % 8]; u = ch(up); sec = 0 if bar < 8 else 1 if bar < 16 else 2 if bar < 32 else 3 if bar < 40 else 4; big = sec == 2; g_ = (.5, .8, 1.12, .75, .45)[sec]
        # стекло катится наискось: четыре ноты на пять долей
        [glass(s, at+k*1.25*b, u[(k+bar) % 4]+24, 2.8, .032*g_, -.5+.33*k) for k in range(4)]
        [harp(s, at+q*b, u[(bar+q*2) % 4]+(12 if q in (2, 4) else 0), (.22 if q == 0 else .14)*g_, .4-.2*q, 2.6, .995, .55) for q in range(5)]
        saw(s, at, note(lo)+(12 if note(lo) < 30 else 0), 5*b, .072*g_, 190, send=.35, sub=1, att=1.6); s.key(at, u[0], .18*g_, 4)
        [hall(s, at, q+(12 if big else 0), 5*b+2.2, (.023+.018*big)*g_) for q in u]
        if sec in (1, 2, 3): lead(bow, s, at, b, m1[bar % 8], v=.27+.12*big, bright=.8+.3*big, send=.68)
        if big and bar >= 24: lead(saw, s, at, b, m2[bar % 8], v=.050, cut=1500, send=.7, sub=.2, att=.08)
        if big: [choir(s, at, q+12, 5*b+1.8, .019, "ah") for q in u[1:]]
        elif sec in (3, 4): [choir(s, at, q+12, 5*b+1.8, .016, "oo") for q in u[1:3]]
        if big and bar % 2 == 0: drum(s, at, .26, 50, 26, 4.2, .12)
        if bar % 4 == 3: s.bell(at+3*b, u[3]+12, .032*g_, .35); s.bell(at+4*b, u[1]+24, .022*g_, -.35)
    s.save("uranus_new", 7.)
# ================================================================ Нептун: «Сверхзвук», до минор, быстрые волны внизу и медленный хорал над ними
if go("neptune_new"):
    b = 60/92; s = Song(b*4*64+14); s.air(.0026)
    P = [("C2", "D#3 G3 C4 D4"), ("G#1", "D#3 G#3 C4 G4"), ("D#1", "D#3 G3 A#3 F4"), ("A#1", "D3 F3 A#3 D4"), ("C2", "D#3 G3 C4 D#4"), ("F1", "C3 G#3 C4 G4"), ("G#1", "D#3 G#3 C4 F4"), ("G1", "D3 G3 B3 F4")]
    m1 = "G4:4|C5:3 A#4:1|G4:2 F4:2|D4:4|D#4:2 G4:2|C5:4|D#5:2 D5:2|B4:4".split("|"); m2 = "C5:2 D#5:2|G5:4|A#5:3 G5:1|F5:4|G5:2 C6:2|G#5:3 G5:1|F5:2 D#5:2|D5:4".split("|")
    for bar in range(64):
        at = bar*4*b; lo, up = P[bar % 8]; u = ch(up); sec = 0 if bar < 8 else 1 if bar < 24 else 2 if bar < 40 else 3 if bar < 48 else 4 if bar < 58 else 5; big = sec in (2, 4); g_ = (.5, .8, 1.15, .55, 1.2, .4)[sec]
        # ветер: восьмые бегут волной, громкость дышит раз в два такта
        if sec: [harp(s, at+q*b/2, u[(q*3+bar) % 4]-(12 if q % 4 == 0 else 0), (.10+.10*np.sin((bar % 2*8+q)/16*np.pi))*g_, -.5+.14*q, 1.6, .992, .5) for q in range(8)]
        saw(s, at, note(lo)+(12 if note(lo) < 29 else 0), 4*b, .085*g_, 170+90*big, send=.3, sub=1, att=.9)
        [hall(s, at, q+(12 if big else 0), 4*b+2.4, (.026+.022*big)*g_) for q in u]
        if sec in (1, 2, 4): lead(bow, s, at, b, m1[bar % 8], v=.28+.12*big, bright=.7+.4*big, send=.68)
        if big: lead(saw, s, at, b, m2[bar % 8], v=.058, cut=1700, send=.7, sub=.25, att=.07); [choir(s, at, q+12, 4*b+1.8, .023, "ah") for q in u[1:]]
        elif bar % 2 == 0: [choir(s, at, q, 8*b+1.6, .016, "oo") for q in u[1:3]]
        if big: drum(s, at, .30 if bar % 2 == 0 else .18, 48, 24, 3.6, .12); drum(s, at+2.5*b, .12, 60, 34, 1.6, .10)
        if bar % 8 == 7: swell(s, at, 4*b, .05)
        if sec in (0, 3, 5): glass(s, at+b, u[3]+24, 4.6, .034*g_, .4); s.key(at, u[bar % 4]+12, .20*g_, 4)
    s.save("neptune_new", 7.)
# ================================================================ Ледяные луны: «Очень далеко», ля эолийский, одинокое пианино и долгий лёд
if go("ice_new"):
    b = 60/52; s = Song(b*4*28+14); s.air(.0020)
    P = [("A1", "E3 A3 C4 B4"), ("F1", "F3 A3 C4 E4"), ("C2", "E3 G3 C4 D4"), ("G1", "D3 G3 B3 A4"), ("D2", "F3 A3 D4 E4"), ("F1", "C3 F3 A3 G4"), ("A1", "E3 A3 C4 E4")]
    m1 = "E5:2 C5:1 B4:1|A4:4|G4:2 D5:2|B4:4|F4:1 A4:1 E5:2|C5:3 G4:1|A4:4".split("|")
    for bar in range(28):
        at = bar*4*b; lo, up = P[bar % 7]; u = ch(up); sec = 0 if bar < 7 else 1 if bar < 21 else 2; g_ = (.7, 1.05, .6)[sec]
        t_ = at
        for tok in m1[bar % 7].split():
            n_, d_ = tok.split(":"); s.key(t_+.02*(bar % 3), note(n_), .30*g_, 5); t_ += float(d_)*b
        s.key(at, note(lo)+12, .20*g_, 6); s.key(at+1.5*b, u[1], .12*g_, 5); s.key(at+2.5*b, u[2], .12*g_, 5)
        [hall(s, at, q, 4*b+3, .022*g_) for q in u]; saw(s, at, note(lo)+(12 if note(lo) < 30 else 0), 4*b, .055*g_, 140, send=.35, sub=1, att=2)
        [glass(s, at+q*b, u[(bar+k) % 4]+24, 3.4, .024*g_, -.5+.5*k) for k, q in enumerate((.75, 2.25, 3.5))]
        if sec == 1: lead(bow, s, at, b, ("E4:4|C4:4|G4:4|D4:4|A4:4|F4:4|E4:4".split("|"))[bar % 7], v=.20, bright=.55, send=.8); [choir(s, at, q+12, 4*b+2.4, .016, "oo") for q in u[1:3]]
        if bar % 7 == 6: s.bell(at+2*b, u[3]+12, .030*g_, .3)
    s.save("ice_new", 8.)
P_ = "src/main/resources/assets/pocketsun/sounds.json"; j = json.load(open(P_))
for n_ in ("uranus", "neptune", "ice"): j["music_"+n_] = {"sounds": [{"name": f"pocketsun:{n_}_new", "stream": True, "volume": .85}]}
json.dump(j, open(P_, "w"), indent=1, ensure_ascii=False); print("icy audio ok")
