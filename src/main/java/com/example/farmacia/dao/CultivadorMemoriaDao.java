package com.example.farmacia.dao;

import com.example.farmacia.model.Cultivador;
import java.util.ArrayList;
import java.util.List;

public class CultivadorMemoriaDao implements CultivadorDao {

    private final List<Cultivador> cultivadores = new ArrayList<>();

    @Override
    public List<Cultivador> listarCultivadores() {
        return new ArrayList<>(cultivadores);
    }

    @Override
    public Cultivador buscar(String jade) {
        for (Cultivador cultivador : cultivadores) {
            if (cultivador.getJadeTransmision().equals(jade)) {
                return cultivador;
            }
        }
        return null;
    }

    @Override
    public void insertar(Cultivador cultivador) {
        if (buscar(cultivador.getJadeTransmision()) != null) {
            throw new IllegalStateException("Ese jade ya está registrado. Seleccione al cultivador existente.");
        }
        cultivadores.add(cultivador);
    }

    @Override
    public void eliminar(String jade) {
        Cultivador cultivador = buscar(jade);
        if (cultivador == null) {
            throw new IllegalArgumentException("Seleccione un cultivador registrado.");
        }
        cultivadores.remove(cultivador);
    }

    @Override
    public void editar(Cultivador datos) {
        Cultivador actual = buscar(datos.getJadeTransmision());
        if (actual == null) {
            throw new IllegalArgumentException("Seleccione un cultivador registrado.");
        }

        actual.setNombreCompleto(datos.getNombreCompleto());
        actual.setReino(datos.getReino());
        actual.setSecta(datos.getSecta());
    }
}
