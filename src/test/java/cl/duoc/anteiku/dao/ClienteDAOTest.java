
package cl.duoc.anteiku.dao;

import cl.duoc.anteiku.database.InicializadorBD;
import cl.duoc.anteiku.model.Cliente;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class ClienteDAOTest {

    @Test
    void comprobarCRUDCliente() throws Exception {

        InicializadorBD.inicializar();

        ClienteDAO dao = new ClienteDAOImpl();

        String codigo = "CLI-" + UUID.randomUUID()
                .toString().substring(0, 8);

        Cliente cliente = new Cliente(
                codigo,
                "Cliente Prueba",
                "912345678"
        );

        boolean registrado = false;

        try {

            // CREATE: registrar cliente
            dao.registrar(cliente);
            registrado = true;

            // READ: buscar cliente
            Cliente encontrado = dao.buscarPorCodigo(codigo);

            assertNotNull(encontrado);
            assertEquals("Cliente Prueba", encontrado.getNombre());

            // READ: listar clientes
            assertTrue(dao.listarTodos().stream()
                    .anyMatch(c -> c.getCodigo().equals(codigo)));

            // UPDATE: actualizar cliente
            cliente.setNombre("Cliente Modificado");
            dao.actualizar(cliente);

            Cliente actualizado = dao.buscarPorCodigo(codigo);

            assertNotNull(actualizado);
            assertEquals("Cliente Modificado",
                    actualizado.getNombre());

            // DELETE: eliminar cliente
            dao.eliminar(codigo);
            registrado = false;

            assertNull(dao.buscarPorCodigo(codigo));

            System.out.println("CRUD de clientes exitoso.");

        } finally {

            if (registrado) {
                dao.eliminar(codigo);
            }
        }
    }
}
