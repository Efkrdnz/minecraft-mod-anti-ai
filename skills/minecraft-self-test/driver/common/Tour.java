package selftest.driver;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Finds everything the mod registered, checks what a machine can check, and tries each thing once on the stage. */
final class Tour {
    private Tour() {
    }

    static void plan() {
        String only = Out.env("SELFTEST_ONLY", "");
        List<Runnable> units = new ArrayList<>();
        Stage.unit("inventory", Tour::inventory);
        if (!Out.env("SELFTEST_TOUR", "1").equals("0")) {
            List<Item> items = ours(BuiltInRegistries.ITEM);
            for (int i = 0; i < items.size(); i += IconPage.PER_PAGE) {
                List<Item> page = items.subList(i, Math.min(items.size(), i + IconPage.PER_PAGE));
                String name = "icons:" + (i / IconPage.PER_PAGE + 1);
                Stage.unit(name, () -> {
                    Stage.run(p -> Stage.mc().setScreen(new IconPage(page)));
                    Stage.pause(5);
                    Stage.picture(name, "ICONS");
                    Stage.run(p -> Stage.mc().setScreen(null));
                });
            }
            for (Item item : items) if (special(item)) Stage.unit("item:" + BuiltInRegistries.ITEM.getKey(item), () -> item(item));
            for (Block block : ours(BuiltInRegistries.BLOCK)) if (!(block instanceof LiquidBlock)) Stage.unit("block:" + BuiltInRegistries.BLOCK.getKey(block), () -> block(block));
            for (EntityType<?> type : ours(BuiltInRegistries.ENTITY_TYPE)) Stage.unit("entity:" + BuiltInRegistries.ENTITY_TYPE.getKey(type), () -> entity(type));
            for (MobEffect effect : ours(BuiltInRegistries.MOB_EFFECT)) Stage.unit("effect:" + BuiltInRegistries.MOB_EFFECT.getKey(effect), () -> effect(BuiltInRegistries.MOB_EFFECT.getKey(effect)));
            for (KeyMapping key : keys()) Stage.unit("key:" + key.getName(), () -> key(key));
        }
        Scenes.plan();
        if (!only.isBlank()) Stage.keep(only);
    }

    static <T> List<T> ours(Registry<T> registry) {
        List<T> all = new ArrayList<>();
        for (T t : registry) if (registry.getKey(t).getNamespace().equals(Out.MOD)) all.add(t);
        return all;
    }

    /** The mod's own keys: their name or category holds the mod id, or it is neither Minecraft's nor the loader's. */
    static List<KeyMapping> keys() {
        List<KeyMapping> all = new ArrayList<>();
        for (KeyMapping k : Stage.mc().options.keyMappings) {
            if (k.getName().contains(Out.MOD) || k.getCategory().contains(Out.MOD)) all.add(k);
        }
        return all;
    }

    /** Items that do something of their own. The others are on the icon pages only. */
    private static boolean special(Item item) {
        if (item instanceof BlockItem || item instanceof SpawnEggItem) return false;
        return !item.getClass().getName().startsWith("net.minecraft.") || Equipable.get(new ItemStack(item)) != null || new ItemStack(item).getUseAnimation() != net.minecraft.world.item.UseAnim.NONE;
    }

    /** Does the item's class have its own version of this method? */
    static boolean overrides(Object thing, String method) {
        for (Class<?> c = thing.getClass(); c != null && !c.getName().startsWith("net.minecraft"); c = c.getSuperclass()) {
            for (var m : c.getDeclaredMethods()) if (m.getName().equals(method) && !m.isBridge()) return true;
        }
        return false;
    }

    // ---------------------------------------------------------------- without a picture

    private static void inventory() {
        Stage.run(p -> {
            count("item", BuiltInRegistries.ITEM);
            count("block", BuiltInRegistries.BLOCK);
            count("entity", BuiltInRegistries.ENTITY_TYPE);
            count("block entity", BuiltInRegistries.BLOCK_ENTITY_TYPE);
            count("effect", BuiltInRegistries.MOB_EFFECT);
            count("potion", BuiltInRegistries.POTION);
            count("particle", BuiltInRegistries.PARTICLE_TYPE);
            count("sound", BuiltInRegistries.SOUND_EVENT);
            count("menu", BuiltInRegistries.MENU);
            count("attribute", BuiltInRegistries.ATTRIBUTE);
            Out.event("count", "what", "key", "n", keys().size(), "names", String.join(" ", keys().stream().map(KeyMapping::getName).toList()));
        });
        Stage.run(p -> names());
        Stage.run(p -> models());
        Stage.run(p -> icons());
        Stage.run(p -> sounds());
        Stage.run(p -> renderers());
        Stage.run(p -> tabs());
        Stage.server("reading the data packs", (level, player) -> data(player.server));
    }

    private static <T> void count(String what, Registry<T> registry) {
        List<String> names = ours(registry).stream().map(t -> registry.getKey(t).getPath()).toList();
        Out.event("count", "what", what, "n", names.size(), "names", String.join(" ", names));
    }

    private static boolean raw(String shown, String key) {
        return shown.equals(key) || shown.contains(key);
    }

    private static void name(String what, String key, Component shown) {
        if (raw(shown.getString(), key)) Out.finding("error", "name/" + key, what + " has no name: the game shows \"" + shown.getString() + "\"", "missing key in lang/en_us.json: " + key);
    }

    private static void names() {
        for (Item i : ours(BuiltInRegistries.ITEM)) {
            try {
                ItemStack s = new ItemStack(i);
                name("item " + BuiltInRegistries.ITEM.getKey(i), s.getDescriptionId(), s.getHoverName());
                List<Component> lines = net.minecraft.client.gui.screens.Screen.getTooltipFromItem(Stage.mc(), s);
                for (Component line : lines.subList(Math.min(1, lines.size()), lines.size())) {
                    if (line.getString().matches(".*\\b(item|block|tooltip|text|desc|gui|" + Out.MOD + ")\\." + "[a-z0-9_.]*" + Out.MOD + "[a-z0-9_.]*.*")) {
                        Out.finding("error", "tooltip/" + BuiltInRegistries.ITEM.getKey(i), "tooltip shows a raw key: " + line.getString(), "missing in lang/en_us.json");
                    }
                }
            } catch (Throwable ex) {
                Out.thrown("tooltip of " + BuiltInRegistries.ITEM.getKey(i), ex);
            }
        }
        for (Block b : ours(BuiltInRegistries.BLOCK)) name("block " + BuiltInRegistries.BLOCK.getKey(b), b.getDescriptionId(), b.getName());
        for (EntityType<?> t : ours(BuiltInRegistries.ENTITY_TYPE)) name("entity " + BuiltInRegistries.ENTITY_TYPE.getKey(t), t.getDescriptionId(), t.getDescription());
        for (MobEffect e : ours(BuiltInRegistries.MOB_EFFECT)) name("effect " + BuiltInRegistries.MOB_EFFECT.getKey(e), e.getDescriptionId(), e.getDisplayName());
        for (KeyMapping k : keys()) {
            name("key", k.getName(), Component.translatable(k.getName()));
            name("key category", k.getCategory(), Component.translatable(k.getCategory()));
            for (KeyMapping other : Stage.mc().options.keyMappings) {
                if (other != k && !k.isUnbound() && other.same(k)) {
                    Out.finding("look", "key-clash/" + k.getName(), "key " + k.getTranslatedKeyMessage().getString() + " of " + k.getName() + " is also " + other.getName(), "pick a free default key");
                }
            }
        }
    }

    private static void models() {
        BakedModel missing = Stage.mc().getModelManager().getMissingModel();
        for (Item i : ours(BuiltInRegistries.ITEM)) {
            String id = String.valueOf(BuiltInRegistries.ITEM.getKey(i));
            BakedModel m = Stage.mc().getItemRenderer().getItemModelShaper().getItemModel(i);
            if (m == null || m == missing) {
                Out.finding("error", "item-model/" + id, "item " + id + " has no model, it shows as a purple and black cube", "assets/" + Out.MOD + "/models/item/" + id.substring(id.indexOf(':') + 1) + ".json is missing or broken, see the log");
                continue;
            }
            textures(m, null, "item-texture/" + id, "item " + id);
            for (ItemOverrides.BakedOverride o : m.getOverrides().getOverrides()) {
                if (overrideModel(o) == missing) Out.finding("error", "item-model/" + id + "/override", "one of the overrides of item " + id + " has no model", "see \"overrides\" in its model file");
            }
        }
        var shaper = Stage.mc().getBlockRenderer().getBlockModelShaper();
        for (Block b : ours(BuiltInRegistries.BLOCK)) {
            String id = String.valueOf(BuiltInRegistries.BLOCK.getKey(b));
            int bad = 0, all = 0;
            BlockState first = null;
            for (BlockState s : b.getStateDefinition().getPossibleStates()) {
                if (s.getRenderShape() != RenderShape.MODEL) continue;
                all++;
                BakedModel m = shaper.getBlockModel(s);
                if (m == missing) {
                    bad++;
                    if (first == null) first = s;
                } else textures(m, s, "block-texture/" + id, "block " + id);
            }
            if (bad > 0) Out.finding("error", "block-model/" + id, "block " + id + " has no model in " + bad + " of " + all + " states, it shows as a purple and black cube", "first: " + first + ". Look at blockstates/" + id.substring(id.indexOf(':') + 1) + ".json and the model it names");
        }
    }

    private static Object overrideModel(ItemOverrides.BakedOverride o) {
        try {
            var f = o.getClass().getDeclaredField("model");
            f.setAccessible(true);
            return f.get(o);
        } catch (ReflectiveOperationException ex) {
            return null;
        }
    }

    private static void icons() {
        for (MobEffect e : ours(BuiltInRegistries.MOB_EFFECT)) {
            ResourceLocation id = BuiltInRegistries.MOB_EFFECT.getKey(e);
            String path = "textures/mob_effect/" + id.getPath() + ".png";
            if (Stage.mc().getResourceManager().getResource(Stage.id(id.getNamespace() + ":" + path)).isEmpty()) {
                Out.finding("error", "effect-icon/" + id, "effect " + id + " has no icon, it shows purple and black in the corner and the inventory", "assets/" + id.getNamespace() + "/" + path);
            }
        }
    }

    private static final Set<String> SAID = new HashSet<>();

    private static void textures(BakedModel model, BlockState state, String id, String what) {
        if (model.isCustomRenderer() || !SAID.add(id + System.identityHashCode(model))) return;
        List<TextureAtlasSprite> all = new ArrayList<>();
        try {
            for (int d = -1; d < 6; d++) {
                for (BakedQuad q : model.getQuads(state, d < 0 ? null : Direction.values()[d], RandomSource.create(1))) all.add(q.getSprite());
            }
            all.add(model.getParticleIcon());
        } catch (Throwable ex) {
            return;                                                     // a model that needs more than this; the picture will show it
        }
        for (TextureAtlasSprite s : all) {
            if (s != null && s.contents().name().equals(MissingTextureAtlasSprite.getLocation()) && SAID.add(id)) {
                Out.finding("error", id, what + " has a missing texture", "its model names a picture that is not there; the log says which: \"Missing textures in model\"");
            }
        }
    }

    private static void sounds() {
        for (SoundEvent s : ours(BuiltInRegistries.SOUND_EVENT)) {
            ResourceLocation id = s.getLocation();
            var events = Stage.mc().getSoundManager().getSoundEvent(id);
            if (events == null) Out.finding("error", "sound/" + id, "sound " + id + " is registered but not in sounds.json: it will be silent", "assets/" + id.getNamespace() + "/sounds.json");
            else if (events.getWeight() == 0) Out.finding("error", "sound/" + id, "sound " + id + " has no file that could be loaded", "see the entry in sounds.json and the .ogg it names");
            else if (events.getSubtitle() == null) Out.finding("note", "subtitle/" + id, "sound " + id + " has no subtitle", "\"subtitle\" in sounds.json");
        }
    }

    private static void renderers() {
        for (EntityType<?> t : ours(BuiltInRegistries.ENTITY_TYPE)) {
            String id = String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(t));
            try {
                Entity e = t.create(Stage.mc().level);
                if (e == null) continue;
                var renderer = Stage.mc().getEntityRenderDispatcher().getRenderer(e);
                if (renderer == null) {
                    Out.finding("error", "renderer/" + id, "entity " + id + " has no renderer: the game crashes when one comes into view", "register it in EntityRenderersEvent.RegisterRenderers");
                    continue;
                }
                @SuppressWarnings({"unchecked", "rawtypes"}) ResourceLocation texture = ((net.minecraft.client.renderer.entity.EntityRenderer) renderer).getTextureLocation(e);
                if (texture != null && texture.getNamespace().equals(Out.MOD) && !renderer.getClass().getName().contains("NoopRenderer") && Stage.mc().getResourceManager().getResource(texture).isEmpty()) {
                    Out.finding("error", "entity-texture/" + id, "the texture of entity " + id + " is not there: " + texture, "it shows purple and black");
                }
            } catch (Throwable ex) {
                Out.thrown("making entity " + id + (t.getCategory() != MobCategory.MISC && !DefaultAttributes.hasSupplier(t) ? " (no attributes registered: EntityAttributeCreationEvent)" : ""), ex);
            }
        }
    }

    private static void tabs() {
        Set<Item> shown = new HashSet<>();
        try {
            CreativeModeTabs.tryRebuildTabContents(Stage.mc().level.enabledFeatures(), true, Stage.mc().level.registryAccess());
            for (CreativeModeTab tab : BuiltInRegistries.CREATIVE_MODE_TAB) {
                ResourceLocation id = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
                boolean own = id != null && id.getNamespace().equals(Out.MOD);
                String title = tab.getDisplayName().getString();
                if (own && title.matches("itemGroup\\.\\S+|\\S*\\." + Out.MOD + "\\S*")) Out.finding("error", "name/tab/" + id, "creative tab " + id + " has no name: the game shows \"" + title + "\"", "missing in lang/en_us.json");
                if (own && tab.getDisplayItems().isEmpty()) Out.finding("error", "tab/" + id, "creative tab " + id + " is empty", "displayItems adds nothing");
                if (tab.getType() == CreativeModeTab.Type.SEARCH) continue;
                for (ItemStack s : tab.getDisplayItems()) shown.add(s.getItem());
            }
        } catch (Throwable ex) {
            Out.thrown("filling the creative tabs", ex);
            return;
        }
        Set<String> hidden = new TreeSet<>();
        for (Item i : ours(BuiltInRegistries.ITEM)) if (!shown.contains(i)) hidden.add(BuiltInRegistries.ITEM.getKey(i).getPath());
        if (!hidden.isEmpty()) Out.finding("look", "tab/not-listed", hidden.size() + " items are in no creative tab: " + String.join(", ", hidden), "fine when it is meant so");
    }

    /** Names of what the server really loaded. The report compares them with the files. */
    private static void data(MinecraftServer server) {
        Out.event("loaded", "what", "recipe", "names", String.join(" ", server.getRecipeManager().getRecipeIds().filter(r -> r.getNamespace().equals(Out.MOD)).map(ResourceLocation::getPath).toList()));
        Out.event("loaded", "what", "advancement", "names", String.join(" ", Ver.advancements(server).stream().filter(r -> r.getNamespace().equals(Out.MOD)).map(ResourceLocation::getPath).toList()));
        for (Block b : ours(BuiltInRegistries.BLOCK)) {
            String id = String.valueOf(BuiltInRegistries.BLOCK.getKey(b));
            if (b.asItem() != Items.AIR && Ver.noLoot(server, b)) {
                Out.finding("error", "loot/" + id, "block " + id + " has no loot table: it drops nothing when it is broken", "expected: " + Ver.lootPath(b));
            }
            boolean tool = b.defaultBlockState().requiresCorrectToolForDrops(), mineable = false;
            for (var tag : List.of(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE, net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE, net.minecraft.tags.BlockTags.MINEABLE_WITH_SHOVEL, net.minecraft.tags.BlockTags.MINEABLE_WITH_HOE)) {
                mineable |= b.defaultBlockState().is(tag);
            }
            if (tool && !mineable) Out.finding("error", "tool/" + id, "block " + id + " asks for the right tool, but is in no mineable tag: no tool gets a drop", "data/minecraft/tags/" + Ver.BLOCK_TAGS + "/mineable/pickaxe.json");
        }
        for (EntityType<?> t : ours(BuiltInRegistries.ENTITY_TYPE)) {
            if (t.getCategory() != MobCategory.MISC && Ver.noLoot(server, t)) Out.finding("note", "loot/entity/" + BuiltInRegistries.ENTITY_TYPE.getKey(t), "entity " + BuiltInRegistries.ENTITY_TYPE.getKey(t) + " has no loot table, it drops nothing", "fine when it is meant so");
        }
        Set<String> commands = new TreeSet<>();
        for (var node : server.getCommands().getDispatcher().getRoot().getChildren()) if (foreign(node, 0)) commands.add("/" + node.getName());
        if (!commands.isEmpty()) Out.event("count", "what", "command", "n", commands.size(), "names", String.join(" ", commands));
    }

    private static boolean foreign(com.mojang.brigadier.tree.CommandNode<?> node, int depth) {
        if (node.getCommand() != null) {
            String c = node.getCommand().getClass().getName();
            return !c.startsWith("net.minecraft") && !c.startsWith("net.neoforged") && !c.startsWith("com.mojang");
        }
        if (depth > 6) return false;
        for (var child : node.getChildren()) if (foreign(child, depth + 1)) return true;
        return false;
    }

    // ---------------------------------------------------------------- on the stage

    private static void item(Item item) {
        String name = "item_" + BuiltInRegistries.ITEM.getKey(item).getPath();
        ItemStack stack = new ItemStack(item);
        Equipable worn = Equipable.get(stack);
        Stage.clear();
        if (worn != null && worn.getEquipmentSlot().isArmor()) {
            Stage.server("putting it on", (level, player) -> player.setItemSlot(worn.getEquipmentSlot(), new ItemStack(item)));
            Stage.pause(6);
            Stage.camera(Stage.FRONT, false);
            Stage.picture(name + "_front", "WORN FRONT");
            Stage.camera(Stage.BEHIND, false);
            Stage.picture(name + "_behind", "WORN BEHIND");
            Stage.sheet(name);
            return;
        }
        boolean ownUse = overrides(item, "use") || overrides(item, "useOn") || overrides(item, "releaseUsing") || overrides(item, "finishUsingItem");
        Stage.give(item, 0);
        Stage.target(EntityType.HUSK, 6, 200, false);
        Stage.pause(8);
        int hold = Math.max(5, Math.min(40, heldTicks(stack) + 5));
        if (ownUse || stack.getUseAnimation() != net.minecraft.world.item.UseAnim.NONE) {
            Stage.base();
            Stage.run(p -> Watch.reset());
            Stage.film(name + "_use", hold + 26, 1);
            Stage.pause(2);
            Stage.use(hold);
            Stage.filmOver();
            until(Pixels::idle);
            Stage.run(p -> {
                String saw = Watch.line(true);
                Out.event("tried", "how", "right click", "saw", saw, "peak", Math.round(Pixels.peak * 10000) / 10000.0);
                if (ownUse && saw.isEmpty() && Pixels.peak < 0.01) {
                    Out.finding("look", "nothing/" + Out.unit + "/use", "right click with " + Out.unit.substring(5) + " did nothing that could be seen or measured", "its class has its own use code. It may need a condition: then write a scene");
                }
            });
        }
        // once more from the side: what others see
        if (ownUse) {
            Stage.server("cooldown away", (level, player) -> player.getCooldowns().removeCooldown(item));
            Stage.moveTarget(6);
            Stage.camera(Stage.SIDE, false);
            Stage.base();
            Stage.film(name + "_side", hold + 26, 1);
            Stage.pause(2);
            Stage.use(hold);
            Stage.filmOver();
            Stage.camera(Stage.EYES, true);
            // and sneaking into the empty air: code that takes a target for granted breaks here
            Stage.server("cooldown away", (level, player) -> {
                player.getCooldowns().removeCooldown(item);
                if (Stage.target != null) Stage.target.teleportTo(30, Stage.FLOOR, -30);
            });
            Stage.hold(Stage.mc().options.keyShift, true);
            Stage.pause(4);
            Stage.base();
            Stage.run(p -> Watch.reset());
            Stage.film(name + "_air", hold + 14, 1);
            Stage.pause(2);
            Stage.use(hold);
            Stage.filmOver();
            Stage.hold(Stage.mc().options.keyShift, false);
            Stage.run(p -> Out.event("tried", "how", "sneaking, no target", "saw", Watch.line(true)));
        }
        // a hit: for weapons, and for everything that has no use of its own
        if (overrides(item, "hurtEnemy") || overrides(item, "onLeftClickEntity") || overrides(item, "onEntitySwing") || !ownUse) {
            Stage.server("back to the middle", (level, player) -> {
                player.getCooldowns().removeCooldown(item);
                player.teleportTo(level, 0.5, Stage.FLOOR, 0.5, 0, 6);
            });
            Stage.run(p -> {
                if (Stage.mc().screen != null) Stage.mc().setScreen(null);
            });
            Stage.target(EntityType.HUSK, 2.4, 200, false);
            Stage.lookAtTarget();
            Stage.pause(24);                                            // a full attack charge
            Stage.base();
            Stage.run(p -> Watch.reset());
            Stage.film(name + "_hit", 24, 1);
            Stage.pause(2);
            Stage.attack();
            Stage.filmOver();
            Stage.run(p -> {
                Out.event("tried", "how", "hit", "saw", Watch.line(true));
                if (Watch.hurt == 0) Out.finding("look", "nothing/" + Out.unit + "/hit", "a hit with this item took no health from a husk", "wanted for a tool, wrong for a weapon");
            });
        }
        Stage.sheet(name);
    }

    private static void until(java.util.function.BooleanSupplier done) {
        Stage.until(done, 300);
    }

    private static int heldTicks(ItemStack stack) {
        try {
            return Ver.useDuration(stack, Stage.mc().player);
        } catch (Throwable ex) {
            return 0;
        }
    }

    private static void block(Block block) {
        String id = String.valueOf(BuiltInRegistries.BLOCK.getKey(block)), name = "block_" + BuiltInRegistries.BLOCK.getKey(block).getPath();
        BlockPos at = new BlockPos(0, Stage.FLOOR, 3);
        Stage.clear();
        Stage.base();
        Stage.server("placing it", (level, player) -> level.setBlock(at, block.defaultBlockState(), 3));
        Stage.pause(8);
        Stage.picture(name, "PLACED");
        until(Pixels::idle);
        Stage.server("asking the server for it", (level, player) -> {
            BlockState now = level.getBlockState(at);
            if (!now.is(block)) Out.finding("look", "block-gone/" + id, "block " + id + " did not stay where it was placed, now " + now, "canSurvive or neighborChanged; it may need a certain ground");
        });
        Stage.run(p -> {
            if (block.defaultBlockState().getRenderShape() != RenderShape.INVISIBLE && Pixels.peak < 0.001) Out.finding("look", "invisible/" + id, "block " + id + " cannot be seen after it was placed", "share of the picture that changed: " + Pixels.peak);
        });
        Stage.run(p -> p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(at)));
        Stage.pause(3);
        Stage.run(p -> {
            Watch.reset();
            Stage.mc().gameMode.useItemOn(p, net.minecraft.world.InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at).add(0, 0, -0.5), Direction.NORTH, at, false));
        });
        Stage.pause(10);
        Stage.run(p -> {
            boolean open = Stage.mc().screen != null;
            String saw = Watch.line(false);
            if (!saw.isEmpty()) Out.event("tried", "how", "right click", "saw", saw);
            if (!open && saw.isEmpty() && (overrides(block, "use") || overrides(block, "useWithoutItem"))) Out.finding("look", "nothing/" + Out.unit + "/use", "right click on " + Out.unit.substring(6) + " did nothing that could be measured", "its class has its own use code. Look at the picture");
        });
        Stage.picture(name + "_used", "RIGHT CLICKED");
        Stage.run(p -> {
            if (Stage.mc().screen != null) {
                p.closeContainer();
                Stage.mc().setScreen(null);
            }
        });
        Stage.server("ticking and breaking it", (level, player) -> {
            BlockState s = level.getBlockState(at);
            if (!s.is(block)) return;
            if (s.isRandomlyTicking()) for (int i = 0; i < 20 && level.getBlockState(at).is(block); i++) level.getBlockState(at).randomTick(level, at, level.random);
            if (level.getBlockState(at).is(block)) block.stepOn(level, at, s, player);
            Stage.ownSpawn = true;
            level.destroyBlock(at, true, player);
            Stage.ownSpawn = false;
        });
        Stage.pause(6);
        Stage.picture(name + "_broken", "BROKEN");
        Stage.sheet(name);
    }

    private static void entity(EntityType<?> type) {
        String id = String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(type)), name = "entity_" + BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
        boolean[] skip = new boolean[1];
        int[] number = {-1};
        Stage.clear();
        Stage.run(p -> {
            Entity e = type.create(p.level());                          // a missing renderer was reported before; summoning it would only crash the game
            skip[0] = e == null || Stage.mc().getEntityRenderDispatcher().getRenderer(e) == null;
        });
        double far = Math.max(5, type.getWidth() * 2 + 3), away = 1.4 + 1.3 * Math.max(type.getHeight(), type.getWidth());
        Stage.camera(new Stage.Camera("side", away * 0.85, type.getHeight() * 0.7 + 0.5, far - away * 0.6, far, type.getHeight() * 0.5), false);
        Stage.base();
        Stage.film(name, 56, 1);
        Stage.server("summoning it", (level, player) -> {
            if (skip[0]) return;
            Entity e = type.create(level);
            e.moveTo(0.5, Stage.FLOOR + 0.05 + (e instanceof LivingEntity ? 0 : 1), 0.5 + far, 125, 0);      // it shows the camera its face
            e.setYBodyRot(125);
            e.setYHeadRot(125);
            if (e instanceof LivingEntity living) living.yBodyRotO = living.yHeadRotO = 125;
            Stage.ownSpawn = true;
            level.addFreshEntity(e);
            Stage.ownSpawn = false;
            number[0] = e.getId();
        });
        Stage.pause(20);
        boolean[] hidden = new boolean[1];
        Stage.server("asking the server for it", (level, player) -> {
            Entity e = level.getEntity(number[0]);
            hidden[0] = e != null && e.isInvisible();
            if (!skip[0]) Out.event("tried", "how", "summon", "saw", (e == null ? "gone after 20 ticks" : String.format(java.util.Locale.ROOT, "after 20 ticks %.1f blocks away and %.1f above the floor",
                    e.position().distanceTo(new Vec3(0.5, e.getY(), 0.5 + far)), e.getY() - Stage.FLOOR)) + "; " + Watch.line(false));
            if (e instanceof LivingEntity living) living.hurt(level.damageSources().playerAttack(player), 1);
        });
        Stage.pause(12);
        Stage.server("killing it", (level, player) -> {
            if (level.getEntity(number[0]) instanceof LivingEntity living && !living.hurt(level.damageSources().playerAttack(player), Float.MAX_VALUE)) {
                Out.finding("look", "immortal/" + id, "entity " + id + " takes no damage from a player", "fine when it is meant so");
            }
        });
        Stage.filmOver();
        until(Pixels::idle);
        Stage.run(p -> {
            if (!skip[0] && !hidden[0] && Pixels.peak < 0.0015) Out.finding("look", "invisible/" + id, "entity " + id + " was summoned and nothing of it can be seen", "share of the picture that changed: " + Pixels.peak);
        });
        Stage.sheet(name);
        Stage.afterwards();
    }

    private static void effect(ResourceLocation id) {
        String name = "effect_" + id.getPath();
        Stage.clear();
        Stage.target(EntityType.HUSK, 4, 200, false);
        Stage.base();
        Stage.film(name, 50, 1);
        Stage.run(p -> {
            Stage.command("effect give @s " + id + " 30 0", true);
            Stage.command("effect give @e[type=husk] " + id + " 30 0", true);
        });
        Stage.filmOver();
        Stage.run(p -> Out.event("tried", "how", "on player and husk", "saw", Watch.line(true)));
        Stage.server("taking it off", (level, player) -> player.removeAllEffects());
        Stage.pause(5);
        Stage.picture(name + "_after", "TAKEN OFF");
        Stage.sheet(name);
    }

    private static void key(KeyMapping key) {
        String name = "key_" + key.getName();
        Stage.clear();
        Stage.target(EntityType.HUSK, 5, 200, false);
        Stage.base();
        Stage.film(name, 40, 1);
        Stage.pause(2);
        Stage.press(key, 5);
        Stage.filmOver();
        until(Pixels::idle);
        Stage.run(p -> {
            String saw = Watch.line(true);
            Out.event("tried", "how", "pressed", "saw", saw, "peak", Pixels.peak);
            if (saw.isEmpty() && Pixels.peak < 0.004) Out.finding("look", "nothing/" + Out.unit, "the key " + Out.unit.substring(4) + " did nothing that could be seen or measured", "it may need an item or a state first: then write a scene");
        });
        Stage.sheet(name);
    }
}
