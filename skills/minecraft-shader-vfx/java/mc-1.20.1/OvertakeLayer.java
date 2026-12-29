package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/** Frost, burn, shadow and flash: the same model again, at the same depth, only on taken texels. */
public class OvertakeLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    /** 0 = not on this entity, 1 = complete. Return stepped values, see {@link FxColor#stepped}. */
    public interface Progress<T> {
        float of(T entity);
    }

    private final Fx fx;
    private final int extra;                    // palette, or the amount of snow for FROST
    private final Progress<T> progress;

    public OvertakeLayer(RenderLayerParent<T, M> parent, Fx fx, int extra, Progress<T> progress) {
        super(parent);
        this.fx = fx;
        this.extra = extra;
        this.progress = progress;
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        float p = progress.of(entity);
        // FLASH counts 0 as its first frame, so it uses a negative number for "off".
        if ((fx == Fx.FLASH ? p < 0.0F : p <= 0.0F) || entity.isInvisible()) return;

        int overlay = fx == Fx.FLASH ? OverlayTexture.NO_OVERLAY : LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
        ResourceLocation texture = getTextureLocation(entity);
        if (fx.usableInWorld()) {
            VertexConsumer out = buffers.getBuffer(FxRenderTypes.model(fx, texture));
            FxParts.render(getParentModel(), pose, out, light, overlay, FxColor.pack(entity.getId() * 37, p, extra));
        } else if (fx == Fx.FLASH) {
            // Vanilla's own white overlay, the one a creeper uses. Two steps, then nothing.
            if (p < 0.6F) pass(RenderType.entityCutoutNoCull(texture), pose, buffers, light, OverlayTexture.pack(OverlayTexture.u(p < 0.3F ? 1.0F : 0.5F), OverlayTexture.v(false)));
        } else {
            String stage = "_" + fx.name().toLowerCase(java.util.Locale.ROOT) + "_" + FxBaked.stage(p);
            ResourceLocation baked = FxBaked.beside(texture, stage), glow = FxBaked.beside(texture, "_burn_glow_" + FxBaked.stage(p));
            if (FxBaked.exists(baked)) pass(RenderType.entityCutoutNoCull(baked), pose, buffers, light, overlay);
            if (fx == Fx.BURN && FxBaked.exists(glow)) {
                pass(RenderType.eyes(glow), pose, buffers, light, OverlayTexture.NO_OVERLAY);
            }
        }
    }

    private void pass(RenderType type, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        getParentModel().renderToBuffer(pose, buffers.getBuffer(type), light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
