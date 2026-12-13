package cl.duoc.anteiku;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class AnteikuApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(AnteikuApplication.class.getResource("view/main.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Anteiku");
        stage.setScene(scene);
        stage.show();
    }
}