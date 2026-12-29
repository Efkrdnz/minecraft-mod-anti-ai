package com.example.examplemod.vfx;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/** Ability icon with a torn cooldown edge. Works with shader packs on: the HUD is drawn after them. */
public final class AbilityIcon {
    public static final int UPWARD = 0;
    public static final int CLOCKWISE = 1;

    private AbilityIcon() {}

    /** icon = its own png (textures/gui/ability/dash.png), not an atlas sprite. size = its size in texels. */
    public static void draw(GuiGraphics gui, ResourceLocation icon, int x, int y, int size, int seed, float ready, int mode) {
        if (!Fx.GUI_COOLDOWN.usableInGui()) {
            gui.blit(icon, x, y, 0.0F, 0.0F, size, size, size, size);
            int left = Math.round(size * (1.0F - ready));
            gui.fill(x, y, x + size, y + left, 0xA0202024);
            return;
        }
        gui.flush();    // what was drawn before must reach the screen first
        RenderSystem.setShader(Fx.GUI_COOLDOWN::shader);
        RenderSystem.setShaderTexture(0, icon);
        int color = FxColor.pack(seed, ready, mode);
        Matrix4f m = gui.pose().last().pose();
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        b.vertex(m, x, y, 0.0F).uv(0.0F, 0.0F).color(color).endVertex();
        b.vertex(m, x, y + size, 0.0F).uv(0.0F, 1.0F).color(color).endVertex();
        b.vertex(m, x + size, y + size, 0.0F).uv(1.0F, 1.0F).color(color).endVertex();
        b.vertex(m, x + size, y, 0.0F).uv(1.0F, 0.0F).color(color).endVertex();
        BufferUploader.drawWithShader(b.end());
    }
}
