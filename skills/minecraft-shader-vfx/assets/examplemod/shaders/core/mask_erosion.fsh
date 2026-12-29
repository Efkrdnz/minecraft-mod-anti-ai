#version 150

#moj_import <examplemod:drawn_shape.glsl>

// A hand-drawn mask does the shape, the shader only does colour, order and time.
// Quad 2 x 1 blocks, 32 x 16 texels, +x = swing direction. Life 8 ticks.
// Sampler0 (nearest filter, no mipmap), drawn by hand:
//   red   = palette step: 0 empty, 85 dark, 170 mid, 255 light
//   green = when it appears: 0 first .. 255 last (paint it along the stroke)
uniform sampler2D Sampler0;
uniform int Seed;
uniform float Age;

in vec2 texCoord0;
in vec4 vertexColor;
out vec4 fragColor;

const vec2 GRID = vec2(32.0, 16.0);
const vec3 RAMP[3] = vec3[3](
    vec3( 62.0,  84.0, 108.0) / 255.0, vec3(132.0, 170.0, 184.0) / 255.0,
    vec3(236.0, 244.0, 238.0) / 255.0);

void main() {
    uint seed = uint(Seed);
    float age = floor(Age);
    vec2 t = floor(texCoord0 * GRID) + 0.5;
    vec4 m = texture(Sampler0, asy_flip_side(t / GRID, seed));
    int tone = int(floor(m.r * 3.0 + 0.5));
    if (tone == 0) discard;

    float shown = min(1.0, (age + 1.0) / 3.0);                 // drawn in 3 ticks
    if (m.g + 0.2 * asy_noise(t, 3.0, seed) > shown + 0.2) discard;  // torn front, not a straight cut

    float gone = clamp((age - 2.0) / 6.0, 0.0, 1.0);
    float order = asy_order_along(asy_order(t, 4.0, seed), m.g, 0.5);   // start of the stroke leaves first
    if (!asy_alive(order, gone)) discard;
    if (gone > 0.0 && asy_dying(order, gone, 0.2)) tone = max(1, tone - 1);
    fragColor = vec4(RAMP[tone - 1], 1.0) * vertexColor;
}
