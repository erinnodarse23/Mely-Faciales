package com.melyfaciales.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SobreMiRequest(
        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 5000, message = "La dirección es demasiado larga")
        String direccion,

        @NotBlank(message = "La frase es obligatoria")
        @Size(max = 5000, message = "La frase es demasiado larga")
        String frase) {
}
