#version 150
#moj_import <examplemod:attack_frag.glsl>

// Projectile body. Billboard whose +x points along the flight. Suggested quad: 20x16 texels.
uniform float RedrawTicks; // the outline is redrawn every this many ticks

void main() {
    vec2 p = floor(texel) + 0.5;
    vec2 size = vec2(quadSize);
    int pose = fx.x / max(int(RedrawTicks), 1);
    vec2 c0 = vec2(size.x * 0.62, size.y * 0.5);        // the mass sits towards the front
    vec2 q = p - c0;
    float a = atan(q.y, q.x) / 6.2832 + 0.5;

    // Seven uneven lobes. Half of each lobe is fixed by the seed, half changes per pose.
    float f = a * 7.0;
    int i = int(floor(f));
    float t = f - floor(f);
    float l0 = mix(hash(ivec2(i % 7, 0), fx.z), hash(ivec2(i % 7, pose), fx.z + 9), 0.5);
    float l1 = mix(hash(ivec2((i + 1) % 7, 0), fx.z), hash(ivec2((i + 1) % 7, pose), fx.z + 9), 0.5);
    float lobe = mix(l0, l1, t);
    float back = max(-q.x, 0.0) / size.x;               // stretched into a torn tail behind
    float edge = size.y * (0.31 + 0.19 * lobe);
    q.y += back * size.y * (hash(ivec2(3, 3), fx.z) < 0.5 ? -0.35 : 0.35);  // the tail hangs to one side
    q.x *= q.x < 0.0 ? 0.55 : 1.0;
    q.y *= 1.0 + back * 2.4;
    float d = length(q);
    if (d > edge) discard;
    if (back > 0.2 && slivers(p + vec2(float(pose) * 3.0, 0.0), vec2(4.0, 1.0), fx.z) < back * 1.3) discard;

    vec2 hot = p - c0 - vec2(1.0, 2.0);                 // the hot spot is off centre
    float h = length(hot);
    int c = h < size.y * 0.13 ? 4 : h < size.y * 0.22 ? 3 : d < edge - 1.4 ? 2 : 0;
    put(ramp(c), c > 0);
}
