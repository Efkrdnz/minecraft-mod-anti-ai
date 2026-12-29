#version 150

// One vertex shader for every attack quad. The per-effect data rides in the vertices,
// so many effects with different ages, seeds and colours still draw in one batch.

in vec3 Position;
in vec4 Color;    // DATA, each 0-255: r age in ticks, g seed, b life in ticks, a ramp row
in vec2 UV0;      // texel coordinates, 16 per block (a skin UV for afterimage)
in ivec2 UV1;     // quad size in texels (instead of the overlay)
in ivec2 UV2;     // packed light
in vec3 Normal;   // x and y are free knobs

uniform sampler2D Sampler2;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec2 texel;
out vec4 lightColor;
out float fogDist;
flat out ivec4 fx;
flat out ivec2 quadSize;
flat out vec2 knob;

void main() {
    vec4 view = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * view;
    fogDist = length(view.xyz);
    texel = UV0;
    fx = ivec4(floor(Color * 255.0 + 0.5)).xzyw;    // now x age, y life, z seed, w row
    quadSize = UV1;
    knob = Normal.xy;
    lightColor = texelFetch(Sampler2, clamp(UV2 / 16, ivec2(0), ivec2(15)), 0);
}
