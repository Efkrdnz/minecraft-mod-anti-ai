#version 150

#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:pixel_look.glsl>

// Palette shift for a domain or dark world: brightness picks one of five fixed colours.
// It spreads from Center as a broken front instead of fading in.

uniform sampler2D SceneSampler;
uniform float PixelSize;
uniform vec2 Center;
uniform float Progress;    // 0 = normal world, 1 = fully shifted. Step it, do not tween it.
uniform float Seed;
uniform float Gain;        // 1 by day, 2 to 3 at night or in caves so the ramp is still used
uniform float Dither;      // 0..1, how much the ordered dither mixes neighbouring steps
uniform vec3 Ramp0;        // darkest
uniform vec3 Ramp1;
uniform vec3 Ramp2;
uniform vec3 Ramp3;
uniform vec3 Ramp4;        // lightest
uniform vec4 Keep;         // rgb = a colour that survives (blood, own magic), a = 1 on, 0 off

in vec2 texCoord;
out vec4 fragColor;

const vec3 LUMA = vec3(0.3, 0.59, 0.11);

vec3 ramp(int i) {
    if (i <= 0) return Ramp0;
    if (i == 1) return Ramp1;
    if (i == 2) return Ramp2;
    if (i == 3) return Ramp3;
    return Ramp4;
}

void main() {
    ivec2 size = textureSize(SceneSampler, 0);
    vec2 frag = texCoord * vec2(size);
    ivec2 cell = ivec2(floor(frag / PixelSize));
    vec3 scene = texelFetch(SceneSampler, clamp(ivec2(frag), ivec2(0), size - 1), 0).rgb;
    uint seed = uint(Seed);

    // Broken front: distance plus two sizes of random blocks.
    vec2 p = vec2(cell) + 0.5 - Center * vec2(size) / PixelSize;
    float reach = length(vec2(size)) / PixelSize;
    float d = length(p) / reach;
    d += (asy_rand(cell >> 4, seed) - 0.5) * 0.18;
    d += (asy_rand(cell / 6, seed + 9u) - 0.5) * 0.05;
    float front = Progress * 1.3 - 0.14 - d;
    if (front < 0.0) {
        fragColor = vec4(scene, 1.0);
        return;
    }

    float luma = dot(scene, LUMA);
    float v = pow(min(luma * Gain, 1.0), 0.75) * 5.0 + (px_bayer4(vec2(cell)) - 0.5) * Dither;
    vec3 color = ramp(int(floor(v)));

    if (Keep.a > 0.5) {
        vec3 chroma = scene - luma;
        vec3 key = Keep.rgb - dot(Keep.rgb, LUMA);
        if (length(chroma) > 0.16 && dot(normalize(chroma), normalize(key + 1e-4)) > 0.9) {
            color = floor(scene * 10.0 + 0.5) / 10.0;
        }
    }
    // The newest blocks of the front flash one step brighter while it is moving.
    if (Progress < 1.0 && front < 0.012) color = Ramp4;
    fragColor = vec4(color, 1.0);
}
