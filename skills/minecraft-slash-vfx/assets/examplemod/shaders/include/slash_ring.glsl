// Shared by slash_stroke.fsh and slash_wind.fsh. Needs attack_frag.glsl before it.
// Unrolls a ring that lies flat in the swing plane into a square picture: x along the swing, y across the band.
// The texel is snapped first, so the pixels stay square in the world however far the ring bends.

uniform sampler2D Sampler1;    // slash_maps.png: four maps of 128 x 24, see scripts/draw_maps.py
const ivec2 MAP = ivec2(128, 24);
const int STROKE = 0, EDGE = 1, NOISE = 2, WIND = 3;

// One entry per stage. 12 stages = 12 ticks at the normal speed.
const float HEAD[12] = float[12](0.17, 0.43, 0.68, 0.87, 0.96, 1.00, 1.00, 1.00, 1.00, 1.00, 1.00, 1.00);

int slash_stage() { return clamp(fx.x * 12 / max(fx.y, 1), 0, 11); }

// quadSize = outer and inner radius in texels, knob.x = the angle the swing covers, 1.0 = full turn.
// uv.x 0 where the swing starts, 1 where it ends. uv.y 0 at the outer edge, 1 at the inner edge.
bool slash_unroll(vec2 p, out vec2 uv) {
    float turn = atan(p.x, p.y) / 6.2831853;             // 0 straight ahead, positive with the swing
    uv.x = turn / max(knob.x, 0.05) + 0.5;
    if (uv.x < 0.0 || uv.x >= 1.0) return false;
    float open = 0.84 + 0.16 * uv.x;                     // the ring opens as it goes: a spiral, never a circle
    float outer = float(quadSize.x) * open;
    float inner = float(quadSize.y) * (1.06 - 0.10 * uv.x);
    uv.y = (outer - length(p)) / (outer - inner);
    return uv.y >= 0.0 && uv.y < 1.0;
}

// Red channel of a map, 0 to 255. x repeats, so ask for the end of a stroke before you call it.
int slash_map(int which, vec2 uv, int shift) {
    int x = int(floor(uv.x * float(MAP.x))) + shift;
    int y = clamp(int(floor(uv.y * float(MAP.y))), 0, MAP.y - 1);
    return int(texelFetch(Sampler1, ivec2(x & (MAP.x - 1), which * MAP.y + y), 0).r * 255.0 + 0.5);
}
