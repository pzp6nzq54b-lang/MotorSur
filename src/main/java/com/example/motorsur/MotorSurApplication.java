package com.example.motorsur;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MotorSurApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                MotorSurApplication.class.getResource("/com/example/motorsur/view/main-view.fxml")
        );
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("MotorSur — Inicio");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}