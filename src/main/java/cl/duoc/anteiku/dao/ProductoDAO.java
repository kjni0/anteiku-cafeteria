
package cl.duoc.anteiku.dao;

import cl.duoc.anteiku.model.Producto;

import java.sql.SQLException;
import java.util.List;
public interface ProductoDAO {
    void registrar(Producto producto) throws SQLException;
    Producto buscarPorCodigo(String codigo) throws SQLException;
    List<Producto> listarTodos() throws SQLException;
    void actualizar(Producto producto) throws SQLException;
    void eliminar(String codigo) throws SQLException;
}
