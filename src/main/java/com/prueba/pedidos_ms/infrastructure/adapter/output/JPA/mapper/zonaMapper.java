package com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.mapper;

import com.prueba.pedidos_ms.domain.model.zona;
import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.entity.zonaEntity;
import org.springframework.stereotype.Component;


@Component
public class zonaMapper {

    public zona toDomain(zonaEntity entity) {
        return new zona(entity.getId(), entity.isSoporteRefrigeracion());
    }

    public zonaEntity toEntity(zona domain) {
        zonaEntity entity = new zonaEntity();
        entity.setId(domain.getId());
        entity.setSoporteRefrigeracion(domain.isSoporteRefrigeracion());
        return entity;
    }

}
