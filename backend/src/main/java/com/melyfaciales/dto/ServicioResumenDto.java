package com.melyfaciales.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ServicioResumenDto(UUID id, String nombre, String descripcion, String imagenUrl, BigDecimal precio) {
}
