"""Гул марсотрясения и далёкий предвестник."""
import json, numpy as np, soundfile as sf
SR = 32000; rng = np.random.default_rng(37); S = "src/main/resources/assets/pocketsun/"
def make(name, sec, power):
    n = int(sec*SR); t = np.arange(n)/SR; X = np.fft.rfft(rng.standard_normal(n)); f = np.fft.rfftfreq(n, 1/SR)
    def band(c, w): b = np.fft.irfft(X*np.exp(-((f-c)/w)**2), n); return b/b.std()
    env = np.clip(t/1.2, 0, 1)**1.5*np.clip((sec-t)/3.2, 0, 1); wave = .62+.38*np.sin(2*np.pi*.41*t)*np.sin(2*np.pi*.15*t+1)
    x = band(38, 18)*.7+band(90, 40)*.55*(1+.4*np.sin(2*np.pi*7.3*t))+band(240, 110)*.22*power
    if power:                                                # треск камня и осыпи
        for k in range(46):
            a = .8+rng.random()*(sec-3.5); q = np.clip(t-a, 0, None); g = .2+.5*rng.random()
            x += (t > a)*g*np.exp(-q*(14+30*rng.random()))*(band(500, 300)*.6+np.sin(2*np.pi*(90+80*rng.random())*q))
        x += band(1800, 900)*.07*(.5+.5*np.sin(2*np.pi*.9*t))
    x = np.tanh(x*.7)*env*wave; x = (x/np.abs(x).max()*(.9 if power else .5)).astype("float32")
    with sf.SoundFile(S+f"sounds/{name}.ogg", "w", SR, 1, format="OGG", subtype="VORBIS") as o:
        for k in range(0, n, 4096): o.write(x[k:k+4096])
make("quake", 12, 1); make("quake_far", 4, 0)
j = json.load(open(S+"sounds.json"))
for n in ("quake", "quake_far"): j[n] = json.loads(json.dumps(j["entry"]).replace("entry", n))
json.dump(j, open(S+"sounds.json", "w"), indent=1, ensure_ascii=False)
