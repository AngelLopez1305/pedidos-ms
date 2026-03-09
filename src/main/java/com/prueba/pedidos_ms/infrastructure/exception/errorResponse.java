package com.prueba.pedidos_ms.infrastructure.exception;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
public class errorResponse {

    private final String code;
    private final String message;
    private final List<String> details;
    private final String correlationId;
    private final LocalDateTime timestamp;

    public errorResponse(String code, String message, List<String> details, String correlationId, LocalDateTime timestamp) {
        this.code = code;
        this.message = message;
        this.details = details;
        this.correlationId = correlationId;
        this.timestamp = timestamp;
    }

}
