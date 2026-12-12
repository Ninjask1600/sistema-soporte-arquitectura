package com.soporte.sistema_soporte.ejercicio4.dto;

import com.soporte.ejercicio1.dominio.PrioridadSolicitud;
import com.soporte.ejercicio1.dominio.TipoServicio;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SolicitudCreateRequestDTO(
    @NotNull(message = "El clienteId es obligatorio") Long clienteId,
    @NotNull(message = "El tipo de servicio es obligatorio") TipoServicio tipo,
    @NotNull(message = "La cantidad de equipos es obligatoria")
    @Min(value = 1, message = "La cantidad mínima de equipos es 1")
    @Max(value = 10, message = "La cantidad máxima de equipos es 10") Integer equipos,
    @NotNull(message = "La prioridad es obligatoria") PrioridadSolicitud prioridad
) {}