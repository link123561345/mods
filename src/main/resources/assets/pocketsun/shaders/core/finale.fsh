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

// раскалённая голубая звезда
vec3 star(float t) {
    vec3 c = mix(vec3(0.02, 0.07, 0.45), vec3(0.12, 0.42, 1.0), smoothstep(0.0, 0.4, t));
    c = mix(c, vec3(0.55, 0.82, 1.0), smoothstep(0.35, 0.7, t));
    return mix(c, vec3(0.97, 0.99, 1.0), smoothstep(0.65, 1.0, t));
}

// Наземна частина: воксельний ландшафт, який вибух перетворює на попіл
const vec3 EYE = vec3(0.5, 22.3, 0.5);
const vec3 ZERO_POINT = vec3(0.5, 9.0, 52.5);
const float SEA = 8.0;
const float FOCAL = 0.9;
const float HORIZON = 0.58;

float flat2(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(vec3(i, 0.5)), hash(vec3(i + vec2(1, 0), 0.5)), f.x),
               mix(hash(vec3(i + vec2(0, 1), 0.5)), hash(vec3(i + vec2(1, 1), 0.5)), f.x), f.y);
}

float ashRadius() { return max(0.0, Time - 2.6) * 17.0; }

// відстань від епіцентру з рваним краєм
float blast(vec2 c) { return length(c - ZERO_POINT.xz) + flat2(c * 0.21) * 9.0; }

float height(vec2 c) {
    float h = 5.0 + 9.0 * flat2(c * 0.045) + 4.0 * flat2(c * 0.12 + 7.0) + 9.0 * flat2(c * 0.02 + 3.0) * smoothstep(55.0, 110.0, c.y);
    float d = length(c - ZERO_POINT.xz);
    h = mix(10.0, h, smoothstep(5.0, 22.0, d));
    float crater = 4.0 * smoothstep(2.5, 4.5, Time) + 3.0 * smoothstep(4.5, 7.0, Time);
    h -= max(0.0, crater * (1.0 - d / (8.0 + crater * 2.0)));
    return floor(h);
}

// 0 повітря, 1 ґрунт, 2 стовбур, 3 листя
int block(vec3 c) {
    vec2 xz = c.xz + 0.5;
    float h = height(xz);
    if (c.y < h) return 1;
    if (c.y > h + 8.0) return 0;
    vec2 area = floor(c.xz / 7.0);
    if (hash(vec3(area, 11.0)) < 0.5) return 0;
    vec2 at = area * 7.0 + 2.0 + floor(vec2(hash(vec3(area, 12.0)), hash(vec3(area, 13.0))) * 3.0);
    float base = height(at + 0.5);
    if (base <= SEA || length(at - ZERO_POINT.xz) < 16.0 || length(at - EYE.xz) < 13.0) return 0;
    float tall = 4.0 + floor(hash(vec3(area, 14.0)) * 2.0);
    bool burnt = blast(at) < ashRadius();
    vec2 off = abs(c.xz - at);
    float y = c.y - base;
    if (off.x + off.y < 0.5 && y >= 0.0 && y < (burnt ? tall - 1.0 : tall)) return 2;
    if (burnt) return 0;
    float spread = y >= tall ? 1.0 : 2.0;
    if (y >= tall - 2.0 && y < tall + 2.0 && max(off.x, off.y) <= spread && off.x + off.y < spread * 2.0) return 3;
    return 0;
}

vec3 sky(vec3 dir) {
    float up = max(0.0, dir.y);
    vec3 calm = mix(vec3(0.72, 0.80, 0.90), vec3(0.22, 0.42, 0.78), pow(up, 0.5));
    float cloud = smoothstep(0.52, 0.78, fbm(vec3(dir.xz / (up + 0.12) * 1.3, Time * 0.05)));
    calm = mix(calm, vec3(0.97, 0.96, 0.95), cloud * smoothstep(0.02, 0.15, up));
    vec3 doom = mix(vec3(0.75, 0.22, 0.05), vec3(0.07, 0.02, 0.03), pow(up, 0.4));
    doom = mix(doom, vec3(0.16, 0.07, 0.05), cloud);
    return mix(calm, doom, smoothstep(1.2, 4.5, Time));
}

vec3 surface(vec3 ro, vec3 rd, out float dist) {
    dist = 1.0e5;
    float t0 = 0.0;
    const float TOP = 34.0;
    if (ro.y > TOP) {
        if (rd.y >= 0.0) return sky(rd);
        t0 = (TOP - ro.y) / rd.y;
    }
    vec3 start = ro + rd * t0;
    vec3 cell = floor(start);
    vec3 dir = sign(rd);
    vec3 delta = abs(1.0 / (rd + vec3(1.0e-5)));
    vec3 side = (dir * (cell - start) + dir * 0.5 + 0.5) * delta;
    vec3 normal = vec3(0.0, 1.0, 0.0);
    float travelled = 0.0;
    int kind = 0;
    for (int i = 0; i < 260; i++) {
        kind = block(cell);
        if (kind != 0) break;
        if (side.x < side.y && side.x < side.z) {
            travelled = side.x; side.x += delta.x; cell.x += dir.x; normal = vec3(-dir.x, 0.0, 0.0);
        } else if (side.y < side.z) {
            travelled = side.y; side.y += delta.y; cell.y += dir.y; normal = vec3(0.0, -dir.y, 0.0);
        } else {
            travelled = side.z; side.z += delta.z; cell.z += dir.z; normal = vec3(0.0, 0.0, -dir.z);
        }
        if (t0 + travelled > 170.0 || cell.y > TOP || cell.y < 0.0) break;
    }
    if (kind == 0) {
        if (rd.y >= -0.02) return sky(rd);
        kind = 1;
    }
    dist = t0 + travelled;
    vec3 at = ro + rd * dist;
    vec3 local = at - cell;
    vec2 face = abs(normal.x) > 0.5 ? local.zy : abs(normal.y) > 0.5 ? local.xz : local.xy;
    vec2 px = floor(clamp(face, 0.0, 0.999) * 16.0);
    // піксельна фактура згасає вдалині, щоб не мерехтіла
    float detail = smoothstep(75.0, 30.0, dist);
    float grain = mix(0.5, hash(vec3(px + cell.xz * 17.0, cell.y)), detail);
    float patchy = flat2((cell.xz + px / 16.0) * 0.33);

    bool burnt = blast(cell.xz + 0.5) < ashRadius();
    float glowing = 0.0;
    float h = height(cell.xz + 0.5);
    vec3 color;
    if (kind == 2) {
        color = vec3(0.34, 0.23, 0.12) * (0.7 + 0.5 * mix(0.5, hash(vec3(px.x, cell.xz)), detail));
    } else if (kind == 3) {
        color = mix(vec3(0.11, 0.30, 0.07), vec3(0.25, 0.48, 0.13), grain);
        color *= mix(1.0, 0.45 + 0.7 * step(0.25, hash(vec3(floor(face * 6.0), cell.x + cell.y * 7.0 + cell.z * 13.0))), detail);
    } else {
        float depth = h - 1.0 - cell.y;
        vec3 dirt = vec3(0.44, 0.31, 0.19) * (0.75 + 0.5 * grain);
        vec3 grass = mix(vec3(0.24, 0.45, 0.13), vec3(0.45, 0.60, 0.22), patchy) * (0.75 + 0.5 * grain);
        vec3 stone = vec3(0.45, 0.45, 0.46) * (0.7 + 0.35 * grain + 0.3 * flat2((face + cell.xz) * 4.0));
        color = depth > 2.5 ? stone : dirt;
        if (depth < 0.5) {
            float fringe = 12.0 + floor(hash(vec3(px.x, cell.xz)) * 3.0);
            if (normal.y > 0.5 || px.y >= fringe) color = grass;
            if (h <= SEA + 1.0) color = vec3(0.82, 0.74, 0.52) * (0.85 + 0.3 * grain);
            if (h >= 18.0 && normal.y > 0.5) color = stone;
            if (normal.y > 0.5 && h > SEA + 1.0 && h < 18.0 && hash(vec3(px + cell.xz * 5.0, 3.0)) > 0.988)
                color = mix(color, hash(vec3(cell.xz, 4.0)) > 0.5 ? vec3(0.95, 0.85, 0.2) : vec3(0.85, 0.2, 0.2), detail);
        }
    }

    // тіні: короткий крок у бік сонця по висотах
    vec3 sun = normalize(vec3(-0.55, 0.65, -0.35));
    float shade = 1.0;
    for (int i = 1; i <= 14; i++) {
        vec3 q = at + normal * 0.02 + sun * float(i) * 0.9;
        if (height(floor(q.xz) + 0.5) > q.y) { shade = 0.35; break; }
    }
    float diffuse = max(0.0, dot(normal, sun)) * shade;
    float occlusion = 1.0;
    if (abs(normal.y) < 0.5) occlusion = 0.7 + 0.3 * clamp(local.y, 0.0, 1.0);

    float doom = smoothstep(1.5, 4.0, Time);
    if (burnt) {
        float behind = ashRadius() - blast(cell.xz + 0.5);
        vec3 ash = vec3(0.20, 0.19, 0.19) * (0.55 + 0.8 * grain) + 0.06 * patchy;
        if (kind == 2) ash = vec3(0.06, 0.05, 0.05) * (0.7 + grain);
        float ember = step(0.955, hash(vec3(px + cell.xz * 31.0, cell.y + 2.0))) * detail;
        float fire = exp(-behind * 0.16);
        color = mix(ash, heat(0.35 + 0.45 * grain), fire * 0.85);
        doom *= 0.25 + 0.75 * fire;
        glowing = ember * (0.35 + 0.35 * sin(Time * 6.0 + grain * 40.0)) * 1.4 + fire * 0.7;
    }
    vec3 ambient = mix(vec3(0.45, 0.52, 0.65), vec3(0.40, 0.20, 0.14), doom);
    vec3 direct = mix(vec3(0.85, 0.76, 0.62), vec3(0.25, 0.12, 0.08), doom);
    color *= (ambient + direct * diffuse) * occlusion;
    color += heat(0.55) * glowing;

    // світло від зорі, що виходить із землі
    vec3 toBurst = ZERO_POINT + vec3(0.0, 8.0 * smoothstep(2.0, 6.0, Time), 0.0) - at;
    float range = length(toBurst);
    float power = smoothstep(2.0, 4.0, Time) * 2.2 * exp(-range * 0.035);
    color += vec3(0.62, 0.74, 1.0) * power * max(0.15, dot(normal, toBurst / range)) * (burnt ? 0.15 : 0.8);

    // тріщини від епіцентру перед вибухом
    float reach = smoothstep(0.4, 3.0, Time) * 30.0;
    vec2 ground = at.xz;
    float crack = smoothstep(0.035, 0.0, abs(fbm(vec3(ground * 0.16, 0.0)) - 0.5)) * smoothstep(reach, reach - 6.0, length(ground - ZERO_POINT.xz));
    color += heat(0.7) * crack * (0.8 + 0.2 * sin(Time * 9.0));

    // вода в низинах
    if (rd.y < 0.0) {
        float toSea = (SEA - ro.y) / rd.y;
        if (toSea > 0.0 && toSea < dist && blast((ro + rd * toSea).xz) > ashRadius()) {
            vec3 w = ro + rd * toSea;
            vec3 mirror = sky(normalize(vec3(rd.x + 0.04 * sin(w.x * 1.7 + Time * 2.0), -rd.y, rd.z + 0.04 * sin(w.z * 2.1 + Time * 1.6))));
            color = mix(color * vec3(0.3, 0.55, 0.65), mirror, 0.35 + 0.4 * pow(1.0 + rd.y, 5.0));
            dist = toSea;
        }
    }
    return mix(color, sky(normalize(vec3(rd.x, 0.02, rd.z))), smoothstep(70.0, 165.0, dist));
}

// поворот взгляда вслед за мышью
vec3 turn(vec3 v, float way) {
    float a = Look.x * 0.34, b = Look.y * 0.16;
    mat3 yaw = mat3(cos(a), 0.0, -sin(a), 0.0, 1.0, 0.0, sin(a), 0.0, cos(a));
    mat3 pitch = mat3(1.0, 0.0, 0.0, 0.0, cos(b), -sin(b), 0.0, sin(b), cos(b));
    return way > 0.0 ? yaw * (pitch * v) : (v * yaw) * pitch;
}

vec3 eye() { return EYE + vec3(Look.x * 1.6, Look.y * 0.6, 0.0); }

vec2 project(vec3 world) {
    vec3 rel = turn(world - eye(), -1.0);
    return vec2(FOCAL * rel.x / rel.z, HORIZON + FOCAL * rel.y / rel.z);
}

void main() {
    float t = Time;
    float shakeAmount = smoothstep(0.5, 3.0, t) * smoothstep(12.0, 7.0, t);
    vec2 p = vec2((uv.x - 0.5) * Aspect, uv.y);
    p += shakeAmount * 0.012 * vec2(sin(t * 53.0), sin(t * 67.0));

    vec3 rd = turn(normalize(vec3(p.x, p.y - HORIZON, FOCAL)), 1.0);
    vec3 from = eye();
    float dist;
    vec3 color = surface(from, rd, dist);

    float burst = smoothstep(2.0, 6.0, t);
    float grow = smoothstep(5.0, 10.0, t);
    vec3 heart = ZERO_POINT + vec3(0.0, -2.0 + 15.0 * burst, 0.0);
    vec2 centre = project(heart);
    float radius = 0.03 + 0.2 * burst + 1.4 * grow * grow;
    // усе, що далі за зорю, вона перекриває
    float front = step(length(heart - from) - 4.0 - 50.0 * grow, dist);

    float column = exp(-abs(p.x - centre.x) * (30.0 - 18.0 * grow)) * smoothstep(1.9, 3.3, t) * (0.5 + fbm(vec3(p.x * 25.0, p.y * 6.0 - t * 7.0, t)));
    color += star(clamp(column, 0.0, 1.0)) * column * front * step(project(ZERO_POINT - vec3(0.0, 3.0, 0.0)).y, p.y);

    // пылевой вал, расходящийся по земле
    vec2 low = project(ZERO_POINT);
    float spread = smoothstep(2.6, 8.0, t);
    vec2 e = (p - low) / vec2(0.1 + 1.1 * spread, 0.05 + 0.16 * spread);
    if (e.y < 0.0) e.y *= 0.55;
    float puff = fbm(vec3(e * vec2(5.0, 3.0) * (0.4 + spread), t * 0.5));
    float dust = smoothstep(1.0, 0.35, length(e) + (puff - 0.5) * 1.3) * smoothstep(2.6, 3.6, t) * step(40.0 - 26.0 * spread, dist) * (1.0 - smoothstep(6.8, 8.0, t));
    vec3 dustColor = mix(vec3(0.17, 0.12, 0.11), vec3(0.80, 0.66, 0.62), smoothstep(0.3, 0.72, puff + 0.25 * e.y));
    dustColor = mix(dustColor, star(0.6), exp(-length(p - centre) * 5.0) * 0.6);

    // звезда: шар с грануляцией, пятнами и потемнением к краю
    vec2 q = p - centre;
    float d = length(q);
    float wild = 0.10 + 0.30 * grow;
    float rough = fbm(vec3(q * 6.0 / (0.3 + radius), t * 0.7)) - 0.5;
    float edge = d / radius + rough * wild;
    float body = smoothstep(1.03, 0.95, edge) * smoothstep(1.9, 2.7, t) * front;
    float deep = sqrt(max(0.0, 1.0 - min(1.0, edge * edge)));
    vec3 n3 = vec3(q / radius, deep);
    float warp = fbm(n3 * 2.4 + vec3(0.0, -t * 0.25, t * 0.2));
    float cells = fbm(n3 * 5.5 + warp * 2.4 + vec3(0.0, -t * 0.5, 0.0));
    float grain = 1.0 - abs(2.0 * fbm(n3 * 15.0 + warp + t * 0.4) - 1.0);
    float spots = smoothstep(0.30, 0.44, fbm(n3 * 2.8 + 7.0 + t * 0.1));
    float hot = clamp((cells - 0.2) * 1.25 + grain * 0.3, 0.0, 1.0) * (0.5 + 0.5 * spots) * (0.62 + 0.45 * sqrt(deep));
    color = mix(color, star(hot + 0.18 + 0.4 * grow), body);

    // протуберанцы и корона
    vec2 way = q / max(d, 0.0001);
    float out1 = max(0.0, d / radius - 1.0);
    float loops = pow(1.0 - abs(2.0 * fbm(vec3(way * 3.5, out1 * 2.5 - t * 0.35)) - 1.0), 7.0);
    float rays = fbm(vec3(way * 6.0, d * 3.0 - t * 2.0));
    float outside = (1.0 - body) * burst;
    color += star(0.55) * loops * exp(-out1 * 3.5) * 1.2 * outside * front;
    color += star(0.42) * exp(-max(0.0, d - radius) * 5.5) * (0.25 + 1.2 * rays) * outside;
    color = mix(color, dustColor, dust * 0.88);

    float wave = (t - 3.6) * 0.45;
    if (wave > 0.0) {
        float ring = exp(-pow((length(q * vec2(1.0, 1.7)) - wave) * 22.0, 2.0));
        color += vec3(0.70, 0.86, 1.0) * ring * exp(-wave * 0.9);
    }

    // виброшені блоки
    vec2 mouth = project(ZERO_POINT);
    for (int i = 0; i < 70; i++) {
        float n = float(i);
        float age = t - 2.3 - hash(vec3(n, 1.0, 0.0)) * 3.0;
        if (age <= 0.0) continue;
        vec2 speed = vec2((hash(vec3(n, 2.0, 0.0)) - 0.5) * 0.7, 0.25 + hash(vec3(n, 3.0, 0.0)) * 0.4);
        vec2 at = mouth + speed * age - vec2(0.0, 0.09 * age * age);
        float spin = age * (hash(vec3(n, 8.0, 0.0)) - 0.5) * 8.0;
        vec2 rel = mat2(cos(spin), -sin(spin), sin(spin), cos(spin)) * (p - at);
        float size = (0.004 + 0.008 * hash(vec3(n, 9.0, 0.0))) * (0.6 + age * 0.3);
        if (max(abs(rel.x), abs(rel.y)) < size && at.y > mouth.y - 0.05) {
            vec3 stone = age < 0.8 ? vec3(0.40, 0.28, 0.16) : vec3(0.16, 0.15, 0.15);
            color = stone * (rel.y > 0.0 ? 1.25 : 0.75) + heat(0.5) * exp(-age * 0.9);
        }
    }

    // попіл у повітрі
    float fall = smoothstep(3.5, 5.5, t);
    vec2 flake = vec2(p.x + sin(p.y * 9.0 + t) * 0.02, p.y + t * 0.07) * 55.0;
    float speck = step(0.965, hash(vec3(floor(flake), 21.0))) * smoothstep(0.3, 0.1, length(fract(flake) - 0.5));
    color = mix(color, vec3(0.45, 0.42, 0.4), speck * fall * 0.8);

    color = mix(color, vec3(0.95, 0.98, 1.0), smoothstep(8.5, 10.5, t));
    fragColor = vec4(color, 1.0);
}
