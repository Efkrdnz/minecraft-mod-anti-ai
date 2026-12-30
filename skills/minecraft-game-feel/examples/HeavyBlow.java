package example.gamefeel;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * SERVER half of a heavy hit: the wind-up before the cut, the ticks in which the target hangs in the hit, the push afterwards.
 * Only the two fighters wait. The server's own clock and everybody else go on as always.
 *
 * Wire-up:
 *  - set SAY once: it sends your two packets to everyone who sees the attacker, the attacker included;
 *  - an attack that is heavy: HeavyBlow.begin(attacker, level, who -> yourCut(who)) in place of yourCut(attacker);
 *  - yourCut, for every target it has just hurt: HeavyBlow.hit(attacker, target, at, way), the one in front first;
 *  - end of every server tick: HeavyBlow.tick(); server stopping: HeavyBlow.clear().
 */
public final class HeavyBlow {
    /** Ticks from the click to the cut, from the click to the contact in front, and in the hit. HeavyClock uses the same three. */
    public static final int WIND_UP = 6, CONTACT = 8, HOLD = 6;
    private static final double PUSH = 0.95;

    /** Your packets. way = unit vector of the blade's path at the contact. */
    public interface Say {
        void windUp(LivingEntity attacker);

        void hit(LivingEntity attacker, LivingEntity target, Vec3 at, Vec3 way);
    }

    public static Say say;

    private record Waiting(LivingEntity attacker, ServerLevel level, Consumer<LivingEntity> cut, long at) {}

    private record Held(LivingEntity target, long until, double fromX, double fromZ) {}

    private static final List<Waiting> WAITING = new ArrayList<>();
    private static final List<Held> HELD = new ArrayList<>();

    private HeavyBlow() {}

    public static void begin(LivingEntity attacker, ServerLevel level, Consumer<LivingEntity> cut) {
        say.windUp(attacker);
        WAITING.add(new Waiting(attacker, level, cut, level.getGameTime() + WIND_UP));
    }

    /** Right after the damage. It takes back the push that the damage gave and saves it for the release. */
    public static void hit(LivingEntity attacker, LivingEntity target, Vec3 at, Vec3 way) {
        say.hit(attacker, target, at, way);
        HELD.removeIf(h -> h.target == target);
        target.setDeltaMovement(Vec3.ZERO);
        target.hurtMarked = true;
        HELD.add(new Held(target, target.level().getGameTime() + HOLD,
                attacker.getX() - target.getX(), attacker.getZ() - target.getZ()));
    }

    public static void tick() {
        // a cut may start another blow, so go through a copy
        for (Waiting w : new ArrayList<>(WAITING)) {
            boolean gone = !w.attacker.isAlive() || w.attacker.level() != w.level;
            if (!gone && w.level.getGameTime() < w.at) continue;
            WAITING.remove(w);
            if (!gone) w.cut.accept(w.attacker);
        }
        HELD.removeIf(h -> {
            if (!h.target.isAlive()) return true;
            if (h.target.level().getGameTime() < h.until) {
                h.target.setDeltaMovement(0, Math.min(0, h.target.getDeltaMovement().y), 0);
                h.target.hurtMarked = true;                          // or a player who is hit never hears of it
                return false;
            }
            h.target.knockback(PUSH, h.fromX, h.fromZ);              // respects knockback resistance
            h.target.hurtMarked = true;
            return true;
        });
    }

    public static void clear() {
        WAITING.clear();
        HELD.clear();
    }
}
