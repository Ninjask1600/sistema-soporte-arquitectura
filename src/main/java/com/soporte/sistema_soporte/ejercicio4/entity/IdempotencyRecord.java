package com.soporte.sistema_soporte.ejercicio4.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "idempotency_records", uniqueConstraints = {
    @UniqueConstraint(name = "uk_idempotency_key", columnNames = "idempotency_key")
})
public class IdempotencyRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 120)
    private String idempotencyKey;

    @Column(name = "request_hash", nullable = false, length = 64)
    private String requestHash;

    @Column(name = "solicitud_id", nullable = false)
    private Long solicitudId;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    public IdempotencyRecord() {}

    public IdempotencyRecord(String idempotencyKey, String requestHash, Long solicitudId, LocalDateTime fechaCreacion) {
        this.idempotencyKey = idempotencyKey;
        this.requestHash = requestHash;
        this.solicitudId = solicitudId;
        this.fechaCreacion = fechaCreacion;
    }

    public Long getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getRequestHash() { return requestHash; }
    public Long getSolicitudId() { return solicitudId; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
}