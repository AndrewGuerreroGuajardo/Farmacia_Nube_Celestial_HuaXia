package com.example.farmacia.repository;

import com.example.farmacia.dao.CultivadorDao;
import com.example.farmacia.dao.CultivadorMemoriaDao;
import com.example.farmacia.dao.EncargoDao;
import com.example.farmacia.dao.EncargoMemoriaDao;
import com.example.farmacia.dao.ProductoDao;
import com.example.farmacia.dao.ProductoMemoriaDao;
import com.example.farmacia.model.Cultivador;
import com.example.farmacia.model.Encargo;
import com.example.farmacia.model.HierbaEspiritual;
import com.example.farmacia.model.PildoraElixir;
import com.example.farmacia.model.Producto;
import com.example.farmacia.model.TesoroUsoExterno;
import com.example.farmacia.model.Validaciones;

import java.time.LocalDate;
import java.util.List;

public class FarmaciaRepository {
    private static final int MAX_ENCARGOS_POR_CULTIVADOR = 5;

    private final ProductoDao productoDao = new ProductoMemoriaDao();
    private final CultivadorDao cultivadorDao = new CultivadorMemoriaDao();
    private final EncargoDao encargoDao = new EncargoMemoriaDao();


    public void registrarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("Ingrese un producto.");
        }
        productoDao.insertar(producto);
    }

    public void registrarCultivador(Cultivador cultivador) {
        if (cultivador == null) {
            throw new IllegalArgumentException("Ingrese un cultivador.");
        }
        cultivadorDao.insertar(cultivador);
    }

    public void editarProducto(Producto datos) {
        if (datos == null) {
            throw new IllegalArgumentException("Seleccione un producto para editar.");
        }
        Producto actual = buscarProducto(datos.getCodigo());
        if (actual == null || !mismoTipo(actual, datos)) {
            throw new IllegalArgumentException("Elija un producto registrado y mantenga su tipo.");
        }
        int reservadas = 0;
        for (Encargo encargo : encargoDao.listarEncargos()) {
            if (encargo.estaPendiente() && encargo.getProducto().getCodigo().equals(datos.getCodigo())) {
                reservadas += encargo.getCantidad();
            }
        }
        if (datos.getStock() + reservadas > 999) {
            throw new IllegalArgumentException("El stock disponible no puede superar " + (999 - reservadas)
                    + ". Hay " + reservadas + " unidades reservadas.");
        }

        productoDao.editar(datos);
    }

    public void editarCultivador(Cultivador datos) {
        if (datos == null) {
            throw new IllegalArgumentException("Seleccione un cultivador para editar.");
        }
        cultivadorDao.editar(datos);
    }

    public void eliminarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("Seleccione un producto para eliminar.");
        }
        String codigo = producto.getCodigo();
        for (Encargo encargo : encargoDao.listarEncargos()) {
            if (encargo.getProducto().getCodigo().equals(codigo)) {
                throw new IllegalStateException("El producto figura en el historial de encargos. No se puede eliminar.");
            }
        }
        productoDao.eliminar(codigo);
    }

    public void eliminarCultivador(Cultivador cultivador) {
        if (cultivador == null) {
            throw new IllegalArgumentException("Seleccione un cultivador para eliminar.");
        }
        String jade = cultivador.getJadeTransmision();
        for (Encargo encargo : encargoDao.listarEncargos()) {
            if (encargo.getCultivador().getJadeTransmision().equals(jade)) {
                throw new IllegalStateException("El cultivador figura en el historial de encargos. No se puede eliminar.");
            }
        }
        cultivadorDao.eliminar(jade);
    }

    public Encargo registrarEncargo(String codigo, String codigoProducto, String jade) {
        return registrarEncargo(codigo, codigoProducto, jade, 1);
    }

    public Encargo registrarEncargo(String codigo, String codigoProducto, String jade, int cantidad) {
        Encargo nuevo = prepararEncargo(codigo, codigoProducto, jade, cantidad, null);
        encargoDao.insertar(nuevo);
        return nuevo;
    }

    public void editarEncargo(String codigo, String codigoProducto, String jade, int cantidad) {
        Encargo actual = buscarEncargo(codigo);
        if (actual == null) {
            throw new IllegalArgumentException("Ingrese el código de un encargo existente.");
        }
        if (!actual.estaPendiente()) {
            throw new IllegalStateException("Solo se puede editar un encargo pendiente.");
        }
        Encargo datos = prepararEncargo(codigo, codigoProducto, jade, cantidad, actual);
        encargoDao.editar(datos);
    }

    private Encargo prepararEncargo(String codigo, String codigoProducto, String jade,
                                    int cantidad, Encargo actual) {
        Producto producto = buscarProducto(codigoProducto);
        Cultivador cultivador = buscarCultivador(jade);
        if (producto == null) {
            throw new IllegalArgumentException("Seleccione un producto registrado.");
        }
        if (cultivador == null) {
            throw new IllegalArgumentException("Seleccione o registre un cultivador.");
        }

        Encargo nuevo = new Encargo(codigo, producto, cultivador, cantidad);
        if (actual == null && encargoDao.buscar(nuevo.getCodigo()) != null) {
            throw new IllegalStateException("Ya se usó ese código de encargo. Ingrese otro.");
        }
        if (!producto.getFechaCaducidad().isAfter(LocalDate.now())) {
            throw new IllegalStateException("El producto ha caducado. Elija otro producto.");
        }
        if (contarPendientes(cultivador, actual) >= MAX_ENCARGOS_POR_CULTIVADOR) {
            throw new IllegalStateException("El cultivador ya tiene 5 encargos pendientes.");
        }

        int limite = producto.getLimitePendiente();
        if (contarEncargosPendientesDelTipo(producto, actual) >= limite) {
            throw new IllegalStateException("Este tipo de producto ya tiene " + limite + " encargos pendientes.");
        }

        int stock = stockDisponible(producto, actual);
        if (cantidad > stock) {
            throw new IllegalStateException("Stock insuficiente. Puede reservar hasta " + stock + " unidades.");
        }
        return nuevo;
    }

    public int stockDisponible(Producto producto, Encargo actual) {
        int stock = producto.getStock();
        if (actual != null && actual.estaPendiente()
                && actual.getProducto().getCodigo().equals(producto.getCodigo())) {
            stock += actual.getCantidad();
        }
        return stock;
    }

    private boolean esElMismoEncargo(Encargo encargo, Encargo actual) {
        return actual != null && encargo.getCodigo().equals(actual.getCodigo());
    }

    private int contarPendientes(Cultivador cultivador, Encargo actual) {
        int total = 0;
        for (Encargo encargo : encargoDao.listarEncargos()) {
            String jade = encargo.getCultivador().getJadeTransmision();
            if (!esElMismoEncargo(encargo, actual) && encargo.estaPendiente()
                    && jade.equals(cultivador.getJadeTransmision())) {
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

    private int contarEncargosPendientesDelTipo(Producto producto, Encargo actual) {
        int total = 0;
        for (Encargo encargo : encargoDao.listarEncargos()) {
            Producto otro = encargo.getProducto();
            if (!esElMismoEncargo(encargo, actual) && encargo.estaPendiente() && mismoTipo(otro, producto)) {
                total++;
            }
        }
        return total;
    }

    public void avanzarEstado(String codigo) {
        String clave = Validaciones.texto(codigo, "el código de encargo");
        encargoDao.avanzarEstado(clave);
    }

    public void cancelarEncargo(String codigo) {
        String clave = Validaciones.texto(codigo, "el código de encargo");
        encargoDao.eliminar(clave);
    }

    public Producto buscarProducto(String codigo) {
        String clave = Validaciones.texto(codigo, "el código de producto");
        return productoDao.buscar(clave);
    }

    public Cultivador buscarCultivador(String jade) {
        String clave = Validaciones.texto(jade, "el jade de transmisión");
        return cultivadorDao.buscar(clave);
    }

    public Encargo buscarEncargo(String codigo) {
        String clave = Validaciones.texto(codigo, "el código de encargo");
        return encargoDao.buscar(clave);
    }

    public List<Encargo> buscarEncargos(String filtro) {
        return encargoDao.buscarEncargos(filtro);
    }


    public List<Producto> getProductos() {
        return productoDao.listarProductos();
    }

    public List<Cultivador> getCultivadores() {
        return cultivadorDao.listarCultivadores();
    }

    public List<Encargo> getEncargos() {
        return encargoDao.listarEncargos();
    }
}
