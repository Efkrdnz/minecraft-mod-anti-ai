#version 150

// High-contrast impact frame for a heavy hit: two flat tones and the colour of the blade. One dark page, then one light page, 1.5 ticks
// each, over a held picture. Never flip back and forth.
// Bodies, the hand and the slash come from depth copies, so they stay whole whatever stands behind them, and a halo of
// page colour keeps the speed wedges off them. Without the copies (Masks = 0) brightness has to do.

uniform sampler2D SceneSampler;
uniform sampler2D WorldDepth;     // blocks only
uniform sampler2D BodyDepth;      // blocks and entities
uniform sampler2D LevelDepth;     // the same and effects
uniform sampler2D HandDepth;      // the hand alone, 1.0 elsewhere
uniform float Masks;
uniform float PixelSize;
uniform vec2 Center;              // the hit, 0..1
uniform vec2 Way;                 // the blade's way on the screen
uniform float Seed;
uniform float Clear;              // big pixels without wedges around the hit
uniform float Quiet;              // 1 = no page: the picture stays, only the smear of the blade gets the accent
uniform float Light;              // 0 = dark page with light figures, 1 = light page with dark figures
uniform float Lines;              // share of speed lines, 0 = none
uniform float Zoom;               // 1.05 = the picture jumps a little towards the hit
uniform vec3 Ink;
uniform vec3 Paper;
uniform vec3 Accent;

in vec2 texCoord;
out vec4 fragColor;

// ---- uneven pieces: the same helpers as drawn_shape.glsl of minecraft-shader-vfx, copied so that this kit needs no other file
uint asy_mix(uint h) {
    h ^= h >> 16; h *= 0x85ebca6bu;
    h ^= h >> 13; h *= 0xc2b2ae35u;
    return h ^ (h >> 16);
}

// 0 <= result < 1
float asy_rand(int n, uint seed) {
    return float(asy_mix(uint(n) * 0x9e3779b1u + asy_mix(seed)) >> 8) / 16777216.0;
}

float asy_turn(vec2 d) {
    if (dot(d, d) < 1e-6) return 0.0;
    return fract(atan(d.y, d.x) / 6.28318530718);
}

// Cuts the circle into `count` pieces of UNEQUAL width.
// jitter 0 = even clock steps, 0.8 = clearly uneven. Keep it at 0.9 or less.
// Returns x: piece number, y: position inside the piece 0..1, z: its width in turns.
vec3 asy_sector(float turn, int count, float jitter, uint seed) {
    float x = fract(turn) * float(count);
    int i = int(floor(x));
    float lo = float(i) + jitter * (asy_rand(i % count, seed) - 0.5);
    float hi = float(i + 1) + jitter * (asy_rand((i + 1) % count, seed) - 0.5);
    if (x < lo) {
        hi = lo;
        i -= 1;
        lo = float(i) + jitter * (asy_rand((i + count) % count, seed) - 0.5);
    } else if (x >= hi) {
        lo = hi;
        i += 1;
        hi = float(i + 1) + jitter * (asy_rand((i + 1) % count, seed) - 0.5);
    }
    return vec3(float((i + count) % count), (x - lo) / (hi - lo), (hi - lo) / float(count));
}

const float EPS = 0.0000004;

ivec2 texelOf(ivec2 cell, ivec2 size) {
    vec2 at = (vec2(cell) + 0.5) * PixelSize;
    vec2 hit = Center * vec2(size);
    return clamp(ivec2(hit + (at - hit) / Zoom), ivec2(0), size - 1);
}

// 0 = page, 1 = body, 2 = hand, 3 = effect
int kind(ivec2 q) {
    vec3 c = texelFetch(SceneSampler, q, 0).rgb;
    if (Masks < 0.5) return dot(c, vec3(0.3, 0.59, 0.11)) < 0.2 ? 1 : (c.r > 0.75 && c.r > c.b * 1.5 ? 3 : 0);
    if (texelFetch(HandDepth, q, 0).r < 1.0) return 2;
    float body = texelFetch(BodyDepth, q, 0).r;
    if (texelFetch(LevelDepth, q, 0).r < body - EPS) return 3;
    return body < texelFetch(WorldDepth, q, 0).r - EPS ? 1 : 0;
}

// a wider seam between the hand and what stands behind it, or both melt into one white shape in first person
bool seam(ivec2 cell, ivec2 size, bool hand) {
    for (int i = 0; i < 4; i++) {
        ivec2 o = i == 0 ? ivec2(2, 0) : (i == 1 ? ivec2(-2, 0) : (i == 2 ? ivec2(0, 2) : ivec2(0, -2)));
        int other = kind(texelOf(cell + o, size));
        if (hand ? other == 1 : other == 2) return true;
    }
    return false;
}

float luma(ivec2 q) {
    return dot(texelFetch(SceneSampler, q, 0).rgb, vec3(0.3, 0.59, 0.11));
}

void main() {
    ivec2 size = textureSize(SceneSampler, 0);
    ivec2 cell = ivec2(floor(texCoord * vec2(size) / PixelSize));
    ivec2 q = texelOf(cell, size);
    uint seed = uint(Seed);
    bool light = Light > 0.5;
    vec3 page = light ? Paper : Ink, figure = light ? Ink : Paper;
    int me = kind(q);
    if (Quiet > 0.5) {
        float l = luma(q);
        vec3 shown = texelFetch(SceneSampler, ivec2(gl_FragCoord.xy), 0).rgb;
        if (me == 2 && l < 0.52) shown = l > 0.33 ? Accent : (l > 0.16 ? Accent * 0.72 : Accent * 0.45);
        fragColor = vec4(shown, 1.0);
        return;
    }

    vec3 color;
    if (me == 3) {
        // the slash keeps its colour: a hot core and one flat tone
        color = luma(q) > 0.72 ? (light ? Accent : Paper) : (light ? Accent * 0.72 : Accent);
    } else if (me == 2) {
        // the blade in the hand is figure, its smear is colour, one shade darker from copy to copy
        float l = luma(q);
        if (light) color = l > 0.5 ? Accent : (l > 0.24 ? Accent * 0.72 : Ink);
        else color = l > 0.52 ? Paper : (l > 0.33 ? Accent : (l > 0.16 ? Accent * 0.72 : Ink));
        if (seam(cell, size, true)) color = page;
    } else if (me > 0) {
        // a figure: flat, with the drawing of its texture as a few lines, and an outline where two figures overlap
        float l = luma(q), up = luma(texelOf(cell + ivec2(0, 1), size)), side = luma(texelOf(cell + ivec2(1, 0), size));
        color = max(abs(l - up), abs(l - side)) > 0.21 ? page : figure;
        ivec2 a = texelOf(cell + ivec2(1, 0), size), b = texelOf(cell + ivec2(0, 1), size);
        bool cut = kind(a) != me || kind(b) != me;
        if (!cut && me == 1 && Masks > 0.5) {
            float d = texelFetch(BodyDepth, q, 0).r;
            float near = min(texelFetch(BodyDepth, a, 0).r, texelFetch(BodyDepth, b, 0).r);
            float far = max(texelFetch(BodyDepth, a, 0).r, texelFetch(BodyDepth, b, 0).r);
            cut = (1.0 - near) / (1.0 - d) > 1.12 || (1.0 - d) / (1.0 - far) > 1.12;
        }
        if (cut || Masks > 0.5 && seam(cell, size, false)) color = page;
    } else {
        color = page;
        vec2 p = vec2(cell) + 0.5 - Center * vec2(size) / PixelSize;
        float turn = asy_turn(p);
        int k = int(asy_sector(turn, 53, 0.85, seed).x);
        // more and longer wedges along the way of the blade
        float along = abs(dot(normalize(p), Way));
        float start = Clear * mix(1.0, 3.4, asy_rand(k, seed + 1u)) * mix(1.35, 0.7, along);
        bool wedge = asy_rand(k, seed + 2u) < Lines * mix(0.15, 0.46, along * along) && length(p) > start;
        if (wedge) {
            // halo: nothing of the page's drawing touches a figure
            bool near = false;
            for (int i = 0; i < 8 && !near; i++) {
                ivec2 o = ivec2(i < 3 ? -1 : (i < 5 ? 0 : 1), i == 0 || i == 3 || i == 5 ? -1 : (i == 1 || i == 6 ? 0 : 1)) * 2;
                near = kind(texelOf(cell + o, size)) > 0;
            }
            if (!near) color = figure;
        }
    }
    fragColor = vec4(color, 1.0);
}
