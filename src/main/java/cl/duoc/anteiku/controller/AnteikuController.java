package cl.duoc.anteiku.controller;

import cl.duoc.anteiku.model.*;
import cl.duoc.anteiku.repository.PedidoRepository;
import java.util.UUID;
import cl.duoc.anteiku.repository.ProductoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import java.util.List;
import java.util.stream.Collectors;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.io.InputStream;
import java.sql.SQLException;

public class AnteikuController {

    @FXML private ComboBox<Producto> cmbCafe;
    @FXML private Spinner<Integer> spnCantidad;
    @FXML private ImageView imgCafe;
    @FXML private Label lblPrecio;
    @FXML private Label lblError;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtDireccion;
    @FXML private ComboBox<String> cmbTamano;
    @FXML private ComboBox<String> cmbTipoPedido;
    @FXML private TextField txtMesa;
    @FXML private Label lblDireccion;
    @FXML private Label lblMensaje;
    @FXML private TableView<Pedido> tablaPedidos;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colCafe;
    @FXML private TableColumn<Pedido, String> colEstado;
    @FXML private TableColumn<Pedido, String> colTotal;
    @FXML private TextField txtBuscar;
    @FXML private Label lblTotalPedidos;
    @FXML private Label lblValorTotal;
    @FXML private Label lblMesa;

    private final ProductoRepository productoRepository = new ProductoRepository();

    private final PedidoRepository pedidoRepository =
            new PedidoRepository();

    @FXML
    private void initialize() {
        spnCantidad.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 1));
        // Configuración del tipo de pedido.
        cmbTipoPedido.getItems().setAll("En local", "A domicilio");
        cmbTipoPedido.setValue("En local");
        cmbTipoPedido.valueProperty().addListener(
                (observado, anterior, nuevo) -> {
                    actualizarCamposTipoPedido();
                    actualizarPrecio();
                }
        );
        actualizarCamposTipoPedido();
        cmbTamano.getItems().setAll(
                "Pequeño (250 ml)",
                "Grande (350 ml)"
        );
        cmbTamano.setDisable(true);
        cmbCafe.valueProperty().addListener(
                (observado, anterior, nuevo) -> {
                    mostrarImagen(nuevo);
                    if (nuevo != null) {
                        cmbTamano.setDisable(false);
                        cmbTamano.setValue("Pequeño (250 ml)");
                    } else {
                        cmbTamano.setValue(null);
                        cmbTamano.setDisable(true);
                    }
                    actualizarPrecio();
                }
        );
        cmbTamano.valueProperty().addListener(
                (observado, anterior, nuevo) -> actualizarPrecio()
        );
        spnCantidad.valueProperty().addListener(
                (observado, anterior, nuevo) -> actualizarPrecio()
        );
        cargarProductos();
        configurarTabla();
        recargarPedidos();
    }


    private void cargarProductos() {
        try {
            cmbCafe.getItems().setAll(productoRepository.listarTodos());
        } catch (SQLException e) {
            lblError.setText("No se pudieron cargar los cafés.");
            e.printStackTrace();
        }
    }


    private void mostrarImagen(Producto producto) {

        imgCafe.setImage(null);

        if (producto == null) {
            return;
        }

        String nombreImagen = switch (producto.getCodigo()) {
            case "CAF01" -> "espresso.jpg";
            case "CAF02" -> "americano.jpeg";
            case "CAF03" -> "cortado.jpg";
            case "CAF04" -> "cappuccino.jpg";
            case "CAF05" -> "latte.jpg";
            case "CAF06" -> "flat.jpg";
            case "CAF07" -> "mocaccino.jpg";
            case "CAF08" -> "iced.jpg";
            case "CAF09" -> "cold.jpg";
            case "CAF10" -> "caramel.jpg";
            default -> null;
        };
        if (nombreImagen == null) {
            return;
        }
        String ruta = "/cl/duoc/anteiku/images/" + nombreImagen;
        InputStream archivo = getClass().getResourceAsStream(ruta);
        if (archivo != null) {
            try (archivo) {
                imgCafe.setImage(new Image(archivo));
            } catch (Exception e) {
                lblError.setText("No se pudo cargar la imagen.");
                e.printStackTrace();
            }
        } else {
            lblError.setText("No se encontró: " + nombreImagen);
        }
    }


    private int precioUnitario(Producto producto, String tamano) {

        if ("Grande (350 ml)".equals(tamano)) {
            return producto.getPrecioGrande();
        }

        return producto.getPrecio();
    }

    private void actualizarPrecio() {

        Producto producto = cmbCafe.getValue();
        String tamano = cmbTamano.getValue();

        long total = 0;

        if (producto != null && tamano != null
                && spnCantidad.getValue() != null) {

            total = (long) precioUnitario(producto, tamano)
                    * spnCantidad.getValue();

            if ("A domicilio".equals(cmbTipoPedido.getValue())) {

                total += PedidoParaLlevar.CARGO_DESPACHO;
            }
        }

        lblPrecio.setText("Precio estimado: $" + total);
    }
    @FXML
    private void guardarPedido() {

        lblError.setText("");
        lblMensaje.setText("");

        Pedido pedido;
        int total;

        try {

            String nombre = obligatorio(
                    txtNombre.getText(), "nombre", 100);

            String telefono = obligatorio(
                    txtTelefono.getText(), "teléfono", 20);

            if (!telefono.matches("[+0-9 ()-]+")
                    || !telefono.matches(".*[0-9].*")) {

                throw new IllegalArgumentException(
                        "Ingresa un teléfono válido.");
            }

            Producto cafe = cmbCafe.getValue();

            if (cafe == null) {

                throw new IllegalArgumentException(
                        "Selecciona un café.");
            }

            String tamano = cmbTamano.getValue();

            int mililitros;

            if ("Pequeño (250 ml)".equals(tamano)) {

                mililitros = 250;

            } else if ("Grande (350 ml)".equals(tamano)) {

                mililitros = 350;

            } else {

                throw new IllegalArgumentException(
                        "Selecciona un tamaño.");
            }

            Integer cantidad = spnCantidad.getValue();

            if (cantidad == null || cantidad < 1 || cantidad > 20) {

                throw new IllegalArgumentException(
                        "La cantidad debe estar entre 1 y 20.");
            }

            Cliente cliente = new Cliente(
                    generarCodigo("CLI-"),
                    nombre,
                    telefono
            );

            String codigo = generarCodigo("PED-");

            String modalidad = cmbTipoPedido.getValue();

            if ("En local".equals(modalidad)) {

                int mesa;

                try {

                    mesa = Integer.parseInt(
                            txtMesa.getText().trim());

                } catch (NumberFormatException e) {

                    throw new IllegalArgumentException(
                            "Ingresa un número de mesa entero.");
                }

                pedido = new PedidoLocal(
                        codigo, cliente, mesa);

            } else if ("A domicilio".equals(modalidad)) {

                String direccion = obligatorio(
                        txtDireccion.getText(), "dirección", 100);

                pedido = new PedidoParaLlevar(
                        codigo, cliente, direccion);

            } else {

                throw new IllegalArgumentException(
                        "Selecciona la modalidad del pedido.");
            }

            DetallePedido detalle = new DetallePedido(
                    cafe,
                    cantidad,
                    precioUnitario(cafe, tamano),
                    mililitros
            );

            pedido.agregarDetalle(detalle);

            total = pedido.calcularTotal();

            pedidoRepository.registrarConCliente(pedido);

        } catch (IllegalArgumentException | IllegalStateException e) {

            lblError.setText(e.getMessage());
            return;

        } catch (ArithmeticException e) {

            lblError.setText(
                    "El total supera el límite permitido.");

            return;

        } catch (SQLException e) {

            lblError.setText(
                    "No se pudo guardar el pedido. Revisa la consola.");

            e.printStackTrace();
            return;
        }

        limpiar();

        lblMensaje.setText(
                "Pedido " + pedido.getCodigo()
                        + " guardado. Total: $" + total);
        recargarPedidos();
    }
    private String obligatorio(String valor,
                               String campo,
                               int maximo) {

        String limpio = valor == null ? "" : valor.trim();

        if (limpio.isBlank()) {

            throw new IllegalArgumentException(
                    "Ingresa " + campo + ".");
        }

        if (limpio.length() > maximo) {

            throw new IllegalArgumentException(
                    "El campo " + campo
                            + " admite hasta " + maximo
                            + " caracteres.");
        }

        return limpio;
    }

    private String generarCodigo(String prefijo) {

        return prefijo + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 16);
    }
    @FXML
    private void limpiar() {

        txtNombre.clear();
        txtTelefono.clear();
        txtDireccion.clear();
        txtMesa.clear();

        cmbTipoPedido.setValue("En local");
        cmbCafe.setValue(null);
        cmbTamano.setValue(null);
        cmbTamano.setDisable(true);

        spnCantidad.getValueFactory().setValue(1);

        imgCafe.setImage(null);

        lblError.setText("");
        lblMensaje.setText("Listo para recibir pedidos.");

        actualizarPrecio();
    }
    private void actualizarCamposTipoPedido() {
        boolean esLocal = "En local".equals(cmbTipoPedido.getValue());
        txtDireccion.setVisible(!esLocal);
        txtDireccion.setManaged(!esLocal);
        lblDireccion.setVisible(!esLocal);
        lblDireccion.setManaged(!esLocal);
        txtMesa.setVisible(esLocal);
        txtMesa.setManaged(esLocal);
        lblMesa.setVisible(esLocal);
        lblMesa.setManaged(esLocal);
        if (esLocal) {
            txtDireccion.clear();
        } else {
            txtMesa.clear();
        }
    }
    private void configurarTabla() {

        colCodigo.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().getCodigo()));

        colCliente.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().getCliente().getNombre()));

        colCafe.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().getDetalles()
                                .stream()
                                .map(d -> d.getProducto().getNombre()
                                        + (d.getTamanoMl() == null
                                        ? ""
                                        : " (" + d.getTamanoMl() + " ml)")
                                        + " x " + d.getCantidad())
                                .collect(Collectors.joining(", "))
                ));

        colEstado.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().getEstado().name()));

        colTotal.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        "$" + c.getValue().calcularTotal()));

        colTotal.setComparator((a, b) ->
                Integer.compare(
                        Integer.parseInt(a.substring(1)),
                        Integer.parseInt(b.substring(1))));

        txtBuscar.textProperty().addListener(
                (observado, anterior, nuevo) -> recargarPedidos()
        );
    }
    private void recargarPedidos() {

        try {

            List<Pedido> todos =
                    pedidoRepository.listarTodos();

            String filtro = txtBuscar.getText();

            List<Pedido> visibles;

            if (filtro == null || filtro.isBlank()) {

                visibles = todos;

            } else {

                visibles = pedidoRepository.buscar(filtro);
            }

            tablaPedidos.getItems().setAll(visibles);

            lblTotalPedidos.setText(
                    "Pedidos: " + todos.size());

            long total = todos.stream()
                    .mapToLong(Pedido::calcularTotal)
                    .sum();

            lblValorTotal.setText(
                    "Valor total: $" + total);

        } catch (SQLException | RuntimeException e) {

            lblError.setText(
                    "No se pudieron cargar los pedidos.");

            e.printStackTrace();
        }
    }
    @FXML
    private void avanzarEstado() {
        lblError.setText("");
        lblMensaje.setText("");
        Pedido seleccionado =
                tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblError.setText("Selecciona un pedido de la tabla.");
            return;
        }
        if (seleccionado.getEstado() == EstadoPedido.ENTREGADO) {
            lblError.setText("El pedido ya fue entregado.");
            return;
        }
        try {
            pedidoRepository.avanzarEstado(
                    seleccionado.getCodigo());
            lblMensaje.setText(
                    "Estado del pedido actualizado correctamente.");
            recargarPedidos();
        } catch (IllegalArgumentException | IllegalStateException e) {
            lblError.setText(e.getMessage());
        } catch (SQLException e) {
            lblError.setText(
                    "No se pudo actualizar el estado del pedido.");
            e.printStackTrace();
        }
    }
    @FXML
    private void eliminarPedido() {
        lblError.setText("");
        lblMensaje.setText("");
        Pedido seleccionado =
                tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblError.setText("Selecciona un pedido de la tabla.");
            return;
        }
        if (!seleccionado.puedeEliminar()) {

            lblError.setText(
                    "Solo se pueden eliminar pedidos pendientes.");

            return;
        }
        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar pedido");
        confirmacion.setHeaderText(
                "¿Deseas eliminar este pedido?");
        confirmacion.setContentText(
                "Código: " + seleccionado.getCodigo()
                        + "\nCliente: "
                        + seleccionado.getCliente().getNombre()
                        + "\nEsta acción no se puede deshacer.");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }
        try {
            pedidoRepository.eliminar(
                    seleccionado.getCodigo());

            lblMensaje.setText(
                    "Pedido eliminado correctamente.");
            recargarPedidos();

        } catch (IllegalArgumentException | IllegalStateException e) {

            lblError.setText(e.getMessage());

        } catch (SQLException e) {

            lblError.setText(
                    "No se pudo eliminar el pedido.");

            e.printStackTrace();
        }
    }
}