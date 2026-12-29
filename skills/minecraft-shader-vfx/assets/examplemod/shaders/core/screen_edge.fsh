#version 150

#moj_import <examplemod:drawn_shape.glsl>

// Uneven edge: Mode 0 darkens the scene in steps (vignette), Mode 1 draws frost shards.
// Every side has its own depth, so a hit from the left can show on the left only.

uniform sampler2D SceneSampler;
uniform float PixelSize;
uniform vec4 Sides;        // left, right, bottom, top depth in big pixels
uniform float Mode;
uniform float Seed;
uniform vec3 Edge0;        // Mode 0: multiplier colours. Mode 1: shard colours, outer to inner
uniform vec3 Edge1;
uniform vec3 Edge2;

in vec2 texCoord;
out vec4 fragColor;

// s = distance from the side, t = position along it, len = length of the side.
// Returns x = 0 at the side .. 1 at the tip, y = which half of the shard.
vec2 side(float s, float t, float len, float depth, uint id) {
    if (depth < 0.5) return vec2(9.0, 0.0);
    uint seed = uint(Seed) * 4u + id;
    float corner = 1.0 - min(t, len - t) / (len * 0.5);
    float l = depth * (1.0 + 0.7 * corner * corner);

    if (Mode > 0.5) {
        // Uneven columns: each border between two columns is moved by a random amount.
        float w = t / 10.0;
        int k = int(floor(w));
        float lo = float(k) + 0.7 * asy_rand(k, seed);
        if (w < lo) {
            k -= 1;
            lo = float(k) + 0.7 * asy_rand(k, seed);
        }
        float hi = float(k + 1) + 0.7 * asy_rand(k + 1, seed);
        float x = (w - lo) / max(hi - lo, 0.05);
        float tip = mix(0.25, 0.75, asy_rand(k, seed + 8u));      // off-centre point
        float taper = x < tip ? x / tip : (1.0 - x) / (1.0 - tip);
        l *= mix(0.35, 1.0, asy_rand(k, seed + 6u)) * (0.3 + 0.7 * taper);
        l *= 0.35 + 0.8 * asy_even(asy_noise(vec2(t, 0.5), 38.0, seed + 12u));   // thick and thin stretches
        return vec2(s / max(l, 0.5), x < tip ? 0.0 : 1.0);
    }
    l *= 0.5 + 0.7 * asy_even(asy_noise(vec2(t, 0.5), 14.0, seed));
    l += floor(asy_rand(int(t) / 2, seed + 9u) * 3.0);
    return vec2(s / max(l, 0.5), 0.0);
}

void main() {
    ivec2 size = textureSize(SceneSampler, 0);
    vec2 frag = texCoord * vec2(size);
    vec3 scene = texelFetch(SceneSampler, clamp(ivec2(frag), ivec2(0), size - 1), 0).rgb;
    vec2 grid = floor(vec2(size) / PixelSize);
    vec2 c = floor(frag / PixelSize) + 0.5;

    vec2 best = side(c.x, c.y, grid.y, Sides.x, 0u);
    vec2 r = side(grid.x - c.x, c.y, grid.y, Sides.y, 1u);
    if (r.x < best.x) best = r;
    r = side(c.y, c.x, grid.x, Sides.z, 2u);
    if (r.x < best.x) best = r;
    r = side(grid.y - c.y, c.x, grid.x, Sides.w, 3u);
    if (r.x < best.x) best = r;

    if (best.x >= 1.0) {
        fragColor = vec4(scene, 1.0);
        return;
    }
    int band = best.x < 0.4 ? 2 : (best.x < 0.72 ? 1 : 0);
    vec3 tone = band == 2 ? Edge2 : (band == 1 ? Edge1 : Edge0);
    vec3 color;
    if (Mode > 0.5) {
        if (best.y > 0.5) tone *= 0.86;                       // unlit half of the shard
        color = band == 0 ? mix(scene, tone, 0.6) : tone;
    } else {
        color = scene * tone;
    }
    fragColor = vec4(color, 1.0);
}
