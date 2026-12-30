#version 150

// Небо станции: разрушенная Земля под ногами, расколотая Луна вдали, Солнце без воздуха
uniform float Time;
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

// расстояние до границы плит: ноль на трещинах
float plates(vec3 p) {
    vec3 cell = floor(p), f = fract(p);
    float a = 9.0, b = 9.0;
    for (int x = -1; x <= 1; x++) for (int y = -1; y <= 1; y++) for (int z = -1; z <= 1; z++) {
        vec3 o = vec3(x, y, z), r = o + hash3(cell + o) - f;
        float d = dot(r, r);
        if (d < a) { b = a; a = d; } else if (d < b) b = d;
    }
    return sqrt(b) - sqrt(a);
}

vec3 glow(float t) {
    t = clamp(t, 0.0, 1.3);
    return vec3(1.0, 0.0, 0.0) * smoothstep(0.0, 0.45, t) * 0.9 + vec3(0.30, 0.42, 0.02) * smoothstep(0.25, 0.8, t) + vec3(0.10, 0.45, 0.42) * smoothstep(0.7, 1.25, t);
}

vec2 round_(vec3 ro, vec3 rd, float r) {
    float b = dot(ro, rd), h = b * b - dot(ro, ro) + r * r;
    return h < 0.0 ? vec2(1.0e6, -1.0e6) : vec2(-b - sqrt(h), -b + sqrt(h));
}

vec3 spin3(vec3 v, vec3 k, float a) { return v * cos(a) + cross(k, v) * sin(a) + k * dot(k, v) * (1.0 - cos(a)); }

// куда ударил взрыв и чаша, которую он вырвал
const vec3 WOUND = vec3(0.45, 0.72, -0.62);
const float BOWL = 0.40;

// осколки коры: многогранники вокруг раны и цепочкой вдоль орбиты
void shards(vec3 ro, vec3 rd, vec3 sun, vec3 e, inout float best, inout vec3 color) {
    vec3 side = normalize(cross(e, vec3(0.2, 1.0, 0.1))), up = cross(side, e);
    for (int i = 0; i < 26; i++) {
        float n = float(i);
        vec3 q = hash3(vec3(n, 3.0, 1.0)), w = hash3(vec3(n, 7.0, 2.0)) - 0.5;
        float far = i < 14 ? 1.02 + 0.40 * q.x * q.x + 0.12 * q.y : 1.22 + 0.55 * q.x, size = (i < 14 ? 0.026 + 0.070 * q.z * q.z : 0.012 + 0.026 * q.z);
        vec3 at = i < 14 ? normalize(e + side * w.x * 1.15 + up * w.y * 1.15) * far : spin3(normalize(e * 0.6 + side), up, (n - 14.0) * 0.36 + w.z * 0.3) * far + up * w.x * 0.34;
        vec3 lo = ro - at;
        vec2 h = round_(lo, rd, size);
        if (h.y < 0.0 || h.x > best || h.x < 0.0) continue;
        vec3 axis = normalize(w + 0.001);
        float a = Time * (0.02 + 0.05 * q.y) + n, tn = h.x, tf = h.y;
        vec3 lp = spin3(lo, axis, -a), ld = spin3(rd, axis, -a), nn = normalize(lp + ld * tn);
        float face = 0.0;
        for (int k = 0; k < 7; k++) {
            vec3 pn = normalize(hash3(vec3(n, float(k), 4.0)) - 0.5);
            float dn = dot(ld, pn), th = (size * (0.40 + 0.45 * hash(vec3(n, float(k), 5.0))) - dot(lp, pn)) / dn;
            if (dn < 0.0) { if (th > tn) { tn = th; nn = pn; face = float(k); } } else tf = min(tf, th);
        }
        if (tn > tf || tn > best) continue;
        best = tn;
        vec3 p = (lp + ld * tn) / size, wn = spin3(normalize(nn + 0.7 * (vec3(noise(p * 3.0 + n), noise(p * 3.0 + 30.0), noise(p * 3.0 + 60.0)) - 0.5)), axis, a);
        float g = fbm(p * 2.2 + n * 3.0, 4), vein = pow(1.0 - abs(2.0 * fbm(p * 1.6 + n, 4) - 1.0), 7.0);
        color = mix(vec3(0.05, 0.040, 0.035), vec3(0.24, 0.19, 0.16), g) * (0.05 + 2.3 * max(0.0, dot(wn, sun)));
        color += glow(0.18 + 0.70 * vein) * (0.05 + 0.85 * vein) * (mod(face, 3.0) < 1.0 ? 1.0 : 0.12) * (i < 14 ? 1.0 : 0.25);
    }
}

// вся картина: шар единичного радиуса в начале координат. best - докуда луч свободен
vec4 ruin(vec3 ro, vec3 rd, vec3 sun, bool rocks) {
    float a = 0.16 * sin(Time * 0.012);
    vec3 k = vec3(0.0, 1.0, 0.0), e = spin3(normalize(WOUND), k, a), c = vec3(0.0);
    float best = 1.0e5, seen = 0.0;
    vec2 h = round_(ro, rd, 1.0);
    if (h.x < 1.0e5 && h.y > 0.0) {
        vec3 p = ro + rd * h.x, m = spin3(p, k, -a);
        float rag = 0.13 * (fbm(m * 5.0 + 2.0, 4) - 0.5) + 0.05 * (noise(m * 17.0) - 0.5), open = length(p - e * 1.06) - BOWL - rag;
        bool hole = open < 0.0;
        if (hole) {
            // внутри чаши: дальняя стенка или обнажённое ядро
            vec2 far = round_(ro - e * 1.06, rd, BOWL), core = round_(ro, rd, 0.60);
            float t = far.y;
            bool heart = core.x < t && core.x > 0.0;
            if (heart) t = core.x;
            p = ro + rd * t;
            m = spin3(p, k, -a);
            if (length(p) < 1.0 || heart) {
                float d = length(p), layer = fbm(vec3(d * 13.0, m.xy * 2.4), 4), vein = pow(1.0 - abs(2.0 * fbm(m * 6.0 + vec3(0.0, Time * 0.008, 0.0), 5) - 1.0), 5.0);
                vec3 n = heart ? normalize(p) : normalize(e * 1.06 - p);
                float hot = heart ? 0.80 + 0.40 * fbm(m * 7.0 + Time * 0.02, 5) : mix(1.05, 0.16, smoothstep(0.64, 0.97, d)) * (0.70 + 0.55 * layer);
                c = glow(hot + 0.35 * vein) * (heart ? 1.1 : 0.34 + 0.9 * vein + 0.55 * smoothstep(0.86, 0.66, d));
                c += mix(vec3(0.07, 0.05, 0.04), vec3(0.30, 0.20, 0.15), layer) * max(0.0, dot(n, sun)) * 1.2 * (heart ? 0.2 : 1.0);
                c *= heart ? 1.0 : 0.65 + 0.35 * smoothstep(0.0, 0.30, -open);
                seen = 1.0;
                best = t;
            }
        } else {
            vec3 n = normalize(p), w = m * 1.55 + vec3(2.7, 1.3, 5.1), warp = m + 0.10 * (vec3(fbm(m * 6.0, 3), fbm(m * 6.0 + 7.0, 3), fbm(m * 6.0 + 13.0, 3)) - 0.5);
            float relief = fbm(w + 0.55 * vec3(fbm(w * 1.7, 4), fbm(w * 1.7 + 5.0, 4), fbm(w * 1.7 + 9.0, 4)), 6), land = smoothstep(0.500, 0.516, relief), ang = acos(clamp(dot(p, e), -1.0, 1.0));
            // высохшие моря светлее от соли, суша чёрная от огня; дальняя сторона ещё помнит цвета
            float spared = smoothstep(1.25, 2.3, ang + 0.5 * (fbm(m * 3.0, 4) - 0.5));
            vec3 sea = mix(vec3(0.115, 0.105, 0.105), vec3(0.33, 0.30, 0.275), smoothstep(0.36, 0.50, relief)), soil = mix(vec3(0.045, 0.034, 0.030), vec3(0.17, 0.115, 0.085), fbm(m * 9.0, 4));
            soil = mix(soil, vec3(0.13, 0.13, 0.085), spared * 0.7);
            sea = mix(sea, vec3(0.05, 0.10, 0.14), spared * 0.75);
            vec3 ground = mix(sea, soil, land);
            // наклон рельефа ловит свет у терминатора
            vec3 t1 = normalize(cross(n, vec3(0.1, 1.0, 0.2))), t2 = cross(n, t1);
            float b0 = fbm(m * 11.0, 4), bx = fbm((m + t1 * 0.012) * 11.0, 4), by = fbm((m + t2 * 0.012) * 11.0, 4);
            vec3 nb = normalize(n - (t1 * (bx - b0) + t2 * (by - b0)) * 3.2);
            float day = max(0.0, dot(nb, sun)) * smoothstep(-0.05, 0.12, dot(n, sun));
            c = ground * day * vec3(1.0, 0.93, 0.84) * 2.5;
            float big = plates(warp * 2.1 + 3.0), fine = plates(warp * 5.4 + 8.0), near = smoothstep(1.9, 0.35, ang), wide = 0.007 + 0.030 * near * near;
            float gap = smoothstep(wide, wide * 0.2, big) * (0.35 + 0.65 * near) + 0.75 * smoothstep(wide * 0.6, 0.0, fine) * smoothstep(1.7, 0.6, ang);
            float beat = 0.85 + 0.15 * sin(Time * 0.7 + m.x * 5.0);
            c = mix(c, glow(0.55 + 0.45 * near) * (0.55 + 0.6 * near), clamp(gap, 0.0, 1.0) * beat);
            c += glow(0.42) * exp(-big * mix(44.0, 20.0, near)) * near * 0.26 * beat;
            // край раны раскалён
            c += glow(0.70) * exp(-open * 34.0) * 0.8;
            // пепельные облака тянутся от раны
            vec3 cw = m * vec3(2.6, 4.4, 2.6) + vec3(Time * 0.006, 0.0, 0.0) + 1.1 * vec3(fbm(m * 2.2 + 31.0, 4), fbm(m * 2.2 + 41.0, 4), fbm(m * 2.2 + 51.0, 4));
            float ash = smoothstep(0.50, 0.72, fbm(cw * 1.3, 5)) * smoothstep(0.0, 0.35, open);
            c = mix(c, vec3(0.34, 0.27, 0.23) * (0.015 + 1.5 * max(0.0, dot(n, sun)) * smoothstep(-0.05, 0.15, dot(n, sun))) + glow(0.35) * 0.10 * near, ash * 0.62);
            float rim = pow(1.0 - max(0.0, -dot(n, rd)), 3.0);
            c += rim * (vec3(0.62, 0.30, 0.16) * (0.06 + 1.0 * smoothstep(-0.25, 0.6, dot(n, sun))) + glow(0.4) * 0.25 * near);
            seen = 1.0;
            best = h.x;
        }
    }
    if (rocks) {
        float was = best;
        shards(ro, rd, sun, e, best, c);
        if (best < was) seen = 1.0;
    }
    // дымка: свечение над раной и тонкий пепельный ореол
    float along = max(0.0, -dot(ro, rd)), miss = length(ro + rd * along), o2 = max(0.0, -dot(ro - e * 1.25, rd)), d2 = length(ro - e * 1.25 + rd * min(o2, best));
    c += glow(0.5) * exp(-d2 * d2 * 17.0) * 0.20 + vec3(1.0, 0.55, 0.25) * exp(-d2 * d2 * 60.0) * 0.10;
    if (seen < 0.5 && along > 0.0) c += vec3(0.75, 0.36, 0.20) * exp(-max(0.0, miss - 1.0) * 26.0) * (0.06 + 0.42 * smoothstep(-0.5, 0.7, dot(normalize(ro + rd * along), sun)));
    // искры и пыль на орбите
    if (rocks) for (int i = 0; i < 34; i++) {
        vec3 q = hash3(vec3(float(i), 5.0, 8.0)), at = normalize(e + (q - 0.5) * 2.4) * (1.05 + 0.9 * hash(vec3(float(i), 9.0, 1.0))) - ro;
        float al = dot(at, rd);
        if (al < 0.0 || al > best) continue;
        float d = length(at - rd * al) / al;
        c += glow(0.55 + 0.5 * q.x) * exp(-d * d * 3.0e5) * (0.6 + 0.5 * sin(Time * (0.5 + q.y) + float(i)));
    }
    return vec4(c, seen);
}

// Луна: две половины и крошка между ними
vec3 moons(vec3 rd, vec3 at, float r, vec3 sun, inout vec3 back) {
    float along = dot(rd, at);
    if (along < 0.0 || length(rd * along - at) > r * 2.6) return back;
    vec3 cut = normalize(vec3(0.8, 0.45, 0.2));
    float best = 1.0e5;
    for (int i = 0; i < 2; i++) {
        float s = i == 0 ? 1.0 : -1.0;
        vec3 c = at + cut * s * r * 0.20 + vec3(0.0, s * r * 0.10, 0.0);
        vec2 h = round_(-c, rd, r);
        if (h.x > 1.0e5) continue;
        vec3 p = rd * h.x - c, n = normalize(p);
        float side = dot(p, cut) * s / r + 0.10 * (fbm(p / r * 3.0, 3) - 0.5), t = h.x, inner = 0.0;
        if (side < 0.0) {
            // срез: видна внутренность
            t = dot(c, cut) / dot(rd, cut);
            p = rd * t - c;
            if (length(p) > r || t < 0.0) continue;
            n = -cut * s;
            inner = 1.0;
        }
        if (t > best) continue;
        best = t;
        vec3 q = p / r;
        float spots = fbm(q * 2.1 + 4.0, 5), pits = fbm(q * 9.0, 4);
        vec3 c0 = mix(vec3(0.20, 0.20, 0.21), vec3(0.62, 0.60, 0.57), smoothstep(0.36, 0.62, spots)) * (0.7 + 0.6 * pits);
        back = c0 * (0.012 + 1.35 * max(0.0, dot(normalize(n + (vec3(pits, spots, noise(q * 21.0)) - 0.5) * 0.35), sun)));
        back += inner * glow(0.55 - 0.42 * length(q)) * 0.35 * pits;
    }
    for (int i = 0; i < 16; i++) {
        vec3 q = hash3(vec3(float(i), 2.0, 6.0)) - 0.5, p = at + cross(cut, normalize(q)) * r * (0.5 + 1.6 * hash(vec3(float(i), 1.0, 1.0))) + q * r * 0.5;
        float d = length(cross(rd, p)) / r, size = 0.02 + 0.05 * abs(q.x);
        if (best > 1.0e4) back = mix(back, vec3(0.50, 0.48, 0.46), smoothstep(size, size * 0.6, d) * step(0.0, dot(rd, p)));
    }
    return back;
}

void main() {
    vec3 rd = normalize(dir), sun = normalize(vec3(-0.62, 0.42, -0.66)), ro = vec3(0.0);
    bool home = Fire.w > 0.5;
    if (home) {
        // «вверх» - прочь от раны: ядро горит прямо под ногами
        vec3 up = normalize(WOUND), t = normalize(cross(vec3(0.0, 0.0, 1.0), up)), b = cross(t, up);
        rd = normalize(t * rd.x + up * rd.y + b * rd.z);
        ro = up * 1.235 + (t * Fire.x + b * Fire.z) * 0.00030;
    }
    // станция идёт по орбите: звёзды медленно поворачиваются
    vec3 color = heaven(spin3(rd, normalize(vec3(0.3, 1.0, 0.2)), Time * 0.0016)) * 1.15 + vec3(0.003, 0.003, 0.006);
    float c = dot(rd, sun);
    color += vec3(1.0, 0.95, 0.86) * (smoothstep(0.99965, 0.99985, c) * 6.0 + pow(max(0.0, c), 1800.0) * 1.6 + pow(max(0.0, c), 90.0) * 0.20 + pow(max(0.0, c), 9.0) * 0.045);
    color = moons(rd, vec3(-0.90, 0.30, 0.62) * 3.0, 0.21, sun, color);
    // Земля: центр ниже и южнее, шар занимает половину неба
    if (!home) ro = -normalize(vec3(0.10, -0.54, 0.80)) * 1.62
    // камера ходит по станции: крошечный параллакс
        + (Fire.xyz - vec3(-20.0, 122.0, 0.0)) * 0.00022;
    // мир шейдера развёрнут так, чтобы рана смотрела на станцию
    vec4 e = ruin(ro, rd, sun, true);
    color = mix(color, vec3(0.0), e.a) + e.rgb;
    if (home) {
        // когда осколок успокоился, жар спадает и проступают звёзды
        float calm = Fire.w - 1.0, low = pow(1.0 - abs(dot(rd, normalize(WOUND))), 5.0);
        color = mix(color, color * vec3(0.55, 0.62, 0.85), calm * 0.6);
        color += mix(vec3(0.42, 0.15, 0.06), vec3(0.10, 0.16, 0.30), calm) * low * (0.55 + 0.45 * fbm(rd * 3.0 + Time * 0.01, 4));
    }
    color = color / (0.86 + 0.36 * color);
    color += (hash(vec3(gl_FragCoord.xy, 1.0)) - 0.5) * 0.008;
    fragColor = vec4(color, 1.0);
}
