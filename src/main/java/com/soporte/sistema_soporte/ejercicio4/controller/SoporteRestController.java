package com.soporte.sistema_soporte.ejercicio4.controller;

import com.soporte.ejercicio1.dominio.PrioridadSolicitud;
import com.soporte.sistema_soporte.ejercicio3.dto.DashboardDTO;
import com.soporte.sistema_soporte.ejercicio3.dto.TransicionForm;
import com.soporte.sistema_soporte.ejercicio3.entity.Cliente;
import com.soporte.sistema_soporte.ejercicio3.entity.Solicitud;
import com.soporte.sistema_soporte.ejercicio3.service.ClienteService;
import com.soporte.sistema_soporte.ejercicio3.service.SolicitudService;
import com.soporte.sistema_soporte.ejercicio4.dto.*;
import com.soporte.sistema_soporte.ejercicio4.service.IdempotencySolicitudService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class SoporteRestController {

    private final ClienteService clienteService;
    private final SolicitudService solicitudService;
    private final IdempotencySolicitudService idempotencySolicitudService;

    public SoporteRestController(ClienteService clienteService,
                                 SolicitudService solicitudService,
                                 IdempotencySolicitudService idempotencySolicitudService) {
        this.clienteService = clienteService;
        this.solicitudService = solicitudService;
        this.idempotencySolicitudService = idempotencySolicitudService;
    }

    // 1. GET /api/clientes
    @GetMapping("/clientes")
    public ResponseEntity<List<ClienteResponseDTO>> listarClientes() {
        List<ClienteResponseDTO> lista = clienteService.listarTodos().stream()
            .map(ClienteResponseDTO::fromEntity)
            .toList();
        return ResponseEntity.ok(lista);
    }

    // 2. POST /api/clientes
    @PostMapping("/clientes")
    public ResponseEntity<ClienteResponseDTO> registrarCliente(@Valid @RequestBody ClienteRequestDTO dto) {
        Cliente nuevo = new Cliente(dto.nombre(), dto.documento(), dto.correo(), dto.tipo());
        Cliente guardado = clienteService.guardar(nuevo);
        return ResponseEntity.status(HttpStatus.CREATED).body(ClienteResponseDTO.fromEntity(guardado));
    }

    // 3. GET /api/solicitudes (filtros y paginación page, size)
    @GetMapping("/solicitudes")
    public ResponseEntity<Page<SolicitudResponseDTO>> listarSolicitudes(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) PrioridadSolicitud prioridad,
            @RequestParam(required = false) Long tecnicoId,
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<SolicitudResponseDTO> resultado = solicitudService
            .buscarPaginado(estado, prioridad, tecnicoId, clienteId, fechaDesde, fechaHasta, page, size)
            .map(SolicitudResponseDTO::fromEntity);

        return ResponseEntity.ok(resultado);
    }

    // 4. GET /api/solicitudes/{id}
    @GetMapping("/solicitudes/{id}")
    public ResponseEntity<SolicitudResponseDTO> obtenerSolicitud(@PathVariable Long id) {
        Solicitud solicitud = solicitudService.buscarPorId(id);
        return ResponseEntity.ok(SolicitudResponseDTO.fromEntity(solicitud));
    }

    // 5. POST /api/solicitudes (Idempotency-Key obligatorio -> 201 nueva, 200 repetida, 409 distinto contenido)
    @PostMapping("/solicitudes")
    public ResponseEntity<SolicitudResponseDTO> registrarSolicitud(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody SolicitudCreateRequestDTO request) {

        var resultado = idempotencySolicitudService.registrarConIdempotencia(idempotencyKey, request);
        SolicitudResponseDTO body = SolicitudResponseDTO.fromEntity(resultado.solicitud());

        if (resultado.creadaNueva()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(body);
        }
        return ResponseEntity.ok(body);
    }

    // 6. PATCH /api/solicitudes/{id}/estado
    @PatchMapping("/solicitudes/{id}/estado")
    public ResponseEntity<SolicitudResponseDTO> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody TransicionForm form) {

        Solicitud actualizada = solicitudService.cambiarEstado(id, form);
        return ResponseEntity.ok(SolicitudResponseDTO.fromEntity(actualizada));
    }

    // 7. GET /api/solicitudes/{id}/historial
    @GetMapping("/solicitudes/{id}/historial")
    public ResponseEntity<List<HistorialResponseDTO>> obtenerHistorial(@PathVariable Long id) {
        List<HistorialResponseDTO> historial = solicitudService.obtenerHistorial(id).stream()
            .map(HistorialResponseDTO::fromEntity)
            .toList();
        return ResponseEntity.ok(historial);
    }

    // 8. GET /api/dashboard
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardDTO> obtenerDashboard() {
        return ResponseEntity.ok(solicitudService.obtenerDashboard());
    }
}