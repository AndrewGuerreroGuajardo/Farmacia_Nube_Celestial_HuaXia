package com.example.farmacia.dao;

import com.example.farmacia.model.Encargo;
import java.util.List;

public interface EncargoDao {
    List<Encargo> listarEncargos();
    List<Encargo> buscarEncargos(String filtro);
    Encargo buscar(String codigo);
    void insertar(Encargo encargo);
    void editar(Encargo encargo);
    void avanzarEstado(String codigo);

    void eliminar(String codigo);
}
