package com.prueba.pedidos_ms.infrastructure.adapter.input.REST.controller;


import com.prueba.pedidos_ms.aplication.DTO.cargarResultados;
import com.prueba.pedidos_ms.aplication.port.input.cargarPedidoUseCase;
import com.prueba.pedidos_ms.infrastructure.adapter.input.REST.DTO.cargarPedidoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/pedidos")
@RequiredArgsConstructor
@Tag(name = "Pedidos", description = "API para carga de pedidos desde CSV")
public class pedidoController {

    private final cargarPedidoUseCase cargarPedidoUseCase;

    @PostMapping(value = "/cargar", consumes = "multipart/form-data")
    @Operation(summary = "Cargar pedidos desde un archivo CSV")
    @ApiResponse(responseCode = "200", description = "Procesamiento exitoso")
    @ApiResponse(responseCode = "400", description = "Solicitud inválida (archivo vacío, formato incorrecto, etc.)")
    @ApiResponse(responseCode = "409", description = "Conflicto de idempotencia (clave ya usada con otro archivo)")
    public ResponseEntity<cargarPedidoResponse> cargarPedidos(
            @RequestParam("file") MultipartFile file,
            @RequestHeader("Idempotency-Key") String idempotencyKey) {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("El archivo está vacío");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".csv")) {
            throw new IllegalArgumentException("Solo se permiten archivos CSV");
        }

        try {
            cargarResultados resultado = cargarPedidoUseCase.ejecutar(file.getInputStream(), idempotencyKey);
            return ResponseEntity.ok(cargarPedidoResponse.fromDomain(resultado));
        } catch (IOException e) {
            throw new RuntimeException("Error al leer el archivo: " + e.getMessage(), e);
        }
    }

}
