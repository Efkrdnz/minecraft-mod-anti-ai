package com.example.examplemod.editor;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Finds the settings classes of this mod and keeps their values. In a project (the game started from Gradle, an IDE or MCreator) a save goes
 * into the Java file. In an installed game it goes into config/examplemod/effect_editor.txt, which is read again at the next start.
 */
public final class EditorStore {
    private static List<SettingsModel> models;
    private static final Map<String, String> WRITTEN = new HashMap<>();

    private EditorStore() {
    }

    /** Both sides, once the mod is loaded. */
    static void start() {
        if (!EditorSetup.EDITOR || !Files.isRegularFile(valuesFile())) return;
        try {
            Map<String, List<SettingsSource.Change>> saved = SettingsSource.readValues(Files.readString(valuesFile(), StandardCharsets.UTF_8));
            for (SettingsModel m : all()) {
                if (!saved.containsKey(m.type.getName())) continue;
                if (sourceOf(m) != null) {
                    LogUtils.getLogger().info("Effect editor: {} is not used for {}, this is the project. To bring its values in: java SettingsSource.java", valuesFile(), m.type.getSimpleName());
                    continue;
                }
                m.load(saved.get(m.type.getName()));
                LogUtils.getLogger().info("Effect editor: {} values for {} from {}", saved.get(m.type.getName()).size(), m.type.getSimpleName(), valuesFile());
            }
        } catch (IOException | RuntimeException ex) {
            LogUtils.getLogger().error("Effect editor: cannot read {}", valuesFile(), ex);
        }
    }

    /** Every public class of this mod whose name ends in Settings and that has something to tune. */
    static List<SettingsModel> all() {
        if (models != null) return models;
        List<SettingsModel> found = new ArrayList<>();
        for (String name : EditorLoader.classes()) {
            String simple = name.substring(name.lastIndexOf('.') + 1);
            if (!simple.endsWith("Settings") || simple.contains("$") || EditorSetup.HIDE.contains(simple) || !EditorSetup.SLASH && simple.equals("SlashSettings")) continue;
            try {
                Class<?> c = Class.forName(name, true, EditorStore.class.getClassLoader());
                if (SettingsModel.fits(c)) found.add(new SettingsModel(c, builtFrom(c)));
            } catch (Throwable ex) {                                     // a client class on a server, for example
                LogUtils.getLogger().warn("Effect editor: leaves out {}: {}", name, ex.toString());
            }
        }
        return models = SettingsModel.sorted(found);
    }

    /** The text of the class as it was when this jar was built: install.py has the build put it in. Else the file of the project. */
    private static String builtFrom(Class<?> c) throws IOException {
        try (InputStream in = c.getResourceAsStream("/effect_editor/" + c.getName().replace('.', '/') + ".java.txt")) {
            if (in != null) return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        Path file = SettingsSource.find(EditorLoader.gameFolder(), c.getName());
        return file == null ? null : Files.readString(file, StandardCharsets.UTF_8);
    }

    static Path sourceOf(SettingsModel m) {
        return SettingsSource.find(EditorLoader.gameFolder(), m.type.getName());
    }

    /** The folder with src/main in it, or null in an installed game. */
    static Path project() {
        Path file = SettingsSource.find(EditorLoader.gameFolder(), EditorSetup.class.getName());
        for (Path p = file; p != null; p = p.getParent()) if (p.endsWith("src/main/java")) return p.getParent().getParent().getParent();
        return null;
    }

    private static Path valuesFile() {
        return EditorLoader.configFolder().resolve(EditorLoader.MOD_ID).resolve("effect_editor.txt");
    }

    /** True when somebody has edited the file since the game was built, and the running values are older. */
    static boolean outdated(SettingsModel m) {
        Path file = sourceOf(m);
        if (file == null) return false;
        try {
            String now = Files.readString(file, StandardCharsets.UTF_8);
            return !now.equals(builtFrom(m.type)) && !now.equals(WRITTEN.get(m.type.getName()));
        } catch (IOException ex) {
            return false;
        }
    }

    record Saved(boolean project, String where, List<String> problems) {
    }

    static Saved save(SettingsModel m) throws IOException {
        Path source = sourceOf(m);
        if (source != null) {
            List<String> problems = m.saveToSource(source, EditorLoader.gameFolder().resolve("effect_editor_backup"));
            WRITTEN.put(m.type.getName(), Files.readString(source, StandardCharsets.UTF_8));
            return new Saved(true, source.getFileName().toString(), problems);
        }
        StringBuilder out = new StringBuilder("# Values saved in the game with the effect editor. They go on top of the ones in the jar at every start.\n"
                + "# To put them into the mod itself: java SettingsSource.java PATH_TO_MOD THIS_FILE   then delete this file.\n");
        for (SettingsModel x : all()) for (String l : x.valueLines()) out.append(l).append('\n');
        Files.createDirectories(valuesFile().getParent());
        Files.writeString(valuesFile(), out, StandardCharsets.UTF_8);
        return new Saved(false, "config/" + EditorLoader.MOD_ID + "/" + valuesFile().getFileName(), List.of());
    }
}
