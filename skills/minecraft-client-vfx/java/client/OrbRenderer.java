package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** A projectile drawn as one billboard inside an entity renderer. Same source on 1.20.1 and 1.21.1. */
public final class OrbRenderer extends EntityRenderer<Entity> {
    private static final QuadShapes.Sheet SHEET = new QuadShapes.Sheet(48, 16);   // 3 frames of 16x16
    private final ResourceLocation texture;

    public OrbRenderer(EntityRendererProvider.Context context, ResourceLocation texture) {
        super(context);
        this.texture = texture;
    }

    @Override
    public void render(Entity e, float yaw, float partialTick, PoseStack poses, MultiBufferSource buffers, int light) {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 cam = camera.getPosition();
        // The dispatcher moved the PoseStack to the entity. Move it back, so that the camera is the origin again.
        double x = Mth.lerp(partialTick, e.xOld, e.getX()) - cam.x;
        double y = Mth.lerp(partialTick, e.yOld, e.getY()) - cam.y;
        double z = Mth.lerp(partialTick, e.zOld, e.getZ()) - cam.z;
        poses.pushPose();
        poses.translate(-x, -y, -z);

        Vector3f up = new Vector3f(camera.getUpVector());
        Vector3f right = new Vector3f(camera.getLookVector()).cross(up).normalize();
        int[] order = {0, 1, 0, 2, 1};                                  // uneven loop, 2 ticks a frame
        int frame = order[(e.tickCount / 2 + e.getId()) % order.length];
        BufferSink sink = new BufferSink(poses.last(), buffers.getBuffer(VfxRenderTypes.cutout(texture)), 0xFFFFFFFF, light);
        QuadShapes.billboard(sink, SHEET, new Vector3f((float) x, (float) y + e.getBbHeight() / 2f, (float) z),
                             right, up, e.getId(), 16, 16, frame * 16, 0);
        poses.popPose();
        super.render(e, yaw, partialTick, poses, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Entity e) {
        return texture;
    }
}
