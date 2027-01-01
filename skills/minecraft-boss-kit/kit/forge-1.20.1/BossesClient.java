package com.example.examplemod.boss;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** How the bosses of this mod look. Client only. Yours to edit. Forge 1.20.1. */
final class BossesClient {
    private BossesClient() {
    }

    static void init(IEventBus modBus) {
        // vanilla model: type, name, cubes, radius of the shadow
        // GeckoLib model: modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(Bosses.NAME.get(), context -> new BossGeo.Renderer<>(context, "name", 0.9F)));
        // BOSSES. install.py --boss puts new ones here
    }

    private static <T extends BossMob> void vanilla(IEventBus modBus, Supplier<EntityType<T>> type, String name, Supplier<LayerDefinition> cubes, float shadow) {
        vanilla(modBus, type, name, cubes, shadow, BossModel::new);
    }

    /** model: your own class that extends BossModel, like WormModel::new. */
    private static <T extends BossMob> void vanilla(IEventBus modBus, Supplier<EntityType<T>> type, String name, Supplier<LayerDefinition> cubes, float shadow, Function<ModelPart, BossModel<T>> model) {
        ModelLayerLocation layer = new ModelLayerLocation(BossVersion.id("examplemod:" + name), "main");
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) -> e.registerLayerDefinition(layer, cubes));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(type.get(), context -> new BossRenderer<>(context, model.apply(context.bakeLayer(layer)), shadow)));
    }

    private static void helper(IEventBus modBus, Supplier<EntityType<BossHelper>> type, String name, Supplier<LayerDefinition> cubes, float shadow) {
        helper(modBus, type, name, cubes, shadow, BossHelperRenderer.Model::new);
    }

    /** model: your own class that extends BossHelperRenderer.Model. */
    private static void helper(IEventBus modBus, Supplier<EntityType<BossHelper>> type, String name, Supplier<LayerDefinition> cubes, float shadow, Function<ModelPart, BossHelperRenderer.Model> model) {
        ModelLayerLocation layer = new ModelLayerLocation(BossVersion.id("examplemod:" + name), "main");
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) -> e.registerLayerDefinition(layer, cubes));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(type.get(), context -> new BossHelperRenderer(context, model.apply(context.bakeLayer(layer)), name, shadow)));
    }
}
