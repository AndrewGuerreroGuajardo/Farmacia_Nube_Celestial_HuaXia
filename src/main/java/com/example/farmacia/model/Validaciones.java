package com.example.farmacia.model;


public class Validaciones {

    public static String texto(String valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException("Debe ingresar " + campo + ".");
        }


        valor = valor.replace('\u00A0', ' ');
        valor = valor.replace('\u2007', ' ');
        valor = valor.replace('\u202F', ' ');
        valor = valor.strip();

        if (valor.isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar " + campo + ".");
        }
        return valor;
    }

    public static String nombre(String valor, int maximo) {
        String nombre = texto(valor, "el nombre");
        if (nombre.length() < 3 || nombre.length() > maximo) {
            throw new IllegalArgumentException("El nombre debe tener entre 3 y " + maximo + " caracteres.");
        }
        return nombre;
    }

    public static boolean soloNumeros(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            char letra = texto.charAt(i);
            if (letra < '0' || letra > '9') {
                return false;
            }
        }
        return !texto.isEmpty();
    }

    public static String codigo(String valor, String prefijo) {
        String codigo = texto(valor, "el código");
        String mensaje = "El código debe tener el formato " + prefijo + "0001.";
        if (!codigo.startsWith(prefijo)) {
            throw new IllegalArgumentException(mensaje);
        }

        String numeros = codigo.substring(prefijo.length());
        if (numeros.length() != 4 || !soloNumeros(numeros)) {
            throw new IllegalArgumentException(mensaje);
        }
        return codigo;
    }
}

