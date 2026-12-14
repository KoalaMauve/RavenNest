#version 330
#extension GL_ARB_separate_shader_objects : require

// Written for 26.3+, build.gradle rewrites the syntax for 26.2
#include <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;
// depth of the world
uniform sampler2D Sampler1;

layout(location = 0) in vec4 vertexColor;
layout(location = 1) in vec2 texCoord0;

layout(location = 0) out vec4 fragColor;

void main() {
    vec4 color = texture(Sampler0, texCoord0);

    // depth is reversed (bigger is closer), the bias keeps a trinket from hiding its own outline
    float depth = gl_FragCoord.z * 1.001 + 2.0 * fwidth(gl_FragCoord.z);
    if (color.a == 0.0 || depth < texelFetch(Sampler1, ivec2(gl_FragCoord.xy), 0).r) {
        discard;
    }
    fragColor = vec4(ColorModulator.rgb * vertexColor.rgb, ColorModulator.a);
}
