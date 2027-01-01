#version 150
#moj_import <examplemod:ability_fx.glsl>

// Hit star on a billboard. +x of the quad is the way of the force.
// Knob above 0.5: the second tick is a dark star with a bright rim. After impact_burst.fsh of minecraft-shader-vfx.
uniform float Spikes;      // 5 to 11

const float GROW[6] = float[6](0.66, 1.00, 1.00, 1.04, 1.08, 1.12);
const float HOLE[6] = float[6](0.00, 0.00, 0.26, 0.46, 0.64, 0.80);

void main() {
    vec2 p = floor(texel) + 0.5 - Size * 0.5;
    int s0 = seed();
    float unit = min(Size.x, Size.y) * 0.5;
    int stage = clamp(int(Age) * 6 / max(int(Life), 1), 0, 5);
    int n = int(clamp(Spikes, 3.0, 11.0));

    float best = -9.0, reachU = 0.0;                     // depth inside the star, in texels
    for (int i = 0; i < n; i++) {
        float jitter = hash(ivec2(i, 1), s0) - 0.5;
        float a = (float(i) + jitter * 0.75) / float(n) * 6.2832;
        float reach = 0.42 + 0.46 * hash(ivec2(i, 2), s0);
        if (i == 0) { a = jitter * 0.3; reach = 0.98; }  // the longest spike goes with the force
        if (cos(a) < -0.4) reach *= 0.72;
        reach *= unit * GROW[stage];
        vec2 dir = vec2(cos(a), sin(a));
        float along = dot(p, dir), side = abs(p.x * dir.y - p.y * dir.x);
        float w = unit * (0.14 + 0.14 * hash(ivec2(i, 3), s0));
        float inside = w * (1.0 - along / reach) - side;
        if (along > -unit * 0.2 && along < reach && inside > best) {
            best = inside;
            reachU = max(along / reach, 0.0);
        }
    }
    if (best < 0.0) discard;
    float hole = HOLE[stage] * (0.8 + 0.4 * lumps(p, 6.0, s0));
    if (reachU < hole) discard;                          // the middle empties, the spikes fly on
    if (stage > 2 && slivers(p, vec2(4.0, 2.0), s0) < float(stage - 2) * 0.2) discard;

    int c;
    if (stage == 0) c = 4;
    else if (stage == 1 && Knob > 0.5) c = best < 1.4 ? 4 : 0;
    else if (stage == 1) c = reachU < 0.45 ? 4 : reachU < 0.75 ? 3 : 2;
    else c = best > 1.6 ? 4 - (stage - 1) / 2 : 3 - (stage - 1) / 2;
    put(max(c, 0), c > 1);
}
