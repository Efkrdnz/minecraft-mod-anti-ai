#version 150

#moj_import <examplemod:drawn_shape.glsl>

// Projectile body. Camera-facing quad, 1 x 1 block, 16 texels, upright. Full bright.
// Loops. Asymmetry: hot spot toward the front, warped outline re-rolled every 3 ticks, torn tail.
uniform int Seed;
uniform float Age;
uniform vec2 Aim;        // caster's aim in quad axes, v grows downward; never (0, 0)

in vec2 texCoord0;
in vec4 vertexColor;
out vec4 fragColor;

const float GRID = 16.0;
const vec3 RAMP[4] = vec3[4](
    vec3(236.0, 242.0, 178.0) / 255.0, vec3(158.0, 192.0,  74.0) / 255.0,
    vec3( 84.0, 128.0,  52.0) / 255.0, vec3( 38.0,  64.0,  40.0) / 255.0);

void main() {
    uint seed = uint(Seed);
    uint pose = seed + uint(floor(Age / 3.0)) * 977u;          // a new drawing every 3 ticks
    vec2 t = floor(texCoord0 * GRID) + 0.5;
    vec2 d = asy_warp(t, 5.0, 0.8, pose) - 8.0;
    vec2 aim = normalize(Aim);
    d = vec2(dot(d, aim), dot(d, vec2(-aim.y, aim.x))) - vec2(1.0, 0.0);   // turn the maths, not the quad

    float radius = 5.2;
    float tail = d.x < 0.0 ? 0.62 : 1.0;                       // stretched behind the front
    float heat = asy_offcentre(vec2(d.x * tail, d.y), radius, vec2(1.8, -0.6));
    if (heat > 1.0) discard;
    if (d.x < -2.0 && !asy_alive(asy_order(t, 3.0, pose), clamp((-d.x - 2.0) / 7.0, 0.0, 0.8))) discard;

    int band = heat < 0.3 ? 0 : (heat < 0.6 ? 1 : (heat < 0.85 ? 2 : 3));
    fragColor = vec4(RAMP[band], 1.0) * vertexColor;
}
