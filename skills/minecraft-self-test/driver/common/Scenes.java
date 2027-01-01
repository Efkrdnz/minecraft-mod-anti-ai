package selftest.driver;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.GameType;

/**
 * Reads scenes.txt and plays it. One word per line says what happens; references/scenes.md lists them all.
 * The file is read when the game runs, so a changed scene needs no new build.
 */
final class Scenes {
    private record Line(int number, String text) {
    }

    private static final Map<String, Stage.Camera> CAMERAS = Map.of("eyes", Stage.EYES, "side", Stage.SIDE, "behind", Stage.BEHIND, "front", Stage.FRONT, "close", Stage.CLOSE, "far", Stage.FAR);
    private static boolean slowed, filmed, everFilmed;

    private Scenes() {
    }

    static void plan() {
        String where = Out.env("SELFTEST_SCENES", "");
        if (where.isEmpty()) return;
        Map<String, List<Line>> scenes = new LinkedHashMap<>();
        List<Line> now = null;
        int n = 0;
        try {
            for (String raw : Files.readAllLines(Path.of(where))) {
                n++;
                String line = raw.replace("\uFEFF", "").replaceAll("(^|\\s)#.*$", "").trim();
                if (line.isEmpty()) continue;
                if (line.startsWith("scene ")) {
                    now = new ArrayList<>();
                    if (scenes.put(Stage.file(line.substring(6)), now) != null) bad(n, line, "a scene of this name is there already");
                } else if (now == null) bad(n, line, "the file has to begin with: scene NAME");
                else now.add(new Line(n, line));
            }
        } catch (IOException ex) {
            Out.finding("error", "scenes", "cannot read " + where, String.valueOf(ex));
        }
        scenes.forEach((name, lines) -> Stage.unit("scene:" + name, () -> scene(name, lines)));
    }

    private static void bad(int number, String line, String why) {
        Out.finding("error", "scenes/" + number, "scenes.txt line " + number + " is not understood: " + line, why);
    }

    private static void scene(String name, List<Line> lines) {
        slowed = filmed = everFilmed = false;
        Stage.clear();
        card(name, lines);
        for (Line l : lines) {
            try {
                line(name, l);
            } catch (RuntimeException ex) {
                bad(l.number, l.text, ex.getMessage() == null ? ex.toString() : ex.getMessage());
            }
        }
        Stage.filmOver();
        if (lines.stream().noneMatch(l -> l.text.matches("(film|picture)( .*)?"))) Stage.picture("scene_" + name + "_end", "AT THE END");
        Stage.normalSpeed();
        Stage.run(p -> Out.event("tried", "how", "measured", "saw", Watch.line(true)));
        Stage.sheet("scene_" + name);
        Stage.camera(Stage.EYES, true);
        Stage.afterwards();
    }

    /** The first picture of the film: what is going to be shown. */
    private static void card(String name, List<Line> lines) {
        List<String> say = new ArrayList<>();
        for (Line l : lines) if (l.text.startsWith("say ")) say.add(l.text.substring(4));
        Stage.run(p -> Stage.mc().setScreen(new Screen(Component.literal(name)) {
            @Override
            public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
                g.fill(0, 0, width, height, 0xFF1D1B18);
                g.pose().pushPose();
                g.pose().scale(2, 2, 1);
                g.drawString(font, name.replace('_', ' '), 20, height / 4 - 14, 0xFFF3E3B8, false);
                g.pose().popPose();
                for (int i = 0; i < say.size(); i++) g.drawString(font, say.get(i), 40, height / 2 + 6 + 12 * i, 0xFFA8A296, false);
            }

            @Override
            public boolean isPauseScreen() {
                return false;
            }
        }));
        Stage.pause(3);
        Stage.picture("card_" + name, "SCENE");
        Stage.run(p -> {
            Stage.mc().setScreen(null);
            Pixels.reset();
            Watch.reset();
        });
        Stage.pause(2);
    }

    private static double number(String[] w, int i, double other) {
        return i < w.length ? Double.parseDouble(w[i]) : other;
    }

    private static int whole(String[] w, int i, int other) {
        return i < w.length ? Integer.parseInt(w[i]) : other;
    }

    private static String word(String[] w, int i) {
        if (i >= w.length) throw new IllegalArgumentException("a word is missing at the end");
        return w[i];
    }

    private static <T> T known(net.minecraft.core.Registry<T> registry, String name) {
        var id = Stage.id(name.contains(":") ? name : registry.containsKey(Stage.id(Out.MOD + ":" + name)) ? Out.MOD + ":" + name : name);
        if (!registry.containsKey(id)) throw new IllegalArgumentException("nothing is registered as " + id);
        return registry.get(id);
    }

    private static void line(String scene, Line l) {
        String[] w = l.text.split("\\s+");
        String rest = l.text.substring(w[0].length()).trim();
        switch (w[0].toLowerCase(Locale.ROOT)) {
            case "say" -> {
            }
            case "hold" -> Stage.give(known(BuiltInRegistries.ITEM, word(w, 1)), 0);
            case "offhand" -> {
                var item = known(BuiltInRegistries.ITEM, word(w, 1));
                Stage.server("the other hand", (level, player) -> player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, new net.minecraft.world.item.ItemStack(item)));
                Stage.pause(3);
            }
            case "wear" -> {
                var stack = new net.minecraft.world.item.ItemStack(known(BuiltInRegistries.ITEM, word(w, 1)));
                var worn = net.minecraft.world.item.Equipable.get(stack);
                if (worn == null) throw new IllegalArgumentException("this item cannot be worn");
                Stage.server("putting it on", (level, player) -> player.setItemSlot(worn.getEquipmentSlot(), stack));
                Stage.pause(3);
            }
            case "bag" -> {                                             // bag ITEM COUNT: into the inventory, for ammunition
                var item = known(BuiltInRegistries.ITEM, word(w, 1));
                int count = whole(w, 2, 1);
                Stage.server("the bag", (level, player) -> player.getInventory().add(new net.minecraft.world.item.ItemStack(item, count)));
                Stage.pause(3);
            }
            case "survival", "creative" -> {
                Stage.server(w[0], (level, player) -> player.setGameMode(GameType.byName(w[0])));
                Stage.pause(3);
            }
            case "target" -> {                                          // target husk 3 [health 200] [ai]
                EntityType<?> type = known(BuiltInRegistries.ENTITY_TYPE, word(w, 1));
                List<String> more = Arrays.asList(w);
                int h = more.indexOf("health");
                Stage.target(type, number(w, 2, 3), h > 0 ? Float.parseFloat(w[h + 1]) : 200, more.contains("ai"));
                Stage.run(p -> Watch.reset());
            }
            case "look" -> {                                            // look target, look YAW PITCH
                if (word(w, 1).equals("target")) Stage.lookAtTarget();
                else if (w[1].equals("block")) {                        // look block X Y Z, from the stage's middle
                    double x = number(w, 2, 0), y = number(w, 3, 0), z = number(w, 4, 2);
                    Stage.run(p -> p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, new net.minecraft.world.phys.Vec3(0.5 + x, Stage.FLOOR + y + 0.3, 0.5 + z)));
                    Stage.pause(2);
                } else {
                    float yaw = (float) number(w, 1, 0), pitch = (float) number(w, 2, 0);
                    Stage.run(p -> {
                        p.setYRot(yaw);
                        p.setXRot(pitch);
                    });
                    Stage.pause(2);
                }
            }
            case "at" -> {                                              // at X Y Z: from the stage's middle, Y is above the floor
                double x = number(w, 1, 0), y = number(w, 2, 0), z = number(w, 3, 0);
                Stage.server("going there", (level, player) -> player.connection.teleport(0.5 + x, Stage.FLOOR + y, 0.5 + z, player.getYRot(), player.getXRot()));
                Stage.pause(4);
            }
            case "do" -> {
                String c = rest.startsWith("/") ? rest.substring(1) : rest;
                Stage.run(p -> Stage.command(c, true));
                Stage.pause(2);
            }
            case "camera" -> {
                Stage.Camera c = CAMERAS.get(word(w, 1));
                if (c == null) c = new Stage.Camera("own", number(w, 1, 0), number(w, 2, 0), number(w, 3, 0), number(w, 4, 2), number(w, 5, 1));
                Stage.camera(c, c == Stage.EYES);
                Stage.run(p -> Pixels.newBase());
                filmed = false;
            }
            case "film" -> {                                            // film TICKS [PICTURES PER TICK]
                int ticks = whole(w, 1, 40), pictures = whole(w, 2, 2);
                if (pictures != 1 && pictures != 2 && pictures != 4) throw new IllegalArgumentException("1, 2 or 4 pictures per tick");
                Stage.filmOver();
                if (!filmed) Stage.base();
                filmed = everFilmed = true;
                if (!slowed) Stage.speed(pictures);
                slowed = true;
                Stage.film("scene_" + scene + "_" + l.number, ticks, pictures);
                Stage.pause(1);
            }
            case "use" -> {
                if (rest.equals("down")) Stage.useDown();
                else if (rest.equals("up")) Stage.letGo();
                else Stage.use(whole(w, 1, 2));
            }
            case "attack" -> {
                Stage.run(p -> {
                    Stage.mc().gameRenderer.pick(1);                    // or it is what the camera saw, not the player
                    var hit = Stage.mc().hitResult;
                    if (Stage.target != null && (hit == null || hit.getType() != net.minecraft.world.phys.HitResult.Type.ENTITY)) {
                        Out.event("tried", "how", "line " + l.number + ", attack", "saw", "the crosshair was on no mob: put \"look target\" before it, or the target nearer than 3 blocks");
                    }
                });
                Stage.attack();
            }
            case "mine" -> Stage.mine(whole(w, 1, 40));
            case "hungry" -> {
                Stage.server("hungry", (level, player) -> {
                    player.getFoodData().setFoodLevel(6);
                    player.getFoodData().setSaturation(0);
                });
                Stage.pause(3);
            }
            case "click" -> {                                           // click SLOT [right|shift]: in an open menu, counted from 0
                int slot = whole(w, 1, 0);
                String how = w.length > 2 ? w[2] : "left";
                Stage.run(p -> {
                    if (slot >= p.containerMenu.slots.size()) {
                        bad(l.number, l.text, "the open menu has only " + p.containerMenu.slots.size() + " slots");
                        return;
                    }
                    Stage.mc().gameMode.handleInventoryMouseClick(p.containerMenu.containerId, slot, how.equals("right") ? 1 : 0,
                            how.equals("shift") ? net.minecraft.world.inventory.ClickType.QUICK_MOVE : net.minecraft.world.inventory.ClickType.PICKUP, p);
                });
                Stage.pause(3);
            }
            case "press" -> {                                           // press X Y: a click into an open screen, in GUI pixels from its middle
                double x = number(w, 1, 0), y = number(w, 2, 0);
                Stage.run(p -> {
                    Screen open = Stage.mc().screen;
                    if (open == null) {
                        bad(l.number, l.text, "no screen is open");
                        return;
                    }
                    open.mouseClicked(open.width / 2.0 + x, open.height / 2.0 + y, 0);
                    open.mouseReleased(open.width / 2.0 + x, open.height / 2.0 + y, 0);
                });
                Stage.pause(3);
            }
            case "charge" -> {                                          // until the attack bar is full
                Stage.until(() -> Stage.mc().player.getAttackStrengthScale(0) >= 1, 60);
                Stage.pause(1);
            }
            case "crit" -> {
                Stage.hold(Stage.mc().options.keyJump, true);
                Stage.until(() -> !Stage.mc().player.onGround(), 20);
                Stage.hold(Stage.mc().options.keyJump, false);
                Stage.until(() -> Stage.mc().player.getDeltaMovement().y < 0 && Stage.mc().player.fallDistance > 0.1f, 20);
                Stage.attack();
            }
            case "jump" -> {
                Stage.hold(Stage.mc().options.keyJump, true);
                Stage.pause(2);
                Stage.hold(Stage.mc().options.keyJump, false);
            }
            case "sneak", "sprint" -> {                                 // sneak on, sneak off
                KeyMapping k = w[0].equals("sneak") ? Stage.mc().options.keyShift : Stage.mc().options.keySprint;
                Stage.hold(k, !rest.equals("off"));
                Stage.pause(2);
            }
            case "walk" -> {                                            // walk forward 10
                var o = Stage.mc().options;
                KeyMapping k = switch (word(w, 1)) {
                    case "forward" -> o.keyUp;
                    case "back" -> o.keyDown;
                    case "left" -> o.keyLeft;
                    case "right" -> o.keyRight;
                    default -> throw new IllegalArgumentException("forward, back, left or right");
                };
                Stage.hold(k, true);
                Stage.pause(whole(w, 2, 10));
                Stage.hold(k, false);
            }
            case "key" -> {
                KeyMapping k = Arrays.stream(Stage.mc().options.keyMappings).filter(m -> m.getName().equals(word(w, 1)) || m.getName().endsWith("." + w[1])).findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("no key mapping of this name. The mod has: " + Tour.keys().stream().map(KeyMapping::getName).toList()));
                Stage.press(k, whole(w, 2, 2));
            }
            case "wait" -> Stage.pause(whole(w, 1, 10));
            case "picture" -> Stage.picture("scene_" + scene + "_" + word(w, 1), "PIC " + w[1]);
            case "close" -> {
                Stage.run(p -> {
                    p.closeContainer();
                    Stage.mc().setScreen(null);
                });
                Stage.pause(2);
            }
            case "call" -> call(w);
            case "expect" -> expect(scene, l, w);
            default -> throw new IllegalArgumentException("unknown word: " + w[0]);
        }
    }

    /** call server|client com.example.MyClass.method: a static method without arguments, or with the ServerPlayer or LocalPlayer. */
    private static void call(String[] w) {
        String side = word(w, 1), full = word(w, 2);
        int dot = full.lastIndexOf('.');
        Method found = null;
        try {
            for (Method m : Class.forName(full.substring(0, dot)).getDeclaredMethods()) {
                if (m.getName().equals(full.substring(dot + 1)) && m.getParameterCount() <= 1) found = m;
            }
        } catch (ClassNotFoundException ex) {
            throw new IllegalArgumentException("no class " + full.substring(0, dot));
        }
        if (found == null) throw new IllegalArgumentException("no static method with at most one argument: " + full);
        Method method = found;
        method.setAccessible(true);
        if (side.equals("server")) Stage.server("call " + full, (level, player) -> invoke(method, player));
        else Stage.run(p -> {
            try {
                invoke(method, p);
            } catch (Exception ex) {
                Out.thrown("call " + full, ex.getCause() == null ? ex : ex.getCause());
            }
        });
    }

    private static void invoke(Method m, Object player) throws Exception {
        if (m.getParameterCount() == 0) m.invoke(null);
        else m.invoke(null, player);
    }

    private static void expect(String scene, Line l, String[] w) {
        boolean not = word(w, 1).equals("not") || w[1].equals("no");
        String what = word(w, not ? 2 : 1), arg = String.join(" ", Arrays.asList(w).subList(not ? 3 : 2, w.length)).replaceAll("^\"|\"$", "");
        Set<String> kinds = Set.of("drawn", "hurt", "wounded", "dead", "fire", "moved", "pushed", "particles", "sound", "entity", "effect", "gives", "screen", "text", "cooldown", "block", "item");
        if (!kinds.contains(what)) throw new IllegalArgumentException("expect knows: " + String.join(", ", kinds.stream().sorted().toList()));
        if (Set.of("entity", "sound", "screen", "text", "effect", "gives", "block", "item").contains(what) && arg.isEmpty()) throw new IllegalArgumentException("a name is missing after " + what);
        double n = arg.matches("[0-9.]+") ? Double.parseDouble(arg) : 0;
        if (what.equals("drawn")) {
            if (!everFilmed) throw new IllegalArgumentException("expect drawn needs a film line before it");
            Stage.until(Pixels::idle, 300);
        }
        boolean[] world = new boolean[1];
        String[] seen = {""};
        if (what.equals("block") || what.equals("item")) {
            Stage.server("looking for " + arg, (level, player) -> {
                String[] a = arg.split("\\s+");
                if (what.equals("block")) {                             // expect block ID X Y Z, from the stage's middle
                    var state = level.getBlockState(new BlockPos(Integer.parseInt(a[1]), Stage.FLOOR + Integer.parseInt(a[2]), Integer.parseInt(a[3])));
                    seen[0] = String.valueOf(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
                    world[0] = matches(seen[0], a[0]);
                } else {
                    int count = 0;
                    for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                        var s = player.getInventory().getItem(i);
                        if (matches(String.valueOf(BuiltInRegistries.ITEM.getKey(s.getItem())), a[0])) count += s.getCount();
                    }
                    seen[0] = count + " of it";
                    world[0] = count >= (a.length > 1 ? Integer.parseInt(a[1]) : 1);
                }
            });
        }
        Stage.run(p -> {
            boolean is = switch (what) {
                case "drawn" -> Pixels.peak * 100 >= (n > 0 ? n : 0.2);
                case "hurt" -> Watch.hurt > 0 && Watch.hurt >= n;
                case "wounded" -> Watch.playerHurt > 0 && Watch.playerHurt >= n;
                case "dead" -> Watch.died;
                case "fire" -> Watch.fire;
                case "moved" -> Watch.moved >= (n > 0 ? n : 0.3);
                case "pushed" -> Watch.targetMoved >= (n > 0 ? n : 0.3);
                case "particles" -> Watch.particles >= Math.max(1, n);
                case "sound" -> any(Watch.SOUNDS, arg);
                case "entity" -> any(Watch.ENTITIES, arg);
                case "effect" -> any(Watch.EFFECTS_TARGET, arg);
                case "gives" -> any(Watch.EFFECTS_PLAYER, arg);
                case "screen" -> Watch.SCREENS.stream().anyMatch(s -> s.endsWith(arg));
                case "text" -> Watch.TEXTS.stream().anyMatch(s -> s.contains(arg));
                case "cooldown" -> Watch.cooldownTicks > 0;
                default -> world[0];
            };
            boolean ok = is != not;
            String line = Watch.line(true), saw = (line.isEmpty() ? "nothing" : line) + String.format(Locale.ROOT, "; at most %.2f percent of the picture changed", Pixels.peak * 100) + (seen[0].isEmpty() ? "" : "; found " + seen[0]);
            Out.event("expect", "line", l.number, "text", l.text, "ok", ok, "saw", saw);
            if (!ok) Out.finding("error", "expect/" + scene + "/" + l.text.replaceAll("\\s+", " "), "scene " + scene + ": " + l.text + " did not come true", "seen instead: " + saw);
        });
    }

    private static boolean matches(String id, String wanted) {
        return id.equals(wanted) || id.equals(Out.MOD + ":" + wanted) || id.equals("minecraft:" + wanted);
    }

    private static boolean any(Set<String> all, String wanted) {
        return all.stream().anyMatch(s -> matches(s, wanted));
    }
}
