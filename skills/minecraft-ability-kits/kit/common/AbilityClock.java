package com.example.examplemod.ability;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Client. All running casts on one clock. Everything the loader's files hook up goes through here. */
public final class AbilityClock {
    /** A body that was hit: held, then thrown. Drawn by AbilityPose. */
    static final class Struck {
        final long at;
        final int hold;
        final Vec3 way;
        final double strong;

        Struck(long at, int hold, Vec3 way, double strong) {
            this.at = at;
            this.hold = hold;
            this.way = way;
            this.strong = strong;
        }
    }

    private static final Map<Class<?>, BiFunction<AbilitySettings, AbilityPacket, AbilityView<?>>> VIEWS = new HashMap<>();
    private static final List<AbilityView<?>> RUNNING = new ArrayList<>();
    private static final Map<Integer, Struck> STRUCK = new HashMap<>();
    private static Object level;
    private static long ticks;
    private static float partial;
    private static boolean told;

    private AbilityClock() {
    }

    /** From AbilityKitsClient. */
    @SuppressWarnings("unchecked")
    static <S extends AbilitySettings> void view(Class<S> settings, BiFunction<S, AbilityPacket, AbilityView<?>> maker) {
        VIEWS.put(settings, (BiFunction<AbilitySettings, AbilityPacket, AbilityView<?>>) (BiFunction<?, ?, ?>) maker);
    }

    static float partial() {
        return partial;
    }

    static double time() {
        return ticks + partial;
    }

    static List<AbilityView<?>> running() {
        return RUNNING;
    }

    static Struck struck(Entity e) {
        return STRUCK.get(e.getId());
    }

    /** For other effects of the mod: true while this player is in a cast that holds them. */
    public static boolean isCasting() {
        for (AbilityView<?> v : RUNNING) if (v.mine() && v.walk() < 1) return true;
        return false;
    }

    // ---------------------------------------------------------------- what the server says

    public static void received(AbilityPacket p) {
        sync();
        AbilitySettings s = AbilitySettings.byId(p.settings());
        if (s == null || level == null) return;
        if (p.kind() == AbilityPacket.START) {
            for (AbilityView<?> v : RUNNING) if (v.cast == p.cast()) return;
            Class<?> type = s.getClass();
            while (type != null && !VIEWS.containsKey(type)) type = type.getSuperclass();     // a strength is a nameless subclass
            if (type == null) return;
            AbilityView<?> v = VIEWS.get(type).apply(s, p);
            RUNNING.add(v);
            v.tick();
            told = false;
            return;
        }
        for (AbilityView<?> v : RUNNING) {
            if (v.cast != p.cast()) continue;
            if (p.kind() == AbilityPacket.END) {
                if (v.endedAt < 0) {
                    v.endedAt = Math.max(v.age, p.age());        // a client that hung gets this together with the start: the server knows how far it came
                    v.ended();
                }
            } else {
                if (p.kind() == AbilityPacket.HIT) STRUCK.put(p.n(), new Struck(ticks, (int) p.b().x, p.a(), Math.min(1.6, 0.5 + p.b().y / 16)));
                v.event(p);
            }
        }
    }

    /** Leaving a world or changing the dimension drops everything. */
    private static void sync() {
        Object now = Minecraft.getInstance().level;
        if (now == level) return;
        level = now;
        RUNNING.clear();
        STRUCK.clear();
        AbilitySounds.loud();
    }

    // ---------------------------------------------------------------- the clock

    /** At the start of every frame. */
    public static void frame(float realPartial) {
        if (!Minecraft.getInstance().isPaused()) partial = realPartial;
    }

    /** At the end of every client tick. running: false while /tick freeze holds the world. */
    public static void tick(boolean running) {
        Minecraft mc = Minecraft.getInstance();
        sync();
        AbilityKeys.tick();
        if (mc.level == null || mc.player == null || mc.isPaused() || !running) return;
        ticks++;
        partial = 0;
        for (Iterator<AbilityView<?>> i = RUNNING.iterator(); i.hasNext(); ) {
            AbilityView<?> v = i.next();
            v.age++;
            if (v.over()) {
                i.remove();
                continue;
            }
            v.tick();
            if (v.mine() && v.held && v.wantsKey() && !told && !AbilityKeys.held(v.s)) {
                told = true;
                AbilityLoader.toServer(v.s.id, false);
            }
        }
        STRUCK.values().removeIf(x -> ticks - x.at > x.hold + 16);
        AbilitySounds.tick();
    }

    // ---------------------------------------------------------------- camera, view, walking

    /** Degrees to add: yaw, pitch, roll. Scaled by the Distortion Effects option. */
    public static float[] camera(float yaw, float pitch) {
        float[] add = new float[3];
        for (AbilityView<?> v : RUNNING) v.camera(add, yaw, pitch);
        float scale = Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        for (int i = 0; i < 3; i++) add[i] *= scale;
        return add;
    }

    /** Times the FOV. Scaled by the FOV Effects option. */
    public static double fov() {
        double k = 0;
        for (AbilityView<?> v : RUNNING) k += v.fov();
        return 1 + Math.max(-0.4, Math.min(0.5, k)) * Minecraft.getInstance().options.fovEffectScale().get();
    }

    public static float walk() {
        float least = 1;
        for (AbilityView<?> v : RUNNING) if (v.mine()) least = Math.min(least, v.walk());
        return least;
    }
}
