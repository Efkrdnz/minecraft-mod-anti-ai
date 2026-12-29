package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;

/** Dissolves any living entity, players included. Called by LivingEntityRendererMixin. */
public final class DissolveOthers {
    /** 0 = leave this entity alone, 1 = gone. Set it once at start-up and return stepped values. */
    public static ToDoubleFunction<LivingEntity> progress = entity -> 0.0;
    private static boolean inside;      // drawing it again runs the same mixin

    private DissolveOthers() {}

    /** True when the normal drawing must be skipped. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static boolean draw(LivingEntityRenderer<?, ?> renderer, LivingEntity entity, float yaw, float partialTick,
                               PoseStack pose, MultiBufferSource buffers, int light) {
        if (inside) return false;
        float p = (float) progress.applyAsDouble(entity);
        if (p <= 0.0F) return false;
        if (p >= 1.0F) return true;
        inside = true;
        try {
            FxBufferSource.dissolve(buffers, entity.getId() * 37, p, 0, swapped ->
                ((LivingEntityRenderer) renderer).render(entity, yaw, partialTick, pose, swapped, light));
        } finally {
            inside = false;
        }
        return true;
    }
}
