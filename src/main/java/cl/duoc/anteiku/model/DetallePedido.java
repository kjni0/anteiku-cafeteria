package cl.duoc.anteiku.model;

public class DetallePedido {

    private Producto producto;
    private int cantidad;
    private int precioUnitario;
    private final Integer tamanoMl;

    public DetallePedido(Producto producto, int cantidad) {
        this(producto, cantidad,
                producto == null ? 0 : producto.getPrecio(), null);
    }

    public DetallePedido(Producto producto, int cantidad,
                         int precioUnitario) {
        this(producto, cantidad, precioUnitario, null);
    }

    public DetallePedido(Producto producto, int cantidad,
                         int precioUnitario, Integer tamanoMl) {

        setProducto(producto);
        setCantidad(cantidad);
        setPrecioUnitario(precioUnitario);

        if (tamanoMl != null && tamanoMl != 250 && tamanoMl != 350) {
            throw new IllegalArgumentException(
                    "El tamaño debe ser 250 o 350 ml.");
        }

        this.tamanoMl = tamanoMl;
    }

    public Integer getTamanoMl() {
        return tamanoMl;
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