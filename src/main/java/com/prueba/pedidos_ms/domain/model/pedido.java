package com.prueba.pedidos_ms.domain.model;

import lombok.*;

import java.time.LocalDate;
import java.util.Objects;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class pedido {

    private String numeroPedido;
    private String clienteId;
    private LocalDate fechaEntrega;
    private estadoPedido estado;
    private String zonaEntrega;
    private boolean requiereRefrigeracion;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        pedido pedido = (pedido) o;
        return Objects.equals(numeroPedido, pedido.numeroPedido);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(numeroPedido);
    }

    @Override
    public String toString() {
        return "pedido{" +
                "numeroPedido='" + numeroPedido + '\'' +
                ", clienteId='" + clienteId + '\'' +
                ", fechaEntrega=" + fechaEntrega +
                ", estado=" + estado +
                ", zonaEntrega='" + zonaEntrega + '\'' +
                ", requiereRefrigeracion=" + requiereRefrigeracion +
                '}';
    }

}
