#version 150

uniform sampler2D SceneSampler;
uniform sampler2D GlowSampler;
uniform vec4 Look;
// x - день, y - Марс, z - сила цвета, w - время
uniform vec4 Mood;

in vec2 uv;
out vec4 fragColor;

void main() {
    vec3 c = texture(SceneSampler, uv).rgb;
    // лёгкая резкость: пиксели текстур читаются чётче
    vec3 around = texture(SceneSampler, uv + vec2(Look.z, 0.0)).rgb + texture(SceneSampler, uv - vec2(Look.z, 0.0)).rgb + texture(SceneSampler, uv + vec2(0.0, Look.w)).rgb + texture(SceneSampler, uv - vec2(0.0, Look.w)).rgb;
    c = max(vec3(0.0), c + clamp(c - around * 0.25, -0.06, 0.06) * 0.45);
    vec3 glow = texture(GlowSampler, uv).rgb;
    c = 1.0 - (1.0 - min(c, 1.0)) * (1.0 - min(glow * 0.95, 0.9));

    float light = dot(c, vec3(0.30, 0.52, 0.18));
    vec3 g = mix(vec3(light), c, 1.10);
    // мягкая кривая: глубже тени, свет не выбивается
    g = clamp(g, 0.0, 1.0);
    g = mix(g, g * g * (3.0 - 2.0 * g), 0.30);
    // тени уходят в холод, свет в тепло
    vec3 cold = mix(vec3(0.96, 0.99, 1.07), vec3(0.95, 0.96, 1.10), Mood.y), warm = mix(vec3(1.03, 1.01, 0.97), vec3(1.05, 1.00, 0.93), Mood.y);
    g *= mix(cold, warm, smoothstep(0.12, 0.62, light));
    // ночью цвет почти гаснет и синеет
    g = mix(mix(vec3(light), g, 0.82) * vec3(0.93, 0.99, 1.12), g, Mood.x);
    c = mix(c, g, Mood.z);
    vec2 q = uv - 0.5;
    c *= 1.0 - dot(q, q) * 0.34 * Mood.z;
    c += (fract(sin(dot(gl_FragCoord.xy + fract(Mood.w) * 91.0, vec2(12.9898, 78.233))) * 43758.5453) - 0.5) / 255.0;
    fragColor = vec4(c, 1.0);
}
