#version 150
#moj_import <examplemod:attack_frag.glsl>
#moj_import <examplemod:slash_ring.glsl>

// The cut itself: a drawn stroke slides along the ring, a hot leading edge lies on top, noise eats both.
uniform float Hot;      // 0 no highlight, 1 full
uniform float Shade;    // 1 keeps the dark inner texel, 0 leaves it out
uniform float Eat;      // how much of it breaks up: 1 all, 0 nothing

// Share of the noise that is already gone, per stage. Holes from the first tick, then a run at the end.
const float ERODE[12] = float[12](0.17, 0.19, 0.22, 0.26, 0.31, 0.38, 0.46, 0.56, 0.67, 0.77, 0.86, 0.93);

void main() {
    vec2 p = floor(texel) + 0.5;
    vec2 uv;
    if (!slash_unroll(p, uv)) discard;
    int stage = slash_stage();

    // Slide: the picture enters from behind the start and stops when its head reaches the end.
    vec2 on = vec2(uv.x + 1.0 - HEAD[stage], uv.y);
    if (on.x >= 1.0) discard;
    int tone = slash_map(STROKE, on, 0) / 40;
    if (tone == 0) discard;

    // Erode: the noise stays on the ring while the stroke slides over it. Tail and inside go first.
    float order = float(slash_map(NOISE, uv, fx.z)) / 255.0;
    float keep = 0.74 * order + 0.15 * on.x + 0.11 * (1.0 - uv.y);
    float gone = ERODE[stage] * Eat;
    if (keep < gone) discard;

    // Highlight: its own picture, on top of the stroke, over the same holes.
    bool hot = slash_map(EDGE, on, 0) > 0 && Hot > 0.0;
    if (stage < 3 && on.x > 0.30 && uv.y < 0.55 && tone > 2 && Hot > 0.5) hot = true;     // the swing at full speed
    if (hot) tone = 4;
    else if (keep < gone + 0.07 && tone > 1) tone -= 1;                                    // about to go
    if (tone == 1 && Shade < 0.5) discard;
    put(ramp(tone), tone > 1);
}
