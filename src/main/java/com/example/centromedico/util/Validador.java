package com.example.centromedico.util;

import com.example.centromedico.exception.ValidacionException;

import java.util.List;

public class Validador {

    public static String validarCodigo(String texto) throws ValidacionException {
        String codigo = limpiar(texto);
        if (codigo.isEmpty()) {
            throw new ValidacionException("Código: no puede estar vacío.");
        }
        if (!codigo.matches("[A-Za-z0-9-]{3,20}")) {
            throw new ValidacionException("Código: use de 3 a 20 letras, números o guiones (ej: AT-001).");
        }
        return codigo;
    }

    public static int validarDuracion(String texto) throws ValidacionException {
        int minutos;
        try {
            minutos = Integer.parseInt(limpiar(texto));
        } catch (NumberFormatException e) {
            throw new ValidacionException("Duración: debe ser un número entero.");
        }
        return validarDuracion(minutos);
    }

    public static int validarDuracion(int minutos) throws ValidacionException {
        if (minutos < 1 || minutos > 480) {
            throw new ValidacionException("Duración: debe estar entre 1 y 480 minutos.");
        }
        return minutos;
    }

    public static double validarCosto(String texto) throws ValidacionException {
        double costo;
        try {
            costo = Double.parseDouble(limpiar(texto).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidacionException("Costo base: debe ser un número.");
        }
        return validarCosto(costo);
    }

    public static double validarCosto(double costo) throws ValidacionException {
        if (costo <= 0) {
            throw new ValidacionException("Costo base: debe ser mayor que cero.");
        }
        return costo;
    }

    public static String validarSeleccion(String valor, List<String> opciones, String campo) throws ValidacionException {
        if (valor == null || !opciones.contains(valor)) {
            throw new ValidacionException(campo + ": seleccione una opción de la lista.");
        }
        return valor;
    }

    public static String validarRut(String texto) throws ValidacionException {
        String rut = limpiar(texto);
        if (!rut.matches("\\d{7,8}-[0-9kK]")) {
            throw new ValidacionException("RUT: use el formato 12345678-9.");
        }
        return rut;
    }

    public static String validarTelefono(String texto) throws ValidacionException {
        String telefono = limpiar(texto);
        if (!telefono.isEmpty() && !telefono.matches("(\\+56)?9\\d{8}")) {
            throw new ValidacionException("Teléfono: use el formato +56912345678 o 912345678.");
        }
        return telefono;
    }

    public static String validarNombre(String texto) throws ValidacionException {
        String nombre = limpiar(texto);
        if (nombre.isEmpty()) {
            throw new ValidacionException("Nombre: no puede estar vacío.");
        }
        return nombre;
    }

    private static String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
