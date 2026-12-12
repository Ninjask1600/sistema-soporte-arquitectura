package com.soporte.sistema_soporte.ejercicio4.controller;

import com.soporte.sistema_soporte.ejercicio3.dto.ConflictoNegocioException;
import com.soporte.sistema_soporte.ejercicio4.dto.ErrorResponseDTO;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

@RestControllerAdvice(basePackages = "com.soporte.sistema_soporte.ejercicio4")
public class ApiExceptionHandler {

    // 404 Not Found
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDTO> manejarArgumentoONoEncontrado(IllegalArgumentException ex) {
        String msg = ex.getMessage() != null ? ex.getMessage() : "Solicitud inválida";
        if (msg.toLowerCase().contains("no encontrad") || msg.toLowerCase().contains("inexistente")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponseDTO.de("RECURSO_NO_ENCONTRADO", msg));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponseDTO.de("ENTRADA_INVALIDA", msg));
    }

    // 400 Bad Request (validaciones @Valid, headers faltantes, JSON malformado o enums inválidos)
    @ExceptionHandler({
        MethodArgumentNotValidException.class,
        MissingRequestHeaderException.class,
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErrorResponseDTO> manejarValidacion(Exception ex) {
        String mensaje = ex.getMessage();
        if (ex instanceof MethodArgumentNotValidException manve) {
            mensaje = manve.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        } else if (ex instanceof MissingRequestHeaderException mrhe) {
            mensaje = "Encabezado obligatorio ausente: " + mrhe.getHeaderName();
        } else if (ex instanceof HttpMessageNotReadableException) {
            mensaje = "Cuerpo JSON inválido o valor de enumeración no reconocido.";
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponseDTO.de("ENTRADA_INVALIDA", mensaje));
    }

    // 409 Conflict (duplicidad, transición no permitida, versión obsoleta o clave idempotente con distinto contenido)
    @ExceptionHandler({ConflictoNegocioException.class, OptimisticLockingFailureException.class})
    public ResponseEntity<ErrorResponseDTO> manejarConflicto(Exception ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(ErrorResponseDTO.de("CONFLICTO_NEGOCIO", ex.getMessage()));
    }
}