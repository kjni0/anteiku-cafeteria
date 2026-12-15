
package cl.duoc.anteiku.dao;

import cl.duoc.anteiku.database.ConexionBD;
import cl.duoc.anteiku.database.InicializadorBD;
import cl.duoc.anteiku.model.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class PedidoDAOTest {

    private final ClienteDAO clientes = new ClienteDAOImpl();
    private final ProductoDAO productos = new ProductoDAOImpl();
    private final PedidoDAO pedidos = new PedidoDAOImpl();

    private final String sufijo = UUID.randomUUID()
            .toString().substring(0, 8);

    private final String codigoCliente = "CLI-" + sufijo;
    private final String codigoProducto = "PRO-" + sufijo;
    private final String codigoLocal = "LOC-" + sufijo;
    private final String codigoRetiro = "RET-" + sufijo;

    private Cliente cliente;
    private Producto producto;

    @BeforeEach
    void prepararDatos() throws Exception {

        InicializadorBD.inicializar();

        cliente = new Cliente(
                codigoCliente,
                "Cliente Prueba",
                "912345678"
        );

        producto = new Producto(
                codigoProducto,
                "Cappuccino",
                "Cafe",
                2500
        );

        clientes.registrar(cliente);
        productos.registrar(producto);
    }

    @Test
    void comprobarCRUDPedido() throws Exception {

        PedidoLocal local = new PedidoLocal(
                codigoLocal, cliente, 1);

        local.agregarDetalle(producto, 2);
        pedidos.registrar(local);

        PedidoParaLlevar retiro = new PedidoParaLlevar(
                codigoRetiro, cliente, "Av. Santiago 123");

        retiro.agregarDetalle(producto, 1);
        pedidos.registrar(retiro);

        Pedido localGuardado =
                pedidos.buscarPorCodigo(codigoLocal);

        Pedido retiroGuardado =
                pedidos.buscarPorCodigo(codigoRetiro);

        assertNotNull(localGuardado);
        assertNotNull(retiroGuardado);

        assertInstanceOf(PedidoLocal.class, localGuardado);
        assertInstanceOf(PedidoParaLlevar.class, retiroGuardado);

        assertEquals(5000, localGuardado.calcularTotal());
        assertEquals(3500, retiroGuardado.calcularTotal());

        assertTrue(pedidos.listarTodos().stream()
                .anyMatch(p -> p.getCodigo().equals(codigoLocal)));

        assertTrue(pedidos.buscar(codigoLocal).stream()
                .anyMatch(p -> p.getCodigo().equals(codigoLocal)));

        assertTrue(pedidos.filtrarPorTipo("LOCAL").stream()
                .anyMatch(p -> p.getCodigo().equals(codigoLocal)));

        assertTrue(pedidos.filtrarPorTipo("PARA_LLEVAR").stream()
                .anyMatch(p -> p.getCodigo().equals(codigoRetiro)));

        local.setNumeroMesa(5);
        pedidos.actualizar(local);

        PedidoLocal actualizado = (PedidoLocal)
                pedidos.buscarPorCodigo(codigoLocal);

        assertEquals(5, actualizado.getNumeroMesa());

        Producto productoModificado = new Producto(
                codigoProducto,
                "Cappuccino",
                "Cafe",
                3500
        );

        productos.actualizar(productoModificado);

        assertEquals(5000, pedidos
                .buscarPorCodigo(codigoLocal)
                .calcularTotal());

        assertThrows(SQLException.class, () ->
                pedidos.actualizarEstado(
                        codigoLocal, EstadoPedido.LISTO));

        pedidos.actualizarEstado(
                codigoLocal, EstadoPedido.EN_PREPARACION);

        assertEquals(EstadoPedido.EN_PREPARACION,
                pedidos.buscarPorCodigo(codigoLocal).getEstado());

        assertThrows(SQLException.class,
                () -> pedidos.actualizar(local));

        assertThrows(SQLException.class,
                () -> pedidos.eliminar(codigoLocal));

        pedidos.actualizarEstado(
                codigoLocal, EstadoPedido.LISTO);

        pedidos.actualizarEstado(
                codigoLocal, EstadoPedido.ENTREGADO);

        assertEquals(EstadoPedido.ENTREGADO,
                pedidos.buscarPorCodigo(codigoLocal).getEstado());

        assertThrows(SQLException.class, () ->
                pedidos.actualizarEstado(
                        codigoLocal, EstadoPedido.PENDIENTE));

        pedidos.eliminar(codigoRetiro);

        assertNull(pedidos.buscarPorCodigo(codigoRetiro));

        System.out.println("CRUD de pedidos exitoso.");
        System.out.println("Control de estados exitoso.");
        System.out.println("Precio historico conservado.");
    }

    @Test
    void comprobarRollbackPedido() throws Exception {

        Pedido pedido = new PedidoLocal(
                codigoLocal, cliente, 2);

        Producto inexistente = new Producto(
                "X-" + sufijo,
                "Producto Inexistente",
                "Cafe",
                2000
        );

        pedido.agregarDetalle(producto, 1);
        pedido.agregarDetalle(inexistente, 1);

        assertThrows(SQLException.class,
                () -> pedidos.registrar(pedido));

        assertNull(pedidos.buscarPorCodigo(codigoLocal));

        System.out.println("Rollback de pedido exitoso.");
    }
    @Test
    void comprobarRegistroYReutilizacionCliente() throws Exception {

        Cliente nuevo = new Cliente(
                "NVO-" + sufijo,
                "Cliente " + sufijo,
                "987654321"
        );

        Pedido local = new PedidoLocal(codigoLocal, nuevo, 2);

        local.agregarDetalle(
                new DetallePedido(producto, 2, 3500, 350));

        pedidos.registrarConCliente(local);

        assertNotNull(clientes.buscarPorCodigo(nuevo.getCodigo()));

        Cliente repetido = new Cliente(
                "REP-" + sufijo,
                nuevo.getNombre(),
                nuevo.getTelefono()
        );

        Pedido domicilio = new PedidoParaLlevar(
                codigoRetiro, repetido, "Av. Santiago 123");

        domicilio.agregarDetalle(
                new DetallePedido(producto, 1, 2500, 250));

        pedidos.registrarConCliente(domicilio);

        Pedido guardado = pedidos.buscarPorCodigo(codigoRetiro);

        assertNotNull(guardado);

        assertEquals(nuevo.getCodigo(),
                guardado.getCliente().getCodigo());

        assertNull(clientes.buscarPorCodigo(repetido.getCodigo()));

        assertEquals(250,
                guardado.getDetalles().get(0).getTamanoMl().intValue());

        assertEquals(3500, guardado.calcularTotal());
    }

    @Test
    void comprobarRollbackClienteYPedido() throws Exception {

        Cliente nuevo = new Cliente(
                "NVO-" + sufijo,
                "Cliente " + sufijo,
                "987654321"
        );

        Pedido pedido = new PedidoLocal(codigoLocal, nuevo, 2);

        Producto inexistente = new Producto(
                "X-" + sufijo,
                "Cafe inexistente",
                "Cafe",
                2000
        );

        pedido.agregarDetalle(producto, 1);
        pedido.agregarDetalle(inexistente, 1);

        assertThrows(SQLException.class,
                () -> pedidos.registrarConCliente(pedido));

        assertNull(pedidos.buscarPorCodigo(codigoLocal));

        assertNull(clientes.buscarPorCodigo(nuevo.getCodigo()));
    }
    @AfterEach
    void limpiarDatos() throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {

            String sql = """
                    DELETE FROM pedido
                    WHERE codigo IN (?, ?)
                    """;

            try (PreparedStatement ps =
                         conexion.prepareStatement(sql)) {

                ps.setString(1, codigoLocal);
                ps.setString(2, codigoRetiro);
                ps.executeUpdate();
            }

            if (productos.buscarPorCodigo(codigoProducto) != null) {
                productos.eliminar(codigoProducto);
            }

            if (clientes.buscarPorCodigo(codigoCliente) != null) {
                clientes.eliminar(codigoCliente);
            }
            if (clientes.buscarPorCodigo("NVO-" + sufijo) != null) {
                clientes.eliminar("NVO-" + sufijo);
            }

            if (clientes.buscarPorCodigo("REP-" + sufijo) != null) {
                clientes.eliminar("REP-" + sufijo);
            }
        }
    }
}
