package com.soporte.sistema_soporte.ejercicio3.repository;

import com.soporte.sistema_soporte.ejercicio3.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    // Query Method 1
    boolean existsByDocumento(String documento);
    // Query Method 2
    boolean existsByDocumentoAndIdNot(String documento, Long id);
    // Query Method 3
    Optional<Cliente> findByDocumento(String documento);
}