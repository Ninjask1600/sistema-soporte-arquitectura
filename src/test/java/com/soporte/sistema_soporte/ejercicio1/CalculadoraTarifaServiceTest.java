package com.soporte.sistema_soporte.ejercicio1;

import com.soporte.ejercicio1.dominio.DesgloseCosto;
import com.soporte.ejercicio1.dominio.PrioridadSolicitud;
import com.soporte.ejercicio1.dominio.TipoServicio;
import com.soporte.ejercicio1.servicio.CalculadoraTarifaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CalculadoraTarifaServiceTest {

    private CalculadoraTarifaService calculadora;

    @BeforeEach
    void setUp() {
        calculadora = new CalculadoraTarifaService();
    }

    @Test
    @DisplayName("1. Límite inferior: 1 equipo SOFTWARE, NORMAL, no corporativo")
    void testLimiteCantidad1() {
        DesgloseCosto resultado = calculadora.calcular(TipoServicio.SOFTWARE, 1, PrioridadSolicitud.NORMAL, false);
        assertEquals(new BigDecimal("60.00"), resultado.totalFinal());
    }

    @Test
    @DisplayName("2. Límite inicio tramo 10%: 3 equipos SOFTWARE, NORMAL, no corporativo")
    void testLimiteCantidad3() {
        DesgloseCosto resultado = calculadora.calcular(TipoServicio.SOFTWARE, 3, PrioridadSolicitud.NORMAL, false);
        assertEquals(new BigDecimal("18.00"), resultado.descuentoVolumen());
        assertEquals(new BigDecimal("162.00"), resultado.totalFinal());
    }

    @Test
    @DisplayName("3. Límite fin tramo 10%: 5 equipos HARDWARE, URGENTE, no corporativo")
    void testLimiteCantidad5() {
        DesgloseCosto resultado = calculadora.calcular(TipoServicio.HARDWARE, 5, PrioridadSolicitud.URGENTE, false);
        assertEquals(new BigDecimal("50.00"), resultado.descuentoVolumen());
        assertEquals(new BigDecimal("480.00"), resultado.totalFinal());
    }

    @Test
    @DisplayName("4. Límite inicio tramo 15%: 6 equipos HARDWARE, NORMAL, no corporativo")
    void testLimiteCantidad6() {
        DesgloseCosto resultado = calculadora.calcular(TipoServicio.HARDWARE, 6, PrioridadSolicitud.NORMAL, false);
        assertEquals(new BigDecimal("90.00"), resultado.descuentoVolumen());
        assertEquals(new BigDecimal("510.00"), resultado.totalFinal());
    }

    @Test
    @DisplayName("5. Límite superior: 10 equipos SOFTWARE, CRITICA, no corporativo")
    void testLimiteCantidad10() {
        DesgloseCosto resultado = calculadora.calcular(TipoServicio.SOFTWARE, 10, PrioridadSolicitud.CRITICA, false);
        assertEquals(new BigDecimal("580.00"), resultado.totalFinal());
    }

    @Test
    @DisplayName("6. Cantidad inválida 0: debe lanzar IllegalArgumentException")
    void testCantidadCeroInvalida() {
        assertThrows(IllegalArgumentException.class, () ->
                calculadora.calcular(TipoServicio.SOFTWARE, 0, PrioridadSolicitud.NORMAL, false)
        );
    }

    @Test
    @DisplayName("7. Cantidad inválida 11: debe lanzar IllegalArgumentException")
    void testCantidadOnceInvalida() {
        assertThrows(IllegalArgumentException.class, () ->
                calculadora.calcular(TipoServicio.HARDWARE, 11, PrioridadSolicitud.URGENTE, true)
        );
    }

    @Test
    @DisplayName("8. Tipo de servicio inválido (nulo o inexistente): debe lanzar IllegalArgumentException")
    void testTipoServicioInvalido() {
        assertThrows(IllegalArgumentException.class, () ->
                calculadora.calcular(null, 2, PrioridadSolicitud.NORMAL, false)
        );
        assertThrows(IllegalArgumentException.class, () ->
                TipoServicio.valueOf("REDES")
        );
    }

    @Test
    @DisplayName("9. Prioridad nula: debe lanzar IllegalArgumentException")
    void testPrioridadNula() {
        assertThrows(IllegalArgumentException.class, () ->
                calculadora.calcular(TipoServicio.SOFTWARE, 4, null, false)
        );
    }

    @Test
    @DisplayName("10. Combinación corporativa crítica con descuento de volumen y redondeo")
    void testCombinacionCorporativaCritica() {
        DesgloseCosto resultado = calculadora.calcular(TipoServicio.SOFTWARE, 3, PrioridadSolicitud.CRITICA, true);
        
        assertEquals(new BigDecimal("180.00"), resultado.tarifaBaseEquipos());
        assertEquals(new BigDecimal("18.00"), resultado.descuentoVolumen());
        assertEquals(new BigDecimal("8.10"), resultado.descuentoCorporativo());
        assertEquals(new BigDecimal("70.00"), resultado.recargoUrgencia());
        assertEquals(new BigDecimal("223.90"), resultado.totalFinal());
    }
}