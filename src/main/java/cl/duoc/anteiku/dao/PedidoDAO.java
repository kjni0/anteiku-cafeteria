
package cl.duoc.anteiku.dao;

import cl.duoc.anteiku.model.Pedido;
import cl.duoc.anteiku.model.EstadoPedido;

import java.sql.SQLException;
import java.util.List;

public interface PedidoDAO {
    void registrar(Pedido pedido) throws SQLException;
    void registrarConCliente(Pedido pedido) throws SQLException;
    Pedido buscarPorCodigo(String codigo) throws SQLException;
    List<Pedido> listarTodos() throws SQLException;
    void actualizar(Pedido pedido) throws SQLException;
    void actualizarConCliente(Pedido pedido) throws SQLException;
    void eliminar(String codigo) throws SQLException;
    List<Pedido> buscar(String texto) throws SQLException;
    List<Pedido> filtrarPorTipo(String tipo) throws SQLException;
    void actualizarEstado(String codigo, EstadoPedido estado)
            throws SQLException;
}
