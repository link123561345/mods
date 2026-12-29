#version 150

// Небо ледяных гигантов. Look.x: 13 - Уран изнутри, 14 - Миранда, 15 - Титания, 16 - Нептун изнутри, 17 - Тритон, 18 - Протей; y - молния, z - непогода, w - время суток. Fire - где камера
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

// плотность облаков на слое: длинные полосы вдоль ветра и вихри
float deck(vec2 q, float seed, float wind) {
    q.x += Time * wind;
    float warp = fbm(vec3(q * 0.0100, seed), 4), curl = fbm(vec3(q * 0.0260 + warp * 3.0, seed + 4.0), 3);
    return 0.72 * fbm(vec3(q.x * 0.0130 + warp * 1.8, q.y * 0.0330 + warp * 2.6, seed + Time * 0.004), 5) + 0.28 * curl;
}

// пересечение с шаром: x - расстояние, y - есть ли
vec2 ball(vec3 rd, vec3 c, float r) {
    float b = dot(c, rd), q = b * b - dot(c, c) + r * r;
    return q > 0.0 && b > 0.0 ? vec2(b - sqrt(q), 1.0) : vec2(0.0);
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

// узкие кольца: q - радиус в долях планеты, px - размер точки, arcs - Адамс у Нептуна светится кусками
float hoop(float q, float px, bool neptune, float turn) {
    float v = 0.0;
    if (neptune) {
        v += 0.35 * exp(-pow((q - 1.69) / max(px, 0.020), 2.0)) + 0.55 * exp(-pow((q - 2.15) / max(px, 0.004), 2.0));
        v += (0.45 + 1.3 * smoothstep(0.60, 0.80, sin(turn) * 0.5 + 0.5) * step(0.0, sin(turn * 7.0))) * exp(-pow((q - 2.54) / max(px, 0.0045), 2.0));
        return v;
    }
    for (int i = 0; i < 9; i++) v += (0.40 + 0.25 * hash(vec3(float(i), 2.0, 7.0))) * exp(-pow((q - 1.64 - 0.036 * float(i) - 0.012 * hash(vec3(float(i), 1.0, 4.0))) / max(px, 0.0022), 2.0));
    return v + 1.25 * exp(-pow((q - 2.005) / max(px, 0.0075), 2.0)) + 0.05 * smoothstep(1.62, 1.7, q) * smoothstep(2.0, 1.9, q);
}

vec4 globe(vec3 d, vec3 at, float size, vec3 sun, float kind, vec3 up) {
    float a = acos(clamp(dot(d, at), -1.0, 1.0));
    if (a > size) return vec4(0.0);
    vec3 side = normalize(cross(at, vec3(0.0, 1.0, 0.001))), over = cross(side, at);
    vec2 q = vec2(dot(d, side), dot(d, over)) / sin(size);
    float z = sqrt(max(0.0, 1.0 - dot(q, q)));
    vec3 own = vec3(q, z), light = vec3(dot(sun, side), dot(sun, over), -dot(sun, at)), n = side * q.x + over * q.y - at * z;
    vec3 c = kind < -1.5 ? neptune(turn(own, 0.35), turn(light, 0.35)) : kind < -0.5 ? uranus(n, up, sun) : far_moon(own, light, kind);
    // край диска с воздухом
    if (kind < -0.5) c += (kind < -1.5 ? vec3(0.30, 0.55, 1.0) : vec3(0.55, 0.90, 1.0)) * pow(1.0 - z, 3.0) * 0.30 * smoothstep(-0.15, 0.5, dot(own, light));
    return vec4(c, smoothstep(size, size * 0.965, a));
}

// планета с кольцами над поверхностью спутника
vec3 host(vec3 back, vec3 d, vec3 at, float size, vec3 up, vec3 sun, bool blue) {
    vec4 b = globe(d, at, size, sun, blue ? -2.0 : -1.0, up);
    vec3 c = mix(back, b.rgb * 1.15, b.a);
    vec3 mid = at / sin(size);
    float pole = dot(d, up), t = dot(mid, up) / pole;
    if (abs(pole) > 0.0002 && t > 0.0) {
        vec3 on = d * t - mid;
        float q = length(on), hit = ball(d, mid, 1.0).y > 0.5 ? ball(d, mid, 1.0).x : 1e9;
        vec3 e = normalize(cross(up, vec3(0.3, 0.1, 0.9))), o = cross(up, e);
        float along = dot(-on, sun), shade = along > 0.0 ? smoothstep(0.96, 1.02, length(on + sun * along)) : 1.0;
        if (t < hit) c += (blue ? vec3(0.60, 0.62, 0.72) : vec3(0.72, 0.78, 0.82)) * hoop(q, clamp(length(d * t) * 0.0016 / max(0.05, abs(pole)), 0.0, 0.05), blue, atan(dot(on, e), dot(on, o))) * (blue ? 0.22 : 0.34) * (0.05 + 0.95 * shade);
    }
    return c;
}

// облачные палубы под платформой: три слоя, чем ниже, тем темнее
vec3 floors(vec3 c, vec3 d, vec3 hor, float day, bool blue, vec3 sun) {
    if (d.y > -0.004) return c;
    c = mix(blue ? vec3(0.010, 0.022, 0.070) : vec3(0.02, 0.07, 0.09), blue ? vec3(0.04, 0.11, 0.34) : vec3(0.10, 0.34, 0.40), day);
    for (int k = 2; k >= 0; k--) {
        float h = Fire.y - (k == 0 ? 92.0 : k == 1 ? 26.0 : -80.0), wind = (blue ? 26.0 : 6.0) - float(k) * (blue ? 6.0 : 1.5);
        if (h < 2.0) continue;
        vec2 q = d.xz / -d.y * h + Fire.xz;
        // у Нептуна облака вытянуты ветром в длинные струи
        vec2 s = blue ? q * vec2(0.34, 1.15) : q * vec2(0.62, 0.80);
        float far = length(q - Fire.xz), n = deck(s, 40.0 + float(k) * 5.0, wind), side = deck(s + vec2(sun.x, 0.0) * 12.0, 40.0 + float(k) * 5.0, wind);
        float cover = smoothstep(k == 0 ? 0.52 : k == 1 ? 0.38 : 0.12, k == 0 ? 0.74 : k == 1 ? 0.58 : 0.32, n), light = clamp(0.70 + (n - side) * 4.0 + (n - 0.5) * 0.6, 0.25, 1.35);
        vec3 tone = blue ? (k == 0 ? vec3(0.80, 0.90, 1.0) : k == 1 ? vec3(0.20, 0.40, 0.86) : vec3(0.09, 0.20, 0.60)) : (k == 0 ? vec3(0.88, 0.99, 0.98) : k == 1 ? vec3(0.50, 0.82, 0.85) : vec3(0.24, 0.58, 0.66));
        float flash = Look.y * exp(-pow(length(q - Fire.xz - vec2(-70.0, 50.0)) / 100.0, 2.0));
        c = mix(c, tone * light * (0.16 + 0.80 * day) + vec3(0.70, 0.82, 1.0) * flash, cover * (k == 0 ? 0.80 : 1.0));
        c = mix(c, hor * 0.92, 1.0 - exp(-far * 0.00055));
    }
    return c;
}

vec3 inside(vec3 d, bool blue) {
    float clock = Look.w * 6.28318, storm = Look.z;
    vec3 sun = normalize(vec3(-sin(clock), cos(clock), 0.0001)), eye = vec3(0.0, 1.0, 0.0);
    // Уран лежит на боку: его кольца встают над головой стеной от горизонта до горизонта
    vec3 axis = normalize(blue ? vec3(0.16, 0.42, -0.89) : vec3(0.88, 0.30, 0.36));
    float day = smoothstep(-0.12, 0.25, sun.y), up = max(d.y, 0.0), low = clamp((120.0 - Fire.y) / 110.0, 0.0, 1.0);
    vec3 zen = blue ? mix(vec3(0.004, 0.008, 0.030), vec3(0.030, 0.085, 0.300), day) : mix(vec3(0.006, 0.018, 0.034), vec3(0.075, 0.290, 0.380), day);
    vec3 hor = blue ? mix(vec3(0.016, 0.034, 0.110), vec3(0.200, 0.400, 0.860), day) : mix(vec3(0.030, 0.085, 0.105), vec3(0.560, 0.870, 0.880), day);
    vec3 c = mix(hor, zen, pow(clamp(up * 1.5, 0.0, 1.0), 0.48));
    float air = exp(-up * 3.4), clear = (1.0 - 0.74 * day) * (1.0 - 0.8 * storm) * (1.0 - low);
    c += heaven(d) * clear * smoothstep(0.02, 0.35, d.y) * 1.2;
    float into = dot(d, axis), t = -dot(eye, axis) / into;
    if (d.y > -0.02 && t > 0.0) {
        vec3 on = eye + d * t, e = normalize(cross(axis, vec3(0.3, 0.1, 0.9))), o = cross(axis, e);
        float along = dot(-on, sun), shade = along > 0.0 ? smoothstep(0.96, 1.03, length(on + sun * along)) : 1.0;
        float h = hoop(length(on), clamp(t * 0.0011 / max(0.05, abs(into)), 0.0, 0.05), blue, atan(dot(on, e), dot(on, o)));
        c += (blue ? vec3(0.62, 0.68, 0.86) : vec3(0.80, 0.92, 0.95)) * h * (blue ? 0.16 : 0.26) * (0.06 + 0.94 * shade) * (1.0 - 0.55 * air) * (1.0 - low) * (1.0 - 0.8 * storm) * (1.0 + 0.7 * (1.0 - day));
    }
    // спутники: у Урана пять больших, у Нептуна Тритон и Протей
    for (int k = 0; k < (blue ? 2 : 5); k++) {
        float a = (float(k) - 1.6) * 0.42 + 0.35 * sin(Time * (0.0055 - 0.0006 * float(k)) + float(k) * 2.1), r = blue ? (k == 0 ? 14.4 : 4.8) : 5.1 + 3.4 * float(k);
        vec3 e = normalize(cross(axis, vec3(0.0, 0.0, 1.0))), o = normalize(cross(axis, e)); if (o.y < 0.0) o = -o;
        vec3 at = normalize((o * cos(a) + e * sin(a)) * r - eye);
        vec4 b = globe(d, at, blue ? (k == 0 ? 0.034 : 0.013) : 0.0165 + 0.004 * float(k == 3 ? 2 : k), sun, blue ? 5.0 + float(k) : float(k), axis);
        c = mix(c, b.rgb * 1.35 + c * (0.32 + 0.62 * day), b.a * (1.0 - low) * (1.0 - 0.75 * storm));
    }
    c += sunlight(d, sun, blue ? 0.0036 : 0.0050) * (blue ? 0.75 : 0.85) * (1.0 - 0.85 * storm) * (1.0 - low) + (blue ? vec3(0.45, 0.65, 1.0) : vec3(0.70, 0.95, 0.95)) * 0.16 * pow(max(0.0, dot(d, sun)), 7.0) * day;
    // перистые облака метанового льда: у Нептуна несутся через всё небо
    if (d.y > 0.02) {
        vec2 q = d.xz / d.y * 190.0 + Fire.xz;
        float n = blue ? deck(q * vec2(0.20, 1.4), 12.0, 60.0) : deck(q, 12.0, 8.0);
        c = mix(c, mix(vec3(0.08, 0.11, 0.18), blue ? vec3(0.86, 0.93, 1.0) : vec3(0.92, 1.0, 1.0), day), smoothstep(blue ? 0.56 : 0.60, 0.88, n) * (blue ? 0.52 : 0.24) * smoothstep(0.02, 0.20, d.y));
    }
    c = floors(c, d, hor, day, blue, sun);
    c = mix(c, hor, exp(-abs(d.y) * 16.0) * 0.80);
    if (storm > 0.0) {
        if (blue) {
            // Тёмное пятно: провал с белой каймой закрывает полнеба и медленно вращается
            vec3 at = normalize(vec3(0.55, 0.46, 0.70)); vec3 e = normalize(cross(at, vec3(0.0, 1.0, 0.0))), o = cross(e, at);
            vec2 q = vec2(dot(d, e) * 0.72, dot(d, o)) / max(0.2, dot(d, at)); float r = length(q), a = atan(q.y, q.x) + Time * 0.05 + 2.6 / (0.25 + r), w = fbm(vec3(cos(a) * 1.8, sin(a) * 1.8, r * 5.0), 5);
            float in_ = smoothstep(0.86, 0.30, r + 0.22 * (w - 0.5)) * step(0.0, dot(d, at));
            c = mix(c, mix(vec3(0.006, 0.016, 0.070), vec3(0.030, 0.080, 0.300), w) * (0.35 + 0.9 * day), in_ * storm * 0.95);
            c += vec3(0.80, 0.90, 1.0) * exp(-pow((r + 0.16 * (w - 0.5) - 0.80) / 0.075, 2.0)) * (0.15 + 0.75 * w) * storm * (0.10 + 0.70 * day) * step(0.0, dot(d, at));
            c = mix(c, hor * 0.40, storm * 0.42 * smoothstep(0.35, -0.2, d.y));
        } else c = mix(c, mix(vec3(0.05, 0.10, 0.13), vec3(0.24, 0.44, 0.50), day), storm * 0.62 * smoothstep(-0.4, 0.3, d.y));
        // искры алмазов
        vec2 q = vec2(atan(d.x, d.z) * 30.0, d.y * 26.0); float spark = 0.0;
        for (int k = 0; k < 3; k++) {
            vec2 u = q * (1.0 + 0.55 * float(k)) + vec2(blue ? Time * 9.0 : 0.0, Time * (7.0 + 2.0 * float(k))); vec2 cell = floor(u), f = fract(u) - 0.5;
            vec3 r = hash3(vec3(cell, float(k) * 7.0));
            spark += step(0.94, r.x) * exp(-dot((f - (r.yz - 0.5) * 0.5) * vec2(1.0, 0.45), (f - (r.yz - 0.5) * 0.5) * vec2(1.0, 0.45)) * 90.0) * (0.4 + 0.6 * sin(Time * 20.0 + r.y * 40.0));
        }
        c += vec3(0.85, 1.0, 1.0) * max(0.0, spark) * storm * 0.9 * smoothstep(0.95, 0.2, abs(d.y));
    }
    c = mix(c, blue ? vec3(0.010, 0.024, 0.090) : vec3(0.020, 0.090, 0.110), low * 0.80);
    return c + vec3(0.30, 0.38, 0.50) * Look.y * 0.35;
}

vec3 landing(vec3 d) {
    float world = Look.x, clock = Look.w * 6.28318;
    vec3 sun = normalize(vec3(-sin(clock), cos(clock), 0.0001)), c = heaven(d) * 1.05 + sunlight(d, sun, world > 15.5 ? 0.0036 : 0.0050) * (world > 15.5 ? 0.80 : 0.90);
    bool miranda = world < 14.5, titania = !miranda && world < 15.5, triton = !titania && !miranda && world < 17.5, blue = world > 15.5;
    vec3 at = normalize(miranda ? vec3(0.34, 0.44, -0.80) : titania ? vec3(-0.42, 0.52, -0.72) : triton ? vec3(0.30, 0.50, -0.80) : vec3(-0.30, 0.46, -0.82));
    vec3 side = normalize(cross(at, vec3(0.0, 1.0, 0.0))), over = cross(side, at);
    // кольца Урана с его спутников видны почти с ребра и стоят торчком
    vec3 axis = normalize(blue ? over * 0.88 + side * 0.42 + at * (triton ? 0.36 : 0.05) : side * 0.96 + over * 0.26 + at * (miranda ? 0.075 : 0.045));
    float size = miranda ? 0.255 : titania ? 0.112 : triton ? 0.135 : 0.290;
    if (triton) {
        // тончайший воздух Тритона: голубая полоска у горизонта и слоистая дымка
        c += vec3(0.20, 0.34, 0.62) * exp(-max(0.0, d.y) * 26.0) * (0.06 + 0.24 * smoothstep(-0.2, 0.3, sun.y)) + vec3(0.55, 0.42, 0.42) * exp(-pow((d.y - 0.055) / 0.010, 2.0)) * 0.05;
    }
    // соседние спутники
    for (int k = 0; k < 7; k++) {
        if (blue ? k < 5 : k > 4) continue;
        if (miranda && k == 0 || titania && k == 3 || triton && k == 5 || world > 17.5 && k == 6) continue;
        float e = Time * (0.0042 - 0.0003 * float(k)) + float(k) * 1.9, far = 0.30 + 0.17 * float(blue ? k - 4 : k);
        vec3 to = normalize(at + normalize(cross(axis, at)) * far * 1.7 * cos(e) + axis * 0.05 * sin(e));
        vec4 b = globe(d, to, k == 5 ? 0.030 : k == 6 ? 0.010 : 0.014 + 0.003 * float(k == 3 ? 2 : 0), sun, float(k), axis);
        c = mix(c, b.rgb * 1.2, b.a);
    }
    float a = acos(clamp(dot(d, at), -1.0, 1.0));
    c += (blue ? vec3(0.22, 0.42, 1.0) : vec3(0.45, 0.90, 0.95)) * 0.10 * exp(-max(0.0, a - size) * 13.0);
    if (a < size * 3.2) c = host(c, d, at, size, axis, sun, blue);
    return c;
}

void main() {
    vec3 d = normalize(dir);
    vec3 c = Look.x < 13.5 ? inside(d, false) : Look.x > 15.5 && Look.x < 16.5 ? inside(d, true) : landing(d);
    fragColor = vec4(c + (hash(vec3(gl_FragCoord.xy, 1.0)) - 0.5) * 0.006, 1.0);
}
