package com.example.examplemod.vfx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** NeoForge 1.21.1. Call init from the client-only mod class with the mod event bus. */
public final class FxNeoForge {
    /** assets/examplemod/models/item/ember_blade_flat.json, a normal item/handheld model. */
    private static final ModelResourceLocation BLADE = ModelResourceLocation.standalone(VfxIds.id("item/ember_blade_flat"));

    private FxNeoForge() {}

    public static void init(IEventBus modBus, java.util.function.Supplier<Item> blade) {
        modBus.addListener((ModelEvent.RegisterAdditional e) -> e.register(BLADE));
        modBus.addListener((RegisterClientExtensionsEvent e) -> e.registerItem(new IClientItemExtensions() {
            private FxItemRenderer renderer;    // made on first use, the managers do not exist earlier

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new FxItemRenderer(() -> Minecraft.getInstance().getModelManager().getModel(BLADE), VfxIds.id("textures/item/ember_blade.png"), 0, 20);
                return renderer;
            }
        }, blade.get()));
    }

    /**
     * EXAMPLE, not switched on: frost on a mob that is not yours. To use it add {@code modBus.addListener(FxNeoForge::layers);} to init.
     * With a shader pack on it needs zombie_frost_1..4.png beside the mob's texture (scripts/bake_entity_sheets.py), and those
     * hold Mojang's pixels: bake them for yourself, do not publish them. Without them the mob simply shows no frost then.
     */
    public static void layers(EntityRenderersEvent.AddLayers event) {
        LivingEntityRenderer<Zombie, HumanoidModel<Zombie>> zombie = event.getRenderer(EntityType.ZOMBIE);
        if (zombie != null) {
            zombie.addLayer(new OvertakeLayer<>(zombie, Fx.FROST, 200, z -> Math.round(z.getPercentFrozen() * 12) / 12.0F * 0.7F));
        }
    }
}
