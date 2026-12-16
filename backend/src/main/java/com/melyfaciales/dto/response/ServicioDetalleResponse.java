package com.melyfaciales.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ServicioDetalleResponse(
        UUID id,
        String nombre,
        String descripcion,
        String imagenUrl,
        String videoUrl,
        BigDecimal precio,
        boolean activo,
        List<MicroServicioResponse> tratamientos,
        List<PublicacionResponse> publicaciones) {
}
