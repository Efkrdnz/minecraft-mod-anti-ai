package com.example.examplemod.editor;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** Minecraft 1.20.1: the drawing in the tag of an item. */
final class SlashData {
    private static final String KEY = "examplemod_slash";

    private SlashData() {
    }

    static byte[] read(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null || !tag.contains(KEY) ? null : tag.getByteArray(KEY);
    }

    /** null takes it off. */
    static void write(ItemStack stack, byte[] drawing) {
        if (drawing == null) stack.removeTagKey(KEY);
        else stack.getOrCreateTag().putByteArray(KEY, drawing);
    }
}
