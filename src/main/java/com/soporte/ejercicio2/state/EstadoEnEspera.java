package com.soporte.ejercicio2.state;

import com.soporte.ejercicio2.dominio.SolicitudAtencion;

public class EstadoEnEspera implements EstadoSolicitud {

    @Override
    public String getNombre() {
        return "EN_ESPERA";
    }

    @Override
    public void reanudarAtencion(SolicitudAtencion ctx, String observacion) {
        if (observacion == null || observacion.isBlank()) {
            throw new IllegalArgumentException("Debe registrar una observación de reanudación.");
        }
        ctx.cambiarEstado(new EstadoEnAtencion(), "Atención reanudada: " + observacion);
    }
}