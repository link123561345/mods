#version 150

// Финал главы. Path.x - часть: 0 Марс, 1 Венера, 2 Меркурий, 3 Юпитер и Сатурн, 4 облака Венеры; Path.y - доля части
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


// пересечение с шаром: x - расстояние, y - есть ли
vec2 ball(vec3 rd, vec3 c, float r) {
    float b = dot(c, rd), q = b * b - dot(c, c) + r * r;
    return q > 0.0 && b > 0.0 ? vec2(b - sqrt(q), 1.0) : vec2(0.0);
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

// спуск сквозь облака: слои летят навстречу, чем глубже, тем темнее и краснее
vec3 dive(vec2 p, float k) {
    vec3 c = mix(vec3(0.97, 0.83, 0.56), vec3(0.42, 0.19, 0.07), smoothstep(0.0, 0.95, k));
    for (int i = 0; i < 7; i++) {
        float run = Time * 0.34 + float(i) / 7.0, z = fract(run), id = floor(run) * 7.0 + float(i);
        vec2 q = p * mix(5.5, 0.30, z * z) + vec2(id * 3.7, id * 1.9);
        float n = fbm(vec3(q, id), 5), a = smoothstep(0.44, 0.74, n) * smoothstep(0.0, 0.22, z) * smoothstep(1.0, 0.72, z);
        vec3 tone = mix(vec3(1.0, 0.92, 0.72), vec3(0.62, 0.32, 0.13), clamp(k * 0.9 + 0.35 * (n - 0.5), 0.0, 1.0));
        c = mix(c, tone * (0.75 + 0.5 * n), a * 0.78);
    }
    float id = floor(Time * 2.6), bolt = step(0.62, hash(vec3(id, 3.0, 8.0))) * (0.5 + 0.5 * sin(Time * 55.0));
    vec2 at = (hash3(vec3(id, 1.0, 2.0)).xy - 0.5) * 2.6;
    c += vec3(0.85, 0.82, 1.0) * bolt * exp(-dot(p - at, p - at) * 1.4) * (0.35 + 0.5 * k);
    // внизу проступает раскалённая равнина
    float land = smoothstep(0.72, 1.0, k) * smoothstep(0.2, -0.9, p.y);
    return mix(c, vec3(0.72, 0.32, 0.10) * (0.5 + 0.8 * fbm(vec3(p * vec2(3.0, 9.0), 2.0), 4)), land * 0.7);
}

// камни вокруг дороги: шары с рытвинами в клетках пространства, луч шагает по клеткам
float lump(vec3 p, out float kind) {
    vec3 c = floor(p), f = p - c;
    vec3 r = hash3(c + 3.0);
    kind = r.y;
    if (r.x > 0.42) return 0.45;
    vec3 at = 0.35 + 0.30 * hash3(c + 11.0);
    float size = 0.06 + 0.17 * r.z * r.z;
    vec3 o = f - at;
    return length(o) - size * (0.72 + 0.55 * noise(o * (5.0 / size) * 0.45 + r * 30.0) + 0.16 * noise(o * (13.0 / size) * 0.45 + r * 9.0));
}

vec3 field(vec3 rd, vec3 sky, float go) {
    vec3 ro = vec3(0.5, 0.5, -go * 9.0 - Time * 0.12), sun = normalize(vec3(-0.62, 0.40, 0.42));
    float t = 0.35, kind = 0.0, d = 0.0;
    for (int i = 0; i < 74; i++) {
        d = lump(ro + rd * t, kind);
        if (d < 0.0016 * t || t > 15.0) break;
        // не перепрыгнуть соседнюю клетку
        vec3 q = ro + rd * t, edge = (step(0.0, rd) - fract(q)) / rd;
        t += min(max(d * 0.75, 0.004), max(0.02, min(edge.x, min(edge.y, edge.z)) + 0.012));
    }
    if (t > 15.0 || d > 0.02) return sky;
    vec3 p = ro + rd * t;
    float e = 0.004 + 0.0006 * t, k0;
    vec3 n = normalize(vec3(lump(p + vec3(e, 0, 0), k0) - lump(p - vec3(e, 0, 0), k0), lump(p + vec3(0, e, 0), k0) - lump(p - vec3(0, e, 0), k0), lump(p + vec3(0, 0, e), k0) - lump(p - vec3(0, 0, e), k0)));
    vec3 base = kind < 0.45 ? vec3(0.20, 0.18, 0.17) : kind < 0.80 ? vec3(0.46, 0.38, 0.30) : vec3(0.50, 0.51, 0.55);
    base *= 0.65 + 0.7 * fbm(p * 22.0, 4);
    float lit = max(0.0, dot(n, sun)), shine = kind > 0.80 ? pow(max(0.0, dot(reflect(rd, n), sun)), 18.0) * 0.8 : 0.0;
    vec3 c = base * (0.035 + 1.55 * lit) + shine + vec3(0.05, 0.07, 0.10) * pow(1.0 - max(0.0, -dot(n, rd)), 3.0);
    return mix(c, sky, smoothstep(8.0, 15.0, t));
}

// красный смерч: воронка от облаков внизу до наковальни наверху, витки бегут вокруг неё. o: угол вбок от оси, угол вверх; w - ширина горла
vec4 funnel(vec2 o, float w, float seed, float power) {
    float up = o.y + 0.10, lean = 0.12 * w * sin(o.y * 9.0 + Time * 0.35 + seed) + 0.05 * w * sin(o.y * 23.0 - Time * 0.8);
    float wide = w * (0.34 + 0.55 * smoothstep(0.12, -0.16, o.y) + 2.6 * pow(max(0.0, o.y - 0.02) * 2.1, 1.7));
    float x = (o.x - lean) / wide, edge = 1.0 - smoothstep(0.72, 1.06, abs(x) + 0.16 * (noise(vec3(x * 3.0, o.y * 30.0 - Time * 0.8, seed)) - 0.5));
    if (edge <= 0.0) return vec4(0.0);
    float round_ = asin(clamp(x, -1.0, 1.0)), turn_ = round_ * 1.3 + Time * (0.55 + 0.35 * power);
    float n = fbm(vec3(turn_ * 1.6, o.y * 11.0 - turn_ * 0.9, seed), 5), streak = 0.5 + 0.5 * sin((o.y * 60.0 - turn_ * 5.5 + n * 7.0));
    float light = 0.30 + 0.75 * smoothstep(1.0, -0.7, x) * (0.55 + 0.45 * cos(round_));
    vec3 c = mix(vec3(0.34, 0.06, 0.035), vec3(0.95, 0.38, 0.20), clamp(n * 0.95 + 0.30 * streak - 0.16, 0.0, 1.0)) * light * 1.25;
    c = mix(c, vec3(0.98, 0.66, 0.46), pow(streak, 8.0) * 0.28 * light);
    return vec4(c, edge * smoothstep(-0.36, -0.10, o.y) * smoothstep(0.62, 0.36, o.y));
}

// большой смерч и малый рядом с ним, во время бури оба подходят ближе. d - направление, near от 0 до 1
vec4 storms(vec3 d, float near) {
    vec4 all = vec4(0.0);
    for (int k = 0; k < 2; k++) {
        vec3 at = k == 0 ? normalize(vec3(-0.10, 0.0, 1.0)) : normalize(vec3(0.62, 0.0, 0.80));
        float a = atan(dot(d.xz, vec2(at.z, -at.x)), dot(d.xz, at.xz));
        vec4 f = funnel(vec2(a, asin(clamp(d.y, -1.0, 1.0))) / (k == 0 ? 1.0 + 0.25 * near : 0.62 + 0.25 * near), k == 0 ? 0.20 + 0.10 * near : 0.12 + 0.05 * near, k == 0 ? 2.0 : 9.0, near);
        all = vec4(mix(all.rgb, f.rgb, f.a), max(all.a, f.a));
    }
    return all;
}

// спуск к Юпитеру: полосы аммиачных облаков, под ними рыжая глубина
vec3 plunge(vec2 p, float k) {
    // у Сатурна облака медовые, и ни одного смерча
    // а у Урана и Нептуна ледяные: бирюза и синева
    float ring = Path.w > 1.5 ? 1.0 : 0.0, cold = Path.w > 2.5 ? 1.0 : 0.0, blue = Path.w > 3.5 ? 1.0 : 0.0;
    vec3 hi = mix(mix(vec3(0.86, 0.76, 0.62), vec3(0.96, 0.86, 0.62), ring), mix(vec3(0.62, 0.92, 0.92), vec3(0.26, 0.48, 0.92), blue), cold), lo = mix(mix(vec3(0.46, 0.26, 0.15), vec3(0.62, 0.46, 0.26), ring), mix(vec3(0.16, 0.46, 0.54), vec3(0.04, 0.10, 0.38), blue), cold);
    vec3 c = mix(hi, lo, smoothstep(0.0, 1.0, k * 0.8 - p.y * 0.35));
    for (int i = 0; i < 7; i++) {
        float run = Time * 0.30 + float(i) / 7.0, z = fract(run), id = floor(run) * 7.0 + float(i);
        vec2 q = p * mix(5.0, 0.30, z * z) + vec2(id * 3.7, id * 1.9);
        float n = fbm(vec3(q.x * 0.8, q.y * 2.2 + 0.5 * sin(q.x), id), 5), a = smoothstep(0.42, 0.72, n) * smoothstep(0.0, 0.22, z) * smoothstep(1.0, 0.72, z);
        c = mix(c, mix(mix(mix(vec3(1.0, 0.96, 0.88), vec3(1.0, 0.95, 0.80), ring), vec3(0.94, 1.0, 1.0), cold), mix(mix(vec3(0.72, 0.42, 0.24), vec3(0.82, 0.66, 0.40), ring), hi * 0.8, cold), hash(vec3(id, 5.0, 1.0)) * 0.8) * (0.65 + 0.55 * n), a * 0.76);
    }
    // сквозь разрывы видно два красных смерча: большой и малый
    float open_ = smoothstep(0.0, 0.25, k) * smoothstep(1.15, 0.7, k) * (1.0 - ring);
    vec4 red = storms(normalize(vec3(p.x * 0.62 + 0.20, p.y * 0.42 + 0.10, 1.0)), 0.25 + 0.75 * k);
    c = mix(c, red.rgb * (1.1 - 0.3 * k), red.a * open_ * (0.92 - 0.45 * smoothstep(0.45, 0.75, fbm(vec3(p * vec2(1.4, 3.6) + Time * 0.35, 3.0), 4))));
    float id = floor(Time * 2.2), bolt = step(0.70, hash(vec3(id, 3.0, 8.0))) * (0.5 + 0.5 * sin(Time * 55.0));
    vec2 at = (hash3(vec3(id, 1.0, 2.0)).xy - 0.5) * 2.6;
    return c + vec3(0.75, 0.85, 1.0) * bolt * exp(-dot(p - at, p - at) * 1.6) * 0.7;
}

void main() {
    vec2 p = (uv - 0.5) * 2.0 * vec2(Aspect, 1.0);
    float k = Path.y, ease = k * k * (3.0 - 2.0 * min(k, 1.0));
    vec3 rd = normalize(vec3(p + Look * 0.05, -1.7));
    vec3 s = turn(rd, 0.15 * Path.x + 0.06 * k);
    vec3 color = vec3(0.004, 0.004, 0.009) + heaven(s);
    if (Path.x > 5.5) {
        // между спутниками: Юпитер во всю сторону неба, впереди растёт нужный шар
        vec3 sun = normalize(vec3(-0.60, 0.35, 0.72)), jc = mix(vec3(-5.6, 1.5, -13.0), vec3(-6.8, 1.9, -15.5), ease), c = mix(vec3(2.5, -0.6, -13.0), vec3(1.25, -0.35, -4.0), pow(k, 1.6));
        vec2 h = ball(rd, jc, 4.4);
        float miss = (sqrt(max(0.0, dot(jc, jc) - pow(dot(jc, rd), 2.0))) - 4.4) / 4.4;
        if (h.y > 0.5) {
            vec3 n = (rd * h.x - jc) / 4.4;
            color = jupiter(turn(n, 0.9), turn(sun, 0.9)) + vec3(0.85, 0.65, 0.45) * pow(1.0 - max(0.0, -dot(n, rd)), 3.5) * 0.25 * smoothstep(-0.1, 0.6, dot(n, sun));
        } else color += vec3(0.85, 0.60, 0.40) * 0.12 * exp(-miss * 14.0);
        // остальные спутники бусинами на своих орбитах
        for (int i = 1; i < 5; i++) if (abs(float(i) - Path.z) > 0.5) {
            vec3 at = vec3(-3.6 + 2.3 * float(i), 2.6 - 1.05 * float(i), -15.0 - 1.5 * float(i));
            h = ball(rd, at, 0.24);
            if (h.y > 0.5) color = moon((rd * h.x - at) / 0.24, sun, float(i));
        }
        h = ball(rd, c, 1.35);
        if (h.y > 0.5) color = moon(turn((rd * h.x - c) / 1.35, Time * 0.025), turn(sun, Time * 0.025), Path.z);
    } else if (Path.x > 4.5) {
        vec3 far = color + star(rd, normalize(vec3(-0.70, 0.36, -1.0)), 0.012) * 0.7;
        // впереди растёт Юпитер
        vec2 h = ball(rd, vec3(3.2, 0.9, -13.0 + 4.0 * k), 1.0 + 0.6 * k);
        if (h.y > 0.5) far = jupiter((rd * h.x - vec3(3.2, 0.9, -13.0 + 4.0 * k)) / (1.0 + 0.6 * k), normalize(vec3(-0.70, 0.25, 0.60)));
        if (Path.w > 1.5) {
            // дорога к Церере: она растёт прямо по курсу
            vec3 c = mix(vec3(1.6, 0.2, -16.0), vec3(1.15, -0.05, -4.6), pow(min(k * 1.4, 1.0), 2.0)), sun = normalize(vec3(-0.70, 0.35, 0.60));
            h = ball(rd, c, 1.3);
            if (h.y > 0.5) far = moon(turn((rd * h.x - c) / 1.3, Time * 0.03), turn(sun, Time * 0.03), 0.0);
        }
        color = field(rd, far, k);
    } else if (Path.x > 3.5) color = Path.w > 0.5 ? plunge(p + Look * 0.08, k) : dive(p + Look * 0.08, k);
    else if (Path.x < 0.5) {
        vec3 sun = normalize(vec3(-0.55, 0.42, 0.70)), c = mix(vec3(2.6, -1.4, -5.2), vec3(4.4, -1.0, -10.0), ease);
        vec2 h = ball(rd, c, 2.5);
        float miss = (sqrt(max(0.0, dot(c, c) - pow(dot(c, rd), 2.0))) - 2.5) / 2.5;
        if (h.y > 0.5) color = mars((rd * h.x - c) / 2.5, sun, Path.z, Time * 0.02 + 2.0);
        else color += vec3(0.80, 0.48, 0.30) * exp(-miss * 26.0) * 0.35;
        // вдали уже видно Солнце, к нему и лежит путь
        color += star(rd, normalize(vec3(-0.62, 0.34, -1.0)), 0.018) * 0.9;
    } else if (Path.x < 1.5) {
        vec3 sun = normalize(vec3(0.75, 0.30, 0.15)), c = mix(vec3(2.4, -0.5, -8.5), vec3(1.5, -0.6, -4.4), ease);
        vec2 h = ball(rd, c, 2.2);
        float miss = (sqrt(max(0.0, dot(c, c) - pow(dot(c, rd), 2.0))) - 2.2) / 2.2;
        if (h.y > 0.5) {
            vec3 n = (rd * h.x - c) / 2.2;
            color = venus(n, sun) + vec3(1.0, 0.86, 0.58) * pow(1.0 - max(0.0, -dot(n, rd)), 2.6) * 0.7 * smoothstep(-0.35, 0.5, dot(n, sun));
        } else color += vec3(1.0, 0.82, 0.52) * exp(-miss * 20.0) * 0.55 * smoothstep(-0.6, 0.6, dot(normalize(rd * dot(c, rd) - c), sun));
    } else if (Path.x < 2.5) {
        vec3 at = normalize(vec3(0.72, 0.34, -1.0));
        color += star(rd, at, 0.20);
        vec3 sun = normalize(at * 0.55 + vec3(0.5, 0.35, 0.75)), c = mix(vec3(-3.4, -1.0, -9.0), vec3(-1.5, -0.5, -4.2), ease);
        vec2 h = ball(rd, c, 1.75);
        if (h.y > 0.5) color = mercury((rd * h.x - c) / 1.75, sun);
    } else {
        vec3 sun = normalize(vec3(-0.70, 0.25, 0.60)), c = mix(vec3(2.6, 0.3, -9.0), vec3(2.0, 0.1, -6.6), min(ease, 1.3));
        vec2 h = ball(rd, c, 2.9);
        if (h.y > 0.5) {
            vec3 n = (rd * h.x - c) / 2.9;
            color = jupiter(n, sun) + vec3(0.85, 0.65, 0.45) * pow(1.0 - max(0.0, -dot(n, rd)), 3.5) * 0.25 * smoothstep(-0.1, 0.6, dot(n, sun));
        }
        // Сатурн с кольцами поодаль
        vec3 sc = vec3(-6.6, 2.5, -19.0), up = normalize(vec3(0.30, 0.90, 0.32));
        h = ball(rd, sc, 1.25);
        float plane = dot(sc, up) / dot(rd, up);
        vec3 on = rd * plane - sc;
        float r = length(on) / 1.25;
        if (plane > 0.0 && r > 1.25 && r < 2.35 && (h.y < 0.5 || plane < h.x)) {
            float dens = (0.35 + 0.65 * noise(vec3(r * 34.0, 1.0, 1.0))) * smoothstep(1.25, 1.45, r) * smoothstep(2.35, 2.25, r) * (1.0 - 0.85 * smoothstep(0.05, 0.0, abs(r - 1.98)));
            float dark = ball(sun, sc * 0.0 - on, 1.25).y;
            color = mix(color, vec3(0.86, 0.74, 0.54) * (1.0 - 0.85 * dark), dens * 0.9);
        } else if (h.y > 0.5) {
            vec3 n = (rd * h.x - sc) / 1.25;
            float lat = dot(n, up);
            color = mix(vec3(0.72, 0.56, 0.34), vec3(0.96, 0.86, 0.62), 0.5 + 0.5 * sin(lat * 17.0 + fbm(n * 5.0, 3))) * (0.02 + 1.2 * smoothstep(-0.05, 0.9, dot(n, sun)));
        }
    }
    color = color / (0.88 + 0.38 * color);
    color *= 1.0 - 0.34 * dot(uv - 0.5, uv - 0.5) * 2.0;
    color += (hash(vec3(gl_FragCoord.xy, 1.0)) - 0.5) * 0.008;
    fragColor = vec4(color, 1.0);
}
