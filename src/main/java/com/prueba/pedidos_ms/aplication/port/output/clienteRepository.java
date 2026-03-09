package com.prueba.pedidos_ms.aplication.port.output;

import com.prueba.pedidos_ms.domain.model.cliente;

import java.util.Optional;

public interface clienteRepository {

    Optional<cliente> findById(String clienteid);

}
