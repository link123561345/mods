"""5.0.0: Меркурий - тревога перед вспышкой, удар частиц, гул железного ядра и мелодия."""
exec(open("tools/gen_mars_songs2.py").read().split("# ---------------------------------------------------------------- 4.")[0])
import json, soundfile as sf_
OUT_ = "src/main/resources/assets/pocketsun/"; VR = 32000; vr = np.random.default_rng(500)
def write(name, x, sr, top=.85):
    x = np.asarray(x, "float32"); x = x/np.abs(x).max()*top
    with sf_.SoundFile(OUT_+f"sounds/{name}.ogg", "w", sr, 1 if x.ndim == 1 else 2, format="OGG", subtype="VORBIS") as o:
        for k in range(0, len(x), 4096): o.write(x[k:k+4096].astype("float32"))
def band_(c, w, m): f = np.fft.rfftfreq(m, 1/VR); b_ = np.fft.irfft(np.fft.rfft(vr.standard_normal(m))*np.exp(-((f-c)/w)**2), m); return b_/b_.std()
n = int(3.2*VR); t = np.arange(n)/VR; x = np.zeros(n)
for k in range(4): u = t-k*.62; gg = (u > 0)*np.exp(-np.clip(u, 0, None)*5)*np.clip(u/.006, 0, 1); x += gg*(np.sin(2*np.pi*740*u)+.5*np.sin(2*np.pi*987*u)+.2*np.sin(2*np.pi*1480*u))
write("flare_alarm", x+band_(2400, 1500, n)*.03*np.exp(-t*1.2), VR, .7)
n = int(6*VR); t = np.arange(n)/VR; crack = np.maximum(0, band_(3200, 2200, n))**4; crack /= crack.max(); ev_ = np.clip(t/.05, 0, 1)*np.exp(-t*.55)
x = ev_*(band_(55, 30, n)*1.1+band_(260, 160, n)*.5)+np.exp(-t*.5)*crack*2.4+np.sin(2*np.pi*(64*t-4*t**2))*np.exp(-t*1.4)*1.5+ev_*np.sin(2*np.pi*(1800*t+260*np.sin(2*np.pi*.7*t)))*.10
write("flare_hit", np.tanh(x*.6)*np.clip((6-t)/1, 0, 1), VR, .8)
n = 12*VR; t = np.arange(n)/VR; x = sum(np.sin(2*np.pi*f*t+1.4*np.sin(2*np.pi*k*t/12))*g for f, k, g in ((41, 1, 1), (61.5, 2, .5), (82, 3, .35), (123, 1, .16)))*(.7+.3*np.sin(2*np.pi*t/6))+band_(90, 40, n)*.35
write("core_hum", x*np.clip(t/1.2, 0, 1)*np.clip((12-t)/1.5, 0, 1), VR, .6)
# --- «Полоса рассвета»: ре минор, редкие ноты и длинные струнные; тема поднимается вместе с солнцем
b = 60/58; s = Song(b*4*44+10); s.air(.0012)
prog = [("D2", "A3 D4 F4"), ("A#1", "A#3 D4 F4"), ("F2", "A3 C4 F4"), ("C2", "G3 C4 E4"), ("D2", "A3 D4 F4"), ("G1", "A#3 D4 G4"), ("A#1", "A#3 D4 F4"), ("A1", "A3 C#4 E4")]
mel = "A4:3 F4:1|D5:2 C5:2|A4:3 C5:1|G4:4|A4:2 D5:2|D5:3 A#4:1|A4:2 F4:2|E4:4".split("|"); high = "D5:2 E5:1 F5:1|F5:3 D5:1|C5:2 A5:2|G5:4|F5:2 A5:2|G5:3 F5:1|F5:1 E5:1 D5:2|C#5:2 E5:2".split("|")
for bar in range(44):
    at = bar*4*b; lo, up = prog[bar % 8]; u = [note(q_) for q_ in up.split()]; big = 20 <= bar < 36; thin = bar < 4 or bar >= 40
    s.key(at, note(lo), .40 if big else .30, 6)
    if bar % 2 == 0: [s.strings(at, m_, 8*b+3.5, .08 if big else .045, 5) for m_ in [note(lo)+12]+u[:2]+([u[2]+12] if big else [])]
    if not thin: [s.key(at+(k+.5)*b, u[(0, 1, 2, 1)[k]]+(12 if big and k == 2 else 0), .15+.05*big, 2.6) for k in range(4)]
    if 4 <= bar < 42: seq(s, at, b, (high if 20 <= bar < 28 or 32 <= bar < 36 else mel)[bar % 8], .52 if big else .40, 3.4)
    if bar % 4 == 1: s.bell(at+3*b, note("A5"), .045, .5); s.bell(at+3.5*b, note("D6"), .035, -.5)
    if big: drum(s, at, .36, 58, 28, 4, .1)
s.save("music_mercury", 7.)
j = json.load(open(OUT_+"sounds.json")); j["music_mercury"] = {"sounds": [{"name": "pocketsun:music_mercury", "stream": True, "volume": .8}]}
for k in ("flare_alarm", "flare_hit", "core_hum"): j[k] = {"sounds": [f"pocketsun:{k}"], "subtitle": f"subtitles.pocketsun.{k}"}
json.dump(j, open(OUT_+"sounds.json", "w"), indent=1, ensure_ascii=False); print("mercury audio ok")
