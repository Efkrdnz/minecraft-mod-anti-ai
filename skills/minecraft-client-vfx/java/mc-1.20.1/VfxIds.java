package com.example.examplemod.vfx;

import net.minecraft.resources.ResourceLocation;

/** 1.20.1. Both sides. */
public final class VfxIds {
    public static final String MOD_ID = "examplemod";

    private VfxIds() {
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
