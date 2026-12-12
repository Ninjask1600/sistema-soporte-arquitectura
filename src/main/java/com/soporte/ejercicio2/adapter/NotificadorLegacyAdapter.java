package com.soporte.ejercicio2.adapter;

public class NotificadorLegacyAdapter implements NotificadorService {

    private final NotificadorLegacy notificadorLegacy;

    public NotificadorLegacyAdapter(NotificadorLegacy notificadorLegacy) {
        this.notificadorLegacy = notificadorLegacy;
    }

    @Override
    public void notificar(String destinatario, String asunto, String mensaje) {
        String textoFormateado = "[" + asunto + "] " + mensaje;
        notificadorLegacy.enviar(destinatario, textoFormateado);
    }
}