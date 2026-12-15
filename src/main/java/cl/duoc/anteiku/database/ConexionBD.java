
package cl.duoc.anteiku.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;

public class ConexionBD {
    private static final Path RUTA_BD = Path.of(
            System.getProperty("user.home"),
            ".anteiku",
            "anteiku.db"
    );

    private static final String URL =
            "jdbc:sqlite:" + RUTA_BD.toAbsolutePath();

    private ConexionBD() {
    }

    public static Connection conectar() throws SQLException {

        try {
            Files.createDirectories(RUTA_BD.getParent());
        } catch (IOException e) {
            throw new SQLException(
                    "No se pudo crear la carpeta de la base de datos.", e);
        }

        Connection conexion = DriverManager.getConnection(URL);

        try (Statement statement = conexion.createStatement()) {

            statement.execute("PRAGMA foreign_keys = ON");

        } catch (SQLException e) {
            conexion.close();
            throw e;
        }
        return conexion;
    }
    public static Path getRutaBD() {
        return RUTA_BD;
    }
}
