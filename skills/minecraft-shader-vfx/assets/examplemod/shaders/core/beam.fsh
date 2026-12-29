#version 150
#moj_import <examplemod:attack_frag.glsl>

// Camera-facing ribbon from the hand to the hit point. texel.x runs from the hand.
// Suggested width: 12 texels for a ray, 32 for a big two-hand beam.
uniform float FlowTexels;  // whole texels per tick that the marks travel
uniform float CloseTicks;  // length of the ending

void main() {
    vec2 p = floor(texel) + 0.5;
    vec2 size = vec2(quadSize);
    int age = fx.x;
    int left = fx.y - age;
    int close_ = int(CloseTicks);
    float flow = float(age) * floor(FlowTexels);

    // Open: thread, two thirds, overshoot, settle. Close: narrow, then a broken thread.
    float open = age == 0 ? 0.10 : age == 1 ? 0.62 : age == 2 ? 1.0 : 0.86;
    if (left <= close_) open = 0.86 * float(max(left - 1, 0)) / float(max(close_, 1));

    float mid = size.y * 0.5;
    // One side is heavy and torn, the other thin and nearly flat. The seed picks which.
    float up = hash(ivec2(5, 5), fx.z) < 0.5 ? 1.0 : -1.0;
    // The whole ray bends in long, moving steps of whole texels.
    float bend = floor((lumps(vec2(p.x - floor(flow * 0.5), 9.0), 26.0, fx.z) - 0.5) * (2.0 + size.y * 0.20));
    float y = (p.y - mid) * up + floor(size.y * 0.13) - bend;
    bool heavy = y > 0.0;
    float run = p.x - flow;
    float muzzle = min(p.x / (size.y * 0.55) + 0.30, 1.0);
    float half_;
    if (heavy) {
        // Saw teeth: each rises at once at its front and falls off in steps toward the hand.
        // Their lengths differ, 9 to 21 texels, and about one in four stays small.
        float lane = floor(run / 21.0), in_ = run - lane * 21.0;
        float cut = 9.0 + floor(hash(ivec2(int(lane), 7), fx.z) * 4.0);
        int id = int(lane) * 2 + (in_ < cut ? 0 : 1);
        float from = in_ < cut ? in_ / cut : (in_ - cut) / (21.0 - cut);
        float tall = hash(ivec2(id, 8), fx.z) < 0.28 ? 0.15 : 0.45 + 0.55 * hash(ivec2(id, 9), fx.z);
        half_ = size.y * (0.24 + 0.32 * tall * floor(from * 4.0 + 1.0) / 4.0);
    } else {
        half_ = size.y * (0.20 + 0.07 * floor(lumps(vec2(run, 50.0), 13.0, fx.z) * 3.0) / 2.0);
    }
    half_ = max(floor(half_ * open * muzzle + 0.5), 0.8);
    float d = abs(y);
    if (d > half_) discard;

    float s = slivers(vec2(p.x - flow, p.y), vec2(11.0, 1.0), fx.z);
    if (left <= close_ && s < 1.0 - float(max(left - 1, 0)) / float(max(close_, 1)) * 0.9) discard;
    float tear = 1.0 - (size.x - p.x) / 9.0;            // the far end is torn, not cut straight
    if (tear > 0.0 && slivers(p, vec2(99.0, 2.0), fx.z + age / 2) < tear * 0.8) discard;

    float v = d / half_;
    float core = (heavy ? 0.30 : 0.55) + 0.12 * float(age / 2 % 2);     // the hot line sits off the middle
    int c = v < core ? 4 : v < core + 0.22 ? 3 : v < 0.80 ? 2 : 1;
    if (d > half_ - 1.0 && half_ > 3.0) c = 1;                          // always one dark texel outside
    if (c == 4 && s < 0.12) c = 3;
    if ((c == 2 || c == 3) && s < 0.30) c -= 1;
    if (half_ < 1.6) c = 4;
    put(ramp(c), true);
}
