#version 150

// Pixel dissolve for death or teleport. REPLACES the model's normal pass.
// fxData: r progress (0 whole .. 1 gone), g seed, b palette 0 ember, 1 soul, 2 ash.
// Life: 20 ticks for a mob, stepped every 2 ticks by the Java side.
// Broken symmetry: clumps of 5 texels from the seed, a different seed per limb, and the
// texture's own bright texels (eyes, buckles) hold out longest.

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:entity_fx.glsl>

uniform sampler2D Sampler0; // the texture the model already uses

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
uniform int FogShape;

in vec2 texCoord0;
in float faceShade;
in float worldUp;
in vec3 lightColor;
in vec4 overlayColor;
in vec3 worldPos;
flat in vec4 fxData;

out vec4 fragColor;

vec3 edgeColor(int palette, bool hot) {
    if (palette == 1) return hot ? vec3(0.62, 0.95, 0.89) : vec3(0.11, 0.42, 0.46);
    if (palette == 2) return hot ? vec3(0.63, 0.60, 0.56) : vec3(0.27, 0.25, 0.25);
    return hot ? vec3(1.00, 0.80, 0.36) : vec3(0.72, 0.24, 0.09);
}

void main() {
    vec4 base = texture(Sampler0, texCoord0);
    if (base.a < 0.1) discard;

    vec2 grid = vec2(textureSize(Sampler0, 0));
    vec2 t = px_cell(texCoord0, grid) + 0.5;
    uint seed = efx_seed(fxData);
    float progress = fxData.r;
    int palette = efx_byte(fxData.b);

    float order = asy_order(t, 5.0, seed);
    order = mix(order, 1.0, 0.35 * smoothstep(0.35, 0.9, efx_luma(base.rgb)));
    // A sprinkle of single texels, so clumps do not have clean outlines.
    order = clamp(order + (asy_rand(ivec2(t), seed + 5u) - 0.5) * 0.09, 0.0, 1.0);
    if (!asy_alive(order, progress)) discard;

    vec3 color = base.rgb;
    float glow = 0.0;
    if (progress > 0.0) {
        if (asy_dying(order, progress, 0.03)) {
            color = edgeColor(palette, true);
            glow = palette == 2 ? 0.0 : 1.0;
        } else if (asy_dying(order, progress, 0.08)) {
            color = edgeColor(palette, false);
        }
    }
    fragColor = efx_finish(color, faceShade, lightColor, overlayColor, glow,
        efx_fog_distance(worldPos, FogShape), FogStart, FogEnd, FogColor) * ColorModulator;
}
