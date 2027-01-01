package selftest.driver;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import net.minecraft.advancements.Advancement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Timer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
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

/** What is different between the versions, client side. This one: Forge 1.20.1. */
final class Ver {
    /** Can the picture be taken without the HUD and still show screen effects? */
    static final boolean HIDE_GUI = false;
    static final String BLOCK_TAGS = "blocks";

    private Ver() {
    }

    static void world(Minecraft mc) {
        LevelSettings settings = new LevelSettings("selftest", GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel("selftest", settings, new WorldOptions(1L, false, false), registries ->
                registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions());
    }

    static volatile long sleep;

    /** 1.20.1 has no /tick rate, so both clocks are slowed from outside: this one, and the server sleeps after each tick. */
    static void rate(int perSecond) {
        try {
            Field timer = Minecraft.class.getDeclaredField("timer"), step = Timer.class.getDeclaredField("msPerTick");
            timer.setAccessible(true);
            step.setAccessible(true);
            step.setFloat(timer.get(Minecraft.getInstance()), 1000f / perSecond);
            sleep = perSecond >= 20 ? 0 : 1000 / perSecond - 5;
        } catch (ReflectiveOperationException ex) {
            Out.event("driver", "what", "no slow motion: " + ex);
        }
    }

    static int useDuration(ItemStack stack, LivingEntity user) {
        return stack.getUseDuration();
    }

    static List<ResourceLocation> advancements(MinecraftServer server) {
        return server.getAdvancements().getAllAdvancements().stream().map(Advancement::getId).toList();
    }

    static boolean noLoot(MinecraftServer server, Block block) {
        ResourceLocation key = block.getLootTable();
        return !key.equals(BuiltInLootTables.EMPTY) && server.getLootData().getLootTable(key) == LootTable.EMPTY;
    }

    static boolean noLoot(MinecraftServer server, EntityType<?> type) {
        ResourceLocation key = type.getDefaultLootTable();
        return !key.equals(BuiltInLootTables.EMPTY) && server.getLootData().getLootTable(key) == LootTable.EMPTY;
    }

    static String lootPath(Block block) {
        return "data/" + Out.MOD + "/loot_tables/blocks/" + BuiltInRegistries.BLOCK.getKey(block).getPath() + ".json";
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
