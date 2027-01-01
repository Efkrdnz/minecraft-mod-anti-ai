#version 150
#moj_import <examplemod:ability_fx.glsl>

// A clump of dead reeds that all lean one way, black against the night, with a little light on one side. Some are snapped. Knob = share that is grown.
uniform float Clock;

void main() {
    vec2 p = floor(texel) + 0.5;
    int s0 = seed(), c = -1;
    if (p.y > Size.y * Knob * 1.05) discard;
    for (int i = 0; i < 8; i++) {
        float tall = Size.y * mix(0.35, 0.96, pow(hash(ivec2(i, 1), s0), 1.4)), foot = Size.x * (0.08 + 0.62 * hash(ivec2(i, 2), s0));
        float lean = mix(0.10, 0.30, hash(ivec2(i, 3), s0)), snap = hash(ivec2(i, 4), s0) > 0.68 ? tall * mix(0.5, 0.75, hash(ivec2(i, 5), s0)) : 999.0;
        float sway = floor(asy_flicker(Clock, i, 11.0, uint(s0)) * 2.0) * step(tall * 0.55, p.y);
        float x = foot + floor(p.y * lean + p.y * p.y * 0.0022) + sway;
        if (p.y < min(tall, snap) && p.x > x - 0.6 && p.x < x + (p.y < tall * 0.5 ? 1.6 : 0.6)) c = max(c, p.x < x + 0.4 && hash(ivec2(int(p.y / 5.0), i), s0) > 0.6 ? 2 : 0);
        if (snap < 900.0) {                                              // the upper part hangs down from the break
            float down = snap - p.y, xs = foot + floor(snap * lean + snap * snap * 0.0022) + sway;
            if (down > 0.0 && down < (tall - snap) * 0.8 && abs(p.x - xs - floor(down * 0.7)) < 0.7) c = max(c, 0);
        } else if (hash(ivec2(i, 6), s0) > 0.45 && p.y > tall - 9.0 && p.y < tall - 1.0 && abs(p.x - x - 0.4) < (p.y > tall - 3.0 ? 1.0 : 1.7)) c = max(c, p.x < x - 0.4 ? 2 : 0);
    }
    if (c < 0) discard;
    put(c, true);
}
