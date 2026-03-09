package com.prueba.pedidos_ms.domain.service;

import com.prueba.pedidos_ms.domain.model.estadoPedido;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.LocalDate;

public class domainService {

    public static boolean esFechaValida(LocalDate fechaEntrega) {
        LocalDate hoy = ZonedDateTime.now(ZoneId.of("America/Lima")).toLocalDate();
        return !fechaEntrega.isBefore(hoy);
    }

    public static boolean esEstadoValido(String estado) {
        try {
            estadoPedido.valueOf(estado);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean esNumeroPedidoValido(String numeroPedido) {
        return numeroPedido != null && numeroPedido.matches("^[a-zA-Z0-9]+$");
    }

}
