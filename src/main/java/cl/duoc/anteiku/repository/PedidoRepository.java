
package cl.duoc.anteiku.repository;

import cl.duoc.anteiku.dao.PedidoDAO;
import cl.duoc.anteiku.dao.PedidoDAOImpl;
import cl.duoc.anteiku.model.Pedido;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class PedidoRepository {

    private final PedidoDAO pedidoDAO;

    public PedidoRepository() {
        this(new PedidoDAOImpl());
    }

    public PedidoRepository(PedidoDAO pedidoDAO) {
        this.pedidoDAO = Objects.requireNonNull(pedidoDAO);
    }

    public void registrar(Pedido pedido) throws SQLException {

        validarPedido(pedido);

        if (pedidoDAO.buscarPorCodigo(pedido.getCodigo()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe un pedido con ese codigo.");
        }

        pedidoDAO.registrar(pedido);
    }
    public void registrarConCliente(Pedido pedido)
            throws SQLException {

        validarPedido(pedido);

        var cliente = pedido.getCliente();

        if (cliente.getNombre().length() > 100) {

            throw new IllegalArgumentException(
                    "El nombre no puede superar 100 caracteres.");
        }

        if (cliente.getTelefono().isBlank()
                || cliente.getTelefono().length() > 20) {

            throw new IllegalArgumentException(
                    "El teléfono es obligatorio y admite hasta 20 caracteres.");
        }

        pedidoDAO.registrarConCliente(pedido);
    }

    public Pedido buscarPorCodigo(String codigo)
            throws SQLException {

        validarCodigo(codigo);

        return pedidoDAO.buscarPorCodigo(codigo);
    }

    public List<Pedido> listarTodos() throws SQLException {

        return pedidoDAO.listarTodos();
    }

    public void actualizar(Pedido pedido) throws SQLException {

        validarPedido(pedido);

        if (!pedido.puedeEditar()) {
            throw new IllegalStateException(
                    "El pedido no se puede editar.");
        }

        pedidoDAO.actualizar(pedido);
    }
    public void actualizarConCliente(Pedido pedido)
            throws SQLException {

        validarPedido(pedido);

        Pedido existente =
                obtenerPedidoExistente(pedido.getCodigo());

        if (!existente.puedeEditar() || !pedido.puedeEditar()) {

            throw new IllegalStateException(
                    "Solo se pueden editar pedidos pendientes.");
        }

        pedidoDAO.actualizarConCliente(pedido);
    }

    public void eliminar(String codigo) throws SQLException {

        Pedido pedido = obtenerPedidoExistente(codigo);

        if (!pedido.puedeEliminar()) {
            throw new IllegalStateException(
                    "El pedido no se puede eliminar.");
        }

        pedidoDAO.eliminar(codigo);
    }

    public List<Pedido> buscar(String texto) throws SQLException {

        if (texto == null || texto.isBlank()) {
            return listarTodos();
        }

        return pedidoDAO.buscar(texto.trim());
    }

    public List<Pedido> filtrarPorTipo(String tipo)
            throws SQLException {

        if (tipo == null || tipo.isBlank()
                || tipo.trim().equalsIgnoreCase("TODOS")) {

            return listarTodos();
        }

        return pedidoDAO.filtrarPorTipo(tipo);
    }

    public void avanzarEstado(String codigo)
            throws SQLException {

        Pedido pedido = obtenerPedidoExistente(codigo);

        pedido.avanzarEstado();

        pedidoDAO.actualizarEstado(
                codigo, pedido.getEstado());
    }

    private Pedido obtenerPedidoExistente(String codigo)
            throws SQLException {

        validarCodigo(codigo);

        Pedido pedido = pedidoDAO.buscarPorCodigo(codigo);

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "El pedido no existe.");
        }

        return pedido;
    }

    private void validarPedido(Pedido pedido) {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "El pedido no puede ser nulo.");
        }

        if (pedido.getDetalles().isEmpty()) {
            throw new IllegalArgumentException(
                    "El pedido debe contener productos.");
        }
    }

    private void validarCodigo(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                    "El codigo no puede estar vacio.");
        }
    }
}
