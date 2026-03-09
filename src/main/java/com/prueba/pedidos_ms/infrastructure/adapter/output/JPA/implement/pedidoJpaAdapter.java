package com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.implement;

import com.prueba.pedidos_ms.aplication.port.output.pedidoRepository;
import com.prueba.pedidos_ms.domain.model.pedido;
import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.entity.pedidoEntity;
import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.mapper.pedidoMapper;
import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.repository.pedidoJPARespository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class pedidoJpaAdapter implements pedidoRepository {

    private final pedidoJPARespository jpaRepository;
    private final pedidoMapper mapper;

    @Override
    public boolean existsByNumeroPedido(String numeroPedido) {
        return jpaRepository.existsByNumeroPedido(numeroPedido);
    }

    @Override
    @Transactional
    public void guardarTodos(List<pedido> pedidos) {
        List<pedidoEntity> entities = pedidos.stream()
                .map(mapper::toEntity)
                .collect(Collectors.toList());
        jpaRepository.saveAll(entities);
    }

}
