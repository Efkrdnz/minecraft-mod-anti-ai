package com.example.examplemod.editor;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.Locale;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

/**
 * One drawn sword slash: a strip of 128 x 24 pixels in four tones, two colours and five numbers.
 *
 * x runs along the swing: 0 is the tail, 127 the front. y runs across: 0 is the outer edge, 23 the inner one.
 * It comes from players over the network, so everything that reads one checks it. Plain Java, no Minecraft.
 */
public final class SlashDrawing {
    public static final int W = 128, H = 24;
    /** 0 is nothing. */
    public static final int DARK = 1, BODY = 2, LIGHT = 3, HOT = 4;
    /** No packet and no item holds more than this for a drawing. */
    public static final int MOST_BYTES = 1700;

    public static final int[] SPAN = {110, 270}, THICK = {6, 34}, SIZE = {24, 48}, TILT = {-60, 60}, LIFE = {7, 18};

    public final byte[] tones = new byte[W * H];
    public int body = 0xA3948F, edge = 0xFFFAF0;
    /** Degrees round the body; texels from the outer to the inner edge; reach in texels, 16 = 1 block; right end up; ticks. */
    public int span = 250, thick = 23, size = 42, tilt = 15, life = 12;

    public SlashDrawing copy() {
        SlashDrawing d = new SlashDrawing();
        d.set(this);
        return d;
    }

    public void set(SlashDrawing o) {
        System.arraycopy(o.tones, 0, tones, 0, tones.length);
        body = o.body;
        edge = o.edge;
        span = o.span;
        thick = o.thick;
        size = o.size;
        tilt = o.tilt;
        life = o.life;
    }

    public int tone(int x, int y) {
        return x < 0 || y < 0 || x >= W || y >= H ? 0 : tones[y * W + x];
    }

    public boolean empty() {
        for (byte t : tones) if (t != 0) return false;
        return true;
    }

    /** Is there anything of the drawing near this place on the swing, 0 to 1? */
    public boolean painted(float along) {
        int at = Math.round(along * (W - 1));
        for (int x = Math.max(0, at - 6); x <= Math.min(W - 1, at + 6); x++) for (int y = 0; y < H; y++) if (tones[y * W + x] != 0) return true;
        return false;
    }

    public int inner() {
        return Math.max(8, size - thick);
    }

    /** Reach in blocks, for the hit test. */
    public float reach() {
        return size / 16f;
    }

    // ---------------------------------------------------------------- the four tones from two colours

    /** Tone to 0xRRGGBB. The dark one leans to violet, the light one is on the way to the edge: a plain darker and lighter copy looks flat. */
    public int color(int tone) {
        return switch (tone) {
            case DARK -> mix(scale(body, 0.52f), 0x2A1E48, 0.28f);
            case BODY -> body;
            case LIGHT -> mix(body, edge, 0.62f);
            default -> edge;
        };
    }

    static int mix(int a, int b, float k) {
        int r = Math.round((a >> 16 & 255) * (1 - k) + (b >> 16 & 255) * k), g = Math.round((a >> 8 & 255) * (1 - k) + (b >> 8 & 255) * k);
        return r << 16 | g << 8 | Math.round((a & 255) * (1 - k) + (b & 255) * k);
    }

    private static int scale(int a, float k) {
        return mix(0, a, k);
    }

    // ---------------------------------------------------------------- bytes, for the item and the network

    private static final int VERSION = 1, HEAD = 12;

    public byte[] bytes() {
        byte[] raw = new byte[W * H / 2];
        for (int i = 0; i < raw.length; i++) raw[i] = (byte) (tones[i * 2] << 4 | tones[i * 2 + 1]);
        Deflater z = new Deflater(Deflater.BEST_COMPRESSION, true);
        z.setInput(raw);
        z.finish();
        byte[] packed = new byte[MOST_BYTES];
        int n = z.deflate(packed);
        z.end();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (int v : new int[]{VERSION, span / 2, thick, size, tilt + 100, life, body >> 16, body >> 8, body, edge >> 16, edge >> 8, edge}) out.write(v);
        out.write(packed, 0, n);
        return out.toByteArray();
    }

    /** Null when these bytes are not a drawing. Never more than one drawing's worth of memory, whatever was sent. */
    public static SlashDrawing of(byte[] b) {
        if (b == null || b.length <= HEAD || b.length > MOST_BYTES || b[0] != VERSION) return null;
        SlashDrawing d = new SlashDrawing();
        d.span = (b[1] & 255) * 2;
        d.thick = b[2] & 255;
        d.size = b[3] & 255;
        d.tilt = (b[4] & 255) - 100;
        d.life = b[5] & 255;
        d.body = (b[6] & 255) << 16 | (b[7] & 255) << 8 | b[8] & 255;
        d.edge = (b[9] & 255) << 16 | (b[10] & 255) << 8 | b[11] & 255;
        byte[] raw = new byte[W * H / 2];
        Inflater z = new Inflater(true);
        try {
            z.setInput(b, HEAD, b.length - HEAD);
            int n = 0;
            while (n < raw.length) {
                int more = z.inflate(raw, n, raw.length - n);
                if (more == 0) return null;
                n += more;
            }
            if (z.inflate(new byte[1]) != 0) return null;                // more than one drawing in there
        } catch (DataFormatException broken) {
            return null;
        } finally {
            z.end();
        }
        for (int i = 0; i < raw.length; i++) {
            d.tones[i * 2] = (byte) (raw[i] >> 4 & 15);
            d.tones[i * 2 + 1] = (byte) (raw[i] & 15);
        }
        return d.valid() ? d : null;
    }

    public boolean valid() {
        for (byte t : tones) if (t < 0 || t > HOT) return false;
        return in(span, SPAN) && in(thick, THICK) && in(size, SIZE) && in(tilt, TILT) && in(life, LIFE);
    }

    private static boolean in(int v, int[] range) {
        return v >= range[0] && v <= range[1];
    }

    public static int clamp(int v, int[] range) {
        return Math.max(range[0], Math.min(range[1], v));
    }

    // ---------------------------------------------------------------- text, for the mod's own files. Can be written by hand

    public String text() {
        StringBuilder b = new StringBuilder("# A drawn sword slash, 128 x 24. Left is the tail of the swing, right its front. Top is the outer edge.\n"
                + "# . nothing  1 dark  2 body  3 light  4 hot edge\n");
        b.append("arc ").append(span).append("\nthickness ").append(thick).append("\nsize ").append(size).append("\ntilt ").append(tilt).append("\nticks ").append(life);
        b.append(String.format(Locale.ROOT, "%nbody %06X%nedge %06X%ndrawing%n", body, edge));
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) b.append(tones[y * W + x] == 0 ? '.' : (char) ('0' + tones[y * W + x]));
            b.append('\n');
        }
        return b.toString().replace("\r\n", "\n");
    }

    /** Short lines and missing rows are empty, numbers out of range are pulled in. Throws on anything it cannot read. */
    public static SlashDrawing of(String text) {
        SlashDrawing d = new SlashDrawing();
        int y = -1;
        for (String l : text.split("\\R")) {
            String s = l.trim();
            if (y >= 0) {
                if (s.isEmpty() || s.startsWith("#")) continue;
                if (y >= H) break;
                for (int x = 0; x < Math.min(W, s.length()); x++) {
                    char c = s.charAt(x);
                    if (c >= '1' && c <= '4') d.tones[y * W + x] = (byte) (c - '0');
                }
                y++;
                continue;
            }
            if (s.isEmpty() || s.startsWith("#")) continue;
            String[] p = s.split("\\s+", 2);
            switch (p[0]) {
                case "arc" -> d.span = clamp(Integer.parseInt(p[1].trim()), SPAN) / 2 * 2;
                case "thickness" -> d.thick = clamp(Integer.parseInt(p[1].trim()), THICK);
                case "size" -> d.size = clamp(Integer.parseInt(p[1].trim()), SIZE);
                case "tilt" -> d.tilt = clamp(Integer.parseInt(p[1].trim()), TILT);
                case "ticks" -> d.life = clamp(Integer.parseInt(p[1].trim()), LIFE);
                case "body" -> d.body = Integer.parseInt(p[1].trim(), 16) & 0xFFFFFF;
                case "edge" -> d.edge = Integer.parseInt(p[1].trim(), 16) & 0xFFFFFF;
                case "drawing" -> y = 0;
                default -> throw new IllegalArgumentException("unknown line: " + s);
            }
        }
        return d;
    }

    // ---------------------------------------------------------------- tools of the drawing screen

    /** A round brush. */
    public void dot(int cx, int cy, int size, int tone) {
        double r = size / 2.0, ox = size % 2 == 0 ? 0.5 : 0;
        for (int y = -size; y <= size; y++) {
            for (int x = -size; x <= size; x++) {
                double dx = x + ox, dy = y + ox;
                if (dx * dx + dy * dy > r * r + 0.1) continue;
                int px = cx + x, py = cy + y;
                if (px >= 0 && py >= 0 && px < W && py < H) tones[py * W + px] = (byte) tone;
            }
        }
    }

    public void line(int x0, int y0, int x1, int y1, int size, int tone) {
        int n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        for (int i = 0; i <= n; i++) dot(x0 + Math.round((x1 - x0) * i / (float) Math.max(1, n)), y0 + Math.round((y1 - y0) * i / (float) Math.max(1, n)), size, tone);
    }

    public void fill(int x, int y, int tone) {
        int old = tone(x, y);
        if (x < 0 || y < 0 || x >= W || y >= H || old == tone) return;
        int[] stack = new int[W * H * 4 + 4];
        int n = 0;
        stack[n++] = y * W + x;
        while (n > 0) {
            int p = stack[--n], px = p % W, py = p / W;
            if (tones[p] != old) continue;
            tones[p] = (byte) tone;
            if (px > 0) stack[n++] = p - 1;
            if (px < W - 1) stack[n++] = p + 1;
            if (py > 0) stack[n++] = p - W;
            if (py < H - 1) stack[n++] = p + W;
        }
    }

    /**
     * Paints a plain shape as a blade: hot along the outer side and more of it towards the front, light, body, one dark row inside, and dark
     * bristle marks along the stroke. Keeps the outline.
     */
    public void paint() {
        byte[] was = tones.clone();
        for (int x = 0; x < W; x++) {
            for (int y = 0; y < H; y++) {
                if (was[y * W + x] == 0) continue;
                int top = y, end = y;
                while (top > 0 && was[(top - 1) * W + x] != 0) top--;
                while (end < H && was[end * W + x] != 0) end++;
                int d = end - top;
                double k = (y - top + 0.5) / d, along = x / (double) W;
                int t = k < 0.55 || d < 4 ? LIGHT : BODY;
                if (mark(x, y)) t--;
                if (k < 0.42 * Math.max(0, along - 0.2) / 0.8 && !mark(x + 40, y + 5)) t = HOT;
                if (end - y <= 1 && d > 5) t = DARK;
                tones[y * W + x] = (byte) t;
            }
        }
    }

    /** Long thin marks, 9 to 30 pixels, never in a pattern that repeats on the strip. */
    private static boolean mark(int x, int y) {
        int h = (y * 7919 + 13) * 31 ^ y * 104729, at = Math.floorMod(h, 37);
        for (int i = 0; at < W + 48; i++) {
            h = h * 1103515245 + 12345;
            int len = 9 + (h >>> 16) % 22, gap = 22 + (h >>> 8 & 63);
            if (x >= at && x < at + len) return true;
            at += len + gap;
            if (i > 20) break;
        }
        return false;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof SlashDrawing d && Arrays.equals(tones, d.tones) && body == d.body && edge == d.edge && span == d.span && thick == d.thick && size == d.size
                && tilt == d.tilt && life == d.life;
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(new int[]{Arrays.hashCode(tones), body, edge, span, thick, size, tilt, life});
    }
}
