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
        cmbCultivador.getItems().setAll(farmacia.getCultivadores());
        cmbProducto.getItems().setAll(farmacia.getProductos());

        if (seleccionado != null) {
            lblTitulo.setText("Editar encargo");
            txtCodigo.setText(seleccionado.getCodigo());
            txtCodigo.setEditable(false);
            txtEstado.setText(seleccionado.getEstado());
            cmbCultivador.setValue(seleccionado.getCultivador());
            cmbProducto.setValue(seleccionado.getProducto());
            txtCantidad.setText(String.valueOf(seleccionado.getCantidad()));
        }
    }

    @FXML
    public void nuevoCultivador() {
        try {
            Cultivador nuevo = helper.abrirCultivador(cmbCultivador, farmaciaRepository, null);
            if (nuevo != null) {
                cmbCultivador.getItems().add(nuevo);
                cmbCultivador.setValue(nuevo);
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
        double precio = producto.calcularPrecioFinal();
        if (encargoSeleccionado != null && encargoSeleccionado.getProducto() == producto) {
            precio = encargoSeleccionado.getPrecioUnitario();
        }
        lblStock.setText("Stock disponible    " + stock);
        lblPrecioUnitario.setText(helper.pesos(precio));

        if (cultivador != null && producto instanceof UsoInterno) {
            UsoInterno interno = (UsoInterno) producto;
            if (interno.tieneRiesgoDesviacionQi(cultivador.getReino())) {
                lblRiesgo.setText("Advertencia de desviación de Qi");
            }
        }

        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            if (cantidad > 0 && cantidad <= stock) {
                lblTotal.setText(helper.pesos(precio * cantidad));
            }
        } catch (NumberFormatException e) {
            // Al escribir podemos dejar la cantidad vacía. Se valida al guardar.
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
            if (encargoSeleccionado == null) {
                farmaciaRepository.registrarEncargo(codigo, producto.getCodigo(), jade, cantidad);
            } else {
                farmaciaRepository.editarEncargo(codigo, producto.getCodigo(), jade, cantidad);
            }
            cerrar();
        } catch (Exception e) {
            helper.mostrarError(e.getMessage());
        }
    }

    @FXML
    public void cerrar() {
        helper.cerrarVentana(btnCerrar);
    }
}
