package com.example.examplemod.boss;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** The bosses of this mod: entity type and spawn egg, one line each. Yours to edit. Forge 1.20.1. */
public final class Bosses {
    private static final String MOD_ID = "examplemod";
    static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID);
    static final DeferredRegister<Item> EGGS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    private static final Map<Supplier<? extends EntityType<? extends LivingEntity>>, Supplier<AttributeSupplier.Builder>> ATTRIBUTES = new LinkedHashMap<>();

    // width and height of the body in blocks (not the arms), then the two colours of the egg
    // BOSSES. install.py --boss puts new ones here

    private Bosses() {
    }

    private static <T extends BossMob> RegistryObject<EntityType<T>> boss(String name, EntityType.EntityFactory<T> maker, float width, float height, int egg, int spots) {
        RegistryObject<EntityType<T>> type = TYPES.register(name, () -> EntityType.Builder.of(maker, MobCategory.MONSTER)
                .sized(width, height).clientTrackingRange(10).updateInterval(1).fireImmune().build(MOD_ID + ":" + name));
        EGGS.register(name + "_spawn_egg", () -> new ForgeSpawnEggItem(type, egg, spots, new Item.Properties()));
        ATTRIBUTES.put(type, BossMob::createAttributes);
        return type;
    }

    /** A small mob for Attack.adds. */
    private static RegistryObject<EntityType<BossHelper>> helper(String name, BossSettings.Helper settings, float width, float height, int egg, int spots) {
        RegistryObject<EntityType<BossHelper>> type = TYPES.register(name, () -> EntityType.Builder.<BossHelper>of((t, level) -> new BossHelper(t, level, settings), MobCategory.MONSTER)
                .sized(width, height).clientTrackingRange(8).build(MOD_ID + ":" + name));
        EGGS.register(name + "_spawn_egg", () -> new ForgeSpawnEggItem(type, egg, spots, new Item.Properties()));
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
