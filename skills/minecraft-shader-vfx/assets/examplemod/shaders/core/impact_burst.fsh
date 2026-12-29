#version 150
#moj_import <examplemod:attack_frag.glsl>

// Hit star on a billboard. Rotate the quad so +x is the direction of the blow.
// Suggested quad: 40x40 texels for a heavy hit, 24x24 for a light one.
uniform float Spikes;      // 5 to 9
// knob.x above 0.5: tick 1 is a dark star with a bright rim. For one finishing blow, not for every hit.

const float GROW[6] = float[6](0.66, 1.00, 1.00, 1.04, 1.08, 1.12);
const float HOLE[6] = float[6](0.00, 0.00, 0.26, 0.46, 0.64, 0.80);

void main() {
    vec2 p = floor(texel) + 0.5 - vec2(quadSize) * 0.5;
    float unit = float(min(quadSize.x, quadSize.y)) * 0.5;
    int stage = clamp(fx.x * 6 / max(fx.y, 1), 0, 5);
    int n = int(clamp(Spikes, 3.0, 9.0));

    float best = -9.0;                                  // depth inside the star, in texels
    float reachU = 0.0;
    for (int i = 0; i < n; i++) {
        float jitter = hash(ivec2(i, 1), fx.z) - 0.5;
        float a = (float(i) + jitter * 0.75) / float(n) * 6.2832;
        float reach = 0.52 + 0.40 * hash(ivec2(i, 2), fx.z);
        if (i == 0) { a = jitter * 0.3; reach = 0.98; } // the blow throws its longest spike forward
        if (cos(a) < -0.4) reach *= 0.72;               // short spikes on the attacker's side
        reach *= unit * GROW[stage];
        vec2 dir = vec2(cos(a), sin(a));
        float along = dot(p, dir);
        float side = abs(p.x * dir.y - p.y * dir.x);
        float w = unit * (0.17 + 0.14 * hash(ivec2(i, 3), fx.z));
        float inside = w * (1.0 - along / reach) - side;
        if (along > -unit * 0.2 && along < reach && inside > best) {
            best = inside;
            reachU = max(along / reach, 0.0);
        }
    }
    if (best < 0.0) discard;

    float hole = HOLE[stage] * (0.8 + 0.4 * lumps(p, 6.0, fx.z));
    if (reachU < hole) discard;                         // the middle empties, the spikes fly on
    if (stage > 2 && slivers(p, vec2(4.0, 2.0), fx.z) < float(stage - 2) * 0.2) discard;

    int c;
    if (stage == 0) c = 4;
    else if (stage == 1 && knob.x > 0.5) c = best < 1.2 ? 4 : 0;
    else if (stage == 1) c = reachU < 0.45 ? 4 : reachU < 0.75 ? 3 : 2;
    else c = best > 1.6 ? 4 - (stage - 1) / 2 : 3 - (stage - 1) / 2;
    put(ramp(max(c, 0)), c != 1);
}
