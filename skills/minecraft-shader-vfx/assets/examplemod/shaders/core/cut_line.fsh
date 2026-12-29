#version 150
#moj_import <examplemod:attack_frag.glsl>

// A single straight draw-cut that hangs for a moment and then slides apart.
// Suggested quad: 96x14 texels, tilted 10 to 35 degrees.
uniform float HoldTicks;   // how long the finished line hangs before it splits

void main() {
    vec2 p = floor(texel) + 0.5;
    vec2 size = vec2(quadSize);
    int age = fx.x;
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
    float notch = hash(ivec2(int(p.x / 6.0), top ? 1 : 2), fx.z);
    if (notch < 0.25) half_ -= 1.0;
    float d = abs(p.y - mid);
    if (d > max(half_, 0.6)) discard;

    if (apart > 0) {
        float s = slivers(p, vec2(8.0, 1.0), fx.z);
        float eat = float(apart) / float(max(fx.y - hold, 1));
        if (s < eat * 1.15) discard;
    }
    int c = d < 1.0 ? 4 : d < 2.0 ? 3 : 2;
    if (apart > 1) c -= 1;
    if (apart > 3) c -= 1;
    put(ramp(max(c, 1)), true);
}
