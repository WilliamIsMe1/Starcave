#version 330

in vec2 out_uv;

uniform sampler2D textureSampler;

out vec4 frag_color;

void main() {
    frag_color = texture(textureSampler, out_uv);
}
