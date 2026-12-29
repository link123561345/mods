#version 150

// Небо карликовых планет. Look.x: 19 - Плутон, 20 - Харон, 21 - Хаумеа, 22 - Макемаке, 23 - Эрида; z - непогода, w - время суток
uniform float Time;
uniform vec4 Look;
uniform vec4 Fire;

in vec3 dir;
in vec2 uv;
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

vec3 stars(vec3 d, float density, float seed, float amount) {
    vec3 p = d * density, cell = floor(p), r = hash3(cell + seed);
    if (r.x > amount) return vec3(0.0);
    vec3 at = normalize(cell + 0.3 + 0.4 * hash3(cell + seed + 9.0)) * density;
    float q = length(at - p), mag = pow(r.y, 7.0), size = 0.035 + 0.05 * mag;
    vec3 tone = r.z < 0.25 ? vec3(1.0, 0.62, 0.38) : r.z < 0.6 ? vec3(1.0, 0.93, 0.82) : vec3(0.68, 0.80, 1.0);
    return tone * (0.12 + 5.0 * mag) * exp(-q * q / (size * size));
}

vec3 heaven(vec3 s) {
    vec3 st = stars(s, 42.0, 1.0, 0.18) + stars(s, 95.0, 21.0, 0.26) * 0.7;
    vec3 pole = normalize(vec3(0.42, 0.30, 0.80));
    float cloud = fbm(s * 3.5 + 4.0, 4), band = exp(-pow(dot(s, pole) * 3.4, 2.0));
    float lanes = smoothstep(0.42, 0.66, fbm(s * 6.0 + 11.0, 4)) * exp(-pow(dot(s, pole) * 7.0, 2.0));
    return pow(st, vec3(0.6)) * 0.9 + mix(vec3(0.10, 0.11, 0.17), vec3(0.24, 0.18, 0.15), cloud) * band * cloud * (1.0 - 0.8 * lanes);
}

vec3 turn(vec3 p, float a) {
    return vec3(p.x * cos(a) - p.z * sin(a), p.y, p.x * sin(a) + p.z * cos(a));
}

// маленькое далёкое Солнце
vec3 sunlight(vec3 d, vec3 at, float size) {
    float a = acos(clamp(dot(d, at), -1.0, 1.0));
    return vec3(1.0, 0.95, 0.86) * (smoothstep(size, size * 0.85, a) * 4.0 + 1.1 * exp(-a * 26.0) + 0.24 * exp(-a * 6.0));
}

// лунки с валами: по одной в клетке, соседей проверять не надо. x - дно, y - вал
vec2 pock(vec3 p, float seed) {
    vec3 c = floor(p), r = hash3(c + seed);
    float size = 0.12 + 0.20 * r.y, d = length(p - c - 0.5 - 0.30 * (hash3(c + seed + 5.0) - 0.5)) / size;
    return r.x > 0.6 ? vec2(0.0) : vec2(smoothstep(1.0, 0.6, d), exp(-pow((d - 1.0) * 6.0, 2.0)));
}

// карлики пояса Койпера: 0 - Плутон, 1 - Харон, 2 - Хаумеа, 3 - Макемаке, 4 - Эрида, 5 - их маленькие спутники
vec3 dwarf(vec3 n, vec3 sun, float kind) {
    float a = fbm(n * 2.7 + kind * 11.0, 5), b = fbm(n * 9.5 + kind * 5.0, 5), front = smoothstep(-0.05, 0.20, n.z);
    vec2 big = pock(n * 3.3 + kind * 3.0, 41.0), small = pock(n * 8.8 + kind, 48.0);
    float hole = (1.0 - 0.24 * big.x + 0.20 * big.y) * (1.0 - 0.16 * small.x + 0.16 * small.y);
    vec3 c;
    if (kind < 0.5) {
        // Плутон: светлое сердце, тёмное пятно Ктулху вдоль экватора, желтоватый север
        c = mix(vec3(0.52, 0.40, 0.31), vec3(0.80, 0.67, 0.53), a) * hole;
        c = mix(c, vec3(0.86, 0.75, 0.55), smoothstep(0.45, 0.85, n.y + 0.2 * (b - 0.5)) * 0.7);
        float belt = smoothstep(0.30, 0.10, abs(n.y + 0.20 + 0.10 * sin(n.x * 4.0)) + 0.34 * (b - 0.5) + 0.25 * (a - 0.5));
        c = mix(c, vec3(0.235, 0.115, 0.075) * (0.7 + 0.6 * b), belt * (1.0 - 0.75 * smoothstep(0.05, 0.60, n.x) * front));
        vec2 q = (n.xy - vec2(0.16, 0.02)) / 0.50 * mat2(0.96, 0.27, -0.27, 0.96) + 0.16 * vec2(a - 0.5, b - 0.5);
        float h = dot(q, q) - 1.0, heart = smoothstep(0.10, -0.10, h * h * h - q.x * q.x * q.y * q.y * q.y) * front;
        float west = smoothstep(0.10, -0.06, q.x), cell = pow(1.0 - abs(2.0 * fbm(n * 26.0, 3) - 1.0), 9.0);
        c = mix(c, mix(vec3(0.92, 0.82, 0.70) * (0.84 + 0.30 * b), vec3(0.99, 0.94, 0.84) * (1.0 - 0.10 * cell), west), heart);
        // горы из водяного льда по западному берегу
        c *= 1.0 - 0.35 * smoothstep(0.45, 0.60, b) * exp(-pow((h + 0.02) / 0.10, 2.0)) * west * front;
    } else if (kind < 1.5) {
        // Харон: серый, красная шапка Мордор и каньон поперёк всего шара
        c = mix(vec3(0.38, 0.37, 0.37), vec3(0.62, 0.60, 0.58), a) * hole;
        c = mix(c, vec3(0.52, 0.50, 0.49) * (0.9 + 0.2 * b), smoothstep(-0.02, -0.16, n.y + 0.08 * (a - 0.5)) * 0.7);
        c = mix(c, vec3(0.40, 0.215, 0.150) * (0.8 + 0.5 * b), smoothstep(0.52, 0.86, n.y + 0.22 * (b - 0.5)));
        float rift = n.y - 0.04 - 0.13 * sin(n.x * 3.0 + 0.6) - 0.34 * (fbm(n * 5.0 + 3.0, 5) - 0.5), wide = 0.020 + 0.050 * a;
        c *= 1.0 - 0.55 * exp(-pow(rift / wide, 2.0)) * (0.6 + 0.8 * b) + 0.28 * exp(-pow((rift + wide * 1.9) / 0.020, 2.0)) - 0.22 * smoothstep(0.022, 0.004, abs(fbm(n * vec3(3.0, 5.0, 3.0) + 9.0, 4) - 0.5)) * smoothstep(0.30, 0.05, abs(rift));
    } else if (kind < 2.5) {
        // Хаумеа: чистый кристаллический лёд и одно тёмно-красное пятно
        c = mix(vec3(0.72, 0.74, 0.78), vec3(0.97, 0.98, 1.0), a) * (0.90 + 0.10 * hole) * (0.92 + 0.16 * b);
        c = mix(c, vec3(0.42, 0.17, 0.12), smoothstep(0.42, 0.20, length(n - normalize(vec3(0.42, 0.10, 0.88))) + 0.12 * (b - 0.5)) * 0.85);
        c += 0.12 * pow(1.0 - abs(2.0 * fbm(n * 14.0, 3) - 1.0), 10.0);
    } else if (kind < 3.5) {
        // Макемаке: ржавый метановый лёд с тёмными тёплыми пятнами
        c = mix(vec3(0.62, 0.36, 0.25), vec3(0.93, 0.68, 0.50), a) * (0.92 + 0.08 * hole);
        c = mix(c, vec3(1.0, 0.86, 0.70), smoothstep(0.55, 0.78, b) * 0.5);
        c = mix(c, vec3(0.22, 0.12, 0.10), smoothstep(0.62, 0.74, fbm(n * 3.6 + 31.0, 4)) * 0.8);
    } else if (kind < 4.5) {
        // Эрида: белее свежего снега, трещины едва видны
        c = mix(vec3(0.84, 0.84, 0.84), vec3(1.02, 1.01, 0.98), a) * (0.95 + 0.05 * hole);
        c *= 1.0 - 0.13 * smoothstep(0.060, 0.0, abs(fbm(n * 4.6 + 60.0, 5) - 0.5)) * smoothstep(0.40, 0.65, a) + 0.10 * (b - 0.5) - 0.06 * smoothstep(0.5, 0.7, b);
    } else c = mix(vec3(0.30, 0.29, 0.29), vec3(0.60, 0.58, 0.56), a) * hole;
    return c * (0.010 + 1.25 * smoothstep(-0.04, 0.8, dot(n, sun)));
}

// тело на небе: шар или, у Хаумеа, яйцо
vec4 globe(vec3 d, vec3 at, float size, vec3 sun, float kind) {
    float a = acos(clamp(dot(d, at), -1.0, 1.0));
    if (a > size) return vec4(0.0);
    vec3 side = normalize(cross(at, vec3(0.0, 1.0, 0.001))), over = cross(side, at);
    vec2 q = vec2(dot(d, side), dot(d, over)) / sin(size);
    float z = sqrt(max(0.0, 1.0 - dot(q, q)));
    vec3 own = vec3(q, z), light = vec3(dot(sun, side), dot(sun, over), -dot(sun, at));
    return vec4(dwarf(own, light, kind), smoothstep(size, size * 0.965, a));
}

void main() {
    vec3 d = normalize(dir);
    float world = Look.x, clock = Look.w * 6.28318, storm = Look.z;
    bool pluto = world < 19.5, charon = !pluto && world < 20.5, haumea = !pluto && !charon && world < 21.5, make = world > 21.5 && world < 22.5, eris = world > 22.5;
    vec3 sun = normalize(vec3(-sin(clock), cos(clock), 0.0001));
    // Хаумеа делает оборот за четыре часа: вместе с Солнцем мимо летят и звёзды
    vec3 s = haumea ? vec3(d.x * cos(clock) + d.y * sin(clock), -d.x * sin(clock) + d.y * cos(clock), d.z) : d;
    vec3 c = heaven(s) * (eris ? 1.30 : 1.15) + sunlight(d, sun, eris ? 0.0019 : 0.0027) * (eris ? 0.52 : 0.72);
    // крест лучей у яркой точки Солнца
    vec3 e = normalize(cross(sun, vec3(0.0, 0.0, 1.0))), o = cross(e, sun); vec2 q = vec2(dot(d, e), dot(d, o)); float ahead = step(0.0, dot(d, sun));
    c += vec3(1.0, 0.95, 0.86) * (exp(-abs(q.x) * 420.0 - abs(q.y) * 34.0) + exp(-abs(q.y) * 420.0 - abs(q.x) * 34.0)) * (eris ? 0.25 : 0.40) * ahead;
    float up = d.y, day = smoothstep(-0.15, 0.25, sun.y), into = pow(max(0.0, dot(d, sun)), 3.0);
    if (pluto) {
        // голубая дымка Плутона: два десятка тонких слоёв, ярче всего у Солнца
        float lay = 0.0;
        for (int i = 0; i < 9; i++) { float h = 0.012 + 0.030 * float(i) + 0.006 * sin(float(i) * 2.3); lay += exp(-pow((up - h - 0.004 * sin(d.x * 7.0 + float(i))) / (0.0045 + 0.0011 * float(i)), 2.0)) * (0.55 - 0.045 * float(i)); }
        c += vec3(0.24, 0.44, 0.86) * (exp(-abs(up) * 9.0) * 0.55 + lay * 0.30 * exp(-max(up, 0.0) * 5.0)) * (0.10 + 0.42 * day + 0.95 * into * smoothstep(-0.35, 0.1, sun.y));
    }
    // хозяева неба
    if (pluto || charon) {
        vec3 at = normalize(pluto ? vec3(-0.36, 0.50, -0.78) : vec3(0.32, 0.52, -0.78));
        float size = pluto ? 0.090 : 0.185, a = acos(clamp(dot(d, at), -1.0, 1.0));
        vec4 g = globe(d, at, size, sun, pluto ? 1.0 : 0.0);
        c = mix(c, g.rgb * 1.2, g.a);
        // тонкий голубой ободок воздуха у Плутона виден и с Харона
        if (charon) c += vec3(0.30, 0.55, 1.0) * exp(-abs(a - size) * 260.0) * 0.55 * smoothstep(-0.6, 0.6, dot(normalize(d - at * dot(d, at)), sun) + 0.3);
        // Никта, Гидра, Кербер и Стикс кувыркаются без порядка
        for (int k = 0; k < 4; k++) {
            float t = Time * (0.010 - 0.0016 * float(k)) + float(k) * 1.7;
            vec4 m = globe(d, normalize(at + vec3(0.50 * cos(t) * (1.0 + 0.3 * float(k)), 0.12 * sin(t), 0.2 * sin(t))), k < 2 ? 0.0075 : 0.0042, sun, 5.0);
            c = mix(c, m.rgb * (0.9 + 0.5 * sin(Time * (1.1 + float(k)))), m.a);
        }
    } else if (haumea) {
        // кольцо: узкая яркая дуга от горизонта до горизонта
        vec3 axis = normalize(vec3(0.10, 0.34, -0.93)), eye = vec3(0.0, 1.0, 0.0); float along = dot(d, axis), t = -dot(eye, axis) / along;
        if (t > 0.0 && up > -0.02) {
            vec3 on = eye + d * t; float r = length(on), px = clamp(t * 0.0014 / max(0.05, abs(along)), 0.0, 0.05), b = dot(-on, sun), shade = b > 0.0 ? smoothstep(0.96, 1.03, length(on + sun * b)) : 1.0;
            float band = smoothstep(2.18 - px, 2.21, r) * smoothstep(2.36 + px, 2.33, r) * (0.62 + 0.38 * sin(r * 190.0) * (1.0 - smoothstep(0.004, 0.02, px)));
            c += vec3(0.86, 0.90, 1.0) * band * 0.50 * (0.08 + 0.92 * shade);
        }
        for (int k = 0; k < 2; k++) { float t2 = clock * (k == 0 ? 0.30 : 0.62) + 1.0 + 2.2 * float(k); vec4 m = globe(d, normalize(vec3(cos(t2), 0.75 + 0.2 * sin(t2), -0.35 - 0.3 * float(k))), k == 0 ? 0.030 : 0.016, sun, 2.0); c = mix(c, m.rgb * 1.2, m.a); }
    } else {
        // МК2 чёрный как уголь, Дисномия серая
        float t = Time * 0.004 + 0.8; vec3 at = normalize(vec3(0.40 + 0.2 * cos(t), 0.50, -0.72));
        vec4 m = globe(d, at, make ? 0.020 : 0.042, sun, 5.0); c = mix(c, m.rgb * (make ? 0.45 : 1.1), m.a);
        if (make) c += vec3(0.80, 0.34, 0.16) * exp(-abs(up) * 26.0) * (0.03 + 0.10 * day);
        else c += vec3(0.60, 0.74, 1.0) * exp(-abs(up) * 20.0) * (0.02 + 0.07 * day);
    }
    // снегопад: у Эриды на землю ложится сам воздух, у Плутона несётся азотная позёмка
    if (storm > 0.0) {
        float n = fbm(vec3(d.xz * 2.0 / max(0.25, abs(up) + 0.25) + Time * 0.02, 3.0), 4);
        c = mix(c, (pluto ? vec3(0.32, 0.42, 0.62) : vec3(0.58, 0.64, 0.74)) * (0.10 + 0.42 * day + 0.25 * into) * (0.75 + 0.5 * n), storm * 0.88 * exp(-max(up, 0.0) * 1.9));
    }
    fragColor = vec4(c + (hash(vec3(gl_FragCoord.xy, 1.0)) - 0.5) * 0.006, 1.0);
}
