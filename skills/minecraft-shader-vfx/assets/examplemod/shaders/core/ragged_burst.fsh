#version 150

#moj_import <examplemod:drawn_shape.glsl>

// Impact burst. Camera-facing quad, 2 x 2 blocks, 32 texels = 16 per block, upright. Full bright.
// Life 7 ticks. Asymmetry: one hero spike, unequal widths, bright core pushed off centre.
uniform int Seed;
uniform float Age;
uniform vec2 Aim;        // caster's aim in quad axes, v grows downward; never (0, 0)

in vec2 texCoord0;
in vec4 vertexColor;
out vec4 fragColor;

const float GRID = 32.0;
const vec3 RAMP[4] = vec3[4](
    vec3(255.0, 243.0, 196.0) / 255.0, vec3(244.0, 197.0,  66.0) / 255.0,
    vec3(217.0, 106.0,  28.0) / 255.0, vec3(122.0,  40.0,  20.0) / 255.0);

void main() {
    uint seed = uint(Seed);
    int age = int(floor(Age));
    vec2 t = floor(texCoord0 * GRID) + 0.5;
    vec2 aim = normalize(Aim);
    vec2 d = t - GRID * 0.5 + aim * 2.0;                       // body sits behind the hit point

    float reach[7] = float[7](7.0, 13.0, 15.0, 15.0, 14.0, 13.0, 12.0);
    int k = min(age, 6);
    float rMax = reach[k] * asy_lean(d, aim, 0.65, 1.1);
    float edge = asy_burst(asy_turn(d), 9, rMax * 0.35, rMax, seed);
    if (length(d) >= edge) discard;

    float gone = clamp((float(age) - 2.0) / 5.0, 0.0, 1.0);
    float heat = asy_offcentre(d * (rMax / edge), rMax, aim * rMax * 0.35);
    float order = asy_order_along(asy_order(t, 5.0, seed), 1.0 - length(d) / 16.0, 0.35);
    if (!asy_alive(order, gone)) discard;

    int band = heat < 0.38 ? 0 : (heat < 0.68 ? 1 : 2);
    band = min(3, band + (age >= 3 ? 1 : 0));                  // cools one palette step at tick 3
    if (gone > 0.0 && asy_dying(order, gone, 0.15)) band = 3;
    fragColor = vec4(RAMP[band], 1.0) * vertexColor;
}
