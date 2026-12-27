#version 150

uniform float Time;
uniform float Blue;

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
    vec3 warm = mix(vec3(0.35, 0.02, 0.0), vec3(1.0, 0.32, 0.02), smoothstep(0.0, 0.45, t));
    warm = mix(warm, vec3(1.0, 0.78, 0.2), smoothstep(0.4, 0.75, t));
    warm = mix(warm, vec3(1.0, 0.98, 0.9), smoothstep(0.72, 1.0, t));
    vec3 white = mix(vec3(0.42, 0.36, 0.38), vec3(1.0, 0.97, 0.95), smoothstep(0.0, 0.7, t));
    vec3 cold = mix(vec3(0.01, 0.05, 0.38), vec3(0.06, 0.32, 1.0), smoothstep(0.0, 0.45, t));
    cold = mix(cold, vec3(0.42, 0.76, 1.0), smoothstep(0.4, 0.75, t));
    cold = mix(cold, vec3(0.94, 0.98, 1.0), smoothstep(0.75, 1.0, t));
    // как у настоящих звёзд: оранжевый - белый - голубой
    return Blue < 0.5 ? mix(warm, white, Blue * 2.0) : mix(white, cold, Blue * 2.0 - 1.0);
}

void main() {
    vec3 n = normalize(tint.rgb * 2.0 - 1.0);
    float warp = fbm(n * 2.5 + Time * 0.25);
    float cells = fbm(n * 6.0 + warp * 2.2 - vec3(0.0, Time * 0.7, 0.0));
    // грануляция и тёмные пятна
    float grain = 1.0 - abs(2.0 * fbm(n * 17.0 + warp + Time * 0.5) - 1.0);
    float spots = smoothstep(0.30, 0.42, fbm(n * 3.0 - Time * 0.08));
    float t = clamp((cells - 0.22) * 1.5 + grain * 0.28, 0.0, 1.0) * (0.45 + 0.55 * spots);
    fragColor = vec4(heat(0.22 + t * 0.85), tint.a);
}
