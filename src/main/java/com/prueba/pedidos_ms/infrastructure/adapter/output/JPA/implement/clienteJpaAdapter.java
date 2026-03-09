package com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.implement;

import com.prueba.pedidos_ms.aplication.port.output.clienteRepository;
import com.prueba.pedidos_ms.domain.model.cliente;
import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.mapper.clienteMapper;
import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.repository.clienteJPARepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class clienteJpaAdapter implements clienteRepository {

    private final clienteJPARepository jpaRepository;
    private final clienteMapper mapper;

    @Override
    public Optional<cliente> findById(String clienteId) {
        return jpaRepository.findById(clienteId)
                .map(mapper::toDomain);
    }

}
