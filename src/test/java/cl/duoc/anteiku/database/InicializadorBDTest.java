
package cl.duoc.anteiku.database;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class InicializadorBDTest {

    @Test
    void comprobarCreacionTablas() throws Exception {

        InicializadorBD.inicializar();

        Set<String> tablas = new HashSet<>();

        try (Connection conexion = ConexionBD.conectar();
             Statement statement = conexion.createStatement();
             ResultSet resultado = statement.executeQuery(
                     "SELECT name FROM sqlite_master WHERE type = 'table'")) {

            while (resultado.next()) {
                tablas.add(resultado.getString("name"));
            }
        }

        assertTrue(tablas.contains("cliente"));
        assertTrue(tablas.contains("producto"));
        assertTrue(tablas.contains("pedido"));
        assertTrue(tablas.contains("detalle_pedido"));

        assertDoesNotThrow(() -> InicializadorBD.inicializar());

        System.out.println("Tablas creadas correctamente:");
        System.out.println(tablas);
    }
}
