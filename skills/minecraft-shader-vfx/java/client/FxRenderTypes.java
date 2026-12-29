package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.function.BiFunction;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** Extends RenderType only to reach its protected state constants. Never instantiated. */
public abstract class FxRenderTypes extends RenderType {
    private FxRenderTypes(String n, VertexFormat f, VertexFormat.Mode m, int s, boolean c, boolean o, Runnable a, Runnable b) {
        super(n, f, m, s, c, o, a, b);
    }

    // Memoized: a new RenderType per frame would break batching and leak.
    private static final BiFunction<Fx, ResourceLocation, RenderType> MODEL = Util.memoize((fx, tex) -> build(fx, tex, false));
    private static final BiFunction<Fx, ResourceLocation, RenderType> ARMOR = Util.memoize((fx, tex) -> build(fx, tex, true));

    /** Entity, item or block-entity pass. Opaque: the shaders discard, they never blend. */
    public static RenderType model(Fx fx, ResourceLocation texture) {
        return MODEL.apply(fx, texture);
    }

    /** Same, nudged toward the camera the way RenderType.armorCutoutNoCull is. */
    public static RenderType armor(Fx fx, ResourceLocation texture) {
        return ARMOR.apply(fx, texture);
    }

    private static RenderType build(Fx fx, ResourceLocation texture, boolean armor) {
        return create(VfxIds.MOD_ID + "_" + fx.id + (armor ? "_armor" : ""), fx.format, VertexFormat.Mode.QUADS, 1536, true, false,
            RenderType.CompositeState.builder()
                .setShaderState(new RenderStateShard.ShaderStateShard(fx::shader))
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false)) // no blur, no mipmap
                .setTransparencyState(NO_TRANSPARENCY)
                .setCullState(NO_CULL)                  // the inside shows through the holes
                .setLightmapState(LIGHTMAP)             // binds Sampler2
                .setOverlayState(OVERLAY)               // binds Sampler1
                .setLayeringState(armor ? VIEW_OFFSET_Z_LAYERING : NO_LAYERING)
                .createCompositeState(false));
    }
}
