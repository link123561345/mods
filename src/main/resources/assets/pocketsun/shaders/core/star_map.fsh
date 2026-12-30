#version 150

// Карта на пульте ракеты: планеты с настоящим светом, орбиты и дорога
uniform float Time;
uniform float Aspect;
uniform vec2 Look;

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
vec3 mars(vec3 n, vec3 sun, float green, float turn) {
    vec3 p = vec3(n.x * cos(turn) - n.z * sin(turn), n.y, n.x * sin(turn) + n.z * cos(turn));
    float tone = fbm(p * 2.6 + 4.0, 5), fine = fbm(p * 11.0, 4), high = fbm(p * 5.0 + 9.0, 4);
    vec3 c = mix(vec3(0.36, 0.15, 0.09), vec3(0.80, 0.43, 0.23), smoothstep(0.32, 0.64, tone * 0.75 + fine * 0.25));
    c = mix(c, vec3(0.90, 0.64, 0.42), smoothstep(0.58, 0.80, high) * 0.7);
    float cut = p.y + 0.12 + 0.05 * sin(atan(p.z, p.x) * 5.0) + 0.04 * (fine - 0.5);
    float gorge = smoothstep(0.035, 0.008, abs(cut)) * smoothstep(0.1, 0.6, p.x);
    c = mix(c, vec3(0.20, 0.07, 0.05), gorge * 0.75);
    float wet = 0.0;
    if (green > 0.25) {
        float sea = smoothstep(0.0, 0.02, 0.34 + 0.12 * green - tone * 0.8 - fine * 0.2) * smoothstep(0.25, 0.5, green);
        wet = max(sea, gorge * smoothstep(0.25, 0.4, green));
        float grass = smoothstep(0.0, 0.08, (green - 0.45) * 1.5 - abs(p.y) * 0.35 - fine * 0.30) * smoothstep(0.42, 0.6, green);
        c = mix(c, mix(vec3(0.13, 0.22, 0.09), vec3(0.40, 0.40, 0.20), fine), grass);
        c = mix(c, vec3(0.03, 0.14, 0.32), wet);
    }
    c = mix(c, vec3(0.94, 0.95, 0.98), smoothstep(0.0, 0.03, abs(p.y) + 0.05 * fine - 0.88 - 0.07 * green));
    float over = smoothstep(0.55, 0.75, fbm(p * vec3(3.0, 5.0, 3.0) + vec3(Time * 0.006, 0.0, 0.0), 5));
    c = mix(c, vec3(0.95), over * (0.10 + 0.75 * smoothstep(0.35, 0.9, green)));
    float day = dot(n, sun);
    c *= 0.030 + 1.25 * smoothstep(-0.08, 0.9, day) + 0.10 * smoothstep(-0.12, 0.1, day);
    c += vec3(0.9, 0.95, 1.0) * wet * (1.0 - over) * pow(max(0.0, day), 24.0) * 0.4;
    return c;
}

vec3 turn(vec3 p, float a) {
    return vec3(p.x * cos(a) - p.z * sin(a), p.y, p.x * sin(a) + p.z * cos(a));
}

// Венера: плотные облака тянутся косыми полосами, в разрывах тлеет поверхность, на ночной стороне молнии
vec3 venus(vec3 n, vec3 sun) {
    vec3 p = turn(n, Time * 0.05);
    float warp = fbm(p * 2.0 + vec3(0.0, Time * 0.01, 0.0), 4);
    float band = fbm(vec3(p.x * 1.4, p.y * 6.0 + 1.8 * abs(p.x) + warp * 2.2, p.z * 1.4), 6);
    vec3 c = mix(vec3(0.62, 0.38, 0.14), vec3(0.97, 0.84, 0.56), smoothstep(0.28, 0.68, band));
    c = mix(c, vec3(1.0, 0.95, 0.80), smoothstep(0.60, 0.80, warp) * 0.6);
    float day = dot(n, sun), gap = smoothstep(0.34, 0.24, band);
    c *= 0.02 + 1.25 * smoothstep(-0.15, 0.85, day);
    c += vec3(1.0, 0.32, 0.08) * gap * 0.35 * smoothstep(0.2, -0.3, day);
    // вспышка подсвечивает облака изнутри круглым пятном
    vec3 id = vec3(floor(Time * 3.0), 3.0, 7.0), at = normalize(hash3(id) - 0.5);
    float bolt = step(0.55, hash(id + 5.0)) * exp(-dot(p - at, p - at) * 60.0) * (0.5 + 0.5 * sin(Time * 60.0)) * smoothstep(0.1, -0.2, day);
    return c + vec3(0.7, 0.8, 1.0) * bolt * (0.3 + fbm(p * 14.0, 4));
}

// высота меркурианской поверхности: кратеры в кратерах
float scars(vec3 n) {
    float h = 0.12 * fbm(n * 6.0, 5);
    for (int k = 0; k < 4; k++) {
        float m = 2.4 * pow(1.9, float(k));
        vec3 q = n * m + 7.3 * float(k), c = floor(q);
        vec3 o = c + 0.25 + 0.5 * hash3(c);
        float w = 0.22 + 0.24 * hash(c + 2.0), e = length(q - o) / w;
        if (hash(c + 7.0) < 0.66) h += (e < 1.0 ? -0.55 * (1.0 - e * e) : 0.13 * exp(-(e - 1.0) * 5.0)) * w / m * 1.7;
    }
    return h;
}

vec3 mercury(vec3 n, vec3 sun) {
    vec3 p = turn(n, Time * 0.03), s = turn(sun, Time * 0.03);
    vec3 a = normalize(cross(p, vec3(0.2, 1.0, 0.1))), b = cross(p, a);
    float h = scars(p), e = 0.006;
    vec3 f = normalize(p - 1.6 * (a * (scars(p + a * e) - h) + b * (scars(p + b * e) - h)) / e * 0.35);
    float rays = smoothstep(0.62, 0.78, fbm(vec3(atan(p.x, p.z) * 6.0, p.y * 1.5, 2.0), 4));
    vec3 c = mix(vec3(0.24, 0.20, 0.18), vec3(0.60, 0.54, 0.48), fbm(p * 3.0 + 2.0, 5)) + 0.16 * rays;
    c = mix(c, vec3(0.42, 0.36, 0.52), smoothstep(0.60, 0.72, fbm(p * 5.0 + 20.0, 4)) * 0.45);
    return c * (0.02 + 1.7 * max(0.0, dot(f, s)) * smoothstep(-0.1, 0.2, dot(p, s)));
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


// тела: x, y, радиус, номер вида
uniform vec4 Body0; uniform vec4 Body1; uniform vec4 Body2; uniform vec4 Body3; uniform vec4 Body4; uniform vec4 Body5; uniform vec4 Body6; uniform vec4 Body7; uniform vec4 Body8; uniform vec4 Body9; uniform vec4 Body10; uniform vec4 Body11; uniform vec4 Body12; uniform vec4 Body13; uniform vec4 Body14; uniform vec4 Body15;
// пояс астероидов: внутренний и внешний край, выбран ли
uniform vec4 Belt;
// пояс Койпера за Нептуном: так же
uniform vec4 Kuiper;
// середина орбит, их сплющенность, подсвеченная орбита
uniform vec4 Core;
uniform vec4 OrbA;
uniform vec4 OrbB;
// откуда светит солнце, вид карты, насколько ожил Марс
uniform vec4 Star;
// отмеченное тело и сила отметки
uniform vec4 Pick;
// путь ракеты: откуда, куда
uniform vec4 Path;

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

// карлики пояса Койпера: 0 - Плутон, 1 - Харон, 2 - Хаумеа, 3 - Макемаке, 4 - Эрида, 5 - их маленькие спутники
vec3 dwarf(vec3 n, vec3 sun, float kind) {
    float a = fbm(n * 2.7 + kind * 11.0, 5), b = fbm(n * 9.5 + kind * 5.0, 5), front = smoothstep(-0.05, 0.20, n.z);
    vec2 big = pock(n * 3.3 + kind * 3.0, 41.0), small = pock(n * 8.8 + kind, 48.0);
    float hole = (1.0 - 0.24 * big.x + 0.20 * big.y) * (1.0 - 0.16 * small.x + 0.16 * small.y);
    vec3 c;
    if (kind < 0.5) {
        // Плутон: светлое сердце, тёмное пятно Ктулху вдоль экватора, желтоватый север
        c = mix(vec3(0.52, 0.40, 0.31), vec3(0.80, 0.67, 0.53), a) * hole;
        c = mix(c, vec3(0.86, 0.75, 0.55), smoothstep(0.45, 0.85, n.y + 0.2 * (b - 0.5)) * 0.7);
        float belt = smoothstep(0.30, 0.10, abs(n.y + 0.20 + 0.10 * sin(n.x * 4.0)) + 0.34 * (b - 0.5) + 0.25 * (a - 0.5));
        c = mix(c, vec3(0.235, 0.115, 0.075) * (0.7 + 0.6 * b), belt * (1.0 - 0.75 * smoothstep(0.05, 0.60, n.x) * front));
        vec2 q = (n.xy - vec2(0.16, 0.02)) / 0.50 * mat2(0.96, 0.27, -0.27, 0.96) + 0.16 * vec2(a - 0.5, b - 0.5);
        float h = dot(q, q) - 1.0, heart = smoothstep(0.10, -0.10, h * h * h - q.x * q.x * q.y * q.y * q.y) * front;
        float west = smoothstep(0.10, -0.06, q.x), cell = pow(1.0 - abs(2.0 * fbm(n * 26.0, 3) - 1.0), 9.0);
        c = mix(c, mix(vec3(0.92, 0.82, 0.70) * (0.84 + 0.30 * b), vec3(0.99, 0.94, 0.84) * (1.0 - 0.10 * cell), west), heart);
        // горы из водяного льда по западному берегу
        c *= 1.0 - 0.35 * smoothstep(0.45, 0.60, b) * exp(-pow((h + 0.02) / 0.10, 2.0)) * west * front;
    } else if (kind < 1.5) {
        // Харон: серый, красная шапка Мордор и каньон поперёк всего шара
        c = mix(vec3(0.38, 0.37, 0.37), vec3(0.62, 0.60, 0.58), a) * hole;
        c = mix(c, vec3(0.52, 0.50, 0.49) * (0.9 + 0.2 * b), smoothstep(-0.02, -0.16, n.y + 0.08 * (a - 0.5)) * 0.7);
        c = mix(c, vec3(0.40, 0.215, 0.150) * (0.8 + 0.5 * b), smoothstep(0.52, 0.86, n.y + 0.22 * (b - 0.5)));
        float rift = n.y - 0.04 - 0.13 * sin(n.x * 3.0 + 0.6) - 0.34 * (fbm(n * 5.0 + 3.0, 5) - 0.5), wide = 0.020 + 0.050 * a;
        c *= 1.0 - 0.55 * exp(-pow(rift / wide, 2.0)) * (0.6 + 0.8 * b) + 0.28 * exp(-pow((rift + wide * 1.9) / 0.020, 2.0)) - 0.22 * smoothstep(0.022, 0.004, abs(fbm(n * vec3(3.0, 5.0, 3.0) + 9.0, 4) - 0.5)) * smoothstep(0.30, 0.05, abs(rift));
    } else if (kind < 2.5) {
        // Хаумеа: чистый кристаллический лёд и одно тёмно-красное пятно
        c = mix(vec3(0.72, 0.74, 0.78), vec3(0.97, 0.98, 1.0), a) * (0.90 + 0.10 * hole) * (0.92 + 0.16 * b);
        c = mix(c, vec3(0.42, 0.17, 0.12), smoothstep(0.42, 0.20, length(n - normalize(vec3(0.42, 0.10, 0.88))) + 0.12 * (b - 0.5)) * 0.85);
        c += 0.12 * pow(1.0 - abs(2.0 * fbm(n * 14.0, 3) - 1.0), 10.0);
    } else if (kind < 3.5) {
        // Макемаке: ржавый метановый лёд с тёмными тёплыми пятнами
        c = mix(vec3(0.62, 0.36, 0.25), vec3(0.93, 0.68, 0.50), a) * (0.92 + 0.08 * hole);
        c = mix(c, vec3(1.0, 0.86, 0.70), smoothstep(0.55, 0.78, b) * 0.5);
        c = mix(c, vec3(0.22, 0.12, 0.10), smoothstep(0.62, 0.74, fbm(n * 3.6 + 31.0, 4)) * 0.8);
    } else if (kind < 4.5) {
        // Эрида: белее свежего снега, трещины едва видны
        c = mix(vec3(0.84, 0.84, 0.84), vec3(1.02, 1.01, 0.98), a) * (0.95 + 0.05 * hole);
        c *= 1.0 - 0.13 * smoothstep(0.060, 0.0, abs(fbm(n * 4.6 + 60.0, 5) - 0.5)) * smoothstep(0.40, 0.65, a) + 0.10 * (b - 0.5) - 0.06 * smoothstep(0.5, 0.7, b);
    } else c = mix(vec3(0.30, 0.29, 0.29), vec3(0.60, 0.58, 0.56), a) * hole;
    return c * (0.010 + 1.25 * smoothstep(-0.04, 0.8, dot(n, sun)));
}

vec3 rocky(vec3 n, vec3 sun, float kind) {
    vec3 a = normalize(cross(n, vec3(0.2, 1.0, 0.1))), b = cross(n, a), q = n * 0.62 + kind;
    float h = scars(q), e = 0.01;
    vec3 f = normalize(n - 1.3 * (a * (scars(q + a * e * 0.62) - h) + b * (scars(q + b * e * 0.62) - h)) / e * 0.55);
    vec3 c = kind < 9.5 ? mix(vec3(0.26, 0.25, 0.25), vec3(0.54, 0.51, 0.48), fbm(n * 4.0, 4)) : mix(vec3(0.40, 0.32, 0.25), vec3(0.70, 0.59, 0.46), fbm(n * 3.0, 4));
    return c * (0.03 + 1.6 * max(0.0, dot(f, sun)));
}

// мёртвая Земля: чёрная кора в сетке раскалённых трещин
vec3 earth(vec3 n, vec3 sun) {
    vec3 p = turn(n, Time * 0.04), e = normalize(vec3(-0.45, 0.42, 0.79));
    float cell = abs(fbm(p * 2.6, 5) - 0.5), fine = abs(fbm(p * 6.0 + 4.0, 4) - 0.5), day = dot(n, sun), ang = acos(clamp(dot(n, e), -1.0, 1.0)) + 0.26 * (fbm(n * 5.0, 4) - 0.5);
    vec3 c = mix(vec3(0.09, 0.07, 0.065), vec3(0.32, 0.25, 0.21), fbm(p * 5.0, 4)) * (0.05 + 1.3 * smoothstep(-0.1, 0.9, day));
    c += vec3(1.0, 0.36, 0.08) * (smoothstep(0.035, 0.0, cell) * 1.2 + smoothstep(0.025, 0.0, fine) * 0.5) * (0.7 + 0.3 * sin(Time * 1.3 + p.x * 4.0));
    float hole = smoothstep(0.66, 0.60, ang);
    c = mix(c, mix(vec3(0.80, 0.14, 0.03), vec3(1.5, 1.0, 0.45), smoothstep(0.60, 0.05, ang)) * (0.55 + 0.8 * fbm(n * 9.0 + Time * 0.02, 4)), hole);
    return c + vec3(1.0, 0.44, 0.12) * exp(-abs(ang - 0.63) * 14.0) * 0.7;
}

// живая Земля после концовки: моря, материки, облака и огни городов на ночной стороне
vec3 alive(vec3 n, vec3 sun) {
    vec3 p = turn(n, Time * 0.03), q = p + 0.10 * vec3(fbm(p * 5.0, 3), fbm(p * 5.0 + 7.0, 3), 0.0);
    float land = smoothstep(0.50, 0.535, fbm(q * 1.9 + 3.7, 6)), dry = fbm(p * 4.0 + 11.0, 4), day = dot(n, sun), lit = 0.02 + 1.35 * smoothstep(-0.10, 0.85, day), pole = smoothstep(0.80, 0.90, abs(p.y) + 0.10 * dry);
    vec3 c = mix(mix(vec3(0.010, 0.055, 0.18), vec3(0.03, 0.20, 0.34), smoothstep(0.42, 0.51, fbm(q * 1.9 + 3.7, 4))), mix(vec3(0.07, 0.20, 0.05), vec3(0.42, 0.33, 0.17), smoothstep(0.46, 0.64, dry)), land);
    c = mix(c, vec3(0.88, 0.93, 0.98), pole);
    float cloud = smoothstep(0.52, 0.74, fbm(vec3(p.x * 2.4, p.y * 4.2, p.z * 2.4) + 0.35 * fbm(p * 6.0, 3) + Time * 0.004, 5));
    c = mix(c, vec3(0.95), cloud * 0.85) * lit;
    c += vec3(1.0, 0.70, 0.32) * land * (1.0 - cloud) * smoothstep(0.66, 0.80, fbm(p * 26.0, 3)) * smoothstep(0.06, -0.14, day) * 0.9;
    return c;
}

vec3 giant(vec3 n, vec3 sun, float kind) {
    vec3 p = turn(normalize(n * vec3(1.0, 1.0, 1.0)), Time * 0.05);
    float lat = kind < 6.5 ? p.y : kind < 7.5 ? p.x * 0.9 + p.y * 0.4 : p.y;
    float w = fbm(vec3(p.x * 2.0, lat * 9.0, p.z * 2.0), 4);
    vec3 c = kind < 6.5 ? mix(vec3(0.70, 0.55, 0.34), vec3(0.98, 0.89, 0.67), 0.5 + 0.5 * sin(lat * 19.0 + w * 3.0)) : kind < 7.5 ? mix(vec3(0.50, 0.78, 0.82), vec3(0.76, 0.95, 0.95), smoothstep(0.2, 0.8, w * 0.5 + 0.25 + 0.3 * lat)) : mix(vec3(0.12, 0.24, 0.66), vec3(0.36, 0.56, 0.98), smoothstep(0.25, 0.75, w));
    if (kind > 7.5) c = mix(c, vec3(0.9, 0.95, 1.0), smoothstep(0.66, 0.76, fbm(vec3(p.x * 3.0, lat * 16.0, p.z * 3.0) + 7.0, 4)) * 0.7);
    return c * (0.02 + 1.2 * smoothstep(-0.1, 0.9, dot(n, sun)));
}

vec3 light(vec4 b) {
    return Star.z > 0.5 ? normalize(vec3(Star.xy - b.xy, 0.42 * length(Star.xy - b.xy) + 0.04)) : normalize(vec3(-0.62, 0.45, 0.55));
}

// край тела: планеты круглые, спутники Марса угловатые
float edge(vec2 o, vec4 b) {
    // Хаумеа от быстрого вращения вытянута в яйцо и кувыркается
    if (b.w > 43.5 && b.w < 44.5) { float t = atan(o.y, o.x) - Time * 0.5, w = 0.72 + 0.28 * abs(cos(Time * 0.35)); return b.z * w * 0.62 / sqrt(pow(0.62 * cos(t), 2.0) + pow(w * sin(t), 2.0)); }
    if (b.w < 8.5 || b.w > 10.5) return b.z;
    float a = atan(o.y, o.x);
    return b.z * (0.86 + 0.20 * fbm(vec3(cos(a) * 1.3 + b.w, sin(a) * 1.3, 2.0), 3)) * (1.0 - 0.10 * abs(sin(a)));
}

vec3 breath(float kind) {
    if (kind > 46.5 && kind < 47.5) return vec3(0.35, 0.62, 1.0);
    return kind < 2.5 && kind > 1.5 ? vec3(1.0, 0.80, 0.50) : kind > 3.5 && kind < 4.5 ? mix(vec3(0.85, 0.48, 0.28), vec3(0.35, 0.60, 1.0), smoothstep(0.25, 0.8, Star.w)) : kind > 6.5 && kind < 8.5 ? vec3(0.45, 0.68, 1.0) : kind > 4.5 && kind < 6.5 ? vec3(0.95, 0.78, 0.55) : vec3(0.0);
}

// поверхность одного тела. Вызывается один раз на точку: для того, кто ближе всех
vec3 surface(vec2 o, vec4 b, float shape) {
    float kind = b.w;
    vec2 k = o / shape;
    vec3 n = vec3(k, sqrt(max(0.0, 1.0 - dot(k, k)))), s = light(b), c;
    if (kind < 0.5) return mix(vec3(1.0, 0.56, 0.16), vec3(1.0, 0.95, 0.74), smoothstep(0.25, 0.68, fbm(n * 6.0 + Time * 0.05, 5))) * (0.85 + 0.45 * n.z);
    if (kind < 1.5) c = mercury(n, s);
    else if (kind < 2.5) c = venus(n, s) * 1.05;
    else if (kind < 3.5) c = earth(n, s);
    else if (kind < 4.5) c = mars(n, s, Star.w, Time * 0.03 + 1.2);
    else if (kind < 5.5) c = jupiter(n, s);
    else if (kind < 8.5) c = giant(n, s, kind);
    else if (kind > 46.5) c = alive(n, s);
    else if (kind > 41.5) c = dwarf(n, s, kind - 42.0);
    else if (kind > 29.5) c = far_moon(n, s, kind - 30.0);
    else if (kind > 10.5) c = moon(n, s, kind - 11.0);
    else c = rocky(n, s, kind);
    return c + breath(kind) * pow(1.0 - n.z, 2.6) * 0.65 * smoothstep(-0.2, 0.6, dot(n, s));
}

// станция на карте: коридор, крылья и огонёк
vec4 outpost(vec2 o, float r, float px) {
    float a = 0.5 + 0.12 * sin(Time * 0.3);
    vec2 q = mat2(cos(a), -sin(a), sin(a), cos(a)) * o / r;
    float soft = px / r * 1.3, body = max(abs(q.x) - 0.92, abs(q.y) - 0.16), pod = max(abs(q.x + 0.55) - 0.22, abs(q.y) - 0.52), mast = max(abs(q.x - 0.12) - 0.05, abs(q.y) - 1.10);
    vec2 w = vec2(abs(q.x - 0.12) - 0.34, abs(abs(q.y) - 0.80) - 0.30);
    float wing = max(max(w.x, w.y), 0.07 - abs(q.x - 0.12)), hull = min(min(body, pod), mast);
    vec3 cell = mix(vec3(0.10, 0.26, 0.62), vec3(0.42, 0.68, 1.0), step(0.80, fract(q.x * 7.0)) + step(0.80, fract(q.y * 7.0)) * 0.6);
    vec3 c = mix(cell, vec3(0.94, 0.95, 0.98) * (0.72 + 0.28 * smoothstep(-0.5, 0.5, q.y)), smoothstep(soft, -soft, hull));
    c = mix(c, vec3(1.0, 0.55, 0.20), smoothstep(soft, -soft, max(abs(q.x + 0.05) - 0.06, abs(q.y) - 0.17)));
    return vec4(c, smoothstep(soft, -soft, min(hull, wing)));
}

float line(float d, float w) {
    return exp(-d * d / (w * w));
}

float orbit(vec2 p, float r, float px) {
    if (r <= 0.0) return 0.0;
    vec2 q = (p - Core.xy) / vec2(1.0, Core.z);
    float l = length(q), g = length(q / vec2(1.0, Core.z)) / max(l, 0.0001);
    return line((l - r) / g, px * 1.1);
}

void main() {
    vec2 p = (uv - 0.5) * 2.0 * vec2(Aspect, 1.0);
    float px = fwidth(p.y) * 0.9;
    vec3 rd = turn(normalize(vec3(p * 0.42 + Look * 0.03, -1.7)), 0.35 + Time * 0.0025);
    vec3 color = vec3(0.004, 0.005, 0.011) + heaven(rd) * 0.75;
    vec4 a = OrbA, b = OrbB;
    for (int i = 0; i < 8; i++) {
        float r = i < 4 ? a[i] : b[i - 4], on = float(i) == Core.w ? 1.0 : 0.0;
        float l = orbit(p, r, px), turn_ = 0.55 + 0.45 * (p.y < Core.y ? 1.0 : 0.35);
        color += mix(vec3(0.16, 0.24, 0.36), vec3(0.35, 0.85, 1.0), on) * l * turn_ * (0.75 + 0.6 * on);
    }
    // пояс: россыпь камней, которая медленно плывёт по кругу; отдельные крупнее и ярче
    if (Belt.x > 0.0) {
        vec2 q = (p - Core.xy) / vec2(1.0, Core.z);
        float l = length(q), wide = Belt.y - Belt.x, u = (l - Belt.x) / wide;
        if (u > 0.0 && u < 1.0) {
            for (int k = 0; k < 2; k++) {
                float t = atan(q.y, q.x) + Time * (0.012 - 0.004 * float(k)), n = k == 0 ? 210.0 : 96.0, m = k == 0 ? 7.0 : 3.0;
                vec2 g = vec2((t / 6.28318 + 0.5) * n, u * m), id = floor(g);
                vec3 r = hash3(vec3(mod(id.x, n), id.y, 3.0 + float(k)));
                vec2 o = (g - id - 0.25 - 0.5 * r.xy) * vec2(l * 6.28318 / n, wide / m * Core.z);
                float size = (k == 0 ? 0.6 : 1.2) * px * (0.6 + r.z);
                color += mix(vec3(0.66, 0.60, 0.52), vec3(0.45, 0.88, 1.0), Belt.z * 0.7) * exp(-dot(o, o) / (size * size)) * (0.25 + 0.75 * r.z) * (0.8 + 0.8 * Belt.z) * step(0.25, r.x);
            }
            color += vec3(0.10, 0.09, 0.08) * sin(u * 3.14159) * (0.5 + Belt.z);
        }
    }
    // за Нептуном второй пояс, шире и холоднее
    if (Kuiper.x > 0.0) {
        vec2 q = (p - Core.xy) / vec2(1.0, Core.z);
        float l = length(q), wide = Kuiper.y - Kuiper.x, u = (l - Kuiper.x) / wide;
        if (u > 0.0 && u < 1.0) {
            for (int k = 0; k < 2; k++) {
                float t = atan(q.y, q.x) + Time * (0.012 - 0.004 * float(k)), n = k == 0 ? 330.0 : 150.0, m = k == 0 ? 7.0 : 3.0;
                vec2 g = vec2((t / 6.28318 + 0.5) * n, u * m), id = floor(g);
                vec3 r = hash3(vec3(mod(id.x, n), id.y, 13.0 + float(k)));
                vec2 o = (g - id - 0.25 - 0.5 * r.xy) * vec2(l * 6.28318 / n, wide / m * Core.z);
                float size = (k == 0 ? 0.6 : 1.2) * px * (0.6 + r.z);
                color += mix(vec3(0.50, 0.62, 0.80), vec3(0.45, 0.88, 1.0), Kuiper.z * 0.7) * exp(-dot(o, o) / (size * size)) * (0.25 + 0.75 * r.z) * (0.8 + 0.8 * Kuiper.z) * step(0.25, r.x);
            }
            color += vec3(0.035, 0.050, 0.080) * sin(u * 3.14159) * (0.5 + Kuiper.z);
        }
    }
    // дорога: дуга с бегущими огнями
    if (Path.x > -90.0) {
        vec2 mid = (Path.xy + Path.zw) * 0.5 + vec2(-(Path.w - Path.y), Path.z - Path.x) * 0.22;
        float best = 9.0, at = 0.0;
        vec2 old = Path.xy;
        for (int i = 1; i <= 28; i++) {
            float t = float(i) / 28.0;
            vec2 q = mix(mix(Path.xy, mid, t), mix(mid, Path.zw, t), t), v = q - old;
            float h = clamp(dot(p - old, v) / max(dot(v, v), 0.000001), 0.0, 1.0), d = length(p - old - v * h);
            if (d < best) { best = d; at = (float(i) - 1.0 + h) / 28.0; }
            old = q;
        }
        float run = smoothstep(0.55, 1.0, fract(at * 9.0 - Time * 0.9));
        color += vec3(1.0, 0.72, 0.34) * (line(best, px * 1.3) * (0.35 + 0.9 * run) + line(best, px * 6.0) * 0.14);
    }
    vec4 all[16] = vec4[16](Body0, Body1, Body2, Body3, Body4, Body5, Body6, Body7, Body8, Body9, Body10, Body11, Body12, Body13, Body14, Body15);
    // кто в этой точке ближе всех: тела идут от дальних к ближним
    int hit = -1;
    vec4 near = vec4(0.0);
    float rim = 1.0;
    for (int i = 0; i < 16; i++) {
        vec4 q = all[i];
        vec2 o = p - q.xy;
        if (q.z <= 0.0 || q.w > 49.5 || length(o) > q.z * 1.1 + px) continue;
        float shape = edge(o, q);
        if (length(o) < shape + px) { hit = i; near = q; rim = shape; }
    }
    vec3 skin = hit < 0 ? vec3(0.0) : surface(p - near.xy, near, rim);
    for (int i = 0; i < 16; i++) {
        vec4 q = all[i];
        if (q.z <= 0.0) continue;
        vec2 o = p - q.xy;
        float d = length(o) / q.z;
        if (q.w > 49.5) {
            vec4 s = outpost(o, q.z, px);
            color = mix(color, s.rgb, s.a) + vec3(0.40, 0.75, 1.0) * exp(-d * d * 0.9) * 0.16 + vec3(1.0, 0.95, 0.8) * exp(-dot(o, o) / (px * px * 5.0)) * (0.5 + 0.5 * sin(Time * 3.0));
            continue;
        }
        if (q.w < 0.5) {
            float t = atan(o.y, o.x), ray = fbm(vec3(cos(t) * 2.2, sin(t) * 2.2, Time * 0.10), 4);
            color += vec3(1.0, 0.56, 0.20) * exp(-max(0.0, d - 1.0) * (1.5 - 0.7 * ray)) * 0.55 + vec3(1.0, 0.80, 0.50) * exp(-max(0.0, d - 1.0) * 5.0) * 0.7;
        } else color += breath(q.w) * exp(-max(0.0, d - 1.0) * 13.0) * 0.42 * (0.25 + 0.75 * smoothstep(-0.5, 0.9, dot(normalize(vec3(o, 0.0001)), light(q)))) * smoothstep(q.z - px, q.z, length(o));
        // кольца Сатурна: дальняя половина за шаром, ближняя перед ним
        float ring = 0.0;
        if (q.w > 5.5 && q.w < 6.5) {
            vec2 m = mat2(0.95, -0.31, 0.31, 0.95) * o;
            float rr = length(m / vec2(1.0, 0.36)) / q.z;
            ring = smoothstep(1.28, 1.40, rr) * smoothstep(2.30, 2.20, rr) * (0.45 + 0.55 * noise(vec3(rr * 26.0, 1.0, 1.0))) * (1.0 - 0.8 * smoothstep(0.06, 0.0, abs(rr - 1.95)));
            if (m.y > 0.0) color = mix(color, vec3(0.69, 0.60, 0.44), ring * 0.85);
            ring *= step(m.y, 0.0);
        }
        if (i == hit) color = mix(color, skin, smoothstep(rim + px, rim - px, length(o)));
        color = mix(color, vec3(0.86, 0.75, 0.55), ring * 0.9);
    }
    // прицел: дуги медленно ходят вокруг выбранного тела
    if (Pick.w > 0.001) {
        vec2 o = p - Pick.xy;
        float d = length(o), t = atan(o.y, o.x);
        float seg = smoothstep(0.30, 0.42, abs(fract((t + Time * 0.35) / 1.5708) - 0.5) * 1.0), seg2 = smoothstep(0.0, 0.04, sin(t * 24.0));
        color += vec3(0.42, 0.90, 1.0) * Pick.w * (line(d - Pick.z, px * 1.5) * seg + line(d - Pick.z * 1.12 - px * 4.0, px * 1.0) * 0.35 * seg2);
    }
    color = color / (0.90 + 0.34 * color);
    color *= 1.0 - 0.30 * dot(uv - 0.5, uv - 0.5) * 2.0;
    color += (hash(vec3(gl_FragCoord.xy, 1.0)) - 0.5) * 0.008;
    fragColor = vec4(color, 1.0);
}
