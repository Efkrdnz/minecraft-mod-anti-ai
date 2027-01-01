package com.example.examplemod.editor;

import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One settings class while the game runs: its strengths, its fields, the live values, and the way back into the file.
 *
 * A change is made in the running object at once. How a strength is made from the first one is kept: with "power *= 0.45f" in LIGHT, a new
 * power for HEAVY moves LIGHT too, and a new power for LIGHT changes the 0.45. Plain Java, no Minecraft.
 */
public final class SettingsModel {
    /** A place that has values: one named instance, or the class itself with its static fields. */
    public static final class Tab {
        public final String name;                                        // as in the file: HEAVY. "" for the static fields
        public final Object object;                                      // null for the static fields
        public final boolean bare;                                       // its values stand beside the fields
        private final Map<String, SettingsSource.Op> rules = new LinkedHashMap<>(), saved = new LinkedHashMap<>();

        Tab(String name, Object object, boolean bare) {
            this.name = name;
            this.object = object;
            this.bare = bare;
        }
    }

    /** One thing that can be changed. */
    public static final class Entry {
        public final Field field;
        public final String name, section, comment;
        public final boolean isStatic, color;
        public final double min, max, step;

        /** What a typed number may be: "[a..b]" is a hard limit, without it there is room above the slider. */
        public double typed(double d) {
            boolean hard = TAG.matcher(comment).find();
            return Math.max(hard || min >= 0 ? min : 4 * min, Math.min(hard ? max : 4 * max, d));
        }

        /** The comment without the tag for the slider. */
        public String help() {
            return TAG.matcher(comment).replaceAll("").trim().replaceAll("\\s*\\.+$", "");
        }

        Entry(Field field, String section, String comment, boolean color, double[] range) {
            this.field = field;
            this.name = field.getName();
            this.section = section;
            this.comment = comment;
            this.isStatic = Modifier.isStatic(field.getModifiers());
            this.color = color;
            this.min = range[0];
            this.max = range[1];
            this.step = range[2];
        }
    }

    public final Class<?> type;
    public final List<Tab> tabs = new ArrayList<>();
    public final List<Entry> entries = new ArrayList<>();
    public final Map<String, String> hints;
    private final SettingsSource source;                                 // what the running classes were built from. Null when it is not there
    private Tab base;

    public SettingsModel(Class<?> type, String sourceText) throws IllegalAccessException {
        this.type = type;
        this.source = sourceText == null ? null : new SettingsSource(type.getSimpleName(), sourceText);
        this.hints = source == null ? Map.of() : source.sectionHints;
        boolean statics = false;
        List<Field> fields = new ArrayList<>();
        for (Field f : type.getFields()) {
            if (f.getDeclaringClass() != type || !Modifier.isPublic(type.getModifiers())) continue;
            boolean isStatic = Modifier.isStatic(f.getModifiers());
            if (f.getType() == type && isStatic) {
                Object o = f.get(null);
                SettingsSource.Instance x = source == null ? null : source.instances.get(f.getName());
                boolean again = tabs.stream().anyMatch(t -> t.object == o);   // ON_CRIT = HEAVY is no strength of its own
                if (o != null && !again) tabs.add(new Tab(f.getName(), o, x != null && x.bare));
            } else if (!Modifier.isFinal(f.getModifiers()) && usable(f.getType()) && !f.getName().equals("name") && !f.getName().equals("id")) {
                fields.add(f);
                statics |= isStatic;
            }
        }
        if (statics) tabs.add(new Tab("", null, true));
        for (Tab t : tabs) if (t.bare && t.object != null && base == null) base = t;
        for (Field f : fields) {
            SettingsSource.Var v = source == null ? null : source.vars.get(f.getName());
            Tab first = Modifier.isStatic(f.getModifiers()) ? null : base != null ? base : tabs.get(0);
            if (first != null && first.object == null) continue;         // fields, but no named instance: nobody could see a change
            Object now = read(f, first == null ? null : first.object);
            String said = v == null ? "" : v.comment;
            entries.add(new Entry(f, v == null ? "Values" : v.section.isEmpty() ? "Values" : v.section, said, color(f, v), range(f, now, said)));
        }
        if (source != null) {
            List<String> order = new ArrayList<>(source.vars.keySet());  // reflection promises no order
            entries.sort((a, b) -> Integer.compare(order.indexOf(a.name), order.indexOf(b.name)));
        }
        for (Tab t : tabs) {
            for (Entry e : entries) if (e.isStatic == (t.object == null)) t.rules.put(e.name, rule(t, e));
            t.saved.putAll(t.rules);
        }
    }

    /** Looks like something to tune: public fields that can change, in a class called SomethingSettings. */
    public static boolean fits(Class<?> c) {
        if (!Modifier.isPublic(c.getModifiers()) || c.isEnum() || c.isInterface()) return false;
        boolean named = false, statics = false, plain = false;
        for (Field f : c.getFields()) {
            if (f.getDeclaringClass() != c) continue;
            boolean st = Modifier.isStatic(f.getModifiers());
            if (st && f.getType() == c) named = true;
            else if (!Modifier.isFinal(f.getModifiers()) && usable(f.getType())) {
                if (st) statics = true;
                else plain = true;
            }
        }
        return statics || plain && named;
    }

    private static boolean usable(Class<?> t) {
        return t == int.class || t == long.class || t == float.class || t == double.class || t == boolean.class || t == String.class || t.isEnum()
                || t == float[].class || t == double[].class || t == int[].class;
    }

    // ---------------------------------------------------------------- rules: how a value comes about

    private SettingsSource.Op rule(Tab t, Entry e) throws IllegalAccessException {
        String now = literalOf(e, read(e.field, t.object), null);
        if (t.bare) {
            SettingsSource.Var v = source == null ? null : source.vars.get(e.name);
            boolean same = v != null && v.literal != null && equal(parse(e, v.literal), read(e.field, t.object));
            return new SettingsSource.Op(e.name, "=", same ? v.literal : now);
        }
        SettingsSource.Instance x = source == null ? null : source.instances.get(t.name);
        if (x != null && base != null) {
            SettingsSource.Op op = x.ops.get(e.name);
            if (op == null) return null;                                 // the same as the first one
            if (op.plain && equal(result(t, e, op), read(e.field, t.object))) return op;
        }
        return new SettingsSource.Op(e.name, "=", now);
    }

    /** What a rule gives, from the live value of the first strength. Null when it cannot be told. */
    private Object result(Tab t, Entry e, SettingsSource.Op op) throws IllegalAccessException {
        if (op == null) return base == null ? null : read(e.field, base.object);
        Object v = parse(e, op.literal);
        if (op.op.equals("=") || v == null) return v;
        if (base == null || !(v instanceof Double k) || !(read(e.field, base.object) instanceof Double b)) return null;
        double r = switch (op.op) {
            case "*=" -> b * k;
            case "+=" -> b + k;
            case "-=" -> b - k;
            default -> b / k;
        };
        return whole(e) ? (Object) (double) (long) r : (Object) r;       // as Java does it: cut off, not rounded
    }

    private static Object parse(Entry e, String literal) {
        if (e.field.getType().isEnum()) return literal.substring(literal.lastIndexOf('.') + 1);
        return SettingsSource.value(literal);
    }

    private static String literalOf(Entry e, Object v, String old) {
        Class<?> t = e.field.getType();
        if (t.isEnum()) return t.getSimpleName() + "." + v;
        boolean hex = e.color || t == int[].class && COLOR.matcher(e.name).find();
        return SettingsSource.literal(t.getSimpleName(), v, hex ? "0x" : old);
    }

    private static boolean whole(Entry e) {
        return e.field.getType() == int.class || e.field.getType() == long.class;
    }

    private static boolean equal(Object a, Object b) {
        if (a instanceof Double x && b instanceof Double y) return Math.abs(x - y) <= 1e-4 * Math.max(1, Math.abs(x));
        if (a instanceof double[] x && b instanceof double[] y) {
            if (x.length != y.length) return false;
            for (int i = 0; i < x.length; i++) if (!equal(x[i], y[i])) return false;
            return true;
        }
        return a != null && a.equals(b);
    }

    // ---------------------------------------------------------------- live values: Double, Boolean, String or double[]

    private static Object read(Field f, Object from) throws IllegalAccessException {
        Object v = f.get(from);
        if (v == null) return f.getType() == String.class ? "" : f.getType().isArray() ? new double[0] : "";
        if (v instanceof Enum<?> e) return e.name();
        if (v.getClass().isArray()) {
            double[] out = new double[Array.getLength(v)];
            for (int i = 0; i < out.length; i++) out[i] = Array.getDouble(v, i);
            return out;
        }
        return v instanceof Number n ? (Object) n.doubleValue() : v;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void write(Field f, Object to, Object v) throws IllegalAccessException {
        Class<?> t = f.getType();
        if (v instanceof double[] list) {
            Object a = Array.newInstance(t.getComponentType(), list.length);
            for (int i = 0; i < list.length; i++) {
                if (a instanceof float[] x) x[i] = (float) list[i];
                else if (a instanceof int[] x) x[i] = (int) Math.round(list[i]);
                else ((double[]) a)[i] = list[i];
            }
            f.set(to, a);
        } else if (t.isEnum()) f.set(to, Enum.valueOf((Class) t, (String) v));
        else if (t == int.class) f.setInt(to, (int) (double) (Double) v);
        else if (t == long.class) f.setLong(to, (long) (double) (Double) v);
        else if (t == float.class) f.setFloat(to, (float) (double) (Double) v);
        else if (t == double.class) f.setDouble(to, (Double) v);
        else f.set(to, v);
    }

    public Object get(Tab t, Entry e) {
        try {
            return read(e.field, t.object);
        } catch (IllegalAccessException ex) {
            throw new IllegalStateException(ex);
        }
    }

    public List<Entry> entries(Tab t) {
        return entries.stream().filter(e -> e.isStatic == (t.object == null)).toList();
    }

    /** Sets a value in the running game. The other strengths follow as the file says. */
    public void set(Tab t, Entry e, Object v) {
        if (v instanceof Double d) v = SettingsSource.value(SettingsSource.number(d));   // no dust: what you see is what is written
        try {
            SettingsSource.Op old = t.rules.get(e.name), now = null;
            if (!t.bare && old != null && !old.op.equals("=") && v instanceof Double d && read(e.field, base.object) instanceof Double b) {
                Double k = switch (old.op) {
                    case "*=" -> b == 0 ? null : (Double) (d / b);
                    case "/=" -> d == 0 ? null : (Double) (b / d);
                    case "+=" -> d - b;
                    default -> b - d;
                };
                if (k != null) {
                    boolean turn = k < 0 && (old.op.equals("+=") || old.op.equals("-="));       // "-= -1" is "+= 1"
                    if (turn) k = -k;
                    SettingsSource.Op kept = new SettingsSource.Op(e.name, turn ? old.op.equals("+=") ? "-=" : "+=" : old.op, SettingsSource.literal(whole(e) && k == Math.rint(k) ? "int" : e.field.getType() == int.class ? "float" : e.field.getType().getSimpleName(), k, null));
                    if (equalEnough(result(t, e, kept), v, e)) now = kept;
                }
            }
            if (now == null) now = new SettingsSource.Op(e.name, "=", literalOf(e, v, old == null ? null : old.op.equals("=") ? old.literal : null));
            t.rules.put(e.name, now);
            apply(e);
        } catch (IllegalAccessException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static boolean equalEnough(Object a, Object b, Entry e) {
        return a instanceof Double x && b instanceof Double y && Math.abs(x - y) <= (whole(e) ? 0 : e.step / 2);
    }

    /** Works out one field again for every tab, the first strength before the others. */
    private void apply(Entry e) throws IllegalAccessException {
        List<Tab> order = new ArrayList<>(tabs);
        if (base != null) {
            order.remove(base);
            order.add(0, base);
        }
        for (Tab t : order) {
            if (e.isStatic != (t.object == null)) continue;
            Object v = result(t, e, t.rules.get(e.name));
            if (v != null) write(e.field, t.object, v);
        }
    }

    public boolean changed(Tab t, Entry e) {
        return !same(t.rules.get(e.name), t.saved.get(e.name));
    }

    private static boolean same(SettingsSource.Op a, SettingsSource.Op b) {
        return a == b || a != null && b != null && a.op.equals(b.op) && a.literal.equals(b.literal);
    }

    public int changes() {
        int n = 0;
        for (Tab t : tabs) for (Entry e : entries(t)) if (changed(t, e)) n++;
        return n;
    }

    /** Back to what is saved. */
    public void reset(Tab t, Entry e) {
        t.rules.put(e.name, t.saved.get(e.name));
        try {
            apply(e);
        } catch (IllegalAccessException ex) {
            throw new IllegalStateException(ex);
        }
    }

    public void resetAll() {
        for (Tab t : tabs) for (Entry e : entries(t)) if (changed(t, e)) reset(t, e);
    }

    // ---------------------------------------------------------------- saving

    private List<SettingsSource.Change> list(boolean againstJar) {
        List<SettingsSource.Change> out = new ArrayList<>();
        for (Tab t : tabs) {
            for (Entry e : entries(t)) {
                SettingsSource.Op now = t.rules.get(e.name);
                if (now == null || (againstJar ? same(now, built(t, e)) : !changed(t, e))) continue;
                out.add(new SettingsSource.Change(t.bare ? null : t.name, e.name, now.op, now.literal));
            }
        }
        return out;
    }

    private SettingsSource.Op built(Tab t, Entry e) {
        return builtRules.computeIfAbsent(t, k -> new LinkedHashMap<>(k.saved)).get(e.name);
    }

    private final Map<Tab, Map<String, SettingsSource.Op>> builtRules = new LinkedHashMap<>();

    /** Into the source file of the project. Returns what could not be written. The old file is kept in the backup folder. */
    public List<String> saveToSource(Path file, Path backups) throws IOException {
        String text = Files.readString(file, StandardCharsets.UTF_8);     // read again: it may have been edited meanwhile
        List<String> problems = new ArrayList<>();
        String out = new SettingsSource(type.getSimpleName(), text).with(list(false), problems);
        if (backups != null) {
            Files.createDirectories(backups);
            Files.writeString(backups.resolve(type.getSimpleName() + ".java." + System.currentTimeMillis() / 1000 + ".txt"), text, StandardCharsets.UTF_8);
        }
        Path part = file.resolveSibling(file.getFileName() + ".part");
        Files.writeString(part, out, StandardCharsets.UTF_8);
        try {
            Files.move(part, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException noAtomicMove) {
            Files.move(part, file, StandardCopyOption.REPLACE_EXISTING);
        }
        for (Tab t : tabs) t.saved.putAll(t.rules);
        return problems;
    }

    /** Lines for the values file of a game without a project: everything that differs from the jar. */
    public List<String> valueLines() {
        for (Tab t : tabs) for (Entry e : entries(t)) built(t, e);
        List<String> out = new ArrayList<>();
        for (SettingsSource.Change c : list(true)) out.add(SettingsSource.line(type.getName(), c));
        for (Tab t : tabs) t.saved.putAll(t.rules);
        return out;
    }

    /** At the start of the game: values that were saved without a project. */
    public void load(List<SettingsSource.Change> changes) {
        for (Tab t : tabs) for (Entry e : entries(t)) built(t, e);
        for (SettingsSource.Change c : changes) {
            for (Tab t : tabs) {
                if (!(c.where() == null ? t.bare : t.name.equals(c.where()))) continue;
                for (Entry e : entries(t)) {
                    if (!e.name.equals(c.field())) continue;
                    SettingsSource.Op old = t.rules.put(e.name, new SettingsSource.Op(e.name, c.op(), c.literal()));
                    try {
                        apply(e);
                    } catch (IllegalAccessException | RuntimeException wrong) {      // a file that was edited by hand, or an older build
                        t.rules.put(e.name, old);
                    }
                }
            }
        }
        for (Tab t : tabs) t.saved.putAll(t.rules);
    }

    // ---------------------------------------------------------------- what a slider may do

    private static boolean color(Field f, SettingsSource.Var v) {
        if (f.getType() != int.class) return false;
        if (v != null && v.literal != null && v.literal.toLowerCase(Locale.ROOT).startsWith("0x")) return true;
        return COLOR.matcher(f.getName()).find();                        // "ink = -1" is one too: -1 lets the effect choose
    }

    private static final Pattern COLOR = Pattern.compile("(?:^|[a-z])(?:[Cc]olou?r|[Tt]int|[Aa]ccent|[Ii]nk|[Pp]aper|[Ss]hades?)s?(?:$|[A-Z0-9])");
    private static final Pattern TAG = Pattern.compile("\\[\\s*(-?[\\d.]+)\\s*\\.\\.\\s*(-?[\\d.]+)\\s*]"), FLOOR = Pattern.compile("(?i)(?:not (?:go )?below|at least|never under)\\s+(\\d+)");

    /** Lowest, highest, step. "[0..3]" in the comment decides; else three times the start value. A typed number may go beyond the second kind. */
    static double[] range(Field f, Object now, String comment) {
        double v = now instanceof Double d ? d : now instanceof double[] list ? Arrays.stream(list).map(Math::abs).max().orElse(1) : 0;
        boolean list = now instanceof double[], whole = f.getType() == int.class || f.getType() == long.class || f.getType() == int[].class;
        String name = f.getName().toLowerCase(Locale.ROOT);
        double lo = 0, hi;
        Matcher tag = TAG.matcher(comment), floor = FLOOR.matcher(comment);
        if (tag.find()) {
            lo = Double.parseDouble(tag.group(1));
            hi = Double.parseDouble(tag.group(2));
        } else {
            if (list) {
                hi = nice(v * 1.5);
                if (now instanceof double[] n && Arrays.stream(n).anyMatch(x -> x < 0)) lo = -hi;
            } else if (name.contains("volume")) {
                hi = Math.max(1.5, v);
            } else if (name.matches(".*(zoom|scale|pitch$).*") && v >= 0.5 && v <= 2) {
                lo = 0.5;
                hi = 2;
            } else if (name.contains("tick")) {
                hi = Math.max(20, nice(v * 3));
            } else {
                hi = v == 0 ? whole ? 10 : 1 : nice(Math.abs(v) * 3);
                if (v < 0) lo = -hi;
            }
            if (floor.find()) lo = Math.min(v, Double.parseDouble(floor.group(1)));
        }
        double step = whole ? 1 : nice((hi - lo) / 200, 1, 2, 5, 10);
        return new double[]{lo, hi, step};
    }

    /** The next of 1, 1.5, 2, 3, 5, 10 and so on. */
    static double nice(double v) {
        return nice(v, 1, 1.5, 2, 3, 5, 10);
    }

    private static double nice(double v, double... heads) {
        if (v <= 0) return 1;
        int ten = (int) Math.floor(Math.log10(v));
        for (double k : heads) if (v <= k * Math.pow(10, ten) * 1.0001) return Double.parseDouble(k + "E" + ten);      // no dust
        return Double.parseDouble("1E" + (ten + 1));
    }

    /** "shakeDegrees" is "Shake degrees". */
    public static String words(String name) {
        String s = name.equals(name.toUpperCase(Locale.ROOT)) ? name.toLowerCase(Locale.ROOT).replace('_', ' ') : name.replaceAll("([a-z0-9])([A-Z])", "$1 $2").toLowerCase(Locale.ROOT);
        s = s.replace("fov", "FOV");
        return s.isEmpty() ? s : s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1);
    }

    /** Sections in the order of the file. */
    public Map<String, List<Entry>> sections(Tab t) {
        Map<String, List<Entry>> out = new LinkedHashMap<>();
        for (Entry e : entries(t)) out.computeIfAbsent(e.section, k -> new ArrayList<>()).add(e);
        return out;
    }

    /** For a list of classes: by name, so that it stays the same from start to start. */
    public static List<SettingsModel> sorted(List<SettingsModel> models) {
        TreeMap<String, SettingsModel> out = new TreeMap<>();
        for (SettingsModel m : models) out.put((m.type.getPackageName().equals(SettingsModel.class.getPackageName()) ? "~" : "") + m.type.getName(), m);      // the kit's own one last
        return new ArrayList<>(out.values());
    }
}
