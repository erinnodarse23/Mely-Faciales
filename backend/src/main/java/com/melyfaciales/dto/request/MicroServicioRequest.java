package com.melyfaciales.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MicroServicioRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre no debe superar 120 caracteres")
        String nombre,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 255, message = "La descripción no debe superar 255 caracteres")
        String descripcion,

        @Min(value = 0, message = "El orden debe ser mayor o igual a 0")
        Integer orden,

        Boolean activo) {
}
