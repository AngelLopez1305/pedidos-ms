package com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.entity;


import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "cargas_idempotencia", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"idempotency_key", "archivo_hash"})
})
@Data
public class cargaIdempotenciaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "idempotency_key", nullable = false, length = 255)
    private String idempotencyKey;

    @Column(name = "archivo_hash", nullable = false, length = 64)
    private String archivoHash;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

}
