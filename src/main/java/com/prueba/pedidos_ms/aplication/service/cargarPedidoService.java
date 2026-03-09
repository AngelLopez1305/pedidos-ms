package com.prueba.pedidos_ms.aplication.service;

import com.prueba.pedidos_ms.aplication.DTO.cargarResultados;
import com.prueba.pedidos_ms.aplication.DTO.errorDetalle;
import com.prueba.pedidos_ms.aplication.port.input.cargarPedidoUseCase;
import com.prueba.pedidos_ms.aplication.port.output.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.prueba.pedidos_ms.domain.model.*;
import com.prueba.pedidos_ms.aplication.exception.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class cargarPedidoService implements cargarPedidoUseCase {

    private final csvParseport csvParser;
    private final clienteRepository clienteRepository;
    private final zonaRepository zonaRepository;
    private final pedidoRepository pedidoRepository;
    private final idempotenciaRepository idempotenciaRepository;

    @Value("${batch.size:500}")
    private int batchSize;

    @Override
    @Transactional
    public cargarResultados ejecutar(InputStream archivoCsv, String idempotencyKey) {
        // 1. Leer archivo a bytes para poder calcular hash y luego parsear
        byte[] archivoBytes;
        try {
            archivoBytes = archivoCsv.readAllBytes();
        } catch (Exception e) {
            throw new RuntimeException("Error al leer el archivo", e);
        }

        // 2. Calcular hash SHA-256
        String archivoHash = calcularHash(archivoBytes);

        // 3. Validar idempotencia
        Optional<cargaIdempotencia> existente = idempotenciaRepository.findByIdempotencyKey(idempotencyKey);
        if (existente.isPresent()) {
            if (!existente.get().getArchivoHash().equals(archivoHash)) {
                throw new idempotenciaException("La clave idempotencyKey ya fue usada con un archivo diferente");
            } else {
                log.info("IdempotencyKey {} ya procesada, omitiendo", idempotencyKey);
                return new cargarResultados(0, 0, 0, List.of(), Map.of());
            }
        }

        // 4. Parsear CSV (con manejo de errores de formato)
        List<pedido> pedidos = new ArrayList<>();
        List<errorDetalle> errores = new ArrayList<>();
        Map<String, Long> erroresAgrupados = new HashMap<>();

        InputStream byteStream = new ByteArrayInputStream(archivoBytes);
        try {
            pedidos = csvParser.parsear(byteStream);
        } catch (RuntimeException e) {
            String mensaje = e.getMessage();
            if (mensaje != null && mensaje.startsWith("Errores de parseo:")) {
                String erroresStr = mensaje.substring(18); // quitar "Errores de parseo: "
                String[] items = erroresStr.split("; ");
                for (String item : items) {
                    // item tiene formato "Línea X: motivo"
                    String[] partes = item.split(":", 2);
                    int linea = Integer.parseInt(partes[0].replace("Línea ", "").trim());
                    String motivo = partes[1].trim();
                    errorDetalle error = new errorDetalle(linea, motivo, "FORMATO_INVALIDO");
                    errores.add(error);
                    erroresAgrupados.merge("FORMATO_INVALIDO", 1L, Long::sum);
                }
                // No hay pedidos válidos, continuamos con errores solamente
                pedidos = new ArrayList<>();
            } else {
                throw e; // otro tipo de error, relanzar
            }
        }

        int totalProcesados = pedidos.size() + errores.size(); // total de líneas de datos

        // 5. Validar cada pedido (reglas de negocio)
        List<pedido> pedidosValidos = new ArrayList<>();

        for (int i = 0; i < pedidos.size(); i++) {
            pedido pedido = pedidos.get(i);
            int linea = i + 2; // +2 porque el índice 0 es la cabecera y empezamos en línea 2
            try {
                validarPedido(pedido);
                pedidosValidos.add(pedido);
            } catch (RuntimeException e) {
                String tipoError = e.getClass().getSimpleName();
                errores.add(new errorDetalle(linea, e.getMessage(), tipoError));
                erroresAgrupados.merge(tipoError, 1L, Long::sum);
            }
        }

        // 6. Guardar en lotes
        List<List<pedido>> lotes = particionar(pedidosValidos, batchSize);
        for (List<pedido> lote : lotes) {
            pedidoRepository.guardarTodos(lote);
        }

        // 7. Registrar idempotencia (solo si no hubo errores de idempotencia previos)
        idempotenciaRepository.guardar(new cargaIdempotencia(idempotencyKey, archivoHash));

        // 8. Respuesta
        return new cargarResultados(
                totalProcesados,
                pedidosValidos.size(),
                errores.size(),
                errores,
                erroresAgrupados
        );
    }

    private void validarPedido(pedido pedido) {
        // Número único
        if (pedidoRepository.existsByNumeroPedido(pedido.getNumeroPedido())) {
            throw new duplicadoException("El número de pedido ya existe: " + pedido.getNumeroPedido());
        }
        // Cliente activo
        cliente cliente = clienteRepository.findById(pedido.getClienteId())
                .orElseThrow(() -> new clienteNoEncontradoException("Cliente no encontrado: " + pedido.getClienteId()));
        if (!cliente.isActivo()) {
            throw new clienteInactivoException("Cliente inactivo: " + pedido.getClienteId());
        }
        // Zona
        zona zona = zonaRepository.findById(pedido.getZonaEntrega())
                .orElseThrow(() -> new zonaInvalidaException("Zona no encontrada: " + pedido.getZonaEntrega()));
        // Refrigeración
        if (pedido.isRequiereRefrigeracion() && !zona.isSoporteRefrigeracion()) {
            throw new cadenaFrioNoSoportadaException("La zona no soporta refrigeración: " + pedido.getZonaEntrega());
        }
        // Fecha
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Lima"));
        if (pedido.getFechaEntrega().isBefore(hoy)) {
            throw new fechaInvalidaException("La fecha de entrega no puede ser anterior a hoy");
        }
    }

    private String calcularHash(byte[] archivoBytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(archivoBytes);
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error al calcular hash", e);
        }
    }

    private String bytesToHex(byte[] hash) {
        StringBuilder hexString = new StringBuilder(2 * hash.length);
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }

    private <T> List<List<T>> particionar(List<T> lista, int tamaño) {
        List<List<T>> lotes = new ArrayList<>();
        for (int i = 0; i < lista.size(); i += tamaño) {
            lotes.add(lista.subList(i, Math.min(i + tamaño, lista.size())));
        }
        return lotes;
    }
}
