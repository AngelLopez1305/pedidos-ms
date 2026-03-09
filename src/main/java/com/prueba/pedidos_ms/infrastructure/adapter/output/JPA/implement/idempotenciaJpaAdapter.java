package com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.implement;

import com.prueba.pedidos_ms.aplication.port.output.idempotenciaRepository;
import com.prueba.pedidos_ms.domain.model.cargaIdempotencia;
import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.mapper.idempotenciaMapper;
import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.repository.cargaIdempotenciaJPARepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class idempotenciaJpaAdapter implements idempotenciaRepository {

    private final cargaIdempotenciaJPARepository jpaRepository;
    private final idempotenciaMapper mapper;

    @Override
    public Optional<cargaIdempotencia> findByIdempotencyKey(String key) {
        return jpaRepository.findByIdempotencyKey(key)
                .map(mapper::toDomain);
    }

    @Override
    public void guardar(cargaIdempotencia carga) {
        jpaRepository.save(mapper.toEntity(carga));
    }

}
