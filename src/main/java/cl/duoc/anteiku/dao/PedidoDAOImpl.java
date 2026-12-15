
package cl.duoc.anteiku.dao;

import cl.duoc.anteiku.database.ConexionBD;
import cl.duoc.anteiku.model.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAOImpl implements PedidoDAO {

    @Override
    public void registrar(Pedido pedido) throws SQLException {

        registrarTransaccional(pedido, false);
    }

    @Override
    public void registrarConCliente(Pedido pedido)
            throws SQLException {

        registrarTransaccional(pedido, true);
    }

    private void registrarTransaccional(
            Pedido pedido, boolean resolverCliente)
            throws SQLException {

        validarDetalles(pedido);

        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            throw new SQLException(
                    "Un nuevo pedido debe estar pendiente.");
        }

        String sql = """
            INSERT INTO pedido
            (codigo, codigo_cliente, fecha, estado,
             tipo, numero_mesa, nombre_retiro)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            Cliente cliente = pedido.getCliente();

            try {

                if (resolverCliente) {

                    cliente = new ClienteDAOImpl()
                            .obtenerORegistrar(conexion, cliente);
                }

                try (PreparedStatement ps =
                             conexion.prepareStatement(sql)) {

                    ps.setString(1, pedido.getCodigo());
                    ps.setString(2, cliente.getCodigo());
                    ps.setString(3, pedido.getFecha().toString());
                    ps.setString(4, pedido.getEstado().name());

                    asignarTipo(ps, pedido, 5);

                    ps.executeUpdate();
                }

                guardarDetalles(conexion, pedido);

                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                try {
                    conexion.rollback();
                } catch (SQLException falloRollback) {
                    e.addSuppressed(falloRollback);
                }

                throw e;
            }

            if (resolverCliente) {
                pedido.setCliente(cliente);
            }
        }
    }

    private void guardarDetalles(Connection conexion,
                                 Pedido pedido) throws SQLException {

        String sql = """
            INSERT INTO detalle_pedido
            (codigo_pedido, codigo_producto,
             cantidad, precio_unitario, tamano_ml)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps =
                     conexion.prepareStatement(sql)) {

            for (DetallePedido detalle : pedido.getDetalles()) {

                ps.setString(1, pedido.getCodigo());

                ps.setString(2,
                        detalle.getProducto().getCodigo());

                ps.setInt(3, detalle.getCantidad());
                ps.setInt(4, detalle.getPrecioUnitario());

                if (detalle.getTamanoMl() == null) {
                    ps.setNull(5, Types.INTEGER);
                } else {
                    ps.setInt(5, detalle.getTamanoMl());
                }

                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    private void asignarTipo(PreparedStatement ps,
                             Pedido pedido,
                             int posicion) throws SQLException {

        if (pedido instanceof PedidoLocal local) {

            ps.setString(posicion, "LOCAL");
            ps.setInt(posicion + 1, local.getNumeroMesa());
            ps.setNull(posicion + 2, Types.VARCHAR);

        } else if (pedido instanceof PedidoParaLlevar retiro) {

            ps.setString(posicion, "PARA_LLEVAR");
            ps.setNull(posicion + 1, Types.INTEGER);
            ps.setString(posicion + 2, retiro.getNombreRetiro());

        } else {
            throw new SQLException("Tipo de pedido no valido.");
        }
    }

    private void validarDetalles(Pedido pedido) throws SQLException {

        if (pedido.getDetalles().isEmpty()) {
            throw new SQLException(
                    "El pedido debe contener al menos un producto.");
        }
        try {
            pedido.calcularTotal();
        } catch (ArithmeticException e) {
            throw new SQLException(
                    "El total del pedido supera el limite permitido.", e);
        }
    }

    @Override
    public Pedido buscarPorCodigo(String codigo) throws SQLException {

        List<Pedido> pedidos = consultar(
                "WHERE p.codigo = ?", codigo);

        return pedidos.isEmpty() ? null : pedidos.get(0);
    }

    @Override
    public List<Pedido> listarTodos() throws SQLException {

        return consultar("");
    }

    @Override
    public List<Pedido> buscar(String texto) throws SQLException {

        String filtro = """
                WHERE instr(lower(p.codigo), lower(?)) > 0
                   OR instr(lower(c.nombre), lower(?)) > 0
                """;

        return consultar(filtro, texto, texto);
    }

    @Override
    public List<Pedido> filtrarPorTipo(String tipo) throws SQLException {

        String tipoNormalizado = tipo.trim()
                .toUpperCase(java.util.Locale.ROOT)
                .replace(' ', '_');

        if (!tipoNormalizado.equals("LOCAL")
                && !tipoNormalizado.equals("PARA_LLEVAR")) {

            throw new SQLException("Tipo de pedido no valido.");
        }

        return consultar("WHERE p.tipo = ?", tipoNormalizado);
    }

    private List<Pedido> consultar(String filtro,
                                   String... parametros)
            throws SQLException {

        List<Pedido> pedidos = new ArrayList<>();

        String sql = """
                SELECT p.*, c.nombre AS cliente_nombre,
                       c.telefono AS cliente_telefono
                FROM pedido p
                INNER JOIN cliente c
                    ON p.codigo_cliente = c.codigo
                """
                + "\n" + filtro
                + "\nORDER BY p.fecha DESC";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps =
                     conexion.prepareStatement(sql)) {

            for (int i = 0; i < parametros.length; i++) {
                ps.setString(i + 1, parametros[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    pedidos.add(convertirPedido(conexion, rs));
                }
            }
        }

        return pedidos;
    }

    private Pedido convertirPedido(Connection conexion,
                                   ResultSet rs)
            throws SQLException {

        String codigo = rs.getString("codigo");

        Cliente cliente = new Cliente(
                rs.getString("codigo_cliente"),
                rs.getString("cliente_nombre"),
                rs.getString("cliente_telefono")
        );

        LocalDateTime fecha = LocalDateTime.parse(
                rs.getString("fecha"));

        EstadoPedido estado = EstadoPedido.valueOf(
                rs.getString("estado"));

        List<DetallePedido> detalles =
                recuperarDetalles(conexion, codigo);

        return switch (rs.getString("tipo")) {

            case "LOCAL" -> new PedidoLocal(
                    codigo, cliente, fecha, estado,
                    detalles, rs.getInt("numero_mesa")
            );

            case "PARA_LLEVAR" -> new PedidoParaLlevar(
                    codigo, cliente, fecha, estado,
                    detalles, rs.getString("nombre_retiro")
            );

            default -> throw new SQLException(
                    "Tipo de pedido desconocido.");
        };
    }

    private List<DetallePedido> recuperarDetalles(
            Connection conexion, String codigoPedido)
            throws SQLException {

        List<DetallePedido> detalles = new ArrayList<>();

        String sql = """
            SELECT d.cantidad, d.precio_unitario, d.tamano_ml,
                   p.codigo, p.nombre, p.categoria,
                   p.precio, p.precio_grande
            FROM detalle_pedido d
            INNER JOIN producto p
                ON d.codigo_producto = p.codigo
            WHERE d.codigo_pedido = ?
            ORDER BY d.id_detalle
            """;

        try (PreparedStatement ps =
                     conexion.prepareStatement(sql)) {

            ps.setString(1, codigoPedido);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Producto producto = new Producto(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("categoria"),
                            rs.getInt("precio"),
                            rs.getInt("precio_grande")
                    );

                    int tamano = rs.getInt("tamano_ml");

                    Integer tamanoMl = rs.wasNull()
                            ? null : tamano;

                    detalles.add(new DetallePedido(
                            producto,
                            rs.getInt("cantidad"),
                            rs.getInt("precio_unitario"),
                            tamanoMl
                    ));
                }
            }
        }

        return detalles;
    }

    @Override
    public void actualizar(Pedido pedido) throws SQLException {

        actualizarTransaccional(pedido, false);
    }

    @Override
    public void actualizarConCliente(Pedido pedido)
            throws SQLException {

        actualizarTransaccional(pedido, true);
    }

    private void actualizarTransaccional(
            Pedido pedido, boolean resolverCliente)
            throws SQLException {

        validarDetalles(pedido);

        if (!pedido.puedeEditar()) {
            throw new SQLException(
                    "Solo se pueden editar pedidos pendientes.");
        }

        String sql = """
            UPDATE pedido
            SET codigo_cliente = ?, tipo = ?,
                numero_mesa = ?, nombre_retiro = ?
            WHERE codigo = ? AND estado = 'PENDIENTE'
            """;

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            Cliente cliente = pedido.getCliente();

            try {

                if (resolverCliente) {

                    cliente = new ClienteDAOImpl()
                            .obtenerORegistrar(conexion, cliente);
                }

                try (PreparedStatement ps =
                             conexion.prepareStatement(sql)) {

                    ps.setString(1, cliente.getCodigo());

                    asignarTipo(ps, pedido, 2);

                    ps.setString(5, pedido.getCodigo());

                    if (ps.executeUpdate() == 0) {

                        throw new SQLException(
                                "El pedido no existe o no puede editarse.");
                    }
                }

                String eliminarDetalles = """
                    DELETE FROM detalle_pedido
                    WHERE codigo_pedido = ?
                    """;

                try (PreparedStatement ps =
                             conexion.prepareStatement(eliminarDetalles)) {

                    ps.setString(1, pedido.getCodigo());
                    ps.executeUpdate();
                }

                guardarDetalles(conexion, pedido);

                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                try {
                    conexion.rollback();
                } catch (SQLException falloRollback) {
                    e.addSuppressed(falloRollback);
                }

                throw e;
            }

            if (resolverCliente) {
                pedido.setCliente(cliente);
            }
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {

        String sql = """
                DELETE FROM pedido
                WHERE codigo = ? AND estado = 'PENDIENTE'
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps =
                     conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            if (ps.executeUpdate() == 0) {
                throw new SQLException(
                        "El pedido no existe o no puede eliminarse.");
            }
        }
    }

    @Override
    public void actualizarEstado(String codigo,
                                 EstadoPedido estado)
            throws SQLException {

        EstadoPedido estadoAnterior = switch (estado) {

            case EN_PREPARACION -> EstadoPedido.PENDIENTE;

            case LISTO -> EstadoPedido.EN_PREPARACION;

            case ENTREGADO -> EstadoPedido.LISTO;

            case PENDIENTE -> throw new SQLException(
                    "No se puede retroceder el estado.");
        };

        String sql = """
                UPDATE pedido
                SET estado = ?
                WHERE codigo = ? AND estado = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps =
                     conexion.prepareStatement(sql)) {

            ps.setString(1, estado.name());
            ps.setString(2, codigo);
            ps.setString(3, estadoAnterior.name());

            if (ps.executeUpdate() == 0) {
                throw new SQLException(
                        "El cambio de estado no esta permitido.");
            }
        }
    }
}
