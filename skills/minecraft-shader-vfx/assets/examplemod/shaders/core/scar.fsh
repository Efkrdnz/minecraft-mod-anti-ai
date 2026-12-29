#version 150

#moj_import <fog.glsl>

// A burning claw mark. The shape is drawn (scar_mask.png); the shader only burns it away.
// Mask: R = steps a texel lives, G = drawn shade, A = drawn or not.

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in vec2 texCoord0;
in vec3 lightColor;
in float fogDistance;
flat in ivec2 stepAndSeed;

out vec4 fragColor;

const vec3 RAMP[4] = vec3[4](
    vec3(0.290, 0.063, 0.086), // 4A1016 burnt edge
    vec3(0.690, 0.149, 0.094), // B02618
    vec3(0.941, 0.471, 0.133), // F07822
    vec3(1.000, 0.886, 0.541)  // FFE28A hot core
);

// Whole-number hash: the same texel and seed always give the same answer on every GPU.
int hash3(ivec2 cell, int seed) {
    uint h = uint(cell.x) * 73856093u ^ uint(cell.y) * 19349663u ^ uint(seed) * 83492791u;
    h ^= h >> 13;
    h *= 1274126177u;
    h ^= h >> 16;
    return int(h % 3u);
}

void main() {
    // One decision per texel of the drawing, never per screen pixel.
    ivec2 size = textureSize(Sampler0, 0);
    ivec2 cell = clamp(ivec2(floor(texCoord0 * vec2(size))), ivec2(0), size - 1);
    vec4 mask = texelFetch(Sampler0, cell, 0);
    if (mask.a < 0.5) {
        discard;
    }

    int life = int(mask.r * 255.0 + 0.5) / 25;
    int shade = int(mask.g * 255.0 + 0.5) / 80;

    // The seed moves each texel's end by -1, 0 or +1 step, so two hits never break up alike.
    int left = life + hash3(cell, stepAndSeed.y) - 1 - stepAndSeed.x;
    if (left < 0) {
        discard;
    }
    int index = clamp(min(shade, left), 0, 3); // cools down the ramp as it runs out

    vec3 color = RAMP[index];
    if (index == 0) {
        color *= lightColor; // burnt texels take the world's light, hot ones do not
    }
    vec4 result = vec4(color, 1.0) * ColorModulator;
    fragColor = linear_fog(result, fogDistance, FogStart, FogEnd, FogColor);
}
