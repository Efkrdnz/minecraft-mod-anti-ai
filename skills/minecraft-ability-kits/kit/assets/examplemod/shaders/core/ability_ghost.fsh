#version 150
#moj_import <examplemod:ability_fx.glsl>

// A pose the player had a moment ago, in three shades of the ability. texel is the skin's uv, 0 to 1. Falls apart in clumps of skin texels, feet first.
// After afterimage.fsh of minecraft-shader-vfx.
uniform sampler2D Sampler0;   // the skin

void main() {
    ivec2 res = textureSize(Sampler0, 0);
    ivec2 t = ivec2(floor(texel * vec2(res)));
    vec4 skin = texelFetch(Sampler0, clamp(t, ivec2(0), res - 1), 0);
    if (skin.a < 0.1) discard;
    vec2 p = vec2(t) * 64.0 / float(res.x);             // the same holes on 64 and 128 pixel skins
    float k = Age / max(Life, 1.0);
    float s = slivers(p, vec2(5.0, 2.0), seed());
    if (s < k * 1.15 - (1.0 - fract(p.y / 16.0)) * 0.21) discard;
    float lum = dot(skin.rgb, vec3(0.30, 0.59, 0.11));
    int c = lum > 0.55 ? 3 : lum > 0.28 ? 2 : 1;
    if (k > 0.5) c = max(c - 1, 1);
    put(c, true);
}
