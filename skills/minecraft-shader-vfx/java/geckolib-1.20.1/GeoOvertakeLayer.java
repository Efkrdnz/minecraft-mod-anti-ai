package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/** GeckoLib 4: frost, burn, shadow and flash as a render layer. addRenderLayer(...) in the renderer. */
public class GeoOvertakeLayer<T extends GeoAnimatable> extends GeoRenderLayer<T> {
    private final Fx fx;
    private final int extra;
    private final OvertakeLayer.Progress<T> progress;

    public GeoOvertakeLayer(GeoRenderer<T> renderer, Fx fx, int extra, OvertakeLayer.Progress<T> progress) {
        super(renderer);
        this.fx = fx;
        this.extra = extra;
        this.progress = progress;
    }

    @Override
    public void render(PoseStack pose, T animatable, BakedGeoModel model, RenderType renderType, MultiBufferSource buffers,
                       VertexConsumer buffer, float partialTick, int light, int overlay) {
        float p = progress.of(animatable);
        if (buffer == null || (fx == Fx.FLASH ? p < 0.0F : p <= 0.0F)) return;
        ResourceLocation texture = getTextureResource(animatable);
        if (!fx.usableInWorld()) {
            baked(pose, animatable, model, buffers, partialTick, light, overlay, texture, p);
            return;
        }
        RenderType type = FxRenderTypes.model(fx, texture);
        int seed = animatable instanceof Entity e ? e.getId() * 37 : animatable.hashCode();
        int color = FxColor.pack(seed, p, extra);
        getRenderer().reRender(model, pose, buffers, animatable, type, buffers.getBuffer(type), partialTick, light, overlay,
            FxColor.r(color), FxColor.g(color), FxColor.b(color), 1.0F);
    }

    /** Shader pack on. See OvertakeLayer for what the stages are. */
    private void baked(PoseStack pose, T animatable, BakedGeoModel model, MultiBufferSource buffers, float partialTick, int light, int overlay,
                       ResourceLocation texture, float p) {
        if (fx == Fx.FLASH) {
            if (p >= 0.6F) return;
            overlay = OverlayTexture.pack(OverlayTexture.u(p < 0.3F ? 1.0F : 0.5F), OverlayTexture.v(false));
        } else {
            texture = FxBaked.beside(texture, "_" + fx.name().toLowerCase(java.util.Locale.ROOT) + "_" + FxBaked.stage(p));
        }
        RenderType type = RenderType.entityCutoutNoCull(texture);
        getRenderer().reRender(model, pose, buffers, animatable, type, buffers.getBuffer(type), partialTick, light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
