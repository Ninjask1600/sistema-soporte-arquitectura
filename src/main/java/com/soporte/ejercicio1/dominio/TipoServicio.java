package com.soporte.ejercicio1.dominio;

import java.math.BigDecimal;

public enum TipoServicio {
    SOFTWARE(new BigDecimal("60.00")),
    HARDWARE(new BigDecimal("100.00"));

    private final BigDecimal tarifaUnitaria;

    TipoServicio(BigDecimal tarifaUnitaria) {
        this.tarifaUnitaria = tarifaUnitaria;
    }

    public BigDecimal getTarifaUnitaria() {
        return tarifaUnitaria;
    }
}