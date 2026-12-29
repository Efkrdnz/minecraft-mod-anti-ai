#version 150

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:pixel_look_frag.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:zone_fx.glsl>

// ZONE RIM: an area marker flat on the ground. The outer edge is exact, everything else is loose.
// r = open step 0..15 + warning step * 16, g = seed, b = radius in 1/8 blocks,
// a = 1: a lopsided patch of whole blocks, 2: every block within the radius, 0: a round edge.
// For 1 and 2 put the origin on a block centre.
// Asymmetry: the patch is a small body with a big lobe on one side and a small one beside it, turned by
// the seed. The rim is 7 to 9 texels thick on the lobe and thins to 2 with long gaps on the far side.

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

const ivec2 HEAVY[8] = ivec2[8](ivec2(7, 3), ivec2(3, 7), ivec2(-3, 7), ivec2(-7, 3),
                                ivec2(-7, -3), ivec2(-3, -7), ivec2(3, -7), ivec2(7, -3));

bool within(ivec2 p, ivec2 dir, int reach, int size) {
    ivec2 d = p - dir * data.b * reach;
    int r = data.b * size;
    return d.x * d.x + d.y * d.y <= r * r;
}

// Which blocks are marked. ZoneMeshes.inZone is the same whole-number test in Java: use it in the damage
// code, and the drawing never lies. v points north, so v = -z.
bool ours(vec2 b, float r) {
    if (data.a == 2) return dot(b, b) <= r * r;
    ivec2 p = ivec2(b) * 512;
    int k = data.g & 7;
    return within(p, ivec2(0), 0, 34) || within(p, HEAVY[k], 4, 30)
        || within(p, HEAVY[(k + ((k & 1) == 0 ? 3 : 5)) & 7], 4, 18);
}

// Texels to the edge of the marked blocks.
float blockEdge(vec2 uv, float r) {
    vec2 b = floor(uv + 0.5);
    if (!ours(b, r)) return -1.0;
    vec2 f = (uv + 0.5 - b) * 16.0;                 // 0..16 inside the block
    float d = 99.0;
    if (!ours(b + vec2(-1.0, 0.0), r)) d = min(d, f.x);
    if (!ours(b + vec2(1.0, 0.0), r)) d = min(d, 16.0 - f.x);
    if (!ours(b + vec2(0.0, -1.0), r)) d = min(d, f.y);
    if (!ours(b + vec2(0.0, 1.0), r)) d = min(d, 16.0 - f.y);
    vec2 s = vec2(f.x < 8.0 ? -1.0 : 1.0, f.y < 8.0 ? -1.0 : 1.0);
    vec2 g = min(f, 16.0 - f);
    if (!ours(b + s, r)) d = min(d, max(g.x, g.y)); // inner corners
    return d == 99.0 ? max(r * 16.0 - length(uv * 16.0), 8.0) : d;
}

void main() {
    float open = float(data.r & 15) / 15.0;
    float warn = float(data.r >> 4) / 15.0;
    uint seed = z_seed(data.g);
    float radius = float(data.b) * 2.0;
    float ticks = px_ticks(GameTime);
    vec2 t = z_texel(blockUv);
    float turn = asy_turn(t);
    float inside = data.a > 0 ? blockEdge(t / 16.0, radius / 16.0) : radius - length(t);
    if (inside < 0.0) discard;

    // Drawn from three starting points at once, each stretch at its own speed.
    vec3 start = asy_sector(turn, 3, 0.8, seed + 1u);
    float speed = mix(1.0, 1.9, asy_rand(int(start.x), seed + 2u));
    if (start.y > open * speed) discard;

    int count = int(clamp(radius * 6.2832 / 26.0, 6.0, 40.0));
    vec3 part = asy_sector(turn, count, 0.85, seed + 3u);
    int id = int(part.x);
    int shade = -1;

    // Two texels at the thinnest and a dark line on the inner side, or it is lost on grass.
    // side: 1 toward the heavy lobe, 0 on the far side.
    float side = 0.5 + 0.5 * dot(t, vec2(HEAVY[data.g & 7])) / (7.616 * max(length(t), 1.0));
    float thick = 2.0 + 6.0 * side * side + 3.0 * (asy_noise(t, 7.0, seed + 11u) - 0.5);
    thick = max(thick, 2.0);
    bool gapHere = asy_rand(id, seed + 5u) < mix(0.8, 0.12, side) && part.y > mix(0.2, 0.7, asy_rand(id, seed + 12u));
    if (inside < thick + 1.0 && !gapHere) {
        shade = inside > thick ? 0 : inside < 1.0 + step(3.5, thick) ? 2 : 1;
        if (shade == 2 && asy_flicker(ticks, id, 9.0, seed) > 0.88) shade = 3;
    }

    // Barbs: about half of the parts carry one, all bent the same way.
    float arc = part.y * part.z * 6.2832 * length(t);
    float barb = asy_rand(id, seed + 6u) < 0.5 ? mix(4.0, 11.0, asy_rand(id, seed + 7u)) : 0.0;
    if (inside < barb && abs(arc - 3.0 - floor(inside * 0.7)) < 1.0) shade = max(shade, inside > barb * 0.6 ? 0 : 1);

    // Hatching: lies on the block grid, thins out inwards. The warning pushes it to the middle.
    float band = mix(mix(6.0, 15.0, asy_around(turn, 4, seed + 8u)), radius, warn);
    float line = mod(t.x + floor(t.y * 0.5) + floor(2.0 * asy_noise(t, 9.0, seed + 9u)), 7.0);
    float keep = asy_even(asy_noise(vec2(t.x, t.y * 2.0), 6.0, seed + 10u));
    float want = mix(0.55, 0.25, clamp(inside / band, 0.0, 1.0)) + 0.35 * warn;
    if (shade < 0 && inside < band && line < 1.0 && keep < want) shade = warn > 0.7 ? 1 : 0;
    if (shade < 0) discard;
    if (warn > 0.0 && mod(floor(ticks / 4.0), 2.0) < 1.0) shade = min(shade + 1, 3);
    paint(shade);
}
