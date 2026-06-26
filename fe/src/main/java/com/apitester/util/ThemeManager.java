package com.apitester.util;

import javafx.scene.Scene;

public class ThemeManager {
    public static final String DARK_THEME = "/css/dark-theme.css";

    public static void applyTheme(Scene scene) {
        scene.getStylesheets().clear();
        scene.getStylesheets().add(
            ThemeManager.class.getResource(DARK_THEME).toExternalForm()
        );
    }
}
