#version 150

// Possessed or shadow look. A pass ON TOP: texels it has not taken are discarded.
// fxData: r progress (0 free .. 1 fully taken), g seed, b palette 0 ink, 1 blood, 2 bog.
// Wisps climb one whole texel every 5 ticks. Draw the eyes as a separate RenderType.eyes layer.
// Works on side faces of box UVs, where +v is down; on top and bottom faces it only drifts.

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:entity_fx.glsl>

uniform sampler2D Sampler0; // the texture the model already uses

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
uniform int FogShape;
uniform float GameTime;

in vec2 texCoord0;
in float faceShade;
in float worldUp;
in vec3 lightColor;
in vec4 overlayColor;
in vec3 worldPos;
flat in vec4 fxData;

out vec4 fragColor;

vec3 dark(int palette, int i) {
    if (palette == 1) return px_ramp4(i, vec3(0.09, 0.03, 0.05), vec3(0.19, 0.05, 0.08), vec3(0.33, 0.08, 0.11), vec3(0.55, 0.16, 0.15));
    if (palette == 2) return px_ramp4(i, vec3(0.04, 0.07, 0.05), vec3(0.08, 0.14, 0.10), vec3(0.14, 0.25, 0.16), vec3(0.31, 0.43, 0.22));
    return px_ramp4(i, vec3(0.05, 0.05, 0.09), vec3(0.09, 0.10, 0.17), vec3(0.15, 0.18, 0.28), vec3(0.29, 0.35, 0.47));
}

void main() {
    vec4 base = texture(Sampler0, texCoord0);
    if (base.a < 0.1) discard;

    vec2 t = px_cell(texCoord0, vec2(textureSize(Sampler0, 0))) + 0.5;
    uint seed = efx_seed(fxData);
    float progress = fxData.r;

    float frame = px_frame(px_ticks(GameTime), 5.0, float(seed % 5u));
    vec2 rising = t + vec2(0.0, frame);
    float wisp = asy_noise(vec2(rising.x * 1.8, rising.y), 6.0, seed + 401u);

    // The border wobbles with the wisps, so the taken area looks alive and not painted on.
    float order = clamp(asy_order(t, 6.0, seed) + (wisp - 0.5) * 0.18, 0.0, 1.0);
    if (asy_alive(order, progress)) discard;

    int i = min(efx_tone(base.rgb, 0.08, 0.62), 2);
    if (wisp > 0.66) i += 1;
    if (progress < 0.99 && asy_alive(order, progress - 0.05)) i = 0;   // dark rim
    fragColor = efx_finish(dark(efx_byte(fxData.b), i), mix(1.0, faceShade, 0.6), max(lightColor, vec3(0.35)),
        overlayColor, 0.0, efx_fog_distance(worldPos, FogShape), FogStart, FogEnd, FogColor) * ColorModulator;
}
