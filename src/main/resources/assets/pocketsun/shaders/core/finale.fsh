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

    float land = floor(ridge((floor(p.x / 0.045) + 0.5) * 0.045) / 0.045) * 0.045;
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

    // земля з блоків; після вибуху хвиля перетворює їх на попіл
    const float B = 0.045;
    vec2 cell = floor(p / B);
    vec2 px = floor(fract(p / B) * 8.0);
    float top = floor(ridge((cell.x + 0.5) * B) / B);
    if (cell.y < top) {
        float depth = top - 1.0 - cell.y;
        float grain = hash(vec3(cell * 13.0 + px, 1.0));
        vec3 block = depth < 0.5 ? vec3(0.27, 0.52, 0.17) : depth < 3.5 ? vec3(0.42, 0.29, 0.18) : vec3(0.40, 0.40, 0.42);
        if (depth < 0.5 && px.y < 5.0 + floor(hash(vec3(cell.x, px.x, 2.0)) * 2.0)) block = vec3(0.42, 0.29, 0.18);
        float ashFront = (t - 3.0) * 0.32 - hash(vec3(cell, 4.0)) * 0.18;
        float ash = step(length(vec2((cell.x + 0.5) * B, depth * B)), ashFront);
        if (ash > 0.5) {
            block = vec3(0.17, 0.16, 0.165) + hash(vec3(cell, 5.0)) * 0.07;
            float ember = step(0.93, hash(vec3(cell * 8.0 + px, 6.0)));
            block += heat(0.5) * ember * (0.5 + 0.5 * sin(t * 5.0 + grain * 30.0)) * exp(-depth * 0.25);
        }
        block *= 0.82 + 0.3 * grain;
        float edge = step(px.x, 0.5) + step(px.y, 0.5);
        block *= 1.0 - 0.25 * min(edge, 1.0);
        float lit = smoothstep(2.0, 5.0, t) * exp(-abs(p.x) * 1.8) * exp(-depth * 0.35);
        color = block * (0.55 + 0.45 * smoothstep(8.0, 1.0, t)) + vec3(0.6, 0.22, 0.05) * lit * (0.35 + 0.65 * block.r);
        if (depth < 0.5) color += heat(0.75) * exp(-length(vec2(p.x * 3.0, 0.0))) * smoothstep(0.5, 2.5, t) * 0.25 * (1.0 - ash);
    }

    // виброшені блоки
    for (int i = 0; i < 60; i++) {
        float n = float(i);
        float age = t - 2.2 - hash(vec3(n, 1.0, 0.0)) * 3.0;
        if (age <= 0.0) continue;
        vec2 speed = vec2((hash(vec3(n, 2.0, 0.0)) - 0.5) * 0.7, 0.25 + hash(vec3(n, 3.0, 0.0)) * 0.4);
        vec2 at = vec2(0.0, ridge(0.0)) + speed * age - vec2(0.0, 0.09 * age * age);
        float spin = age * (hash(vec3(n, 8.0, 0.0)) - 0.5) * 8.0;
        vec2 rel = mat2(cos(spin), -sin(spin), sin(spin), cos(spin)) * (p - at);
        float size = 0.006 + 0.008 * hash(vec3(n, 9.0, 0.0));
        if (max(abs(rel.x), abs(rel.y)) < size && p.y > land) {
            vec3 stone = age < 1.0 ? vec3(0.42, 0.29, 0.18) : vec3(0.2, 0.19, 0.19);
            color = stone * (rel.y > 0.0 ? 1.2 : 0.8) + heat(0.5) * exp(-age * 0.9);
        }
    }

    color = mix(color, vec3(1.0, 0.97, 0.9), smoothstep(8.5, 10.5, t));
    fragColor = vec4(color, 1.0);
}
