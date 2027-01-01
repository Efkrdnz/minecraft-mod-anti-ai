package com.example.examplemod.boss;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** A small mob that a boss calls: runs to the players and hits them. Numbers: its Helper in BossSettings. As a Monster the boss's own attacks leave it alone. */
public class BossHelper extends Monster {
    private final BossSettings.Helper settings;

    public BossHelper(EntityType<? extends BossHelper> type, Level level, BossSettings.Helper settings) {
        super(type, level);
        this.settings = settings;
        this.xpReward = 1;
    }

    public static AttributeSupplier.Builder createAttributes(BossSettings.Helper s) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, s.health).add(Attributes.ATTACK_DAMAGE, s.damage).add(Attributes.ARMOR, s.armor)
                .add(Attributes.MOVEMENT_SPEED, s.speed).add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1, false));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    private static SoundEvent sound(String id) {
        return id.isEmpty() ? null : BossVersion.sound(id);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return sound(settings.soundIdle);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return sound(settings.soundHurt);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return sound(settings.soundFall);
    }

    @Override
    public float getVoicePitch() {
        return settings.pitch * (0.92F + random.nextFloat() * 0.16F);
    }
}
