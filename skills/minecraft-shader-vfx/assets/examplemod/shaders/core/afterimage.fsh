#version 150
#moj_import <examplemod:attack_frag.glsl>

// A stored pose of the player's model, redrawn in ramp colours. Here Sampler0 is the skin
// and the ramp sheet is Sampler1; texel holds the skin UV from 0 to 1.
uniform sampler2D Sampler1;
uniform float FeetFirst;   // how much earlier low skin rows vanish, 0 to 1

void main() {
    ivec2 res = textureSize(Sampler0, 0);
    ivec2 t = ivec2(floor(texel * vec2(res)));
    vec4 skin = texelFetch(Sampler0, clamp(t, ivec2(0), res - 1), 0);
    if (skin.a < 0.1) discard;

    vec2 p = vec2(t) * 64.0 / float(res.x);             // the same holes on 64 and 128 px skins
    float k = float(fx.x) / float(max(fx.y, 1));
    float s = slivers(p, vec2(5.0, 2.0), fx.z);
    float low = fract(p.y / 16.0);
    if (s < k * 1.15 - (1.0 - low) * 0.35 * FeetFirst) discard;

    // Three steps keep the face and clothes readable as a drawing.
    float lum = dot(skin.rgb, vec3(0.30, 0.59, 0.11));
    int c = lum > 0.55 ? 3 : lum > 0.28 ? 2 : 1;
    if (k > 0.5) c = max(c - 1, 1);
    put(texelFetch(Sampler1, ivec2(c, fx.w), 0).rgb, true);
}
