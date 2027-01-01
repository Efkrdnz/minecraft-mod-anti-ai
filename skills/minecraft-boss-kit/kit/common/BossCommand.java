package com.example.examplemod.boss;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

/** For tuning, operators only: /boss attack slam, /boss phase 2, /boss stun, /boss calm, /boss angry, /boss reset. It means the nearest boss. */
final class BossCommand {
    private BossCommand() {
    }

    static void register(CommandDispatcher<CommandSourceStack> to) {
        if (!BossSettings.TEST_COMMAND) return;
        to.register(Commands.literal("boss").requires(who -> who.hasPermission(2))
                .then(Commands.literal("attack").then(Commands.argument("name", StringArgumentType.word())
                        .suggests((c, b) -> {
                            BossMob boss = nearest(c);
                            return boss == null ? b.buildFuture() : SharedSuggestionProvider.suggest(boss.settings().attacks.keySet(), b);
                        })
                        .executes(c -> with(c, boss -> {
                            BossSettings.Attack a = boss.settings().attacks.get(StringArgumentType.getString(c, "name"));
                            if (a != null) boss.fight().start(a);
                        }))))
                .then(Commands.literal("phase").then(Commands.argument("number", IntegerArgumentType.integer(1))
                        .executes(c -> with(c, boss -> boss.fight().jumpToPhase(IntegerArgumentType.getInteger(c, "number"))))))
                .then(Commands.literal("stun").executes(c -> with(c, boss -> boss.fight().stun(true))))
                .then(Commands.literal("calm").executes(c -> with(c, boss -> boss.fight().calm(true))))
                .then(Commands.literal("angry").executes(c -> with(c, boss -> boss.fight().calm(false))))
                .then(Commands.literal("reset").executes(c -> with(c, boss -> boss.fight().reset()))));
    }

    private static int with(CommandContext<CommandSourceStack> c, Consumer<BossMob> what) {
        BossMob boss = nearest(c);
        if (boss == null) {
            c.getSource().sendFailure(Component.literal("No boss within 64 blocks"));
            return 0;
        }
        what.accept(boss);
        return 1;
    }

    private static BossMob nearest(CommandContext<CommandSourceStack> c) {
        BossMob best = null;
        for (BossMob b : c.getSource().getLevel().getEntitiesOfClass(BossMob.class, AABB.ofSize(c.getSource().getPosition(), 128, 128, 128))) {
            if (best == null || b.distanceToSqr(c.getSource().getPosition()) < best.distanceToSqr(c.getSource().getPosition())) best = b;
        }
        return best;
    }
}
