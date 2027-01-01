package com.example.examplemod.boss;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The blocks one boss has put into the world: its wall and its pillars. Only air and what a player could build into (grass, snow layers) is ever
 * replaced. What stood there is written down in the save of the world before the block is set, so it comes back after a win, a reset, a crash or a /kill.
 */
final class BossArena {
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    /** All arenas of one dimension. BossVersion saves it. */
    static final class Store {
        final Map<UUID, BossArena> arenas = new HashMap<>();
        Runnable dirty = () -> {
        };

        void tick(ServerLevel level) {
            if (!arenas.isEmpty() && arenas.values().removeIf(a -> a.tick(level, this))) dirty.run();
        }

        /** Is this one of our blocks? They cannot be broken, pushed or blown up: they would drop, and the hole would stay. */
        boolean owns(BlockPos pos) {
            for (BossArena a : arenas.values()) if (a.blocks.containsKey(pos)) return true;
            return false;
        }

        CompoundTag save(CompoundTag tag) {
            ListTag list = new ListTag();
            for (BossArena a : arenas.values()) list.add(a.save());
            tag.put("arenas", list);
            return tag;
        }

        static Store load(CompoundTag tag) {
            Store store = new Store();
            ListTag list = tag.getList("arenas", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                BossArena a = new BossArena(list.getCompound(i));
                store.arenas.put(a.boss, a);
            }
            return store;
        }
    }

    /** under: what lies below the lowest block of a column. Grass, a path or a field turn to dirt in the dark, so that is put right as well. Else null. */
    private record Placed(BlockState was, BlockState is, boolean pillar, BlockState under) {
    }

    private record Plan(BlockPos pos, BlockState state, boolean pillar, int at) {
    }

    final UUID boss;
    private final BlockPos home;
    private final Map<BlockPos, Placed> blocks = new LinkedHashMap<>();
    private final Queue<Plan> rising = new ArrayDeque<>();
    private int age, missing;
    private boolean leaving;

    BossArena(UUID boss, BlockPos home) {
        this.boss = boss;
        this.home = home;
    }

    // ---------------------------------------------------------------- called by BossFight

    static Store store(ServerLevel level) {
        return BossVersion.store(level);
    }

    boolean walled() {
        for (Placed p : blocks.values()) if (!p.pillar) return true;
        return false;
    }

    /** Wall and pillars come up out of the ground, one after the other, starting at a random place. */
    void raise(ServerLevel level, BossSettings s, Vec3 middle, RandomSource random) {
        List<Plan> all = new ArrayList<>();
        double start = random.nextDouble() * Math.PI * 2;
        BlockState wall = state(s.wall), pillar = state(s.pillar);
        if (wall != null) {
            int reach = (int) Math.ceil(s.arenaRadius) + 2, cx = home.getX(), cz = home.getZ();
            for (int x = cx - reach; x <= cx + reach; x++) {
                for (int z = cz - reach; z <= cz + reach; z++) {
                    if (!onRing(x, z, middle, s.arenaRadius)) continue;
                    double angle = Math.floorMod((int) Math.toDegrees(Math.atan2(z + 0.5 - middle.z, x + 0.5 - middle.x) - start), 360) / 360.0;
                    int uneven = BossPaint.hash(x >> 1, z >> 1, (int) boss.getLeastSignificantBits()) >>> 8 & 7;       // two or three wide steps
                    column(level, all, x, z, middle.y, s.wallHeight + (uneven < 2 ? 1 : uneven > 5 ? -1 : 0), wall, false, (int) (angle * s.introTicks * 0.7));
                }
            }
        }
        if (pillar != null) {
            for (int i = 0; i < s.pillars; i++) {
                double angle = start + Math.PI * 2 * (i + random.nextDouble() * 0.45) / Math.max(1, s.pillars), far = s.arenaRadius * (0.5 + random.nextDouble() * 0.14);
                int x = (int) Math.floor(middle.x + Math.cos(angle) * far), z = (int) Math.floor(middle.z + Math.sin(angle) * far);
                for (int k = 0; k < 4; k++) {
                    column(level, all, x + k % 2, z + k / 2, middle.y, s.pillarHeight - (k == i % 4 ? 1 : 0), pillar, true, (int) (s.introTicks * 0.5) + i * 4);
                }
            }
        }
        all.sort((a, b) -> Integer.compare(a.at, b.at));
        rising.clear();
        rising.addAll(all);
        leaving = false;                                    // the last fight may not have been tidied up yet: what stands there stays written down
        age = 0;
    }

    /** The pillar at this place falls apart. */
    void breakPillar(ServerLevel level, BlockPos hit) {
        List<BlockPos> gone = new ArrayList<>();
        blocks.forEach((pos, p) -> {
            if (p.pillar && Math.abs(pos.getX() - hit.getX()) <= 2 && Math.abs(pos.getZ() - hit.getZ()) <= 2) gone.add(pos);
        });
        for (BlockPos pos : gone) putBack(level, pos, true);
        store(level).dirty.run();
    }

    boolean isPillar(BlockPos pos) {
        Placed p = blocks.get(pos);
        return p != null && p.pillar;
    }

    /** Everything goes back, some blocks per tick, also when the boss is long gone. */
    void leave() {
        leaving = true;
        rising.clear();
    }

    // ----------------------------------------------------------------

    private boolean tick(ServerLevel level, Store store) {
        age++;
        if (!leaving) {
            while (!rising.isEmpty() && rising.peek().at <= age) set(level, rising.poll(), store);
            // the boss was lost, by a crash or a tool that removes mobs: do not leave its walls behind
            missing = level.isPositionEntityTicking(home) && level.getEntity(boss) == null ? missing + 1 : 0;
            if (missing > 200) leave();
            return false;
        }
        int left = 30;
        List<BlockPos> order = new ArrayList<>(blocks.keySet());
        for (int i = order.size() - 1; i >= 0 && left > 0; i--) {
            if (!level.isLoaded(order.get(i))) continue;                // later, when somebody comes by
            putBack(level, order.get(i), left % 5 == 0);
            left--;
        }
        if (left < 30) store.dirty.run();
        return blocks.isEmpty();
    }

    private void set(ServerLevel level, Plan p, Store store) {
        if (!level.isLoaded(p.pos) || blocks.containsKey(p.pos)) return;
        BlockState was = level.getBlockState(p.pos);
        if (!was.canBeReplaced() || !was.getFluidState().isEmpty() || was.hasBlockEntity()) return;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(p.pos))) {        // nobody is walled in
            Vec3 in = new Vec3(home.getX() + 0.5 - e.getX(), 0, home.getZ() + 0.5 - e.getZ()).normalize();
            if (!p.pillar) e.teleportTo(e.getX() + in.x * 1.6, e.getY(), e.getZ() + in.z * 1.6);
            else return;
        }
        BlockState under = level.getBlockState(p.pos.below());
        boolean soil = under.is(BlockTags.DIRT) || under.is(Blocks.FARMLAND) || under.is(Blocks.DIRT_PATH);
        blocks.put(p.pos, new Placed(was, p.state, p.pillar, soil && !under.is(Blocks.DIRT) && !blocks.containsKey(p.pos.below()) ? under : null));
        store.dirty.run();
        level.setBlock(p.pos, p.state, FLAGS);
        if ((p.pos.getX() + p.pos.getY() * 3 + p.pos.getZ()) % 5 != 0) return;
        BlockPos before = p.pos.offset(Integer.signum(home.getX() - p.pos.getX()), 0, Integer.signum(home.getZ() - p.pos.getZ()));     // inside the block it would be black
        if (level.getBlockState(before).isAir()) level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, before, Block.getId(p.state));
    }

    private void putBack(ServerLevel level, BlockPos pos, boolean shown) {
        Placed p = blocks.remove(pos);
        if (p != null && p.under != null && level.getBlockState(pos.below()).is(Blocks.DIRT)) level.setBlock(pos.below(), p.under, FLAGS);
        if (p == null || !level.getBlockState(pos).is(p.is.getBlock())) return;           // somebody has built something else there
        if (shown) level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(p.is));
        level.setBlock(pos, p.was, FLAGS);
    }

    private static void column(ServerLevel level, List<Plan> all, int x, int z, double y, int height, BlockState state, boolean pillar, int at) {
        double top = BossGround.top(level, x, z, y, 3, 5);
        if (Double.isNaN(top)) return;                                  // a cliff or a wall stands there already
        int from = (int) Math.ceil(top - 0.13);                         // a snow layer is replaced, a slab is built upon
        for (int i = 0; i < height; i++) all.add(new Plan(new BlockPos(x, from + i, z), state, pillar, at + i * 2));
    }

    /** Outside the circle and touching it, also over a corner: nothing slips through. */
    private static boolean onRing(int x, int z, Vec3 middle, double radius) {
        if (inside(x, z, middle, radius)) return false;
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) if (inside(x + i, z + k, middle, radius)) return true;
        return false;
    }

    private static boolean inside(int x, int z, Vec3 middle, double radius) {
        double dx = x + 0.5 - middle.x, dz = z + 0.5 - middle.z;
        return dx * dx + dz * dz <= (radius + 0.3) * (radius + 0.3);
    }

    /** "minecraft:packed_ice" or "minecraft:pointed_dripstone[vertical_direction=down]". Null for "" and for what does not exist. */
    static BlockState state(String text) {
        if (text.isEmpty()) return null;
        try {
            BlockState state = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), text, false).blockState();
            if (state.getBlock() instanceof FallingBlock) LogUtils.getLogger().warn("Boss kit: {} falls down, take another block", text);
            return state;
        } catch (CommandSyntaxException ex) {
            LogUtils.getLogger().error("Boss kit: there is no block {}", text);
            return null;
        }
    }

    // ---------------------------------------------------------------- saving

    private BossArena(CompoundTag tag) {
        boss = tag.getUUID("boss");
        home = BlockPos.of(tag.getLong("home"));
        leaving = tag.getBoolean("leaving");
        List<BlockState> states = new ArrayList<>();
        ListTag list = tag.getList("states", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) states.add(NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), list.getCompound(i)));
        long[] at = tag.getLongArray("at");
        int[] was = tag.getIntArray("was"), is = tag.getIntArray("is"), under = tag.getIntArray("under");
        byte[] pillar = tag.getByteArray("pillar");
        for (int i = 0; i < at.length; i++) blocks.put(BlockPos.of(at[i]), new Placed(states.get(was[i]), states.get(is[i]), pillar[i] == 1, under[i] < 0 ? null : states.get(under[i])));
    }

    private CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("boss", boss);
        tag.putLong("home", home.asLong());
        tag.putBoolean("leaving", leaving);
        List<BlockState> states = new ArrayList<>();
        long[] at = new long[blocks.size()];
        int[] was = new int[at.length], is = new int[at.length], under = new int[at.length];
        byte[] pillar = new byte[at.length];
        int i = 0;
        for (Map.Entry<BlockPos, Placed> e : blocks.entrySet()) {
            at[i] = e.getKey().asLong();
            was[i] = index(states, e.getValue().was);
            is[i] = index(states, e.getValue().is);
            under[i] = e.getValue().under == null ? -1 : index(states, e.getValue().under);
            pillar[i++] = (byte) (e.getValue().pillar ? 1 : 0);
        }
        ListTag list = new ListTag();
        for (BlockState s : states) list.add(NbtUtils.writeBlockState(s));
        tag.put("states", list);
        tag.putLongArray("at", at);
        tag.putIntArray("was", was);
        tag.putIntArray("is", is);
        tag.putIntArray("under", under);
        tag.putByteArray("pillar", pillar);
        return tag;
    }

    private static int index(List<BlockState> states, BlockState s) {
        int i = states.indexOf(s);
        if (i >= 0) return i;
        states.add(s);
        return states.size() - 1;
    }
}
