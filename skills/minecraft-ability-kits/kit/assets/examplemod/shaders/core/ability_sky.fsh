#version 150
#moj_import <examplemod:ability_fx.glsl>

// The inside of a domain: night over black water, a moon that broke, torn cloud, a low far shore. Drawn on the five faces of a cube that is blown up
// to a sphere. Every texel first works out where it lies on the sky, so nothing shows where two faces meet.
// Knob = share that is shut. data.a / 16 = how far it has broken out here, 0 to 15. After domain_sky.fsh of minecraft-shader-vfx, with a place of its own.
uniform float Face;        // 0 to 3 the sides, 4 the lid. +z is where the caster looked
uniform float Clock;       // whole ticks, for the slow things

vec3 direction(vec2 t) {
    vec2 k = tan((t / Size.x * 2.0 - 1.0) * 0.78539816);
    if (Face > 3.5) return normalize(vec3(k.x, 1.0, k.y));
    float up = tan(t.y / (Size.x * 0.5) * 0.78539816), yaw = floor(Face + 0.5) * 1.57079633;
    return normalize(vec3(cos(yaw) - k.x * sin(yaw), up, sin(yaw) + k.x * cos(yaw)));
}

void main() {
    vec2 t = floor(texel) + 0.5;
    float gone = soft.w * 255.0 / 16.0;
    uint s0 = uint(seed());
    if (gone > 5.0 && !asy_alive(asy_order(t, 11.0, s0 + 22u), (gone - 5.0) / 10.0)) discard;     // it comes down in shards
    vec3 d = direction(t);
    float R = Size.x / 1.57079633;                                       // texels in one radian
    vec2 p = Face > 3.5 ? t + 3000.0 : vec2(atan(d.x, d.z), asin(d.y)) * R;
    if (Knob < 1.0 && asy_alive(asy_order_along(asy_order(Face > 3.5 ? t : p, 12.0, s0), d.y, 0.55), Knob)) discard;

    // ---- where the moon is: beside the caster's view, never on it
    float beside = (asy_rand(7, s0) < 0.5 ? -1.0 : 1.0) * mix(0.30, 0.44, asy_rand(8, s0)), high = 0.39;
    vec3 m = vec3(sin(beside) * cos(high), sin(high), cos(beside) * cos(high)), mx = normalize(vec3(m.z, 0.0, -m.x)), my = cross(m, mx);
    vec2 q = dot(d, m) > 0.3 ? vec2(dot(d, mx), dot(d, my)) * R : vec2(9999.0);
    float big = R * 0.205, off = length(q);

    int c = 0;
    // ---- stars, only where the dark is open
    float open = asy_even(lumps(p, 38.0, int(s0) + 2));
    if (asy_rand(ivec2(floor(p)), s0 + 3u) < (open > 0.55 ? 0.006 : 0.0008) && off > big * 1.6) c = asy_flicker(Clock, int(p.x) * 17 + int(p.y), 23.0, s0) < 0.3 ? 1 : asy_rand(ivec2(floor(p)), s0 + 4u) < 0.0012 ? 4 : 3;
    // ---- light round the moon: steps with a torn edge, longer below it
    float glow = off * (q.y < 0.0 ? 0.72 : 1.0) + 16.0 * (lumps(p, 15.0, int(s0) + 5) - 0.5);
    if (glow < big * 2.1) c = max(c, 1);
    // ---- cloud: long thin shreds that slip one texel in seven ticks, and light up beside the moon
    float shred = lumps(vec2((p.x + floor(Clock / 7.0)) * 0.11, p.y * 0.9), 5.0, int(s0) + 6);
    float wanted = d.y < 0.05 || d.y > 0.80 ? 2.0 : 0.70 - 0.10 * smoothstep(big * 4.0, big, off);
    if (Face < 3.5) wanted += 0.5 * smoothstep(R * 2.5, R * 3.0, abs(p.x));          // none where the strip begins and ends, behind the caster
    if (shred > wanted) c = off < big * 1.9 && q.y < big * 0.2 ? 2 : 1;

    // ---- the moon, in two halves that no longer fit, and what fell out between them
    float line = 0.55 * q.x + floor(5.0 * (lumps(vec2(q.x, 3.0), 9.0, int(s0) + 9) - 0.5)) - big * 0.10;       // the break
    bool lower = q.y < line;
    vec2 w = lower ? q - vec2(floor(big * 0.16), -floor(big * 0.20)) : q;      // the lower half has slipped away
    bool still = lower ? w.y < 0.55 * w.x + floor(5.0 * (lumps(vec2(w.x, 3.0), 9.0, int(s0) + 9) - 0.5)) - big * 0.10 : true;
    float edge = big * mix(0.95, 1.03, asy_around(asy_turn(w), 5, s0 + 10u)) - length(w);
    edge = asy_chip(w + 400.0, edge, 3.0, s0 + 11u);
    if (still && edge > 0.0) {
        float lit = dot(w / big, normalize(vec2(-0.7, 0.55)));
        c = lit > 0.12 ? 4 : lit > -0.42 ? 3 : 2;
        float sea = lumps(w + 700.0, big * 0.42, int(s0) + 12);
        if (sea > 0.60 && c > 2) c -= 1;
        if (length(w - big * vec2(-0.28, 0.42)) < big * 0.17) c = w.x > -big * 0.30 ? 3 : 2;       // one crater, lit from one side
        if (edge < 1.0 && lit < 0.0) c = 2;
    } else if (off < big * 1.5 && abs(q.y - line) < big * 0.30) {
        int bit = asy_shards(vec2(q.x, (q.y - line) * 1.6), vec2(1.0, -0.15), big * 1.05, 0.07, 1, 8, s0 + 13u) + asy_shards(vec2(q.x, (q.y - line) * 1.6), vec2(-1.0, 0.1), big * 0.9, 0.05, 2, 5, s0 + 14u);
        if (bit > 0) c = bit == 2 ? 3 : 4;
    }

    // ---- the far shore: low, uneven, with a few poles that lean; mist in front of it below the moon
    if (Face < 3.5) {
        float shore = R * (0.030 + 0.055 * asy_even(lumps(vec2(p.x, 0.0), 41.0, int(s0) + 15))) + 3.0 * lumps(vec2(p.x, 5.0), 5.0, int(s0) + 16);
        float mist = shore + R * (0.03 + 0.10 * smoothstep(1.1, 0.1, abs(atan(d.x, d.z) - beside))) * (0.4 + asy_even(lumps(vec2(p.x * 0.4, p.y), 9.0, int(s0) + 17)));
        if (p.y < mist && c == 0) c = 1;
        if (p.y < mist * 0.75 && abs(atan(d.x, d.z) - beside) < 0.5 && lumps(vec2(p.x * 0.25, p.y), 4.0, int(s0) + 18) > 0.60) c = 2;
        float cell = floor((p.x - floor(p.y * 0.22)) / 13.0), x = p.x - floor(p.y * 0.22) - cell * 13.0;
        float pole = asy_rand(ivec2(int(cell), 3), s0 + 19u);
        if (pole > 0.72 && x < (pole > 0.9 ? 2.0 : 1.0) && p.y < shore + R * 0.16 * asy_rand(ivec2(int(cell), 4), s0 + 20u)) c = 0;
        if (p.y < shore) c = 0;
    }
    if (Knob < 1.0 && asy_alive(asy_order_along(asy_order(Face > 3.5 ? t : p, 12.0, s0), d.y, 0.55), Knob - 0.05)) c = 3;
    if (gone > 0.0) {                                                    // cracks before a patch falls out
        float far = abs(lumps(p, 9.0, int(s0) + 21) - 0.5);
        if (far < 0.007 * min(gone, 5.0)) c = 4;
    }
    put(c, true);
}
