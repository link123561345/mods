#version 150

uniform float Time;
uniform float Aspect;
uniform vec2 Look;

in vec2 uv;
in vec4 tint;

out vec4 fragColor;

const float PI = 3.14159265;
const vec3 SUN = vec3(-124.0, 0.0, -85.0);
const float BOOM = 14.0;
const float MOON_BOOM = 15.6;
const vec3 MOON = vec3(2.35, 0.72, 0.35);

// ---------- шум ----------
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

float ridge(vec3 p, int octaves) { return 1.0 - abs(2.0 * fbm(p, octaves) - 1.0); }

// расстояние между двумя ближайшими ячейками: ноль на границах плит
float plates(vec3 p) {
    vec3 cell = floor(p), f = fract(p);
    float a = 9.0, b = 9.0;
    for (int x = -1; x <= 1; x++)
        for (int y = -1; y <= 1; y++)
            for (int z = -1; z <= 1; z++) {
                vec3 o = vec3(x, y, z);
                vec3 r = o + hash3(cell + o) - f;
                float d = dot(r, r);
                if (d < a) { b = a; a = d; } else if (d < b) b = d;
            }
    return sqrt(b) - sqrt(a);
}

// ---------- геометрия ----------
mat3 spinY(float a) { return mat3(cos(a), 0.0, -sin(a), 0.0, 1.0, 0.0, sin(a), 0.0, cos(a)); }
mat3 spinX(float a) { return mat3(1.0, 0.0, 0.0, 0.0, cos(a), sin(a), 0.0, -sin(a), cos(a)); }

vec3 around(vec3 v, vec3 axis, float a) {
    return v * cos(a) + cross(axis, v) * sin(a) + axis * dot(axis, v) * (1.0 - cos(a));
}

vec2 sphere(vec3 ro, vec3 rd, float r) {
    float b = dot(ro, rd);
    float h = b * b - dot(ro, ro) + r * r;
    if (h < 0.0) return vec2(1.0e9, -1.0e9);
    h = sqrt(h);
    return vec2(-b - h, -b + h);
}

// ---------- цвет (линейный свет) ----------
vec3 heat(float t) {
    t = clamp(t, 0.0, 1.2);
    return vec3(smoothstep(0.0, 0.4, t), pow(t, 2.4) * 0.75, pow(t, 5.0) * 0.6) * (0.08 + 3.4 * t * t);
}

// та же голубая плазма, что и у звезды
vec3 plasma(float t) {
    t = clamp(t, 0.0, 1.2);
    return vec3(pow(t, 4.0) * 0.75, pow(t, 2.0) * 0.72, smoothstep(0.0, 0.45, t)) * (0.08 + 3.4 * t * t);
}

float cooled = 1.0;

vec3 starTone(float h) {
    return h < 0.25 ? vec3(1.0, 0.62, 0.38) : h < 0.6 ? vec3(1.0, 0.93, 0.82) : vec3(0.68, 0.80, 1.0);
}

// ---------- звёздное небо ----------
vec3 starLayer(vec3 dir, float density, float seed, float amount) {
    vec3 p = dir * density;
    vec3 cell = floor(p);
    vec3 r = hash3(cell + seed);
    if (r.x > amount) return vec3(0.0);
    vec3 at = normalize(cell + 0.3 + 0.4 * hash3(cell + seed + 9.0)) * density;
    float d = length(at - p);
    float mag = pow(r.y, 7.0);
    float size = 0.035 + 0.05 * mag;
    return starTone(r.z) * (0.10 + 5.0 * mag) * exp(-d * d / (size * size));
}

vec3 sky(vec3 dir) {
    vec3 c = starLayer(dir, 42.0, 1.0, 0.16) + starLayer(dir, 95.0, 21.0, 0.22) * 0.6 + starLayer(dir, 170.0, 41.0, 0.25) * 0.25;
    // Млечный Путь с пылевыми прожилками
    vec3 pole = normalize(vec3(0.42, 0.80, 0.30));
    float band = exp(-pow(dot(dir, pole) * 3.4, 2.0));
    float cloud = fbm(dir * 3.5 + 4.0, 5);
    float lanes = smoothstep(0.42, 0.66, fbm(dir * vec3(5.0, 9.0, 5.0) + 11.0, 5)) * exp(-pow(dot(dir, pole) * 7.0, 2.0));
    vec3 milk = mix(vec3(0.020, 0.024, 0.040), vec3(0.060, 0.045, 0.034), cloud) * band * (0.25 + 1.5 * cloud * cloud);
    c = c * (1.0 + band) + milk * (1.0 - 0.85 * lanes);
    return c;
}

// ---------- Земля ----------
vec3 earth(vec3 n, vec3 v, vec3 light, float t) {
    mat3 spin = spinX(0.35) * spinY(t * 0.035);
    vec3 m = n * spin;
    vec3 epicentre = normalize(vec3(0.05, 0.22, -1.0)) * (spinX(0.35) * spinY(BOOM * 0.035));

    vec3 w = m * 1.55 + vec3(2.7, 1.3, 5.1);
    float relief = fbm(w + 0.55 * vec3(fbm(w * 1.7, 4), fbm(w * 1.7 + 5.0, 4), fbm(w * 1.7 + 9.0, 4)), 6);
    float land = smoothstep(0.505, 0.513, relief);
    float high = clamp((relief - 0.51) * 7.0, 0.0, 1.0);
    float lat = abs(m.y);
    float dry = smoothstep(0.35, 0.65, fbm(m * 3.0 + 20.0, 4) + 0.35 * exp(-pow((lat - 0.38) * 6.0, 2.0)));
    vec3 soil = mix(vec3(0.022, 0.070, 0.016), vec3(0.30, 0.19, 0.085), dry);
    soil = mix(soil, vec3(0.10, 0.10, 0.065), smoothstep(0.55, 0.8, lat));
    soil = mix(soil, vec3(0.13, 0.095, 0.07), high * 0.7) * (0.65 + 0.7 * noise(m * 38.0));
    vec3 sea = mix(vec3(0.0030, 0.014, 0.050), vec3(0.010, 0.075, 0.105), smoothstep(0.44, 0.51, relief));
    vec3 ground = mix(sea, soil, land);
    float ice = smoothstep(0.80, 0.86, lat + 0.12 * (fbm(m * 6.0, 4) - 0.5));
    ground = mix(ground, vec3(0.62, 0.68, 0.74), ice);

    vec3 cw = m * vec3(2.3, 4.0, 2.3) + vec3(t * 0.02, 0.0, 0.0);
    cw += 0.9 * vec3(fbm(m * 2.2 + 31.0, 4), fbm(m * 2.2 + 41.0, 4), fbm(m * 2.2 + 51.0, 4));
    float cloud = smoothstep(0.50, 0.74, fbm(cw * 1.35, 6));

    // огненный фронт расходится от эпицентра
    float ang = acos(clamp(dot(m, epicentre), -1.0, 1.0)) + (fbm(m * 5.0 + 3.0, 4) - 0.5) * 0.9;
    float front = pow(clamp((t - 3.5) / 9.0, 0.0, 1.0), 1.7) * 3.7 - 0.3;
    float burn = smoothstep(front + 0.05, front - 0.35, ang);
    float rim = exp(-pow((ang - front + 0.08) * 7.0, 2.0)) * smoothstep(3.6, 4.6, t);
    float redness = smoothstep(3.5, 11.0, t);

    float nl = dot(n, light);
    float day = max(0.0, nl);
    float dusk = exp(-pow((nl - 0.04) * 7.0, 2.0));
    vec3 lightTone = mix(vec3(1.0, 0.97, 0.92), vec3(1.0, 0.50, 0.28), dusk * 0.7) * 3.0;

    vec3 char1 = vec3(0.020, 0.013, 0.011) * (0.5 + 1.3 * noise(m * 22.0));
    ground = mix(ground, char1, burn);
    vec3 c = ground * day * lightTone;
    float glint = pow(max(0.0, dot(reflect(-light, n), v)), 55.0) * (1.0 - land) * (1.0 - burn) * (1.0 - ice);
    c += vec3(1.0, 0.86, 0.66) * glint * 1.6 * step(0.0, nl);
    vec3 cloudTone = mix(vec3(0.78), vec3(0.10, 0.060, 0.045), max(burn, redness * 0.7));
    c = mix(c, cloudTone * (day * lightTone * 0.62 + 0.004), cloud * (0.92 - 0.45 * burn));
    // огни городов на ночной стороне
    float cities = pow(noise(m * 70.0), 6.0) * smoothstep(0.55, 0.7, fbm(m * 9.0 + 60.0, 3)) * 5.0;
    c += vec3(1.0, 0.62, 0.25) * cities * land * smoothstep(0.06, -0.12, nl) * (1.0 - burn) * (1.0 - cloud);

    // расплав проступает сквозь кору, затем плиты расходятся
    vec3 warped = m + 0.10 * (vec3(fbm(m * 6.0, 3), fbm(m * 6.0 + 7.0, 3), fbm(m * 6.0 + 13.0, 3)) - 0.5);
    float melt = pow(ridge(m * 4.5 + 5.0, 5), 17.0);
    c += heat(0.30 + 0.35 * melt) * melt * burn * 0.8 + heat(0.62) * rim * 0.75;
    c += vec3(0.16, 0.012, 0.003) * redness * (0.35 + 0.65 * burn) * (0.35 + day);
    float split = pow(clamp((t - 8.8) / 5.2, 0.0, 1.0), 1.5);
    if (split > 0.0) {
        float far = smoothstep(split * 4.6, split * 4.6 - 0.4, acos(clamp(dot(m, epicentre), -1.0, 1.0)));
        float big = plates(warped * 2.1 + 3.0);
        float fine = plates(warped * 5.6 + 8.0);
        float open = 0.014 + 0.075 * split * split;
        float gap = smoothstep(open, open * 0.25, big) + 0.65 * smoothstep(open * 0.6, 0.0, fine) * split;
        float halo = exp(-big * mix(26.0, 9.0, split)) * split;
        c = mix(c, heat(0.66 + 0.40 * split), clamp(gap, 0.0, 1.0) * far);
        c += heat(0.45) * halo * far * 0.8;
        c += heat(0.8) * pow(split, 7.0) * (0.04 + 0.5 * halo);
    }

    // воздух у края диска
    float edge = pow(1.0 - max(0.0, dot(n, v)), 3.2);
    vec3 air = vec3(0.10, 0.30, 0.95) * (1.0 - redness) * (1.0 - redness) + vec3(0.95, 0.16, 0.03) * redness;
    c += air * edge * (max(0.0, nl + 0.22) * 1.5 + redness * 0.25);
    return c;
}

vec3 moonSurface(vec3 n, vec3 light, float seed) {
    float h = 0.0;
    vec3 bump = vec3(0.0);
    for (int i = 0; i < 3; i++) {
        float f = 3.0 * pow(2.1, float(i));
        vec3 cell = floor(n * f), g = fract(n * f);
        for (int k = 0; k < 8; k++) {
            vec3 o = vec3(k & 1, (k >> 1) & 1, (k >> 2) & 1) + floor(g - 0.5);
            vec3 r = o + 0.2 + 0.6 * hash3(cell + o + seed) - g;
            float rad = 0.22 + 0.30 * hash(cell + o + 5.0 + seed);
            float x = length(r) / rad;
            if (x < 1.3) {
                float wall = smoothstep(0.55, 0.95, x) * smoothstep(1.3, 1.0, x);
                bump += normalize(r) * wall * 0.55 / (1.0 + float(i));
                h += (smoothstep(1.0, 0.7, x) * -0.12 + wall * 0.12);
            }
        }
    }
    float maria = smoothstep(0.46, 0.60, fbm(n * 1.8 + 8.0, 5));
    vec3 c = mix(vec3(0.30, 0.29, 0.275), vec3(0.105, 0.10, 0.10), maria) * (0.75 + 0.5 * fbm(n * 14.0, 4) + h);
    float lit = max(0.0, dot(normalize(n - bump * 0.45), light));
    return c * (lit * 2.7 + 0.006);
}

// ---------- обломки: выпуклые глыбы, пересечённые лучом ----------
void rubble(vec3 ro, vec3 rd, vec3 centre, float r, float age, float seed, vec3 light, float moon,
            inout float best, inout vec3 color) {
    vec3 o = ro - centre;
    for (int i = 0; i < 30; i++) {
        float n = float(i);
        // равномерное покрытие сферы
        float y = 1.0 - (n + 0.5) / 15.0;
        float a = n * 2.39996;
        vec3 dir = vec3(cos(a) * sqrt(1.0 - y * y), y, sin(a) * sqrt(1.0 - y * y));
        vec3 q = hash3(vec3(n, seed, 1.0));
        float size = r * (0.20 + 0.22 * q.x * q.x);
        vec3 at = dir * r * (0.62 + (0.30 + 0.75 * q.y) * age * (1.0 - 0.02 * age)) + (hash3(vec3(n, seed, 2.0)) - 0.5) * r * 0.25;
        vec3 lo = o - at;
        vec2 hit = sphere(lo, rd, size);
        if (hit.y < 0.0 || hit.x > best) continue;
        vec3 axis = normalize(hash3(vec3(n, seed, 3.0)) - 0.5);
        float turn = age * (0.25 + 0.9 * q.z);
        vec3 lp = around(lo, axis, -turn), ld = around(rd, axis, -turn);
        float tn = hit.x, tf = hit.y;
        vec3 normal = normalize(lp + ld * tn);
        float crust = 0.0;
        for (int k = 0; k < 9; k++) {
            vec3 pn = k == 0 ? dir : normalize(hash3(vec3(n, float(k), seed + 4.0)) - 0.5);
            float off = size * (k == 0 ? 0.62 : 0.42 + 0.45 * hash(vec3(n, float(k), seed + 5.0)));
            float dn = dot(ld, pn), dist = off - dot(lp, pn);
            if (abs(dn) < 1.0e-5) { if (dist < 0.0) tn = 1.0e9; continue; }
            float th = dist / dn;
            if (dn < 0.0) { if (th > tn) { tn = th; normal = pn; crust = k == 0 ? 1.0 : 0.0; } }
            else tf = min(tf, th);
        }
        if (tn > tf || tn < 0.0 || tn > best) continue;
        best = tn;
        vec3 p = (lp + ld * tn) / r;
        vec3 rough = vec3(noise(p * 16.0 + n), noise(p * 16.0 + 30.0), noise(p * 16.0 + 60.0)) - 0.5;
        vec3 wn = around(normalize(normal + rough * 0.7), axis, turn);
        float g = fbm(p * 9.0 + n * 3.0, 5);
        vec3 rock = mix(vec3(0.045, 0.032, 0.027), vec3(0.17, 0.135, 0.115), g);
        if (moon > 0.5) rock = vec3(0.24, 0.23, 0.22) * (0.5 + g);
        color = rock * max(0.0, dot(wn, light)) * 2.6;
        // свет от вспышки в центре
        color += rock * plasma(0.8) * max(0.0, dot(wn, -normalize(at))) * 1.4 * exp(-age * 0.55) * cooled * cooled;
        float inner = 1.0 - crust;
        float veins = pow(ridge(p * 7.0 + n, 4), 5.0);
        float cool = exp(-age * (moon > 0.5 ? 0.9 : 0.24)) * cooled;
        color += heat((0.25 + 0.75 * veins) * cool * (0.45 + 0.55 * inner)) * (0.2 + 0.9 * inner) * (moon > 0.5 ? 0.5 : 1.0);
    }
}

// искры: очень мелкие раскалённые осколки
vec3 embers(vec3 ro, vec3 rd, vec3 centre, float r, float age, float seed, float best) {
    vec3 c = vec3(0.0);
    for (int i = 0; i < 70; i++) {
        vec3 q = hash3(vec3(float(i), seed, 8.0)) - 0.5;
        vec3 at = centre + normalize(q) * r * (0.7 + (0.7 + 1.9 * hash(vec3(float(i), seed, 9.0))) * age) - ro;
        float along = dot(at, rd);
        if (along < 0.0 || along > best) continue;
        float d = length(at - rd * along) / along;
        c += plasma(0.95 * exp(-age * 0.16)) * exp(-d * d * 5.0e5) * 1.5;
    }
    return c;
}

// ---------- сверхновая: объёмный остаток ----------
vec4 nebula(vec3 ro, vec3 rd, float R, float age, float limit) {
    vec2 hit = sphere(ro, rd, R * 1.12);
    if (hit.y < 0.0) return vec4(0.0);
    float a = max(0.0, hit.x), b = min(hit.y, limit);
    if (b <= a) return vec4(0.0);
    const int STEPS = 34;
    float ds = (b - a) / float(STEPS);
    float t = a + ds * hash(vec3(gl_FragCoord.xy, 1.0));
    vec3 sum = vec3(0.0);
    float through = 1.0;
    float young = exp(-age * 0.95);
    for (int i = 0; i < STEPS; i++) {
        vec3 x = (ro + rd * t) / R;
        t += ds;
        float r = length(x);
        if (r > 1.1) continue;
        float n = fbm(x * 2.3 + vec3(0.0, 0.0, age * 0.05), 3);
        float shell = exp(-pow((r - 0.74 + (n - 0.5) * 0.75) / 0.17, 2.0)) * smoothstep(1.1, 0.9, r);
        float web = pow(ridge(x * 3.6 + n * 1.6 + 9.0, 4), 6.0);
        float core = exp(-r * r * 7.0);
        vec3 gas = mix(vec3(0.16, 0.22, 1.0), vec3(0.32, 0.66, 1.0), web);
        gas = mix(gas, vec3(0.42, 0.24, 1.0), smoothstep(0.52, 0.68, fbm(x * 2.0 + 40.0, 3)) * 0.85);
        vec3 glow = gas * shell * (0.03 + 3.4 * web * web) + vec3(0.18, 0.36, 1.0) * core * (0.10 + 0.45 * n * n);
        // молодой выброс ослепительно горячий
        glow = mix(glow * 1.1, plasma(1.15 - r * 0.75 + (n - 0.5) * 0.9) * (shell + core * 2.0 + 0.15) * 1.5, young);
        float dens = (shell * (0.10 + 0.9 * web) + core * 0.12) * ds / R;
        sum += through * glow * ds / R * (0.85 + 1.9 * young);
        through *= exp(-dens * (1.2 + 2.0 * young));
    }
    return vec4(sum, 1.0 - through);
}

// ---------- Солнечная система одной трёхмерной сценой ----------
vec3 solar(vec2 s, float t) {
    float pull = smoothstep(17.5, 26.5, t);
    float D = 5.9 * exp(pull * log(1750.0 / 5.9)) * (1.0 + 0.012 * max(0.0, t - 26.5));
    float open = smoothstep(120.0, 1500.0, D);
    float lift = mix(0.07, 0.80, smoothstep(0.0, 1.0, pull)) + Look.y * 0.16;
    float side = 0.10 - 0.5 * pull + Look.x * 0.30;
    vec3 target = mix(vec3(0.75, 0.22, 0.0), SUN, open);
    vec3 back = vec3(sin(-side) * cos(lift), sin(lift), -cos(side) * cos(lift));
    vec3 ro = target + back * D;
    vec3 fw = -back;
    vec3 right = normalize(cross(vec3(0.0, 1.0, 0.0), fw));
    vec3 up = cross(fw, right);
    float quake = smoothstep(9.0, 13.9, t) * step(t, BOOM) * 0.004 + 0.02 * exp(-abs(t - BOOM - 0.3) * 2.0) * step(BOOM, t);
    s += quake * vec2(sin(t * 71.0), sin(t * 59.0)) + Look * vec2(0.10, 0.07);
    vec3 rd = normalize(fw * 1.6 + right * s.x + up * s.y);

    vec3 color = sky(rd);
    float best = 1.0e8;
    float age = t - BOOM, moonAge = t - MOON_BOOM;
    vec3 light = normalize(SUN);

    // дальние тела проявляются, когда камера отходит
    float far = smoothstep(50.0, 260.0, D);
    if (far > 0.0) {
        float th = -ro.y / rd.y;
        if (th > 0.0) {
            vec3 g = ro + rd * th - SUN;
            float rr = length(g.xz);
            float px = th * 0.00075 / max(0.12, abs(rd.y));
            float radii[7] = float[7](58.0, 108.0, 228.0, 330.0, 430.0, 530.0, 620.0);
            float ang = atan(g.z, g.x);
            for (int i = 0; i < 7; i++) {
                float a = 1.3 + float(i) * 2.17 + 6.0 / sqrt(radii[i]);
                float trail = fract((a - ang) / (2.0 * PI));
                color += vec3(0.20, 0.30, 0.52) * exp(-pow((rr - radii[i]) / px, 2.0)) * far * (0.10 + 0.55 * pow(1.0 - trail, 3.0));
            }
            color += vec3(0.20, 0.30, 0.52) * exp(-pow((rr - 150.3) / px, 2.0)) * far * 0.12;
            // пояс астероидов
            float belt = exp(-pow((rr - 278.0) / 17.0, 2.0));
            if (belt > 0.01) color += vec3(0.42, 0.36, 0.30) * belt * pow(noise(vec3(g.xz * 0.55, 2.0)), 9.0) * 1.6 * far;
        }
        for (int i = 0; i < 7; i++) {
            float radii[7] = float[7](58.0, 108.0, 228.0, 330.0, 430.0, 530.0, 620.0);
            float sizes[7] = float[7](3.6, 5.6, 4.6, 16.0, 13.5, 9.5, 9.2);
            float a = 1.3 + float(i) * 2.17 + 6.0 / sqrt(radii[i]);
            vec3 at = SUN + vec3(cos(a), 0.0, sin(a)) * radii[i];
            float size = sizes[i] * far;
            vec2 hit = sphere(ro - at, rd, size);
            if (hit.x > 0.0 && hit.x < best) {
                vec3 n = normalize(ro + rd * hit.x - at);
                vec3 m = n * spinX(0.3 + 0.2 * float(i));
                float bands = fbm(vec3(m.x * 0.7, m.y * 7.0 + 0.5 * fbm(m * 5.0, 3), m.z * 0.7) + float(i) * 9.0, 4);
                vec3 tone = i == 0 ? vec3(0.22, 0.19, 0.17) : i == 1 ? vec3(0.72, 0.52, 0.27) : i == 2 ? vec3(0.50, 0.17, 0.07)
                          : i == 3 ? mix(vec3(0.38, 0.22, 0.12), vec3(0.80, 0.68, 0.52), bands) : i == 4 ? mix(vec3(0.52, 0.40, 0.22), vec3(0.80, 0.69, 0.46), bands)
                          : i == 5 ? vec3(0.32, 0.62, 0.68) : vec3(0.09, 0.20, 0.62);
                float lit = max(0.0, dot(n, normalize(SUN - at)));
                color = tone * (0.55 + 0.9 * bands) * (lit * 2.4 + 0.10);
                best = hit.x;
            }
            if (i == 4) {
                vec3 rn = normalize(vec3(0.35, 0.90, 0.22));
                float tr = dot(at - ro, rn) / dot(rd, rn);
                float q = length(ro + rd * tr - at) / max(size, 0.001);
                if (tr > 0.0 && tr < best && q > 1.25 && q < 2.35) {
                    float dens = (0.45 + 0.55 * noise(vec3(q * 26.0, 1.0, 1.0))) * smoothstep(1.25, 1.4, q) * smoothstep(2.35, 2.2, q);
                    dens *= 1.0 - 0.9 * smoothstep(0.05, 0.0, abs(q - 1.98));
                    color = mix(color, vec3(0.95, 0.78, 0.54) * 0.9, dens * 0.85 * far);
                }
            }
        }
        // Солнце с грануляцией и бликом
        vec3 so = ro - SUN;
        vec2 hit = sphere(so, rd, 23.0);
        float along = -dot(so, rd);
        float near = length(so + rd * along);
        if (hit.x > 0.0 && hit.x < best) {
            vec3 n = normalize(so + rd * hit.x);
            float g = fbm(n * 6.0 + t * 0.2, 5);
            color = vec3(2.6, 1.75, 0.85) * (0.6 + 0.9 * g) * (0.45 + 0.75 * dot(n, -rd));
            best = hit.x;
        }
        if (along > 0.0) {
            float glare = 23.0 / max(near, 23.0);
            vec3 dv = so + rd * along;
            float streak = fbm(normalize(dv + 0.001) * 5.0 + t * 0.15, 4);
            color += vec3(1.0, 0.70, 0.38) * (pow(glare, 2.2) * (0.5 + 0.9 * streak) * 0.9 + pow(glare, 1.1) * 0.05) * far;
        }
    }

    // ближний план: Земля, Луна, взрыв
    if (D < 900.0 || age > 0.0) {
        if (age < 0.0) {
            float swell = 1.0 + 0.035 * pow(smoothstep(11.5, 14.0, t), 3.0);
            vec2 hit = sphere(ro, rd, swell);
            if (hit.x > 0.0 && hit.x < best) {
                best = hit.x;
                color = earth(normalize(ro + rd * hit.x), -rd, light, t);
            } else {
                float along = -dot(ro, rd);
                vec3 c = ro + rd * along;
                float h = length(c) - swell;
                float redness = smoothstep(3.5, 11.0, t);
                vec3 air = vec3(0.12, 0.36, 1.0) * (1.0 - redness) * (1.0 - redness) + vec3(1.0, 0.18, 0.03) * redness;
                float lit = max(0.0, dot(normalize(c), light) + 0.35);
                if (along > 0.0) {
                    color += air * exp(-h * mix(34.0, 15.0, redness)) * (lit * 1.1 + redness * 0.45);
                    // лучи, вырывающиеся из разломов
                    float beams = pow(fbm(normalize(c) * 5.0 + t * 0.2, 4), 4.0) * 9.0;
                    color += plasma(0.85) * beams * exp(-h * 1.7) * pow(smoothstep(11.8, 14.0, t), 2.5) * 0.40;
                }
            }
        } else if (D < 700.0) {
            rubble(ro, rd, vec3(0.0), 1.0, age, 3.0, light, 0.0, best, color);
            color += embers(ro, rd, vec3(0.0), 1.0, age, 5.0, best) * step(age, 12.0);
        }
        if (moonAge < 0.0) {
            vec2 hit = sphere(ro - MOON, rd, 0.27);
            if (hit.x > 0.0 && hit.x < best) {
                best = hit.x;
                vec3 n = normalize(ro + rd * hit.x - MOON);
                color = moonSurface(n, light, 2.0);
                float glow = smoothstep(9.0, 14.0, t) * 0.25 + 6.0 * smoothstep(0.0, 0.25, age);
                color += vec3(0.30, 0.13, 0.06) * max(0.0, dot(n, -normalize(MOON))) * glow;
            }
        } else if (D < 700.0) {
            vec3 drift = MOON + normalize(MOON) * moonAge * 0.55;
            rubble(ro, rd, drift, 0.27, moonAge * 1.5, 7.0, light, 1.0, best, color);
            color += embers(ro, rd, drift, 0.27, moonAge * 1.2, 15.0, best) * exp(-moonAge * 0.5);
        }
        if (age > 0.0) {
            float R = 1.0 + 0.80 * age + 0.020 * age * age * age;
            vec4 gas = nebula(ro, rd, R, age, best);
            color = color * (1.0 - gas.a) + gas.rgb;
            float along = -dot(ro, rd);
            float near = length(ro + rd * along);
            // ударный фронт: тонкая оболочка, яркая по краю
            float W = age * 1.62;
            if (along > 0.0 && near < W * 1.2) {
                float ragged = (fbm(normalize(ro + rd * along) * 4.0 + age * 0.3, 4) - 0.5) * 0.10 * W;
                float x = (W - near + ragged) / (0.03 + 0.035 * W);
                float limb = x < 0.0 ? exp(-x * x * 9.0) : exp(-x * 0.9);
                color += vec3(0.52, 0.72, 1.0) * limb * exp(-age * 0.55) * 1.7;
            }
            if (along > 0.0) {
                float point = 1.0 / (1.0 + pow(near / (0.10 + D * 0.0022), 2.0));
                color += vec3(0.75, 0.87, 1.0) * point * (0.9 + 20.0 * exp(-age * 1.6));
                // горизонтальный блик объектива
                color += vec3(0.30, 0.52, 1.0) * exp(-abs(dot(ro + rd * along, up)) / (D * 0.0035)) * exp(-near / (D * 0.35)) * (0.10 + 3.0 * exp(-age * 0.9));
            }
            color += vec3(0.92, 0.97, 1.0) * 14.0 * exp(-age * 5.5);
        }
    }
    return color;
}

// ---------- галактики ----------
mat2 rot(float a) { return mat2(cos(a), -sin(a), sin(a), cos(a)); }

vec3 galaxy(vec2 q, float squash, float seed, float turn, int detail) {
    float bulgeR = length(q * vec2(1.0, mix(1.0, squash, 0.45)));
    q.y *= squash;
    q = rot(turn) * q;
    float r = length(q);
    if (r > 1.6) return vec3(0.0);
    float swirl = atan(q.y, q.x) * 2.0 - log(r + 0.03) * 5.2 + seed;
    vec2 flow = rot(log(r + 0.05) * 2.4) * q;
    float n = fbm(vec3(flow * 5.5, seed), detail);
    float arm = pow(0.5 + 0.5 * cos(swirl + (n - 0.5) * 2.6), 2.4);
    float lane = pow(0.5 + 0.5 * cos(swirl + 0.95 + (n - 0.5) * 3.2), 5.0) * smoothstep(0.35, 0.65, fbm(vec3(flow * 13.0, seed + 3.0), detail));
    float disk = exp(-r * 3.4) * smoothstep(1.5, 0.5, r);
    vec3 c = vec3(1.0, 0.76, 0.52) * disk * 0.30;
    c += vec3(0.42, 0.60, 1.0) * disk * arm * (0.25 + 2.1 * n * n) * 1.5;
    if (detail > 3) {
        float pink = smoothstep(0.66, 0.80, fbm(vec3(q * 17.0, seed + 8.0), 4)) * arm;
        c += vec3(1.0, 0.22, 0.38) * pink * disk * 1.7;
        c += vec3(0.8, 0.9, 1.0) * pow(noise(vec3(q * 130.0, 2.0)), 14.0) * disk * 3.2 * (0.3 + arm);
    }
    c *= 1.0 - 0.80 * lane * smoothstep(0.05, 0.18, r);
    c += vec3(1.0, 0.80, 0.54) * (exp(-bulgeR * 13.0) * 1.7 + exp(-bulgeR * 42.0) * 3.0);
    return c;
}

// плотность космической паутины
float web(vec2 w) {
    vec2 q = w + 1.6 * vec2(fbm(vec3(w * 0.22, 4.0), 3), fbm(vec3(w * 0.22, 8.0), 3));
    float a = pow(ridge(vec3(q * 0.15, 3.0), 5), 9.0);
    float b = pow(ridge(vec3(q * 0.37, 13.0), 5), 9.0);
    return a * 0.75 + b * 0.32 + a * b * 2.2;
}

vec3 webColor(vec2 w) {
    float d = web(w);
    vec3 c = mix(vec3(0.035, 0.018, 0.11), vec3(0.30, 0.13, 0.46), smoothstep(0.1, 0.7, d));
    c = mix(c, vec3(1.0, 0.58, 0.28), smoothstep(0.75, 1.7, d));
    float grain = pow(fbm(vec3(w * 2.4, 5.0), 4), 2.0);
    return c * d * (0.12 + 1.9 * grain) * 0.75;
}

vec3 universe(vec2 s, float k) {
    float scale = 1.05 * exp(k * log(40.0));
    vec2 look = Look * vec2(0.20, 0.13);
    vec2 w = (s + look) * scale;
    vec3 dir = normalize(vec3(s + look * 0.4, 1.4));
    vec3 color = (starLayer(dir, 60.0, 71.0, 0.10) + starLayer(dir, 110.0, 81.0, 0.12) * 0.5) * (1.0 - smoothstep(0.0, 0.35, k));
    color += webColor(w) * smoothstep(0.42, 0.9, k);
    if (dot(w, w) < 9.0) color += galaxy(rot(0.35) * w, 2.0, 2.0, 0.5 + k * 0.7, 6) * 1.15;
    // три слоя галактик на разной глубине
    for (int layer = 0; layer < 3; layer++) {
        float depth = 1.0 + 0.55 * float(layer);
        float size0 = 1.7 * (layer == 0 ? 1.0 : 0.8);
        vec2 g = (s + look / depth) * scale * depth + float(layer) * 37.3;
        vec2 cell = floor(g / size0);
        for (int x = -1; x <= 1; x++)
            for (int y = -1; y <= 1; y++) {
                vec2 c = cell + vec2(x, y);
                vec3 r = hash3(vec3(c, 90.0 + float(layer)));
                vec2 at = (c + 0.15 + 0.7 * r.xy) * size0;
                vec2 home = (at - float(layer) * 37.3) / depth;
                if (layer == 0 && length(home) < 2.4) continue;
                if (r.z > 0.16 + 1.5 * web(home)) continue;
                vec3 r2 = hash3(vec3(c, 95.0 + float(layer)));
                float size = 0.16 + 0.42 * r2.x * r2.x;
                vec2 rel = rot(r2.y * 6.28) * (g - at) / size;
                if (dot(rel, rel) > 2.2) continue;
                vec3 one = r2.z < 0.35 ? vec3(1.0, 0.74, 0.50) * (exp(-length(rel * vec2(1.0, 1.4)) * 5.0) * 0.9)
                                       : galaxy(rel, 1.0 + 2.6 * r2.y, r2.z * 30.0, r2.x * 6.0, 3) * 0.8;
                color += one * smoothstep(0.06, 0.28, k) / depth;
            }
    }
    return color;
}

// ---------- мультивселенная: пузыри в трёх планах ----------
vec3 film(float x) { return 0.5 + 0.5 * cos(2.0 * PI * (x + vec3(0.0, 0.22, 0.46))); }

vec3 bubble(vec2 rel, float radius, vec3 id, bool ours, float t, float soft, inout vec3 behind) {
    float d = length(rel) / radius;
    d += (noise(vec3(rel / radius * 1.7, t * 0.25 + id.x * 9.0)) - 0.5) * 0.035;
    float inside = smoothstep(1.0, 1.0 - soft, d);
    float z = sqrt(max(0.0, 1.0 - min(1.0, d * d)));
    vec2 lens = rel / radius * (1.25 - 0.45 * z);
    vec3 tone = mix(vec3(0.55, 0.62, 1.0), 0.5 + 0.5 * cos(2.0 * PI * (id.y + vec3(0.0, 0.18, 0.38))), 0.55);
    vec3 fill;
    if (ours) fill = webColor(lens * 27.0) * 1.5 + starLayer(normalize(vec3(lens, 1.2)), 110.0, 91.0, 0.12);
    else {
        float cloud = pow(ridge(vec3(lens * 3.2, id.z * 40.0), 5), 4.0);
        fill = tone * cloud * 0.42 + tone * tone * 0.05 + starLayer(normalize(vec3(lens, 1.2)), 45.0, id.x * 50.0, 0.14);
    }
    float rim = pow(clamp(d, 0.0, 1.0), 9.0);
    vec3 skin = mix(vec3(0.55, 0.66, 1.0), film(z * 1.4 + rel.y / radius * 0.45 + id.y), 0.5);
    fill = fill * (0.35 + 0.65 * z) + skin * rim * 0.75;
    // блик на плёнке
    vec2 h = rel / radius - vec2(-0.42, 0.50);
    fill += vec3(0.9, 0.95, 1.0) * exp(-dot(h, h) * 38.0) * 0.30;
    behind *= 1.0 - inside * 0.93;
    return fill * inside + tone * exp(-max(0.0, d - 1.0) * 7.0) * step(1.0, d) * 0.06;
}

vec3 multiverse(vec2 s, float k, float t) {
    float scale = exp(k * log(8.5)) * (1.0 + 0.012 * max(0.0, t - 45.0));
    vec3 color = vec3(0.0035, 0.0020, 0.0085);
    color += vec3(0.055, 0.020, 0.085) * pow(fbm(vec3(s * 1.6 + Look * 0.05, t * 0.03), 5), 3.0) * 1.3;
    for (int layer = 2; layer >= 0; layer--) {
        float depth = 1.0 + 0.8 * float(layer);
        vec2 w = (s + Look * vec2(0.20, 0.13) / depth) * scale * depth;
        if (layer > 0) w += vec2(5.3, 2.9) * float(layer) + vec2(t * 0.03, t * -0.02) * float(layer);
        float pitch = 2.1;
        vec2 cell = floor(w / pitch + 0.5);
        for (int x = -1; x <= 1; x++)
            for (int y = -1; y <= 1; y++) {
                vec2 c = cell + vec2(x, y);
                bool ours = layer == 0 && c.x == 0.0 && c.y == 0.0;
                vec3 id = hash3(vec3(c, 60.0 + float(layer)));
                if (!ours && id.x > 0.74) continue;
                vec3 id2 = hash3(vec3(c, 70.0 + float(layer)));
                float radius = ours ? 1.02 : 0.30 + 0.62 * id2.x;
                vec2 at = ours ? vec2(0.0) : c * pitch + (id2.yz - 0.5) * 0.75;
                vec2 rel = w - at;
                if (length(rel) > radius * 1.7) continue;
                vec3 b = bubble(rel, radius, id, ours, t, 0.03 + 0.05 * float(layer), color);
                color += b * (layer == 0 ? 1.0 : 0.62 / depth);
            }
    }
    return color;
}

// ---------- эпилог: ракета уходит от обломков Земли к Марсу ----------
const vec3 START = vec3(1.30, 0.38, -1.35);
const vec3 MARS = vec3(9.6, 1.9, 13.0);

float rocketShape(vec3 p) {
    float r = length(p.xy);
    float w = 0.030 * sqrt(clamp(1.0 - pow(max(p.z - 0.035, 0.0) / 0.095, 2.0), 0.0, 1.0));
    float body = max(r - w, -p.z - 0.088);
    float bell = max(r - mix(0.013, 0.024, clamp((-p.z - 0.085) / 0.030, 0.0, 1.0)), max(p.z + 0.080, -p.z - 0.115));
    vec2 q = abs(p.xy);
    float fin = max(min(q.x, q.y) - 0.0028, max(q.x, q.y) - 0.026 - 1.05 * clamp(-0.028 - p.z, 0.0, 0.040));
    fin = max(fin, max(p.z + 0.028, -p.z - 0.108));
    return min(min(body, bell), fin) * 0.75;
}

vec3 epilogue(vec2 s, float e) {
    vec3 a = normalize(MARS - START);
    float x = max(0.0, e - 3.0);
    float raw = 0.05 * x + 0.085 * x * x;
    float go = 13.4 * (1.0 - exp(-raw / 13.4));
    vec3 rocket = START + a * go;
    vec3 sideV = normalize(cross(vec3(0.0, 1.0, 0.0), a)), upV = cross(a, sideV);

    // камера возвращается на исходное место, затем летит следом за ракетой
    float D = 6.1 + 330.0 * exp(-e * 2.0);
    float side = 0.10 + Look.x * 0.22, lift = 0.07 + 0.5 * exp(-e * 1.2) + Look.y * 0.14;
    vec3 back = vec3(sin(-side) * cos(lift), sin(lift), -cos(side) * cos(lift));
    float f = smoothstep(5.0, 10.0, e);
    vec3 chase = rocket - a * (1.05 + 0.03 * x) + upV * (0.22 + Look.y * 0.10) - sideV * (0.36 - Look.x * 0.22);
    vec3 ro = mix(vec3(0.75, 0.22, 0.0) + back * D, chase, f);
    vec3 target = mix(vec3(0.95, 0.25, 0.0), rocket + a * 1.8 + sideV * 0.22 + upV * 0.05, smoothstep(3.8, 8.0, e));
    vec3 fw = normalize(target - ro);
    vec3 right = normalize(cross(vec3(0.0, 1.0, 0.0), fw)), up = cross(fw, right);
    s += Look * vec2(0.08, 0.05);
    vec3 rd = normalize(fw * 1.6 + right * s.x + up * s.y);
    vec3 light = normalize(SUN);

    vec3 color = sky(rd);
    // остывшая дымка взрыва
    float haze = fbm(rd * 3.0 + 5.0, 4);
    color += mix(vec3(0.02, 0.07, 0.22), vec3(0.09, 0.04, 0.24), haze) * pow(haze, 2.5) * 0.9;

    float best = 1.0e8;
    vec2 hit = sphere(ro - MARS, rd, 1.75);
    if (hit.x > 0.0 && hit.y > 0.0) {
        best = hit.x;
        vec3 n = normalize(ro + rd * hit.x - MARS);
        vec3 m = n * (spinX(0.44) * spinY(e * 0.02 + 1.0));
        float relief = fbm(m * 2.6 + 0.8 * fbm(m * 5.0, 4), 6);
        vec3 c = mix(vec3(0.085, 0.022, 0.010), vec3(0.36, 0.115, 0.042), smoothstep(0.34, 0.62, relief));
        c *= 0.75 + 0.5 * noise(m * 24.0);
        // долины Маринера и полярная шапка
        float valley = smoothstep(0.045, 0.0, abs(m.y + 0.08 + 0.10 * (fbm(m * 4.0 + 30.0, 4) - 0.5))) * smoothstep(0.55, 0.85, m.x);
        c *= 1.0 - 0.6 * valley;
        c = mix(c, vec3(0.55, 0.54, 0.56), smoothstep(0.89, 0.93, abs(m.y) + 0.06 * (relief - 0.5)));
        float bump = fbm(m * 7.0 + light * 0.12, 4) - fbm(m * 7.0, 4);
        float lit = max(0.0, dot(n, light) - bump * 1.4 * step(0.0, dot(n, light)));
        color = c * (lit * 2.8 + 0.008);
        color += vec3(0.85, 0.40, 0.22) * pow(1.0 - max(0.0, dot(n, -rd)), 3.0) * max(0.0, dot(n, light) + 0.2) * 0.7;
    } else {
        float along = dot(MARS - ro, rd);
        float h = length(ro + rd * along - MARS) - 1.75;
        if (along > 0.0) color += vec3(0.85, 0.38, 0.20) * exp(-h * 16.0) * 0.28;
    }

    cooled = 0.42;
    rubble(ro, rd, vec3(0.0), 1.0, 1.25 + 0.035 * e, 3.0, light, 0.0, best, color);
    rubble(ro, rd, MOON * 1.15, 0.27, 2.2 + 0.05 * e, 7.0, light, 1.0, best, color);
    // мелкая пыль среди обломков
    color += embers(ro, rd, vec3(0.0), 1.0, 1.1 + 0.02 * e, 5.0, best) * 0.35;

    // ракета
    vec3 o = ro - rocket;
    vec3 lo = vec3(dot(o, sideV), dot(o, upV), dot(o, a)), ld = vec3(dot(rd, sideV), dot(rd, upV), dot(rd, a));
    float roll = e * 0.25;
    lo.xy = mat2(cos(roll), -sin(roll), sin(roll), cos(roll)) * lo.xy;
    ld.xy = mat2(cos(roll), -sin(roll), sin(roll), cos(roll)) * ld.xy;
    vec2 box = sphere(lo, ld, 0.16);
    if (e > 2.6 && box.y > 0.0 && box.x < best) {
        float t = max(0.0, box.x);
        for (int i = 0; i < 56; i++) {
            float d = rocketShape(lo + ld * t);
            if (d < 0.0004 || t > box.y) break;
            t += d;
        }
        if (t < box.y && t < best) {
            best = t;
            vec3 p = lo + ld * t;
            vec2 h = vec2(0.0008, 0.0);
            vec3 n = normalize(vec3(rocketShape(p + h.xyy) - rocketShape(p - h.xyy), rocketShape(p + h.yxy) - rocketShape(p - h.yxy), rocketShape(p + h.yyx) - rocketShape(p - h.yyx)));
            vec3 ll = vec3(dot(light, sideV), dot(light, upV), dot(light, a));
            ll.xy = mat2(cos(roll), -sin(roll), sin(roll), cos(roll)) * ll.xy;
            vec3 c = vec3(0.70, 0.72, 0.76);
            if (p.z > 0.078 || (p.z < -0.030 && length(p.xy) > 0.031)) c = vec3(0.62, 0.05, 0.035);
            if (abs(p.z + 0.020) < 0.004 || abs(p.z - 0.045) < 0.002) c = vec3(0.06, 0.07, 0.10);
            if (p.z < -0.088) c = vec3(0.10, 0.10, 0.12);
            float window = length(vec2(p.x, p.z - 0.028)) - 0.010;
            if (window < 0.003 && p.y > 0.0) c = window < 0.0 ? vec3(0.10, 0.42, 0.75) : vec3(0.20, 0.20, 0.24);
            float gloss = pow(max(0.0, dot(reflect(ld, n), ll)), 40.0);
            color = c * (max(0.0, dot(n, ll)) * 2.6 + 0.10) + gloss * 1.4;
            color += vec3(0.25, 0.55, 1.2) * smoothstep(-0.06, -0.115, p.z) * 0.8;
        }
    }
    // факел двигателя и след
    if (e > 2.6) {
        vec3 w = lo;
        float b = ld.z, den = max(1.0e-4, 1.0 - b * b);
        float len = 0.10 + 0.50 * smoothstep(2.6, 5.0, e);
        float z = clamp((w.z - b * dot(w, ld)) / den, -0.112 - len, -0.112);
        float tr = max(0.0, -dot(w - vec3(0.0, 0.0, z), ld));
        if (tr < best) {
            float u = clamp((-0.112 - z) / len, 0.0, 1.0);
            float d = length(w + ld * tr - vec3(0.0, 0.0, z));
            float flick = 0.8 + 0.4 * noise(vec3(z * 60.0 + e * 40.0, 1.0, 1.0));
            float wide = mix(0.011, 0.034, u);
            color += plasma(1.05 - 0.55 * u) * exp(-d * d / (wide * wide)) * pow(1.0 - u, 1.4) * flick * 1.5;
            color += vec3(0.25, 0.50, 1.0) * exp(-d * 24.0) * (1.0 - u) * 0.30;
        }
        float zt = clamp((w.z - b * dot(w, ld)) / den, -go - 0.1, -0.2);
        float tt = max(0.0, -dot(w - vec3(0.0, 0.0, zt), ld));
        float dt = length(w + ld * tt - vec3(0.0, 0.0, zt));
        if (tt < best) color += vec3(0.30, 0.45, 0.80) * exp(-dt / (0.012 + 0.012 * abs(zt))) * exp(zt * 0.35) * 0.10;
    }
    return color;
}

vec3 film3(vec3 x) {
    x *= 0.95;
    x = clamp(x * (2.51 * x + 0.03) / (x * (2.43 * x + 0.59) + 0.14), 0.0, 1.0);
    return pow(x, vec3(1.0 / 2.2));
}

void main() {
    // после мультивселенной плёнка быстро отматывается назад, к Земле
    float t = Time < 46.0 ? min(Time, 45.0) : mix(45.0, 23.6, smoothstep(46.0, 51.4, Time));
    float last = smoothstep(50.3, 51.3, Time);
    vec2 s = vec2((uv.x - 0.5) * Aspect, uv.y - 0.5);
    float toUniverse = smoothstep(30.8, 33.0, t);
    float toMulti = smoothstep(41.0, 42.0, t);
    vec3 color = vec3(0.0);
    if (toUniverse < 1.0 && last < 1.0) color = solar(s * (1.0 + 7.0 * pow(smoothstep(29.8, 33.0, t), 2.0)), t) * (1.0 - toUniverse);
    if (toUniverse > 0.0 && toMulti < 1.0) color += universe(s * (1.0 - 0.35 * (1.0 - toUniverse)), smoothstep(31.0, 41.6, t)) * toUniverse * (1.0 - toMulti);
    if (toMulti > 0.0) color += multiverse(s, smoothstep(41.0, 45.0, t), Time) * toMulti;

    if (last > 0.0) color = mix(color, epilogue(s, Time - 50.3), last);

    // финальная надпись: фон гаснет, по центру проходит луч света
    float title = smoothstep(66.0, 68.5, Time);
    if (title > 0.0) {
        color *= 1.0 - 0.72 * title * exp(-pow(s.y * 3.2, 2.0)) - 0.25 * title;
        float open = smoothstep(66.3, 67.6, Time);
        float flash = exp(-max(0.0, Time - 66.5) * 1.1) * smoothstep(66.3, 66.5, Time);
        float line = exp(-abs(s.y) * mix(900.0, 260.0, flash)) * exp(-pow(s.x / (0.05 + 0.75 * open), 2.0) * 2.0);
        color += vec3(0.45, 0.68, 1.0) * line * (0.10 + 5.0 * flash);
        color += vec3(0.40, 0.60, 1.0) * exp(-dot(s, s) * 9.0) * flash * 1.6;
    }
    color *= 1.0 - 0.45 * dot(s, s);
    color = film3(max(color, 0.0));
    color += (hash(vec3(gl_FragCoord.xy, fract(Time) * 91.0)) - 0.5) * 0.018;
    fragColor = vec4(color, 1.0);
}
