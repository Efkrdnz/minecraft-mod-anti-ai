#version 150

#moj_import <examplemod:drawn_shape.glsl>

// Shockwave on a quad in the world. Shifts the scene behind the quad by whole world texels.
// Needs a copy of the scene colour and depth taken before the quad is drawn.

uniform sampler2D SceneSampler;
uniform sampler2D SceneDepthSampler;
uniform vec2 Texels;       // quad size in blocks * 16
uniform float Radius;      // texels
uniform float Width;       // texels
uniform float Push;        // texels, whole number
uniform float Seed;

in vec2 quadUv;
out vec4 fragColor;

void main() {
    vec2 t = quadUv * Texels;
    mat2 texelsPerPixel = mat2(dFdx(t), dFdy(t));
    ivec2 cell = ivec2(floor(t));
    vec2 p = vec2(cell) + 0.5 - Texels * 0.5;
    uint seed = uint(Seed);

    float turn = asy_turn(p);
    int k = int(asy_sector(turn, 11, 0.8, seed).x);
    float r = Radius * mix(0.78, 1.0, asy_rand(k, seed + 1u));
    r += (asy_rand(cell >> 1, seed) - 0.5) * 2.5;
    float behind = r - length(p);
    float w = Width * mix(0.6, 1.4, asy_rand(k, seed + 2u));
    if (asy_rand(k, seed + 3u) < 0.2 || behind < 0.0 || behind > w) discard;

    bool front = behind < w * 0.4;
    float shade = behind < 1.5 ? 1.4 : (front ? 1.12 : 0.82);
    float push = front ? Push : ceil(Push * 0.34);
    float dir = floor(turn * 16.0 + 0.5) / 16.0 * 6.2831853;
    vec2 off = -floor(vec2(cos(dir), sin(dir)) * push + 0.5);

    // World texels to screen pixels. Edge-on quads have no usable inverse: no shift then.
    vec2 px = vec2(0.0);
    if (abs(determinant(texelsPerPixel)) > 1e-6) px = inverse(texelsPerPixel) * off;
    px = clamp(px, vec2(-96.0), vec2(96.0));

    ivec2 size = textureSize(SceneSampler, 0);
    ivec2 here = ivec2(gl_FragCoord.xy);
    ivec2 q = clamp(here + ivec2(floor(px + 0.5)), ivec2(0), size - 1);
    // Something nearer than the quad must not be smeared into it.
    if (texelFetch(SceneDepthSampler, q, 0).r < gl_FragCoord.z) q = here;
    fragColor = vec4(min(texelFetch(SceneSampler, q, 0).rgb * shade, 1.0), 1.0);
}
