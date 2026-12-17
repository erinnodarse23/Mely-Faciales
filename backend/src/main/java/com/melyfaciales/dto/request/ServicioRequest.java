package com.melyfaciales.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public record ServicioRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre no debe superar 120 caracteres")
        String nombre,

        @Size(max = 5000, message = "La descripción es demasiado larga")
        String descripcion,

        @Size(max = 5000, message = "El contenido de incluye es demasiado largo")
        String incluye,

        @DecimalMin(value = "0.0", inclusive = true, message = "El precio debe ser mayor o igual a 0")
        BigDecimal precio,

        @Min(value = 0, message = "El orden debe ser mayor o igual a 0")
        Integer orden,

        Boolean activo,

        List<@Valid OpcionRequest> opciones) {
}
