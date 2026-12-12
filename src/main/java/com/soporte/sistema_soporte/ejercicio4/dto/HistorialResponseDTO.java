package com.soporte.sistema_soporte.ejercicio4.dto;

import com.soporte.sistema_soporte.ejercicio3.entity.HistorialEstado;
import java.time.LocalDateTime;

public record HistorialResponseDTO(
    Long id,
    String estadoAnterior,
    String estadoNuevo,
    String detalle,
    LocalDateTime fechaCambio
) {
    public static HistorialResponseDTO fromEntity(HistorialEstado h) {
        return new HistorialResponseDTO(
            h.getId(), h.getEstadoAnterior(), h.getEstadoNuevo(), h.getDetalle(), h.getFechaCambio()
        );
    }
}