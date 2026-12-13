package com.example.farmacia.model;


public class Encargo {
    private static final String ENCARGADO = "Encargado";
    private static final String EN_REFINAMIENTO = "En refinamiento";
    private static final String LISTO_PARA_RETIRO = "Listo para retiro";
    private static final String ENTREGADO = "Entregado";
    private static final String CANCELADO = "Cancelado";

    private final String codigo;
    private Producto producto;
    private Cultivador cultivador;
    private int cantidad;
    private double precioUnitario;
    private String estado;
    private boolean reservado;

    public Encargo(String codigo, Producto producto, Cultivador cultivador, int cantidad) {
        this.codigo = Validaciones.codigo(codigo, "ENC-");
        if (producto == null || cultivador == null) {
            throw new IllegalArgumentException("Seleccione un producto y un cultivador.");
        }
        if (cantidad < 1) {
            throw new IllegalArgumentException("La cantidad del encargo debe ser mayor que cero.");
        }
        this.producto = producto;
        this.cultivador = cultivador;
        this.cantidad = cantidad;

        this.precioUnitario = producto.calcularPrecioFinal();
        this.estado = ENCARGADO;
        this.reservado = false;
    }

    public String getCodigo() {
        return codigo;
    }

    public Producto getProducto() {
        return producto;
    }

    public Cultivador getCultivador() {
        return cultivador;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public String getEstado() {
        return estado;
    }

    public boolean isCancelado() {
        return CANCELADO.equals(estado);
    }

    public double calcularTotal() {
        return precioUnitario * cantidad;
    }

    public boolean estaPendiente() {
        return reservado && !isCancelado() && !ENTREGADO.equals(estado);
    }

    public void confirmarReserva() {
        if (reservado) {
            throw new IllegalStateException("Ya se registró este encargo.");
        }
        producto.reservarStock(cantidad);
        reservado = true;
    }

    // Los datos nuevos ya pasaron las validaciones del repositorio.
    public void actualizarReserva(Encargo datos) {
        if (!estaPendiente() || !codigo.equals(datos.getCodigo())) {
            throw new IllegalStateException("Seleccione el mismo encargo pendiente para editar.");
        }

        if (producto == datos.getProducto()) {
            // Conservamos el precio pactado aunque haya cambiado el catálogo.
            int diferencia = datos.getCantidad() - cantidad;
            if (diferencia > 0) {
                producto.reservarStock(diferencia);
            } else if (diferencia < 0) {
                producto.devolverStock(-diferencia);
            }
        } else {
            // Si el nuevo producto no alcanza, la reserva anterior sigue intacta.
            datos.getProducto().reservarStock(datos.getCantidad());
            producto.devolverStock(cantidad);
            producto = datos.getProducto();
            precioUnitario = datos.getPrecioUnitario();
        }
        cantidad = datos.getCantidad();
        cultivador = datos.getCultivador();
    }

    public boolean tieneRiesgoDesviacionQi() {
        if (producto instanceof UsoInterno) {
            UsoInterno interno = (UsoInterno) producto;
            return interno.tieneRiesgoDesviacionQi(cultivador.getReino());
        }
        return false;
    }

    public void avanzarEstado() {
        if (!estaPendiente()) {
            throw new IllegalStateException("Solo se puede avanzar un encargo pendiente.");
        }

        if (ENCARGADO.equals(estado)) {
            estado = EN_REFINAMIENTO;
        } else if (EN_REFINAMIENTO.equals(estado)) {
            estado = LISTO_PARA_RETIRO;
        } else {
            estado = ENTREGADO;
        }
    }

    public void cancelar() {
        if (!estaPendiente()) {
            throw new IllegalStateException("Solo se puede cancelar un encargo pendiente.");
        }
        producto.devolverStock(cantidad);
        estado = CANCELADO;
    }
}
