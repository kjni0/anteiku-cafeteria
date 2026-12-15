
package cl.duoc.anteiku.dao;

import cl.duoc.anteiku.database.InicializadorBD;
import cl.duoc.anteiku.model.Producto;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class ProductoDAOTest {

    @Test
    void comprobarCRUDProducto() throws Exception {

        InicializadorBD.inicializar();

        ProductoDAO dao = new ProductoDAOImpl();

        String codigo = "PRO-" + UUID.randomUUID()
                .toString().substring(0, 8);

        Producto producto = new Producto(
                codigo,
                "Cappuccino",
                "Cafe",
                2500
        );

        boolean registrado = false;

        try {

            // CREATE: registrar producto
            dao.registrar(producto);
            registrado = true;

            // READ: buscar producto
            Producto encontrado = dao.buscarPorCodigo(codigo);

            assertNotNull(encontrado);
            assertEquals("Cappuccino", encontrado.getNombre());
            assertEquals("Cafe", encontrado.getCategoria());
            assertEquals(2500, encontrado.getPrecio());

            // READ: listar productos
            assertTrue(dao.listarTodos().stream()
                    .anyMatch(p -> p.getCodigo().equals(codigo)));

            // UPDATE: actualizar producto
            Producto modificado = new Producto(
                    codigo,
                    "Cappuccino Grande",
                    "Cafe",
                    3000
            );

            dao.actualizar(modificado);

            Producto actualizado = dao.buscarPorCodigo(codigo);

            assertNotNull(actualizado);
            assertEquals("Cappuccino Grande",
                    actualizado.getNombre());
            assertEquals(3000, actualizado.getPrecio());

            // DELETE: eliminar producto
            dao.eliminar(codigo);
            registrado = false;

            assertNull(dao.buscarPorCodigo(codigo));

            System.out.println("CRUD de productos exitoso.");

        } finally {

            if (registrado) {
                dao.eliminar(codigo);
            }
        }
    }
}
