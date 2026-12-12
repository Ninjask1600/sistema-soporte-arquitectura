package com.soporte.sistema_soporte.ejercicio3;

import com.soporte.ejercicio1.dominio.PrioridadSolicitud;
import com.soporte.ejercicio1.dominio.TipoServicio;
import com.soporte.sistema_soporte.ejercicio3.dto.ConflictoNegocioException;
import com.soporte.sistema_soporte.ejercicio3.dto.SolicitudRegistroForm;
import com.soporte.sistema_soporte.ejercicio3.dto.TransicionForm;
import com.soporte.sistema_soporte.ejercicio3.entity.Cliente;
import com.soporte.sistema_soporte.ejercicio3.entity.Solicitud;
import com.soporte.sistema_soporte.ejercicio3.entity.Tecnico;
import com.soporte.sistema_soporte.ejercicio3.repository.HistorialEstadoRepository;
import com.soporte.sistema_soporte.ejercicio3.repository.SolicitudRepository;
import com.soporte.sistema_soporte.ejercicio3.service.ClienteService;
import com.soporte.sistema_soporte.ejercicio3.service.SolicitudService;
import com.soporte.sistema_soporte.ejercicio3.service.TecnicoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class Ejercicio3IntegracionTest {

    @Autowired private ClienteService clienteService;
    @Autowired private TecnicoService tecnicoService;
    @Autowired private SolicitudService solicitudService;
    @Autowired private SolicitudRepository solicitudRepository;
    @Autowired private HistorialEstadoRepository historialRepository;

    @Test
    @DisplayName("1. Filtros combinados y paginación de 10 registros")
    void testFiltrosCombinados() {
        Page<Solicitud> resultado = solicitudService.buscarPaginado(
            "RESUELTA", PrioridadSolicitud.CRITICA, null, null,
            LocalDate.now().minusDays(30), LocalDate.now().plusDays(1), 0, 10
        );
        assertNotNull(resultado);
        assertTrue(resultado.getSize() <= 10);
        resultado.getContent().forEach(s -> {
            assertEquals("RESUELTA", s.getEstado());
            assertEquals(PrioridadSolicitud.CRITICA, s.getPrioridad());
        });
    }

    @Test
    @DisplayName("2. Rechazar asignación a técnico incompatible o inactivo")
    void testAsignacionIncompatibleEInactivo() {
        Cliente cli = clienteService.listarTodos().get(0);
        SolicitudRegistroForm reg = new SolicitudRegistroForm();
        reg.setClienteId(cli.getId());
        reg.setTipo(TipoServicio.SOFTWARE);
        reg.setEquipos(2);
        reg.setPrioridad(PrioridadSolicitud.NORMAL);
        Solicitud sol = solicitudService.registrarSolicitud(reg);

        // Buscar técnico solo HARDWARE
        Tecnico tecHardware = tecnicoService.listarTodos().stream()
            .filter(t -> t.isActivo() && t.getEspecialidad() == Tecnico.Especialidad.HARDWARE)
            .findFirst().orElseThrow();

        TransicionForm formIncompatible = new TransicionForm();
        formIncompatible.setEstadoDestino("ASIGNADA");
        formIncompatible.setVersion(sol.getVersion());
        formIncompatible.setTecnicoId(tecHardware.getId());

        assertThrows(ConflictoNegocioException.class, () ->
            solicitudService.cambiarEstado(sol.getId(), formIncompatible)
        );

        // Buscar técnico INACTIVO
        Tecnico tecInactivo = tecnicoService.listarTodos().stream()
            .filter(t -> !t.isActivo())
            .findFirst().orElseThrow();

        TransicionForm formInactivo = new TransicionForm();
        formInactivo.setEstadoDestino("ASIGNADA");
        formInactivo.setVersion(sol.getVersion());
        formInactivo.setTecnicoId(tecInactivo.getId());

        assertThrows(ConflictoNegocioException.class, () ->
            solicitudService.cambiarEstado(sol.getId(), formInactivo)
        );

        // Limpiar solicitud de prueba
        solicitudService.eliminarSolicitud(sol.getId());
    }

    @Test
    @DisplayName("3. Duplicidad de documento de cliente y restricción de eliminación")
    void testDuplicidadYEliminacionRestringida() {
        Cliente existente = clienteService.listarTodos().get(0);

        Cliente duplicado = new Cliente("Empresa Clon", existente.getDocumento(), "clon@test.com", Cliente.TipoCliente.REGULAR);
        assertThrows(ConflictoNegocioException.class, () -> clienteService.guardar(duplicado));

        // Cliente con solicitudes vinculadas no se puede eliminar
        assertThrows(ConflictoNegocioException.class, () -> clienteService.eliminar(existente.getId()));
    }

    @Test
    @DisplayName("4. Concurrencia optimista: rechazar actualización con versión obsoleta")
    void testRechazoVersionObsoleta() {
        Cliente cli = clienteService.listarTodos().get(0);
        Tecnico tecSoftware = tecnicoService.listarTodos().stream()
            .filter(t -> t.isActivo() && t.getEspecialidad() == Tecnico.Especialidad.SOFTWARE)
            .findFirst().orElseThrow();

        SolicitudRegistroForm reg = new SolicitudRegistroForm();
        reg.setClienteId(cli.getId());
        reg.setTipo(TipoServicio.SOFTWARE);
        reg.setEquipos(1);
        reg.setPrioridad(PrioridadSolicitud.NORMAL);
        Solicitud sol = solicitudService.registrarSolicitud(reg);
        Long versionInicial = sol.getVersion(); // v0

        // Primer cambio válido: avanza a ASIGNADA y sube a v1
        TransicionForm cambio1 = new TransicionForm();
        cambio1.setEstadoDestino("ASIGNADA");
        cambio1.setTecnicoId(tecSoftware.getId());
        cambio1.setVersion(versionInicial);
        solicitudService.cambiarEstado(sol.getId(), cambio1);

        // Segundo intento enviando todavía la versión obsoleta (v0)
        TransicionForm cambioObsoleto = new TransicionForm();
        cambioObsoleto.setEstadoDestino("CANCELADA");
        cambioObsoleto.setDetalle("Cancelación tardía");
        cambioObsoleto.setVersion(versionInicial);

        assertThrows(ConflictoNegocioException.class, () ->
            solicitudService.cambiarEstado(sol.getId(), cambioObsoleto)
        );

        solicitudService.eliminarSolicitud(sol.getId());
    }

    @Test
    @DisplayName("5. Rollback transaccional: si falla validación tras evaluar transición, no se altera BD")
    void testRollbackTransaccional() {
        Cliente cli = clienteService.listarTodos().get(0);
        Tecnico tecSoftware = tecnicoService.listarTodos().stream()
            .filter(t -> t.isActivo() && t.getEspecialidad() == Tecnico.Especialidad.SOFTWARE)
            .findFirst().orElseThrow();

        SolicitudRegistroForm reg = new SolicitudRegistroForm();
        reg.setClienteId(cli.getId());
        reg.setTipo(TipoServicio.SOFTWARE);
        reg.setEquipos(1);
        reg.setPrioridad(PrioridadSolicitud.NORMAL);
        Solicitud sol = solicitudService.registrarSolicitud(reg);

        // Avanzar a ASIGNADA y EN_ATENCION
        TransicionForm f1 = new TransicionForm();
        f1.setEstadoDestino("ASIGNADA");
        f1.setTecnicoId(tecSoftware.getId());
        f1.setVersion(sol.getVersion());
        sol = solicitudService.cambiarEstado(sol.getId(), f1);

        TransicionForm f2 = new TransicionForm();
        f2.setEstadoDestino("EN_ATENCION");
        f2.setVersion(sol.getVersion());
        sol = solicitudService.cambiarEstado(sol.getId(), f2);

        int historialAntes = historialRepository.findBySolicitudIdOrderByFechaCambioAsc(sol.getId()).size();

        // Intentar resolver SIN diagnóstico -> debe lanzar excepción y hacer rollback
        TransicionForm fInvalido = new TransicionForm();
        fInvalido.setEstadoDestino("RESUELTA");
        fInvalido.setDetalle("");
        fInvalido.setVersion(sol.getVersion());

        Long solId = sol.getId();
        assertThrows(IllegalArgumentException.class, () ->
            solicitudService.cambiarEstado(solId, fInvalido)
        );

        Solicitud recargada = solicitudRepository.findById(solId).orElseThrow();
        assertEquals("EN_ATENCION", recargada.getEstado());
        assertEquals(historialAntes, historialRepository.findBySolicitudIdOrderByFechaCambioAsc(solId).size());

        solicitudService.eliminarSolicitud(solId);
    }
}