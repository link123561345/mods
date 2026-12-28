#version 150

// Пыль между игроком и далью. Haze: x - дальность прорисовки, y - буря, z - открытое небо, w - шаги по лучу
uniform sampler2D DepthSampler;
uniform mat4 InvMat;
uniform vec3 Cam;
uniform vec3 SunDir;
uniform float Time;
uniform vec4 Haze;

in vec2 uv;
in vec4 tint;

out vec4 fragColor;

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

vec3 unproject(float z) {
    vec4 p = InvMat * vec4(uv * 2.0 - 1.0, z * 2.0 - 1.0, 1.0);
    return p.xyz / p.w;
}

void main() {
    float z = texture(DepthSampler, uv).r;
    bool sky = z >= 0.99999;
    vec3 pos = unproject(sky ? 0.9999 : z), dir = normalize(pos);
    float far = Haze.x, storm = Haze.y, open = Haze.z;
    // как и край прорисовки, считаем по цилиндру
    float dist = sky ? far * 1.05 : max(length(pos.xz), abs(pos.y));
    float d = dist / far;

    // общая дымка: рядом чисто, к краю непрозрачно
    float veil = 1.0 - exp(-pow(d * 1.75, 2.6));
    veil = max(veil, smoothstep(0.80, 0.99, d));

    // полосы пыли, которые несёт ветер у самой земли
    float wisps = 0.0;
    int steps = int(Haze.w);
    if (steps > 0 && open > 0.02) {
        float reach = min(dist, 72.0), jitter = hash(vec3(gl_FragCoord.xy, fract(Time) * 61.0));
        vec3 wind = vec3(Time * 2.6, 0.0, Time * 1.1);
        for (int i = 0; i < steps; i++) {
            float t = reach * (float(i) + jitter) / float(steps);
            vec3 p = Cam + dir * t;
            float n = noise((p - wind) * vec3(0.055, 0.16, 0.085)) * 0.65 + noise((p - wind * 1.7) * vec3(0.16, 0.34, 0.21)) * 0.35;
            wisps += smoothstep(0.50, 0.86, n) * smoothstep(2.0, 16.0, t) * exp(-max(p.y - Cam.y + 1.0, 0.0) * 0.16);
        }
        wisps *= reach / 72.0 / float(steps) * (1.5 + 2.5 * storm);
    }

    float amount = veil;
    if (sky) {
        // небо закрыто только у горизонта, поэтому край земли растворяется без шва
        amount = exp(-max(dir.y, 0.0) * 11.0) * 0.96;
    }
    // под крышей и в пещере пыли нет, но край прорисовки всё равно спрятан
    amount = mix(sky ? 0.0 : smoothstep(0.80, 0.99, d), amount, open);
    amount = 1.0 - (1.0 - amount) * (1.0 - clamp(wisps * open, 0.0, 0.75));

    // к солнцу пыль светлее; вечером она вокруг него голубая, как на настоящем Марсе
    float toSun = max(dot(dir, SunDir), 0.0), day = clamp(SunDir.y * 3.0 + 0.35, 0.0, 1.0), dusk = exp(-SunDir.y * SunDir.y * 26.0);
    vec3 col = tint.rgb;
    col += vec3(0.20, 0.13, 0.07) * pow(toSun, 5.0) * day * open;
    col += vec3(-0.02, 0.05, 0.12) * pow(toSun, 9.0) * dusk * open;
    col *= 1.0 + 0.06 * (noise(vec3(dir.xz * 7.0, Time * 0.05)) - 0.5) * open;
    // зерно против полос на градиенте
    col += (hash(vec3(gl_FragCoord.xy, 1.0)) - 0.5) / 255.0;
    if (amount < 0.003) discard;
    fragColor = vec4(col, amount);
}
