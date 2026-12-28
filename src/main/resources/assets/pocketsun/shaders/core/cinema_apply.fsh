#version 150

// Размывает свет, не перетекая через края предметов, и умножает на него кадр
uniform sampler2D LightSampler;
uniform vec4 Look;

in vec2 uv;
out vec4 fragColor;

void main() {
    vec4 c = texture(LightSampler, uv);
    vec2 sum = vec2(0.0);
    float all = 0.0;
    for (int x = -2; x < 2; x++)
        for (int y = -2; y < 2; y++) {
            vec3 s = texture(LightSampler, uv + (vec2(x, y) + 0.5) * Look.zw).rgb;
            float w = exp(-abs(s.b - c.b) * 900.0 / (1.0 + c.b * 30.0));
            sum += s.rg * w;
            all += w;
        }
    vec2 light = all > 0.001 ? sum / all : c.rg;
    float corner = mix(1.0, light.r, 0.72);
    // тень не чёрная: в неё попадает рыжий отсвет неба
    vec3 shadow = mix(vec3(0.60, 0.55, 0.60), vec3(1.0), light.g);
    fragColor = vec4(mix(vec3(0.82, 0.70, 0.72), vec3(1.0), corner) * corner * mix(vec3(1.0), shadow, Look.y), 1.0);
}
