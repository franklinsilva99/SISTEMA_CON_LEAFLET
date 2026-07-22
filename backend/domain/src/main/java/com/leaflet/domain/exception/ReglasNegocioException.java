package com.leaflet.domain.exception;

/**
 * Excepción de dominio para reglas de negocio violadas.
 */
public class ReglasNegocioException extends RuntimeException {

    public ReglasNegocioException(String message) {
        super(message);
    }

    public ReglasNegocioException(String message, Throwable cause) {
        super(message, cause);
    }
}