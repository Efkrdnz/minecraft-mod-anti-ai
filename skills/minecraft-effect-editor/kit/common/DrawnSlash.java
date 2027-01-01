package com.example.examplemod.editor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Server side of drawn slashes: who may save one, when one starts, and whom its edge hurts on which tick. Server thread only.
 *
 * For a mob or an ability of your own: {@code DrawnSlash.swing(entity, damage)} cuts with the slash of the item in its main hand.
 */
public final class DrawnSlash {
    private static final float HEIGHT = 0.55f;                           // of the attacker: the ring runs below the eyes

    private record Swing(LivingEntity attacker, ServerLevel level, SlashDrawing drawing, SlashRing.Plane plane, float damage, long began, Set<Integer> done) {
    }

    private static final List<Swing> LIVE = new ArrayList<>();
    private static final Map<UUID, Long> SWUNG = new HashMap<>(), SAVED = new HashMap<>();

    private DrawnSlash() {
    }

    // ---------------------------------------------------------------- what a client asks for

    public static void asked(ServerPlayer player, SlashAsk ask) {
        if (!EditorSetup.SLASH || !player.isAlive() || player.isSpectator()) return;
        long now = player.serverLevel().getGameTime();
        if (ask.save()) {
            if (!late(SAVED, player, now, 10)) return;
            save(player, ask.drawing());
        } else if (late(SWUNG, player, now, Math.max(2, SlashSettings.gapTicks))) {
            // Before the vanilla hit of the same click, so the charge of the weapon is still what it was at the click
            float charge = player.getAttackStrengthScale(0.5f);
            swing(player, charge > 0.85f && SlashSettings.hurtsOthers ? (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * SlashSettings.othersDamage : 0);
        }
    }

    private static boolean late(Map<UUID, Long> last, Player player, long now, int gap) {
        Long then = last.get(player.getUUID());
        if (then != null && now >= then && now - then < gap) return false;
        last.put(player.getUUID(), now);
        return true;
    }

    private static void save(ServerPlayer player, byte[] bytes) {
        ItemStack stack = player.getMainHandItem();
        if (!SlashItems.mayHold(stack) || !SlashSettings.playersMayDraw && !player.hasPermissions(2)) {
            player.displayClientMessage(Component.translatable("editor.examplemod.slash.not_here"), true);
            return;
        }
        SlashDrawing d = SlashDrawing.of(bytes);
        if (bytes.length > 0 && d == null) return;                       // not made by our screen
        if (d != null) {                                                 // reach and arc are power, so the limits hold here and not on the screen
            d.size = Math.min(d.size, Math.max(SlashDrawing.SIZE[0], SlashSettings.mostReach));
            d.span = Math.min(d.span, Math.max(SlashDrawing.SPAN[0], SlashSettings.mostArc));
        }
        SlashData.write(stack, d == null || d.empty() ? null : d.bytes());      // written anew, so only a drawing gets on the item
        player.inventoryMenu.broadcastChanges();
        player.displayClientMessage(Component.translatable(d == null || d.empty() ? "editor.examplemod.slash.removed" : "editor.examplemod.slash.saved", stack.getHoverName()), true);
    }

    // ---------------------------------------------------------------- the swing

    /** The slash of the item in the main hand. damage 0: only the picture. False when that item has none. */
    public static boolean swing(LivingEntity attacker, float damage) {
        if (!(attacker.level() instanceof ServerLevel level)) return false;
        SlashDrawing drawing = SlashItems.drawing(attacker.getMainHandItem());
        if (drawing == null) return false;
        SlashDrawing d = drawing.copy();
        int seed = attacker.getRandom().nextInt(0x7FFF);
        boolean toLeft = attacker.getMainArm() == HumanoidArm.RIGHT;
        float yaw = attacker.getYRot(), pitch = attacker.getXRot();
        EditorLoader.send(attacker, new SlashPacket(false, attacker.getId(), yaw, pitch, toLeft, seed, Vec3.ZERO, Vec3.ZERO));
        if (damage > 0) LIVE.add(new Swing(attacker, level, d, SlashRing.plane(tilt(d, seed), yaw, pitch, toLeft), damage, level.getGameTime(), new HashSet<>()));
        return true;
    }

    /** Both sides: a little different every time. */
    static int tilt(SlashDrawing d, int seed) {
        int s = Math.max(0, SlashSettings.tiltSpread);
        return SlashDrawing.clamp(d.tilt + SlashRing.pick(seed, 99, 2 * s + 1) - s, SlashDrawing.TILT);
    }

    /** End of every server tick. */
    public static void tick() {
        LIVE.removeIf(s -> !s.attacker.isAlive() || s.attacker.level() != s.level || s.level.getGameTime() - s.began >= s.drawing.life);
        for (Swing s : List.copyOf(LIVE)) hit(s, SlashRing.head((int) (s.level.getGameTime() - s.began), s.drawing.life));
    }

    public static void clear() {
        LIVE.clear();
        SWUNG.clear();
        SAVED.clear();
    }

    private static void hit(Swing s, float head) {
        Vec3 centre = s.attacker.position().add(0, s.attacker.getBbHeight() * HEIGHT, 0);
        double reach = s.drawing.reach() + 0.4;
        for (LivingEntity target : s.level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(centre, reach * 2, reach * 2, reach * 2), t -> may(s.attacker, t))) {
            if (s.done.contains(target.getId())) continue;
            Vec3 to = target.getBoundingBox().getCenter().subtract(centre);
            if (Math.sqrt(to.x * to.x + to.z * to.z) - target.getBbWidth() / 2 > reach) continue;
            float along = SlashRing.along(s.plane, s.drawing.span, (float) to.x, (float) to.y, (float) to.z);
            if (along < 0 || along > 1 || along > head) continue;         // outside the arc, or the edge is not there yet
            if (!s.drawing.painted(along)) continue;                      // one dot is not a slash all round
            if (!s.attacker.hasLineOfSight(target)) continue;
            s.done.add(target.getId());
            boolean clicked = target.hurtTime > 0 && target.getLastHurtByMob() == s.attacker;        // the vanilla hit was first: only the line
            if (!clicked) {
                if (!target.hurt(source(s.attacker), s.damage)) continue;
                if (SlashSettings.othersPush > 0) target.knockback(SlashSettings.othersPush, -to.x, -to.z);
            }
            if (!SlashSettings.hitLine) continue;
            float[] way = SlashRing.tangent(s.plane, s.drawing.span, along);
            Vec3 at = target.getBoundingBox().getCenter().subtract(to.normalize().scale(target.getBbWidth() / 2));
            EditorLoader.send(s.attacker, new SlashPacket(true, s.attacker.getId(), 0, 0, true, 0, at, new Vec3(way[0], way[1], way[2])));
        }
    }

    /** Friends, pets, and players where PvP is off are spared. */
    private static boolean may(LivingEntity attacker, LivingEntity t) {
        if (t == attacker || !t.isAlive() || t.isSpectator() || attacker.isAlliedTo(t) || t.isAlliedTo(attacker)) return false;
        if (t instanceof OwnableEntity pet && attacker.getUUID().equals(pet.getOwnerUUID())) return false;
        return !(attacker instanceof Player a && t instanceof Player b) || a.canHarmPlayer(b);
    }

    private static DamageSource source(LivingEntity attacker) {
        return attacker instanceof Player player ? attacker.damageSources().playerAttack(player) : attacker.damageSources().mobAttack(attacker);
    }

    /** The one the vanilla hit is about to land on. True when vanilla's own sweep should stay away. */
    public static boolean replacesSweep(Player player) {
        return EditorSetup.SLASH && SlashSettings.noVanillaSweep && SlashItems.drawing(player.getMainHandItem()) != null;
    }
}
