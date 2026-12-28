#version 150

uniform sampler2D SceneSampler;
uniform sampler2D GlowSampler;
uniform sampler2D DepthSampler;
// x - расстояние резкости (0 - без размытия), y - сила размытия, z - марево, w - блики солнца
uniform vec4 Film;
uniform vec3 SunPos;

float away(vec2 p) {
    return 0.05 / max(1.0 - texture(DepthSampler, p).r, 0.00002);
}

float ring(vec2 p, vec2 c, float r, float w) {
    return smoothstep(w, 0.0, abs(length(p - c) - r));
}
uniform vec4 Look;
// x - день, y - Марс, z - сила цвета, w - время
uniform vec4 Mood;

in vec2 uv;
out vec4 fragColor;

void main() {
    vec2 at = uv;
    float dist = away(uv);
    // горячий воздух дрожит над дальней равниной
    if (Film.z > 0.001) {
        float t = Mood.w * 2.2, far = smoothstep(Film.z > 1.0 ? 9.0 : 28.0, Film.z > 1.0 ? 60.0 : 90.0, dist) * step(dist, 1500.0);
        at += vec2(sin(uv.y * 210.0 + t * 5.0) + sin(uv.y * 97.0 - t * 3.1 + uv.x * 21.0), cos(uv.x * 160.0 + t * 4.0) * 0.6) * 0.00085 * far * Film.z;
    }
    vec3 c = texture(SceneSampler, at).rgb;
    // глубина резкости: размываем только то, что дальше или ближе выбранного места
    if (Film.y > 0.001) {
        float coc = clamp(abs(1.0 / dist - 1.0 / Film.x) * Film.x, 0.0, 1.0);
        coc = smoothstep(0.10, 0.95, coc) * Film.y;
        if (coc > 0.02) {
            vec3 sum = c;
            float all = 1.0;
            for (int i = 0; i < 18; i++) {
                float a = float(i) * 2.399963, r = sqrt((float(i) + 0.5) / 18.0);
                vec2 o = at + vec2(cos(a) * Look.z, sin(a) * Look.w) * r * coc * 0.011 / Look.w;
                float d = away(o), other = smoothstep(0.10, 0.95, clamp(abs(1.0 / d - 1.0 / Film.x) * Film.x, 0.0, 1.0));
                // резкий передний план не растекается по фону
                float w = d < dist ? max(other, 0.02) : 1.0;
                vec3 s = texture(SceneSampler, o).rgb;
                w *= 1.0 + 2.0 * smoothstep(0.75, 1.0, max(s.r, max(s.g, s.b)));
                sum += s * w;
                all += w;
            }
            c = sum / all;
        }
    }
    // лёгкая резкость: пиксели текстур читаются чётче
    vec3 around = texture(SceneSampler, uv + vec2(Look.z, 0.0)).rgb + texture(SceneSampler, uv - vec2(Look.z, 0.0)).rgb + texture(SceneSampler, uv + vec2(0.0, Look.w)).rgb + texture(SceneSampler, uv - vec2(0.0, Look.w)).rgb;
    c = max(vec3(0.0), c + clamp(c - around * 0.25, -0.06, 0.06) * 0.45);
    vec3 glow = texture(GlowSampler, uv).rgb;
    c = 1.0 - (1.0 - min(c, 1.0)) * (1.0 - min(glow * 0.95, 0.9));

    // блики объектива тянутся от солнца через центр кадра
    if (Film.w > 0.002) {
        vec2 k = vec2(Look.w / Look.z, 1.0), p = (uv - 0.5) * k, s = (SunPos.xy - 0.5) * k;
        vec3 flare = vec3(1.0, 0.62, 0.32) * ring(p, -s * 0.55, 0.085, 0.030) * 0.16;
        flare += vec3(0.35, 0.75, 1.0) * smoothstep(0.055, 0.0, length(p + s * 0.30)) * 0.20;
        flare += vec3(1.0, 0.45, 0.25) * smoothstep(0.10, 0.02, length(p + s * 0.95)) * 0.11;
        flare += vec3(0.55, 0.9, 0.8) * smoothstep(0.022, 0.0, length(p - s * 0.42)) * 0.24;
        flare += vec3(1.0, 0.78, 0.52) * exp(-abs(p.y - s.y) * 150.0) * exp(-abs(p.x - s.x) * 2.6) * 0.28;
        c += flare * Film.w * (1.0 - c * 0.6);
    }

    float light = dot(c, vec3(0.30, 0.52, 0.18));
    vec3 g = mix(vec3(light), c, 1.10);
    // мягкая кривая: глубже тени, свет не выбивается
    g = clamp(g, 0.0, 1.0);
    g = mix(g, g * g * (3.0 - 2.0 * g), 0.30);
    // тени уходят в холод, свет в тепло
    vec3 cold = mix(vec3(0.96, 0.99, 1.07), vec3(0.95, 0.96, 1.10), Mood.y), warm = mix(vec3(1.03, 1.01, 0.97), vec3(1.05, 1.00, 0.93), Mood.y);
    g *= mix(cold, warm, smoothstep(0.12, 0.62, light));
    // ночью цвет почти гаснет и синеет
    g = mix(mix(vec3(light), g, 0.86) * vec3(1.02, 1.07, 1.20), g, Mood.x);
    c = mix(c, g, Mood.z);
    vec2 q = uv - 0.5;
    c *= 1.0 - dot(q, q) * 0.34 * Mood.z;
    c += (fract(sin(dot(gl_FragCoord.xy + fract(Mood.w) * 91.0, vec2(12.9898, 78.233))) * 43758.5453) - 0.5) / 255.0;
    fragColor = vec4(c, 1.0);
}
