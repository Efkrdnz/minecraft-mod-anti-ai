package com.example.examplemod.vfx;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Server side. Decides that an effect exists, where, and who is told. It never draws and
 * nothing here may decide damage: gameplay runs without asking whether an effect was seen.
 * Server thread only.
 */
public final class ServerVfx {
    private static final int CHECK_EVERY = 5;       // ticks between looks for players who came into range

    /** A long effect that late players must hear about too. */
    private static final class Live {
        final VfxStart start;
        final ServerLevel level;                    // for placed effects
        final Entity owner;                         // or null
        final Set<UUID> told = new HashSet<>();

        Live(VfxStart start, ServerLevel level, Entity owner) {
            this.start = start;
            this.level = level;
            this.owner = owner;
        }

        ServerLevel levelNow() {
            return owner != null ? (ServerLevel) owner.level() : level;
        }

        Vec3 posNow() {
            return owner != null ? owner.position() : start.pos();
        }

        boolean over(long time) {
            return owner != null && owner.isRemoved()
                    || start.kind().life >= 0 && time - start.startTick() >= start.kind().life;
        }
    }

    private static final List<Live> LIVE = new ArrayList<>();
    private static int nextKey = 1;

    private ServerVfx() {
    }

    /** An effect at a place. Returns the key for {@link #stop}. */
    public static int play(ServerLevel level, VfxKind kind, Vec3 pos, float yaw, float pitch) {
        return begin(level, kind, null, pos, yaw, pitch);
    }

    /** An effect that follows an entity. It ends by itself when the entity is gone. */
    public static int attach(Entity owner, VfxKind kind) {
        return begin((ServerLevel) owner.level(), kind, owner, owner.position(), owner.getYRot(), owner.getXRot());
    }

    private static int begin(ServerLevel level, VfxKind kind, Entity owner, Vec3 pos, float yaw, float pitch) {
        int key = nextKey++;
        VfxStart start = new VfxStart(key, kind, level.getGameTime(), level.getRandom().nextInt(),
                owner == null ? -1 : owner.getId(), pos, yaw, pitch);
        Live live = new Live(start, level, owner);
        tellNearby(live);
        if (kind.seek) LIVE.add(live);              // short hits: sent once, then forgotten
        return key;
    }

    /** Only effects with {@code seek} can be stopped. The others are over before it would matter. */
    public static void stop(int key, boolean fade) {
        for (Iterator<Live> it = LIVE.iterator(); it.hasNext(); ) {
            Live live = it.next();
            if (live.start.key() != key) continue;
            it.remove();
            VfxStop stop = new VfxStop(key, fade);
            for (ServerPlayer player : live.levelNow().players()) {
                if (live.told.contains(player.getUUID())) VfxNet.toPlayer(player, stop);
            }
            return;
        }
    }

    /** End of every server tick. */
    public static void tick(long gameTime) {
        LIVE.removeIf(live -> live.over(gameTime)); // clients end it by the same rules, no packet needed
        if (gameTime % CHECK_EVERY == 0) LIVE.forEach(ServerVfx::tellNearby);
    }

    /**
     * Someone joined, respawned or changed dimension: their client has dropped every effect.
     * They are told again by the next check, when their client surely has the level.
     */
    public static void forget(ServerPlayer player) {
        for (Live live : LIVE) live.told.remove(player.getUUID());
    }

    /** The player's client lost sight of this entity, and with it the effects on it. */
    public static void forget(ServerPlayer player, Entity owner) {
        for (Live live : LIVE) {
            if (live.owner == owner) live.told.remove(player.getUUID());
        }
    }

    /** Server stopped. The next world in the same game session must start clean. */
    public static void clear() {
        LIVE.clear();
    }

    private static void tellNearby(Live live) {
        Vec3 pos = live.posNow();
        double range = live.start.kind().range;
        for (ServerPlayer player : live.levelNow().players()) {
            double d = player.distanceToSqr(pos);
            if (d <= range * range) {
                if (live.told.add(player.getUUID())) VfxNet.toPlayer(player, live.start.at(pos));
            }
        }
    }
}
