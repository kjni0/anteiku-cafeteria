package cl.duoc.anteiku.model;

public class Producto {

    private String codigo;
    private String nombre;
    private String categoria;
    private int precio;
    private int precioGrande;

    // Constructor compatible con el código anterior
    public Producto(String codigo, String nombre,
                    String categoria, int precio) {

        this(codigo, nombre, categoria, precio, precio);
    }

    // Constructor con ambos tamaños
    public Producto(String codigo, String nombre,
                    String categoria, int precio,
                    int precioGrande) {

        setCodigo(codigo);
        setNombre(nombre);
        setCategoria(categoria);
        setPrecio(precio);
        setPrecioGrande(precioGrande);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código es obligatorio.");
        }
        this.codigo = codigo.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("La categoría es obligatoria.");
        }
        this.categoria = categoria.trim();
    }

    // Precio pequeño
    public int getPrecio() {
        return precio;
    }

    public void setPrecio(int precio) {
        if (precio <= 0) {
            throw new IllegalArgumentException(
                    "El precio debe ser mayor a cero.");
        }
        this.precio = precio;
    }

    // Precio grande
    public int getPrecioGrande() {
        return precioGrande;
    }

    public void setPrecioGrande(int precioGrande) {
        if (precioGrande <= 0) {
            throw new IllegalArgumentException(
                    "El precio grande debe ser mayor a cero.");
        }
        this.precioGrande = precioGrande;
    }

    @Override
    public String toString() {
        return nombre;
    }
}