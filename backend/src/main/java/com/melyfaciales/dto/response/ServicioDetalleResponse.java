package com.melyfaciales.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ServicioDetalleResponse(
        UUID id,
        String nombre,
        String descripcion,
        String incluye,
        BigDecimal precio,
        String imagenUrl,
        String videoUrl,
        int orden,
        boolean activo,
        List<OpcionResponse> opciones,
        List<PublicacionResponse> publicaciones,
        List<String> fotoUrls) {
}
