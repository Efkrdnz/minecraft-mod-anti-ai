package com.example.examplemod.impact;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** Client. The layers of one hit and the short silence before it. Which sound and how loud: ImpactSettings. */
final class ImpactSounds {
    private static boolean quiet;

    private ImpactSounds() {
    }

    /** Every client plays it by itself, so the layers sit on the very tick of the picture. */
    static void play(ImpactSettings s, String id, Vec3 at, float volume, int seed) {
        volume *= s.volume;
        if (id.isEmpty() || volume <= 0) return;
        float pitch = s.pitch + (((seed ^ id.hashCode() * 31) & 15) / 7.5f - 1) * s.pitchSpread;
        Minecraft.getInstance().level.playLocalSound(at.x, at.y, at.z, SoundEvent.createVariableRangeEvent(ImpactVersion.id(id)), SoundSource.PLAYERS, volume, pitch, false);
    }

    /** Turns the listener down, not the sounds: what plays goes on and is there again afterwards. */
    static void quiet(ImpactSettings s) {
        quiet = true;
        volume(Math.max(0.01f, s.silenceVolume));
    }

    static void loud() {
        if (!quiet) return;
        quiet = false;
        volume(1);
    }

    private static void volume(float share) {
        Minecraft mc = Minecraft.getInstance();
        float own = mc.options.getSoundSourceVolume(SoundSource.MASTER);
        if (own > 0) mc.getSoundManager().updateSourceVolume(SoundSource.MASTER, own * share);
    }
}
