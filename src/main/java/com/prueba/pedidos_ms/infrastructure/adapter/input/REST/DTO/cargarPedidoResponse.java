package com.prueba.pedidos_ms.infrastructure.adapter.input.REST.DTO;


import com.prueba.pedidos_ms.aplication.DTO.cargarResultados;
import com.prueba.pedidos_ms.aplication.DTO.errorDetalle;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta de la carga de pedidos")
public class cargarPedidoResponse {

    @Schema(example = "1000", description = "Total de registros procesados")
    private int totalProcesados;

    @Schema(example = "950", description = "Cantidad de pedidos guardados correctamente")
    private int guardados;

    @Schema(example = "50", description = "Cantidad de pedidos con error")
    private int conError;

    @Schema(description = "Lista detallada de errores por fila")
    private List<errorDetalle> errores;

    @Schema(description = "Errores agrupados por tipo", example = "{\"CLIENTE_NO_ENCONTRADO\": 10, \"FECHA_INVALIDA\": 5}")
    private Map<String, Long> erroresAgrupados;

    public static cargarPedidoResponse fromDomain(cargarResultados resultado) {
        return new cargarPedidoResponse(
                resultado.totalProcesados(),
                resultado.guardados(),
                resultado.conError(),
                resultado.errores(),
                resultado.erroresAgrupados()
        );
    }

}
