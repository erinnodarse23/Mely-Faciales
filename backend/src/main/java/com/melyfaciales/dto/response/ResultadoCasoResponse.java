package com.melyfaciales.dto.response;

import java.util.List;
import java.util.UUID;

public record ResultadoCasoResponse(
        UUID id,
        String titulo,
        String comentarioAntes,
        String fotoAntesUrl,
        int orden,
        boolean activo,
        List<ResultadoSesionResponse> sesiones) {
}
