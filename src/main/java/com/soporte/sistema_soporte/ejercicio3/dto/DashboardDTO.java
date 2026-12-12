package com.soporte.sistema_soporte.ejercicio3.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardDTO(
    long totalSolicitudes,
    Map<String, Long> distribucionPorEstado,
    long urgentesCriticasAbiertas,
    BigDecimal ingresosResueltas,
    List<CargaTecnicoDTO> cargaPorTecnico
) {
    public record CargaTecnicoDTO(
        Long tecnicoId,
        String nombreTecnico,
        String especialidad,
        boolean activo,
        long asignadas,
        long enAtencion,
        long enEspera,
        long totalActivas
    ) {}
}