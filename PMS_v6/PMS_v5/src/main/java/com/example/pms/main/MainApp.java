package com.example.pms.main;

import com.example.pms.util.AppStyles;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/LoginView.fxml"));

        Scene scene = new Scene(loader.load(), 460, 520);
        AppStyles.applyTo(scene);

        stage.setTitle("Password Manager");
        stage.setMinWidth(420);
        stage.setMinHeight(480);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
