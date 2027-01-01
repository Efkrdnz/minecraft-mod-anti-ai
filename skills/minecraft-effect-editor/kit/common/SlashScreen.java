package com.example.examplemod.editor;

import static com.example.examplemod.editor.EditorWidgets.LABEL;
import static com.example.examplemod.editor.EditorWidgets.part;
import static com.example.examplemod.editor.EditorWidgets.say;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/**
 * Client. Draw a pattern on the strip, paint it, and see it bent round your own body beside it. Save puts it on the sword in the hand.
 */
final class SlashScreen extends EditorBase {
    private static final int BRUSH = 0, ERASER = 1, FILL = 2, LINE = 3;
    private static final int[] SIZES = {1, 2, 3, 5, 8};
    private static final String[] READY = {"blade", "teeth", "petals", "ink", "twin"};
    private static final int LOWER = 122, LEAST = 292;

    private static int tool, size = 2, tone = SlashDrawing.LIGHT, ready;
    private static boolean edgeColor;

    private final SlashDrawing drawing;
    private final Deque<SlashDrawing> before = new ArrayDeque<>(), after = new ArrayDeque<>();
    private final EditorWidgets.Hints hints = new EditorWidgets.Hints();
    private int left, top, wide, high, zoom, cx, cy, lower, side, vx, vw, vh;      // side: the column with the sliders. v: the window with the player
    private DynamicTexture canvas;
    private ResourceLocation canvasId;
    private SlashView.Baked preview, whole;
    private boolean dirty = true, closing, paints, changesNumbers;
    private int fromX = -1, fromY, toX, toY, paintTone, age;
    private EditorWidgets.Part held;
    private EditorWidgets.Icon undo, redo;
    private String said = "";

    private SlashScreen(SlashDrawing drawing) {
        super(say("slash.title"));
        this.drawing = drawing;
    }

    static void open() {
        Minecraft mc = Minecraft.getInstance();
        ItemStack stack = mc.player.getMainHandItem();
        if (!SlashItems.mayHold(stack)) {
            mc.player.displayClientMessage(say("slash.not_here"), true);
            return;
        }
        SlashDrawing now = SlashItems.drawing(stack), first = now != null ? now : SlashItems.file(READY[0]);
        mc.setScreen(new SlashScreen(first == null ? new SlashDrawing() : first.copy()));
    }

    // ---------------------------------------------------------------- building

    @Override
    protected void init() {
        zoom = Mth.clamp(Math.min((width - 44) / SlashDrawing.W, (height - 12 - LOWER - 46) / SlashDrawing.H), 2, 6);
        wide = Math.max(LEAST, SlashDrawing.W * zoom + 36);
        high = 20 + SlashDrawing.H * zoom + 4 + 22 + LOWER;
        int more = wide == LEAST ? 0 : Mth.clamp(height - 16 - high, 0, 60);
        high += more;
        left = (width - wide) / 2;
        top = Math.max(0, (height - high) / 2);
        cx = left + (wide - SlashDrawing.W * zoom) / 2;
        cy = top + 20;
        int y = cy + SlashDrawing.H * zoom + 6, x = left + 8;
        tool(x, y, 0, "brush", BRUSH);
        tool(x + 18, y, 16, "eraser", ERASER);
        tool(x + 36, y, 32, "fill", FILL);
        tool(x + 54, y, 48, "line", LINE);
        addRenderableWidget(new SizeButton(x + 76, y));
        for (int i = 1; i < 5; i++) {
            int t = i;
            EditorWidgets.Icon c = addRenderableWidget(new EditorWidgets.Icon(x + 98 + (i - 1) * 18, y, 0, 50, say("slash.tone." + i), () -> {
                tone = t;
                if (tool == ERASER) tool = BRUSH;
            }));
            c.color = () -> drawing.color(t);
            c.selected = () -> tone == t && tool != ERASER;
        }
        addRenderableWidget(new EditorWidgets.Icon(x + 174, y, 112, 50, say("slash.paint"), () -> change(drawing::paint)));
        addRenderableWidget(new EditorWidgets.Icon(x + 192, y, 128, 50, say("slash.ready"), () -> {
            SlashDrawing d = SlashItems.file(READY[ready = (ready + 1) % READY.length]);
            if (d != null) change(() -> drawing.set(d));
        }));
        undo = addRenderableWidget(new EditorWidgets.Icon(x + 214, y, 64, 50, say("slash.undo"), () -> step(before, after)));
        redo = addRenderableWidget(new EditorWidgets.Icon(x + 232, y, 80, 50, say("slash.redo"), () -> step(after, before)));
        addRenderableWidget(new EditorWidgets.Icon(x + 254, y, 96, 50, say("slash.clear"), () -> change(() -> java.util.Arrays.fill(drawing.tones, (byte) 0))));

        lower = y + 22;
        side = wide == LEAST ? 132 : 156;
        addRenderableWidget(new Which(x, lower, side / 2, false));
        addRenderableWidget(new Which(x + side / 2, lower, side / 2, true));
        addRenderableWidget(new EditorWidgets.Colors(x + 2, lower + 17, side - 4, () -> edgeColor ? drawing.edge : drawing.body, c -> {
            if (edgeColor) drawing.edge = c;
            else drawing.body = c;
            dirty = true;
        }));
        int s = lower + 46;
        slider(x, s, "arc", most(SlashDrawing.SPAN, SlashSettings.mostArc), 2, () -> drawing.span, v -> drawing.span = v);
        slider(x, s + 14, "thickness", SlashDrawing.THICK, 1, () -> drawing.thick, v -> drawing.thick = v);
        slider(x, s + 28, "size", most(SlashDrawing.SIZE, SlashSettings.mostReach), 1, () -> drawing.size, v -> drawing.size = v);
        slider(x, s + 42, "tilt", SlashDrawing.TILT, 1, () -> drawing.tilt, v -> drawing.tilt = v);
        slider(x, s + 56, "ticks", SlashDrawing.LIFE, 1, () -> drawing.life, v -> drawing.life = v);

        boolean project = EditorSetup.EDITOR && EditorStore.project() != null;
        vx = x + side + 5;
        vw = left + wide - 8 - vx;
        vh = LOWER + more - 32;
        int by = lower + vh + 2;
        addRenderableWidget(Button.builder(say("slash.save"), b -> save()).bounds(vx, by, project ? vw - 50 : vw, 20).build());
        if (project) addRenderableWidget(Button.builder(say("slash.ship"), b -> ship()).bounds(vx + vw - 48, by, 48, 20).build());
    }

    /** The server has the last word on this. */
    private static int[] most(int[] range, int limit) {
        return new int[]{range[0], Math.max(range[0] + 2, Math.min(range[1], limit))};
    }

    private void tool(int x, int y, int u, String name, int which) {
        EditorWidgets.Icon b = new EditorWidgets.Icon(x, y, u, 50, say("slash." + name), () -> tool = which);
        b.selected = () -> tool == which;
        addRenderableWidget(b);
    }

    private void slider(int x, int y, String name, int[] range, int step, IntSupplier get, IntConsumer set) {
        EditorWidgets.Slider s = addRenderableWidget(new EditorWidgets.Slider(x, y, side, say("slash." + name).getString(), range[0], range[1], step, get::getAsInt, v -> {
            set.accept((int) Math.round(v));
            dirty = true;
        }));
        s.hint = say("slash." + name + ".hint").getString();
    }

    // ---------------------------------------------------------------- doing

    private void keep() {
        before.push(drawing.copy());
        while (before.size() > 40) before.removeLast();
        after.clear();
        said = "";
    }

    private void change(Runnable what) {
        keep();
        what.run();
        dirty = true;
    }

    private void step(Deque<SlashDrawing> from, Deque<SlashDrawing> to) {
        if (from.isEmpty()) return;
        to.push(drawing.copy());
        drawing.set(from.pop());
        dirty = true;
    }

    private void save() {
        EditorLoader.ask(new SlashAsk(true, drawing.empty() ? new byte[0] : drawing.bytes()));
        onClose();
    }

    /** Only in a project: the item cuts with this one from now on, for everybody, without anybody drawing. */
    private void ship() {
        Path root = EditorStore.project();
        ItemStack stack = minecraft.player.getMainHandItem();
        if (root == null || stack.isEmpty()) return;
        String name = SlashItems.fileName(stack.getItem()) + ".txt";
        try {
            Path folder = root.resolve("src/main/resources/assets/examplemod/drawn_slash");
            Files.createDirectories(folder);
            Files.writeString(folder.resolve(name), drawing.text(), StandardCharsets.UTF_8);
            SlashItems.ship(stack.getItem(), drawing);
            said = say("slash.shipped", name).getString();
        } catch (IOException ex) {
            com.mojang.logging.LogUtils.getLogger().error("Drawn slash not saved into the project", ex);
            said = say("not_saved", String.valueOf(ex.getMessage())).getString();
        }
    }

    @Override
    public void tick() {
        age++;
        if (minecraft.player == null || !minecraft.player.isAlive()) onClose();
    }

    @Override
    public void removed() {
        closing = true;
        if (canvasId != null) minecraft.getTextureManager().release(canvasId);
        forget();
        canvasId = null;
        dirty = true;
    }

    private void forget() {
        if (preview != null) preview.release();
        if (whole != null) whole.release();
        preview = whole = null;
    }

    // ---------------------------------------------------------------- the strip

    private boolean onStrip(double x, double y) {
        return x >= cx - 3 && y >= cy - 3 && x < cx + SlashDrawing.W * zoom + 3 && y < cy + SlashDrawing.H * zoom + 3;
    }

    private int px(double x) {
        return Mth.clamp(Mth.floor((x - cx) / zoom), 0, SlashDrawing.W - 1);
    }

    private int py(double y) {
        return Mth.clamp(Mth.floor((y - cy) / zoom), 0, SlashDrawing.H - 1);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (onStrip(x, y) && button <= 1) {
            int a = px(x), b = py(y);
            paintTone = button == 1 || tool == ERASER ? 0 : tone;
            keep();
            if (tool == FILL && button == 0) {
                drawing.fill(a, b, tone);
            } else {
                paints = true;
                if (tool != LINE || button == 1) drawing.dot(a, b, SIZES[size], paintTone);
            }
            fromX = toX = a;
            fromY = toY = b;
            dirty = true;
            return true;
        }
        SlashDrawing was = drawing.copy();
        boolean out = super.mouseClicked(x, y, button);
        held = out && getFocused() instanceof EditorWidgets.Part p ? p : null;
        changesNumbers = held instanceof EditorWidgets.Slider || held instanceof EditorWidgets.Colors;
        if (changesNumbers) {                                            // the whole pull is one step back
            before.push(was);
            after.clear();
        }
        return out;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (paints) {
            int a = px(x), b = py(y);
            if (tool != LINE || button == 1) {
                drawing.line(toX, toY, a, b, SIZES[size], paintTone);
                dirty = true;
            }
            toX = a;
            toY = b;
            return true;
        }
        if (held != null) held.drag(x, y);
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (paints && tool == LINE && button == 0) {
            drawing.line(fromX, fromY, toX, toY, SIZES[size], paintTone);
            dirty = true;
        }
        if (changesNumbers && !before.isEmpty() && before.peek().equals(drawing)) before.pop();
        paints = changesNumbers = false;
        held = null;
        setDragging(false);
        return true;
    }

    @Override
    boolean wheel(double x, double y, double turn) {
        size = Mth.clamp(size + (turn > 0 ? 1 : -1), 0, SIZES.length - 1);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_Z && hasControlDown()) step(hasShiftDown() ? after : before, hasShiftDown() ? before : after);
        else if (key == GLFW.GLFW_KEY_Y && hasControlDown()) step(after, before);
        else if (key == EditorSetup.SLASH_KEY) onClose();
        else return super.keyPressed(key, scan, mods);
        return true;
    }

    // ---------------------------------------------------------------- drawing

    private void refresh() {
        if (canvas == null || canvasId == null) {
            canvas = new DynamicTexture(new NativeImage(SlashDrawing.W, SlashDrawing.H, true));
            canvasId = ResourceLocation.tryParse("examplemod:slash_strip");
            minecraft.getTextureManager().register(canvasId, canvas);
        }
        for (int y = 0; y < SlashDrawing.H; y++) {
            for (int x = 0; x < SlashDrawing.W; x++) {
                int t = drawing.tone(x, y), c = t == 0 ? (x / 8 + y / 8) % 2 == 0 ? 0x26232E : 0x2D2A36 : drawing.color(t);
                canvas.getPixels().setPixelRGBA(x, y, 0xFF000000 | (c & 255) << 16 | c & 0xFF00 | c >> 16 & 255);
            }
        }
        canvas.upload();
        forget();
        preview = new SlashView.Baked(drawing, SlashSettings.air, false);
        whole = new SlashView.Baked(drawing, false, true);
        dirty = false;
    }

    @Override
    void draw(GuiGraphics g, int mx, int my, float partial) {
        if (closing) return;
        if (dirty) refresh();
        EditorWidgets.panel(g, left, top, wide, high);
        g.drawString(font, title, left + 8, top + 7, LABEL, false);
        String name = EditorWidgets.fit(minecraft.player.getMainHandItem().getHoverName().getString(), wide / 2 - 16);
        if (!said.isEmpty()) name = EditorWidgets.fit(said, wide - 24 - font.width(title));
        g.drawString(font, name, left + wide - 8 - font.width(name), top + 7, said.isEmpty() ? 0x6A6A6A : 0x2F6B22, false);

        int w = SlashDrawing.W * zoom, h = SlashDrawing.H * zoom;
        EditorWidgets.window(g, cx - 2, cy - 2, w + 4, h + 4);
        g.blit(canvasId, cx, cy, w, h, 0f, 0f, SlashDrawing.W, SlashDrawing.H, SlashDrawing.W, SlashDrawing.H);
        if (paints && tool == LINE && paintTone != 0) line(g);
        else if (onStrip(mx, my) && held == null) brush(g, px(mx), py(my), tool == FILL ? 1 : SIZES[size], 0x90FFFFFF);
        part(g, cx - 13, cy + h / 2 - 3, 212, 0, 9, 7);                  // the blade goes this way
        part(g, cx + w + 4, cy + h / 2 - 3, 212, 0, 9, 7);

        undo.active = !before.isEmpty();
        redo.active = !after.isEmpty();
        for (var c : children()) if (c instanceof Renderable r) r.render(g, mx, my, partial);
        EditorWidgets.window(g, vx, lower, vw, vh);
        g.enableScissor(vx + 2, lower + 2, vx + vw - 2, lower + vh - 2);
        turning(g, vx + vw / 2, lower + vh / 2 + 2, partial);
        g.disableScissor();

        Object on = null;
        String text = "";
        for (var c : children()) {
            if (!(c instanceof EditorWidgets.Part p) || !p.isMouseOver(mx, my)) continue;
            on = p;
            text = p.hint;
        }
        if (on == null && mx >= cx - 16 && mx < cx + w + 17 && !onStrip(mx, my) && my >= cy && my < cy + h) {
            on = canvas;
            text = say("slash.way").getString();
        }
        if (on instanceof EditorWidgets.Slider p) hints.show(g, held != null ? null : on, text, left - 4, p.getY() + 29, side - 8);        // not over the slash that turns beside it
        else hints.show(g, held != null ? null : on, text, mx, my);
    }

    private void brush(GuiGraphics g, int x, int y, int d, int color) {
        SlashDrawing one = new SlashDrawing();
        one.dot(x, y, d, 1);
        for (int j = Math.max(0, y - d); j <= Math.min(SlashDrawing.H - 1, y + d); j++) {
            for (int i = Math.max(0, x - d); i <= Math.min(SlashDrawing.W - 1, x + d); i++) if (one.tone(i, j) != 0) g.fill(cx + i * zoom, cy + j * zoom, cx + (i + 1) * zoom, cy + (j + 1) * zoom, color);
        }
    }

    private void line(GuiGraphics g) {
        SlashDrawing one = new SlashDrawing();
        one.line(fromX, fromY, toX, toY, SIZES[size], 1);
        for (int j = 0; j < SlashDrawing.H; j++) {
            for (int i = 0; i < SlashDrawing.W; i++) if (one.tone(i, j) != 0) g.fill(cx + i * zoom, cy + j * zoom, cx + (i + 1) * zoom, cy + (j + 1) * zoom, 0xFF000000 | drawing.color(paintTone));
        }
    }

    /** The player with the slash round them, turning slowly. The swing plays at its real speed, then the whole slash stays for a look. While you draw it stays all the time. */
    private void turning(GuiGraphics g, int x, int y, float partial) {
        LocalPlayer p = minecraft.player;
        float reach = (drawing.size + 4) / 16f, scale = Math.min((vw - 8) / (2 * reach), (vh - 4) / (reach * 1.15f + 1.1f)), turn = (age + partial) * 1.6f;
        int now = paints || held != null ? drawing.life : age % (drawing.life + 34);
        boolean toLeft = p.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT;
        PoseStack pose = g.pose();
        g.flush();
        pose.pushPose();
        pose.translate(x, y, 150);
        pose.scale(scale, scale, -scale);
        pose.mulPose(Axis.ZP.rotationDegrees(180));
        pose.mulPose(Axis.XP.rotationDegrees(-28));
        pose.mulPose(Axis.YP.rotationDegrees(turn));

        pose.pushPose();
        pose.translate(0, -p.getBbHeight() * 0.55f, 0);
        float body = p.yBodyRot, bodyO = p.yBodyRotO, yaw = p.getYRot(), pitch = p.getXRot(), head = p.yHeadRot, headO = p.yHeadRotO, pitchO = p.xRotO;
        p.yBodyRot = p.yBodyRotO = p.yHeadRot = p.yHeadRotO = 0;
        p.setYRot(0);
        p.setXRot(8);
        p.xRotO = 8;
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher all = minecraft.getEntityRenderDispatcher();
        all.setRenderShadow(false);
        RenderSystem.runAsFancy(() -> all.render(p, 0, 0, 0, 0, 1, pose, g.bufferSource(), LightTexture.FULL_BRIGHT));
        g.flush();
        all.setRenderShadow(true);
        p.yBodyRot = body;
        p.yBodyRotO = bodyO;
        p.setYRot(yaw);
        p.setXRot(pitch);
        p.xRotO = pitchO;
        p.yHeadRot = head;
        p.yHeadRotO = headO;
        pose.popPose();

        SlashView.Baked shown = now < drawing.life ? preview : now < drawing.life + 30 ? whole : null;
        if (shown != null) {
            RenderType type = RenderType.text(shown.id);                 // no light on it: the colors are the ones that were chosen
            VertexConsumer out = g.bufferSource().getBuffer(type);
            PoseStack.Pose last = pose.last();
            int stage = shown == whole ? 5 : SlashRing.stage(now, drawing.life);
            SlashRing.ring(SlashRing.plane(drawing.tilt, 0, 0, toLeft), 0, 0, 0, drawing, shown.sheet, stage, (a, b, c, u, v) -> EditorBase.vertex(out, last, a, b, c, u, v, LightTexture.FULL_BRIGHT));
            g.bufferSource().endBatch(type);
        }
        pose.popPose();
        Lighting.setupFor3DItems();
    }

    // ---------------------------------------------------------------- two buttons of its own

    /** Body or edge: which color the strips below change. */
    private final class Which extends EditorWidgets.Part {
        private final boolean edge;

        Which(int x, int y, int w, boolean edge) {
            super(x, y, w, 14, say(edge ? "slash.edge" : "slash.body"));
            this.edge = edge;
            this.hint = say(edge ? "slash.edge.hint" : "slash.body.hint").getString();
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            boolean in = edgeColor == edge;
            EditorWidgets.frame(g, getX(), getY(), width, 14, in ? 36 : lit() ? 18 : 0, 32, 18, 18, 3);
            EditorWidgets.slot(g, getX() + 4, getY() + 3, 12, 8);
            g.fill(getX() + 5, getY() + 4, getX() + 15, getY() + 10, 0xFF000000 | (edge ? drawing.edge : drawing.body));
            g.drawString(font, getMessage(), getX() + 20, getY() + 3, in ? EditorWidgets.WHITE : LABEL, in);
        }

        @Override
        void press(double x, double y, int button) {
            EditorWidgets.click();
            edgeColor = edge;
        }
    }

    private static final class SizeButton extends EditorWidgets.Part {
        SizeButton(int x, int y) {
            super(x, y, 18, 18, say("slash.brush_size"));
            hint = getMessage().getString();
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            part(g, getX(), getY(), lit() ? 18 : 0, 32, 18, 18);
            part(g, getX() + 1, getY() + 1, 144 + size * 16, 50, 16, 16);
        }

        @Override
        void press(double x, double y, int button) {
            EditorWidgets.click();
            size = (size + (button == 1 ? SIZES.length - 1 : 1)) % SIZES.length;
        }
    }
}
