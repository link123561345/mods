"""Музыка финала марсианской главы (собственная композиция)."""
import json, numpy as np, soundfile as sf
SR = 32000; rng = np.random.default_rng(77); L = 37; S = "src/main/resources/assets/pocketsun/"
out = np.zeros((L*SR, 2)); wet = np.zeros_like(out); hz = lambda m: 440*2**((m-69)/12)
def put(at, s, g, pan=0, send=.5):
    a = int(at*SR); n = min(len(s), len(out)-a)
    if n > 0: st = np.stack([s[:n]*np.cos((pan+1)*np.pi/4), s[:n]*np.sin((pan+1)*np.pi/4)], 1)*g; out[a:a+n] += st*(1-send*.6); wet[a:a+n] += st*send
def env(n, a, r):
    e = np.ones(n); a, r = int(a*SR), int(r*SR); e[:a] = np.sin(np.linspace(0, np.pi/2, a))**2; e[-r:] *= np.cos(np.linspace(0, np.pi/2, r))**2; return e
def strings(m, sec, bright=1.0):
    t = np.arange(int(sec*SR))/SR; x = np.zeros(len(t))
    for v in range(5):
        ph = 2*np.pi*hz(m)*(1+(v-2)*.0022)*t+rng.random()*6+.05*np.sin(2*np.pi*5.1*t+v)
        for k in range(1, 9): x += np.sin(k*ph)/k**(2.2-.5*bright)
    return x*env(len(t), min(1.6, sec*.35), min(1.8, sec*.4))/6
def piano(m, sec=3.2):
    t = np.arange(int(sec*SR))/SR; f = hz(m); x = sum(np.sin(2*np.pi*f*k*(1+.0004*k*k)*t)*np.exp(-t*(1.0+.7*k))/k**1.25 for k in range(1, 9)); return x*env(len(t), .003, .5)
def horn(m, sec):
    t = np.arange(int(sec*SR))/SR; ph = 2*np.pi*hz(m)*t+.09*np.sin(2*np.pi*4.6*t)*np.clip(t-.6, 0, 1); return sum(a*np.sin(k*ph) for k, a in ((1, 1), (2, .55), (3, .34), (4, .16), (5, .08)))*env(len(t), .28, .6)
def boom():
    t = np.arange(int(4*SR))/SR; return np.sin(2*np.pi*(34*t+5*(1-np.exp(-t*7))))*np.exp(-t*1.5)+.25*np.convolve(rng.standard_normal(len(t)), np.ones(60)/60, "same")*6*np.exp(-t*3)
B = 3.25                                                         # такт
ch = [(38, 57, 62, 65), (34, 58, 62, 65), (41, 57, 60, 65), (36, 55, 60, 64), (43, 58, 62, 67), (34, 58, 65, 70), (33, 57, 61, 64), (38, 57, 62, 66), (43, 59, 62, 67), (38, 57, 62, 66, 69)]
for i, c in enumerate(ch):
    at, p = i*B, min(1, .35+i*.09)
    for k, m in enumerate(c): put(at, strings(m, B+2.0, p), (.20 if k else .30)*p, (-.5, .5, -.15, .3, .1)[k], .7)
    arp = [c[1]+12, c[2]+12, c[3]+12, c[2]+12, c[1]+24, c[3]+12]
    if i < 9:
        for k in range(12): put(at+k*B/12, piano(arp[k % 6]), .075+.05*(k % 6 == 0)+.02*p, .35*np.sin(k), .55)
for at, m, d in ((9.75, 69, 1.6), (11.4, 72, 1.6), (13, 70, 1.6), (14.6, 74, 1.7), (16.25, 74, 2.4), (18.7, 77, .8), (19.5, 76, 3.0), (22.75, 78, 1.6), (24.4, 81, 1.6), (26, 79, 1.6), (27.6, 83, 1.6), (29.25, 81, 6)): put(at, horn(m-12, d+.4), .16, -.2, .65); put(at, strings(m, d+.5, 1), .10, .3, .7)
for at in (0, 6.5, 13.5, 20, 28): put(at, boom(), .30, 0, .5)
n = int(4*SR); tt = np.arange(n)/SR; size = 2**21
for c in (0, 1):
    ir = rng.standard_normal(n)*np.exp(-tt*1.5); ir = np.convolve(ir, np.ones(4)/4, "same"); ir /= np.sqrt((ir**2).sum()); out[:, c] += np.fft.irfft(np.fft.rfft(wet[:, c], size)*np.fft.rfft(ir, size), size)[:len(out)]*.8
out *= env(len(out), .6, 3)[:, None]; out = np.tanh(out/np.abs(out).max()*1.5); out *= .72/np.abs(out).max()
with sf.SoundFile(S+"sounds/music_beyond.ogg", "w", SR, 2, format="OGG", subtype="VORBIS") as o:
    for k in range(0, len(out), 4096): o.write(out[k:k+4096].astype("float32"))
j = json.load(open(S+"sounds.json")); j["music_beyond"] = {"sounds": [{"name": "pocketsun:music_beyond", "stream": True, "volume": .9}]}; json.dump(j, open(S+"sounds.json", "w"), indent=1, ensure_ascii=False)
rms = [round(float(np.sqrt((out[int(a*SR):int((a+3)*SR)]**2).mean())), 3) for a in range(0, L-2, 3)]; print("beyond", rms)
