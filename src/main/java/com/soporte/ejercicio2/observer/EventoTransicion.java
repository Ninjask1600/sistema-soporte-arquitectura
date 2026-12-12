package com.soporte.ejercicio2.observer;

import java.time.LocalDateTime;

public record EventoTransicion(
    String solicitudId,
    String correoCliente,
    String estadoAnterior,
    String estadoNuevo,
    String detalle,
    LocalDateTime fechaCambio
) {}