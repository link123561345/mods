#version 150

// Камень в поясе. Sun - откуда свет в осях камеры, w - сколько света от соседней планеты. Tone - цвет, w: 0 камень, 1 железо, 2 лёд. Fade - расстояние, на котором он пропадает
uniform vec4 Sun;
uniform vec4 Tone;
uniform vec4 Glow;
uniform float Fade;
uniform mat4 ModelViewMat;

in vec3 spot;
in vec3 eye;
in vec3 up;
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

float relief(vec3 p) {
    return fbm(p * 5.0, 5) + 0.35 * noise(p * 34.0);
}

void main() {
    vec3 n0 = normalize(up), v = normalize(-eye);
    // мелкие неровности: наклон нормали по шуму в осях самого камня
    float e = 0.012, h = relief(spot), far = length(eye);
    vec3 g = vec3(relief(spot + vec3(e, 0, 0)) - h, relief(spot + vec3(0, e, 0)) - h, relief(spot + vec3(0, 0, e)) - h) / e;
    vec3 n = normalize(n0 - (mat3(ModelViewMat) * g / max(0.001, length(mat3(ModelViewMat) * vec3(1.0, 0.0, 0.0)))) * (Tone.w > 0.5 && Tone.w < 1.5 ? 0.05 : 0.095));
    vec3 l = normalize(Sun.xyz);
    float lit = max(0.0, dot(n, l)) * smoothstep(-0.10, 0.12, dot(n0, l)), grain = fbm(spot * 11.0 + 7.0, 4), dust = smoothstep(0.35, 0.75, fbm(spot * 2.3 + 3.0, 4));
    vec3 base = Tone.rgb * (0.55 + 0.80 * grain) * mix(vec3(1.0), vec3(1.10, 0.98, 0.86), dust);
    vec3 c = base * (lit * 1.75 * tint.r + 0.018);
    float rim = pow(1.0 - max(0.0, dot(n, v)), 3.0);
    if (Tone.w > 1.5) {
        // лёд просвечивает и искрится
        c = mix(vec3(0.62, 0.74, 0.86), vec3(1.0), grain) * (lit * 1.35 * tint.r + 0.05 + 0.24 * pow(max(0.0, dot(v, -l)), 3.0));
        c += vec3(1.0) * pow(max(0.0, dot(reflect(-l, n), v)), 60.0) * 1.3 + vec3(0.6, 0.8, 1.0) * rim * 0.12;
    } else if (Tone.w > 0.5) c += vec3(0.95, 0.96, 1.0) * pow(max(0.0, dot(reflect(-l, n), v)), 16.0 + 30.0 * grain) * (0.5 + 0.7 * grain) * step(0.0, dot(n0, l));
    c += Glow.rgb * Glow.w * (0.25 + 0.75 * rim) * max(0.0, 0.5 + 0.5 * dot(n, normalize(vec3(-0.3, 0.2, -1.0))));
    c = c / (0.88 + 0.38 * c);
    fragColor = vec4(c, smoothstep(Fade, Fade * 0.72, far));
}
