#version 150

// Quad placed in the world. Position is relative to the camera, in blocks.
// ViewProj = projection * camera rotation, set by hand each frame (see java/ScreenFx.java).
in vec3 Position;
in vec2 UV0;

uniform mat4 ViewProj;

out vec2 quadUv;

void main() {
    gl_Position = ViewProj * vec4(Position, 1.0);
    quadUv = UV0;
}
