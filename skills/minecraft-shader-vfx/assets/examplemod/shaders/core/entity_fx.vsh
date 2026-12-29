#version 150

// Vertex shader for every effect in this folder that covers a model.
// Vertex format: DefaultVertexFormat.NEW_ENTITY (Position, Color, UV0, UV1, UV2, Normal).
// One file for 1.20.1 and 1.21.1.

#moj_import <light.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;

uniform sampler2D Sampler1; // overlay (hurt, white flash)
uniform sampler2D Sampler2; // lightmap

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat3 IViewRotMat;   // set by 1.20.1 only, identity from the JSON in 1.21.1
uniform vec3 Light0_Direction;
uniform vec3 Light1_Direction;

out vec2 texCoord0;
out float faceShade;
out float worldUp;          // 1 on a face that looks up, -1 on one that looks down
out vec3 lightColor;
out vec4 overlayColor;
out vec3 worldPos;          // from the camera, in world axes
flat out vec4 fxData;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    texCoord0 = UV0;
    faceShade = minecraft_mix_light(Light0_Direction, Light1_Direction, Normal, vec4(1.0)).r;
    worldUp = (IViewRotMat * Normal).y;
    lightColor = texelFetch(Sampler2, UV2 / 16, 0).rgb;
    overlayColor = texelFetch(Sampler1, UV1, 0);
    worldPos = IViewRotMat * Position;
    fxData = Color;
}
