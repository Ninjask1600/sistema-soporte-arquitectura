package com.soporte.ejercicio2.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AuditoriaObserver implements TransicionObserver {

    private final List<EventoTransicion> registrosAuditoria = new ArrayList<>();

    @Override
    public void alCambiarEstado(EventoTransicion evento) {
        registrosAuditoria.add(evento);
    }

    public List<EventoTransicion> getRegistrosAuditoria() {
        return Collections.unmodifiableList(registrosAuditoria);
    }
}