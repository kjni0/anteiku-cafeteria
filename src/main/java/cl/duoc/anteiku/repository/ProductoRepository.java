
package cl.duoc.anteiku.repository;

import cl.duoc.anteiku.dao.ProductoDAO;
import cl.duoc.anteiku.dao.ProductoDAOImpl;
import cl.duoc.anteiku.model.Producto;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class ProductoRepository {

    private final ProductoDAO productoDAO;

    public ProductoRepository() {
        this(new ProductoDAOImpl());
    }

    public ProductoRepository(ProductoDAO productoDAO) {
        this.productoDAO = Objects.requireNonNull(productoDAO);
    }

    public void registrar(Producto producto) throws SQLException {

        validarProducto(producto);

        if (productoDAO.buscarPorCodigo(producto.getCodigo()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe un producto con ese codigo.");
        }

        productoDAO.registrar(producto);
    }

    public Producto buscarPorCodigo(String codigo)
            throws SQLException {

        validarCodigo(codigo);

        return productoDAO.buscarPorCodigo(codigo);
    }

    public List<Producto> listarTodos() throws SQLException {

        return productoDAO.listarTodos();
    }

    public void actualizar(Producto producto) throws SQLException {

        validarProducto(producto);

        productoDAO.actualizar(producto);
    }

    public void eliminar(String codigo) throws SQLException {

        validarCodigo(codigo);

        productoDAO.eliminar(codigo);
    }

    private void validarProducto(Producto producto) {

        if (producto == null) {
            throw new IllegalArgumentException(
                    "El producto no puede ser nulo.");
        }
    }

    private void validarCodigo(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                    "El codigo no puede estar vacio.");
        }
    }
}
