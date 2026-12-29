#version 150

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:pixel_look_frag.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:zone_fx.glsl>

// SUMMON CURTAIN: one upright strip of torn stuff that rises around something arriving.
// r = risen 0..15 + torn 0..15 * 16, g = seed, b = half width in texels, a = height in texels.
// Asymmetry: 5 strips of different size and delay, ragged top, holes stretched upwards.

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
    float risen = float(data.r & 15) / 15.0;
    float torn = float(data.r >> 4) / 15.0;
    uint seed = z_seed(data.g);
    float ticks = px_ticks(GameTime);
    vec2 t = z_texel(blockUv);
    vec2 size = vec2(data.b, data.a);
    float sway = floor(2.0 * asy_noise(vec2(t.y - floor(ticks / 2.0) * 2.0, 0.0), 11.0, seed + 1u));
    float x = t.x - sway * step(6.0, t.y);

    float top = size.y * risen * mix(0.40, 1.0, asy_noise(vec2(x, 0.0), 4.0, seed + 2u));
    float narrow = size.x * mix(1.0, 0.45, t.y / size.y) - 2.0 * asy_noise(vec2(t.y, 40.0), 5.0, seed + 3u);
    if (t.y > top || abs(x) > narrow) discard;

    vec2 cloth = vec2(x, (t.y - floor(ticks / 2.0) * 1.0) * 0.18);
    float n = asy_noise(cloth, 3.0, seed + 4u);
    if (n > mix(0.72, 0.50, t.y / size.y)) discard;                      // long holes
    if (!asy_alive(asy_order_along(asy_order(t, 5.0, seed), t.y / size.y, 0.6), torn)) discard;

    int shade = n < 0.30 ? 0 : 1;
    if (abs(x) > narrow - 1.2 && x < 0.0) shade = 2;
    if (t.y > top - 2.0 && risen < 1.0) shade = 3;
    if (t.y < 3.0 && risen > 0.0) shade = max(shade, 2);
    paint(shade);
}
