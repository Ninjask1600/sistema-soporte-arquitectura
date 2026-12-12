package com.soporte.sistema_soporte.ejercicio4.dto;

import com.soporte.sistema_soporte.ejercicio3.entity.Solicitud;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SolicitudResponseDTO(
    Long id,
    String codigo,
    Long clienteId,
    String clienteNombre,
    Long tecnicoId,
    String tecnicoNombre,
    String tipo,
    Integer equipos,
    String prioridad,
    BigDecimal costoTotal,
    String estado,
    String diagnostico,
    LocalDateTime fechaRegistro,
    Long version
) {
    public static SolicitudResponseDTO fromEntity(Solicitud s) {
        return new SolicitudResponseDTO(
            s.getId(),
            s.getCodigo(),
            s.getCliente().getId(),
            s.getCliente().getNombre(),
            s.getTecnico() != null ? s.getTecnico().getId() : null,
            s.getTecnico() != null ? s.getTecnico().getNombre() : null,
            s.getTipo().name(),
            s.getEquipos(),
            s.getPrioridad().name(),
            s.getCostoTotal(),
            s.getEstado(),
            s.getDiagnostico(),
            s.getFechaRegistro(),
            s.getVersion()
        );
    }
}