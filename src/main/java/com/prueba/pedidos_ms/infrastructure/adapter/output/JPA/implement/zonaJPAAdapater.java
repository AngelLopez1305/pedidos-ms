package com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.implement;

import com.prueba.pedidos_ms.aplication.port.output.zonaRepository;
import com.prueba.pedidos_ms.domain.model.zona;
import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.mapper.zonaMapper;
import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.repository.zonaJPARepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class zonaJPAAdapater implements zonaRepository {

    private final zonaJPARepository jpaRepository;
    private final zonaMapper mapper;

    @Override
    public Optional<zona> findById(String zonaId) {
        return jpaRepository.findById(zonaId)
                .map(mapper::toDomain);
    }

}
