#version 150

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:pixel_look_frag.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:zone_fx.glsl>

// DOMAIN SKY: the inside of the same shell. Opaque. This is the new place.
// r = shown so far 0..255, g = seed, b = height 0..255 (interpolated), a = break step 0..15.
// Radius = the shell's radius in blocks; the sun and skyline are sized from it.
// Asymmetry: one torn sun off to one side, a skyline that is crowded there and empty elsewhere.

uniform vec3 Ramp0;     // darkest
uniform vec3 Ramp1;
uniform vec3 Ramp2;
uniform vec3 Ramp3;     // brightest, used on few texels
uniform float GameTime;
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
uniform float Radius;

in vec2 blockUv;
in vec3 viewPos;
in vec2 soft;
flat in ivec4 data;

out vec4 fragColor;

void paint(int shade) {
    vec3 c = px_ramp4(shade, Ramp0, Ramp1, Ramp2, Ramp3);
    c = px_fog(c, px_fog_amount(length(viewPos), FogStart, FogEnd), FogColor);
    fragColor = vec4(c, 1.0) * ColorModulator;
}

void main() {
    uint seed = z_seed(data.g);
    vec2 t = z_texel(blockUv);
    float ticks = px_ticks(GameTime);
    float height = clamp(z_snap(vec3(soft, 0.0), blockUv).x, 0.0, 1.0);
    bool top = blockUv.x > 200.0;
    if (data.a > 9) discard;
    if (asy_alive(asy_order_along(asy_order(t, 12.0, seed), height, 0.5), float(data.r) / 255.0)) discard;

    float round_ = Radius * 6.2832 * Z_DENSITY;       // texels once around
    // +z of the mesh is where the caster looked. The sun stands beside that line, never on it.
    float sunTurn = 0.25 + asy_pick(1, 0.035, 0.075, seed) * (asy_rand(7, seed) < 0.5 ? -1.0 : 1.0);
    float away = t.x / round_ - sunTurn;
    away -= floor(away + 0.5);                         // -0.5 .. 0.5 around the shell
    int shade = 0;

    // Stars: only where the big blotches allow it.
    float crowd = asy_even(asy_noise(t, 34.0, seed + 2u));
    if (asy_rand(ivec2(floor(t)), seed + 3u) < (crowd > 0.5 ? 0.007 : 0.0008)) {
        shade = asy_flicker(ticks, int(t.x) * 17 + int(t.y), 23.0, seed) < 0.25 ? 1 : 2;
    }

    if (!top) {
        // Shreds of cloud: long, thin, torn. They slip sideways one texel every 6 ticks.
        float slip = floor(ticks / 6.0);
        float shred = asy_noise(vec2((t.x + slip) * 0.13, t.y), 5.0, seed + 4u);
        float wantShred = height > 0.12 && height < 0.62 ? 0.66 + 0.45 * abs(away) : 2.0;
        float seam = t.x / round_ + 0.125;             // the one line where u starts over
        if (min(seam, 1.0 - seam) < 0.02) wantShred = 2.0;
        if (shred > wantShred) shade = 1;

        // Sun: a chipped disc with two bites and a few runs below it.
        vec2 d = vec2(away * round_, t.y - Radius * Z_DENSITY * 0.42);
        float big = Radius * Z_DENSITY * 0.17;
        float turn = asy_turn(d);
        float edge = big * mix(0.86, 1.04, asy_around(turn, 5, seed + 5u)) - length(d);
        edge = min(edge, length(d - big * vec2(0.75, 0.55)) - big * 0.62);
        edge = min(edge, length(d - big * vec2(-0.9, -0.35)) - big * 0.30);
        edge = asy_chip(t, edge, 3.0, seed + 6u);
        float cutLine = t.y + floor(d.x * 0.18) + floor(4.0 * asy_noise(vec2(d.x, 0.0), 9.0, seed + 7u));
        if (edge > 0.0 && !(mod(cutLine, 19.0) < 2.0 && asy_noise(t, 8.0, seed + 8u) > 0.45))
            shade = edge < 1.5 || d.x > big * 0.35 ? 2 : 3;
        float run = asy_rand(int(floor(d.x / 2.0)), seed + 9u);
        if (abs(d.x) < big * 0.8 && d.y < 0.0 && edge < 0.0 && run < 0.22 && -d.y < big * (1.0 + 3.0 * run)) shade = 2;

        // Skyline: broken posts, crowded under the sun, thin elsewhere.
        vec3 post = asy_sector(t.x / round_, 46, 0.88, seed + 10u);
        int id = int(post.x);
        float crowdHere = mix(1.0, 0.30, smoothstep(0.02, 0.30, abs(away)));
        float tall = Radius * Z_DENSITY * (0.05 + 0.42 * pow(asy_rand(id, seed + 11u), 2.5) * crowdHere);
        float slope = (asy_rand(id, seed + 12u) - 0.5) * 1.6;
        float roof = tall + floor((post.y - 0.5) * post.z * round_ * slope);
        bool standing = asy_rand(id, seed + 13u) < 0.35 + 0.5 * crowdHere;
        float haze = Radius * Z_DENSITY * (0.05 + 0.30 * smoothstep(0.26, 0.0, abs(away)));
        haze *= 0.5 + asy_noise(vec2(t.x, 0.0), 21.0, seed + 14u);
        haze -= floor(3.0 * asy_noise(t, 5.0, seed + 15u));
        if (t.y < haze && shade == 0) shade = 1;
        if (standing && t.y < roof && post.y > 0.18) {
            shade = 0;
            if (post.y < 0.18 + 1.2 / (post.z * round_) && away * -1.0 < 0.0 && abs(away) < 0.2) shade = 2;
        }
    }
    if (data.a > 0 && abs(asy_noise(t, 7.0, seed + 20u) - 0.5) < 0.012 * float(data.a)) shade = 3;
    paint(shade);
}
