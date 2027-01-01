#version 150
#moj_import <examplemod:ability_fx.glsl>

// The ray: one ribbon from the hand to the hit point that turns to the camera. texel.x runs from the hand.
// Knob = ticks since it was told to stop, or -1. After beam.fsh of minecraft-shader-vfx, with knots of force that run
// along it and a dark skin that keeps it readable against the sky.
uniform float Flow;        // whole texels per tick that the marks travel
uniform float CloseTicks;  // length of the ending
uniform float Sides;       // 1 = the ray has its outer skin, 0 = only the core (thin rays)

void main() {
    vec2 p = floor(texel) + 0.5;
    int age = int(Age), s0 = seed();
    int left = Knob < 0.0 ? 99 : int(CloseTicks) - int(Knob);
    float flow = float(age) * floor(Flow);

    // Open: far too wide for two ticks, then it settles. Close: narrow, then broken threads.
    float open = age == 0 ? 0.55 : age <= 2 ? 1.28 : age == 3 ? 1.08 : age == 4 ? 0.90 : 0.94 + 0.06 * float(age / 3 % 2);
    if (left < 99) open = 0.94 * float(max(left - 1, 0)) / max(CloseTicks, 1.0);
    float width = Size.y / 1.32;                         // room for the overshoot

    // One side is heavy and torn, the other thin and nearly flat. The seed picks which.
    float up = hash(ivec2(5, 5), s0) < 0.5 ? 1.0 : -1.0;
    float bend = floor((lumps(vec2(p.x - floor(flow * 0.5), 9.0), 26.0, s0) - 0.5) * (1.0 + width * 0.14));
    float y = (p.y - Size.y * 0.5) * up + floor(width * 0.08) - bend;
    bool heavy = y > 0.0;
    float run = p.x - flow;
    float muzzle = min(p.x / (width * 0.9) + 0.22, 1.0);

    // Knots: a thick piece leaves the hand every 40 to 70 texels, unequal, faster than the marks.
    float lane = floor((p.x - flow * 1.5) / 58.0), in_ = (p.x - flow * 1.5) - lane * 58.0;
    float at = 12.0 + 30.0 * hash(ivec2(int(lane), 3), s0), len = 9.0 + 12.0 * hash(ivec2(int(lane), 4), s0);
    float knot = abs(in_ - at) < len ? 1.0 - abs(in_ - at) / len : 0.0;
    knot = floor(knot * 3.0 + 0.5) / 3.0 * (hash(ivec2(int(lane), 6), s0) < 0.25 ? 0.4 : 1.0);

    float half_;
    if (heavy) {
        // Saw teeth: each rises at once at its front and falls off in steps toward the hand. One in four stays small.
        float l = floor(run / 21.0), i = run - l * 21.0;
        float cut = 9.0 + floor(hash(ivec2(int(l), 7), s0) * 4.0);
        int id = int(l) * 2 + (i < cut ? 0 : 1);
        float from = i < cut ? i / cut : (i - cut) / (21.0 - cut);
        float tall = hash(ivec2(id, 8), s0) < 0.28 ? 0.15 : 0.45 + 0.55 * hash(ivec2(id, 9), s0);
        half_ = width * (0.27 + 0.24 * tall * floor(from * 4.0 + 1.0) / 4.0 + 0.13 * knot);
    } else {
        half_ = width * (0.24 + 0.07 * floor(lumps(vec2(run, 50.0), 13.0, s0) * 3.0) / 2.0 + 0.09 * knot);
    }
    half_ = max(floor(half_ * open * muzzle + 0.5), 0.8);
    float d = abs(y);
    float s = slivers(vec2(run, p.y), vec2(11.0, 1.0), s0);
    if (d > half_) {
        // Loose splinters just outside, blown along.
        if (left < 99 || width < 14.0 || age < 1) discard;
        if (d < half_ + 4.0 && d > half_ + 1.0 && slivers(vec2(p.x - flow * 1.5, p.y), vec2(9.0, 1.0), s0 + 40) > 0.95) { put(3, true); return; }
        discard;
    }
    if (left < 99 && s < 1.0 - float(max(left - 1, 0)) / max(CloseTicks, 1.0) * 0.9) discard;
    float tear = 1.0 - (Size.x - p.x) / 9.0;             // the far end is torn, not cut straight
    if (tear > 0.0 && slivers(p, vec2(99.0, 2.0), s0 + age / 2) < tear * 0.8) discard;

    float v = d / half_;
    float core = (heavy ? 0.16 : 0.30) + 0.08 * float(age / 2 % 2) + 0.14 * knot;     // the hot line sits off the middle
    if (age <= 2) core += 0.35;
    int c = v < core ? 4 : v < core + 0.18 ? 3 : v < 0.82 ? 2 : 1;
    if (Sides > 0.5 && d > half_ - (width > 24.0 ? 2.0 : 1.0) && half_ > 4.0) c = d > half_ - 1.0 ? 0 : 1;     // dark skin outside
    if (c == 4 && s < 0.14 && v > 0.15) c = 3;
    if ((c == 2 || c == 3) && s < 0.32) c -= 1;
    if (half_ < 1.6) c = 4;
    put(c, c > 0);
}
