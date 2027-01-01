package selftest.driver;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Writes what happens into events.jsonl, one line at a time, so that nothing is lost when the game crashes. Client and server. */
public final class Out {
    static final String MOD = "MODID_HERE";
    /** Without this folder in the environment the whole driver sleeps. */
    public static final boolean ON = System.getenv("SELFTEST_OUT") != null;
    static final Path DIR = Path.of(ON ? System.getenv("SELFTEST_OUT") : ".");
    /** What runs at the moment, for example item:mymod:fire_staff. */
    static volatile String unit = "start";
    static volatile long lastSign = System.nanoTime();
    /** So many seconds without a tick are a hang. Long at first: the game is still loading. */
    static volatile int patience = 400;

    private Out() {
    }

    static synchronized void event(String type, Object... pairs) {
        JsonObject o = new JsonObject();
        o.addProperty("type", type);
        o.addProperty("unit", unit);
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            Object v = pairs[i + 1];
            if (v instanceof Number n) o.addProperty((String) pairs[i], n);
            else if (v instanceof Boolean b) o.addProperty((String) pairs[i], b);
            else o.addProperty((String) pairs[i], String.valueOf(v));
        }
        try {
            Files.writeString(DIR.resolve("events.jsonl"), o + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ex) {
            LogUtils.getLogger().error("[selftest] cannot write", ex);
        }
    }

    /** level: error = proven wrong, look = somebody has to look at it, note = worth knowing. */
    static void finding(String level, String id, String what, String detail) {
        event("finding", "level", level, "id", id, "what", what, "detail", detail);
        LogUtils.getLogger().info("[selftest] {} {}: {}", level, id, what);
    }

    static void thrown(String where, Throwable t) {
        StringWriter w = new StringWriter();
        t.printStackTrace(new PrintWriter(w));
        String text = w.toString();
        event("finding", "level", "error", "id", "exception/" + unit + "/" + where, "what", where + " threw " + t, "detail", text.length() > 6000 ? text.substring(0, 6000) : text);
        LogUtils.getLogger().info("[selftest] {} threw {}", where, String.valueOf(t));          // the stack is in the event, not twice in the log
    }

    static void begin(String name) {
        unit = name;
        lastSign = System.nanoTime();
        event("begin");
        LogUtils.getLogger().info("[selftest] begin {}", name);                                 // the log reader puts the errors that follow under this name
    }

    static void end(Object... pairs) {
        event("end", pairs);
        LogUtils.getLogger().info("[selftest] end {}", unit);
    }

    /** Names that began in an earlier start of the game in the same round: done, or the ones that crashed it. */
    static Set<String> begun() {
        Set<String> all = new HashSet<>();
        Path file = DIR.resolve("events.jsonl");
        if (!Files.exists(file)) return all;
        try {
            for (String line : (List<String>) Files.readAllLines(file)) {
                JsonObject o = JsonParser.parseString(line).getAsJsonObject();
                if (o.get("type").getAsString().equals("begin")) all.add(o.get("unit").getAsString());
            }
        } catch (IOException | RuntimeException ex) {
            LogUtils.getLogger().error("[selftest] cannot read the events", ex);
        }
        return all;
    }

    /** Ends the game when nothing moves any more, and says where it hangs. */
    static void watchdog() {
        lastSign = System.nanoTime();
        event("pid", "pid", ProcessHandle.current().pid());
        Thread t = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ex) {
                    return;
                }
                if (System.nanoTime() - lastSign < patience * 1_000_000_000L) continue;
                StringBuilder s = new StringBuilder();
                Thread.getAllStackTraces().forEach((thread, stack) -> {
                    if (!thread.getName().equals("Render thread") && !thread.getName().equals("Server thread")) return;
                    s.append(thread.getName()).append('\n');
                    for (StackTraceElement e : stack) s.append("\tat ").append(e).append('\n');
                });
                finding("error", "hang/" + unit, "the game stood still for " + patience + " seconds", s.toString());
                Runtime.getRuntime().halt(3);
            }
        }, "selftest watchdog");
        t.setDaemon(true);
        t.start();
    }

    static String env(String name, String other) {
        String v = System.getenv(name);
        return v == null || v.isBlank() ? other : v;
    }
}
