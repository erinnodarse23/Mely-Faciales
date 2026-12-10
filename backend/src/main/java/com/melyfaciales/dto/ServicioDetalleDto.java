package com.melyfaciales.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ServicioDetalleDto(
        UUID id,
        String nombre,
        String descripcion,
        String imagenUrl,
        String videoUrl,
        BigDecimal precio,
        List<MicroServicioDto> tratamientos,
        List<PublicacionDto> publicaciones) {
}
