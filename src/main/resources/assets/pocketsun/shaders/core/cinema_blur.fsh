#version 150

uniform sampler2D SceneSampler;
// xy - шаг размытия
uniform vec4 Look;

in vec2 uv;
out vec4 fragColor;

void main() {
    vec3 sum = texture(SceneSampler, uv).rgb * 0.1964;
    float w[4] = float[](0.1747, 0.1210, 0.0702, 0.0359);
    for (int i = 0; i < 4; i++) {
        vec2 o = Look.xy * (float(i) * 1.7 + 1.4);
        sum += (texture(SceneSampler, uv + o).rgb + texture(SceneSampler, uv - o).rgb) * w[i];
    }
    fragColor = vec4(sum, 1.0);
}
