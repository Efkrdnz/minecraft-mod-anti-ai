package com.example.examplemod.editor;

import static com.example.examplemod.editor.EditorWidgets.CHANGED;
import static com.example.examplemod.editor.EditorWidgets.LABEL;
import static com.example.examplemod.editor.EditorWidgets.WHITE;
import static com.example.examplemod.editor.EditorWidgets.fit;
import static com.example.examplemod.editor.EditorWidgets.font;
import static com.example.examplemod.editor.EditorWidgets.frame;
import static com.example.examplemod.editor.EditorWidgets.part;
import static com.example.examplemod.editor.EditorWidgets.say;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

/**
 * Client. Every number of the mod's settings classes as a slider, at the right edge of the screen, with the world and the effect beside it.
 * It knows no effect by name: classes, strengths, sections, hints and ranges all come from the class and its file.
 */
final class EditorScreen extends EditorBase {
    private static final int W = 184, LINE = 15;
    /** Kept while the game runs, so that a look at the world in between loses nothing. */
    private static int model, tab, scrolled;
    private static String open = "", unfolded = "";
    private static boolean itself = true;

    private final List<SettingsModel> models = EditorStore.all();
    private final EditorWidgets.Hints hints = new EditorWidgets.Hints();
    private final List<Row> rows = new ArrayList<>();
    private int left, top, bottom, listTop, listBottom, total;
    private String said = "", more = "";
    private int saidColor = LABEL;
    private EditBox typing;
    private Consumer<String> typed;
    private Button replay, undo, save;
    private EditorWidgets.Part held;
    private boolean moved, dragsBar;

    EditorScreen() {
        super(say("title"));
    }

    private SettingsModel m() {
        return models.get(model);
    }

    private SettingsModel.Tab t() {
        return m().tabs.get(tab);
    }

    private boolean narrow() {
        return width < 400;
    }

    // ---------------------------------------------------------------- building

    @Override
    protected void init() {
        EditorReplay.opened();
        left = width - W - 4;
        top = 4;
        bottom = Math.min(height - 4, 340);
        typing = null;
        rows.clear();
        if (models.isEmpty()) return;
        model = Mth.clamp(model, 0, models.size() - 1);
        tab = Mth.clamp(tab, 0, m().tabs.size() - 1);
        int y = top + 19;
        if (models.size() > 1) {
            addWidget(new Arrow(left + W - 27, top + 3, false, () -> turn(-1)));
            addWidget(new Arrow(left + W - 16, top + 3, true, () -> turn(1)));
        }
        if (m().tabs.size() > 1) {
            int x = left + 7, room = W - 14, n = m().tabs.size(), words = m().tabs.stream().mapToInt(a -> font().width(name(a)) + 6).sum();
            if (words <= room) {
                int extra = (room - words) / n;
                for (int i = 0; i < n; i++) {
                    int w = i == n - 1 ? left + W - 7 - x : font().width(name(m().tabs.get(i))) + 6 + extra, to = i;
                    addWidget(new Tab(x, y, w, name(m().tabs.get(i)), () -> tab == to, () -> choose(to)));
                    x += w;
                }
            } else {
                addWidget(new Arrow(x, y, false, () -> choose((tab + n - 1) % n)));
                addWidget(new Tab(x + 9, y, room - 18, name(t()) + "  " + (tab + 1) + "/" + n, () -> true, () -> choose((tab + 1) % n)));
                addWidget(new Arrow(x + room - 9, y, true, () -> choose((tab + 1) % n)));
            }
            y += 16;
        }
        listTop = y + 2;
        listBottom = bottom - 43;
        int b = bottom - 27;
        replay = addRenderableWidget(Button.builder(say("replay"), x -> play()).bounds(left + 7, b, 56, 20).build());
        undo = addRenderableWidget(Button.builder(say("undo"), x -> {
            m().resetAll();
            tell("", LABEL);
            list();
            after();
        }).bounds(left + 64, b, 56, 20).build());
        save = addRenderableWidget(Button.builder(say("save"), x -> save()).bounds(left + 121, b, 56, 20).build());
        addWidget(new Check(left + W - 7 - 13 - font().width(say("itself").getString()), bottom - 40, say("itself").getString(), () -> itself, v -> itself = v, say("itself.hint").getString()));
        if (EditorStore.outdated(m())) tell(say("outdated").getString(), 0xA02020);
        else if (!EditorReplay.single()) tell(say("server").getString(), 0xA02020);
        list();
    }

    private static String name(SettingsModel.Tab t) {
        return t.object == null ? say("general").getString() : SettingsModel.words(t.name);
    }

    private static String name(SettingsModel m) {
        String s = m.type.getSimpleName();
        return SettingsModel.words(s.substring(0, s.length() - "Settings".length()));
    }

    private void turn(int way) {
        model = (model + way + models.size()) % models.size();
        tab = 0;
        scrolled = 0;
        open = "";
        said = "";
        rebuildWidgets();
    }

    private void choose(int i) {
        tab = i;
        rebuildWidgets();
    }

    /** The rows for what is unfolded now. */
    private void list() {
        for (Row r : rows) removeWidget(r);
        rows.clear();
        stopTyping(false);
        Map<String, List<SettingsModel.Entry>> sections = m().sections(t());
        if (!sections.containsKey(open) && !open.equals("-")) {
            open = sections.keySet().stream().findFirst().orElse("");
            for (var s : sections.entrySet()) {                          // rather some numbers than a page of switches
                if (s.getValue().stream().allMatch(e -> e.field.getType() == boolean.class)) continue;
                open = s.getKey();
                break;
            }
        }
        int y = 0;
        for (Map.Entry<String, List<SettingsModel.Entry>> s : sections.entrySet()) {
            boolean on = open.equals(s.getKey());
            y = add(new Head(s.getKey(), s.getValue(), on), y);
            if (!on) continue;
            for (SettingsModel.Entry e : s.getValue()) y = add(row(e), y);
            y += 3;
        }
        total = y;
        scrolled = Mth.clamp(scrolled, 0, Math.max(0, total - (listBottom - listTop - 4)));
        place();
    }

    private int add(Row r, int y) {
        r.at = y;
        rows.add(r);
        addWidget(r);
        return y + r.getHeight() + 1;
    }

    private void place() {
        for (Row r : rows) {
            r.setY(listTop + 2 + r.at - scrolled);
            r.moved();
            r.visible = r.getY() + r.getHeight() > listTop + 2 && r.getY() < listBottom - 2;
        }
    }

    private Row row(SettingsModel.Entry e) {
        Class<?> k = e.field.getType();
        if (k == boolean.class) return new Flag(e);
        if (k.isEnum()) return new Choice(e);
        if (k == String.class) return new Text(e);
        if (k.isArray()) return new Curve(e);
        return e.color ? new Shade(e) : new Number(e);
    }

    // ---------------------------------------------------------------- doing

    private void put(SettingsModel.Entry e, Object v) {
        m().set(t(), e, v);
        moved = true;
        if (said.length() > 0 && saidColor == LABEL) said = "";
    }

    /** A change is complete: the mouse is up, or a number was typed. */
    private void after() {
        moved = false;
        String c = EditorReplay.command(m(), t());
        if (itself && c != null) EditorReplay.play(c);
    }

    private void play() {
        String c = EditorReplay.command(m(), t());
        if (c != null) EditorReplay.play(c);
    }

    private void save() {
        try {
            int n = m().changes();
            EditorStore.Saved s = EditorStore.save(m());
            if (s.problems().isEmpty()) {
                tell(say(s.project() ? "saved" : "saved.config").getString(), 0x2F6B22);
                more = say("saved.hint", n, s.where()).getString();
            }
            else tell(say("by_hand", s.problems().get(0)).getString(), 0xA02020);
        } catch (IOException | RuntimeException ex) {
            com.mojang.logging.LogUtils.getLogger().error("Effect editor: not saved", ex);
            tell(say("not_saved", String.valueOf(ex.getMessage())).getString(), 0xA02020);
        }
    }

    private void tell(String s, int color) {
        said = more = s;
        saidColor = color;
    }

    @Override
    public void removed() {
        EditorReplay.closed();
    }

    // ---------------------------------------------------------------- typing a number or a text

    private void type(int x, int y, int w, String now, Consumer<String> then) {
        stopTyping(false);
        typing = new EditBox(font(), x, y, w, 14, Component.empty());
        typing.setMaxLength(120);
        typing.setValue(now);
        typing.setHighlightPos(0);
        typed = then;
        addWidget(typing);
        setFocused(typing);
    }

    private void stopTyping(boolean take) {
        if (typing == null) return;
        EditBox b = typing;
        typing = null;
        removeWidget(b);
        if (!take) return;
        typed.accept(b.getValue().trim());
        after();
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (typing != null) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_TAB) stopTyping(true);
            else if (key == GLFW.GLFW_KEY_ESCAPE) stopTyping(false);
            else typing.keyPressed(key, scan, mods);
            return true;
        }
        if (super.keyPressed(key, scan, mods)) {
            if (moved) after();
            return true;
        }
        if (key == GLFW.GLFW_KEY_R) play();
        else if (key == GLFW.GLFW_KEY_S && hasControlDown()) save();
        else if (key == EditorSetup.EDITOR_KEY) onClose();
        else return false;
        return true;
    }

    // ---------------------------------------------------------------- mouse

    private boolean inList(double x, double y) {
        return x >= left + 7 && x < left + W - 7 && y >= listTop + 2 && y < listBottom - 2;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (typing != null) {
            if (typing.isMouseOver(x, y)) return typing.mouseClicked(x, y, button);
            stopTyping(true);
        }
        if (total > listBottom - listTop - 4 && x >= left + W - 15 && x < left + W - 8 && y >= listTop && y < listBottom) {
            dragsBar = true;
            bar(y);
            return true;
        }
        boolean in = inList(x, y);
        for (Row r : rows) r.active = in;                                // a row that is half under the frame takes no click there
        boolean out = super.mouseClicked(x, y, button);
        for (Row r : rows) r.active = true;
        if (typing != null) setFocused(typing);                          // the click has just given the focus to the line under it
        held = out && getFocused() instanceof EditorWidgets.Part p ? p : null;
        return out;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (dragsBar) bar(y);
        else if (held != null && button == 0) held.drag(x, y);
        else return super.mouseDragged(x, y, button, dx, dy);
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        dragsBar = false;
        held = null;
        setDragging(false);
        if (moved) after();
        return true;
    }

    private void bar(double y) {
        int room = listBottom - listTop - 4, thumb = Math.max(9, room * room / Math.max(1, total));
        scroll((int) Math.round((y - listTop - 2 - thumb / 2.0) / Math.max(1, room - thumb) * (total - room)));
    }

    @Override
    boolean wheel(double x, double y, double turn) {
        if (x < left || typing != null) return false;
        scroll(scrolled - (int) Math.round(turn * LINE * 2));
        return true;
    }

    private void scroll(int to) {
        scrolled = Mth.clamp(to, 0, Math.max(0, total - (listBottom - listTop - 4)));
        place();
    }

    // ---------------------------------------------------------------- drawing

    @Override
    void draw(GuiGraphics g, int mx, int my, float partial) {
        if (narrow() && EditorReplay.since() < 28 && held == null) return;      // little room: the window steps aside for the effect
        EditorWidgets.panel(g, left, top, W, bottom - top);
        if (models.isEmpty()) {
            int y = top + 8;
            for (var l : font().split(say("nothing"), W - 16)) g.drawString(font(), l, left + 8, y += 10, LABEL, false);
            return;
        }
        g.drawString(font(), fit(say("title.of", name(m())).getString(), W - 40), left + 8, top + 6, LABEL, false);
        EditorWidgets.well(g, left + 7, listTop, W - 14, listBottom - listTop);
        g.enableScissor(left + 9, listTop + 2, left + W - 9, listBottom - 2);
        boolean in = inList(mx, my) && held == null;
        for (Row r : rows) r.render(g, in || r == held ? mx : -1, in || r == held ? my : -1, partial);
        g.disableScissor();
        int room = listBottom - listTop - 4;
        if (total > room) {
            int thumb = Math.max(9, room * room / total);
            frame(g, left + W - 15, listTop + 2, 6, room, 176, 0, 6, 16, 1);
            frame(g, left + W - 15, listTop + 2 + (room - thumb) * scrolled / (total - room), 6, thumb, 182, 0, 6, 9, 2);
        }
        int n = m().changes();
        String state = !said.isEmpty() ? said : n == 0 ? "" : say(n == 1 ? "change" : "changes", n).getString();
        g.drawString(font(), fit(state, W - 32 - font().width(say("itself").getString())), left + 8, bottom - 38, said.isEmpty() ? LABEL : saidColor, false);
        replay.active = EditorReplay.command(m(), t()) != null;
        undo.active = save.active = n > 0;
        for (var c : children()) if (c instanceof EditorWidgets.Part p && !(p instanceof Row) || c instanceof Button) ((net.minecraft.client.gui.components.Renderable) c).render(g, mx, my, partial);
        if (typing != null) typing.render(g, mx, my, partial);
        Object on = null;
        String text = "";
        for (var c : children()) {
            if (!(c instanceof EditorWidgets.Part p) || !p.visible || !p.isMouseOver(mx, my) || p instanceof Row && !inList(mx, my)) continue;
            on = p;
            text = p.hint;
        }
        if (replay.isMouseOver(mx, my) && !replay.active) {
            on = replay;
            text = say("replay.none").getString();
        } else if (!said.isEmpty() && mx >= left + 7 && mx < left + W - 50 && my >= bottom - 41 && my < bottom - 28) {
            on = said;
            text = more;
        }
        // Inside the window and under the line it belongs to: beside it is the effect. Not while the effect plays
        int under = on instanceof EditorWidgets.Part p ? p.getY() + p.getHeight() + 15 : on == replay ? bottom - 60 : bottom - 12;
        hints.show(g, held != null || typing != null || EditorReplay.since() < 40 ? null : on, text, left - 5, under);
    }

    // ---------------------------------------------------------------- the rows

    /** One line of the list. Its place in the list is at; y on the screen follows the scrolling. */
    private abstract class Row extends EditorWidgets.Part {
        int at;
        final SettingsModel.Entry e;

        Row(SettingsModel.Entry e, int height) {
            super(left + 9, 0, W - 26, height, Component.literal(e == null ? "" : SettingsModel.words(e.name)));
            this.e = e;
            if (e != null) hint = e.help();
        }

        void moved() {
        }

        Object now() {
            return EditorScreen.this.m().get(EditorScreen.this.t(), e);
        }

        boolean changed() {
            return m().changed(t(), e);
        }

        /** Room for the values: the last 11 pixels hold the arrow that takes a change back. */
        int inside() {
            return width - 11;
        }

        void back(GuiGraphics g, int mx, int my) {
            if (changed()) part(g, getX() + width - 10, getY() + 3, 140, onBack(mx, my) ? 9 : 0, 9, 9);
        }

        boolean onBack(double x, double y) {
            return changed() && x >= getX() + width - 11 && x < getX() + width && y >= getY() && y < getY() + 14;
        }

        boolean goBack(double x, double y) {
            if (!onBack(x, y)) return false;
            EditorWidgets.click();
            m().reset(t(), e);
            after();
            return true;
        }

        void label(GuiGraphics g, String value, int room) {
            String s = SettingsModel.words(e.name);
            g.drawString(font(), fit(s, room - font().width(value) - 8), getX() + 4, getY() + 3, LABEL, false);
            if (!value.isEmpty()) g.drawString(font(), value, getX() + room - 3 - font().width(value), getY() + 3, changed() ? 0x8A3A00 : LABEL, false);
        }
    }

    private final class Head extends Row {
        private final String title;
        private final List<SettingsModel.Entry> in;
        private final boolean on;

        Head(String title, List<SettingsModel.Entry> in, boolean on) {
            super(null, 13);
            setMessage(Component.literal(title));
            this.title = title;
            this.in = in;
            this.on = on;
            this.hint = m().hints.getOrDefault(title, "");
        }

        @Override
        boolean changed() {
            return false;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            frame(g, getX(), getY(), width, 13, 40, lit() ? 13 : 0, 16, 13, 3);
            part(g, getX() + 4, getY() + 3, on ? 63 : 56, 0, 7, 7);
            long n = in.stream().filter(e -> m().changed(t(), e)).count();
            String count = n == 0 ? "" : String.valueOf(n);
            g.drawString(font(), fit(title, width - 24 - font().width(count)), getX() + 14, getY() + 3, LABEL, false);
            if (n > 0) g.drawString(font(), count, getX() + width - 5 - font().width(count), getY() + 3, 0x8A3A00, false);
        }

        @Override
        void press(double x, double y, int button) {
            EditorWidgets.click();
            open = on ? "-" : title;
            int was = getY();
            list();
            for (Row r : rows) if (r instanceof Head h && h.title.equals(title)) scroll(scrolled + (h.getY() - was));      // the clicked line stays under the mouse
        }
    }

    private final class Flag extends Row {
        Flag(SettingsModel.Entry e) {
            super(e, 13);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            boolean v = (Boolean) now();
            part(g, getX() + 1, getY() + 1, v ? 111 : 100, lit() ? 11 : 0, 11, 11);
            g.drawString(font(), fit(SettingsModel.words(e.name), inside() - 18), getX() + 16, getY() + 3, changed() ? 0x8A3A00 : LABEL, false);
            back(g, mx, my);
        }

        @Override
        void press(double x, double y, int button) {
            if (goBack(x, y)) return;
            EditorWidgets.click();
            put(e, !(Boolean) now());
        }

        @Override
        public boolean keyPressed(int key, int scan, int mods) {
            if (key != GLFW.GLFW_KEY_ENTER && key != GLFW.GLFW_KEY_SPACE) return false;
            press(0, 0, 0);
            return true;
        }
    }

    private final class Number extends Row {
        private final EditorWidgets.Slider slider;

        Number(SettingsModel.Entry e) {
            super(e, 14);
            slider = new EditorWidgets.Slider(getX(), 0, inside(), SettingsModel.words(e.name), e.min, e.max, e.step, () -> (Double) now(), v -> put(e, v));
            slider.changed = this::changed;
            slider.type = () -> type(getX(), getY(), inside(), SettingsSource.number((Double) now()), s -> {
                if (SettingsSource.value(s.replace(',', '.')) instanceof Double d) put(e, e.typed(d));
            });
            hint = (e.help().isEmpty() ? "" : e.help() + ". ") + say("type.hint").getString();
        }

        @Override
        void moved() {
            slider.setY(getY());
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            slider.render(g, mx, my, partial);
            back(g, mx, my);
        }

        @Override
        void press(double x, double y, int button) {
            if (!goBack(x, y)) slider.press(x, y, button);
        }

        @Override
        void drag(double x, double y) {
            slider.drag(x, y);
        }

        @Override
        public boolean keyPressed(int key, int scan, int mods) {
            return slider.keyPressed(key, scan, mods);
        }
    }

    private final class Shade extends Row {
        private final EditorWidgets.Colors colors;

        Shade(SettingsModel.Entry e) {
            super(e, unfolded.equals(e.name) ? 16 + EditorWidgets.Colors.HEIGHT : 14);
            colors = unfolded.equals(e.name) ? new EditorWidgets.Colors(getX() + 5, 0, inside() - 6, () -> Math.max(0, (int) (double) (Double) now()), c -> put(e, (double) c)) : null;
        }

        @Override
        void moved() {
            if (colors != null) colors.setY(getY() + 15);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            int c = (int) (double) (Double) now(), x = getX() + inside() - 22;
            label(g, c < 0 ? say("by_effect").getString() : String.format(Locale.ROOT, "%06X", c), inside() - 24);
            EditorWidgets.slot(g, x, getY(), 22, 13);
            if (c >= 0) g.fill(x + 1, getY() + 1, x + 21, getY() + 12, 0xFF000000 | c);
            if (colors != null) colors.render(g, mx, my, partial);
            back(g, mx, my);
        }

        @Override
        void press(double x, double y, int button) {
            if (goBack(x, y)) return;
            if (y >= getY() + 14) {
                if (colors != null) colors.press(x, y, button);
                return;
            }
            EditorWidgets.click();
            if (button == 1) {
                type(getX(), getY(), inside(), String.format(Locale.ROOT, "%06X", (int) (double) (Double) now()), s -> {
                    String h = s.replaceFirst("^(#|0x)", "");
                    if (h.matches("[0-9a-fA-F]{6}")) put(e, (double) Integer.parseInt(h, 16));
                });
                return;
            }
            unfolded = unfolded.equals(e.name) ? "" : e.name;
            list();
        }

        @Override
        void drag(double x, double y) {
            if (colors != null) colors.drag(x, y);
        }
    }

    /** A list of numbers, one per tick for example: pull the bars. When its numbers are of different kinds, each is typed instead. */
    private final class Curve extends Row {
        private static final int HIGH = 34;
        private final boolean bars, on;

        Curve(SettingsModel.Entry e) {
            super(e, unfolded.equals(e.name) ? 16 + HIGH : 14);
            on = unfolded.equals(e.name);
            double[] v = (double[]) now(), a = Arrays.stream(v).map(Math::abs).sorted().toArray();
            bars = a.length > 1 && a[a.length - 1] <= 20 * Math.max(a[a.length / 2], 1e-6);
            hint = (e.help().isEmpty() ? "" : e.help() + ". ") + say("list.hint").getString();
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            double[] v = (double[]) now();
            int hover = -1;
            if (on && bars && my >= getY() + 15 && mx >= getX() + 4) hover = Math.min(v.length - 1, (mx - getX() - 4) / cell(v.length));
            label(g, hover >= 0 && hover < v.length ? (hover + 1) + ": " + SettingsSource.number(v[hover]) : on ? "" : v.length + "", inside() - (on ? 0 : 34));
            if (!on) {
                int x = getX() + inside() - 32;
                EditorWidgets.window(g, x, getY(), 32, 13);
                if (bars) draw(g, v, x + 2, getY() + 2, Math.max(1, 28 / v.length), 9, -1);
                else g.drawString(font(), "...", x + 12, getY() + 2, WHITE, false);
            } else if (bars) {
                EditorWidgets.window(g, getX() + 2, getY() + 14, cell(v.length) * v.length + 4, HIGH);
                draw(g, v, getX() + 4, getY() + 16, cell(v.length), HIGH - 4, hover);
            } else {
                EditorWidgets.window(g, getX() + 2, getY() + 14, inside() - 4, 15);
                g.drawString(font(), fit(text(v), inside() - 12), getX() + 6, getY() + 17, WHITE, false);
            }
            back(g, mx, my);
        }

        private int cell(int n) {
            return Math.max(3, (inside() - 8) / n);
        }

        private void draw(GuiGraphics g, double[] v, int x, int y, int cell, int high, int hover) {
            double lo = Math.min(0, e.min), hi = Math.max(0, e.max);
            int zero = y + (int) Math.round(hi / (hi - lo) * (high - 1));
            for (int i = 0; i < v.length; i++) {
                int to = y + (int) Math.round((hi - Mth.clamp(v[i], lo, hi)) / (hi - lo) * (high - 1)), a = Math.min(zero, to), b = Math.max(zero, to) + 1, w = cell > 3 ? cell - 1 : cell;
                g.fill(x + i * cell, a, x + i * cell + w, b, i == hover ? 0xFFFFE58A : 0xFF8F97C6);
                g.fill(x + i * cell, to, x + i * cell + w, to + 1, 0xFFE6E9FF);
            }
            g.fill(x, zero, x + cell * v.length, zero + 1, 0x60FFFFFF);
        }

        private static String text(double[] v) {
            StringBuilder b = new StringBuilder();
            for (double d : v) b.append(b.length() == 0 ? "" : ", ").append(SettingsSource.number(d));
            return b.toString();
        }

        @Override
        void press(double x, double y, int button) {
            if (goBack(x, y)) return;
            if (button == 1 || on && !bars && y >= getY() + 14) {
                type(getX(), getY(), inside(), text((double[]) now()), s -> {
                    if (SettingsSource.value("{" + s + "}") instanceof double[] d && d.length > 0 && d.length <= 64) put(e, Arrays.stream(d).map(e::typed).toArray());
                });
            } else if (on && y >= getY() + 14) {
                drag(x, y);
            } else {
                EditorWidgets.click();
                unfolded = on ? "" : e.name;
                list();
            }
        }

        @Override
        void drag(double x, double y) {
            if (!on || !bars) return;
            double[] v = ((double[]) now()).clone();
            double lo = Math.min(0, e.min), hi = Math.max(0, e.max);
            int i = Mth.clamp((int) ((x - getX() - 4) / cell(v.length)), 0, v.length - 1);
            double to = hi - Mth.clamp((y - getY() - 16) / (HIGH - 5), 0, 1) * (hi - lo), d = Double.parseDouble(SettingsSource.number(Math.round(to / e.step) * e.step));
            if (d == v[i]) return;
            v[i] = d;
            put(e, v);
        }
    }

    private final class Choice extends Row {
        Choice(SettingsModel.Entry e) {
            super(e, 14);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            label(g, SettingsModel.words((String) now()), inside() - 10);
            part(g, getX() + inside() - 9, getY(), 131, lit() ? 14 : 0, 9, 14);
            back(g, mx, my);
        }

        @Override
        void press(double x, double y, int button) {
            if (goBack(x, y)) return;
            EditorWidgets.click();
            Object[] all = e.field.getType().getEnumConstants();
            for (int i = 0; i < all.length; i++) {
                if (!((Enum<?>) all[i]).name().equals(now())) continue;
                put(e, ((Enum<?>) all[(i + (button == 1 ? all.length - 1 : 1)) % all.length]).name());
                return;
            }
        }
    }

    private final class Text extends Row {
        private final boolean sound;

        Text(SettingsModel.Entry e) {
            super(e, 14);
            sound = e.name.toLowerCase(Locale.ROOT).contains("sound");
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            String v = (String) now(), last = v.substring(v.indexOf(':') + 1);
            int own = font().width(SettingsModel.words(e.name)) + 8, room = inside() - (sound ? 11 : 0);
            g.drawString(font(), SettingsModel.words(e.name), getX() + 4, getY() + 3, LABEL, false);
            EditorWidgets.slot(g, getX() + own, getY(), room - own, 14);
            g.drawString(font(), fit(v.isEmpty() ? "-" : last, room - own - 6), getX() + own + 3, getY() + 3, changed() ? CHANGED : WHITE, false);
            if (sound && !v.isEmpty()) part(g, getX() + room + 1, getY() + 3, 149, onPlay(mx, my) ? 9 : 0, 9, 9);
            back(g, mx, my);
        }

        private boolean onPlay(double x, double y) {
            return sound && x >= getX() + inside() - 11 && x < getX() + inside() && y >= getY() && y < getY() + 14;
        }

        @Override
        void press(double x, double y, int button) {
            if (goBack(x, y)) return;
            if (onPlay(x, y)) {
                ResourceLocation id = ResourceLocation.tryParse((String) now());
                if (id != null) minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(id), 1, 0.7f));
                return;
            }
            type(getX(), getY(), inside(), (String) now(), s -> put(e, s));
        }
    }

    // ---------------------------------------------------------------- small parts of the frame

    private static final class Arrow extends EditorWidgets.Part {
        private final boolean right;
        private final Runnable run;

        Arrow(int x, int y, boolean right, Runnable run) {
            super(x, y, 9, 14, say(right ? "next" : "previous"));
            this.right = right;
            this.run = run;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            part(g, getX(), getY(), right ? 131 : 122, lit() ? 14 : 0, 9, 14);
        }

        @Override
        void press(double x, double y, int button) {
            EditorWidgets.click();
            run.run();
        }
    }

    private static final class Tab extends EditorWidgets.Part {
        private final String name;
        private final java.util.function.BooleanSupplier on;
        private final Runnable run;

        Tab(int x, int y, int w, String name, java.util.function.BooleanSupplier on, Runnable run) {
            super(x, y, w, 14, Component.literal(name));
            this.name = name;
            this.on = on;
            this.run = run;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            boolean in = on.getAsBoolean();
            frame(g, getX(), getY(), width, 14, in ? 36 : lit() ? 18 : 0, 32, 18, 18, 3);
            g.drawString(font(), name, getX() + (width - font().width(name)) / 2, getY() + 3, in ? WHITE : LABEL, in);
        }

        @Override
        void press(double x, double y, int button) {
            EditorWidgets.click();
            run.run();
        }
    }

    private static final class Check extends EditorWidgets.Part {
        private final String name;
        private final java.util.function.BooleanSupplier get;
        private final Consumer<Boolean> set;

        Check(int x, int y, String name, java.util.function.BooleanSupplier get, Consumer<Boolean> set, String hint) {
            super(x, y, 13 + font().width(name), 11, Component.literal(name));
            this.name = name;
            this.get = get;
            this.set = set;
            this.hint = hint;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            part(g, getX(), getY(), get.getAsBoolean() ? 111 : 100, lit() ? 11 : 0, 11, 11);
            g.drawString(font(), name, getX() + 13, getY() + 2, LABEL, false);
        }

        @Override
        void press(double x, double y, int button) {
            EditorWidgets.click();
            set.accept(!get.getAsBoolean());
        }
    }
}
