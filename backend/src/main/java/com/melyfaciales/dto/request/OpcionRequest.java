package com.melyfaciales.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record OpcionRequest(
        UUID id,

        @NotBlank(message = "El nombre de la opción es obligatorio")
        @Size(min = 2, max = 120, message = "El nombre de la opción debe tener entre 2 y 120 caracteres")
        @Pattern(regexp = "^[\\p{L}]+(?:[ '\\-][\\p{L}]+)*$", message = "El nombre de la opción solo puede contener letras, espacios, apóstrofe o guion")
        String nombre,

        @Size(max = 5000, message = "La descripción de la opción es demasiado larga")
        String descripcion,

        @Size(max = 5000, message = "El contenido de la opción es demasiado largo")
        String incluye,

        @Min(value = 0, message = "El orden debe ser mayor o igual a 0")
        @Max(value = 9999, message = "El orden no debe superar 9999")
        Integer orden,

        Boolean activo) {
}
