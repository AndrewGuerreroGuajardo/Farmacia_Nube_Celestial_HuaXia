package com.example.farmacia.dao;

import com.example.farmacia.model.Producto;
import java.util.List;

public interface ProductoDao {
    List<Producto> listarProductos();
    Producto buscar(String codigo);
    void insertar(Producto producto);
    void eliminar(String codigo);
    void editar(Producto producto);
}
