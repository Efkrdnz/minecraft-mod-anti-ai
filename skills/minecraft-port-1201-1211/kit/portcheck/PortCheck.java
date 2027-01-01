package @PACKAGE@.portcheck;

import com.mojang.logging.LogUtils;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
/*N*/import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
/*F*/import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
/*F*/import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
/*F*/import net.minecraftforge.common.capabilities.ForgeCapabilities;
/*F*/import net.minecraftforge.common.util.FakePlayerFactory;
/*F*/import net.minecraftforge.gametest.GameTestHolder;
/*F*/import net.minecraftforge.gametest.PrefixGameTestTemplate;
/*F*/import net.minecraftforge.items.IItemHandler;
/*N*/import net.neoforged.neoforge.capabilities.Capabilities;
/*N*/import net.neoforged.neoforge.common.util.FakePlayerFactory;
/*N*/import net.neoforged.neoforge.gametest.GameTestHolder;
/*N*/import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
/*N*/import net.neoforged.neoforge.items.IItemHandler;
import org.slf4j.Logger;

/**
 * Lists everything the mod adds, with its numbers, and uses each thing once. The same class runs in the old mod and in the port,
 * so the two lists can be compared. Only for the check: the script takes it out again.
 */
@GameTestHolder("@MODID@")
@PrefixGameTestTemplate(false)
public class PortCheck {
    private static final String MOD = "@MODID@";
    private static final Logger LOG = LogUtils.getLogger();
    private static final TreeSet<String> LIST = new TreeSet<>();
    private static final List<String> PROBLEMS = new ArrayList<>();
    private static ServerLevel level;
    private static ServerPlayer player;

    private interface Job {
        void run() throws Exception;
    }

    @GameTest(template = "portcheck", timeoutTicks = 2400)
    public static void portcheck(GameTestHelper helper) {
        level = helper.getLevel();
        player = FakePlayerFactory.getMinecraft(level);
        BlockPos spot = helper.absolutePos(new BlockPos(4, 2, 4));
        player.setPos(spot.getX() + 2.5, spot.getY(), spot.getZ() + 0.5);
        safely("registries", PortCheck::registries);
        safely("recipes", PortCheck::recipes);
        safely("data", PortCheck::data);
        safely("enchantments", PortCheck::enchantments);
        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (id.getNamespace().equals(MOD)) safely("item " + id, () -> item(id, item));
        }
        for (Block block : BuiltInRegistries.BLOCK) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            if (id.getNamespace().equals(MOD)) safely("block " + id, () -> block(id, block, spot));
        }
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (id.getNamespace().equals(MOD)) safely("entity " + id, () -> entity(id, type, spot));
        }
        for (MobEffect effect : BuiltInRegistries.MOB_EFFECT) {
            ResourceLocation id = BuiltInRegistries.MOB_EFFECT.getKey(effect);
            if (id.getNamespace().equals(MOD)) safely("effect " + id, () -> effect(id, effect));
        }
        for (Potion potion : BuiltInRegistries.POTION) {
            ResourceLocation id = BuiltInRegistries.POTION.getKey(potion);
            if (id.getNamespace().equals(MOD)) safely("potion " + id, () -> potion(id, potion));
        }
        safely("the mod's own test", () -> PortProbe.run(level, player, spot, (name, value) -> line("probe", name, value instanceof Float || value instanceof Double
                ? String.format(Locale.ROOT, "%.3f", ((Number) value).doubleValue()) : value)));
        helper.runAfterDelay(100, () -> {                                        // things that only break while they tick
            write("portcheck-inventory.txt", LIST);
            write("portcheck-problems.txt", PROBLEMS);
            LOG.info("[portcheck] {} lines, {} problems", LIST.size(), PROBLEMS.size());
            if (PROBLEMS.isEmpty()) helper.succeed();
            else helper.fail(PROBLEMS.size() + " problems, see portcheck-problems.txt");
        });
    }

    private static void registries() {
        level.registryAccess().registries().forEach(entry -> {
            Registry<?> registry = entry.value();
            for (ResourceLocation id : registry.keySet()) {
                if (id.getNamespace().equals(MOD)) line("id", entry.key().location().getPath(), id);
            }
        });
        level.getServer().getCommands().getDispatcher().getRoot().getChildren().forEach(node -> line("command", node.getName(), ""));
    }

    private static void recipes() {
/*F*/        for (Recipe<?> recipe : level.getServer().getRecipeManager().getRecipes()) {
/*F*/            ResourceLocation id = recipe.getId();
/*N*/        for (var holder : level.getServer().getRecipeManager().getRecipes()) {
/*N*/            Recipe<?> recipe = holder.value();
/*N*/            ResourceLocation id = holder.id();
            if (!id.getNamespace().equals(MOD)) continue;
            line("recipe", id, "type=" + BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType()) + " result=" + name(recipe.getResultItem(level.registryAccess()))
                    + " ingredients=" + recipe.getIngredients().stream().filter(i -> !i.isEmpty()).map(i -> String.valueOf(i.getItems().length)).toList());
/*F*/            safely("recipe " + id + " over the network", () -> {
/*F*/                FriendlyByteBuf buffer = new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
/*F*/                new net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket(List.of(recipe)).write(buffer);
/*F*/                new net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket(buffer);
/*F*/            });
/*N*/            safely("recipe " + id + " over the network", () -> {
/*N*/                RegistryFriendlyByteBuf buffer = buffer();
/*N*/                net.minecraft.world.item.crafting.RecipeHolder.STREAM_CODEC.encode(buffer, holder);
/*N*/                net.minecraft.world.item.crafting.RecipeHolder.STREAM_CODEC.decode(buffer);
/*N*/            });
        }
    }

    private static void data() {
        var server = level.getServer();
/*F*/        for (ResourceLocation id : server.getLootData().getKeys(LootDataType.TABLE)) if (id.getNamespace().equals(MOD)) line("loot_table", id, "");
/*N*/        for (ResourceLocation id : server.reloadableRegistries().getKeys(Registries.LOOT_TABLE)) if (id.getNamespace().equals(MOD)) line("loot_table", id, "");
/*F*/        server.getAdvancements().getAllAdvancements().forEach(a -> { if (a.getId().getNamespace().equals(MOD)) line("advancement", a.getId(), "criteria=" + new TreeSet<>(a.getCriteria().keySet())); });
/*N*/        server.getAdvancements().getAllAdvancements().forEach(a -> { if (a.id().getNamespace().equals(MOD)) line("advancement", a.id(), "criteria=" + new TreeSet<>(a.value().criteria().keySet())); });
        for (ResourceLocation id : server.getFunctions().getFunctionNames()) if (id.getNamespace().equals(MOD)) line("function", id, "");
        for (BlockState state : List.of(Blocks.IRON_ORE.defaultBlockState())) line("game", "iron_ore", "drops=" + drops(state, null));
    }

    private static final List<Item> TRY_ON = List.of(Items.DIAMOND_SWORD, Items.DIAMOND_AXE, Items.DIAMOND_PICKAXE, Items.DIAMOND_HOE, Items.SHEARS, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE,
            Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, Items.ELYTRA, Items.CARVED_PUMPKIN, Items.SHIELD, Items.BOW, Items.CROSSBOW, Items.TRIDENT, Items.FISHING_ROD, Items.FLINT_AND_STEEL, Items.COMPASS);

    private static void enchantments() {
/*F*/        for (var enchantment : BuiltInRegistries.ENCHANTMENT) {
/*F*/            ResourceLocation id = BuiltInRegistries.ENCHANTMENT.getKey(enchantment);
/*N*/        for (var holder : level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).holders().toList()) {
/*N*/            var enchantment = holder.value();
/*N*/            ResourceLocation id = holder.key().location();
            if (!id.getNamespace().equals(MOD)) continue;
            List<String> costs = new ArrayList<>(), slots = new ArrayList<>(), on = new ArrayList<>(), table = new ArrayList<>(), against = new ArrayList<>();
            for (int i = 1; i <= enchantment.getMaxLevel(); i++) costs.add(enchantment.getMinCost(i) + "-" + enchantment.getMaxCost(i));
/*F*/            for (EquipmentSlot slot : enchantmentSlots(enchantment)) slots.add(slot.getName());
/*N*/            for (EquipmentSlot slot : EquipmentSlot.values()) if (slot != EquipmentSlot.BODY && enchantment.matchingSlot(slot)) slots.add(slot.getName());
            for (Item item : TRY_ON) {
                ItemStack stack = new ItemStack(item);
                String name = BuiltInRegistries.ITEM.getKey(item).getPath();
                if (enchantment.canEnchant(stack)) on.add(name);
/*F*/                if (enchantment.canApplyAtEnchantingTable(stack)) table.add(name);
/*N*/                if (stack.isPrimaryItemFor(holder)) table.add(name);
            }
/*F*/            for (var other : BuiltInRegistries.ENCHANTMENT) if (other != enchantment && !enchantment.isCompatibleWith(other)) against.add(BuiltInRegistries.ENCHANTMENT.getKey(other).toString());
/*N*/            for (var other : level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).holders().toList()) if (other != holder && !net.minecraft.world.item.enchantment.Enchantment.areCompatible(holder, other)) against.add(other.key().location().toString());
/*F*/            int weight = enchantment.getRarity().getWeight();
/*N*/            int weight = enchantment.getWeight();
/*F*/            boolean curse = enchantment.isCurse(), found = enchantment.isDiscoverable(), traded = enchantment.isTradeable(), inTable = found && !enchantment.isTreasureOnly();
/*N*/            boolean curse = holder.is(net.minecraft.tags.EnchantmentTags.CURSE), found = holder.is(net.minecraft.tags.EnchantmentTags.ON_RANDOM_LOOT);
/*N*/            boolean traded = holder.is(net.minecraft.tags.EnchantmentTags.TRADEABLE), inTable = holder.is(net.minecraft.tags.EnchantmentTags.IN_ENCHANTING_TABLE);
            java.util.Collections.sort(slots);
            java.util.Collections.sort(against);
            line("enchantment", id, "weight=" + weight + " costs=" + costs + " slots=" + slots + " on=" + on + " table_items=" + table + " against=" + against
                    + " curse=" + curse + " in_loot=" + found + " in_trades=" + traded + " in_table=" + inTable);
/*F*/            List<String> hurt = new ArrayList<>(), guard = new ArrayList<>();
/*F*/            var types = java.util.Map.of("all", net.minecraft.world.entity.MobType.UNDEFINED, "undead", net.minecraft.world.entity.MobType.UNDEAD, "arthropod", net.minecraft.world.entity.MobType.ARTHROPOD,
/*F*/                    "aquatic", net.minecraft.world.entity.MobType.WATER, "illager", net.minecraft.world.entity.MobType.ILLAGER);
/*F*/            for (int i = 1; i <= Math.min(2, enchantment.getMaxLevel()); i++) {
/*F*/                int at = i;
/*F*/                new java.util.TreeMap<>(types).forEach((name, type) -> { if (enchantment.getDamageBonus(at, type) != 0) hurt.add(name + "@" + at + "=" + enchantment.getDamageBonus(at, type)); });
/*F*/                TreeMap<Integer, List<String>> from = new TreeMap<>();
/*F*/                for (String type : HARM) {
/*F*/                    int value = enchantment.getDamageProtection(at, harm(type));
/*F*/                    if (value != 0) from.computeIfAbsent(value, v -> new ArrayList<>()).add(type);
/*F*/                }
/*F*/                from.forEach((value, all) -> guard.add(called(all) + "@" + at + "=" + value));
/*F*/            }
/*F*/            line("old_enchantment", id, "damage=" + hurt + " protection=" + guard);
            line("enchant_does", id, does(enchantment, enchantment.getMaxLevel()));
        }
    }

    private static final List<String> HARM = List.of("arrow", "cactus", "drown", "explosion", "fall", "fireball", "fireworks", "freeze", "generic", "hot_floor", "in_fire", "indirect_magic", "lava", "lightning_bolt",
            "magic", "mob_attack", "mob_projectile", "on_fire", "player_attack", "player_explosion", "stalagmite", "thorns", "thrown", "trident", "unattributed_fireball", "wither", "wither_skull");
    private static final List<String> HARM_TAGS = List.of("is_fire", "is_fall", "is_explosion", "is_projectile", "is_freezing", "is_lightning", "is_drowning");

    private static net.minecraft.world.damagesource.DamageSource harm(String type) {
        var key = net.minecraft.resources.ResourceKey.create(Registries.DAMAGE_TYPE, /*F*/new ResourceLocation(type)
        /*N*/ResourceLocation.withDefaultNamespace(type)
        );
        return new net.minecraft.world.damagesource.DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key));
    }

    /** "all", the name of the damage type tag that holds exactly these, or the types themselves. */
    private static String called(List<String> types) {
        if (types.size() == HARM.size()) return "all";
        for (String tag : HARM_TAGS) {
            var key = net.minecraft.tags.TagKey.create(Registries.DAMAGE_TYPE, /*F*/new ResourceLocation(tag)
            /*N*/ResourceLocation.withDefaultNamespace(tag)
            );
            if (types.equals(HARM.stream().filter(type -> harm(type).is(key)).toList())) return tag;
        }
        return String.join("+", types);
    }

    /** What an enchantment adds to a hit, or takes off one, at each level. */
    private static String does(net.minecraft.world.item.enchantment.Enchantment enchantment, int most) {
        List<String> out = new ArrayList<>();
        for (int at = 1; at <= most; at++) {
            for (EntityType<?> type : List.of(EntityType.COW, EntityType.ZOMBIE, EntityType.SPIDER, EntityType.COD, EntityType.PILLAGER)) {
                LivingEntity target = (LivingEntity) type.create(level);
/*F*/                float more = enchantment.getDamageBonus(at, target.getMobType());
/*N*/                var sum = new org.apache.commons.lang3.mutable.MutableFloat();
/*N*/                enchantment.modifyDamage(level, at, new ItemStack(Items.DIAMOND_SWORD), target, harm("player_attack"), sum);
/*N*/                float more = sum.floatValue();
                if (more != 0) out.add(at + ":" + BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath() + String.format(Locale.ROOT, "+%.2f", more));
            }
            TreeMap<Float, List<String>> from = new TreeMap<>();
            for (String type : HARM) {
/*F*/                float less = enchantment.getDamageProtection(at, harm(type));
/*N*/                var sum = new org.apache.commons.lang3.mutable.MutableFloat();
/*N*/                enchantment.modifyDamageProtection(level, at, new ItemStack(Items.DIAMOND_CHESTPLATE), player, harm(type), sum);
/*N*/                float less = sum.floatValue();
                if (less != 0) from.computeIfAbsent(less, v -> new ArrayList<>()).add(type);
            }
            for (var entry : from.entrySet()) out.add(at + ":" + called(entry.getValue()) + String.format(Locale.ROOT, "-%.2f", entry.getKey()));
        }
        return out.toString();
    }

    /** What the game knows about an item from somewhere else: tags, data maps, other files. All of it can be missing without an error. */
    private static void around(ResourceLocation id, Item item, ItemStack stack) {
        TreeSet<String> anvil = new TreeSet<>(), table = new TreeSet<>();
/*F*/        for (var enchantment : BuiltInRegistries.ENCHANTMENT) {
/*F*/            ResourceLocation name = BuiltInRegistries.ENCHANTMENT.getKey(enchantment);
/*F*/            boolean fits = enchantment.canEnchant(stack), offered = enchantment.canApplyAtEnchantingTable(stack) && enchantment.isDiscoverable() && !enchantment.isTreasureOnly();
/*N*/        for (var holder : level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).holders().toList()) {
/*N*/            ResourceLocation name = holder.key().location();
/*N*/            boolean fits = stack.supportsEnchantment(holder), offered = stack.isPrimaryItemFor(holder) && holder.is(net.minecraft.tags.EnchantmentTags.IN_ENCHANTING_TABLE);
            String path = name.getPath().equals("sweeping") ? "sweeping_edge" : name.getPath();
            if (List.of("density", "breach", "wind_burst").contains(path)) continue;       // not in the old game
            if (fits) anvil.add(path);
            if (offered) table.add(path);
        }
        if (!anvil.isEmpty() || !table.isEmpty()) line("enchants", id, "anvil=" + anvil + " table=" + table);
/*F*/        float compost = net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.getOrDefault(item, -1F);
/*N*/        float compost = net.minecraft.world.level.block.ComposterBlock.getValue(stack);
        if (compost > 0) line("compost", id, String.format(Locale.ROOT, "%.2f", compost));
/*F*/        if (item instanceof net.minecraft.world.item.RecordItem disc) line("disc", id, "ticks=" + disc.getLengthInTicks() + " comparator=" + disc.getAnalogOutput() + " sound=" + disc.getSound().getLocation());
/*N*/        net.minecraft.world.item.JukeboxSong.fromStack(level.registryAccess(), stack).ifPresent(song -> line("disc", id, "ticks=" + song.value().lengthInTicks() + " comparator="
/*N*/                + song.value().comparatorOutput() + " sound=" + song.value().soundEvent().value().getLocation()));
    }

    /** What an axe, a shovel and a hoe make of a block, how it burns, what a flower does in a stew. */
    private static void around(ResourceLocation id, Block block, BlockState state, BlockPos spot) {
        int burns = state.getFlammability(level, spot, Direction.UP), spreads = state.getFireSpreadSpeed(level, spot, Direction.UP);
        if (burns + spreads > 0) line("burns", id, "burns=" + burns + " spreads=" + spreads);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(spot), Direction.UP, spot, false);
/*F*/        for (var action : List.of(net.minecraftforge.common.ToolActions.AXE_STRIP, net.minecraftforge.common.ToolActions.SHOVEL_FLATTEN, net.minecraftforge.common.ToolActions.HOE_TILL)) {
/*N*/        for (var action : List.of(net.neoforged.neoforge.common.ItemAbilities.AXE_STRIP, net.neoforged.neoforge.common.ItemAbilities.SHOVEL_FLATTEN, net.neoforged.neoforge.common.ItemAbilities.HOE_TILL)) {
            Item tool = action.name().startsWith("axe") ? Items.DIAMOND_AXE : action.name().startsWith("shovel") ? Items.DIAMOND_SHOVEL : Items.DIAMOND_HOE;
            BlockState made = state.getToolModifiedState(new UseOnContext(level, player, InteractionHand.MAIN_HAND, new ItemStack(tool), hit), action, true);
            if (made != null && made != state) line("tool_makes", id, action.name() + " " + BuiltInRegistries.BLOCK.getKey(made.getBlock()));
        }
/*F*/        if (block instanceof net.minecraft.world.level.block.FlowerBlock flower) line("stew", id, BuiltInRegistries.MOB_EFFECT.getKey(flower.getSuspiciousEffect()) + " ticks=" + flower.getEffectDuration());
/*N*/        if (block instanceof net.minecraft.world.level.block.FlowerBlock flower) flower.getSuspiciousEffects().effects().forEach(e -> line("stew", id, BuiltInRegistries.MOB_EFFECT.getKey(e.effect().value()) + " ticks=" + e.duration()));
    }

/*F*/    private static EquipmentSlot[] enchantmentSlots(net.minecraft.world.item.enchantment.Enchantment enchantment) {
/*F*/        for (var field : net.minecraft.world.item.enchantment.Enchantment.class.getDeclaredFields()) {
/*F*/            if (field.getType() != EquipmentSlot[].class) continue;
/*F*/            field.setAccessible(true);
/*F*/            try {
/*F*/                return (EquipmentSlot[]) field.get(enchantment);
/*F*/            } catch (IllegalAccessException e) {
/*F*/                throw new IllegalStateException(e);
/*F*/            }
/*F*/        }
/*F*/        return new EquipmentSlot[0];
/*F*/    }

    private static void item(ResourceLocation id, Item item) {
        ItemStack stack = new ItemStack(item);
        StringBuilder out = new StringBuilder("stack=" + stack.getMaxStackSize() + " damage=" + stack.getMaxDamage() + " rarity=" + stack.getRarity().name().toLowerCase(Locale.ROOT)
                + " foil=" + stack.hasFoil() + " burn=" + stack.getBurnTime(null) + " use=" + stack.getUseAnimation().name().toLowerCase(Locale.ROOT));
/*F*/        out.append("/" + stack.getUseDuration() + " enchant=" + stack.getEnchantmentValue() + " fireproof=" + item.isFireResistant());
/*N*/        out.append("/" + stack.getUseDuration(player) + " enchant=" + stack.getEnchantmentValue() + " fireproof=" + stack.has(net.minecraft.core.component.DataComponents.FIRE_RESISTANT));
        FoodProperties food = stack.getFoodProperties(player);
/*F*/        if (food != null) out.append(String.format(Locale.ROOT, " food=%d/%.2f always=%s", food.getNutrition(), food.getNutrition() * food.getSaturationModifier() * 2, food.canAlwaysEat()));
/*N*/        if (food != null) out.append(String.format(Locale.ROOT, " food=%d/%.2f always=%s", food.nutrition(), food.saturation(), food.canAlwaysEat()));
        if (item == Items.AIR) return;
        line("item", id, out);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
/*F*/            for (var entry : stack.getAttributeModifiers(slot).entries()) {
/*F*/                Attribute attribute = entry.getKey();
/*F*/                AttributeModifier modifier = entry.getValue();
/*F*/                line("modifier", id, slot.getName() + " " + BuiltInRegistries.ATTRIBUTE.getKey(attribute) + " " + modifier.getOperation().toValue() + String.format(Locale.ROOT, " %.3f", modifier.getAmount()));
/*F*/            }
/*N*/            stack.forEachModifier(slot, (attribute, modifier) -> line("modifier", id, slot.getName() + " " + BuiltInRegistries.ATTRIBUTE.getKey(attribute.value()) + " "
/*N*/                    + modifier.operation().id() + String.format(Locale.ROOT, " %.3f", modifier.amount())));
        }
        stack.getTags().forEach(tag -> line("item_tag", id, tag.location()));
        safely("data around " + id, () -> around(id, item, stack));
        List<String> tooltip = new ArrayList<>();
/*F*/        stack.getTooltipLines(player, TooltipFlag.Default.NORMAL).forEach(text -> tooltip.add(text.getString()));
/*N*/        stack.getTooltipLines(Item.TooltipContext.of(level), player, TooltipFlag.Default.NORMAL).forEach(text -> tooltip.add(text.getString()));
        line("name", id, tooltip.isEmpty() ? "" : tooltip.get(0));
        if (!tooltip.isEmpty() && tooltip.get(0).startsWith("item.") || tooltip.get(0).startsWith("block.")) PROBLEMS.add("item " + id + ": no name in the language file");

        safely("using " + id, () -> {
            ItemStack used = stack.copy();
            player.setItemInHand(InteractionHand.MAIN_HAND, used);
            used.use(level, player, InteractionHand.MAIN_HAND);
            player.stopUsingItem();
            used.inventoryTick(level, player, 0, true);
            LivingEntity pig = EntityType.PIG.create(level);
            pig.setPos(player.position());
            used.getItem().hurtEnemy(used, pig, player);
            used.interactLivingEntity(player, pig, InteractionHand.MAIN_HAND);
            if (food != null || used.getUseDuration(/*N*/player
            ) > 0) used.finishUsingItem(level, player);
            // after use it holds what the mod writes on it: that has to survive saving and sending
/*F*/            CompoundTag saved = used.save(new CompoundTag());
/*F*/            if (!ItemStack.matches(used, ItemStack.of(saved))) PROBLEMS.add("item " + id + ": changes when it is saved and loaded: " + saved);
/*N*/            if (used.isEmpty()) return;
/*N*/            var saved = used.save(level.registryAccess());
/*N*/            if (!ItemStack.matches(used, ItemStack.parseOptional(level.registryAccess(), (CompoundTag) saved))) PROBLEMS.add("item " + id + ": changes when it is saved and loaded: " + saved);
/*N*/            RegistryFriendlyByteBuf buffer = buffer();
/*N*/            ItemStack.STREAM_CODEC.encode(buffer, used);
/*N*/            if (!ItemStack.matches(used, ItemStack.STREAM_CODEC.decode(buffer))) PROBLEMS.add("item " + id + ": changes when it is sent to a client: " + saved);
        });
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.removeAllEffects();
    }

    private static void block(ResourceLocation id, Block block, BlockPos spot) {
        BlockState state = block.defaultBlockState();
        line("block", id, String.format(Locale.ROOT, "hardness=%.2f resistance=%.2f light=%d tool=%s friction=%.2f states=%d occludes=%s entity=%s", state.getDestroySpeed(level, spot),
                block.getExplosionResistance(), state.getLightEmission(), state.requiresCorrectToolForDrops(), block.getFriction(), block.getStateDefinition().getPossibleStates().size(),
                state.canOcclude(), state.hasBlockEntity()));
        for (Item tool : List.of(Items.WOODEN_PICKAXE, Items.STONE_PICKAXE, Items.IRON_PICKAXE, Items.DIAMOND_PICKAXE, Items.IRON_AXE, Items.IRON_SHOVEL, Items.IRON_HOE)) {
            ItemStack stack = new ItemStack(tool);
            line("mining", id, BuiltInRegistries.ITEM.getKey(tool).getPath() + String.format(Locale.ROOT, " speed=%.1f drops=%s", stack.getDestroySpeed(state), stack.isCorrectToolForDrops(state)));
        }
        state.getTags().forEach(tag -> line("block_tag", id, tag.location()));
        safely("placing " + id, () -> {
            level.setBlock(spot.below(), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
            level.setBlock(spot, state, 3);
            if (!level.getBlockState(spot).is(block)) return;                      // needs another place, a plant for example
            BlockEntity entity = level.getBlockEntity(spot);
            if (state.hasBlockEntity() && entity == null) PROBLEMS.add("block " + id + ": has no block entity after placing");
            if (entity != null) blockEntity(id, entity, spot);
            around(id, block, state, spot);
            line("drops", id, drops(level.getBlockState(spot), level.getBlockEntity(spot)));       // before it is used: a flower pot is empty after that
            for (Direction side : Direction.values()) level.getBlockState(spot).getShape(level, spot).getFaceShape(side);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(spot), Direction.UP, spot, false);
/*F*/            level.getBlockState(spot).use(level, player, InteractionHand.MAIN_HAND, hit);
/*N*/            level.getBlockState(spot).useItemOn(ItemStack.EMPTY, level, player, InteractionHand.MAIN_HAND, hit);
/*N*/            level.getBlockState(spot).useWithoutItem(level, player, hit);
            player.doCloseContainer();
            level.removeBlock(spot, false);
            level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(spot).inflate(6)).forEach(Entity::discard);
        });
    }

    private static void blockEntity(ResourceLocation id, BlockEntity entity, BlockPos spot) throws Exception {
/*F*/        IItemHandler items = entity.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP).orElse(null);
/*N*/        IItemHandler items = level.getCapability(Capabilities.ItemHandler.BLOCK, spot, Direction.UP);
        line("block_entity", id, "item_slots_from_above=" + (items == null ? "none" : items.getSlots()));
        if (items != null) for (int slot = 0; slot < items.getSlots(); slot++) {
            for (Item item : BuiltInRegistries.ITEM) {
                if (item == Items.AIR || !BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(MOD) && item != Items.STONE) continue;
                if (items.insertItem(slot, new ItemStack(item), false).isEmpty()) break;
            }
        }
        if (entity instanceof MenuProvider provider) {
            AbstractContainerMenu menu = provider.createMenu(1, player.getInventory(), player);
            line("menu", id, menu == null ? "none" : "slots=" + menu.slots.size() + " valid=" + menu.stillValid(player));
        }
/*F*/        CompoundTag before = entity.saveWithoutMetadata();
/*F*/        entity.load(before.copy());
/*F*/        CompoundTag after = entity.saveWithoutMetadata();
/*F*/        entity.getUpdateTag();
/*N*/        CompoundTag before = entity.saveWithoutMetadata(level.registryAccess());
/*N*/        entity.loadWithComponents(before.copy(), level.registryAccess());
/*N*/        CompoundTag after = entity.saveWithoutMetadata(level.registryAccess());
/*N*/        entity.getUpdateTag(level.registryAccess());
        line("block_entity", id, "saved_keys=" + new TreeSet<>(before.getAllKeys()));
        if (!before.equals(after)) PROBLEMS.add("block entity " + id + ": saved " + before + ", loaded and saved again " + after);
        if (items != null) for (int slot = 0; slot < items.getSlots(); slot++) line("block_entity", id, "slot_" + slot + "_took=" + name(items.getStackInSlot(slot)));
    }

    private static String drops(BlockState state, BlockEntity entity) {
        TreeSet<String> found = new TreeSet<>();
        for (int i = 0; i < 30; i++) for (ItemStack stack : Block.getDrops(state, level, player.blockPosition(), entity, player, new ItemStack(Items.NETHERITE_PICKAXE)))
            found.add(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem())));
        return found.toString();
    }

    private static void entity(ResourceLocation id, EntityType<?> type, BlockPos spot) throws Exception {
        line("entity", id, String.format(Locale.ROOT, "size=%.2fx%.2f category=%s fireproof=%s summon=%s", type.getWidth(), type.getHeight(), type.getCategory().getName(), type.fireImmune(), type.canSummon()));
        Entity made = type.create(level);
        if (made == null) return;
        line("entity", id, String.format(Locale.ROOT, "eyes=%.2f", made.getEyeHeight()));
        made.setPos(Vec3.atBottomCenterOf(spot));
/*F*/        if (made instanceof Mob mob) mob.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.COMMAND, null, null);
/*N*/        if (made instanceof Mob mob) mob.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.COMMAND, null);
        if (made instanceof LivingEntity living) {
            BuiltInRegistries.ATTRIBUTE.holders().forEach(attribute -> {
                if (living.getAttributes().hasAttribute(attribute/*F*/.value()
                )) line("attribute", id, attribute.key().location() + String.format(Locale.ROOT, " %.3f", living.getAttributeBaseValue(attribute/*F*/.value()
                )));
            });
        }
        level.addFreshEntity(made);
        CompoundTag before = made.saveWithoutId(new CompoundTag());
        Entity again = type.create(level);
        again.load(before.copy());
        CompoundTag after = again.saveWithoutId(new CompoundTag());
        for (String key : before.getAllKeys()) if (!before.get(key).equals(after.get(key))) PROBLEMS.add("entity " + id + ": " + key + " was " + before.get(key) + ", after loading " + after.get(key));
        for (int i = 0; i < 40; i++) made.tick();
        if (made instanceof LivingEntity living) {
            living.hurt(level.damageSources().playerAttack(player), 1);
            living.kill();
        }
    }

    private static void effect(ResourceLocation id, MobEffect effect) {
        line("effect", id, String.format("color=%06X category=%s", effect.getColor() & 0xFFFFFF, effect.getCategory().name().toLowerCase(Locale.ROOT)));
        TreeMap<String, String> modifiers = new TreeMap<>();
/*F*/        effect.getAttributeModifiers().forEach((attribute, modifier) -> modifiers.put(String.valueOf(BuiltInRegistries.ATTRIBUTE.getKey(attribute)), modifier.getOperation().toValue() + String.format(Locale.ROOT, " %.3f", effect.getAttributeModifierValue(0, modifier))));
/*N*/        effect.createModifiers(0, (attribute, modifier) -> modifiers.put(String.valueOf(BuiltInRegistries.ATTRIBUTE.getKey(attribute.value())), modifier.operation().id() + String.format(Locale.ROOT, " %.3f", modifier.amount())));
        modifiers.forEach((attribute, value) -> line("effect_modifier", id, attribute + " " + value));
        safely("ticking effect " + id, () -> {
            LivingEntity pig = EntityType.PIG.create(level);
            pig.setPos(player.position());
/*F*/            pig.addEffect(new MobEffectInstance(effect, 200, 1));
/*N*/            pig.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect), 200, 1));
            for (int i = 0; i < 60; i++) pig.tick();
        });
    }

    private static void potion(ResourceLocation id, Potion potion) {
        for (MobEffectInstance effect : potion.getEffects()) {
/*F*/            line("potion", id, BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect()) + " " + effect.getDuration() + " " + effect.getAmplifier());
/*N*/            line("potion", id, BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect().value()) + " " + effect.getDuration() + " " + effect.getAmplifier());
        }
    }

/*N*/    private static RegistryFriendlyByteBuf buffer() {
/*N*/        return new RegistryFriendlyByteBuf(new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer()), level.registryAccess(), net.neoforged.neoforge.network.connection.ConnectionType.NEOFORGE);
/*N*/    }
/*N*/
    private static String name(ItemStack stack) {
        return stack.isEmpty() ? "nothing" : BuiltInRegistries.ITEM.getKey(stack.getItem()) + " x" + stack.getCount();
    }

    private static void line(String kind, Object id, Object text) {
        LIST.add(kind + " | " + id + " | " + text);
    }

    private static void safely(String what, Job job) {
        try {
            job.run();
        } catch (Throwable error) {
            StackTraceElement[] trace = error.getStackTrace();
            StringBuilder where = new StringBuilder();
            for (int i = 0, shown = 0; i < trace.length && shown < 4; i++) {
                if (i > 0 && !trace[i].getClassName().startsWith("@PACKAGE@")) continue;
                where.append("\n    at ").append(trace[i]);
                shown++;
            }
            PROBLEMS.add(what + ": " + error + where);
            LOG.error("[portcheck] {}", what, error);
        }
    }

    private static void write(String file, Iterable<String> lines) {
        try {
            Files.write(Path.of(file), lines);
        } catch (java.io.IOException error) {
            LOG.error("[portcheck] cannot write {}", file, error);
        }
    }
}
