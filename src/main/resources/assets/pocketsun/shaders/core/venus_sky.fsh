#version 150

// Небо Венеры: два слоя облаков летят над головой, солнце - только светлое пятно, на горизонте всё тонет в рыжей дымке
uniform float Time;
// x - свет дня, y - насколько потемнело от грозы, z - вспышка, w - ураган
uniform vec4 Look;
// направление на вулкан и сила извержения
uniform vec4 Fire;

in vec3 dir;
in vec2 uv;
in vec4 tint;

out vec4 fragColor;

float hash(vec2 p) {
    vec3 q = fract(vec3(p.xyx) * 0.1031);
    q += dot(q, q.yzx + 33.33);
    return fract((q.x + q.y) * q.z);
}

float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1, 0)), f.x), mix(hash(i + vec2(0, 1)), hash(i + vec2(1, 1)), f.x), f.y);
}

float fbm(vec2 p, int octaves) {
    float v = 0.0, a = 0.5, sum = 0.0;
    for (int i = 0; i < octaves; i++) {
        v += a * noise(p);
        sum += a;
        p = mat2(1.6, 1.2, -1.2, 1.6) * p + 11.3;
        a *= 0.52;
    }
    return v / sum;
}

void main() {
    vec3 d = normalize(dir), horizon = tint.rgb;
    float up = d.y, wind = Time * 0.045 * (1.0 + 2.2 * Look.w);
    vec2 p = d.xz / (max(up, 0.0) + 0.16);
    // верхний слой светлее и медленнее, нижний рвётся клочьями
    vec2 warp = vec2(fbm(p * 0.7 + wind * 0.5, 4), fbm(p * 0.7 - 7.0 + wind * 0.4, 4)) - 0.5;
    float high = fbm(p * vec2(0.34, 0.62) + vec2(wind * 0.45, 3.0) + warp * 0.9, 5), low = fbm(p * vec2(0.75, 1.15) + vec2(wind, -2.0) + warp * 1.7, 6);
    vec3 sun = normalize(vec3(0.32, 0.72, 0.26));
    float spot = pow(max(0.0, dot(d, sun)), 5.0);
    vec3 c = mix(vec3(0.62, 0.38, 0.17), vec3(0.98, 0.80, 0.50), smoothstep(0.28, 0.72, high)) * (0.72 + 0.55 * spot);
    float torn = smoothstep(0.46, 0.70, low), rim = smoothstep(0.40, 0.50, low) - smoothstep(0.50, 0.62, low);
    c = mix(c, mix(vec3(0.42, 0.24, 0.10), vec3(0.66, 0.42, 0.20), high), torn * 0.75);
    c += vec3(1.0, 0.78, 0.46) * rim * 0.10 * (0.4 + spot);
    // облака перенимают оттенок дымки: над плато они желтее, над разломом багровые, в горах почти серые
    vec3 hue = horizon / max(0.12, dot(horizon, vec3(0.30, 0.59, 0.11)));
    float grey = dot(c, vec3(0.30, 0.59, 0.11)), warm = 0.42 + 0.58 * smoothstep(0.10, 0.62, dot(horizon, vec3(0.30, 0.59, 0.11)));
    c = mix(c, grey * hue * warm * 1.14, 0.72);
    c *= Look.x;
    // гроза: тучи свинцовеют и подсвечиваются изнутри
    c = mix(c, c * vec3(0.40, 0.38, 0.42), Look.y * (0.55 + 0.45 * torn));
    vec2 cell = vec2(floor(Time * 2.3), 5.0);
    vec2 at = (vec2(hash(cell), hash(cell + 3.0)) - 0.5) * 7.0;
    float spark = Look.z * exp(-dot(p - at, p - at) * 0.9) + Look.z * 0.18 + Look.y * step(0.78, hash(cell + 9.0)) * exp(-dot(p - at, p - at) * 1.6) * (0.5 + 0.5 * sin(Time * 47.0)) * 0.55;
    c += vec3(0.80, 0.78, 1.0) * spark * (0.45 + 0.9 * low);
    // столб пепла и зарево
    if (Fire.w > 0.001) {
        vec2 f = normalize(Fire.xz + 0.0001), q = normalize(d.xz + 0.0001);
        float ang = q.x * f.y - q.y * f.x, front = step(0.0, dot(q, f)), rise = up - Fire.y;
        float wide = 0.045 + 0.30 * max(0.0, rise) + 0.05 * (fbm(vec2(ang * 9.0, rise * 7.0 - Time * 0.35), 4) - 0.5) * 2.0;
        float ash = front * smoothstep(wide, wide * 0.45, abs(ang)) * smoothstep(-0.02, 0.05, rise) * smoothstep(0.95, 0.30, rise);
        float puff = fbm(vec2(ang * 16.0, rise * 12.0 - Time * 0.5), 5);
        vec3 smoke = mix(vec3(0.10, 0.075, 0.065), vec3(0.34, 0.24, 0.18), puff) + vec3(1.0, 0.34, 0.08) * exp(-max(0.0, rise) * 7.0) * (0.35 + 0.65 * puff);
        c = mix(c, smoke, ash * 0.92 * Fire.w);
        c += vec3(1.0, 0.42, 0.12) * front * exp(-ang * ang * 7.0 - max(0.0, rise) * 4.5) * 0.55 * Fire.w * (0.85 + 0.15 * sin(Time * 9.0));
        c += vec3(1.0, 0.62, 0.22) * front * exp(-ang * ang * 900.0) * exp(-abs(rise - 0.02) * 26.0) * 1.5 * Fire.w;
    }
    c = mix(horizon, c, smoothstep(0.015, 0.34, up));
    c += (hash(gl_FragCoord.xy) - 0.5) * 0.012;
    fragColor = vec4(c, 1.0);
}
