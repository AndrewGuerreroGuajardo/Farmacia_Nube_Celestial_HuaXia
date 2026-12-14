package com.example.farmacia.model;

import java.time.LocalDate;

public class HierbaEspiritual extends Producto implements UsoInterno {
    private String elemento;
    private int edad;

    public HierbaEspiritual(String codigo, String nombre, double pureza, double precioBase,
                            int stock, LocalDate caducidad, String elemento, int edad) {
        this(codigo, nombre, pureza, precioBase, stock, caducidad, elemento, edad, false);
    }

    public HierbaEspiritual(String codigo, String nombre, double pureza, double precioBase,
                            int stock, LocalDate caducidad, String elemento, int edad, boolean yaRegistrado) {
        super(codigo, nombre, pureza, precioBase, stock, caducidad, yaRegistrado);
        Validaciones.codigo(codigo, "HRB-");
        setElemento(elemento);
        setEdad(edad);
    }

    public String getElemento() {
        return elemento;
    }

    public void setElemento(String elemento) {
        if ("Fuego".equals(elemento) || "Agua".equals(elemento) || "Madera".equals(elemento)
                || "Metal".equals(elemento) || "Tierra".equals(elemento)) {
            this.elemento = elemento;
        } else {
            throw new IllegalArgumentException("Seleccione Fuego, Agua, Madera, Metal o Tierra.");
        }
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        if (edad < 100 || edad > 10000) {
            throw new IllegalArgumentException("La edad de la hierba debe estar entre 100 y 10.000 años.");
        }
        this.edad = edad;
    }

    @Override
    public String getReinoMinimo() {
        if (edad < 1000) {
            return Cultivador.QI;
        } else if (edad < 3000) {
            return Cultivador.FUNDACION;
        } else if (edad < 6000) {
            return Cultivador.NUCLEO;
        } else {
            return Cultivador.ALMA;
        }
    }

    @Override
    public double calcularPrecioFinal() {
        return getPrecioBase() * (edad / 100.0);
    }

    @Override
    public double getQiOtorgado() {
        return getPureza() * (edad / 100.0);
    }

    @Override
    public int getLimitePendiente() {
        return 50;
    }
}

