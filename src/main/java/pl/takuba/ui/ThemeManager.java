package pl.takuba.ui;

import javafx.scene.Scene;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.prefs.Preferences;

public class ThemeManager {

    public static final Map<String, String> THEMES = new LinkedHashMap<>();
    static {
        THEMES.put("Cyan",   "#42D9F5");
        THEMES.put("Red",    "#F55A5A");
        THEMES.put("Green",  "#4ADE80");
        THEMES.put("Purple", "#A78BFA");
        THEMES.put("Orange", "#FB923C");
    }

    private static final Preferences PREFS =
            Preferences.userNodeForPackage(ThemeManager.class);

    public static String current() {
        return PREFS.get("theme", "Cyan");
    }

    public static void apply(Scene scene, String name) {
        String color = THEMES.getOrDefault(name, THEMES.get("Cyan"));
        scene.getRoot().setStyle("-accent: " + color + ";");
        PREFS.put("theme", name);
    }
}