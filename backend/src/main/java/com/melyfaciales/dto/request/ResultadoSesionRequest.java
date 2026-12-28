package com.melyfaciales.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record ResultadoSesionRequest(
        UUID id,

        @NotBlank(message = "La descripción de la sesión es obligatoria")
        @Size(max = 5000, message = "La descripción de la sesión es demasiado larga")
        String descripcion,

        @NotNull(message = "El indicador de reemplazo de foto es obligatorio")
        Boolean nuevaFoto) {
}
