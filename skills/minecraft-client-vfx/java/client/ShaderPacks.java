package com.example.examplemod.vfx;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Asks Iris or Oculus whether a shader pack is drawing the world right now.
 * Both ship the class net.irisshaders.iris.api.v0.IrisApi. It is reached by name, so the mod
 * needs no Iris dependency and still starts when neither is installed.
 */
public final class ShaderPacks {
    private static final MethodHandle PACK_IN_USE = find();

    private ShaderPacks() {
    }

    /** Ask every frame: players switch packs with a key while playing. */
    public static boolean active() {
        if (PACK_IN_USE == null) {
            return false;
        }
        try {
            return (boolean) PACK_IN_USE.invoke();
        } catch (Throwable t) {
            return false;
        }
    }

    private static MethodHandle find() {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            Object instance = lookup.findStatic(api, "getInstance", MethodType.methodType(api)).invoke();
            return lookup.findVirtual(api, "isShaderPackInUse", MethodType.methodType(boolean.class)).bindTo(instance);
        } catch (Throwable notInstalled) {
            return null;
        }
    }
}
