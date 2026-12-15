
package cl.duoc.anteiku.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class Pedido implements Calculable {
    private final String codigo;
    private Cliente cliente;
    private final LocalDateTime fecha;
    private EstadoPedido estado;
    private final List<DetallePedido> detalles;

    protected Pedido(String codigo, Cliente cliente) {
        this(codigo, cliente, LocalDateTime.now(),
                EstadoPedido.PENDIENTE, new ArrayList<>());
    }

    protected Pedido(String codigo, Cliente cliente,
                     LocalDateTime fecha, EstadoPedido estado,
                     List<DetallePedido> detalles) {

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del pedido es obligatorio.");
        }

        if (cliente == null) {
            throw new IllegalArgumentException("Debe seleccionar un cliente.");
        }

        if (fecha == null || estado == null || detalles == null) {
            throw new IllegalArgumentException("Los datos del pedido son obligatorios.");
        }

        this.codigo = codigo.trim();
        this.cliente = cliente;
        this.fecha = fecha;
        this.estado = estado;
        this.detalles = new ArrayList<>();

        for (DetallePedido detalle : detalles) {
            this.detalles.add(copiarDetalle(detalle));
        }

        if (estado != EstadoPedido.PENDIENTE
                && this.detalles.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe contener productos.");
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public List<DetallePedido> getDetalles() {
        List<DetallePedido> copia = new ArrayList<>();

        for (DetallePedido detalle : detalles) {
            copia.add(copiarDetalle(detalle));
        }

        return List.copyOf(copia);
    }

    public void setCliente(Cliente cliente) {
        validarEdicion();

        if (cliente == null) {
            throw new IllegalArgumentException("Debe seleccionar un cliente.");
        }

        this.cliente = cliente;
    }

    public void agregarDetalle(DetallePedido detalle) {
        validarEdicion();
        detalles.add(copiarDetalle(detalle));
    }

    public void agregarDetalle(Producto producto, int cantidad) {
        agregarDetalle(new DetallePedido(producto, cantidad));
    }

    public void eliminarDetalle(int indice) {
        validarEdicion();

        if (indice < 0 || indice >= detalles.size()) {
            throw new IllegalArgumentException("El detalle seleccionado no existe.");
        }

        detalles.remove(indice);
    }

    private DetallePedido copiarDetalle(DetallePedido detalle) {

        if (detalle == null) {
            throw new IllegalArgumentException(
                    "El detalle no puede ser nulo.");
        }

        return new DetallePedido(
                detalle.getProducto(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.getTamanoMl()
        );
    }

    public int calcularSubtotal() {
        int subtotal = 0;

        for (DetallePedido detalle : detalles) {
            subtotal = Math.addExact(
                    subtotal, detalle.calcularSubtotal());
        }

        return subtotal;
    }

    public boolean puedeEditar() {
        return estado == EstadoPedido.PENDIENTE;
    }

    public boolean puedeEliminar() {
        return estado == EstadoPedido.PENDIENTE;
    }

    protected void validarEdicion() {
        if (!puedeEditar()) {
            throw new IllegalStateException("Solo se pueden editar pedidos pendientes.");
        }
    }

    public void avanzarEstado() {
        switch (estado) {
            case PENDIENTE:
                if (detalles.isEmpty()) {
                    throw new IllegalStateException("El pedido debe contener productos.");
                }
                estado = EstadoPedido.EN_PREPARACION;
                break;

            case EN_PREPARACION:
                estado = EstadoPedido.LISTO;
                break;

            case LISTO:
                estado = EstadoPedido.ENTREGADO;
                break;

            case ENTREGADO:
                throw new IllegalStateException("El pedido ya fue entregado.");
        }
    }

    @Override
    public abstract int calcularTotal();

    public abstract String getTipo();
}
