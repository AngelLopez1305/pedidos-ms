package com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.repository;

import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.entity.clientEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface clienteJPARepository extends JpaRepository<clientEntity, String>  {

}
