"""Синтез музики та звуків мода (власна композиція). Запуск з кореня проєкту."""
import numpy as np, soundfile as sf

SR = 32000
OUT = "src/main/resources/assets/pocketsun/sounds/"
rng = np.random.default_rng(7)

def t_(sec): return np.arange(int(sec * SR)) / SR
def hz(midi): return 440.0 * 2 ** ((midi - 69) / 12)

def env(n, a, r):
    e = np.ones(n)
    a, r = min(int(a * SR), n), min(int(r * SR), n)
    if a: e[:a] *= np.linspace(0, 1, a)
    if r: e[-r:] *= np.linspace(1, 0, r)
    return e

def organ(midi, sec, a=0.6, r=1.0):
    t = t_(sec); f = hz(midi); out = 0
    for k, amp in ((1, 1.0), (2, 0.55), (3, 0.28), (4, 0.2), (6, 0.08), (8, 0.06)):
        out = out + amp * (np.sin(2*np.pi*f*k*t) + np.sin(2*np.pi*f*k*1.003*t + 1))
    return out * env(len(t), a, r) / 4

def add(buf, at, sig, gain=1.0):
    i = int(at * SR)
    n = min(len(sig), len(buf) - i)
    if n > 0: buf[i:i+n] += sig[:n] * gain

def noise(sec, smooth):
    x = rng.standard_normal(int(sec * SR))
    k = np.ones(smooth) / smooth
    return np.convolve(x, k, "same") * np.sqrt(smooth)

def tick(high):
    t = t_(0.09)
    return (np.sin(2*np.pi*(2100 if high else 1500)*t) + 0.4*noise(0.09, 2)) * np.exp(-t*70)

def boom(sec, f=48):
    t = t_(sec)
    sweep = np.sin(2*np.pi*(f*t + 40*(1-np.exp(-t*6))/6))
    return (sweep + 0.7*noise(sec, 40)*np.exp(-t*2)) * np.exp(-t*(3.0/sec*1.6)) * env(len(t), 0.005, 0.2)

def reverb(x, wet=0.35):
    out = x.copy()
    for d, g in ((0.071, 0.5), (0.113, 0.42), (0.191, 0.33), (0.293, 0.26), (0.449, 0.18)):
        n = int(d * SR)
        out[n:] += wet * g * x[:-n]
    return out

def save(name, x, peak=0.85):
    x = x / (np.max(np.abs(x)) + 1e-9) * peak
    x = x.astype("float32")
    with sf.SoundFile(OUT + name + ".ogg", "w", SR, 1, format="OGG", subtype="VORBIS") as f:
        for i in range(0, len(x), 4096): f.write(x[i:i+4096])
    print(name, round(len(x)/SR, 1), "s")

# Ре-мінор: Dm - B♭ - F - C, потім напруга на Gm - A
CHORDS = [(38, 62, 65, 69), (34, 62, 65, 70), (41, 60, 65, 69), (36, 60, 64, 67),
          (38, 62, 65, 69), (34, 58, 65, 70), (43, 58, 62, 67), (45, 57, 61, 64)]

for stage, peak in enumerate((0.42, 0.55, 0.68, 0.85)):
    length = 36 if stage == 3 else 47
    buf = np.zeros(length * SR)
    bar = 45 / 8
    for i in range(9):
        ch = CHORDS[i % 8]; at = i * bar
        if at >= length: break
        add(buf, at, organ(ch[0], bar + 1.2), 0.9)
        for n in ch[1:]: add(buf, at, organ(n, bar + 1.2, a=1.4 - stage*0.25), 0.35 + stage*0.08)
        if stage >= 2:
            for n in ch[1:]: add(buf, at, organ(n + 12, bar + 1.0), 0.15 * (stage - 1))
        if stage >= 1:
            step = (0.5, 0.375, 0.25)[min(stage - 1, 2)]
            notes = (ch[1] + 12, ch[2] + 12, ch[3] + 12, ch[2] + 12)
            for j in range(int(bar / step)):
                add(buf, at + j*step, organ(notes[j % 4], step*1.6, a=0.02, r=step), 0.16 + stage*0.05)
    # годинник: щосекунди, на останньому етапі вдвічі частіше
    step = 0.5 if stage == 3 else 1.0
    for j in range(int(length / step)):
        add(buf, j*step, tick(j % 2 == 0), 0.22 + stage*0.05)
    if stage >= 2:
        for j in range(int(length / (bar/2))): add(buf, j*bar/2, boom(1.6), 0.6)
    buf = reverb(buf)
    buf *= env(len(buf), 1.5 if stage == 0 else 0.3, 2.0)
    save("music_%d" % stage, buf, peak)

# Останні 10 секунд: сирена, удар на кожній секунді, серце, наростання, тиша
x = np.zeros(int(10.2 * SR))
t = t_(10.0)
siren = np.sin(2*np.pi*np.cumsum(330 + 170*np.sin(2*np.pi*t/2.5 - np.pi/2) + 12*t) / SR)
add(x, 0, (siren + 0.3*np.sign(siren)) * np.linspace(0.12, 0.45, len(t)) * env(len(t), 0.5, 0.4))
for s in range(10):
    add(x, s, boom(1.0, 42 + s*3), 0.55 + s*0.06)
    add(x, s, organ(50 + s, 0.45, a=0.01, r=0.3), 0.5 + s*0.05)
    add(x, s + 0.22, boom(0.3, 60), 0.35)
    if s >= 6:
        add(x, s + 0.5, boom(0.8, 55), 0.6)
add(x, 0, noise(9.8, 12) * np.linspace(0, 1, int(9.8*SR))**3, 0.5)
x[int(9.8*SR):] = 0
save("last_seconds", reverb(x, 0.25), 0.95)

# Катсцена
def crackle(sec):
    x = noise(sec, 60) * np.linspace(0.15, 1, int(sec*SR)) * 0.7
    for i in range(int(sec * 14)):
        at = sec * (rng.random() ** 0.6)
        tt = t_(0.18)
        add(x, at, noise(0.18, int(rng.integers(2, 12))) * np.exp(-tt*28), 0.4 + 1.6*at/sec)
    return x * env(len(x), 0.3, 0.3)

save("earth_crack", reverb(crackle(5.3)), 0.9)
save("earth_boom", reverb(boom(6.0, 34), 0.5), 0.97)
save("moon_boom", reverb(boom(3.5, 70), 0.5), 0.8)

pad = np.zeros(30 * SR)
for at, ch in ((0, (38, 57, 62, 65)), (7, (34, 58, 62, 65)), (14, (41, 57, 60, 69)), (21, (38, 62, 69, 74))):
    for n in ch: add(pad, at, organ(n, 9.0, a=3.0, r=3.0), 0.4)
save("cosmos", reverb(pad, 0.5) * env(len(pad), 2.0, 4.0), 0.6)
