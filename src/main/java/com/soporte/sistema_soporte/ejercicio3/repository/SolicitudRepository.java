package com.soporte.sistema_soporte.ejercicio3.repository;

import com.soporte.ejercicio1.dominio.PrioridadSolicitud;
import com.soporte.sistema_soporte.ejercicio3.entity.Solicitud;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {

    // Query Method 6: validar si cliente tiene solicitudes antes de eliminar
    boolean existsByClienteId(Long clienteId);

    // Query Method 7: validar si técnico tiene solicitudes antes de eliminar
    boolean existsByTecnicoId(Long tecnicoId);

    // Query Method 8: conteo por estado para dashboard
    long countByEstado(String estado);

    // Query Method 9: urgentes/críticas abiertas (no terminales) para dashboard
    long countByPrioridadInAndEstadoNotIn(List<PrioridadSolicitud> prioridades, List<String> estadosTerminales);

    // Query Method 10: carga por técnico y estados activos
    long countByTecnicoIdAndEstadoIn(Long tecnicoId, List<String> estadosActivos);

    @Query("SELECT COALESCE(SUM(s.costoTotal), 0) FROM Solicitud s WHERE s.estado = 'RESUELTA'")
    BigDecimal sumarIngresosResueltas();

    @Query("""
        SELECT s FROM Solicitud s
        WHERE (:estado IS NULL OR :estado = '' OR s.estado = :estado)
          AND (:prioridad IS NULL OR s.prioridad = :prioridad)
          AND (:tecnicoId IS NULL OR s.tecnico.id = :tecnicoId)
          AND (:clienteId IS NULL OR s.cliente.id = :clienteId)
          AND (:fechaInicio IS NULL OR s.fechaRegistro >= :fechaInicio)
          AND (:fechaFin IS NULL OR s.fechaRegistro <= :fechaFin)
        ORDER BY s.fechaRegistro DESC
    """)
    Page<Solicitud> buscarConFiltros(
        @Param("estado") String estado,
        @Param("prioridad") PrioridadSolicitud prioridad,
        @Param("tecnicoId") Long tecnicoId,
        @Param("clienteId") Long clienteId,
        @Param("fechaInicio") LocalDateTime fechaInicio,
        @Param("fechaFin") LocalDateTime fechaFin,
        Pageable pageable
    );
}