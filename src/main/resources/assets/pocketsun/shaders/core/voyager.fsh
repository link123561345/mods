#version 150

// Снимки «Вояджера». Path.x - номер снимка, Path.y - сколько строк уже пришло, Path.z - без меток на стекле, Path.w - наезд
uniform float Time;
uniform float Aspect;
uniform vec2 Look;
uniform vec4 Path;

in vec2 uv;
in vec4 tint;

out vec4 fragColor;

float hash(vec3 p) {
    p = fract(p * 0.1031);
    p += dot(p, p.zyx + 31.32);
    return fract((p.x + p.y) * p.z);
}

vec3 hash3(vec3 p) {
    p = fract(p * vec3(0.1031, 0.1030, 0.0973));
    p += dot(p, p.yxz + 33.33);
    return fract((p.xxy + p.yxx) * p.zyx);
}

float noise(vec3 p) {
    vec3 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(hash(i), hash(i + vec3(1,0,0)), f.x), mix(hash(i + vec3(0,1,0)), hash(i + vec3(1,1,0)), f.x), f.y),
               mix(mix(hash(i + vec3(0,0,1)), hash(i + vec3(1,0,1)), f.x), mix(hash(i + vec3(0,1,1)), hash(i + vec3(1,1,1)), f.x), f.y), f.z);
}

float fbm(vec3 p, int octaves) {
    float v = 0.0, a = 0.5, sum = 0.0;
    for (int i = 0; i < octaves; i++) {
        v += a * noise(p);
        sum += a;
        p = p * 2.03 + 17.1;
        a *= 0.5;
    }
    return v / sum;
}

vec3 stars(vec3 d, float density, float seed, float amount) {
    vec3 p = d * density, cell = floor(p), r = hash3(cell + seed);
    if (r.x > amount) return vec3(0.0);
    vec3 at = normalize(cell + 0.3 + 0.4 * hash3(cell + seed + 9.0)) * density;
    float q = length(at - p), mag = pow(r.y, 7.0), size = 0.035 + 0.05 * mag;
    vec3 tone = r.z < 0.25 ? vec3(1.0, 0.62, 0.38) : r.z < 0.6 ? vec3(1.0, 0.93, 0.82) : vec3(0.68, 0.80, 1.0);
    return tone * (0.12 + 5.0 * mag) * exp(-q * q / (size * size));
}

vec3 heaven(vec3 s) {
    vec3 st = stars(s, 42.0, 1.0, 0.18) + stars(s, 95.0, 21.0, 0.26) * 0.7;
    vec3 pole = normalize(vec3(0.42, 0.30, 0.80));
    float cloud = fbm(s * 3.5 + 4.0, 4), band = exp(-pow(dot(s, pole) * 3.4, 2.0));
    float lanes = smoothstep(0.42, 0.66, fbm(s * 6.0 + 11.0, 4)) * exp(-pow(dot(s, pole) * 7.0, 2.0));
    return pow(st, vec3(0.6)) * 0.9 + mix(vec3(0.10, 0.11, 0.17), vec3(0.24, 0.18, 0.15), cloud) * band * cloud * (1.0 - 0.8 * lanes);
}

// Марс с высоты: моря песка, каньон, шапки. green - насколько планета ожила

vec3 turn(vec3 p, float a) {
    return vec3(p.x * cos(a) - p.z * sin(a), p.y, p.x * sin(a) + p.z * cos(a));
}

// пересечение с шаром: x - расстояние, y - есть ли
vec2 ball(vec3 rd, vec3 c, float r) {
    float b = dot(c, rd), q = b * b - dot(c, c) + r * r;
    return q > 0.0 && b > 0.0 ? vec2(b - sqrt(q), 1.0) : vec2(0.0);
}

vec3 star(vec3 rd, vec3 at, float size) {
    float a = acos(clamp(dot(rd, at), -1.0, 1.0));
    vec3 q = normalize(rd - at * dot(rd, at));
    float flame = fbm(q * 2.6 + vec3(Time * 0.05, 0.0, Time * 0.10), 5);
    vec3 c = vec3(1.0, 0.72, 0.36) * exp(-max(0.0, a - size) * (9.0 - 5.0 * flame)) * 1.1 + vec3(1.0, 0.86, 0.62) * exp(-max(0.0, a - size) * 34.0) * 1.3;
    if (a < size) {
        float cell = fbm(rd * 46.0 + Time * 0.04, 5);
        c = mix(vec3(1.0, 0.55, 0.16), vec3(1.0, 0.96, 0.80), smoothstep(0.25, 0.70, cell)) * (1.15 + 0.5 * (1.0 - a / size)) + 0.25;
        if (size < 0.05) c = vec3(3.0, 2.8, 2.4);
    }
    return c;
}

// Юпитер: пояса, которые закручивают друг друга, и пятно
vec3 jupiter(vec3 n, vec3 sun) {
    vec3 p = turn(n, Time * 0.06);
    float lat = p.y, lon = atan(p.z, p.x);
    vec2 spot = vec2((mod(lon - 3.2 + 3.14159, 6.28318) - 3.14159) * 0.9, (lat + 0.32) * 1.9);
    float eye = length(spot), swirl = exp(-eye * eye * 14.0);
    vec3 q = vec3(p.x * 2.2, lat * 7.0 + 1.0 * (fbm(vec3(p.x * 4.0, lat * 13.0, p.z * 4.0 + Time * 0.03), 5) - 0.5) + 0.5 * (fbm(vec3(p.x * 12.0, lat * 34.0, p.z * 12.0), 4) - 0.5) + swirl * sin(atan(spot.y, spot.x) * 2.0 + eye * 22.0) * 0.9, p.z * 2.2);
    float band = 0.5 + 0.32 * sin(q.y * 2.1) + 0.20 * sin(q.y * 5.3 + 1.0) + 0.10 * sin(q.y * 11.0 + 2.0), fine = fbm(vec3(p.x * 3.0, q.y * 2.6, p.z * 3.0), 5);
    vec3 c = mix(vec3(0.55, 0.33, 0.21), vec3(0.95, 0.88, 0.76), smoothstep(0.22, 0.82, band * 0.75 + fine * 0.3));
    c = mix(c, vec3(0.78, 0.52, 0.32), smoothstep(0.55, 0.75, fine) * 0.5);
    c = mix(c, vec3(0.80, 0.30, 0.16), smoothstep(0.34, 0.16, eye) * 0.85);
    // Малое Красное Пятно догоняет Большое чуть южнее
    vec2 jr = vec2((mod(lon - 3.95 + 3.14159, 6.28318) - 3.14159) * 0.9, (lat + 0.55) * 1.9);
    float small = length(jr) + 0.03 * sin(atan(jr.y, jr.x) * 2.0 + length(jr) * 40.0 - Time * 0.3);
    c = mix(c, vec3(0.97, 0.90, 0.80), smoothstep(0.24, 0.17, small) * 0.7);
    c = mix(c, vec3(0.84, 0.33, 0.18), smoothstep(0.16, 0.09, small) * 0.9);
    c = mix(c, vec3(0.52, 0.50, 0.50), smoothstep(0.62, 0.95, abs(lat)) * 0.6);
    return c * (0.015 + 1.25 * smoothstep(-0.08, 0.9, dot(n, sun)));
}

// лунки с валами: по одной в клетке, соседей проверять не надо. x - дно, y - вал
vec2 pock(vec3 p, float seed) {
    vec3 c = floor(p), r = hash3(c + seed);
    float size = 0.12 + 0.20 * r.y, d = length(p - c - 0.5 - 0.30 * (hash3(c + seed + 5.0) - 0.5)) / size;
    return r.x > 0.6 ? vec2(0.0) : vec2(smoothstep(1.0, 0.6, d), exp(-pow((d - 1.0) * 6.0, 2.0)));
}

// поверхность тел: 0 - Церера, 1 - Ио, 2 - Европа, 3 - Ганимед, 4 - Каллисто, 5 - Титан, 6 - Рея, 7 - Япет, 8 - Мимас, 9 - Энцелад, 10 - Тефия, 11 - Диона
vec3 moon(vec3 n, vec3 sun, float kind) {
    float a = fbm(n * 2.6 + kind * 7.0, 5), b = fbm(n * 9.0 + kind * 3.0, 4);
    vec2 big = pock(n * 3.4 + kind, 3.0), small = pock(n * 9.0 + kind, 8.0);
    vec3 c;
    if (kind < 0.5) {
        c = mix(vec3(0.24, 0.23, 0.22), vec3(0.40, 0.38, 0.36), a) * (1.0 - 0.30 * big.x + 0.35 * big.y - 0.2 * small.x + 0.25 * small.y);
        float spot = length(n - normalize(vec3(0.35, 0.33, 0.88)));
        c = mix(c, vec3(1.25), smoothstep(0.075, 0.035, spot) + 0.7 * smoothstep(0.040, 0.020, length(n - normalize(vec3(0.46, 0.31, 0.84)))));
    } else if (kind < 1.5) {
        c = mix(vec3(0.90, 0.74, 0.28), vec3(0.96, 0.90, 0.62), smoothstep(0.35, 0.62, a));
        c = mix(c, vec3(0.72, 0.36, 0.12), smoothstep(0.55, 0.75, b) * 0.6 + smoothstep(0.55, 1.0, abs(n.y)) * 0.5);
        c = mix(c, vec3(0.95, 0.95, 0.90), smoothstep(0.62, 0.72, fbm(n * 4.0 + 31.0, 4)) * 0.7);
        vec2 hot = pock(n * 4.6, 21.0);
        c = mix(c, vec3(0.78, 0.22, 0.08), hot.y * 0.8);
        c = mix(c, vec3(0.10, 0.07, 0.05), smoothstep(0.55, 1.0, hot.x));
        c += vec3(1.0, 0.35, 0.05) * smoothstep(0.96, 1.0, hot.x) * 0.5;
    } else if (kind < 2.5) {
        c = mix(vec3(0.76, 0.74, 0.70), vec3(0.94, 0.95, 0.97), a);
        float w = 0.0;
        for (int i = 0; i < 3; i++) {
            vec3 q = n * (2.2 + 1.7 * float(i)) + 13.0 * float(i);
            w += smoothstep(0.022, 0.004, abs(fbm(q, 2) - 0.5)) * (0.9 - 0.2 * float(i));
        }
        c = mix(c, vec3(0.50, 0.26, 0.16), min(1.0, w) * 0.85);
        c = mix(c, vec3(0.58, 0.40, 0.30), smoothstep(0.58, 0.70, b) * 0.45);
    } else if (kind < 3.5) {
        float dark = smoothstep(0.47, 0.53, a);
        c = mix(vec3(0.60, 0.57, 0.53), vec3(0.30, 0.26, 0.23), dark) * (0.85 + 0.3 * b);
        c += (1.0 - dark) * 0.07 * sin(dot(n, normalize(vec3(floor(a * 14.0) - 5.0, 3.0, 2.0))) * 90.0);
        c = mix(c, vec3(0.92, 0.93, 0.95), smoothstep(0.80, 0.96, abs(n.y)) * 0.6 + small.y * 0.4 + big.y * 0.2);
    } else if (kind > 4.5) {
        float wisp = pow(1.0 - abs(2.0 * fbm(n * 3.1 + kind * 5.0 + 0.35 * b, 4) - 1.0), 7.0);
        if (kind < 5.5) {
            // Титан закрыт туманом: видны только пояса дымки и сиреневая шапка
            c = mix(vec3(0.74, 0.45, 0.17), vec3(0.95, 0.69, 0.34), 0.5 + 0.35 * n.y + 0.30 * (fbm(n * vec3(2.0, 6.0, 2.0) + Time * 0.01, 4) - 0.5));
            c = mix(c, vec3(0.60, 0.44, 0.40), smoothstep(0.72, 0.95, n.y) * 0.6);
        } else if (kind < 7.5 && kind > 6.5) {
            // Япет: одна половина чёрная, другая белая, по экватору хребет
            float side = n.x * 1.1 + 0.55 * (a - 0.5) + 0.45 * (b - 0.5) - 0.25 * abs(n.y);
            c = mix(vec3(0.86, 0.83, 0.78), vec3(0.085, 0.062, 0.050), smoothstep(-0.05, 0.10, side)) * (1.0 - 0.25 * big.x + 0.20 * big.y + 0.12 * small.y);
            c *= 1.0 + 0.55 * exp(-pow(n.y / 0.018, 2.0)) - 0.40 * exp(-pow((n.y + 0.035) / 0.016, 2.0));
        } else {
            float ice = kind < 6.5 ? 0.62 : kind < 8.5 ? 0.66 : kind < 9.5 ? 0.95 : kind < 10.5 ? 0.82 : 0.68;
            c = mix(vec3(0.80, 0.79, 0.77), vec3(1.0, 1.0, 1.02), a) * ice * (1.0 - 0.24 * big.x + 0.20 * big.y - 0.16 * small.x + 0.16 * small.y);
            if (kind < 6.5) c = mix(c, vec3(0.96), wisp * 0.45);
            else if (kind < 8.5) {
                // Гершель: кратер в треть Мимаса с горкой посередине
                float h = length(n - normalize(vec3(-0.30, 0.10, 0.95)));
                c *= 1.0 - 0.45 * smoothstep(0.36, 0.28, h) * smoothstep(0.0, 0.16, h) + 0.35 * exp(-pow((h - 0.38) * 22.0, 2.0)) + 0.4 * exp(-h * h * 260.0);
            } else if (kind < 9.5) {
                float stripe = smoothstep(-0.45, -0.70, n.y) * smoothstep(0.55, 1.0, sin(n.x * 24.0 + 2.0 * b));
                c = mix(c, vec3(0.30, 0.62, 0.80), min(1.0, stripe * 0.8 + wisp * 0.22));
            } else if (kind < 10.5) {
                float ithaca = abs(n.x * 0.94 + 0.30 * n.y - 0.22 + 0.06 * (b - 0.5)), h = length(n - normalize(vec3(-0.55, 0.42, 0.72)));
                c *= 1.0 - 0.38 * smoothstep(0.035, 0.012, ithaca) - 0.25 * smoothstep(0.30, 0.24, h) + 0.25 * exp(-pow((h - 0.31) * 24.0, 2.0));
            } else c = mix(c * 0.86, vec3(1.05), min(1.0, wisp * 1.1) * smoothstep(-0.3, 0.4, n.x));
        }
    } else {
        c = mix(vec3(0.17, 0.14, 0.12), vec3(0.32, 0.27, 0.23), a) * (1.0 - 0.3 * small.x);
        vec2 tiny = pock(n * 19.0, 30.0);
        c += vec3(0.62, 0.60, 0.56) * (small.y * 0.5 + tiny.x * 0.35 + big.y * 0.25);
        float ring = length(n - normalize(vec3(-0.42, 0.28, 0.86)));
        c += vec3(0.5, 0.48, 0.44) * (exp(-ring * ring * 90.0) + 0.35 * smoothstep(0.62, 0.1, ring) * smoothstep(0.55, 1.0, sin(ring * 90.0)));
    }
    return c * (0.02 + 1.25 * smoothstep(-0.04, 0.85, dot(n, sun)));
}

float thr(float r, float at, float w, float s) {
    float m = max(w, s);
    return exp(-pow((r - at) / m, 2.0)) * w / m;
}

// кольца Сатурна: x - плотность, y - яркость, z - теплота. r в радиусах планеты, px - ширина точки, чтобы тонкие колечки не рябили
vec3 ringlet(float r, float px) {
    if (r < 1.11 || r > 2.36) return vec3(0.0);
    float n = 0.0, a = 0.55, f = 34.0;
    for (int i = 0; i < 6; i++) {
        n += a * (noise(vec3(r * f, 3.1 + float(i) * 5.0, 7.7)) - 0.5) * 2.0 * (1.0 - smoothstep(0.30, 1.0, f * px));
        a *= 0.74;
        f *= 2.3;
    }
    float s = max(px, 0.0009), d = 0.0, l = 0.0, w = 0.0;
    #define STEP_(e) smoothstep(e - s, e + s, r)
    // D и C: прозрачная вуаль с яркими нитями
    d += 0.035 * STEP_(1.115) * (1.0 - STEP_(1.239));
    float c = STEP_(1.239) * (1.0 - STEP_(1.527)), cu = (r - 1.239) / 0.288;
float thread = thr(r, 1.290, 0.0030, s) + thr(r, 1.357, 0.0040, s) + thr(r, 1.431, 0.0028, s) + thr(r, 1.470, 0.0044, s) + thr(r, 1.495, 0.0040, s);
    d += c * (0.12 + 0.13 * cu + 0.10 * n + 0.34 * thread) * (1.0 - 0.95 * exp(-pow((r - 1.4525) / 0.0032, 2.0)));
    // B: самое плотное, почти сплошной лёд
    float bb = STEP_(1.527) * (1.0 - STEP_(1.951)), bu = (r - 1.527) / 0.424;
    d += bb * clamp(0.80 + 0.17 * smoothstep(0.18, 0.55, bu) + 0.24 * n * (1.0 - 0.45 * smoothstep(0.4, 0.8, bu)), 0.35, 1.0);
    // деление Кассини: щель Гюйгенса и слабые колечки в ней
    float k = STEP_(1.951) * (1.0 - STEP_(2.027));
    d += k * (0.10 + 0.10 * n + 0.10 * smoothstep(1.985, 2.02, r)) * STEP_(1.9605) * (1.0 - 0.9 * exp(-pow((r - 1.990) / 0.0022, 2.0)));
    // A: ровное, с волнами плотности, щелью Энке и щелью Килера
    float aa = STEP_(2.027) * (1.0 - STEP_(2.269)), wave = sin((r - 2.10) * (r - 2.10) * 26000.0) * (1.0 - smoothstep(0.0008, 0.0025, px));
    d += aa * clamp(0.60 + 0.12 * n + 0.05 * wave - 0.10 * smoothstep(2.10, 2.25, r), 0.0, 1.0) * (1.0 - smoothstep(0.0032 + s, 0.0022, abs(r - 2.2145))) * (1.0 - smoothstep(0.0012 + s, 0.0006, abs(r - 2.2653)));
    // F: одинокая нить снаружи
    d += 0.55 * exp(-pow((r - 2.3267) / max(0.0022, s), 2.0)) * min(1.0, 0.0022 / s + 0.35);
    l = c * (0.46 + 0.30 * cu + 0.5 * thread) + bb * (0.80 + 0.24 * bu + 0.42 * n) + k * (0.50 + 0.3 * n) + aa * (0.72 + 0.22 * n) + 0.8 * step(2.30, r) + 0.3 * step(r, 1.239);
    w = c * 0.55 + bb * (0.85 - 0.60 * bu + 0.75 * n) + k * 0.5 + aa * 0.30;
    return vec3(clamp(d, 0.0, 1.0), l, w);
}

// цвет точки колец on (от середины планеты, плоскость с нормалью up): a - непрозрачность
vec4 ringed(vec3 on, vec3 up, vec3 sun, vec3 rd, float px) {
    float r = length(on);
    vec3 g = ringlet(r, px);
    if (g.x <= 0.0) return vec4(0.0);
    float lit = dot(sun, up) * -dot(rd, up), high = abs(dot(sun, up));
    // тень планеты: тёплая кромка от света, который прошёл сквозь её воздух
    float along = dot(-on, sun), away = length(on + sun * along), shade = along > 0.0 ? smoothstep(0.970, 1.012, away) : 1.0;
    vec3 c = mix(vec3(0.90, 0.87, 0.82), vec3(0.96, 0.76, 0.52), clamp(g.z, 0.0, 1.0)) * g.y;
    // спицы в кольце B: тёмные лучи пыли бегут вокруг
    vec3 e = normalize(cross(up, vec3(0.31, 0.0, 0.95))), o = cross(up, e);
    float az = atan(dot(on, e), dot(on, o)), spoke = smoothstep(0.62, 0.80, fbm(vec3(cos(az - Time * 0.004) * 7.0, sin(az - Time * 0.004) * 7.0, r * 1.6), 4)) * smoothstep(1.60, 1.68, r) * smoothstep(1.92, 1.84, r);
    float front = (0.30 + 0.85 * sqrt(high)) * (1.0 - 0.28 * spoke), back = g.x > 0.0 ? 1.7 * g.x * exp(-2.6 * g.x) + 0.05 : 0.0;
    // навстречу Солнцу мелкая пыль колец вспыхивает
    float glow = pow(max(0.0, dot(rd, sun)), 26.0) * 0.8 * (1.0 - g.x);
    vec3 col = c * (lit > 0.0 ? front : back + 0.10) + vec3(1.0, 0.93, 0.80) * glow;
    col *= mix(0.012, 1.0, shade);
    col += vec3(0.55, 0.20, 0.07) * (along > 0.0 ? exp(-pow((away - 0.995) / 0.022, 2.0)) : 0.0) * 0.35 * g.y;
    return vec4(col, clamp(g.x * (0.92 + 0.35 * g.x), 0.0, 1.0));
}

// шар Сатурна: бледные пояса, шестиугольник на севере, тени колец
vec3 kronos(vec3 n, vec3 up, vec3 sun) {
    vec3 e = normalize(cross(up, vec3(0.31, 0.0, 0.95))), o = cross(up, e);
    float lat = dot(n, up), lon = atan(dot(n, e), dot(n, o)) + Time * 0.03, w = fbm(vec3(cos(lon) * 3.0, lat * 15.0, sin(lon) * 3.0), 5);
    float q = lat * 9.0 + 0.35 * (w - 0.5);
    vec3 c = mix(vec3(0.70, 0.54, 0.33), vec3(0.97, 0.87, 0.64), clamp(0.55 + 0.26 * sin(q * 2.3) + 0.16 * sin(q * 5.1 + 1.0) + 0.09 * sin(q * 11.0) + 0.35 * (w - 0.5), 0.0, 1.0));
    c = mix(c, vec3(0.88, 0.66, 0.42), exp(-lat * lat * 26.0) * 0.35);
    c = mix(c, vec3(0.50, 0.60, 0.66), smoothstep(0.72, 0.97, lat) * 0.75);
    float hexa = lat > 0.0 ? acos(clamp(lat, 0.0, 1.0)) : 9.0, side = mod(lon, 1.0472) - 0.5236;
    c = mix(c, vec3(0.84, 0.72, 0.46), exp(-pow((hexa * cos(side) - 0.225) / 0.012, 2.0)) * 0.7);
    c = mix(c, vec3(0.62, 0.44, 0.24), smoothstep(0.05, 0.02, hexa));
    float day = dot(n, sun), t = -lat / dot(sun, up);
    if (t > 0.0 && abs(dot(sun, up)) > 0.004) c *= 1.0 - 0.80 * ringlet(length(n + sun * t), 0.010).x * smoothstep(0.0, 0.10, day);
    return c * (0.012 + 1.12 * smoothstep(-0.05, 0.85, day));
}

// Сатурн целиком поверх фона: c - где он, r - его радиус, up - ось
vec3 saturnAt(vec3 back, vec3 rd, vec3 c, float r, vec3 up, vec3 sun) {
    vec2 h = ball(rd, c, r);
    vec3 color = back;
    float pole = dot(rd, up);
    if (h.y > 0.5) {
        vec3 n = (rd * h.x - c) / r;
        float day = dot(n, sun);
        color = kronos(n, up, sun) + vec3(0.95, 0.78, 0.50) * pow(1.0 - max(0.0, -dot(n, rd)), 3.0) * 0.22 * smoothstep(-0.15, 0.5, day);
    }
    if (abs(pole) > 0.0002) {
        float t = dot(c, up) / pole;
        vec3 on = (rd * t - c) / r;
        if (t > 0.0 && (h.y < 0.5 || t < h.x)) {
            float px = length(rd * t) / r * 0.0018 / max(0.03, abs(pole));
            vec4 g = ringed(on, up, sun, rd, px);
            color = mix(color, g.rgb, g.a);
        }
    }
    return color;
}


// лунный шар на месте c радиуса r, spin поворачивает его нужной стороной
vec3 globe(vec3 back, vec3 rd, vec3 c, float r, vec3 sun, float kind, float spin) {
    vec2 h = ball(rd, c, r);
    return h.y > 0.5 ? moon(turn((rd * h.x - c) / r, spin), turn(sun, spin), kind) : back;
}

// спутники Урана и Тритон: 0 - Миранда, 1 - Ариэль, 2 - Умбриэль, 3 - Титания, 4 - Оберон, 5 - Тритон, 6 - Протей
vec3 far_moon(vec3 n, vec3 sun, float kind) {
    float a = fbm(n * 2.8 + kind * 9.0, 5), b = fbm(n * 10.0 + kind * 4.0, 5);
    vec2 big = pock(n * 3.2 + kind * 2.0, 21.0), small = pock(n * 8.5 + kind, 28.0);
    float hole = (1.0 - 0.26 * big.x + 0.22 * big.y) * (1.0 - 0.18 * small.x + 0.18 * small.y);
    vec3 c;
    if (kind < 0.5) {
        c = mix(vec3(0.50, 0.50, 0.51), vec3(0.74, 0.74, 0.73), a) * hole;
        // короны Миранды: угловатые поля борозд, самая светлая с шевроном
        for (int i = 0; i < 3; i++) {
            vec3 at = normalize(i == 0 ? vec3(0.05, -0.05, 1.0) : i == 1 ? vec3(-0.80, 0.30, 0.52) : vec3(0.75, 0.52, 0.40));
            vec3 e = normalize(cross(at, vec3(0.2, 1.0, 0.1))), o = cross(at, e);
            vec2 q = vec2(dot(n, e), dot(n, o)); float s = dot(n, at) > 0.0 ? max(abs(q.x + 0.3 * q.y), abs(q.y)) + 0.012 * (b - 0.5) : 9.0, r = i == 0 ? 0.26 : 0.40;
            float in_ = smoothstep(r, r - 0.012, s);
            c = mix(c, vec3(0.42 + 0.30 * smoothstep(-0.3, 0.3, sin(s * 95.0)) + (i == 0 ? 0.20 * step(abs(q.x - abs(q.y) * 0.8), 0.05) : 0.0)) * (0.8 + 0.4 * b), in_);
        }
        float wall = n.x * 0.5 - n.y * 0.86 - 0.60 + 0.03 * (b - 0.5);
        c *= 1.0 + 0.6 * exp(-pow(wall / 0.02, 2.0)) - 0.5 * exp(-pow((wall - 0.035) / 0.02, 2.0));
    } else if (kind < 1.5) {
        c = mix(vec3(0.66, 0.65, 0.63), vec3(0.93, 0.92, 0.90), a) * hole;
        float rift = abs(fbm(n * vec3(2.2, 1.4, 2.2) + 40.0, 4) - 0.5);
        c *= 1.0 - 0.45 * smoothstep(0.022, 0.006, rift) + 0.25 * exp(-pow((rift - 0.030) / 0.007, 2.0));
    } else if (kind < 2.5) {
        c = mix(vec3(0.20, 0.20, 0.21), vec3(0.32, 0.32, 0.33), a) * hole;
        c = mix(c, vec3(0.86), exp(-pow((length(n - normalize(vec3(0.05, 0.86, 0.52))) - 0.13) / 0.022, 2.0)));
    } else if (kind < 3.5) {
        c = mix(vec3(0.44, 0.40, 0.37), vec3(0.66, 0.61, 0.57), a) * hole;
        float scarp = n.x * 0.86 + n.y * 0.42 - 0.38 + 0.10 * (a - 0.5);
        c *= 1.0 + 0.55 * exp(-pow(scarp / 0.014, 2.0)) - 0.45 * exp(-pow((scarp + 0.03) / 0.016, 2.0));
    } else if (kind < 4.5) {
        c = mix(vec3(0.36, 0.30, 0.28), vec3(0.56, 0.49, 0.46), a) * hole;
        for (int i = 0; i < 4; i++) {
            float d = length(n - normalize(hash3(vec3(float(i), 7.0, 2.0)) * vec3(1.6, 1.6, 0.5) + vec3(-0.8, -0.8, 0.6)));
            c = mix(c, vec3(0.80, 0.76, 0.73), 0.6 * smoothstep(0.34, 0.10, d) * (0.5 + b)); c = mix(c, vec3(0.09, 0.07, 0.07), smoothstep(0.075, 0.055, d));
        }
    } else if (kind > 5.5) {
        // Протей: почти чёрный, угловатый, с кратером Фарос в полдиска
        c = mix(vec3(0.17, 0.16, 0.155), vec3(0.31, 0.29, 0.275), a) * hole * hole;
        float f = length(n - normalize(vec3(-0.30, 0.34, 0.80)));
        c *= 1.0 - 0.45 * smoothstep(0.62, 0.50, f) * smoothstep(0.0, 0.40, f) + 0.45 * exp(-pow((f - 0.66) * 13.0, 2.0));
        c *= 0.86 + 0.28 * step(0.5, fract(a * 4.0 + n.x * 1.3));
    } else {
        // Тритон: розовая шапка с чёрными следами гейзеров и дынная корка
        float cap = n.y * -1.0 + 0.16 * (a - 0.5) + 0.10 * (b - 0.5), cell = fbm(n * 17.0, 3);
        c = mix(vec3(0.62, 0.63, 0.60), vec3(0.80, 0.80, 0.76), a) * (0.76 + 0.48 * smoothstep(0.42, 0.55, abs(cell - 0.5) * 2.0 + 0.3));
        c = mix(c, mix(vec3(0.98, 0.83, 0.77), vec3(1.0, 0.94, 0.90), b), smoothstep(0.02, 0.16, cap));
        for (int i = 0; i < 9; i++) {
            vec3 r = hash3(vec3(float(i), 3.0, 9.0)); vec2 q = n.xy - vec2(-0.55 + 1.0 * r.x, -0.30 - 0.45 * r.y);
            c *= 1.0 - 0.62 * exp(-pow(q.y / (0.010 + 0.05 * max(0.0, q.x)), 2.0)) * smoothstep(-0.008, 0.0, q.x) * smoothstep(0.24, 0.02, q.x) * step(0.0, n.z);
        }
        c *= 1.0 - 0.15 * small.x;
    }
    return c * (0.012 + 1.25 * smoothstep(-0.04, 0.8, dot(n, sun)));
}

vec3 distant(vec3 back, vec3 rd, vec3 c, float r, vec3 sun, float kind, float spin) {
    vec2 h = ball(rd, c, r);
    return h.y > 0.5 ? far_moon(turn((rd * h.x - c) / r, spin), turn(sun, spin), kind) : back;
}

float rim(vec3 rd, vec3 c, float r) {
    return (sqrt(max(0.0, dot(c, c) - pow(dot(c, rd), 2.0))) - r) / r;
}

// Уран: почти гладкий, к полюсу светлее, лежит на боку
vec3 uranus(vec3 n, vec3 up, vec3 sun) {
    float lat = dot(n, up), w = fbm(vec3(lat * 14.0, n.x * 1.5, n.y * 1.5), 4);
    vec3 c = mix(vec3(0.42, 0.74, 0.80), vec3(0.72, 0.92, 0.92), smoothstep(-0.2, 0.95, lat)) * (0.97 + 0.07 * sin(lat * 24.0) + 0.05 * (w - 0.5));
    c += vec3(0.8) * smoothstep(0.75, 0.9, fbm(vec3(n * vec3(9.0, 26.0, 9.0)), 4)) * 0.6;
    return c * (0.010 + 1.10 * smoothstep(-0.06, 0.95, dot(n, sun)));
}

// Нептун: синий, с Большим тёмным пятном и белыми перьями метанового льда
vec3 neptune(vec3 n, vec3 sun) {
    float lat = n.y, w = fbm(vec3(n.x * 3.0, lat * 13.0, n.z * 3.0), 5);
    vec3 c = mix(vec3(0.09, 0.20, 0.62), vec3(0.28, 0.50, 0.92), clamp(0.5 + 0.25 * sin(lat * 11.0 + 1.0) + 0.8 * (w - 0.5), 0.0, 1.0));
    vec2 q = vec2(n.x + 0.16, (n.y + 0.22) * 2.0); float d = length(q) + 0.05 * (w - 0.5), front = step(0.0, n.z);
    c = mix(c, vec3(0.04, 0.09, 0.34), smoothstep(0.30, 0.22, d) * 0.85 * front);
    c += vec3(0.95, 0.98, 1.0) * (exp(-pow((d - 0.31) / 0.028, 2.0)) * smoothstep(0.05, -0.5, q.y) * (0.4 + 0.9 * w) + 0.9 * exp(-pow((length(vec2(n.x - 0.14, (n.y + 0.56) * 2.6)) - 0.02) / 0.045, 2.0))) * front;
    float streak = smoothstep(0.60, 0.78, fbm(vec3(n.x * 3.2 + 5.0, lat * 30.0, n.z * 3.2), 5)) * smoothstep(0.55, 0.1, abs(lat + 0.1));
    c = mix(c, vec3(0.96, 0.98, 1.0), streak * 0.75);
    return c * (0.010 + 1.20 * smoothstep(-0.06, 0.9, dot(n, sun)));
}

// узкие тёмные кольца Урана
vec3 hoops(vec3 back, vec3 rd, vec3 c, float r, vec3 up, float gain) {
    float pole = dot(rd, up), t = dot(c, up) / pole;
    vec3 on = (rd * t - c) / r;
    vec2 h = ball(rd, c, r);
    if (t < 0.0 || h.y > 0.5 && t > h.x) return back;
    float q = length(on), px = clamp(fwidth(q), 0.0026, 0.02), v = 0.0;
    if (q > 2.1 || q < 1.6) return back;
    for (int i = 0; i < 6; i++) v += 0.34 * exp(-pow((q - 1.64 - 0.058 * float(i) - 0.02 * hash(vec3(float(i), 1.0, 4.0))) / px, 2.0));
    v += exp(-pow((q - 2.00) / max(px, 0.007), 2.0));
    return back + vec3(0.72, 0.74, 0.78) * v * gain;
}

vec3 frame(vec2 p, int i) {
    vec3 rd = normalize(vec3(p, -1.7)), color = vec3(0.004, 0.004, 0.008) + stars(rd, 70.0, 3.0 + float(i), 0.35) * 0.6;
    vec3 sun = normalize(vec3(-0.62, 0.34, 0.70));
    if (i == 0) {
        vec3 c = vec3(0.5, 0.0, -5.4); vec2 h = ball(rd, c, 1.9);
        if (h.y > 0.5) { vec3 n = (rd * h.x - c) / 1.9; color = jupiter(turn(n, 1.5), turn(sun, 1.5)) * (1.0 - 0.85 * smoothstep(0.075, 0.055, length(n - normalize(vec3(-0.30, 0.16, 0.9))))); }
        color = globe(color, rd, vec3(-0.35, 0.42, -3.0), 0.085, sun, 1.0, 0.4);
        color = globe(color, rd, vec3(-1.75, -0.35, -3.6), 0.085, sun, 2.0, 0.4);
    } else if (i == 1) {
        // Большое Красное Пятно вплотную: вихри внутри вихрей
        vec2 q = p * vec2(0.62, 1.0) + vec2(0.05, -0.05); float r = length(q * vec2(1.0, 1.35)), a = atan(q.y * 1.35, q.x), pull = exp(-r * r * 1.6);
        vec2 flow = p * vec2(1.4, 3.0) + 0.55 * vec2(fbm(vec3(p * vec2(1.6, 3.4), 2.0), 5), fbm(vec3(p * vec2(1.6, 3.4) + 9.0, 5.0), 5));
        float out_ = fbm(vec3(flow * vec2(1.1, 1.7), 8.0) + 0.9 * fbm(vec3(flow * 1.7, 1.0), 5), 6), in_ = fbm(vec3(cos(a + r * 9.0) * 2.4, sin(a + r * 9.0) * 2.4, r * 9.0), 6);
        color = mix(vec3(0.62, 0.36, 0.20), vec3(0.97, 0.90, 0.76), smoothstep(0.30, 0.68, out_ + 0.10 * sin(p.y * 5.0)));
        color = mix(color, vec3(0.98, 0.93, 0.84), exp(-pow((r - 0.70) / 0.09, 2.0)) * 0.75);
        color = mix(color, mix(vec3(0.66, 0.18, 0.08), vec3(0.93, 0.50, 0.28), smoothstep(0.3, 0.7, in_)), smoothstep(0.64, 0.50, r + 0.06 * (in_ - 0.5)));
        color *= 0.92 + 0.30 * (fbm(vec3(p * 9.0, 3.0), 5) - 0.5);
    } else if (i == 2) {
        // ночная сторона: тонкий серп, кольцо против света, молнии и сияние
        vec3 c = vec3(0.35, 0.1, -4.6), s = normalize(vec3(0.60, 0.16, -0.80)); vec2 h = ball(rd, c, 1.7);
        if (h.y > 0.5) {
            vec3 n = (rd * h.x - c) / 1.7;
            color = jupiter(turn(n, 0.6), turn(s, 0.6)) * 1.5 + vec3(0.75, 0.35, 0.95) * exp(-pow((length(n - vec3(0.08, 0.93, 0.36)) - 0.22 - 0.02 * sin(atan(n.x, n.z) * 9.0)) / 0.022, 2.0)) * 0.9;
            for (int k = 0; k < 7; k++) { vec3 r = hash3(vec3(float(k), 4.0, 6.0)); vec3 at = normalize(vec3(-0.65 + 1.0 * r.x, -0.6 + 1.0 * r.y, 0.75)); float d = length(n - at); color += vec3(0.75, 0.86, 1.0) * (exp(-d * d * 2600.0) + 0.25 * exp(-d * d * 260.0)) * (0.4 + r.z); }
        }
        float m = rim(rd, c, 1.7); color += vec3(1.0, 0.72, 0.45) * exp(-abs(m) * 90.0) * smoothstep(-0.2, 1.0, dot(normalize(rd * dot(c, rd) - c), s)) * 1.6;
        vec3 up = normalize(vec3(0.10, 1.0, 0.075)); float t = dot(c, up) / dot(rd, up); float q = length(rd * t - c) / 1.7;
        if (t > 0.0 && (h.y < 0.5 || t < h.x)) color += vec3(1.0, 0.70, 0.48) * smoothstep(1.55, 1.79, q) * smoothstep(1.82, 1.80, q) * 0.38;
    } else if (i == 3) {
        vec3 c = vec3(0.15, 0.0, -3.4); color = globe(color, rd, c, 1.22, sun, 1.0, 2.4);
        // шлейф вулкана Пеле на краю диска
        vec2 q = p - vec2(-0.98 * 0.62 + 0.07, 0.30); vec2 u = normalize(vec2(-0.86, 0.50)); float up = dot(q, u) + 0.02, side = dot(q, vec2(-u.y, u.x)), dome = length(vec2(side, max(0.0, up)));
        if (rim(rd, c, 1.22) > 0.0 && up > -0.10) color += vec3(0.55, 0.68, 1.0) * smoothstep(0.17, 0.15, dome) * (0.25 + 0.75 * smoothstep(0.08, 0.16, dome)) * 0.55;
    } else if (i == 4) color = globe(color, rd, vec3(-0.9, -0.55, -2.6), 1.45, normalize(vec3(-0.35, 0.55, 0.55)), 2.0, 0.9);
    else if (i == 5) color = globe(color, rd, vec3(0.0, 0.0, -3.4), 1.25, sun, 3.0, 0.4);
    else if (i == 6) color = globe(color, rd, vec3(0.5, -0.1, -2.9), 1.30, normalize(vec3(-0.85, 0.25, 0.42)), 4.0, 3.4);
    else if (i == 7) color = saturnAt(color, rd, vec3(0.0, 0.0, -5.0), 1.25, normalize(vec3(0.30, 0.92, 0.34)), normalize(vec3(-0.55, 0.42, 0.72)));
    else if (i == 8) {
        // против Солнца: планета затмевает его, кольца горят насквозь
        vec3 c = vec3(0.0, 0.05, -6.0), up = normalize(vec3(0.16, 0.95, 0.24)), s = normalize(vec3(0.04, 0.10, -1.0));
        color = saturnAt(color, rd, c, 1.35, up, s) * 1.9 + vec3(1.0, 0.70, 0.40) * exp(-abs(rim(rd, c, 1.35)) * 70.0) * 0.9;
        float t = dot(c, up) / dot(rd, up), q = length(rd * t - c) / 1.35;
        color += vec3(0.45, 0.60, 0.95) * exp(-pow((q - 2.95) / 0.22, 2.0)) * 0.14 * step(0.0, t);
        // между кольцами голубая искра - Земля
        color += vec3(0.7, 0.85, 1.0) * exp(-dot(p - vec2(-0.86, 0.17), p - vec2(-0.86, 0.17)) * 26000.0) * 1.2;
    } else if (i == 9) {
        vec3 up = normalize(vec3(0.05, 0.30, 0.95)), c = vec3(0.0, -0.15, -3.0);
        color = saturnAt(color, rd, c, 1.32, up, normalize(vec3(-0.60, 0.35, 0.60)));
    } else if (i == 10) color = globe(color, rd, vec3(0.0, 0.0, -3.4), 1.15, normalize(vec3(-0.75, 0.30, 0.55)), 8.0, 0.1);
    else if (i == 11) {
        vec3 c = vec3(0.05, 0.22, -3.6), s = normalize(vec3(-0.80, 0.10, 0.10)); color = globe(color, rd, c, 1.05, s, 9.0, 0.6);
        // фонтаны южного полюса
        float m = rim(rd, c, 1.05); vec2 q = p - vec2(0.02, -0.40);
        if (m > 0.0 && q.y < 0.05) for (int k = 0; k < 6; k++) { float a = -0.42 + 0.17 * float(k), x = q.x - 0.05 * (float(k) - 2.5) + a * q.y * 0.9; color += vec3(0.72, 0.86, 1.0) * exp(-pow(x / (0.010 - 0.11 * q.y), 2.0)) * exp(q.y * 4.2) * 0.42; }
    } else if (i == 12) color = globe(color, rd, vec3(0.1, 0.0, -3.4), 1.18, sun, 10.0, 0.0);
    else if (i == 13) {
        // Диона на фоне колец ребром
        vec3 c = vec3(1.3, 0.0, -7.5); color = saturnAt(color, rd, c, 2.5, normalize(vec3(0.02, 1.0, 0.004)), sun);
        color = globe(color, rd, vec3(-0.55, 0.05, -2.6), 0.62, sun, 11.0, -0.5);
    } else if (i == 14) color = globe(color, rd, vec3(-0.5, 0.0, -2.5), 1.12, normalize(vec3(-0.70, 0.45, 0.50)), 6.0, 1.2);
    else if (i == 15) {
        vec3 c = vec3(0.0, 0.0, -3.4), s = normalize(vec3(-0.75, 0.35, -0.30)); color = globe(color, rd, c, 1.12, s, 5.0, 0.0); float m = rim(rd, c, 1.12), day = smoothstep(-0.95, 0.75, dot(normalize(rd * dot(c, rd) - c), s));
        // слои дымки светятся вокруг тёмного диска
        color += vec3(1.0, 0.58, 0.20) * exp(-abs(m) * 30.0) * day * 0.75;
        if (m > 0.0) color += (vec3(0.45, 0.42, 1.0) * exp(-pow((m - 0.060) / 0.010, 2.0)) * 0.55 + vec3(0.36, 0.36, 0.85) * exp(-pow((m - 0.092) / 0.006, 2.0)) * 0.28) * day;
    } else if (i == 16) color = globe(color, rd, vec3(0.0, 0.0, -3.4), 1.22, normalize(vec3(-0.35, 0.30, 0.85)), 7.0, 0.35);
    else if (i == 17) {
        vec3 c = vec3(0.0, 0.0, -4.4), up = normalize(vec3(-0.90, 0.14, 0.42)); vec2 h = ball(rd, c, 1.45);
        if (h.y > 0.5) { vec3 n = (rd * h.x - c) / 1.45; color = uranus(n, up, sun) + vec3(0.6, 0.9, 1.0) * pow(1.0 - max(0.0, -dot(n, rd)), 3.0) * 0.18 * smoothstep(-0.1, 0.6, dot(n, sun)); }
    } else if (i == 18) {
        vec3 c = vec3(0.35, 0.0, -5.6), up = normalize(vec3(-0.93, 0.16, 0.34)); vec2 h = ball(rd, c, 1.15);
        if (h.y > 0.5) color = uranus((rd * h.x - c) / 1.15, up, sun);
        color = hoops(color, rd, c, 1.15, up, 0.55);
    } else if (i == 19) {
        // прощальный взгляд: бирюзовый серп
        vec3 c = vec3(-0.2, 0.0, -4.0), s = normalize(vec3(-0.80, 0.30, -0.55)); vec2 h = ball(rd, c, 1.5);
        if (h.y > 0.5) color = uranus((rd * h.x - c) / 1.5, normalize(vec3(-0.9, 0.14, 0.42)), s) * 1.4;
        color += vec3(0.55, 0.92, 1.0) * exp(-abs(rim(rd, c, 1.5)) * 45.0) * smoothstep(-0.1, 1.0, dot(normalize(rd * dot(c, rd) - c), s)) * 0.8;
    } else if (i < 25) {
        vec3 s = i == 20 ? normalize(vec3(-0.55, 0.45, 0.65)) : i == 22 ? normalize(vec3(-0.35, 0.50, 0.75)) : sun;
        color = distant(color, rd, vec3(i % 2 == 0 ? 0.12 : -0.12, 0.0, -3.4), 1.05 + 0.05 * float(i - 20), s, float(i - 20), 0.0);
    } else if (i == 25) {
        vec3 c = vec3(0.0, 0.0, -4.3); vec2 h = ball(rd, c, 1.55);
        if (h.y > 0.5) { vec3 n = (rd * h.x - c) / 1.55; color = neptune(n, sun) + vec3(0.35, 0.60, 1.0) * pow(1.0 - max(0.0, -dot(n, rd)), 3.0) * 0.35 * smoothstep(-0.1, 0.6, dot(n, sun)); }
    } else if (i == 26) {
        // перистые облака отбрасывают тени на синюю бездну
        vec2 q = vec2(p.x * 0.55 + p.y * 0.30, p.y * 1.0 - p.x * 0.22); float sh = 0.0, cl = 0.0;
        for (int k = 0; k < 4; k++) { float y = -0.62 + 0.42 * float(k), w = fbm(vec3(q.x * 2.4, float(k) * 4.0, 1.0), 5) - 0.5, f = 0.35 + 0.9 * fbm(vec3(q.x * 5.0 + 2.0, q.y * 34.0, float(k)), 5); cl += exp(-pow((q.y - y - 0.30 * w) / (0.045 + 0.02 * float(k % 2)), 2.0)) * f; sh += exp(-pow((q.y - y - 0.30 * w + 0.075) / 0.05, 2.0)); }
        color = mix(vec3(0.10, 0.24, 0.66), vec3(0.24, 0.46, 0.90), fbm(vec3(q.x * 1.6, q.y * 7.0, 3.0), 5)) * (1.0 - 0.42 * min(1.0, sh)); color = mix(color, vec3(0.95, 0.98, 1.0), clamp(cl * 1.1, 0.0, 1.0)); color *= 1.05 - 0.35 * p.x;
    } else if (i == 27) {
        vec3 c = vec3(0.6, 0.45, -4.6), s = normalize(vec3(0.62, 0.55, -0.50)); vec2 h = ball(rd, c, 1.7);
        if (h.y > 0.5) color = neptune((rd * h.x - c) / 1.7, s) * 1.4;
        color += vec3(0.35, 0.58, 1.0) * exp(-abs(rim(rd, c, 1.7)) * 50.0) * smoothstep(-0.1, 1.0, dot(normalize(rd * dot(c, rd) - c), s)) * 0.9;
        color = distant(color, rd, vec3(-1.05, -0.95, -3.4), 0.20, s, 5.0, 0.0) * 1.0;
    } else if (i == 28) color = distant(color, rd, vec3(0.0, 0.35, -2.9), 1.45, normalize(vec3(-0.45, -0.10, 0.80)), 5.0, 0.0);
    else {
        // бледная голубая точка в луче рассеянного света
        color = vec3(0.022, 0.018, 0.020);
        for (int k = 0; k < 4; k++) { float x = p.x + 0.16 * p.y - (-0.85 + 0.52 * float(k) + 0.06 * float(k * k)); color += mix(vec3(0.34, 0.22, 0.13), vec3(0.16, 0.24, 0.20), float(k) / 3.0) * exp(-pow(x / (0.10 + 0.03 * float(k)), 2.0)) * (0.55 + 0.15 * p.y); }
        vec2 q = p - vec2(0.34, 0.06); color += vec3(0.60, 0.80, 1.0) * (exp(-dot(q, q) * 9000.0) * 1.5 + exp(-dot(q, q) * 500.0) * 0.10);
    }
    return color;
}

void main() {
    vec2 p = (uv - 0.5) * 2.0 * vec2(Aspect, 1.0) * (1.0 - 0.09 * Path.w);
    int i = int(Path.x + 0.5);
    vec3 color;
    if (Path.x < -0.5) {
        // снимка ещё нет: помехи и бегущая полоса
        float n = hash(vec3(floor(uv * vec2(180.0 * Aspect, 180.0)), floor(Time * 12.0)));
        color = vec3(0.05, 0.08, 0.10) * (0.5 + n) + vec3(0.10, 0.25, 0.30) * exp(-pow((fract(uv.y + Time * 0.12) - 0.5) * 9.0, 2.0)) * 0.6;
    } else {
        color = frame(p, i);
        color = color / (0.86 + 0.40 * color);
        // передача: строки приходят сверху вниз, за границей ещё шум
        float row = 1.0 - uv.y, edge = Path.y * 1.02;
        if (row > edge) color = vec3(0.03, 0.05, 0.06) * (0.4 + hash(vec3(floor(uv * vec2(160.0, 90.0)), floor(Time * 10.0))));
        color += vec3(0.4, 0.9, 1.0) * exp(-pow((row - edge) * 160.0, 2.0)) * step(Path.y, 0.995) * 0.8;
        if (Path.z < 0.5) {
            // чёрные метки на стекле камеры, как на настоящих снимках
            vec2 g = fract(p * 2.6 + 0.5) - 0.5;
            color *= 1.0 - 0.55 * smoothstep(0.022, 0.012, length(g));
            color += (hash(vec3(gl_FragCoord.xy, 3.0)) - 0.5) * 0.030;
        }
        color *= 1.0 - 0.10 * dot(uv - 0.5, uv - 0.5) * 2.0;
    }
    fragColor = vec4(color, 1.0);
}
