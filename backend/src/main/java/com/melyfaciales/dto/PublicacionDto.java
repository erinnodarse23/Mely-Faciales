package com.melyfaciales.dto;

import com.melyfaciales.domain.TipoPublicacion;
import java.util.UUID;

public record PublicacionDto(UUID id, TipoPublicacion tipo, String url, String descripcion) {
}
