package com.example.farmacia.model;

import java.time.LocalDate;

public class PildoraElixir extends Producto implements UsoInterno {
    private final int grado;
    private String reinoMinimo;

    public PildoraElixir(String codigo, String nombre, double pureza, double precioBase,
                         int stock, LocalDate caducidad, int grado, String reinoMinimo) {
        this(codigo, nombre, pureza, precioBase, stock, caducidad, grado, reinoMinimo, false);
    }

    public PildoraElixir(String codigo, String nombre, double pureza, double precioBase,
                         int stock, LocalDate caducidad, int grado, String reinoMinimo, boolean yaRegistrado) {
        super(codigo, nombre, pureza, precioBase, stock, caducidad, yaRegistrado);
        if (grado < 1 || grado > 9) {
            throw new IllegalArgumentException("El grado de la píldora debe estar entre 1 y 9.");
        }

        Validaciones.codigo(codigo, "DAN" + grado + "-");
        this.grado = grado;
        setReinoMinimo(reinoMinimo);
    }

    public int getGrado() {
        return grado;
    }

    @Override
    public String getReinoMinimo() {
        return reinoMinimo;
    }

    public void setReinoMinimo(String reinoMinimo) {
        Cultivador.nivelReino(reinoMinimo);
        this.reinoMinimo = reinoMinimo;
    }

    @Override
    public double calcularPrecioFinal() {
        double precio = getPrecioBase() * grado;
        if (Cultivador.NUCLEO.equals(reinoMinimo) || Cultivador.ALMA.equals(reinoMinimo)) {
            precio = precio + precio * 0.30;
        }
        return precio;
    }

    @Override
    public double getQiOtorgado() {
        return getPureza() * grado;
    }

    @Override
    public int getLimitePendiente() {
        return 30;
    }
}
