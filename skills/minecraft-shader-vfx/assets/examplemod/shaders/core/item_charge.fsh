#version 150

// Weapon that heats up from hilt to tip. REPLACES the item's normal pass.
// fxData: r charge 0..1, g palette * 64 + seed (palette 0 forge, 1 storm, 2 venom), b sprite size.
// The hilt is the bottom left of the sprite, as in vanilla handheld items.
// Broken symmetry: the front is torn by clumps, and at full charge single texels spit at random.

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:entity_fx.glsl>

uniform sampler2D Sampler0; // block atlas

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
uniform int FogShape;
uniform float GameTime;

in vec2 texCoord0;
in vec2 spriteTexel;
in float faceShade;
in vec3 lightColor;
in vec3 worldPos;
flat in vec4 fxData;

out vec4 fragColor;

vec3 heat(int palette, int i) {
    if (palette == 1) return px_ramp4(i, vec3(0.13, 0.20, 0.38), vec3(0.25, 0.45, 0.71), vec3(0.56, 0.80, 0.93), vec3(0.95, 1.00, 0.96));
    if (palette == 2) return px_ramp4(i, vec3(0.13, 0.25, 0.10), vec3(0.32, 0.51, 0.13), vec3(0.65, 0.79, 0.24), vec3(0.95, 0.98, 0.63));
    return px_ramp4(i, vec3(0.40, 0.09, 0.07), vec3(0.76, 0.24, 0.08), vec3(0.97, 0.57, 0.16), vec3(1.00, 0.92, 0.58));
}

void main() {
    vec4 base = texture(Sampler0, texCoord0);
    if (base.a < 0.1) discard;

    float size = max(float(efx_byte(fxData.b)), 2.0);
    vec2 c = clamp(floor(spriteTexel), vec2(0.0), vec2(size - 1.0));
    uint seed = efx_item_seed(fxData);
    float charge = fxData.r;
    int palette = efx_item_palette(fxData);

    float along = (c.x + size - 1.0 - c.y) / (2.0 * size - 2.0);
    float order = along * 0.90 + (asy_noise(c + 0.5, 3.0, seed) - 0.5) * 0.22 + 0.05;
    float gap = charge - order;                 // > 0 once the heat has passed this texel

    vec3 color = base.rgb;
    float glow = 0.0;
    if (charge > 0.0 && gap > 0.0) {
        int i = efx_tone(base.rgb, 0.05, 0.75);
        if (gap < 0.07 && charge < 1.0) i = min(i + 1, 3);        // brighter at the front
        float frame = px_frame(px_ticks(GameTime), 3.0, float(seed % 3u));
        if (charge >= 1.0 && asy_rand(ivec2(c) + ivec2(0, int(frame) * 37), seed) > 0.90) i = 3;
        color = heat(palette, i);
        glow = px_emissive(i, 1);               // the darkest shade still takes world light
    }
    fragColor = efx_finish(color, faceShade, lightColor, vec4(1.0), glow,
        efx_fog_distance(worldPos, FogShape), FogStart, FogEnd, FogColor) * ColorModulator;
}
