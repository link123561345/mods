#version 150

uniform float Time;
uniform float Aspect;
uniform vec2 Look;

in vec2 uv;
in vec4 tint;

out vec4 fragColor;

// Вход в атмосферу Марса из кабины ракеты. Time - секунды, длится около 7
float hash(vec3 p) {
    p = fract(p * 0.1031);
    p += dot(p, p.zyx + 31.32);
    return fract((p.x + p.y) * p.z);
}

float noise(vec3 p) {
    vec3 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(hash(i), hash(i + vec3(1,0,0)), f.x), mix(hash(i + vec3(0,1,0)), hash(i + vec3(1,1,0)), f.x), f.y),
               mix(mix(hash(i + vec3(0,0,1)), hash(i + vec3(1,0,1)), f.x), mix(hash(i + vec3(0,1,1)), hash(i + vec3(1,1,1)), f.x), f.y), f.z);
}

float fbm(vec3 p) {
    float v = 0.0, a = 0.5;
    for (int i = 0; i < 6; i++) {
        v += a * noise(p);
        p = p * 2.03 + 7.1;
        a *= 0.5;
    }
    return v;
}

// высота рельефа с кратерами
float relief(vec3 p) {
    float h = fbm(p * 5.0) * 0.7 + fbm(p * 21.0) * 0.3;
    for (int k = 0; k < 3; k++) {
        float s = 7.0 * pow(2.3, float(k));
        vec3 q = p * s + 3.7 * float(k), c = floor(q);
        vec3 o = c + 0.25 + 0.5 * vec3(hash(c), hash(c + 5.0), hash(c + 9.0));
        float d = length(q - o), r = 0.16 + 0.22 * hash(c + 2.0);
        h += (smoothstep(r * 1.4, r, d) * 0.18 - smoothstep(r, r * 0.55, d) * 0.26) / (1.0 + float(k) * 0.8) * step(0.58, hash(c + 11.0));
    }
    return h;
}

vec3 planet(vec3 p, vec3 sun) {
    float h = relief(p), e = 0.0035;
    vec3 t = normalize(cross(p, vec3(0.3, 1.0, 0.2))), b = cross(p, t);
    vec3 n = normalize(p - 1.1 * (t * (relief(p + t * e) - h) + b * (relief(p + b * e) - h)) / e * 0.05);
    float tone = fbm(p * 2.6 + 4.0);
    vec3 c = mix(vec3(0.40, 0.17, 0.10), vec3(0.80, 0.42, 0.22), smoothstep(0.30, 0.68, tone));
    c = mix(c, vec3(0.88, 0.62, 0.40), smoothstep(0.62, 0.85, h));
    c = mix(c, vec3(0.94, 0.93, 0.95), smoothstep(0.80, 0.86, p.y + 0.06 * tone));
    float light = max(dot(n, sun), 0.0), edge = smoothstep(-0.12, 0.25, dot(p, sun));
    return c * (0.05 + 1.35 * light * edge);
}

// окно кабины: расстояние до края стекла, минус - внутри
float window(vec2 p) {
    vec2 q = abs(p) - vec2(1.18, 0.60);
    q.x += 0.24 * max(p.y, -0.2);
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - 0.10;
}

void main() {
    vec2 at = (uv - 0.5) * vec2(Aspect, 1.0) * 2.0;
    float t = Time, plasma = smoothstep(2.2, 4.8, t), rough = plasma * (0.6 + 0.4 * sin(t * 3.1));
    vec2 shake = (vec2(noise(vec3(t * 23.0, 1.0, 0.0)), noise(vec3(t * 27.0, 5.0, 0.0))) - 0.5) * 0.035 * (0.15 + rough);
    vec2 v = at + shake + Look * 0.10;

    // за стеклом
    float low = mix(1.75, 1.022, 1.0 - pow(1.0 - clamp(t / 6.5, 0.0, 1.0), 2.2));
    float roll = 0.32 * (1.0 - smoothstep(0.0, 4.0, t)) + 0.03 * sin(t * 1.7) * rough;
    vec2 r = mat2(cos(roll), -sin(roll), sin(roll), cos(roll)) * v;
    vec3 ro = vec3(0.0, 0.35, low), ax = normalize(ro);
    float pitch = mix(0.62, 1.42, smoothstep(0.5, 5.8, t));
    vec3 f = normalize(-ax * cos(pitch) + normalize(cross(ax, vec3(1.0, 0.0, 0.0))) * -sin(pitch));
    ro = ax * low;
    vec3 side = normalize(cross(f, ax)), up = cross(side, f), rd = normalize(f * 1.5 + side * r.x + up * r.y), sun = normalize(vec3(0.75, 0.55, 0.35));
    float b = dot(ro, rd), c = dot(ro, ro) - 1.0, disc = b * b - c, d = -b - sqrt(max(disc, 0.0));
    float near = sqrt(max(0.0, dot(ro + rd * max(0.0, -b), ro + rd * max(0.0, -b)))) - 1.0;
    vec3 col = vec3(0.004, 0.005, 0.010);
    vec3 cell = floor(rd * 170.0);
    col += step(0.9972, hash(cell)) * (0.4 + 0.6 * hash(cell + 3.0)) * vec3(0.85, 0.92, 1.0) * (1.0 - plasma);
    float toSun = max(dot(rd, sun), 0.0);
    col += vec3(1.0, 0.92, 0.78) * (pow(toSun, 900.0) * 4.0 + pow(toSun, 40.0) * 0.35);
    float air = exp(-max(near, 0.0) * 26.0);
    vec3 haze = mix(vec3(0.95, 0.52, 0.30), vec3(0.55, 0.70, 0.95), pow(toSun, 6.0) * 0.7);
    if (disc > 0.0 && d > 0.0) {
        vec3 p = ro + rd * d;
        float spin = t * 0.05;
        vec3 q = vec3(p.x * cos(spin) - p.z * sin(spin), p.y, p.x * sin(spin) + p.z * cos(spin));
        col = planet(q, vec3(sun.x * cos(spin) - sun.z * sin(spin), sun.y, sun.x * sin(spin) + sun.z * cos(spin)));
        float path = 1.0 - exp(-pow(1.0 - max(dot(-rd, p), 0.0), 3.0) * 2.6 - d * 0.35 * smoothstep(1.6, 1.0, low));
        col = mix(col, haze * (0.12 + 0.85 * smoothstep(-0.2, 0.5, dot(p, sun))), path);
    } else col += haze * air * 0.75;

    // плазма обтекает нос: языки бегут от нижнего центра к краям
    vec2 s = v - vec2(0.0, -0.95);
    float ang = atan(s.x, s.y), rad = length(s);
    float tongues = fbm(vec3(ang * 3.2, rad * 1.1 - t * 5.5, t * 0.8)), thin = noise(vec3(ang * 15.0, rad * 2.0 - t * 13.0, t));
    float fire = plasma * smoothstep(0.36, 0.80, tongues + 0.22 * (0.9 - rad) + 0.14 * thin);
    vec3 flame = mix(vec3(1.0, 0.26, 0.05), vec3(1.0, 0.74, 0.32), fire) + vec3(0.35, 0.45, 1.0) * pow(fire, 5.0);
    col = mix(col, flame * 1.15, fire * 0.88);
    col += vec3(1.0, 0.42, 0.14) * plasma * 0.28 * (0.8 + 0.2 * sin(t * 31.0));
    // искры
    vec2 sp = vec2(ang * 9.0, rad * 3.0 - t * 9.0), sc = floor(sp);
    float spark = step(0.90, hash(vec3(sc, 4.0))) * smoothstep(0.16, 0.0, length(fract(sp) - 0.5));
    col += vec3(1.0, 0.8, 0.5) * spark * plasma;

    // стекло: отражение приборов и царапины
    col += vec3(0.10, 0.45, 0.55) * 0.10 * smoothstep(0.02, 0.0, abs(fract((at.x * 0.6 + at.y) * 1.6) - 0.5) - 0.02) * smoothstep(0.6, -0.4, at.y);
    float scratch = noise(vec3(at.x * 60.0 + at.y * 9.0, at.y * 4.0, 2.0));
    col *= 0.96 + 0.06 * scratch;

    // рама и пульт в крупных пикселях, как предметы игры
    vec2 px = floor((at - shake * 0.6) * 46.0) / 46.0;
    float w = window(px);
    if (w > 0.0) {
        float grid = hash(vec3(floor(px * 46.0), 1.0));
        vec3 m = mix(vec3(0.17, 0.16, 0.21), vec3(0.24, 0.23, 0.29), grid * 0.5);
        m += vec3(0.16) * smoothstep(0.05, 0.02, w);
        m *= 0.62 + 0.38 * smoothstep(-1.0, 0.8, px.y);
        // свет плазмы ложится на раму
        m += vec3(1.0, 0.38, 0.12) * plasma * exp(-w * 4.5) * (0.42 + 0.12 * sin(t * 29.0));
        if (px.y < -0.66) {
            vec2 g = vec2(floor(px.x * 11.5), floor(px.y * 11.5)), l = fract(px * 11.5);
            float on = step(0.45, hash(vec3(g, floor(t * 1.6 + hash(vec3(g, 2.0)) * 5.0))));
            float key = step(0.25, l.x) * step(l.x, 0.72) * step(0.28, l.y) * step(l.y, 0.70) * step(0.35, hash(vec3(g, 8.0)));
            float kind = hash(vec3(g, 6.0));
            vec3 lamp = plasma > 0.55 && kind > 0.45 ? vec3(1.0, 0.20, 0.14) * step(0.5, fract(t * 2.4)) : kind > 0.7 ? vec3(1.0, 0.70, 0.28) : vec3(0.25, 0.86, 0.95);
            m = mix(m, lamp * (0.25 + 0.95 * on), key);
            // средний экран: линия высоты
            if (abs(px.x) < 0.46) {
                float line = -0.80 + 0.10 * (1.0 - smoothstep(-0.46, 0.46, px.x) * smoothstep(0.0, 6.0, t)) + 0.012 * (noise(vec3(px.x * 30.0, t * 9.0, 0.0)) - 0.5) * plasma * 6.0;
                m = vec3(0.02, 0.09, 0.12) + vec3(0.05, 0.14, 0.16) * step(0.86, fract(px.x * 8.0)) + vec3(0.36, 0.95, 1.0) * step(abs(px.y - line), 0.012);
            }
        }
        col = m;
    } else {
        // переплёт
        float bar = abs(abs(px.x) - 0.44);
        if (bar < 0.020) col = vec3(0.20, 0.19, 0.25) + vec3(1.0, 0.38, 0.12) * plasma * 0.30;
        col *= 1.0 - 0.35 * smoothstep(-0.10, 0.0, w);
    }
    col *= smoothstep(0.0, 0.7, t);
    col = mix(col, vec3(1.0, 0.86, 0.66), smoothstep(5.9, 6.7, t));
    col = col / (1.0 + col * 0.25) * 1.12;
    vec2 z = uv - 0.5;
    col *= 1.0 - dot(z, z) * 0.55;
    col += (hash(vec3(gl_FragCoord.xy, t)) - 0.5) / 90.0;
    fragColor = vec4(col, 1.0) * tint;
}
