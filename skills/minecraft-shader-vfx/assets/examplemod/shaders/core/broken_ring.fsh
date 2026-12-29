#version 150

#moj_import <examplemod:drawn_shape.glsl>

// Ground slam ring. Flat quad, 3 x 3 blocks, 48 texels = 16 per block, u = +X, v = +Z.
// Dust, not light: tint vertexColor with the light at that spot.
// Life 12 ticks. Asymmetry: heavier toward aim, unequal gaps, chipped rim, tail side goes first.
uniform int Seed;
uniform float Age;
uniform vec2 Aim;        // caster's aim in quad axes, v grows downward; never (0, 0)

in vec2 texCoord0;
in vec4 vertexColor;
out vec4 fragColor;

const float GRID = 48.0;
const vec3 LIGHT = vec3(242.0, 230.0, 200.0) / 255.0;
const vec3 MID   = vec3(201.0, 166.0, 107.0) / 255.0;
const vec3 DARK  = vec3(138.0, 100.0,  64.0) / 255.0;
const vec3 DEEP  = vec3( 74.0,  51.0,  36.0) / 255.0;

void main() {
    uint seed = uint(Seed);
    float age = floor(Age);
    vec2 t = floor(texCoord0 * GRID) + 0.5;
    vec2 d = asy_warp(t, 7.0, 1.0, seed) - GRID * 0.5;
    vec2 aim = normalize(Aim);
    float turn = asy_turn(d);

    // Fast start, then almost still. The table is the easing.
    float grow[6] = float[6](7.0, 12.0, 16.0, 18.0, 19.0, 20.0);
    float radius = grow[min(int(age), 5)];
    d -= aim * radius * 0.08;                                   // centre slides toward the aim

    float thick = asy_lean(d, aim, 3.0, 6.0) * (age < 4.0 ? 1.0 : 0.75);
    vec3 ring = asy_ring(d, radius, thick, radius * 0.07, seed);
    if (ring.x < 0.5 || asy_gaps(turn, 7, 0.16, seed) < 0.5) discard;

    if (asy_chip(t, (1.0 - ring.y) * ring.z, 1.5, seed) <= 0.0) discard;

    float gone = clamp((age - 3.0) / 9.0, 0.0, 1.0);
    float order = asy_order_along(asy_order(t, 5.0, seed), asy_lean(d, aim, 0.0, 1.0), 0.4);
    if (!asy_alive(order, gone)) discard;

    vec3 c = ring.y > 0.7 ? LIGHT : (ring.y > 0.35 ? MID : DARK);
    if (gone > 0.0 && asy_dying(order, gone, 0.12)) c = DEEP;
    fragColor = vec4(c, 1.0) * vertexColor;
}
