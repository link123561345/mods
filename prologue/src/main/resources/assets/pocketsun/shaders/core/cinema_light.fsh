#version 150

// Свет по глубине кадра: r - затенение углов, g - тень от солнца на близком расстоянии, b - расстояние для размытия
uniform sampler2D DepthSampler;
uniform mat4 InvMat;
uniform mat4 Mat;
uniform vec3 SunDir;
// x - день, y - открытое небо, zw - размер точки экрана
uniform vec4 Look;
// xyz - камера, w - время; время 0 отключает тени облаков
uniform vec4 Cam;

float hash(vec2 p) {
    vec3 q = fract(vec3(p.xyx) * 0.1031);
    q += dot(q, q.yzx + 33.33);
    return fract((q.x + q.y) * q.z);
}

float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), f.x), mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), f.x), f.y);
}

in vec2 uv;
out vec4 fragColor;

vec3 at(vec2 p) {
    vec4 q = InvMat * vec4(vec3(p, texture(DepthSampler, p).r) * 2.0 - 1.0, 1.0);
    return q.xyz / q.w;
}

void main() {
    if (texture(DepthSampler, uv).r >= 0.99999) {
        fragColor = vec4(1.0);
        return;
    }
    vec3 p = at(uv);
    float dist = length(p);
    // нормаль по соседям с меньшим перепадом, чтобы края блоков не темнели
    vec3 r = at(uv + vec2(Look.z, 0.0)) - p, l = p - at(uv - vec2(Look.z, 0.0)), u = at(uv + vec2(0.0, Look.w)) - p, d = p - at(uv - vec2(0.0, Look.w));
    vec3 n = normalize(cross(dot(r, r) < dot(l, l) ? r : l, dot(u, u) < dot(d, d) ? u : d));
    if (dot(n, p) > 0.0) n = -n;
    float grain = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));

    float shade = 0.0, fade = smoothstep(70.0, 30.0, dist);
    if (fade > 0.0) {
        float turn = grain * 6.2831853, reach = clamp(0.62 / max(dist, 0.6), 0.004, 0.16);
        for (int i = 0; i < 12; i++) {
            float k = (float(i) + 0.5) / 12.0, a = turn + float(i) * 2.399963;
            vec2 o = uv + vec2(cos(a), sin(a) * Look.w / Look.z) * reach * sqrt(k);
            if (o.x < 0.0 || o.y < 0.0 || o.x > 1.0 || o.y > 1.0) continue;
            vec3 v = at(o) - p;
            float q = dot(v, v);
            shade += max(0.0, dot(v, n) / sqrt(q + 0.0001) - 0.10) * smoothstep(1.9, 0.3, q);
        }
        shade = clamp(shade / 12.0 * 2.1, 0.0, 1.0) * fade;
    }

    float sun = 1.0, facing = dot(n, SunDir);
    if (Look.x > 0.02) {
        if (facing > 0.02 && dist < 48.0) {
            float hidden = 0.0;
            vec3 from = p + n * (0.02 + dist * 0.004);
            for (int i = 0; i < 16; i++) {
                float t = (float(i) + grain) / 16.0;
                vec3 s = from + SunDir * (0.05 + t * t * 5.5);
                vec4 c = Mat * vec4(s, 1.0);
                if (c.w <= 0.05) break;
                vec2 o = c.xy / c.w * 0.5 + 0.5;
                if (o.x < 0.0 || o.y < 0.0 || o.x > 1.0 || o.y > 1.0) break;
                float gap = length(s) - length(at(o));
                if (gap > 0.04 + dist * 0.006 && gap < 1.4) {
                    hidden = 1.0 - t * 0.45;
                    break;
                }
            }
            sun = 1.0 - hidden * smoothstep(48.0, 28.0, dist);
        } else if (facing <= 0.02) sun = mix(1.0, 0.55, smoothstep(90.0, 40.0, dist));
        // тени пылевых облаков медленно ползут по равнине
        if (Cam.w > 0.0) {
            vec3 w = Cam.xyz + p;
            vec2 c = (w.xz - SunDir.xz / max(SunDir.y, 0.25) * w.y) * 0.013 + vec2(Cam.w * 0.016, Cam.w * 0.006);
            float cloud = noise(c) * 0.62 + noise(c * 2.7 + 5.0) * 0.38;
            sun *= 1.0 - 0.42 * smoothstep(0.50, 0.72, cloud);
        }
        sun = mix(1.0, sun, Look.x);
    }
    fragColor = vec4(1.0 - shade, sun, min(1.0, dist / 128.0), 1.0);
}
