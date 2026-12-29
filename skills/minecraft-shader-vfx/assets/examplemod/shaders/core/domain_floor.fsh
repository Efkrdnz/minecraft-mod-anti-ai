#version 150

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:pixel_look_frag.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:zone_fx.glsl>

// DOMAIN FLOOR: covers the real ground inside a domain. Opaque.
// r = spread so far 0..255, g = seed, b = radius in 1/8 blocks, a = break step 0..15.
// Asymmetry: the front runs ahead in some directions, slabs have unequal sizes and broken joints.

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
    float radius = float(data.b) * 2.0;
    float spread = float(data.r) / 255.0;
    float ticks = px_ticks(GameTime);
    vec2 t = z_texel(blockUv);
    float len = length(t);
    if (len > radius) discard;

    float turn = asy_turn(t);
    float lead = mix(0.55, 1.35, asy_around(turn, 5, seed + 1u)) + 0.25 * (asy_noise(t, 7.0, seed + 2u) - 0.5);
    float front = radius * 1.9 * spread * lead - len;
    if (front < 0.0) discard;
    if (data.a > 0 && !asy_alive(asy_order(t, 9.0, seed + 3u), float(data.a) / 15.0)) discard;

    // Slabs: rows of unequal depth, each row cut at its own places.
    float r0 = floor(t.y / 18.0);
    float cutRow = 5.0 + floor(9.0 * asy_rand(int(r0), seed + 4u));
    float inRow = t.y - r0 * 18.0;
    bool lower = inRow < cutRow;
    int row = int(r0) * 2 + (lower ? 0 : 1);
    float slabLen = mix(13.0, 41.0, asy_rand(row, seed + 5u));
    float sx = t.x + 97.0 * asy_rand(row, seed + 6u);
    int slab = int(floor(sx / slabLen));
    float jx = sx - float(slab) * slabLen;
    float jy = lower ? inRow : inRow - cutRow;
    ivec2 slabId = ivec2(slab, row);

    int shade = asy_rand(slabId, seed + 7u) < 0.22 ? 1 : 0;
    bool joint = jx < 1.0 || jy < 1.0;
    if (joint && asy_noise(t, 6.0, seed + 8u) > 0.42) shade = shade == 1 ? 0 : 1;
    // Scuffs on some slabs, and now and then one slab catches light along one joint.
    if (!joint && asy_rand(slabId, seed + 9u) < 0.3 && asy_noise(vec2(t.x * 0.3, t.y), 3.0, seed + 10u) > 0.74) shade = 1;
    if (jy < 1.0 && asy_flicker(ticks, slab * 13 + row, 19.0, seed) > 0.93) shade = 2;
    if (spread < 1.0 && front < 2.5) shade = front < 1.2 ? 3 : 2;
    paint(shade);
}
