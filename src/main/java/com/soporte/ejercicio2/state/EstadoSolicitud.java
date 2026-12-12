package com.soporte.ejercicio2.state;

import com.soporte.ejercicio2.dominio.SolicitudAtencion;

public interface EstadoSolicitud {
    String getNombre();

    default void asignar(SolicitudAtencion ctx, String tecnico) {
        throw new IllegalStateException("No se puede asignar técnico desde el estado " + getNombre());
    }

    default void iniciarAtencion(SolicitudAtencion ctx) {
        throw new IllegalStateException("No se puede iniciar atención desde el estado " + getNombre());
    }

    default void ponerEnEspera(SolicitudAtencion ctx, String motivo) {
        throw new IllegalStateException("No se puede poner en espera desde el estado " + getNombre());
    }

    default void reanudarAtencion(SolicitudAtencion ctx, String observacion) {
        throw new IllegalStateException("No se puede reanudar atención desde el estado " + getNombre());
    }

    default void resolver(SolicitudAtencion ctx, String diagnostico) {
        throw new IllegalStateException("No se puede resolver desde el estado " + getNombre());
    }

    default void cancelar(SolicitudAtencion ctx, String motivo) {
        throw new IllegalStateException("No se puede cancelar desde el estado " + getNombre());
    }
}