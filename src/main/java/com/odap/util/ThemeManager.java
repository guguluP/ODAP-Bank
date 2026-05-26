package com.odap.util;

import javafx.scene.Scene;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.prefs.Preferences;

public class ThemeManager {
    private static final Logger log = LoggerFactory.getLogger(ThemeManager.class);
    private static ThemeManager instance;
    private final Preferences prefs = Preferences.userNodeForPackage(ThemeManager.class);
    private static final String KEY = "theme.dark";
    private boolean dark = false;

    private ThemeManager() {
        dark = prefs.getBoolean(KEY, false);
    }

    public static synchronized ThemeManager getInstance() {
        if (instance == null) instance = new ThemeManager();
        return instance;
    }

    public void applyTheme(Scene scene) {
        if (scene == null) return;
        String global = getClass().getResource("/css/global.css").toExternalForm();
        if (!scene.getStylesheets().contains(global)) {
            scene.getStylesheets().add(0, global); // ensure global is first
        }
        if (dark) {
            scene.getRoot().getStyleClass().add("dark");
        } else {
            scene.getRoot().getStyleClass().remove("dark");
        }
        log.debug("Theme applied (dark={})", dark);
    }

    public void toggleTheme(Scene scene) {
        dark = !dark;
        prefs.putBoolean(KEY, dark);
        if (scene == null) return;
        if (dark) {
            scene.getRoot().getStyleClass().add("dark");
        } else {
            scene.getRoot().getStyleClass().remove("dark");
        }
        log.info("Theme toggled to {}", dark ? "dark" : "light");
    }

    public boolean isDark() { return dark; }

    public void loadAdditionalStylesheet(Scene scene, String cssFile) {
        if (scene == null) return;
        String url = getClass().getResource(cssFile).toExternalForm();
        if (!scene.getStylesheets().contains(url)) scene.getStylesheets().add(url);
    }
}
