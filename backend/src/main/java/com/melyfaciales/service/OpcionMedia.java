package com.melyfaciales.service;

import java.util.List;

public record OpcionMedia(List<Archivo> fotos, Archivo video, boolean reemplazar) {

    public record Archivo(byte[] contenido, String nombre) {
    }

    public static OpcionMedia vacia() {
        return new OpcionMedia(List.of(), null, false);
    }
}
