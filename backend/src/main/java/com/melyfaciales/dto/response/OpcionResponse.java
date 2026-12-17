package com.melyfaciales.dto.response;

import java.util.UUID;

public record OpcionResponse(
        UUID id,
        String nombre,
        String descripcion,
        String incluye,
        int orden,
        boolean activo) {
}
