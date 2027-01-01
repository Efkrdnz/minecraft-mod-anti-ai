#version 150

// Every world quad of the ability kit. DefaultVertexFormat.POSITION_TEX_COLOR.
in vec3 Position;
in vec2 UV0;     // texels along the surface, 16 per block
in vec4 Color;   // four data bytes, not a tint

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec2 texel;
out vec3 viewPos;
out vec4 soft;
flat out ivec4 data;

void main() {
    vec4 p = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * p;
    viewPos = p.xyz;
    texel = UV0;
    soft = Color;
    data = ivec4(Color * 255.0 + 0.5);
}
