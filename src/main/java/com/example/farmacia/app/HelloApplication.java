package com.example.farmacia.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/farmacia/views/Productos.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 620);
        stage.setTitle("Farmacia Nube Celestial Huaxia · Práctica en memoria");
        stage.setMinWidth(840);
        stage.setMinHeight(500);
        stage.setScene(scene);
        stage.show();
    }
}
