#version 150

// Перелёт между Марсом и спутниками. Path: откуда, куда (0 - Марс, 1 - Фобос, 2 - Деймос), доля пути, насколько ожил Марс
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
    c *= 0.012 + 1.25 * smoothstep(-0.08, 0.9, day) + 0.10 * smoothstep(-0.12, 0.1, day);
    c += vec3(0.9, 0.95, 1.0) * wet * (1.0 - over) * pow(max(0.0, day), 24.0) * 0.4;
    return c;
}

const vec3 SUN = vec3(-0.62, 0.44, 0.65);

vec3 radii(float kind) {
    return kind < 1.5 ? vec3(1.18, 0.92, 0.98) : vec3(1.12, 0.86, 0.96);
}

// поле расстояний глыбы: вытянутый шар, большой кратер, россыпь малых
float rock(vec3 p, float kind) {
    vec3 r = radii(kind);
    float base = (length(p / r) - 1.0) * 0.86;
    vec3 n = normalize(p);
    float h = 0.10 * (fbm(n * 2.2 + kind * 7.0, 3) - 0.5);
    if (kind < 1.5) {
        // Стикни занимает треть Фобоса
        float s = acos(clamp(dot(n, normalize(vec3(0.62, 0.20, 0.75))), -1.0, 1.0)) / 0.46;
        h += s < 1.0 ? -0.17 * (1.0 - s * s) : 0.030 * exp(-(s - 1.0) * 7.0);
        h -= 0.007 * smoothstep(0.75, 0.98, sin((n.y + n.x * 0.35 + 0.10 * noise(n * 3.0)) * 38.0)) * smoothstep(0.9, 1.6, s) * smoothstep(0.42, 0.62, noise(n * 2.4 + 5.0));
    }
    for (int k = 0; k < 2; k++) {
        float m = 3.2 * pow(2.1, float(k));
        vec3 q = n * m + 5.0 * float(k) + kind, c = floor(q), o = c + 0.25 + 0.5 * hash3(c);
        float w = 0.24 + 0.20 * hash(c + 2.0), e = length(q - o) / w;
        if (hash(c + 7.0) < (kind < 1.5 ? 0.62 : 0.38)) h += (e < 1.0 ? -0.16 * (1.0 - e * e) : 0.03 * exp(-(e - 1.0) * 5.0)) * w / m * (kind < 1.5 ? 1.9 : 1.0);
    }
    return base - h;
}

vec4 stone(vec3 ro, vec3 rd, vec3 c, float size, float kind) {
    vec3 o = (ro - c) / size;
    float b = dot(o, rd), q = b * b - dot(o, o) + 1.75;
    if (q < 0.0 || b > 0.0) return vec4(0.0);
    float t = max(0.0, -b - sqrt(q)), turn = Time * 0.05 + kind;
    mat3 spin = mat3(cos(turn), 0.0, -sin(turn), 0.0, 1.0, 0.0, sin(turn), 0.0, cos(turn));
    for (int i = 0; i < 40; i++) {
        float e = rock(spin * (o + rd * t), kind);
        if (e < 0.004) break;
        t += e * 0.9;
        if (t > -b + sqrt(q)) return vec4(0.0);
    }
    vec3 p = spin * (o + rd * t);
    vec2 e = vec2(0.012, 0.0);
    float f = rock(p, kind);
    vec3 n = normalize(vec3(rock(p + e.xyy, kind), rock(p + e.yxy, kind), rock(p + e.yyx, kind)) - f);
    float lit = max(0.0, dot(n, spin * normalize(SUN)));
    vec3 tone = kind < 1.5 ? mix(vec3(0.30, 0.29, 0.29), vec3(0.52, 0.49, 0.47), fbm(p * 5.0, 4)) : mix(vec3(0.42, 0.34, 0.27), vec3(0.66, 0.56, 0.45), fbm(p * 4.0, 4));
    return vec4(tone * (0.02 + 1.5 * lit), 1.0);
}

void main() {
    vec2 p = (uv - 0.5) * 2.0 * vec2(Aspect, 1.0);
    float k = Path.z;
    vec3 rd = normalize(vec3(p + Look * 0.05, -1.7)), ro = vec3(0.0);
    float drift = 0.10 * k;
    vec3 s = normalize(vec3(rd.x * cos(drift) - rd.z * sin(drift), rd.y, rd.x * sin(drift) + rd.z * cos(drift)));
    vec3 color = vec3(0.004, 0.004, 0.009) + heaven(s);
    bool out0 = Path.x < 0.5, home = Path.y < 0.5;
    // Марс: удаляется, приближается или плывёт в стороне
    vec3 c = out0 ? mix(vec3(-1.9, -2.3, -4.0), vec3(-6.5, -2.6, -17.0), k) : home ? mix(vec3(3.6, 1.0, -24.0), vec3(1.7, 0.1, -4.6), k * k) : vec3(-3.6, -1.9, -11.0);
    float size = 2.3, b = dot(c, rd), q = b * b - dot(c, c) + size * size;
    vec3 sun = normalize(SUN);
    vec3 air = mix(vec3(0.80, 0.48, 0.30), vec3(0.30, 0.56, 1.0), smoothstep(0.25, 0.8, Path.w));
    if (q > 0.0) {
        vec3 n = (rd * (b - sqrt(q)) - c) / size;
        color = mars(n, sun, Path.w, Time * 0.02 + 1.2) + air * pow(1.0 - max(0.0, -dot(n, rd)), 3.0) * 0.6 * smoothstep(-0.15, 0.5, dot(n, sun));
    } else {
        float away = (sqrt(max(0.0, dot(c, c) - b * b)) - size) / size;
        color += air * exp(-away * 26.0) * 0.40 * smoothstep(-0.4, 0.6, dot(normalize(rd * b - c), sun));
    }
    if (!out0) {
        vec4 m = stone(ro, rd, mix(vec3(-1.5, -1.0, -3.6), vec3(-7.0, -2.0, -30.0), k), 0.85, Path.x);
        color = mix(color, m.rgb, m.a);
    }
    if (!home) {
        vec4 m = stone(ro, rd, mix(vec3(5.2, 2.0, -34.0), vec3(1.05, 0.25, -2.5), pow(k, 1.5)), 0.95, Path.y);
        color = mix(color, m.rgb, m.a);
    }
    // пылинки мимо иллюминатора
    vec3 fly = vec3(uv * vec2(Aspect, 1.0) * 9.0 + vec2(-Time * 1.6, Time * 0.5), 3.0);
    vec3 cell = vec3(floor(fly.xy), 1.0);
    vec2 f2 = fract(fly.xy) - 0.5 - 0.3 * (hash3(cell).xy - 0.5);
    color += vec3(0.8, 0.85, 1.0) * step(0.90, hash(cell + 4.0)) * exp(-dot(f2 * vec2(0.5, 1.6), f2 * vec2(0.5, 1.6)) * 900.0) * 0.5;
    color = color / (0.9 + 0.35 * color);
    color *= 1.0 - 0.30 * dot(uv - 0.5, uv - 0.5) * 2.0;
    color += (hash(vec3(gl_FragCoord.xy, 1.0)) - 0.5) * 0.008;
    fragColor = vec4(color, 1.0);
}
