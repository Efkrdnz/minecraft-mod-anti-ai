package com.example.examplemod.editor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

/** Client. The drawn parts that both screens are put together from. All of them come from textures/gui/effect_editor.png: paint over it for another look. */
final class EditorWidgets {
    static final ResourceLocation SHEET = ResourceLocation.tryParse("examplemod:textures/gui/effect_editor.png");
    static final int LABEL = 0x404040, WHITE = 0xFFFFFF, CHANGED = 0xFFE58A;

    private EditorWidgets() {
    }

    static Component say(String key, Object... with) {
        return Component.translatable("editor.examplemod." + key, with);
    }

    static Font font() {
        return Minecraft.getInstance().font;
    }

    static void part(GuiGraphics g, int x, int y, int u, int v, int w, int h) {
        g.blit(SHEET, x, y, u, v, w, h);
    }

    /** A frame of any size from a small drawn one: corners as they are, edges and middle repeated, never stretched. */
    static void frame(GuiGraphics g, int x, int y, int w, int h, int u, int v, int uw, int vh, int b) {
        int in = uw - 2 * b, down = vh - 2 * b;
        for (int dy = 0; dy < h; ) {
            int row = dy < b ? b - dy : dy >= h - b ? h - dy : Math.min(down, h - b - dy), sv = dy < b ? v + dy : dy >= h - b ? v + vh - (h - dy) : v + b;
            for (int dx = 0; dx < w; ) {
                int col = dx < b ? b - dx : dx >= w - b ? w - dx : Math.min(in, w - b - dx), su = dx < b ? u + dx : dx >= w - b ? u + uw - (w - dx) : u + b;
                part(g, x + dx, y + dy, su, sv, col, row);
                dx += col;
            }
            dy += row;
        }
    }

    static void panel(GuiGraphics g, int x, int y, int w, int h) {
        frame(g, x, y, w, h, 0, 0, 24, 24, 6);
    }

    static void well(GuiGraphics g, int x, int y, int w, int h) {
        frame(g, x, y, w, h, 24, 0, 16, 16, 2);
    }

    static void window(GuiGraphics g, int x, int y, int w, int h) {
        frame(g, x, y, w, h, 188, 0, 16, 16, 2);
    }

    static void slot(GuiGraphics g, int x, int y, int w, int h) {
        frame(g, x, y, w, h, 158, 0, 18, 18, 1);
    }

    /** Text that has to fit: cut, with three dots. */
    static String fit(String s, int width) {
        Font f = font();
        return f.width(s) <= width ? s : f.plainSubstrByWidth(s, width - f.width("...")).stripTrailing() + "...";
    }

    static void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
    }

    /** What the mouse rests on, after a moment. Call it last. */
    static final class Hints {
        private Object last;
        private long since;

        void show(GuiGraphics g, Object on, String text, int mx, int my) {
            show(g, on, text, mx, my, 170);
        }

        void show(GuiGraphics g, Object on, String text, int mx, int my, int wide) {
            if (on != last) {
                last = on;
                since = System.currentTimeMillis();
            }
            if (on == null || text == null || text.isEmpty() || System.currentTimeMillis() - since < 450) return;
            List<FormattedCharSequence> lines = new ArrayList<>(font().split(Component.literal(text), wide));
            g.renderTooltip(font(), lines, mx, my);
        }
    }

    /** Anything that can be hovered, clicked and dragged. */
    abstract static class Part extends AbstractWidget {
        String hint = "";

        Part(int x, int y, int w, int h, Component label) {
            super(x, y, w, h, label);
        }

        abstract void press(double x, double y, int button);

        void drag(double x, double y) {
        }

        /** Under the mouse, or reached with the Tab key. */
        final boolean lit() {
            return isHovered() || isFocused() && Minecraft.getInstance().getLastInputType().isKeyboard();
        }

        @Override
        public boolean mouseClicked(double x, double y, int button) {
            if (!active || !visible || button > 1 || !isMouseOver(x, y)) return false;
            press(x, y, button);
            return true;
        }

        @Override
        public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
            drag(x, y);
            return true;
        }

        @Override
        public boolean mouseReleased(double x, double y, int button) {
            return false;
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }

    /** A dark track with a grey handle and its name and value on it, like the sliders of the options, but lower. Arrow keys move it by one step. */
    static final class Slider extends Part {
        /** The handle stops before the number, or nobody could read it. */
        private static final int FOR_VALUE = 30;
        final String name;
        final double min, max, step;
        final DoubleSupplier get;
        final DoubleConsumer set;
        /** Right click: type a number. */
        Runnable type = () -> { };
        BooleanSupplier changed = () -> false;
        java.util.function.DoubleFunction<String> format = SettingsSource::number;

        Slider(int x, int y, int w, String name, double min, double max, double step, DoubleSupplier get, DoubleConsumer set) {
            super(x, y, w, 14, Component.literal(name));
            this.name = name;
            this.min = min;
            this.max = max;
            this.step = step;
            this.get = get;
            this.set = set;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            boolean on = lit();
            frame(g, getX(), getY(), width, 14, 72, on ? 14 : 0, 16, 14, 2);
            double v = get.getAsDouble();
            int at = (int) Math.round(Mth.clamp((v - min) / (max - min), 0, 1) * (width - 6 - FOR_VALUE));
            g.fill(getX() + width - FOR_VALUE + 1, getY() + 2, getX() + width - FOR_VALUE + 2, getY() + 12, 0x60000000);
            part(g, getX() + at, getY(), on ? 94 : 88, 0, 6, 14);
            String value = format.apply(v);
            int room = width - 8 - font().width(value);
            g.drawString(font(), fit(name, room - 4), getX() + 4, getY() + 3, WHITE, true);
            g.drawString(font(), value, getX() + width - 4 - font().width(value), getY() + 3, changed.getAsBoolean() ? CHANGED : WHITE, true);
        }

        @Override
        void press(double x, double y, int button) {
            if (button == 1) type.run();
            else drag(x, y);
        }

        @Override
        void drag(double x, double y) {
            put(min + Mth.clamp((x - getX() - 3) / (width - 6 - FOR_VALUE), 0, 1) * (max - min));
        }

        private void put(double v) {
            v = Mth.clamp(min + Math.round((v - min) / step) * step, min, max);
            if (Math.abs(v - get.getAsDouble()) > step * 0.01) set.accept(v);
        }

        @Override
        public boolean keyPressed(int key, int scan, int mods) {
            int way = key == GLFW.GLFW_KEY_LEFT ? -1 : key == GLFW.GLFW_KEY_RIGHT ? 1 : 0;
            if (way == 0) return false;
            put(get.getAsDouble() + way * step * ((mods & GLFW.GLFW_MOD_SHIFT) != 0 ? 10 : 1));
            return true;
        }
    }

    /** A drawn button: a tool of the drawing screen, or a small one with an arrow. */
    static final class Icon extends Part {
        final int u, v, size;
        final Runnable run;
        BooleanSupplier selected = () -> false;
        Supplier<Integer> color = () -> null;

        Icon(int x, int y, int u, int v, Component label, Runnable run) {
            super(x, y, 18, 18, label);
            this.u = u;
            this.v = v;
            this.size = 16;
            this.run = run;
            this.hint = label.getString();
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            boolean in = selected.getAsBoolean();
            part(g, getX(), getY(), in ? 36 : !active ? 54 : lit() ? 18 : 0, 32, 18, 18);
            Integer c = color.get();
            if (c != null) g.fill(getX() + 4, getY() + 4, getX() + 14, getY() + 14, 0xFF000000 | c);
            else part(g, getX() + 1, getY() + 1 + (in ? 1 : 0), u, v, size, size);
        }

        @Override
        void press(double x, double y, int button) {
            click();
            run.run();
        }

        @Override
        public boolean keyPressed(int key, int scan, int mods) {
            if (key != GLFW.GLFW_KEY_ENTER && key != GLFW.GLFW_KEY_SPACE) return false;
            press(0, 0, 0);
            return true;
        }
    }

    /** Hue, saturation and brightness as three strips of 4-pixel cells. Stepped, because a smooth gradient does not belong in this game. */
    static final class Colors extends Part {
        static final int CELL = 4, ROW = 9, HEIGHT = 3 * ROW;
        private final Supplier<Integer> get;
        private final IntConsumer set;
        private float hue, sat, bright;
        private int known = -1, row = -1;

        Colors(int x, int y, int w, Supplier<Integer> get, IntConsumer set) {
            super(x, y, w / CELL * CELL, HEIGHT, say("color"));
            this.get = get;
            this.set = set;
        }

        /** The hue of a grey is kept, or the slider would jump to red. */
        private void read() {
            int c = get.get() & 0xFFFFFF;
            if (c == known) return;
            known = c;
            float r = (c >> 16 & 255) / 255f, gr = (c >> 8 & 255) / 255f, b = (c & 255) / 255f, hi = Math.max(r, Math.max(gr, b)), lo = Math.min(r, Math.min(gr, b)), d = hi - lo;
            bright = hi;
            if (hi > 0) sat = d / hi;
            if (d > 0) hue = Mth.positiveModulo((hi == r ? (gr - b) / d : hi == gr ? 2 + (b - r) / d : 4 + (r - gr) / d) / 6, 1);
        }

        private float value(int r) {
            return r == 0 ? hue : r == 1 ? sat : bright;
        }

        private int color(int r, float k) {
            return Mth.hsvToRgb(r == 0 ? Math.min(k, 0.9999f) : hue, r == 1 ? k : r == 0 ? 0.85f : sat, r == 2 ? k : r == 0 ? 0.95f : Math.max(bright, 0.35f)) | 0xFF000000;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            read();
            int cells = width / CELL;
            for (int r = 0; r < 3; r++) {
                int y = getY() + r * ROW;
                g.fill(getX() - 1, y, getX() + width + 1, y + ROW - 1, 0xFF373737);
                for (int i = 0; i < cells; i++) g.fill(getX() + i * CELL, y + 1, getX() + (i + 1) * CELL, y + ROW - 2, color(r, i / (cells - 1f)));
                int at = Math.round(value(r) * (cells - 1)) * CELL;
                part(g, getX() + at - 1 + (CELL - 3) / 2, y, 204, 0, 5, 4);
            }
        }

        @Override
        void press(double x, double y, int button) {
            row = Mth.clamp((int) ((y - getY()) / ROW), 0, 2);
            drag(x, y);
        }

        @Override
        void drag(double x, double y) {
            read();
            int cells = width / CELL;
            float k = Mth.clamp((int) ((x - getX()) / CELL), 0, cells - 1) / (cells - 1f);
            if (row == 0) hue = Math.min(k, 0.9999f);
            else if (row == 1) sat = k;
            else bright = k;
            known = Mth.hsvToRgb(hue, sat, bright) & 0xFFFFFF;
            set.accept(known);
        }
    }
}
