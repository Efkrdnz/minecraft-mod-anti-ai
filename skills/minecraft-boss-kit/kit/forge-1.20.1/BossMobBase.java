package com.example.examplemod.boss;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** What Minecraft 1.20.1 writes in its own way, for BossMob. */
abstract class BossMobBase extends Monster {
    protected BossMobBase(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setMaxUpStep(1.1f);
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }
}
