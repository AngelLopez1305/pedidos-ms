package com.prueba.pedidos_ms.infraestructure.adapter.input.rest;

import com.prueba.pedidos_ms.aplication.DTO.cargarResultados;
import com.prueba.pedidos_ms.aplication.port.input.cargarPedidoUseCase;
import com.prueba.pedidos_ms.infrastructure.adapter.input.REST.controller.pedidoController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.when;

@WebMvcTest(pedidoController.class)
public class pedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private cargarPedidoUseCase cargarPedidoUseCase;

    @Test
    @WithMockUser
    void cargarPedidos_debeRetornar200YResultado() throws Exception {
        // Preparar archivo CSV simulado
        MockMultipartFile archivo = new MockMultipartFile(
                "file",
                "pedidos.csv",
                "text/csv",
                "numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion\nP001,CLI-123,2025-08-10,PENDIENTE,ZONA1,true".getBytes()
        );

        // Resultado simulado del caso de uso
        cargarResultados resultadoMock = new cargarResultados(
                1, 1, 0,
                List.of(),
                Map.of()
        );

        when(cargarPedidoUseCase.ejecutar(any(InputStream.class), eq("12345")))
                .thenReturn(resultadoMock);

        // Ejecutar petición y validar respuesta
        mockMvc.perform(multipart("/pedidos/cargar")
                        .file(archivo)
                        .header("Idempotency-Key", "12345")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.totalProcesados").value(1))
                .andExpect(jsonPath("$.guardados").value(1))
                .andExpect(jsonPath("$.conError").value(0))
                .andExpect(jsonPath("$.errores").isEmpty())
                .andExpect(jsonPath("$.erroresAgrupados").isEmpty());
    }

    @Test
    @WithMockUser
    void cargarPedidos_conArchivoVacio_debeRetornar400() throws Exception {
        MockMultipartFile archivoVacio = new MockMultipartFile(
                "file",
                "vacio.csv",
                "text/csv",
                new byte[0]
        );

        mockMvc.perform(multipart("/pedidos/cargar")
                        .file(archivoVacio)
                        .header("Idempotency-Key", "12345")
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void cargarPedidos_conArchivoNoCsv_debeRetornar400() throws Exception {
        MockMultipartFile archivoTxt = new MockMultipartFile(
                "file",
                "archivo.txt",
                "text/plain",
                "contenido".getBytes()
        );

        mockMvc.perform(multipart("/pedidos/cargar")
                        .file(archivoTxt)
                        .header("Idempotency-Key", "12345")
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cargarPedidos_sinAutenticacion_debeRetornar401() throws Exception {
        MockMultipartFile archivo = new MockMultipartFile(
                "file",
                "pedidos.csv",
                "text/csv",
                "contenido".getBytes()
        );

        mockMvc.perform(multipart("/pedidos/cargar")
                        .file(archivo)
                        .header("Idempotency-Key", "12345")
                        .with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void cargarPedidos_sinIdempotencyKey_debeRetornar400() throws Exception {
        MockMultipartFile archivo = new MockMultipartFile(
                "file",
                "pedidos.csv",
                "text/csv",
                "contenido".getBytes()
        );

        mockMvc.perform(multipart("/pedidos/cargar")
                        .file(archivo)
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

}
