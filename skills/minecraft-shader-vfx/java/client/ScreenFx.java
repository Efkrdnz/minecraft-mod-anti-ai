package com.example.examplemod.vfx;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/**
 * Runs every screen effect of the mod. Client only, render thread only. It keeps its own clock beside
 * VfxManager, because it also has to end on respawn and draws at two other places in the frame.
 *
 * Per loader you call: tick() at the end of the client tick, renderWorld() after the level and
 * before the hand, renderScreen() after the hand and before the HUD, and close() on shutdown.
 */
public final class ScreenFx {
    /** One effect per slot. Slots are drawn in this order. */
    public enum Slot { SHOCKWAVE, LOW_RES, PALETTE, EDGE, IMPACT }

    /** Sets the effect's own uniforms. age counts whole ticks, so motion is stepped. */
    @FunctionalInterface
    public interface Setup { void apply(ShaderInstance shader, int age); }

    /** Corners in world space: bottom left, bottom right, top right, top left. */
    @FunctionalInterface
    public interface Corners { Vec3[] get(int age, Camera camera); }

    private static final class Active {
        final String shader;
        final int life;
        final Setup setup;
        final Corners corners;
        int age;
        boolean fresh = true;

        Active(String shader, int life, Setup setup, Corners corners) {
            this.shader = shader;
            this.life = life;
            this.setup = setup;
            this.corners = corners;
        }

        /**
         * The first tick after the start does not count. A packet starts an effect somewhere between two ticks, and a 2-tick frame
         * would otherwise stand for anything from 1 tick to 2. So it stands for its whole life and up to 1 tick more.
         */
        boolean over() {
            if (fresh) {
                fresh = false;
                return false;
            }
            return ++age >= life;
        }
    }

    /** At most this many world quads. Each one is cheap, the limit keeps the picture readable. */
    private static final int MAX_WORLD = 6;
    /** Ticks between two effects that change the brightness of the whole screen. */
    private static final int FLASH_GAP = 20;

    private static final Map<Slot, Active> SCREEN = new EnumMap<>(Slot.class);
    private static final List<Active> WORLD = new ArrayList<>();
    private static final Matrix4f VIEW_PROJ = new Matrix4f();
    private static Vec3 cameraPos = Vec3.ZERO;
    private static RenderTarget copy;
    private static ClientLevel level;
    private static LocalPlayer player;
    private static int clock;
    private static int lastFlash = -FLASH_GAP;

    /** Bind these two to the mod's config screen. */
    public static boolean enabled = true;
    public static boolean flashes = true;

    private ScreenFx() {}

    // ------------------------------------------------------------------ starting effects

    /** Replaces whatever is in the slot. life = Integer.MAX_VALUE for a state you stop yourself. */
    public static void screen(Slot slot, String shader, int life, Setup setup) {
        if (!enabled || !bind()) return;
        if (slot == Slot.IMPACT && !mayFlash()) return;
        SCREEN.put(slot, new Active(shader, life, setup, null));
    }

    public static void world(String shader, int life, Setup setup, Corners corners) {
        if (!enabled || !bind() || ShaderPacks.active()) return;     // a pack may draw it over the hand: send a sprite too
        if (WORLD.size() >= MAX_WORLD) WORLD.remove(0);
        WORLD.add(new Active(shader, life, setup, corners));
    }

    public static void stop(Slot slot) { SCREEN.remove(slot); }

    public static void clear() {
        SCREEN.clear();
        WORLD.clear();
    }

    /** True at most once per second, and never when the player turned flashes off. Ask it once per hit, also for HeavyScreen's pages. */
    public static boolean mayFlash() {
        if (!flashes || Minecraft.getInstance().options.hideLightningFlash().get()) return false;
        if (clock - lastFlash < FLASH_GAP) return false;
        lastFlash = clock;
        return true;
    }

    /** 0..1 from the vanilla "Distortion Effects" slider. Multiply every push by it. */
    public static float distortion() {
        return Minecraft.getInstance().options.screenEffectScale().get().floatValue();
    }

    /** Screen pixels per big pixel: 240 lines on the screen, the grid of the automatic GUI scale. */
    public static float bigPixel() {
        return Math.max(2, Minecraft.getInstance().getMainRenderTarget().height / 240);
    }

    // ------------------------------------------------------------------ life cycle

    /** A new level object (dimension, logout) or player object (respawn) ends every effect. */
    private static boolean bind() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != level || mc.player != player) {
            clear();
            level = mc.level;
            player = mc.player;
        }
        return level != null && player != null;
    }

    public static void tick() {
        if (!bind() || !enabled || player.isDeadOrDying()) {
            clear();
            return;
        }
        if (Minecraft.getInstance().isPaused()) return;
        clock++;
        SCREEN.values().removeIf(Active::over);
        WORLD.removeIf(Active::over);
    }

    // ------------------------------------------------------------------ drawing

    /** After the level, before the hand. view = camera rotation only, no translation. */
    public static void renderWorld(Matrix4f view, Matrix4f projection, Camera camera) {
        VIEW_PROJ.set(projection).mul(view);
        cameraPos = camera.getPosition();
        if (WORLD.isEmpty()) return;

        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        copyScene(main, true);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableBlend();
        RenderSystem.disableCull();
        for (Active a : WORLD) {
            ShaderInstance shader = VfxShaders.get(a.shader);
            if (shader == null) continue;
            shader.setSampler("SceneDepthSampler", copy.getDepthTextureId());
            shader.safeGetUniform("ViewProj").set(VIEW_PROJ);
            a.setup.apply(shader, a.age);
            Vec3[] c = a.corners.get(a.age, camera);
            draw(shader, DefaultVertexFormat.POSITION_TEX, c);
        }
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        main.bindWrite(true);
    }

    /** After the hand, before the HUD. */
    public static void renderScreen() {
        if (SCREEN.isEmpty()) return;
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableBlend();
        for (Active a : SCREEN.values()) {
            ShaderInstance shader = VfxShaders.get(a.shader);
            if (shader == null) continue;
            copyScene(main, false);
            shader.safeGetUniform("PixelSize").set(bigPixel());
            a.setup.apply(shader, a.age);
            draw(shader, DefaultVertexFormat.POSITION, null);
        }
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
        main.bindWrite(true);
    }

    private static void draw(ShaderInstance shader, VertexFormat format, Vec3[] corners) {
        shader.setSampler("SceneSampler", copy.getColorTextureId());
        RenderSystem.setShader(() -> shader);
        ScreenQuad.draw(format, corners, cameraPos);
    }

    /** A shader cannot read the target it writes to, so it reads this copy. Same size, same format. */
    private static void copyScene(RenderTarget main, boolean depth) {
        if (copy == null) copy = new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
        if (copy.width != main.width || copy.height != main.height) {
            copy.resize(main.width, main.height, Minecraft.ON_OSX);
        }
        // Forge and NeoForge only: another mod may have switched main to a depth+stencil format,
        // and a depth blit needs equal formats. Delete these lines on Fabric.
        if (main.isStencilEnabled() && !copy.isStencilEnabled()) copy.enableStencil();

        if (depth) copy.copyDepthFrom(main);
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, copy.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, main.width, main.height,
                GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
        main.bindWrite(true);
    }

    /** World position to 0..1 screen position. Null when it is behind the camera. */
    public static float[] project(Vec3 world) {
        Vec3 p = world.subtract(cameraPos);
        Vector4f v = VIEW_PROJ.transform(new Vector4f((float) p.x, (float) p.y, (float) p.z, 1));
        if (v.w <= 0.05F) return null;
        return new float[] {v.x / v.w * 0.5F + 0.5F, v.y / v.w * 0.5F + 0.5F};
    }

    public static void close() {
        clear();
        if (copy != null) copy.destroyBuffers();
        copy = null;
    }
}
