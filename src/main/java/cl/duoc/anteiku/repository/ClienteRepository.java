
package cl.duoc.anteiku.repository;

import cl.duoc.anteiku.dao.ClienteDAO;
import cl.duoc.anteiku.dao.ClienteDAOImpl;
import cl.duoc.anteiku.model.Cliente;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class ClienteRepository {

    private final ClienteDAO clienteDAO;

    public ClienteRepository() {
        this(new ClienteDAOImpl());
    }

    public ClienteRepository(ClienteDAO clienteDAO) {
        this.clienteDAO = Objects.requireNonNull(clienteDAO);
    }

    public void registrar(Cliente cliente) throws SQLException {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "El cliente no puede ser nulo.");
        }

        if (clienteDAO.buscarPorCodigo(cliente.getCodigo()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe un cliente con ese codigo.");
        }

        clienteDAO.registrar(cliente);
    }

    public Cliente buscarPorCodigo(String codigo)
            throws SQLException {

        validarCodigo(codigo);

        return clienteDAO.buscarPorCodigo(codigo);
    }

    public List<Cliente> listarTodos() throws SQLException {

        return clienteDAO.listarTodos();
    }

    public void actualizar(Cliente cliente) throws SQLException {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "El cliente no puede ser nulo.");
        }

        clienteDAO.actualizar(cliente);
    }

    public void eliminar(String codigo) throws SQLException {

        validarCodigo(codigo);

        clienteDAO.eliminar(codigo);
    }

    private void validarCodigo(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                    "El codigo no puede estar vacio.");
        }
    }
}
