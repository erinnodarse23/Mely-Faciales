package com.melyfaciales.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public record ServicioRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 120, message = "El nombre debe tener entre 2 y 120 caracteres")
        @Pattern(regexp = "^[\\p{L}]+(?:[ '\\-][\\p{L}]+)*$", message = "El nombre solo puede contener letras, espacios, apóstrofe o guion")
        String nombre,

        @Size(max = 5000, message = "La descripción es demasiado larga")
        String descripcion,

        @Size(max = 5000, message = "El contenido de incluye es demasiado largo")
        String incluye,

        @DecimalMin(value = "0.0", inclusive = true, message = "El precio debe ser mayor o igual a 0")
        @Digits(integer = 8, fraction = 2, message = "El precio no es válido")
        BigDecimal precio,

        @Min(value = 0, message = "El orden debe ser mayor o igual a 0")
        @Max(value = 9999, message = "El orden no debe superar 9999")
        Integer orden,

        Boolean activo,

        @Size(max = 50, message = "No se pueden registrar más de 50 opciones")
        List<@NotNull(message = "La opción es inválida") @Valid OpcionRequest> opciones) {

    @AssertTrue(message = "El servicio puede tener incluye o opciones, no ambos")
    public boolean isTipoExclusivo() {
        return incluye == null || incluye.isBlank()
                || opciones == null
                || opciones.stream().noneMatch(o -> o != null && (o.activo() == null || o.activo()));
    }
}
