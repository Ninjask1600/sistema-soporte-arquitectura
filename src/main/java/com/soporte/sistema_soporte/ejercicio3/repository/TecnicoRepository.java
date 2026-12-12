package com.soporte.sistema_soporte.ejercicio3.repository;

import com.soporte.sistema_soporte.ejercicio3.entity.Tecnico;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TecnicoRepository extends JpaRepository<Tecnico, Long> {
    // Query Method 4
    List<Tecnico> findByActivoTrue();
    // Query Method 5
    List<Tecnico> findByActivoTrueAndEspecialidadIn(List<Tecnico.Especialidad> especialidades);
}