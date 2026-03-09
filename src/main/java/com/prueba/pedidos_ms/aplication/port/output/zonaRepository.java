package com.prueba.pedidos_ms.aplication.port.output;

import com.prueba.pedidos_ms.domain.model.zona;

import java.util.Optional;

public interface zonaRepository {

    Optional<zona> findById(String zonaId);

}
