package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;

/** Draws a posed model with a different seed per limb. Left and right limbs often share texels. */
public final class FxParts {
    private FxParts() {}

    public static void render(EntityModel<?> model, PoseStack pose, VertexConsumer out, int light, int overlay, int color) {
        // Baby humanoids scale head and body apart inside renderToBuffer, so leave those whole.
        if (!(model instanceof HumanoidModel<?> h) || model.young) {
            model.renderToBuffer(pose, out, light, overlay, FxColor.r(color), FxColor.g(color), FxColor.b(color), 1.0F);
            return;
        }
        part(h.head, pose, out, light, overlay, color, 1);
        part(h.hat, pose, out, light, overlay, color, 1);
        part(h.body, pose, out, light, overlay, color, 2);
        part(h.rightArm, pose, out, light, overlay, color, 3);
        part(h.leftArm, pose, out, light, overlay, color, 4);
        part(h.rightLeg, pose, out, light, overlay, color, 5);
        part(h.leftLeg, pose, out, light, overlay, color, 6);
        if (h instanceof PlayerModel<?> p) {
            part(p.jacket, pose, out, light, overlay, color, 2);
            part(p.rightSleeve, pose, out, light, overlay, color, 3);
            part(p.leftSleeve, pose, out, light, overlay, color, 4);
            part(p.rightPants, pose, out, light, overlay, color, 5);
            part(p.leftPants, pose, out, light, overlay, color, 6);
        }
    }

    private static void part(ModelPart part, PoseStack pose, VertexConsumer out, int light, int overlay, int color, int salt) {
        color = FxColor.reseed(color, salt);
        part.render(pose, out, light, overlay, FxColor.r(color), FxColor.g(color), FxColor.b(color), 1.0F);   // skips invisible parts itself
    }
}
