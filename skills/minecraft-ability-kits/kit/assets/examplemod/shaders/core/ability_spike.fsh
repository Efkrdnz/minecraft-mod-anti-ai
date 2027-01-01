#version 150
#moj_import <examplemod:ability_fx.glsl>

// Water that shoots up out of the floor like a thorn: there within two ticks, stands, then comes apart from the top. One big thorn off the middle,
// two smaller ones that lean away from it. texel.y runs up.

float thorn(vec2 p, float foot, float half_, float tall, float lean, int s0) {
    float k = p.y / tall;
    if (k < 0.0 || k > 1.0) return -1.0;
    float mid = foot + floor(lean * p.y * (0.6 + 0.6 * k)), w = half_ * pow(1.0 - k, 0.75) + (k < 0.12 ? 2.0 : 0.0);
    w += floor(hash(ivec2(int(p.y / 6.0), p.x > mid ? 1 : 2), s0) * 3.0) - 1.0;
    return w - abs(p.x - mid);
}

void main() {
    vec2 p = floor(texel) + 0.5;
    int s0 = seed(), age = int(Age);
    float grown = age == 0 ? 0.45 : age == 1 ? 1.08 : 1.0, way = hash(ivec2(1, 1), s0) < 0.5 ? -1.0 : 1.0;
    float x = way > 0.0 ? p.x : Size.x - p.x;
    float big = thorn(vec2(x, p.y), Size.x * 0.44, Size.x * 0.16, Size.y * 0.93 * grown, 0.10, s0);
    float two = thorn(vec2(x, p.y), Size.x * 0.68, Size.x * 0.09, Size.y * (0.40 + 0.2 * hash(ivec2(2, 1), s0)) * grown, 0.34, s0 + 3);
    float three = thorn(vec2(x, p.y), Size.x * 0.25, Size.x * 0.07, Size.y * (0.22 + 0.2 * hash(ivec2(3, 1), s0)) * grown, -0.42, s0 + 6);
    float in_ = max(big, max(two, three));
    if (in_ < 0.0) {                                                     // spray round the foot and drops above
        float up = p.y - float(age) * 3.0;
        if (age > 0 && age < 9 && p.y < Size.y * 0.55 && abs(x / Size.x - 0.5) > 0.12 && slivers(vec2(p.x, up), vec2(2.0, 3.0), s0 + 9) > 0.955) put(3, true);
        else discard;
        return;
    }
    float left = clamp((Age - 4.0) / max(Life - 4.0, 1.0), 0.0, 1.0);
    if (left > 0.0 && !asy_alive(asy_order_along(asy_order(p, 5.0, uint(s0 + 11)), 1.0 - p.y / Size.y, 0.5), left)) discard;
    bool lit = big >= 0.0 ? x < Size.x * 0.44 + 0.10 * p.y : x < Size.x * 0.5;
    int c = in_ < 1.2 ? (lit ? 4 : 0) : lit ? (in_ < 3.2 ? 3 : 2) : 1;
    if (in_ > 2.0 && slivers(p.yx, vec2(11.0, 2.0), s0 + 13) > 0.86) c = lit ? 4 : 2;
    if (age < 2) c = min(c + 1, 4);
    if (left > 0.5 && c > 1) c -= 1;
    put(c, c != 0);
}
