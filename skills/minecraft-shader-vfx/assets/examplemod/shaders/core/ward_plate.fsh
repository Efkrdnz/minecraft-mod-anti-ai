#version 150

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:pixel_look_frag.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:zone_fx.glsl>

// WARD PLATE: one flat plate of a shield made of loose plates. No sphere.
// r = open step 0..15 + hit step * 16, g = seed, b = half width in texels (+128 = edge only,
// for plates in front of your own eyes), a = half height in texels.
// Asymmetry: every plate has its own size and four different corner cuts, light comes from the
// upper left only, the glint visits plates in no fixed order.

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
    int open = data.r & 15;
    int hit = data.r >> 4;
    uint seed = z_seed(data.g);
    bool edgeOnly = (data.b & 128) != 0;
    vec2 size = vec2(data.b & 127, data.a);
    float ticks = px_ticks(GameTime);

    vec2 t = z_texel(blockUv);
    vec2 gap = size - abs(t);
    int corner = (t.x > 0.0 ? 1 : 0) + (t.y > 0.0 ? 2 : 0);
    float cut = asy_pick(corner, 0.0, 0.7 * min(size.x, size.y), seed);
    float slope = asy_pick(corner + 8, 0.5, 1.6, seed);
    float inside = min(min(gap.x, gap.y), (gap.x * slope + gap.y - cut) * 0.7);
    float worn = asy_chip(t, inside, 2.0, seed);
    if (worn <= 0.0) discard;

    // Draws itself in from one corner, clump by clump. The same order runs backwards to close.
    vec2 from = vec2(asy_rand(1, seed) < 0.5 ? -1.0 : 1.0, -1.0);
    float along = 0.5 + 0.25 * dot(t / size, from) * -1.0;
    float order = asy_order_along(asy_order(t, 4.0, seed), along, 0.6);
    if (asy_alive(order, float(open) / 15.0)) discard;

    bool upperLeft = t.y / size.y - t.x / size.x > 0.1;
    int shade = -1;
    // The shaded side gets a heavy outline: that is what separates the plate from grass.
    if (worn < 1.1 || (worn < 2.6 && !upperLeft)) shade = upperLeft ? 2 : 0;
    if (worn < 1.1 && upperLeft && asy_noise(t, 5.0, seed + 3u) > 0.62) shade = 3;

    if (edgeOnly) {
        if (shade < 0 || asy_noise(t, 4.0, seed + 9u) < 0.42) discard;
        paint(min(shade, 2));
        return;
    }

    // Body: solid, with one or two windows broken out so the player stays visible.
    if (shade < 0) {
        float window = asy_even(asy_noise(t, 7.0, seed + 4u));
        float solid = asy_pick(22, 0.60, 0.80, seed);
        bool hole = window > solid;
        if (!hole) shade = asy_even(asy_noise(t, 5.0, seed + 6u)) > 0.78 ? 0 : 1;
        else if (window < solid + 0.07 && upperLeft) shade = 2;
        vec2 grain = vec2(t.x + t.y, (t.y - t.x) * 0.28);
        if (!hole && asy_even(asy_noise(grain, 3.0, seed + 5u)) > 0.86) shade = 2;
        // Glint: a two texel band crosses one plate now and then.
        float turnLength = asy_pick(20, 53.0, 97.0, seed);
        float cycle = floor(ticks / turnLength);
        if (asy_rand(int(cycle), seed + 21u) < 0.45) {
            float at = floor(mod(ticks, turnLength) / 2.0) * 3.0 - size.x - size.y;
            if (abs(t.x - t.y * 0.6 - at) < 1.6 && !hole) shade = 2;
        }
    }

    // Hit: cracks run out of an off-centre point, then the clumps around it burn off.
    if (hit > 0) {
        vec2 point = floor(size * vec2(asy_pick(30, -0.5, 0.5, seed), asy_pick(31, -0.4, 0.4, seed)));
        vec2 d = asy_warp(t, 4.0, 1.5, seed + uint(hit > 2 ? 1 : 0)) - point;
        float len = length(d);
        vec3 s = asy_sector(asy_turn(d), 6, 0.85, seed + 40u);
        float reach = (hit < 3 ? 0.55 : 1.5) * mix(4.0, 15.0, asy_rand(int(s.x), seed + 41u));
        float off = s.y * s.z * 6.2832 * len;
        if (off < 1.1 && len < reach) shade = hit < 4 ? 3 : 2;
        if (hit < 3 && len < 3.0 + 3.0 * asy_noise(t, 3.0, seed + 43u)) shade = 3;
        if (hit > 3 && shade >= 0 && !asy_alive(asy_order(t, 4.0, seed + 47u), float(hit - 3) / 8.0)) shade = min(shade, 1);
    }
    if (shade < 0) discard;
    paint(shade);
}
