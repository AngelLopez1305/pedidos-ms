package com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.repository;

import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.entity.pedidoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface pedidoJPARespository extends JpaRepository<pedidoEntity, UUID> {

    boolean existsByNumeroPedido(String numeroPedido);

}
