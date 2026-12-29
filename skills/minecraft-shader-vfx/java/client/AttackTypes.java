package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** Render types of the attack quads. Extends RenderType only to reach its protected constants; never created. */
public final class AttackTypes extends RenderType {
    private static final ResourceLocation RAMPS = VfxIds.id("textures/vfx/ramps.png");
    private static final String[] ROWS = {"steel", "ember", "frost", "storm", "void", "venom", "rose", "gold",
            "ink", "tide", "dust", "moss"};

    private static final Map<AttackFx.Kind, RenderType> SHADED = new EnumMap<>(AttackFx.Kind.class);
    private static final Map<ResourceLocation, RenderType> GHOSTS = new HashMap<>();

    private AttackTypes() {
        super("", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 0, false, false, () -> { }, () -> { });
        throw new UnsupportedOperationException();
    }

    public static boolean ready(AttackFx.Kind kind) {
        return VfxShaders.usable(kind.shader());
    }

    public static boolean ghostReady() {
        return VfxShaders.usable("afterimage");
    }

    public static RenderType shaded(AttackFx.Kind kind) {
        return SHADED.computeIfAbsent(kind, k -> create(VfxIds.MOD_ID + "_" + k.shader(),
                DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, false,
                CompositeState.builder()
                        .setShaderState(new ShaderStateShard(() -> VfxShaders.get(k.shader())))
                        .setTextureState(new TextureStateShard(RAMPS, false, false))
                        .setTransparencyState(NO_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setLightmapState(LIGHTMAP)
                        .createCompositeState(false)));
    }

    /** Afterimage: the skin in Sampler0, the ramps in Sampler1. */
    public static RenderType ghost(ResourceLocation skin) {
        return GHOSTS.computeIfAbsent(skin, s -> create(VfxIds.MOD_ID + "_afterimage",
                DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, false,
                CompositeState.builder()
                        .setShaderState(new ShaderStateShard(() -> VfxShaders.get("afterimage")))
                        .setTextureState(MultiTextureStateShard.builder()
                                .add(s, false, false).add(RAMPS, false, false).build())
                        .setTransparencyState(NO_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setLightmapState(LIGHTMAP)
                        .createCompositeState(false)));
    }

    /** Drawn while a shader pack is on. Ship only the rows you use; scripts/bake_attack_sheets.py makes them. */
    public static RenderType sheet(AttackFx.Kind kind, int row) {
        return RenderType.entityCutoutNoCull(VfxIds.id("textures/vfx/fallback/" + kind.shader() + "_" + ROWS[row] + ".png"));
    }
}
