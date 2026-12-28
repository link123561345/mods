#version 150

// Пыль между игроком и далью. Haze: x - дальность прорисовки, y - буря, z - открытое небо, w - шаги по лучу
uniform sampler2D DepthSampler;
uniform mat4 InvMat;
uniform vec3 Cam;
uniform vec3 SunDir;
uniform float Time;
uniform vec4 Haze;
// x - ледяной туман, y - сила ветра у земли, z - насколько воздух уже чистый и влажный, w - вспышка разряда
uniform vec4 Air;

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
    float veil = 1.0 - exp(-pow(d * (1.75 + 2.8 * Air.x), 2.6 - 0.9 * Air.x));
    // над ожившей планетой пыли нет, остаётся лёгкая синева вдали
    veil = mix(veil, 1.0 - exp(-pow(d * (1.25 + 3.0 * Air.x), 3.4)), Air.z);
    veil = max(veil, smoothstep(0.80, 0.99, d));

    // клубы пыли: луч проходит через объём, каждый клуб освещён солнцем и затеняет то, что за ним
    float cover = 0.0, lit = 0.0;
    int steps = int(Haze.w);
    float fog = Air.x, gust = 0.55 + 0.45 * sin(Time * 0.11) * sin(Time * 0.047 + 2.0);
    if (steps > 0 && open > 0.02 && Air.z < 0.98) {
        float reach = min(dist, 84.0);
        // шахматный сдвиг даёт гораздо меньше зерна, чем случайный
        float jitter = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
        vec3 wind = vec3(Time * 3.1, 0.0, Time * 1.3);
        float clear = 1.0;
        for (int i = 0; i < steps; i++) {
            float k = (float(i) + jitter) / float(steps), t = reach * k * k + 1.5;
            if (t > dist) break;
            vec3 p = Cam + dir * t, q = p * vec3(0.045, 0.13, 0.065) - wind * vec3(0.045, 0.0, 0.065);
            // искажённый шум закручивает клубы
            float w = noise(q * 0.7 + 3.0);
            float n = noise(q + w * 1.6) * 0.60 + noise(q * 2.7 - wind * 0.05 + w) * 0.28 + noise(q * 6.1) * 0.12;
            float height = p.y - Cam.y + 1.6;
            float body = smoothstep(0.50 - 0.16 * storm - 0.10 * fog, 0.82, n) * exp(-max(height, 0.0) * mix(0.17, 0.05, max(storm, fog)));
            float dens = body * smoothstep(1.0, 11.0, t) * (0.030 * gust + 0.10 * storm + 0.055 * fog) * (reach * 2.0 * k / float(steps));
            // свет: насколько клуб редеет в сторону солнца
            float shade = clamp(0.62 + (n - noise(q + w * 1.6 + SunDir * vec3(0.10, 0.22, 0.10))) * 1.9, 0.25, 1.25);
            float a = 1.0 - exp(-dens);
            lit += clear * a * shade;
            cover += clear * a;
            clear *= 1.0 - a;
        }
        lit = cover > 0.001 ? lit / cover : 0.8;
        cover *= 1.0 - Air.z;
    }

    // струйки песка бегут по самой земле, вытянутые по ветру
    float sand = 0.0;
    if (!sky && open > 0.3 && dist < 60.0) {
        vec3 at = Cam + pos;
        vec2 along = vec2(at.x * 0.92 + at.z * 0.39, at.z * 0.92 - at.x * 0.39);
        float snake = noise(vec3(along.x * 0.16 - Time * 2.1, along.y * 1.5 + sin(along.x * 0.25 - Time * 0.9) * 0.9, 1.0)) * 0.65 + noise(vec3(along.x * 0.5 - Time * 4.0, along.y * 4.2, 4.0)) * 0.35;
        // только на горизонтальной поверхности
        vec3 flatn = normalize(cross(dFdx(pos), dFdy(pos)));
        sand = smoothstep(0.60, 0.84, snake) * smoothstep(0.75, 0.95, abs(flatn.y)) * smoothstep(60.0, 25.0, dist) * smoothstep(2.0, 6.0, dist) * (0.20 * gust * Air.y + 0.45 * storm) * (1.0 - Air.z);
    }

    float amount = veil;
    if (sky) {
        // небо закрыто только у горизонта, поэтому край земли растворяется без шва
        amount = exp(-max(dir.y, 0.0) * 11.0) * 0.96;
    }
    // под крышей и в пещере пыли нет, но край прорисовки всё равно спрятан
    amount = mix(sky ? 0.0 : smoothstep(0.80, 0.99, d), amount, open);
    amount = 1.0 - (1.0 - amount) * (1.0 - clamp(cover, 0.0, 0.92) * open) * (1.0 - sand);

    // к солнцу пыль светлее; вечером она вокруг него голубая, как на настоящем Марсе
    float toSun = max(dot(dir, SunDir), 0.0), day = clamp(SunDir.y * 3.0 + 0.35, 0.0, 1.0), dusk = exp(-SunDir.y * SunDir.y * 26.0);
    vec3 col = tint.rgb;
    col += vec3(0.20, 0.13, 0.07) * pow(toSun, 5.0) * day * open;
    col += mix(vec3(-0.02, 0.05, 0.12), vec3(0.22, 0.10, -0.02), Air.z) * pow(toSun, 9.0) * dusk * open;
    // освещённые клубы и холодный туман
    float share = cover * open / max(0.02, amount);
    col *= mix(1.0, 0.72 + 0.42 * lit, clamp(share, 0.0, 1.0));
    col = mix(col, col * vec3(1.18, 1.10, 0.98), sand / max(0.02, amount) * 0.8);
    float bright = dot(col, vec3(0.35, 0.45, 0.20));
    col = mix(col, vec3(0.88, 0.95, 1.04) * (bright * 1.32 + 0.03), Air.x * 0.95);
    col += vec3(0.55, 0.60, 0.80) * Air.w * open;
    col *= 1.0 + 0.06 * (noise(vec3(dir.xz * 7.0, Time * 0.05)) - 0.5) * open;
    // зерно против полос на градиенте
    col += (hash(vec3(gl_FragCoord.xy, 1.0)) - 0.5) / 255.0;
    if (amount < 0.003) discard;
    fragColor = vec4(col, amount);
}
