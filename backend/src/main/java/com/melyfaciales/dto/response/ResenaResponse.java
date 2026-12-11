package com.melyfaciales.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ResenaResponse(
        UUID id,
        String nombreClienta,
        int valoracion,
        String comentario,
        String fotoUrl,
        Instant fecha,
        String nombreServicio) {
}