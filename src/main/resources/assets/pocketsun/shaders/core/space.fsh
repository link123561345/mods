#version 150

uniform float Time;
uniform float Aspect;

in vec2 uv;
in vec4 tint;

out vec4 fragColor;

float hash(vec3 p) {
    p = fract(p * 0.3183099 + 0.1);
    p *= 17.0;
    return fract(p.x * p.y * p.z * (p.x + p.y + p.z));
}

float noise(vec3 p) {
    vec3 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(hash(i), hash(i + vec3(1,0,0)), f.x), mix(hash(i + vec3(0,1,0)), hash(i + vec3(1,1,0)), f.x), f.y),
               mix(mix(hash(i + vec3(0,0,1)), hash(i + vec3(1,0,1)), f.x), mix(hash(i + vec3(0,1,1)), hash(i + vec3(1,1,1)), f.x), f.y), f.z);
}

float fbm(vec3 p) {
    float v = 0.0, a = 0.5;
    for (int i = 0; i < 5; i++) {
        v += a * noise(p);
        p *= 2.03;
        a *= 0.5;
    }
    return v;
}

vec3 heat(float t) {
    vec3 c = mix(vec3(0.35, 0.02, 0.0), vec3(1.0, 0.32, 0.02), smoothstep(0.0, 0.45, t));
    c = mix(c, vec3(1.0, 0.78, 0.2), smoothstep(0.4, 0.75, t));
    return mix(c, vec3(1.0, 0.98, 0.9), smoothstep(0.72, 1.0, t));
}

float disc(float d, float r, float px) { return smoothstep(r + px, r - px, d); }

vec3 stars(vec2 s, float density, float seed) {
    vec2 cell = floor(s * density);
    vec2 off = vec2(hash(vec3(cell, seed + 1.0)), hash(vec3(cell, seed + 2.0))) * 0.6 + 0.2;
    float on = step(0.93, hash(vec3(cell, seed)));
    return vec3(0.85, 0.9, 1.0) * on * smoothstep(0.16, 0.0, length(fract(s * density) - off));
}

mat2 rot(float a) { return mat2(cos(a), -sin(a), sin(a), cos(a)); }

// Уламки, що розлітаються з точки
vec3 shards(vec3 color, vec2 q, float radius, float age, vec3 rock, float seed, float px) {
    for (int i = 0; i < 46; i++) {
        float n = float(i);
        float angle = hash(vec3(n, seed, 1.0)) * 6.2831853;
        float speed = 0.12 + hash(vec3(n, seed, 2.0)) * 0.75;
        vec2 at = vec2(cos(angle), sin(angle)) * (radius * sqrt(hash(vec3(n, seed, 3.0))) + speed * age * radius);
        float size = radius * (0.03 + 0.13 * pow(hash(vec3(n, seed, 4.0)), 2.0));
        vec2 rel = rot(age * (hash(vec3(n, seed, 5.0)) - 0.5) * 3.0) * (q - at);
        float shape = max(abs(rel.x) * (0.8 + 0.6 * hash(vec3(n, seed, 6.0))), abs(rel.y) + rel.x * 0.3);
        float body = disc(shape, size, px);
        vec3 c = mix(rock, heat(0.55 + 0.3 * noise(vec3(rel / size * 2.0, n))), exp(-age * 0.45) * smoothstep(0.2, 0.7, noise(vec3(rel / size * 3.0, n))));
        color = mix(color, c, body);
    }
    return color;
}

// Земля і Місяць; q у радіусах Землі
vec3 planets(vec3 color, vec2 q, float t, float px) {
    float red = smoothstep(4.0, 10.0, t);
    float crack = smoothstep(9.0, 14.0, t);
    float boomAge = t - 14.0;
    vec2 moonAt = vec2(2.3, 0.75);
    float moonAge = t - 15.6;
    vec3 light = normalize(vec3(-0.7, 0.35, 0.6));

    if (boomAge < 0.0) {
        vec2 e = q + crack * 0.012 * vec2(sin(t * 47.0), sin(t * 59.0));
        float d = length(e);
        if (d < 1.0 + px) {
            vec3 n = vec3(e, sqrt(max(0.0, 1.0 - d * d)));
            vec3 m = vec3(rot(t * 0.05) * n.xz, n.y).xzy;
            float continent = smoothstep(0.50, 0.55, fbm(m * 2.6 + 3.0));
            vec3 surface = mix(vec3(0.03, 0.16, 0.45), mix(vec3(0.10, 0.38, 0.12), vec3(0.45, 0.36, 0.2), noise(m * 6.0)), continent);
            surface = mix(surface, vec3(0.9, 0.93, 0.97), smoothstep(0.78, 0.86, abs(m.y)));
            surface = mix(surface, vec3(0.95), smoothstep(0.55, 0.75, fbm(m * 4.0 + vec3(t * 0.04, 0.0, 9.0))) * (1.0 - red * 0.8) * 0.8);
            surface = mix(surface, vec3(0.55, 0.07, 0.02) * (0.6 + continent), red * (0.35 + 0.65 * smoothstep(0.3, 0.6, fbm(m * 3.0 + t * 0.15) + red * 0.25)));
            float lit = 0.12 + 0.88 * max(0.0, dot(n, light));
            vec3 c = surface * lit;
            float ridges = abs(fbm(m * 3.2 + 11.0) - 0.5);
            float line = smoothstep(0.008 + 0.03 * crack, 0.0, ridges) * step(fbm(m * 1.4 + 5.0), 0.3 + crack * 0.45) * step(0.001, crack);
            c = mix(c, heat(0.55 + 0.45 * crack), line);
            c += heat(0.4) * smoothstep(12.5, 14.0, t) * (0.3 + d * 0.2);
            color = mix(color, c, disc(d, 1.0, px));
        }
        vec3 air = mix(vec3(0.2, 0.5, 1.0), vec3(1.0, 0.2, 0.03), red);
        color += air * exp(-max(0.0, d - 1.0) * 16.0) * step(1.0, d) * (0.45 + crack);
    }

    // Місяць
    vec2 mq = q - moonAt;
    if (moonAge < 0.0) {
        float d = length(mq);
        if (d < 0.27 + px) {
            vec3 n = vec3(mq / 0.27, sqrt(max(0.0, 1.0 - dot(mq, mq) / 0.0729)));
            vec3 c = vec3(0.62, 0.61, 0.6) * (0.65 + 0.7 * fbm(n * 4.0)) * (0.1 + 0.9 * max(0.0, dot(n, light)));
            color = mix(color, c, disc(d, 0.27, px));
        }
    } else {
        color = shards(color, mq, 0.27, moonAge, vec3(0.35, 0.34, 0.33), 7.0, px);
        color += vec3(1.0, 0.8, 0.6) * exp(-length(mq) * 4.0) * exp(-moonAge * 1.6);
    }

    if (boomAge >= 0.0) {
        color = shards(color, q, 1.0, boomAge, vec3(0.16, 0.09, 0.06), 3.0, px);
        float d = length(q);
        color += heat(0.75) * exp(-d * 2.2) * exp(-boomAge * 0.45) * 1.4;
        float wave = boomAge * 1.5;
        float warp = (fbm(vec3(q * 3.0, t)) - 0.5) * 0.25;
        color += vec3(1.0, 0.65, 0.35) * exp(-pow((d - wave + warp) * 7.0, 2.0)) * exp(-boomAge * 0.25);
        color = mix(color, vec3(1.0, 0.95, 0.85), exp(-boomAge * 3.5));
    }
    return color;
}

vec3 solar(vec2 s, float t) {
    float pull = smoothstep(18.0, 26.0, t);
    float scale = 3.6 * exp(pull * log(1100.0 / 3.6));
    scale *= 1.0 + 0.04 * clamp(t - 26.0, 0.0, 5.0);
    vec2 sunAt = vec2(-150.0, 0.0);
    vec2 centre = mix(vec2(0.25, 0.1), sunAt, smoothstep(0.02, 0.8, scale / 1100.0));
    vec2 w = centre + s * scale;
    float px = scale * 0.0016;
    vec3 color = stars(s + 3.0, 45.0, 1.0) * 0.8 + stars(s * (1.0 + 0.2 * pull) + 9.0, 90.0, 5.0) * 0.45;
    color += vec3(0.03, 0.015, 0.06) * fbm(vec3(s * 2.0, 1.0));

    float far = smoothstep(6.0, 60.0, scale);
    if (far > 0.0) {
        vec2 h = w - sunAt;
        float radii[8] = float[8](58.0, 108.0, 150.0, 228.0, 300.0, 370.0, 440.0, 505.0);
        float sizes[8] = float[8](2.5, 4.0, 0.0, 3.2, 11.0, 9.5, 6.5, 6.3);
        vec3 tones[8] = vec3[8](vec3(0.6, 0.55, 0.5), vec3(0.95, 0.75, 0.4), vec3(0.0), vec3(0.85, 0.35, 0.15),
                                vec3(0.8, 0.65, 0.45), vec3(0.9, 0.8, 0.55), vec3(0.55, 0.85, 0.9), vec3(0.3, 0.45, 0.95));
        for (int i = 0; i < 8; i++) {
            color += vec3(0.25, 0.3, 0.45) * exp(-pow((length(h) - radii[i]) / (px * 1.3), 2.0)) * far * (i == 2 ? 0.35 : 0.8);
            float a = i == 2 ? 0.0 : hash(vec3(float(i), 2.0, 2.0)) * 6.2831853 + t * 3.0 / radii[i];
            vec2 rel = h - vec2(cos(a), sin(a)) * radii[i];
            color = mix(color, tones[i] * (0.75 + 0.35 * fbm(vec3(rel * 0.3, float(i)))), disc(length(rel), sizes[i] * step(0.1, sizes[i]), px) * step(0.1, sizes[i]) * far);
            if (i == 5) color += vec3(0.7, 0.6, 0.4) * exp(-pow((length(rel * vec2(1.0, 2.6)) - 20.0) / (px * 1.5 + 1.5), 2.0)) * far;
        }
        // пил на місці Землі
        color += heat(0.4) * exp(-length(w) / (4.0 + px * 3.0)) * far * 0.8;
        float d = length(h);
        color = mix(color, heat(0.72 + 0.3 * fbm(vec3(h * 0.12, t * 0.3))), disc(d, 22.0, px) * far);
        color += heat(0.55) * exp(-max(0.0, d - 22.0) / (14.0 + px * 6.0)) * 0.8 * far * step(22.0, d);
    }
    if (scale < 80.0) color = planets(color, w, t, px);
    return color;
}

vec3 galaxy(vec2 q, float seed, float turn) {
    q = rot(turn) * q;
    float r = length(q);
    float arms = 0.5 + 0.5 * cos(atan(q.y, q.x) * 2.0 - log(r + 0.02) * 7.0 + seed);
    float disk = exp(-r * 3.2) * (0.25 + 1.3 * pow(arms, 3.0) * fbm(vec3(q * 9.0, seed)));
    vec3 tone = mix(vec3(0.55, 0.65, 1.0), vec3(1.0, 0.75, 0.6), hash(vec3(seed, 1.0, 4.0)));
    return tone * disk * 1.4 + vec3(1.0, 0.9, 0.75) * exp(-r * 14.0);
}

// Від нашої галактики до павутини тисяч галактик; k від 0 до 1
vec3 universe(vec2 s, float k) {
    float scale = 1.3 * exp(k * log(34.0));
    vec2 w = s * scale;
    vec3 color = stars(s + 21.0, 60.0, 11.0) * (1.0 - k) * 0.8;
    color += galaxy(w, 2.0, k * 0.8) * (1.0 - smoothstep(0.75, 1.0, k) * 0.6);
    vec2 cell = floor(w / 2.2);
    for (int x = -1; x <= 1; x++) {
        for (int y = -1; y <= 1; y++) {
            vec2 c = cell + vec2(x, y);
            if (abs(c.x + 0.5) < 1.0 && abs(c.y + 0.5) < 1.0) continue;
            vec2 at = (c + vec2(hash(vec3(c, 1.0)), hash(vec3(c, 2.0)))) * 2.2;
            float size = 0.35 + 0.8 * hash(vec3(c, 3.0));
            vec2 rel = (w - at) / size;
            rel.y *= 1.0 + hash(vec3(c, 5.0)) * 1.5;
            if (dot(rel, rel) < 4.0) color += galaxy(rel, hash(vec3(c, 4.0)) * 30.0, hash(vec3(c, 6.0)) * 6.0) * 0.8;
        }
    }
    float web = 1.0 - abs(fbm(vec3(w * 0.16, 3.0)) - 0.5) * 6.0;
    color += vec3(0.22, 0.14, 0.45) * max(0.0, web) * smoothstep(0.25, 0.9, k) * (0.4 + fbm(vec3(w * 0.9, 1.0)));
    color += stars(w * 0.2, 6.0, 31.0) * smoothstep(0.5, 1.0, k) * 0.7;
    return color;
}

// Всесвіт стає однією з бульбашок мультивсесвіту
vec3 multiverse(vec2 s, float k, float t) {
    float scale = exp(k * log(9.0));
    vec2 w = s * scale;
    vec3 color = vec3(0.012, 0.004, 0.028) + vec3(0.08, 0.02, 0.12) * pow(fbm(vec3(w * 0.5, t * 0.05)), 2.0);
    color += stars(s + 40.0, 40.0, 41.0) * 0.25;
    vec2 cell = floor(w / 1.9 + 0.5);
    for (int x = -1; x <= 1; x++) {
        for (int y = -1; y <= 1; y++) {
            vec2 c = cell + vec2(x, y);
            bool ours = c.x == 0.0 && c.y == 0.0;
            vec2 at = ours ? vec2(0.0) : (c + (vec2(hash(vec3(c, 11.0)), hash(vec3(c, 12.0))) - 0.5) * 0.45) * 1.9;
            float radius = ours ? 0.78 : 0.38 + 0.4 * hash(vec3(c, 13.0));
            vec2 rel = w - at;
            float d = length(rel) + (fbm(vec3(rel * 4.0, t * 0.3 + hash(vec3(c, 14.0)) * 9.0)) - 0.5) * 0.05;
            vec3 tone = 0.5 + 0.5 * cos(6.2831853 * (hash(vec3(c, 15.0)) + vec3(0.0, 0.33, 0.67)));
            if (ours) tone = vec3(0.55, 0.65, 1.0);
            if (d < radius) {
                vec3 inside = tone * pow(fbm(vec3(rel * 6.0, hash(vec3(c, 16.0)) * 20.0)), 3.0) * 1.6 + stars(rel + c * 7.0, 26.0, 51.0);
                if (ours) inside = universe(rel / 1.6, 1.0);
                color = mix(color, inside, smoothstep(radius, radius - 0.04, d) * 0.95);
            }
            color += tone * (exp(-pow((d - radius) / (0.012 * scale * 0.35 + 0.008), 2.0)) * 0.8 + exp(-max(0.0, d - radius) * 9.0) * step(radius, d) * 0.25);
        }
    }
    return color;
}

void main() {
    float t = Time;
    vec2 s = vec2((uv.x - 0.5) * Aspect, uv.y - 0.5);
    float toUniverse = smoothstep(31.0, 33.0, t);
    float toMulti = smoothstep(41.0, 41.8, t);
    vec3 color = vec3(0.0);
    if (toUniverse < 1.0) color = solar(s / max(0.02, 1.0 - 0.9 * smoothstep(30.0, 33.0, t)), t) * (1.0 - toUniverse);
    if (toUniverse > 0.0 && toMulti < 1.0) color += universe(s, smoothstep(31.0, 41.0, t)) * toUniverse * (1.0 - toMulti);
    if (toMulti > 0.0) color += multiverse(s, smoothstep(41.0, 45.0, t), t) * toMulti;
    fragColor = vec4(color, 1.0);
}
