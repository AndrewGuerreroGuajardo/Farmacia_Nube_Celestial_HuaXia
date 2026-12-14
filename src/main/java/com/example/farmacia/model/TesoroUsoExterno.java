package com.example.farmacia.model;

import java.time.LocalDate;

public class TesoroUsoExterno extends Producto implements UsoExterno {
    private String tipo;
    private String bestiaOrigen;

    public TesoroUsoExterno(String codigo, String nombre, double pureza, double precioBase,
                            int stock, LocalDate caducidad, String tipo, String bestiaOrigen) {
        this(codigo, nombre, pureza, precioBase, stock, caducidad, tipo, bestiaOrigen, false);
    }

    public TesoroUsoExterno(String codigo, String nombre, double pureza, double precioBase,
                            int stock, LocalDate caducidad, String tipo, String bestiaOrigen, boolean yaRegistrado) {
        super(codigo, nombre, pureza, precioBase, stock, caducidad, yaRegistrado);
        Validaciones.codigo(codigo, "BST-");
        setTipo(tipo);
        setBestiaOrigen(bestiaOrigen);
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        if ("Aceite".equals(tipo) || "Ungüento".equals(tipo) || "Bálsamo".equals(tipo)) {
            this.tipo = tipo;
        } else {
            throw new IllegalArgumentException("Seleccione Aceite, Ungüento o Bálsamo.");
        }
    }

    public String getBestiaOrigen() {
        return bestiaOrigen;
    }

    public void setBestiaOrigen(String bestiaOrigen) {
        if ("Dragón".equals(bestiaOrigen) || "Fénix".equals(bestiaOrigen)
                || "Tortuga negra".equals(bestiaOrigen) || "Tigre blanco".equals(bestiaOrigen)
                || "Qilin".equals(bestiaOrigen)) {
            this.bestiaOrigen = bestiaOrigen;
        } else {
            throw new IllegalArgumentException("Seleccione Dragón, Fénix, Tortuga negra, Tigre blanco o Qilin.");
        }
    }

    @Override
    public double calcularPrecioFinal() {
        if ("Dragón".equals(bestiaOrigen) || "Fénix".equals(bestiaOrigen)) {
            return getPrecioBase() * 2;
        }
        return getPrecioBase();
    }

    @Override
    public String getModoAplicacion() {
        if ("Aceite".equals(tipo)) {
            return "Trazar un círculo de aceite sobre el sello celestial.";
        } else if ("Ungüento".equals(tipo)) {
            return "Cubrir el amuleto de la secta con el ungüento.";
        } else {
            return "Extender el bálsamo sobre la piedra de jade.";
        }
    }

    @Override
    public int getLimitePendiente() {
        return 20;
    }
}

