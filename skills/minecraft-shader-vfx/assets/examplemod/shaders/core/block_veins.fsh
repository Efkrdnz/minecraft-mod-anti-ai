#version 150

// Glowing channels on a machine, altar or ore. A quad laid on one block face.
// Sampler0 is a DRAWN mask, 16x16: alpha = channel, red = order from the source (0) to the tips
// (255). The drawing makes the shape and its lack of symmetry; the shader only moves the light.
// fxData: r how far the channels are filled 0..1, g seed, b palette 0 copper, 1 soul, 2 sculk.
// Two pulses run from the source, 1 step every 3 ticks, unevenly spaced.

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:entity_fx.glsl>

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
uniform int FogShape;
uniform float GameTime;

in vec2 texCoord0;
in float faceShade;
in vec3 lightColor;
in vec3 worldPos;
flat in vec4 fxData;

out vec4 fragColor;

vec3 vein(int palette, int i) {
    if (palette == 1) return px_ramp4(i, vec3(0.06, 0.20, 0.24), vec3(0.09, 0.42, 0.47), vec3(0.25, 0.75, 0.76), vec3(0.76, 0.97, 0.93));
    if (palette == 2) return px_ramp4(i, vec3(0.02, 0.13, 0.18), vec3(0.02, 0.32, 0.38), vec3(0.09, 0.62, 0.60), vec3(0.64, 0.92, 0.80));
    return px_ramp4(i, vec3(0.25, 0.10, 0.07), vec3(0.58, 0.25, 0.13), vec3(0.93, 0.52, 0.22), vec3(1.00, 0.87, 0.58));
}

void main() {
    vec4 mask = texture(Sampler0, texCoord0);
    if (mask.a < 0.5 || fxData.r <= 0.0) discard;

    vec2 t = px_cell(texCoord0, vec2(textureSize(Sampler0, 0))) + 0.5;
    uint seed = efx_seed(fxData);
    float order = mask.r;
    float gap = fxData.r - order * 0.98;
    if (gap < 0.0) discard;

    float frame = px_frame(px_ticks(GameTime), 3.0, float(seed % 40u));
    float head = frame / 20.0;
    float a = fract(head - order * 0.7);            // steps behind the first pulse
    float b = fract(head - order * 0.7 - 0.37);     // the second one follows too soon
    int i = asy_rand(ivec2(t), seed) > 0.70 ? 0 : 1;
    if (a < 0.10) i = 3;
    else if (a < 0.20 || b < 0.05) i = 2;
    if (fxData.r < 1.0 && gap < 0.08) i = 3;        // filling front

    fragColor = efx_finish(vein(efx_byte(fxData.b), i), faceShade, lightColor, vec4(1.0), px_emissive(i, 2),
        efx_fog_distance(worldPos, FogShape), FogStart, FogEnd, FogColor) * ColorModulator;
}
