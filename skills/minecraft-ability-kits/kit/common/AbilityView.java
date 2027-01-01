package com.example.examplemod.ability;

import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Client. The picture of one cast: what it draws, how it moves the camera, the hand and the bodies, what is heard. One subclass per ability. */
abstract class AbilityView<S extends AbilitySettings> {
    final S s;
    final int cast, casterId, seed;
    /** Whole ticks since the cast began. Pictures go by this one, only places use the partial tick. */
    int age;
    /** The age at which the server ended it, or -1. */
    int endedAt = -1;
    /** A key or button is held for it. */
    final boolean held;
    /** 1, or what a charge that loaded this ability made of it. */
    final float strength;

    AbilityView(S s, AbilityPacket start) {
        this.s = s;
        cast = start.cast();
        casterId = start.caster();
        seed = start.seed();
        age = start.age();
        held = start.n() == 1;
        strength = (float) start.b().x;
    }

    // ---------------------------------------------------------------- what a subclass fills in

    /** Once per tick, after age went up. Sounds, chips, numbers that change slowly. */
    abstract void tick();

    /** World quads, once per frame. */
    abstract void draw(AbilityDraw d);

    /** True when nothing of it is left on the screen. */
    abstract boolean over();

    void event(AbilityPacket p) {
    }

    void ended() {
    }

    /** Adds degrees: yaw, pitch, roll. */
    void camera(float[] add, float yaw, float pitch) {
    }

    /** Added to 1 and multiplied on the field of view: -0.1 = 10 percent narrower. */
    double fov() {
        return 0;
    }

    /** Share of the walking speed that is left. */
    float walk() {
        return 1;
    }

    /** What happens to the finished picture, or null. */
    AbilityScreen.Shot shot() {
        return null;
    }

    /** The hand in the first person: right, up, ahead in blocks, then degrees around x, y, z. Null = as the game holds it. */
    double[] hand(double time) {
        return null;
    }

    /** The caster's body: degrees forward, degrees to the right, blocks ahead, height as a share. Null = as it is. */
    double[] stance(double time) {
        return null;
    }

    HumanoidModel.ArmPose arms(double time) {
        return null;
    }

    /** A living thing has just been drawn, and its model still stands like it. shape: its corners, relative to the feet. */
    void drawn(LivingEntity e, ResourceLocation skin, Supplier<float[]> shape) {
    }

    /** True while letting go of the key means something. */
    boolean wantsKey() {
        return false;
    }

    // ---------------------------------------------------------------- helpers

    final double time() {
        return age + AbilityClock.partial();
    }

    final LivingEntity caster() {
        return mc().level != null && mc().level.getEntity(casterId) instanceof LivingEntity e ? e : null;
    }

    final boolean mine() {
        return mc().player != null && mc().player.getId() == casterId;
    }

    /** The caster looks at it through their own eyes. */
    final boolean ownEyes() {
        return mine() && mc().options.getCameraType().isFirstPerson() && mc().getCameraEntity() == mc().player;
    }

    static Minecraft mc() {
        return Minecraft.getInstance();
    }

    /** 0 to 1, the same number on every client. */
    final float random(int n, int salt) {
        int h = n * 0x9E3779B1 + (seed + salt * 977) * 0x85EBCA6B;
        h ^= h >>> 16;
        h *= 0x85EBCA6B;
        h ^= h >>> 13;
        h *= 0xC2B2AE35;
        h ^= h >>> 16;
        return (h >>> 8) / 16777216f;
    }

    static double clamp(double x) {
        return Math.max(0, Math.min(1, x));
    }

    /** Fast, then slower and slower. */
    static double settle(double x, double power) {
        return 1 - Math.pow(1 - clamp(x), power);
    }

    /** The value of this tick, and on the way to the next one. 0 before and after the list. */
    static double steps(float[] list, double x) {
        if (x < 0 || x >= list.length) return 0;
        int i = (int) x;
        double next = i + 1 < list.length ? list[i + 1] : 0;
        return list[i] + (next - list[i]) * (x - i);
    }

    static float held(float[] list, double x) {
        return x < 0 || x >= list.length ? 0 : list[(int) x];
    }

    /** Pieces of the block under or at a place. way: where most of them fly, its length is the speed. */
    final void chips(Vec3 at, Vec3 way, int count, double spread, double up) {
        var level = mc().level;
        BlockState block = level.getBlockState(BlockPos.containing(at));
        for (int i = 1; block.isAir() && i < 4; i++) block = level.getBlockState(BlockPos.containing(at.x, at.y - i, at.z));
        if (block.isAir()) return;
        piece(new BlockParticleOption(ParticleTypes.BLOCK, block), at, way, count, spread, up);
    }

    /** Asked of the engine directly, because BLOCK particles ignore the speed that addParticle passes on. */
    final void piece(ParticleOptions what, Vec3 at, Vec3 way, int count, double spread, double up) {
        var r = mc().level.getRandom();
        for (int i = 0; i < count; i++) {
            var p = mc().particleEngine.createParticle(what, at.x + (r.nextDouble() - 0.5) * spread, at.y + (r.nextDouble() - 0.3) * spread * 0.6,
                    at.z + (r.nextDouble() - 0.5) * spread, 0, 0, 0);
            if (p == null) continue;                                     // the game's Particles option
            double strong = 0.15 + 1.1 * r.nextDouble() * r.nextDouble();     // a few fly far, most drop near
            p.setParticleSpeed(way.x * strong + (r.nextDouble() - 0.5) * 0.16, way.y * strong + up * (0.4 + r.nextDouble()), way.z * strong + (r.nextDouble() - 0.5) * 0.16);
        }
    }

    static Vec3 of(Entity e, float partial) {
        return e.getPosition(partial);
    }
}
