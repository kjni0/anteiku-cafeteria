
package cl.duoc.anteiku.model;

import java.time.LocalDateTime;
import java.util.List;

public class PedidoParaLlevar extends Pedido {
    private static final int CARGO_EMBALAJE = 500;

    private String nombreRetiro;

    public PedidoParaLlevar(String codigo, Cliente cliente,
                            String nombreRetiro) {

        super(codigo, cliente);
        this.nombreRetiro = validarNombreRetiro(nombreRetiro);
    }

    public PedidoParaLlevar(String codigo, Cliente cliente,
                            LocalDateTime fecha, EstadoPedido estado,
                            List<DetallePedido> detalles,
                            String nombreRetiro) {

        super(codigo, cliente, fecha, estado, detalles);
        this.nombreRetiro = validarNombreRetiro(nombreRetiro);
    }

    public String getNombreRetiro() {
        return nombreRetiro;
    }

    public void setNombreRetiro(String nombreRetiro) {
        validarEdicion();
        this.nombreRetiro = validarNombreRetiro(nombreRetiro);
    }

    public int getCargoEmbalaje() {
        return CARGO_EMBALAJE;
    }

    private String validarNombreRetiro(String nombreRetiro) {

        if (nombreRetiro == null || nombreRetiro.isBlank()) {
            throw new IllegalArgumentException("El nombre de retiro es obligatorio.");
        }
        return nombreRetiro.trim();
    }

    @Override
    public int calcularTotal() {
        if (getDetalles().isEmpty()) {
            return 0;
        }

        return Math.addExact(
                calcularSubtotal(), CARGO_EMBALAJE);
    }

    @Override
    public String getTipo() {
        return "Para llevar";
    }
}
