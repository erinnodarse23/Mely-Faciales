package com.melyfaciales.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record ServicioResumenResponse(UUID id, String nombre, String descripcion, String imagenUrl, BigDecimal precio, boolean activo) {
}
