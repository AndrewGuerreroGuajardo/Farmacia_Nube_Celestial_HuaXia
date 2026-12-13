package com.example.farmacia.model;

public interface UsoInterno {
    double getQiOtorgado();

    String getReinoMinimo();

    default boolean tieneRiesgoDesviacionQi(String reinoCultivador) {
        int nivelCliente = Cultivador.nivelReino(reinoCultivador);
        int nivelMinimo = Cultivador.nivelReino(getReinoMinimo());
        return nivelCliente < nivelMinimo;
    }
}
