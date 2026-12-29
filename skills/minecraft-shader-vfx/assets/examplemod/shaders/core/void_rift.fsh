#version 150

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:pixel_look_frag.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:zone_fx.glsl>

// VOID RIFT: a tear in the air on one upright quad, with depth behind it.
// r = open step 0..15, g = seed, b = half width in texels, a = half height in texels.
// Asymmetry: the spine is a crooked line, left and right lip have different profiles, the widest
// point sits above the middle, side cracks leave on one side more than on the other.

uniform vec3 Ramp0;     // darkest
uniform vec3 Ramp1;
uniform vec3 Ramp2;
uniform vec3 Ramp3;     // brightest, used on few texels
uniform float GameTime;
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in vec2 blockUv;
in vec3 viewPos;
in vec2 soft;
flat in ivec4 data;

out vec4 fragColor;

void paint(int shade) {
    vec3 c = px_ramp4(shade, Ramp0, Ramp1, Ramp2, Ramp3);
    c = px_fog(c, px_fog_amount(length(viewPos), FogStart, FogEnd), FogColor);
    fragColor = vec4(c, 1.0) * ColorModulator;
}

float lip(float y, int side, uint seed, float ticks) {
    float seg = y / 5.0 + 0.7 * asy_rand(side, seed + 1u);
    int i = int(floor(seg));
    float a = asy_rand(ivec2(i, side), seed + 2u);
    float b = asy_rand(ivec2(i + 1, side), seed + 2u);
    float jag = mix(a, b, fract(seg));
    float twitch = asy_flicker(ticks, i * 2 + side, 6.0, seed) > 0.8 ? 1.0 : 0.0;
    return mix(0.35, 1.0, jag) - 0.12 * twitch;
}

void main() {
    float open = float(data.r & 15) / 15.0;
    uint seed = z_seed(data.g);
    vec2 size = vec2(data.b, data.a);
    float ticks = px_ticks(GameTime);
    vec2 t = z_texel(blockUv);

    // First a hairline runs to full length, then it is pulled apart.
    float length_ = clamp(open * 2.2, 0.0, 1.0);
    float width = clamp(open * 1.7 - 0.55, 0.06, 1.0);

    // Spine: straight pieces of unequal length with a kink at each joint.
    vec3 joint = asy_sector((t.y / size.y * 0.5 + 0.5) * 0.98, 6, 0.8, seed + 4u);
    float k0 = asy_rand(int(joint.x), seed + 5u);
    float k1 = asy_rand(int(joint.x) + 1, seed + 5u);
    float lean = asy_pick(6, 0.10, 0.22, seed) * (asy_rand(7, seed) < 0.5 ? -1.0 : 1.0);
    float spine = (mix(k0, k1, joint.y) - 0.5) * 0.8 * size.x + lean * t.y;

    float y = t.y / (size.y * length_);
    float peak = asy_pick(8, 0.10, 0.40, seed);
    float profile = y < peak ? (y + 1.0) / (peak + 1.0) : (1.0 - y) / (1.0 - peak);
    profile = pow(max(profile, 0.0), 0.8);
    int side = t.x < spine ? 0 : 1;
    float reach = size.x * 0.80 * width * profile * lip(t.y, side, seed, ticks) * (side == 0 ? 1.0 : 0.7);
    float inside = (abs(y) < 1.0 ? max(reach, profile > 0.05 ? 0.7 : 0.0) : -9.0) - abs(t.x - spine);

    int shade = -1;
    if (inside > 0.0) {
        shade = z_void(blockUv, viewPos, ticks, seed);
        if (inside < 1.0) shade = side == 0 ? 3 : 2;
        else if (inside < 2.0 && asy_noise(t, 4.0, seed + 12u) > 0.5) shade = 1;
    } else if (width > 0.3) {
        // Side cracks: short, slanted, four at most.
        for (int i = 0; i < 4; i++) {
            float y0 = mix(-0.7, 0.75, asy_rand(i, seed + 20u)) * size.y;
            float dir = asy_rand(i, seed + 21u) < 0.7 ? -1.0 : 1.0;
            float out_ = (t.x - spine) * dir;
            float rise = asy_rand(i, seed + 22u) * 1.6 - 0.5;
            float bend = 2.0 * asy_noise(vec2(out_, float(i) * 20.0), 3.0, seed + 23u);
            float far = size.x * mix(0.25, 0.75, asy_rand(i, seed + 24u)) * width;
            if (out_ > 0.0 && out_ < far && abs(t.y - y0 - floor(out_ * rise + bend)) < 0.6 * (1.0 + abs(rise)))
                shade = out_ < far * 0.5 ? 2 : 1;
        }
    }
    if (shade < 0) discard;
    paint(shade);
}
