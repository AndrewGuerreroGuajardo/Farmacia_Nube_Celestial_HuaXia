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

    // Datos ficticios para probar las tres tablas al abrir la aplicación.
    public void cargarEjemplos() {
        LocalDate fecha = LocalDate.now().plusYears(1);
        registrarProducto(new HierbaEspiritual("HRB-0001", "Ginseng Celestial",
                90, 2000, 30, fecha, "Madera", 300));
        registrarProducto(new PildoraElixir("DAN3-0001", "Elixir de Jade",
                95, 2000, 20, fecha, 3, Cultivador.NUCLEO));
        registrarProducto(new TesoroUsoExterno("BST-0001", "Aceite de Dragón",
                85, 2000, 10, fecha, "Aceite", "Dragón"));
        registrarCultivador(new Cultivador("Xiao Yan", Cultivador.NUCLEO, "Llama Celestial", "001234567"));
        registrarCultivador(new Cultivador("Han Li", Cultivador.QI, "Valle Amarillo", "002345678"));
        registrarEncargo("ENC-0001", "HRB-0001", "001234567", 2);
    }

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


    public void editarProducto(Producto datos) {
        Producto actual = buscarProducto(datos.getCodigo());
        if (actual == null || !mismoTipo(actual, datos)) {
            throw new IllegalArgumentException("Elija un producto registrado y mantenga su tipo.");
        }
        // Debe quedar espacio para devolver el stock si se cancelan los encargos.
        int reservadas = 0;
        for (Encargo encargo : encargos) {
            if (encargo.estaPendiente() && encargo.getProducto() == actual) {
                reservadas += encargo.getCantidad();
            }
        }
        if (datos.getStock() + reservadas > 999) {
            throw new IllegalArgumentException("El stock disponible no puede superar " + (999 - reservadas)
                    + ". Hay " + reservadas + " unidades reservadas.");
        }

        // Se modifica el mismo objeto al que apuntan los encargos.
        actual.actualizarDatos(datos);
        if (actual instanceof HierbaEspiritual) {
            HierbaEspiritual hierba = (HierbaEspiritual) actual;
            HierbaEspiritual nueva = (HierbaEspiritual) datos;
            hierba.setElemento(nueva.getElemento());
            hierba.setEdad(nueva.getEdad());
        } else if (actual instanceof PildoraElixir) {
            PildoraElixir pildora = (PildoraElixir) actual;
            pildora.setReinoMinimo(((PildoraElixir) datos).getReinoMinimo());
        } else {
            TesoroUsoExterno tesoro = (TesoroUsoExterno) actual;
            TesoroUsoExterno nuevo = (TesoroUsoExterno) datos;
            tesoro.setTipo(nuevo.getTipo());
            tesoro.setBestiaOrigen(nuevo.getBestiaOrigen());
        }
    }

    public void editarCultivador(Cultivador datos) {
        Cultivador actual = buscarCultivador(datos.getJadeTransmision());
        if (actual == null) {
            throw new IllegalArgumentException("Seleccione un cultivador registrado.");
        }
        actual.setNombreCompleto(datos.getNombreCompleto());
        actual.setReino(datos.getReino());
        actual.setSecta(datos.getSecta());
    }

    public void eliminarProducto(Producto producto) {
        for (Encargo encargo : encargos) {
            if (encargo.getProducto() == producto) {
                throw new IllegalStateException("El producto figura en el historial de encargos. No se puede eliminar.");
            }
        }
        productos.remove(producto);
    }

    public void eliminarCultivador(Cultivador cultivador) {
        for (Encargo encargo : encargos) {
            if (encargo.getCultivador() == cultivador) {
                throw new IllegalStateException("El cultivador figura en el historial de encargos. No se puede eliminar.");
            }
        }
        cultivadores.remove(cultivador);
    }

    // Sobrecarga para el caso de una sola unidad.
    public Encargo registrarEncargo(String codigo, String codigoProducto, String jade) {
        return registrarEncargo(codigo, codigoProducto, jade, 1);
    }

    public Encargo registrarEncargo(String codigo, String codigoProducto, String jade, int cantidad) {
        Encargo nuevo = prepararEncargo(codigo, codigoProducto, jade, cantidad, null);
        nuevo.confirmarReserva();
        encargos.add(nuevo);
        return nuevo;
    }

    public void editarEncargo(String codigo, String codigoProducto, String jade, int cantidad) {
        Encargo actual = exigirEncargo(codigo);
        if (!actual.estaPendiente()) {
            throw new IllegalStateException("Solo se puede editar un encargo pendiente.");
        }
        Encargo datos = prepararEncargo(codigo, codigoProducto, jade, cantidad, actual);
        actual.actualizarReserva(datos);
    }

    // Al editar se excluye la reserva actual para no contarla dos veces.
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
        if (actual == null && buscarEncargo(nuevo.getCodigo()) != null) {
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

    // El formulario y la validación deben mostrar el mismo máximo.
    public int stockDisponible(Producto producto, Encargo actual) {
        int stock = producto.getStock();
        if (actual != null && actual.estaPendiente() && actual.getProducto() == producto) {
            stock += actual.getCantidad();
        }
        return stock;
    }

    // R2 cuenta encargos por cultivador, sin importar la cantidad de cada uno.
    private int contarPendientes(Cultivador cultivador, Encargo actual) {
        int total = 0;
        for (Encargo encargo : encargos) {
            String jade = encargo.getCultivador().getJadeTransmision();
            if (encargo != actual && encargo.estaPendiente() && jade.equals(cultivador.getJadeTransmision())) {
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


    // R3 cuenta cada encargo pendiente una vez, aunque incluya varias unidades.
    private int contarEncargosPendientesDelTipo(Producto producto, Encargo actual) {
        int total = 0;
        for (Encargo encargo : encargos) {
            Producto otro = encargo.getProducto();
            if (encargo != actual && encargo.estaPendiente() && mismoTipo(otro, producto)) {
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
