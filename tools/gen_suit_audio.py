"""Писк датчика скафандра и треск статики."""
import json, numpy as np, soundfile as sf
SR = 32000; rng = np.random.default_rng(41); S = "src/main/resources/assets/pocketsun/"
def save(n, x, peak):
    x = (x/np.abs(x).max()*peak).astype("float32")
    with sf.SoundFile(S+f"sounds/{n}.ogg", "w", SR, 1, format="OGG", subtype="VORBIS") as o:
        for k in range(0, len(x), 4096): o.write(x[k:k+4096])
t = np.arange(int(.5*SR))/SR; x = np.zeros(len(t))
for a, f in ((0, 1480), (.13, 1976)): q = np.clip(t-a, 0, None); x += (t > a)*np.sin(2*np.pi*f*q)*np.exp(-q*34)*(1-np.exp(-q*900))
save("suit_beep", x, .5)
t = np.arange(int(.7*SR))/SR; x = np.zeros(len(t)); noise = rng.standard_normal(len(t)); noise = noise-np.convolve(noise, np.ones(6)/6, "same")
for _ in range(38): a = rng.random()**1.4*.6; q = np.clip(t-a, 0, None); x += (t > a)*np.exp(-q*(500+900*rng.random()))*noise*(.3+rng.random())
save("static", x, .7)
j = json.load(open(S+"sounds.json"))
for n in ("suit_beep", "static"): j[n] = json.loads(json.dumps(j["entry"]).replace("entry", n))
json.dump(j, open(S+"sounds.json", "w"), indent=1, ensure_ascii=False)
