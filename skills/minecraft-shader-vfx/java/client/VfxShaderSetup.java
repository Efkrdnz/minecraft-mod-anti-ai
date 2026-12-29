package com.example.examplemod.vfx;

/** The part of the start-up that is the same on every loader. Call it once, on the client. */
public final class VfxShaderSetup {
    private VfxShaderSetup() {
    }

    public static void addBatches() {
        VfxManager.add(AttackEffects.BATCH);
        VfxManager.add(Afterimages.BATCH);
        VfxManager.add(ProjectileVisual.BATCH);
        VfxManager.add(ZoneEffects.BATCH);
    }
}
