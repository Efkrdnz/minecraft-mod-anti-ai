// entity_fx.glsl - shared parts for shaders that sit on an entity, armor piece, item or block.
// Put it at assets/<modid>/shaders/include/entity_fx.glsl and write, after #version:
//     #moj_import <examplemod:entity_fx.glsl>
// Needs pixel_look.glsl (px_) and drawn_shape.glsl (asy_) imported before it.
//
// The vertex colour is DATA here, not a tint (see FxColor.java):
//     r = progress 0..1   g = seed 0..255   b = variant or sprite size   a = always 1
// Vertex data is used instead of uniforms because many entities share one draw call.
#ifndef EFX_ENTITY_FX
#define EFX_ENTITY_FX

int efx_byte(float channel) {
    return int(channel * 255.0 + 0.5);
}

uint efx_seed(vec4 fx) {
    return uint(efx_byte(fx.g)) * 131u + 7u;
}

// Items need b for the sprite size, so g holds both: palette * 64 + seed 0..63.
int efx_item_palette(vec4 fx) {
    return efx_byte(fx.g) / 64;
}
uint efx_item_seed(vec4 fx) {
    return uint(efx_byte(fx.g) % 64) * 131u + 7u;
}

// 0..1 brightness of a texture colour, by eye.
float efx_luma(vec3 c) {
    return dot(c, vec3(0.30, 0.59, 0.11));
}

// Which of the texture's own shades a texel is: 0 outline and shadow .. 3 highlight.
// lo and hi are the darkest and brightest brightness the texture really uses.
int efx_tone(vec3 c, float lo, float hi) {
    float v = clamp((efx_luma(c) - lo) / max(hi - lo, 0.05), 0.0, 1.0);
    return px_index4(v, vec3(0.20, 0.48, 0.78));
}

// Fog distance that is right in 1.20.1 and 1.21.1 with one file.
// worldPos = IViewRotMat * Position. 1.21.1 never sets IViewRotMat, so it keeps the identity
// matrix from the JSON, and Position already is in world axes there.
float efx_fog_distance(vec3 worldPos, int shape) {
    return shape == 0 ? length(worldPos) : max(length(worldPos.xz), abs(worldPos.y));
}

// The vanilla order of steps: overlay tint first, then light, then fog.
// shade = face shading, light = lightmap colour, glow = 1 for a texel that ignores both.
// overlay.a is how much of the texture is KEPT (1 = no tint), as in OverlayTexture.
vec4 efx_finish(vec3 color, float shade, vec3 light, vec4 overlay, float glow,
                float dist, float fogStart, float fogEnd, vec4 fogColor) {
    vec3 c = color * mix(shade, 1.0, glow);
    c = mix(overlay.rgb, c, mix(overlay.a, 1.0, glow));
    c = px_light(c, light, glow);
    c = px_fog(c, px_fog_amount(dist, fogStart, fogEnd), fogColor);
    return vec4(c, 1.0);
}

#endif // EFX_ENTITY_FX
