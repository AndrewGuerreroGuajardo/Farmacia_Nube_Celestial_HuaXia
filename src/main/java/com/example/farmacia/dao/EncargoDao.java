package com.example.farmacia.dao;

import com.example.farmacia.model.Encargo;
import java.util.List;

public interface EncargoDao {
    List<Encargo> listarEncargos();
    List<Encargo> buscarEncargos(String filtro);
    Encargo buscar(String codigo);
    default void insertar(Encargo encargo) {
        insertar(encargo, encargo.getPrecioUnitario());
    }
    Encargo insertar(Encargo encargo, double precioConfirmado);

    default void editar(Encargo encargo) {
        editar(encargo, null);
    }
    void editar(Encargo encargo, Double precioConfirmado);
    void avanzarEstado(String codigo);

    void eliminar(String codigo);
}
