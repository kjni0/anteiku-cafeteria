
package cl.duoc.anteiku.model;

import java.time.LocalDateTime;
import java.util.List;

public class PedidoParaLlevar extends Pedido {

    public static final int CARGO_DESPACHO = 1000;

    private String direccion;

    public PedidoParaLlevar(String codigo, Cliente cliente,
                            String direccion) {

        super(codigo, cliente);
        this.direccion = validarDireccion(direccion);
    }
    public PedidoParaLlevar(String codigo, Cliente cliente,
                            LocalDateTime fecha,
                            EstadoPedido estado,
                            List<DetallePedido> detalles,
                            String direccion) {

        super(codigo, cliente, fecha, estado, detalles);
        this.direccion = validarDireccion(direccion);
    }
    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        validarEdicion();
        this.direccion = validarDireccion(direccion);
    }
    public String getNombreRetiro() {
        return direccion;
    }

    public int getCargoDespacho() {
        return CARGO_DESPACHO;
    }

    public int getCargoEmbalaje() {
        return CARGO_DESPACHO;
    }

    private String validarDireccion(String direccion) {

        if (direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException(
                    "La dirección de entrega es obligatoria.");
        }

        if (direccion.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "La dirección no puede superar 100 caracteres.");
        }

        return direccion.trim();
    }

    @Override
    public int calcularTotal() {

        if (getDetalles().isEmpty()) {
            return 0;
        }

        return Math.addExact(
                calcularSubtotal(),
                CARGO_DESPACHO
        );
    }

    @Override
    public String getTipo() {
        return "Para llevar";
    }
}
