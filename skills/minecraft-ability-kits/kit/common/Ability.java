package com.example.examplemod.ability;

import com.mojang.brigadier.CommandDispatcher;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

/**
 * Start an ability. An item or a key needs no code at all: see "what starts it" at the end of the ability's settings file. From server code:
 *
 * <pre>
 *  Ability.cast(player, BeamSettings.BEAM);                              false: still cooling down, or in another cast
 *  Ability.cast(player, BeamSettings.BEAM, target -&gt; { ... });          and something more for each target it hurts
 * </pre>
 */
public final class Ability {
    /** For mana, levels, a skill tree: return false and nothing happens. Asked on the server before every cast. */
    public static BiPredicate<LivingEntity, AbilitySettings> allowed = (caster, ability) -> true;

    private static final class Held {
        final LivingEntity target;
        long until;
        Vec3 thrown;

        Held(LivingEntity target) {
            this.target = target;
        }

        void stop() {
            Vec3 v = target.getDeltaMovement();
            target.setDeltaMovement(0, Math.min(0, v.y), 0);
            target.hurtMarked = true;
        }
    }

    private static final List<AbilityCast<?>> CASTS = new ArrayList<>();
    private static final List<AbilityCast<?>> NEW = new ArrayList<>();
    private static final List<Held> HELD = new ArrayList<>();
    private static final Map<UUID, Map<AbilitySettings, Long>> COOLDOWNS = new HashMap<>();
    private static final Map<String, AbilitySettings> ON_RIGHT_CLICK = new HashMap<>(), ON_SNEAK = new HashMap<>();
    private static final Map<AbilitySettings, Set<String>> KEY_ITEMS = new HashMap<>();
    static final Map<AbilitySettings, String> KEYS = new HashMap<>();

    private Ability() {
    }

    // ---------------------------------------------------------------- what you call

    public static boolean cast(LivingEntity caster, AbilitySettings ability) {
        return cast(caster, ability, target -> { });
    }

    public static boolean cast(LivingEntity caster, AbilitySettings ability, Consumer<LivingEntity> alsoTo) {
        return begin(caster, ability, alsoTo, false, null);
    }

    /** Ticks until this one can be cast again, 0 = now. */
    public static int cooldown(LivingEntity caster, AbilitySettings ability) {
        Long until = COOLDOWNS.getOrDefault(caster.getUUID(), Map.of()).get(ability);
        long left = until == null ? 0 : until - caster.level().getGameTime();
        return left > ability.cooldown() ? 0 : (int) Math.max(0, left);          // more than the whole: the clock was another world's
    }

    /** True while a cast holds this caster. */
    public static boolean isCasting(LivingEntity caster) {
        for (AbilityCast<?> c : CASTS) if (c.caster == caster && c.busy() && !c.isOver()) return true;
        for (AbilityCast<?> c : NEW) if (c.caster == caster) return true;
        return false;
    }

    /** Lets go of a charge, as if the key was released. */
    public static void letGo(LivingEntity caster) {
        for (AbilityCast<?> c : CASTS) if (c.caster == caster) c.letGo();
        for (AbilityCast<?> c : NEW) if (c.caster == caster) c.letGo();
    }

    /** For a cost: takes experience points, or takes nothing and returns false when there are too few. Free in creative mode. */
    public static boolean payXp(Player player, int points) {
        if (points <= 0 || player.getAbilities().instabuild) return true;
        int level = player.experienceLevel;                              // totalExperience is wrong after enchanting or /xp levels
        double below = level <= 16 ? level * (level + 6.0) : level <= 31 ? (2.5 * level - 40.5) * level + 360 : (4.5 * level - 162.5) * level + 2220;
        if (below + Math.round(player.experienceProgress * player.getXpNeededForNextLevel()) < points) return false;
        player.giveExperiencePoints(-points);
        player.giveExperienceLevels(0);                                  // sends the new bar in every case
        return true;
    }

    /** Breaks off everything this caster has running, for a stun or a silence. */
    public static void stop(LivingEntity caster) {
        for (AbilityCast<?> c : CASTS) if (c.caster == caster) c.end();
    }

    /** Asked before every damage: true while an ability protects this one. */
    static boolean untouchable(LivingEntity e) {
        for (AbilityCast<?> c : CASTS) if (c.caster == e && c.untouchable()) return true;
        return false;
    }

    // ---------------------------------------------------------------- items and keys

    /** From AbilityKits: what stands under "what starts it" in a settings file. */
    static void triggers(Map<String, ? extends AbilitySettings> rightClick, Map<String, ? extends AbilitySettings> sneak, Map<String, ? extends AbilitySettings> keys, Set<String> keyItems) {
        ON_RIGHT_CLICK.putAll(rightClick);
        ON_SNEAK.putAll(sneak);
        keys.forEach((key, ability) -> {
            KEYS.put(ability, key);
            KEY_ITEMS.put(ability, keyItems);
        });
    }

    /** Both sides. True: this item casts something, so the game should do nothing else with the click. */
    static boolean rightClick(Player player, InteractionHand hand) {
        Item item = player.getItemInHand(hand).getItem();
        AbilitySettings ability = player.isShiftKeyDown() ? ON_SNEAK.get(name(item)) : null;
        if (ability == null) ability = ON_RIGHT_CLICK.get(name(item));
        if (ability == null || player.isSpectator()) return false;
        if (!player.level().isClientSide()) begin(player, ability, target -> { }, true, item);
        return true;
    }

    /** Server: a player pressed or let go of an ability key. */
    static void key(ServerPlayer player, int settings, boolean down) {
        if (!down) {
            letGo(player);
            return;
        }
        AbilitySettings ability = AbilitySettings.byId(settings);
        if (ability == null || !KEYS.containsKey(ability) || player.isSpectator() || !player.isAlive()) return;     // a client can send anything
        Set<String> with = KEY_ITEMS.get(ability);
        if (with.isEmpty() || with.contains(name(player.getMainHandItem().getItem()))) begin(player, ability, target -> { }, true, null);
    }

    /** Two abilities on one item: the item then shows no cooldown, or the first would block the second. */
    static boolean holdsTwo(Item item) {
        return ON_SNEAK.containsKey(name(item)) && ON_RIGHT_CLICK.containsKey(name(item));
    }

    private static String name(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    private static boolean begin(LivingEntity caster, AbilitySettings ability, Consumer<LivingEntity> alsoTo, boolean held, Item item) {
        if (!(caster.level() instanceof ServerLevel) || !caster.isAlive() || cooldown(caster, ability) > 0 || isCasting(caster) || !allowed.test(caster, ability)) return false;
        AbilityCast<?> c = ability.cast(caster);
        c.alsoTo = alsoTo;
        c.held = held;
        c.item = item;
        NEW.add(c);
        c.introduce();
        return true;
    }

    /** One ability loads another: it goes off at once, without its own cooldown, and so many times as strong. */
    static void follow(AbilityCast<?> before, AbilitySettings ability, float strength) {
        if (ability.name.isEmpty() || !before.caster.isAlive()) return;
        AbilityCast<?> c = ability.cast(before.caster);
        c.alsoTo = before.alsoTo;
        c.strength = strength;
        NEW.add(c);
        c.introduce();
    }

    // ---------------------------------------------------------------- the server's clock, from AbilityLoader

    /** Start of every server tick: who is held does not move. */
    static void startTick() {
        for (Held h : HELD) if (!h.target.isRemoved()) h.stop();
    }

    /** End of every server tick. */
    static void endTick() {
        CASTS.addAll(NEW);
        NEW.clear();
        for (AbilityCast<?> c : new ArrayList<>(CASTS)) {
            if (c.endsWithCaster() && (!c.caster.isAlive() || c.caster.isRemoved() || c.caster.level() != c.level)) c.end();
            if (c.isOver()) continue;
            if (c.t % 20 == 10) c.introduce();                          // who came near in the meantime
            c.tick();
            c.t++;
        }
        CASTS.removeIf(AbilityCast::isOver);
        HELD.removeIf(h -> {
            if (h.target.isRemoved()) return true;                       // a dying target is held and thrown too
            if (h.target.level().getGameTime() < h.until) {
                h.stop();
                return false;
            }
            double free = 1 - h.target.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE);
            if (h.thrown.lengthSqr() > 0 && free > 0) {
                h.target.setDeltaMovement(h.thrown.scale(free));
                h.target.hurtMarked = true;
            }
            return true;
        });
    }

    static void clear() {
        CASTS.clear();
        NEW.clear();
        HELD.clear();
        COOLDOWNS.clear();
    }

    static void cool(LivingEntity caster, AbilitySettings ability) {
        COOLDOWNS.computeIfAbsent(caster.getUUID(), k -> new HashMap<>()).put(ability, caster.level().getGameTime() + ability.cooldown());
    }

    // ---------------------------------------------------------------- hitting

    /** Not the caster, not a friend, not a pet, not a player where players cannot fight. */
    static boolean canHit(LivingEntity caster, LivingEntity e) {
        if (e == caster || !e.isAlive() || e.isSpectator() || caster.isAlliedTo(e) || e.isAlliedTo(caster) || caster.isPassengerOfSameVehicle(e)) return false;
        if (e instanceof OwnableEntity pet && caster.getUUID().equals(pet.getOwnerUUID())) return false;
        return !(caster instanceof Player p && e instanceof Player q) || p.canHarmPlayer(q);
    }

    static boolean hurt(LivingEntity caster, LivingEntity target, float damage, boolean armor) {
        DamageSource source = !armor ? caster.damageSources().indirectMagic(caster, caster)
                : caster instanceof Player p ? caster.damageSources().playerAttack(p) : caster.damageSources().mobAttack(caster);
        Vec3 before = target.getDeltaMovement();
        target.invulnerableTime = 0;                                     // or every second hit of a ray would be swallowed
        boolean hurt = target.hurt(source, damage);
        target.setDeltaMovement(before);                                 // the push is the ability's, not vanilla's
        return hurt;
    }

    /** The target stands still for so many ticks and is then thrown. */
    static void hold(LivingEntity target, int ticks, Vec3 thrown) {
        Held held = null;
        for (Held h : HELD) if (h.target == target) held = h;
        if (held == null) HELD.add(held = new Held(target));
        held.until = target.level().getGameTime() + ticks;
        held.thrown = thrown;
        held.stop();
    }

    // ---------------------------------------------------------------- /ability NAME

    static void command(CommandDispatcher<CommandSourceStack> dispatcher) {
        if (!AbilityKits.TEST_COMMAND) return;
        var root = Commands.literal("ability").requires(c -> c.hasPermission(2));
        for (AbilitySettings s : AbilitySettings.all()) {
            root.then(Commands.literal(s.name).executes(c -> {
                LivingEntity who = c.getSource().getEntity() instanceof LivingEntity e ? e : c.getSource().getPlayerOrException();
                COOLDOWNS.remove(who.getUUID());
                return cast(who, s) ? 1 : 0;
            }));
        }
        dispatcher.register(root);
    }
}
