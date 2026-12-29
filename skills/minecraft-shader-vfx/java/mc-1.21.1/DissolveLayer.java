package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/**
 * Draws the whole body while it dissolves. The renderer must return null from getRenderType for that
 * time, or the normal body shows behind the holes. See references/model-recipes.md, "Dissolve".
 */
public class DissolveLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private final OvertakeLayer.Progress<T> progress;
    private final int palette;

    public DissolveLayer(RenderLayerParent<T, M> parent, OvertakeLayer.Progress<T> progress, int palette) {
        super(parent);
        this.progress = progress;
        this.palette = palette;
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        float p = progress.of(entity);
        if (p <= 0.0F || p >= 1.0F || entity.isInvisible()) return;
        ResourceLocation texture = getTextureLocation(entity);
        if (Fx.DISSOLVE.usableInWorld()) {
            VertexConsumer out = buffers.getBuffer(FxRenderTypes.model(Fx.DISSOLVE, texture));
            FxParts.render(getParentModel(), pose, out, light, OverlayTexture.NO_OVERLAY, FxColor.pack(entity.getId() * 37, p, palette));
        } else {
            vanilla(getParentModel(), pose, buffers, light, texture, FxBaked.beside(texture, "_dissolve"), p);
        }
    }

    /**
     * The ender dragon's own two passes. No custom shader, and Iris supports both programs.
     * Pass 1 writes depth only where mask alpha is above the threshold. Pass 2 paints the real
     * texture where the depth is exactly equal, so it lands on the surviving texels and nowhere else.
     */
    public static void vanilla(EntityModel<?> model, PoseStack pose, MultiBufferSource buffers, int light,
                               ResourceLocation texture, ResourceLocation mask, float progress) {
        int threshold = Math.min(255, (int) (progress * 255.0F)) << 24 | 0xFFFFFF;
        VertexConsumer holes = buffers.getBuffer(RenderType.dragonExplosionAlpha(mask));
        model.renderToBuffer(pose, holes, light, OverlayTexture.NO_OVERLAY, threshold);
        VertexConsumer paint = buffers.getBuffer(RenderType.entityDecal(texture));
        model.renderToBuffer(pose, paint, light, OverlayTexture.NO_OVERLAY);
    }
}
