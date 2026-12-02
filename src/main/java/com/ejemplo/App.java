package com.ejemplo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/Login.fxml")
        );

        Scene scene = new Scene(loader.load(), 800, 600);

        scene.getStylesheets().add(
        getClass().getResource("/styles.css").toExternalForm()
        );

        stage.setTitle("Sistema Bancario");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}