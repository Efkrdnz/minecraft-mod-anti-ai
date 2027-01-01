package com.example.examplemod.editor;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Client. Shows drawn slashes in the world. Every drawing becomes one picture with all its frames, worked out here and drawn with a vanilla
 * render type: a shader pack treats it like any mob, and nothing has to be registered.
 */
public final class SlashView {
    /** A drawing as a texture. */
    static final class Baked {
        final ResourceLocation id;
        final SlashRing.Sheet sheet;

        Baked(SlashDrawing d, boolean air, boolean whole) {
            sheet = SlashRing.bake(d, air, whole);
            NativeImage image = new NativeImage(sheet.width(), sheet.height(), true);
            for (int y = 0; y < sheet.height(); y++) {
                for (int x = 0; x < sheet.width(); x++) {
                    int c = sheet.pixels()[y * sheet.width() + x];
                    image.setPixelRGBA(x, y, c & 0xFF00FF00 | (c & 255) << 16 | c >> 16 & 255);
                }
            }
            id = ResourceLocation.tryParse("examplemod:drawn_slash/" + number++);
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
        }

        void release() {
            Minecraft.getInstance().getTextureManager().release(id);
        }
    }

    private static final class Shown {
        final SlashDrawing drawing;
        final Baked baked;
        final LivingEntity attacker;
        final SlashRing.Plane plane;
        final int seed;
        final Vec3 at;                                                   // only for the line on somebody who was hit
        final float[] way;
        int age;

        Shown(SlashDrawing drawing, Baked baked, LivingEntity attacker, SlashRing.Plane plane, int seed, Vec3 at, float[] way) {
            this.drawing = drawing;
            this.baked = baked;
            this.attacker = attacker;
            this.plane = plane;
            this.seed = seed;
            this.at = at;
            this.way = way;
        }

        int life() {
            return at != null ? 5 : drawing.life;
        }
    }

    private static final int KEPT = 48;
    private static final float HEIGHT = 0.55f;
    private static final Map<SlashDrawing, Baked> BAKED = new LinkedHashMap<>(16, 0.75f, true);
    private static final List<Shown> SHOWN = new ArrayList<>();
    private static ClientLevel level;
    private static boolean airWas;
    private static int number;
    private static long lastPress = -100, lastAsk = -100, ticks;

    private SlashView() {
    }

    static Baked baked(SlashDrawing d) {
        if (airWas != SlashSettings.air) {
            clear();
            airWas = SlashSettings.air;
        }
        Baked b = BAKED.get(d);
        if (b != null) return b;
        if (BAKED.size() >= KEPT) {
            for (Iterator<Map.Entry<SlashDrawing, Baked>> it = BAKED.entrySet().iterator(); it.hasNext(); ) {
                Baked old = it.next().getValue();
                if (SHOWN.stream().anyMatch(s -> s.baked == old)) continue;
                old.release();
                it.remove();
                break;
            }
        }
        b = new Baked(d, SlashSettings.air, false);
        BAKED.put(d.copy(), b);
        return b;
    }

    private static void clear() {
        SHOWN.clear();
        BAKED.values().forEach(Baked::release);
        BAKED.clear();
    }

    // ---------------------------------------------------------------- the attack key

    /** Before the vanilla hit of this click. Asks the server for the slash; it decides. While the key is held on a block this comes every tick. */
    static void clicked() {
        LocalPlayer player = Minecraft.getInstance().player;
        boolean held = ticks - lastPress <= 1;
        lastPress = ticks;
        if (held || player == null || player.isSpectator() || ticks - lastAsk < SlashSettings.gapTicks || SlashItems.drawing(player.getMainHandItem()) == null) return;
        // The first blow at a tree is work, not a swing. A sword does no work
        if (!(player.getMainHandItem().getItem() instanceof SwordItem) && Minecraft.getInstance().hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) return;
        lastAsk = ticks;
        EditorLoader.ask(SlashAsk.SWING);
    }

    // ---------------------------------------------------------------- what the server says

    public static void received(SlashPacket p) {
        ClientLevel now = Minecraft.getInstance().level;
        if (now == null || !(now.getEntity(p.attacker()) instanceof LivingEntity attacker)) return;
        SlashDrawing d = SlashItems.drawing(attacker.getMainHandItem());
        if (d == null) return;
        Baked b = baked(d);
        if (p.line()) {
            SHOWN.add(new Shown(d, b, attacker, null, 0, p.at(), new float[]{(float) p.way().x, (float) p.way().y, (float) p.way().z}));
            return;
        }
        SHOWN.add(new Shown(d.copy(), b, attacker, SlashRing.plane(DrawnSlash.tilt(d, p.seed()), p.yaw(), p.pitch(), p.toLeft()), p.seed(), null, null));
        ResourceLocation sound = SlashSettings.sound.isEmpty() ? null : ResourceLocation.tryParse(SlashSettings.sound);
        if (sound != null) {
            now.playLocalSound(attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvent.createVariableRangeEvent(sound), SoundSource.PLAYERS, SlashSettings.volume,
                    0.92f + SlashRing.pick(p.seed(), 5, 20) / 100f, false);
        }
    }

    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != level) {
            level = mc.level;
            clear();
        }
        if (level == null || mc.isPaused()) return;
        ticks++;
        if (EditorSetup.holdsEffects()) return;
        SHOWN.removeIf(s -> ++s.age >= s.life() || s.attacker.isRemoved());
    }

    // ---------------------------------------------------------------- drawing

    /** After the entities. The pose holds the camera's turn, or nothing: whichever the loader hands out at that stage. */
    static void render(PoseStack stack, Camera camera, float partial) {
        if (SHOWN.isEmpty()) return;
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        PoseStack.Pose pose = stack.last();
        Vec3 eye = camera.getPosition();
        for (Shown s : SHOWN) {
            RenderType type = RenderType.entityCutoutNoCull(s.baked.id);
            VertexConsumer out = buffers.getBuffer(type);
            SlashRing.Out to = (x, y, z, u, v) -> EditorBase.vertex(out, pose, x, y, z, u, v, LightTexture.FULL_BRIGHT);
            if (s.at != null) {
                Vec3 c = s.at.subtract(eye);
                SlashRing.impact((float) c.x, (float) c.y, (float) c.z, s.way, s.age, s.baked.sheet, to);
            } else {
                Entity e = s.attacker;
                Vec3 c = e.getPosition(partial).add(0, e.getBbHeight() * HEIGHT, 0).subtract(eye);
                float x = (float) c.x, y = (float) c.y, z = (float) c.z;
                SlashRing.ring(s.plane, x, y, z, s.drawing, s.baked.sheet, SlashRing.stage(s.age, s.drawing.life), to);
                SlashRing.sparks(s.plane, x, y, z, s.drawing, s.baked.sheet, s.age + partial, s.seed, SlashSettings.sparks, to);
            }
            buffers.endBatch(type);
        }
    }
}
