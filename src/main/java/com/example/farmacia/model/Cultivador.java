package com.example.farmacia.model;

public class Cultivador {
    public static final String QI = "Refinamiento de Qi";
    public static final String FUNDACION = "Establecimiento de Fundación";
    public static final String NUCLEO = "Núcleo Dorado";
    public static final String ALMA = "Alma Naciente";

    private String nombreCompleto;
    private String reino;
    private String secta;
    private final String jadeTransmision;

    public Cultivador(String nombreCompleto, String reino, String secta, String jadeTransmision) {
        setNombreCompleto(nombreCompleto);
        setReino(reino);
        setSecta(secta);

        String jade = Validaciones.texto(jadeTransmision, "el jade de transmisión");
        if (jade.length() != 9 || !Validaciones.soloNumeros(jade)) {
            throw new IllegalArgumentException("El jade de transmisión debe tener 9 dígitos.");
        }
        this.jadeTransmision = jade;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = Validaciones.nombre(nombreCompleto, 60);
    }

    public String getReino() {
        return reino;
    }

    public void setReino(String reino) {
        nivelReino(reino);
        this.reino = reino;
    }

    public String getSecta() {
        return secta;
    }

    public void setSecta(String secta) {
        this.secta = Validaciones.texto(secta, "la secta del cultivador");
    }

    public String getJadeTransmision() {
        return jadeTransmision;
    }

    @Override
    public String toString() {
        return nombreCompleto + " - " + jadeTransmision;
    }

    public static int nivelReino(String reino) {
        if (QI.equals(reino)) {
            return 1;
        } else if (FUNDACION.equals(reino)) {
            return 2;
        } else if (NUCLEO.equals(reino)) {
            return 3;
        } else if (ALMA.equals(reino)) {
            return 4;
        }
        throw new IllegalArgumentException("Seleccione uno de los cuatro reinos de cultivo.");
    }
}

