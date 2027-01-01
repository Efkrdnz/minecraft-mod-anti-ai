package selftest.driver;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Everything that can be noticed without looking at a picture, since the last reset. */
final class Watch {
    static final Set<String> SOUNDS = new ConcurrentSkipListSet<>(), ENTITIES = new ConcurrentSkipListSet<>(), SCREENS = new ConcurrentSkipListSet<>(),
            EFFECTS_PLAYER = new ConcurrentSkipListSet<>(), EFFECTS_TARGET = new ConcurrentSkipListSet<>(), MOD_PARTICLES = new ConcurrentSkipListSet<>();
    static final List<String> TEXTS = new CopyOnWriteArrayList<>();
    static final Set<String> KEYS_SEEN = new ConcurrentSkipListSet<>();
    static volatile float hurt, playerHurt;
    static int particles, particlesBefore, cooldownTicks;
    static double moved, targetMoved;
    static volatile boolean fire, died;
    private static Vec3 from, targetFrom;
    private static float health = -1, playerHealth = -1;
    private static Field engine;

    private Watch() {
    }

    static void reset() {
        for (Set<String> s : List.of(SOUNDS, ENTITIES, SCREENS, EFFECTS_PLAYER, EFFECTS_TARGET, MOD_PARTICLES)) s.clear();
        TEXTS.clear();
        hurt = playerHurt = 0;
        particles = cooldownTicks = 0;
        particlesBefore = count(false);
        moved = targetMoved = 0;
        from = targetFrom = null;
        fire = died = false;
        health = playerHealth = -1;
    }

    /** Every client tick. */
    static void look(LocalPlayer player) {
        particles = Math.max(particles, count(true) - particlesBefore);
        if (from == null) from = player.position();
        moved = Math.max(moved, player.position().distanceTo(from));
        ItemStack held = player.getMainHandItem();
        if (!held.isEmpty() && player.getCooldowns().isOnCooldown(held.getItem())) cooldownTicks++;
        for (MobEffectInstance e : player.getActiveEffects()) EFFECTS_PLAYER.add(name(e));
        if (Minecraft.getInstance().screen != null) SCREENS.add(Minecraft.getInstance().screen.getClass().getName());
        if (playerHealth > player.getHealth()) playerHurt += playerHealth - player.getHealth();
        playerHealth = player.getHealth();
    }

    /** Every server tick, with the server's own target. */
    static void server(Mob target) {
        if (target == null) return;
        if (targetFrom == null) targetFrom = target.position();
        targetMoved = Math.max(targetMoved, target.position().distanceTo(targetFrom));
        float now = Math.max(0, target.getHealth());
        if (health > now) hurt += health - now;
        health = now;
        if (target.isOnFire()) fire = true;
        if (target.isDeadOrDying()) died = true;
        for (MobEffectInstance e : target.getActiveEffects()) EFFECTS_TARGET.add(name(e));
    }

    static String name(MobEffectInstance e) {
        return e.getDescriptionId().replaceFirst("^effect\\.", "").replaceFirst("\\.", ":");
    }

    /** All particles alive now; the classes that do not come from Minecraft are remembered by name. */
    private static int count(boolean remember) {
        try {
            if (engine == null) {
                for (Field f : ParticleEngine.class.getDeclaredFields()) {
                    if (f.getName().equals("particles")) engine = f;
                }
                if (engine == null) return 0;
                engine.setAccessible(true);
            }
            int n = 0;
            for (Object queue : ((Map<?, ?>) engine.get(Minecraft.getInstance().particleEngine)).values()) {
                Collection<?> all = (Collection<?>) queue;
                n += all.size();
                if (remember) for (Object p : all) if (!p.getClass().getName().startsWith("net.minecraft.")) MOD_PARTICLES.add(p.getClass().getName());
            }
            return n;
        } catch (ReflectiveOperationException | RuntimeException ex) {
            return 0;
        }
    }

    /** One line for the report. Empty when nothing at all was noticed. */
    static String line(boolean withPlayerMove) {
        List<String> s = new ArrayList<>();
        if (hurt > 0) s.add(String.format(java.util.Locale.ROOT, "target lost %.1f health%s", hurt, died ? " and died" : ""));
        if (fire) s.add("target burns");
        if (targetMoved > 0.3) s.add(String.format(java.util.Locale.ROOT, "target moved %.1f", targetMoved));
        if (withPlayerMove && moved > 0.3) s.add(String.format(java.util.Locale.ROOT, "player moved %.1f", moved));
        if (playerHurt > 0) s.add(String.format(java.util.Locale.ROOT, "player lost %.1f health", playerHurt));
        if (!EFFECTS_TARGET.isEmpty()) s.add("target has " + String.join(", ", EFFECTS_TARGET));
        if (!EFFECTS_PLAYER.isEmpty()) s.add("player has " + String.join(", ", EFFECTS_PLAYER));
        if (!ENTITIES.isEmpty()) s.add("entities " + String.join(", ", ENTITIES));
        if (particles > 0) s.add(particles + " particles");
        if (!MOD_PARTICLES.isEmpty()) s.add("own particle classes " + String.join(", ", MOD_PARTICLES.stream().map(c -> c.substring(c.lastIndexOf('.') + 1)).toList()));
        if (!SOUNDS.isEmpty()) s.add("sounds " + String.join(", ", SOUNDS));
        if (!SCREENS.isEmpty()) s.add("screen " + String.join(", ", SCREENS.stream().map(c -> c.substring(c.lastIndexOf('.') + 1)).toList()));
        if (cooldownTicks > 0) s.add("cooldown");
        if (!TEXTS.isEmpty()) s.add("text \"" + String.join("\", \"", TEXTS) + "\"");
        return String.join("; ", s);
    }

    /** Steps, the swing and the like of the player are no sign of the mod. */
    static void sound(String id) {
        if (id.startsWith("minecraft:music") || id.matches("minecraft:(block\\.[a-z_]+\\.(step|fall)|entity\\.(husk|player)\\.(step|hurt|small_fall)|entity\\.player\\.attack\\.[a-z]+)")) return;
        SOUNDS.add(id);
    }
}
