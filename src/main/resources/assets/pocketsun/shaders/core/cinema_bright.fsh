#version 150

// Четверть размера: яркие места для свечения и лучи солнца между предметами
uniform sampler2D SceneSampler;
uniform sampler2D DepthSampler;
// xy - солнце на экране, z - сила лучей
uniform vec3 SunPos;
uniform vec4 Look;

in vec2 uv;
out vec4 fragColor;

void main() {
    vec3 sum = vec3(0.0);
    for (int i = 0; i < 4; i++) {
        vec3 c = texture(SceneSampler, uv + (vec2(i % 2, i / 2) * 2.0 - 1.0) * Look.zw).rgb;
        float top = max(c.r, max(c.g, c.b)), low = min(c.r, min(c.g, c.b));
        // светятся яркие и насыщенные цвета; белёсая даль не должна
        sum += c * smoothstep(0.74, 1.0, top) * (0.35 + 0.9 * (top - low));
    }
    vec3 glow = sum * 0.25;
    if (SunPos.z > 0.001) {
        vec2 step = (SunPos.xy - uv) / 28.0, p = uv;
        float grain = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
        p += step * grain;
        float rays = 0.0, left = 1.0;
        for (int i = 0; i < 28; i++) {
            p += step;
            if (p.x > 0.0 && p.y > 0.0 && p.x < 1.0 && p.y < 1.0 && texture(DepthSampler, p).r >= 0.99999) rays += left * dot(texture(SceneSampler, p).rgb, vec3(0.3, 0.5, 0.2));
            left *= 0.955;
        }
        float near = smoothstep(1.15, 0.0, length((uv - SunPos.xy) * vec2(Look.w / Look.z, 1.0)));
        glow += vec3(1.0, 0.82, 0.62) * rays / 28.0 * near * near * SunPos.z;
    }
    fragColor = vec4(glow, 1.0);
}
