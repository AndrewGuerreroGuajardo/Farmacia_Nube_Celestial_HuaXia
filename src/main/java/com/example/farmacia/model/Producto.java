package com.example.farmacia.model;

import java.time.LocalDate;

public abstract class Producto {

    private final String codigo;
    private String nombre;
    private double pureza;
    private double precioBase;
    private int stock;
    private LocalDate fechaCaducidad;

    public Producto(String codigo, String nombre, double pureza,
                    double precioBase, int stock, LocalDate fechaCaducidad) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.pureza = pureza;
        this.precioBase = precioBase;
        this.stock = stock;
        this.fechaCaducidad = fechaCaducidad;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPureza() {
        return pureza;
    }

    public void setPureza(double pureza) {
        this.pureza = pureza;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public LocalDate getFechaCaducidad() {
        return fechaCaducidad;
    }

    public void setFechaCaducidad(LocalDate fechaCaducidad) {
        this.fechaCaducidad = fechaCaducidad;
    }

    @Override
    public String toString() {
        return "Producto{" +
                "codigo='" + codigo + '\'' +
                ", nombre='" + nombre + '\'' +
                ", pureza=" + pureza +
                ", precioBase=" + precioBase +
                ", stock=" + stock +
                ", fechaCaducidad=" + fechaCaducidad +
                '}';
    }

    public abstract double calcularPrecioFinal();
}