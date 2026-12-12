package com.soporte.ejercicio1.servicio;

import com.soporte.ejercicio1.dominio.PrioridadSolicitud;
import com.soporte.ejercicio1.dominio.TipoServicio;

public class ValidadorSolicitud {

    public static final int CANTIDAD_MINIMA = 1;
    public static final int CANTIDAD_MAXIMA = 10;

    public void validarDatosCalculo(TipoServicio tipoServicio, int cantidadEquipos, PrioridadSolicitud prioridad) {
        if (tipoServicio == null) {
            throw new IllegalArgumentException("El tipo de servicio es obligatorio y debe ser válido.");
        }
        if (prioridad == null) {
            throw new IllegalArgumentException("La prioridad de atención es obligatoria.");
        }
        if (cantidadEquipos < CANTIDAD_MINIMA || cantidadEquipos > CANTIDAD_MAXIMA) {
            throw new IllegalArgumentException(
                String.format("La cantidad de equipos debe estar entre %d y %d.", CANTIDAD_MINIMA, CANTIDAD_MAXIMA)
            );
        }
    }
}