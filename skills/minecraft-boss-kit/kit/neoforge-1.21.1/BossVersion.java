package com.example.examplemod.boss;

import com.mojang.logging.LogUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.saveddata.SavedData;

/** Both sides. What Minecraft 1.21.1 writes in its own way. */
final class BossVersion {
    private BossVersion() {
    }

    static ResourceLocation id(String id) {
        return ResourceLocation.parse(id);
    }

    static SoundEvent sound(String id) {
        return SoundEvent.createVariableRangeEvent(id(id));
    }

    static void effect(LivingEntity to, String id, int ticks, int level, Entity from) {
        BuiltInRegistries.MOB_EFFECT.getHolder(id(id)).ifPresentOrElse(effect -> to.addEffect(new MobEffectInstance(effect, ticks, level), from),
                () -> LogUtils.getLogger().error("Boss kit: there is no effect {}", id));
    }

    static void burn(LivingEntity e, int ticks) {
        e.igniteForTicks(ticks);
    }

    static Entity create(ServerLevel level, String id) {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(id(id)).map(type -> (Entity) type.create(level)).orElse(null);
    }

    /** Gives a mob its bow, its size and so on. */
    static void finish(ServerLevel level, Mob mob) {
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
    }

    static BossArena.Store store(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(() -> new Saved(new BossArena.Store()), (tag, registries) -> new Saved(BossArena.Store.load(tag))),
                "examplemod_boss_arenas").store;
    }

    private static final class Saved extends SavedData {
        final BossArena.Store store;

        Saved(BossArena.Store store) {
            this.store = store;
            store.dirty = this::setDirty;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            return store.save(tag);
        }
    }
}
