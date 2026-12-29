#version 150
#moj_import <examplemod:attack_frag.glsl>
#moj_import <examplemod:slash_ring.glsl>

// The air the blade drags along: the same ring, bigger, cut into thin streaks. Transparent by missing texels.
const float LEAD[12] = float[12](0.06, 0.10, 0.10, 0.10, 0.04, 0.00, 0.00, 0.00, 0.00, 0.00, 0.00, 0.00);
const float ERODE[12] = float[12](0.00, 0.00, 0.00, 0.04, 0.10, 0.20, 0.34, 0.48, 0.62, 0.74, 0.85, 0.93);

void main() {
    vec2 p = floor(texel) + 0.5;
    vec2 uv;
    if (!slash_unroll(p, uv)) discard;
    int stage = slash_stage();
    float head = min(HEAD[stage] + LEAD[stage], 1.0);
    if (uv.x > head) discard;
    int life = slash_map(WIND, uv, fx.z * 3);
    if (life == 0) discard;
    // Shrinks from the start of the swing towards the end of it, long streaks last.
    float keep = float(life) / 255.0 - 0.18 * (1.0 - uv.x);
    if (keep < ERODE[stage]) discard;
    int tone = uv.x > head - 0.22 && stage < 5 ? 2 : 1;
    if (keep < ERODE[stage] + 0.10) tone -= 1;
    put(ramp(tone), false);
}
