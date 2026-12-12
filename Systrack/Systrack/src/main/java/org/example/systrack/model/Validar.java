package org.example.systrack.model;

// metodos de validacion reutilizables
public class Validar {

    private Validar() {
    }

    // texto obligatorio
    public static String texto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    // numero dentro de un rango
    public static int rango(int valor, int min, int max, String campo) {
        if (valor < min || valor > max) {
            throw new ValidacionException("El campo " + campo + " debe estar entre " + min + " y " + max + ".");
        }
        return valor;
    }

    // valor dentro de una lista cerrada
    public static String lista(String valor, String[] opciones, String campo) {
        for (String opcion : opciones) {
            if (opcion.equals(valor)) {
                return valor;
            }
        }
        throw new ValidacionException("El campo " + campo + " debe ser una de estas opciones: "
                + String.join(", ", opciones) + ".");
    }
}
