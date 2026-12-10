package com.melyfaciales.dto;

import java.time.Instant;
import java.util.UUID;

public record ResenaDto(
        UUID id,
        String nombreClienta,
        int valoracion,
        String comentario,
        String fotoUrl,
        Instant fecha,
        String nombreServicio) {
}
