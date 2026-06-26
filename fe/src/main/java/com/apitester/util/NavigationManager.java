package com.apitester.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class NavigationManager {

    public static void navigateTo(String fxmlPath, Stage stage) {
        navigateTo(fxmlPath, stage, stage.getScene().getWidth(), stage.getScene().getHeight());
    }

    public static void navigateTo(String fxmlPath, Stage stage, double width, double height) {
        try {
            FXMLLoader loader = new FXMLLoader(NavigationManager.class.getResource(fxmlPath));
            Parent root = loader.load();

            Scene scene = new Scene(root, width, height);
            ThemeManager.applyTheme(scene);

            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtils.showError("Navigation Error", "Could not load view: " + fxmlPath);
        }
    }
}
