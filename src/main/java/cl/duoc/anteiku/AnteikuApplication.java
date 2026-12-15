package cl.duoc.anteiku;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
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
            throw new IOException("No se pudo inicializar la base de datos.", e);
        }
        System.out.println("1) BD lista");

        FXMLLoader fxmlLoader = new FXMLLoader(AnteikuApplication.class.getResource("view/main.fxml"));
        System.out.println("2) cargando FXML...");
        Parent raiz = fxmlLoader.load();
        System.out.println("3) FXML cargado");

        stage.setTitle("Anteiku");
        stage.setScene(new Scene(raiz));
        stage.show();
        System.out.println("4) ventana mostrada");
    }
}