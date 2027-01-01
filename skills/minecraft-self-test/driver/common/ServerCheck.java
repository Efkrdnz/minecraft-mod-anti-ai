package selftest.driver;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** On a dedicated server, where no client class exists: starts, then uses everything once with a made-up player, and stops. */
public final class ServerCheck {
    private static final Deque<Runnable> JOBS = new ArrayDeque<>();
    private static int wait = 40;
    private static boolean started;

    private ServerCheck() {
    }

    public static void started(MinecraftServer server) {
        if (!Out.ON || !server.isDedicatedServer()) return;
        started = true;
        Out.patience = 90;
        Out.watchdog();
        Out.begin("server");
        Out.event("server_started");
        ServerLevel level = server.overworld();
        ServerPlayer player = ServerVer.fake(level);
        BlockPos ground = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, new BlockPos(0, 0, 0));
        player.moveTo(0.5, ground.getY(), 0.5, 0, 0);
        Set<String> begun = Out.begun();
        for (Item item : ours(BuiltInRegistries.ITEM)) {
            if (item instanceof BlockItem) continue;
            job(begun, "server/item:" + BuiltInRegistries.ITEM.getKey(item), () -> {
                Entity husk = summon(level, EntityType.HUSK, ground.south(2));
                ItemStack stack = new ItemStack(item);
                player.setItemInHand(InteractionHand.MAIN_HAND, stack);
                attempt("use", () -> stack.use(level, player, InteractionHand.MAIN_HAND));
                attempt("useOn", () -> stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(ground.below()), Direction.UP, ground.below(), false))));
                attempt("releaseUsing", () -> stack.releaseUsing(level, player, 0));
                attempt("attack", () -> player.attack(husk));
                attempt("inventoryTick", () -> stack.inventoryTick(level, player, 0, true));
                player.stopUsingItem();
                player.getCooldowns().removeCooldown(item);
                husk.discard();
            });
        }
        for (Block block : ours(BuiltInRegistries.BLOCK)) {
            job(begun, "server/block:" + BuiltInRegistries.BLOCK.getKey(block), () -> {
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                attempt("placing", () -> level.setBlock(ground, block.defaultBlockState(), 3));
                attempt("right click", () -> ServerVer.useBlock(level.getBlockState(ground), level, player, new BlockHitResult(Vec3.atCenterOf(ground), Direction.UP, ground, false)));
                attempt("breaking", () -> level.destroyBlock(ground, true, player));
            });
        }
        for (EntityType<?> type : ours(BuiltInRegistries.ENTITY_TYPE)) {
            job(begun, "server/entity:" + BuiltInRegistries.ENTITY_TYPE.getKey(type), () -> attempt("summoning", () -> {
                Entity e = summon(level, type, ground.south(3));
                if (e instanceof LivingEntity living) living.hurt(level.damageSources().magic(), 1);
            }));
        }
        JOBS.add(() -> {
            Out.begin("server/last");
            Out.event("finished");
            server.halt(false);
        });
    }

    private static <T> java.util.List<T> ours(net.minecraft.core.Registry<T> registry) {
        java.util.List<T> all = new java.util.ArrayList<>();
        for (T t : registry) if (registry.getKey(t).getNamespace().equals(Out.MOD)) all.add(t);
        return all;
    }

    private static void job(Set<String> begun, String name, Runnable work) {
        if (begun.contains(name)) return;
        JOBS.add(() -> {
            Out.begin(name);
            try {
                work.run();
            } catch (Throwable ex) {
                Out.thrown("this", ex);
            }
        });
    }

    private interface Risky {
        void run() throws Throwable;
    }

    private static void attempt(String what, Risky work) {
        try {
            work.run();
        } catch (Throwable ex) {
            Out.thrown(what, ex);
        }
    }

    private static Entity summon(ServerLevel level, EntityType<?> type, BlockPos at) {
        Entity e = type.create(level);
        e.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180, 0);
        level.addFreshEntity(e);
        return e;
    }

    /** One thing, then a second of ordinary ticks, in which its entities and effects run. */
    public static void tick() {
        if (!started || JOBS.isEmpty()) return;
        Out.lastSign = System.nanoTime();
        if (wait-- > 0) return;
        wait = 20;
        JOBS.remove().run();
    }
}
