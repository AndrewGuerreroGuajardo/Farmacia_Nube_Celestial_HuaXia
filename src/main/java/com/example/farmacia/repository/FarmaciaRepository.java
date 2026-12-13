package com.example.farmacia.repository;

import com.example.farmacia.model.Cultivador;
import com.example.farmacia.model.Encargo;
import com.example.farmacia.model.HierbaEspiritual;
import com.example.farmacia.model.PildoraElixir;
import com.example.farmacia.model.Producto;
import com.example.farmacia.model.TesoroUsoExterno;
import com.example.farmacia.model.Validaciones;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class FarmaciaRepository {
    private static final int MAX_ENCARGOS_POR_CULTIVADOR = 5;

    private final List<Producto> productos = new ArrayList<>();
    private final List<Cultivador> cultivadores = new ArrayList<>();
    private final List<Encargo> encargos = new ArrayList<>();

    public void registrarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("Ingrese un producto.");
        }
        if (buscarProducto(producto.getCodigo()) != null) {
            throw new IllegalStateException("Ya existe un producto con ese código. Ingrese otro.");
        }
        productos.add(producto);
    }

    public void registrarCultivador(Cultivador cultivador) {
        if (cultivador == null) {
            throw new IllegalArgumentException("Ingrese un cultivador.");
        }
        if (buscarCultivador(cultivador.getJadeTransmision()) != null) {
            throw new IllegalStateException("Ese jade ya está registrado. Seleccione al cultivador existente.");
        }
        cultivadores.add(cultivador);
    }


    public Encargo registrarEncargo(String codigo, String codigoProducto, String jade) {
        return registrarEncargo(codigo, codigoProducto, jade, 1);
    }

    public Encargo registrarEncargo(String codigo, String codigoProducto, String jade, int cantidad) {
        Producto producto = buscarProducto(codigoProducto);
        Cultivador cultivador = buscarCultivador(jade);
        if (producto == null) {
            throw new IllegalArgumentException("Seleccione un producto registrado.");
        }
        if (cultivador == null) {
            throw new IllegalArgumentException("Seleccione o registre un cultivador.");
        }

        Encargo nuevo = new Encargo(codigo, producto, cultivador, cantidad);
        if (buscarEncargo(nuevo.getCodigo()) != null) {
            throw new IllegalStateException("Ya se usó ese código de encargo. Ingrese otro.");
        }
        if (!producto.getFechaCaducidad().isAfter(LocalDate.now())) {
            throw new IllegalStateException("El producto ha caducado. Elija otro producto.");
        }
        if (contarPendientes(cultivador) >= MAX_ENCARGOS_POR_CULTIVADOR) {
            throw new IllegalStateException("El cultivador ya tiene 5 encargos pendientes.");
        }

        int limite = producto.getLimitePendiente();
        if (contarEncargosPendientesDelTipo(producto) >= limite) {
            throw new IllegalStateException("Este tipo de producto ya tiene " + limite + " encargos pendientes.");
        }


        nuevo.confirmarReserva();
        encargos.add(nuevo);
        return nuevo;
    }

    private int contarPendientes(Cultivador cultivador) {
        int total = 0;
        for (Encargo encargo : encargos) {
            String jade = encargo.getCultivador().getJadeTransmision();
            if (encargo.estaPendiente() && jade.equals(cultivador.getJadeTransmision())) {
                total++;
            }
        }
        return total;
    }

    private boolean mismoTipo(Producto primero, Producto segundo) {
        if (primero instanceof HierbaEspiritual && segundo instanceof HierbaEspiritual) {
            return true;
        } else if (primero instanceof PildoraElixir && segundo instanceof PildoraElixir) {
            return true;
        } else {
            return primero instanceof TesoroUsoExterno && segundo instanceof TesoroUsoExterno;
        }
    }


    private int contarEncargosPendientesDelTipo(Producto producto) {
        int total = 0;
        for (Encargo encargo : encargos) {
            Producto otro = encargo.getProducto();
            if (encargo.estaPendiente() && mismoTipo(otro, producto)) {
                total++;
            }
        }
        return total;
    }

    public void avanzarEstado(String codigo) {
        exigirEncargo(codigo).avanzarEstado();
    }

    public void cancelarEncargo(String codigo) {
        exigirEncargo(codigo).cancelar();
    }

    private Encargo exigirEncargo(String codigo) {
        Encargo encargo = buscarEncargo(codigo);
        if (encargo == null) {
            throw new IllegalArgumentException("Ingrese el código de un encargo existente.");
        }
        return encargo;
    }

    public Producto buscarProducto(String codigo) {
        String clave = Validaciones.texto(codigo, "el código de producto");
        for (Producto producto : productos) {
            if (producto.getCodigo().equals(clave)) {
                return producto;
            }
        }
        return null;
    }

    public Cultivador buscarCultivador(String jade) {
        String clave = Validaciones.texto(jade, "el jade de transmisión");
        for (Cultivador cultivador : cultivadores) {
            if (cultivador.getJadeTransmision().equals(clave)) {
                return cultivador;
            }
        }
        return null;
    }

    public Encargo buscarEncargo(String codigo) {
        String clave = Validaciones.texto(codigo, "el código de encargo");
        for (Encargo encargo : encargos) {
            if (encargo.getCodigo().equals(clave)) {
                return encargo;
            }
        }
        return null;
    }

    public List<Producto> getProductos() {
        return new ArrayList<>(productos);
    }

    public List<Encargo> buscarEncargos(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return getEncargos();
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

    public List<Cultivador> getCultivadores() {
        return new ArrayList<>(cultivadores);
    }

    // Incluye el historial de cancelados. Para consultar pendientes se usa estaPendiente().
    public List<Encargo> getEncargos() {
        return new ArrayList<>(encargos);
    }
}
