package com.prueba.pedidos_ms.domain.exception;

public class domainException extends RuntimeException{

    public domainException(String message) {
        super(message);
    }

    public domainException(String message, Throwable cause) {
        super(message, cause);
    }

}
