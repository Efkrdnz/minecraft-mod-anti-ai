package example.badmod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// Deliberately broken example for sound_lint.py. Do not copy.
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, BadMod.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> FIREBALL = SOUNDS.register("fireball",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(BadMod.MODID, "fireball")));
    // id differs from sounds.json ("ability.shield") -> silence
    public static final DeferredHolder<SoundEvent, SoundEvent> SHIELD = SOUNDS.register("shield",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(BadMod.MODID, "shield")));
    public static final DeferredHolder<SoundEvent, SoundEvent> AURA = SOUNDS.register("ability.aura",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(BadMod.MODID, "ability.aura")));
}
