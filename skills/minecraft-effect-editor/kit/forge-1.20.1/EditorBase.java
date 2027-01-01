package com.example.examplemod.editor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;

/** What Minecraft 1.20.1 writes in its own way about screens and vertices. The world stays visible behind these screens, at full light. */
abstract class EditorBase extends Screen {
    EditorBase(Component title) {
        super(title);
    }

    abstract void draw(GuiGraphics g, int mx, int my, float partial);

    abstract boolean wheel(double x, double y, double turn);

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        draw(g, mx, my, partial);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double turn) {
        return wheel(x, y, turn);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** The calls must follow the order of the vertex format. */
    static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v, int light) {
        out.vertex(pose.pose(), x, y, z).color(255, 255, 255, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0, 1, 0).endVertex();
    }
}
