package com.soporte.sistema_soporte.ejercicio2;

import com.soporte.ejercicio1.dominio.PrioridadSolicitud;
import com.soporte.ejercicio1.dominio.TipoServicio;
import com.soporte.ejercicio1.servicio.CalculadoraTarifaService;
import com.soporte.ejercicio2.adapter.NotificadorLegacy;
import com.soporte.ejercicio2.adapter.NotificadorLegacyAdapter;
import com.soporte.ejercicio2.adapter.NotificadorService;
import com.soporte.ejercicio2.dominio.SolicitudAtencion;
import com.soporte.ejercicio2.observer.AuditoriaObserver;
import com.soporte.ejercicio2.observer.ClienteNotificacionObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SolicitudAtencionTest {

    private CalculadoraTarifaService calculadora;
    private AuditoriaObserver auditoriaObserver;
    private List<String> notificacionesEnviadas;
    private SolicitudAtencion solicitud;

    @BeforeEach
    void setUp() {
        calculadora = new CalculadoraTarifaService();
        auditoriaObserver = new AuditoriaObserver();
        notificacionesEnviadas = new ArrayList<>();

        // Adapter envolviendo al legado + espía para verificar envío sin duplicados
        NotificadorService adapterReal = new NotificadorLegacyAdapter(new NotificadorLegacy());
        NotificadorService notificadorConEspia = (dest, asunto, msg) -> {
            adapterReal.notificar(dest, asunto, msg);
            notificacionesEnviadas.add(dest + "|" + asunto);
        };

        solicitud = new SolicitudAtencion(
            "SOL-001",
            "cliente@empresa.com",
            TipoServicio.HARDWARE,
            3,
            PrioridadSolicitud.URGENTE,
            true,
            calculadora
        );

        solicitud.suscribir(new ClienteNotificacionObserver(notificadorConEspia));
        solicitud.suscribir(auditoriaObserver);
        // Suscripción duplicada intencional para validar que no duplique eventos
        solicitud.suscribir(auditoriaObserver);
    }

    @Test
    @DisplayName("1. Flujo completo válido + integración cálculo Ejercicio 1")
    void testFlujoCompletoValido() {
        // 3 * 100 = 300 -> -10% (270) -> -5% (256.50) -> +30 = 286.50
        assertEquals(new BigDecimal("286.50"), solicitud.getDesgloseCosto().totalFinal());
        assertEquals("REGISTRADA", solicitud.getEstadoNombre());

        solicitud.asignar("Carlos Pérez");
        solicitud.iniciarAtencion();
        solicitud.resolver("Cambio de fuente de poder");

        assertEquals("RESUELTA", solicitud.getEstadoNombre());
        assertEquals(3, auditoriaObserver.getRegistrosAuditoria().size());
        assertEquals(3, notificacionesEnviadas.size());
    }

    @Test
    @DisplayName("2. Flujo con espera y reanudación válida")
    void testEsperaYReanudacion() {
        solicitud.asignar("Ana Gómez");
        solicitud.iniciarAtencion();
        solicitud.ponerEnEspera("Esperando repuesto");
        assertEquals("EN_ESPERA", solicitud.getEstadoNombre());

        solicitud.reanudarAtencion("Repuesto recibido, continuando");
        assertEquals("EN_ATENCION", solicitud.getEstadoNombre());
        assertEquals(4, auditoriaObserver.getRegistrosAuditoria().size());
    }

    @Test
    @DisplayName("3. Cancelación válida desde REGISTRADA y ASIGNADA")
    void testCancelacionValida() {
        solicitud.asignar("Luis Torres");
        solicitud.cancelar("Cliente desistió del servicio");

        assertEquals("CANCELADA", solicitud.getEstadoNombre());
        assertEquals(2, auditoriaObserver.getRegistrosAuditoria().size());
        assertEquals("CANCELADA", auditoriaObserver.getRegistrosAuditoria().get(1).estadoNuevo());
    }

    @Test
    @DisplayName("4. Resolución sin diagnóstico: rechazada y sin emitir eventos")
    void testResolucionSinDiagnostico() {
        solicitud.asignar("Ana Gómez");
        solicitud.iniciarAtencion();
        int eventosAntes = auditoriaObserver.getRegistrosAuditoria().size();

        assertThrows(IllegalArgumentException.class, () -> solicitud.resolver("   "));
        assertEquals("EN_ATENCION", solicitud.getEstadoNombre());
        assertEquals(eventosAntes, auditoriaObserver.getRegistrosAuditoria().size());
    }

    @Test
    @DisplayName("5. Asignación sin técnico: rechazada y sin emitir eventos")
    void testAsignacionSinTecnico() {
        assertThrows(IllegalArgumentException.class, () -> solicitud.asignar(""));
        assertEquals("REGISTRADA", solicitud.getEstadoNombre());
        assertEquals(0, auditoriaObserver.getRegistrosAuditoria().size());
        assertEquals(0, notificacionesEnviadas.size());
    }

    @Test
    @DisplayName("6. Salto inválido (REGISTRADA -> EN_ATENCION o RESUELTA): rechazado y sin eventos")
    void testSaltoInvalido() {
        assertThrows(IllegalStateException.class, () -> solicitud.iniciarAtencion());
        assertThrows(IllegalStateException.class, () -> solicitud.resolver("Diagnóstico prematuro"));
        assertEquals("REGISTRADA", solicitud.getEstadoNombre());
        assertEquals(0, auditoriaObserver.getRegistrosAuditoria().size());
    }

    @Test
    @DisplayName("7. Repetición de estado (asignar cuando ya está ASIGNADA): rechazada y sin eventos")
    void testRepeticionEstado() {
        solicitud.asignar("Carlos Pérez");
        assertEquals(1, auditoriaObserver.getRegistrosAuditoria().size());

        assertThrows(IllegalStateException.class, () -> solicitud.asignar("Otro Técnico"));
        assertEquals(1, auditoriaObserver.getRegistrosAuditoria().size());
    }

    @Test
    @DisplayName("8. Estado terminal (RESUELTA / CANCELADA): bloquea cualquier transición y no emite eventos")
    void testEstadoTerminal() {
        solicitud.cancelar("Duplicada");
        assertEquals(1, auditoriaObserver.getRegistrosAuditoria().size());

        assertThrows(IllegalStateException.class, () -> solicitud.cancelar("Intentar repetir cancelación"));
        assertThrows(IllegalStateException.class, () -> solicitud.asignar("Carlos Pérez"));
        assertEquals(1, auditoriaObserver.getRegistrosAuditoria().size());
    }
}