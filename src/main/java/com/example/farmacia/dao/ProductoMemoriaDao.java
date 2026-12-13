package com.example.farmacia.dao;

import com.example.farmacia.model.HierbaEspiritual;
import com.example.farmacia.model.PildoraElixir;
import com.example.farmacia.model.Producto;
import com.example.farmacia.model.TesoroUsoExterno;

import java.util.ArrayList;
import java.util.List;

public class ProductoMemoriaDao implements ProductoDao {

    private final List<Producto> productos = new ArrayList<>();

    @Override
    public List<Producto> listarProductos() {
        return new ArrayList<>(productos);
    }

    @Override
    public Producto buscar(String codigo) {
        for (Producto producto : productos) {
            if (producto.getCodigo().equals(codigo)) {
                return producto;
            }
        }
        return null;
    }

    @Override
    public void insertar(Producto producto) {
        if (buscar(producto.getCodigo()) != null) {
            throw new IllegalStateException("Ya existe un producto con ese código. Ingrese otro.");
        }
        productos.add(producto);
    }

    @Override
    public void eliminar(String codigo) {
        Producto producto = buscar(codigo);
        if (producto == null) {
            throw new IllegalArgumentException("Seleccione un producto registrado.");
        }
        productos.remove(producto);
    }

    @Override
    public void editar(Producto datos) {
        Producto actual = buscar(datos.getCodigo());
        if (actual == null) {
            throw new IllegalArgumentException("Seleccione un producto registrado.");
        }

        if (actual instanceof HierbaEspiritual && datos instanceof HierbaEspiritual) {
            HierbaEspiritual hierba = (HierbaEspiritual) actual;
            HierbaEspiritual nueva = (HierbaEspiritual) datos;
            hierba.actualizarDatos(nueva);
            hierba.setElemento(nueva.getElemento());
            hierba.setEdad(nueva.getEdad());
        } else if (actual instanceof PildoraElixir && datos instanceof PildoraElixir) {
            PildoraElixir pildora = (PildoraElixir) actual;
            PildoraElixir nueva = (PildoraElixir) datos;
            pildora.actualizarDatos(nueva);
            pildora.setReinoMinimo(nueva.getReinoMinimo());
        } else if (actual instanceof TesoroUsoExterno && datos instanceof TesoroUsoExterno) {
            TesoroUsoExterno tesoro = (TesoroUsoExterno) actual;
            TesoroUsoExterno nuevo = (TesoroUsoExterno) datos;
            tesoro.actualizarDatos(nuevo);
            tesoro.setTipo(nuevo.getTipo());
            tesoro.setBestiaOrigen(nuevo.getBestiaOrigen());
        } else {
            throw new IllegalArgumentException("Mantenga el tipo de producto registrado.");
        }
    }
}
