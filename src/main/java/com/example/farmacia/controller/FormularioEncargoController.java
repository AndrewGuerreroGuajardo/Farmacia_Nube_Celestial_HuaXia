package com.example.farmacia.controller;

import com.example.farmacia.model.Cultivador;
import com.example.farmacia.model.Encargo;
import com.example.farmacia.model.Producto;
import com.example.farmacia.model.UsoInterno;
import com.example.farmacia.repository.FarmaciaRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class FormularioEncargoController {

    private FarmaciaRepository farmaciaRepository;
    private Encargo encargoSeleccionado;
    private double precioMostrado;
    private final HelperController helper = new HelperController();

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtEstado;
    @FXML
    private ComboBox<Cultivador> cmbCultivador;
    @FXML
    private ComboBox<Producto> cmbProducto;
    @FXML
    private TextField txtCantidad;
    @FXML
    private Label lblStock;
    @FXML
    private Label lblRiesgo;
    @FXML
    private Label lblPrecioUnitario;
    @FXML
    private Label lblTotal;
    @FXML
    private Button btnCerrar;

    @FXML
    public void initialize() {
        cmbProducto.valueProperty().addListener((obs, anterior, nuevo) -> actualizarDetalle());
        cmbCultivador.valueProperty().addListener((obs, anterior, nuevo) -> actualizarDetalle());
        txtCantidad.textProperty().addListener((obs, anterior, nuevo) -> actualizarDetalle());
    }

    public void cargarFormulario(FarmaciaRepository farmacia, Encargo seleccionado) {
        farmaciaRepository = farmacia;
        encargoSeleccionado = seleccionado;
        cmbCultivador.getItems().setAll(farmacia.listarCultivadores());
        cmbProducto.getItems().setAll(farmacia.listarProductos());

        if (seleccionado != null) {
            lblTitulo.setText("Editar encargo");
            txtCodigo.setText(seleccionado.getCodigo());
            txtCodigo.setEditable(false);
            txtEstado.setText(seleccionado.getEstado());
            seleccionarCultivador(seleccionado.getCultivador().getJadeTransmision());
            for (Producto producto : cmbProducto.getItems()) {
                if (producto.getCodigo().equals(seleccionado.getProducto().getCodigo())) {
                    cmbProducto.setValue(producto);
                    break;
                }
            }
            txtCantidad.setText(String.valueOf(seleccionado.getCantidad()));
        }
    }

    private void seleccionarCultivador(String jade) {
        for (Cultivador cultivador : cmbCultivador.getItems()) {
            if (cultivador.getJadeTransmision().equals(jade)) {
                cmbCultivador.setValue(cultivador);
                return;
            }
        }
    }

    @FXML
    public void nuevoCultivador() {
        try {
            Cultivador nuevo = helper.abrirCultivador(cmbCultivador, farmaciaRepository, null);
            if (nuevo != null) {
                cmbCultivador.getItems().setAll(farmaciaRepository.listarCultivadores());
                seleccionarCultivador(nuevo.getJadeTransmision());
            }
        } catch (Exception e) {
            helper.mostrarError(e.getMessage());
        }
    }

    private void actualizarDetalle() {
        Producto producto = cmbProducto.getValue();
        Cultivador cultivador = cmbCultivador.getValue();
        lblRiesgo.setText("");
        lblTotal.setText("—");
        if (producto == null) {
            lblStock.setText("Stock disponible    —");
            lblPrecioUnitario.setText("—");
            return;
        }

        int stock = farmaciaRepository.stockDisponible(producto, encargoSeleccionado);
        precioMostrado = Encargo.precioPara(producto, encargoSeleccionado);
        lblStock.setText("Stock disponible    " + stock);
        lblPrecioUnitario.setText(helper.pesos(precioMostrado));

        if (cultivador != null && producto instanceof UsoInterno) {
            UsoInterno interno = (UsoInterno) producto;
            if (interno.tieneRiesgoDesviacionQi(cultivador.getReino())) {
                lblRiesgo.setText("Advertencia de desviación de Qi");
            }
        }

        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            if (cantidad > 0 && cantidad <= stock) {
                lblTotal.setText(helper.pesos(precioMostrado * cantidad));
            }
        } catch (NumberFormatException e) {
            lblTotal.setText("—");
        }
    }

    @FXML
    public void guardar() {
        Producto producto = cmbProducto.getValue();
        Cultivador cultivador = cmbCultivador.getValue();
        if (cultivador == null) {
            helper.mostrarError("Seleccione o registre un cultivador.");
            return;
        }
        if (producto == null) {
            helper.mostrarError("Seleccione un producto de la lista.");
            return;
        }
        try {
            String codigo = txtCodigo.getText();
            String jade = cultivador.getJadeTransmision();
            int cantidad = helper.leerEntero(txtCantidad.getText(), "la cantidad");
            Double precio = confirmarPrecio(producto, codigo, cantidad);
            if (precio == null) {
                return;
            }
            if (encargoSeleccionado == null) {
                farmaciaRepository.registrarEncargo(codigo, producto.getCodigo(), jade, cantidad, precio);
            } else {
                farmaciaRepository.editarEncargo(codigo, producto.getCodigo(), jade, cantidad, precio);
            }
            cerrar();
        } catch (Exception e) {
            helper.mostrarError(e.getMessage());
        }
    }

    private Double confirmarPrecio(Producto producto, String codigo, int cantidad) {
        Producto vigente = farmaciaRepository.buscarProducto(producto.getCodigo());
        if (vigente == null) {
            helper.mostrarError("El producto ya no está disponible.");
            return null;
        }
        Encargo actual = encargoSeleccionado == null ? null : farmaciaRepository.buscarEncargo(codigo);
        double precio = Encargo.precioPara(vigente, actual);
        if (precio == precioMostrado) {
            return precio;
        }
        String mensaje = "El precio unitario cambió de " + helper.pesos(precioMostrado)
                + " a " + helper.pesos(precio) + ". El nuevo total es "
                + helper.pesos(precio * cantidad) + ". ¿Guardar por este total?";
        if (helper.confirmar(mensaje)) {
            return precio;
        }
        return null;
    }

    @FXML
    public void cerrar() {
        helper.cerrarVentana(btnCerrar);
    }
}
