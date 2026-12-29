#version 150

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:pixel_look_frag.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:zone_fx.glsl>

// DOMAIN SHELL: the outside of a large enclosed space. Opaque, dark, heavy.
// r = closed so far 0..255, g = seed, b = height 0..255 (interpolated), a = break step 0..15 of this patch.
// Asymmetry: closes from one side over the top, runs and hairs hang only in some places,
// breaks patch by patch in a random order.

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
    uint seed = z_seed(data.g);
    vec2 t = z_texel(blockUv);
    float ticks = px_ticks(GameTime);
    float height = clamp(z_snap(vec3(soft, 0.0), blockUv).x, 0.0, 1.0);

    float order = asy_order_along(asy_order(t, 14.0, seed), height, 0.62);
    float closed = float(data.r) / 255.0;
    if (asy_alive(order, closed)) discard;

    // Break: cracks first, then the whole patch is gone.
    if (data.a > 9) discard;
    int shade = 0;
    // Runs: long vertical stains.
    float stained = asy_even(asy_noise(t, 48.0, seed + 5u));
    if (asy_even(asy_noise(vec2(t.x + floor(t.y * 0.2), t.y * 0.16), 5.0, seed + 1u)) > 1.05 - 0.5 * stained) shade = 1;
    // Hairs: thin pale lines, in two or three patches of the shell only.
    float lot = asy_even(asy_noise(t, 60.0, seed + 2u));
    float hair = t.x + floor(5.0 * asy_noise(vec2(0.0, t.y), 11.0, seed + 3u));
    if (lot > 0.62 && mod(hair, 13.0) < 1.0 && asy_noise(vec2(t.x, t.y * 0.3), 5.0, seed + 4u) > 0.5) shade = 2;
    // A slow crawl: single clumps change step, not a scroll.
    int clump = int(floor(t.x / 5.0)) * 31 + int(floor(t.y / 4.0));
    if (shade == 1 && asy_flicker(ticks, clump, 14.0, seed) > 0.9) shade = 2;
    if (closed < 1.0 && asy_dying(1.0 - order, 1.0 - closed, 0.03)) shade = 3;
    if (data.a > 0) {
        float c = abs(asy_noise(t, 7.0, seed + 6u) - 0.5);
        if (c < 0.012 * float(data.a)) shade = 3;
    }
    paint(shade);
}
