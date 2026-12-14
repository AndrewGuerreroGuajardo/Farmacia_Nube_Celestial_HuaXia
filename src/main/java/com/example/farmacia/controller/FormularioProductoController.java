package com.example.farmacia.controller;

import com.example.farmacia.model.*;
import com.example.farmacia.repository.FarmaciaRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;

public class FormularioProductoController {

    private FarmaciaRepository farmaciaRepository;
    private Producto productoSeleccionado;
    private final HelperController helper = new HelperController();

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtPureza;
    @FXML
    private TextField txtPrecioBase;
    @FXML
    private TextField txtStock;
    @FXML
    private DatePicker dpCaducidad;
    @FXML
    private TabPane tabTipo;
    @FXML
    private Tab tabHierba;
    @FXML
    private Tab tabPildora;
    @FXML
    private Tab tabTesoro;
    @FXML
    private ComboBox<String> cmbElemento;
    @FXML
    private TextField txtEdad;
    @FXML
    private ComboBox<String> cmbGrado;
    @FXML
    private ComboBox<String> cmbReinoMinimo;
    @FXML
    private ComboBox<String> cmbTipoTesoro;
    @FXML
    private ComboBox<String> cmbBestia;
    @FXML
    private Label lblPrecioFinal;
    @FXML
    private Label lblQiHierba;
    @FXML
    private Label lblQiPildora;
    @FXML
    private Button btnCerrar;

    @FXML
    public void initialize() {
        cmbElemento.getItems().setAll("Fuego", "Agua", "Madera", "Metal", "Tierra");
        cmbGrado.getItems().setAll("1", "2", "3", "4", "5", "6", "7", "8", "9");
        cmbReinoMinimo.getItems().setAll(Cultivador.QI, Cultivador.FUNDACION, Cultivador.NUCLEO, Cultivador.ALMA);
        cmbTipoTesoro.getItems().setAll("Aceite", "Ungüento", "Bálsamo");
        cmbBestia.getItems().setAll("Dragón", "Fénix", "Tortuga negra", "Tigre blanco", "Qilin");

        txtCodigo.textProperty().addListener((obs, anterior, nuevo) -> calcular());
        txtNombre.textProperty().addListener((obs, anterior, nuevo) -> calcular());
        txtPureza.textProperty().addListener((obs, anterior, nuevo) -> calcular());
        txtPrecioBase.textProperty().addListener((obs, anterior, nuevo) -> calcular());
        txtStock.textProperty().addListener((obs, anterior, nuevo) -> calcular());
        dpCaducidad.valueProperty().addListener((obs, anterior, nuevo) -> calcular());
        tabTipo.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> calcular());
        cmbElemento.valueProperty().addListener((obs, anterior, nuevo) -> calcular());
        txtEdad.textProperty().addListener((obs, anterior, nuevo) -> calcular());
        cmbGrado.valueProperty().addListener((obs, anterior, nuevo) -> calcular());
        cmbReinoMinimo.valueProperty().addListener((obs, anterior, nuevo) -> calcular());
        cmbTipoTesoro.valueProperty().addListener((obs, anterior, nuevo) -> calcular());
        cmbBestia.valueProperty().addListener((obs, anterior, nuevo) -> calcular());
    }

    public void cargarFormulario(FarmaciaRepository farmacia, Producto seleccionado) {
        farmaciaRepository = farmacia;
        productoSeleccionado = seleccionado;
        if (seleccionado == null) {
            return;
        }

        lblTitulo.setText("Editar producto");
        txtCodigo.setText(seleccionado.getCodigo());
        txtCodigo.setEditable(false);
        txtNombre.setText(seleccionado.getNombre());
        txtPureza.setText(helper.numero(seleccionado.getPureza()));
        txtPrecioBase.setText(helper.numero(seleccionado.getPrecioBase()));
        txtStock.setText(String.valueOf(seleccionado.getStock()));
        dpCaducidad.setValue(seleccionado.getFechaCaducidad());

        if (seleccionado instanceof HierbaEspiritual) {
            HierbaEspiritual hierba = (HierbaEspiritual) seleccionado;
            tabTipo.getSelectionModel().select(tabHierba);
            cmbElemento.setValue(hierba.getElemento());
            txtEdad.setText(String.valueOf(hierba.getEdad()));
        } else if (seleccionado instanceof PildoraElixir) {
            PildoraElixir pildora = (PildoraElixir) seleccionado;
            tabTipo.getSelectionModel().select(tabPildora);
            cmbGrado.setValue(String.valueOf(pildora.getGrado()));
            cmbGrado.setDisable(true);
            cmbReinoMinimo.setValue(pildora.getReinoMinimo());
        } else {
            TesoroUsoExterno tesoro = (TesoroUsoExterno) seleccionado;
            tabTipo.getSelectionModel().select(tabTesoro);
            cmbTipoTesoro.setValue(tesoro.getTipo());
            cmbBestia.setValue(tesoro.getBestiaOrigen());
        }

        tabHierba.setDisable(!tabHierba.isSelected());
        tabPildora.setDisable(!tabPildora.isSelected());
        tabTesoro.setDisable(!tabTesoro.isSelected());
    }

    private Producto leerProducto() {
        String codigo = Validaciones.texto(txtCodigo.getText(), "el código del producto");
        String nombre = Validaciones.texto(txtNombre.getText(), "el nombre del producto");
        double pureza = helper.leerDecimal(txtPureza.getText(), "la pureza");
        double precio = helper.leerDecimal(txtPrecioBase.getText(), "el precio base");
        int stock = helper.leerEntero(txtStock.getText(), "el stock");
        LocalDate fecha = dpCaducidad.getValue();

        Tab tipo = tabTipo.getSelectionModel().getSelectedItem();
        if (tipo == tabHierba) {
            int edad = helper.leerEntero(txtEdad.getText(), "la edad de la hierba");
            return new HierbaEspiritual(codigo, nombre, pureza, precio, stock, fecha,
                    cmbElemento.getValue(), edad);
        } else if (tipo == tabPildora) {
            if (cmbGrado.getValue() == null) {
                throw new IllegalArgumentException("Seleccione el grado de la píldora.");
            }
            int grado = Integer.parseInt(cmbGrado.getValue());
            return new PildoraElixir(codigo, nombre, pureza, precio, stock, fecha,
                    grado, cmbReinoMinimo.getValue());
        } else {
            return new TesoroUsoExterno(codigo, nombre, pureza, precio, stock, fecha,
                    cmbTipoTesoro.getValue(), cmbBestia.getValue());
        }
    }

    private void calcular() {
        lblQiHierba.setText("—");
        lblQiPildora.setText("—");
        try {
            Producto producto = leerProducto();
            lblPrecioFinal.setText(helper.pesos(producto.calcularPrecioFinal()));
            if (producto instanceof HierbaEspiritual) {
                HierbaEspiritual hierba = (HierbaEspiritual) producto;
                lblQiHierba.setText(helper.numero(hierba.getQiOtorgado()));
            } else if (producto instanceof PildoraElixir) {
                PildoraElixir pildora = (PildoraElixir) producto;
                lblQiPildora.setText(helper.numero(pildora.getQiOtorgado()));
            }
        } catch (IllegalArgumentException e) {
            lblPrecioFinal.setText("—");
        }
    }

    @FXML
    public void guardar() {
        try {
            Producto datos = leerProducto();
            if (productoSeleccionado == null) {
                farmaciaRepository.registrarProducto(datos);
            } else {
                farmaciaRepository.editarProducto(datos, productoSeleccionado.getStock());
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
