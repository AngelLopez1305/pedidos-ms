package com.prueba.pedidos_ms.aplication.exception;

public class idempotenciaException extends RuntimeException{

    public idempotenciaException(String message) {
        super(message);
    }

}
