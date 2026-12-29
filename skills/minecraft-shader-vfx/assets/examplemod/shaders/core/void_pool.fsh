#version 150

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:pixel_look_frag.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:zone_fx.glsl>

// VOID POOL: a hole or shadow lying on the ground, with depth below it.
// r = open step 0..15, g = seed, b = radius in 1/8 blocks, a = unused.
// Asymmetry: a lopsided puddle with 3 to 5 fingers of different length, never a disc.

uniform vec3 Ramp0;     // darkest
uniform vec3 Ramp1;
uniform vec3 Ramp2;
uniform vec3 Ramp3;     // brightest, used on few texels
uniform float GameTime;
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in vec2 blockUv;
in vec3 viewPos;
in vec2 soft;
flat in ivec4 data;

out vec4 fragColor;

void paint(int shade) {
    vec3 c = px_ramp4(shade, Ramp0, Ramp1, Ramp2, Ramp3);
    c = px_fog(c, px_fog_amount(length(viewPos), FogStart, FogEnd), FogColor);
    fragColor = vec4(c, 1.0) * ColorModulator;
}

void main() {
    float open = float(data.r & 15) / 15.0;
    uint seed = z_seed(data.g);
    float radius = float(data.b) * 2.0;
    float ticks = px_ticks(GameTime);
    vec2 t = z_texel(blockUv);
    vec2 d = asy_warp(t, 6.0, 1.0, seed) - floor(radius * vec2(0.10, -0.07));
    float turn = asy_turn(d);

    float body = radius * open * mix(0.34, 0.92, asy_around(turn, 4, seed + 1u));
    // Fingers come after the body and creep back first.
    float reachOut = clamp(open * 2.0 - 0.9, 0.0, 1.0);
    float bent = turn + 0.05 * (asy_noise(vec2(length(d), 0.0), 9.0, seed + 2u) - 0.5);
    body = max(body, asy_burst(fract(bent), 7, 0.0, radius * reachOut, seed + 3u));
    // The rim shifts by one texel here and there, each stretch on its own beat.
    vec3 stretch_ = asy_sector(turn, 9, 0.8, seed + 4u);
    if (asy_flicker(ticks, int(stretch_.x), 7.0, seed) > 0.7) body -= 1.0;
    float inside = body - length(d);
    if (inside <= 0.0) discard;

    int shade = z_void(blockUv, viewPos, ticks, seed);
    float rim = asy_lean(d, vec2(-0.6, 0.8), 1.0, 2.4);
    if (inside < rim) shade = inside < 1.0 ? 2 : 1;
    if (inside < 1.0 && asy_gaps(turn, 6, 0.30, seed + 6u) < 0.5) shade = 0;
    if (open < 1.0 && inside < 1.0) shade = 3;
    paint(shade);
}
