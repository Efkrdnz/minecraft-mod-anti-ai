#version 150
#moj_import <examplemod:attack_frag.glsl>

// Crescent cut, drawn on one flat quad in the swing plane. Suggested quad: 56x36 texels.
uniform float Thickness;   // widest part of the blade, as a share of the radius
uniform float Fray;        // 0 clean, 1 torn

const float HEAD[6] = float[6](0.62, 1.00, 1.00, 1.00, 1.00, 1.00);
const float TAIL[6] = float[6](0.00, 0.04, 0.24, 0.42, 0.58, 0.72);
const float EAT[6]  = float[6](0.00, 0.04, 0.24, 0.46, 0.68, 0.84);

void main() {
    vec2 p = floor(texel) + 0.5;
    vec2 size = vec2(quadSize);
    int stage = clamp(fx.x * 6 / max(fx.y, 1), 0, 5);

    // An ellipse whose centre sits low and left of the middle: never a circle arc.
    vec2 radius = vec2(size.x * 0.53, size.y * 0.86);
    vec2 q = (p - vec2(size.x * 0.46, size.y * 0.06)) / radius;
    float r = length(q);
    float u = (3.05 - atan(q.y, q.x)) / 2.95;          // 0 at the start of the swing, 1 at the tip
    if (q.y < -0.05 || u < TAIL[stage] || u > HEAD[stage]) discard;

    // Thin tail, belly at two thirds, short blunt tip.
    float belly = u < 0.68 ? pow(u / 0.68, 1.5) : pow(max(1.0 - u, 0.0) / 0.32, 0.55);
    float along = u * radius.x * 2.4;                   // arc length in texels
    float nick = hash(ivec2(int(along / 5.0), 3), fx.z) < 0.22 * Fray ? 1.0 / radius.y : 0.0;
    float outer = 0.97 - nick;
    float inner = outer - Thickness * belly - 0.8 / radius.y;
    if (r > outer || r < inner) discard;

    // Break-up runs along the cut in slivers. The inside goes first, the edge last.
    float v = (r - inner) / max(outer - inner, 0.001);
    float s = slivers(vec2(along, r * radius.y), vec2(9.0, 2.0), fx.z);
    if (s + v * 0.45 < EAT[stage] * 1.25 + (1.0 - u) * 0.18 * Fray * float(stage > 0)) discard;

    int c = v > 0.80 ? 4 : v > 0.52 ? 3 : v > 0.22 ? 2 : 1;
    if (stage == 0 && v > 0.35) c = 4;
    if (s < 0.30 && c > 1) c -= 1;                      // brush strokes inside the body
    if (stage > 2) c = max(c - (stage - 2), 1);
    put(ramp(c), c > 1);
}
