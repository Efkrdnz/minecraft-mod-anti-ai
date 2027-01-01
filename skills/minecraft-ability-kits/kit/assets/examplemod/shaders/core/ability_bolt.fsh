#version 150
#moj_import <examplemod:ability_fx.glsl>

// One jagged spark on a ribbon that turns to the camera. After bolt.fsh of minecraft-shader-vfx.
uniform float Node;        // texels between kinks

vec2 node(int i, int pose) {
    bool odd = (i & 1) == 1;
    float x = (float(i) + (odd ? -0.45 : 0.10) + (hash(ivec2(i, 1), pose) - 0.5) * 0.5) * Node;
    float pin = clamp(min(x, Size.x - x) / 14.0, 0.0, 1.0);
    float y = (odd ? 1.0 : -1.0) * (0.15 + 0.85 * hash(ivec2(i, 2), pose)) + (lumps(vec2(x, 3.0), 26.0, pose) - 0.5) * 1.6;
    float mid = Size.y * 0.5;
    return vec2(clamp(x, 0.0, Size.x), mid + clamp(y, -1.3, 1.3) * mid * 0.6 * pin);
}

void main() {
    vec2 p = floor(texel) + 0.5;
    int pose = seed() + int(Age) / 2 * 31;
    float k = Age / max(Life, 1.0), best = 99.0, twig = 99.0, t;
    int i = int(floor(p.x / Node));
    for (int n = i - 3; n <= i + 2; n++) {
        vec2 a = node(n, pose), b = node(n + 1, pose);
        best = min(best, segment(p, a, b, t));
        if (k < 0.6 && n > 0 && hash(ivec2(n, 3), pose) < 0.36) {
            vec2 dir = normalize(a - node(n - 1, pose) + vec2(2.0, 0.0));
            twig = min(twig, segment(p, a, a + dir * Node * (0.6 + 0.6 * hash(ivec2(n, 5), pose)), t));
        }
    }
    float s = slivers(p, vec2(6.0, 3.0), pose);
    if (k > 0.6 && s < 0.45) discard;
    int c = best < 0.8 + 0.5 * hash(ivec2(int(p.x / 7.0), 7), pose) ? 4 : best < 2.0 ? 2 : -1;
    if (best < 2.9 && c < 0 && s > 0.4) c = 1;
    if (twig < 0.72 && c < 3) c = 3;
    if (c < 0) discard;
    put(c, true);
}
