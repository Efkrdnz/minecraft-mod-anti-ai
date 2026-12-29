#version 150

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:pixel_look_frag.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:zone_fx.glsl>

// AURA FLAME: one upright card of a power aura. Use 5 to 7 cards of different size.
// r = strength 0..15, g = seed, b = half width in texels, a = height in texels.
// Asymmetry: cards differ, the tongues lean, the hot rim is only on one side of each tongue.
// Tall cards stand behind the body and are solid. Short cards stand in front and are only an outline.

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
    float power = float(data.r & 15) / 15.0;
    uint seed = z_seed(data.g);
    vec2 t = z_texel(blockUv);
    float halfWidth = float(data.b);
    float tall = float(data.a) * mix(0.35, 1.0, power);
    float ticks = px_ticks(GameTime);
    float frame = px_frame(ticks, 2.0, float(data.g & 1));

    // Rises by whole texels, 2 or 3 per frame depending on the card.
    float rise = floor(frame * asy_pick(1, 1.6, 2.7, seed));
    float lean = asy_pick(2, -0.22, 0.22, seed) + 0.05 * (asy_flicker(ticks, 0, 9.0, seed) - 0.5);
    float x = t.x - floor(lean * t.y);
    float up = t.y / tall;

    vec2 field = vec2(x, (t.y - rise) * 0.42);
    float n = asy_noise(field, 4.0, seed + 5u) * 0.65 + asy_noise(field, 8.0, seed + 6u) * 0.35;
    float side = abs(x + 0.15 * halfWidth) / halfWidth;
    float body = n + 0.80 - up * 0.88 - side * side * 0.75;
    if (up > 1.0 || body < 0.50) discard;

    float before = asy_noise(field - vec2(1.5, 0.0), 4.0, seed + 5u);
    bool hotSide = before < n - 0.03;
    float edge = body - 0.50;
    bool inFront = data.a < 18;
    if (inFront && edge > 0.13) discard;
    // Dark skin, then a hot band on one side only, then a calm inside with long dark licks.
    int shade = edge < 0.05 ? 1 : (edge < 0.22 ? (hotSide ? 3 : 2) : 1);
    if (edge >= 0.22 && asy_noise(field, 5.0, seed + 8u) > 0.56) shade = 0;
    if (up > 0.60) shade = min(shade, 2);
    if (up > 0.80) shade = min(shade, 1);
    paint(shade);
}
