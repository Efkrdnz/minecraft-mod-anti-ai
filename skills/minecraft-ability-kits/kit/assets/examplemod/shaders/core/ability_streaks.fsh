#version 150
#moj_import <examplemod:ability_fx.glsl>

// What a dash leaves behind: slivers of three weights in unequal lanes, thin where they began and hot at the front, on one ribbon as high as the body.
// The back end of each sliver catches up with its front, each at its own pace. After dash_streaks.fsh of minecraft-shader-vfx.
uniform float Density;     // share of lanes that hold a sliver

void main() {
    vec2 p = floor(texel) + 0.5;
    int s0 = seed();
    float k = clamp((Age - 2.0) / max(Life - 2.0, 1.0), 0.0, 1.0);

    // Lanes of 2 to 5 texels: a pair of unequal ones in every 7.
    float pair = floor(p.y / 7.0), in_ = p.y - pair * 7.0, cut = 2.0 + floor(3.99 * hash(ivec2(int(pair), 40), s0));
    int lane = int(pair) * 2 + (in_ < cut ? 0 : 1);
    float y = in_ < cut ? in_ : in_ - cut, high = in_ < cut ? cut : 7.0 - cut;
    float pick = hash(ivec2(lane, 1), s0);
    // heavy at the height of the chest, thin at head and feet
    float middle = 1.0 - abs(p.y / Size.y - 0.48) * 1.5;
    if (pick > Density * middle * 1.35) discard;

    float start = hash(ivec2(lane, 2), s0) * 0.5, end = 0.66 + hash(ivec2(lane, 3), s0) * 0.34;
    start = mix(start, end, clamp(k * (0.75 + 0.8 * hash(ivec2(lane, 4), s0)), 0.0, 1.0));
    float u = p.x / Size.x;
    if (u < start || u > end) discard;

    float inside = (u - start) / max(end - start, 0.001);
    float thick = max(1.0, high - 1.0);
    if (inside < 0.30) thick -= 1.0;
    if (inside < 0.12 || inside > 0.95) thick -= 1.0;
    if (y > max(thick, 1.0)) discard;
    int c = inside > 0.70 ? 4 : inside > 0.38 ? 3 : 2;
    if (y < 1.0 && thick > 2.0) c = 1;                   // the lower edge is dark
    if (thick < 2.0) c -= 1;
    if (k > 0.55) c -= 1;
    put(max(c, 1), c > 1);
}
