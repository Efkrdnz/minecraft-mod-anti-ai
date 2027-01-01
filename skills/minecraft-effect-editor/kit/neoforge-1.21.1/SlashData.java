package com.example.examplemod.editor;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Minecraft 1.21.1: the drawing in the custom data of an item. */
final class SlashData {
    private static final String KEY = "examplemod_slash";

    private SlashData() {
    }

    static byte[] read(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null || !data.contains(KEY) ? null : data.copyTag().getByteArray(KEY);
    }

    /** null takes it off. */
    static void write(ItemStack stack, byte[] drawing) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (drawing == null) tag.remove(KEY);
            else tag.putByteArray(KEY, drawing);
        });
    }
}
