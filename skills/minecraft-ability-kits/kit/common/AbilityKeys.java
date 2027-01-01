package com.example.examplemod.ability;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** Client. The keys that a settings file names under "what starts it". Players can change them under Controls. */
public final class AbilityKeys {
    private static final Map<AbilitySettings, KeyMapping> KEYS = new LinkedHashMap<>();
    private static final Map<AbilitySettings, Boolean> DOWN = new LinkedHashMap<>();

    private AbilityKeys() {
    }

    /** Once, when the game registers keys. */
    static Iterable<KeyMapping> all() {
        for (AbilitySettings s : AbilitySettings.all()) {
            String key = Ability.KEYS.get(s);
            if (key == null || KEYS.containsKey(s)) continue;
            String full = key.startsWith("key.") ? key : "key.keyboard." + key.toLowerCase(java.util.Locale.ROOT);
            KEYS.put(s, new KeyMapping("key.examplemod.ability." + s.name, InputConstants.getKey(full).getType(), InputConstants.getKey(full).getValue(), "key.categories.examplemod.ability"));
        }
        return KEYS.values();
    }

    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        KEYS.forEach((s, key) -> {
            boolean down = key.isDown() && mc.screen == null, was = DOWN.getOrDefault(s, false);
            if (down && !was && mc.player != null) AbilityLoader.toServer(s.id, true);
            DOWN.put(s, down);
        });
    }

    /** Is the button or key that could have started it still down? */
    static boolean held(AbilitySettings s) {
        KeyMapping key = KEYS.get(s);
        return Minecraft.getInstance().screen == null && (Minecraft.getInstance().options.keyUse.isDown() || key != null && key.isDown());
    }
}
