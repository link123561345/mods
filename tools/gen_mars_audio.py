"""Музыка и ветер Марса (собственная композиция)."""
import numpy as np, soundfile as sf
SR = 32000; rng = np.random.default_rng(21); L = 100
out = np.zeros((L*SR, 2)); wet = np.zeros_like(out)
hz = lambda m: 440*2**((m-69)/12)
def put(at, s, g, pan=0, send=.6):
    a = int(at*SR); n = min(len(s), len(out)-a)
    if n <= 0: return
    st = np.stack([s[:n]*np.cos((pan+1)*np.pi/4), s[:n]*np.sin((pan+1)*np.pi/4)], 1)*g; out[a:a+n] += st*(1-send*.6); wet[a:a+n] += st*send
def env(n, a, r):
    e = np.ones(n); a, r = int(a*SR), int(r*SR); e[:a] = np.sin(np.linspace(0, np.pi/2, a))**2; e[-r:] *= np.cos(np.linspace(0, np.pi/2, r))**2; return e
def pad(m, sec):
    t = np.arange(int(sec*SR))/SR; x = np.zeros(len(t)); f = hz(m)
    for v in range(4):
        ph = 2*np.pi*f*(1+(v-1.5)*.0025)*t + rng.random()*6
        for k in range(1, 7): x += np.sin(k*ph)/k**2.1*(1+.35*np.sin(2*np.pi*(.07+.02*k)*t+v))
    return x*env(len(t), 3, 4)/4
def glass(m, sec=6):
    t = np.arange(int(sec*SR))/SR; f = hz(m)
    return sum(a*np.sin(2*np.pi*f*r*t)*np.exp(-t*d) for r, a, d in ((1, 1, .8), (2.01, .35, 1.4), (3.93, .22, 2.4), (6.1, .08, 4)))*env(len(t), .004, 1)
def duduk(m, sec, prev=None):
    t = np.arange(int(sec*SR))/SR; f = np.full(len(t), hz(m))
    if prev: g = np.clip(t/.22, 0, 1); f = hz(prev)*(hz(m)/hz(prev))**(g*g*(3-2*g))
    ph = 2*np.pi*np.cumsum(f*(1+.007*np.clip((t-.5)/.8, 0, 1)*np.sin(2*np.pi*4.8*t)))/SR
    x = sum(a*np.sin(k*ph) for k, a in ((1, 1), (2, .28), (3, .5), (4, .12), (5, .22), (7, .08)))
    b = np.convolve(rng.standard_normal(len(t)), np.ones(8)/8, "same")*.09
    return (x+b)*env(len(t), .18, .4)
at = 0
for ch in ((38, 57, 62, 64), (34, 58, 62, 65), (43, 55, 62, 69), (45, 57, 61, 64), (38, 57, 65, 69), (41, 57, 60, 67), (34, 58, 65, 74), (45, 57, 62, 64)):
    for k, m in enumerate(ch): put(at, pad(m, 15.5), .16 if k else .26, (-.5, .5, 0, .3)[k])
    at += 12
for i in range(34): put(4+i*2.6+rng.random()*1.2, glass(int(rng.choice([74, 76, 77, 81, 86, 88, 89, 93]))), .055, rng.uniform(-.8, .8), .85)
at = 26
prev = None
for m, d in ((69, 2.5), (70, .8), (69, .8), (65, 2.4), (64, 1.4), (62, 4), (0, 4), (62, 1), (65, 1), (69, 2.6), (72, 1.2), (70, 1.2), (69, 4), (0, 5), (74, 2.6), (72, .8), (70, .8), (69, 1.6), (65, 1.2), (67, 1.2), (64, 1.4), (62, 6)):
    if m: put(at, duduk(m, d+.35, prev), .13, -.15, .7); prev = m
    else: prev = None
    at += d
n = int(4.5*SR); tt = np.arange(n)/SR; size = 2**22
for c in (0, 1):
    ir = rng.standard_normal(n)*np.exp(-tt*1.4); ir = np.convolve(ir, np.ones(5)/5, "same"); ir /= np.sqrt((ir**2).sum())
    out[:, c] += np.fft.irfft(np.fft.rfft(wet[:, c], size)*np.fft.rfft(ir, size), size)[:len(out)]*.8
out *= env(len(out), 2, 6)[:, None]; out *= .62/np.abs(out).max()
def save(n, x):
    with sf.SoundFile(f"src/main/resources/assets/pocketsun/sounds/{n}.ogg", "w", SR, x.shape[1] if x.ndim > 1 else 1, format="OGG", subtype="VORBIS") as f:
        for k in range(0, len(x), 4096): f.write(x[k:k+4096].astype("float32"))
save("music_mars", out)
# буря: шум с медленно гуляющей полосой
n = int(9.5*SR); X = np.fft.rfft(rng.standard_normal(n)); f = np.fft.rfftfreq(n, 1/SR); t = np.arange(n)/SR; x = np.zeros(n)
for c, w, a, r in ((180, 90, 1, .31), (420, 140, .7, .47), (900, 260, .35, .73), (2200, 900, .10, 1.1)):
    b = np.fft.irfft(X*np.exp(-((f-c)/w)**2), n); x += a*b/b.std()*(.6+.4*np.sin(2*np.pi*r*t+c))
x *= env(n, 1.8, 2); save("storm", x*.8/np.abs(x).max())
# дыхание в шлеме и сигнал нехватки воздуха
n = int(3.0*SR); X = np.fft.rfft(rng.standard_normal(n)); f = np.fft.rfftfreq(n, 1/SR); t = np.arange(n)/SR
def band(c, w): b = np.fft.irfft(X*np.exp(-((f-c)/w)**2), n); return b/b.std()
x = (band(1150, 420)+.4*band(2600, 700))*np.exp(-((t-.75)/.38)**2) + (.9*band(620, 260)+.35*band(1500, 400))*np.exp(-((t-1.95)/.5)**2)
x *= env(n, .1, .2); save("breath", x*.5/np.abs(x).max())
t = np.arange(int(.34*SR))/SR
x = sum(a*np.sin(2*np.pi*q*t) for q, a in ((988, 1), (1976, .25), (2964, .1)))*(((t < .11) | ((t > .16) & (t < .27))).astype(float))
x = np.convolve(x, np.ones(90)/90, "same"); save("air_alarm", x*.5/np.abs(x).max())

# посадка ракеты: рёв нарастает к касанию (8.5 с), удар, затем остывающий металл; и шипение люка
n = int(11.5*SR); t = np.arange(n)/SR; X = np.fft.rfft(rng.standard_normal(n)); f = np.fft.rfftfreq(n, 1/SR)
def nb(c, w): b = np.fft.irfft(X*np.exp(-((f-c)/w)**2), n); return b/b.std()
roar = (nb(70, 45)*1.2+nb(210, 120)*.8+nb(700, 420)*.35)*np.interp(t, (0, 5, 7.6, 8.45, 8.9, 11.5), (.10, .42, .95, 1, .12, 0))*(1+.25*np.sin(2*np.pi*13*t+2*np.sin(2*np.pi*3*t)))
hit = np.where(t > 8.5, (np.sin(2*np.pi*(38*(t-8.5)+3*(1-np.exp(-(t-8.5)*8))))*2.4+nb(120, 80)*1.1)*np.exp(-np.clip(t-8.5, 0, 9)*3.2), 0)
x = roar+hit
for k, q in ((9.3, 1240), (9.9, 980), (10.35, 1510), (10.8, 860)): x += np.where(t > k, .16*np.sin(2*np.pi*q*(t-k))*np.exp(-np.clip(t-k, 0, 9)*16), 0)
x = np.tanh(x*.55); save("rocket_land", x*env(n, .4, .8)*.9)
n = int(1.9*SR); t = np.arange(n)/SR; X = np.fft.rfft(rng.standard_normal(n)); f = np.fft.rfftfreq(n, 1/SR)
x = nb(4200, 2200)*np.exp(-t*2.6)*.5+nb(900, 400)*np.exp(-t*4)*.3+np.where(t > .55, np.sin(2*np.pi*(150+60*t)*t)*.25*np.exp(-((t-1)/.35)**2), 0)+np.where(t > 1.5, np.sin(2*np.pi*70*t)*np.exp(-np.clip(t-1.5, 0, 1)*22), 0)
save("hatch", x/np.abs(x).max()*.7*env(n, .01, .2))
