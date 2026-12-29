#version 150

// Post program: brightness picks one of five colours. Run it after low_res.

uniform sampler2D DiffuseSampler;
uniform vec3 Ramp0;
uniform vec3 Ramp1;
uniform vec3 Ramp2;
uniform vec3 Ramp3;
uniform vec3 Ramp4;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    ivec2 size = textureSize(DiffuseSampler, 0);
    ivec2 q = clamp(ivec2(texCoord * vec2(size)), ivec2(0), size - 1);
    float luma = dot(texelFetch(DiffuseSampler, q, 0).rgb, vec3(0.3, 0.59, 0.11));
    int i = int(floor(pow(luma, 0.75) * 5.0));
    vec3 c = i <= 0 ? Ramp0 : (i == 1 ? Ramp1 : (i == 2 ? Ramp2 : (i == 3 ? Ramp3 : Ramp4)));
    fragColor = vec4(c, 1.0);
}
