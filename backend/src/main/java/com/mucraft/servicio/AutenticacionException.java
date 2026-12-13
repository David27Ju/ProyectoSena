package com.mucraft.servicio;

import org.springframework.http.HttpStatus;

/**
 * Excepción de dominio para errores controlados durante el proceso de autenticación (RF-25).
 */
public class AutenticacionException extends RuntimeException {

    private final HttpStatus status;

    public AutenticacionException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
