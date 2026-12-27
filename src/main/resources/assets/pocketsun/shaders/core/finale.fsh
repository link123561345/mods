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

float ridge(float x) {
    return 0.34 + (fbm(vec3(x * 3.0, 0.0, 0.0)) - 0.5) * 0.14;
}

void main() {
    float t = Time;
    float shakeAmount = smoothstep(0.5, 3.0, t) * smoothstep(12.0, 7.0, t);
    vec2 p = vec2((uv.x - 0.5) * Aspect, uv.y);
    p += shakeAmount * 0.012 * vec2(sin(t * 53.0), sin(t * 67.0));

    float land = ridge(p.x);
    float burst = smoothstep(2.0, 6.0, t);
    float grow = smoothstep(5.0, 10.0, t);
    vec2 center = vec2(0.0, mix(0.05, 0.55, burst));
    float radius = 0.04 + 0.22 * burst + 1.4 * grow * grow;

    // небо
    float light = smoothstep(1.0, 6.0, t);
    vec3 color = mix(vec3(0.01, 0.015, 0.05), vec3(0.35, 0.07, 0.02), light * exp(-length(p - center) * 1.3));

    // столб и лучи
    float column = exp(-abs(p.x) * (22.0 - 14.0 * grow)) * smoothstep(2.0, 3.5, t) * (0.5 + fbm(vec3(p.x * 25.0, p.y * 6.0 - t * 7.0, t)));
    color += heat(clamp(column, 0.0, 1.0)) * column * step(land, p.y);

    // солнце, выходящее из земли
    vec2 q = p - center;
    float d = length(q);
    float warp = fbm(vec3(q * 7.0 / (0.4 + radius), t * 0.9));
    float body = smoothstep(radius * 1.05, radius * 0.92, d + (warp - 0.5) * radius * 0.45) * smoothstep(1.8, 2.6, t);
    float cells = fbm(vec3(q * 14.0 / (0.5 + radius) + warp * 2.0, t * 1.4));
    color = mix(color, heat(clamp(cells * 1.5 + 0.1, 0.0, 1.0)), body);
    float rays = fbm(vec3(normalize(q + 0.0001) * 5.0, d * 5.0 - t * 3.0));
    color += heat(0.45) * exp(-max(0.0, d - radius) * 6.0) * rays * 1.4 * burst * (1.0 - body);

    // ударная волна вдоль земли и в воздухе
    float wave = (t - 4.0) * 0.45;
    if (wave > 0.0) {
        float ring = exp(-pow((length(vec2(p.x, (p.y - land) * 2.2)) - wave) * 22.0, 2.0));
        color += vec3(1.0, 0.75, 0.45) * ring * exp(-wave * 0.8);
    }

    // земля: трещины и свечение разлома
    if (p.y < land) {
        float depth = land - p.y;
        vec3 ground = vec3(0.025, 0.018, 0.015) + fbm(vec3(p * 18.0, 0.0)) * 0.03;
        float perspective = 0.35 / (depth + 0.06);
        float n = fbm(vec3(p.x * perspective * 3.0, perspective * 3.0, 0.0));
        float crack = smoothstep(0.035, 0.0, abs(n - 0.5)) * smoothstep(t * 0.35, t * 0.35 - 0.4, length(vec2(p.x, depth)));
        float mouth = exp(-length(vec2(p.x * 1.6, depth * 5.0)) * 5.0) * smoothstep(0.3, 2.5, t);
        ground += heat(0.55) * crack * (0.8 + 0.3 * sin(t * 8.0)) + heat(0.8) * mouth;
        ground += vec3(0.5, 0.14, 0.03) * burst * exp(-abs(p.x) * 2.0) * exp(-depth * 7.0);
        color = ground;
    }

    // выброшенные камни
    for (int i = 0; i < 70; i++) {
        float f = float(i);
        float age = t - 2.2 - hash(vec3(f, 1.0, 0.0)) * 3.0;
        if (age <= 0.0) continue;
        vec2 speed = vec2((hash(vec3(f, 2.0, 0.0)) - 0.5) * 0.7, 0.25 + hash(vec3(f, 3.0, 0.0)) * 0.4);
        vec2 at = vec2(0.0, ridge(0.0)) + speed * age - vec2(0.0, 0.09 * age * age);
        vec2 back = normalize(speed - vec2(0.0, 0.18 * age));
        vec2 rel = p - at;
        float along = clamp(-dot(rel, back), 0.0, 0.05);
        float dist = length(rel + back * along);
        color += heat(0.6) * smoothstep(0.006, 0.0, dist) * step(land, p.y) * (1.0 - along * 12.0);
    }

    // белая вспышка, затем космос с новой звездой
    float flash = smoothstep(8.5, 10.0, t) * smoothstep(13.0, 10.5, t);
    float space = smoothstep(10.5, 11.0, t);
    if (space > 0.0) {
        vec2 s = vec2((uv.x - 0.5) * Aspect, uv.y - 0.5);
        vec3 sky = vec3(0.008, 0.006, 0.02) + vec3(0.12, 0.04, 0.16) * pow(fbm(vec3(s * 2.5, t * 0.03)), 3.0) * 2.0;
        vec2 cell = floor(s * 90.0);
        float star = step(0.985, hash(vec3(cell, 3.0))) * smoothstep(0.45, 0.0, length(fract(s * 90.0) - 0.5));
        sky += vec3(0.9, 0.92, 1.0) * star * (0.6 + 0.4 * sin(t * 3.0 + hash(vec3(cell, 7.0)) * 20.0));
        float dist = length(s);
        float shell = exp(-pow((dist - (t - 10.5) * 0.09 - 0.05 + (fbm(vec3(s * 9.0, t * 0.2)) - 0.5) * 0.12) * 16.0, 2.0));
        sky += heat(0.35) * shell * exp(-(t - 10.5) * 0.12);
        sky += vec3(1.0, 0.9, 0.7) * (0.004 / (dist + 0.004));
        color = mix(color, sky, space);
    }
    color = mix(color, vec3(1.0, 0.97, 0.9), flash);
    fragColor = vec4(color, 1.0);
}
