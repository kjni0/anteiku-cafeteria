
package cl.duoc.anteiku.model;

import java.time.LocalDateTime;
import java.util.List;

public class PedidoLocal extends Pedido {

    // Atributo propio
    private int numeroMesa;

    public PedidoLocal(String codigo, Cliente cliente,
                       int numeroMesa) {

        super(codigo, cliente);
        this.numeroMesa = validarNumeroMesa(numeroMesa);
    }

    public PedidoLocal(String codigo, Cliente cliente,
                       LocalDateTime fecha, EstadoPedido estado,
                       List<DetallePedido> detalles,
                       int numeroMesa) {

        super(codigo, cliente, fecha, estado, detalles);
        this.numeroMesa = validarNumeroMesa(numeroMesa);
    }

    public int getNumeroMesa() {
        return numeroMesa;
    }

    public void setNumeroMesa(int numeroMesa) {
        validarEdicion();
        this.numeroMesa = validarNumeroMesa(numeroMesa);
    }

    private int validarNumeroMesa(int numeroMesa) {
        if (numeroMesa <= 0) {
            throw new IllegalArgumentException("El número de mesa debe ser mayor a cero.");
        }
        return numeroMesa;
    }

    @Override
    public int calcularTotal() {
        return calcularSubtotal();
    }

    @Override
    public String getTipo() {
        return "Local";
    }
}
