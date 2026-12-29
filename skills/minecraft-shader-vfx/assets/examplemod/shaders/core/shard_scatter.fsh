#version 150

#moj_import <examplemod:drawn_shape.glsl>

// Debris thrown along the aim. Camera-facing quad, 2 x 2 blocks, 32 texels, upright.
// Stone, not light: tint vertexColor with the light at that spot.
// Life 14 ticks. Asymmetry: 1 big, 3 medium, 5 small; cone instead of a circle; late starters.
uniform int Seed;
uniform float Age;
uniform vec2 Aim;        // caster's aim in quad axes, v grows downward; never (0, 0)

in vec2 texCoord0;
in vec4 vertexColor;
out vec4 fragColor;

const float GRID = 32.0;
const vec3 RAMP[3] = vec3[3](
    vec3(214.0, 204.0, 184.0) / 255.0, vec3(150.0, 134.0, 114.0) / 255.0,
    vec3( 84.0,  72.0,  66.0) / 255.0);

void main() {
    uint seed = uint(Seed);
    vec2 t = floor(texCoord0 * GRID) + 0.5;
    vec2 aim = normalize(Aim);
    vec2 d = t - floor(GRID * 0.5 - aim * 9.0) - 0.5;            // starts at the side it came from

    // Two groups on their own clock, so not everything leaves on tick 0.
    int hit = 0;
    for (int g = 0; g < 2; g++) {
        float a = asy_part_age(Age, g, 2.0, seed);
        if (a < 0.0 || a > 11.0) continue;
        float travel = 22.0 * (1.0 - pow(0.72, a + 1.0));       // drag: fast, then slow
        vec2 fall = vec2(0.0, floor(0.06 * a * a + 0.5));     // texels, v grows downward
        int s = asy_shards(d - fall, aim, travel, 0.14, g * 5, g == 0 ? 5 : 4, seed);
        if (s != 0 && (s == 1 || a < (s == 2 ? 10.0 : 7.0)) && (hit == 0 || s < hit)) hit = s;
    }
    if (hit == 0) discard;
    fragColor = vec4(RAMP[hit - 1], 1.0) * vertexColor;
}
