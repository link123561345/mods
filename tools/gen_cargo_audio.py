"""4.2.0: двигатель грузовой ракеты - зажигание, рёв, который уходит вверх и глохнет."""
import json, numpy as np, soundfile as sf_
OUT_ = "src/main/resources/assets/pocketsun/"; R_ = 32000; g_ = np.random.default_rng(420); n = int(6.2*R_); t = np.arange(n)/R_; F = np.fft.rfftfreq(n, 1/R_)
def band(c, w): b = np.fft.irfft(np.fft.rfft(g_.standard_normal(n))*np.exp(-((F-c)/w)**2), n); return b/b.std()
on = np.clip((t-.45)/.5, 0, 1); far = np.clip((t-1.4)/4.4, 0, 1); crack = np.maximum(0, band(900, 700))**3; crack /= crack.max()
x = np.stack([on*(band(58, 26)*.9+band(140, 70)*.7+band(420, 260)*.42*(1-.8*far)+band(1700, 1200)*.16*(1-far)**2+crack*2.2*(1-.6*far))*(1-far)**1.25 for _ in (0, 1)], 1)
hiss = np.clip(t/.1, 0, 1)*np.exp(-t*2.2)*band(3200, 1800)*.22; pop = (t > .45)*np.exp(-np.clip(t-.45, 0, None)*9)*np.sin(2*np.pi*(70*(t-.45)-18*(t-.45)**2))*1.6
x += (hiss+pop)[:, None]; x = np.tanh(x*.55)*np.clip((6.2-t)/.6, 0, 1)[:, None]; m = x.mean(1); m = m/np.abs(m).max()*.9
with sf_.SoundFile(OUT_+"sounds/cargo_engine.ogg", "w", R_, 1, format="OGG", subtype="VORBIS") as o:
    for k in range(0, n, 4096): o.write(m[k:k+4096].astype("float32"))
j = json.load(open(OUT_+"sounds.json")); j["cargo_engine"] = {"sounds": [{"name": "pocketsun:cargo_engine", "attenuation_distance": 48}], "subtitle": "subtitles.pocketsun.cargo_engine"}; json.dump(j, open(OUT_+"sounds.json", "w"), indent=1, ensure_ascii=False); print("cargo audio ok")
