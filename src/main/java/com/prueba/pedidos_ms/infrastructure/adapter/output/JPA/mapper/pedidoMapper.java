package com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.mapper;

import com.prueba.pedidos_ms.domain.model.pedido;
import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.entity.pedidoEntity;
import org.springframework.stereotype.Component;

@Component
public class pedidoMapper {

    public pedido toDomain(pedidoEntity entity) {
        return new pedido(
                entity.getNumeroPedido(),
                entity.getClienteId(),
                entity.getFechaEntrega(),
                entity.getEstadoPedido(),
                entity.getZonaId(),
                entity.isRequiereRefrigeracion()
        );
    }

    public pedidoEntity toEntity(pedido domain) {
        pedidoEntity entity = new pedidoEntity();
        entity.setNumeroPedido(domain.getNumeroPedido());
        entity.setClienteId(domain.getClienteId());
        entity.setFechaEntrega(domain.getFechaEntrega());
        entity.setEstadoPedido(domain.getEstado());
        entity.setZonaId(domain.getZonaEntrega());
        entity.setRequiereRefrigeracion(domain.isRequiereRefrigeracion());
        return entity;
    }

}
