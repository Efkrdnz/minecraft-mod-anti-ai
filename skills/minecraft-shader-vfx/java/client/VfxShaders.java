package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.renderer.ShaderInstance;

/**
 * Every core shader of the mod, by file name under assets/<modid>/shaders/core/. The loader class
 * registers what ALL lists. Delete the lines you do not ship: a listed file that is missing is an error in the log at every start.
 */
public final class VfxShaders {
    /** Name and vertex format. The format must match what the Java side writes. */
    public static final Map<String, VertexFormat> ALL = new LinkedHashMap<>();
    private static final Map<String, ShaderInstance> LOADED = new HashMap<>();

    static {
        ALL.put("scar", DefaultVertexFormat.NEW_ENTITY);
        for (AttackFx.Kind kind : AttackFx.Kind.values()) ALL.put(kind.shader(), DefaultVertexFormat.NEW_ENTITY);
        ALL.put("afterimage", DefaultVertexFormat.NEW_ENTITY);
        for (String name : ZoneFx.NAMES) ALL.put(name, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (Fx fx : Fx.values()) ALL.put(fx.id, fx.format);
        for (String name : ScreenShaders.SCREEN) ALL.put(name, DefaultVertexFormat.POSITION);
        for (String name : ScreenShaders.WORLD) ALL.put(name, DefaultVertexFormat.POSITION_TEX);
    }

    private VfxShaders() {
    }

    /** From the registration callback. It runs again after every resource reload, so never keep the instance elsewhere. */
    public static void loaded(String name, ShaderInstance shader) {
        LOADED.put(name, shader);
    }

    /**
     * From the registration, when a program is missing or does not compile. The game goes on: get() is null, so world effects
     * draw their baked sheet and screen effects are left out.
     */
    public static void failed(String name, Exception why) {
        LOADED.remove(name);                                    // after F3+T the old instance is closed
        LogUtils.getLogger().error("[{}] shader {} did not load", VfxIds.MOD_ID, name, why);
    }

    /** Null until it is loaded, and when it failed. Enough for the HUD, menus and full-screen passes, which a shader pack leaves alone. */
    public static ShaderInstance get(String name) {
        return LOADED.get(name);
    }

    /** For anything drawn in the world. False while an Iris or Oculus pack is on: draw the baked sheet instead. */
    public static boolean usable(String name) {
        return LOADED.get(name) != null && !ShaderPacks.active();
    }
}
