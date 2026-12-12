package com.soporte.ejercicio2.state;

import com.soporte.ejercicio2.dominio.SolicitudAtencion;

public class EstadoEnAtencion implements EstadoSolicitud {

    @Override
    public String getNombre() {
        return "EN_ATENCION";
    }

    @Override
    public void resolver(SolicitudAtencion ctx, String diagnostico) {
        if (diagnostico == null || diagnostico.isBlank()) {
            throw new IllegalArgumentException("El diagnóstico es obligatorio para resolver la solicitud.");
        }
        ctx.setDiagnosticoFinal(diagnostico);
        ctx.cambiarEstado(new EstadoResuelta(), "Resuelta. Diagnóstico: " + diagnostico);
    }

    @Override
    public void ponerEnEspera(SolicitudAtencion ctx, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo es obligatorio para poner en espera.");
        }
        ctx.cambiarEstado(new EstadoEnEspera(), "En espera: " + motivo);
    }
}