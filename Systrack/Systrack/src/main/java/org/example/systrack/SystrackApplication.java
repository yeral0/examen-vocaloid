package org.example.systrack;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class SystrackApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                SystrackApplication.class.getResource("/org/example/systrack/view/main-view.fxml"));
        Scene scene = new Scene(loader.load());

        // hoja de estilos propia de la aplicacion (RF7)
        scene.getStylesheets().add(
                SystrackApplication.class.getResource("/org/example/systrack/css/style.css").toExternalForm());

        stage.setTitle("Systrack - Biblioteca Vocaloid");
        stage.setScene(scene);
        stage.show();
    }
}
