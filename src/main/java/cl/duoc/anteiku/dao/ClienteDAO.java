
package cl.duoc.anteiku.dao;

import cl.duoc.anteiku.model.Cliente;
import java.sql.SQLException;
import java.util.List;
public interface ClienteDAO {

    void registrar(Cliente cliente) throws SQLException;
    Cliente buscarPorCodigo(String codigo) throws SQLException;
    List<Cliente> listarTodos() throws SQLException;
    void actualizar(Cliente cliente) throws SQLException;
    void eliminar(String codigo) throws SQLException;
}
