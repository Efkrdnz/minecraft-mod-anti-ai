#version 150

#moj_import <examplemod:drawn_shape.glsl>

// A tear in the world on an upright quad: jagged silhouette, flat dark inside, scene pulled in
// at the rim. The widest point sits below the middle and the two rims are not the same.

uniform sampler2D SceneSampler;
uniform sampler2D SceneDepthSampler;
uniform vec2 Texels;       // e.g. 32 x 48 for a 2 x 3 block quad
uniform float Open;        // half width in texels at the widest point, stepped 0..8
uniform float Frame;       // whole number, +1 every 3 ticks
uniform float Seed;
uniform vec3 Ramp0;        // inside, darkest
uniform vec3 Ramp1;
uniform vec3 Ramp2;        // weak rim
uniform vec3 Ramp3;        // strong rim

in vec2 quadUv;
out vec4 fragColor;

void main() {
    vec2 t = quadUv * Texels;
    mat2 texelsPerPixel = mat2(dFdx(t), dFdy(t));
    ivec2 cell = ivec2(floor(t));
    uint seed = uint(Seed);

    // Centre line: straight pieces of 5 rows between random points.
    int piece = cell.y / 5;
    float f = float(cell.y - piece * 5) / 5.0;
    float bend = mix(asy_rand(piece, seed + 1u), asy_rand(piece + 1, seed + 1u), f) - 0.5;
    float centre = Texels.x * 0.5 + floor(bend * 9.0);

    float h = (float(cell.y) + 0.5) / Texels.y;
    float taper = h < 0.38 ? h / 0.38 : (1.0 - h) / 0.62;
    float x = float(cell.x) + 0.5 - centre;
    uint isRight = x > 0.0 ? 1u : 0u;
    float w = floor(Open * taper * (0.6 + 0.7 * asy_rand(cell.y / 3, seed + 2u + isRight)) + 0.5);
    if (w < 1.0) discard;
    float d = abs(x) - w;

    if (d < 0.0) {
        // Inside: two dark tones in slow blocks and a few rare lit texels.
        float n = asy_rand(ivec2(cell.x >> 1, (cell.y + int(Frame)) >> 2), seed + 4u);
        vec3 c = n < 0.3 ? Ramp1 : Ramp0;
        if (asy_rand(cell, seed + 20u + uint(Frame) / 4u) < 0.012) c = Ramp3;
        fragColor = vec4(c, 1.0);
        return;
    }
    if (d < 1.0) {
        bool gap = asy_rand(cell.y >> 1, seed + 5u + isRight) < (isRight == 1u ? 0.45 : 0.15);
        if (!gap) {
            fragColor = vec4(isRight == 1u ? Ramp2 : Ramp3, 1.0);
            return;
        }
    }
    float pull = d < 2.0 ? 3.0 : (d < 4.0 ? 1.0 : 0.0);
    if (pull < 0.5 || asy_rand(cell.y >> 1, seed + 8u + isRight) < 0.25) discard;

    vec2 off = vec2(x > 0.0 ? pull : -pull, 0.0);
    vec2 px = vec2(0.0);
    if (abs(determinant(texelsPerPixel)) > 1e-6) px = inverse(texelsPerPixel) * off;
    px = clamp(px, vec2(-96.0), vec2(96.0));
    ivec2 size = textureSize(SceneSampler, 0);
    ivec2 here = ivec2(gl_FragCoord.xy);
    ivec2 q = clamp(here + ivec2(floor(px + 0.5)), ivec2(0), size - 1);
    if (texelFetch(SceneDepthSampler, q, 0).r < gl_FragCoord.z) q = here;
    fragColor = vec4(texelFetch(SceneSampler, q, 0).rgb * 0.9, 1.0);
}
