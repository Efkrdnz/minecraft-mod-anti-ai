#version 150
#moj_import <examplemod:attack_frag.glsl>

// Speed slivers left along a dash. texel.x runs from the start of the dash to the end.
// Suggested quad: dash length by 28 texels (body height).
uniform float Density;     // share of rows that hold a sliver

void main() {
    vec2 p = floor(texel) + 0.5;
    vec2 size = vec2(quadSize);
    float k = float(fx.x) / float(max(fx.y, 1));

    int band = int(floor(p.y / 3.0));                   // bands are 3 texels high
    float pick = hash(ivec2(band, 1), fx.z);
    if (pick > Density) discard;
    float y = p.y - float(band) * 3.0;

    float start = hash(ivec2(band, 2), fx.z) * 0.45;
    float end = 0.62 + hash(ivec2(band, 3), fx.z) * 0.38;
    // The back end catches up with the front end; each band at its own pace.
    float eat = clamp(k * (0.8 + 0.7 * hash(ivec2(band, 4), fx.z)), 0.0, 1.0);
    start = mix(start, end, eat);
    float u = p.x / size.x;
    if (u < start || u > end) discard;

    float inside = (u - start) / max(end - start, 0.001);
    float thick = pick < Density * 0.35 ? 3.0 : pick < Density * 0.7 ? 2.0 : 1.0;
    if (inside < 0.35) thick -= 1.0;                    // thin where it began
    if (inside > 0.94) thick -= 1.0;
    if (y > max(thick, inside < 0.15 ? 0.0 : 1.0)) discard;
    int c = inside > 0.72 ? 4 : inside > 0.4 ? 3 : 2;
    if (thick < 2.0) c -= 1;
    if (k > 0.6) c -= 1;
    put(ramp(max(c, 1)), c > 1);
}
