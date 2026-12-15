
package cl.duoc.anteiku.dao;

import cl.duoc.anteiku.database.ConexionBD;
import cl.duoc.anteiku.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public void registrar(Cliente cliente) throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {
            registrar(conexion, cliente);
        }
    }

    void registrar(Connection conexion, Cliente cliente)
            throws SQLException {

        String sql = """
            INSERT INTO cliente (codigo, nombre, telefono)
            VALUES (?, ?, ?)
            """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, cliente.getCodigo());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());

            ps.executeUpdate();
        }
    }

    Cliente obtenerORegistrar(Connection conexion, Cliente candidato)
            throws SQLException {

        String sql = """
            SELECT codigo, nombre, telefono
            FROM cliente
            WHERE trim(telefono) = ?
            ORDER BY codigo
            """;
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, candidato.getTelefono());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Cliente existente = convertirCliente(rs);

                    if (existente.getNombre()
                            .equalsIgnoreCase(candidato.getNombre())) {

                        return existente;
                    }
                }
            }
        }
        registrar(conexion, candidato);

        return candidato;
    }

    @Override
    public Cliente buscarPorCodigo(String codigo) throws SQLException {

        String sql = "SELECT * FROM cliente WHERE codigo = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return convertirCliente(rs);
                }
            }
        }

        return null;
    }

    @Override
    public List<Cliente> listarTodos() throws SQLException {

        List<Cliente> clientes = new ArrayList<>();

        String sql = "SELECT * FROM cliente ORDER BY nombre";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(convertirCliente(rs));
            }
        }

        return clientes;
    }

    @Override
    public void actualizar(Cliente cliente) throws SQLException {

        String sql = """
                UPDATE cliente
                SET nombre = ?, telefono = ?
                WHERE codigo = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getCodigo());

            if (ps.executeUpdate() == 0) {
                throw new SQLException("El cliente no existe.");
            }
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {

        String sql = "DELETE FROM cliente WHERE codigo = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("El cliente no existe.");
            }
        }
    }

    private Cliente convertirCliente(ResultSet rs) throws SQLException {

        return new Cliente(
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("telefono")
        );
    }
}
