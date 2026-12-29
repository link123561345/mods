"""5.0.0: новая музыка всех планет. У каждого мира свои инструменты: Марс - струны и виолончель, пещеры - пустые трубки,
луны - стеклянная гармоника, Венера - тяжёлый синтезатор, Меркурий - бегущие по кругу последовательности. Всё сочинено здесь."""
exec(open("tools/gen_mars_songs2.py").read().split("# ---------------------------------------------------------------- 4.")[0])
import json
from scipy.signal import lfilter
def note(q):
    k = N[q[0]]+12*(int(q[-1])+1); return k+q.count("#")-q[1:].count("b")
def res(x, r):
    at = np.arange(0, len(x)-2, r); i = at.astype(int); f = at-i; return x[i]*(1-f)+x[i+1]*f
def low(x, f, o=2): return sosfilt(butter(o, min(f, 20000), "low", fs=SR, output="sos"), x)
def high_(x, f): return sosfilt(butter(1, f, "high", fs=SR, output="sos"), x)
def two(x, pan): return x[:, None]*np.array([1-pan, 1+pan])
memo = {}
def pluck(m, hard=.5, ring=.996):
    """Щипок струны (Карплус - Стронг): шум бежит по кольцу и глохнет."""
    k = (m, round(hard, 1), ring)
    if k not in memo:
        f = hz(m); d = int(SR/f); n = int(4.5*SR); x = np.zeros(n); x[:d] = low(rng.standard_normal(d*3), 900+6500*hard)[d:d*2]; x[:d] -= x[:d].mean()
        a = np.zeros(d+2); a[0] = 1; a[d] = -ring*.5; a[d+1] = -ring*.5; y = res(lfilter([1], a, x), f/(SR/(d+.5)))
        y += low(y, 240, 1)*.5; y *= np.exp(-np.arange(len(y))/SR*.7); memo[k] = y/np.abs(y).max()
    return memo[k]
def harp(s, at, m, v=.4, pan=0., hold=3.5, ring=.996, send=.4):
    x = pluck(m, v, ring); x = x[:int(hold*SR)]; s.add(at+rng.normal(0, .006), two(x*env(len(x), .001, .5), pan), v*.34, send)
def bow(s, at, m, sec, v=.4, prev=None, pan=.1, bright=1., send=.45):
    """Виолончель: пила через резонансы корпуса, вибрато приходит не сразу, к ноте подъезжаем от прошлой."""
    n = int((sec+.35)*SR); t = np.arange(n)/SR; vib = np.clip((t-.35)/.8, 0, 1)*.0055*np.sin(2*np.pi*(5.1*t+.2*np.sin(t)))
    g = np.zeros(n) if prev is None else (prev-m)*np.exp(-t/.045); ph = 2*np.pi*np.cumsum(hz(m)*2**(g/12)*(1+vib))/SR
    x = sum(np.sin(k*ph+k*k)/k**1.15*np.exp(-(k*hz(m)/(2600*bright))**2) for k in range(1, 22)); x += rng.standard_normal(n)*.03
    b_ = sum(sosfilt(butter(1, [f*.8, f*1.25], "band", fs=SR, output="sos"), x)*q for f, q in ((240, .9), (420, .7), (950, .5), (2300, .3)))+low(x, 1500, 1)*.5
    sw = .72+.28*np.sin(np.pi*np.clip(t/max(sec, .1), 0, 1)); s.add(at, two(b_*env(n, .11, .34)*sw, pan), v*.13, send)
def choir(s, at, m, sec, v=.05, vow="oo"):
    n = int(sec*SR); t = np.arange(n)/SR; F = {"oo": ((330, 90, 1), (800, 120, .25), (2500, 300, .04)), "ah": ((680, 130, 1), (1150, 160, .6), (2700, 350, .12))}[vow]; out = np.zeros((n, 2))
    for q in range(5):
        jit = np.interp(t, np.arange(0, sec+1, .3), rng.normal(0, .0016, len(np.arange(0, sec+1, .3)))); ph = 2*np.pi*np.cumsum(hz(m)*(1+(q-2)*.0022+jit+.003*np.sin(2*np.pi*(4.6+.2*q)*t+q)))/SR; x = np.zeros(n)
        for k in range(1, int(min(26, 5200/hz(m)))+1): f = k*hz(m); x += np.sin(k*ph+q*k)*(sum(g*np.exp(-((f-c)/w)**2) for c, w, g in F)+.05/k)
        p = (q-2)/2.6; out += two(x, p)
    s.add(at, out*env(n, min(2.2, sec*.3), min(3, sec*.4))[:, None]/3, v, .8)
def glass(s, at, m, sec, v=.05, pan=0.):
    n = int(sec*SR); t = np.arange(n)/SR; f = hz(m); tr = 1+.14*np.sin(2*np.pi*(3.7+m % 5*.21)*t+m); x = (np.sin(2*np.pi*f*t)+.32*np.sin(2*np.pi*f*2.004*t)+.10*np.sin(2*np.pi*f*4.02*t)*np.exp(-t))*tr
    s.add(at, two(x*env(n, min(.35, sec*.25), sec*.55), pan), v, .95)
def tube(s, at, m, v=.3, pan=0., send=.6):
    """Удар по пустой каменной трубке: короткий тон и глухой стук."""
    n = int(1.6*SR); t = np.arange(n)/SR; f = hz(m); x = np.sin(2*np.pi*f*t)*np.exp(-t*(3.2+f/500))+.35*np.sin(2*np.pi*f*3.93*t)*np.exp(-t*14)+low(rng.standard_normal(n), 1400)*np.exp(-t*70)*.8
    s.add(at+rng.normal(0, .005), two(x*env(n, .001, .3), pan), v*.4, send)
def saw(s, at, m, sec, v=.1, cut=900, prev=None, pan=0., send=.3, sub=.5, att=.02):
    n = int((sec+.2)*SR); t = np.arange(n)/SR; g = np.zeros(n) if prev is None else (prev-m)*np.exp(-t/.07); out = np.zeros((n, 2))
    for q, de in enumerate((-.07, .0, .08)): ph = np.cumsum(hz(m)*2**((g+de)/12))/SR+q*.37; dt = hz(m)/SR; x = 2*(ph % 1)-1; out += two(x, (q-1)*.6+pan)
    o = np.sin(2*np.pi*np.cumsum(hz(m-12)*2**(g/12))/SR)*sub; env_ = env(n, att, .2)
    out = np.stack([low(out[:, c], cut, 2)*.45+low(out[:, c], cut*2.2, 2)*.25*np.exp(-t*3)+o for c in (0, 1)], 1); s.add(at, np.tanh(out*.9)*env_[:, None], v, send)
def hall(s, at, m, sec, v=.05): s.strings(at, m, sec, v, 4.5)
def swell(s, at, sec, v=.03, c=(500, 5000)):
    n = int(sec*SR); t = np.arange(n)/n; x = sosfilt(butter(1, c, "band", fs=SR, output="sos"), rng.standard_normal(n)); s.add(at, two(x*t**3*np.clip((1-t)/.02, 0, 1), rng.uniform(-.3, .3)), v, .8)
def lead(f, s, at, beat, text, **kw):
    """Одноголосная мелодия со скольжением; '.' - пауза."""
    prev = None
    for w in text.split():
        p, d = w.split(":"); d = float(d)
        if p == ".": prev = None
        else: m = note(p); f(s, at, m, d*beat, prev=prev, **kw); prev = m
        at += d*beat
old_save = Song.save
def save_(s, name, room=5.):
    """Самый низ приглушён: иначе на колонках гул забивает мелодию."""
    for a in (s.dry, s.wet): a -= .62*sosfilt(butter(1, 95, "low", fs=SR, output="sos"), a, axis=0)
    old_save(s, name, room)
Song.save = save_
ch = lambda q: [note(x) for x in q.split()]
def go(k): return len(sys.argv) < 3 or k in sys.argv[2:]

# ================================================================ Марс: «Красная дорога», ля минор
if go("mars_new_1"):
    b = 60/80; s = Song(b*4*56+11); s.air(.0014)
    A = [("A2", "E3 A3 B3 E4 C4"), ("F2", "C3 A3 C4 E4 G4"), ("C3", "G3 C4 D4 G4 E4"), ("G2", "D3 G3 B3 E4 D4")]
    B = [("F2", "C3 F3 A3 C4 E4"), ("G2", "D3 G3 A3 D4 B3"), ("E2", "B2 G3 B3 E4 D4"), ("A2", "E3 A3 C4 E4 B3"), ("D3", "A3 D4 F4 A4 E4"), ("F2", "C3 A3 C4 F4 G4"), ("E2", "B2 E3 A3 B3 E4"), ("E2", "B2 E3 G#3 B3 D4")]
    m1 = "E4:3 D4:1|C4:3 .:1|G4:2 E4:2|D4:4|E4:2 A4:2|G4:1.5 F4:.5 E4:2|D4:1 E4:1 G4:2|D4:3 .:1".split("|"); m2 = "A4:2 C5:2|B4:3 G4:1|G4:1 A4:1 B4:2|C5:2 A4:2|F4:2 A4:2|C5:1.5 D5:.5 E5:2|B4:4|D5:2 B4:1 G#4:1".split("|")
    for bar in range(56):
        at = bar*4*b; sec = bar//8; lo, up = (B if sec in (3, 5) else A*2)[bar % 8]; u = ch(up); full = sec in (3, 5); v = .30+.10*full-.08*(sec in (0, 6))
        harp(s, at, note(lo), v+.12, -.1, 4.5, .998)
        for k, q in enumerate((0, 1, 2, 3, 4, 3, 2)): harp(s, at+(k+1)*b/2, u[q], v+.05*(k % 2 == 1), -.35+.14*q)
        if sec >= 1 and bar % 2 == 0 and sec != 4: [hall(s, at, q, 8*b+3, .05+.03*full) for q in (note(lo), u[1], u[2])]
        if sec in (1, 2, 4): lead(bow, s, at, b, m1[bar % 8], v=.40)
        if full: lead(bow, s, at, b, m2[bar % 8], v=.50, bright=1.25); [hall(s, at, q+12, 4*b+1.5, .035) for q in u[2:4]]; drum(s, at, .24, 62, 34, 5, .1); drum(s, at+2.5*b, .12, 66, 36, 6, .1)
        if sec == 2: lead(bow, s, at, b, "C4:4|A3:4|C4:2 G3:2|B3:4|C4:4|C4:2 A3:2|B3:4|B3:3 .:1".split("|")[bar % 8], v=.22, pan=-.35)
        if sec in (0, 6) and bar % 4 == 3: s.key(at+2*b, note("E5"), .28, 3); s.key(at+3*b, note("B5"), .22, 3)
        if sec == 5: seq(s, at, b, ("E5:1 C5:1 A4:2" if bar % 2 else "A5:1.5 G5:.5 E5:2"), .24, 3)
        if bar in (23, 39): swell(s, at, 4*b, .03)
    s.save("mars_new_1", 6.)
# ================================================================ Марс: «Пыль в луче», ре мажор, вальс
if go("mars_new_2"):
    b = 60/88; s = Song(b*3*72+11); s.air(.0016)
    P = [("D2", "A3 D4 F#4"), ("B1", "F#3 B3 D4"), ("G2", "G3 B3 D4"), ("G2", "Bb3 D4 G4"), ("D2", "A3 D4 F#4"), ("F#2", "A3 C#4 F#4"), ("G2", "B3 D4 F#4"), ("A1", "G3 C#4 E4")]
    m1 = "F#5:2 E5:1|D5:2 A4:1|B4:3|Bb4:2 G4:1|A4:2 D5:1|C#5:2 A4:1|B4:1 D5:1 F#5:1|E5:3".split("|"); m2 = "A5:2 F#5:1|B5:2 F#5:1|G5:1 A5:1 B5:1|Bb5:2 G5:1|F#5:2 A5:1|C#6:2 A5:1|B5:1 A5:1 F#5:1|G5:1 E5:1 C#5:1".split("|")
    for bar in range(72):
        at = bar*3*b*(1); sec = bar//8; lo, up = P[bar % 8]; u = ch(up); full = sec in (4, 5, 7); soft = sec in (0, 8)
        s.key(at, note(lo), .30+.08*full, 4); [s.key(at+(1+k)*b+j*.012, q, .16+.05*full, 2.2) for k in (0, 1) for j, q in enumerate(u)]
        if sec >= 1 and not soft: seq(s, at, b, (m2 if sec in (3, 5, 7) else m1)[bar % 8], .44+.06*full, 2.8)
        if bar % 2 == 0: [glass(s, at+k*.35, q+12, 6*b, .018+.006*full, (-1)**k*.5) for k, q in enumerate(u)]
        if sec in (2, 3) or full: [hall(s, at, q, 3*b+2, .035+.025*full) for q in (note(lo)+12, u[1], u[2])]
        if full: lead(bow, s, at, b, "F#3:3|D4:3|B3:2 D4:1|D4:2 Bb3:1|A3:3|C#4:2 F#4:1|G4:3|E4:2 C#4:1".split("|")[bar % 8], v=.36, pan=-.3)
        if sec == 6: [glass(s, at+k*b, note(q), 3*b, .035, (-1)**k*.6) for k, q in enumerate(("F#5 A5 D6", "D5 F#5 B5", "B4 D5 G5", "Bb4 D5 G5", "A4 D5 F#5", "A4 C#5 F#5", "B4 F#5 B5", "G4 C#5 E5")[bar % 8].split())]
        if soft and bar % 4 == 2: s.bell(at+b, note("A5"), .04, .4)
    s.save("mars_new_2", 6.5)
# ================================================================ Марс: «Долина Маринера», ми дорийский - широкая и медленная
if go("mars_new_3"):
    b = 60/62; s = Song(b*4*44+12); s.air(.0020)
    P = [("E2", "B2 E3 G3 B3"), ("A2", "C#3 E3 A3 C#4"), ("G2", "B2 D3 G3 B3"), ("D2", "A2 D3 F#3 A3")]; Q = [("C2", "G2 E3 G3 C4"), ("D2", "A2 F#3 A3 D4"), ("E2", "B2 G3 B3 E4"), ("E2", "B2 G3 B3 E4")]
    m1 = "B3:3 C#4:1|E4:3 C#4:1|D4:2 B3:2|A3:4|B3:2 E4:2|E4:1 F#4:1 A4:2|G4:2 D4:2|F#4:4".split("|"); m2 = "G4:2 E4:2|F#4:2 A4:2|B4:4|B4:2 G4:1 F#4:1|C5:3 B4:1|A4:2 D5:2|E5:4|E5:3 .:1".split("|")
    for bar in range(44):
        at = bar*4*b; sec = bar//8 if bar < 40 else 5; big = sec in (3, 4); lo, up = (Q if sec in (2, 4) else P)[bar % 4]; u = ch(up)
        s.key(at, note(lo), .40+.1*big, 7); s.key(at, note(lo)-12 if note(lo) > 35 else note(lo), .24, 7)
        [hall(s, at, q, 4*b+2.5, .055+.03*big) for q in [note(lo)+12]+u[1:3]]
        if sec >= 1: [choir(s, at, q+12, 4*b+2, .020+.018*big, "ah" if big else "oo") for q in u[1:]]
        if 4 <= bar < 40 and sec != 2: lead(bow, s, at, b, (m2 if sec == 4 else m1)[bar % 8], v=.44+.10*big, bright=1.+.3*big)
        if sec == 2: [harp(s, at+k*b/2, u[q]+12, .30, (-1)**k*.35) for k, q in enumerate((0, 2, 1, 3, 2, 3, 1, 2))]; lead(bow, s, at, b, ("E4:4", "F#4:4", "G4:4", "B4:2 G4:2")[bar % 4], v=.30, pan=-.25)
        if big: [drum(s, at+q*b, g_, 58, 30, 3.6, .12) for q, g_ in ((0, .5), (1.5, .2), (2, .32), (3.5, .18))]; [harp(s, at+k*b/2, u[(0, 1, 2, 3, 2, 1, 2, 3)[k]]+12, .32, (-1)**k*.4, 2) for k in range(8)]
        elif bar % 4 == 0 and bar > 3: drum(s, at, .28, 54, 28, 3, .1)
        if bar in (23, 31): swell(s, at, 4*b, .05)
        if sec in (0, 5) and bar % 2 == 1: s.bell(at+2*b, note("B4" if bar % 4 == 1 else "E5"), .04, .3)
    s.save("mars_new_3", 7.5)
# ================================================================ пещеры: «Голос трубок», фа-диез минор
if go("caves_new"):
    b = 60/96; s = Song(b*4*68+12); s.air(.0030)
    P = [("F#2", "F#3 C#4 E4 A4"), ("F#2", "F#3 C#4 D4 A4"), ("D2", "F#3 A3 D4 E4"), ("E2", "G#3 B3 E4 F#4")]; pat = (0, 2, 1, 3, 2, 1, 3, 0)
    for bar in range(68):
        at = bar*4*b; lo, up = P[bar//2 % 4]; u = ch(up); den = np.clip((bar-4)/20, 0, 1)*np.clip((66-bar)/14, 0, 1)
        if bar % 2 == 0: saw(s, at, note(lo)-12, 8*b, .10, 160, send=.4, sub=1, att=1.4); [choir(s, at, q, 8*b+2, .030*(.4+den)) for q in u[:2]]
        for k in range(8):
            if rng.random() < .22+.68*den or k == 0:
                q = u[pat[k]]+(12 if (bar+k) % 5 == 0 and den > .5 else 0); p = (-1)**k*.45; g_ = .30+.14*(k == 0); tube(s, at+k*b/2, q, g_, p); [tube(s, at+k*b/2+e*.75*b, q, g_*.42**e, -p*(-1)**e, .8) for e in (1, 2)]
        if bar % 7 == 3: [glass(s, at+rng.uniform(0, 3)*b, note(q), 3.5, .035, rng.uniform(-.7, .7)) for q in ("C#6", "A5")]
        if 16 <= bar < 60 and bar % 4 < 3: lead(bow, s, at, b, "C#4:4|D4:2 C#4:2|A3:4|.:4|E4:3 C#4:1|D4:4|F#4:2 E4:2|.:4".split("|")[bar % 8], v=.26, bright=.7, send=.8)
        if bar % 8 == 0 and bar: drum(s, at, .30, 46, 26, 2.4, .05)
    s.save("caves_new", 9.)
# ================================================================ Фобос и Деймос: «Две луны», до лидийский, пять четвертей
if go("moons_new"):
    b = 60/72; s = Song(b*5*40+12); s.air(.0008)
    P = [("C2", "G3 E4 B4 F#5"), ("D2", "A3 F#4 C5 E5"), ("A1", "G3 E4 B4 C5"), ("E2", "B3 G4 D5 F#5"), ("C2", "G3 D4 B4 E5"), ("F#2", "A3 E4 C5 E5"), ("G2", "B3 F#4 A4 D5"), ("B1", "A3 F#4 B4 D#5")]
    m1 = "B5:2 F#5:3|E5:2 C5:1 D5:2|E5:3 B4:2|D5:2 G5:3|F#5:2 E5:1 B4:2|C5:3 E5:2|D5:2 A5:1 F#5:2|D#5:5".split("|")
    for bar in range(40):
        at = bar*5*b; lo, up = P[bar % 8]; u = ch(up); mid = 12 <= bar < 32
        if bar % 1 == 0: s.key(at, note(lo)+12, .26, 7)
        saw(s, at, note(lo), 5*b, .055, 220, send=.5, sub=1, att=1.2)
        for k, q in enumerate((0, 1, 2, 3, 2) if bar % 2 else (0, 2, 1, 3, 1)): glass(s, at+k*b, u[q], 3.4, .055 if mid else .042, (-1)**k*.55)
        if mid: [glass(s, at+(k+.5)*b, u[(3, 1, 2, 0, 3)[k]]+12, 1.8, .016, (-1)**k*-.7) for k in range(5)]
        if 4 <= bar < 36 and (bar//4) % 2: seq(s, at, b, m1[bar % 8], .34, 4)
        if bar % 2 == 0 and bar >= 8: [choir(s, at, q, 10*b, .022+.012*mid) for q in u[:2]]
        if mid and bar % 4 == 0: [hall(s, at, q, 10*b, .035) for q in u[1:3]]
    s.save("moons_new", 10.)
# ================================================================ Венера: «Свинцовое небо», до фригийский
if go("venus_new_1"):
    b = 60/66; s = Song(b*4*48+11); s.air(.0034)
    P = [("C2", "G3 C4 Eb4"), ("C2", "G3 C4 Eb4"), ("Db2", "Ab3 Db4 F4"), ("Bb1", "F3 Bb3 Db4"), ("C2", "G3 C4 Eb4"), ("Ab1", "Ab3 C4 Eb4"), ("Db2", "F3 Ab3 Db4"), ("G1", "G3 B3 Db4")]
    m1 = "G4:3 Ab4:.5 G4:.5|Eb4:2 C4:2|F4:3 Eb4:1|Db4:3 .:1|G4:2 C5:2|Eb5:1.5 Db5:.5 C5:2|Ab4:2 F4:2|G4:3 .:1".split("|")
    for bar in range(48):
        at = bar*4*b; sec = bar//8; lo, up = P[bar % 8]; u = ch(up); hot = sec in (2, 4); r = note(lo)
        if sec == 3 and bar < 28: [hall(s, at, q, 4*b+2, .05) for q in u]
        else:
            for k in range(8): saw(s, at+k*b/2, r+(12 if k in (3, 6) else 0), b*.42, .16+.05*hot, 260+520*hot*(.5+.5*np.sin((bar*8+k)*.21))+140*(k % 4 == 0), send=.12)
        if bar % 2 == 0: [saw(s, at, q, 8*b, .022+.008*hot, 700+500*hot, send=.7, sub=.1, att=2.) for q in u]
        if sec in (1, 2, 4): lead(saw, s, at, b, m1[bar % 8], v=.085, cut=1500+900*hot, send=.65, sub=.15, att=.05)
        if sec == 3 or sec == 5: seq(s, at, b, line_ if (line_ := ("G5:1 .:1 Eb5:2", "C5:3 .:1", "F5:1 .:1 Db5:2", ".:2 Bb4:2")[bar % 4]) else "", .30, 4)
        if sec >= 1 and sec != 3 and sec != 5: [drum(s, at+q*b, g_, 56, 27, 3.4, .22) for q, g_ in ((0, .55), (2.75, .24), (3, .30))]; hit = .05+.03*hot; [tick(s, at+q*b, .025, (-1)**int(q*2)*.5) for q in (1, 1.5, 3.5)]
        if hot and bar % 2: drum(s, at+2*b, .30, 180, 120, 9, .6)
        if bar in (15, 31): swell(s, at, 4*b, .07, (200, 3000))
    s.save("venus_new_1", 6.)
# ================================================================ Венера: «Складчатая земля», соль минор, шесть восьмых
if go("venus_new_2"):
    b = 60/168; s = Song(b*6*84+11); s.air(.0024)
    P = [("G1", "D3 G3 Bb3 D4"), ("G1", "D3 G3 A3 D4"), ("Eb2", "Bb2 G3 Bb3 Eb4"), ("C2", "C3 G3 C4 Eb4"), ("G1", "D3 G3 Bb3 D4"), ("Bb1", "D3 F3 Bb3 D4"), ("C2", "Eb3 G3 A3 C4"), ("D2", "D3 F#3 A3 C4")]
    m1 = "D4:6|A3:3 Bb3:3|G3:6|G3:3 Eb4:3|D4:4 F4:2|D4:3 Bb3:3|A3:3 C4:3|D4:6".split("|"); m2 = "G4:3 A4:3|Bb4:4 A4:2|G4:3 Eb4:3|C5:4 Bb4:2|A4:2 Bb4:1 D5:3|F5:4 D5:2|Eb5:3 C5:3|D5:3 F#4:3".split("|")
    for bar in range(84):
        at = bar*6*b; sec = bar//12; lo, up = P[bar % 8]; u = ch(up); g_ = (.5, .7, .8, 1., .55, 1.1, .5)[sec]; big = sec in (3, 5)
        for k, q in enumerate((0, 2, 1, 3, 1, 2)): harp(s, at+k*b, u[q], (.28+.10*(k in (0, 3)))*g_+.06, -.4+.16*q, 1.6, .992, .3)
        [bow(s, at+k*b, note(lo)+12, b*(1.5 if k == 0 else .8), .34*g_, None, -.25, .8, .2) for k in (0, 3, 5)]
        s.key(at, note(lo), .30*g_+.1, 3)
        if sec >= 1 and sec != 4: lead(bow, s, at, b, (m2 if big else m1)[bar % 8], v=.36+.14*big, bright=1.+.35*big, pan=.2)
        if bar % 2 == 0 and sec in (2, 3, 4, 5): [choir(s, at, q+(12 if big else 0), 12*b+1.5, .026+.014*big, "ah" if big else "oo") for q in u[1:]]
        if big: [hall(s, at, q+12, 6*b+1.2, .055) for q in u[1:]]; [drum(s, at+q*b, v_, 60, 30, 4, .16) for q, v_ in ((0, .46), (3, .26), (5, .18))]
        elif sec == 2: drum(s, at, .28, 56, 30, 4, .1)
        if sec == 4 and bar % 2: s.key(at+2*b, u[3]+12, .30, 3); s.key(at+4*b, u[2]+12, .26, 3)
        if bar in (35, 59): swell(s, at, 6*b, .05)
    s.save("venus_new_2", 6.)
# ================================================================ Меркурий: «Железное сердце», си минор, бег по кругу
if go("mercury_new"):
    b = 60/112; s = Song(b*4*92+12); s.air(.0010)
    P = [("B1", "B3 D4 F#4 A4 B4"), ("G1", "B3 D4 F#4 G4 B4"), ("E2", "B3 E4 G4 A4 B4"), ("F#1", "A#3 C#4 E4 F#4 A#4")]; pat = (0, 2, 4, 1, 3, 2, 4, 3); al_ = (0, 3, 1, 4, 2, 0, 3, 1)
    m1 = "F#4:6 E4:2|D4:4 B3:4|G4:6 F#4:2|E4:4 C#4:4|F#4:4 B4:4|D5:6 C#5:2|B4:4 G4:4|A#4:6 .:2".split("|")
    for bar in range(92):
        at = bar*4*b; lo, up = P[bar//4 % 4]; u = ch(up); up_ = np.clip(bar/40, 0, 1)*np.clip((92-bar)/16, 0, 1); full = 48 <= bar < 76; quiet = 40 <= bar < 48
        if not quiet:
            for k in range(8): p = (-1)**k*.5; saw(s, at+k*b/2, u[(pat if bar//4 % 2 == 0 else al_)[k]], b*.30, .040+.035*up_, 500+2300*up_*(.6+.4*np.sin((bar*8+k)*.098)), pan=p*.6, send=.55, sub=.0, att=.004)
        if full: [saw(s, at+(k+.5)*b/2, u[pat[(k+3) % 8]]+12, b*.18, .022, 2600, pan=(-1)**k*-.6, send=.7, sub=0, att=.004) for k in range(8)]
        if bar % 4 == 0: saw(s, at, note(lo), 16*b, .13, 200, send=.3, sub=1, att=1.5); [hall(s, at, q, 16*b+3, .032+.030*up_) for q in (note(lo)+24, u[1], u[2])]
        if full: [drum(s, at+q*b, g_, 54, 32, 6, .06) for q, g_ in ((0, .40), (2, .30))]; [tick(s, at+(q+.5)*b, .02, (-1)**q*.5) for q in range(4)]
        if (16 <= bar < 32 or 48 <= bar < 80) and bar % 2 == 0: lead(bow, s, at, b, m1[bar//2 % 8], v=.34+.12*full, bright=1.1, send=.6)
        if quiet and bar % 2 == 0: s.key(at, note("B3"), .34, 6); s.key(at+2*b, note("F#5"), .30, 5); s.key(at+5*b, note("D5" if bar % 4 else "E5"), .28, 5)
        if quiet or bar >= 80: [choir(s, at, q, 4*b+2, .022) for q in u[1:3]]
        if bar % 8 == 7: s.bell(at+2*b, note("F#5"), .045, .5); s.bell(at+3*b, note("B5"), .035, -.5)
        if bar in (15, 47): swell(s, at, 4*b, .05)
    s.save("mercury_new", 7.)
# --- старые дневные пьесы планет уступают место новым
P_ = "src/main/resources/assets/pocketsun/sounds.json"; j = json.load(open(P_)); st = lambda *n: {"sounds": [{"name": "pocketsun:"+x, "stream": True, "volume": .85} for x in n]}
j["music_mars"] = st("mars_new_1", "mars_new_2", "mars_new_3"); j["music_caves"] = st("caves_new"); j["music_moons"] = st("moons_new"); j["music_venus"] = st("venus_new_1", "venus_new_2"); j["music_mercury"] = st("music_mercury", "mercury_new")
json.dump(j, open(P_, "w"), indent=1, ensure_ascii=False); print("worlds audio ok")
