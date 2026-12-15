
package cl.duoc.anteiku.database;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class InicializadorBD {

    private InicializadorBD() {
    }

    public static void inicializar() throws SQLException, IOException {

        InputStream archivo = InicializadorBD.class
                .getResourceAsStream("/anteiku-sqlite.sql");

        if (archivo == null) {
            throw new IOException(
                    "No se encontro el script de SQLite.");
        }

        String script;

        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(
                        archivo, StandardCharsets.UTF_8))) {

            script = lector.lines()
                    .map(linea -> linea.replaceFirst("--.*$", ""))
                    .collect(Collectors.joining("\n"));
        }

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try (Statement statement = conexion.createStatement()) {

                for (String sentencia : script.split(";")) {

                    if (!sentencia.isBlank()) {
                        statement.execute(sentencia.trim());
                    }
                }

                conexion.commit();

                System.out.println(
                        "Base de datos Anteiku inicializada correctamente.");

            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }
}
