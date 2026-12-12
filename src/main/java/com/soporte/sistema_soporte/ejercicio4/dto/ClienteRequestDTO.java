package com.soporte.sistema_soporte.ejercicio4.dto;

import com.soporte.sistema_soporte.ejercicio3.entity.Cliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ClienteRequestDTO(
    @NotBlank(message = "El nombre es obligatorio") String nombre,
    @NotBlank(message = "El documento es obligatorio") String documento,
    @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo inválido") String correo,
    @NotNull(message = "El tipo de cliente es obligatorio") Cliente.TipoCliente tipo
) {}