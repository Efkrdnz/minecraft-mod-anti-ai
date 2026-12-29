package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;

/**
 * Writes an item model for item_fx.vsh. Atlas UVs cannot say "tip of the blade", so the position
 * inside the sprite goes into UV1 (the overlay slot, unused on items) in 1/16 texels.
 */
public final class SpriteQuads {
    private static final Direction[] SIDES = {null, Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};

    private SpriteQuads() {}

    public static int spriteSize(BakedModel model) {
        return Math.min(255, model.getParticleIcon().contents().width());
    }

    /** For item_fx.vsh. The render type's texture is the block atlas. */
    public static void render(BakedModel model, PoseStack.Pose pose, VertexConsumer out, int color, int light) {
        all(model, pose, out, color, light, 0, 0);
    }

    /** For a vanilla entity render type whose texture is a baked strip of {@code frames} sprites, top to bottom. */
    public static void renderStrip(BakedModel model, PoseStack.Pose pose, VertexConsumer out, int light, int frame, int frames) {
        all(model, pose, out, -1, light, frame, frames);
    }

    private static void all(BakedModel model, PoseStack.Pose pose, VertexConsumer out, int color, int light, int frame, int frames) {
        RandomSource random = RandomSource.create(42L);
        for (Direction side : SIDES) {
            for (BakedQuad quad : model.getQuads(null, side, random)) put(quad, pose, out, color, light, frame, frames);
        }
    }

    private static void put(BakedQuad quad, PoseStack.Pose pose, VertexConsumer out, int color, int light, int frame, int frames) {
        int[] d = quad.getVertices();
        int stride = d.length / 4;              // position 0..2, colour 3, uv 4..5
        TextureAtlasSprite s = quad.getSprite();
        float[] lx = new float[4];
        float[] ly = new float[4];
        float mx = 0.0F;
        float my = 0.0F;
        for (int i = 0; i < 4; i++) {
            float u = Float.intBitsToFloat(d[i * stride + 4]);
            float v = Float.intBitsToFloat(d[i * stride + 5]);
            lx[i] = (u - s.getU0()) / (s.getU1() - s.getU0()) * s.contents().width();
            ly[i] = (v - s.getV0()) / (s.getV1() - s.getV0()) * s.contents().height();
            mx += lx[i] / 4.0F;
            my += ly[i] / 4.0F;
        }
        Vec3i n = quad.getDirection().getNormal();
        for (int i = 0; i < 4; i++) {
            int k = i * stride;
            // 1/16 texel toward the middle, so floor() never lands in the neighbour texel.
            int tx = Math.round(lx[i] * 16.0F + Math.signum(mx - lx[i]));
            int ty = Math.round(ly[i] * 16.0F + Math.signum(my - ly[i]));
            boolean strip = frames > 0;
            float u = strip ? tx / 16.0F / s.contents().width() : Float.intBitsToFloat(d[k + 4]);
            float v = strip ? (frame + ty / 16.0F / s.contents().height()) / frames : Float.intBitsToFloat(d[k + 5]);
            out.vertex(pose.pose(), Float.intBitsToFloat(d[k]), Float.intBitsToFloat(d[k + 1]), Float.intBitsToFloat(d[k + 2]))
                .color(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24)
                .uv(u, v)
                .overlayCoords(strip ? 0 : tx, strip ? 10 : ty)    // 0, 10 is NO_OVERLAY
                .uv2(light)
                .normal(pose.normal(), n.getX(), n.getY(), n.getZ())
                .endVertex();
        }
    }
}
