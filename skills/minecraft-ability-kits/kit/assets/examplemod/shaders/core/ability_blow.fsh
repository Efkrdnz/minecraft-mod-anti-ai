#version 150

// What an ability does to the finished picture, in one pass: a ring that bends it, streaks away from the place, red and blue pulled
// apart along the force, a darker surrounding, and speed lines from the edge. Everything in whole big pixels. Each part is off at 0.

uniform sampler2D SceneSampler;
uniform float PixelSize;
uniform vec2 Center;              // the hit, 0..1
uniform vec2 Way;                 // the blade's way on the screen, length 1
uniform float Seed;
uniform float Clear;              // big pixels around the hit that stay sharp
uniform float Blur;               // big pixels a streak is long at the edge of the screen
uniform float Split;              // big pixels between red and blue at the edge of the screen
uniform float Radius;             // shock ring, big pixels
uniform float Width;
uniform float Push;
uniform float Dim;                // 0.5 = the edge of the screen at half its light
uniform float Open;               // big pixels around the place that stay light
uniform float Rush;               // share of speed lines over the live picture
uniform vec3 Line;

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

vec3 pick(vec2 at, ivec2 size) {
    return texelFetch(SceneSampler, clamp(ivec2(floor(at)), ivec2(0), size - 1), 0).rgb;
}

void main() {
    ivec2 size = textureSize(SceneSampler, 0);
    vec2 frag = texCoord * vec2(size), hit = Center * vec2(size) / PixelSize;
    vec2 cell = floor(frag / PixelSize);
    vec2 p = cell + 0.5 - hit;
    float d = length(p), turn = asy_turn(p);
    uint seed = uint(Seed);
    float edge = 0.5 * float(size.x) / PixelSize;

    // ---- shock ring: pieces of unequal reach, further out on the side the blow goes to
    vec2 at = frag;
    float shade = 1.0;
    if (Push > 0.0) {
        vec2 tile = (floor(cell / 3.0) + 0.5) * 3.0 - hit;
        int k = int(asy_sector(asy_turn(tile), 17, 0.8, seed).x);
        float lean = mix(0.78, 1.3, 0.5 + 0.5 * dot(normalize(tile), Way));
        float behind = Radius * mix(0.82, 1.12, asy_rand(k, seed + 1u)) * lean - length(tile);
        float w = Width * mix(0.7, 1.3, asy_rand(k, seed + 2u));
        if (behind > 0.0 && behind < w && asy_rand(k, seed + 3u) > 0.09) {
            float f = behind / w;
            float push = f < 0.35 ? Push : Push * 0.5 * (1.0 - f);
            at -= floor(normalize(tile) * push + 0.5) * PixelSize;
            shade = f < 0.12 ? 1.3 : (f < 0.35 ? 1.1 : 0.86);
        }
    }

    // ---- streaks: every wedge has its own length, so the edge of the blur is torn and not a circle
    float reach = clamp((d - Clear) / max(edge - Clear, 1.0), 0.0, 1.0);
    int s = int(asy_sector(turn, 47, 0.8, seed + 9u).x);
    float blur = floor(Blur * reach * mix(0.45, 1.4, asy_rand(s, seed + 10u)) + 0.5);
    float split = floor(Split * mix(0.35, 1.0, reach) + 0.5);
    vec2 out1 = d > 0.0 ? p / d : vec2(0.0);
    vec2 apart = floor(normalize(out1 * 0.6 * reach + Way * 0.7 + 1e-4) * split + 0.5) * PixelSize;
    if (blur >= 1.0) at = (floor(at / PixelSize) + 0.5) * PixelSize;     // streaks are drawn in big pixels

    vec3 sum = vec3(0.0);
    float weight = 0.0;
    int n = blur >= 1.0 ? 8 : 1;
    for (int i = 0; i < n; i++) {
        vec2 q = at - floor(out1 * blur * float(i) / 7.0 + 0.5) * PixelSize;
        float w = 1.0 - 0.07 * float(i);
        sum += w * vec3(pick(q - apart, size).r, pick(q, size).g, pick(q + apart, size).b);
        weight += w;
    }
    vec3 c = sum / weight * shade;
    if (blur >= 1.0) c = floor(c * 28.0 + 0.5) / 28.0;

    // ---- darkness: it grows toward the edge in steps that run into each other pixel by pixel, so that no ring is seen
    if (Dim > 0.0) {
        ivec2 b = ivec2(cell) & 3;
        int order = ((b.x ^ b.y) & 1) * 8 + (b.y & 1) * 4 + (((b.x ^ b.y) >> 1) & 1) * 2 + ((b.y >> 1) & 1);
        float at_ = smoothstep(Open * 0.5, Open + edge * 0.75, length(p * vec2(0.8, 1.0)));
        float step_ = min(floor(at_ * 7.0 + (float(order) + 0.5) / 16.0) / 7.0, 1.0);
        vec3 night = c * vec3(0.94, 0.96, 1.12);
        c = mix(c, night * (1.0 - Dim), step_);
    }
    // ---- speed lines: thin wedges that reach in from the edge, never two alike
    if (Rush > 0.0) {
        vec3 w = asy_sector(turn, 71, 0.85, seed + 30u);
        int k = int(w.x);
        float start = edge * mix(0.62, 1.15, asy_rand(k, seed + 31u));
        float along = abs(dot(out1, Way));
        if (asy_rand(k, seed + 32u) < Rush * mix(0.45, 0.25, along) && d > start && w.y > 0.25 && w.y < 0.25 + 0.6 * min((d - start) / 40.0, 1.0)) c = mix(c, Line, 0.86);
    }
    fragColor = vec4(min(c, 1.0), 1.0);
}
