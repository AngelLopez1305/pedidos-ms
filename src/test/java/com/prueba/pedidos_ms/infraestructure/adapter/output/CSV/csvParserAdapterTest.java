package com.prueba.pedidos_ms.infraestructure.adapter.output.CSV;

import com.prueba.pedidos_ms.domain.model.pedido;
import com.prueba.pedidos_ms.infrastructure.adapter.output.CSV.CSVParserAdapter;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class csvParserAdapterTest {

    private final CSVParserAdapter adapter = new CSVParserAdapter();

    @Test
    void parsear_conCsvValido_retornaListaPedidos() {
        String csv = "numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion\n" +
                "P001,CLI-123,2025-08-10,PENDIENTE,ZONA1,true\n" +
                "P002,CLI-456,2025-08-12,ENTREGADO,ZONA5,false";
        InputStream is = new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8));

        List<pedido> pedidos = adapter.parsear(is);

        assertEquals(2, pedidos.size());
        assertEquals("P001", pedidos.get(0).getNumeroPedido());
        assertEquals("ENTREGADO", pedidos.get(1).getEstado().name());
    }

    @Test
    void parsear_conLineaInvalida_lanzaExcepcion() {
        String csv = "numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion\n" +
                "P003,CLI-999,2025-08-10,INVALIDO,ZONA1,true";
        InputStream is = new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8));

        assertThrows(RuntimeException.class, () -> adapter.parsear(is));
    }

}
