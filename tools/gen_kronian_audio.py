"""7.0.0: музыка Сатурна и Титана, песня левиафана. Инструменты общие с gen_worlds_audio.py."""
import json
exec(open("tools/gen_worlds_audio.py").read().split('# ================================================================')[0])
# ================================================================ Сатурн: «Кольца», медленный вальс, ре лидийский. Арфа ходит по кругу, над ней виолончель, в середине орган
if go("saturn_new"):
    b = 60/76; s = Song(b*3*72+13); s.air(.0016)
    P = [("D2", "F#3 A3 D4 E4"), ("D2", "G#3 B3 E4 F#4"), ("B1", "F#3 A3 D4 F#4"), ("G1", "G3 B3 D4 F#4"), ("E2", "G3 B3 E4 F#4"), ("A1", "E3 A3 C#4 E4"), ("F#1", "F#3 A3 C#4 E4"), ("A1", "G3 A3 D4 E4")]
    m1 = "F#4:3|G#4:2 A4:1|B4:3|D5:2 B4:1|A4:2 G4:1|E4:3|F#4:1 A4:1 C#5:1|D5:3".split("|"); m2 = "D5:2 F#5:1|G#5:2 E5:1|F#5:2 D5:1|B5:3|A5:2 G5:1|E5:2 C#5:1|A5:2 F#5:1|E5:3".split("|")
    for bar in range(72):
        at = bar*3*b; lo, up = P[bar % 8]; u = ch(up); sec = 0 if bar < 8 else 1 if bar < 24 else 2 if bar < 40 else 3 if bar < 56 else 4; big = sec == 2; g_ = (.5, .8, 1.15, .7, .45)[sec]
        # кольцо: восемь нот по кругу, круг и такт расходятся и сходятся снова
        [harp(s, at+q*b/2, u[(bar*6+q) % 8 % 4]+(12 if (bar*6+q) % 8 > 3 else 0), (.24 if q == 0 else .17)*g_, -.45+.18*q, 2.8, .995, .55) for q in range(6)]
        if bar % 2 == 0: glass(s, at, u[3]+24, 4.2, .028*g_, .4); saw(s, at, note(lo)+(12 if note(lo) < 30 else 0), 6*b, .075*g_, 200, send=.35, sub=1, att=1.4)
        s.key(at, u[0], .20*g_, 4)
        [hall(s, at, q+(12 if big else 0), 3*b+2.2, (.024+.022*big)*g_) for q in u]
        if sec in (1, 2, 3): lead(bow, s, at, b, m1[bar % 8], v=.30+.13*big, bright=.85+.3*big, send=.65)
        if big: lead(saw, s, at, b, m2[bar % 8], v=.055, cut=1600, send=.7, sub=.2, att=.07); [choir(s, at, q+12, 3*b+1.6, .021, "ah") for q in u[1:]]
        elif sec in (3, 4): [choir(s, at, q+12, 3*b+1.6, .017) for q in u[1:3]]
        if big and bar % 2 == 0: drum(s, at, .30, 52, 26, 4.0, .12)
        if bar % 8 == 5: s.bell(at+b, u[3]+12, .034*g_, -.4); s.bell(at+2*b, u[2]+12, .028*g_, .4)
        if bar in (7, 23): swell(s, at, 3*b, .045)
    s.save("saturn_new", 7.)
# ================================================================ Титан: «Море без солнца», ми дорийский. Стекло капает не в такт, снизу отзывается кит
if go("titan_new"):
    b = 60/58; s = Song(b*4*34+13); s.air(.0024)
    P = [("E1", "E3 B3 D4 F#4"), ("C2", "E3 G3 B3 D4"), ("A1", "E3 A3 C#4 G4"), ("B1", "D3 F#3 A3 E4"), ("E1", "G3 B3 D4 F#4"), ("G1", "D3 G3 B3 F#4"), ("A1", "E3 A3 C#4 E4"), ("C2", "E3 G3 C4 B4")]
    m1 = "B4:3 A4:1|G4:4|A4:2 C#5:2|F#4:4|B4:2 D5:2|D5:3 B4:1|C#5:4|B4:4".split("|")
    for bar in range(34):
        at = bar*4*b; lo, up = P[bar % 8]; u = ch(up); sec = 0 if bar < 6 else 1 if bar < 14 else 2 if bar < 26 else 3; big = sec == 2; g_ = (.55, .8, 1.1, .5)[sec]
        [glass(s, at+q*b, u[(bar+k) % 4]+24-(12 if k % 3 == 2 else 0), 2.6, .034*g_, -.5+.34*k) for k, q in enumerate((0, .75, 1.75, 3.25))]
        if bar % 2 == 1: [tube(s, at+q*b, u[k % 4]+12, .13*g_, .3-.3*k) for k, q in enumerate((.5, 1.5, 2.25))]
        saw(s, at, note(lo)+(12 if note(lo) < 30 else 0), 4*b, .085*g_, 150, send=.3, sub=1, att=1.8)
        [hall(s, at, q-(12 if q > 60 else 0), 4*b+2.6, .026*g_) for q in u]
        if sec in (1, 2): lead(bow, s, at, b, m1[bar % 8], v=.24+.10*big, bright=.6+.2*big, send=.75)
        if bar % 4 == 2: saw(s, at+b, u[0]-12, 3*b, .06*g_, 420, prev=u[2]-12, send=.8, sub=.6, att=.5)      # зов снизу
        if big: [choir(s, at, q+12, 4*b+2, .019, "oo") for q in u[1:3]]
        if big and bar % 2 == 0: drum(s, at, .24, 46, 24, 4.6, .14)
    s.save("titan_new", 8.)
# ================================================================ песня левиафана: три протяжных зова с эхом
if go("leviathan_song"):
    import soundfile as sf
    n = int(SR*7.5); out = np.zeros(n)
    for t0, dur, f0, f1, f2, v in ((.1, 1.9, 92, 158, 118, .55), (2.2, 1.3, 150, 236, 190, .34), (3.7, 2.1, 128, 84, 70, .50)):
        m = int(SR*dur); k = np.linspace(0, 1, m); f = np.where(k < .5, f0+(f1-f0)*np.sin(k*np.pi), f2+(f1-f2)*np.sin(k*np.pi))*(1+.012*np.sin(2*np.pi*5.2*k*dur)); ph = 2*np.pi*np.cumsum(f)/SR
        w = sum(a*np.sin(h*ph+.3*h) for h, a in ((1, 1), (2, .55), (3, .28), (4, .15), (5, .10), (7, .05)))*np.sin(np.pi*k)**.7*(1+.18*np.sin(2*np.pi*17*k*dur)*(k > .7)); a_ = int(SR*t0); out[a_:a_+m] += v*w
    wet = out.copy()
    for d, g in ((.31, .5), (.57, .38), (.83, .28), (1.21, .20), (1.7, .13)): q = int(SR*d); wet[q:] += g*low(out, 900-300*d)[:-q]
    wet = low(wet, 1800); wet *= np.minimum(1, np.linspace(6, 0, n)); wet *= .82/np.abs(wet).max(); sf.write("src/main/resources/assets/pocketsun/sounds/leviathan_song.ogg", wet, SR, format="OGG", subtype="VORBIS")
P_ = "src/main/resources/assets/pocketsun/sounds.json"; j = json.load(open(P_))
for n_ in ("saturn", "titan"): j["music_"+n_] = {"sounds": [{"name": f"pocketsun:{n_}_new", "stream": True, "volume": .85}]}
j["leviathan_song"] = {"sounds": ["pocketsun:leviathan_song"], "subtitle": "subtitles.pocketsun.leviathan_song"}
json.dump(j, open(P_, "w"), indent=1, ensure_ascii=False); print("kronian audio ok")
