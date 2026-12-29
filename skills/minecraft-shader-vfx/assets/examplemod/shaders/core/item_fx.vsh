#version 150

// Vertex shader for effects on items that need to know WHERE in the sprite a texel is.
// Vertex format: DefaultVertexFormat.NEW_ENTITY (Position, Color, UV0, UV1, UV2, Normal).
// One file for 1.20.1 and 1.21.1.
// UV0 points into the block atlas, so it cannot tell hilt from tip. SpriteQuads.java writes the
// position inside the sprite, in 1/16 texels, into UV1. Items never use the overlay in UV1.

#moj_import <light.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;

uniform sampler2D Sampler2; // lightmap

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat3 IViewRotMat;   // set by 1.20.1 only, identity from the JSON in 1.21.1
uniform vec3 Light0_Direction;
uniform vec3 Light1_Direction;

out vec2 texCoord0;
out float faceShade;
out vec3 lightColor;
out vec2 spriteTexel;       // 0..size, x right, y down
out vec3 worldPos;          // from the camera, in world axes
flat out vec4 fxData;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    texCoord0 = UV0;
    faceShade = minecraft_mix_light(Light0_Direction, Light1_Direction, Normal, vec4(1.0)).r;
    lightColor = texelFetch(Sampler2, UV2 / 16, 0).rgb;
    spriteTexel = vec2(UV1) / 16.0;
    worldPos = IViewRotMat * Position;
    fxData = Color;
}
