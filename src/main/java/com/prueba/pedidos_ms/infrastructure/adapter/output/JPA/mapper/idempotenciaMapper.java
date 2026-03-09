package com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.mapper;


import com.prueba.pedidos_ms.domain.model.cargaIdempotencia;
import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.entity.cargaIdempotenciaEntity;
import org.springframework.stereotype.Component;

@Component
public class idempotenciaMapper {

    public cargaIdempotencia toDomain(cargaIdempotenciaEntity entity) {
        return new cargaIdempotencia(
                entity.getIdempotencyKey(),
                entity.getArchivoHash(),
                entity.getCreatedAt()
        );
    }

    public cargaIdempotenciaEntity toEntity(cargaIdempotencia domain) {
        cargaIdempotenciaEntity entity = new cargaIdempotenciaEntity();
        entity.setIdempotencyKey(domain.getIdempotencyKey());
        entity.setArchivoHash(domain.getArchivoHash());
        return entity;
    }



}
