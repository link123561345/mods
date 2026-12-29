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

// плоский шум вдвое дешевле объёмного: облачному морю третья координата не нужна
float flat_(vec2 p) {
    vec2 i = floor(p), f = fract(p); f = f * f * (3.0 - 2.0 * f);
    vec4 h = fract((vec4(i.x, i.x + 1.0, i.x, i.x + 1.0) * 0.1031 + vec4(i.y, i.y, i.y + 1.0, i.y + 1.0) * 0.1737)); h = fract(h * (h + 33.33) * (h * 7.13 + 3.7));
    return mix(mix(h.x, h.y, f.x), mix(h.z, h.w, f.x), f.y);
}

float rolls(vec2 p, int octaves) {
    float v = 0.0, a = 0.5, sum = 0.0;
    for (int i = 0; i < octaves; i++) { v += a * flat_(p); sum += a; p = p * mat2(1.62, 1.22, -1.22, 1.62) + 17.1; a *= 0.5; }
    return v / sum;
}

// высота вершин облаков в точке: гряды, башни и промоины. big - без мелочи, для луча и теней
float tops(vec2 q, bool blue, float wind, bool big) {
    q.x += Time * wind;
    vec2 s = blue ? q * vec2(0.0034, 0.0125) : q * vec2(0.0062, 0.0088);
    float warp = rolls(s * 0.8 + 3.0, 2), roll = rolls(vec2(s.x + warp * 1.7, s.y + warp * 2.3 + Time * 0.003) + 40.0, big ? 3 : 5), tower = smoothstep(0.50, 0.82, rolls(s * 2.1 + warp + 80.0, 2));
    if (big) return clamp(roll * 0.95 + tower * 0.41, 0.0, 1.3);
    // цветная капуста на башнях, длинные волокна между ними
    float puff = 1.0 - abs(2.0 * rolls(q * 0.045 + warp * 4.0 + Time * 0.01, 4) - 1.0);
    return clamp(roll * 0.95 + tower * (0.30 + 0.22 * puff) + (puff - 0.5) * 0.10, 0.0, 1.3);
}

// тёмное пятно и его белый спутник плывут по облакам далеко внизу. x - тень, y - белая кайма
vec2 spot(vec2 q) {
    vec2 u = (q - vec2(420.0, 620.0)) / vec2(330.0, 170.0); float l = length(u), w = rolls(q * 0.012 + 7.0, 4);
    vec2 v = (q - vec2(-380.0, 520.0)) / vec2(120.0, 44.0);
    return vec2(smoothstep(1.05, 0.55, l + 0.35 * (w - 0.5)), exp(-pow((l + 0.3 * (w - 0.5) - 1.08) / 0.13, 2.0)) * smoothstep(0.5, -0.8, u.y) + 0.9 * smoothstep(1.0, 0.3, length(v) + 0.6 * (w - 0.5)));
}

// облачное море под платформой: луч шагает сквозь слой, свет приходит от Солнца
vec3 floors(vec3 c, vec3 d, vec3 hor, float day, bool blue, vec3 sun) {
    if (d.y > -0.004) return c;
    vec3 deep = mix(blue ? vec3(0.008, 0.018, 0.060) : vec3(0.014, 0.055, 0.075), blue ? vec3(0.030, 0.085, 0.300) : vec3(0.080, 0.300, 0.370), day);
    vec3 lit = blue ? vec3(0.66, 0.80, 1.0) : vec3(0.90, 1.0, 0.99), body = blue ? vec3(0.14, 0.32, 0.84) : vec3(0.38, 0.76, 0.81);
    float high = Fire.y - 88.0, low = Fire.y - 14.0, wind = blue ? 26.0 : 6.0;
    c = deep;
    if (high > 1.0) {
        // у горизонта луч скользит вдоль слоя: дальше считаем только верх облаков
        float a = high / -d.y, len = min((low - high) / -d.y, 420.0), thin = 1.0, sum = 0.0, h = 0.0, far = 0.0; vec2 q = vec2(0.0); vec3 got = vec3(0.0);
        float jit = 0.30 + 0.40 * hash(vec3(gl_FragCoord.xy, 7.0)), t = a, lean = 0.6 + 0.4 * dot(normalize(d.xz + vec2(0.0001)), normalize(sun.xz + vec2(0.0001)));
        for (int i = 0; i < 16; i++) {
            float k = (float(i) + jit) / 16.0; t = a + len * k * (0.35 + 0.65 * k); q = Fire.xz + d.xz * t;
            float y = (Fire.y + d.y * t - 14.0) / 74.0, top = tops(q, blue, wind, true), over = top - y;
            // чем глубже под вершиной, тем темнее; наверху цветная капуста светится
            float dens = smoothstep(-0.02, 0.24, over) * (0.30 + 0.70 * k), light = exp(-max(over, 0.0) * 2.4);
            vec3 tone = mix(body * 0.42, mix(body, lit, smoothstep(0.34, 0.86, y + 0.12)), light);
            got += tone * dens * thin; h += top * dens * thin; sum += dens * thin; far += t * dens * thin; thin *= 1.0 - dens;
            if (thin < 0.03) break;
        }
        got /= max(sum, 0.001); h /= max(sum, 0.001); if (sum > 0.02) { t = far / sum; q = Fire.xz + d.xz * t; }
        // склон к Солнцу светлый, от Солнца - в тени соседней башни
        vec2 to = normalize(sun.xz + vec2(0.0001)) * 26.0; float side = clamp(0.80 - (tops(q + to, blue, wind, true) - tops(q, blue, wind, true)) * 3.0 + 0.55 * (tops(q, blue, wind, false) - tops(q, blue, wind, true) + 0.02) * 4.0, 0.34, 1.32);
        got = side < 1.0 ? mix(body * 0.42, got, 0.10 + 0.90 * side) : got * (0.6 + 0.4 * side);
        got = mix(got, body * (0.30 + 0.75 * smoothstep(0.35, 0.95, rolls(q * (blue ? vec2(0.0034, 0.0125) : vec2(0.0062, 0.0088)) * 1.6, 4))), smoothstep(700.0, 2600.0, t));
        c = mix(deep, got * (0.07 + 1.05 * day), clamp(sum, 0.0, 1.0));
        c += lit * 0.16 * pow(max(0.0, dot(d, sun)), 8.0) * day * smoothstep(0.6, 1.0, h);
        if (blue) { vec2 sp = spot(q - Fire.xz * 0.0 + vec2(Time * 1.2, 0.0)); c = mix(c, vec3(0.020, 0.050, 0.210) * (0.25 + 0.9 * day), sp.x * 0.80); c += lit * sp.y * (0.06 + 0.55 * day) * (0.5 + 0.5 * h); }
        // молнии внизу подсвечивают облака изнутри, даже когда не гремит
        float cell = floor(Time * 1.6), seed = hash(vec3(cell, 2.0, 9.0)); vec2 at = (hash3(vec3(cell, 5.0, 1.0)).xy - 0.5) * 900.0;
        float bolt = step(blue ? 0.72 : 0.84, seed) * (0.5 + 0.5 * sin(Time * 70.0)) * exp(-fract(Time * 1.6) * 5.0), own = Look.y;
        c += vec3(0.62, 0.74, 1.0) * (bolt * 0.55 * exp(-dot(q - Fire.xz - at, q - Fire.xz - at) / 14000.0) + own * exp(-dot(q - Fire.xz - vec2(-70.0, 50.0), q - Fire.xz - vec2(-70.0, 50.0)) / 12000.0)) * (0.35 + 0.9 * (1.0 - h));
        c = mix(c, hor * 0.92, 1.0 - exp(-t * (blue ? 0.00062 : 0.00078)));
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
        float rr = length(on), dust = blue ? 0.10 * smoothstep(1.50, 1.70, rr) * smoothstep(2.62, 2.50, rr) * (0.5 + 0.5 * noise(vec3(rr * 60.0, 1.0, 1.0))) : (0.16 + 0.20 * noise(vec3(rr * 90.0, 2.0, 1.0)) * noise(vec3(rr * 23.0, 5.0, 1.0))) * smoothstep(1.50, 1.64, rr) * smoothstep(2.10, 1.98, rr);
        h += dust * smoothstep(0.03, 0.0, t * 0.0011 / max(0.05, abs(into)));
        c += (blue ? vec3(0.62, 0.68, 0.86) : vec3(0.80, 0.92, 0.95)) * h * (blue ? 0.24 : 0.38) * (0.06 + 0.94 * shade) * (1.0 - 0.55 * air) * (1.0 - low) * (1.0 - 0.8 * storm) * (1.0 + 0.7 * (1.0 - day));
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
    float ang = acos(clamp(dot(d, sun), -1.0, 1.0));
    c += (vec3(1.0, 0.94, 0.86) * exp(-pow((ang - 0.384) / 0.016, 2.0)) * 0.10 + vec3(1.0, 0.62, 0.44) * exp(-pow((ang - 0.366) / 0.010, 2.0)) * 0.05 + vec3(1.0) * exp(-pow((abs(atan(d.x - sun.x, d.y - sun.y)) - 1.5708) / 0.20, 2.0)) * exp(-pow((ang - 0.392) / 0.030, 2.0)) * 0.16) * day * (1.0 - storm) * (1.0 - low) * smoothstep(0.0, 0.08, d.y);
    if (d.y > 0.0 && day < 0.98) {
        vec3 pole = normalize(blue ? vec3(-0.70, 0.36, 0.62) : vec3(-0.62, 0.52, 0.58)); float r_ = acos(clamp(dot(d, pole), -1.0, 1.0)), th = atan(dot(d, normalize(cross(pole, vec3(0.0, 1.0, 0.0)))), dot(d, normalize(cross(pole, cross(pole, vec3(0.0, 1.0, 0.0))))));
        float edge_ = 0.52 + 0.07 * sin(th * 3.0 + Time * 0.10) + 0.10 * (fbm(vec3(cos(th) * 2.0, sin(th) * 2.0, Time * 0.03), 4) - 0.5), ray = pow(fbm(vec3(th * 14.0, Time * 0.25, r_ * 1.5), 3), 1.6), v = (r_ - edge_) / 0.30;
        float curtain = smoothstep(-0.05, 0.02, v) * exp(-max(v, 0.0) * 4.2) * (0.25 + 1.7 * ray);
        c += mix(blue ? vec3(0.24, 0.55, 1.0) : vec3(0.30, 1.0, 0.80), vec3(0.78, 0.34, 1.0), clamp(v * 1.6, 0.0, 1.0)) * curtain * 0.42 * (1.0 - day) * (1.0 - 0.8 * storm) * (1.0 - low) * smoothstep(0.0, 0.14, d.y);
    }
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
        c += vec3(0.20, 0.34, 0.62) * exp(-abs(d.y) * 24.0) * (0.06 + 0.24 * smoothstep(-0.2, 0.3, sun.y)) + vec3(0.55, 0.42, 0.42) * exp(-pow((d.y - 0.055) / 0.010, 2.0)) * 0.05;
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
