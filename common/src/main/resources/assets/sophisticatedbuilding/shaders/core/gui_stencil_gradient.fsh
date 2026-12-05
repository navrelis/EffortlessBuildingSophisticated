#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in vec2 texCoord0;
layout(location = 1) in vec4 vertexColor;

layout(location = 0) out vec4 fragColor;

// The texture only acts as a stencil: its transparent texels are cut away, the others show the vertex colour (as core/gui).
void main() {
    vec4 color = vertexColor;
    if (texture(Sampler0, texCoord0).a == 0.0 || color.a == 0.0) {
        discard;
    }
    fragColor = color * ColorModulator;
}
