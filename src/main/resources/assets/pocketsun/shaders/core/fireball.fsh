#version 150

uniform float Time;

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

void main() {
    vec3 n = normalize(tint.rgb * 2.0 - 1.0);
    float warp = fbm(n * 3.0 + Time * 0.4);
    float cells = fbm(n * 7.0 + warp * 2.0 - vec3(0.0, Time * 1.2, 0.0));
    float t = clamp((cells - 0.25) * 1.8, 0.0, 1.0);
    fragColor = vec4(heat(0.2 + t * 0.85), tint.a * 0.97);
}
