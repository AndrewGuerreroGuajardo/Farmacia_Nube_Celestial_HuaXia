package com.example.farmacia.controller;

import com.example.farmacia.model.*;
import com.example.farmacia.repository.FarmaciaRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public class ProductoController {

    private final FarmaciaRepository farmaciaRepository = new FarmaciaRepository();
    private final ObservableList<Producto> productos = FXCollections.observableArrayList();
    private final ObservableList<Cultivador> cultivadores = FXCollections.observableArrayList();
    private final ObservableList<Encargo> encargos = FXCollections.observableArrayList();
    private final HelperController helper = new HelperController();

    @FXML
    private TextField txtBuscarProducto;
    @FXML
    private TableView<Producto> tblProductos;
    @FXML
    private TableColumn<Producto, String> colCodigoProducto;
    @FXML
    private TableColumn<Producto, String> colNombreProducto;
    @FXML
    private TableColumn<Producto, String> colTipoProducto;
    @FXML
    private TableColumn<Producto, Double> colPurezaProducto;
    @FXML
    private TableColumn<Producto, Integer> colStockProducto;
    @FXML
    private TableColumn<Producto, LocalDate> colCaducidadProducto;
    @FXML
    private TableColumn<Producto, Double> colPrecioProducto;
    @FXML
    private Label lblCantidadProductos;

    @FXML
    private TextField txtBuscarCultivador;
    @FXML
    private TableView<Cultivador> tblCultivadores;
    @FXML
    private TableColumn<Cultivador, String> colNombreCultivador;
    @FXML
    private TableColumn<Cultivador, String> colReinoCultivador;
    @FXML
    private TableColumn<Cultivador, String> colSectaCultivador;
    @FXML
    private TableColumn<Cultivador, String> colJadeCultivador;
    @FXML
    private Label lblCantidadCultivadores;

    @FXML
    private TextField txtBuscarEncargo;
    @FXML
    private TableView<Encargo> tblEncargos;
    @FXML
    private TableColumn<Encargo, String> colCodigoEncargo;
    @FXML
    private TableColumn<Encargo, String> colCultivadorEncargo;
    @FXML
    private TableColumn<Encargo, String> colProductoEncargo;
    @FXML
    private TableColumn<Encargo, String> colTipoEncargo;
    @FXML
    private TableColumn<Encargo, Integer> colCantidadEncargo;
    @FXML
    private TableColumn<Encargo, String> colEstadoEncargo;
    @FXML
    private TableColumn<Encargo, Double> colTotalEncargo;
    @FXML
    private Label lblCantidadEncargos;

    @FXML
    public void initialize() {
        configurarProductos();
        configurarCultivadores();
        configurarEncargos();
        try {
            farmaciaRepository.cargar();
            actualizarTablas();
        } catch (IllegalStateException e) {
            helper.mostrarError(e.getMessage());
        }
    }

    private void consultar(Runnable consulta) {
        try {
            consulta.run();
        } catch (IllegalStateException e) {
            helper.mostrarError(e.getMessage());
        }
    }

    private void configurarProductos() {
        colCodigoProducto.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colNombreProducto.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTipoProducto.setCellValueFactory(p -> new SimpleObjectProperty<>(tipoProducto(p.getValue())));
        colPurezaProducto.setCellValueFactory(new PropertyValueFactory<>("pureza"));
        colStockProducto.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colCaducidadProducto.setCellValueFactory(new PropertyValueFactory<>("fechaCaducidad"));
        colPrecioProducto.setCellValueFactory(p -> new SimpleObjectProperty<>(
                helper.monto(p.getValue().calcularPrecioFinal())));
        tblProductos.setItems(productos);
        txtBuscarProducto.textProperty().addListener((obs, anterior, nuevo) -> consultar(this::buscarProductos));
    }

    private void configurarCultivadores() {
        colNombreCultivador.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colReinoCultivador.setCellValueFactory(new PropertyValueFactory<>("reino"));
        colSectaCultivador.setCellValueFactory(new PropertyValueFactory<>("secta"));
        colJadeCultivador.setCellValueFactory(new PropertyValueFactory<>("jadeTransmision"));
        tblCultivadores.setItems(cultivadores);
        txtBuscarCultivador.textProperty().addListener((obs, anterior, nuevo) -> consultar(this::buscarCultivadores));
    }

    private void configurarEncargos() {
        colCodigoEncargo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colCultivadorEncargo.setCellValueFactory(e -> new SimpleObjectProperty<>(e.getValue().getCultivador().getNombreCompleto()));
        colProductoEncargo.setCellValueFactory(e -> new SimpleObjectProperty<>(e.getValue().getProducto().getNombre()));
        colTipoEncargo.setCellValueFactory(e -> new SimpleObjectProperty<>(tipoProducto(e.getValue().getProducto())));
        colCantidadEncargo.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colEstadoEncargo.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colTotalEncargo.setCellValueFactory(e -> new SimpleObjectProperty<>(
                helper.monto(e.getValue().calcularTotal())));
        tblEncargos.setItems(encargos);
        txtBuscarEncargo.textProperty().addListener((obs, anterior, nuevo) -> consultar(this::buscarEncargos));
    }

    private String tipoProducto(Producto producto) {
        if (producto instanceof HierbaEspiritual) {
            return "Hierba espiritual";
        } else if (producto instanceof PildoraElixir) {
            return "Píldora o elixir";
        } else {
            return "Tesoro de uso externo";
        }
    }

    private void actualizarTablas() {
        buscarProductos();
        buscarCultivadores();
        buscarEncargos();
    }

    private void buscarProductos() {
        String texto = txtBuscarProducto.getText().trim().toLowerCase(Locale.ROOT);
        List<Producto> encontrados = farmaciaRepository.listarProductos();
        if (!texto.isEmpty()) {
            encontrados.removeIf(producto -> !producto.getCodigo().toLowerCase(Locale.ROOT).contains(texto)
                    && !producto.getNombre().toLowerCase(Locale.ROOT).contains(texto));
        }
        productos.setAll(encontrados);
        tblProductos.sort();
        lblCantidadProductos.setText("Productos encontrados  " + productos.size() + "   ·   Precios en CLP");
    }

    private void buscarCultivadores() {
        String texto = txtBuscarCultivador.getText().trim().toLowerCase(Locale.ROOT);
        List<Cultivador> encontrados = farmaciaRepository.listarCultivadores();
        if (!texto.isEmpty()) {
            encontrados.removeIf(cultivador -> !cultivador.getNombreCompleto().toLowerCase(Locale.ROOT).contains(texto)
                    && !cultivador.getJadeTransmision().contains(texto));
        }
        cultivadores.setAll(encontrados);
        tblCultivadores.sort();
        lblCantidadCultivadores.setText("Cultivadores encontrados  " + cultivadores.size());
    }

    private void buscarEncargos() {
        String texto = txtBuscarEncargo.getText();
        encargos.setAll(farmaciaRepository.buscarEncargos(texto));
        tblEncargos.sort();
        lblCantidadEncargos.setText("Encargos encontrados  " + encargos.size() + "   ·   Totales en CLP");
    }

    @FXML
    public void nuevoProducto() {
        abrirProducto(null, "Nuevo producto");
    }

    @FXML
    public void editarProducto() {
        Producto seleccionado = tblProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            helper.mostrarError("Seleccione un producto para editar.");
            return;
        }
        abrirProducto(seleccionado, "Editar producto");
    }

    private void abrirProducto(Producto seleccionado, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/farmacia/views/FormularioProducto.fxml"));
            Scene escena = new Scene(loader.load());
            FormularioProductoController controller = loader.getController();
            controller.cargarFormulario(farmaciaRepository, seleccionado);
            helper.mostrarVentana(tblProductos, escena, titulo);
            actualizarTablas();
        } catch (Exception e) {
            helper.mostrarError(e.getMessage());
        }
    }

    @FXML
    public void eliminarProducto() {
        Producto seleccionado = tblProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            helper.mostrarError("Seleccione un producto para eliminar.");
            return;
        }
        if (helper.confirmar("¿Eliminar el producto " + seleccionado + "?")) {
            try {
                farmaciaRepository.eliminarProducto(seleccionado);
                buscarProductos();
            } catch (Exception e) {
                helper.mostrarError(e.getMessage());
            }
        }
    }

    @FXML
    public void nuevoCultivador() {
        abrirCultivador(null);
    }

    @FXML
    public void editarCultivador() {
        Cultivador seleccionado = tblCultivadores.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            helper.mostrarError("Seleccione un cultivador para editar.");
            return;
        }
        abrirCultivador(seleccionado);
    }

    private void abrirCultivador(Cultivador seleccionado) {
        try {
            helper.abrirCultivador(tblCultivadores, farmaciaRepository, seleccionado);
            actualizarTablas();
        } catch (Exception e) {
            helper.mostrarError(e.getMessage());
        }
    }

    @FXML
    public void eliminarCultivador() {
        Cultivador seleccionado = tblCultivadores.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            helper.mostrarError("Seleccione un cultivador para eliminar.");
            return;
        }
        if (helper.confirmar("¿Eliminar al cultivador " + seleccionado + "?")) {
            try {
                farmaciaRepository.eliminarCultivador(seleccionado);
                buscarCultivadores();
            } catch (Exception e) {
                helper.mostrarError(e.getMessage());
            }
        }
    }

    @FXML
    public void nuevoEncargo() {
        consultar(() -> {
            if (farmaciaRepository.listarProductos().isEmpty()) {
                helper.mostrarError("Registre primero un producto en la pestaña Productos.");
                return;
            }
            abrirEncargo(null, "Nuevo encargo");
        });
    }

    private Encargo seleccionarPendiente() {
        Encargo seleccionado = tblEncargos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            helper.mostrarError("Seleccione un encargo.");
            return null;
        }
        if (!seleccionado.estaPendiente()) {
            helper.mostrarError("El encargo ya está entregado o cancelado.");
            return null;
        }
        return seleccionado;
    }

    @FXML
    public void editarEncargo() {
        Encargo seleccionado = seleccionarPendiente();
        if (seleccionado != null) {
            abrirEncargo(seleccionado, "Editar encargo");
        }
    }

    private void abrirEncargo(Encargo seleccionado, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/farmacia/views/FormularioEncargo.fxml"));
            Scene escena = new Scene(loader.load());
            FormularioEncargoController controller = loader.getController();
            controller.cargarFormulario(farmaciaRepository, seleccionado);
            helper.mostrarVentana(tblEncargos, escena, titulo);
            actualizarTablas();
        } catch (Exception e) {
            helper.mostrarError(e.getMessage());
        }
    }

    @FXML
    public void avanzarEncargo() {
        Encargo seleccionado = seleccionarPendiente();
        if (seleccionado == null) {
            return;
        }
        if (helper.confirmar("¿Avanzar al siguiente estado el encargo " + seleccionado.getCodigo() + "?")) {
            try {
                farmaciaRepository.avanzarEstado(seleccionado.getCodigo());
                buscarEncargos();
                for (Encargo encargo : encargos) {
                    if (encargo.getCodigo().equals(seleccionado.getCodigo())) {
                        tblEncargos.getSelectionModel().select(encargo);
                        break;
                    }
                }
            } catch (Exception e) {
                helper.mostrarError(e.getMessage());
            }
        }
    }

    @FXML
    public void cancelarEncargo() {
        Encargo seleccionado = seleccionarPendiente();
        if (seleccionado == null) {
            return;
        }
        if (helper.confirmar("¿Cancelar el encargo " + seleccionado.getCodigo() + " y devolver las unidades al stock?")) {
            try {
                farmaciaRepository.cancelarEncargo(seleccionado.getCodigo());
                actualizarTablas();
            } catch (Exception e) {
                helper.mostrarError(e.getMessage());
            }
        }
    }
}
