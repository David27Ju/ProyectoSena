package com.mucraft.servicio;

import org.springframework.http.HttpStatus;

/**
 * Excepción de dominio para validaciones y reglas de negocio (duplicidad, protección de último admin, etc.).
 */
public class NegocioException extends RuntimeException {

    private final HttpStatus status;

    public NegocioException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
