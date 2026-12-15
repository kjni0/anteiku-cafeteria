package cl.duoc.anteiku;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import cl.duoc.anteiku.database.InicializadorBD;
import java.sql.SQLException;
import java.io.IOException;


public class AnteikuApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        try {
            InicializadorBD.inicializar();
        } catch (SQLException e) {
            throw new IOException(
                    "No se pudo inicializar la base de datos.", e);
        }
        FXMLLoader fxmlLoader = new FXMLLoader(AnteikuApplication.class.getResource("anteiku-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();


    }
}
