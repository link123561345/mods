#version 150

// Небо за Марсом. Look: 0 - пояс астероидов, 1 - Юпитер изнутри; молния. Fire: где камера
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
    c = mix(c, vec3(0.52, 0.50, 0.50), smoothstep(0.62, 0.95, abs(lat)) * 0.6);
    return c * (0.015 + 1.25 * smoothstep(-0.08, 0.9, dot(n, sun)));
}


// маленькое далёкое Солнце
vec3 sunlight(vec3 d, vec3 at, float size) {
    float a = acos(clamp(dot(d, at), -1.0, 1.0));
    return vec3(1.0, 0.95, 0.86) * (smoothstep(size, size * 0.85, a) * 4.0 + 1.1 * exp(-a * 26.0) + 0.24 * exp(-a * 6.0));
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
    vec3 io = normalize(vec3(0.62, 0.55, -0.30)), eu = normalize(vec3(0.30, 0.78, -0.42)), ga = normalize(vec3(-0.70, 0.36, -0.55));
    for (int k = 0; k < 3; k++) {
        vec3 at = k == 0 ? io : k == 1 ? eu : ga;
        float size = k == 0 ? 0.034 : k == 1 ? 0.020 : 0.026, a = acos(clamp(dot(d, at), -1.0, 1.0));
        if (a > size) continue;
        vec3 side = normalize(cross(at, vec3(0.0, 1.0, 0.0))), n = side * dot(d, side) / size + cross(side, at) * dot(d, cross(side, at)) / size - at * sqrt(max(0.0, 1.0 - a * a / size / size));
        float tone = fbm(n * 4.0 + float(k) * 9.0, 4);
        vec3 b = k == 0 ? mix(vec3(0.86, 0.68, 0.24), vec3(0.62, 0.26, 0.10), smoothstep(0.52, 0.70, tone)) : k == 1 ? mix(vec3(0.92, 0.90, 0.86), vec3(0.62, 0.42, 0.30), smoothstep(0.50, 0.56, abs(sin(tone * 22.0))) * 0.5) : mix(vec3(0.42, 0.37, 0.33), vec3(0.72, 0.68, 0.64), tone);
        c = mix(c, b * (0.05 + 1.2 * max(0.0, dot(n, sun))) + c * 0.35, smoothstep(size, size * 0.92, a) * (1.0 - low));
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
    // дымка у горизонта и темнота в глубине
    c = mix(c, vec3(0.70, 0.50, 0.33), exp(-abs(d.y) * 15.0) * 0.85);
    c = mix(c, vec3(0.24, 0.10, 0.05), low * 0.80);
    return c + vec3(0.30, 0.36, 0.50) * Look.y * 0.35;
}

void main() {
    vec3 d = normalize(dir);
    fragColor = vec4(Look.x > 0.5 ? inside(d) : belt(d), 1.0);
}
