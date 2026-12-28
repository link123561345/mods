"""4.0.0: Венера - густой ветер, скрип корпуса под давлением и две мелодии."""
exec(open("tools/gen_mars_songs2.py").read().split("# ---------------------------------------------------------------- 4.")[0])
import json, soundfile as sf_
OUT_ = "src/main/resources/assets/pocketsun/"
def write(name, x, sr, top=.85):
    x = np.asarray(x, "float32"); x = x/np.abs(x).max()*top
    with sf_.SoundFile(OUT_+f"sounds/{name}.ogg", "w", sr, 1 if x.ndim == 1 else 2, format="OGG", subtype="VORBIS") as o:
        for k in range(0, len(x), 4096): o.write(x[k:k+4096].astype("float32"))
VR = 32000; vr = np.random.default_rng(400)
# --- ветер: воздух в девяносто раз плотнее земного, поэтому он не свистит, а гудит. Петля сшита самим спектром
n = 24*VR; t = np.arange(n)/VR; fq = np.fft.rfftfreq(n, 1/VR); x = np.zeros((n, 2))
def band_(c, w, m=n):
    f = np.fft.rfftfreq(m, 1/VR); b_ = np.fft.irfft(np.fft.rfft(vr.standard_normal(m))*np.exp(-((f-c)/w)**2), m); return b_/b_.std()
def slow(k, lo): return lo+(1-lo)*(.5+.5*np.sin(2*np.pi*k*t/24+vr.random()*6.28))*(.5+.5*np.sin(2*np.pi*(k+3)*t/24+vr.random()*6.28))
for ch in (0, 1): x[:, ch] = band_(48, 26)*1.0*slow(2, .5)+band_(130, 60)*.55*slow(3, .25)+band_(330, 120)*.22*slow(5, .05)+band_(900, 420)*.035*slow(4, .1)
x += (np.sin(2*np.pi*31*t+1.2*np.sin(2*np.pi*3*t/24))*.35*slow(1, .3))[:, None]
write("venus_wind", np.tanh(x*.5), VR, .7)
# --- скрип: металл сжимается рывками (трение срывается много раз в секунду), корпус звенит на своих тонах
for v, (d, f0, up) in enumerate(((2.6, 62, .5), (1.9, 88, -.35), (3.4, 47, .8)), 1):
    m = int((d+1.4)*VR); tt = np.arange(m)/VR; k = np.clip(tt/d, 0, 1); f = f0*(1+up*k**1.6)*(1+.05*np.interp(tt, np.linspace(0, d+1.4, 40), vr.standard_normal(40)))
    ph = np.cumsum(f)/VR; stick = (ph % 1)*2-1; exc = stick**3*np.sin(np.pi*k)**.8*(tt < d)*(.6+.4*np.interp(tt, np.linspace(0, d+1.4, 24), vr.random(24))); S = np.fft.rfft(exc); F = np.fft.rfftfreq(m, 1/VR); H = np.full(len(F), .02, complex)
    for fr, q, g in ((93, 9, 1), (171, 14, .8), (268, 18, .7), (417, 24, .55), (655, 30, .3), (1010, 34, .16), (1640, 40, .07)): H += g*(1j*F*fr/q)/(fr*fr-F*F+1j*F*fr/q+1e-9)
    y = np.fft.irfft(S*H, m); thud = np.sin(2*np.pi*(58*tt-9*tt**2))*np.exp(-tt*7)*.5*y.std()*3; y = y+thud
    for dl, g in ((.067, .3), (.129, .24), (.241, .16)): q = int(dl*VR); y[q:] += y[:-q]*g
    write(f"hull_creak_{v}", y*np.clip((d+1.4-tt)/.5, 0, 1), VR, .7)
# --- «Девяносто атмосфер»: до минор, тяжёлые басы, одинокая мелодия, далёкие колокола
b = 60/54; s = Song(b*4*40+10); s.air(.0025)
prog = [("C2", "G3 C4 Eb4"), ("Ab1", "Ab3 C4 Eb4"), ("F2", "F3 Ab3 C4"), ("G1", "G3 B3 D4"), ("C2", "G3 C4 Eb4"), ("Eb2", "Bb3 Eb4 G4"), ("Ab1", "Ab3 C4 F4"), ("G1", "G3 C4 D4")]
mel = "G4:3 Ab4:1|G4:2 Eb4:2|F4:1.5 Eb4:.5 D4:2|D4:4|Eb4:3 D4:1|G4:2 Bb4:2|C5:1.5 Bb4:.5 Ab4:2|G4:4".split("|"); high = "C5:2 D5:1 Eb5:1|Eb5:2 C5:2|Ab4:1 C5:1 F5:2|D5:3 B4:1|C5:2 Eb5:2|G5:3 F5:1|Eb5:1 D5:1 C5:2|D5:4".split("|")
def flat(q): return note({"Ab": "G#", "Eb": "D#", "Bb": "A#"}[q[:2]]+q[2:]) if q[1] == "b" else note(q)
def line(txt): return " ".join(({"Ab": "G#", "Eb": "D#", "Bb": "A#"}.get(w[:2], w[:2])+w[2:]) for w in txt.split())
for bar in range(40):
    at = bar*4*b; lo, up = prog[bar % 8]; u = [flat(q) for q in up.split()]; big = 16 <= bar < 32; thin = bar < 4 or bar >= 36
    s.key(at, flat(lo), .42 if big else .34, 5); s.key(at, flat(lo)+12, .22, 5)
    if bar % 2 == 0: [s.strings(at, m_, 8*b+3, .075 if big else .05, 4) for m_ in [flat(lo)+12]+u[:2]]
    if not thin: [s.key(at+(k+1)*b, m_, .17+.05*big, 2.4) for k, m_ in enumerate(u)]
    if 4 <= bar < 38: seq(s, at, b, line((high if 16 <= bar < 24 or 28 <= bar < 32 else mel)[bar % 8]), .50 if big else .42, 3.2)
    if bar % 4 == 3: s.bell(at+2*b, flat("G5"), .05, .4); s.bell(at+3*b, flat("C5"), .04, -.4)
    if big: drum(s, at, .42, 62, 30, 4.2, .12); drum(s, at+2.5*b, .22, 62, 32, 5, .1)
    if big and bar >= 24: [tick(s, at+q*b, .02, .5*(-1)**int(q)) for q in (1, 2, 3)]
s.save("music_venus_1", 7.)
# --- «Иней из металла»: шесть восьмых в ми миноре, ровный бег клавиш и поднимающиеся струнные
b = 60/132; s = Song(b*6*48+10); s.air(.0018)
prog = [("E2", "E3 B3 E4 G4"), ("C2", "E3 G3 C4 G4"), ("A1", "E3 A3 C4 E4"), ("B1", "D#3 F#3 B3 F#4"), ("E2", "E3 B3 E4 G4"), ("G2", "D3 G3 B3 G4"), ("C2", "E3 G3 C4 E4"), ("B1", "F#3 A3 B3 D#4")]
mel = "B4:4 G4:2|E5:4 D5:2|C5:3 B4:3|B4:6|B4:4 E5:2|D5:4 B4:2|G4:3 A4:3|F#4:6".split("|"); high = "E5:3 F#5:3|G5:4 E5:2|E5:3 C5:3|D#5:6|G5:3 F#5:3|B5:4 G5:2|E5:3 F#5:3|D#5:4 B4:2".split("|")
for bar in range(48):
    at = bar*6*b; lo, up = prog[bar % 8]; u = [note(q) for q in up.split()]; big = 16 <= bar < 24 or 32 <= bar < 44; thin = bar >= 44
    s.key(at, note(lo), .36, 3.6)
    if not thin: [s.key(at+k*b, u[(0, 1, 2, 3, 2, 1)[k]], (.26 if k in (0, 3) else .18)+.05*big, 1.2) for k in range(6)]
    if bar >= 8 and bar % 2 == 0: [s.strings(at, m_, 12*b+2.5, .05+.03*big, 5) for m_ in (note(lo)+12, u[1], u[2]+(12 if big else 0))]
    if 4 <= bar < 46: seq(s, at, b, (high if big else mel)[bar % 8], .5 if big else .42, 2.6)
    if 24 <= bar < 40 and bar % 2: seq(s, at+b, b, "B5:1 E6:1 G6:1 B5:2", bell=True)
    if big: drum(s, at, .3, 70, 34, 5, .12); tick(s, at+3*b, .03, .3)
s.save("music_venus_2", 6.)
j = json.load(open(OUT_+"sounds.json"))
j["venus_wind"] = {"sounds": [{"name": "pocketsun:venus_wind", "stream": True, "volume": .55}]}; j["hull_creak"] = {"sounds": [f"pocketsun:hull_creak_{k}" for k in (1, 2, 3)], "subtitle": "subtitles.pocketsun.hull_creak"}
j["music_venus"] = {"sounds": [{"name": f"pocketsun:music_venus_{k}", "stream": True, "volume": .8} for k in (1, 2)]}
json.dump(j, open(OUT_+"sounds.json", "w"), indent=1, ensure_ascii=False); print("venus audio ok")
