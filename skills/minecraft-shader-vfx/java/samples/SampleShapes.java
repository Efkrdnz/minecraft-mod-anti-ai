package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;

/** The five building-block shaders of references/uneven.md. They set uniforms and have no sheet for shader packs. */
public final class SampleShapes extends RenderType {
    public static final String[] NAMES = {"broken_ring", "ragged_burst", "leaning_orb", "shard_scatter", "mask_erosion"};
    private static final Map<String, RenderType> TYPES = new HashMap<>();

    private SampleShapes() {
        super("", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 0, false, false, () -> { }, () -> { });
        throw new UnsupportedOperationException();
    }

    /** From RegisterShadersEvent, before VfxShaderEvents reads the list. */
    public static void register() {
        for (String name : NAMES) VfxShaders.ALL.put(name, DefaultVertexFormat.POSITION_TEX_COLOR);
    }

    private static RenderType type(String shader) {
        return TYPES.computeIfAbsent(shader, s -> create(VfxIds.MOD_ID + "_" + s, DefaultVertexFormat.POSITION_TEX_COLOR,
                VertexFormat.Mode.QUADS, 256, false, false, CompositeState.builder()
                        .setShaderState(new ShaderStateShard(() -> VfxShaders.get(s)))
                        .setTextureState(new TextureStateShard(VfxIds.id("textures/vfx/slash_mask.png"), false, false))
                        .setTransparencyState(NO_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .createCompositeState(false)));
    }

    /** right and up are half the quad. v runs from the top down, as in the previews. */
    public static void draw(String name, PoseStack stack, MultiBufferSource.BufferSource buffers, Vec3 camera, Vec3 at, Vec3 right, Vec3 up,
                     int age, int seed) {
        ShaderInstance shader = VfxShaders.get(name);
        if (shader == null || !VfxShaders.usable(name)) return;
        shader.safeGetUniform("Seed").set(seed & 255);
        shader.safeGetUniform("Age").set((float) age);
        shader.safeGetUniform("Aim").set(0.8f, -0.6f);
        RenderType type = type(name);
        DataSink out = new DataSink(stack.last(), buffers.getBuffer(type));
        Vec3 c = at.subtract(camera);
        corner(out, c.subtract(right).add(up), 0, 0);
        corner(out, c.subtract(right).subtract(up), 0, 1);
        corner(out, c.add(right).subtract(up), 1, 1);
        corner(out, c.add(right).add(up), 1, 0);
        buffers.endBatch(type);
    }

    private static void corner(DataSink out, Vec3 p, float u, float v) {
        out.vertex((float) p.x, (float) p.y, (float) p.z, u, v, 255, 255, 255, 255);
    }
}
