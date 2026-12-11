package com.melyfaciales.dto.response;

import com.melyfaciales.domain.TipoPublicacion;
import java.util.UUID;

public record PublicacionResponse(UUID id, TipoPublicacion tipo, String url, String descripcion) {
}