#version 150

// Финал главы. Path.x - часть: 0 Марс, 1 Венера, 2 Меркурий, 3 Юпитер и Сатурн, 4 облака Венеры; Path.y - доля части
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
vec2 ball(vec3 rd, vec3 c, float r) {
    float b = dot(c, rd), h = b * b - dot(c, c) + r * r;
    return h < 0.0 ? vec2(0.0) : vec2(b - sqrt(h), 1.0);
}

vec3 bands(vec3 n, vec3 up, vec3 sun) {
    float lat = dot(n, up), w = fbm(n * vec3(4.0, 14.0, 4.0) + Time * 0.02, 4);
    vec3 c = mix(vec3(0.74, 0.58, 0.36), vec3(0.98, 0.89, 0.66), 0.5 + 0.5 * sin(lat * 21.0 + w * 2.4));
    c = mix(c, vec3(0.62, 0.62, 0.50), smoothstep(0.82, 0.95, lat));
    return c * (0.02 + 1.15 * smoothstep(-0.05, 0.85, dot(n, sun)));
}

// плотность колец по радиусу: C, B, щель Кассини, A с щелью Энке
float rings(float r) {
    float v = 0.18 * smoothstep(1.24, 1.30, r) * smoothstep(1.54, 1.50, r) + smoothstep(1.50, 1.56, r) * smoothstep(1.97, 1.94, r) + 0.72 * smoothstep(2.02, 2.05, r) * smoothstep(2.28, 2.26, r) * (1.0 - smoothstep(0.012, 0.006, abs(r - 2.21)));
    return v * (0.62 + 0.55 * noise(vec3(r * 70.0, 1.0, 1.0)) * noise(vec3(r * 19.0, 4.0, 1.0)) * 1.6);
}

vec3 saturn(vec3 rd, vec3 c, float s, vec3 up, vec3 sun, vec3 back) {
    vec2 h = ball(rd, c, s);
    vec3 color = back;
    if (h.y > 0.5) {
        vec3 p = rd * h.x - c, n = p / s;
        color = bands(n, up, sun);
        float t = -dot(p, up) / dot(sun, up);
        if (t > 0.0) color *= 1.0 - 0.75 * min(1.0, rings(length(p + sun * t) / s));
    }
    float plane = dot(c, up) / dot(rd, up);
    vec3 on = rd * plane - c;
    float r = length(on) / s;
    if (plane > 0.0 && r > 1.2 && r < 2.4 && (h.y < 0.5 || plane < h.x)) color = mix(color, mix(vec3(0.66, 0.56, 0.42), vec3(0.96, 0.88, 0.70), noise(vec3(r * 24.0, 2.0, 2.0))) * (1.0 - 0.92 * ball(sun, -on, s).y), min(1.0, rings(r)));
    return color;
}

vec3 seen(vec2 p) {
    vec2 q = p - Look;
    vec3 rd = normalize(vec3(q, -3.0)), sun = normalize(vec3(-0.55, 0.40, 0.75)), c = vec3(0.004, 0.005, 0.010) + stars(normalize(vec3(p * 0.5 - Look * 0.12, -1.7)), 60.0, 3.0, 0.14) * 0.8, up = normalize(vec3(0.24, 0.90, 0.36));
    if (Path.x < 0.5) return saturn(rd, vec3(0.0, 0.0, -9.0), 0.62, up, sun, c);
    if (Path.x < 1.5) {
        // кольца крупно: камни и льдинки мерцают
        c = saturn(rd, vec3(-3.4, 0.0, -9.0), 2.05, normalize(vec3(0.20, 0.82, 0.54)), sun, c);
        float g = hash(floor(vec3(q * 190.0, Time * 3.0)));
        return c + vec3(1.0) * step(0.9975, g) * 0.35 * smoothstep(0.05, 0.3, c.r);
    }
    if (Path.x < 2.5) {
        // Титан: плотный оранжевый туман, сквозь который ничего не видно, и синяя кромка
        vec2 h = ball(rd, vec3(0.0, 0.0, -9.0), 0.80);
        float miss = length(q) / 3.0 * 9.0 / 0.80;
        if (h.y > 0.5) {
            vec3 n = (rd * h.x - vec3(0.0, 0.0, -9.0)) / 0.80;
            float day = smoothstep(-0.30, 0.9, dot(n, sun));
            return mix(vec3(0.62, 0.34, 0.10), vec3(0.94, 0.66, 0.30), 0.5 + 0.3 * n.y + 0.25 * (fbm(n * vec3(3.0, 7.0, 3.0) + Time * 0.02, 4) - 0.5)) * (0.03 + 1.15 * day) + vec3(0.25, 0.38, 0.80) * pow(1.0 - max(0.0, -dot(n, rd)), 5.0) * 0.6 * day;
        }
        return c + vec3(0.35, 0.40, 0.85) * exp(-max(0.0, miss - 1.0) * 26.0) * 0.45 * smoothstep(-0.8, 0.6, dot(normalize(vec3(q, 0.1)), sun));
    }
    // Энцелад: белый лёд, голубые «тигровые полосы» и гейзеры над южным полюсом
    vec3 at = vec3(0.0, 0.12, -9.0);
    vec2 h = ball(rd, at, 0.62);
    vec2 o = q * 3.0 - vec2(0.0, 0.12);
    float jet = 0.0;
    for (int i = 0; i < 5; i++) {
        float x = -0.20 + 0.10 * float(i), run = -(o.y + 0.56);
        jet += exp(-pow((o.x - x - run * x * 1.6) / (0.018 + 0.16 * max(0.0, run)), 2.0)) * step(0.0, run) * exp(-run * 2.0) * (0.4 + fbm(vec3(o.x * 16.0, o.y * 12.0 + Time * 1.1, float(i)), 3));
    }
    c += vec3(0.62, 0.82, 1.0) * jet * 0.75;
    if (h.y > 0.5) {
        vec3 n = (rd * h.x - at) / 0.62;
        float crack = smoothstep(0.020, 0.004, abs(fbm(n * 3.0 + 5.0, 3) - 0.5)) * 0.4 + smoothstep(-0.55, -0.75, n.y) * smoothstep(0.6, 1.0, sin(n.x * 30.0)) * 0.8;
        c = mix(mix(vec3(0.84, 0.88, 0.92), vec3(1.0), fbm(n * 5.0, 4)), vec3(0.28, 0.56, 0.72), crack) * (0.03 + 1.15 * smoothstep(-0.05, 0.8, dot(n, sun)));
    }
    return c;
}

// Look - насколько цель ушла от середины. Path: что смотрим, размытие, сколько снято, держим ли
void main() {
    vec2 p = (uv - 0.5) * 2.0 * vec2(Aspect, 1.0);
    float r = length(p), eye = 0.84;
    vec3 color = vec3(0.0);
    if (r < eye) {
        float blur = Path.y * 0.22;
        if (blur < 0.004) color = seen(p);
        else {
            for (int i = 0; i < 14; i++) {
                float a = float(i) * 2.39996, d = sqrt((float(i) + 0.5) / 14.0) * blur;
                color += seen(p + vec2(cos(a), sin(a)) * d);
            }
            color /= 14.0;
        }
        color = color / (0.88 + 0.38 * color) * smoothstep(eye, eye - 0.10, r);
        // перекрестие и кольцо цели
        float px = fwidth(p.y) * 1.2;
        vec3 mark = mix(vec3(0.90, 0.62, 0.30), vec3(0.45, 1.0, 0.70), Path.w);
        float cross_ = (smoothstep(px, 0.0, abs(p.x)) + smoothstep(px, 0.0, abs(p.y))) * step(0.16, r) * 0.22;
        color += mark * (cross_ + smoothstep(px * 1.5, 0.0, abs(r - 0.13)) * 0.55);
        // снимок набирается дугой по краю поля зрения
        float a = fract(atan(p.x, p.y) / 6.28318 + 1.0);
        color += mark * smoothstep(0.012, 0.004, abs(r - 0.795)) * (a < Path.z ? 1.0 : 0.10);
    } else {
        float metal = 0.5 + 0.5 * sin(atan(p.y, p.x) * 3.0 + 0.8);
        color = vec3(0.045, 0.043, 0.050) * (0.5 + metal) * smoothstep(1.9, 0.8, r) + vec3(0.40, 0.32, 0.20) * smoothstep(0.018, 0.0, abs(r - eye - 0.016)) * (0.35 + 0.9 * metal);
    }
    fragColor = vec4(color + (hash(vec3(gl_FragCoord.xy, 1.0)) - 0.5) * 0.008, 1.0);
}
