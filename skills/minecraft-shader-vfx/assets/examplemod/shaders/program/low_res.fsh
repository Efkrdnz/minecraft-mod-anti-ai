#version 150

// Post program version of screen_lowres. Programs of a post chain cannot use #moj_import
// in 1.20.1 and 1.21.1, so everything is written out here.

uniform sampler2D DiffuseSampler;
uniform float PixelSize;
uniform float Levels;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    ivec2 size = textureSize(DiffuseSampler, 0);
    ivec2 cell = ivec2(floor(texCoord * vec2(size) / PixelSize));
    ivec2 q = clamp(ivec2((vec2(cell) + 0.5) * PixelSize), ivec2(0), size - 1);
    vec3 c = texelFetch(DiffuseSampler, q, 0).rgb;
    fragColor = vec4(floor(c * (Levels - 1.0) + 0.5) / (Levels - 1.0), 1.0);
}
