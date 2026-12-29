package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;

/**
 * For effects that keep a list of their own, because one draw call holds quads of many of them
 * (the attack quads, afterimages and zones of the shader skill). VfxManager clocks, draws and
 * empties every batch, so nobody needs events of their own. Add each one once, at client start.
 */
public interface VfxBatch {
    /** One running client tick. Not called while the game is paused or frozen. */
    void tick();

    /** Once per frame, after entities and before water. The camera is the origin. End your own batches. */
    void render(PoseStack stack, Camera camera, float partialTick);

    /** The level changed: drop everything that belongs to the old one. */
    void clear();
}
