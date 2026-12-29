#version 150

#moj_import <examplemod:pixel_look.glsl>

// Low-resolution pass: one scene sample per big pixel, few steps per channel, optional dither.

uniform sampler2D SceneSampler;
uniform float PixelSize;
uniform float Levels;      // steps per channel, 6 to 16
uniform float Dither;      // 0..1

in vec2 texCoord;
out vec4 fragColor;

void main() {
    ivec2 size = textureSize(SceneSampler, 0);
    ivec2 cell = ivec2(floor(texCoord * vec2(size) / PixelSize));
    ivec2 q = clamp(ivec2((vec2(cell) + 0.5) * PixelSize), ivec2(0), size - 1);
    vec3 c = texelFetch(SceneSampler, q, 0).rgb;
    float d = 0.5 + (px_bayer4(vec2(cell)) - 0.5) * Dither;
    fragColor = vec4(min(floor(c * (Levels - 1.0) + d) / (Levels - 1.0), 1.0), 1.0);
}
