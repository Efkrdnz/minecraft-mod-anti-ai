package com.example.examplemod.boss;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Client, render thread. The warnings on the ground, what falls on them, what is thrown up in the hit, and the shaking. BossPaint decides about every
 * texel; the picture then lies on the blocks as an ordinary entity texture, so it needs no shader of its own and shader packs show it.
 */
final class BossClient {
    /** The border stands up from the ground by so many texels: from the eye of a player the ground is nearly a line. */
    private static final int RAISED = 3;
    /** Height of a thrown-up piece in each tick after the hit, 1 = Attack.piecesHigh. */
    private static final float[] TOSS = {0.55f, 0.95f, 1, 0.98f, 0.92f, 0.82f, 0.68f, 0.5f, 0.3f, 0.08f, -0.2f};

    private static final class Mark {
        final BossSettings s;
        final BossSettings.Attack a;
        final int entity, index, warn, travel, stay, seed;
        final BossZone zone;
        final int left, top, blocksX, blocksZ;                          // in whole blocks
        final double[] ground;                                          // NaN: nothing to paint on
        final byte[] values;
        final DynamicTexture texture;
        final ResourceLocation id;
        final BlockState falling, thrown, flying, chain;
        int age, endedAt = -1;
        boolean painted;

        Mark(BossPacket p, BossSettings s, BossSettings.Attack a) {
            this.s = s;
            this.a = a;
            entity = p.entity();
            index = p.attack();
            warn = p.warn();
            age = p.age();
            seed = p.seed();
            zone = p.zone();
            boolean always = index < 0;
            travel = p.travel();
            stay = always ? 1 << 28 : a.stay;
            int[] b = zone.bounds();
            left = b[0];
            top = b[1];
            blocksX = b[2] - b[0] + 1;
            blocksZ = b[3] - b[1] + 1;
            ground = new double[blocksX * blocksZ];
            values = new byte[blocksX * blocksZ * 256];
            texture = new DynamicTexture(blocksX * 32, blocksZ * 16, true);         // left half: the mark, right half: only its raised border
            int slot = 0;                                               // the same few names again and again: the game remembers a render type for each
            while (taken(slot)) slot++;
            id = BossVersion.id("examplemod:boss_mark/" + slot);
            Minecraft.getInstance().getTextureManager().register(id, texture);
            falling = always ? null : BossArena.state(a.falls);
            flying = always ? null : BossArena.state(a.thrown);
            chain = always || zone.shape != BossZone.LINE ? null : BossArena.state(a.chain);
            thrown = always || a.pieces.isEmpty() || a.pieces.equals("ground") ? null : BossArena.state(a.pieces);
        }

        private static boolean taken(int slot) {
            for (Mark m : MARKS) if (m.id.getPath().equals("boss_mark/" + slot)) return true;
            return false;
        }

        int end() {
            return endedAt >= 0 ? endedAt : warn + travel + stay;
        }
    }

    private static final List<Mark> MARKS = new ArrayList<>();
    private static final Map<String, byte[]> PATTERNS = new HashMap<>();
    private static final Map<UUID, BossSettings> BARS = new HashMap<>();
    private static ClientLevel level;
    private static float shake;
    private static int shakeAge;

    private BossClient() {
    }

    // ---------------------------------------------------------------- from the server

    static void received(BossPacket p) {
        sameLevel();
        if (level == null) return;
        BossSettings s = BossSettings.byId(p.settings());
        switch (p.kind()) {
            case BossPacket.ACT -> {
                if (level.getEntity(p.entity()) instanceof BossMob boss) boss.show(p);
            }
            case BossPacket.MARK -> MARKS.add(new Mark(p, s, s.attack(p.attack())));
            case BossPacket.CLEAR -> {
                for (Mark m : MARKS) if (m.entity == p.entity() && (p.state() == 1 || m.index >= 0) && m.age < m.end()) m.endedAt = m.age;
            }
            case BossPacket.BAR -> BARS.put(p.bar(), s);
            default -> {
            }
        }
    }

    static BossSettings bar(UUID id) {
        return BARS.get(id);
    }

    /** F3+T: drawn files may have changed. */
    static void forget() {
        PATTERNS.clear();
        BossRenderer.forget();
        BossBar.forget();
    }

    // ---------------------------------------------------------------- every tick

    static void tick() {
        sameLevel();
        if (level == null || Minecraft.getInstance().isPaused()) return;
        shakeAge++;
        for (int i = MARKS.size() - 1; i >= 0; i--) {
            Mark m = MARKS.get(i);
            if (m.painted) m.age++;                                     // the first picture is the first tick
            int crumble = m.age - m.end();
            if (crumble >= BossPaint.CRUMBLE) {
                Minecraft.getInstance().getTextureManager().release(m.id);
                MARKS.remove(i);
                continue;
            }
            if (m.index != BossPacket.RIM && m.endedAt < 0 && m.age == m.warn) land(m);
            boolean slow = m.index < 0 && m.age > m.warn + 4 && crumble < 0;
            if (!m.painted || (m.index == BossPacket.RIM ? crumble >= 0 : slow ? m.age % 20 == 0 : m.age % 2 == 0 || Math.abs(m.age - m.warn) < 3)) paint(m);
        }
    }

    private static void sameLevel() {
        ClientLevel now = Minecraft.getInstance().level;
        if (now == level) return;
        level = now;
        for (Mark m : MARKS) Minecraft.getInstance().getTextureManager().release(m.id);
        MARKS.clear();
        if (now == null) BARS.clear();
    }

    /** The hit: shaking and dust. The rest is drawn from the age. */
    private static void land(Mark m) {
        Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double far = Math.max(0, Math.hypot(eye.x - m.zone.x, eye.z - m.zone.z) - m.zone.size);
        float now = (float) (m.s.shake * m.a.shake * Math.max(0, 1 - far / 14));
        if (m.index >= 0 && now > (shakeAge > 5 ? 0 : shake)) {
            shake = now;
            shakeAge = 0;
        }
        if (m.a.pieces.isEmpty() || m.index < 0) return;
        for (int i = 0; i < m.ground.length; i++) {
            if (Double.isNaN(m.ground[i]) || (BossPaint.hash(i, 5, m.seed) & 3) != 0) continue;
            double x = m.left + i % m.blocksX + 0.5, z = m.top + i / m.blocksX + 0.5;
            if (m.zone.edge(x, z) < 0 || m.travel > 0) continue;
            BlockState of = m.thrown != null ? m.thrown : level.getBlockState(BlockPos.containing(x, m.ground[i] - 0.1, z));
            if (of.isAir()) continue;
            for (int k = 0; k < 3; k++) {
                level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, of), x + level.random.nextDouble() - 0.5, m.ground[i] + 0.1, z + level.random.nextDouble() - 0.5,
                        0, 0.15 + level.random.nextDouble() * 0.2, 0);
            }
        }
    }

    private static void paint(Mark m) {
        if (!m.painted || m.age % 10 == 0) {
            for (int i = 0; i < m.ground.length; i++) {
                m.ground[i] = BossGround.top(level, m.left + i % m.blocksX, m.top + i / m.blocksX, m.zone.y, (int) Math.min(16, Math.ceil(m.zone.up)), (int) m.zone.down);
            }
        }
        m.painted = true;
        int w = m.blocksX * 16, h = m.blocksZ * 16, crumble = m.age - m.end();
        if (m.index == BossPacket.RIM) {
            BossPaint.rim(m.values, w, h, m.left * 16, m.top * 16, m.zone, crumble, m.seed);
        } else {
            byte[] pattern = pattern(m.index >= 0 && !m.a.pattern.isEmpty() ? m.a.pattern : m.s.pattern);
            int stay = m.endedAt >= 0 ? 0 : m.stay, warn = m.endedAt >= 0 ? Math.min(m.warn, m.endedAt) : m.warn, travel = m.endedAt >= 0 ? Math.max(0, m.endedAt - warn) : m.travel;
            BossPaint.paint(m.values, w, h, m.left * 16, m.top * 16, m.zone, pattern, (int) Math.sqrt(pattern.length), m.age, warn, travel, stay, m.seed);
        }
        int[] colors = {0, abgr(m.s.markDark), abgr(m.s.markMid), abgr(m.s.markLight), abgr(m.s.markHot)};
        NativeImage image = m.texture.getPixels();
        if (image == null) return;
        boolean raise = m.index != BossPacket.RIM && crumble < 0;
        for (int z = 0, i = 0; z < h; z++) {
            for (int x = 0; x < w; x++, i++) {
                int v = m.values[i];
                image.setPixelRGBA(x, z, colors[v]);
                boolean border = raise && v > 0 && m.zone.edge(m.left + (x + 0.5) / 16, m.top + (z + 0.5) / 16) < 2 / 16.0;
                image.setPixelRGBA(w + x, z, border ? colors[v == 4 ? 4 : 3] : 0);
            }
        }
        m.texture.upload();
    }

    private static int abgr(int rgb) {
        return 0xFF000000 | (rgb & 255) << 16 | rgb & 0xFF00 | rgb >> 16 & 255;
    }

    /** A drawn tile: the four grey steps of the picture are the values 0 to 3. */
    private static byte[] pattern(String name) {
        return PATTERNS.computeIfAbsent(name, key -> {
            ResourceLocation id = BossVersion.id("examplemod:textures/boss/pattern/" + key + ".png");
            try (InputStream in = Minecraft.getInstance().getResourceManager().getResourceOrThrow(id).open(); NativeImage image = NativeImage.read(in)) {
                int side = Math.min(image.getWidth(), image.getHeight());
                byte[] out = new byte[side * side];
                for (int i = 0; i < out.length; i++) out[i] = (byte) ((image.getPixelRGBA(i % side, i / side) & 255) >> 6);
                return out;
            } catch (IOException ex) {
                LogUtils.getLogger().error("Boss kit: no pattern {}", id, ex);
                return new byte[256];
            }
        });
    }

    // ---------------------------------------------------------------- every frame

    /** @param pose the camera's turn is in it already, or in the game's own matrix */
    static void render(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 camera, float partial) {
        if (level == null || Minecraft.getInstance().level != level) return;
        for (Mark m : MARKS) {
            if (!m.painted || Math.hypot(camera.x - m.zone.x, camera.z - m.zone.z) > 72 + m.zone.size) continue;
            RenderType type = RenderType.entityCutoutNoCull(m.id);
            VertexConsumer out = buffers.getBuffer(type);
            boolean raised = m.index != BossPacket.RIM && m.age < m.end();
            for (int i = 0; i < m.ground.length; i++) {
                if (Double.isNaN(m.ground[i])) continue;
                int bx = i % m.blocksX, bz = i / m.blocksX;
                double reach = m.zone.edge(m.left + bx + 0.5, m.top + bz + 0.5);
                if (reach < -0.75) continue;                            // nothing of the mark in this block
                float x = (float) (m.left + bx - camera.x), y = (float) (m.ground[i] - camera.y), z = (float) (m.top + bz - camera.z);
                flat(out, pose, x, y + 0.012f, z, bx / (2f * m.blocksX), bz / (float) m.blocksZ, 1 / (2f * m.blocksX), 1f / m.blocksZ);
                if (raised && reach < 0.8) {
                    for (int k = 1; k <= RAISED; k++) flat(out, pose, x, y + 0.012f + k / 16f, z, 0.5f + bx / (2f * m.blocksX), bz / (float) m.blocksZ, 1 / (2f * m.blocksX), 1f / m.blocksZ);
                }
            }
            buffers.endBatch(type);
            if (m.index >= 0 && m.endedAt < 0) {
                if (m.falling != null) falling(m, pose, buffers, camera, partial);
                if (m.flying != null && m.zone.shape != BossZone.LINE) flying(m, pose, buffers, camera, partial);
                if (m.chain != null) chain(m, pose, buffers, camera, partial);
                pieces(m, pose, buffers, camera, partial);
            }
        }
        buffers.endBatch();
    }

    private static void flat(VertexConsumer out, PoseStack pose, float x, float y, float z, float u, float v, float du, float dv) {
        BossDraw.vertex(out, pose.last(), x, y, z, u, v, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        BossDraw.vertex(out, pose.last(), x, y, z + 1, u, v + dv, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        BossDraw.vertex(out, pose.last(), x + 1, y, z + 1, u + du, v + dv, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        BossDraw.vertex(out, pose.last(), x + 1, y, z, u + du, v, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
    }

    /** Comes down in the last ticks of the warning and is there with the hit. */
    private static void falling(Mark m, PoseStack pose, MultiBufferSource buffers, Vec3 camera, float partial) {
        float left = m.warn - m.age - partial;
        if (left > 14 || left < -1) return;
        float size = (float) Mth.clamp(m.zone.size * 0.6, 0.6, 1.5);
        double y = m.zone.y + Math.max(0, left) * Math.max(0, left) * 0.05 + Math.max(0, left) * 0.35;
        block(m.falling, m.zone.x, y, m.zone.z, size, size * 1.7f, m.seed & 255, 0, pose, buffers, camera);
    }

    /** Out of the hand, in a bow, down on the mark with the hit. */
    private static void flying(Mark m, PoseStack pose, MultiBufferSource buffers, Vec3 camera, float partial) {
        Entity boss = level.getEntity(m.entity);
        int fly = BossPose.flight(m.s, m.a);
        float left = m.warn - m.age - partial;
        if (boss == null || left > fly || left < -1) return;
        double u = Mth.clamp(1 - left / fly, 0, 1), far = Math.hypot(m.zone.x - boss.getX(), m.zone.z - boss.getZ());
        double y = Mth.lerp(u, boss.getY() + boss.getBbHeight() * 0.9, m.zone.y) + (1.2 + far * 0.14) * 4 * u * (1 - u);
        float size = (float) Mth.clamp(m.zone.size * 0.4, 0.45, 1.3);
        block(m.flying, Mth.lerp(u, boss.getX(), m.zone.x), y, Mth.lerp(u, boss.getZ(), m.zone.z), size, size, (m.age / 2 & 7) + (m.seed & 248), 30, pose, buffers, camera);
    }

    /** Links run out with the hit, and back again. */
    private static void chain(Mark m, PoseStack pose, MultiBufferSource buffers, Vec3 camera, float partial) {
        float t = m.age + partial - m.warn, back = 9;
        if (t < 0 || t > m.travel + back) return;
        double front = m.zone.size * (t < m.travel ? t / m.travel : 1 - (t - m.travel) / back), y = m.zone.y + 1.1;
        float turn = (float) Math.toDegrees(Math.atan2(m.zone.dirX, m.zone.dirZ));
        for (double d = front; d > 0.8; d -= 0.95) {
            double x = m.zone.x + m.zone.dirX * d, z = m.zone.z + m.zone.dirZ * d;
            pose.pushPose();
            pose.translate(x - camera.x, y - camera.y, z - camera.z);
            pose.mulPose(Axis.YP.rotationDegrees(turn));
            pose.mulPose(Axis.XP.rotationDegrees(90));
            boolean end = d == front && m.flying != null;
            if (!end) pose.scale(1.4f, 1, 1.4f);
            pose.translate(-0.5, -0.5, -0.5);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(end ? m.flying : m.chain, pose, buffers, LevelRenderer.getLightColor(level, BlockPos.containing(x, y, z)), OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }

    /** Blocks of the ground, or spikes: up at once, back slowly. */
    private static void pieces(Mark m, PoseStack pose, MultiBufferSource buffers, Vec3 camera, float partial) {
        if (m.a.pieces.isEmpty() || m.age < m.warn || m.age > m.warn + m.travel + TOSS.length) return;
        for (int i = 0; i < m.ground.length; i++) {
            if (Double.isNaN(m.ground[i])) continue;
            int bx = m.left + i % m.blocksX, bz = m.top + i / m.blocksX, h = BossPaint.hash(bx, bz, m.seed);
            if ((h & 255) / 255f > m.a.piecesMany) continue;
            double x = bx + 0.25 + (h >> 8 & 255) / 510.0, z = bz + 0.25 + (h >> 16 & 255) / 510.0;
            if (m.zone.edge(x, z) < 0.15) continue;
            float since = m.age + partial - m.warn - (m.travel <= 0 ? (h >> 24 & 1) : (float) m.zone.way(x, z) * m.travel);
            if (since < 0 || since >= TOSS.length - 1) continue;
            int step = (int) since;
            float up = Mth.lerp(since - step, TOSS[step], TOSS[step + 1]);
            boolean spike = m.thrown != null;
            float big = 0.55f + (h >> 4 & 15) / 15f * 0.4f, high = m.a.piecesHigh * (0.45f + (h >> 20 & 15) / 15f * 0.75f);
            BlockState of = spike ? m.thrown : level.getBlockState(BlockPos.containing(x, m.ground[i] - 0.1, z));
            if (of.getRenderShape() != RenderShape.MODEL) continue;
            if (spike) block(of, x, m.ground[i] - high + high * up, z, big, high * 1.15f, h >> 12 & 255, 9, pose, buffers, camera);     // stands in the ground
            else block(of, x, m.ground[i] - big + high * up, z, big, big, h >> 12 & 255, 14, pose, buffers, camera);
        }
    }

    /** One block, standing on y, size wide and tall high, turned and leaning a little. */
    private static void block(BlockState state, double x, double y, double z, float size, float tall, int turn, float lean, PoseStack pose, MultiBufferSource buffers, Vec3 camera) {
        int light = LevelRenderer.getLightColor(level, BlockPos.containing(x, y + tall + 0.2, z));
        pose.pushPose();
        pose.translate(x - camera.x, y - camera.y, z - camera.z);
        pose.mulPose(Axis.YP.rotationDegrees((turn & 7) * 11.25f));
        if (lean > 0) {
            pose.mulPose(Axis.XP.rotationDegrees(((turn >> 3 & 7) / 3.5f - 1) * lean));
            pose.mulPose(Axis.ZP.rotationDegrees(((turn >> 5 & 7) / 3.5f - 1) * lean));
        }
        pose.scale(size, tall, size);
        pose.translate(-0.5, 0, -0.5);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    /** Degrees to add to yaw, pitch and roll. Obeys the game's own Distortion Effects slider. */
    static float[] camera(float partial) {
        float t = shakeAge + partial;
        if (shake <= 0 || t > 9) return new float[3];
        float by = shake * (1 - t / 9) * (1 - t / 9) * Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        int step = (int) t;
        float a = step % 2 == 0 ? 1 : -0.7f, b = (BossPaint.hash(step, 1, 5) & 255) / 127.5f - 1;
        return new float[]{b * by * 1.1f, a * by * 1.7f, b * by * 1.5f};
    }
}
