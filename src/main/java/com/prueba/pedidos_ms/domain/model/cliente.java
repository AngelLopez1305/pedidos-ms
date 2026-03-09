package com.prueba.pedidos_ms.domain.model;

import lombok.*;

import java.util.Objects;

@Builder
@Getter
@Setter
public class cliente {

    private String id;
    private boolean activo;

    protected cliente() {}

    public cliente(String id, boolean activo) {
        this.id = Objects.requireNonNull(id, "El ID del cliente no puede ser nulo");
        this.activo = activo;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        cliente cliente = (cliente) o;
        return Objects.equals(id, cliente.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
