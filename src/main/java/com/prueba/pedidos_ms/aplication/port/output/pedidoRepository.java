package com.prueba.pedidos_ms.aplication.port.output;

import com.prueba.pedidos_ms.domain.model.pedido;

import java.util.List;

public interface pedidoRepository {

    boolean existsByNumeroPedido(String numeroPedido);
    void guardarTodos(List<pedido> pedidos);

}
