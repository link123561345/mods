"""5.0.0: перерисовка самых простых рисунков. Запускается последним и берёт палитру из прежней картинки, поэтому цвета материалов не меняются."""
import numpy as np, os
from PIL import Image
T5 = "/".join(["src", "main", "resources", "assets", "pocketsun", "textures"])+"/"
def pal5(n, k=6, kind="block"):
    """Палитра рисунка от тёмного к светлому, k ступеней."""
    a = np.array(Image.open(T5+f"{kind}/{n}.png").convert("RGBA"))[:16].reshape(-1, 4); a = a[a[:, 3] > 200][:, :3].astype(float); a = a[np.argsort(a @ np.array([.3, .59, .11]))]
    # ступени равномерны по яркости, а не по числу точек: иначе у рисунка из трёх красок половина ступеней совпадёт
    L = a @ np.array([.3, .59, .11]); u = np.array([a[np.abs(L-v) < 4].mean(0) for v in np.linspace(np.quantile(L, .01), np.quantile(L, .99), k) if (np.abs(L-v) < 4).any()]); at = np.linspace(0, len(u)-1, k); i = np.minimum(at.astype(int), max(0, len(u)-2)); f = (at-i)[:, None]
    return list(u[i]*(1-f)+u[np.minimum(i+1, len(u)-1)]*f)
def grow(p, lo=.72, hi=1.18):
    """Края палитры чуть шире: тень и блик, которых раньше не было."""
    return [np.array(p[0])*lo*np.array([.94, .92, 1.06])]+list(p)+[np.clip(np.array(p[-1])*hi+6, 0, 255)]
def put5(kind, n, a, al=None):
    a = np.clip(np.round(a), 0, 255).astype("uint8"); al = np.full((16, 16), 255, "uint8") if al is None else (np.asarray(al)*255).astype("uint8") if np.max(al) <= 1 else np.asarray(al).astype("uint8")
    Image.fromarray(np.dstack([a, al]), "RGBA").save(T5+f"{kind}/{n}.png")
def H5(x): return np.array([int(x[k:k+2], 16) for k in (0, 2, 4)], float)
def tn5(cell, r):
    g = r.random((cell, cell)); y, x = np.mgrid[:16, :16]/16*cell; i, j = y.astype(int), x.astype(int); f, h = y-i, x-j; f, h = f*f*(3-2*f), h*h*(3-2*h); w = lambda a, b: g[a % cell, b % cell]
    return (w(i, j)*(1-h)+w(i, j+1)*h)*(1-f)+(w(i+1, j)*(1-h)+w(i+1, j+1)*h)*f
def idx(lv, p): lv = np.clip(np.round(lv), 0, len(p)-1).astype(int); return np.array(p)[lv]
def tor(a, b): d = np.abs(a-b); return np.minimum(d, 16-d)

def rock5(p, seed, n=7, flat=.62, crack=.9, gr=.28):
    """Скол: гранёные куски с бликом сверху слева, тенью снизу справа и тонкими трещинами между ними. Стыкуется сам с собой."""
    r = np.random.default_rng(seed); q = r.random((n, 2))*16; tone = r.normal(0, .75, n); y, x = np.mgrid[:16, :16]; wob = (tn5(4, r)-.5)*3
    d = np.stack([np.sqrt((tor(x+wob*.6, a)*flat)**2+tor(y+wob, b)**2) for a, b in q]); o = np.argsort(d, 0); near = o[0]; gap = np.take_along_axis(d, o[1:2], 0)[0]-np.take_along_axis(d, o[:1], 0)[0]
    lit = np.zeros((16, 16))
    for yy in range(16):
        for xx in range(16):
            a, b = q[near[yy, xx]]; dx, dy = (xx-a+8) % 16-8, (yy-b+8) % 16-8; lit[yy, xx] = -(dx*.55+dy)*.30
    mid = (len(p)-1)/2; lv = mid+tone[near]+np.clip(lit, -1.3, 1.5)+r.normal(0, gr, (16, 16)); lv = np.where(gap < crack, np.minimum(lv-1.5, mid-1.2), lv)
    return idx(lv, p)
def layer5(p, seed, bands=4, wave=1.3, gr=.3):
    """Пласты: неровные слои разной толщины, у каждого светлая кромка сверху и тень под ней, местами выбоины."""
    r = np.random.default_rng(seed); edge = np.sort(r.choice(np.arange(0, 16), bands, replace=False)); tone = r.normal(0, .9, bands); y, x = np.mgrid[:16, :16]; w = np.round(wave*np.sin((x+r.random()*16)*2*np.pi/16)+(tn5(4, r)-.5)*2.2).astype(int); yy = (y+w) % 16
    k = np.searchsorted(edge, yy, "right")-1; top = (yy-edge[k]) % 16; mid = (len(p)-1)/2; h = np.array([(edge[(i+1) % bands]-edge[i]) % 16 or 16 for i in range(bands)])[k]
    lv = mid+tone[k]+np.where(top == 0, 1.3, 0)+np.where(top == h-1, -1.6, 0)+r.normal(0, gr, (16, 16)); pit = (tn5(8, r) > .80) & (top > 0); lv = np.where(pit, lv-1.4, lv); return idx(lv, p)
def grit5(p, seed, stones=7, wind=0.):
    """Реголит: мелкая зернистая пыль, в ней лежат камешки с бликом и тенью, пятна посветлее."""
    r = np.random.default_rng(seed); y, x = np.mgrid[:16, :16]; mid = (len(p)-1)/2; lv = mid+(tn5(4, r)-.5)*3.4+(tn5(8, r)-.5)*1.6+r.normal(0, .62, (16, 16))
    if wind: lv += wind*np.sin((y*2+1.6*np.sin(x*2*np.pi/16)+tn5(4, r)*2)*2*np.pi/16*1.0+seed)
    for _ in range(stones):
        a, b, w = r.integers(0, 16), r.integers(0, 16), r.integers(1, 4); q = r.normal(.2, .6)
        for i in range(w): lv[b, (a+i) % 16] = mid+2.4+q-(i == w-1)*.8; lv[(b+1) % 16, (a+i) % 16] = mid-.2+q if w > 1 and i < w-1 else lv[(b+1) % 16, (a+i) % 16]; lv[(b+(2 if w > 1 else 1)) % 16, (a+i) % 16] = mid-2.6
    return idx(lv, p)
def dune5(p, seed, k=3):
    """Песок: рябь от ветра с острым светлым гребнем и мягкой подветренной тенью."""
    r = np.random.default_rng(seed); y, x = np.mgrid[:16, :16]; ph = (y+1.5*np.sin((x+seed)*2*np.pi/16)+1.0*np.sin((2*x+seed*3)*2*np.pi/16)+(tn5(4, r)-.5)*2)*k/16; f = ph-np.floor(ph); mid = (len(p)-1)/2
    return idx(mid+1.7-3.0*f+np.where(f < .14, .9, 0)+r.normal(0, .3, (16, 16)), p)
def ice5(p, seed):
    """Лёд: белые изломы внутри, гладкие грани и редкие пузырьки."""
    r = np.random.default_rng(seed); a = rock5(p, seed, 5, .8, .35, .12); y, x = np.mgrid[:16, :16]
    for _ in range(3):
        px, py, dx, dy = r.integers(0, 16), r.integers(0, 16), r.choice([-1, 1]), r.choice([.5, 1, 2])
        for k in range(r.integers(4, 9)): a[int(py+k*dy) % 16, int(px+k*dx) % 16] = p[-1]; a[int(py+k*dy+1) % 16, int(px+k*dx) % 16] = p[1+(k % 2)]
    for _ in range(4): a[r.integers(0, 16), r.integers(0, 16)] = p[-1]
    return a
def has(n, kind="block"): return os.path.exists(T5+f"{kind}/{n}.png")
def every(name, f, seed, k=6, **kw):
    p = grow(pal5(name, k))
    for v in range(4):
        m = name if v == 0 else f"{name}_{v}"
        if has(m): put5("block", m, f(p, seed+v*17, **kw))
# --- породы
for n, f, s, kw in (("mars_regolith", grit5, 11, {}), ("mars_sand", dune5, 21, {}), ("mars_stone", layer5, 31, {}), ("ochre_stone", layer5, 41, {"bands": 5}), ("pale_stone", layer5, 51, {"bands": 5}), ("mars_basalt", rock5, 61, {}),
                    ("salt_crust", rock5, 71, {"n": 6, "flat": .9, "crack": .7}), ("mars_ice", ice5, 81, {}), ("venus_basalt", rock5, 91, {"n": 8}), ("mercury_basalt", rock5, 101, {"n": 6}), ("deimos_slate", layer5, 111, {"bands": 5, "wave": .8})):
    if has(n): every(n, f, s, **kw)
# --- полированный камень: широкая фаска, вторая тонкая канавка внутри, косой отблеск
def polish5(p, seed):
    r = np.random.default_rng(seed); y, x = np.mgrid[:16, :16]; m = (len(p)-1)/2; lv = m+(tn5(4, r)-.5)*1.1+r.normal(0, .16, (16, 16)); d = (x+y) % 32; lv += np.where((d > 9) & (d < 13), .8, 0)+np.where(d == 15, .7, 0)
    e = np.minimum.reduce([x, y, 15-x, 15-y]); tl = (x < 15-y); lv = np.where(e == 0, m+np.where(tl, 1.8, -2), lv); lv = np.where(e == 2, lv+np.where(tl, -1.1, .9), lv)
    for a, b in ((0, 0), (15, 15)): lv[a, b] = m+(2.8 if a == 0 else -2.8)
    return idx(lv, p)
for n in ("polished_mars_stone", "polished_mars_basalt", "polished_venus_basalt", "polished_mercury_basalt"):
    if has(n): put5("block", n, polish5(grow(pal5(n, 5), .7, 1.25), 7))
# --- торцы колонн: круглое сечение со ступенями и клиньями по углам
def cap5(p, seed, core=None):
    r = np.random.default_rng(seed); y, x = np.mgrid[:16, :16]-7.5; d = np.sqrt(x*x+y*y); an = np.arctan2(y, x); m = (len(p)-1)/2; lv = np.full((16, 16), m-.6)+r.normal(0, .2, (16, 16)); lit = -(x+y)/11
    lv = np.where(d < 7.6, m+.8+lit, lv); lv = np.where(np.abs(d-6.1) < .55, m-1.6-lit, lv); lv = np.where(d < 5.5, m+.3+.35*np.sign(np.sin(an*8)), lv); lv = np.where(np.abs(d-3.2) < .5, m-1.6-lit, lv); lv = np.where(d < 2.7, m+1.4+lit, lv)
    e = np.maximum(np.abs(x), np.abs(y)); lv = np.where(e > 7, m+np.where(x+y < 0, 1.4, -1.8), lv); a = idx(lv, p)
    if core is not None: a[d < 2.2] = H5(core[0]); a[d < 1.2] = H5(core[1])
    return a
for n, core in (("mars_pillar_top", None), ("frost_pillar_top", ("c8f4ff", "ffffff")), ("sun_pillar_top", ("fff0a8", "fffce8")), ("clay_urn_top", ("2a1416", "120a10"))):
    if has(n): put5("block", n, cap5(grow(pal5(n, 5)), 3, core))
if has("mine_beam_top"):
    p = grow(pal5("mine_beam_top", 5)); y, x = np.mgrid[:16, :16]-7.5; d = np.maximum(np.abs(x), np.abs(y))*.55+np.sqrt(x*x+y*y)*.45; r = np.random.default_rng(4); lv = 3+1.3*np.sin(d*2.4+(tn5(4, r)-.5)*2.4)+r.normal(0, .2, (16, 16)); lv[7:9, 9:15] -= 1.6; lv[np.maximum(np.abs(x), np.abs(y)) > 7] = 1; put5("block", "mine_beam_top", idx(lv, p))
# --- металл: швы, заклёпки, потёртые кромки, следы грязи
def metal5(p, seed, seams=(8,), cols=(8,), rivet=True, wear=.5):
    r = np.random.default_rng(seed); y, x = np.mgrid[:16, :16]; m = (len(p)-1)/2; lv = m+(tn5(4, r)-.5)*.9+np.where(r.random((16, 16)) < .10, .5, 0)-np.clip((y % 8)-5, 0, 2)*.18
    ys, xs = [0]+list(seams), [0]+list(cols)
    for s_ in ys: lv[s_] = m+1.5+(r.random(16) < wear*.5)*.7; lv[s_-1] = m-1.9
    for s_ in xs: lv[:, s_] = np.maximum(lv[:, s_], m+1.0); lv[:, s_-1] = np.minimum(lv[:, s_-1], m-1.7)
    if rivet:
        for s_ in ys:
            for c in xs:
                for q in (2, (16//len(xs))-3): lv[(s_+2) % 16, (c+q) % 16] = m+2; lv[(s_+3) % 16, (c+q) % 16] = m-1.6
    for _ in range(3):
        a, b = r.integers(1, 15), r.integers(2, 14)
        for k in range(r.integers(2, 4)): lv[(b+k) % 16, a] -= .8
    return idx(lv, p)
STEEL5 = [H5(c) for c in ("16141c", "2b2834", "3b3846", "504d5b", "6a6875", "8b8994", "aeadb5")]
WHITE5 = [H5(c) for c in ("6e7080", "9a9cac", "b8bac8", "cfd1dc", "e2e4ec", "f4f6fa", "ffffff")]
if has("cargo_orange"): put5("block", "cargo_orange", metal5([H5(c) for c in ("6e2a14", "a04a18", "c4641e", "e07c28", "f09a3c", "fbb858", "ffd890")], 5, (), ()))
if has("cargo_dark"):
    a = metal5(STEEL5[:6], 6, (4, 8, 12), (), False); a[2, ::4] = STEEL5[5]; put5("block", "cargo_dark", a)
if has("rocket_plating"): put5("block", "rocket_plating", metal5(WHITE5, 8, (8,), (8,)))
if has("hull_tiles"):
    a = metal5(STEEL5, 9, (8,), (8,), False); y, x = np.mgrid[:16, :16]; a[((x+y) % 4 == 0) & (x % 8 > 1) & (x % 8 < 6) & (y % 8 > 1) & (y % 8 < 6)] = STEEL5[5]; a[((x+y) % 4 == 1) & (x % 8 > 1) & (x % 8 < 6) & (y % 8 > 1) & (y % 8 < 6)] = STEEL5[2]; put5("block", "hull_tiles", a)
if has("machine_bottom"):
    a = metal5(STEEL5[:6], 10, (), ()); 
    for yy in range(4, 12): a[yy, 4:12] = STEEL5[1] if yy % 2 else STEEL5[4]
    put5("block", "machine_bottom", a)
if has("maglev_plate"):
    a = metal5(STEEL5[:6], 12, (3, 13), (), False); a[7:9, 1::5] = H5("5ad8ff"); a[7:9, 2::5] = H5("1d5c80"); put5("block", "maglev_plate", a)
for n, c in (("maglev_magnet", ("bff4ff", "4cc8f4", "1a6c98")), ("maglev_magnet_stop", ("ffffff", "d8dcf4", "8088a8")), ("maglev_magnet_load", ("d0ffd8", "58ec80", "1c8444")), ("maglev_magnet_unload", ("fff0c0", "ffa838", "a05810"))):
    if not has(n): continue
    a = metal5(WHITE5[:6], 13, (4, 8, 12), (), False)
    for yy in range(16): a[yy, 6] = a[yy, 9] = STEEL5[2]; a[yy, 5] = a[yy, 10] = WHITE5[0]; a[yy, 7] = H5(c[1] if yy % 4 else c[0]); a[yy, 8] = H5(c[0] if yy % 4 == 2 else c[1] if yy % 4 != 3 else c[2])
    put5("block", n, a)
if has("cable"):
    a = np.zeros((16, 16, 3)); 
    for yy in range(16):
        for xx in range(16): k = yy; a[yy, xx] = STEEL5[1 if k in (0, 15) else 4 if k in (1, 9) else 2 if k in (5, 14) else 3]
        if 6 <= yy <= 8: a[yy] = H5(("ffcf70", "f0a02c", "a8601c")[yy-6])
    for xx in (0, 1, 8, 9): a[:, xx] = a[:, xx]*.62+STEEL5[5]*.38*(1 if xx % 8 == 0 else .55)
    put5("block", "cable", a)
if has("forge_cold"):
    a = rock5([H5(c) for c in ("0c0c10", "16161c", "202028", "2c2a32", "3a3438", "54423a")], 14, 6, .8, .8); 
    for yy, xx in ((4, 5), (9, 11), (12, 3)): a[yy, xx] = H5("a8481c"); a[yy, xx-1] = H5("5c2414")
    put5("block", "forge_cold", a)
if has("wind_blade"):
    a = np.array(Image.open(T5+"block/wind_blade.png").convert("RGB")).astype(float); y, x = np.mgrid[:16, :16]; a *= (1.05-.20*(x/15))[..., None]; a[:, 7] *= .86; a[:, 8] = np.clip(a[:, 8]*1.06, 0, 255); a[(y % 5 == 2) & ((x == 3) | (x == 12))] *= .7; put5("block", "wind_blade", a)

# ================================================================ предметы
def ink(al, a, dark):
    """Контур: крайние точки темнеют, у нижних тень гуще."""
    out = a.copy(); q = np.pad(al, 1); 
    for y in range(16):
        for x in range(16):
            if al[y, x] and not (q[y, x+1] and q[y+2, x+1] and q[y+1, x] and q[y+1, x+2]): out[y, x] = dark if not (q[y+2, x+1] and q[y+1, x+2]) else np.array(dark)*.62+a[y, x]*.38
    return out
def paint(p, rows, extra=None):
    """Рисунок по строкам: цифра - ступень палитры, буква - особый цвет, точка - пусто."""
    a = np.zeros((16, 16, 3)); al = np.zeros((16, 16)); off = (16-len(rows))//2
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c != ".": al[y+off, x] = 1; a[y+off, x] = p[int(c)] if c.isdigit() else H5(extra[c])
    return a, al
BAR = ["................", "........0000....", "......00666500..", "....0066555540..", "..00665555443210", ".066555544432210", ".065554444322110", ".054444432221100", ".04333222111100.", ".0322111110000..", ".00111100.......", "...000.........."]
MARK = {"titanium": (("a", 5, 6), ("a", 6, 6), ("a", 7, 5), ("a", 8, 5)), "phobosite": (("d", 5, 5), ("d", 7, 6), ("d", 9, 5), ("d", 11, 4), ("d", 4, 8)), "tungsten": (("d", 6, 5), ("d", 6, 6), ("d", 9, 4), ("d", 9, 5)), "refractory": (("e", 4, 9), ("e", 6, 9), ("e", 8, 8), ("e", 10, 7)),
        "nickel": (("a", 6, 5), ("d", 7, 6), ("a", 9, 4), ("d", 10, 5)), "rhenium": (("a", 7, 4), ("a", 6, 5), ("a", 7, 6), ("a", 8, 5)), "chromium": (("a", 4, 6), ("a", 5, 6), ("a", 9, 4), ("a", 10, 4), ("a", 4, 7)), "iridium": (("a", 5, 5), ("a", 7, 5), ("a", 9, 4), ("d", 6, 6), ("d", 8, 5)), "solar_steel": (("s", 6, 5), ("s", 7, 5), ("s", 8, 5), ("s", 7, 4), ("s", 7, 6), ("s", 5, 6), ("s", 9, 4))}
for n in ("titanium", "phobosite", "tungsten", "refractory", "nickel", "rhenium", "chromium", "iridium", "solar_steel"):
    if not has(n+"_ingot", "item"): continue
    q = pal5(n+"_ingot", 7, "item"); a, al = paint(q, BAR)
    for c, x, y in MARK[n]: a[y+2, x] = q[6]*.4+153 if c == "a" else q[1] if c == "d" else H5("ffb040" if c == "e" else "e8901c")
    put5("item", n+"_ingot", a, al)
if has("stellar_alloy", "item"):
    q = pal5("stellar_alloy", 7, "item"); a, al = paint(q, BAR)
    for x, y in ((5, 6), (6, 5), (6, 6), (6, 7), (7, 6), (10, 5), (11, 7)): a[y+1, x] = H5("ff9c30" if (x, y) == (6, 6) or x > 8 else "ffd060")
    put5("item", "stellar_alloy", a, al)
# слиток висмута радужный: его лесенку не трогаем, только ступени острее
RAWS = {"raw_phobosite": 1, "raw_tungsten": 2, "raw_core": 3, "raw_bismuth": 4, "raw_rhenium": 5, "raw_chromium": 6, "raw_nickel": 7, "raw_titanium": 8, "raw_iridium": 9}
def nugget(p, seed, host):
    """Кусок руды: три-четыре гранёных обломка разного размера, между ними тёмная порода, на гранях искры."""
    r = np.random.default_rng(seed*7+1); a = np.zeros((16, 16, 3)); al = np.zeros((16, 16)); z = np.full((16, 16), -9.); y, x = np.mgrid[:16, :16]; pos = [(5.2, 9.6, 3.9), (10.4, 9.8, 3.7), (8+r.normal(0, .8), 5.4, 3.4), (7.8, 11.6, 2.4)]
    for k, (cx, cy, rad) in enumerate(pos):
        cx += r.normal(0, .5); cy += r.normal(0, .4); an = r.random()*6; sides = int(r.integers(5, 7)); th = np.arctan2(y-cy, x-cx)+an; w = 2*np.pi/sides; d = np.hypot(x-cx, y-cy)*np.cos((th % w)-w/2)/np.cos(w/2)*.93; inn = d < rad; h = rad-d+k*.4; face = np.floor(th/w); fa = face*w+w/2-an; lit = -(np.cos(fa)*.5+np.sin(fa)*.85)
        lv = 3+lit*2.0+(d < rad*.42)*1.1-(d < rad*.42)*lit*1.2; take = inn & (h > z); a = np.where(take[..., None], idx(lv, p), a); z = np.where(take, h, z); al = np.where(inn, 1, al)
    m = (al > 0) & (r.random((16, 16)) < .09) & (y > 7); a[m] = host
    a = ink(al, a, p[0]*.6); b = np.argwhere(al > 0); 
    for yy, xx in b[r.choice(len(b), 4)]: a[yy, xx] = np.clip(a[yy, xx]*1.25+22, 0, 255)
    return a, al
for n, s in RAWS.items():
    if n == "raw_bismuth" or not has(n, "item"): continue
    q = pal5(n, 7, "item"); a, al = nugget(q, s, H5("3a3230")); put5("item", n, a, al)
def sheet(p):
    """Лист металла в наклоне два к одному: ровный верх с косым отблеском, светлая кромка, толщина снизу, четыре заклёпки."""
    a = np.zeros((16, 16, 3)); al = np.zeros((16, 16)); W = (2, 4, 6, 8, 8, 6, 4, 2)
    for k, w in enumerate(W):
        for x in range(8-w, 8+w):
            edge = x < 8-w+2 or x >= 8+w-2; g = (x+k*2) % 16; lv = 6 if edge and k < 4 else 5 if edge else 5 if 7 <= g < 10 else 4 if x+k < 13 else 3; a[k+2, x] = p[lv]; al[k+2, x] = 1
    for x in range(16):
        y0 = int(np.argwhere(al[:, x] > 0).max())
        for d in (1, 2, 3): a[y0+d, x] = p[0] if d == 3 else p[2 if x < 8 else 1]; al[y0+d, x] = 1
    for x, y in ((7, 4), (3, 5), (12, 6), (8, 7)): a[y, x] = p[1]
    return a, al
for n in ("refractory_plate", "phobosite_plate", "tungsten_plate", "copper_plate", "iron_plate", "titanium_plate", "solar_steel_plate"):
    if has(n, "item"): put5("item", n, *sheet(pal5(n, 7, "item")))
HEAP = ["......00........", ".....0650.......", "....065430..00..", "....0543200650..", ".00..0321065430.", "0650.0000543210.", "06540066003210..", "0543206554000...", ".03210654320650.", "..00005432106540", ".065003321054320", ".05432000.003210", "..0321......000.", "...000.........."]
CRYST = ["................", "......00........", ".....0650.......", ".....065400.....", "....00654065....", "...06505430540..", "...065054305430.", "..0654054206430.", "..0654043206420.", ".006540432054200", "0650543032054065", "0543054302043054", ".043204320320432", ".003203210210320", "...0000000000000"]
FLAKE = ["................", ".......0000.....", "...000065540....", "..065506544200..", ".06554305320650.", ".05443206006543.", "..0320065505430.", ".00000655430320.", "0655406544320000", "06544305432006540", "0544320032006543", ".003200000054432", "....0065400432.0", "....0543200000..", ".....00000......"]
for n, rows, sp in (("graphite", FLAKE, "a8b4c4"), ("silicon", CRYST, "f4fbff"), ("sulfur", HEAP, "fffde0")):
    if not has(n, "item"): continue
    q = {"graphite": [H5(k_) for k_ in ("0c0d12", "1b1e26", "2a2f3a", "3b424f", "525b6a", "707b8c", "9aa6b6")], "silicon": [H5(k_) for k_ in ("1c2836", "34475a", "4f6a80", "7290a6", "98b6c8", "bfd8e4", "e8f6fc")], "sulfur": [H5(k_) for k_ in ("5c4208", "94700e", "c09a18", "e0bc28", "f2d848", "faec78", "fffbc0")]}[n]
    a, al = paint(q, [r_[:16] for r_ in rows]); put5("item", n, a, al)
print("textures5 ok")
