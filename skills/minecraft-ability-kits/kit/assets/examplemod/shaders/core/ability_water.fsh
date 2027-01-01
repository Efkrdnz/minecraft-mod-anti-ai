#version 150
#moj_import <examplemod:ability_fx.glsl>

// The floor of a domain: still black water over the real ground. Short dashes in clumps, all lying across the view of the moon, and its broken light in
// one path to one side. Not a pattern: no tiles, no rings round the middle. Knob = share that is spread.
uniform vec2 Aim;          // where the moon stands, on the ground
uniform float Clock;
uniform float Gone;        // 0 to 1 while it dries up

void main() {
    vec2 t = floor(texel) + 0.5, p = t - Size * 0.5;
    int s0 = seed();
    float far = length(p), radius = Size.x * 0.5;
    if (far > radius) discard;
    // it runs ahead in some directions, in tongues
    float lead = mix(0.55, 1.35, asy_around(asy_turn(p), 5, uint(s0 + 1))) + 0.35 * (lumps(p, 9.0, s0 + 2) - 0.5);
    float front = radius * 1.9 * Knob * lead - far;
    if (front < 0.0) discard;
    if (Gone > 0.0 && !asy_alive(asy_order(t, 9.0, uint(s0 + 3)), Gone)) discard;

    vec2 a = normalize(Aim), q = floor(vec2(dot(p, vec2(-a.y, a.x)), dot(p, a)));      // q.y runs toward the moon
    int c = 0;
    float beat = asy_flicker(Clock, int(floor(q.y / 5.0)), 17.0, uint(s0 + 4));
    float dash = slivers(q + vec2(floor(beat * 4.0) * 2.0, 0.0), vec2(15.0, 1.0), s0 + 5), calm = asy_even(lumps(vec2(q.x * 0.5, q.y), 17.0, s0 + 6));
    if (dash > 0.985 - 0.17 * calm * calm) c = 1;
    // the moon's light: a path that opens toward it, broken into dashes; heavier in the middle, never closed
    float ahead = q.y / radius, side = abs(q.x + 7.0 * (lumps(vec2(q.y, 1.0), 13.0, s0 + 7) - 0.5) * 2.0);
    float path = 1.0 - side / (radius * (0.055 + 0.13 * max(ahead + 0.25, 0.0)));
    if (ahead > -0.30 && path > 0.0) {
        float bright = slivers(q + vec2(floor(beat * 5.0) * 3.0, 0.0), vec2(9.0, 1.0), s0 + 8);
        float want = path * (0.25 + 0.60 * clamp(ahead + 0.3, 0.0, 1.0));
        if (bright < want) c = bright < want * 0.38 ? 4 : bright < want * 0.72 ? 3 : 2;
    }
    if (Knob < 1.0 && front < 5.0) c = front < 1.5 ? 4 : front < 3.0 ? 3 : 2;
    put(c, true);
}
