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
    float t = Time;
    float blue = tint.r;
    float r = length(uv);
    vec2 d = uv / max(r, 0.001);
    float rays = fbm(vec3(d * 3.5, r * 3.0 - t * 1.6));
    float core = smoothstep(0.5, 0.42, r);
    float surface = fbm(vec3(uv * 5.0, t * 0.9));
    vec3 warm = mix(vec3(1.0, 0.45, 0.02), vec3(1.0, 0.93, 0.5), smoothstep(0.3, 0.7, surface));
    vec3 cold = mix(vec3(0.05, 0.3, 1.0), vec3(0.75, 0.95, 1.0), smoothstep(0.3, 0.7, surface));
    vec3 white = mix(vec3(0.86, 0.82, 0.84), vec3(1.0), smoothstep(0.3, 0.7, surface));
    vec3 color = blue < 0.5 ? mix(warm, white, blue * 2.0) : mix(white, cold, blue * 2.0 - 1.0);
    float glow = pow(max(0.0, 1.0 - r), 1.5) * (0.4 + 1.8 * rays);
    float alpha = clamp(core + glow, 0.0, 1.0) * smoothstep(1.0, 0.8, r);
    vec3 halo = mix(vec3(1.0, 0.5, 0.08), vec3(0.2, 0.55, 1.0), blue);
    fragColor = vec4(mix(halo, color, core), alpha);
}
