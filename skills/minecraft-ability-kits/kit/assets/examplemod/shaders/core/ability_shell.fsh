#version 150
#moj_import <examplemod:ability_fx.glsl>

// The outside of a domain: black water that hangs in the air, with pale runs in a few places only. The same mesh as ability_sky.
// Knob = share that is shut. data.a / 16 = how far it has broken out here. After domain_shell.fsh of minecraft-shader-vfx.
uniform float Face;
uniform float Clock;

void main() {
    vec2 t = floor(texel) + 0.5;
    float gone = soft.w * 255.0 / 16.0;
    int s0 = seed();
    if (gone > 5.0 && !asy_alive(asy_order(t, 11.0, uint(s0 + 22)), (gone - 5.0) / 10.0)) discard;       // it comes down in shards
    vec2 q = t - Size * 0.5, p = vec2(t.x + Face * Size.x, t.y);
    if (Face > 3.5) p = vec2(floor(asy_turn(q) * Size.x * 2.6), 900.0 - floor(length(q)));                       // on the lid the runs start in the middle
    float high = Face > 3.5 ? 0.9 : t.y / Size.x * 1.4;
    float order = asy_order_along(asy_order(p, 14.0, uint(s0)), high, 0.6);
    if (Knob < 1.0 && asy_alive(order, Knob)) discard;
    int c = 0;
    float fall = floor(Clock / 3.0);
    // runs: long, upright, crowded in some places and missing in others; they sink a texel every third tick
    float crowd = asy_even(lumps(p, 52.0, s0 + 5));
    float run = asy_even(lumps(vec2(p.x + floor(p.y * 0.12), (p.y + fall) * 0.12), 4.0, s0 + 1));
    if (run > 1.02 - 0.55 * crowd) c = 1;
    if (run > 1.18 - 0.50 * crowd) c = 2;
    float thin = floor(p.x + 5.0 * lumps(vec2(0.0, p.y), 13.0, s0 + 3));
    if (crowd > 0.72 && hash(ivec2(int(thin), 2), s0) > 0.93 && lumps(vec2(p.x, (p.y + fall * 2.0) * 0.3), 5.0, s0 + 4) > 0.45) c = 3;
    if (Knob < 1.0 && asy_alive(order, Knob - 0.05)) c = 4;
    if (gone > 0.0 && abs(lumps(p, 9.0, s0 + 6) - 0.5) < 0.007 * min(gone, 5.0)) c = 4;
    put(c, true);
}
