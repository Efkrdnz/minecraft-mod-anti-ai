package com.example.examplemod.client.art;

import net.minecraft.client.gui.GuiGraphics;

/**
 * A HUD element that shows an amount. It walks to the new amount frame by frame, drops fast, fills
 * slowly, sits a texel lower for a moment when something was taken, and goes away when it is not needed.
 * Call tick() once per client tick and draw() from the HUD layer.
 */
public final class ArtMeter {
    private final ArtSheet sheet;
    private final int stayTicks;
    private final int idle;
    private int clock;
    private int shown = -1;
    private int knock;
    private int stay;

    /** From the config: no idle movement. */
    public static boolean still;

    /** stayTicks: how long it stays on screen when full and unused. -1: always. */
    public ArtMeter(ArtSheet sheet, int stayTicks) {
        this(sheet, stayTicks, 1);
    }

    /** idle: pictures per amount that play in a loop, as export.meter(..., idle=n) lays them out. */
    public ArtMeter(ArtSheet sheet, int stayTicks, int idle) {
        this.sheet = sheet;
        this.stayTicks = stayTicks;
        this.idle = idle;
    }

    private int at(float value) {
        int last = sheet.frames() / idle - 1;
        if (value <= 0 || value >= 1) return value <= 0 ? 0 : last;
        return Math.max(1, Math.min(last - 1, Math.round(value * last)));
    }

    public void tick(float value) {
        int goal = at(value);
        clock++;
        if (shown < 0) shown = goal;
        if (goal < shown) {
            if (knock == 0) knock = 4;
            shown = Math.max(goal, shown - Math.max(1, (shown - goal + 1) / 2));
        } else if (goal > shown) {
            shown++;
        }
        if (knock > 0) knock--;
        if (value < 1 || knock > 0) stay = stayTicks;
        else if (stay > 0) stay--;
    }

    /** slide: how many texels it has to sink to leave the screen (its height), down from where it stands. */
    public void draw(GuiGraphics g, int x, int y, int slide) {
        if (shown < 0) return;
        int away = stayTicks < 0 || stay > 6 ? 0 : slide * (6 - Math.max(0, stay)) / 6;
        if (away >= slide && slide > 0) return;
        sheet.draw(g, x, y + away + (knock > 2 ? 1 : 0), shown * idle + (still ? 0 : clock / 3 % idle));
    }
}
