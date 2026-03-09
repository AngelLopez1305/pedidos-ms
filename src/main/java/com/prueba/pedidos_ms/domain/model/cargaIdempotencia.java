package com.prueba.pedidos_ms.domain.model;

import java.time.LocalDateTime;

public class cargaIdempotencia {

    private final String idempotencyKey;
    private final String archivoHash;
    private final LocalDateTime createdAt;

    public cargaIdempotencia(String idempotencyKey, String archivoHash) {
        this.idempotencyKey = idempotencyKey;
        this.archivoHash = archivoHash;
        this.createdAt = LocalDateTime.now();
    }

    public cargaIdempotencia(String idempotencyKey, String archivoHash, LocalDateTime createdAt) {
        this.idempotencyKey = idempotencyKey;
        this.archivoHash = archivoHash;
        this.createdAt = createdAt;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getArchivoHash() {
        return archivoHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

}
