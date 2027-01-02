package com.example.examplemod.client.art;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/**
 * A screen that is one drawn thing with places on it that you can point at: a skill tree, a shop, a map.
 * The things on it keep their own shape; what is hit is a circle round each place.
 */
public abstract class ArtNodeScreen extends Screen {
    /** x, y: middle of the place on the art. sheet: one frame per state, the same for all places or one each. */
    public record Node(String id, int x, int y, int radius, ArtSheet sheet) {}

    /** frames of a node sheet, in this order */
    public static final int LOCKED = 0, OPEN = 1, OWNED = 2, HOVER = 3, PRESSED = 4;

    protected final ArtSheet art;
    protected final ArtSheet card;
    protected final List<Node> nodes;
    protected Node hovered;
    private int focus = -1;
    private int pressed;
    private int age;
    protected int left, top;

    protected ArtNodeScreen(Component title, ArtSheet art, ArtSheet card, List<Node> nodes) {
        super(title);
        this.art = art;
        this.card = card;
        this.nodes = nodes;
    }

    /** LOCKED, OPEN or OWNED, from data the server sent. */
    protected abstract int state(Node n);

    /** Ask the server. Never decide here. */
    protected abstract void choose(Node n);

    protected abstract Component name(Node n);

    protected abstract Component text(Node n);

    /** Colour of the writing on the card, chosen for that material. */
    protected int ink() {
        return 0xFF3A2430;
    }

    @Override
    protected void init() {
        left = (width - art.w()) / 2;
        top = (height - art.h()) / 2;
    }

    @Override
    public void tick() {
        age++;
        if (pressed > 0) pressed--;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        drawBehind(g, mouseX, mouseY, partial);
        int rise = Math.round(14 * (float) Math.pow(1 - Mth.clamp((age + partial) / 5f, 0, 1), 3));
        g.pose().pushPose();
        g.pose().translate(0, rise, 0);
        art.draw(g, left, top, 0);
        hovered = focus >= 0 ? nodes.get(focus) : null;
        for (Node n : nodes) if (Mth.square(mouseX - left - n.x) + Mth.square(mouseY - top - n.y) <= n.radius * n.radius) {
            hovered = n;
            focus = -1;
        }
        for (Node n : nodes) {
            int f = n == hovered && state(n) != LOCKED ? (pressed > 0 ? PRESSED : HOVER) : state(n);
            n.sheet.draw(g, left + n.x - n.sheet.w() / 2, top + n.y - n.sheet.h() / 2, f);
        }
        if (hovered != null) card(g, hovered);
        g.pose().popPose();
    }

    /** The card hangs beside the place, on the side that has room, and never over it. */
    private void card(GuiGraphics g, Node n) {
        int x = left + n.x + n.radius + 6, y = Mth.clamp(top + n.y - card.h() / 2, 2, height - card.h() - 2);
        if (x + card.w() > width - 2) x = Math.max(2, left + n.x - n.radius - 6 - card.w());
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        card.draw(g, x, y, 0);
        g.drawString(font, name(n), x + 10, y + 8, ink(), false);
        int line = y + 20;
        for (FormattedCharSequence s : font.split(text(n), card.w() - 20)) {
            if (line > y + card.h() - 12) break;
            g.drawString(font, s, x + 10, line, ink(), false);
            line += 10;
        }
        g.pose().popPose();
    }

    /** What lies behind the art. 1.21.1: renderBackground(g, mouseX, mouseY, partial). 1.20.1: renderBackground(g). */
    protected abstract void drawBehind(GuiGraphics g, int mouseX, int mouseY, float partial);

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && hovered != null) return press(hovered);
        return super.mouseClicked(x, y, button);
    }

    /** Arrow keys go to the nearest place in that direction, Enter takes it. */
    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        int dx = key == 262 ? 1 : key == 263 ? -1 : 0, dy = key == 264 ? 1 : key == 265 ? -1 : 0;
        if ((key == 257 || key == 32) && focus >= 0) return press(nodes.get(focus));
        if (dx == 0 && dy == 0) return super.keyPressed(key, scan, mods);
        if (focus < 0) {
            focus = hovered != null ? nodes.indexOf(hovered) : 0;
            return true;
        }
        Node from = nodes.get(focus);
        double best = 1e9;
        int to = focus;
        for (int i = 0; i < nodes.size(); i++) {
            int ax = nodes.get(i).x - from.x, ay = nodes.get(i).y - from.y, ahead = ax * dx + ay * dy, aside = Math.abs(ax * dy) + Math.abs(ay * dx);
            if (ahead > 0 && ahead + aside * 2 < best) {
                best = ahead + aside * 2;
                to = i;
            }
        }
        focus = to;
        return true;
    }

    private boolean press(Node n) {
        if (state(n) == LOCKED) return true;
        pressed = 3;
        choose(n);
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
