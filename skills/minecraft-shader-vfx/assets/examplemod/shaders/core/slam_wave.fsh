#version 150
#moj_import <examplemod:attack_frag.glsl>

// Torn dust front that runs outward over the ground. Flat quad. Suggested: 96x96 texels.
uniform float Pieces;      // how many sectors the front is cut into
uniform float Missing;     // share of sectors with no dust at all

const float FRONT[8] = float[8](0.24, 0.48, 0.66, 0.78, 0.86, 0.92, 0.96, 0.98);

void main() {
    vec2 p = floor(texel) + 0.5 - vec2(quadSize) * 0.5;
    float unit = float(min(quadSize.x, quadSize.y)) * 0.5;
    int stage = clamp(fx.x * 8 / max(fx.y, 1), 0, 7);

    float turn = asy_turn(p);
    vec3 cut = asy_sector(turn, int(Pieces), 0.9, uint(fx.z));      // pieces of unequal width
    int sector = int(cut.x);
    if (hash(ivec2(sector, 1), fx.z) < Missing) discard;

    float lag = 0.62 + 0.38 * hash(ivec2(sector, 2), fx.z);         // each piece runs at its own speed
    float front = unit * FRONT[stage] * lag;
    front += floor((asy_noise(p, 9.0, uint(fx.z)) - 0.5) * 7.0);    // and its front is not a circle arc
    float peak = 0.25 + 0.5 * hash(ivec2(sector, 3), fx.z);         // tallest left or right of its middle
    float lens = cut.y < peak ? cut.y / peak : (1.0 - cut.y) / (1.0 - peak);
    lens = min(lens * cut.z * Pieces * 1.3, 1.0) - 0.12;
    if (lens < 0.0) discard;

    float puff = asy_even(asy_noise(p, 5.0, uint(fx.z + stage / 2)));
    float deep = unit * (0.20 - 0.013 * float(stage)) * (0.3 + 0.7 * lens) * (0.5 + 0.9 * puff);
    float back = front - length(p);                                 // texels behind the front
    if (back < 0.0 || back > deep) discard;
    if (stage > 3 && slivers(p, vec2(5.0, 2.0), fx.z) < float(stage - 3) * 0.2) discard;

    int c = back < deep * 0.3 ? 3 : back < deep * 0.7 ? 2 : 1;
    if (stage > 4) c = max(c - 1, 1);
    put(ramp(c), false);
}
