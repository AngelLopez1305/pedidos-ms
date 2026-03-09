package com.prueba.pedidos_ms.aplication.port.output;

import com.prueba.pedidos_ms.domain.model.cargaIdempotencia;

import java.util.Optional;

public interface idempotenciaRepository {

    Optional<cargaIdempotencia> findByIdempotencyKey(String key);
    void guardar(cargaIdempotencia carga);

}
