package com.prueba.pedidos_ms.domain.service;


import com.prueba.pedidos_ms.aplication.DTO.cargarResultados;
import com.prueba.pedidos_ms.aplication.exception.idempotenciaException;
import com.prueba.pedidos_ms.aplication.port.output.*;
import com.prueba.pedidos_ms.aplication.service.cargarPedidoService;
import com.prueba.pedidos_ms.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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

    private InputStream csvValido;
    private InputStream csvConErrores;

    @BeforeEach
    void setUp() {
        String contenidoValido = "numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion\n" +
                "P001,CLI-123,2025-08-10,PENDIENTE,ZONA1,true\n" +
                "P002,CLI-456,2025-08-12,CONFIRMADO,ZONA2,false";
        csvValido = new ByteArrayInputStream(contenidoValido.getBytes(StandardCharsets.UTF_8));

        String contenidoErrores = "numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion\n" +
                "P003,CLI-999,2025-08-10,MAL,ZONA1,true"; // estado inválido
        csvConErrores = new ByteArrayInputStream(contenidoErrores.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void ejecutar_conArchivoValido_debeGuardarPedidos() throws Exception {
        // Configurar mocks
        when(idempotenciaRepository.findByIdempotencyKey("key1")).thenReturn(Optional.empty());
        when(csvParser.parsear(any())).thenReturn(List.of(
                new pedido("P001", "CLI-123", LocalDate.parse("2025-08-10"), estadoPedido.PENDIENTE, "ZONA1", true),
                new pedido("P002", "CLI-456", LocalDate.parse("2025-08-12"), estadoPedido.CONFIRMADO, "ZONA2", false)
        ));
        when(clienteRepository.findById("CLI-123")).thenReturn(Optional.of(new cliente("CLI-123", true)));
        when(clienteRepository.findById("CLI-456")).thenReturn(Optional.of(new cliente("CLI-456", true)));
        when(zonaRepository.findById("ZONA1")).thenReturn(Optional.of(new zona("ZONA1", true)));
        when(zonaRepository.findById("ZONA2")).thenReturn(Optional.of(new zona("ZONA2", false)));
        when(pedidoRepository.existsByNumeroPedido(any())).thenReturn(false);

        cargarResultados resultado = service.ejecutar(csvValido, "key1");

        assertEquals(2, resultado.totalProcesados());
        assertEquals(2, resultado.guardados());
        assertEquals(0, resultado.conError());
        verify(pedidoRepository, times(1)).guardarTodos(any());
        verify(idempotenciaRepository, times(1)).guardar(any());
    }

    @Test
    void ejecutar_conIdempotencyKeyExistenteYHashDiferente_lanzaExcepcion() {
        when(idempotenciaRepository.findByIdempotencyKey("key2"))
                .thenReturn(Optional.of(new cargaIdempotencia("key2", "hash_diferente")));

        assertThrows(idempotenciaException.class, () -> service.ejecutar(csvValido, "key2"));
        verify(pedidoRepository, never()).guardarTodos(any());
    }

}
