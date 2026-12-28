"""Звук входа в атмосферу: тишина космоса, нарастающий рёв, тряска обшивки и тревога."""
import numpy as np, soundfile as sf
SR = 32000; rng = np.random.default_rng(29); n = int(10.4*SR); t = np.arange(n)/SR
X = np.fft.rfft(rng.standard_normal(n)); f = np.fft.rfftfreq(n, 1/SR)
def band(c, w): b = np.fft.irfft(X*np.exp(-((f-c)/w)**2), n); return b/b.std()
up = lambda a, b: np.clip((t-a)/(b-a), 0, 1)**2*(3-2*np.clip((t-a)/(b-a), 0, 1))
fall = 1-up(6.6, 10.2)
x = band(55, 30)*.55*up(1.2, 5)*fall+band(170, 80)*.5*up(2, 5.4)*fall*(1+.35*np.sin(2*np.pi*(9+2*np.sin(t))*t))+band(620, 300)*.24*up(2.8, 6)*fall+band(2600, 1500)*.10*up(3.4, 6.2)*fall
x += .10*np.sin(2*np.pi*52*t)*(1+.3*np.sin(2*np.pi*.7*t))*(1-up(2, 5))*up(0, .6)          # гул приборов
for k in range(26):                                                                        # дребезг обшивки
    a = 2.6+k*.15+rng.random()*.1; q = np.clip(t-a, 0, None); x += (t > a)*np.sin(2*np.pi*(240+rng.random()*420)*q)*np.exp(-q*38)*.30*up(2.6, 5)*(a < 6.8)
beep = np.sin(2*np.pi*880*t)*(((t*2.4) % 1) < .28)*(t > 3.6)*(t < 6.6)
x += np.convolve(beep, np.ones(60)/60, "same")*.10
for a in (.5, 1.5): q = np.clip(t-a, 0, None); x += (t > a)*(t < a+.12)*np.sin(2*np.pi*1320*q)*.07
x = np.tanh(x*.9); e = np.ones(n); m = int(.3*SR); e[:m] = np.linspace(0, 1, m); e[-2*m:] *= np.linspace(1, 0, 2*m)
with sf.SoundFile("src/main/resources/assets/pocketsun/sounds/entry.ogg", "w", SR, 1, format="OGG", subtype="VORBIS") as o:
    y = (x*e/np.abs(x).max()*.85).astype("float32")
    for k in range(0, n, 4096): o.write(y[k:k+4096])
