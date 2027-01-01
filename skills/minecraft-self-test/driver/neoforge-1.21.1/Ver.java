package selftest.driver;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;

/** What is different between the versions, client side. This one: NeoForge 1.21.1. */
final class Ver {
    /** Can the picture be taken without the HUD and still show screen effects? */
    static final boolean HIDE_GUI = true;
    static final String BLOCK_TAGS = "block";

    private Ver() {
    }

    static void world(Minecraft mc) {
        LevelSettings settings = new LevelSettings("selftest", GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel("selftest", settings, new WorldOptions(1L, false, false), registries ->
                registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), mc.screen);
    }

    static void rate(int perSecond) {
        MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
        server.execute(() -> server.tickRateManager().setTickRate(perSecond));
    }

    static int useDuration(ItemStack stack, LivingEntity user) {
        return stack.getUseDuration(user);
    }

    static List<ResourceLocation> advancements(MinecraftServer server) {
        return server.getAdvancements().getAllAdvancements().stream().map(AdvancementHolder::id).toList();
    }

    static boolean noLoot(MinecraftServer server, Block block) {
        ResourceKey<LootTable> key = block.getLootTable();
        return key != BuiltInLootTables.EMPTY && server.reloadableRegistries().getLootTable(key) == LootTable.EMPTY;
    }

    static boolean noLoot(MinecraftServer server, EntityType<?> type) {
        ResourceKey<LootTable> key = type.getDefaultLootTable();
        return key != BuiltInLootTables.EMPTY && server.reloadableRegistries().getLootTable(key) == LootTable.EMPTY;
    }

    static String lootPath(Block block) {
        return "data/" + Out.MOD + "/loot_table/blocks/" + BuiltInRegistries.BLOCK.getKey(block).getPath() + ".json (loot_table without s in 1.21)";
    }

    /** From now on every text the game cannot find is written down. */
    static void listenForNames() {
        Language real = Language.getInstance();
        Language ear = new Language() {
            @Override
            public String getOrDefault(String key, String other) {
                if (key.equals(other) && !real.has(key)) Stage.missingText(key);
                return real.getOrDefault(key, other);
            }

            @Override
            public boolean has(String key) {
                return real.has(key);
            }

            @Override
            public boolean isDefaultRightToLeft() {
                return real.isDefaultRightToLeft();
            }

            @Override
            public FormattedCharSequence getVisualOrder(FormattedText text) {
                return real.getVisualOrder(text);
            }

            @Override
            public Map<String, String> getLanguageData() {
                return real.getLanguageData();
            }

            @Override
            public Component getComponent(String key) {
                return real.getComponent(key);
            }
        };
        Language.inject(ear);
        try {
            Field f = I18n.class.getDeclaredField("language");
            f.setAccessible(true);
            f.set(null, ear);
        } catch (ReflectiveOperationException ex) {
            Out.event("driver", "what", "I18n not watched: " + ex);
        }
    }
}
