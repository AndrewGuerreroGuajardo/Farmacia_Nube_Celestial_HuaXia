package com.example.farmacia.model;

public interface UsoInterno {
    double getQiOtorgado();

    boolean tieneRiesgoDesviacionQi(String reinoCultivador);
}
