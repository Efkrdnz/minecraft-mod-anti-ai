#version 150

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:pixel_look_frag.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:zone_fx.glsl>

// WARD DOME: a standing barrier you can walk into. Dented low-poly shell.
// r = open 0..255, g = seed, b = height 0..255 (interpolated), a = hit strength 0..255 (interpolated).
// Asymmetry: strokes of different length on rows with different speeds, dense near the ground
// and near the viewer, almost empty at the top. No line runs all the way round.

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

void main() {
    uint seed = z_seed(data.g);
    float ticks = px_ticks(GameTime);
    vec2 t = z_texel(blockUv);
    vec3 snapped = z_snap(vec3(soft, length(viewPos)), blockUv);
    float height = clamp(snapped.x, 0.0, 1.0);
    float hit = clamp(snapped.y, 0.0, 1.0);
    float near = snapped.z;

    // Opens from the ground up, one side ahead of the other.
    float front = float(data.r) / 255.0 * 1.45 - 0.2;
    float lead = front - height - 0.35 * asy_noise(t, 22.0, seed + 2u);
    if (lead < 0.0) discard;
    int shade = -1;
    if (data.r < 255 && lead < 0.035) shade = 3;

    // Broken strokes on slanted rows, 6 texels apart, each row on its own clock.
    float slant = t.y + floor(t.x * 0.37);
    float row = floor(slant / 6.0);
    int rowId = int(row);
    float speed = floor(asy_rand(rowId, seed + 3u) * 3.0) - 1.0;         // -1, 0 or 1 texel
    float frame = px_frame(ticks, asy_rand(rowId, seed + 4u) < 0.5 ? 3.0 : 4.0, float(rowId & 7));
    float len = mix(5.0, 19.0, asy_rand(rowId, seed + 6u));
    float x = t.x + speed * frame + 50.0 * asy_rand(rowId, seed + 7u);
    float piece = floor(x / len);
    float amount = mix(0.62, 0.22, smoothstep(0.0, 0.8, height));
    amount = max(amount, near < 3.0 ? 0.8 : (near < 5.0 ? 0.5 : 0.0));
    amount *= 0.35 + 1.1 * asy_even(asy_noise(t, 40.0, seed + 8u));      // big bare areas
    float within = x - piece * len;
    float bend = floor(3.0 * asy_noise(vec2(x, row * 9.0), 7.0, seed + 12u));
    float line = mod(slant, 6.0) - bend;
    if (asy_rand(ivec2(int(piece), rowId), seed + 9u) < amount && within < len - 2.0) {
        if (line > 0.0 && line < 1.0) shade = max(shade, within < 3.0 ? 2 : 1);
        if (line > 1.0 && line < 2.0 && asy_rand(rowId, seed + 10u) < 0.3) shade = max(shade, 0);
    }

    // Where it meets the ground: an uneven foot, 1 to 4 texels.
    float foot = 1.0 + 3.5 * asy_noise(vec2(t.x, 0.0), 6.0, seed + 11u);
    float footGap = asy_noise(vec2(t.x, 90.0), 11.0, seed + 13u);
    if (t.y > 0.0 && t.y < foot && blockUv.x < 200.0 && footGap < 0.60) shade = max(shade, t.y < 1.0 ? 2 : 1);

    // Hit: a dent that fills in clumps. The strength field only says where, the clumps give the edge.
    if (hit > 0.04) {
        float body = asy_even(asy_noise(t, 5.0, seed + 14u)) * 0.6 + asy_even(asy_noise(t, 12.0, seed + 15u)) * 0.4;
        if (body < hit * 1.05 - 0.08) shade = body < hit * 1.05 - 0.55 ? 3 : (body < hit * 1.05 - 0.24 ? 2 : 1);
    }
    if (shade < 0) discard;
    paint(shade);
}
