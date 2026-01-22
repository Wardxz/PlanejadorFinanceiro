package com.ward.planejador503020;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class PlanejadorApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(PlanejadorApp.class.getResource("planejador-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1422, 800);
        stage.setTitle("Planejador Financeiro 50/30/20");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
