#version 150

// Full-screen quad. The Java side sends the four corners in clip space (-1..1),
// so no projection matrix is read or changed.
in vec3 Position;

out vec2 texCoord;

void main() {
    gl_Position = vec4(Position.xy, 0.0, 1.0);
    texCoord = Position.xy * 0.5 + 0.5;
}
