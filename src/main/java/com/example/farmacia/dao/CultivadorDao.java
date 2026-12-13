package com.example.farmacia.dao;

import com.example.farmacia.model.Cultivador;
import java.util.List;

public interface CultivadorDao {
    List<Cultivador> listarCultivadores();
    Cultivador buscar(String jade);
    void insertar(Cultivador cultivador);
    void eliminar(String jade);
    void editar(Cultivador cultivador);
}
