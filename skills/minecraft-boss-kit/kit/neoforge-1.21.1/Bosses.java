package com.example.examplemod.boss;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The bosses of this mod: entity type and spawn egg, one line each. Yours to edit. NeoForge 1.21.1. */
public final class Bosses {
    private static final String MOD_ID = "examplemod";
    static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);
    static final DeferredRegister<Item> EGGS = DeferredRegister.create(Registries.ITEM, MOD_ID);

    private static final Map<Supplier<? extends EntityType<? extends LivingEntity>>, Supplier<AttributeSupplier.Builder>> ATTRIBUTES = new LinkedHashMap<>();

    // width and height of the body in blocks (not the arms), then the two colours of the egg
    // BOSSES. install.py --boss puts new ones here

    private Bosses() {
    }

    private static <T extends BossMob> DeferredHolder<EntityType<?>, EntityType<T>> boss(String name, EntityType.EntityFactory<T> maker, float width, float height, int egg, int spots) {
        DeferredHolder<EntityType<?>, EntityType<T>> type = TYPES.register(name, () -> EntityType.Builder.of(maker, MobCategory.MONSTER)
                .sized(width, height).eyeHeight(height * 0.88F).clientTrackingRange(10).updateInterval(1).fireImmune().build(MOD_ID + ":" + name));
        EGGS.register(name + "_spawn_egg", () -> new DeferredSpawnEggItem(type, egg, spots, new Item.Properties()));
        ATTRIBUTES.put(type, BossMob::createAttributes);
        return type;
    }

    /** A small mob for Attack.adds. */
    private static DeferredHolder<EntityType<?>, EntityType<BossHelper>> helper(String name, BossSettings.Helper settings, float width, float height, int egg, int spots) {
        DeferredHolder<EntityType<?>, EntityType<BossHelper>> type = TYPES.register(name, () -> EntityType.Builder.<BossHelper>of((t, level) -> new BossHelper(t, level, settings), MobCategory.MONSTER)
                .sized(width, height).clientTrackingRange(8).build(MOD_ID + ":" + name));
        EGGS.register(name + "_spawn_egg", () -> new DeferredSpawnEggItem(type, egg, spots, new Item.Properties()));
        ATTRIBUTES.put(type, () -> BossHelper.createAttributes(settings));
        return type;
    }

    static void init(IEventBus modBus) {
        TYPES.register(modBus);
        EGGS.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> ATTRIBUTES.forEach((type, attributes) -> e.put(type.get(), attributes.get().build())));
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.SPAWN_EGGS) EGGS.getEntries().forEach(egg -> e.accept(egg.get()));
        });
    }
}
