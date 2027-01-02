package com.example.examplemod.client.art;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * A chest or machine screen whose whole body is drawn. The slots stand where the menu class puts them
 * (new Slot(container, i, x, y): x, y is the top left of the 16 x 16 item), so draw the art round those.
 */
public abstract class ArtContainerScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {
    protected final ArtSheet art;
    protected final ArtSheet work;
    private final int workX, workY;

    /** work: the part that moves while the machine works, one frame per step, drawn over the art. A chest has none: null, 0, 0. */
    protected ArtContainerScreen(M menu, Inventory bag, Component title, ArtSheet art, ArtSheet work, int workX, int workY) {
        super(menu, bag, title);
        this.art = art;
        this.work = work;
        this.workX = workX;
        this.workY = workY;
        imageWidth = art.w();
        imageHeight = art.h();
    }

    /** 0 to 1, from the menu's ContainerData. A chest can show how full it is here. */
    protected float progress() {
        return 0;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        art.draw(g, leftPos, topPos, 0);
        if (work != null) work.draw(g, leftPos + workX, topPos + workY, work.at(progress()));
    }

    /** No "Inventory" and no title in grey: the art says what it is. Narration still reads the title.
     *  A block that players can rename: draw `title` here, on a tag that is part of the art. */
    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {}

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        drawBehind(g, mouseX, mouseY, partial);
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
    }

    /** 1.20.1: call renderBackground(g). 1.21.1: leave it empty, super.render does it. */
    protected abstract void drawBehind(GuiGraphics g, int mouseX, int mouseY, float partial);
}
