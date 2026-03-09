package com.prueba.pedidos_ms.aplication.service;

import com.prueba.pedidos_ms.aplication.DTO.cargarResultados;
import com.prueba.pedidos_ms.aplication.exception.*;
import com.prueba.pedidos_ms.aplication.port.output.*;
import com.prueba.pedidos_ms.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class cargarPedidoServiceTest {

    @Mock
    private csvParseport csvParser;

    @Mock
    private clienteRepository clienteRepository;

    @Mock
    private zonaRepository zonaRepository;

    @Mock
    private pedidoRepository pedidoRepository;

    @Mock
    private idempotenciaRepository idempotenciaRepository;

    @InjectMocks
    private cargarPedidoService service;

    private InputStream archivoValido;
    private List<pedido> pedidosValidos;
    private List<pedido> pedidosConError;

    @BeforeEach
    void setUp() {
        archivoValido = new ByteArrayInputStream("dummy".getBytes());
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Lima"));
        pedidosValidos = List.of(
                new pedido("P001", "CLI-123", hoy.plusDays(1), estadoPedido.PENDIENTE, "ZONA1", false)
        );

        pedidosConError = List.of(
                new pedido("P002", "CLI-456", hoy.minusDays(1), estadoPedido.CONFIRMADO, "ZONA2", true)
        );
    }

    @Test
    void ejecutar_conIdempotenciaNuevaYArchivoValido_guardaPedidos() {
        when(idempotenciaRepository.findByIdempotencyKey("key123")).thenReturn(Optional.empty());
        when(csvParser.parsear(any(InputStream.class))).thenReturn(pedidosValidos);
        when(clienteRepository.findById("CLI-123")).thenReturn(Optional.of(new cliente("CLI-123", true)));
        when(zonaRepository.findById("ZONA1")).thenReturn(Optional.of(new zona("ZONA1", false)));
        when(pedidoRepository.existsByNumeroPedido("P001")).thenReturn(false);

        cargarResultados resultado = service.ejecutar(archivoValido, "key123");

        assertEquals(1, resultado.totalProcesados());
        assertEquals(1, resultado.guardados());
        assertEquals(0, resultado.conError());
        verify(pedidoRepository, times(1)).guardarTodos(anyList());
        verify(idempotenciaRepository, times(1)).guardar(any(cargaIdempotencia.class));
    }

    @Test
    void ejecutar_conClienteInactivo_devuelveErrorClienteInactivo() {
        when(idempotenciaRepository.findByIdempotencyKey("key123")).thenReturn(Optional.empty());
        when(csvParser.parsear(any(InputStream.class))).thenReturn(pedidosValidos);
        when(clienteRepository.findById("CLI-123")).thenReturn(Optional.of(new cliente("CLI-123", false))); // inactivo

        cargarResultados resultado = service.ejecutar(archivoValido, "key123");

        assertEquals(1, resultado.totalProcesados());
        assertEquals(0, resultado.guardados());
        assertEquals(1, resultado.conError());
        assertEquals(clienteInactivoException.class.getSimpleName(), resultado.errores().get(0).tipo());
        assertEquals(1, resultado.erroresAgrupados().get(clienteInactivoException.class.getSimpleName()));
        verify(pedidoRepository, never()).guardarTodos(anyList());
    }

    @Test
    void ejecutar_conClienteNoEncontrado_devuelveErrorClienteNoEncontrado() {
        when(idempotenciaRepository.findByIdempotencyKey("key123")).thenReturn(Optional.empty());
        when(csvParser.parsear(any(InputStream.class))).thenReturn(pedidosValidos);
        when(clienteRepository.findById("CLI-123")).thenReturn(Optional.empty());

        cargarResultados resultado = service.ejecutar(archivoValido, "key123");

        assertEquals(1, resultado.totalProcesados());
        assertEquals(0, resultado.guardados());
        assertEquals(1, resultado.conError());
        assertEquals(clienteNoEncontradoException.class.getSimpleName(), resultado.errores().get(0).tipo());
        assertEquals(1, resultado.erroresAgrupados().get(clienteNoEncontradoException.class.getSimpleName()));
        verify(pedidoRepository, never()).guardarTodos(anyList());
    }

    @Test
    void ejecutar_conZonaNoEncontrada_devuelveErrorZonaInvalida() {
        when(idempotenciaRepository.findByIdempotencyKey("key123")).thenReturn(Optional.empty());
        when(csvParser.parsear(any(InputStream.class))).thenReturn(pedidosValidos);
        when(clienteRepository.findById("CLI-123")).thenReturn(Optional.of(new cliente("CLI-123", true)));
        when(zonaRepository.findById("ZONA1")).thenReturn(Optional.empty());

        cargarResultados resultado = service.ejecutar(archivoValido, "key123");

        assertEquals(1, resultado.totalProcesados());
        assertEquals(0, resultado.guardados());
        assertEquals(1, resultado.conError());
        assertEquals(zonaInvalidaException.class.getSimpleName(), resultado.errores().get(0).tipo());
        assertEquals(1, resultado.erroresAgrupados().get(zonaInvalidaException.class.getSimpleName()));
        verify(pedidoRepository, never()).guardarTodos(anyList());
    }

    @Test
    void ejecutar_conCadenaFrioNoSoportada_devuelveErrorCadenaFrioNoSoportada() {
        when(idempotenciaRepository.findByIdempotencyKey("key123")).thenReturn(Optional.empty());
        when(csvParser.parsear(any(InputStream.class))).thenReturn(pedidosValidos);
        when(clienteRepository.findById("CLI-123")).thenReturn(Optional.of(new cliente("CLI-123", true)));
        when(zonaRepository.findById("ZONA1")).thenReturn(Optional.of(new zona("ZONA1", false)));
        pedidosValidos = List.of(
                new pedido("P001", "CLI-123", LocalDate.now(ZoneId.of("America/Lima")).plusDays(1), estadoPedido.PENDIENTE, "ZONA1", true)
        );
        when(csvParser.parsear(any(InputStream.class))).thenReturn(pedidosValidos);

        cargarResultados resultado = service.ejecutar(archivoValido, "key123");

        assertEquals(1, resultado.totalProcesados());
        assertEquals(0, resultado.guardados());
        assertEquals(1, resultado.conError());
        assertEquals(cadenaFrioNoSoportadaException.class.getSimpleName(), resultado.errores().get(0).tipo());
        assertEquals(1, resultado.erroresAgrupados().get(cadenaFrioNoSoportadaException.class.getSimpleName()));
        verify(pedidoRepository, never()).guardarTodos(anyList());
    }

    @Test
    void ejecutar_conFechaPasada_devuelveErrorFechaInvalida() {
        when(idempotenciaRepository.findByIdempotencyKey("key123")).thenReturn(Optional.empty());
        when(csvParser.parsear(any(InputStream.class))).thenReturn(pedidosConError);
        when(clienteRepository.findById("CLI-456")).thenReturn(Optional.of(new cliente("CLI-456", true)));
        when(zonaRepository.findById("ZONA2")).thenReturn(Optional.of(new zona("ZONA2", true)));
        when(pedidoRepository.existsByNumeroPedido("P002")).thenReturn(false);

        cargarResultados resultado = service.ejecutar(archivoValido, "key123");

        assertEquals(1, resultado.totalProcesados());
        assertEquals(0, resultado.guardados());
        assertEquals(1, resultado.conError());
        assertEquals(fechaInvalidaException.class.getSimpleName(), resultado.errores().get(0).tipo());
        assertEquals(1, resultado.erroresAgrupados().get(fechaInvalidaException.class.getSimpleName()));
        verify(pedidoRepository, never()).guardarTodos(anyList());
    }

    @Test
    void ejecutar_conNumeroPedidoDuplicado_devuelveErrorDuplicado() {
        when(idempotenciaRepository.findByIdempotencyKey("key123")).thenReturn(Optional.empty());
        when(csvParser.parsear(any(InputStream.class))).thenReturn(pedidosValidos);
        when(clienteRepository.findById("CLI-123")).thenReturn(Optional.of(new cliente("CLI-123", true)));
        when(zonaRepository.findById("ZONA1")).thenReturn(Optional.of(new zona("ZONA1", false)));
        when(pedidoRepository.existsByNumeroPedido("P001")).thenReturn(true); // duplicado

        cargarResultados resultado = service.ejecutar(archivoValido, "key123");

        assertEquals(1, resultado.totalProcesados());
        assertEquals(0, resultado.guardados());
        assertEquals(1, resultado.conError());
        assertEquals(duplicadoException.class.getSimpleName(), resultado.errores().get(0).tipo());
        assertEquals(1, resultado.erroresAgrupados().get(duplicadoException.class.getSimpleName()));
        verify(pedidoRepository, never()).guardarTodos(anyList());
    }

    @Test
    void ejecutar_conIdempotenciaExistenteYMismoHash_retornaResultadoVacio() {
        cargaIdempotencia cargaExistente = new cargaIdempotencia("key123", "hash123");
        when(idempotenciaRepository.findByIdempotencyKey("key123")).thenReturn(Optional.of(cargaExistente));

    }

    @Test
    void ejecutar_conIdempotenciaExistenteYHashDistinto_lanzaIdempotenciaException() {
        cargaIdempotencia cargaExistente = new cargaIdempotencia("key123", "hash123");
        when(idempotenciaRepository.findByIdempotencyKey("key123")).thenReturn(Optional.of(cargaExistente));

    }

    @Test
    void ejecutar_conParserQueLanzaErrorDeFormato_acumulaErrores() {
        String erroresParseo = "Errores de parseo: Línea 2: fecha inválida; Línea 3: número incorrecto de columnas";
        when(idempotenciaRepository.findByIdempotencyKey("key123")).thenReturn(Optional.empty());
        when(csvParser.parsear(any(InputStream.class))).thenThrow(new RuntimeException(erroresParseo));

        cargarResultados resultado = service.ejecutar(archivoValido, "key123");

        assertEquals(0, resultado.totalProcesados());
        assertEquals(0, resultado.guardados());
        assertEquals(2, resultado.conError());
        assertEquals("FORMATO_INVALIDO", resultado.errores().get(0).tipo());
        assertEquals("FORMATO_INVALIDO", resultado.errores().get(1).tipo());
        assertEquals(2, resultado.erroresAgrupados().get("FORMATO_INVALIDO"));
        verify(pedidoRepository, never()).guardarTodos(anyList());
        verify(idempotenciaRepository, times(1)).guardar(any(cargaIdempotencia.class));
    }

}
