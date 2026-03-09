package com.prueba.pedidos_ms.aplication.port.output;

import com.prueba.pedidos_ms.domain.model.pedido;

import java.io.InputStream;
import java.util.List;

public interface csvParseport {

    List<pedido> parsear(InputStream archivo);

}

