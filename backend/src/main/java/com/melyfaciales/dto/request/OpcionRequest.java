package com.melyfaciales.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OpcionRequest(
        @NotBlank(message = "El nombre de la opción es obligatorio")
        @Size(max = 120, message = "El nombre de la opción no debe superar 120 caracteres")
        String nombre,

        @Size(max = 5000, message = "La descripción de la opción es demasiado larga")
        String descripcion,

        @Size(max = 5000, message = "El contenido de la opción es demasiado largo")
        String incluye,

        @Min(value = 0, message = "El orden debe ser mayor o igual a 0")
        Integer orden,

        Boolean activo) {
}
