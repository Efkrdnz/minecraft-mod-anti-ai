package com.example.examplemod.editor;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;

/**
 * Which slash an item cuts with: the one a player drew on it, or the one the mod ships for that item in
 * assets/examplemod/drawn_slash/NAMESPACE.ITEM.txt. The drawing travels on the item, so everybody who sees the item has it.
 */
public final class SlashItems {
    private static final String FOLDER = "/assets/examplemod/drawn_slash/";
    private static final Map<Item, Optional<SlashDrawing>> SHIPPED = new ConcurrentHashMap<>();

    private SlashItems() {
    }

    /** Null when it has none. */
    public static SlashDrawing drawing(ItemStack stack) {
        if (stack.isEmpty()) return null;
        byte[] own = SlashData.read(stack);
        SlashDrawing d = own == null ? null : SlashDrawing.of(own);
        return d != null ? d : shipped(stack.getItem());
    }

    public static boolean isOwn(ItemStack stack) {
        return !stack.isEmpty() && SlashData.read(stack) != null;
    }

    public static SlashDrawing shipped(Item item) {
        return SHIPPED.computeIfAbsent(item, i -> Optional.ofNullable(file(fileName(i)))).orElse(null);
    }

    /** After a drawing was saved into the mod. */
    static void ship(Item item, SlashDrawing d) {
        SHIPPED.put(item, Optional.of(d.copy()));
    }

    static String fileName(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString().replace(':', '.').replace('/', '.');
    }

    /** From the jar. Null when there is none, or when it cannot be read: then the log says why. */
    static SlashDrawing file(String name) {
        try (InputStream in = SlashItems.class.getResourceAsStream(FOLDER + name + ".txt")) {
            return in == null ? null : SlashDrawing.of(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException ex) {
            com.mojang.logging.LogUtils.getLogger().error("Drawn slash {} cannot be read", name, ex);
            return null;
        }
    }

    public static boolean mayHold(ItemStack stack) {
        Item i = stack.getItem();
        return !stack.isEmpty() && (SlashSettings.anyItem || SlashSettings.swords && i instanceof SwordItem || SlashSettings.axes && i instanceof AxeItem || shipped(i) != null);
    }
}
