package selftest.driver;

import com.mojang.logging.LogUtils;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The stage: a flat world, one player, a target, a camera, and a list of steps that is worked through one client tick at a time. */
public final class Stage {
    static final int FLOOR = -60;

    record Camera(String name, double right, double up, double ahead, double lookAhead, double lookUp) {
    }

    static final Camera EYES = new Camera("eyes", 0, 0, 0, 0, 0);
    static final Camera SIDE = new Camera("side", 5.2, 2.4, 1.2, 2.6, 0.9);
    static final Camera BEHIND = new Camera("behind", 1.6, 2.9, -3.2, 2.5, 1.0);
    static final Camera FRONT = new Camera("front", -1.3, 1.7, 3.0, 0, 1.0);
    static final Camera CLOSE = new Camera("close", -2.9, 1.6, 1.1, 1.3, 0.95);
    static final Camera FAR = new Camera("far", 10, 8, -14, 4, 1);

    /** One step. Returns true when it is over. */
    @FunctionalInterface
    interface Step {
        boolean tick(LocalPlayer player);
    }

    private record Unit(String name, Runnable steps) {
    }

    static final Deque<Unit> UNITS = new ArrayDeque<>();
    private static final Deque<Step> PLAN = new ArrayDeque<>();
    private static boolean unitOpen;
    private static int stage, wait, waited, stuck;

    // pictures
    private record Shot(String kind, String file, String label) {
    }

    private static final List<Shot> WANTED = new ArrayList<>();
    static String film;
    static int filmTick, filmEnd, perTick = 1;
    private static int lastShot;
    private static long frames;

    // camera
    private static Camera camera = EYES;
    private static ArmorStand stand;
    static boolean hideGui;

    // target, the server's own
    static volatile Mob target;
    static volatile int targetId;
    static volatile UUID ours;
    static volatile boolean ownSpawn;

    private static final List<Runnable> RELEASE = new ArrayList<>();

    private Stage() {
    }

    // ---------------------------------------------------------------- hooks, called by the loader's class

    public static boolean outside() {
        return camera != EYES;
    }

    /** Start of a frame: only the picture is taken from the stand. In a tick the camera is the player's, or the game reads no keys. */
    public static void beforeFrame() {
        if (outside() && stand != null && mc().player != null) mc().setCameraEntity(stand);
    }

    public static void afterFrame(float partial) {
        frames++;
        Minecraft mc = mc();
        if (outside() && mc.player != null) mc.setCameraEntity(mc.player);
        if (film != null) {
            int shot = filmTick * perTick + Math.min(perTick - 1, (int) (partial * perTick));
            if (shot > lastShot) {
                lastShot = shot;
                WANTED.add(new Shot("film", "film/" + film + "/" + String.format("%04d", shot) + ".jpg",
                        "T" + (perTick == 1 ? "" + filmTick : String.format(java.util.Locale.ROOT, "%.1f", shot / (double) perTick)) + (outside() ? " " + camera.name : "")));
            }
        }
        for (Shot s : WANTED) Pixels.take(Screenshot.takeScreenshot(mc.getMainRenderTarget()), s.kind, s.file == null ? null : Out.DIR.resolve(s.file), s.label);
        WANTED.clear();
    }

    public static void serverTick() {
        Mob t = target;
        if (t != null) t.ambientSoundTime = -2000;
        Watch.server(t);
    }

    public static void entityJoined(Entity e) {
        if (ownSpawn || e instanceof Player || e.level().isClientSide()) return;
        Watch.ENTITIES.add(String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType())));
    }

    /** From Ver's language: the game asked for a text that no language file has. */
    static void missingText(String key) {
        if (key.contains(Out.MOD) && Watch.KEYS_SEEN.add(key)) Out.finding("error", "name/" + key, "the game shows the raw key \"" + key + "\"", "missing in lang/en_us.json");
    }

    /** Start of a client tick. */
    public static void tick() {
        Minecraft mc = mc();
        LocalPlayer player = mc.player;
        Out.lastSign = System.nanoTime();
        if (film != null) {
            if (++filmTick > filmEnd) film = null;
        }
        if (player != null && unitOpen) Watch.look(player);
        if (wait > 0) {
            wait--;
            return;
        }
        switch (stage) {
            case 0 -> {
                if (mc.getOverlay() != null || mc.screen == null) return;
                if (!(mc.screen instanceof TitleScreen)) {
                    Out.event("screen_at_start", "class", mc.screen.getClass().getName());
                    mc.setScreen(new TitleScreen());                    // a mod's own title screen, a warning, the welcome screen
                    wait = 5;
                    return;
                }
                Out.patience = 90;
                Out.begin("world");
                mc.getWindow().setWindowed(1280, 720);
                stage = 1;
                wait = 5;
            }
            case 1 -> {
                stage = 2;
                Ver.world(mc);
            }
            case 2 -> {
                if (player == null || mc.screen != null && mc.screen.getClass().getName().startsWith("net.minecraft.")) return;
                for (String c : new String[]{"gamerule sendCommandFeedback false", "time set 5000", "gamerule doDaylightCycle false", "gamerule doMobSpawning false",
                        "gamerule doWeatherCycle false", "gamerule doImmediateRespawn true", "gamerule keepInventory true", "gamerule announceAdvancements false", "gamerule randomTickSpeed 0", "weather clear",
                        "kill @e[type=!player]"}) command(c, false);
                wait = 60;
                stage = 3;
            }
            case 3 -> {
                Out.end("gl", com.mojang.blaze3d.platform.GlUtil.getRenderer());
                Ver.listenForNames();
                Tour.plan();
                Set<String> begun = Out.begun();
                UNITS.removeIf(u -> begun.contains(u.name));
                Out.event("plan", "units", UNITS.size());
                stage = 4;
            }
            case 4 -> work(player);
            case 5 -> {
                Out.event("finished");
                LogUtils.getLogger().info("[selftest] finished");
                stage = 6;
                mc.stop();
            }
            default -> {
            }
        }
    }

    private static void work(LocalPlayer player) {
        if (player == null) return;
        if (PLAN.isEmpty()) {
            if (unitOpen) {
                unitOpen = false;
                Out.end("saw", Watch.line(true), "peak", Math.round(Pixels.peak * 10000) / 10000.0, "at", Pixels.peakAt);
            }
            if (UNITS.isEmpty()) {
                stage = 5;
                wait = 10;
                return;
            }
            Unit u = UNITS.remove();
            Out.begin(u.name);
            unitOpen = true;
            waited = stuck = 0;
            try {
                u.steps.run();
            } catch (Throwable ex) {
                Out.thrown("preparing", ex);
            }
            return;
        }
        boolean over;
        try {
            over = PLAN.peek().tick(player);
        } catch (Throwable ex) {
            Out.thrown("step", ex);
            over = true;
        }
        if (!over) {
            if (++stuck < 400) return;
            Out.event("driver", "what", "a step was given up after 400 ticks, screen " + mc().screen);
        }
        PLAN.remove();
        waited = stuck = 0;
    }

    // ---------------------------------------------------------------- building blocks, each one adds steps

    static Minecraft mc() {
        return Minecraft.getInstance();
    }

    static void unit(String name, Runnable steps) {
        UNITS.add(new Unit(name, steps));
    }

    /** Only the units whose name begins with this regular expression. */
    static void keep(String expression) {
        java.util.regex.Pattern wanted = java.util.regex.Pattern.compile(expression);
        UNITS.removeIf(u -> !wanted.matcher(u.name).lookingAt());
    }

    static void step(Step s) {
        PLAN.add(s);
    }

    static void run(Consumer<LocalPlayer> action) {
        PLAN.add(p -> {
            action.accept(p);
            return true;
        });
    }

    static void pause(int ticks) {
        PLAN.add(p -> ++waited >= ticks);
    }

    static void until(BooleanSupplier done, int most) {
        PLAN.add(p -> done.getAsBoolean() || ++waited >= most);
    }

    @FunctionalInterface
    interface Server {
        void run(ServerLevel level, ServerPlayer player) throws Exception;
    }

    static ServerPlayer serverPlayer() {
        return mc().getSingleplayerServer().getPlayerList().getPlayers().get(0);
    }

    /** Runs on the server's thread; the list goes on when it is done. What the mod throws there becomes a finding and not a crash. */
    static void server(String what, Server action) {
        boolean[] state = new boolean[2];
        PLAN.add(p -> {
            if (!state[0]) {
                state[0] = true;
                MinecraftServer s = mc().getSingleplayerServer();
                String unit = Out.unit;
                s.execute(() -> {
                    try {
                        ServerPlayer sp = s.getPlayerList().getPlayers().get(0);
                        action.run((ServerLevel) sp.level(), sp);
                    } catch (Throwable ex) {
                        if (unit.equals(Out.unit)) Out.thrown(what, ex);
                    } finally {
                        state[1] = true;
                    }
                });
            }
            return state[1];
        });
    }

    /** Runs a command as an operator, without a word in the chat. Returns what it answered when it failed, else null. */
    static String commandNow(ServerPlayer player, String line) {
        StringBuilder bad = new StringBuilder();
        CommandSource ear = new CommandSource() {
            @Override
            public void sendSystemMessage(Component c) {
                if (c.getStyle().getColor() != null && c.getStyle().getColor().getValue() == 0xFF5555) bad.append(c.getString()).append(' ');
            }

            @Override
            public boolean acceptsSuccess() {
                return false;
            }

            @Override
            public boolean acceptsFailure() {
                return true;
            }

            @Override
            public boolean shouldInformAdmins() {
                return false;
            }
        };
        player.server.getCommands().performPrefixedCommand(player.createCommandSourceStack().withPermission(4).withSource(ear), line);
        return bad.isEmpty() ? null : bad.toString().trim();
    }

    static void command(String line, boolean report) {
        MinecraftServer s = mc().getSingleplayerServer();
        s.execute(() -> {
            String bad = commandNow(s.getPlayerList().getPlayers().get(0), line);
            if (bad != null && report) Out.finding("error", "command/" + Out.unit + "/" + line, "the command failed: /" + line, bad);
        });
    }

    /** An empty stage: no screen, no entities, a flat floor, a healthy player at its place who looks along +z. */
    static void clear() {
        run(p -> {
            for (Runnable r : RELEASE) r.run();
            RELEASE.clear();
            film = null;
            perTick = 1;
            if (mc().screen != null) {
                p.closeContainer();
                mc().setScreen(null);
            }
            camera(p, EYES);
            mc().options.setCameraType(CameraType.FIRST_PERSON);
            hideGui = mc().options.hideGui = false;
            mc().gui.getChat().clearMessages(true);
            mc().getToasts().clear();
            if (p.isDeadOrDying()) p.respawn();
        });
        server("clearing the stage", (level, player) -> {
            target = null;
            ServerLevel over = player.server.overworld();
            player.setGameMode(GameType.CREATIVE);
            player.stopUsingItem();
            player.removeAllEffects();
            player.setHealth(player.getMaxHealth());
            player.getFoodData().setFoodLevel(20);
            player.clearFire();
            player.getInventory().clearContent();
            player.inventoryMenu.broadcastChanges();
            player.setDeltaMovement(Vec3.ZERO);
            player.fallDistance = 0;
            player.teleportTo(over, 0.5, FLOOR, 0.5, 0, 6);
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            sweep(over);
            commandNow(player, "fill -12 " + FLOOR + " -8 12 " + (FLOOR + 12) + " 16 air");
            commandNow(player, "fill -12 " + (FLOOR - 1) + " -8 12 " + (FLOOR - 1) + " 16 grass_block");
            sweep(over);
        });
        pause(4);
        run(p -> {
            mc().particleEngine.setLevel(mc().level);                   // takes the leftovers of the last one away
            p.getInventory().selected = 0;
            Watch.reset();
        });
        run(p -> Pixels.reset());
    }

    /** After the last picture: nobody goes on fighting into the next unit. */
    static void afterwards() {
        server("tidying up", (level, player) -> {
            player.setGameMode(GameType.CREATIVE);
            target = null;
            sweep(level);
        });
    }

    private static void sweep(ServerLevel level) {
        List<Entity> all = new ArrayList<>();
        level.getAllEntities().forEach(all::add);
        for (Entity e : all) if (!(e instanceof Player)) e.discard();
    }

    static void give(Item item, int slot) {
        server("giving " + item, (level, player) -> {
            player.getInventory().setItem(slot, new ItemStack(item, slot == 1 ? 64 : 1));
            player.inventoryMenu.broadcastChanges();
        });
        pause(3);
    }

    /** A mob without a will of its own, so many blocks ahead of the player. */
    static void target(EntityType<?> type, double ahead, float health, boolean ai) {
        server("placing the target", (level, player) -> {
            if (target != null) target.discard();
            ownSpawn = true;
            try {
                Entity e = type.create(level);
                if (!(e instanceof Mob mob)) throw new IllegalArgumentException(type + " is no mob");
                if (!ai) {
                    mob.goalSelector.removeAllGoals(g -> true);
                    mob.targetSelector.removeAllGoals(g -> true);
                }
                mob.setPersistenceRequired();
                if (health > 0) {
                    mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(Math.max(health, mob.getMaxHealth()));
                    mob.setHealth(health);
                }
                double yaw = Math.toRadians(player.getYRot());
                mob.moveTo(player.getX() - Math.sin(yaw) * ahead, player.getY(), player.getZ() + Math.cos(yaw) * ahead, player.getYRot() + 180, 0);
                mob.setYBodyRot(mob.getYRot());
                mob.setYHeadRot(mob.getYRot());
                level.addFreshEntity(mob);
                target = mob;
                targetId = mob.getId();
            } finally {
                ownSpawn = false;
            }
        });
        pause(8);
    }

    static void moveTarget(double ahead) {
        server("moving the target", (level, player) -> {
            Mob mob = target;
            if (mob == null || !mob.isAlive()) return;
            double yaw = Math.toRadians(player.getYRot());
            mob.setDeltaMovement(Vec3.ZERO);
            mob.teleportTo(player.getX() - Math.sin(yaw) * ahead, player.getY(), player.getZ() + Math.cos(yaw) * ahead);
        });
        pause(6);
    }

    static void lookAtTarget() {
        run(p -> {
            Entity e = p.level().getEntity(targetId);
            if (e != null) p.lookAt(EntityAnchorArgument.Anchor.EYES, e.position().add(0, e.getBbHeight() * 0.6, 0));
        });
        pause(2);
    }

    /** Three pictures of the quiet stage. Later ones are compared with them. */
    static void base() {
        run(p -> Pixels.newBase());
        for (int i = 0; i < 3; i++) {
            run(p -> WANTED.add(new Shot("base", null, "BEFORE")));
            framesPass(1);
            pause(2);
        }
    }

    static void framesPass(int n) {
        long[] goal = {-1};
        PLAN.add(p -> {
            if (goal[0] < 0) goal[0] = frames + n;
            return frames >= goal[0];
        });
    }

    static void film(String name, int ticks, int pictures) {
        run(p -> {
            film = file(name);
            filmTick = 0;
            filmEnd = ticks;
            perTick = pictures;
            lastShot = -1;
            Out.event("film", "name", film, "ticks", ticks, "perTick", pictures, "camera", camera.name);
        });
    }

    static void filmOver() {
        PLAN.add(p -> film == null);
    }

    static void picture(String name, String label) {
        framesPass(1);
        run(p -> WANTED.add(new Shot("picture", "pictures/" + file(name) + (name.startsWith("card_") ? ".jpg" : ".png"), label)));
        framesPass(1);
    }

    static void sheet(String name) {
        run(p -> {
            Pixels.sheet(Out.DIR.resolve("sheets/" + file(name) + ".png"), 24);
        });
        until(Pixels::idle, 300);
        run(p -> {
            if (Pixels.anything) Out.event("sheet", "file", "sheets/" + file(name) + ".png");
            if (Pixels.flat > 0.97) Out.finding("look", "flat/" + Out.unit, "at " + Pixels.flatAt + " almost the whole picture has one color", "share " + Pixels.flat);
            if (Pixels.pink > 0.0008) Out.finding("look", "purple/" + Out.unit, "purple as in a missing texture at " + Pixels.pinkAt, "share " + Pixels.pink);
        });
    }

    static String file(String name) {
        return name.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
    }

    // ---------------------------------------------------------------- the player's hands

    /** Presses a key the way the keyboard does, for so many ticks. Works for every key mapping, also one that has no key. */
    static void press(KeyMapping key, int ticks) {
        run(p -> {
            boolean unbound = key.isUnbound();
            if (unbound) {
                key.setKey(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(org.lwjgl.glfw.GLFW.GLFW_KEY_F25));
                KeyMapping.resetMapping();
            }
            var k = key.getKey();
            if (k.getType() == com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM) {
                mc().keyboardHandler.keyPress(mc().getWindow().getWindow(), k.getValue(), 0, 1, 0);
            } else {
                KeyMapping.set(k, true);
                KeyMapping.click(k);
            }
            RELEASE.add(() -> release(key, unbound));
        });
        pause(Math.max(1, ticks));
        run(p -> {
            for (Runnable r : RELEASE) r.run();
            RELEASE.clear();
        });
    }

    private static void release(KeyMapping key, boolean unbound) {
        var k = key.getKey();
        if (k.getType() == com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM) mc().keyboardHandler.keyPress(mc().getWindow().getWindow(), k.getValue(), 0, 0, 0);
        else KeyMapping.set(k, false);
        if (unbound) {
            key.setKey(com.mojang.blaze3d.platform.InputConstants.UNKNOWN);
            KeyMapping.resetMapping();
        }
    }

    static void use(int ticks) {
        run(p -> {
            KeyMapping k = mc().options.keyUse;
            KeyMapping.set(k.getKey(), true);
            KeyMapping.click(k.getKey());
            RELEASE.add(() -> KeyMapping.set(k.getKey(), false));
        });
        pause(Math.max(1, ticks));
        run(p -> {
            for (Runnable r : RELEASE) r.run();
            RELEASE.clear();
        });
    }

    /** Presses and does not let go. letGo() or the end of the unit does. */
    static void useDown() {
        run(p -> {
            KeyMapping k = mc().options.keyUse;
            KeyMapping.set(k.getKey(), true);
            KeyMapping.click(k.getKey());
            RELEASE.add(() -> KeyMapping.set(k.getKey(), false));
        });
    }

    static void letGo() {
        run(p -> {
            for (Runnable r : RELEASE) r.run();
            RELEASE.clear();
        });
        pause(1);
    }

    static void attack() {
        run(p -> KeyMapping.click(mc().options.keyAttack.getKey()));
        pause(1);
    }

    /** Mines the block in the crosshair until it breaks or the time is over. The game's own way asks for a grabbed mouse, a machine without hands has none. */
    static void mine(int ticks) {
        float[] done = {0};
        BlockPos[] at = {null};
        PLAN.add(p -> {
            if (at[0] == null) {
                mc().gameRenderer.pick(1);
                if (!(mc().hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
                    Out.event("tried", "how", "mine", "saw", "no block under the crosshair");
                    return true;
                }
                at[0] = hit.getBlockPos().immutable();
                dig(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, at[0]);
            }
            var state = p.level().getBlockState(at[0]);
            boolean over = state.isAir() || ++waited >= ticks;
            if (!state.isAir()) {
                done[0] += state.getDestroyProgress(p, p.level(), at[0]);
                over |= done[0] >= 1;
                p.swing(InteractionHand.MAIN_HAND);
                mc().level.destroyBlockProgress(p.getId(), at[0], over ? -1 : (int) (done[0] * 10));
                if (over) dig(done[0] >= 1 ? ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK : ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK, at[0]);
            }
            return over;
        });
        pause(4);
    }

    private static void dig(ServerboundPlayerActionPacket.Action what, BlockPos at) {
        mc().player.connection.send(new ServerboundPlayerActionPacket(what, at, Direction.UP, 0));
    }

    static void hold(KeyMapping key, boolean down) {
        run(p -> key.setDown(down));
        if (down) run(p -> RELEASE.add(() -> key.setDown(false)));
    }

    // ---------------------------------------------------------------- camera

    static void camera(Camera c, boolean gui) {
        run(p -> {
            camera(p, c);
            mc().options.hideGui = hideGui = !gui && Ver.HIDE_GUI;
        });
        pause(10);                                                      // the ground has to be built for the new place
    }

    /** The game looks through a stand that is not in the world, so nobody sees it. It stays where the player was at this moment. */
    static void camera(LocalPlayer player, Camera c) {
        camera = c;
        if (c == EYES) {
            stand = null;
            mc().setCameraEntity(player);
            return;
        }
        double yaw = Math.toRadians(player.getYRot());
        Vec3 ahead = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw)), right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3 eye = player.position().add(right.scale(c.right)).add(ahead.scale(c.ahead)).add(0, c.up, 0);
        Vec3 to = player.position().add(ahead.scale(c.lookAhead)).add(0, c.lookUp, 0).subtract(eye);
        stand = new ArmorStand(player.level(), eye.x, eye.y, eye.z);
        float turn = (float) Math.toDegrees(Math.atan2(-to.x, to.z)), tilt = (float) -Math.toDegrees(Math.atan2(to.y, Math.hypot(to.x, to.z)));
        stand.moveTo(eye.x, eye.y - stand.getEyeHeight(), eye.z, turn, tilt);
        stand.setYHeadRot(turn);
        stand.yHeadRotO = turn;
    }

    /** Slow enough that this machine draws the wanted pictures of every tick, and never faster than the game. */
    static void speed(int pictures) {
        run(p -> {
            int fps = Math.max(4, mc().getFps());
            int rate = Math.max(1, Math.min(20, (int) (fps / (pictures * 1.6))));
            Ver.rate(rate);
            Out.event("speed", "fps", fps, "ticksPerSecond", rate);
        });
        pause(3);
    }

    static void normalSpeed() {
        run(p -> Ver.rate(20));
        pause(2);
    }

    static ResourceLocation id(String text) {
        ResourceLocation r = ResourceLocation.tryParse(text.contains(":") ? text : "minecraft:" + text);
        if (r == null) throw new IllegalArgumentException("not a name: " + text);
        return r;
    }
}
