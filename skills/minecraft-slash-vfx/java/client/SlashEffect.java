package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The layered slash: per cut a ring of air and the stroke, plus sparks for the first cut. They run under one key, so
 * VfxManager starts, moves and ends them together. The ring is centred on the attacker and follows them, but keeps the
 * direction it was started with.
 */
abstract class SlashEffect extends VfxEffect {
    protected final SlashLook.Cut cut;
    protected final SlashShape.Plane plane;
    protected int light = LightTexture.FULL_BRIGHT;

    private SlashEffect(VfxStart start, SlashLook.Cut cut, net.minecraft.client.renderer.RenderType type,
                        net.minecraft.client.renderer.RenderType fallback) {
        super(start, VfxLayer.CUTOUT, type, fallback, 0);
        this.cut = cut;
        this.plane = SlashShape.plane(cut, start.yaw(), start.pitch());
    }

    /** Return this from the switch in VfxEffects. */
    static List<VfxEffect> create(VfxStart start, SlashLook look) {
        List<VfxEffect> parts = new ArrayList<>();
        for (int i = 0; i < look.cuts.length; i++) {
            SlashLook.Cut cut = look.cuts[i];
            int seed = start.seed() + i * 41 & 255;                 // or all cuts would tear in the same places
            if (cut.air() != null) parts.add(new Ring(start, cut, seed, true));
            parts.add(new Ring(start, cut, seed, false));
        }
        if (look.sparks > 0) parts.add(new Sparks(start, look));
        return parts;
    }

    /** A slash around the camera is what the attacker should see: the ring runs below eye height, 1 block out or more. */
    @Override
    protected boolean shownToOwnEyes() {
        return true;
    }

    @Override
    protected double radius() {
        return (cut.airOuter() + 8) / 16.0;
    }

    @Override
    protected void onTick(ClientLevel level) {
        light = LevelRenderer.getLightColor(level, BlockPos.containing(position(1)));
    }

    /** Stroke or air. One arc of quads each. */
    private static final class Ring extends SlashEffect {
        private static final int CELL = 116;                        // texels per frame of a baked sheet: 4 across, 3 down
        private final int seed;
        private final boolean air;

        Ring(VfxStart start, SlashLook.Cut cut, int seed, boolean air) {
            super(start, cut, SlashTypes.shaded(air ? SlashTypes.WIND : SlashTypes.STROKE), SlashTypes.sheet("fallback/" + cut.sheet()));
            this.seed = seed;
            this.air = air;
        }

        @Override
        public int maxQuads() {
            return 14;
        }

        @Override
        protected void emit(VfxFrame f, Vec3 at, VertexConsumer out, int lod) {
            int now = age - cut.delay();
            if (now < 0 || now >= cut.life()) return;
            Vector3f c = f.relative(at);
            boolean big = cut.air() != null;
            int pieces = lod == 0 ? 14 : 8;
            if (!f.shaders()) {
                if (air) return;                                    // the baked frame holds the air as well
                int stage = SlashTimeline.stage(now, cut.life()), left = stage % 4 * CELL + CELL / 2, top = stage / 4 * CELL + CELL / 2;
                SlashShape.ring(plane, c.x, c.y, c.z, big ? cut.airOuter() : cut.outer(), cut.inner(), big ? cut.airSpan() : cut.span(), pieces, 0,
                        (x, y, z, u, v) -> SlashVertices.sheet(out, f.pose(), x, y, z, (left + u) / (4f * CELL), (top - v) / (3f * CELL),
                                LightTexture.FULL_BRIGHT));
                return;
            }
            if (air) {
                if (lod > 0) return;                                // one-texel lines only shimmer from far away
                SlashShape.ring(plane, c.x, c.y, c.z, cut.airOuter(), cut.airInner(), cut.airSpan(), pieces,
                        SlashShape.behind(plane, c.x, c.y, c.z, 0.02f), (x, y, z, u, v) -> SlashVertices.shaded(out, f.pose(), x, y, z, u, v,
                                now, seed, cut.life(), cut.air().ordinal(), cut.airOuter(), cut.airInner(), cut.airSpan(), light));
            } else {
                SlashShape.ring(plane, c.x, c.y, c.z, cut.outer(), cut.inner(), cut.span(), pieces, 0,
                        (x, y, z, u, v) -> SlashVertices.shaded(out, f.pose(), x, y, z, u, v,
                                now, seed, cut.life(), cut.ramp().ordinal(), cut.outer(), cut.inner(), cut.span(), light));
            }
        }
    }

    /** Small drawn quads. No shader, so they look the same with a shader pack on. */
    private static final class Sparks extends SlashEffect {
        private final SlashLook look;

        Sparks(VfxStart start, SlashLook look) {
            super(start, look.cuts[0], SlashTypes.sheet("slash_sparks"), SlashTypes.sheet("slash_sparks"));
            this.look = look;
        }

        @Override
        public int maxQuads() {
            return look.sparks;
        }

        @Override
        protected void emit(VfxFrame f, Vec3 at, VertexConsumer out, int lod) {
            if (lod > 0) return;
            Vector3f c = f.relative(at);
            SlashShape.sparks(plane, cut, c.x, c.y, c.z, age + f.partialTick() - cut.delay(), start.seed() & 255, look.sparks, look.sparkRamp.ordinal(),
                    (x, y, z, u, v) -> SlashVertices.sheet(out, f.pose(), x, y, z, u, v, LightTexture.FULL_BRIGHT));
        }
    }

    /** The impact line. An effect of its own, started by the server where and when something was hit. */
    static final class Impact extends VfxEffect {
        private final int row;
        private final float[] way;

        Impact(VfxStart start, SlashLook.Ramp ramp) {
            super(start, VfxLayer.CUTOUT, SlashTypes.sheet("slash_line"), 0);
            this.row = ramp.ordinal();
            Vec3 d = Vec3.directionFromRotation(start.pitch(), start.yaw());       // here the angles are the way the blade went
            this.way = new float[]{(float) d.x, (float) d.y, (float) d.z};
        }

        @Override
        public int maxQuads() {
            return 1;
        }

        @Override
        protected double radius() {
            return 3.6;
        }

        @Override
        protected void emit(VfxFrame f, Vec3 at, VertexConsumer out, int lod) {
            Vector3f c = f.relative(at);
            SlashShape.impact(c.x, c.y, c.z, way, age, row,
                    (x, y, z, u, v) -> SlashVertices.sheet(out, f.pose(), x, y, z, u, v, LightTexture.FULL_BRIGHT));
        }
    }
}
