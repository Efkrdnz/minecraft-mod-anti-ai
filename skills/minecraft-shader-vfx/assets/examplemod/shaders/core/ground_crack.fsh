#version 150
#moj_import <examplemod:attack_frag.glsl>

// Seeded cracks on the ground. Flat quad or one quad per block top. Suggested: 64x64 texels.
uniform float Arms;        // 4 to 7 main cracks
uniform float HotTicks;    // how long the cracks glow before they cool; 0 for plain stone

void main() {
    vec2 size = vec2(quadSize);
    vec2 p = floor(texel) + 0.5 - size * vec2(0.47, 0.54);   // the blow landed off centre
    float unit = min(size.x, size.y) * 0.5;
    int age = fx.x;
    float reveal = age == 0 ? 0.36 : age == 1 ? 0.82 : 1.2;
    float r = length(p) / unit;
    if (r > reveal) discard;

    int n = int(clamp(Arms, 3.0, 7.0));
    float best = -9.0;
    vec2 rib[7];                                        // where each arm turns the second time
    for (int i = 0; i < n; i++) {
        float aim = (float(i) + (hash(ivec2(i, 1), fx.z) - 0.5) * 0.9) / float(n) * 6.2832;
        float reach = unit * (i == 0 ? 0.88 : 0.44 + 0.38 * hash(ivec2(i, 2), fx.z));   // one long crack
        float turn = hash(ivec2(i, 3), fx.z) < 0.5 ? 1.0 : -1.0;
        vec2 from = vec2(0.0);
        for (int j = 0; j < 4; j++) {
            // Swings left and right of its aim by uneven amounts: a crack, not a tentacle.
            float a = aim + turn * (0.10 + 0.60 * hash(ivec2(i, 10 + j), fx.z));
            turn = -turn;
            vec2 to = from + vec2(cos(a), sin(a)) * reach * (0.16 + 0.24 * hash(ivec2(i, 20 + j), fx.z));
            float t;
            best = max(best, (i < 2 ? 2.0 : 1.4) - segment(p, from, to, t)
                             - (i < 2 ? 1.5 : 0.9) * (float(j) + t) / 4.0);
            // Two arms in three split once, carrying on straight where the arm turned away.
            if (j == 1 + int(hash(ivec2(i, 5), fx.z) * 1.99) && hash(ivec2(i, 6), fx.z) < 0.66) {
                vec2 e = to + vec2(cos(a), sin(a)) * reach * (0.14 + 0.22 * hash(ivec2(i, 8), fx.z));
                best = max(best, mix(0.9, 0.5, t) - segment(p, to, e, t));
            }
            if (j == 1) rib[i] = to;
            from = to;
        }
    }
    // Some neighbours are joined by a thin bent crack, so the ground breaks into plates.
    for (int i = 0; i < n; i++) {
        if (hash(ivec2(i, 9), fx.z) > 0.55) continue;
        vec2 a = rib[i];
        vec2 b = rib[(i + 1) % n];
        vec2 m = (a + b) * (0.42 + 0.26 * hash(ivec2(i, 30), fx.z));
        float t;
        best = max(best, 0.62 - min(segment(p, a, m, t), segment(p, m, b, t)));
    }

    // Closing: the thin ends heal first, over the last third of the life.
    float gone = clamp((float(age) / float(max(fx.y, 1)) - 0.66) / 0.34, 0.0, 1.0);
    best -= floor(gone * 4.0) * 0.7;
    if (best < 0.0) {
        // A chipped light lip on the upper side of some cracks gives depth without parallax.
        if (best > -0.9 && p.y > 0.0 && gone == 0.0 && hash(ivec2(floor(p / 3.0)), fx.z) < 0.4) {
            put(px_ramp(Sampler0, 3, 10).rgb, false);   // always the dust row
            return;
        }
        discard;
    }

    float heat = 1.0 - float(age) / max(HotTicks, 0.001) - r * 0.55;
    if (HotTicks > 0.0 && heat > 0.0) {
        int c = 1 + int(ceil(heat * 3.0));
        if (best < 0.9) c -= 1;
        put(ramp(clamp(c, 1, 4)), true);
    } else {
        put(ramp(0), false);
    }
}
