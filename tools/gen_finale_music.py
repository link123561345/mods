"""Траурная тема финальной катсцены (собственная композиция), 96 с, стерео.
Привязка ко времени катсцены: 2 - прорыв звезды, 26 - гибель Земли,
38 - «Земли больше нет», 53-57 - мультивселенная, 58-63 - возврат камеры,
64.4 - героический марш ракеты, 78.5 - «Продолжение следует»."""
import numpy as np, soundfile as sf

SR = 32000
LEN = 96
rng = np.random.default_rng(11)
dry = np.zeros((LEN * SR, 2))
wet = np.zeros((LEN * SR, 2))

def hz(m): return 440.0 * 2 ** ((m - 69) / 12)

def put(at, sig, gain, pan=0.0, send=0.5):
    i = int(at * SR); n = min(len(sig), len(dry) - i)
    if n <= 0: return
    st = np.stack([sig[:n] * np.cos((pan + 1) * np.pi / 4), sig[:n] * np.sin((pan + 1) * np.pi / 4)], 1) * gain
    dry[i:i+n] += st * (1 - send * 0.5)
    wet[i:i+n] += st * send

def shape(n, a, r, swell=0.0):
    e = np.ones(n); a = min(int(a*SR), n//2); r = min(int(r*SR), n//2)
    e[:a] = np.sin(np.linspace(0, np.pi/2, a)) ** 2
    e[n-r:] *= np.cos(np.linspace(0, np.pi/2, r)) ** 2
    return e * (1 + swell * np.linspace(-0.5, 0.5, n))

def strings(m, sec, bright=1.7, a=0.9, r=1.3, swell=0.0):
    """Секция смычковых: несколько расстроенных голосов."""
    t = np.arange(int(sec*SR)) / SR; out = np.zeros(len(t)); f = hz(m)
    for v in range(4):
        vib = 0.0022 * np.sin(2*np.pi*(4.7 + 0.35*v)*t + rng.random()*6)
        ph = 2*np.pi*np.cumsum(f * (1 + (v-1.5)*0.0021 + vib)) / SR + rng.random()*6
        for k in range(1, 11):
            if f*k > 9000: break
            out += np.sin(k*ph + rng.random()*6) / k**bright
    return out * shape(len(t), a, r, swell) / 5

def solo(m, sec, glide=None, a=0.16, r=0.35, loud=1.0):
    """Солирующая виолончель или скрипка: позднее вибрато, глиссандо, шорох смычка."""
    t = np.arange(int(sec*SR)) / SR; f = np.full(len(t), hz(m))
    if glide is not None:
        g = np.clip(t/0.13, 0, 1); f = hz(glide) * (hz(m)/hz(glide)) ** (g*g*(3-2*g))
    depth = 0.0062 * np.clip((t-0.35)/0.7, 0, 1)
    ph = 2*np.pi*np.cumsum(f*(1 + depth*np.sin(2*np.pi*5.4*t)))/SR
    out = np.zeros(len(t))
    for k in range(1, 15):
        fk = hz(m)*k
        if fk > 10000: break
        body = 1 + 1.3*np.exp(-((fk-420)/170)**2) + 0.9*np.exp(-((fk-1150)/350)**2)
        out += body*np.sin(k*ph + k*0.7)/k**1.45
    bow = np.convolve(rng.standard_normal(len(t)), np.ones(5)/5, "same")*0.05
    return (out*0.5 + bow) * shape(len(t), a, r, 0.25) * loud

def piano(m, sec=5.0, vel=1.0):
    t = np.arange(int(sec*SR)) / SR; f = hz(m); out = np.zeros(len(t))
    for k in range(1, 13):
        fk = f*k*np.sqrt(1 + 0.0004*k*k)
        if fk > 11000: break
        for d in (-0.0004, 0.0005):
            out += np.sin(2*np.pi*fk*(1+d)*t + rng.random()) * np.exp(-t*(0.45 + 0.32*k + f/900)) / k**(1.75 - 0.5*vel)
    out[:int(0.004*SR)] *= np.linspace(0, 1, int(0.004*SR))
    thump = np.convolve(rng.standard_normal(len(t)), np.ones(60)/60, "same")*np.exp(-t*45)
    return (out*0.5 + thump*0.8) * vel * shape(len(t), 0.001, 0.6)

def choir(m, sec, a=1.6, r=1.8):
    t = np.arange(int(sec*SR)) / SR; out = np.zeros(len(t)); f = hz(m)
    for v in range(4):
        vib = 0.004*np.sin(2*np.pi*(4.9+0.3*v)*t + rng.random()*6)
        ph = 2*np.pi*np.cumsum(f*(1 + (v-1.5)*0.003 + vib))/SR + rng.random()*6
        for k in range(1, 16):
            fk = f*k
            form = np.exp(-((fk-620)/130)**2) + 0.55*np.exp(-((fk-1050)/160)**2) + 0.18*np.exp(-((fk-2600)/300)**2) + 0.04
            out += form*np.sin(k*ph + rng.random()*6)/k**0.4
    return out*shape(len(t), a, r)/4

def low(sec, f0=36):
    t = np.arange(int(sec*SR)) / SR
    return (np.sin(2*np.pi*(f0*t + 22*(1-np.exp(-t*7))/7)) + 0.4*np.convolve(rng.standard_normal(len(t)), np.ones(90)/90, "same")*4*np.exp(-t*3)) * np.exp(-t*2.2/sec*2) * shape(len(t), 0.004, 0.4)

def chord(at, sec, bass, notes, g, bright=1.7, sing=0.0, a=0.9, swell=0.0):
    put(at, strings(bass, sec+1.1, bright+0.15, a, 1.4, swell), g*1.15, 0.15, 0.45)
    put(at, strings(bass-12, sec+1.1, bright+0.3, a, 1.4, swell), g*0.8, 0.0, 0.3)
    for i, n in enumerate(notes):
        put(at, strings(n, sec+1.1, bright, a, 1.4, swell), g*0.62, -0.6 + 1.2*i/max(1, len(notes)-1), 0.6)
        if sing: put(at, choir(n, sec+1.6), sing*0.5, 0.5 - i*0.5, 0.85)

def line(at, notes, g, pan, up=0, loud=1.0):
    prev = None
    for m, d in notes:
        put(at, solo(m+up, d+0.28, None if prev is None else prev+up, loud=loud), g, pan, 0.55)
        prev = m; at += d

# 0-12: одинокий рояль, земля уходит из-под ног
for at, m, v in ((0.1,62,.55),(1.1,65,.5),(2.1,69,.6),(3.4,68,.45),(4.6,65,.5),(5.8,62,.5),(7.0,61,.45),(8.4,62,.5)):
    put(at, piano(m, 5, v), 0.42, -0.15, 0.75)
for at, m in ((0.1,38),(4.6,37),(8.4,34)): put(at, piano(m, 6, .6), 0.45, -0.3, 0.6)
chord(2.0, 5.5, 38, (57,62,65), 0.13, 2.1, a=2.5, swell=0.8)
chord(7.4, 4.4, 34, (58,62,65), 0.18, 1.9, 0.10, a=1.8, swell=1.0)

# 12-26: нисходящий бас-плач, виолончель оплакивает Землю
for i, (b, n) in enumerate(((38,(57,62,65)), (36,(57,60,64)), (34,(58,62,65)), (33,(57,61,64)))):
    chord(12 + 3.5*i, 3.5, b, n, 0.15 + 0.045*i, 1.85 - 0.1*i, 0.06*i, swell=0.4)
line(12.2, ((65,1.8),(64,.75),(62,.75), (64,1.95),(60,.75),(57,.8), (62,1.7),(65,.85),(67,.85), (69,1.6),(67,.55),(64,.55),(61,.7)), 0.34, -0.2)
for j in range(28):   # тревожное тремоло перед взрывом
    at = 19 + j*0.25
    put(at, strings(69 if j % 2 else 70, 0.32, 1.5, 0.04, 0.12), 0.03 + 0.07*(j/28)**2, 0.55, 0.6)

# 26: гибель Земли - удар и пустота, одна высокая нота
put(26.0, low(6.0), 0.75, 0, 0.35)
chord(26.0, 1.3, 38, (62,65,69,74), 0.30, 1.45, 0.25, a=0.03)
put(27.2, solo(81, 4.6, a=1.4, r=2.2, loud=0.55), 0.20, 0.3, 0.95)

# 30-38: рояль с паузами, виолончель отвечает вполголоса
for at, m, v in ((30.0,70,.5),(30.7,69,.45),(31.4,67,.5),(32.4,69,.45),(33.1,65,.45),(33.8,62,.5),(34.8,64,.45),(35.5,67,.5),(36.2,65,.45),(37.0,64,.4)):
    put(at, piano(m, 5, v), 0.46, 0.1, 0.8)
for at, m in ((30.0,43),(32.4,41),(34.8,40),(37.0,33)): put(at, piano(m, 6, .55), 0.42, -0.2, 0.6)
for at, b, n in ((30.0,43,(58,62)),(32.4,41,(57,62)),(34.8,40,(58,61))): chord(at, 2.4, b, n, 0.075, 2.2, a=1.2)
chord(37.0, 1.5, 33, (57,61,64), 0.12, 2.0, swell=0.8)
line(32.6, ((57,2.0),(55,2.2),(52,2.2)), 0.15, -0.35)

# 38-53: вся тема в полный голос
theme = ((38,(57,62,65),((69,1.25),(74,1.25))), (34,(58,62,65),((77,1.6),(76,.45),(74,.45))), (41,(57,60,65),((72,1.6),(69,.9))),
         (36,(55,60,64),((76,1.7),(74,.4),(72,.4))), (43,(58,62,67),((82,1.3),(81,.6),(79,.6))), (33,(57,62,64),((81,1.4),(76,.5),(73,.6))))
at = 38.2
for i, (b, n, mel) in enumerate(theme):
    chord(at, 2.5, b, n, 0.17 + 0.024*i, 1.65 - 0.04*i, 0.06 + 0.035*i, swell=0.2)
    line(at, mel, 0.24 + 0.02*i, 0.25, loud=0.9)
    line(at, [(m-12, d) for m, d in mel], 0.15, -0.35, loud=0.9)
    for j, m in enumerate((n[0], n[1], n[2], n[1], n[2])): put(at + j*0.5, piano(m, 3, .5), 0.17, -0.1, 0.6)
    if i >= 2: put(at, low(2.4, 41), 0.16 + 0.05*i, 0, 0.3)
    at += 2.5

# 53-58.5: подъём, который не находит разрешения
chord(53.2, 2.0, 34, (58,62,65,74), 0.31, 1.5, 0.27, swell=0.3)
chord(55.2, 1.5, 36, (60,64,67,76), 0.34, 1.45, 0.30, a=0.5, swell=0.3)
chord(56.7, 1.2, 33, (57,62,64,81), 0.36, 1.4, 0.34, a=0.4, swell=0.6)
line(53.2, ((82,2.0),(84,1.5),(86,1.3)), 0.26, 0.25, loud=0.9)
for at, g in ((53.2,.35),(55.2,.4),(56.7,.45)): put(at, low(2.0, 40), g, 0, 0.3)

def brass(m, sec, loud=1.0, a=0.035, r=0.10):
    """Медные: яркость растёт вместе с атакой."""
    t = np.arange(int(sec*SR)) / SR; out = np.zeros(len(t)); f = hz(m)
    open_ = (1 - np.exp(-t/0.05)) * (0.72 + 0.28*np.exp(-t*2.5)) * loud
    for v in range(3):
        ph = 2*np.pi*np.cumsum(f*(1 + (v-1)*0.0016 + 0.0028*np.clip((t-0.4)/0.5, 0, 1)*np.sin(2*np.pi*5.1*t + v)))/SR
        for k in range(1, 17):
            if f*k > 10500: break
            out += np.sin(k*ph + v)*np.exp(-(k-1)/(1.2 + 5.2*open_))
    return out/3*(0.5 + 0.5*open_)*shape(len(t), a, r)

def snare(vel=1.0):
    t = np.arange(int(0.2*SR))/SR
    return (rng.standard_normal(len(t))*np.exp(-t*26)*0.7 + np.sin(2*np.pi*190*t)*np.exp(-t*34))*vel

def crash(sec=3.5):
    t = np.arange(int(sec*SR))/SR; x = rng.standard_normal(len(t))
    return (x - np.convolve(x, np.ones(6)/6, "same"))*np.exp(-t*1.5)*shape(len(t), 0.003, 0.5)

# 58-64.4: камера летит назад - вихрь, затем тишина и дробь
chord(57.9, 3.0, 34, (58,62,65), 0.20, 1.9, 0.18, a=0.1, swell=-0.8)
run = [86,84,82,79,77,74,72,70,67,65,62,60,58,55,53,50]
for i, m in enumerate(run*2): put(58.4 + i*0.13, piano(m - (12 if i > 15 else 0), 2.5, .4), 0.16, 0.6 - i*0.035, 0.8)
chord(61.0, 3.2, 31, (55,62,67), 0.12, 2.0, 0.08, a=1.4, swell=1.2)
for i in range(26):
    put(62.6 + i*0.07, low(0.5, 52), 0.05 + 0.012*i, 0, 0.3)
    put(62.6 + i*0.07, snare(0.4), 0.02 + 0.008*i, 0.15, 0.4)

# 64.4-78.4: марш ракеты, 120 ударов в минуту, семь тактов по 2 с
B = 0.5
march = ((36,(60,64,67),((76,1),(79,.5),(81,.5),(84,2))), (36,(62,66,69),((81,1),(86,.5),(88,.5),(90,2))),
         (41,(60,65,69),((89,.67),(88,.67),(84,.66),(81,2))), (43,(59,62,67),((79,1),(83,1),(86,2))),
         (44,(60,63,68),((87,1.5),(84,.5),(87,2))), (46,(58,62,65),((89,1.5),(86,.5),(89,2))), (36,(60,64,67),((91,3.6),)))
at = 64.4
put(at, crash(), 0.16, 0.2, 0.6)
for i, (b, n, mel) in enumerate(march):
    chord(at, 4*B, b, n, 0.13 + 0.01*i, 1.6, 0.10 if i >= 4 else 0.0, a=0.08)
    pos = at
    for m, d in mel:
        put(pos, brass(m-12, d*B*0.96, 1.0), 0.34, -0.15, 0.4)          # валторны и трубы
        put(pos, brass(m, d*B*0.96, 0.75), 0.13, 0.25, 0.45)
        pos += d*B
    for j, m in enumerate(n): put(at, brass(m-12, 4*B*0.9, 0.5), 0.10, -0.4 + 0.4*j, 0.4)
    # остинато струнных триолями, литавры и малый барабан
    for j in range(12): put(at + j*B/3, strings(n[j % 3] + 12, B/3 + 0.05, 1.5, 0.012, 0.05), 0.09, 0.5, 0.35)
    for j in (0, 1.5, 2, 3): put(at + j*B, low(0.7, 49 if j != 2 else 65), 0.30, -0.1, 0.3)
    for j in (0, .67, 1, 2, 2.33, 2.67, 3): put(at + j*B, snare(1.0 if j in (0, 2) else 0.55), 0.10, 0.2, 0.3)
    if i in (4, 6): put(at, crash(), 0.13, 0.2, 0.6)
    at += 4*B

# 78.5: «Продолжение следует» - светлый, но открытый аккорд
put(78.5, low(9.0, 33), 0.85, 0, 0.4)
chord(78.5, 7.0, 36, (55,62,64,67,74), 0.22, 1.6, 0.20, a=0.05, swell=-1.1)
put(78.5, crash(5), 0.12, 0, 0.7)
t = np.arange(9*SR)/SR
bell = sum(a*np.sin(2*np.pi*261.6*r*t)*np.exp(-t*d) for r, a, d in ((.5,.5,.35),(1,.8,.5),(1.26,.4,.7),(1.5,.4,.9),(2,.5,1.1),(3,.3,1.6),(4,.2,2.4)))
put(78.5, bell*shape(len(t), 0.002, 1), 0.20, 0, 0.9)
for at, m in ((82.0,76),(83.1,74),(84.2,67),(85.6,74)): put(at, piano(m, 7, .45), 0.42, 0.1, 0.85)
put(85.6, piano(36, 8, .5), 0.42, -0.2, 0.7)
put(85.8, solo(67, 6.0, a=1.0, r=3.5, loud=0.5), 0.2, -0.2, 0.9)

# динамика: плач тише, главная тема и подъём - громче
auto = np.interp(np.arange(LEN*SR)/SR, (0,11,13,25.9,26,36,39,46,53,57.8,58.5,64.3,64.4,78,78.5,96), (.9,.9,.66,.8,1,1,1.25,1.4,1.5,1.5,1.1,1.1,1.0,1.1,1.1,1.1))[:, None]
dry *= auto; wet *= auto

# зал: свёртка с затухающим стереошумом
n = int(4.2*SR); tt = np.arange(n)/SR
size = 1
while size < len(wet) + n: size *= 2
out = dry.copy()
for ch in range(2):
    ir = rng.standard_normal(n)*np.exp(-tt*1.75)
    ir = np.convolve(ir, np.ones(4)/4, "same"); ir[:int(0.022*SR)] = 0
    ir /= np.sqrt(np.sum(ir**2))
    out[:, ch] += 0.75*np.fft.irfft(np.fft.rfft(wet[:, ch], size)*np.fft.rfft(ir, size), size)[:len(wet)]
out[-3*SR:] *= np.linspace(1, 0, 3*SR)[:, None]
out = np.tanh(out / np.percentile(np.abs(out), 99.9) * 0.95)
out *= 0.88/np.max(np.abs(out))
with sf.SoundFile("src/main/resources/assets/pocketsun/sounds/finale.ogg", "w", SR, 2, format="OGG", subtype="VORBIS") as f:
    for i in range(0, len(out), 4096): f.write(out[i:i+4096].astype("float32"))
for a in range(0, LEN, 4):
    seg = out[a*SR:(a+4)*SR]; print(a, "rms dB", round(20*np.log10(np.sqrt(np.mean(seg**2))+1e-9), 1))
