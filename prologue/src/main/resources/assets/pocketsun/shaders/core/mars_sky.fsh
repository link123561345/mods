#version 150

// Look.x - время суток, Look.y - сила бури, tint - цвет тумана у горизонта
uniform float Time;
uniform vec2 Look;
// редкая погода: x - сияние, y - метеорный дождь, z - холодные облака, w - вспышка разряда
uniform vec4 Air;
// угол и наклон Фобоса, угол и наклон Деймоса
uniform vec4 Moons;

// терраформирование: голубизна, облака, дождь, число наведённых зеркал
uniform vec4 Terra;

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

vec3 starTone(float h) {
    return h < 0.25 ? vec3(1.0, 0.62, 0.38) : h < 0.6 ? vec3(1.0, 0.93, 0.82) : vec3(0.68, 0.80, 1.0);
}

// ---------- звёздное небо ----------
vec3 starLayer(vec3 dir, float density, float seed, float amount) {
    vec3 p = dir * density;
    vec3 cell = floor(p);
    vec3 r = hash3(cell + seed);
    if (r.x > amount) return vec3(0.0);
    vec3 at = normalize(cell + 0.3 + 0.4 * hash3(cell + seed + 9.0)) * density;
    float d = length(at - p);
    float mag = pow(r.y, 7.0);
    float size = 0.035 + 0.05 * mag;
    return starTone(r.z) * (0.10 + 5.0 * mag) * exp(-d * d / (size * size));
}


// Координаты на касательной плоскости, в долях размера светила
vec2 local(vec3 d, vec3 at, float size, float spin) {
    vec3 side = normalize(cross(at, vec3(0.0, 0.0, 1.0))), up = cross(side, at);
    vec2 p = vec2(dot(d, side), dot(d, up)) / max(0.2, dot(d, at)) / size;
    return mat2(cos(spin), -sin(spin), sin(spin), cos(spin)) * p;
}

// Кратер: тёмная чаша со светлым краем; добавляет наклон поверхности
void crater(vec2 p, vec2 at, float r, inout vec2 slope, inout float shade) {
    vec2 q = p - at;
    float x = length(q) / r;
    if (x > 1.35) return;
    slope += q / r * (x < 1.0 ? 1.1 * x : -1.4 * (1.35 - x));
    shade *= x < 0.85 ? 0.80 : 1.06;
}

// Спутник: вытянутая неровная глыба, освещённая солнцем. big - Фобос с кратером Стикни и бороздами
vec4 satellite(vec3 d, vec3 at, float size, vec3 sun, bool big) {
    if (dot(d, at) < 0.9) return vec4(0.0);
    vec2 p = local(d, at, size, big ? 0.35 : -0.5);
    if (dot(p, p) > 2.2) return vec4(0.0);
    // Фобос 27 на 22 км, Деймос 15 на 12
    p.y *= big ? 1.24 : 1.27;
    float a = atan(p.y, p.x);
    float shape = big ? 0.96 + 0.045 * sin(a * 2.0 + 0.6) + 0.040 * sin(a * 3.0 + 2.1) + 0.022 * sin(a * 5.0 + 0.4) + 0.012 * sin(a * 9.0)
                      : 0.95 + 0.050 * sin(a * 2.0 + 2.4) + 0.045 * sin(a * 3.0 + 0.2) + 0.012 * sin(a * 5.0 + 1.0);
    if (big) shape -= 0.13 * exp(-pow((a - 0.22) * 2.7, 2.0));
    else shape -= 0.07 * exp(-pow((a + 1.75) * 1.6, 2.0));
    float r = length(p) / shape;
    if (r > 1.0) return vec4(0.0);
    vec2 slope = vec2(0.0);
    float shade = 0.82 + 0.30 * fbm(vec3(p * 2.6, big ? 3.0 : 9.0), 4);
    if (big) {
        crater(p, vec2(0.66, 0.14), 0.40, slope, shade);
        crater(p, vec2(-0.30, 0.42), 0.17, slope, shade);
        crater(p, vec2(-0.55, -0.12), 0.20, slope, shade);
        crater(p, vec2(0.05, -0.50), 0.15, slope, shade);
        crater(p, vec2(-0.12, 0.02), 0.11, slope, shade);
        crater(p, vec2(0.20, 0.52), 0.12, slope, shade);
        crater(p, vec2(-0.34, -0.55), 0.10, slope, shade);
        crater(p, vec2(-0.76, 0.24), 0.11, slope, shade);
        crater(p, vec2(0.36, -0.36), 0.09, slope, shade);
        // борозды, расходящиеся от Стикни
        float g = sin((p.y * 1.0 + p.x * 0.16 + 0.05 * sin(p.x * 5.0)) * 34.0);
        shade *= 1.0 - 0.13 * smoothstep(0.55, 0.95, g) * smoothstep(0.45, -0.1, p.x);
    } else {
        // Деймос гладкий: кратеры засыпаны пылью
        crater(p, vec2(-0.30, 0.22), 0.16, slope, shade);
        crater(p, vec2(0.34, -0.20), 0.13, slope, shade);
        crater(p, vec2(0.10, 0.44), 0.09, slope, shade);
        slope *= 0.45;
        shade = mix(shade, 1.0, 0.4);
    }
    vec3 side = normalize(cross(at, vec3(0.0, 0.0, 1.0))), up = cross(side, at);
    float spin = big ? 0.35 : -0.5;
    vec2 q = (p / max(0.001, length(p)) * r * step(0.001, length(p))) - slope * 0.42;
    q = vec2(cos(spin) * q.x - sin(spin) * q.y, sin(spin) * q.x + cos(spin) * q.y);
    vec3 n = normalize(side * q.x + up * q.y - at * sqrt(max(0.02, 1.0 - r * r)));
    float lit = max(0.0, dot(n, sun));
    vec3 tone = big ? vec3(0.50, 0.43, 0.39) : vec3(0.60, 0.53, 0.46);
    return vec4(tone * shade * (0.07 + 1.35 * lit), smoothstep(1.0, 0.955, r));
}

// Полярное сияние: складчатые занавеси. У Марса нет общего магнитного поля, поэтому они стоят пятнами
vec3 aurora(vec3 d) {
    vec3 sum = vec3(0.0);
    float shift = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
    for (int i = 0; i < 22; i++) {
        float k = (float(i) + shift) / 22.0, up = 0.62 + k * 0.62;
        vec2 p = d.xz / (d.y + 0.22) * up * 1.25;
        vec2 q = p + 0.55 * vec2(noise(vec3(p * 0.8, Time * 0.02)), noise(vec3(p * 0.8 + 9.0, Time * 0.02)));
        // лента там, где плавное поле проходит через середину
        float field = noise(vec3(q * 0.75 + 3.0, Time * 0.015)) - 0.5;
        float ribbon = exp(-field * field * 620.0);
        float along = q.x * 1.7 - q.y * 1.1;
        float rays = 0.35 + 0.65 * noise(vec3(along * 5.0, field * 6.0, Time * 0.30));
        float bottom = smoothstep(0.0, 0.06, k) * exp(-k * 2.6);
        vec3 tone = mix(vec3(0.16, 1.0, 0.58), mix(vec3(0.16, 0.50, 1.0), vec3(0.70, 0.22, 0.95), smoothstep(0.35, 0.9, k)), smoothstep(0.08, 0.45, k));
        sum += tone * ribbon * rays * bottom;
    }
    return sum * 0.13 * smoothstep(0.02, 0.22, d.y);
}

// Метеоры: каждый живёт меньше секунды и летит из одной точки неба
vec3 meteors(vec3 d) {
    vec3 sum = vec3(0.0), from = normalize(vec3(0.35, 0.80, -0.48));
    vec3 side = normalize(cross(from, vec3(0.0, 1.0, 0.1))), up = cross(side, from);
    for (int i = 0; i < 9; i++) {
        float t = Time * 0.62 + float(i) * 0.37, id = floor(t), f = fract(t);
        vec3 r = hash3(vec3(id, float(i) * 7.0, 3.0));
        float turn = r.x * 6.2831853, far = 0.25 + r.y * 0.7, run = f * 1.9;
        if (run > 1.0) continue;
        vec2 way = vec2(cos(turn), sin(turn)), p = vec2(dot(d, side), dot(d, up)) / max(0.15, dot(d, from) + 0.3);
        float along = dot(p, way) - far * (0.5 + run * 0.9), off = abs(dot(p, vec2(-way.y, way.x)));
        float tail = smoothstep(-0.16 - 0.1 * r.z, 0.0, along) * step(along, 0.0);
        float glow = exp(-off * off / 0.000016) * tail * tail * 1.5 + exp(-(along * along + off * off) / 0.00007) * 2.4;
        sum += mix(vec3(1.0, 0.75, 0.45), vec3(0.75, 0.92, 1.0), r.z) * glow * sin(run * 3.14159) * step(0.0, dot(d, from) + 0.25);
    }
    return sum * smoothstep(0.0, 0.10, d.y);
}

void main() {
    vec3 d = normalize(dir);
    float a = Look.x * 6.2831853;
    vec3 sun = vec3(-sin(a), cos(a), 0.0);
    float day = smoothstep(-0.16, 0.22, sun.y);
    float low = smoothstep(0.38, 0.02, abs(sun.y));
    float h = max(0.0, d.y);
    float toSun = max(0.0, dot(d, sun));

    // ночь: звёзды
    vec3 night = vec3(0.012, 0.010, 0.020) + vec3(0.020, 0.012, 0.012) * exp(-h * 5.0);
    if (day < 0.98) {
        float turn = Look.x * 6.2831853;
        vec3 s = vec3(d.x * cos(turn) - d.y * sin(turn), d.x * sin(turn) + d.y * cos(turn), d.z);
        vec3 st = starLayer(s, 42.0, 1.0, 0.16) + starLayer(s, 95.0, 21.0, 0.22) * 0.6;
        vec3 pole = normalize(vec3(0.42, 0.30, 0.80));
        float band = exp(-pow(dot(s, pole) * 3.4, 2.0));
        float cloud = fbm(s * 3.5 + 4.0, 4);
        float lanes = smoothstep(0.42, 0.66, fbm(s * 6.0 + 11.0, 4)) * exp(-pow(dot(s, pole) * 7.0, 2.0));
        night += (pow(st, vec3(0.6)) * 0.8 + mix(vec3(0.10, 0.11, 0.17), vec3(0.24, 0.18, 0.15), cloud) * band * cloud * (1.0 - 0.8 * lanes)) * smoothstep(-0.02, 0.18, d.y);
    }
    // день: ирисовая пыль, вокруг солнца холодный ореол
    vec3 zenith = mix(vec3(0.50, 0.335, 0.235), vec3(0.66, 0.46, 0.33), exp(-h * 2.2));
    vec3 light = mix(zenith, vec3(0.60, 0.70, 0.86), pow(toSun, 9.0) * (0.30 + 0.45 * low));
    light = mix(light, vec3(0.34, 0.20, 0.17), low * (1.0 - pow(toSun, 2.0)) * 0.55);
    float wisp = smoothstep(0.52, 0.80, fbm(vec3(d.xz / (h + 0.22) * vec2(1.1, 2.6), Time * 0.004), 5));
    light = mix(light, vec3(0.90, 0.80, 0.72), wisp * 0.30 * smoothstep(0.02, 0.25, d.y));

    // плотный воздух рассеивает синий свет, а закат становится земным
    if (Terra.x > 0.0) {
        vec3 sky = mix(vec3(0.13, 0.31, 0.70), vec3(0.50, 0.71, 0.94), exp(-h * 3.0));
        vec3 glow = mix(vec3(0.36, 0.34, 0.54), mix(vec3(1.0, 0.52, 0.22), vec3(1.0, 0.76, 0.42), pow(toSun, 6.0)), pow(toSun * 0.5 + 0.5, 2.2));
        sky = mix(sky, mix(vec3(0.17, 0.24, 0.50), glow, exp(-h * 2.6)), low * 0.9);
        sky = mix(sky, vec3(0.45, 0.50, 0.56), Terra.z * 0.85);
        light = mix(light, sky, Terra.x);
    }

    vec3 color = mix(night, light, day);
    float up = smoothstep(-0.02, 0.04, d.y);
    // Солнце: круглое, в полтора раза меньше земного, с потемнением к краю
    float ang = acos(clamp(dot(d, sun), -1.0, 1.0));
    vec3 warm = mix(vec3(1.0, 0.95, 0.86), vec3(0.72, 0.86, 1.0), low * 0.75);
    warm = mix(warm, mix(vec3(1.0, 0.97, 0.90), vec3(1.0, 0.66, 0.34), low), Terra.x);
    float risen = smoothstep(-0.09, 0.0, sun.y);
    color += warm * (exp(-ang * 26.0) * 0.50 + exp(-ang * 7.0) * 0.20 + exp(-ang * 2.6) * 0.07) * risen;
    float disc = smoothstep(0.0345, 0.0315, ang) * smoothstep(-0.05, 0.0, d.y);
    float limb = sqrt(max(0.0, 1.0 - pow(min(ang / 0.0345, 1.0), 2.0)));
    color = mix(color, mix(warm, vec3(1.0), 0.45 + 0.55 * limb), disc * risen);

    // Фобос летит навстречу солнцу, Деймос ползёт в другую сторону. Днём сквозь пыль видны бледно, на фоне солнца черны
    vec3 ph = normalize(vec3(sin(Moons.x), cos(Moons.x), Moons.y)), de = normalize(vec3(-sin(Moons.z), cos(Moons.z), Moons.w));
    float cover = smoothstep(0.074, 0.022, acos(clamp(dot(ph, sun), -1.0, 1.0))) * step(0.02, sun.y);
    // затмение: небо гаснет, вокруг Фобоса остаётся тонкая корона
    color *= 1.0 - 0.62 * cover * (1.0 - 0.55 * exp(-ang * 9.0));
    color += warm * cover * exp(-pow((ang - 0.044) * 60.0, 2.0)) * 0.55;
    vec4 m = satellite(d, ph, 0.040, sun, true);
    float black = smoothstep(0.10, 0.03, acos(clamp(dot(ph, sun), -1.0, 1.0)));
    color = mix(color, m.rgb * mix(1.45, 0.75, day) + light * day * 0.62 * (1.0 - black), m.a * up);
    m = satellite(d, de, 0.019, sun, false);
    black = smoothstep(0.06, 0.02, acos(clamp(dot(de, sun), -1.0, 1.0)));
    color = mix(color, m.rgb * mix(1.45, 0.75, day) + light * day * 0.62 * (1.0 - black), m.a * up);

    // орбитальные зеркала: цепочка ярких искр, каждая со своим бликом
    for (int i = 0; i < int(Terra.w + 0.5); i++) {
        float o = float(i) * 0.5235988 + Time * 0.0035;
        vec3 at = normalize(vec3(sin(o), cos(o), 0.62 + 0.10 * sin(o * 2.0)));
        float c = dot(d, at);
        if (c < 0.97) continue;
        vec3 side = normalize(cross(at, vec3(0.0, 0.0, 1.0))), top = cross(side, at);
        vec2 q = abs(vec2(dot(d, side), dot(d, top)));
        float beat = 0.75 + 0.25 * sin(Time * 1.3 + float(i) * 2.4);
        float spark = exp(-dot(q, q) * 42000.0) * 2.2 + exp(-dot(q, q) * 2600.0) * 0.35 + (exp(-q.y * 900.0 - q.x * 60.0) + exp(-q.x * 900.0 - q.y * 60.0)) * 0.55;
        color += vec3(1.0, 0.94, 0.78) * spark * beat * up;
    }

    if (Air.x > 0.01) color += aurora(d) * Air.x * (1.0 - day * 0.92);
    if (Air.y > 0.01) color += meteors(d) * Air.y * (1.0 - day * 0.55);
    if (Air.z > 0.01) {
        // серебристые облака из ледяных кристаллов и углекислого снега
        vec2 p = d.xz / (h + 0.16);
        float sheet = smoothstep(0.30, 0.75, fbm(vec3(p * vec2(0.9, 1.7) + Time * 0.012, Time * 0.01), 5));
        vec3 cold = mix(vec3(0.10, 0.12, 0.17), vec3(0.78, 0.78, 0.84), day) + vec3(0.10, 0.13, 0.18) * pow(toSun, 6.0);
        color = mix(color, cold, sheet * 0.80 * Air.z * smoothstep(0.0, 0.2, d.y));
    }

    // водяные облака: свет сверху, тень снизу, в дождь всё небо затянуто
    if (Terra.y > 0.01 && d.y > 0.0) {
        vec2 p = d.xz / (h + 0.10) * 0.62 + vec2(Time * 0.010, Time * 0.004);
        float bulk = fbm(vec3(p, Time * 0.006), 5), over = fbm(vec3(p + sun.xz * 0.10 + vec2(0.0, 0.05), Time * 0.006), 4);
        float from = mix(0.80, 0.52, Terra.y) - 0.42 * Terra.z, dens = smoothstep(from, from + 0.17, bulk);
        float lit = clamp(0.72 + (bulk - over) * 3.2 - 0.30 * smoothstep(from + 0.10, from + 0.36, bulk), 0.0, 1.15);
        vec3 bright = mix(vec3(1.0), vec3(1.0, 0.70, 0.48), low), shade = mix(vec3(0.58, 0.65, 0.76), vec3(0.42, 0.34, 0.46), low);
        vec3 cloud = mix(shade, bright, lit) + vec3(0.30, 0.24, 0.16) * pow(toSun, 8.0) * (1.0 - dens * 0.6);
        cloud = mix(cloud, vec3(0.43, 0.47, 0.53) * (0.70 + 0.45 * bulk), Terra.z * 0.85) * mix(0.07, 1.0, day);
        color = mix(color, cloud, dens * 0.95 * Terra.y * smoothstep(0.0, 0.14, d.y));
    }

    // горизонт растворяется в тумане, буря закрывает всё
    float mist = exp(-max(0.0, d.y + 0.01) * 9.0);
    color = mix(color, tint.rgb, clamp(mist, 0.0, 1.0) * (1.0 - 0.45 * low * pow(toSun, 6.0)));
    float churn = fbm(vec3(d.xz * 3.0 / (abs(d.y) + 0.35), Time * 0.15), 4);
    // в буре видны клубы: свет сверху, тень в провалах
    float deep = fbm(vec3(d.xz * 1.3 / (abs(d.y) + 0.30) + churn * 0.9, Time * 0.06 + 5.0), 4);
    color = mix(color, tint.rgb * (0.52 + 0.50 * churn + 0.45 * deep), Look.y);
    color += vec3(0.75, 0.80, 1.0) * Air.w * (0.25 + 0.75 * smoothstep(0.35, 0.8, churn));
    color += (hash(vec3(gl_FragCoord.xy, 1.0)) - 0.5) * 0.012;
    fragColor = vec4(color, 1.0);
}
