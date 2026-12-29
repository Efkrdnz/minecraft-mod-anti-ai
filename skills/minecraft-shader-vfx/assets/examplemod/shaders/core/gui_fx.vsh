#version 150

// Vertex shader for GUI icons. Vertex format: DefaultVertexFormat.POSITION_TEX_COLOR.
// The colour is data, as in entity_fx.vsh.

in vec3 Position;
in vec2 UV0;
in vec4 Color;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec2 texCoord0;
flat out vec4 fxData;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    texCoord0 = UV0;
    fxData = Color;
}
