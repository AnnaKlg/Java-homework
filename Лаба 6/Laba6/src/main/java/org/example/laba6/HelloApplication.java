package org.example.laba6;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.laba6.model.DrawingModel;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        DrawingModel model = new DrawingModel();

        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        fxmlLoader.setControllerFactory(type -> new HelloController(model));

        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Лабораторная работа — JavaFX 2 (MVC)");
        stage.setScene(scene);
        stage.show();
    }
}
