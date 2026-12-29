package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** Stored poses of a player, redrawn with the afterimage shader. */
public final class Afterimages implements VfxBatch {
    public static final Afterimages BATCH = new Afterimages();
    private static final int LIMIT = 12;
    /** Light column of ramps.png, one per row; a tint multiplies the skin, so it has to be bright. */
    private static final int[] TINT = {0xCFDAD8, 0xF4A637, 0xA8DBE2, 0xB9CDF5, 0xC76BB4, 0xB9CC4B, 0xF0918A,
            0xEFD062, 0x98A59F, 0x7CCFAE, 0xB7A98F, 0xA5B85F};
    private static final int[] ALPHA = {160, 96, 48};
    private static final List<Ghost> LIVE = new ArrayList<>();

    private static final class Ghost {
        PlayerModel<?> model;
        ResourceLocation skin;
        PartPose[] poses;
        Vec3 at;
        float bodyYaw;
        int age, life, seed, row;
    }

    private Afterimages() {
    }

    private static ModelPart[] parts(PlayerModel<?> m) {
        return new ModelPart[] {m.head, m.hat, m.body, m.rightArm, m.leftArm, m.rightLeg, m.leftLeg,
                m.leftSleeve, m.rightSleeve, m.leftPants, m.rightPants, m.jacket};
    }

    /**
     * Call right after the game has drawn the player (RenderPlayerEvent.Post on Forge and NeoForge),
     * because only then does the shared model hold this player's pose. Take one every 2 ticks of the
     * dash, two or three in all, and give each its own life: 8, 10, 12.
     */
    public static void capture(PlayerModel<?> model, ResourceLocation skin, Vec3 feet, float bodyYaw,
                               int life, int row, int seed) {
        VfxManager.syncLevel();
        if (LIVE.size() >= LIMIT) return;
        Ghost g = new Ghost();
        g.model = model;
        g.skin = skin;
        ModelPart[] parts = parts(model);
        g.poses = new PartPose[parts.length];
        for (int i = 0; i < parts.length; i++) g.poses[i] = parts[i].storePose();
        g.at = feet;
        g.bodyYaw = bodyYaw;
        g.life = life;
        g.row = row;
        g.seed = seed & 255;
        LIVE.add(g);
    }

    @Override
    public void tick() {
        LIVE.removeIf(g -> ++g.age >= g.life);
    }

    @Override
    public void clear() {
        LIVE.clear();
    }

    @Override
    public void render(PoseStack stack, Camera camera, float partialTick) {
        if (LIVE.isEmpty()) return;
        boolean shader = AttackTypes.ghostReady();
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        Vec3 cam = camera.getPosition();
        for (Ghost g : LIVE) {
            Vec3 d = g.at.subtract(cam);
            if (d.x * d.x + d.z * d.z < 0.8 * 0.8) continue;           // never wrap a ghost around the eyes
            ModelPart[] parts = parts(g.model);
            PartPose[] before = new PartPose[parts.length];
            for (int i = 0; i < parts.length; i++) {
                before[i] = parts[i].storePose();
                parts[i].loadPose(g.poses[i]);
            }
            stack.pushPose();
            stack.translate(d.x, d.y, d.z);
            stack.mulPose(Axis.YP.rotationDegrees(180 - g.bodyYaw));
            stack.scale(-0.9375f, -0.9375f, 0.9375f);                  // the player renderer's own scale
            stack.translate(0, -1.501f, 0);
            RenderType type = shader ? AttackTypes.ghost(g.skin) : RenderType.entityTranslucent(g.skin);
            if (shader) {
                GhostModel.draw(g.model, stack, buffers.getBuffer(type), g.age, g.life, g.seed, g.row);
            } else {
                int step = Math.min(g.age * 3 / g.life, 2);            // three alpha levels, no slide
                GhostModel.tinted(g.model, stack, buffers.getBuffer(type), 0xF000F0, TINT[g.row], ALPHA[step]);
            }
            buffers.endBatch(type);
            stack.popPose();
            for (int i = 0; i < parts.length; i++) parts[i].loadPose(before[i]);   // hand the model back unchanged
        }
    }
}
