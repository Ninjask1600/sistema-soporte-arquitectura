package com.soporte.sistema_soporte.ejercicio3.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TransicionForm {

    @NotBlank(message = "El estado destino es obligatorio")
    private String estadoDestino;

    @NotNull(message = "La versión es obligatoria para control de concurrencia")
    private Long version;

    private Long tecnicoId;
    private String detalle;

    public String getEstadoDestino() { return estadoDestino; }
    public void setEstadoDestino(String estadoDestino) { this.estadoDestino = estadoDestino; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
    public Long getTecnicoId() { return tecnicoId; }
    public void setTecnicoId(Long tecnicoId) { this.tecnicoId = tecnicoId; }
    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
}