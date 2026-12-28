package com.melyfaciales.dto.response;

import java.util.UUID;

public record ResultadoSesionResponse(
        UUID id,
        String descripcion,
        String fotoUrl,
        int orden) {
}
