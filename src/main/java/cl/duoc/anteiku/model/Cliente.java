package cl.duoc.anteiku.model;

public class Cliente {
    private String codigo;
    private String nombre;
    private String telefono;

    public Cliente(String codigo, String nombre, String telefono) {
        setCodigo(codigo);
        setNombre(nombre);
        setTelefono(telefono);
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

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono == null ? "" : telefono.trim();
    }

    @Override
    public String toString() {
        return nombre;
    }
}
