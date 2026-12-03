package com.melyfaciales.infrastructure;

public class MediaInvalidoException extends IllegalArgumentException {

    public MediaInvalidoException(String mensaje) {
        super(mensaje);
    }
}
