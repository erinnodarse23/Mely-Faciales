package com.melyfaciales.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CrearResenaRequest(
        @NotBlank @Size(max = 80) String nombreClienta,
        @NotNull UUID servicioId,
        @Min(1) @Max(5) int valoracion,
        @NotBlank @Size(max = 2000) String comentario,
        String honeypot) {
}