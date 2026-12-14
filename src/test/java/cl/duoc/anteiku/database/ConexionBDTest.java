package cl.duoc.anteiku.database;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

public class ConexionBDTest {

    @Test
    void comprobarConexion() throws Exception {

        try (Connection conexion = ConexionBD.conectar()) {

            assertNotNull(conexion);
            assertFalse(conexion.isClosed());

            assertTrue(Files.exists(ConexionBD.getRutaBD()));

            System.out.println("Conexion con SQLite exitosa.");
            System.out.println("Base de datos: "
                    + ConexionBD.getRutaBD());
        }
    }

    @Test
    void comprobarClavesForaneas() throws Exception {

        try (Connection conexion = ConexionBD.conectar();
             Statement statement = conexion.createStatement();
             ResultSet resultado = statement.executeQuery(
                     "PRAGMA foreign_keys")) {

            assertTrue(resultado.next());
            assertEquals(1, resultado.getInt(1));
        }
    }
}