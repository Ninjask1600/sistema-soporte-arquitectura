package com.soporte.sistema_soporte.ejercicio3.dto;

public class ConflictoNegocioException extends RuntimeException {
    public ConflictoNegocioException(String message) {
        super(message);
    }
}