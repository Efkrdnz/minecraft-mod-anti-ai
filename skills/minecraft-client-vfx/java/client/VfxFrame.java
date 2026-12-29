package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * What an effect may know while it draws one frame. {@code right} and {@code up} span the screen plane.
 * {@code shaders} is false while an Iris or Oculus pack is on: a mod's own core shader draws nothing then.
 */
public record VfxFrame(PoseStack.Pose pose, Vec3 camera, Entity viewer, boolean firstPerson,
                       Vector3f right, Vector3f up, float partialTick, boolean shaders) {

    public static VfxFrame of(PoseStack.Pose pose, Camera camera, float partialTick, boolean shaders) {
        // From look and up, because the meaning of camera.rotation() changed between 1.20.1 and 1.21.
        Vector3f up = new Vector3f(camera.getUpVector());
        Vector3f right = new Vector3f(camera.getLookVector()).cross(up).normalize();
        return new VfxFrame(pose, camera.getPosition(), camera.getEntity(), !camera.isDetached(), right, up, partialTick, shaders);
    }

    /** World to camera-relative. Subtract as doubles, then cast, or far-out effects jitter. */
    public Vector3f relative(Vec3 world) {
        return new Vector3f((float) (world.x - camera.x), (float) (world.y - camera.y), (float) (world.z - camera.z));
    }
}
