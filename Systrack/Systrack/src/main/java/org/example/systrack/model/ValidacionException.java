package org.example.systrack.model;

// excepcion para datos invalidos (C7). El mensaje dice que hay que corregir.
public class ValidacionException extends RuntimeException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }

}
