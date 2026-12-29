#version 150

// Charring and embers. A pass ON TOP: untouched texels are discarded.
// fxData: r progress (0 none .. 1 all charred), g seed, b = 0 fire, 1 soul fire.
// Embers change every 4 ticks, each clump on its own beat. The rest of the char is still.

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

vec3 ember(int kind, int i) {
    if (kind == 1) return px_ramp4(i, vec3(0.05, 0.27, 0.32), vec3(0.10, 0.51, 0.55), vec3(0.34, 0.82, 0.80), vec3(0.80, 0.98, 0.94));
    return px_ramp4(i, vec3(0.45, 0.11, 0.06), vec3(0.78, 0.27, 0.07), vec3(0.96, 0.55, 0.15), vec3(1.00, 0.87, 0.49));
}

void main() {
    vec4 base = texture(Sampler0, texCoord0);
    if (base.a < 0.1) discard;

    vec2 t = px_cell(texCoord0, vec2(textureSize(Sampler0, 0))) + 0.5;
    uint seed = efx_seed(fxData);
    float progress = fxData.r;
    int kind = efx_byte(fxData.b);

    float order = asy_order(t, 5.0, seed);
    if (asy_alive(order, progress)) discard;

    // Charcoal keeps the drawing: three warm near-blacks picked by the texture's own shade.
    int i = efx_tone(base.rgb, 0.08, 0.62);
    vec3 color = px_ramp4(i, vec3(0.07, 0.05, 0.05), vec3(0.15, 0.11, 0.10), vec3(0.25, 0.19, 0.16), vec3(0.38, 0.31, 0.26));
    float glow = 0.0;

    // Burning front: the texels that caught fire last.
    if (asy_alive(order, progress - 0.06)) {
        color = ember(kind, asy_alive(order, progress - 0.03) ? 3 : 1);
        glow = 1.0;
    } else {
        // Leftover embers in 3 texel clumps. A clump is lit one beat in five.
        ivec2 clump = ivec2(floor(t / 3.0));
        int id = clump.x * 61 + clump.y * 17;
        float beat = asy_flicker(px_ticks(GameTime), id, 4.0, seed);
        if (beat > 0.80 && asy_rand(ivec2(t), seed + 301u) > 0.55) {
            color = ember(kind, beat > 0.92 ? 2 : 0);
            glow = 1.0;
        }
    }
    fragColor = efx_finish(color, faceShade, lightColor, overlayColor, glow,
        efx_fog_distance(worldPos, FogShape), FogStart, FogEnd, FogColor) * ColorModulator;
}
