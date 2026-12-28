"""Три спокойные пьесы для Марса: фортепиано, мягкие струнные и стеклянные колокольчики. Собственная композиция.
Сэмплы рояля: Salamander Grand Piano, Alexander Holm, CC-BY 3.0 (папка с C4.mp3 и т.д. - первый аргумент)."""
import sys, numpy as np, soundfile as sf
from scipy.signal import resample_poly, butter, sosfilt, fftconvolve
SR = 44100; DIR = sys.argv[1]; OUT = "src/main/resources/assets/pocketsun/sounds/"
rng = np.random.default_rng(5); hz = lambda m: 440*2**((m-69)/12)
KEYS = {n: k for n, k in (("C", 0), ("Ds", 3), ("Fs", 6), ("A", 9))}
RAW = {12*(o+1)+k: sf.read(f"{DIR}/{n}{o}.mp3")[0] for n, k in KEYS.items() for o in range(1, 7)}
N = {"C": 0, "D": 2, "E": 4, "F": 5, "G": 7, "A": 9, "B": 11}
def note(s):
    m = N[s[0]]+12*(int(s[-1])+1); return m+s.count("#")-s[1:].count("b")
cache = {}
def piano(m, vel):
    key = (m, round(vel, 1))
    if key not in cache:
        b = min(RAW, key=lambda r: abs(r-m)); x = RAW[b]; r = 2**((m-b)/12)
        at = np.arange(0, len(x)-2, r); i = at.astype(int); f = (at-i)[:, None]; x = x[i]*(1-f)+x[i+1]*f
        # войлок: чем тише нота, тем глуше
        x = sosfilt(butter(2, 700+2600*vel+hz(m)*1.2, "low", fs=SR, output="sos"), x, axis=0); cache[key] = x/np.abs(x).max()
    return cache[key]
def env(n, a, r):
    e = np.ones(n); a, r = min(n//2, int(a*SR)), min(n//2, int(r*SR)); e[:a] = np.sin(np.linspace(0, np.pi/2, a))**2; e[-r:] *= np.cos(np.linspace(0, np.pi/2, r))**2; return e
class Song:
    def __init__(s, sec): s.dry = np.zeros((int(sec*SR), 2)); s.wet = np.zeros_like(s.dry)
    def add(s, at, x, g, send):
        a = max(0, int(at*SR)); n = min(len(x), len(s.dry)-a)
        if n > 0: s.dry[a:a+n] += x[:n]*g; s.wet[a:a+n] += x[:n]*g*send
    def key(s, at, m, vel=.5, hold=4., send=.35):
        x = piano(m, vel); n = min(len(x), int((hold+1.6)*SR)); x = x[:n]*env(n, .002, 1.6)[:, None]
        pan = (m-62)/60; s.add(at+rng.normal(0, .008), x*np.array([1-pan*.6, 1+pan*.6]), vel*.55, send)
    def strings(s, at, m, sec, g=.05, bright=5):
        t = np.arange(int(sec*SR))/SR; out = np.zeros((len(t), 2))
        for v in range(6):
            ph = 2*np.pi*hz(m)*(1+(v-2.5)*.0016)*t+rng.random()*6+.6*np.sin(2*np.pi*(.11+.03*v)*t)
            x = sum(np.sin(k*ph)/k**1.7*np.exp(-(k/bright)**2) for k in range(1, 9)); p = (v-2.5)/3; out += x[:, None]*np.array([1-p, 1+p])
        s.add(at, out*env(len(t), min(3, sec*.35), min(4, sec*.4))[:, None]/6, g, .7)
    def bell(s, at, m, g=.05, pan=0.):
        t = np.arange(int(5*SR))/SR; f = hz(m); x = sum(a*np.sin(2*np.pi*f*r*t)*np.exp(-t*d) for r, a, d in ((1, 1, 1.1), (3.01, .22, 2.6), (5.4, .08, 5)))*env(len(t), .003, 1)
        s.add(at, x[:, None]*np.array([1-pan, 1+pan]), g, .9)
    def air(s, g):
        n = len(s.dry); x = np.stack([sosfilt(butter(2, [180, 900], "band", fs=SR, output="sos"), rng.standard_normal(n)) for _ in "lr"], 1); t = np.arange(n)/SR; s.dry += x*(g*(1+.6*np.sin(2*np.pi*t/23)))[:, None]
    def save(s, name, room=5.):
        n = int(room*SR); t = np.arange(n)/SR; ir = np.stack([sosfilt(butter(1, 3200, "low", fs=SR, output="sos"), rng.standard_normal(n))*np.exp(-t*6.9/room)*np.clip(t/.03, 0, 1) for _ in "lr"], 1); ir /= np.sqrt((ir**2).sum(0))
        x = s.dry+np.stack([fftconvolve(s.wet[:, c], ir[:, c])[:len(s.wet)] for c in (0, 1)], 1)*.9
        # лёгкое плавание ленты
        n = len(x); t = np.arange(n); at = np.clip(t+SR*(.0009*np.sin(2*np.pi*.55*t/SR)+.0004*np.sin(2*np.pi*3.1*t/SR)), 0, n-2); i = at.astype(int); f = (at-i)[:, None]; x = x[i]*(1-f)+x[i+1]*f
        x = sosfilt(butter(1, 9000, "low", fs=SR, output="sos"), x, axis=0); x = np.tanh(x/np.abs(x).max()*1.25); x = x/np.abs(x).max()*.72*env(n, .3, 7)[:, None]
        with sf.SoundFile(OUT+name+".ogg", "w", 32000, 2, format="OGG", subtype="VORBIS", compression_level=.62) as f_:
            y = resample_poly(x, 320, 441, axis=0)
            for k in range(0, len(y), 8192): f_.write(y[k:k+8192])
        print(name, round(n/SR), "s", "rms", round(float(np.sqrt((x**2).mean())), 3))
def seq(s, at, beat, text, vel=.5, hold=2.5, bell=False):
    """'D5:2 .:1 A4/F4:1' - ноты и длительность в долях."""
    for w in text.split():
        p, d = w.split(":"); d = float(d)
        if p != ".":
            for q in p.split("/"):
                (s.bell(at, note(q), .035, rng.uniform(-.5, .5)) if bell else s.key(at, note(q), vel*rng.uniform(.88, 1.08), max(hold, d*beat)))
        at += d*beat
    return at

# ---------------------------------------------------------------- 1. "Красная пыль": медленное арпеджио и простая мелодия
b = 60/66; s = Song(b*4*40+9); s.air(.0025)
prog = [("G2", "D3 F#3 B3 A3"), ("F#2", "D3 A3 D4 E4"), ("B2", "F#3 A3 D4 C#4"), ("E2", "B2 G3 D4 F#4"), ("G2", "D3 B3 D4 A3"), ("A2", "E3 A3 D4 E4"), ("D2", "A2 F#3 A3 E4"), ("D2", "A2 E3 A3 F#3")]
mel = {8: "F#5:3 E5:1", 9: "D5:2 A4:2", 10: "C#5:3 D5:1", 11: "B4:4", 12: "A4:1 B4:1 D5:2", 13: "E5:3 .:1", 14: "F#5:1.5 E5:.5 D5:2", 15: ".:4",
       16: "A5:3 F#5:1", 17: "E5:2 D5:2", 18: "C#5:1 D5:1 F#5:2", 19: "E5:3 B4:1", 20: "D5:2 B4:1 A4:1", 21: "E5:4", 22: "D5:4", 23: ".:2 A4:1 B4:1",
       28: "D5/F#5:3 E5:1", 29: "D5/A5:4", 30: "C#5/F#5:2 E5:1 D5:1", 31: "B4/E5:4", 32: "D5:1 B4:1 A4:2", 33: "B4:1 D5:1 E5:2", 34: "F#5:4", 35: ".:4", 36: "D5:4", 37: "A4:4", 38: "F#4/A4/E5:8"}
for bar in range(40):
    at = bar*4*b; lo, up = prog[bar % 8]; soft = .30 if bar < 4 or bar > 35 else .36
    if 24 <= bar < 28:
        s.key(at, note(lo), .3, 6); s.key(at+b, note(up.split()[2]), .28, 5)
    elif bar < 38:
        s.key(at, note(lo), soft+.06, 5)
        for k, q in enumerate(up.split()): s.key(at+(k+.5 if bar % 2 else k)*b+(b if k == 3 and bar % 4 == 3 else 0)*.5, note(q), soft, 3.4)
    if bar in mel: seq(s, at, b, mel[bar], .52, 3.5)
    if bar >= 6 and bar % 2 == 0 and bar < 38:
        for q in up.split()[:3]: s.strings(at, note(q)+(12 if bar >= 16 and q == up.split()[1] else 0), 8*b+4, .05 if bar < 16 else .075)
    if bar in (15, 24, 25, 26, 27, 35): seq(s, at, b, {0: "A6:1 F#6:1 E6:2", 1: "D6:2 E6:2"}[bar % 2], bell=True)
s.save("mars_song_1")

# ---------------------------------------------------------------- 2. "Две луны": неторопливый вальс, две мелодии догоняют друг друга
b = 60/84; s = Song(b*3*64+9); s.air(.002)
prog = ["F2 C4 E4", "F2 A3 E4", "A2 C4 G4", "A2 E3 G4", "Bb2 D4 F4", "Bb2 A3 D4", "C3 G3 D4", "C3 Bb3 E4", "D3 F3 C4", "D3 A3 E4", "Bb2 F3 D4", "Bb2 G3 C4", "G2 D4 F4", "G2 Bb3 A3", "C3 G3 F4", "C3 G3 E4"]
one = "A4:2 C5:1 E5:3 D5:2 C5:1 G4:3 F4:1 A4:1 D5:1 C5:2 A4:1 Bb4:2 A4:1 G4:3 A4:2 F4:1 E5:3 D5:2 F5:1 C5:3 Bb4:1 A4:1 G4:1 A4:2 D5:1 C5:3 .:3"
two = "C6:3 B5:3 G5:2 E5:1 G5:3 F5:2 D5:1 A5:3 G5:2 F5:1 E5:3 F5:2 A5:1 E5:3 D5:1 F5:1 Bb5:1 A5:3 G5:2 D5:1 F5:3 E5:3 C5:3"
for bar in range(62):
    at = bar*3*b; l, m, h = prog[bar % 16].split(); sec = bar//16; v = (.32, .36, .3, .36)[sec]
    s.key(at, note(l), v+.04, 3.2)
    if sec != 2 or bar % 2 == 0:
        s.key(at+b, note(m), v-.06, 2.2); s.key(at+2*b, note(h), v-.05, 2.2)
    if bar % 2 == 0 and bar >= 8:
        for q in (m, h): s.strings(at, note(q), 6*b+4, .045 if sec != 2 else .08)
        if sec == 2: s.strings(at, note(l)+12, 6*b+4, .07)
seq(s, 16*3*b*0+0, b, one, .46, 2.6)
seq(s, 16*3*b, b, one, .46, 2.6); seq(s, 16*3*b, b, two, .34, 2.4)
seq(s, 32*3*b, b, two, bell=True)
seq(s, 48*3*b, b, " ".join(one.split()[:26]), .5, 3); seq(s, 49*3*b, b, " ".join(two.split()[:18]), bell=True)
s.key(62*3*b, note("F2"), .34, 7); [s.key(62*3*b+k*.09, note(q), .3, 7) for k, q in enumerate(("C4", "E4", "A4", "C5"))]
s.save("mars_song_2")

# ---------------------------------------------------------------- 3. "Берег без моря": долгие струнные и редкие капли рояля
bars = 26; L = 6.4; s = Song(bars*L+12); s.air(.004)
prog = [("E2", "B3 E4 G4"), ("C2", "B3 E4 G4"), ("G2", "B3 D4 A4"), ("D2", "A3 E4 F#4"), ("A2", "B3 C4 G4"), ("C2", "G3 D4 E4"), ("B1", "A3 D4 F#4"), ("B1", "A3 D#4 F#4")]
drops = ["B4:2 E5:1 G5:3", ".:2 F#5:1 E5:3", "D5:3 B4:1 A4:2", ".:1 A4:1 E5:4", "G5:2 E5:1 C5:3", "D5:1 E5:1 G4:4", "F#5:3 D5:3", "D#5:2 B4:4"]
for bar in range(bars):
    at = bar*L; lo, up = prog[bar % 8]
    if bar > 23: lo, up = "E2", "B3 E4 G#4" if bar == 25 else "A3 E4 F#4"
    full = min(1, .45+bar*.05) if bar < 20 else .7
    for q in up.split(): s.strings(at, note(q), L+5, .085*full)
    s.strings(at, note(lo)+12, L+5, .1*full, 3)
    if bar % 2 == 0 or 8 <= bar < 20: s.key(at+.02, note(lo), .4, 7); s.key(at+L/2, note(lo)+12, .22, 5)
    if 2 <= bar < 24 and bar not in (8, 16): seq(s, at, L/6, drops[bar % 8], .44 if bar < 10 else .54, 5)
    if 10 <= bar < 20: [s.key(at+L/8*k+.02, note(up.split()[(0, 1, 2, 1, 2, 1, 0, 1)[k]]), .24, 2.6) for k in range(8)]
    if bar in (0, 1, 8, 16, 22, 23, 24): seq(s, at+1, L/6, "E6:2 B5:1 G6:3" if bar % 2 == 0 else "F#6:3 B5:2", bell=True)
s.key(25*L, note("E4"), .3, 8); s.key(25*L+.12, note("B4"), .3, 8); s.key(25*L+.3, note("G#5"), .34, 8)
s.save("mars_song_3", 6.5)
