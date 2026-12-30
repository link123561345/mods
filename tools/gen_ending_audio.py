"""Музыка концовки: бой с осколком, рождение Земли, дом. Инструменты общие с gen_worlds_audio.py, всё сочинено здесь."""
import json
exec(open("tools/gen_worlds_audio.py").read().split('# ================================================================')[0])
def seg(s, at, b, chords, sec, vol, up=0): [hall(s, at, q+up, sec*b+2.2, vol) for q in chords]
# «Последний осколок»: ре минор, 6/8 на 132, остинато низких струн, барабаны и хор
if go("shard"):
    b = 60/132; s = Song(b*4*32+4); s.air(.0016)
    P = [("D2", "D3 A3 D4 F4"), ("Bb1", "D3 Bb3 D4 F4"), ("G1", "D3 G3 Bb3 D4"), ("A1", "C#3 A3 C#4 E4")]
    m = "D5:3 E5:1|F5:3 D5:1|Bb4:2 D5:2|C#5:4|A5:3 G5:1|F5:2 D5:2|G5:2 Bb5:2|A5:4".split("|")
    for bar in range(32):
        at = bar*4*b; lo, up = P[bar//2 % 4]; u = ch(up); part = bar//8; big = part in (1, 3); r = note(lo)
        for k in range(8): saw(s, at+k*b/2, r+(12 if k in (3, 6) else 0)+(1 if k == 7 and bar % 4 == 3 else 0), b*.36, .16+.05*(k % 4 == 0), 620+500*big, send=.12, sub=.7)
        for q, g_ in ((0, .62), (1.5, .30), (2, .46), (3, .22), (3.5, .34)) if part else ((0, .5), (2, .3)): drum(s, at+q*b, g_, 62, 30, 5, .14)
        [drum(s, at+(k+.5)*b, .10+.05*big, 190, 120, 22, .5) for k in range(4)]
        if bar % 2 == 0: seg(s, at, b, u, 8, .045+.03*big)
        if big: lead(bow, s, at, b, m[bar % 8], v=.46, bright=1.4); [choir(s, at, q+12, 4*b+.8, .032, "ah") for q in u[1:]]; lead(saw, s, at, b, m[bar % 8], v=.05, cut=2200, send=.6, sub=.2, att=.05)
        elif part == 2: [choir(s, at, q, 4*b+1, .03, "oo") for q in u]; [s.key(at+k*b/2, u[(0, 1, 2, 3, 2, 1, 2, 3)[k]]+12, .15, 1.2) for k in range(8)]
        if bar % 8 == 7: swell(s, at, 4*b, .06)
    s.save("shard", 3.)
# «Шестеро»: под сцену рождения, 62 секунды. Пять нот, вспышка, тишина, тема станции в мажоре
if go("rebirth"):
    s = Song(66); s.air(.0018)
    saw(s, 0, note("D2"), 12.4, .12, 170, send=.4, sub=1, att=2.); saw(s, 4, note("A1"), 8.3, .08, 220, send=.4, sub=1, att=2.)
    for k, (t, q) in enumerate(((2., "D4"), (3.7, "F4"), (5.3, "A4"), (6.8, "C5"), (8.2, "E5"), (9.8, "A5"))):
        s.key(t, note(q), .42+.04*k, 5); s.key(t, note(q)-24, .3, 5); s.bell(t, note(q)+12, .05, .4); choir(s, t, note(q), 12.6-t, .03+.006*k, "oo" if k < 3 else "ah"); hall(s, t, note(q), 12.6-t, .05); drum(s, t, .3+.07*k, 52, 28, 3, .08)
    swell(s, 8.3, 4., .14); swell(s, 10., 2.3, .10, (1500, 9000)); drum(s, 12.3, 1.1, 50, 22, 1.6, .10); drum(s, 12.34, .6, 90, 30, 3, .3); [choir(s, 12.3, note(q), 6, .06, "ah") for q in ("D3", "A3", "D4", "F#4", "A4")]; [hall(s, 12.3, note(q), 5, .09) for q in ("D2", "A2", "D3", "A3")]
    b = .75; at = 18.
    A = [("D2", "D3 A3 D4 F#4"), ("B1", "D3 B3 D4 F#4"), ("G1", "D3 G3 B3 D4"), ("A1", "E3 A3 C#4 E4"), ("D2", "D3 A3 D4 F#4"), ("F#1", "A3 C#4 F#4 A4"), ("G1", "B3 D4 G4 B4"), ("A1", "A3 C#4 E4 A4"), ("B1", "B3 D4 F#4 B4"), ("G1", "B3 D4 G4 B4"), ("D2", "A3 D4 F#4 A4"), ("A1", "A3 C#4 E4 A4"), ("G1", "B3 D4 G4 B4"), ("A1", "A3 D4 E4 A4")]
    M = "A4:2 F#5:2|E5:1 D5:3|B4:2 D5:2|C#5:4|A4:2 F#5:1 G5:1|A5:3 F#5:1|B5:2 A5:1 G5:1|A5:4|B5:2 F#5:2|G5:2 B5:2|A5:3 F#5:1|E5:4|D5:2 G5:2|F#5:1 E5:3".split("|")
    for k, (lo, up) in enumerate(A):
        t = at+k*4*b; u = ch(up); big = k >= 7; mid = 3 <= k < 7
        s.key(t, note(lo)+12, .28+.10*big, 4); [s.key(t+q*b/2, u[(0, 1, 2, 3, 2, 3, 2, 1)[q]], .13+.05*mid+.08*big, 2.4) for q in range(1, 8)]
        saw(s, t, note(lo)+(12 if note(lo) < 31 else 0), 4*b, .05+.03*big, 200, send=.35, sub=1, att=.7)
        [hall(s, t, q, 4*b+2.2, .034+.012*mid+.030*big) for q in u]
        lead(bow, s, t, b, M[k], v=.30+.08*mid+.16*big, bright=.7+.5*big, send=.7)
        if big: lead(bow, s, t, b, " ".join(w[:-3]+str(int(w[-3])-1)+w[-2:] for w in M[k].split()), v=.22, pan=-.35); [choir(s, t, q+12, 4*b+1.4, .030, "ah") for q in u[1:]]; drum(s, t, .42, 56, 30, 3.4, .1); drum(s, t+2*b, .24, 60, 32, 4, .1); [s.bell(t+q*b, u[3-q]+12, .022, .5) for q in range(4)]
        elif mid: [choir(s, t, q+12, 4*b+1.4, .014, "oo") for q in u[2:]]
        if k in (2, 6): swell(s, t+b, 3*b, .05)
    t = at+14*4*b; [choir(s, t, note(q), 5, .05, "ah") for q in ("D4", "F#4", "A4", "D5")]; [hall(s, t, note(q), 5, .08) for q in ("D2", "D3", "A3", "F#4")]; s.key(t, note("D2"), .4, 6); drum(s, t, .5, 54, 28, 2.4, .08)
    s.save("rebirth", 7.5)
# «Шесть стульев»: дом, фортепиано и виолончель, та же тема, только без спешки
if go("home"):
    b = 60/66; s = Song(b*4*13+6); s.air(.0014)
    P = [("D2", "A3 D4 F#4"), ("G2", "B3 D4 G4"), ("D2", "A3 D4 F#4"), ("A2", "A3 C#4 E4"), ("B2", "B3 D4 F#4"), ("G2", "B3 D4 G4"), ("E2", "B3 E4 G4"), ("A2", "A3 C#4 E4"), ("D2", "A3 D4 F#4"), ("F#2", "A3 C#4 F#4"), ("G2", "B3 D4 G4"), ("A2", "A3 D4 E4"), ("D2", "A3 D4 F#4")]
    M = "A4:2 F#5:2|E5:1 D5:3|A4:2 D5:2|C#5:4|B4:2 F#5:2|G5:2 B4:2|E5:2 D5:2|C#5:3 E5:1|F#5:2 A5:2|A5:1 F#5:3|G5:2 B4:2|D5:2 E5:2|D5:4".split("|")
    for k, (lo, up) in enumerate(P):
        t = k*4*b; u = ch(up); full = 4 <= k < 12
        s.key(t, note(lo), .30, 5); [s.key(t+(q+1)*b/2, u[(0, 1, 2, 1, 2, 1, 0)[q]], .15+.05*full, 2.6) for q in range(7 if k < 12 else 3)]
        if k < 4 or k == 12: seq(s, t, b, M[k], .36, 3.4)
        else: lead(bow, s, t, b, M[k], v=.40, bright=.9, send=.55); harp(s, t+2*b, u[1]+12, .22, .4); harp(s, t+3*b, u[2]+12, .20, -.4)
        if k >= 2: [hall(s, t, q, 4*b+2.4, .030+.014*full) for q in u]
        if full and k > 7: [choir(s, t, q+12, 4*b+1.5, .014, "oo") for q in u[1:]]
    s.save("home", 5.)
P_ = "src/main/resources/assets/pocketsun/sounds.json"; j = json.load(open(P_))
for n, f, v in (("music_shard", "shard", .8), ("music_rebirth", "rebirth", 1.), ("music_home", "home", .9)): j[n] = {"sounds": [{"name": "pocketsun:"+f, "stream": True, "volume": v}]}
json.dump(j, open(P_, "w"), indent=1, ensure_ascii=False); print("ending audio ok")
