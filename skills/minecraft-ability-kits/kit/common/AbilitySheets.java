package com.example.examplemod.ability;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

/**
 * Client. The baked pictures for shader packs, textures/ability/NAME.png: one column per seed, one row per listed tick. They hold shade numbers and not colours, and
 * get the ability's colour when they are first needed. scripts/bake_sheets.py makes them.
 */
final class AbilitySheets {
    /** Size of a cell in texels, columns, the life in ticks the rows are spread over, the ticks. head and tail: ends of a ribbon that are not repeated. */
    record Sheet(int w, int h, int seeds, int life, int head, int tail, int... ticks) {
        int row(int tick) {
            int row = 0;
            while (row + 1 < ticks.length && ticks[row + 1] <= tick) row++;
            return row;
        }
    }

    private static final Map<String, Sheet> SHEETS = new HashMap<>();
    private static final Map<String, ResourceLocation> COLOURED = new HashMap<>();

    private AbilitySheets() {
    }

    static void add(String program, Sheet sheet) {
        SHEETS.put(program, sheet);
    }

    static Sheet of(String program) {
        return SHEETS.get(program);
    }

    static ResourceLocation texture(String program, int[] ramp) {
        return COLOURED.computeIfAbsent(program + Arrays.hashCode(ramp), key -> {
            Minecraft mc = Minecraft.getInstance();
            ResourceLocation file = AbilityVersion.id("examplemod:textures/ability/" + program + ".png");
            try (InputStream in = mc.getResourceManager().getResourceOrThrow(file).open()) {
                NativeImage image = NativeImage.read(in);
                for (int y = 0; y < image.getHeight(); y++) {
                    for (int x = 0; x < image.getWidth(); x++) {
                        int p = image.getPixelRGBA(x, y);                // the bytes are alpha, blue, green, red
                        int c = ramp[Math.max(0, Math.min(4, Math.round(((p & 255) - 20) / 50f)))];
                        image.setPixelRGBA(x, y, (p >>> 24) < 128 ? 0 : 0xFF000000 | (c & 255) << 16 | c & 0xFF00 | c >> 16 & 255);
                    }
                }
                return mc.getTextureManager().register("ability", new DynamicTexture(image));
            } catch (Exception ex) {
                LogUtils.getLogger().error("Abilities: no sheet {}", file, ex);
                return MissingTextureAtlasSprite.getLocation();
            }
        });
    }
}
