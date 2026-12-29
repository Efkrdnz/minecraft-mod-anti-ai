#version 150

#moj_import <examplemod:pixel_look.glsl>
#moj_import <examplemod:pixel_look_frag.glsl>
#moj_import <examplemod:drawn_shape.glsl>
#moj_import <examplemod:zone_fx.glsl>

// GROUND SIGIL: plays a drawn map. The drawing is the shape; the shader only decides when.
// Sampler0: R = drawing order 1..255 (0 = empty), G = shade 0..3 (0, 85, 170, 255), B = stroke group.
// r = drawn so far 0..255, g = seed, b = erased so far 0..255, a = 1 while the ability pays out.
// Asymmetry: it is in the drawing (see textures/), plus wear and a light that skips strokes.

uniform vec3 Ramp0;     // darkest
uniform vec3 Ramp1;
uniform vec3 Ramp2;
uniform vec3 Ramp3;     // brightest, used on few texels
uniform float GameTime;
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
uniform sampler2D Sampler0;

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
    float ticks = px_ticks(GameTime);
    ivec2 size = textureSize(Sampler0, 0);
    vec2 t = z_texel(blockUv);
    ivec2 px = ivec2(floor(t)) + size / 2;
    if (px.x < 0 || px.y < 0 || px.x >= size.x || px.y >= size.y) discard;
    ivec3 map = ivec3(texelFetch(Sampler0, px, 0).rgb * 255.0 + 0.5);
    int order = map.r;
    if (order == 0 || order > data.r) discard;

    // Worn spots are the same for the whole cast. A second cast wears elsewhere.
    float worn = asy_order(t, 4.0, seed);
    if (worn < 0.07) discard;
    if (!asy_alive(worn, float(data.b) / 255.0)) discard;

    int shade = map.g / 80;
    if (data.r < 255 && order > data.r - 9) shade = 3;                  // the pen tip
    else {
        // One stroke at a time warms up, in no fixed order, and some beats nothing happens.
        float beat = asy_flicker(ticks, map.b, 11.0, seed);
        if (beat > 0.84) shade = min(shade + 1, 3);
        if (beat < 0.10) shade = max(shade - 1, 0);
    }
    if (data.a > 0) shade = min(shade + 1, 3);
    if (data.b > 0 && asy_dying(worn, float(data.b) / 255.0, 0.10)) shade = 0;
    paint(shade);
}
