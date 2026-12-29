package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Light running through drawn channels on some faces of a full block. The block model stays as it is. */
public abstract class VeinBlockRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {
    private static final float OUT = 0.502F;    // 1/32 texel in front of the face, no z-fighting nearby

    private final ResourceLocation mask;        // letters turned into an order mask, 16x16
    private final int palette;

    protected VeinBlockRenderer(ResourceLocation mask, int palette) {
        this.mask = mask;
        this.palette = palette;
    }

    /** 0..1, stepped: 1/16 per 2 ticks looks right. */
    protected abstract float fill(T machine);

    /** Do not return all six. One or two faces look built, six look like a texture. */
    protected abstract Direction[] faces(T machine);

    @Override
    public void render(T machine, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Level level = machine.getLevel();
        float fill = fill(machine);
        if (level == null || fill <= 0.0F) return;
        boolean fx = Fx.BLOCK_VEINS.usableInWorld();
        // Shader pack on: a baked strip on a vanilla type, frames for filling first, then the pulses.
        VertexConsumer out = buffers.getBuffer(fx ? FxRenderTypes.model(Fx.BLOCK_VEINS, mask) : RenderType.entityCutoutNoCull(FxBaked.beside(mask, "_strip")));
        int frames = fx ? 1 : FxBaked.FILL_FRAMES + FxBaked.PULSE_FRAMES;
        int frame = fx ? 0 : fill < 1.0F ? Math.min(FxBaked.FILL_FRAMES - 1, (int) (fill * FxBaked.FILL_FRAMES))
            : FxBaked.FILL_FRAMES + (int) (level.getGameTime() / 3L % FxBaked.PULSE_FRAMES);
        long hash = machine.getBlockPos().asLong();
        int seed = (int) (hash ^ hash >> 17 ^ hash >> 34);
        for (Direction face : faces(machine)) {
            // The light passed in is measured INSIDE the solid block and is black. Ask the neighbour.
            int faceLight = fx ? LevelRenderer.getLightColor(level, machine.getBlockPos().relative(face)) : LightTexture.FULL_BRIGHT;
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.mulPose(face.getRotation());   // turns "up" into the face; texture top stays up on the sides
            quad(pose.last(), out, fx ? FxColor.pack(seed + face.ordinal() * 29, fill, palette) : -1, faceLight, frame / (float) frames, (frame + 1) / (float) frames);
            pose.popPose();
        }
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer out, int color, int light, float v0, float v1) {
        vertex(pose, out, -0.5F, -0.5F, 0.0F, v0, color, light);
        vertex(pose, out, -0.5F, 0.5F, 0.0F, v1, color, light);
        vertex(pose, out, 0.5F, 0.5F, 1.0F, v1, color, light);
        vertex(pose, out, 0.5F, -0.5F, 1.0F, v0, color, light);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, float x, float z, float u, float v, int color, int light) {
        out.vertex(pose.pose(), x, OUT, z).color(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(light).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
    }
}
