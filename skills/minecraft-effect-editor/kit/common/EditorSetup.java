package com.example.examplemod.editor;

import java.util.Map;
import java.util.Set;

/** What of the kit is on, and how it meets the rest of the mod. */
public final class EditorSetup {
    /** The window with the sliders. For you, not for players: false before a release. The game then takes only the values of the jar. */
    public static final boolean EDITOR = true;
    /** Drawing a slash of one's own and cutting with it. For players. */
    public static final boolean SLASH = true;
    /** Keys to begin with, GLFW numbers of the letters: 75 is K, 74 is J. Players can change them in Controls. */
    public static final int EDITOR_KEY = 75, SLASH_KEY = 74;

    /** Classes that end in Settings but should not show up in the editor, by their simple name. */
    public static final Set<String> HIDE = Set.of();

    /**
     * What the Replay button runs, by class name; %s is the name of the strength in small letters. Only needed when the button finds nothing by
     * itself: it looks for a command that has every strength as a word behind it, like "/impactframe heavy".
     * Example: Map.of("BeamSettings", "beam test %s").
     */
    public static final Map<String, String> REPLAY = Map.of();

    /** Client. True while the world stands still in a hit-stop: the drawn slash then waits as well. install.py puts the impact frame in here. */
    public static boolean holdsEffects() {
        return false;                                                    // impact frame
    }

    private EditorSetup() {
    }
}
