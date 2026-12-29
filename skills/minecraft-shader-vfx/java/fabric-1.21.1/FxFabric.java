package com.example.examplemod.vfx;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

/** Fabric 1.21.1 with Mojang mappings. Yarn names are in references/model-hookup.md. */
public final class FxFabric {
    private static final ResourceLocation BLADE = VfxIds.id("item/ember_blade_flat");

    private FxFabric() {}

    /** Call from onInitializeClient. */
    public static void init(Item blade) {
        ModelLoadingPlugin.register(context -> context.addModels(BLADE));
        FxItemRenderer[] renderer = new FxItemRenderer[1];
        BuiltinItemRendererRegistry.INSTANCE.register(blade, (stack, mode, pose, buffers, light, overlay) -> {
            if (renderer[0] == null) renderer[0] = new FxItemRenderer(() -> Minecraft.getInstance().getModelManager().getModel(BLADE), VfxIds.id("textures/item/ember_blade.png"), 0, 20);
            renderer[0].renderByItem(stack, mode, pose, buffers, light, overlay);
        });
    }

    /**
     * EXAMPLE, not switched on: frost on a mob that is not yours. To use it call it from onInitializeClient.
     * With a shader pack on it needs zombie_frost_1..4.png beside the mob's texture (scripts/bake_entity_sheets.py), and those
     * hold Mojang's pixels: bake them for yourself, do not publish them. Without them the mob simply shows no frost then.
     */
    public static void layers() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, entityRenderer, helper, context) -> {
            if (type == EntityType.ZOMBIE && entityRenderer instanceof ZombieRenderer zombie) {
                helper.register(new OvertakeLayer<>(zombie, Fx.FROST, 200, z -> Math.round(z.getPercentFrozen() * 12) / 12.0F * 0.7F));
            }
        });
    }
}
