package com.soporte.sistema_soporte.ejercicio4.service;

import com.soporte.sistema_soporte.ejercicio3.dto.ConflictoNegocioException;
import com.soporte.sistema_soporte.ejercicio3.dto.SolicitudRegistroForm;
import com.soporte.sistema_soporte.ejercicio3.entity.Solicitud;
import com.soporte.sistema_soporte.ejercicio3.service.SolicitudService;
import com.soporte.sistema_soporte.ejercicio4.dto.SolicitudCreateRequestDTO;
import com.soporte.sistema_soporte.ejercicio4.entity.IdempotencyRecord;
import com.soporte.sistema_soporte.ejercicio4.repository.IdempotencyRecordRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class IdempotencySolicitudService {

    private final IdempotencyRecordRepository idempotencyRepository;
    private final SolicitudService solicitudService;

    public record ResultadoIdempotente(Solicitud solicitud, boolean creadaNueva) {}

    public IdempotencySolicitudService(IdempotencyRecordRepository idempotencyRepository,
                                       SolicitudService solicitudService) {
        this.idempotencyRepository = idempotencyRepository;
        this.solicitudService = solicitudService;
    }

    @Transactional
    public ResultadoIdempotente registrarConIdempotencia(String idempotencyKey, SolicitudCreateRequestDTO request) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("El encabezado Idempotency-Key es obligatorio.");
        }

        String claveLimpia = idempotencyKey.trim();
        String hashActual = calcularHashContenido(request);

        // 1. Verificar si la clave ya fue procesada previamente
        Optional<IdempotencyRecord> existenteOpt = idempotencyRepository.findByIdempotencyKey(claveLimpia);
        if (existenteOpt.isPresent()) {
            IdempotencyRecord existente = existenteOpt.get();
            if (!existente.getRequestHash().equals(hashActual)) {
                throw new ConflictoNegocioException(
                    "La clave Idempotency-Key '" + claveLimpia + "' ya fue utilizada con un contenido diferente."
                );
            }
            Solicitud solicitudExistente = solicitudService.buscarPorId(existente.getSolicitudId());
            return new ResultadoIdempotente(solicitudExistente, false);
        }

        // 2. Crear nueva solicitud usando exactamente la lógica del Ejercicio 3
        SolicitudRegistroForm form = new SolicitudRegistroForm();
        form.setClienteId(request.clienteId());
        form.setTipo(request.tipo());
        form.setEquipos(request.equipos());
        form.setPrioridad(request.prioridad());

        Solicitud nuevaSolicitud = solicitudService.registrarSolicitud(form);

        try {
            IdempotencyRecord nuevoRegistro = new IdempotencyRecord(
                claveLimpia, hashActual, nuevaSolicitud.getId(), LocalDateTime.now()
            );
            idempotencyRepository.saveAndFlush(nuevoRegistro);
            return new ResultadoIdempotente(nuevaSolicitud, true);
        } catch (DataIntegrityViolationException ex) {
            // Protección ante peticiones simultáneas con la misma clave (condición de carrera)
            throw new ConflictoNegocioException(
                "Petición concurrente duplicada detectada para Idempotency-Key: " + claveLimpia
            );
        }
    }

    private String calcularHashContenido(SolicitudCreateRequestDTO req) {
        String canonico = req.clienteId() + "|" + req.tipo() + "|" + req.equipos() + "|" + req.prioridad();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(canonico.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Error calculando hash SHA-256", e);
        }
    }
}