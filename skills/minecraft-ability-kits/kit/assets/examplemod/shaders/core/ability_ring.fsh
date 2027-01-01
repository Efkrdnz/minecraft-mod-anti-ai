#version 150
#moj_import <examplemod:ability_fx.glsl>

// A torn ring of pressure on a flat quad, for a muzzle, a kick-off or the ground. It grows at once and then falls apart.
// Knob: 0 = glows, 1 = dust that takes the world's light. After broken_ring.fsh of minecraft-shader-vfx.
uniform vec2 Aim;          // the heavy side, in quad axes; never (0, 0)
uniform float Thick;       // texels at the heavy side

void main() {
    int s0 = seed();
    uint sd = uint(s0);
    int age = int(Age);
    vec2 t = floor(texel) + 0.5;
    vec2 d = asy_warp(t, 7.0, 1.0, sd) - Size * 0.5;
    vec2 aim = normalize(Aim);
    float unit = min(Size.x, Size.y) * 0.5;
    float turn = asy_turn(d), k = Age / max(Life, 1.0);
    float grow[6] = float[6](0.40, 0.66, 0.82, 0.90, 0.94, 0.96);
    float radius = unit * grow[min(age, 5)];
    d -= aim * radius * 0.08;                            // the middle slides toward the heavy side

    float thick = asy_lean(d, aim, Thick * 0.45, Thick) * (k < 0.35 ? 1.0 : k < 0.65 ? 0.7 : 0.45);
    vec3 ring = asy_ring(d, radius, thick, radius * 0.08, sd);
    if (ring.x < 0.5 || asy_gaps(turn, 7, 0.17, sd) < 0.5) discard;
    if (asy_chip(t, (1.0 - ring.y) * ring.z, 1.5, sd) <= 0.0) discard;
    float gone = clamp((k - 0.3) / 0.7, 0.0, 1.0);
    float order = asy_order_along(asy_order(t, 5.0, sd), asy_lean(d, aim, 0.0, 1.0), 0.4);
    if (!asy_alive(order, gone)) discard;

    int c = ring.y > 0.62 ? 4 : ring.y > 0.3 ? 3 : 2;
    if (gone > 0.0 && asy_dying(order, gone, 0.14)) c = 1;
    if (Knob > 0.5) c = max(c - 1, 1);
    put(c, Knob < 0.5);
}
