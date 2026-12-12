package com.soporte.ejercicio2.state;

public class EstadoCancelada implements EstadoSolicitud {
    @Override
    public String getNombre() {
        return "CANCELADA";
    }
}