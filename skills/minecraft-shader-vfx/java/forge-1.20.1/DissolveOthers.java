package com.example.examplemod.vfx;

import java.util.function.ToDoubleFunction;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;

/** Dissolves any living entity, players included, by drawing it again through FxBufferSource. */
public final class DissolveOthers {
    private static boolean inside;      // drawing it again fires the same event

    private DissolveOthers() {}

    /** progress: 0 = leave this entity alone, 1 = gone. Return stepped values. */
    public static void init(ToDoubleFunction<LivingEntity> progress) {
        MinecraftForge.EVENT_BUS.addListener((RenderLivingEvent.Pre<?, ?> event) -> {
            if (inside) return;
            float p = (float) progress.applyAsDouble(event.getEntity());
            if (p <= 0.0F) return;
            event.setCanceled(true);
            if (p < 1.0F) again(event, p);
        });
    }

    @SuppressWarnings("unchecked")
    private static <T extends LivingEntity, M extends EntityModel<T>> void again(RenderLivingEvent.Pre<T, M> event, float p) {
        T entity = (T) event.getEntity();
        LivingEntityRenderer<T, M> renderer = event.getRenderer();
        float yaw = Mth.lerp(event.getPartialTick(), entity.yRotO, entity.getYRot());
        inside = true;
        try {
            FxBufferSource.dissolve(event.getMultiBufferSource(), entity.getId() * 37, p, 0, buffers ->
                renderer.render(entity, yaw, event.getPartialTick(), event.getPoseStack(), buffers, event.getPackedLight()));
        } finally {
            inside = false;
        }
    }
}
