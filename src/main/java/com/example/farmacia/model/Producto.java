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
        this(codigo, nombre, pureza, precioBase, stock, fechaCaducidad, false);
    }

    protected Producto(String codigo, String nombre, double pureza, double precioBase,
                       int stock, LocalDate fechaCaducidad, boolean yaRegistrado) {
        this.codigo = Validaciones.texto(codigo, "el código");
        setNombre(nombre);
        setPureza(pureza);
        setPrecioBase(precioBase);
        setStock(stock);
        if (yaRegistrado) {
            this.fechaCaducidad = java.util.Objects.requireNonNull(fechaCaducidad);
        } else {
            setFechaCaducidad(fechaCaducidad);
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validaciones.nombre(nombre, 40);
    }

    public double getPureza() {
        return pureza;
    }

    public void setPureza(double pureza) {
        if (pureza != Math.round(pureza * 100) / 100.0) {
            throw new IllegalArgumentException("La pureza admite hasta dos decimales.");
        }
        if (pureza >= 1 && pureza <= 100) {
            this.pureza = pureza;
        } else {
            throw new IllegalArgumentException("La pureza debe estar entre 1 y 100 %.");
        }
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase != Math.round(precioBase * 100) / 100.0) {
            throw new IllegalArgumentException("El precio base admite hasta dos decimales.");
        }
        if (precioBase > 0 && precioBase <= 500000) {
            this.precioBase = precioBase;
        } else {
            throw new IllegalArgumentException("El precio base debe ser mayor que $0 y como máximo $500.000.");
        }
    }

    public int getStock() {
        return stock;
    }

    public void actualizarDatos(Producto datos) {
        setFechaCaducidad(datos.getFechaCaducidad());
        setNombre(datos.getNombre());
        setPureza(datos.getPureza());
        setPrecioBase(datos.getPrecioBase());
        setStock(datos.getStock());
    }

    private void setStock(int stock) {
        if (stock < 0 || stock > 999) {
            throw new IllegalArgumentException("El stock debe estar entre 0 y 999 unidades.");
        }
        this.stock = stock;
    }

    public LocalDate getFechaCaducidad() {
        return fechaCaducidad;
    }

    public void setFechaCaducidad(LocalDate fechaCaducidad) {
        if (fechaCaducidad == null || !fechaCaducidad.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de caducidad debe ser posterior a hoy.");
        }
        this.fechaCaducidad = fechaCaducidad;
    }

    void reservarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("Ingrese una cantidad mayor que cero.");
        }
        if (cantidad > stock) {
            throw new IllegalStateException("Stock insuficiente. Quedan " + stock + " unidades.");
        }
        setStock(stock - cantidad);
    }

    void devolverStock(int cantidad) {
        if (cantidad <= 0 || cantidad > 999 - stock) {
            throw new IllegalStateException("Revise la cantidad que se devolverá al stock.");
        }
        setStock(stock + cantidad);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }

    public abstract double calcularPrecioFinal();

    public abstract int getLimitePendiente();
}
