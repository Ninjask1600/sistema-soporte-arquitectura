package com.soporte.sistema_soporte.ejercicio3.repository;

import com.soporte.sistema_soporte.ejercicio3.entity.HistorialEstado;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HistorialEstadoRepository extends JpaRepository<HistorialEstado, Long> {
    // Query Method 11
    List<HistorialEstado> findBySolicitudIdOrderByFechaCambioAsc(Long solicitudId);
}