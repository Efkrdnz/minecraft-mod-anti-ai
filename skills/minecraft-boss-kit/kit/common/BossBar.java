package com.example.examplemod.boss;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Client. The health bar, drawn from textures/boss/bar/NAME.png, 192 x 64:
 * row 0 the empty bar, row 5 the full one, row 10 what was just lost (182 x 5 each); from row 16 on the left end (24 x 17), the right end (24 x 17),
 * the mark of a phase (5 x 9) and the same mark when that phase is over (5 x 9); from row 40 on the frame (184 x 7).
 * The place, the moving down of other bars and the health itself come from vanilla's own boss bar.
 */
final class BossBar {
    private static final int LONG = 182;

    private static final class Seen {
        int now, late, wait, unused;
    }

    private static final Map<UUID, Seen> SEEN = new HashMap<>();

    private BossBar() {
    }

    static void forget() {
        SEEN.clear();
    }

    /** What was lost stays light for half a second, then runs after the bar. */
    static void tick() {
        for (Iterator<Seen> all = SEEN.values().iterator(); all.hasNext(); ) {
            Seen b = all.next();
            if (++b.unused > 100) all.remove();
            if (b.wait > 0) b.wait--;
            else if (b.late > b.now) b.late = Math.max(b.now, b.late - 2);
        }
    }

    /** True: drawn, vanilla's own must not come. */
    static boolean draw(GuiGraphics g, UUID id, Component name, float progress, int x, int y) {
        BossSettings s = BossClient.bar(id);
        if (s == null) return false;
        int now = Math.round(progress * LONG);
        if (progress > 0 && now == 0) now = 1;
        Seen b = SEEN.computeIfAbsent(id, key -> new Seen());
        b.unused = 0;
        if (now < b.now) b.wait = 10;
        if (now > b.late) b.late = now;
        b.now = now;
        ResourceLocation art = BossVersion.id("examplemod:textures/boss/bar/" + s.bar + ".png");
        part(g, art, x - 1, y - 1, 0, 40, 184, 7);
        part(g, art, x, y, 0, 0, LONG, 5);
        if (b.late > now) part(g, art, x + now, y, now, 10, b.late - now, 5);
        if (now > 0) part(g, art, x, y, 0, 5, now, 5);
        for (float at : s.phaseAt) part(g, art, x + Math.round(at * LONG) - 2, y - 2, progress > at ? 48 : 53, 16, 5, 9);
        part(g, art, x - 19, y - 6, 0, 16, 24, 17);
        part(g, art, x + LONG - 5, y - 6, 24, 16, 24, 17);
        Minecraft mc = Minecraft.getInstance();
        g.drawString(mc.font, name, x + LONG / 2 - mc.font.width(name) / 2, y - 10, s.nameColor);
        return true;
    }

    private static void part(GuiGraphics g, ResourceLocation art, int x, int y, int u, int v, int w, int h) {
        g.blit(art, x, y, (float) u, (float) v, w, h, 192, 64);
    }
}
