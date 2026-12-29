#version 150

in vec3 Position;
in vec4 Color;
in vec3 Normal;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec3 spot;
out vec3 eye;
out vec3 up;
out vec4 tint;

void main() {
    vec4 at = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * at;
    spot = Position;
    eye = at.xyz;
    up = mat3(ModelViewMat) * Normal;
    tint = Color;
}
