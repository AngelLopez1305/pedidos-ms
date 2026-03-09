package com.prueba.pedidos_ms.aplication.DTO;

import java.util.List;
import java.util.Map;

public record cargarResultados(
        int totalProcesados,
        int guardados,
        int conError,
        List<errorDetalle> errores,
        Map<String, Long> erroresAgrupados) {
}
