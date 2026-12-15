
package cl.duoc.anteiku.dao;

import cl.duoc.anteiku.database.ConexionBD;
import cl.duoc.anteiku.model.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAOImpl implements ProductoDAO {

    @Override
    public void registrar(Producto producto) throws SQLException {

        String sql = """
            INSERT INTO producto
            (codigo, nombre, categoria, precio, precio_grande)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getNombre());
            ps.setString(3, producto.getCategoria());
            ps.setInt(4, producto.getPrecio());
            ps.setInt(5, producto.getPrecioGrande());

            ps.executeUpdate();
        }
    }

    @Override
    public Producto buscarPorCodigo(String codigo) throws SQLException {

        String sql = "SELECT * FROM producto WHERE codigo = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return convertirProducto(rs);
                }
            }
        }

        return null;
    }

    @Override
    public List<Producto> listarTodos() throws SQLException {

        List<Producto> productos = new ArrayList<>();

        String sql = "SELECT * FROM producto ORDER BY nombre";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                productos.add(convertirProducto(rs));
            }
        }

        return productos;
    }

    @Override
    public void actualizar(Producto producto) throws SQLException {

        String sql = """
            UPDATE producto
            SET nombre = ?, categoria = ?,
                precio = ?, precio_grande = ?
            WHERE codigo = ?
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getCategoria());
            ps.setInt(3, producto.getPrecio());
            ps.setInt(4, producto.getPrecioGrande());
            ps.setString(5, producto.getCodigo());

            if (ps.executeUpdate() == 0) {
                throw new SQLException("El producto no existe.");
            }
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {

        String sql = "DELETE FROM producto WHERE codigo = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("El producto no existe.");
            }
        }
    }

    private Producto convertirProducto(ResultSet rs) throws SQLException {

        return new Producto(
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("categoria"),
                rs.getInt("precio"),
                rs.getInt("precio_grande")
        );
    }
}
