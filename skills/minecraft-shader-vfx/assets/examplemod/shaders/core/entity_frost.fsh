#version 150

// Ice creeping over a model. A pass ON TOP: texels that are not frozen are discarded.
// fxData: r progress (0 none .. 1 all), g seed, b = how much snow, 0..1.
// Hold progress at 0.45 to 0.7 for "frozen"; 1.0 hides the mob's drawing.
// Broken symmetry: seeded clumps, one seed per limb, and snow only on faces that look up.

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

vec3 ice(int i) {
    return px_ramp4(i, vec3(0.29, 0.43, 0.62), vec3(0.49, 0.66, 0.81), vec3(0.70, 0.84, 0.91), vec3(0.91, 0.97, 0.97));
}

void main() {
    vec4 base = texture(Sampler0, texCoord0);
    if (base.a < 0.1) discard;

    vec2 t = px_cell(texCoord0, vec2(textureSize(Sampler0, 0))) + 0.5;
    uint seed = efx_seed(fxData);
    float progress = fxData.r;
    float up = step(0.5, worldUp);

    float order = asy_order(t, 5.0, seed) - up * fxData.b * 0.45;
    if (asy_alive(max(order, 0.0), progress)) discard;

    int i = efx_tone(base.rgb, 0.08, 0.62);      // the mob's own drawing stays readable
    // Newest ice is the palest: it reads as a creeping rim, one texel or two wide.
    if (asy_alive(max(order, 0.0), progress - 0.07)) i = 3;
    // A few thin fracture lines where two noise fields cross.
    float crack = asy_noise(t, 6.0, seed + 211u);
    if (abs(crack - 0.52) < 0.022) i = min(i + 1, 3);
    if (up > 0.5 && asy_even(asy_noise(t, 3.0, seed + 223u)) < fxData.b) i = 3;

    fragColor = efx_finish(ice(i), faceShade, lightColor, overlayColor, 0.0,
        efx_fog_distance(worldPos, FogShape), FogStart, FogEnd, FogColor) * ColorModulator;
}
