#version 150

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:pixel_look_frag.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:zone_fx.glsl>

// CHARGE CORE: power gathering at a hand or weapon. One camera-facing quad, 3 x 3 blocks.
// r = stage 0..3, g = seed, b = 0, a = release step 0..15 (0 = still charging).
// Asymmetry: the core is a faceted lump that changes shape in held frames, shards arrive one by one,
// mostly from below, each on its own clock.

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
    int stage = min(data.r, 3);
    uint seed = z_seed(data.g);
    float ticks = px_ticks(GameTime);
    vec2 t = z_texel(blockUv);
    int shade = -1;

    // Shards: 4 at the first stage, 10 at the last. A new direction on every trip.
    int count = data.a > 0 ? 0 : 4 + stage * 2;
    for (int i = 0; i < count; i++) {
        float trip = 9.0 + floor(8.0 * asy_rand(i, seed + 1u));
        float clock = floor(ticks) + floor(trip * asy_rand(i, seed + 2u));
        int cycle = int(floor(clock / trip));
        float k = mod(clock, trip) / trip;
        float a = asy_rand(ivec2(i, cycle), seed + 3u);
        a = a < 0.7 ? mix(-2.9, -0.25, a / 0.7) : mix(-0.25, 3.4, (a - 0.7) / 0.3);
        vec2 dir = vec2(cos(a), sin(a));
        float far = mix(13.0, 22.0, asy_rand(ivec2(i, cycle), seed + 4u)) * (1.0 - k * k);
        vec2 q = t - floor(dir * far);
        float along = dot(q, dir);
        float across = abs(dot(q, vec2(-dir.y, dir.x)));
        float len = mix(1.0, 5.0, k);
        if (far > 2.0 && along > -0.8 && along < len && across < 0.75) shade = max(shade, along < 1.5 ? 2 : 1);
    }

    // Core: a broken lump with flat facets, not a ball. New outline every 4 ticks.
    float size[4] = float[4](1.8, 3.2, 4.8, 6.4);
    uint look = seed + uint(asy_flicker(ticks, 1, 4.0, seed) * 4.0) * 37u;
    float radius = size[stage];
    if (data.a > 0) radius *= data.a < 3 ? 1.6 : 1.6 - 0.25 * float(data.a - 2);
    vec2 d = t + vec2(0.15, 0.25) * radius * asy_rand(5, look);
    vec3 facet = asy_sector(asy_turn(d), 6 + stage / 2, 0.80, look);
    int id = int(facet.x), sides = 6 + stage / 2;
    // Straight edge between two corners at different distances.
    float r0 = radius * mix(0.65, 1.35, asy_rand(id, look + 7u));
    float r1 = radius * mix(0.65, 1.35, asy_rand((id + 1) % sides, look + 7u));
    float arc = facet.z * 6.2832;
    float a = facet.y * arc;
    float edge = r0 * r1 * sin(arc) / max(r0 * sin(a) + r1 * sin(arc - a), 0.001);
    if (length(d) < edge || length(t) < 0.8) {
        shade = 1 + int(asy_rand(id, look + 9u) * 2.0);                  // each facet is one flat step
        vec2 h = d - radius * vec2(-0.22, 0.28);                          // hot spot, off centre, cut square
        if (max(abs(h.x) * 1.3, abs(h.y) + 0.3 * h.x) < radius * 0.42) shade = 3;
        if (stage == 0) shade = 2;
    }
    // From stage 2 loose chips hang around it at uneven distances.
    if (stage >= 2 && data.a == 0 && shade < 0) {
        int chip = asy_shards(t, vec2(0.7, 0.7), radius * 2.6, 0.5, 4, 1 + stage, look);
        if (chip > 0) shade = 2;
    }
    if (data.a > 0 && shade >= 0 && !asy_alive(asy_order(t, 3.0, seed + 60u), float(data.a) / 10.0)) discard;
    if (shade < 0) discard;
    paint(shade);
}
