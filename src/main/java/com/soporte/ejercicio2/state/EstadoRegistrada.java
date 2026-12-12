package com.soporte.ejercicio2.state;

import com.soporte.ejercicio2.dominio.SolicitudAtencion;

public class EstadoRegistrada implements EstadoSolicitud {

    @Override
    public String getNombre() {
        return "REGISTRADA";
    }

    @Override
    public void asignar(SolicitudAtencion ctx, String tecnico) {
        if (tecnico == null || tecnico.isBlank()) {
            throw new IllegalArgumentException("El técnico es obligatorio para asignar la solicitud.");
        }
        ctx.setTecnicoAsignado(tecnico);
        ctx.cambiarEstado(new EstadoAsignada(), "Técnico asignado: " + tecnico);
    }

    @Override
    public void cancelar(SolicitudAtencion ctx, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo de cancelación es obligatorio.");
        }
        ctx.cambiarEstado(new EstadoCancelada(), "Cancelada: " + motivo);
    }
}