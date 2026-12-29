package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/** GeckoLib 4 entity that can dissolve. The base pass itself changes, so nothing shows behind the holes. */
public abstract class GeoDissolvingRenderer<T extends Entity & GeoAnimatable> extends GeoEntityRenderer<T> {
    protected GeoDissolvingRenderer(EntityRendererProvider.Context context, GeoModel<T> model) {
        super(context, model);
        addRenderLayer(new Paint());
    }

    /** 0 whole .. 1 gone, stepped. Skip your glow layer while it is above zero. */
    protected abstract float dissolve(T entity);

    private boolean active(T entity) {
        return dissolve(entity) > 0.0F;
    }

    @Override
    public RenderType getRenderType(T entity, ResourceLocation texture, MultiBufferSource buffers, float partialTick) {
        if (!active(entity)) return super.getRenderType(entity, texture, buffers, partialTick);
        return Fx.DISSOLVE.usableInWorld() ? FxRenderTypes.model(Fx.DISSOLVE, texture)
            : RenderType.dragonExplosionAlpha(FxBaked.beside(texture, "_dissolve"));
    }

    @Override
    public Color getRenderColor(T entity, float partialTick, int light) {
        if (!active(entity)) return super.getRenderColor(entity, partialTick, light);
        float p = dissolve(entity);
        return new Color(Fx.DISSOLVE.usableInWorld() ? FxColor.pack(entity.getId() * 37, p, 0) : Math.min(255, (int) (p * 255.0F)) << 24 | 0xFFFFFF);
    }

    @Override
    public int getPackedOverlay(T entity, float u, float partialTick) {
        return active(entity) ? OverlayTexture.NO_OVERLAY : super.getPackedOverlay(entity, u, partialTick);   // no red corpse
    }

    /** A different seed per bone. Mirrored bones share texels and would break in the same places. */
    @Override
    public void renderRecursively(PoseStack pose, T entity, GeoBone bone, RenderType type, MultiBufferSource buffers, VertexConsumer buffer,
                                  boolean isReRender, float partialTick, int light, int overlay, float red, float green, float blue, float alpha) {
        if (!isReRender && active(entity) && Fx.DISSOLVE.usableInWorld()) {
            int colour = FxColor.reseed((int) (green * 255.0F + 0.5F) << 8, bone.getName().hashCode());
            green = FxColor.g(colour);
        }
        super.renderRecursively(pose, entity, bone, type, buffers, buffer, isReRender, partialTick, light, overlay, red, green, blue, alpha);
    }

    /** Second vanilla pass with a shader pack on: paints the real texture on the texels that survived. */
    private final class Paint extends GeoRenderLayer<T> {
        Paint() {
            super(GeoDissolvingRenderer.this);
        }

        @Override
        public void render(PoseStack pose, T entity, BakedGeoModel model, RenderType renderType, MultiBufferSource buffers, VertexConsumer buffer,
                           float partialTick, int light, int overlay) {
            if (!active(entity) || Fx.DISSOLVE.usableInWorld()) return;
            RenderType type = RenderType.entityDecal(getTextureResource(entity));
            getRenderer().reRender(model, pose, buffers, entity, type, buffers.getBuffer(type), partialTick, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
