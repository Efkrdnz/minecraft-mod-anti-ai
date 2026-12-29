package com.example.examplemod.mixin;

import com.example.examplemod.vfx.ScreenFx;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Right after the level and the hand, before the HUD, also with the HUD hidden (F1).
 * Needed on Fabric 1.21.1. On Forge and NeoForge it can replace RenderGuiEvent.Pre.
 * 1.20.1: the parameters are (float partialTick, long nanos, boolean renderLevel, CallbackInfo ci).
 */
@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;doEntityOutline()V", shift = At.Shift.AFTER))
    private void examplemod$screenEffects(DeltaTracker delta, boolean renderLevel, CallbackInfo ci) {
        ScreenFx.renderScreen();
    }
}
