package com.ups.proyecto_seguros.exception;

public class PolizaNoEncontradaException extends RuntimeException {

    public PolizaNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}