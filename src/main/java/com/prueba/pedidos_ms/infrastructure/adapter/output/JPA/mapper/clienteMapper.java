package com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.mapper;

import com.prueba.pedidos_ms.domain.model.cliente;
import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.entity.clientEntity;
import org.springframework.stereotype.Component;

@Component
public class clienteMapper {

    public cliente toDomain(clientEntity entity) {
        return new cliente(entity.getId(), entity.isActivo());
    }

    public clientEntity toEntity(cliente domain) {
        clientEntity entity = new clientEntity();
        entity.setId(domain.getId());
        entity.setActivo(domain.isActivo());
        return entity;
    }

}
