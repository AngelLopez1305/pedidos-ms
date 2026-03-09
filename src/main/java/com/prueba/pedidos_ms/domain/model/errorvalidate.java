package com.prueba.pedidos_ms.domain.model;

import java.util.Objects;

public class errorvalidate {

    private final int linea;
    private final String motivo;
    private final TipoError tipo;

    public enum TipoError {
        CLIENTE_NO_ENCONTRADO,
        ZONA_INVALIDA,
        FECHA_INVALIDA,
        ESTADO_INVALIDO,
        DUPLICADO,
        CADENA_FRIO_NO_SOPORTADA,
        FORMATO_INVALIDO // Ejemplo adicional
    }

    public errorvalidate(int linea, String motivo, TipoError tipo) {
        this.linea = linea;
        this.motivo = Objects.requireNonNull(motivo);
        this.tipo = Objects.requireNonNull(tipo);
    }

    public int getLinea() { return linea; }
    public String getMotivo() { return motivo; }
    public TipoError getTipo() { return tipo; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        errorvalidate that = (errorvalidate) o;
        return linea == that.linea &&
                Objects.equals(motivo, that.motivo) &&
                tipo == that.tipo;
    }

    @Override
    public int hashCode() {
        return Objects.hash(linea, motivo, tipo);
    }

    @Override
    public String toString() {
        return "errorvalidate{" +
                "linea=" + linea +
                ", motivo='" + motivo + '\'' +
                ", tipo=" + tipo +
                '}';
    }

}
