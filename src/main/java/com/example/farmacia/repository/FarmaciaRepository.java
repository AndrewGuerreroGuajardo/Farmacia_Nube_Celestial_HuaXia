package com.example.farmacia.repository;

import com.example.farmacia.dao.CultivadorDao;
import com.example.farmacia.dao.CultivadorMysqlDao;
import com.example.farmacia.dao.EncargoDao;
import com.example.farmacia.dao.EncargoMysqlDao;
import com.example.farmacia.dao.ProductoDao;
import com.example.farmacia.dao.ProductoMysqlDao;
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

public class FarmaciaRepository {
    private static final int MAX_ENCARGOS_POR_CULTIVADOR = 5;

    private final ProductoDao productoDao = new ProductoMysqlDao();
    private final CultivadorDao cultivadorDao = new CultivadorMysqlDao();
    private final EncargoDao encargoDao = new EncargoMysqlDao();

    private List<Producto> productos = new ArrayList<>();
    private List<Cultivador> cultivadores = new ArrayList<>();
    private List<Encargo> encargos = new ArrayList<>();
    private boolean datosCargados;

    public void cargar() {
        datosCargados = false;
        List<Producto> productosActuales = productoDao.listarProductos();
        List<Cultivador> cultivadoresActuales = cultivadorDao.listarCultivadores();
        List<Encargo> encargosActuales = encargoDao.listarEncargos();

        productos = productosActuales;
        cultivadores = cultivadoresActuales;
        encargos = encargosActuales;
        datosCargados = true;
    }

    private void cargarSiHaceFalta() {
        if (!datosCargados) {
            cargar();
        }
    }

    public void registrarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("Ingrese un producto.");
        }
        productoDao.insertar(producto);
        datosCargados = false;
    }

    public void registrarCultivador(Cultivador cultivador) {
        if (cultivador == null) {
            throw new IllegalArgumentException("Ingrese un cultivador.");
        }
        cultivadorDao.insertar(cultivador);
        datosCargados = false;
    }

    public void editarProducto(Producto datos) {
        editarProducto(datos, null);
    }

    public void editarProducto(Producto datos, Integer stockOriginal) {
        if (datos == null) {
            throw new IllegalArgumentException("Seleccione un producto para editar.");
        }
        Producto actual = buscarProducto(datos.getCodigo());
        if (actual == null || !mismoTipo(actual, datos)) {
            throw new IllegalArgumentException("Elija un producto registrado y mantenga su tipo.");
        }
        datosCargados = false;
        if (stockOriginal != null && stockOriginal != actual.getStock()) {
            throw new IllegalStateException("El stock cambió. Cierre el formulario y vuelva a abrir el producto para ver las unidades actuales.");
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

        productoDao.editar(datos, actual.getStock());
    }

    public void editarCultivador(Cultivador datos) {
        if (datos == null) {
            throw new IllegalArgumentException("Seleccione un cultivador para editar.");
        }
        cultivadorDao.editar(datos);
        datosCargados = false;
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
        datosCargados = false;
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
        datosCargados = false;
    }

    public Encargo registrarEncargo(String codigo, String codigoProducto, String jade) {
        return registrarEncargo(codigo, codigoProducto, jade, 1);
    }

    public Encargo registrarEncargo(String codigo, String codigoProducto, String jade, int cantidad) {
        return registrarEncargo(codigo, codigoProducto, jade, cantidad, null);
    }

    public Encargo registrarEncargo(String codigo, String codigoProducto, String jade, int cantidad, Double precioConfirmado) {
        Encargo nuevo = prepararEncargo(codigo, codigoProducto, jade, cantidad, null);
        double precio = precioConfirmado == null ? nuevo.getPrecioUnitario() : precioConfirmado;
        Encargo guardado = encargoDao.insertar(nuevo, precio);
        datosCargados = false;
        return guardado;
    }

    public void editarEncargo(String codigo, String codigoProducto, String jade, int cantidad) {
        editarEncargo(codigo, codigoProducto, jade, cantidad, null);
    }

    public void editarEncargo(String codigo, String codigoProducto, String jade, int cantidad, Double precioConfirmado) {
        Encargo actual = buscarEncargo(codigo);
        if (actual == null) {
            throw new IllegalArgumentException("Ingrese el código de un encargo existente.");
        }
        if (!actual.estaPendiente()) {
            throw new IllegalStateException("Solo se puede editar un encargo pendiente.");
        }
        Encargo datos = prepararEncargo(codigo, codigoProducto, jade, cantidad, actual);
        encargoDao.editar(datos, precioConfirmado);
        datosCargados = false;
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
        validarLimitesDeEncargos(cultivador, producto, actual);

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

    private void validarLimitesDeEncargos(Cultivador cultivador, Producto producto, Encargo actual) {
        int pendientesDelCultivador = 0;
        int pendientesDelTipo = 0;
        for (Encargo encargo : encargoDao.listarEncargos()) {
            if (!encargo.estaPendiente() || esElMismoEncargo(encargo, actual)) {
                continue;
            }
            if (encargo.getCultivador().getJadeTransmision().equals(cultivador.getJadeTransmision())) {
                pendientesDelCultivador++;
            }
            if (mismoTipo(encargo.getProducto(), producto)) {
                pendientesDelTipo++;
            }
        }

        if (pendientesDelCultivador >= MAX_ENCARGOS_POR_CULTIVADOR) {
            throw new IllegalStateException("El cultivador ya tiene 5 encargos pendientes.");
        }

        int limite = producto.getLimitePendiente();
        if (pendientesDelTipo >= limite) {
            throw new IllegalStateException("Este tipo de producto ya tiene " + limite + " encargos pendientes.");
        }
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

    public void avanzarEstado(String codigo) {
        String clave = Validaciones.texto(codigo, "el código de encargo");
        encargoDao.avanzarEstado(clave);
        datosCargados = false;
    }

    public void cancelarEncargo(String codigo) {
        String clave = Validaciones.texto(codigo, "el código de encargo");
        encargoDao.eliminar(clave);
        datosCargados = false;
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
        if (filtro == null || filtro.isBlank()) {
            return listarEncargos();
        }
        return encargoDao.buscarEncargos(filtro);
    }

    public List<Producto> listarProductos() {
        cargarSiHaceFalta();
        return new ArrayList<>(productos);
    }

    public List<Producto> getProductos() {
        return listarProductos();
    }

    public List<Cultivador> listarCultivadores() {
        cargarSiHaceFalta();
        return new ArrayList<>(cultivadores);
    }

    public List<Cultivador> getCultivadores() {
        return listarCultivadores();
    }

    public List<Encargo> listarEncargos() {
        cargarSiHaceFalta();
        return new ArrayList<>(encargos);
    }

    public List<Encargo> getEncargos() {
        return listarEncargos();
    }
}
