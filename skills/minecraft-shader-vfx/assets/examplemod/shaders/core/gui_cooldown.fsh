#version 150

// Ability icon that comes back texel by texel. Sampler0 is the icon's OWN png, not an atlas.
// fxData: r progress (0 just used .. 1 ready), g seed, b mode 0 fills upward, 1 clockwise.
// Both edges are torn by whole texels, and the clock starts a little before twelve.

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:entity_fx.glsl>

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;

in vec2 texCoord0;
flat in vec4 fxData;

out vec4 fragColor;

void main() {
    vec4 base = texture(Sampler0, texCoord0);
    if (base.a < 0.1) discard;

    vec2 size = vec2(textureSize(Sampler0, 0));
    vec2 t = px_cell(texCoord0, size) + 0.5;
    uint seed = efx_seed(fxData);
    float progress = fxData.r;

    float gap;   // texels past the edge, > 0 = ready
    if (efx_byte(fxData.b) == 1) {
        vec2 d = t - size * 0.5;
        float turn = fract(asy_turn(vec2(-d.y, d.x)) + 0.045);       // 0 just left of the top
        gap = (progress - turn) * 3.1416 * size.x * 0.5 + (asy_rand(ivec2(t), seed) - 0.5) * 1.2;
        if (progress <= 0.0) gap = -9.0;
    } else {
        float jag = floor(asy_rand(int(t.x) / 2, seed) * 3.0) - 1.0; // columns in pairs
        float row = floor(progress * (size.y + 2.0) + 0.5) - 1.0 + jag;
        gap = row - (size.y - t.y);
    }

    vec3 color = base.rgb;
    if (progress < 1.0 && gap <= 0.0) {
        // Spent: three cold dark shades picked by the icon's own shading, no see-through black.
        color = px_ramp4(efx_tone(base.rgb, 0.05, 0.80),
            vec3(0.11, 0.11, 0.13), vec3(0.20, 0.20, 0.23), vec3(0.31, 0.31, 0.34), vec3(0.43, 0.43, 0.45));
    } else if (progress < 1.0 && gap <= 1.0 && efx_luma(base.rgb) > 0.3) {
        color = min(base.rgb * 1.25 + 0.18, vec3(1.0));              // the row that just came back
    }
    fragColor = vec4(color, 1.0) * ColorModulator;
}
