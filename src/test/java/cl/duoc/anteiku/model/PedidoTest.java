package cl.duoc.anteiku.model;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PedidoTest {

    private final Cliente cliente =
            new Cliente("CLI-001", "Juan Perez", "912345678");

    private final Producto cafe =
            new Producto("PRO-001", "Cappuccino", "Cafe", 2500);

    private final Producto latte =
            new Producto("PRO-002", "Latte", "Cafe", 3500);

    @Test
    void calcularPedidoLocal() {

        Pedido pedido = new PedidoLocal("PED-001", cliente, 1);

        pedido.agregarDetalle(cafe, 2);
        pedido.agregarDetalle(latte, 1);

        assertEquals(8500, pedido.calcularSubtotal());
        assertEquals(8500, pedido.calcularTotal());
    }

    @Test
    void calcularPedidoParaLlevar() {

        Pedido pedido = new PedidoParaLlevar(
                "PED-002", cliente, "Av. Santiago 123");

        pedido.agregarDetalle(cafe, 2);
        pedido.agregarDetalle(latte, 1);

        assertEquals(8500, pedido.calcularSubtotal());
        assertEquals(9500, pedido.calcularTotal());
    }

    @Test
    void comprobarPolimorfismo() {

        Pedido local = new PedidoLocal(
                "PED-003", cliente, 2);

        Pedido domicilio = new PedidoParaLlevar(
                "PED-004", cliente, "Av. Santiago 123");

        local.agregarDetalle(cafe, 1);
        domicilio.agregarDetalle(cafe, 1);

        List<Pedido> pedidos = List.of(local, domicilio);

        int total = 0;

        for (Pedido pedido : pedidos) {
            total += pedido.calcularTotal();
        }

        assertEquals(6000, total);
    }

    @Test
    void validarCantidadIncorrecta() {

        assertThrows(IllegalArgumentException.class, () -> {
            new DetallePedido(cafe, 0);
        });
    }

    @Test
    void validarPrecioIncorrecto() {

        assertThrows(IllegalArgumentException.class, () -> {
            new Producto("PRO-003", "Americano", "Cafe", -1000);
        });
    }

    @Test
    void comprobarAvanceDeEstados() {

        Pedido pedido = new PedidoLocal("PED-005", cliente, 3);

        pedido.agregarDetalle(cafe, 1);

        assertEquals(EstadoPedido.PENDIENTE, pedido.getEstado());

        pedido.avanzarEstado();
        assertEquals(EstadoPedido.EN_PREPARACION, pedido.getEstado());

        pedido.avanzarEstado();
        assertEquals(EstadoPedido.LISTO, pedido.getEstado());

        pedido.avanzarEstado();
        assertEquals(EstadoPedido.ENTREGADO, pedido.getEstado());

        assertThrows(IllegalStateException.class,
                pedido::avanzarEstado);
    }

    @Test
    void impedirEdicionDurantePreparacion() {

        Pedido pedido = new PedidoLocal("PED-006", cliente, 4);

        pedido.agregarDetalle(cafe, 1);
        pedido.avanzarEstado();

        assertFalse(pedido.puedeEditar());
        assertFalse(pedido.puedeEliminar());

        assertThrows(IllegalStateException.class, () -> {
            pedido.agregarDetalle(latte, 1);
        });
    }

    @Test
    void impedirPreparacionDePedidoVacio() {

        Pedido pedido = new PedidoLocal("PED-007", cliente, 5);

        assertThrows(IllegalStateException.class,
                pedido::avanzarEstado);
    }

    @Test
    void conservarTamanoAlCopiarDetalle() {

        Pedido pedido = new PedidoLocal("PED-008", cliente, 1);

        pedido.agregarDetalle(
                new DetallePedido(cafe, 2, 3500, 350));

        assertEquals(350,
                pedido.getDetalles().get(0).getTamanoMl().intValue());

        assertEquals(7000, pedido.calcularTotal());
    }

    @Test
    void validarTamanoIncorrecto() {

        assertThrows(IllegalArgumentException.class, () -> {
            new DetallePedido(cafe, 1, 2500, 500);
        });
    }

    @Test
    void comprobarDespachoConCafeGrande() {

        Pedido pedido = new PedidoParaLlevar(
                "PED-009", cliente, "Av. Santiago 123");

        pedido.agregarDetalle(
                new DetallePedido(cafe, 2, 3500, 350));

        assertEquals(7000, pedido.calcularSubtotal());
        assertEquals(8000, pedido.calcularTotal());
    }
}