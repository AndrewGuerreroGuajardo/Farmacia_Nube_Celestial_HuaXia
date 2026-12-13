package com.example.farmacia.model;


public class Encargo {
    private static final String ENCARGADO = "Encargado";
    private static final String EN_REFINAMIENTO = "En refinamiento";
    private static final String LISTO_PARA_RETIRO = "Listo para retiro";
    private static final String ENTREGADO = "Entregado";

    private final String codigo;
    private final Producto producto;
    private final Cultivador cultivador;
    private final int cantidad;
    private final double precioUnitario;
    private String estado;
    private boolean reservado;
    private boolean cancelado;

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
        this.cancelado = false;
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
        return cancelado;
    }

    public double calcularTotal() {
        return precioUnitario * cantidad;
    }

    public boolean estaPendiente() {
        return reservado && !cancelado && !ENTREGADO.equals(estado);
    }

    public void confirmarReserva() {
        if (reservado) {
            throw new IllegalStateException("Ya se registró este encargo.");
        }
        producto.reservarStock(cantidad);
        reservado = true;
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
        cancelado = true;
    }
}
