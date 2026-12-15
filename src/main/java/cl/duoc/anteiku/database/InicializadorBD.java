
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

                    if (sentencia.isBlank()) {
                        continue;
                    }

                    String sql = sentencia.trim();

                    if (sql.toUpperCase().startsWith("INSERT INTO PRODUCTO")) {
                        asegurarColumnaPrecioGrande(conexion);
                    }

                    statement.execute(sql);
                }
                asegurarColumnaTamano(conexion);

                conexion.commit();

                System.out.println(
                        "Base de datos Anteiku inicializada correctamente.");

            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }
    private static void asegurarColumnaPrecioGrande(
            Connection conexion) throws SQLException {

        boolean existe = false;

        try (Statement consulta = conexion.createStatement();
             var rs = consulta.executeQuery("PRAGMA table_info(producto)")) {

            while (rs.next()) {
                if ("precio_grande".equalsIgnoreCase(rs.getString("name"))) {
                    existe = true;
                    break;
                }
            }
        }

        if (!existe) {
            try (Statement alter = conexion.createStatement()) {
                alter.execute("""
                    ALTER TABLE producto
                    ADD COLUMN precio_grande INTEGER NOT NULL DEFAULT 2500
                    """);
            }
        }
    }
    private static void asegurarColumnaTamano(Connection conexion)
            throws SQLException {

        try (Statement consulta = conexion.createStatement();
             var rs = consulta.executeQuery(
                     "PRAGMA table_info(detalle_pedido)")) {

            while (rs.next()) {

                if ("tamano_ml".equalsIgnoreCase(rs.getString("name"))) {
                    return;
                }
            }
        }

        try (Statement alter = conexion.createStatement()) {

            alter.execute("""
                ALTER TABLE detalle_pedido
                ADD COLUMN tamano_ml INTEGER
                CHECK (tamano_ml IN (250, 350))
                """);
        }
    }
}
