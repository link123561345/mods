"""4.3.0: гул реактивного ранца - бесшовная петля."""
import json, numpy as np, soundfile as sf_
OUT_ = "src/main/resources/assets/pocketsun/"; R_ = 32000; g_ = np.random.default_rng(430); n = 2*R_; t = np.arange(n)/R_; F = np.fft.rfftfreq(n, 1/R_)
# шум собран в частотах, поэтому начало и конец сходятся сами; дрожание делится нацело на длину петли
def band(c, w): b = np.fft.irfft(np.fft.rfft(g_.standard_normal(n))*np.exp(-((F-c)/w)**2), n); return b/b.std()
beat = 1+.16*np.sin(2*np.pi*13*t)+.10*np.sin(2*np.pi*7.5*t+1)
x = (band(95, 45)*.75+band(260, 120)*.6+band(900, 500)*.34+band(3600, 1900)*.13)*beat+.18*np.sin(2*np.pi*88*t)+.10*np.sin(2*np.pi*176.5*t)
x = np.tanh(x*.6); x = x/np.abs(x).max()*.8
with sf_.SoundFile(OUT_+"sounds/jet_loop.ogg", "w", R_, 1, format="OGG", subtype="VORBIS") as o:
    for k in range(0, n, 4096): o.write(x[k:k+4096].astype("float32"))
j = json.load(open(OUT_+"sounds.json")); j["jet_loop"] = {"sounds": [{"name": "pocketsun:jet_loop", "attenuation_distance": 32}], "subtitle": "subtitles.pocketsun.jet_loop"}; json.dump(j, open(OUT_+"sounds.json", "w"), indent=1, ensure_ascii=False); print("third audio ok", abs(x[0]-x[-1]))
