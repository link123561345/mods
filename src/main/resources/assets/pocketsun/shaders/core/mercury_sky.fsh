#version 150

// Небо Меркурия: чёрное и днём, Солнце втрое шире, чем с Земли. Look: вспышка, предупреждение, день, полярная тень; Fire: направление на Солнце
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

void main() {
    vec3 d = normalize(dir), sun = normalize(Fire.xyz);
    float near = dot(d, sun), ang = acos(clamp(near, -1.0, 1.0)), size = 0.105, r = ang / size;
    // при ярком солнце глаз видит только крупные звёзды
    vec3 c = heaven(d) * mix(1.0, 0.30, Look.z * smoothstep(-0.4, 0.9, near));
    // соседи: Венера и рой обломков Земли
    vec3 venus = normalize(vec3(-0.55, 0.42, 0.72)), earth = normalize(vec3(0.66, 0.35, -0.66));
    c += vec3(1.0, 0.92, 0.74) * exp(-pow(acos(clamp(dot(d, venus), -1.0, 1.0)) / 0.0065, 2.0)) * 2.4;
    float e = acos(clamp(dot(d, earth), -1.0, 1.0));
    c += vec3(1.0, 0.55, 0.32) * (exp(-pow(e / 0.004, 2.0)) * 1.6 + 0.35 * exp(-pow(e / 0.022, 2.0)) * step(0.72, hash(floor(d * 420.0))));
    vec3 side = normalize(cross(sun, vec3(0.13, 0.9, 0.3))), up = cross(side, sun);
    vec2 q = vec2(dot(d, side), dot(d, up)) / size;
    float turn = atan(q.y, q.x);
    if (r < 1.0) {
        // грануляция, пятна и потемнение к краю
        float z = sqrt(1.0 - r * r);
        vec3 p = vec3(q, z) + vec3(Time * 0.004, 0.0, 0.0);
        float grain = fbm(p * 11.0 + vec3(0.0, 0.0, Time * 0.05), 5), big = fbm(p * 3.0 + 5.0, 4), spot = smoothstep(0.62, 0.90, fbm(p * 4.2 + 17.0, 4));
        vec3 f = mix(vec3(1.0, 0.52, 0.14), vec3(1.0, 0.95, 0.74), smoothstep(0.24, 0.70, grain * 0.7 + big * 0.35)) * (0.86 + 0.36 * z);
        f *= mix(vec3(1.0), vec3(0.62, 0.42, 0.26), spot);
        // активная область, откуда бьёт вспышка
        float burst = exp(-dot(q - vec2(0.42, 0.28), q - vec2(0.42, 0.28)) * 9.0);
        f += vec3(1.0, 0.88, 0.72) * burst * (1.6 * Look.x + 1.1 * Look.y * (0.6 + 0.4 * sin(Time * 9.0)));
        c = f * 1.35;
    } else {
        // корона: лучи и петли
        float rays = fbm(vec3(cos(turn) * 2.6, sin(turn) * 2.6, r * 0.5 - Time * 0.05), 5), fine = fbm(vec3(cos(turn) * 9.0, sin(turn) * 9.0, r * 1.2 - Time * 0.09), 4);
        float glow = exp(-(r - 1.0) * 1.15) * (0.55 + 1.0 * rays) + 0.16 * exp(-(r - 1.0) * 0.30) * (0.5 + rays) + 0.75 * exp(-(r - 1.0) * 8.0);
        c += vec3(1.0, 0.80, 0.52) * glow * (0.75 + 0.5 * fine) * (1.0 + 1.2 * Look.x + 0.4 * Look.y);
        float loop = exp(-pow((r - 1.12 - 0.10 * fine) * 13.0, 2.0)) * smoothstep(0.55, 0.75, fbm(vec3(cos(turn) * 3.0, sin(turn) * 3.0, Time * 0.03), 4));
        c += vec3(1.0, 0.32, 0.12) * loop * 1.3;
        // выброс во время вспышки
        float jet = exp(-pow((turn - 0.59) * (2.6 + r * 0.4), 2.0)) * exp(-(r - 1.0) * 0.22) * Look.x;
        c += mix(vec3(1.0, 0.45, 0.2), vec3(1.0, 0.92, 0.8), fine) * jet * (0.4 + 0.9 * fbm(vec3(q * 2.0 - Time * 0.9, 3.0), 4));
    }
    // потоки частиц заливают небо сполохами
    float wave = fbm(vec3(d.xz * 3.0 / (abs(d.y) + 0.35), Time * 0.35), 5);
    c += mix(vec3(0.28, 0.85, 0.62), vec3(0.95, 0.40, 0.85), fbm(d * 3.0 + Time * 0.1, 3)) * smoothstep(0.50, 0.82, wave) * Look.x * 0.55 * smoothstep(-0.05, 0.30, d.y);
    // у горизонта пыль, которую подняли заряды: тонкая полоса света у терминатора
    c += vec3(0.62, 0.44, 0.26) * exp(-abs(d.y) * 26.0) * exp(-ang * 1.4) * (1.0 - Look.z) * smoothstep(-0.45, 0.05, sun.y) * 0.8;
    fragColor = vec4(c, 1.0);
}
