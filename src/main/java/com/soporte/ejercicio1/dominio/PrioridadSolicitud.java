package com.soporte.ejercicio1.dominio;

import java.math.BigDecimal;

public enum PrioridadSolicitud {
    NORMAL(BigDecimal.ZERO),
    URGENTE(new BigDecimal("30.00")),
    CRITICA(new BigDecimal("70.00"));

    private final BigDecimal recargo;

    PrioridadSolicitud(BigDecimal recargo) {
        this.recargo = recargo;
    }

    public BigDecimal getRecargo() {
        return recargo;
    }
}