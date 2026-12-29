package com.example.examplemod.vfx;

import java.util.function.BiFunction;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

/** Finds the frames that scripts/bake_entity_sheets.py put beside a texture. Used while a shader pack is on. */
public final class FxBaked {
    // Keep these four in step with the constants in bake_entity_sheets.py.
    public static final int STAGES = 4;
    public static final int GLINT_FRAMES = 22;
    public static final int CHARGE_FRAMES = 17;
    public static final int FILL_FRAMES = 6;
    public static final int PULSE_FRAMES = 20;

    private static final BiFunction<ResourceLocation, String, ResourceLocation> BESIDE = Util.memoize((texture, suffix) ->
        texture.withPath(texture.getPath().replace(".png", suffix + ".png")));

    private FxBaked() {}

    /** textures/entity/bog_walker.png + "_frost_3" gives textures/entity/bog_walker_frost_3.png */
    public static ResourceLocation beside(ResourceLocation texture, String suffix) {
        return BESIDE.apply(texture, suffix);
    }

    /**
     * False when nobody baked this picture: skip the pass, or the mob turns magenta. The first call loads the picture and
     * logs one warning with its name, later calls are a map lookup.
     */
    public static boolean exists(ResourceLocation texture) {
        TextureManager textures = Minecraft.getInstance().getTextureManager();
        textures.getTexture(texture);
        return textures.getTexture(texture) != MissingTextureAtlasSprite.getTexture();
    }

    /** Stage 1..STAGES for a progress above zero. */
    public static int stage(float progress) {
        return Math.max(1, Math.min(STAGES, (int) Math.ceil(progress * STAGES)));
    }
}
