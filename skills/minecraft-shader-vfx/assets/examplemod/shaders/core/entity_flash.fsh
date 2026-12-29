#version 150

// Hit flash. A pass ON TOP of the model: draws only the texels that are still lit up.
// fxData: r progress (0 = the hit frame .. 1 = over), g seed, b palette 0 bone, 1 hot, 2 cold.
// Life: 4 ticks. Frame 1 covers everything, then it breaks up in clumps. It never fades.
// The three tones follow the texture's own shades, so the drawing stays readable.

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

vec3 tone(int palette, int i) {
    if (palette == 1) return px_ramp4(i, vec3(0.62, 0.17, 0.10), vec3(0.93, 0.44, 0.19), vec3(1.00, 0.78, 0.42), vec3(1.00, 0.95, 0.78));
    if (palette == 2) return px_ramp4(i, vec3(0.20, 0.33, 0.55), vec3(0.44, 0.64, 0.82), vec3(0.75, 0.90, 0.95), vec3(0.96, 1.00, 0.98));
    return px_ramp4(i, vec3(0.58, 0.49, 0.42), vec3(0.85, 0.78, 0.68), vec3(0.96, 0.93, 0.85), vec3(1.00, 0.99, 0.95));
}

void main() {
    vec4 base = texture(Sampler0, texCoord0);
    if (base.a < 0.1) discard;

    vec2 t = px_cell(texCoord0, vec2(textureSize(Sampler0, 0))) + 0.5;
    uint seed = efx_seed(fxData);
    if (!asy_alive(asy_order(t, 4.0, seed), fxData.r)) discard;

    int i = efx_tone(base.rgb, 0.08, 0.62);
    if (fxData.r > 0.01) i = max(i - 1, 0);          // second frame is one shade down
    fragColor = efx_finish(tone(efx_byte(fxData.b), i), faceShade, lightColor, vec4(1.0), 1.0,
        efx_fog_distance(worldPos, FogShape), FogStart, FogEnd, FogColor) * ColorModulator;
}
