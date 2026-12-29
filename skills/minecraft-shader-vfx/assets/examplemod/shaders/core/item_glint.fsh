#version 150

// An enchantment shine that is not the purple one. REPLACES the item's normal pass.
// fxData: r unused, g palette * 64 + seed (palette 0 gilt, 1 frost, 2 moss), b sprite size in texels.
// A torn band crosses the sprite in whole texels, 2 texels every 2 ticks, then the item rests.
// One sweep is 45 frames of 2 ticks: about 1 second of movement, 3.5 seconds of nothing.
// Broken symmetry: parts of the band run late or early, band width changes per sweep, the line leans.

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

void shine(int palette, out vec3 warm, out vec3 hot) {
    warm = vec3(0.89, 0.66, 0.28); hot = vec3(1.00, 0.95, 0.74);
    if (palette == 1) { warm = vec3(0.45, 0.70, 0.85); hot = vec3(0.90, 0.98, 1.00); }
    if (palette == 2) { warm = vec3(0.52, 0.68, 0.30); hot = vec3(0.89, 0.97, 0.66); }
}

void main() {
    vec4 base = texture(Sampler0, texCoord0);
    if (base.a < 0.1) discard;

    float size = max(float(efx_byte(fxData.b)), 1.0);
    ivec2 c = ivec2(clamp(floor(spriteTexel), vec2(0.0), vec2(size - 1.0)));
    uint seed = efx_item_seed(fxData);

    float frame = px_frame(px_ticks(GameTime), 2.0, float(seed % 90u));
    int sweep = int(floor(frame / 45.0));
    float head = mod(frame, 45.0) * 2.0 * size / 16.0;

    // From the hilt corner to the tip corner, so the band crosses a blade and does not run along it.
    float along = floor(float(c.x) * 0.75 + size - 1.0 - float(c.y));
    float late = floor(asy_rand(ivec2((c.x + c.y) / 2, sweep), seed) * 3.0) - 1.0;
    float d = head - along - late;
    float width = 2.0 + floor(asy_rand(sweep, seed + 3u) * 2.0);

    vec3 color = base.rgb;
    float glow = 0.0;
    vec3 warm, hot;
    shine(efx_item_palette(fxData), warm, hot);
    float luma = efx_luma(base.rgb);
    if (luma > 0.16) {                          // outlines stay dark, so the silhouette holds
        if (d >= 0.0 && d < width) {
            color = mix(base.rgb, hot, 0.70);
            glow = 1.0;
        } else if ((d >= width && d < width + 2.0) || (d >= width + 4.0 && d < width + 5.0)) {
            color = mix(base.rgb, warm, 0.50);
        }
    }
    fragColor = efx_finish(color, faceShade, lightColor, vec4(1.0), glow,
        efx_fog_distance(worldPos, FogShape), FogStart, FogEnd, FogColor) * ColorModulator;
}
