#version 150

#moj_import <examplemod:drawn_shape.glsl>

// Shockwave on the finished picture: square chunks of the scene jump outward by whole big pixels.
// Asymmetry: uneven wedges, each with its own radius, and about one in five missing.

uniform sampler2D SceneSampler;
uniform float PixelSize;   // screen pixels per big pixel, e.g. 4 at 1080p
uniform vec2 Center;       // 0..1, origin bottom left
uniform float Chunk;       // big pixels per chunk, 2 to 5
uniform float Radius;      // big pixels
uniform float Width;       // big pixels
uniform float Push;        // big pixels, whole number, 0 = off
uniform float Seed;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    ivec2 size = textureSize(SceneSampler, 0);
    vec2 frag = texCoord * vec2(size);
    ivec2 cell = ivec2(floor(frag / PixelSize));
    ivec2 tile = ivec2(floor(vec2(cell) / Chunk));
    vec2 p = (vec2(tile) + 0.5) * Chunk - Center * vec2(size) / PixelSize;
    uint seed = uint(Seed);

    float turn = asy_turn(p);
    int k = int(asy_sector(turn, 13, 0.8, seed).x);
    float r = Radius * mix(0.75, 1.2, asy_rand(k, seed + 1u));
    r += (asy_rand(tile, seed) - 0.5) * Chunk;
    float behind = r - length(p);
    float w = Width * mix(0.6, 1.4, asy_rand(k, seed + 2u));
    bool missing = asy_rand(k, seed + 3u) < 0.2;

    vec2 offset = vec2(0.0);
    float shade = 1.0;
    if (!missing && behind > 0.0 && behind < w) {
        bool front = behind < w * 0.4;
        float push = front ? Push : ceil(Push * 0.34);
        // 16 directions only, then whole big pixels.
        float dir = floor(turn * 16.0 + 0.5) / 16.0 * 6.2831853;
        offset = -floor(vec2(cos(dir), sin(dir)) * push + 0.5) * PixelSize;
        shade = behind < Chunk ? 1.35 : (front ? 1.12 : 0.82);
    }

    ivec2 q = clamp(ivec2(floor(frag + offset)), ivec2(0), size - 1);
    fragColor = vec4(min(texelFetch(SceneSampler, q, 0).rgb * shade, 1.0), 1.0);
}
