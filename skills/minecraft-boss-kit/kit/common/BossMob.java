package com.example.examplemod.boss;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A boss is a class of its own that extends this one and names its settings:
 *
 * <pre>
 *  public class FrostGiant extends BossMob {
 *      public FrostGiant(EntityType&lt;? extends FrostGiant&gt; type, Level level) {
 *          super(type, level, BossSettings.FROST_GIANT);
 *      }
 *  }
 * </pre>
 *
 * It needs no goals and no attack code. The fight is BossFight, the numbers are BossSettings.
 */
public abstract class BossMob extends BossMobBase {
    private final BossSettings settings;
    private final BossFight fight;

    // the client's copy of what the boss does, for models
    private int shownState = BossFight.WAIT, shownAttack = BossPacket.NONE, shownPhase = 1, shownAge, acts;

    protected BossMob(EntityType<? extends BossMob> type, Level level, BossSettings settings) {
        super(type, level);
        this.settings = settings;
        this.fight = level.isClientSide ? null : new BossFight(this, settings);
        this.xpReward = settings.xp;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(settings.health);
        setHealth(settings.health);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.ARMOR, 0);
    }

    public final BossSettings settings() {
        return settings;
    }

    /** Server only, null on the client. */
    public final BossFight fight() {
        return fight;
    }

    // ---------------------------------------------------------------- for models and renderers, both sides

    /** BossFight.WAIT, INTRO, FIGHT, ATTACK, PHASE, STUN or FALL. */
    public final int state() {
        return fight != null ? fight.state() : shownState;
    }

    /** 1, 2, 3 ... For another texture or a part that is broken off: from the middle of the change on. */
    public final int phase() {
        return fight != null ? fight.phase() : shownState == BossFight.PHASE && shownAge < settings.phaseTicks * 2 / 5 ? shownPhase - 1 : shownPhase;
    }

    /** The attack that runs, or null. */
    public final BossSettings.Attack attack() {
        if (fight != null) return fight.attack();
        return shownState != BossFight.ATTACK ? null : settings.attack(shownAttack);
    }

    /** Client: ticks since the state or the attack began. */
    public final float age(float partialTick) {
        return shownAge + partialTick;
    }

    /** Client: grows with everything it begins, so that the same attack twice is two attacks. */
    public final int acts() {
        return acts;
    }

    final void show(BossPacket p) {
        shownState = p.state();
        shownAttack = p.attack();
        shownPhase = p.phase();
        shownAge = p.age();
        acts++;
    }

    // ---------------------------------------------------------------- hooks

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) return;
        shownAge++;
        hurtTime = Math.min(hurtTime, 4);                               // red only for a moment: one must be able to read what it does
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        fight.tick();
    }

    @Override
    public void setHealth(float health) {
        super.setHealth(fight == null ? health : fight.gate(health));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isDeadOrDying()) return false;
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            fight.killing(true);
            boolean hurt = super.hurt(source, amount);
            fight.killing(false);
            return hurt;
        }
        float share = fight.takes(source);
        return share > 0 && super.hurt(source, amount * share);
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide) fight.fall(source);                  // the loot comes with end()
    }

    @Override
    protected void tickDeath() {
        if (!level().isClientSide) fight.tickFall();
    }

    /** After the last pose: loot, experience, statistics, gone. */
    final void end(DamageSource source, Player killer) {
        if (killer != null) {
            lastHurtByPlayer = killer;
            lastHurtByPlayerTime = 100;
        }
        super.die(source);
        level().broadcastEntityEvent(this, (byte) 60);
        remove(RemovalReason.KILLED);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (fight != null && reason.shouldDestroy()) fight.removed();
        super.remove(reason);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        fight.seen(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        fight.unseen(player);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        fight.save(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (fight != null) fight.load(tag);
    }

    // ---------------------------------------------------------------- what vanilla mobs do and a boss does not

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                BossMob.this.yBodyRot = getYRot();                      // the body shows where the attack goes, it does not lag behind the head
            }
        };
    }

    /** Arms and weapons stand out of the hit box: do not stop drawing while they are in the picture. */
    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(3);
    }

    @Override
    public void checkDespawn() {
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void knockback(double strength, double x, double z) {
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 slowdown) {
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean startRiding(Entity vehicle, boolean force) {
        return false;                                                   // no boats
    }

    // ---------------------------------------------------------------- its voice

    @Override
    protected SoundEvent getAmbientSound() {
        return settings == null || settings.soundIdle.isEmpty() || state() == BossFight.WAIT || state() == BossFight.FALL ? null : BossVersion.sound(settings.soundIdle);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return settings.soundHurt.isEmpty() ? null : BossVersion.sound(settings.soundHurt);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return null;                                                    // BossSettings.soundFall, at the last blow
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        if (!settings.soundStep.isEmpty()) playSound(BossVersion.sound(settings.soundStep), 0.6f * settings.volume, settings.pitch);
    }

    @Override
    public float getVoicePitch() {
        return settings.pitch * (0.92f + random.nextFloat() * 0.16f);
    }

    @Override
    protected float getSoundVolume() {
        return 1.4f * settings.volume;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }
}
