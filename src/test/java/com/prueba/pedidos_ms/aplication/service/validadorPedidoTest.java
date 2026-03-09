package com.prueba.pedidos_ms.aplication.service;

import com.prueba.pedidos_ms.domain.service.domainService;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.ZoneId;
import static org.junit.jupiter.api.Assertions.*;

public class validadorPedidoTest {

    @Test
    void esFechaValida_debeRetornarTrueParaFechaFutura() {
        LocalDate fechaFutura = LocalDate.now(ZoneId.of("America/Lima")).plusDays(1);
        assertTrue(domainService.esFechaValida(fechaFutura));
    }

    @Test
    void esFechaValida_debeRetornarTrueParaFechaActual() {
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Lima"));
        assertTrue(domainService.esFechaValida(hoy));
    }

    @Test
    void esFechaValida_debeRetornarFalseParaFechaPasada() {
        LocalDate fechaPasada = LocalDate.now(ZoneId.of("America/Lima")).minusDays(1);
        assertFalse(domainService.esFechaValida(fechaPasada));
    }

    @Test
    void esEstadoValido_debeRetornarTrueParaEstadoPENDIENTE() {
        assertTrue(domainService.esEstadoValido("PENDIENTE"));
    }

    @Test
    void esEstadoValido_debeRetornarTrueParaEstadoCONFIRMADO() {
        assertTrue(domainService.esEstadoValido("CONFIRMADO"));
    }

    @Test
    void esEstadoValido_debeRetornarTrueParaEstadoENTREGADO() {
        assertTrue(domainService.esEstadoValido("ENTREGADO"));
    }

    @Test
    void esEstadoValido_debeRetornarFalseParaEstadoInvalido() {
        assertFalse(domainService.esEstadoValido("INVALIDO"));
    }

    @Test
    void esNumeroPedidoValido_debeRetornarTrueParaAlfanumerico() {
        assertTrue(domainService.esNumeroPedidoValido("P123ABC"));
    }

    @Test
    void esNumeroPedidoValido_debeRetornarFalseParaCaracteresEspeciales() {
        assertFalse(domainService.esNumeroPedidoValido("P-123"));
    }

    @Test
    void esNumeroPedidoValido_debeRetornarFalseParaNull() {
        assertFalse(domainService.esNumeroPedidoValido(null));
    }

    @Test
    void esNumeroPedidoValido_debeRetornarFalseParaVacio() {
        assertFalse(domainService.esNumeroPedidoValido(""));
    }

}
