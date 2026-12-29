#version 150

// Небо за Марсом. Look: 0 - пояс астероидов, 1 - Юпитер изнутри, 2-6 - Церера и спутники; молния; красная буря; время суток. Fire: где камера
uniform float Time;
uniform vec4 Look;
uniform vec4 Fire;

in vec3 dir;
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

vec3 turn(vec3 p, float a) {
    return vec3(p.x * cos(a) - p.z * sin(a), p.y, p.x * sin(a) + p.z * cos(a));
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


// маленькое далёкое Солнце
vec3 sunlight(vec3 d, vec3 at, float size) {
    float a = acos(clamp(dot(d, at), -1.0, 1.0));
    return vec3(1.0, 0.95, 0.86) * (smoothstep(size, size * 0.85, a) * 4.0 + 1.1 * exp(-a * 26.0) + 0.24 * exp(-a * 6.0));
}

// лунки с валами: по одной в клетке, соседей проверять не надо. x - дно, y - вал
vec2 pock(vec3 p, float seed) {
    vec3 c = floor(p), r = hash3(c + seed);
    float size = 0.12 + 0.20 * r.y, d = length(p - c - 0.5 - 0.30 * (hash3(c + seed + 5.0) - 0.5)) / size;
    return r.x > 0.6 ? vec2(0.0) : vec2(smoothstep(1.0, 0.6, d), exp(-pow((d - 1.0) * 6.0, 2.0)));
}

// поверхность тел: 0 - Церера, 1 - Ио, 2 - Европа, 3 - Ганимед, 4 - Каллисто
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
    } else {
        c = mix(vec3(0.17, 0.14, 0.12), vec3(0.32, 0.27, 0.23), a) * (1.0 - 0.3 * small.x);
        vec2 tiny = pock(n * 19.0, 30.0);
        c += vec3(0.62, 0.60, 0.56) * (small.y * 0.5 + tiny.x * 0.35 + big.y * 0.25);
        float ring = length(n - normalize(vec3(-0.42, 0.28, 0.86)));
        c += vec3(0.5, 0.48, 0.44) * (exp(-ring * ring * 90.0) + 0.35 * smoothstep(0.62, 0.1, ring) * smoothstep(0.55, 1.0, sin(ring * 90.0)));
    }
    return c * (0.02 + 1.25 * smoothstep(-0.04, 0.85, dot(n, sun)));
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

// шар тела на небе: a - цвет, w - покрытие. face поворачивает его к нам нужной стороной
vec4 disk(vec3 d, vec3 at, float size, vec3 sun, float kind) {
    float a = acos(clamp(dot(d, at), -1.0, 1.0));
    if (a > size) return vec4(0.0);
    vec3 side = normalize(cross(at, vec3(0.0, 1.0, 0.001))), up = cross(side, at);
    vec2 q = vec2(dot(d, side), dot(d, up)) / sin(size);
    float z = sqrt(max(0.0, 1.0 - dot(q, q)));
    vec3 n = side * q.x + up * q.y - at * z, own = vec3(q, z), light = vec3(dot(sun, side), dot(sun, up), -dot(sun, at));
    return vec4(kind < -0.5 ? jupiter(own, light) : moon(own, light, kind), smoothstep(size, size * 0.95, a));
}

vec3 belt(vec3 d) {
    vec3 sun = normalize(vec3(-0.55, 0.62, 0.42)), c = heaven(d) + sunlight(d, sun, 0.016);
    // плоскость пояса: пыль и тысячи далёких камней, часть из них поблёскивает, вращаясь
    vec3 pole = normalize(vec3(0.16, 0.97, -0.20));
    float lat = dot(d, pole), dust = exp(-lat * lat * 42.0) * fbm(d * 7.0 + 3.0, 4);
    c += vec3(0.20, 0.17, 0.14) * dust * 0.35 * (0.6 + 0.8 * max(0.0, dot(d, sun)));
    for (int k = 0; k < 3; k++) {
        float m = k == 0 ? 11.0 : k == 1 ? 27.0 : 62.0;
        vec3 s = turn(d, Time * (0.0016 - 0.0004 * float(k))) * m, cell = floor(s), r = hash3(cell + 40.0 * float(k));
        if (r.x > 0.55 * exp(-lat * lat * 30.0)) continue;
        vec3 at = normalize(cell + 0.3 + 0.4 * hash3(cell + 7.0)) * m, o = s - at;
        float size = (0.05 + 0.20 * r.y * r.y) * (0.8 + 0.4 * noise(o * 14.0 + r * 9.0)), q = length(o);
        if (q > size) continue;
        vec3 n = normalize(o / size - normalize(at) * sqrt(max(0.0, 1.0 - q * q / size / size)));
        float spin = r.z > 0.7 ? 0.5 + 0.5 * sin(Time * (0.6 + r.y * 2.0) + r.z * 40.0) : 0.7;
        c = mix(vec3(0.34, 0.30, 0.26), vec3(0.56, 0.55, 0.56), r.z) * (0.05 + 1.3 * max(0.0, dot(n, turn(sun, Time * 0.0014))) * spin) * (0.6 + 0.7 * noise(o * 40.0));
    }
    // Марс позади, Юпитер впереди
    // Церера: ближайший большой сосед
    vec4 ce = disk(d, normalize(vec3(-0.30, 0.46, -0.84)), 0.022, sun, 0.0);
    c = mix(c, ce.rgb, ce.a);
    float mars = acos(clamp(dot(d, normalize(vec3(-0.80, 0.22, -0.40))), -1.0, 1.0));
    c += vec3(1.0, 0.52, 0.30) * (exp(-pow(mars / 0.006, 2.0)) * 1.8 + 0.12 * exp(-mars * 60.0));
    vec3 j = normalize(vec3(0.72, 0.34, -0.60));
    float a = acos(clamp(dot(d, j), -1.0, 1.0)), big = 0.060;
    if (a < big) {
        vec3 side = normalize(cross(j, vec3(0.0, 1.0, 0.0))), up = cross(side, j);
        vec2 q = vec2(dot(d, side), dot(d, up)) / sin(big);
        vec3 n = side * q.x + up * q.y - j * sqrt(max(0.0, 1.0 - dot(q, q)));
        c = jupiter(n, sun) * smoothstep(big, big * 0.94, a);
    } else c += vec3(0.9, 0.7, 0.5) * 0.10 * exp(-(a - big) * 90.0);
    return c;
}

// плотность облаков на слое: длинные полосы вдоль ветра и вихри
float deck(vec2 q, float seed, float wind) {
    q.x += Time * wind;
    float warp = fbm(vec3(q * 0.0100, seed), 4), curl = fbm(vec3(q * 0.0260 + warp * 3.0, seed + 4.0), 3);
    return 0.72 * fbm(vec3(q.x * 0.0130 + warp * 1.8, q.y * 0.0330 + warp * 2.6, seed + Time * 0.004), 5) + 0.28 * curl;
}

vec3 inside(vec3 d) {
    vec3 sun = normalize(vec3(-0.50, 0.52, 0.55));
    float up = max(d.y, 0.0), low = clamp((120.0 - Fire.y) / 110.0, 0.0, 1.0);
    // верх: тонкий водород, сквозь который видны звёзды и спутники
    vec3 c = mix(vec3(0.46, 0.33, 0.23), vec3(0.055, 0.075, 0.14), pow(clamp(up * 1.7, 0.0, 1.0), 0.55));
    c += heaven(d) * smoothstep(0.25, 0.75, d.y) * 0.7 * (1.0 - low);
    // четыре больших спутника и искры малых: у Юпитера их почти сотня
    for (int k = 0; k < 4; k++) {
        float t = Time * (0.0030 - 0.0006 * float(k)) + float(k) * 1.7;
        vec3 at = k == 0 ? vec3(0.62, 0.55, -0.30) : k == 1 ? vec3(0.22, 0.80, -0.42) : k == 2 ? vec3(-0.70, 0.40, -0.55) : vec3(-0.35, 0.70, 0.25);
        vec4 m = disk(d, normalize(at + 0.10 * vec3(cos(t), 0.0, sin(t))), k == 0 ? 0.036 : k == 1 ? 0.024 : k == 2 ? 0.032 : 0.022, sun, float(k) + 1.0);
        c = mix(c, m.rgb + c * 0.25, m.a * (1.0 - low));
    }
    for (int k = 0; k < 12; k++) {
        vec3 r = hash3(vec3(float(k), 4.0, 9.0));
        float t = r.x * 6.28318 + Time * (0.004 + 0.006 * r.z) * (r.y > 0.6 ? -1.0 : 1.0), a = acos(clamp(dot(d, normalize(vec3(cos(t), 0.35 + 0.8 * r.y, sin(t)))), -1.0, 1.0));
        c += vec3(1.0, 0.90, 0.78) * exp(-pow(a / (0.0020 + 0.0014 * r.z), 2.0)) * (0.5 + 0.8 * r.z) * (1.0 - low);
    }
    c += sunlight(d, sun, 0.012) * (1.0 - 0.8 * low) + vec3(0.9, 0.62, 0.36) * 0.22 * pow(max(0.0, dot(d, sun)), 7.0);
    // высокая дымка тонкими перьями
    if (d.y > 0.02) {
        float n = deck(d.xz / d.y * 190.0 + Fire.xz, 9.0, 5.0);
        c = mix(c, vec3(0.93, 0.80, 0.62), smoothstep(0.52, 0.80, n) * 0.42 * smoothstep(0.02, 0.22, d.y));
    }
    // три слоя облаков внизу: чем глубже, тем темнее и рыжее; башни подсвечены сбоку
    if (d.y < -0.004) {
        vec3 deep = mix(vec3(0.20, 0.085, 0.045), vec3(0.34, 0.15, 0.08), fbm(vec3(d.xz * 4.0, Time * 0.03), 4));
        c = deep;
        for (int k = 2; k >= 0; k--) {
            float h = Fire.y - (k == 0 ? 92.0 : k == 1 ? 30.0 : -70.0);
            if (h < 2.0) continue;
            vec2 q = d.xz / -d.y * h + Fire.xz;
            float far = length(q - Fire.xz), n = deck(q, float(k) * 5.0, 3.5 - float(k) * 1.2), side = deck(q + sun.xz * 9.0, float(k) * 5.0, 3.5 - float(k) * 1.2);
            float wave = 0.5 + 0.5 * sin(q.y * 0.012 + n * 5.0), cover = smoothstep(k == 0 ? 0.47 : k == 1 ? 0.36 : 0.10, k == 0 ? 0.60 : k == 1 ? 0.52 : 0.30, n), light = clamp(0.62 + (n - side) * 5.0 + (n - 0.5) * 0.9, 0.16, 1.35);
            vec3 tone = k == 0 ? mix(vec3(0.90, 0.80, 0.66), vec3(0.98, 0.95, 0.90), wave) : k == 1 ? mix(vec3(0.62, 0.36, 0.20), vec3(0.88, 0.68, 0.46), wave) : mix(vec3(0.36, 0.17, 0.09), vec3(0.56, 0.32, 0.18), wave);
            float flash = Look.y * exp(-pow(length(q - Fire.xz - vec2(60.0, -40.0)) / 90.0, 2.0));
            c = mix(c, tone * light * (k == 2 ? 0.8 : 1.0) + vec3(0.65, 0.75, 1.0) * flash, cover * (k == 0 ? 0.86 : 1.0));
            c = mix(c, vec3(0.60, 0.42, 0.28), 1.0 - exp(-far * 0.00055));
        }
    }
    // два красных смерча стоят на горизонте всегда, в бурю подходят к самой платформе
    vec4 red = storms(d, Look.z);
    c = mix(c, mix(red.rgb, vec3(0.70, 0.42, 0.28), 0.22 * (1.0 - Look.z)) + vec3(0.8, 0.6, 0.6) * Look.y * 0.25, red.a);
    c = mix(c, vec3(0.62, 0.22, 0.12), Look.z * 0.30);
    // дымка у горизонта и темнота в глубине
    c = mix(c, vec3(0.70, 0.50, 0.33), exp(-abs(d.y) * 15.0) * (0.85 - 0.55 * red.a));
    c = mix(c, vec3(0.24, 0.10, 0.05), low * 0.80);
    return c + vec3(0.30, 0.36, 0.50) * Look.y * 0.35;
}

// небо твёрдых тел: Look.x 2 - Церера, 3 - Ио, 4 - Европа, 5 - Ганимед, 6 - Каллисто; Look.w - время суток
vec3 ground(vec3 d) {
    float kind = Look.x - 2.0, clock = Look.w * 6.28318;
    vec3 sun = normalize(vec3(-sin(clock), cos(clock), 0.0001)), c = heaven(d);
    float night = smoothstep(0.10, -0.15, sun.y);
    if (kind < 0.5) {
        // Солнце отсюда втрое меньше земного, Юпитер - яркий кружок, рядом с ним ночью видны искры спутников
        c += sunlight(d, sun, 0.0062);
        float t = clock + 2.2;
        vec3 j = normalize(vec3(-0.80 * sin(t), 0.62 + 0.42 * cos(t), -0.62)), line = normalize(cross(j, vec3(0.12, 1.0, 0.0)));
        vec4 b = disk(d, j, 0.030, sun, -1.0);
        float a = acos(clamp(dot(d, j), -1.0, 1.0));
        c += vec3(0.95, 0.78, 0.58) * 0.16 * exp(-max(0.0, a - 0.030) * 60.0) * (0.4 + 0.6 * night);
        for (int k = 0; k < 4; k++) {
            float far = 0.045 + 0.026 * float(k), e = Time * (0.010 - 0.002 * float(k)) + float(k) * 2.1;
            vec3 at = normalize(j + line * far * cos(e) + vec3(0.0, 0.004 * sin(e), 0.0));
            float m = acos(clamp(dot(d, at), -1.0, 1.0));
            if (sin(e) < 0.0 || abs(cos(e)) * far > 0.030) c += (k == 0 ? vec3(1.0, 0.88, 0.50) : k == 1 ? vec3(0.92, 0.96, 1.0) : vec3(0.92, 0.84, 0.74)) * exp(-pow(m / 0.0030, 2.0)) * 2.4 * (0.12 + 0.88 * night);
        }
        return mix(c, b.rgb * 1.2, b.a);
    }
    c += sunlight(d, sun, 0.0080);
    // спутники всегда повёрнуты к Юпитеру одной стороной: он висит на месте и только меняет фазу
    vec3 j = normalize(kind < 1.5 ? vec3(0.42, 0.50, -0.76) : kind < 2.5 ? vec3(-0.46, 0.48, -0.75) : kind < 3.5 ? vec3(0.30, 0.55, -0.78) : vec3(-0.25, 0.52, -0.82));
    float size = kind < 1.5 ? 0.300 : kind < 2.5 ? 0.190 : kind < 3.5 ? 0.128 : 0.088, a = acos(clamp(dot(d, j), -1.0, 1.0));
    for (int k = 1; k < 5; k++) if (abs(float(k) - kind) > 0.5) {
        float e = Time * (0.0050 - 0.0009 * float(k)) + float(k) * 1.9 + kind, reach_ = 0.45 + 0.13 * abs(float(k) - kind);
        vec3 side = normalize(cross(j, vec3(0.10, 1.0, 0.0))), at = normalize(j + side * reach_ * 1.6 * cos(e) + cross(side, j) * 0.10 * sin(e));
        vec4 m = disk(d, at, 0.014 + 0.010 / (0.6 + abs(float(k) - kind)), sun, float(k));
        c = mix(c, m.rgb * 1.2, m.a);
    }
    if (a > size) c += vec3(0.95, 0.70, 0.48) * 0.14 * exp(-(a - size) * 16.0);
    vec4 big = disk(d, j, size, sun, -1.0);
    c = mix(c, big.rgb * 1.08 + vec3(0.012, 0.009, 0.007), big.a);
    if (kind < 1.5) {
        // зонтики вулканов за горизонтом и натриевая дымка
        c += vec3(0.95, 0.72, 0.22) * 0.13 * exp(-max(0.0, d.y) * 9.0) * smoothstep(-0.30, 0.0, d.y) * (0.35 + 0.65 * (1.0 - night));
        for (int k = 0; k < 3; k++) {
            float az = float(k) * 2.2 + 0.7, x = atan(sin(atan(d.x, d.z) - az), cos(atan(d.x, d.z) - az)), high = 0.13 + 0.09 * hash(vec3(float(k), 2.0, 7.0)), wide = high * 1.25;
            float r = length(vec2(x / wide, max(0.0, d.y) / high)), curl = fbm(vec3(x * 26.0, d.y * 26.0 - Time * 0.10, float(k)), 4);
            float dome = exp(-pow((r - 0.95) * 7.0, 2.0)) * 0.9 + 0.30 * smoothstep(1.0, 0.3, r) + exp(-pow(x / 0.012, 2.0)) * smoothstep(high, 0.0, d.y);
            c += mix(vec3(0.45, 0.62, 0.95), vec3(1.0, 0.72, 0.40), smoothstep(high, 0.0, d.y)) * dome * (0.35 + 0.9 * curl) * smoothstep(-0.08, 0.0, d.y) * 0.42;
            c += vec3(1.0, 0.36, 0.08) * exp(-x * x * 90.0 - max(0.0, d.y) * 38.0) * smoothstep(-0.12, 0.0, d.y) * 0.55 * (0.4 + 0.6 * night);
        }
    } else if (kind > 2.5 && kind < 3.5) {
        // у Ганимеда своё магнитное поле: сияние стоит поясом
        for (int k = 0; k < 2; k++) {
            float z = d.z * (k == 0 ? 1.0 : -1.0), on = smoothstep(0.05, 0.55, z) * smoothstep(0.02, 0.10, d.y) * smoothstep(0.62, 0.20, d.y);
            if (on <= 0.0) continue;
            float w = fbm(vec3(d.x * 3.2, Time * 0.035, float(k) * 5.0), 4), fold = d.x * 7.0 + w * 9.0, ray = pow(fbm(vec3(fold * 2.4, d.y * 1.6, Time * 0.10 + float(k)), 4), 2.0) * 3.2;
            float base = 0.10 + 0.10 * w, veil = smoothstep(base, base + 0.03, d.y) * exp(-(d.y - base) * 7.5);
            c += mix(vec3(0.95, 0.24, 0.34), vec3(0.30, 0.95, 0.72), smoothstep(0.34, 0.08, d.y - base)) * veil * ray * on * (0.10 + 0.62 * night);
        }
    } else if (kind < 2.5) {
        // ледяная пыль гейзеров Европы искрится у горизонта
        float x = atan(d.x, -d.z) - 1.9, r = length(vec2(x / 0.16, max(0.0, d.y) / 0.30));
        c += vec3(0.70, 0.84, 1.0) * (0.22 * smoothstep(1.0, 0.0, r) + 0.6 * exp(-pow(x / (0.010 + 0.05 * max(0.0, d.y)), 2.0)) * smoothstep(0.30, 0.0, d.y)) * fbm(vec3(x * 30.0, d.y * 22.0 - Time * 0.35, 1.0), 4) * smoothstep(-0.08, 0.0, d.y) * (1.0 - 0.5 * night);
    }
    return c;
}

void main() {
    vec3 d = normalize(dir);
    fragColor = vec4(Look.x > 1.5 ? ground(d) : Look.x > 0.5 ? inside(d) : belt(d), 1.0);
}
