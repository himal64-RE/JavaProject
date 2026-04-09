package com.example.pms.util;

import javafx.scene.Scene;

import java.util.Objects;

public final class AppStyles {

    private AppStyles() {}

    public static void applyTo(Scene scene) {
        String css = Objects.requireNonNull(
                AppStyles.class.getResource("/application.css"),
                "application.css"
        ).toExternalForm();
        if (!scene.getStylesheets().contains(css)) {
            scene.getStylesheets().add(css);
        }
    }
}
