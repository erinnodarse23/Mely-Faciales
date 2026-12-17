package com.melyfaciales.infrastructure.exception;

public class MediaInvalidoException extends IllegalArgumentException {

    public MediaInvalidoException(String mensaje) {
        super(mensaje);
    }
}
