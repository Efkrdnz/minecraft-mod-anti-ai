package @PACKAGE@.portcheck;

import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

/**
 * What this mod DOES, as lines that can be compared. PortCheck knows the numbers of each item and block, not your abilities, listeners,
 * mixins and timers. Write one line for each of them here, first in the old mod, then the same in the port:
 *
 *     say.accept("jump with the boots", jumpPower);      // a number, a name, true or false
 *
 * A name must be the same in both. A step that throws is reported and the others still run if each has its own try.
 */
public class PortProbe {
    public static void run(ServerLevel level, ServerPlayer player, BlockPos spot, BiConsumer<String, Object> say) throws Exception {
        // Example: how hard does something hit?
        // LivingEntity target = target(level, spot);
        // player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.MY_SWORD.get()));
        // say.accept("my sword on a pig in the rain", wound(target, level.damageSources().playerAttack(player), 6F));
    }

    static LivingEntity target(ServerLevel level, BlockPos spot) {
        LivingEntity pig = EntityType.PIG.create(level);
        pig.setPos(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
        return pig;
    }

    /** The health that a hit takes off. All the mod's damage listeners run. */
    static float wound(LivingEntity target, net.minecraft.world.damagesource.DamageSource source, float amount) {
        float before = target.getHealth();
        target.invulnerableTime = 0;
        target.hurt(source, amount);
        return before - target.getHealth();
    }
}
