package com.example.examplemod.editor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads a settings class as text and puts new numbers into it without touching anything else in the file.
 *
 * What it understands: plain public fields with a start value ({@code public float power = 1;}), and named instances of the class
 * with an optional block ({@code LIGHT = add("light", new ImpactSettings() {{ power *= 0.45f; }})}). Everything else is left alone.
 *
 * Plain Java, no Minecraft. It is also a tool for the command line, to bring values that were saved outside the project into it:
 * <pre>java SettingsSource.java PATH_TO_MOD PATH_TO_effect_editor.txt</pre>
 */
public final class SettingsSource {
    public static final class Var {
        public String name, type, comment = "", section = "";
        public boolean isStatic, isFinal;
        int from = -1, to = -1;                                          // the start value in the text
        /** The start value as it is written, or null. */
        public String literal;
    }

    /** One line in a block: field, "=" or "*=" and so on, value as it is written. */
    public static final class Op {
        public String field, op, literal;
        int from, to, opFrom, opTo;
        public boolean plain = true;                                     // false: not a number, or more than one line for this field

        public Op(String field, String op, String literal) {
            this.field = field;
            this.op = op;
            this.literal = literal;
        }
    }

    public static final class Instance {
        public String name;
        /** new Settings() with nothing after it: its values are the ones beside the fields. */
        public boolean bare;
        public final Map<String, Op> ops = new LinkedHashMap<>();
        int blockFrom = -1, blockTo = -1;
    }

    private record Token(char kind, int from, int to, String text) {     // i name, n number, s text, c comment, p anything else
    }

    public final String text, className;
    public final Map<String, Var> vars = new LinkedHashMap<>();
    public final Map<String, Instance> instances = new LinkedHashMap<>();
    /** What a section says after its name. */
    public final Map<String, String> sectionHints = new LinkedHashMap<>();
    private final List<Token> tokens;

    public SettingsSource(String className, String text) {
        this.className = className;
        this.text = text;
        this.tokens = lex(text);
        parse();
    }

    // ---------------------------------------------------------------- reading

    private static List<Token> lex(String s) {
        List<Token> out = new ArrayList<>();
        int i = 0, n = s.length();
        while (i < n) {
            char c = s.charAt(i);
            int from = i;
            char kind;
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            } else if (s.startsWith("//", i)) {
                kind = 'c';
                while (i < n && s.charAt(i) != '\n') i++;
                if (i > from && s.charAt(i - 1) == '\r') i--;
            } else if (s.startsWith("/*", i)) {
                kind = 'c';
                int end = s.indexOf("*/", i + 2);
                i = end < 0 ? n : end + 2;
            } else if (s.startsWith("\"\"\"", i)) {
                kind = 's';
                int end = s.indexOf("\"\"\"", i + 3);
                i = end < 0 ? n : end + 3;
            } else if (c == '"' || c == '\'') {
                kind = 's';
                i++;
                while (i < n && s.charAt(i) != c && s.charAt(i) != '\n') i += s.charAt(i) == '\\' ? 2 : 1;
                i = Math.min(n, i + 1);
            } else if (Character.isJavaIdentifierStart(c)) {
                kind = 'i';
                while (i < n && Character.isJavaIdentifierPart(s.charAt(i))) i++;
            } else if (Character.isDigit(c) || c == '.' && i + 1 < n && Character.isDigit(s.charAt(i + 1))) {
                kind = 'n';
                boolean hex = s.startsWith("0x", i) || s.startsWith("0X", i);
                while (i < n) {
                    char d = s.charAt(i);
                    boolean sign = (d == '+' || d == '-') && !hex && (s.charAt(i - 1) == 'e' || s.charAt(i - 1) == 'E');
                    if (!Character.isLetterOrDigit(d) && d != '.' && d != '_' && !sign) break;
                    i++;
                }
            } else {
                kind = 'p';
                String two = i + 1 < n ? s.substring(i, i + 2) : "";
                i += two.equals("*=") || two.equals("+=") || two.equals("-=") || two.equals("/=") || two.equals("==") || two.equals("->") ? 2 : 1;
            }
            out.add(new Token(kind, from, i, s.substring(from, i)));
        }
        return out;
    }

    private static final Pattern RULER = Pattern.compile("^//\\s*[=\\-*#~]{3,}\\s*(.*?)\\s*[=\\-*#~]*$");

    private void parse() {
        int at = 0;
        while (at < tokens.size() && !(is(at, "class") && at + 1 < tokens.size() && is(at + 1, className))) at++;
        while (at < tokens.size() && !is(at, "{")) at++;
        at++;
        String section = "";
        List<Token> above = new ArrayList<>();
        List<Var> line = new ArrayList<>();
        int lineEnd = -1;
        while (at < tokens.size() && !is(at, "}")) {
            Token t = tokens.get(at);
            if (t.kind == 'c') {
                Matcher m = RULER.matcher(t.text);
                if (m.matches()) {
                    if (!m.group(1).isEmpty()) section = section(m.group(1));
                    above.clear();
                } else if (lineEnd >= 0 && text.substring(lineEnd, t.from).indexOf('\n') < 0) {
                    for (Var v : line) v.comment = join(v.comment, clean(t.text));       // behind the fields, on the same line
                } else {
                    if (!above.isEmpty() && blank(above.get(above.size() - 1).to, t.from)) above.clear();
                    above.add(t);
                }
                at++;
                continue;
            }
            if (lineEnd < 0 || text.substring(lineEnd, t.from).indexOf('\n') >= 0) line.clear();
            int start = at;
            List<Var> found = new ArrayList<>();
            at = statement(at, found);
            String said = "";
            if (!above.isEmpty() && !blank(above.get(above.size() - 1).to, t.from)) for (Token c : above) said = join(said, clean(c.text));
            above.clear();
            for (Var v : found) {
                v.section = section;
                v.comment = said;
                vars.put(v.name, v);
                if (v.type.equals(className) && v.isStatic) instance(v, start, at);
            }
            line.addAll(found);
            lineEnd = tokens.get(at - 1).to;
        }
    }

    private String section(String s) {
        s = s.replaceFirst("^\\d+[.)]\\s*", "");
        Matcher m = Pattern.compile("^(.{3,40}?)([:.(]|\\. )\\s*(.+)$").matcher(s);
        String name = s, hint = "";
        if (m.matches()) {
            name = m.group(1).trim();
            hint = m.group(3).trim();
        }
        int comma = name.indexOf(", ");
        if (name.length() > 22 && comma > 2) {
            hint = join(name.substring(comma + 2), hint);
            name = name.substring(0, comma);
        }
        name = name.isEmpty() ? name : name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
        sectionHints.put(name, hint);
        return name;
    }

    /** One member of the class. Fields are added to found. Returns the index behind it. */
    private int statement(int at, List<Var> found) {
        boolean pub = false, stat = false, fin = false;
        while (at < tokens.size()) {
            Token t = tokens.get(at);
            if (t.text.equals("public")) pub = true;
            else if (t.text.equals("static")) stat = true;
            else if (t.text.equals("final")) fin = true;
            else if (t.text.equals("@")) {
                at += 2;
                while (is(at, ".")) at += 2;
                if (is(at, "(")) at = close(at);
                continue;
            } else if (!t.text.matches("private|protected|volatile|transient|abstract|synchronized")) break;
            at++;
        }
        if (is(at, "{")) return close(at);                               // static { ... }
        int typeFrom = at;
        while (at < tokens.size() && !is(at, "=") && !is(at, ";") && !is(at, ",") && !is(at, "(") && !is(at, "{")) {
            if (is(at, "<")) {
                int depth = 0;
                do {
                    depth += is(at, "<") ? 1 : is(at, ">") ? -1 : 0;
                    at++;
                } while (at < tokens.size() && depth > 0);
            } else {
                at++;
            }
        }
        if (is(at, "(") || is(at, "{")) {                                // a method, constructor or inner class
            if (is(at, "(")) at = close(at);
            while (at < tokens.size() && !is(at, "{") && !is(at, ";")) at++;
            return is(at, "{") ? close(at) : at + 1;
        }
        StringBuilder type = new StringBuilder();
        for (int i = typeFrom; i < at - 1; i++) type.append(tokens.get(i).text);
        at--;                                                            // the first name
        while (at < tokens.size()) {
            Var v = new Var();
            v.name = tokens.get(at).text;
            v.type = type.toString();
            v.isStatic = stat;
            v.isFinal = fin;
            at++;
            if (is(at, "=")) {
                int from = ++at;
                while (at < tokens.size() && !is(at, ",") && !is(at, ";")) at = is(at, "(") || is(at, "{") || is(at, "[") ? close(at) : at + 1;
                v.from = tokens.get(from).from;
                v.to = tokens.get(at - 1).to;
                v.literal = text.substring(v.from, v.to);
            }
            if (pub) found.add(v);
            if (!is(at, ",")) break;
            at++;
        }
        return at + 1;                                                   // behind the ;
    }

    private void instance(Var v, int from, int to) {
        for (int i = from; i + 2 < to; i++) {
            if (!is(i, "new") || !is(i + 1, className) || !is(i + 2, "(")) continue;
            Instance x = new Instance();
            x.name = v.name;
            int at = close(i + 2);
            boolean args = at > i + 4;
            if (is(at, "{") && is(at + 1, "{")) {
                int end = close(at + 1) - 1;
                x.blockFrom = tokens.get(at + 1).to;
                x.blockTo = tokens.get(end).from;
                block(x, at + 2, end);
            } else {
                x.bare = !args && !is(at, "{");
            }
            instances.put(x.name, x);
            return;
        }
    }

    private void block(Instance x, int at, int end) {
        while (at < end) {
            if (tokens.get(at).kind == 'c') {
                at++;
                continue;
            }
            int from = at;
            while (at < end && !is(at, ";")) at = is(at, "(") || is(at, "{") || is(at, "[") ? close(at) : at + 1;
            int name = is(from, "this") && is(from + 1, ".") ? from + 2 : from;
            if (name + 2 < at + 1 && tokens.get(name).kind == 'i' && tokens.get(name + 1).text.matches("[*+\\-/]?=")) {
                Op op = new Op(tokens.get(name).text, tokens.get(name + 1).text, "");
                op.opFrom = tokens.get(name + 1).from;
                op.opTo = tokens.get(name + 1).to;
                op.from = tokens.get(name + 2).from;
                op.to = tokens.get(at - 1).to;
                op.literal = text.substring(op.from, op.to);
                Op old = x.ops.put(op.field, op);
                op.plain = old == null;
            } else {                                                     // an if, a loop: whatever it sets is not ours to compute
                for (int i = from; i < Math.min(at, end); i++) {
                    if (is(i, "{") && is(i + 1, "{")) i = close(i) - 1;  // the block of another object has its own fields
                    if (tokens.get(i).kind != 'i' || is(i - 1, ".") || !tokens.get(i + 1).text.matches("[*+\\-/]?=")) continue;
                    Op op = new Op(tokens.get(i).text, "=", "");
                    op.plain = false;
                    op.from = -1;
                    x.ops.put(op.field, op);
                }
            }
            at++;
        }
    }

    private boolean is(int at, String s) {
        return at >= 0 && at < tokens.size() && tokens.get(at).kind != 's' && tokens.get(at).text.equals(s);
    }

    /** From an opening bracket to the index behind its partner. */
    private int close(int at) {
        int depth = 0;
        while (at < tokens.size()) {
            if (is(at, "(") || is(at, "{") || is(at, "[")) depth++;
            if (is(at, ")") || is(at, "}") || is(at, "]")) depth--;
            at++;
            if (depth == 0) return at;
        }
        return at;
    }

    private boolean blank(int from, int to) {
        return text.substring(from, to).chars().filter(c -> c == '\n').count() > 1;
    }

    private static String clean(String c) {
        c = c.startsWith("//") ? c.replaceFirst("^/+", "") : c.replaceFirst("^/\\*+", "").replaceFirst("\\*+/$", "").replaceAll("(?m)^\\s*\\*", " ");
        return c.replaceAll("\\{@\\w+\\s+([^}]*)}", "$1").replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
    }

    private static String join(String a, String b) {
        return a.isEmpty() ? b : b.isEmpty() ? a : a + " " + b;
    }

    // ---------------------------------------------------------------- values as they are written

    /** Number, true or false, text or a list of numbers. Null when it is something else, a sum for example. */
    public static Object value(String literal) {
        if (literal == null) return null;
        String s = literal.trim();
        if (s.equals("true") || s.equals("false")) return Boolean.valueOf(s);
        if (s.matches("\"(?:[^\"\\\\\\n]|\\\\.)*\"")) {
            StringBuilder b = new StringBuilder();
            for (int i = 1; i < s.length() - 1; i++) b.append(s.charAt(i) == '\\' ? s.charAt(++i) : s.charAt(i));
            return b.toString();
        }
        Matcher list = Pattern.compile("(?s)(?:new\\s+(?:float|double|int)\\s*\\[\\s*]\\s*)?\\{(.*)}").matcher(s);
        if (list.matches()) {
            String in = list.group(1).trim().replaceFirst(",$", "");
            if (in.isEmpty()) return new double[0];
            String[] parts = in.split(",");
            double[] out = new double[parts.length];
            for (int i = 0; i < parts.length; i++) {
                if (!(value(parts[i]) instanceof Double d)) return null;
                out[i] = d;
            }
            return out;
        }
        Matcher number = Pattern.compile("([+-]?)\\s*(0[xX][0-9a-fA-F_]+[lL]?|[0-9][0-9_]*\\.?[0-9_]*(?:[eE][+-]?\\d+)?[fFdDlL]?|\\.[0-9_]+(?:[eE][+-]?\\d+)?[fFdD]?)").matcher(s);
        if (!number.matches()) return null;
        String n = number.group(2).replace("_", "");
        double d = n.startsWith("0x") || n.startsWith("0X") ? Long.parseLong(n.substring(2).replaceAll("[lL]$", ""), 16) : Double.parseDouble(n.replaceAll("[fFdDlL]$", ""));
        return number.group(1).equals("-") ? -d : d;
    }

    /** The shortest number that reads the same at this size, without float dust. */
    public static String number(double d) {
        double a = Math.abs(d);
        int places = a >= 100 ? 1 : a >= 10 ? 2 : a >= 1 ? 3 : 4;
        String s = String.format(Locale.ROOT, "%." + places + "f", d);
        if (s.contains(".")) s = s.replaceFirst("0+$", "").replaceFirst("\\.$", "");
        return s.equals("-0") ? "0" : s;
    }

    /** How a value of this type is written in Java. old: how it was written before, or null. */
    public static String literal(String type, Object v, String old) {
        if (v instanceof Boolean) return v.toString();
        if (v instanceof String s) return '"' + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ") + '"';
        if (v instanceof double[] list) {
            String of = type.replace("[]", "").trim();
            StringBuilder b = new StringBuilder(old != null && old.trim().startsWith("new") ? "new " + of + "[]{" : "{");
            for (int i = 0; i < list.length; i++) b.append(i == 0 ? "" : ", ").append(literal(of, list[i], old != null && old.contains("0x") ? "0x" : null));
            return b.append('}').toString();
        }
        double d = ((Number) v).doubleValue();
        if (type.equals("int") || type.equals("long")) return d >= 0 && old != null && old.trim().toLowerCase(Locale.ROOT).startsWith("0x") ? String.format("0x%06X", (long) d) : Long.toString(Math.round(d));
        String s = number(d);
        return type.equals("float") && s.contains(".") ? s + "f" : s;
    }

    // ---------------------------------------------------------------- writing

    /** where: null for the value beside the field, else the name of an instance. */
    public record Change(String where, String field, String op, String literal) {
    }

    /** The text with the changes in it. What cannot be written is added to problems. */
    public String with(List<Change> changes, List<String> problems) {
        record Edit(int from, int to, String text) {
        }
        List<Edit> edits = new ArrayList<>();
        Map<String, StringBuilder> added = new LinkedHashMap<>();
        for (Change c : changes) {
            if (c.where == null) {
                Var v = vars.get(c.field);
                if (v == null || v.from < 0) problems.add(c.field + " has no start value in the file");
                else edits.add(new Edit(v.from, v.to, c.literal));
                continue;
            }
            Instance x = instances.get(c.where);
            if (x == null || x.blockFrom < 0) {
                problems.add(c.where + " has no {{ }} block for " + c.field);
                continue;
            }
            Op op = x.ops.get(c.field);
            if (op != null && op.from >= 0 && op.plain) {
                if (!op.op.equals(c.op)) edits.add(new Edit(op.opFrom, op.opTo, c.op));
                edits.add(new Edit(op.from, op.to, c.literal));
            } else {
                added.computeIfAbsent(c.where, k -> new StringBuilder()).append(c.field).append(' ').append(c.op).append(' ').append(c.literal).append(";\n");
            }
        }
        for (Map.Entry<String, StringBuilder> e : added.entrySet()) {
            Instance x = instances.get(e.getKey());
            String nl = text.contains("\r\n") ? "\r\n" : "\n";
            int end = x.blockTo;
            while (end > x.blockFrom && Character.isWhitespace(text.charAt(end - 1))) end--;
            String out = "    ", in = null;                              // the indent of the line that declares it, and of the lines in the block
            int start = text.lastIndexOf('\n', x.blockFrom - 1) + 1, i = start;
            while (i < text.length() && (text.charAt(i) == ' ' || text.charAt(i) == '\t')) i++;
            out = text.substring(start, i);
            Matcher m = Pattern.compile("\\n([ \\t]+)\\S").matcher(text.substring(x.blockFrom, end));
            if (m.find()) in = m.group(1);
            if (in == null) in = out + (out.contains("\t") ? "\t" : "    ");
            StringBuilder b = new StringBuilder();
            for (String l : e.getValue().toString().split("\n")) b.append(nl).append(in).append(l);
            edits.add(new Edit(end, x.blockTo, b + nl + out));
        }
        edits.sort((a, b) -> Integer.compare(b.from, a.from));
        StringBuilder out = new StringBuilder(text);
        for (Edit e : edits) {
            out.replace(e.from, e.to, e.text);
            keepColumn(out, e.from + e.text.length(), e.text.length() - (e.to - e.from));
        }
        return out.toString();
    }

    /** The comment behind a value stays where it was, if there is room. */
    private static void keepColumn(StringBuilder s, int at, int longer) {
        while (at < s.length() && s.charAt(at) != ';' && s.charAt(at) != '\n') at++;
        int from = at + 1, to = from;
        while (to < s.length() && s.charAt(to) == ' ') to++;
        if (at >= s.length() || s.charAt(at) != ';' || to - from < 2 || to >= s.length() || s.charAt(to) == '\n' || s.charAt(to) == '\r') return;
        s.replace(from, to, " ".repeat(Math.max(1, to - from - longer)));
    }

    // ---------------------------------------------------------------- the file with values that were saved outside the project

    /** "path.of.TheSettings HEAVY power = 1.3f", a "-" for the value beside the field. */
    public static Map<String, List<Change>> readValues(String file) {
        Map<String, List<Change>> out = new LinkedHashMap<>();
        Pattern line = Pattern.compile("(\\S+)\\s+(\\S+)\\s+(\\w+)\\s*([*+\\-/]?=)\\s*(.+)");
        for (String l : file.split("\\R")) {
            Matcher m = line.matcher(l.trim());
            if (l.trim().startsWith("#") || !m.matches()) continue;
            out.computeIfAbsent(m.group(1), k -> new ArrayList<>()).add(new Change(m.group(2).equals("-") ? null : m.group(2), m.group(3), m.group(4), m.group(5).trim()));
        }
        return out;
    }

    public static String line(String className, Change c) {
        return className + " " + (c.where == null ? "-" : c.where) + " " + c.field + " " + c.op + " " + c.literal;
    }

    /** The source file of a class, seen from the folder the game runs in: the project is that folder or one above it. Null in an installed game. */
    public static Path find(Path gameFolder, String className) {
        String file = "src/main/java/" + className.replace('.', '/') + ".java";
        Path at = gameFolder.toAbsolutePath().normalize();
        for (int i = 0; i < 5 && at != null; i++, at = at.getParent()) {
            if (Files.isRegularFile(at.resolve(file))) return at.resolve(file);
            for (String part : new String[]{"common", "shared"}) if (Files.isRegularFile(at.resolve(part).resolve(file))) return at.resolve(part).resolve(file);
        }
        return null;
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.err.println("java SettingsSource.java PATH_TO_MOD PATH_TO_effect_editor.txt");
            System.exit(2);
        }
        int bad = 0;
        for (Map.Entry<String, List<Change>> e : readValues(Files.readString(Path.of(args[1]), StandardCharsets.UTF_8)).entrySet()) {
            Path file = find(Path.of(args[0]), e.getKey());
            if (file == null) {
                System.out.println("NOT FOUND: " + e.getKey());
                bad++;
                continue;
            }
            List<String> problems = new ArrayList<>();
            String simple = e.getKey().substring(e.getKey().lastIndexOf('.') + 1);
            Files.writeString(file, new SettingsSource(simple, Files.readString(file, StandardCharsets.UTF_8)).with(e.getValue(), problems), StandardCharsets.UTF_8);
            System.out.println(file + ": " + (e.getValue().size() - problems.size()) + " values written");
            for (String p : problems) System.out.println("  BY HAND: " + p);
            bad += problems.size();
        }
        System.exit(bad == 0 ? 0 : 1);
    }
}
