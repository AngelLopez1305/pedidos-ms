package com.prueba.pedidos_ms.aplication.port.input;

import com.prueba.pedidos_ms.aplication.DTO.cargarResultados;
import java.io.InputStream;

public interface cargarPedidoUseCase {

    cargarResultados ejecutar(InputStream archivoCsv, String idempotencyKey);

}
