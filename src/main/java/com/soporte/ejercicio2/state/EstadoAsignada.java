package com.soporte.ejercicio2.state;

import com.soporte.ejercicio2.dominio.SolicitudAtencion;

public class EstadoAsignada implements EstadoSolicitud {

    @Override
    public String getNombre() {
        return "ASIGNADA";
    }

    @Override
    public void iniciarAtencion(SolicitudAtencion ctx) {
        if (ctx.getTecnicoAsignado() == null || ctx.getTecnicoAsignado().isBlank()) {
            throw new IllegalStateException("No se puede iniciar atención sin un técnico asignado.");
        }
        ctx.cambiarEstado(new EstadoEnAtencion(), "Atención iniciada por " + ctx.getTecnicoAsignado());
    }

    @Override
    public void cancelar(SolicitudAtencion ctx, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo de cancelación es obligatorio.");
        }
        ctx.cambiarEstado(new EstadoCancelada(), "Cancelada: " + motivo);
    }
}