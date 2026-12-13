
package cl.duoc.anteiku.model;

public class DetallePedido {

    private Producto producto;
    private int cantidad;
    private int precioUnitario;

    public DetallePedido(Producto producto, int cantidad) {
        setProducto(producto);
        setCantidad(cantidad);
        setPrecioUnitario(producto.getPrecio());
    }

    public DetallePedido(Producto producto, int cantidad,
                         int precioUnitario) {
        setProducto(producto);
        setCantidad(cantidad);
        setPrecioUnitario(precioUnitario);
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un producto.");
        }
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a cero.");
        }
        this.cantidad = cantidad;
    }

    public int getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(int precioUnitario) {
        if (precioUnitario <= 0) {
            throw new IllegalArgumentException(
                    "El precio unitario debe ser mayor a cero.");
        }
        this.precioUnitario = precioUnitario;
    }

    public int calcularSubtotal() {
        return Math.multiplyExact(cantidad, precioUnitario);
    }

    @Override
    public String toString() {
        return producto.getNombre() + " x " + cantidad;
    }
}

