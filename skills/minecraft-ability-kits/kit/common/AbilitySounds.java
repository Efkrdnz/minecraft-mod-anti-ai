package com.example.examplemod.ability;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** Client. Every client plays its sounds by itself, so they sit on the tick of the picture. Which and how loud: the settings files. */
final class AbilitySounds {
    private static int quiet;

    private AbilitySounds() {
    }

    static void play(String id, Vec3 at, float volume, float pitch) {
        if (id.isEmpty() || volume <= 0) return;
        float off = 0.96f + 0.08f * Minecraft.getInstance().level.getRandom().nextFloat();
        Minecraft.getInstance().level.playLocalSound(at.x, at.y, at.z, SoundEvent.createVariableRangeEvent(AbilityVersion.id(id)), SoundSource.PLAYERS, volume, pitch * off, false);
    }

    /** Goes on while the condition holds, then dies away within four ticks. */
    static void loop(String id, Supplier<Vec3> at, float volume, float pitch, BooleanSupplier on) {
        if (id.isEmpty() || volume <= 0) return;
        Minecraft.getInstance().getSoundManager().play(new Loop(id, at, volume, pitch, on));
    }

    private static final class Loop extends AbstractTickableSoundInstance {
        private final Supplier<Vec3> at;
        private final BooleanSupplier on;
        private final float full;

        Loop(String id, Supplier<Vec3> at, float volume, float pitch, BooleanSupplier on) {
            super(SoundEvent.createVariableRangeEvent(AbilityVersion.id(id)), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
            this.at = at;
            this.on = on;
            this.full = volume;
            this.volume = volume;
            this.pitch = pitch;
            this.looping = true;
            this.delay = 0;
            place();
        }

        private void place() {
            Vec3 p = at.get();
            if (p == null) return;
            x = p.x;
            y = p.y;
            z = p.z;
        }

        @Override
        public void tick() {
            place();
            volume = on.getAsBoolean() ? full : volume - full / 4;
            if (volume <= 0.01f) stop();
        }
    }

    // ---------------------------------------------------------------- the short silence before a release

    /** Turns the listener down for so many ticks, not the sounds: what plays goes on and is there again afterwards. */
    static void quiet(int ticks, float share) {
        quiet = ticks;
        volume(Math.max(0.01f, share));                                  // 0 would stop running sounds for good
    }

    static void tick() {
        if (quiet > 0 && --quiet == 0) volume(1);
    }

    static void loud() {
        if (quiet > 0) volume(1);
        quiet = 0;
    }

    private static void volume(float share) {
        Minecraft mc = Minecraft.getInstance();
        float own = mc.options.getSoundSourceVolume(SoundSource.MASTER);
        if (own > 0) mc.getSoundManager().updateSourceVolume(SoundSource.MASTER, own * share);
    }
}
