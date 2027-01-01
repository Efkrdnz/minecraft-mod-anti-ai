#version 150
#moj_import <examplemod:ability_fx.glsl>

// A wall of force that runs over the ground: a torn crest with a hot edge, thinner and fuller below, new teeth every second tick, and a foot that
// drags behind in flat pieces. texel.y runs up from the ground. Knob = steps since it began to fall apart, 0 while it runs.

void main() {
    vec2 p = floor(texel) + 0.5;
    int s0 = seed(), beat = int(Age) / 2;
    float across = p.x / Size.x * 2.0 - 1.0;
    float lean = hash(ivec2(3, 1), s0) * 0.5 - 0.25;                     // the highest place is never the middle
    float bow = 1.0 - pow(abs(across - lean * 0.4) / (1.0 + abs(lean) * 0.4), 3.4);
    // teeth of unequal width that all hook the same way, steep in front and long behind
    float hook = floor(p.y * p.y * 0.008), x = p.x + hook + 40.0;
    float pair = floor(x / 21.0), in_ = x - pair * 21.0, cut = 6.0 + floor(9.0 * hash(ivec2(int(pair), 5), s0 + beat));
    bool first = in_ < cut;
    int tooth = int(pair) * 2 + (first ? 0 : 1);
    float along = first ? in_ / cut : (in_ - cut) / (21.0 - cut);
    float high = hash(ivec2(tooth, 6), s0 + beat);
    float top = floor(Size.y * bow * (0.42 + 0.56 * high * high) * (1.0 - 0.66 * pow(along, 1.4)));
    float thin = hash(ivec2(int(p.x / 3.0), 7), s0);
    float deep = top - p.y;
    if (deep < 0.0) {                                                    // some drops fly off over the crest
        if (deep > -7.0 && bow > 0.3 && slivers(p + vec2(0.0, float(beat) * 3.0), vec2(5.0, 2.0), s0 + beat) > 0.93) put(3, true);
        else discard;
        return;
    }
    float share = p.y / max(top, 1.0);
    // the body: upright strokes of three weights with holes between them, denser toward the crest
    float stroke = slivers(vec2(p.y - float(beat) * 6.0, x), vec2(9.0, 2.0), s0 + 3);
    if (deep > 3.0 && stroke < 0.62 - 0.42 * share) discard;
    if (Knob > 0.0 && !asy_alive(asy_order_along(asy_order(p, 5.0, uint(s0 + 11)), share, 0.35), Knob / max(Life, 1.0))) discard;
    int c = deep < 1.5 ? 4 : deep < 3.5 ? 3 : stroke > 0.9 ? 3 : share > 0.45 ? 2 : 1;
    if (deep > 3.0 && deep < 4.5 && thin > 0.55) c = 0;                  // a dark line under the hot edge keeps it readable
    if (Knob > 1.0 && c > 1) c -= 1;
    put(c, c != 0);
}
