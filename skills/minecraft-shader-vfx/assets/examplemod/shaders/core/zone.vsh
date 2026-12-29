#version 150

// Shared by every effect in this folder. DefaultVertexFormat.POSITION_TEX_COLOR.
in vec3 Position;
in vec2 UV0;    // blocks along the surface
in vec4 Color;  // four data bytes

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec2 blockUv;
out vec3 viewPos;
out vec2 soft;         // the b and a bytes again, interpolated: height and hit on a shell
flat out ivec4 data;

void main() {
    vec4 p = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * p;
    viewPos = p.xyz;
    blockUv = UV0;
    soft = Color.ba;
    data = ivec4(Color * 255.0 + 0.5);
}
