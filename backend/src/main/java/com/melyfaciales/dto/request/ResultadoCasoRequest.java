package com.melyfaciales.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ResultadoCasoRequest(
        @Size(max = 120, message = "El título debe tener como máximo 120 caracteres")
        String titulo,

        @NotBlank(message = "El comentario de antes es obligatorio")
        @Size(max = 5000, message = "El comentario de antes es demasiado largo")
        String comentarioAntes,

        @Min(value = 0, message = "El orden debe ser mayor o igual a 0")
        Integer orden,

        Boolean activo,

        @NotNull(message = "La lista de sesiones es obligatoria")
        @Size(max = 10, message = "Máximo 10 sesiones por caso")
        List<@NotNull(message = "La sesión es inválida") @Valid ResultadoSesionRequest> sesiones) {
}
