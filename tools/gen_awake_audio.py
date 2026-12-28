"""3.4.0: голоса марсиан, пробуждение во льду и мелодия посёлка «Новый берег»."""
exec(open("tools/gen_mars_songs2.py").read().split("# ---------------------------------------------------------------- 4.")[0])
import json, soundfile as sf_
OUT_ = "src/main/resources/assets/pocketsun/"
def write(name, x, sr, top=.85):
    x = np.asarray(x, "float32"); x = x/np.abs(x).max()*top
    with sf_.SoundFile(OUT_+f"sounds/{name}.ogg", "w", sr, 1 if x.ndim == 1 else 2, format="OGG", subtype="VORBIS") as o:
        for k in range(0, len(x), 4096): o.write(x[k:k+4096].astype("float32"))
# --- голос: мягкие гласные, два тона сразу, как у птицы
VR = 32000; vr = np.random.default_rng(340)
VOW = {"a": (760, 1250, 2600), "o": (460, 860, 2500), "u": (330, 720, 2300), "e": (520, 1800, 2600), "i": (300, 2200, 3000)}
def voice(name, sylls, f0):
    parts = []
    for v, d, up in sylls:
        n = int(d*VR); t = np.arange(n)/VR; k = t/d; f = f0*(1+up*np.sin(np.pi*k))*(1+.012*np.sin(2*np.pi*5.4*t)); ph = 2*np.pi*np.cumsum(f)/VR; x = np.zeros(n)
        for h in range(1, 26):
            g = sum(a*np.exp(-((f0*h-F)/(70+F*.09))**2) for a, F in zip((1, .62, .28), VOW[v])); x += (g+.012)*np.sin(ph*h)/h**.35
        x += .16*np.sin(ph*3.01+1.5*np.sin(2*np.pi*31*t))*np.exp(-((k-.3)/.25)**2)          # второй тон, щебет
        x += .03*np.convolve(vr.standard_normal(n), np.ones(5)/5, "same"); ev_ = np.clip(k/.16, 0, 1)**.7*np.clip((1-k)/.3, 0, 1); parts += [x*ev_, np.zeros(int(.03*VR))]
    x = np.concatenate(parts+[np.zeros(int(.35*VR))]); wet = x.copy()
    for dl, g in ((.043, .28), (.071, .22), (.113, .15), (.19, .09)): q = int(dl*VR); wet[q:] += x[:-q]*g
    write(name, wet, VR, .6)
voice("martian_1", [("o", .20, .10), ("a", .30, .16)], 150); voice("martian_2", [("i", .13, .08), ("u", .24, -.10), ("a", .22, .05)], 158); voice("martian_3", [("a", .16, .06), ("e", .34, .22)], 146)
voice("martian_4", [("u", .34, .14)], 140); voice("martian_5", [("e", .12, .05), ("o", .14, .12), ("i", .28, -.12)], 162)
# --- лёд: стук снизу, треск, и хор из пяти голосов поднимается к свету
n = int(13*VR); t = np.arange(n)/VR; x = np.zeros((n, 2)); X = np.fft.rfft(vr.standard_normal(n)); fq = np.fft.rfftfreq(n, 1/VR)
def band_(c, w): b_ = np.fft.irfft(X*np.exp(-((fq-c)/w)**2), n); return b_/b_.std()
low, crk = band_(46, 16), band_(2600, 1300)
x += (low*.16*np.clip(t/2, 0, 1)*np.clip((13-t)/4, 0, 1))[:, None]
for at in (.25, .95, 1.65, 2.35): q = np.clip(t-at, 0, None); x += ((t > at)*np.sin(2*np.pi*(72*q-14*q*q))*np.exp(-q*9)*.75)[:, None]                      # стук изнутри
for k in range(60):
    at = (2.7+vr.random()*2.6) if k < 46 else 5.4+vr.random()*3; q = np.clip(t-at, 0, None); g = .12+.5*vr.random()**2; pan = vr.random(); f1 = 1500+2600*vr.random()
    c__ = (t > at)*g*np.exp(-q*(30+60*vr.random()))*(crk*.35+np.sin(2*np.pi*f1*q)*.5); x[:, 0] += c__*(1-pan); x[:, 1] += c__*pan
for k, (m_, at) in enumerate(((50, 3.4), (57, 4.1), (62, 4.8), (66, 5.5), (69, 6.2), (74, 7.2), (78, 8.4))):
    f = 440*2**((m_-69)/12); ev_ = np.clip((t-at)/2.6, 0, 1)**1.4*np.clip((12.6-t)/3.6, 0, 1); s_ = np.zeros(n)
    for h in range(1, 14): F = f*h; g = np.exp(-((F-620)/260)**2)+.55*np.exp(-((F-1050)/300)**2)+.18*np.exp(-((F-2500)/500)**2)+.02; s_ += g*np.sin(2*np.pi*F*t*(1+.0008*k)+h*k+.05*h*np.sin(2*np.pi*(4.6+.2*k)*t))
    pan = .5+.33*(-1)**k; x[:, 0] += s_*ev_*.10*(1-pan)*2; x[:, 1] += s_*ev_*.10*pan*2
wet = x.copy()
for dl, g in ((.081, .30), (.137, .26), (.223, .20), (.361, .15), (.55, .1)): q = int(dl*VR); wet[q:] += x[:-q, ::-1]*g
write("ice_wake", np.tanh(wet*.9), VR, .9)
# --- «Новый берег»: вальс в ре мажоре, колокольчик повторяет за клавишами
b = 60/88; s = Song(b*3*64+9); s.air(.002)
prog = [("D3", "A3 D4 F#4"), ("A2", "A3 C#4 E4"), ("B2", "F#3 B3 D4"), ("G2", "G3 B3 D4"), ("D3", "A3 D4 F#4"), ("E3", "G3 B3 E4"), ("G2", "B3 D4 G4"), ("A2", "A3 C#4 G4")]
one = "F#4:2 A4:1|E4:2 C#4:1|D4:1 F#4:1 B4:1|A4:3|F#4:1 A4:1 D5:1|B4:2 G4:1|A4:1 G4:1 E4:1|D4:3".split("|"); two_ = "D5:2 E5:1|C#5:2 A4:1|B4:1 D5:1 F#5:1|E5:2 D5:1|F#5:2 D5:1|E5:1 B4:1 G4:1|A4:2 B4:1|C#5:2 E5:1".split("|")
for bar in range(64):
    at = bar*3*b; lo, up = prog[bar % 8]; u = [note(q) for q in up.split()]; thin = bar < 8 or 40 <= bar < 48 or bar >= 60
    s.key(at, note(lo), .34, 3.4); [s.key(at+(k+1)*b, m_, .20 if thin else .25, 1.6) for k in (0, 1) for m_ in (u[1:] if k else u[:2])]
    if 4 <= bar < 62: seq(s, at, b, (one if (bar//8) % 3 != 2 else two_)[bar % 8] if bar != 61 else "D4:3", .46 if thin else .52, 2.6)
    if bar >= 16 and not thin and bar % 2 == 0: [s.strings(at, m_, 6*b+3, .065) for m_ in [note(lo)+12]+u[:2]]
    if (24 <= bar < 40 or 48 <= bar < 60) and bar % 2: seq(s, at+b*.5, b, two_[bar % 8].replace("5", "6").replace("4", "5"), .5, bell=True) if bar % 4 == 1 else seq(s, at, b, "A5:1 F#5:1 D5:1", bell=True)
    if 24 <= bar < 40 or 48 <= bar < 60: tick(s, at+b, .025, .3); tick(s, at+2*b, .02, -.3); drum(s, at, .09, noise=.08)
s.save("music_shore")
j = json.load(open(OUT_+"sounds.json"))
j["martian_voice"] = {"sounds": [f"pocketsun:martian_{k}" for k in range(1, 6)], "subtitle": "subtitles.pocketsun.martian_voice"}; j["ice_wake"] = {"sounds": [{"name": "pocketsun:ice_wake", "stream": True}]}
j["music_shore"] = {"sounds": [{"name": "pocketsun:music_shore", "stream": True, "volume": .8}]}
json.dump(j, open(OUT_+"sounds.json", "w"), indent=1, ensure_ascii=False); print("awake audio ok")
