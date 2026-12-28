"""4.1.0: гул лавовой трубки, стена, лопнувшая под давлением, и третья мелодия Венеры."""
exec(open("tools/gen_mars_songs2.py").read().split("# ---------------------------------------------------------------- 4.")[0])
import json, soundfile as sf_
OUT_ = "src/main/resources/assets/pocketsun/"
def write(name, x, sr, top=.85):
    x = np.asarray(x, "float32"); x = x/np.abs(x).max()*top
    with sf_.SoundFile(OUT_+f"sounds/{name}.ogg", "w", sr, 1 if x.ndim == 1 else 2, format="OGG", subtype="VORBIS") as o:
        for k in range(0, len(x), 4096): o.write(x[k:k+4096].astype("float32"))
VR = 32000; vr = np.random.default_rng(410)
def band(c, w, m):
    f = np.fft.rfftfreq(m, 1/VR); b_ = np.fft.irfft(np.fft.rfft(vr.standard_normal(m))*np.exp(-((f-c)/w)**2), m); return b_/b_.std()
# --- трубка: далёкий гул, лава лениво булькает, капли камня падают в неё с эхом
n = 12*VR; t = np.arange(n)/VR; x = np.zeros((n, 2)); fade = np.clip(t/1.5, 0, 1)*np.clip((12-t)/2.5, 0, 1)
for ch in (0, 1): x[:, ch] = (band(42, 18, n)*.9+band(96, 40, n)*.35)*(.7+.3*np.sin(2*np.pi*t/5+ch))*fade
for _ in range(34):                                             # пузырь: тон быстро лезет вверх и лопается
    at, d = vr.random()*10.6, .09+.16*vr.random(); q = np.clip(t-at, 0, None); f0 = 70+90*vr.random(); on = (t > at)*np.exp(-(q/d)**2*1.6)*np.clip(q/.01, 0, 1); b_ = np.sin(2*np.pi*(f0*q+f0*1.6*q*q/d))*on*(.25+.5*vr.random()); p_ = vr.random(); x[:, 0] += b_*(1-p_); x[:, 1] += b_*p_
for at in (2.2, 5.1, 5.35, 9.0):
    q = np.clip(t-at, 0, None); c__ = (t > at)*np.exp(-q*22)*(band(1500, 500, n)*.10+np.sin(2*np.pi*420*q)*.12); x += c__[:, None]
wet = x.copy()
for dl, g in ((.19, .34), (.31, .27), (.47, .2), (.73, .14)): q = int(dl*VR); wet[q:] += x[:-q, ::-1]*g
write("tube_rumble", np.tanh(wet*.6), VR, .7)
# --- стена лопается внутрь: визг металла, хлопок, рёв плотного воздуха
n = int(3.4*VR); t = np.arange(n)/VR; q = np.clip(t-.16, 0, None); on = t > .16
x = np.sin(2*np.pi*np.cumsum(240+1900*np.clip(t/.16, 0, 1)**2)/VR)*np.clip(t/.05, 0, 1)*(t < .17)*.35+on*np.sin(2*np.pi*(64*q-11*q*q))*np.exp(-q*3.6)*1.5
x += on*band(1800, 1400, n)*np.exp(-q*26)*.9+on*band(420, 260, n)*np.exp(-q*2.1)*.42+on*band(150, 80, n)*np.exp(-q*1.5)*.45
for f0, d_, g in ((310, 4, .2), (467, 5, .16), (733, 7, .12), (1190, 9, .08)): x += on*np.sin(2*np.pi*f0*q+3*np.exp(-q*8))*np.exp(-q*d_)*g
wet = x.copy()
for dl, g in ((.06, .3), (.11, .24), (.2, .15)): k = int(dl*VR); wet[k:] += x[:-k]*g
write("implosion", np.tanh(wet*1.1)*np.clip((3.4-t)/.5, 0, 1), VR, .9)
# --- «Река под камнем»: ля минор, неровный шаг, тихая партия клавиш над гудящими струнными
b = 60/66; s = Song(b*4*36+10); s.air(.003)
prog = [("A1", "E3 A3 C4"), ("A1", "E3 A3 D4"), ("F1", "F3 A3 C4"), ("E1", "E3 G#3 B3"), ("D2", "F3 A3 D4"), ("C2", "E3 G3 C4"), ("F1", "F3 A3 E4"), ("E1", "E3 B3 D4")]
mel = "E5:3 D5:1|C5:2 B4:2|A4:3 C5:1|B4:4|D5:3 F5:1|E5:2 C5:2|A4:2 G#4:2|B4:4".split("|"); low = "A3:1.5 C4:.5 E4:2|D4:1.5 C4:.5 A3:2|F3:1.5 A3:.5 C4:2|G#3:1.5 B3:.5 E4:2|D4:1.5 F4:.5 A4:2|G4:1.5 E4:.5 C4:2|E4:1.5 C4:.5 A3:2|G#3:4".split("|")
for bar in range(36):
    at = bar*4*b; lo, up = prog[bar % 8]; u = [note(q) for q in up.split()]; big = 12 <= bar < 28; thin = bar < 4 or bar >= 32
    s.key(at, note(lo), .40 if big else .33, 5.5)
    if bar % 2 == 0: [s.strings(at, m_, 8*b+3.5, .07 if big else .055, 3) for m_ in (note(lo)+12, u[0], u[2]-(0 if big else 12))]
    if not thin: [s.key(at+(k*1.5+.5)*b, u[k % 3], .16+.04*big, 2.2) for k in range(3)]
    if bar >= 2 and bar < 34: seq(s, at, b, (mel if big else low)[bar % 8], .46 if big else .38, 3.4)
    if bar % 4 == 1: s.bell(at+3*b, note("E6"), .035, .45); s.bell(at+3.5*b, note("A5"), .03, -.45)
    if big: drum(s, at, .34, 58, 28, 3.6, .10); drum(s, at+3*b, .16, 58, 30, 5, .08)
s.save("music_venus_3", 8.)
j = json.load(open(OUT_+"sounds.json"))
j["tube_rumble"] = {"sounds": [{"name": "pocketsun:tube_rumble", "stream": True}]}; j["implosion"] = {"sounds": ["pocketsun:implosion"], "subtitle": "subtitles.pocketsun.implosion"}
j["music_venus"]["sounds"] = [{"name": f"pocketsun:music_venus_{k}", "stream": True, "volume": .8} for k in (1, 2, 3)]
json.dump(j, open(OUT_+"sounds.json", "w"), indent=1, ensure_ascii=False); print("tubes audio ok")
