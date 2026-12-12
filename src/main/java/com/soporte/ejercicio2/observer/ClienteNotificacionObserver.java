package com.soporte.ejercicio2.observer;

import com.soporte.ejercicio2.adapter.NotificadorService;

public class ClienteNotificacionObserver implements TransicionObserver {

    private final NotificadorService notificadorService;

    public ClienteNotificacionObserver(NotificadorService notificadorService) {
        this.notificadorService = notificadorService;
    }

    @Override
    public void alCambiarEstado(EventoTransicion evento) {
        String asunto = "Actualización de Solicitud " + evento.solicitudId();
        String mensaje = String.format(
            "Su solicitud pasó de %s a %s. Detalle: %s (%s)",
            evento.estadoAnterior(),
            evento.estadoNuevo(),
            evento.detalle(),
            evento.fechaCambio()
        );
        notificadorService.notificar(evento.correoCliente(), asunto, mensaje);
    }
}