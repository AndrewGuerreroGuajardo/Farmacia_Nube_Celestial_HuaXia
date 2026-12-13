package com.example.farmacia.dao;

import com.example.farmacia.model.Cultivador;
import com.example.farmacia.model.Encargo;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EncargoMemoriaDao implements EncargoDao {

    private final List<Encargo> encargos = new ArrayList<>();

    @Override
    public List<Encargo> listarEncargos() {
        return new ArrayList<>(encargos);
    }


    @Override
    public List<Encargo> buscarEncargos(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return listarEncargos();
        }
        String texto = filtro.strip().toLowerCase(Locale.ROOT);
        List<Encargo> resultados = new ArrayList<>();
        for (Encargo encargo : encargos) {
            Cultivador cliente = encargo.getCultivador();
            if (encargo.getCodigo().toLowerCase(Locale.ROOT).contains(texto)
                    || encargo.getProducto().getCodigo().toLowerCase(Locale.ROOT).contains(texto)
                    || cliente.getNombreCompleto().toLowerCase(Locale.ROOT).contains(texto)
                    || cliente.getJadeTransmision().contains(texto)) {
                resultados.add(encargo);
            }
        }
        return resultados;
    }


    @Override
    public Encargo buscar(String codigo) {
        for (Encargo encargo : encargos) {
            if (encargo.getCodigo().equals(codigo)) {
                return encargo;
            }
        }
        return null;
    }

    @Override
    public void insertar(Encargo encargo) {
        if (buscar(encargo.getCodigo()) != null) {
            throw new IllegalStateException("Ya se usó ese código de encargo. Ingrese otro.");
        }
        // El producto es el mismo que está en el catálogo. Se descuenta una sola vez.
        encargo.confirmarReserva();
        encargos.add(encargo);
    }

    @Override
    public void editar(Encargo datos) {
        Encargo actual = exigirEncargo(datos.getCodigo());
        actual.actualizarReserva(datos);
    }

    @Override
    public void avanzarEstado(String codigo) {
        Encargo actual = exigirEncargo(codigo);
        actual.avanzarEstado();
    }

    @Override
    public void eliminar(String codigo) {
        // El modelo repone las unidades. La ficha queda en el historial.
        Encargo actual = exigirEncargo(codigo);
        actual.cancelar();
    }

    private Encargo exigirEncargo(String codigo) {
        Encargo encargo = buscar(codigo);
        if (encargo == null) {
            throw new IllegalArgumentException("Ingrese el código de un encargo existente.");
        }
        return encargo;
    }
}
