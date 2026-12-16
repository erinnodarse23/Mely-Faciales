package com.melyfaciales.dto.response;

import java.util.UUID;

public record MicroServicioResponse(UUID id, String nombre, String descripcion, String videoUrl, int orden, boolean activo) {
}
