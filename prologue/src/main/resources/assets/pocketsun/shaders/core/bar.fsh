#version 150

uniform float Time;
uniform float Aspect;
uniform vec2 Look;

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
    for (int i = 0; i < 4; i++) {
        v += a * noise(p);
        p *= 2.03;
        a *= 0.5;
    }
    return v;
}

// Полоса: Look.x - пройденная доля, tint.r - насколько звезда посинела.
const vec2 SIZE = vec2(260.0, 32.0);
const float LEFT = 26.0;
const float RIGHT = 234.0;

vec3 tone(float t) {
    vec3 warm = mix(vec3(0.75, 0.16, 0.02), vec3(1.0, 0.80, 0.30), t);
    vec3 white = mix(vec3(0.55, 0.50, 0.56), vec3(1.0), t);
    vec3 cold = mix(vec3(0.04, 0.18, 0.78), vec3(0.55, 0.88, 1.0), t);
    return tint.r < 0.5 ? mix(warm, white, tint.r * 2.0) : mix(white, cold, tint.r * 2.0 - 1.0);
}

float capsule(vec2 p, float r) {
    p.x -= clamp(p.x, LEFT, RIGHT);
    return length(p) - r;
}

// маленькая пиксельная планета с тенью
vec4 planet(vec2 p, float r, vec3 a, vec3 b, float seed) {
    float d = length(p);
    if (d > r) return vec4(0.0);
    vec3 c = noise(vec3(p * 0.55 + seed, Time * 0.15)) > 0.5 ? a : b;
    float lit = dot(vec2(p.x, p.y) / r, vec2(-0.75, 0.55));
    return vec4(c * (lit > 0.25 ? 1.15 : lit > -0.35 ? 0.85 : 0.45), 1.0);
}

void main() {
    vec2 px = (floor(uv * SIZE * 2.0) + 0.5) / 2.0;
    vec2 p = vec2(px.x, px.y - SIZE.y * 0.5);
    float sun = mix(LEFT, RIGHT, Look.x);
    vec4 result = vec4(0.0);
    float d = capsule(p, 6.0);

    // свечение вокруг рамки
    float aura = exp(-max(0.0, d) * 0.55) * step(0.0, d);
    float filled = smoothstep(sun + 4.0, sun - 14.0, p.x);
    result = vec4(mix(vec3(0.34, 0.20, 0.72), tone(0.55), filled), aura * (0.28 + 0.30 * filled));

    if (d < 0.0) {
        // космос внутри
        float cloud = fbm(vec3(p * 0.055 + vec2(-Time * 0.03, 0.0), Time * 0.03));
        vec3 c = mix(vec3(0.020, 0.012, 0.060), vec3(0.26, 0.09, 0.42), smoothstep(0.42, 0.72, cloud));
        c += vec3(0.02, 0.10, 0.22) * smoothstep(0.50, 0.75, fbm(vec3(p * 0.08 + 9.0, 3.0)));
        float star = hash(vec3(floor(px * 1.0), 5.0));
        c += step(0.965, star) * (0.35 + 0.65 * abs(sin(Time * 1.3 + star * 900.0))) * vec3(0.85, 0.9, 1.0);
        // раскалённый след
        if (p.x < sun) {
            float back = (sun - p.x) / max(1.0, sun - LEFT + 6.0);
            float flow = fbm(vec3(p.x * 0.09 + Time * 1.1, p.y * 0.32, Time * 0.5));
            float core = 1.0 - abs(p.y) / 6.0;
            float power = clamp(core * 0.75 + (flow - 0.5) * 1.5 + 0.30 - back * 0.45, 0.0, 1.0);
            c = mix(c, tone(floor(power * 5.0) / 4.0), smoothstep(0.08, 0.32, power));
        }
        c *= p.y > 3.6 ? 1.25 : p.y < -3.8 ? 0.7 : 1.0;
        result = vec4(c, 1.0);
    }
    // металлическая рамка в два пикселя
    if (d >= 0.0 && d < 1.9) {
        vec3 c = d < 0.7 ? vec3(0.055, 0.045, 0.11) : p.y > 0.0 ? vec3(0.56, 0.55, 0.74) : vec3(0.25, 0.23, 0.40);
        float shine = exp(-pow((p.x - mod(Time * 42.0, 420.0) + 60.0 + p.y) * 0.11, 2.0));
        result = vec4(c + shine * 0.45 * step(0.7, d), 1.0);
    }

    // планеты на границах этапов: звезда их сжигает
    for (int i = 1; i < 4; i++) {
        float x = mix(LEFT, RIGHT, float(i) * 0.25);
        vec2 q = p - vec2(x, 0.0);
        float gone = sun - x;
        vec3 a = i == 1 ? vec3(0.66, 0.60, 0.56) : i == 2 ? vec3(0.95, 0.72, 0.36) : vec3(0.86, 0.36, 0.18);
        vec3 b = i == 1 ? vec3(0.42, 0.38, 0.37) : i == 2 ? vec3(0.74, 0.48, 0.22) : vec3(0.58, 0.20, 0.12);
        if (gone < 0.0) {
            vec4 c = planet(q, 4.6, a, b, float(i) * 7.0);
            if (length(q) > 4.6 && length(q) < 5.6) c = vec4(0.02, 0.01, 0.05, 1.0);
            result = mix(result, vec4(c.rgb, 1.0), c.a);
        } else {
            // осколки
            for (int k = 0; k < 6; k++) {
                float a1 = float(k) * 1.047 + float(i);
                vec2 at = vec2(cos(a1), sin(a1) * 0.8) * min(5.0, 1.5 + gone * 0.4);
                if (max(abs(q.x - at.x), abs(q.y - at.y)) < 0.8) result = vec4(mix(b * 0.6, tone(0.9), exp(-gone * 0.12)), 1.0);
            }
        }
    }
    // Земля ждёт в конце
    vec2 e = p - vec2(RIGHT + 9.0, 0.0);
    vec4 earth = planet(e, 8.0, vec3(0.16, 0.44, 0.92), vec3(0.24, 0.66, 0.26), 31.0);
    float dread = smoothstep(0.75, 1.0, Look.x);
    earth.rgb = mix(earth.rgb, tone(0.45) * 0.9, dread * (0.45 + 0.35 * sin(Time * 6.0)) * step(0.5, noise(vec3(e * 0.6, 2.0)) + dread * 0.3));
    if (earth.a > 0.0) result = earth;
    else if (length(e) < 9.2) result = vec4(mix(vec3(0.35, 0.66, 1.0), tone(0.8), dread), 0.75);
    fragColor = result;
}
