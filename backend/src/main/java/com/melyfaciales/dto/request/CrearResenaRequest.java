package com.melyfaciales.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

public record CrearResenaRequest(
        @NotBlank(message = "El nombre de la clienta es obligatorio")
        @Size(max = 80, message = "El nombre de la clienta no debe superar 80 caracteres")
        String nombreClienta,
        @NotBlank(message = "Los apellidos de la clienta son obligatorios")
        @Size(max = 80, message = "Los apellidos de la clienta no deben superar 80 caracteres")
        String apellidoCliente,
        @NotEmpty(message = "Selecciona al menos un servicio")
        List<UUID> servicioIds,
        List<UUID> opcionIds,
        @Min(value = 1, message = "La valoración debe ser al menos 1")
        @Max(value = 5, message = "La valoración no debe superar 5")
        int valoracion,
        @NotBlank(message = "El comentario es obligatorio")
        @Size(max = 2000, message = "El comentario no debe superar 2000 caracteres")
        String comentario,
        String honeypot) {
}
