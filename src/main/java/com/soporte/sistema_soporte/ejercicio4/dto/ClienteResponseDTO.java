package com.soporte.sistema_soporte.ejercicio4.dto;

import com.soporte.sistema_soporte.ejercicio3.entity.Cliente;

public record ClienteResponseDTO(
    Long id,
    String nombre,
    String documento,
    String correo,
    String tipo
) {
    public static ClienteResponseDTO fromEntity(Cliente c) {
        return new ClienteResponseDTO(c.getId(), c.getNombre(), c.getDocumento(), c.getCorreo(), c.getTipo().name());
    }
}