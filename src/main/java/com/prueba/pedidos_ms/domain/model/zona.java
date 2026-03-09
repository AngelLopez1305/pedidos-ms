package com.prueba.pedidos_ms.domain.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Builder
@Getter
@Setter
public class zona {

    private String id;                      // Identificador de la zona (ej. ZONA1)
    private boolean soporteRefrigeracion;   // Indica si la zona soporta cadena de frío

    protected zona() {}

    public zona(String id, boolean soporteRefrigeracion) {
        this.id = Objects.requireNonNull(id, "El ID de la zona no puede ser nulo");
        this.soporteRefrigeracion = soporteRefrigeracion;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        zona zona = (zona) o;
        return Objects.equals(id, zona.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

}
