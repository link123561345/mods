#version 150

// Look.x - время суток, Look.y - сила бури, tint - цвет тумана у горизонта
uniform float Time;
uniform vec2 Look;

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


// Светила квадратные и пиксельные: координаты на касательной плоскости, в долях размера
vec3 sprite(vec3 d, vec3 at, float size) {
    vec3 side = normalize(cross(at, vec3(0.0, 0.0, 1.0))), up = cross(side, at);
    float z = dot(d, at);
    if (z < 0.5) return vec3(9.0);
    vec2 p = vec2(dot(d, side), dot(d, up)) / z / size;
    return vec3(p, max(abs(p.x), abs(p.y)));
}

vec4 moon(vec3 d, vec3 at, float size, float cells, vec3 a, vec3 b, vec3 c, float seed) {
    vec3 p = sprite(d, at, size);
    if (p.z > 1.0) return vec4(0.0);
    vec2 q = floor((p.xy * 0.5 + 0.5) * cells);
    float h = hash(vec3(floor(q / 2.0), seed)) * 0.6 + hash(vec3(q, seed + 1.0)) * 0.4 + (q.y - q.x) / cells * 0.35;
    // срезанные углы
    vec2 e = min(q, cells - 1.0 - q);
    if (e.x + e.y < 1.0) return vec4(0.0);
    return vec4(h > 0.62 ? a : h > 0.36 ? b : c, 1.0);
}

void main() {
    vec3 d = normalize(dir);
    float a = Look.x * 6.2831853;
    vec3 sun = vec3(-sin(a), cos(a), 0.0);
    float day = smoothstep(-0.16, 0.22, sun.y);
    float low = smoothstep(0.38, 0.02, abs(sun.y));
    float h = max(0.0, d.y);
    float toSun = max(0.0, dot(d, sun));

    // ночь: звёзды, туманность на месте Земли
    vec3 night = vec3(0.012, 0.010, 0.020) + vec3(0.020, 0.012, 0.012) * exp(-h * 5.0);
    if (day < 0.98) {
        float turn = Look.x * 6.2831853;
        vec3 s = vec3(d.x * cos(turn) - d.y * sin(turn), d.x * sin(turn) + d.y * cos(turn), d.z);
        vec3 st = starLayer(s, 42.0, 1.0, 0.16) + starLayer(s, 95.0, 21.0, 0.22) * 0.6;
        vec3 pole = normalize(vec3(0.42, 0.30, 0.80));
        float band = exp(-pow(dot(s, pole) * 3.4, 2.0));
        float cloud = fbm(s * 3.5 + 4.0, 4);
        float lanes = smoothstep(0.42, 0.66, fbm(s * 6.0 + 11.0, 4)) * exp(-pow(dot(s, pole) * 7.0, 2.0));
        night += (pow(st, vec3(0.6)) * 0.8 + mix(vec3(0.10, 0.11, 0.17), vec3(0.24, 0.18, 0.15), cloud) * band * cloud * (1.0 - 0.8 * lanes)) * smoothstep(-0.02, 0.18, d.y);
    }
    // остаток Земли движется вслед за солнцем: вечерняя и утренняя «звезда»
    float lag = a + 0.62;
    vec3 earth = normalize(vec3(-sin(lag), cos(lag), 0.22));
    vec3 ep = sprite(d, earth, 0.11);
    vec3 remnant = vec3(0.0);
    float solid = 0.0;
    if (ep.z < 3.0) {
        vec2 q = floor(ep.xy * 8.0);
        float r = max(abs(q.x + 0.5), abs(q.y + 0.5));
        float crack = noise(vec3(q * 0.42, 3.0)) + noise(vec3(q * 0.9, 8.0)) * 0.5;
        float keep = step(r, 8.0) * step(0.62 + r * 0.030 + 0.030 * (q.x - q.y), crack + 0.42);
        float far = step(8.0, r) * step(r, 18.0) * step(0.965, hash(vec3(q, 4.0)));
        solid = max(keep, far);
        float land = hash(vec3(floor(q / 3.0), 6.0));
        remnant = land > 0.55 ? vec3(0.26, 0.40, 0.20) : land > 0.25 ? vec3(0.16, 0.26, 0.50) : vec3(0.45, 0.20, 0.14);
        remnant *= 0.75 + 0.4 * hash(vec3(q, 9.0));
        float edge = step(0.62 + r * 0.030 + 0.030 * (q.x - q.y), crack + 0.32);
        remnant = mix(vec3(0.42, 0.78, 1.0), remnant, max(edge, far));
    }
    float gasNear = acos(clamp(dot(d, earth), -1.0, 1.0));
    vec3 haze = vec3(0.16, 0.30, 0.80) * exp(-gasNear * 11.0) * 0.55;

    // день: ирисовая пыль, вокруг солнца холодный ореол
    vec3 zenith = mix(vec3(0.50, 0.335, 0.235), vec3(0.66, 0.46, 0.33), exp(-h * 2.2));
    vec3 light = mix(zenith, vec3(0.60, 0.70, 0.86), pow(toSun, 9.0) * (0.30 + 0.45 * low));
    light = mix(light, vec3(0.34, 0.20, 0.17), low * (1.0 - pow(toSun, 2.0)) * 0.55);
    float wisp = smoothstep(0.52, 0.80, fbm(vec3(d.xz / (h + 0.22) * vec2(1.1, 2.6), Time * 0.004), 5));
    light = mix(light, vec3(0.90, 0.80, 0.72), wisp * 0.30 * smoothstep(0.02, 0.25, d.y));

    vec3 color = mix(night, light, day);
    float up = smoothstep(-0.02, 0.05, d.y);
    color += haze * mix(1.0, 0.12, day) * up;
    color = mix(color, remnant + light * day * 0.45, solid * up * mix(1.0, 0.55, day));

    // Фобос и Деймос
    float p1 = a + Time * 0.0035 + 1.4, p2 = a + 2.9;
    vec4 m = moon(d, normalize(vec3(sin(p1), cos(p1), 0.34)), 0.085, 10.0, vec3(0.74, 0.60, 0.56), vec3(0.55, 0.43, 0.43), vec3(0.36, 0.28, 0.32), 3.0);
    color = mix(color, m.rgb * mix(0.95, 0.75, day) + light * day * 0.35, m.a * up);
    m = moon(d, normalize(vec3(-sin(p2), cos(p2), -0.42)), 0.042, 6.0, vec3(0.88, 0.80, 0.64), vec3(0.70, 0.62, 0.50), vec3(0.48, 0.42, 0.38), 9.0);
    color = mix(color, m.rgb * mix(0.95, 0.75, day) + light * day * 0.35, m.a * up);

    // квадратное солнце с вложенными ореолами
    float ang = acos(clamp(dot(d, sun), -1.0, 1.0));
    vec3 blue = vec3(0.62, 0.80, 1.0);
    vec3 warm = mix(vec3(1.0, 0.90, 0.72), blue, low * 0.75);
    float risen = smoothstep(-0.12, 0.0, sun.y);
    color += warm * (exp(-ang * 9.0) * 0.30 + exp(-ang * 3.5) * 0.12) * risen;
    vec3 sp = sprite(d, sun, 0.105);
    if (sp.z < 1.0 && d.y > -0.05) color = mix(color, sp.z < 0.42 ? vec3(1.0) : sp.z < 0.70 ? mix(warm, vec3(1.0), 0.45) : warm, (sp.z < 0.42 ? 1.0 : sp.z < 0.70 ? 0.72 : 0.30) * risen);

    // горизонт растворяется в тумане, буря закрывает всё
    float mist = exp(-max(0.0, d.y + 0.01) * 9.0);
    color = mix(color, tint.rgb, clamp(mist, 0.0, 1.0) * (1.0 - 0.45 * low * pow(toSun, 6.0)));
    float churn = fbm(vec3(d.xz * 3.0 / (abs(d.y) + 0.35), Time * 0.15), 4);
    color = mix(color, tint.rgb * (0.72 + 0.55 * churn), Look.y);
    color += (hash(vec3(gl_FragCoord.xy, 1.0)) - 0.5) * 0.012;
    fragColor = vec4(color, 1.0);
}
