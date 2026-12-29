#version 150

#moj_import <examplemod:drawn_shape.glsl>

// Impact frame: the scene in three flat tones with ink outlines and a few uneven speed wedges.
// Hold it for 2 ticks, once. It is a drawing, not a flash: keep Paper well below white.

uniform sampler2D SceneSampler;
uniform float PixelSize;
uniform vec2 Center;
uniform float Seed;
uniform float Clear;       // big pixels around Center without wedges
uniform float Low;         // luma below this = Ink, e.g. 0.28
uniform float High;        // luma above this = Paper, e.g. 0.55
uniform vec3 Ink;
uniform vec3 Mid;
uniform vec3 Paper;

in vec2 texCoord;
out vec4 fragColor;

float cellLuma(ivec2 cell, ivec2 size) {
    ivec2 q = clamp(ivec2((vec2(cell) + 0.5) * PixelSize), ivec2(0), size - 1);
    return dot(texelFetch(SceneSampler, q, 0).rgb, vec3(0.3, 0.59, 0.11));
}

void main() {
    ivec2 size = textureSize(SceneSampler, 0);
    ivec2 cell = ivec2(floor(texCoord * vec2(size) / PixelSize));
    uint seed = uint(Seed);

    float l = cellLuma(cell, size);
    float dx = abs(l - cellLuma(cell + ivec2(1, 0), size));
    float dy = abs(l - cellLuma(cell - ivec2(0, 1), size));
    vec3 color = l < Low ? Ink : (l < High ? Mid : Paper);
    if (max(dx, dy) > 0.16) color = Ink;

    vec2 p = vec2(cell) + 0.5 - Center * vec2(size) / PixelSize;
    int k = int(asy_sector(asy_turn(p), 67, 0.8, seed).x);
    float start = Clear * mix(0.8, 2.6, asy_rand(k, seed + 1u));
    if (asy_rand(k, seed + 2u) < 0.26 && length(p) > start) {
        color = asy_rand(k, seed + 3u) < 0.6 ? Ink : Paper;
    }
    fragColor = vec4(color, 1.0);
}
