package com.melyfaciales.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

public record EditarResenaRequest(
        @NotBlank(message = "El nombre de la clienta es obligatorio")
        @Size(min = 2, max = 80, message = "El nombre debe tener entre 2 y 80 caracteres")
        @Pattern(regexp = "^[\\p{L}]+(?:[ '\\-][\\p{L}]+)*$", message = "El nombre solo puede contener letras, espacios, apóstrofe o guion")
        String nombreClienta,
        @NotBlank(message = "Los apellidos de la clienta son obligatorios")
        @Size(min = 2, max = 80, message = "Los apellidos deben tener entre 2 y 80 caracteres")
        @Pattern(regexp = "^[\\p{L}]+(?:[ '\\-][\\p{L}]+)*$", message = "Los apellidos solo pueden contener letras, espacios, apóstrofe o guion")
        String apellidoCliente,
        @NotEmpty(message = "Selecciona al menos un servicio")
        @Size(max = 20, message = "No se pueden seleccionar más de 20 servicios")
        List<@NotNull(message = "El servicio es inválido") UUID> servicioIds,
        @Size(max = 50, message = "No se pueden seleccionar más de 50 opciones")
        List<@NotNull(message = "La opción es inválida") UUID> opcionIds,
        @Min(value = 1, message = "La valoración debe ser al menos 1")
        @Max(value = 5, message = "La valoración no debe superar 5")
        int valoracion,
        @NotBlank(message = "El comentario es obligatorio")
        @Size(min = 1, max = 2000, message = "El comentario no debe superar 2000 caracteres")
        String comentario,
        String honeypot,
        @NotBlank(message = "El token de edición es obligatorio")
        String tokenEdicion,
        boolean reemplazarFotos) implements DatosResena {
}
