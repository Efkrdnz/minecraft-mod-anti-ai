package com.example.examplemod.editor;

import com.mojang.brigadier.tree.CommandNode;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Client. Plays the effect again: runs its test command, with a husk to hit in front of the player. In a single-player world it needs no cheats. */
final class EditorReplay {
    private static final String TAG = "effect_editor_dummy";
    /** Never faster: two flashes within a second are too many for some eyes. */
    private static final int GAP = 30;
    private static final String SLASH = "@slash";
    private static int since = GAP, dummyAt;
    private static String waiting;
    private static boolean open;

    private EditorReplay() {
    }

    /** The command for this strength, or null. */
    static String command(SettingsModel m, SettingsModel.Tab t) {
        if (m.type == SlashSettings.class) return Minecraft.getInstance().player != null && SlashItems.drawing(Minecraft.getInstance().player.getMainHandItem()) != null ? SLASH : null;
        String name = word(m, t), fixed = EditorSetup.REPLAY.get(m.type.getSimpleName());
        if (fixed != null) return fixed.replace("%s", name);
        CommandNode<?> root = root(), own = root == null ? null : root.getChild(m.type.getSimpleName().replaceFirst("Settings$", "").toLowerCase(Locale.ROOT));
        List<String> names = m.tabs.stream().filter(x -> x.object != null).map(x -> word(m, x)).toList();
        if (own != null && own.getCommand() != null && (names.isEmpty() || t.object == null)) return own.getName();       // "/beam" for BeamSettings
        if (names.isEmpty() || t.object == null || root == null) return null;
        for (CommandNode<?> c : root.getChildren()) {
            if (c.getChild(names.get(0)) != null && names.stream().allMatch(n -> c.getChild(n) != null)) return c.getName() + " " + name;
        }
        return null;
    }

    /** The name in the object if it has one, else the name of the constant. */
    private static String word(SettingsModel m, SettingsModel.Tab t) {
        try {
            if (t.object != null && m.type.getField("name").get(t.object) instanceof String s && !s.isEmpty()) return s;
        } catch (ReflectiveOperationException none) {
            // then the constant
        }
        return t.name.toLowerCase(Locale.ROOT);
    }

    private static CommandNode<?> root() {
        Minecraft mc = Minecraft.getInstance();
        MinecraftServer server = mc.getSingleplayerServer();
        if (server != null) return server.getCommands().getDispatcher().getRoot();
        return mc.player == null ? null : mc.player.connection.getCommands().getRoot();
    }

    /** At once, or as soon as the last one is over. */
    static void play(String command) {
        waiting = command;
    }

    /** Ticks since the last one began. */
    static int since() {
        return since;
    }

    static void opened() {
        open = true;
    }

    /** The husk goes with the window. */
    static void closed() {
        open = false;
        waiting = null;
        onServer((level, player) -> level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(64), m -> m.getTags().contains(TAG)).forEach(Mob::discard));
    }

    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        since = Math.min(since + 1, 10000);
        if (waiting == null || !open || mc.player == null || mc.isPaused()) return;
        if (since < GAP) return;
        String command = waiting;
        if (dummyAt == 0) {
            onServer(EditorReplay::dummy);
            dummyAt = 5;                                                 // so long until the client sees it standing
            return;
        }
        if (--dummyAt > 0) return;
        waiting = null;
        since = 0;
        if (command.equals(SLASH)) {
            mc.player.swing(InteractionHand.MAIN_HAND);
            EditorLoader.ask(SlashAsk.SWING);
        } else if (!onServer((level, player) -> player.server.getCommands().performPrefixedCommand(player.createCommandSourceStack().withPermission(4).withSuppressedOutput(), command))) {
            mc.player.connection.sendCommand(command);
        }
    }

    private interface Job {
        void run(ServerLevel level, ServerPlayer player);
    }

    private static boolean onServer(Job job) {
        Minecraft mc = Minecraft.getInstance();
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null || mc.player == null) return false;
        java.util.UUID id = mc.player.getUUID();
        server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player != null) job.run(player.serverLevel(), player);
        });
        return true;
    }

    /** A husk that only stands there, 2.4 blocks in front; a pig on Peaceful, where a husk would be gone at once. Not when something else is already standing there. */
    private static void dummy(ServerLevel level, ServerPlayer player) {
        double yaw = Math.toRadians(player.getYRot());
        Vec3 ahead = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw)), at = player.position().add(ahead.scale(2.4));
        Mob dummy = null;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(24))) {
            if (e instanceof Mob m && m.getTags().contains(TAG)) {
                if (dummy != null || !m.isAlive()) m.discard();
                else dummy = m;
            } else if (!(e instanceof Player) && e.isAlive() && e.distanceTo(player) < 3.4 && e.position().subtract(player.position()).normalize().dot(ahead) > 0.7) {
                return;
            }
        }
        if (dummy == null) {
            dummy = (level.getDifficulty() == Difficulty.PEACEFUL ? EntityType.PIG : EntityType.HUSK).create(level);
            if (dummy == null) return;
            dummy.addTag(TAG);
            dummy.goalSelector.removeAllGoals(g -> true);
            dummy.targetSelector.removeAllGoals(g -> true);
            dummy.setPersistenceRequired();
            dummy.setSilent(true);
            dummy.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
            dummy.moveTo(at.x, at.y, at.z, player.getYRot() + 180, 0);
            level.addFreshEntity(dummy);
        }
        dummy.setHealth(dummy.getMaxHealth());
        dummy.setDeltaMovement(Vec3.ZERO);
        dummy.moveTo(at.x, at.y, at.z, player.getYRot() + 180, 0);
        dummy.setYBodyRot(player.getYRot() + 180);
        dummy.setYHeadRot(player.getYRot() + 180);
    }

    /** On a server only the client's half of the values changes here. */
    static boolean single() {
        return Minecraft.getInstance().getSingleplayerServer() != null;
    }
}
