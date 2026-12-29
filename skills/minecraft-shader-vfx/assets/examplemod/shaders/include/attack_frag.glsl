// Shared fragment-side code for every attack shader in this folder.
// Pairs with core/attack_quad.vsh. Import it once; it brings the two shared libraries along.
// All shape math runs on whole texels and whole ticks.

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:drawn_shape.glsl>

uniform sampler2D Sampler0;   // ramp sheet: 8 columns (dark to hot, then accent), one row per element
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in vec2 texel;                // position on the quad, counted in texels
in vec4 lightColor;           // world light at the quad
in float fogDist;
flat in ivec4 fx;             // x age in ticks, y life in ticks, z seed 0-255, w ramp row
flat in ivec2 quadSize;       // quad size in texels
flat in vec2 knob;            // two free values from -1 to 1

out vec4 fragColor;

// Short names over the two shared libraries, so the seed and the ramp row are always the same ones.
float hash(ivec2 p, int s) { return asy_rand(p, uint(s)); }
float lumps(vec2 p, float cell, int s) { return asy_noise(p, cell, uint(s)); }
vec3 ramp(int column) { return px_ramp(Sampler0, column, fx.w).rgb; }

// Slivers: bricks of cell.x by cell.y texels, each row shifted by its own amount,
// so the gaps never line up into a grid.
float slivers(vec2 p, vec2 cell, int s) {
    int row = int(floor(p.y / cell.y));
    float shift = hash(ivec2(row, 17), s) * cell.x;
    return hash(ivec2(int(floor((p.x + shift) / cell.x)), row), s + 5);
}

// Distance from p to segment ab, and how far along it (0 to 1) in t.
float segment(vec2 p, vec2 a, vec2 b, out float t) {
    vec2 ab = b - a;
    t = clamp(dot(p - a, ab) / max(dot(ab, ab), 0.0001), 0.0, 1.0);
    return length(p - a - ab * t);
}

// glow true: full-bright. glow false: lit by the world like a block. Always opaque.
void put(vec3 rgb, bool glow) {
    vec3 c = px_light(rgb * ColorModulator.rgb, lightColor.rgb, glow ? 1.0 : 0.0);
    fragColor = vec4(px_fog(c, px_fog_amount(fogDist, FogStart, FogEnd), FogColor), 1.0);
}
