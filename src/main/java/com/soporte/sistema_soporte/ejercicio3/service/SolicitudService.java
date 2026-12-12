package com.soporte.sistema_soporte.ejercicio3.service;

import com.soporte.ejercicio1.dominio.DesgloseCosto;
import com.soporte.ejercicio1.dominio.PrioridadSolicitud;
import com.soporte.ejercicio1.servicio.CalculadoraTarifaService;
import com.soporte.ejercicio2.adapter.NotificadorLegacy;
import com.soporte.ejercicio2.adapter.NotificadorLegacyAdapter;
import com.soporte.ejercicio2.adapter.NotificadorService;
import com.soporte.ejercicio2.dominio.SolicitudAtencion;
import com.soporte.ejercicio2.observer.ClienteNotificacionObserver;
import com.soporte.ejercicio2.state.*;
import com.soporte.sistema_soporte.ejercicio3.dto.ConflictoNegocioException;
import com.soporte.sistema_soporte.ejercicio3.dto.DashboardDTO;
import com.soporte.sistema_soporte.ejercicio3.dto.SolicitudRegistroForm;
import com.soporte.sistema_soporte.ejercicio3.dto.TransicionForm;
import com.soporte.sistema_soporte.ejercicio3.entity.*;
import com.soporte.sistema_soporte.ejercicio3.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
public class SolicitudService {

    private final SolicitudRepository solicitudRepository;
    private final HistorialEstadoRepository historialRepository;
    private final ClienteRepository clienteRepository;
    private final TecnicoRepository tecnicoRepository;

    private final CalculadoraTarifaService calculadoraService;
    private final NotificadorService notificadorService;

    @PersistenceContext
    private EntityManager entityManager;

    public SolicitudService(SolicitudRepository solicitudRepository,
                            HistorialEstadoRepository historialRepository,
                            ClienteRepository clienteRepository,
                            TecnicoRepository tecnicoRepository) {
        this.solicitudRepository = solicitudRepository;
        this.historialRepository = historialRepository;
        this.clienteRepository = clienteRepository;
        this.tecnicoRepository = tecnicoRepository;
        this.calculadoraService = new CalculadoraTarifaService();
        this.notificadorService = new NotificadorLegacyAdapter(new NotificadorLegacy());
    }

    public Page<Solicitud> buscarPaginado(String estado, PrioridadSolicitud prioridad,
                                          Long tecnicoId, Long clienteId,
                                          LocalDate fechaDesde, LocalDate fechaHasta,
                                          int page, int size) {
        LocalDateTime inicio = (fechaDesde != null) ? fechaDesde.atStartOfDay() : null;
        LocalDateTime fin = (fechaHasta != null) ? fechaHasta.atTime(LocalTime.MAX) : null;
        return solicitudRepository.buscarConFiltros(estado, prioridad, tecnicoId, clienteId, inicio, fin, PageRequest.of(page, size));
    }

    public Solicitud buscarPorId(Long id) {
        return solicitudRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada con ID: " + id));
    }

    public List<HistorialEstado> obtenerHistorial(Long solicitudId) {
        buscarPorId(solicitudId);
        return historialRepository.findBySolicitudIdOrderByFechaCambioAsc(solicitudId);
    }

    @Transactional
    public Solicitud registrarSolicitud(SolicitudRegistroForm form) {
        Cliente cliente = clienteRepository.findById(form.getClienteId())
            .orElseThrow(() -> new IllegalArgumentException("Cliente inválido o inexistente."));

        // Integración Ejercicio 1: cálculo validado en servidor
        DesgloseCosto desglose = calculadoraService.calcular(
            form.getTipo(),
            form.getEquipos(),
            form.getPrioridad(),
            cliente.esCorporativo()
        );

        String codigo = "SOL-" + String.format("%04d", solicitudRepository.count() + 1) + "-" + (System.currentTimeMillis() % 1000);
        LocalDateTime ahora = LocalDateTime.now();

        Solicitud solicitud = new Solicitud();
        solicitud.setCodigo(codigo);
        solicitud.setCliente(cliente);
        solicitud.setTipo(form.getTipo());
        solicitud.setEquipos(form.getEquipos());
        solicitud.setPrioridad(form.getPrioridad());
        solicitud.setCostoTotal(desglose.totalFinal());
        solicitud.setEstado("REGISTRADA");
        solicitud.setFechaRegistro(ahora);

        Solicitud guardada = solicitudRepository.save(solicitud);

        HistorialEstado historialInicial = new HistorialEstado(
            guardada, null, "REGISTRADA",
            "Solicitud registrada. Costo calculado: S/ " + desglose.totalFinal(),
            ahora
        );
        historialRepository.save(historialInicial);

        return guardada;
    }

    @Transactional
    public Solicitud cambiarEstado(Long solicitudId, TransicionForm form) {
        Solicitud solicitud = buscarPorId(solicitudId);

        // 1. Control de concurrencia optimista: rechazar versión obsoleta
        if (!Objects.equals(solicitud.getVersion(), form.getVersion())) {
            throw new ConflictoNegocioException(
                "Conflicto de concurrencia: la solicitud fue modificada por otro usuario (versión actual: "
                + solicitud.getVersion() + ", enviada: " + form.getVersion() + ")."
            );
        }

        if (solicitud.esTerminal()) {
            throw new ConflictoNegocioException("La solicitud ya está en estado terminal (" + solicitud.getEstado() + ") y no admite cambios.");
        }

        // 2. Reconstruir contexto del patrón State (Ejercicio 2)
        SolicitudAtencion contexto = reconstruirContextoState(solicitud);
        contexto.suscribir(new ClienteNotificacionObserver(notificadorService));

        Tecnico tecnicoAsignado = solicitud.getTecnico();
        String destino = form.getEstadoDestino().toUpperCase().trim();

        try {
            switch (destino) {
                case "ASIGNADA" -> {
                    if (form.getTecnicoId() == null) {
                        throw new IllegalArgumentException("Debe seleccionar un técnico para asignar.");
                    }
                    Tecnico tecnico = tecnicoRepository.findById(form.getTecnicoId())
                        .orElseThrow(() -> new IllegalArgumentException("Técnico no encontrado."));
                    if (!tecnico.isActivo()) {
                        throw new ConflictoNegocioException("El técnico " + tecnico.getNombre() + " está INACTIVO.");
                    }
                    if (!tecnico.esCompatibleCon(solicitud.getTipo())) {
                        throw new ConflictoNegocioException("El técnico " + tecnico.getNombre() + " (" + tecnico.getEspecialidad()
                            + ") no es compatible con servicio de " + solicitud.getTipo() + ".");
                    }
                    contexto.asignar(tecnico.getNombre());
                    tecnicoAsignado = tecnico;
                }
                case "EN_ATENCION" -> {
                    if ("ASIGNADA".equals(solicitud.getEstado())) {
                        contexto.iniciarAtencion();
                    } else if ("EN_ESPERA".equals(solicitud.getEstado())) {
                        // Conserva su técnico asignado
                        contexto.reanudarAtencion(form.getDetalle());
                    } else {
                        throw new ConflictoNegocioException("Transición inválida hacia EN_ATENCION desde " + solicitud.getEstado());
                    }
                }
                case "EN_ESPERA" -> {
                    contexto.ponerEnEspera(form.getDetalle());
                    // Conserva su técnico asignado intacto
                }
                case "RESUELTA" -> {
                    contexto.resolver(form.getDetalle());
                    solicitud.setDiagnostico(form.getDetalle());
                }
                case "CANCELADA" -> {
                    contexto.cancelar(form.getDetalle());
                }
                default -> throw new IllegalArgumentException("Estado destino no reconocido: " + destino);
            }
        } catch (IllegalStateException ex) {
            throw new ConflictoNegocioException(ex.getMessage());
        }

        String estadoAnterior = solicitud.getEstado();
        String estadoNuevo = contexto.getEstadoNombre();

        solicitud.setEstado(estadoNuevo);
        solicitud.setTecnico(tecnicoAsignado);

        // Guardar solicitud e historial en la misma transacción
        Solicitud actualizada = solicitudRepository.saveAndFlush(solicitud);

        String detalleHistorial = construirDetalleHistorial(destino, tecnicoAsignado, form.getDetalle());
        HistorialEstado historial = new HistorialEstado(
            actualizada, estadoAnterior, estadoNuevo, detalleHistorial, LocalDateTime.now()
        );
        historialRepository.save(historial);

        return actualizada;
    }

    @Transactional
    public void eliminarSolicitud(Long id) {
        Solicitud solicitud = buscarPorId(id);
        if (solicitud.esTerminal()) {
            throw new ConflictoNegocioException("Una solicitud en estado " + solicitud.getEstado() + " no puede ser eliminada.");
        }
        List<HistorialEstado> historiales = historialRepository.findBySolicitudIdOrderByFechaCambioAsc(id);
        historialRepository.deleteAll(historiales);
        solicitudRepository.delete(solicitud);
    }

    public DashboardDTO obtenerDashboard() {
        long total = solicitudRepository.count();

        Map<String, Long> porEstado = new LinkedHashMap<>();
        for (String est : List.of("REGISTRADA", "ASIGNADA", "EN_ATENCION", "EN_ESPERA", "RESUELTA", "CANCELADA")) {
            porEstado.put(est, solicitudRepository.countByEstado(est));
        }

        long urgentesCriticas = solicitudRepository.countByPrioridadInAndEstadoNotIn(
            List.of(PrioridadSolicitud.URGENTE, PrioridadSolicitud.CRITICA),
            List.of("RESUELTA", "CANCELADA")
        );

        BigDecimal ingresos = solicitudRepository.sumarIngresosResueltas();

        List<DashboardDTO.CargaTecnicoDTO> cargas = new ArrayList<>();
        for (Tecnico t : tecnicoRepository.findAll()) {
            long asig = solicitudRepository.countByTecnicoIdAndEstadoIn(t.getId(), List.of("ASIGNADA"));
            long aten = solicitudRepository.countByTecnicoIdAndEstadoIn(t.getId(), List.of("EN_ATENCION"));
            long espe = solicitudRepository.countByTecnicoIdAndEstadoIn(t.getId(), List.of("EN_ESPERA"));
            cargas.add(new DashboardDTO.CargaTecnicoDTO(
                t.getId(), t.getNombre(), t.getEspecialidad().name(), t.isActivo(),
                asig, aten, espe, (asig + aten + espe)
            ));
        }

        return new DashboardDTO(total, porEstado, urgentesCriticas, ingresos, cargas);
    }

    private SolicitudAtencion reconstruirContextoState(Solicitud s) {
        SolicitudAtencion ctx = new SolicitudAtencion(
            s.getCodigo(),
            s.getCliente().getCorreo(),
            s.getTipo(),
            s.getEquipos(),
            s.getPrioridad(),
            s.getCliente().esCorporativo(),
            calculadoraService
        );
        if (s.getTecnico() != null) {
            ctx.setTecnicoAsignado(s.getTecnico().getNombre());
        }
        EstadoSolicitud estadoObjeto = switch (s.getEstado()) {
            case "REGISTRADA" -> new EstadoRegistrada();
            case "ASIGNADA" -> new EstadoAsignada();
            case "EN_ATENCION" -> new EstadoEnAtencion();
            case "EN_ESPERA" -> new EstadoEnEspera();
            case "RESUELTA" -> new EstadoResuelta();
            case "CANCELADA" -> new EstadoCancelada();
            default -> throw new IllegalStateException("Estado desconocido en BD: " + s.getEstado());
        };
        // Avanzar internamente sin disparar eventos durante la reconstrucción
        try {
            var field = SolicitudAtencion.class.getDeclaredField("estadoActual");
            field.setAccessible(true);
            field.set(ctx, estadoObjeto);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Error interno reconstruyendo estado", e);
        }
        return ctx;
    }

    private String construirDetalleHistorial(String destino, Tecnico tecnico, String detalle) {
        return switch (destino) {
            case "ASIGNADA" -> "Técnico asignado: " + tecnico.getNombre();
            case "EN_ATENCION" -> (detalle != null && !detalle.isBlank())
                ? "Atención reanudada: " + detalle
                : "Atención iniciada por " + tecnico.getNombre();
            case "EN_ESPERA" -> "En espera: " + detalle;
            case "RESUELTA" -> "Resuelta. Diagnóstico: " + detalle;
            case "CANCELADA" -> "Cancelada: " + detalle;
            default -> detalle;
        };
    }
}
