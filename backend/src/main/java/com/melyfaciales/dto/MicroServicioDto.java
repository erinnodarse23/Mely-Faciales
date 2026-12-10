package com.melyfaciales.dto;

import java.util.UUID;

public record MicroServicioDto(UUID id, String nombre, String descripcion, String videoUrl, int orden) {
}
