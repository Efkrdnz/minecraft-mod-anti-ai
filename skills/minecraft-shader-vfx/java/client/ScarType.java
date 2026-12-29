package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;

/**
 * The smallest useful render type for an own core shader. Extends RenderType only to reach its
 * protected constants (TRANSLUCENT_TRANSPARENCY and friends). It is never created.
 */
final class ScarType extends RenderType {
    /** Built once. The shader is a supplier, so a resource reload swaps it without rebuilding the type. */
    static final RenderType SHADER = create(
            VfxIds.MOD_ID + "_scar", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536,
            false,  // affectsCrumbling: block breaking overlay, never for an effect
            true,   // sortOnUpload: quads in this batch are sorted back to front
            CompositeState.builder()
                    .setShaderState(new ShaderStateShard(() -> VfxShaders.get("scar")))
                    .setTextureState(new TextureStateShard(VfxIds.id("textures/vfx/scar_mask.png"), false, false)) // no blur, no mipmaps
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)     // keep equal to "blend" in scar.json
                    .setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    /** What players with a shader pack see: six finished frames on a type that every pack knows. */
    static final RenderType SHEET = entityTranslucent(VfxIds.id("textures/vfx/scar_fallback.png"));

    private ScarType() {
        super("", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 0, false, false, () -> { }, () -> { });
        throw new UnsupportedOperationException();
    }
}
