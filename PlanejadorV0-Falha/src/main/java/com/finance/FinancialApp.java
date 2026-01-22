package com.finance;

import com.finance.utils.ThemeManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class FinancialApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                FinancialApp.class.getResource("/dashboard.fxml")
        );

        Scene scene = new Scene(loader.load(), 1000, 600);
        ThemeManager.applyDark(scene);

        stage.setScene(scene);
        stage.setTitle("Financial Dashboard");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
