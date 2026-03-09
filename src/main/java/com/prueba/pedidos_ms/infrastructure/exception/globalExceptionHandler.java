package com.prueba.pedidos_ms.infrastructure.exception;


import com.prueba.pedidos_ms.aplication.exception.idempotenciaException;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class globalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<errorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        errorResponse error = new errorResponse(
                "BAD_REQUEST",
                ex.getMessage(),
                List.of(),
                MDC.get("correlationId"),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(idempotenciaException.class)
    public ResponseEntity<errorResponse> handleIdempotencia(idempotenciaException ex) {
        errorResponse error = new errorResponse(
                "IDEMPOTENCY_CONFLICT",
                ex.getMessage(),
                List.of(),
                MDC.get("correlationId"),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<errorResponse> handleMaxSize(MaxUploadSizeExceededException ex) {
        errorResponse error = new errorResponse(
                "FILE_TOO_LARGE",
                "El archivo excede el tamaño máximo permitido",
                List.of(ex.getMessage()),
                MDC.get("correlationId"),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<errorResponse> handleGeneric(Exception ex) {
        errorResponse error = new errorResponse(
                "INTERNAL_ERROR",
                "Ocurrió un error interno en el servidor",
                List.of(ex.getMessage()),
                MDC.get("correlationId"),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

}
