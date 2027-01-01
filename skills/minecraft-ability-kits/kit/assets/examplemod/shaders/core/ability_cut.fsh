#version 150
#moj_import <examplemod:ability_fx.glsl>

// A straight cut that hangs in the air for a moment and then slides apart. After cut_line.fsh of minecraft-shader-vfx.
// Suggested quad: 96x14 texels, tilted 10 to 35 degrees.
uniform float HoldTicks;   // how long the finished line hangs before it splits

void main() {
    vec2 p = floor(texel) + 0.5;
    vec2 size = Size;
    int s0 = seed();
    int age = int(Age);
    int hold = int(HoldTicks);
    int apart = max(age - hold, 0);                     // 0 while it hangs

    float mid = floor(size.y * 0.35 + 3.0 * pow(p.x / size.x, 2.0));  // bows by three texels
    bool top = p.y > mid;
    p.x += top ? float(apart * 2) : -float(apart);      // the halves slide by unequal amounts
    p.y += top ? -float(min(apart, 4)) : float(min(apart, 3));
    if (top != (p.y > mid)) discard;

    float u = p.x / size.x;
    if (u < 0.0 || u > 1.0) discard;
    if (age == 0 && u > 0.7) discard;                   // tick 0: the point is still travelling

    // Long thin entry, belly at 62 percent, short exit.
    float w = u < 0.62 ? pow(u / 0.62, 0.8) : pow((1.0 - u) / 0.38, 0.6);
    float half_ = age == 0 ? 0.8 : 0.6 + (top ? 3.6 : 1.5) * w;  // the back of the cut is thicker
    float notch = hash(ivec2(int(p.x / 6.0), top ? 1 : 2), s0);
    if (notch < 0.25) half_ -= 1.0;
    float d = abs(p.y - mid);
    if (d > max(half_, 0.6)) discard;

    if (apart > 0) {
        float s = slivers(p, vec2(8.0, 1.0), s0);
        float eat = float(apart) / max(Life - HoldTicks, 1.0);
        if (s < eat * 1.15) discard;
    }
    int c = d < 1.2 ? 4 : d < 2.2 ? 3 : 2;
    if (half_ > 2.0 && d > half_ - 1.0) c = 0;          // a dark edge, or it is lost against the sky
    if (apart > 1 && c > 0) c -= 1;
    if (apart > 3 && c > 0) c -= 1;
    put(c == 0 ? 0 : max(c, 1), c != 0);
}
