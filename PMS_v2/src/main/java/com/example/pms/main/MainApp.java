package com.example.pms.main;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // FIX 1: Path was "/view/LoginView.fxml" but the file lives at the root
        // of resources, so the correct path is "/LoginView.fxml"
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/LoginView.fxml"));

        Scene scene = new Scene(loader.load(), 400, 350);

        stage.setTitle("Password Manager");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
