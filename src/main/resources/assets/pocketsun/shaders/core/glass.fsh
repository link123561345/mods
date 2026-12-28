#version 150

// Сглаженные детали интерфейса. Kind.x: 0 - панель, 1 - кольцо, 2 - полоса, 3 - пятно света
uniform float Time;
uniform float Aspect;
uniform vec2 Look;
// ширина, высота, скругление, размер пикселя
uniform vec4 Size;
uniform vec4 Kind;
uniform vec4 Fill;
uniform vec4 Edge;

in vec2 uv;
in vec4 tint;

out vec4 fragColor;

float box(vec2 p, vec2 b, float r) {
    vec2 q = abs(p) - b + r;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

float cover(float d) {
    return clamp(0.5 - d / Size.w, 0.0, 1.0);
}

void main() {
    vec2 p = (uv - 0.5) * Size.xy;
    vec4 c = vec4(0.0);
    if (Kind.x < 0.5) {
        vec2 half_ = Size.xy * 0.5 - 5.0;
        float d = box(p, half_, Size.z), y = uv.y, in_ = cover(d);
        // стекло: сверху светлее, по кромке тонкий блик, снаружи мягкое свечение
        vec3 glass = Fill.rgb * (1.22 - 0.42 * y) + vec3(0.05, 0.07, 0.10) * smoothstep(0.30, 0.0, y) + vec3(0.02) * sin(p.y * 3.1416);
        c = vec4(glass, Fill.a * in_);
        float rim = cover(abs(d + 0.5) - 0.35), inner = cover(abs(d + 2.6) - 0.15);
        vec3 light = Edge.rgb * (0.55 + 0.75 * smoothstep(0.9, 0.0, y) + 0.5 * Kind.y);
        c.rgb = mix(c.rgb, light, rim * Edge.a);
        c.a = max(c.a, rim * Edge.a);
        c.rgb += Edge.rgb * inner * 0.10;
        float out_ = exp(-max(0.0, d) * 0.62) * (1.0 - in_) * (0.10 + 0.45 * Kind.y) * Edge.a;
        c = mix(vec4(Edge.rgb, out_), c, max(in_, rim * Edge.a));
        // при наведении по стеклу проходит свет
        if (Kind.y > 0.01) c.rgb += Edge.rgb * 0.16 * Kind.y * exp(-pow((p.x + p.y * 0.6) / 14.0 - (fract(Time * 0.45) - 0.5) * (Size.x + 60.0) / 14.0, 2.0)) * in_;
    } else if (Kind.x < 1.5) {
        // кольцо: y - заполнено, z - сколько заберёт полёт, Size.z - толщина
        float r = min(Size.x, Size.y) * 0.5 - 5.0 - Size.z * 0.5, d = length(p), a = atan(p.x, -p.y) / 6.28318, f = a < 0.0 ? a + 1.0 : a;
        f = (f - 0.125) / 0.75;
        float arc = f < 0.0 || f > 1.0 ? 0.0 : 1.0, band = cover(abs(d - r) - Size.z * 0.5);
        float have = smoothstep(Kind.y + 0.004, Kind.y - 0.004, f), rest = Kind.y - Kind.z, blink = 0.5 + 0.5 * sin(Time * 5.0);
        vec3 tone = Fill.rgb * (0.70 + 0.45 * f / max(Kind.y, 0.01));
        tone = mix(tone, mix(vec3(0.45, 0.10, 0.07), vec3(1.0, 0.42, 0.24), blink), step(0.0001, Kind.z) * smoothstep(rest - 0.003, rest + 0.003, f));
        vec3 track = vec3(0.10, 0.13, 0.18);
        c = vec4(mix(track, tone, have), band * arc * (0.55 + 0.45 * have));
        // огонёк на конце дуги и деления
        float end = 6.28318 * (0.125 + 0.75 * Kind.y);
        vec2 tip = vec2(sin(end), -cos(end)) * r;
        c.rgb += Fill.rgb * exp(-dot(p - tip, p - tip) * 0.35) * 0.8 * band;
        c = mix(c, vec4(Fill.rgb, 1.0), exp(-dot(p - tip, p - tip) * 0.12) * 0.35 * (1.0 - band));
        float tick = cover(abs(d - r - Size.z * 0.5 - 2.6) - 0.7) * smoothstep(0.90, 0.97, abs(fract(f * 20.0 + 0.5) - 0.5) * 2.0) * arc;
        c = mix(c, vec4(Edge.rgb, 1.0), tick * 0.45);
    } else if (Kind.x < 2.5) {
        // полоса с заполнением
        vec2 b = Size.xy * 0.5 - 1.0;
        float in_ = cover(box(p, b, b.y)), k = (p.x + b.x) / (2.0 * b.x);
        c = vec4(mix(Edge.rgb * 0.16, Fill.rgb * (0.75 + 0.5 * k), smoothstep(Kind.y + 0.004, Kind.y - 0.004, k)), in_ * 0.95);
    } else {
        float d = length(p) / (min(Size.x, Size.y) * 0.5);
        c = vec4(Fill.rgb, Fill.a * pow(max(0.0, 1.0 - d), 2.2));
    }
    fragColor = vec4(c.rgb, c.a * tint.r);
}
