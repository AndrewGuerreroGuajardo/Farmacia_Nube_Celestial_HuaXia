package com.example.farmacia.controller;

import com.example.farmacia.model.Cultivador;
import com.example.farmacia.model.Validaciones;
import com.example.farmacia.repository.FarmaciaRepository;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class HelperController {

    public void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    public boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
        return alerta.getResult() == ButtonType.OK;
    }

    public int leerEntero(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ingrese un número entero para " + campo + ".");
        }
    }

    public double leerDecimal(String texto, String campo) {
        String valor = texto.trim().replace(',', '.');
        int punto = valor.indexOf('.');
        String parteEntera = valor;
        if (punto >= 0) {
            parteEntera = valor.substring(0, punto);
            String decimales = valor.substring(punto + 1);
            if (!Validaciones.soloNumeros(decimales) || decimales.length() > 2) {
                throw new IllegalArgumentException("Revise " + campo + ". Use hasta dos decimales sin separar los miles.");
            }
        }
        if (!Validaciones.soloNumeros(parteEntera)) {
            throw new IllegalArgumentException("Ingrese un número para " + campo + ".");
        }
        return Double.parseDouble(valor);
    }

    public String numero(double valor) {
        // Las fórmulas de las hierbas pueden dar hasta cuatro decimales.
        String texto = String.format("%.4f", valor).replace('.', ',');
        while (texto.endsWith("0")) {
            texto = texto.substring(0, texto.length() - 1);
        }
        if (texto.endsWith(",")) {
            texto = texto.substring(0, texto.length() - 1);
        }
        return texto;
    }

    public String pesos(double valor) {
        return "$" + numero(valor);
    }

    // La tabla recibe un número y puede ordenarlo directamente.
    public double monto(double valor) {
        return Math.round(valor * 10000.0) / 10000.0;
    }

    public void mostrarVentana(Node origen, Scene escena, String titulo) {
        Stage ventana = new Stage();
        ventana.initOwner(origen.getScene().getWindow());
        ventana.initModality(Modality.WINDOW_MODAL);
        ventana.setTitle(titulo);
        ventana.setScene(escena);
        ventana.setResizable(false);
        ventana.showAndWait();
    }

    public void cerrarVentana(Button boton) {
        Stage ventana = (Stage) boton.getScene().getWindow();
        ventana.close();
    }

    // El mismo formulario se abre desde Cultivadores y desde un encargo.
    public Cultivador abrirCultivador(Node origen, FarmaciaRepository farmacia, Cultivador seleccionado)
            throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/farmacia/views/FormularioCultivador.fxml"));
        Scene escena = new Scene(loader.load());
        FormularioCultivadorController controller = loader.getController();
        controller.cargarFormulario(farmacia, seleccionado);

        String titulo = "Nuevo cultivador";
        if (seleccionado != null) {
            titulo = "Editar cultivador";
        }
        mostrarVentana(origen, escena, titulo);
        return controller.getCultivadorGuardado();
    }
}
