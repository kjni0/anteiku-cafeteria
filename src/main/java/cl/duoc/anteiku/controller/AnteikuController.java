package cl.duoc.anteiku.controller;

import cl.duoc.anteiku.model.Producto;
import cl.duoc.anteiku.repository.ProductoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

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
    @FXML private Label lblMesa;

    private final ProductoRepository productoRepository = new ProductoRepository();


    @FXML
    private void initialize() {
        spnCantidad.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 1));
        // Configuración del tipo de pedido.
        cmbTipoPedido.getItems().setAll("En local", "A domicilio");
        cmbTipoPedido.setValue("En local");
        cmbTipoPedido.valueProperty().addListener(
                (observado, anterior, nuevo) -> actualizarCamposTipoPedido()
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


    private void actualizarPrecio() {
        Producto producto = cmbCafe.getValue();
        String tamano = cmbTamano.getValue();
        int total = 0;
        if (producto != null && tamano != null) {
            int precio;
            if (tamano.startsWith("Grande")) {
                precio = producto.getPrecioGrande();
            } else {
                precio = producto.getPrecio();
            }
            total = Math.multiplyExact(
                    precio,
                    spnCantidad.getValue()
            );
        }
        lblPrecio.setText("Precio estimado: $" + total);
    }

    @FXML
    private void limpiar() {

        txtNombre.clear();
        txtTelefono.clear();
        txtDireccion.clear();
        txtMesa.clear();
        cmbTipoPedido.setValue("En local");
        cmbCafe.setValue(null);
        spnCantidad.getValueFactory().setValue(1);
        imgCafe.setImage(null);
        lblError.setText("");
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
}