package com.soporte.ejercicio1.dominio;

import java.math.BigDecimal;

public record DesgloseCosto(
    BigDecimal tarifaBaseEquipos,
    BigDecimal descuentoVolumen,
    BigDecimal descuentoCorporativo,
    BigDecimal recargoUrgencia,
    BigDecimal totalFinal
) {}