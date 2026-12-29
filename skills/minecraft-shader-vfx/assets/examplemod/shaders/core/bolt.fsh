#version 150
#moj_import <examplemod:attack_frag.glsl>

// One lightning hop on one camera-facing ribbon. The jagged path is computed on the
// texel grid, so the bolt is made of square pixels at any angle. Suggested width: 28 texels.
uniform float NodeTexels;  // average distance between kinks
uniform float RedrawTicks; // the path is redrawn every this many ticks

// Kinks come in pairs: a long stroke, then a short one that cuts back. Even steps make a sine wave.
vec2 node(int i, int pose) {
    bool odd = (i & 1) == 1;
    float x = (float(i) + (odd ? -0.45 : 0.10) + (hash(ivec2(i, 1), pose) - 0.5) * 0.5) * NodeTexels;
    float len = float(quadSize.x);
    float pin = clamp(min(x, len - x) / 14.0, 0.0, 1.0);    // both ends stay on their targets
    float y = (odd ? 1.0 : -1.0) * (0.15 + 0.85 * hash(ivec2(i, 2), pose));
    y += (lumps(vec2(x, 3.0), 26.0, pose) - 0.5) * 1.6;       // the whole bolt wanders too
    float mid = float(quadSize.y) * 0.5;
    return vec2(clamp(x, 0.0, len), mid + clamp(y, -1.3, 1.3) * mid * 0.52 * pin);
}

void main() {
    vec2 p = floor(texel) + 0.5;
    int turn = fx.x / max(int(RedrawTicks), 1);
    int pose = fx.z + turn * 31;
    int stage = clamp(fx.x * 6 / max(fx.y, 1), 0, 5);

    int i = int(floor(p.x / NodeTexels));
    float best = 99.0;
    float twig = 99.0;
    for (int k = i - 3; k <= i + 2; k++) {
        float t;
        vec2 a = node(k, pose);
        vec2 b = node(k + 1, pose);
        best = min(best, segment(p, a, b, t));
        // One kink in three throws a forked twig that carries on where the stroke turned back.
        if (stage < 3 && k > 0 && hash(ivec2(k, 3), pose) < 0.36) {
            vec2 dir = normalize(a - node(k - 1, pose) + vec2(2.0, 0.0));
            vec2 e = a + dir * NodeTexels * (0.6 + 0.6 * hash(ivec2(k, 5), pose));
            vec2 e2 = e + vec2(dir.x, -dir.y * 0.3) * NodeTexels * 0.6;
            twig = min(twig, min(segment(p, a, e, t), segment(p, e, e2, t)));
        }
    }

    float s = slivers(p, vec2(6.0, 3.0), fx.z + turn);
    if (stage > 3 && s < 0.25 + 0.3 * float(stage - 3)) discard;

    float press = hash(ivec2(int(p.x / 7.0), 7), pose);       // pressure changes along the stroke
    float core = stage < 2 ? 0.75 + 0.6 * press : 0.65;
    int c = -1;
    if (best < core) c = 4;
    else if (best < core + (stage < 4 ? 0.95 : 0.4)) c = 3;
    else if (best < core + 1.8 && stage < 4 && s > 0.4) c = 1;
    if (twig < 0.72 && c < 3) c = 3;
    if (c < 0) discard;
    if (stage > 2 && c > 1) c -= 1;
    put(ramp(c), true);
}
