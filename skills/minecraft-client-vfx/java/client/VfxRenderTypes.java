package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * Three looks cover almost every effect. All use vanilla shaders, so shader packs know them.
 * Same source on Forge 1.20.1, NeoForge 1.21.1 and Fabric 1.21.1 (Fabric API opens the needed members).
 * 1.21.5 and later build these from a RenderPipeline instead.
 */
public final class VfxRenderTypes extends RenderType {
    private VfxRenderTypes() {
        super("", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 0, false, false, () -> {}, () -> {});
        throw new IllegalStateException();
    }

    /** Default. Hard pixels, drawn from both sides, writes depth, so draw order does not matter. */
    public static RenderType cutout(ResourceLocation texture) {
        return entityCutoutNoCull(texture);
    }

    /** Ground art. Hard pixels, pulled toward the camera, no depth write, so two decals do not flicker. */
    public static RenderType decal(ResourceLocation texture) {
        return DECAL.apply(texture);
    }

    /** Adds light. For one small core only. No depth write. Vertex alpha scales it. */
    public static RenderType additive(ResourceLocation texture) {
        return ADDITIVE.apply(texture);
    }

    private static final Function<ResourceLocation, RenderType> DECAL = Util.memoize(texture ->
            create("examplemod_decal", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, false,
                    CompositeState.builder()
                            .setShaderState(RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER)
                            .setTextureState(new TextureStateShard(texture, false, false))   // no blur, no mipmap
                            .setTransparencyState(NO_TRANSPARENCY)
                            .setLayeringState(POLYGON_OFFSET_LAYERING)
                            .setWriteMaskState(COLOR_WRITE)
                            .setLightmapState(LIGHTMAP)
                            .setOverlayState(OVERLAY)
                            .createCompositeState(false)));

    private static final Function<ResourceLocation, RenderType> ADDITIVE = Util.memoize(texture ->
            create("examplemod_additive", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, false,
                    CompositeState.builder()
                            .setShaderState(RENDERTYPE_EYES_SHADER)
                            .setTextureState(new TextureStateShard(texture, false, false))
                            .setTransparencyState(LIGHTNING_TRANSPARENCY)
                            .setCullState(NO_CULL)
                            .setWriteMaskState(COLOR_WRITE)
                            .createCompositeState(false)));
}
