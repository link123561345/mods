"""2.6.0: ещё две дневные пьесы, музыка пещер и тема Верховного стража. Инструменты общие с gen_mars_songs.py."""
exec(open("tools/gen_mars_songs.py").read().split("# ---------------------------------------------------------------- 1.")[0])
def drum(s, at, g=.5, f0=88, f1=38, d=5.5, noise=.25):
    t = np.arange(int(1.4*SR))/SR; x = np.sin(2*np.pi*(f1*t+(f0-f1)/18*(1-np.exp(-18*t))))*np.exp(-t*d)+sosfilt(butter(2, 900, "low", fs=SR, output="sos"), rng.standard_normal(len(t)))*np.exp(-t*22)*noise
    s.add(at, x[:, None]*np.ones(2), g, .3)
def tick(s, at, g=.05, pan=0.):
    t = np.arange(int(.25*SR))/SR; x = sosfilt(butter(2, [2500, 7000], "band", fs=SR, output="sos"), rng.standard_normal(len(t)))*np.exp(-t*38); s.add(at, x[:, None]*np.array([1-pan, 1+pan]), g, .4)
# ---------------------------------------------------------------- 4. "Первое утро": светлая, с лёгким шагом
b = 60/74; s = Song(b*4*44+9); s.air(.002)
prog = [("E2", "B3 E4 G#4 F#4"), ("C#3", "G#3 E4 B4 F#4"), ("A2", "E3 C#4 G#4 B3"), ("B2", "F#3 C#4 E4 A4"), ("E2", "B3 E4 G#4 B4"), ("G#2", "D#4 B3 F#4 E4"), ("A2", "C#4 E4 B4 G#4"), ("F#2", "C#4 E4 A4 G#4")]
mel = "B4:1 E5:1 F#5:2|G#5:3 E5:1|C#5:2 B4:2|F#4:1 G#4:1 B4:2|E5:2 G#5:1 B5:1|A#5:0 B5:2 F#5:2|G#5:1 E5:1 C#5:2|E5:4".replace("A#5:0 ", "").split("|")
mel2 = "G#5:1.5 F#5:.5 E5:2|B5:3 G#5:1|C#6:2 B5:1 G#5:1|F#5:3 E5:1|G#5:2 B4:1 C#5:1|D#5:2 F#5:2|E5:1 G#5:1 B5:2|A5:2 G#5:1 F#5:1".split("|")
for bar in range(44):
    at = bar*4*b; lo, up = prog[bar % 8]; u = up.split(); thin = bar < 4 or 24 <= bar < 28 or bar > 39
    s.key(at, note(lo), .36, 4.5); 
    if not thin: s.key(at+2.5*b, note(lo)+12, .22, 2.5)
    for k in ((0, 2) if thin else (0, 1, 2, 3)): s.key(at+(k+.5)*b, note(u[k]), .28 if thin else .32, 3)
    if 4 <= bar < 24 or 28 <= bar < 40: seq(s, at, b, (mel if (bar//8) % 2 == 0 else mel2)[bar % 8], .5, 3)
    if bar >= 12 and bar % 2 == 0 and bar < 40: [s.strings(at, note(q), 8*b+4, .06) for q in u[:3]]
    if 24 <= bar < 28 or bar > 39: seq(s, at, b, "B5:1 G#6:1 E6:2" if bar % 2 else "E6:1.5 F#6:.5 B5:2", bell=True)
    if 16 <= bar < 24 or 32 <= bar < 40: [tick(s, at+(k+.5)*b, .03, (-1)**k*.4) for k in range(4)]; drum(s, at, .10, noise=.1)
s.save("mars_song_4")
# ---------------------------------------------------------------- 5. "Письмо домой": ночь, мелодия как колыбельная
b = 60/58; s = Song(b*6*20+10); s.air(.003)
prog = ["D3 A3 C4 E4 F4", "Bb2 F3 A3 D4 E4", "F2 C4 E4 G4 A4", "C3 G3 D4 E4 G4", "D3 A3 C4 F4 E4", "G2 D4 F4 A4 Bb3", "Bb2 F3 A3 C4 D4", "A2 E3 G3 D4 C#4"]
sing = ["A4:3 F4:1 G4:2", "A4:4 D5:2", "C5:3 A4:1 G4:2", "E4:6", "F4:2 A4:2 D5:2", "D5:3 C5:1 Bb4:2", "A4:3 G4:1 F4:2", "E4:4 .:2"]
for bar in range(20):
    at = bar*6*b; n_ = [note(q) for q in prog[bar % 8].split()]
    if bar == 19: n_ = [note(q) for q in "D3 A3 D4 F#4 A4".split()]
    s.key(at, n_[0]-12 if n_[0] > 45 else n_[0], .36, 6); [s.key(at+(k+1)*b, n_[1+k % 4], .24, 3.5) for k in range(4 if bar < 18 else 2)]
    if 2 <= bar < 18: seq(s, at, b, sing[(bar-2) % 8], .46, 4)
    if 10 <= bar < 18: [s.key(at+t_*b, m_+12, .22, 3) for t_, m_ in ((0, n_[2]), (3, n_[3]))]
    if bar >= 4: [s.strings(at, m_, 6*b+4, .06 if bar < 10 else .08) for m_ in n_[1:4]]
    if bar % 4 in (0, 3): seq(s, at+b*.5, b, "E6:2 D6:1 A5:2", bell=True)
s.save("mars_song_5")
# ---------------------------------------------------------------- пещеры: гул, капли, далёкие аккорды
s = Song(170); s.air(.006); at = 2
for lo, up in [("C#2", "G#3 B3 D#4"), ("A1", "E3 B3 C#4"), ("F#1", "C#3 A3 B3"), ("G#1", "D#3 B3 C4"), ("C#2", "G#3 C#4 E4"), ("D2", "A3 C#4 E4"), ("B1", "F#3 A3 D4"), ("C#2", "G#3 B3 D#4")]*2:
    s.strings(at, note(lo)+12, 14, .11, 3); [s.strings(at+k*1.2, note(q), 12, .055, 4) for k, q in enumerate(up.split())]; s.key(at+.5, note(lo)+12, .3, 7, .8); at += 9.6
    if rng.random() < .75: q = up.split()[rng.integers(3)]; s.key(at-4.2, note(q)+12, .3, 5, .9); s.key(at-3.1, note(q)+19, .24, 5, .9)
for k in range(46): t_ = 4+rng.random()*155; s.bell(t_, int(rng.choice([80, 83, 85, 87, 88, 92, 95])), .02, rng.uniform(-.8, .8)); (k % 3 == 0) and s.bell(t_+.42, 92, .012, .5)
s.save("music_caves", 7)
# ---------------------------------------------------------------- Верховный страж: барабаны и остинато, петля
b = 60/126; bars = 48; s = Song(b*4*bars+6)
prog = [("D2", "D3 A3 F4"), ("D2", "D3 Bb3 F4"), ("Bb1", "D3 F3 Bb3"), ("C2", "E3 G3 C4"), ("D2", "D3 A3 F4"), ("G1", "D3 G3 Bb3"), ("Bb1", "D3 F3 A3"), ("A1", "C#3 E3 A3")]
theme = "D4:2 F4:1 E4:1|D4:3 A3:1|Bb3:2 D4:1 F4:1|E4:3 C4:1|D4:1 A4:2 G4:1|F4:2 Bb4:2|A4:3 F4:1|E4:4".split("|")
for bar in range(bars):
    at = bar*4*b; lo, up = prog[bar % 8]; u = [note(q) for q in up.split()]; hot = 8 <= bar < 24 or 32 <= bar
    for k in range(8): s.key(at+k*b/2, note(lo)+(12 if k % 2 else 0), .5 if k % 4 == 0 else .36, .25, .15)
    if bar >= 4:
        for k, m_ in enumerate((0, 1, 2, 1, 0, 2, 1, 2)): s.key(at+k*b/2, u[m_]+12, .30 if hot else .22, .3, .25)
    for k, g in ((0, .55), (1.5, .3), (2, .42), (3.5, .3)) if hot else ((0, .45), (2.5, .28)): drum(s, at+k*b, g)
    if hot: [tick(s, at+k*b/2, .05 if k % 2 else .09, .3*(-1)**k) for k in range(8)]; [drum(s, at+k*b, .16, 190, 120, 14, .9) for k in (1, 3)]
    if bar % 2 == 0: [s.strings(at, m_, 8*b+1.5, .10 if hot else .07, 7) for m_ in [note(lo)+12]+u]
    if hot: seq(s, at, b, theme[bar % 8], .72, .8); at_ = at; [s.strings(at_+t_, m_, 2*b+.6, .09, 8) for t_, m_ in ((0, note(theme[bar % 8].split()[0].split(":")[0])),)]
    if bar % 8 == 7: [drum(s, at+(3+k/4)*b, .25+.06*k, 120, 60, 9, .5) for k in range(4)]
s.save("music_guardian", 2.6)
