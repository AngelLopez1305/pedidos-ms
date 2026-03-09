package com.prueba.pedidos_ms.infrastructure.adapter.output.CSV;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import com.prueba.pedidos_ms.aplication.port.output.csvParseport;
import com.prueba.pedidos_ms.domain.model.estadoPedido;
import com.prueba.pedidos_ms.domain.model.pedido;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Component
public class CSVParserAdapter implements csvParseport {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    @Override
    public List<pedido> parsear(InputStream archivo) {
        List<pedido> pedidos = new ArrayList<>();
        List<String> erroresParseo = new ArrayList<>();
        List<String[]> lineas;

        try (CSVReader reader = new CSVReader(new InputStreamReader(archivo))) {
            lineas = reader.readAll();
        } catch (IOException | CsvException e) {
            throw new RuntimeException("Error al leer el archivo CSV: " + e.getMessage(), e);
        }

        if (lineas.isEmpty()) {
            return pedidos; // archivo vacío
        }

        // Saltar la primera línea (encabezado)
        for (int i = 1; i < lineas.size(); i++) {
            String[] campos = lineas.get(i);
            int numeroLinea = i + 1;

            // Validar número de columnas
            if (campos.length < 6) {
                erroresParseo.add("Línea " + numeroLinea + ": número incorrecto de columnas (se esperaban 6)");
                continue;
            }

            try {
                String numeroPedido = campos[0].trim();
                if (numeroPedido.isEmpty()) {
                    throw new RuntimeException("El número de pedido es obligatorio");
                }
                String clienteId = campos[1].trim();
                if (clienteId.isEmpty()) {
                    throw new RuntimeException("El ID del cliente es obligatorio");
                }
                LocalDate fechaEntrega = parseFecha(campos[2].trim(), numeroLinea);
                estadoPedido estado = parseEstado(campos[3].trim(), numeroLinea);
                String zonaEntrega = campos[4].trim();
                if (zonaEntrega.isEmpty()) {
                    throw new RuntimeException("La zona de entrega es obligatoria");
                }
                boolean requiereRefrigeracion = parseBoolean(campos[5].trim(), numeroLinea);

                pedido pedido = new pedido(numeroPedido, clienteId, fechaEntrega, estado, zonaEntrega, requiereRefrigeracion);
                pedidos.add(pedido);
            } catch (RuntimeException e) {
                erroresParseo.add("Línea " + numeroLinea + ": " + e.getMessage());
            }
        }

        if (!erroresParseo.isEmpty()) {
            // Lanza una excepción que contenga los errores acumulados
            throw new RuntimeException("Errores de parseo: " + String.join("; ", erroresParseo));
        }

        return pedidos;
    }

    private LocalDate parseFecha(String fechaStr, int linea) {
        try {
            return LocalDate.parse(fechaStr, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new RuntimeException("fechaEntrega inválida, use formato YYYY-MM-DD");
        }
    }

    private estadoPedido parseEstado(String estadoStr, int linea) {
        try {
            return estadoPedido.valueOf(estadoStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("estado inválido. Valores permitidos: PENDIENTE, CONFIRMADO, ENTREGADO");
        }
    }

    private boolean parseBoolean(String valor, int linea) {
        if ("true".equalsIgnoreCase(valor) || "false".equalsIgnoreCase(valor)) {
            return Boolean.parseBoolean(valor);
        } else {
            throw new RuntimeException("requiereRefrigeracion debe ser true o false");
        }
    }

}
