#version 150

// Небо спутника. Look: время суток, 0 - Фобос или 1 - Деймос, насколько ожил Марс
uniform float Time;
uniform vec4 Look;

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

void main() {
    vec3 d = normalize(dir);
    float a = Look.x * 6.2831853;
    vec3 sun = vec3(-sin(a), cos(a), 0.0);
    vec3 s = vec3(d.x * cos(a) - d.y * sin(a), d.x * sin(a) + d.y * cos(a), d.z);
    vec3 color = vec3(0.004, 0.004, 0.008) + heaven(s);
    float ang = acos(clamp(dot(d, sun), -1.0, 1.0));
    // без воздуха у солнца резкий край и нет голубого ореола; звёзды рядом с ним тонут в свете
    color *= smoothstep(0.03, 0.42, ang);
    vec3 shine = vec3(1.0, 0.96, 0.88) * (exp(-ang * 30.0) * 0.8 + exp(-ang * 9.0) * 0.16 + exp(-ang * 3.0) * 0.03);
    vec3 disc = vec3(1.0) * smoothstep(0.040, 0.037, ang);

    // Марс висит на одном месте: спутник всегда повёрнут к нему одной стороной
    bool phobos = Look.y < 0.5;
    vec3 at = phobos ? normalize(vec3(0.06, 0.36, 0.92)) : normalize(vec3(-0.16, 0.44, 0.86));
    // Марс близко, и полушарие, которое он показывает, освещено больше чем наполовину
    vec3 beam = normalize(sun - at * 0.75);
    float size = phobos ? 0.36 : 0.145, b = dot(d, at), q = b * b - 1.0 + size * size;
    if (b > 0.0 && q > 0.0) {
        vec3 n = (d * (b - sqrt(q)) - at) / size;
        color = mars(n, beam, Look.z, Time * 0.004);
        float rim = 1.0 - max(0.0, -dot(n, d));
        color += mix(vec3(0.75, 0.45, 0.28), vec3(0.32, 0.58, 1.0), smoothstep(0.25, 0.8, Look.z)) * pow(rim, 3.0) * 0.55 * smoothstep(-0.15, 0.5, dot(n, beam));
    } else {
        color += shine + disc;
        float away = acos(clamp(b, -1.0, 1.0)) - asin(size);
        vec3 edge = normalize(d - at * b);
        color += mix(vec3(0.70, 0.40, 0.25), vec3(0.30, 0.55, 1.0), smoothstep(0.25, 0.8, Look.z)) * exp(-max(0.0, away) * 90.0) * 0.32 * smoothstep(-0.3, 0.7, dot(edge, beam)) * step(0.0, b);
    }
    // второй спутник: заметная неровная искра
    vec3 other = normalize(vec3(sin(Time * 0.006 + 1.0), 0.55 + 0.25 * cos(Time * 0.006), cos(Time * 0.006 + 1.0) * 0.8));
    float o = acos(clamp(dot(d, other), -1.0, 1.0));
    if (b < 0.0 || q <= 0.0) color = mix(color, vec3(0.62, 0.56, 0.50) * (0.6 + 0.6 * noise(d * 260.0)), smoothstep(phobos ? 0.012 : 0.022, phobos ? 0.010 : 0.019, o + 0.003 * noise(d * 90.0)));
    color += (hash(vec3(gl_FragCoord.xy, 1.0)) - 0.5) * 0.008;
    fragColor = vec4(color, 1.0);
}
