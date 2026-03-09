package com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.repository;

import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.entity.cargaIdempotenciaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface cargaIdempotenciaJPARepository extends JpaRepository<cargaIdempotenciaEntity, String> {

    Optional<cargaIdempotenciaEntity> findByIdempotencyKey(String idempotencyKey);

}
