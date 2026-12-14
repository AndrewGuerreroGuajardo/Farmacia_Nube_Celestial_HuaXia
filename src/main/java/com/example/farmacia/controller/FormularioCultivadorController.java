package com.example.farmacia.controller;

import com.example.farmacia.model.Cultivador;
import com.example.farmacia.repository.FarmaciaRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class FormularioCultivadorController {

    private FarmaciaRepository farmaciaRepository;
    private Cultivador cultivadorSeleccionado;
    private Cultivador cultivadorGuardado;
    private final HelperController helper = new HelperController();

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtNombre;
    @FXML
    private ComboBox<String> cmbReino;
    @FXML
    private TextField txtSecta;
    @FXML
    private TextField txtJade;
    @FXML
    private Button btnCerrar;

    @FXML
    public void initialize() {
        cmbReino.getItems().setAll(Cultivador.QI, Cultivador.FUNDACION, Cultivador.NUCLEO, Cultivador.ALMA);
    }

    public void cargarFormulario(FarmaciaRepository farmacia, Cultivador seleccionado) {
        farmaciaRepository = farmacia;
        cultivadorSeleccionado = seleccionado;

        if (seleccionado != null) {
            lblTitulo.setText("Editar cultivador");
            txtNombre.setText(seleccionado.getNombreCompleto());
            cmbReino.setValue(seleccionado.getReino());
            txtSecta.setText(seleccionado.getSecta());
            txtJade.setText(seleccionado.getJadeTransmision());
            txtJade.setEditable(false);
        }
    }

    @FXML
    public void guardar() {
        try {
            Cultivador datos = new Cultivador(txtNombre.getText(), cmbReino.getValue(),
                    txtSecta.getText(), txtJade.getText());
            if (cultivadorSeleccionado == null) {
                farmaciaRepository.registrarCultivador(datos);
            } else {
                farmaciaRepository.editarCultivador(datos);
            }
            cultivadorGuardado = datos;
            cerrar();
        } catch (Exception e) {
            helper.mostrarError(e.getMessage());
        }
    }

    public Cultivador getCultivadorGuardado() {
        return cultivadorGuardado;
    }

    @FXML
    public void cerrar() {
        helper.cerrarVentana(btnCerrar);
    }
}
