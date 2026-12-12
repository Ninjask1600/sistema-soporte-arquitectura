package com.soporte.sistema_soporte.ejercicio3.dto;

import com.soporte.ejercicio1.dominio.PrioridadSolicitud;
import com.soporte.ejercicio1.dominio.TipoServicio;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class SolicitudRegistroForm {

    @NotNull(message = "Debe seleccionar un cliente")
    private Long clienteId;

    @NotNull(message = "Debe seleccionar el tipo de servicio")
    private TipoServicio tipo;

    @NotNull(message = "La cantidad de equipos es obligatoria")
    @Min(value = 1, message = "Mínimo 1 equipo")
    @Max(value = 10, message = "Máximo 10 equipos")
    private Integer equipos = 1;

    @NotNull(message = "Debe seleccionar la prioridad")
    private PrioridadSolicitud prioridad = PrioridadSolicitud.NORMAL;

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public TipoServicio getTipo() { return tipo; }
    public void setTipo(TipoServicio tipo) { this.tipo = tipo; }
    public Integer getEquipos() { return equipos; }
    public void setEquipos(Integer equipos) { this.equipos = equipos; }
    public PrioridadSolicitud getPrioridad() { return prioridad; }
    public void setPrioridad(PrioridadSolicitud prioridad) { this.prioridad = prioridad; }
}