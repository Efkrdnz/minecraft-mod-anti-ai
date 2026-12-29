// drawn_shape.glsl - irregular shapes on a texel grid, for #version 150 core shaders.
// Put it at assets/<modid>/shaders/include/drawn_shape.glsl and write, after #version:
//     #moj_import <examplemod:drawn_shape.glsl>
//
// UNITS: everything is in TEXELS, not UV.
//   t = snapped texel centre, e.g. vec2 t = floor(uv * GRID) + 0.5;   (GRID = 32.0, 48.0 ...)
//   d = t - centre, also in texels
//   turn = angle as 0..1, 0 on +x.  aim = the caster's aim in the same axes as d.
//   seed = one uint per cast. Add a different small number per use: seed + 1u, seed + 2u ...
// Snap FIRST, then call these. Never feed them raw uv: the result would not be pixels.
#ifndef ASY_DRAWN_SHAPE
#define ASY_DRAWN_SHAPE

// ---------------------------------------------------------------- random numbers
// Integer hash. No sin(): fract(sin(x) * 43758.5) differs between GPUs.
// (Finalizer constants are from MurmurHash3, which its author put in the public domain.)
uint asy_mix(uint h) {
    h ^= h >> 16; h *= 0x85ebca6bu;
    h ^= h >> 13; h *= 0xc2b2ae35u;
    return h ^ (h >> 16);
}

// 0 <= result < 1
float asy_rand(int n, uint seed) {
    return float(asy_mix(uint(n) * 0x9e3779b1u + asy_mix(seed)) >> 8) / 16777216.0;
}

float asy_rand(ivec2 c, uint seed) {
    uint h = asy_mix(uint(c.y) * 0x9e3779b1u + asy_mix(seed));
    return float(asy_mix(uint(c.x) * 0x9e3779b1u + h) >> 8) / 16777216.0;
}

// One value for the whole cast, between lo and hi. Different n = different property.
float asy_pick(int n, float lo, float hi, uint seed) {
    return mix(lo, hi, asy_rand(n, seed ^ 0x5bd1e995u));
}

// ---------------------------------------------------------------- noise
// Value noise with blobs about `cell` texels wide. Use cell >= 3.0: below that it is static.
// Results crowd around 0.5. For thresholds use asy_even() on it.
float asy_noise(vec2 t, float cell, uint seed) {
    vec2 g = t / cell;
    ivec2 i = ivec2(floor(g));
    vec2 f = fract(g);
    f = f * f * (3.0 - 2.0 * f);
    float a = mix(asy_rand(i, seed), asy_rand(i + ivec2(1, 0), seed), f.x);
    float b = mix(asy_rand(i + ivec2(0, 1), seed), asy_rand(i + ivec2(1, 1), seed), f.x);
    return mix(a, b, f.y);
}

// Spreads asy_noise() so that "n > 0.3" keeps close to 70 percent of the texels.
float asy_even(float n) {
    return smoothstep(0.025, 0.975, n);
}

// ---------------------------------------------------------------- angle
float asy_turn(vec2 d) {
    if (dot(d, d) < 1e-6) return 0.0;
    return fract(atan(d.y, d.x) / 6.28318530718);
}

// Cuts the circle into `count` pieces of UNEQUAL width.
// jitter 0 = even clock steps, 0.8 = clearly uneven. Keep it at 0.9 or less.
// Returns x: piece number, y: position inside the piece 0..1, z: its width in turns.
vec3 asy_sector(float turn, int count, float jitter, uint seed) {
    float x = fract(turn) * float(count);
    int i = int(floor(x));
    float lo = float(i) + jitter * (asy_rand(i % count, seed) - 0.5);
    float hi = float(i + 1) + jitter * (asy_rand((i + 1) % count, seed) - 0.5);
    if (x < lo) {
        hi = lo;
        i -= 1;
        lo = float(i) + jitter * (asy_rand((i + count) % count, seed) - 0.5);
    } else if (x >= hi) {
        lo = hi;
        i += 1;
        hi = float(i + 1) + jitter * (asy_rand((i + 1) % count, seed) - 0.5);
    }
    return vec3(float((i + count) % count), (x - lo) / (hi - lo), (hi - lo) / float(count));
}

// Smooth value around the circle, closed at the seam, with bumps of unequal width.
// 3 to 5 lobes read as drawn. 8 or more read as a gear.
float asy_around(float turn, int lobes, uint seed) {
    vec3 s = asy_sector(turn, lobes, 0.8, seed);
    int id = int(s.x);
    float f = s.y * s.y * (3.0 - 2.0 * s.y);
    return mix(asy_rand(id, seed + 71u), asy_rand((id + 1) % lobes, seed + 71u), f);
}

// 1 = ink, 0 = gap. About `count` breaks of unequal length, some of them missing.
// share = part of the circle that is open, 0.1 to 0.35.
float asy_gaps(float turn, int count, float share, uint seed) {
    vec3 s = asy_sector(turn, count, 0.8, seed);
    float open = 2.0 * share * asy_rand(int(s.x), seed + 13u);
    if (open < 0.25 * share) open = 0.0;
    return step(open, s.y);
}

// ---------------------------------------------------------------- bias
// back..front multiplier: `front` where d points along aim, `back` behind it.
float asy_lean(vec2 d, vec2 aim, float back, float front) {
    if (dot(d, d) < 1e-6 || dot(aim, aim) < 1e-6) return 0.5 * (back + front);
    return mix(back, front, 0.5 + 0.5 * dot(normalize(d), normalize(aim)));
}

// Distance 0..1 whose zero point sits at `focus` (texels from centre) while 1 stays on the
// circle of `radius`. Replaces length(d) / radius. Keep length(focus) under 0.8 * radius.
float asy_offcentre(vec2 d, float radius, vec2 focus) {
    vec2 q = d - focus;
    float a = radius * radius - dot(focus, focus);
    float b = dot(q, focus);
    return (b + sqrt(b * b + a * dot(q, q))) / a;
}

// ---------------------------------------------------------------- warp
// Moves a texel by up to `amount` whole texels and lands on a texel centre again.
// 1 to 2 texels on a 32 grid is enough. Above 12 percent of the shape it melts.
vec2 asy_warp(vec2 t, float cell, float amount, uint seed) {
    vec2 n = vec2(asy_even(asy_noise(t, cell, seed + 31u)),
                  asy_even(asy_noise(t, cell, seed + 57u)));
    return floor(t + (n * 2.0 - 1.0) * amount) + 0.5;
}

// ---------------------------------------------------------------- shapes
// Ring with wandering radius and uneven thickness, both in texels.
// rough = how far the radius wanders: 0.04 to 0.1 of the radius.
// Returns x: 1 inside the ink, y: 0 at the inner edge .. 1 at the outer edge, z: width there.
vec3 asy_ring(vec2 d, float radius, float thick, float rough, uint seed) {
    float turn = asy_turn(d);
    float outer = radius + rough * (2.0 * asy_around(turn, 5, seed + 3u) - 1.0);
    float w = max(1.5, thick * mix(0.35, 1.65, asy_around(turn, 3, seed + 5u)));
    float across = (length(d) - (outer - w)) / w;
    return vec3(step(0.0, across) * step(across, 1.0), clamp(across, 0.0, 1.0), w);
}

// Outline radius of a burst: spikes with their own width, length and lean.
// One spike is the hero and reaches rMax. The others stay between 25 and 75 percent.
// Inside the burst when length(d) < result.
float asy_burst(float turn, int count, float rMin, float rMax, uint seed) {
    vec3 s = asy_sector(turn, count, 0.8, seed);
    int id = int(s.x);
    int hero = int(asy_rand(9001, seed) * float(count));
    float len = id == hero ? 1.0 : mix(0.25, 0.75, asy_rand(id, seed + 17u));
    float tip = mix(0.25, 0.75, asy_rand(id, seed + 19u));
    float tri = s.y < tip ? s.y / tip : (1.0 - s.y) / (1.0 - tip);
    return rMin + (rMax - rMin) * len * tri;
}

// Bites into an edge. inside = texels from the edge, positive inside the shape.
// Returns the new inside value; draw where it is > 0. depth 1 to 3 texels.
float asy_chip(vec2 t, float inside, float depth, uint seed) {
    return inside - depth * step(0.62, asy_even(asy_noise(t, 3.0, seed + 23u)));
}

// Debris: shard 0 is big, 1 to 3 are medium, the rest small. Draws shards first .. first+count-1,
// so a second group with another clock can take the next numbers and add no second hero.
// Returns 0 for empty, 1 = big, 2 = medium, 3 = small: give each size its own palette step.
// travel = texels flown so far, spread = half angle of the cone around aim, in turns (0.5 = all round).
int asy_shards(vec2 d, vec2 aim, float travel, float spread, int first, int count, uint seed) {
    float base = atan(aim.y, aim.x);
    for (int i = first; i < first + count; i++) {
        float size = i == 0 ? 4.4 : (i < 4 ? 3.0 : 1.9);
        float a = base + (asy_rand(i, seed + 41u) * 2.0 - 1.0) * spread * 6.28318530718;
        float lane = (float((i * 2) % 5) + asy_rand(i, seed + 43u)) / 5.0;     // keeps them apart
        float far = travel * (i == 0 ? 0.45 : (i < 4 ? mix(0.4, 0.95, lane) : mix(0.65, 1.1, lane)));
        vec2 q = d - floor(vec2(cos(a), sin(a)) * far + 0.5);
        float r = asy_rand(i, seed + 47u) * 6.28318530718;
        q = vec2(cos(r) * q.x + sin(r) * q.y, cos(r) * q.y - sin(r) * q.x);
        float slim = mix(0.35, 0.8, asy_rand(i, seed + 53u));     // leaning triangle, a chip of stone
        if (q.x > -0.6 * size && abs(q.y) < slim * (size - q.x)) return i == 0 ? 1 : (i < 4 ? 2 : 3);
    }
    return 0;
}

// ---------------------------------------------------------------- erosion
// Order in which texels disappear, 0 first .. 1 last, in clumps about `cell` texels wide.
float asy_order(vec2 t, float cell, uint seed) {
    float n = mix(asy_noise(t, cell, seed + 61u), asy_noise(t, cell * 0.5, seed + 67u), 0.25);
    return smoothstep(0.13, 0.87, n);   // evens out this exact mix; refit if you change 0.25
}

// Mixes a direction into the order. along: 0 = should go first, 1 = should go last.
float asy_order_along(float order, float along, float weight) {
    return mix(order, clamp(along, 0.0, 1.0), weight);
}

// True while the texel is still there. progress 0 keeps everything, 1 removes everything.
bool asy_alive(float order, float progress) {
    return order * 0.998 + 0.001 > progress;
}

// True for the texels that go next: use one darker (or hotter) palette step there.
bool asy_dying(float order, float progress, float band) {
    return asy_alive(order, progress) && !asy_alive(order, progress + band);
}

// ---------------------------------------------------------------- time
// Whole ticks since THIS part began. Negative = not started. Parts begin 0..maxDelay ticks late.
float asy_part_age(float ageTicks, int part, float maxDelay, uint seed) {
    return floor(ageTicks) - floor(asy_rand(part, seed + 83u) * (maxDelay + 1.0));
}

// 0..1 life of a part with its own delay and a life that differs by +-25 percent.
float asy_part_life(float ageTicks, int part, float maxDelay, float life, uint seed) {
    float own = max(1.0, floor(life * mix(0.75, 1.25, asy_rand(part, seed + 89u)) + 0.5));
    return clamp(asy_part_age(ageTicks, part, maxDelay, seed) / own, 0.0, 1.0);
}

// Replaces sin(time) for flicker: a new random value every `hold` ticks, each part on its own beat.
float asy_flicker(float ageTicks, int part, float hold, uint seed) {
    float beat = floor((floor(ageTicks) + asy_rand(part, seed + 97u) * hold) / hold);
    return asy_rand(ivec2(int(beat), part), seed + 101u);
}

// ---------------------------------------------------------------- drawn masks
// One of 8 flips and quarter turns, so one drawn mask gives 8 casts. For square masks
// with no up or down. Texels stay on the grid.
vec2 asy_orient(vec2 uv, uint seed) {
    uint k = asy_mix(seed + 103u);
    if ((k & 1u) != 0u) uv.x = 1.0 - uv.x;
    if ((k & 2u) != 0u) uv.y = 1.0 - uv.y;
    if ((k & 4u) != 0u) uv = uv.yx;
    return uv;
}

// Only mirrors across the aim axis. For slashes, trails and beams.
vec2 asy_flip_side(vec2 uv, uint seed) {
    if ((asy_mix(seed + 107u) & 1u) != 0u) uv.y = 1.0 - uv.y;
    return uv;
}

#endif
