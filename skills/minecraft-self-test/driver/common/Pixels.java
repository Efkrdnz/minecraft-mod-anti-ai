package selftest.driver;

import com.mojang.blaze3d.platform.NativeImage;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

/** Saves pictures beside the game, compares them with the picture from before the action, and makes the contact sheets. */
final class Pixels {
    static final int W = 320, H = 180;
    private static final int COLUMNS = 4, LABEL = 12;

    /** motion: how much moved up to here since the first picture. */
    record Tile(BufferedImage image, String label, double motion) {
    }

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "selftest pictures");
        t.setDaemon(true);
        return t;
    });
    private static final AtomicInteger OPEN = new AtomicInteger();

    // only touched by the worker, or by the game when idle() is true
    private static final List<Tile> TILES = new ArrayList<>();
    private static final List<int[]> BASE = new ArrayList<>();
    private static int[] low, high;
    private static int[] last;
    private static double motion;
    static volatile boolean anything;
    static double peak, basePink;
    static String peakAt = "";
    static double flat, pink;
    static String flatAt = "", pinkAt = "";

    private Pixels() {
    }

    static boolean idle() {
        return OPEN.get() == 0;
    }

    private static void work(Runnable job) {
        OPEN.incrementAndGet();
        WORKER.execute(() -> {
            try {
                job.run();
            } catch (Throwable ex) {
                Out.event("driver", "what", "picture failed: " + ex);
            } finally {
                OPEN.decrementAndGet();
            }
        });
    }

    static void reset() {
        work(() -> {
            TILES.clear();
            BASE.clear();
            low = high = last = null;
            motion = 0;
            anything = false;
            peak = flat = pink = basePink = 0;
            peakAt = flatAt = pinkAt = "";
        });
    }

    /** The camera moved: what comes next is compared with new base pictures. */
    static void newBase() {
        work(() -> {
            BASE.clear();
            low = high = null;
        });
    }

    /** kind: base, film or picture. file may be null. The image is closed here. */
    static void take(NativeImage native_, String kind, Path file, String label) {
        work(() -> {
            int w = native_.getWidth(), h = native_.getHeight();
            BufferedImage full = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            int[] row = new int[w];
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int abgr = native_.getPixelRGBA(x, y);
                    row[x] = (abgr & 255) << 16 | abgr & 0xFF00 | abgr >> 16 & 255;
                }
                full.setRGB(0, y, w, 1, row, 0, w);
            }
            native_.close();
            if (file != null) save(full, file);
            BufferedImage small = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = small.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            // two steps, or thin pixels fall through
            BufferedImage half = new BufferedImage(W * 2, H * 2, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = half.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(full, 0, 0, W * 2, H * 2, null);
            g2.dispose();
            g.drawImage(half, 0, 0, W, H, null);
            g.dispose();
            int[] rgb = small.getRGB(0, 0, W, H, null, 0, W);
            double pinkNow = pink(rgb);
            motion += 0.0005 + moved(rgb);
            last = rgb;
            if (kind.equals("base")) {
                BASE.add(rgb);
                basePink = Math.max(basePink, pinkNow);
                bounds();
                if (BASE.size() == 1) TILES.add(new Tile(small, "BEFORE", motion));
                return;
            }
            double changed = changed(rgb), flatNow = flat(rgb);
            if (changed > peak) {
                peak = changed;
                peakAt = label;
            }
            if (flatNow > flat) {
                flat = flatNow;
                flatAt = label;
            }
            if (pinkNow - basePink > pink) {
                pink = pinkNow - basePink;
                pinkAt = label;
            }
            TILES.add(new Tile(small, label, motion));
        });
    }

    private static void bounds() {
        low = new int[W * H * 3];
        high = new int[W * H * 3];
        for (int i = 0; i < W * H; i++) {
            for (int c = 0; c < 3; c++) {
                int lo = 255, hi = 0;
                for (int[] b : BASE) {
                    int v = b[i] >> 16 - 8 * c & 255;
                    lo = Math.min(lo, v);
                    hi = Math.max(hi, v);
                }
                low[i * 3 + c] = lo;
                high[i * 3 + c] = hi;
            }
        }
    }

    /** Share of the picture that is clearly outside what the base pictures showed. */
    private static double changed(int[] rgb) {
        if (low == null) return 0;
        int n = 0;
        for (int i = 0; i < rgb.length; i++) {
            int d = 0;
            for (int c = 0; c < 3; c++) {
                int v = rgb[i] >> 16 - 8 * c & 255;
                d = Math.max(d, Math.max(low[i * 3 + c] - v, v - high[i * 3 + c]));
            }
            if (d > 24) n++;
        }
        return n / (double) rgb.length;
    }

    /** Share of the picture that is not as it was one picture before. Capped: a cut to another camera is no motion. */
    private static double moved(int[] rgb) {
        if (last == null) return 0;
        int n = 0;
        for (int i = 0; i < rgb.length; i++) {
            int a = rgb[i], b = last[i];
            if (Math.abs((a >> 16 & 255) - (b >> 16 & 255)) + Math.abs((a >> 8 & 255) - (b >> 8 & 255)) + Math.abs((a & 255) - (b & 255)) > 40) n++;
        }
        return Math.min(0.03, n / (double) rgb.length);
    }

    private static double flat(int[] rgb) {
        int[] count = new int[4096];
        int best = 0;
        for (int p : rgb) best = Math.max(best, ++count[(p >> 20 & 15) << 8 | (p >> 12 & 15) << 4 | p >> 4 & 15]);
        return best / (double) rgb.length;
    }

    /** The purple of the missing texture. */
    private static double pink(int[] rgb) {
        int n = 0;
        for (int p : rgb) {
            int r = p >> 16 & 255, g = p >> 8 & 255, b = p & 255;
            if (r > 110 && b > 110 && g < r / 4 && Math.abs(r - b) < 30) n++;
        }
        return n / (double) rgb.length;
    }

    /** One picture out of so many frames, with their labels. Pictures asked for by name always stay in. */
    static void sheet(Path file, int most) {
        work(() -> {
            anything = TILES.stream().anyMatch(t -> !t.label.equals("BEFORE"));
            if (!anything) return;
            List<Tile> chosen = new ArrayList<>(), films = new ArrayList<>();
            for (Tile t : TILES) if (film(t)) films.add(t);
            int room = Math.max(4, most - (TILES.size() - films.size()));
            // as many as there is room for, close together where much happens
            java.util.Set<Tile> keep = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
            if (films.size() <= room) keep.addAll(films);
            else {
                double from = films.get(0).motion, all = films.get(films.size() - 1).motion - from;
                int next = 0;
                for (int i = 0; i < films.size(); i++) {
                    boolean must = films.size() - i <= room - keep.size();
                    if (must || films.get(i).motion - from >= all * next / (room - 1) - 1e-9) {
                        keep.add(films.get(i));
                        next = Math.max(next + 1, (int) Math.floor((films.get(i).motion - from) / all * (room - 1) + 1e-9) + 1);
                        if (keep.size() == room) break;
                    }
                }
            }
            for (Tile t : TILES) if (!film(t) || keep.contains(t)) chosen.add(t);
            int rows = (chosen.size() + COLUMNS - 1) / COLUMNS;
            BufferedImage out = new BufferedImage(COLUMNS * (W + 2), rows * (H + LABEL + 2), BufferedImage.TYPE_INT_RGB);
            Graphics2D g = out.createGraphics();
            for (int i = 0; i < chosen.size(); i++) {
                int x = i % COLUMNS * (W + 2), y = i / COLUMNS * (H + LABEL + 2);
                g.drawImage(chosen.get(i).image, x, y + LABEL, null);
                Letters.draw(g, chosen.get(i).label, x + 2, y + 1, Color.WHITE);
            }
            g.dispose();
            save(out, file);
        });
    }

    private static boolean film(Tile t) {
        return t.label.matches("T[0-9.]+( .*)?");
    }

    private static void save(BufferedImage image, Path file) {
        try {
            Files.createDirectories(file.getParent());
            if (file.toString().endsWith(".png")) {
                ImageIO.write(image, "png", file.toFile());
                return;
            }
            ImageWriter writer = ImageIO.getImageWritersByFormatName("jpg").next();
            ImageWriteParam p = writer.getDefaultWriteParam();
            p.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            p.setCompressionQuality(0.9f);
            Files.deleteIfExists(file);
            try (ImageOutputStream s = ImageIO.createImageOutputStream(file.toFile())) {
                writer.setOutput(s);
                writer.write(null, new IIOImage(image, null, null), p);
            }
            writer.dispose();
        } catch (IOException ex) {
            Out.event("driver", "what", "cannot save " + file + ": " + ex);
        }
    }
}
