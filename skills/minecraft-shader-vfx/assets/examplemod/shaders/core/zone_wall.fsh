#version 150

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:pixel_look_frag.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:zone_fx.glsl>

// ZONE WALL: loose strips that stand on the rim of a zone, knee to waist high.
// r = open step 0..15, g = seed, b = half length in texels, a = height in texels.
// Asymmetry: strips have their own length and height, about a third of the rim has none, one end is always lower, and
// single streaks break off upwards at different times.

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
    float ticks = px_ticks(GameTime);
    float frame = px_frame(ticks, 3.0, float(data.g % 3));
    vec2 t = z_texel(blockUv);
    float ends = 1.0 - pow(abs(t.x) / float(data.b), 3.0);
    ends *= 0.45 + 0.55 * clamp(0.5 + t.x / float(data.b) * (asy_rand(9, seed) < 0.5 ? -0.8 : 0.8), 0.0, 1.0);

    // Streaks one or two texels wide. A new set of heights every third frame.
    float wide = asy_rand(int(floor(t.x / 6.0)), seed + 1u) < 0.35 ? 2.0 : 1.0;
    int col = int(floor(t.x / wide));
    float swell = asy_noise(vec2(t.x, floor(frame / 3.0) * 5.0), 6.0, seed + 2u);
    float top = float(data.a) * open * ends * mix(0.15, 1.0, swell) * mix(0.45, 1.0, asy_rand(col, seed + 3u));
    if (asy_rand(col, seed + 4u) < 0.38) top = min(top, 2.0);

    int shade = -1;
    if (t.y < top) shade = t.y < top * 0.35 ? 2 : (t.y < top * 0.75 ? 1 : 0);
    // Crumbs: a short dash leaves the streak and climbs.
    float own = 9.0 + floor(8.0 * asy_rand(col, seed + 5u));
    float at = top + 1.0 + mod(frame + own * asy_rand(col, seed + 6u), own);
    if (asy_rand(col, seed + 7u) < 0.16 && t.y > at && t.y < at + 2.0 && t.y < float(data.a)) shade = 1;
    if (shade < 0) discard;
    paint(shade);
}
