package com.soporte.ejercicio2.state;

public class EstadoResuelta implements EstadoSolicitud {
    @Override
    public String getNombre() {
        return "RESUELTA";
    }
}