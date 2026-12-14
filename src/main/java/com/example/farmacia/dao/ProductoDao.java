package com.example.farmacia.dao;

import com.example.farmacia.model.Producto;
import java.util.List;

public interface ProductoDao {
    List<Producto> listarProductos();
    Producto buscar(String codigo);
    void insertar(Producto producto);
    void eliminar(String codigo);
    default void editar(Producto producto) {
        Producto actual = buscar(producto.getCodigo());
        if (actual == null) {
            throw new IllegalArgumentException("Seleccione un producto registrado.");
        }
        editar(producto, actual.getStock());
    }
    void editar(Producto producto, int stockOriginal);
}
