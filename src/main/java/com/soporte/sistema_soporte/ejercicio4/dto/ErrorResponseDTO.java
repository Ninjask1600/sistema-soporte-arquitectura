package com.soporte.sistema_soporte.ejercicio4.dto;

import java.time.LocalDateTime;

public record ErrorResponseDTO(
    String codigo,
    String mensaje,
    LocalDateTime fecha
) {
    public static ErrorResponseDTO de(String codigo, String mensaje) {
        return new ErrorResponseDTO(codigo, mensaje, LocalDateTime.now());
    }
}