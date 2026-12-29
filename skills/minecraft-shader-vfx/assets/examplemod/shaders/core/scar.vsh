#version 150

// Vertex half of the minimal example. Same file for Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1.
// Vertex format: DefaultVertexFormat.NEW_ENTITY.
// The vertex colour is DATA here, as in every shader of this set: r = age step, g = seed, each
// 0-255. Numbers per vertex, not per uniform, keep many effects in one draw call.

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV2;

uniform sampler2D Sampler2; // lightmap

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec2 texCoord0;
out vec3 lightColor;
out float fogDistance;
flat out ivec2 stepAndSeed;

void main() {
    vec4 viewPos = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * viewPos;

    texCoord0 = UV0;
    lightColor = texelFetch(Sampler2, UV2 / 16, 0).rgb;
    fogDistance = length(viewPos.xyz); // not fog_distance(): its arguments differ between 1.20.1 and 1.21.1
    stepAndSeed = ivec2(floor(Color.rg * 255.0 + 0.5));
}
