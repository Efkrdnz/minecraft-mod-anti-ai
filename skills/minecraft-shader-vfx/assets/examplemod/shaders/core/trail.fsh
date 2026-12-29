#version 150
#moj_import <examplemod:attack_frag.glsl>

// Ribbon behind a projectile. texel.x counts texels travelled since launch, so the marks
// stay where they were made while the head flies on. quadSize.x is the head's own count.
// fx.y is the trail length in texels; fx.x is 0 in flight, then ticks since the hit.
uniform float Drift;       // texels per tick that the edge crumbles by after the hit

void main() {
    vec2 p = floor(texel) + 0.5;
    float behind = float(quadSize.x) - p.x;
    float len = float(max(fx.y, 1)) - float(fx.x) * Drift;
    float u = behind / max(len, 1.0);
    if (u < 0.0 || u > 1.0) discard;

    float mid = float(quadSize.y) * 0.5;
    float y = p.y - mid - floor((lumps(vec2(p.x, 7.0), 14.0, fx.z) - 0.5) * 3.0 * u);
    // Upper and lower edge have their own step pattern.
    int side = y > 0.0 ? 1 : 2;
    float step_ = floor(hash(ivec2(int(floor(p.x / (side == 1 ? 5.0 : 8.0))), side), fx.z) * 3.0);
    float half_ = mid * (1.0 - u * 0.85) - step_ * min(u * 3.0, 1.0);
    float d = abs(y);
    if (d > half_) discard;

    float s = slivers(p, vec2(7.0, 1.0), fx.z);
    if (s < (u - 0.25) * 1.25) discard;                 // holes start a quarter of the way back

    float v = d / max(half_, 0.5);
    int c = v < 0.35 && u < 0.35 ? 4 : v < 0.6 && u < 0.6 ? 3 : u < 0.75 ? 2 : 1;
    if (s < 0.35 && c > 1) c -= 1;
    put(ramp(c), c > 1);
}
