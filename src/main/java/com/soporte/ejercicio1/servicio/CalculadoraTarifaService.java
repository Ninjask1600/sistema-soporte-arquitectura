package com.soporte.ejercicio1.servicio;

import com.soporte.ejercicio1.dominio.DesgloseCosto;
import com.soporte.ejercicio1.dominio.PrioridadSolicitud;
import com.soporte.ejercicio1.dominio.TipoServicio;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculadoraTarifaService {

    private static final BigDecimal PORCENTAJE_VOLUMEN_MEDIO = new BigDecimal("0.10");
    private static final BigDecimal PORCENTAJE_VOLUMEN_ALTO = new BigDecimal("0.15");
    private static final BigDecimal PORCENTAJE_CORPORATIVO = new BigDecimal("0.05");

    private final ValidadorSolicitud validador;

    public CalculadoraTarifaService() {
        this.validador = new ValidadorSolicitud();
    }

    public CalculadoraTarifaService(ValidadorSolicitud validador) {
        this.validador = validador;
    }

    public DesgloseCosto calcular(TipoServicio tipoServicio, int cantidadEquipos,
                                  PrioridadSolicitud prioridad, boolean esCorporativo) {
        validador.validarDatosCalculo(tipoServicio, cantidadEquipos, prioridad);

        BigDecimal tarifaBase = tipoServicio.getTarifaUnitaria()
                .multiply(BigDecimal.valueOf(cantidadEquipos));

        BigDecimal porcentajeVolumen = obtenerPorcentajeVolumen(cantidadEquipos);
        BigDecimal descuentoVolumen = tarifaBase.multiply(porcentajeVolumen);
        BigDecimal subtotalConVolumen = tarifaBase.subtract(descuentoVolumen);

        BigDecimal descuentoCorporativo = esCorporativo
                ? subtotalConVolumen.multiply(PORCENTAJE_CORPORATIVO)
                : BigDecimal.ZERO;
        BigDecimal subtotalConDescuentos = subtotalConVolumen.subtract(descuentoCorporativo);

        BigDecimal recargoUrgencia = prioridad.getRecargo();

        BigDecimal totalFinal = subtotalConDescuentos
                .add(recargoUrgencia)
                .setScale(2, RoundingMode.HALF_UP);

        return new DesgloseCosto(
                tarifaBase.setScale(2, RoundingMode.HALF_UP),
                descuentoVolumen.setScale(2, RoundingMode.HALF_UP),
                descuentoCorporativo.setScale(2, RoundingMode.HALF_UP),
                recargoUrgencia.setScale(2, RoundingMode.HALF_UP),
                totalFinal
        );
    }

    private BigDecimal obtenerPorcentajeVolumen(int cantidadEquipos) {
        if (cantidadEquipos >= 6) {
            return PORCENTAJE_VOLUMEN_ALTO;
        }
        if (cantidadEquipos >= 3) {
            return PORCENTAJE_VOLUMEN_MEDIO;
        }
        return BigDecimal.ZERO;
    }
}