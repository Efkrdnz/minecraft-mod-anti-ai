package com.example.examplemod.editor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;

/** What Minecraft 1.21.1 writes in its own way about screens and vertices. The world stays visible behind these screens, sharp and at full light. */
abstract class EditorBase extends Screen {
    EditorBase(Component title) {
        super(title);
    }

    abstract void draw(GuiGraphics g, int mx, int my, float partial);

    abstract boolean wheel(double x, double y, double turn);

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        draw(g, mx, my, partial);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sideways, double turn) {
        return wheel(x, y, turn);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v, int light) {
        out.addVertex(pose, x, y, z).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 1, 0);
    }
}
