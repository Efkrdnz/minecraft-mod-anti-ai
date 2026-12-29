package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** Render types of the slash. Extends RenderType only to reach its protected constants; never created. */
final class SlashTypes extends RenderType {
    static final String STROKE = "slash_stroke", WIND = "slash_wind";     // register both in VfxShaders.ALL, NEW_ENTITY
    private static final Map<String, RenderType> SHADED = new HashMap<>();
    private static final Map<String, RenderType> SHEETS = new HashMap<>();

    private SlashTypes() {
        super("", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 0, false, false, () -> { }, () -> { });
        throw new UnsupportedOperationException();
    }

    static RenderType shaded(String shader) {
        return SHADED.computeIfAbsent(shader, s -> create(VfxIds.MOD_ID + "_" + s,
                DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, false,
                CompositeState.builder()
                        .setShaderState(new ShaderStateShard(() -> VfxShaders.get(s)))
                        .setTextureState(MultiTextureStateShard.builder()             // Sampler0, then Sampler1
                                .add(VfxIds.id("textures/vfx/slash_ramps.png"), false, false)
                                .add(VfxIds.id("textures/vfx/slash_maps.png"), false, false).build())
                        .setTransparencyState(NO_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setLightmapState(LIGHTMAP)
                        .createCompositeState(false)));
    }

    /** Baked frames for shader packs, and the drawn sheets of sparks and line. A vanilla type, so every pack knows it. */
    static RenderType sheet(String name) {
        return SHEETS.computeIfAbsent(name, n -> {
            ResourceLocation file = VfxIds.id("textures/vfx/" + n + ".png");
            return RenderType.entityCutoutNoCull(file);
        });
    }
}
