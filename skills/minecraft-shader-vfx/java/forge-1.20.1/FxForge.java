package com.example.examplemod.vfx;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.eventbus.api.IEventBus;

/** Forge 1.20.1. Call init with the mod event bus, on the client only (DistExecutor or a client mod class). */
public final class FxForge {
    /** assets/examplemod/models/item/ember_blade_flat.json, a normal item/handheld model. */
    private static final ResourceLocation BLADE = VfxIds.id("item/ember_blade_flat");

    private FxForge() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((ModelEvent.RegisterAdditional e) -> e.register(BLADE));
    }

    /**
     * EXAMPLE, not switched on: frost on a mob that is not yours. To use it add {@code modBus.addListener(FxForge::layers);} to init.
     * With a shader pack on it needs zombie_frost_1..4.png beside the mob's texture (scripts/bake_entity_sheets.py), and those
     * hold Mojang's pixels: bake them for yourself, do not publish them. Without them the mob simply shows no frost then.
     */
    public static void layers(EntityRenderersEvent.AddLayers event) {
        LivingEntityRenderer<Zombie, HumanoidModel<Zombie>> zombie = event.getRenderer(EntityType.ZOMBIE);
        if (zombie != null) {
            zombie.addLayer(new OvertakeLayer<>(zombie, Fx.FROST, 200, z -> Math.round(z.getPercentFrozen() * 12) / 12.0F * 0.7F));
        }
    }

    /** From the item class: {@code @Override public void initializeClient(Consumer<IClientItemExtensions> c) { FxForge.blade(c); }} */
    public static void blade(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private FxItemRenderer renderer;    // made on first use, the managers do not exist earlier

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new FxItemRenderer(() -> Minecraft.getInstance().getModelManager().getModel(BLADE), VfxIds.id("textures/item/ember_blade.png"), 0, 20);
                return renderer;
            }
        });
    }
}
