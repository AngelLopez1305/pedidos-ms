package com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "zonas")
@Data
public class zonaEntity {

    @Id
    @Column(length = 50)
    private String id;

    @Column(name = "soporte_refrigeracion", nullable = false)
    private boolean soporteRefrigeracion;

}
