#version 330

layout (location = 0) in vec3 pos;
layout (location = 1) in vec2 uv;

uniform mat4 Model;
uniform mat4 View;
uniform mat4 Projection;

out vec2 out_uv;

void main() {
    out_uv = uv;
    gl_Position = Projection * View * Model * vec4(pos.xyz, 1.0);
}