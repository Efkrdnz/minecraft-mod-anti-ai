#version 150
#moj_import <examplemod:ability_fx.glsl>

// Power that gathers at a hand: splinters come in one by one, mostly from below, and lock into a lump with flat facets that changes its outline in
// held frames. Knob = release step, 0 while it gathers. After charge_core.fsh of minecraft-shader-vfx.
uniform float Stage;       // 0 to 3

void main() {
    int stage = clamp(int(Stage), 0, 3), release = int(Knob);
    uint sd = asy_mix(uint(seed()) * 2654435761u + 12345u);
    float ticks = Age;
    vec2 t = floor(texel) + 0.5 - Size * 0.5;
    int shade = -1;

    // Shards: 4 at the first stage, 10 at the last. A new direction on every trip.
    int count = release > 0 ? 0 : 4 + stage * 2;
    for (int i = 0; i < count; i++) {
        float trip = 9.0 + floor(8.0 * asy_rand(i, sd + 1u));
        float clock = floor(ticks) + floor(trip * asy_rand(i, sd + 2u));
        int cycle = int(floor(clock / trip));
        float k = mod(clock, trip) / trip;
        float a = asy_rand(ivec2(i, cycle), sd + 3u);
        a = a < 0.7 ? mix(-2.9, -0.25, a / 0.7) : mix(-0.25, 3.4, (a - 0.7) / 0.3);
        vec2 dir = vec2(cos(a), sin(a));
        float far = mix(13.0, 22.0, asy_rand(ivec2(i, cycle), sd + 4u)) * (1.0 - k * k);
        vec2 q = t - floor(dir * far);
        float along = dot(q, dir);
        float across = abs(dot(q, vec2(-dir.y, dir.x)));
        float len = mix(1.0, 5.0, k);
        if (far > 2.0 && along > -0.8 && along < len && across < 0.75) shade = max(shade, along < 1.5 ? 2 : 1);
    }

    // Core: a broken lump with flat facets, not a ball. New outline every 4 ticks.
    float size[4] = float[4](1.8, 3.2, 4.8, 6.4);
    uint look = sd + uint(asy_flicker(ticks, 1, 4.0, sd) * 4.0) * 37u;
    float radius = size[stage];
    if (release > 0) radius *= release < 3 ? 1.6 : 1.6 - 0.25 * float(release - 2);
    vec2 d = t + vec2(0.15, 0.25) * radius * asy_rand(5, look);
    vec3 facet = asy_sector(asy_turn(d), 6 + stage / 2, 0.80, look);
    int id = int(facet.x), sides = 6 + stage / 2;
    // Straight edge between two corners at different distances.
    float r0 = radius * mix(0.65, 1.35, asy_rand(id, look + 7u));
    float r1 = radius * mix(0.65, 1.35, asy_rand((id + 1) % sides, look + 7u));
    float arc = facet.z * 6.2832;
    float a = facet.y * arc;
    float edge = r0 * r1 * sin(arc) / max(r0 * sin(a) + r1 * sin(arc - a), 0.001);
    if (length(d) < edge || length(t) < 0.8) {
        shade = 1 + int(asy_rand(id, look + 9u) * 2.0);                  // each facet is one flat step
        vec2 h = d - radius * vec2(-0.22, 0.28);                          // hot spot, off centre, cut square
        if (max(abs(h.x) * 1.3, abs(h.y) + 0.3 * h.x) < radius * 0.42) shade = 3;
        if (stage == 0) shade = 2;
    }
    // From stage 2 loose chips hang around it at uneven distances.
    if (stage >= 2 && release == 0 && shade < 0) {
        int chip = asy_shards(t, vec2(0.7, 0.7), radius * 2.6, 0.5, 4, 1 + stage, look);
        if (chip > 0) shade = 2;
    }
    if (release > 0 && shade >= 0 && !asy_alive(asy_order(t, 3.0, sd + 60u), float(release) / 10.0)) discard;
    if (shade < 0) discard;
    // four drawn steps on five shades: dark, colour, light, hot
    put(shade == 0 ? 0 : shade + 1, true);
}
